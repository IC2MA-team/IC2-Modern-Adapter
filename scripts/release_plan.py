#!/usr/bin/env python3
"""Generate and validate the sequential publication plan from the target registry."""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
LOADERS = ('forge', 'neoforge', 'fabric')
TARGET = re.compile(r'([0-9]+(?:\.[0-9]+)+)-(forge|neoforge|fabric)')
SAFE_NAME = re.compile(r'[A-Za-z0-9][A-Za-z0-9._-]*')


def properties(path: Path) -> dict[str, str]:
    result = {}
    for line in path.read_text(encoding='utf-8').splitlines():
        if line.strip() and not line.lstrip().startswith('#'):
            key, value = map(str.strip, line.split('=', 1))
            if key in result:
                raise ValueError(f'Duplicate property: {key}')
            result[key] = value
    return result


def load_plan(root: Path = ROOT) -> dict:
    common = properties(root / 'build-config/common.properties')
    registry = properties(root / 'build-config/targets.properties')
    policy = properties(root / 'build-config/publication.properties')
    prefix = 'publication.'
    version, archive = common['common.mod.version'], common['common.mod.archive_name']
    if not SAFE_NAME.fullmatch(version) or not SAFE_NAME.fullmatch(archive):
        raise ValueError('Unsafe release version or archive name')
    order = [x.strip() for x in policy[prefix + 'loader_order'].split(',')]
    if len(order) != len(LOADERS) or set(order) != set(LOADERS):
        raise ValueError('publication.loader_order must list each supported loader exactly once')
    channel = policy[prefix + 'version_type']
    if channel not in ('alpha', 'beta', 'release'):
        raise ValueError('Invalid publication.version_type')
    md, cf = policy[prefix + 'modrinth_project_id'], policy[prefix + 'curseforge_project_id']
    if not re.fullmatch(r'[A-Za-z0-9]{8}', md) or not re.fullmatch(r'[1-9][0-9]*', cf):
        raise ValueError('Invalid publishing project ID')
    names = [x.strip() for x in registry['targets'].split(',')]
    if len(set(names)) != len(names):
        raise ValueError('Duplicate target ID')
    rows = []
    for target in names:
        match = TARGET.fullmatch(target)
        if not match:
            raise ValueError(f'Invalid target ID: {target}')
        mc, loader = match.groups()
        base = f'target.{target}.'
        if registry[base + 'minecraft_version'] != mc or registry[base + 'source.platform'] != loader:
            raise ValueError(f'Target metadata disagrees with ID: {target}')
        java = registry[base + 'java_version']
        if not re.fullmatch(r'[1-9][0-9]*', java):
            raise ValueError(f'Invalid Java version: {target}')
        rows.append({'target': target, 'minecraft': mc, 'loader': loader, 'java': java,
                     'file': f'{archive}-{version}+{target}.jar'})
    rows.sort(key=lambda t: (order.index(t['loader']), tuple(map(int, t['minecraft'].split('.')))))
    return {'version': version, 'archive': archive, 'channel': channel, 'modrinth_id': md,
            'curseforge_id': cf, 'targets': rows}


def validate_tag(plan: dict, tag: str) -> None:
    if tag != plan['version']:
        raise ValueError(f"Release tag {tag!r} must equal common.mod.version {plan['version']!r}")


def action(plan: dict) -> dict:
    inputs = {key: {'description': description, 'required': True} for key, description in {
        'tag': 'Verified release tag', 'changelog': 'GitHub release body',
        'modrinth_token': 'Modrinth token', 'curseforge_token': 'CurseForge token',
        'github_token': 'GitHub release token',
    }.items()}

    def ref(key):
        return '${{ inputs.' + key + ' }}'

    steps = []
    for row in plan['targets']:
        target, loader = row['target'], row['loader']
        version = f"{ref('tag')}+{target}"
        args = {
            'files': 'release/' + row['file'],
            'name': version, 'version': version, 'version-type': plan['channel'],
            'loaders': loader, 'game-versions': row['minecraft'], 'game-version-filter': 'none',
            'java': row['java'], 'environment': 'client | server',
            'modrinth-id': plan['modrinth_id'], 'modrinth-token': ref('modrinth_token'),
            'modrinth-changelog': ref('changelog'),
            'curseforge-id': plan['curseforge_id'], 'curseforge-token': ref('curseforge_token'),
            'curseforge-changelog': ref('changelog'),
            'github-token': ref('github_token'), 'github-tag': ref('tag'), 'github-changelog': '',
            'fail-mode': 'fail',
        }
        if loader == 'fabric':
            args['modrinth-dependencies'] = 'fabric-api(required)'
            args['curseforge-dependencies'] = '306612(required)'
        # The original IC2 JAR is a locally supplied archive, never a mod dependency.
        steps.append({'name': f'Publish {target}', 'uses': 'Kira-NT/mc-publish@v3', 'with': args})
    return {'name': 'Publish IC2MA targets', 'description': 'Sequential publication from the target registry',
            'inputs': inputs, 'runs': {'using': 'composite', 'steps': steps}}


def verify_report(plan: dict, directory: Path, report: dict, commit: str) -> dict:
    if report.get('commit') != commit or report.get('unexpected_jars') != []:
        raise ValueError('Artifact audit is stale or includes unexpected JARs')
    records = report.get('artifacts', [])
    expected = {r['target']: r['file'] for r in plan['targets']}
    if len(records) != len(expected) or {r.get('target') for r in records} != set(expected):
        raise ValueError('Artifact audit does not cover every configured target exactly once')
    if {p.name for p in directory.iterdir()} != set(expected.values()):
        raise ValueError('Candidate directory does not contain exactly the configured JARs')
    hashes = {}
    for item in records:
        filename = expected[item['target']]
        path = directory / filename
        digest = item.get('sha256', '')
        if (item.get('file') != filename or item.get('errors') != [] or
                not re.fullmatch(r'[0-9a-f]{64}', digest) or path.is_symlink() or
                not path.is_file() or path.stat().st_size > 64 * 1024 * 1024 or
                hashlib.sha256(path.read_bytes()).hexdigest() != digest):
            raise ValueError(f'Missing, invalid or changed release artifact: {filename}')
        hashes[item['target']] = digest
    return {'version': plan['version'], 'commit': commit, 'channel': plan['channel'],
            'targets': [r['target'] for r in plan['targets']],
            'artifacts': [{**r, 'sha256': hashes[r['target']]} for r in plan['targets']]}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    subs = parser.add_subparsers(dest='command', required=True)
    validate = subs.add_parser('validate')
    validate.add_argument('--tag', required=True)
    generate = subs.add_parser('publish-action')
    generate.add_argument('--tag', required=True)
    generate.add_argument('--output', type=Path, required=True)
    verify = subs.add_parser('verify')
    verify.add_argument('--tag', required=True)
    verify.add_argument('--directory', type=Path, required=True)
    verify.add_argument('--report', type=Path, required=True)
    verify.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    plan = load_plan()
    validate_tag(plan, args.tag)
    if args.command == 'validate':
        print(json.dumps(plan, indent=2))
        return
    if args.command == 'publish-action':
        result = action(plan)
    else:
        commit = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip()
        result = verify_report(plan, args.directory, json.loads(args.report.read_text(encoding='utf-8')), commit)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2) + '\n', encoding='utf-8')


if __name__ == '__main__':
    try:
        main()
    except (OSError, ValueError, KeyError) as error:
        print(f'Release plan rejected: {error}', file=sys.stderr)
        sys.exit(1)
