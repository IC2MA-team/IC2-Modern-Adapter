#!/usr/bin/env python3
"""Run the JDK-only loot compiler and compare with the pre-conversion IC2MA fingerprints."""
import argparse
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference', type=Path, help='Exact locally supplied IC2 JAR; no copy or export')
    args = parser.parse_args()
    package = Path('com/shipovskijkorp/ic2modernadapter/resource')
    src = ROOT / 'source-shared/src/main/java' / package
    tests = ROOT / 'source-shared/src/test/java' / package
    names = ('RuntimeAssetSource', 'OriginalIc2Archive', 'ArchiveResourceReader', 'ArchiveResourceValidation',
             'CompiledIc2ResourcePack', 'RuntimePackDomain', 'RuntimeResourceManifest', 'LegacyChestLootCompiler')
    home = os.environ.get('JAVA_HOME')
    suffix = '.exe' if os.name == 'nt' else ''
    javac = str(Path(home) / 'bin' / ('javac' + suffix)) if home else shutil.which('javac')
    java = str(Path(home) / 'bin' / ('java' + suffix)) if home else shutil.which('java')
    if not javac or not java:
        parser.error('JDK 17+ required')
    with tempfile.TemporaryDirectory(prefix='ic2ma-loot-test-') as tmp:
        subprocess.run([javac, '--release', '17', '-encoding', 'UTF-8', '-d', tmp,
                        *[str(src / (name + '.java')) for name in names], str(tests / 'LegacyChestLootChecks.java')], check=True)
        command = [java, '-Xmx64m', '-cp', tmp, 'com.shipovskijkorp.ic2modernadapter.resource.LegacyChestLootChecks']
        if args.reference:
            command.append(str(args.reference.resolve(strict=True)))
        result = subprocess.check_output(command, text=True)
    rows = {}
    for line in result.splitlines():
        if '\t' not in line:
            print(line)
            continue
        name, digest = line.split('\t')
        if name in rows:
            raise SystemExit('FAIL: duplicate converted table')
        rows[name] = digest
    if args.reference:
        expected = json.loads((ROOT / 'scripts/provenance/chest-loot-fingerprints.json').read_text(encoding='utf-8'))
        if rows != expected:
            raise SystemExit('FAIL: chest table parity mismatch: ' + ', '.join(sorted(k for k in rows.keys() | expected.keys() if rows.get(k) != expected.get(k))))
        print('PASS: 12 chest tables in each Minecraft directory format match the pre-conversion compact JSON fingerprints')
    else:
        print('NOT RUN: reference table parity (no local reference supplied)')

if __name__ == '__main__':
    main()
