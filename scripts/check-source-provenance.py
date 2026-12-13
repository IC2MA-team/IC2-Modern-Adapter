#!/usr/bin/env python3
"""Local provenance triage: parse Java source, inspect reference class declarations and hash shipped resources.

No original class is loaded or executed. No decompilation, method-body similarity or authorship conclusion.
Keep the reference and optional detailed report local; publish reviewed summaries only.
"""
import argparse
from collections import Counter, defaultdict
import hashlib
import io
import json
import os
from pathlib import Path
import shutil
import struct
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
REFERENCE_SHA256 = 'f96b1886b6d060b308fb811029d5c5cc76deb17b835aa368dcb6071f2de290d4'
MAX_REFERENCE_BYTES = 16 * 1024 * 1024
MAX_ENTRY_BYTES = 4 * 1024 * 1024


def digest(data):
    return hashlib.sha256(data).hexdigest()


def bounded_read(path, limit):
    with path.open('rb') as stream:
        data = stream.read(limit + 1)
    if len(data) > limit:
        raise ValueError(f'File exceeds audit bound: {path.name}')
    return data


class ClassReader:
    """Minimal JVMS class-file metadata reader; Code and all other attributes are skipped."""
    def __init__(self, data):
        self.stream = io.BytesIO(data)
        self.pool = [None]

    def read(self, n):
        data = self.stream.read(n)
        if len(data) != n:
            raise ValueError('Truncated class file')
        return data

    def u1(self):
        return self.read(1)[0]

    def u2(self):
        return struct.unpack('>H', self.read(2))[0]

    def u4(self):
        return struct.unpack('>I', self.read(4))[0]

    def utf(self, index):
        value = self.pool[index]
        if not isinstance(value, str):
            raise ValueError('Expected CONSTANT_Utf8')
        return value

    def class_name(self, index):
        if index == 0:
            return ''
        return self.utf(self.pool[index]).replace('/', '.')

    def attributes(self):
        for _ in range(self.u2()):
            self.u2()
            self.read(self.u4())

    def declarations(self):
        if self.u4() != 0xCAFEBABE:
            raise ValueError('Invalid class magic')
        self.read(4)
        count = self.u2()
        while len(self.pool) < count:
            tag = self.u1()
            if tag == 1:
                # Identifiers/descriptors here are ASCII; do not emit string constants.
                self.pool.append(self.read(self.u2()).decode('utf-8', errors='replace'))
            elif tag == 7:
                self.pool.append(self.u2())
            elif tag in (8, 16, 19, 20):
                self.read(2)
                self.pool.append(None)
            elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
                self.read(4)
                self.pool.append(None)
            elif tag in (5, 6):
                self.read(8)
                self.pool.extend((None, None))
            elif tag == 15:
                self.read(3)
                self.pool.append(None)
            else:
                raise ValueError(f'Unknown constant pool tag: {tag}')
        self.u2()
        name = self.class_name(self.u2())
        parent = self.class_name(self.u2())
        bases = [parent] if parent else []
        bases.extend(self.class_name(self.u2()) for _ in range(self.u2()))
        members = set()
        for kind in ('f', 'm'):
            for _ in range(self.u2()):
                access = self.u2()
                member = self.utf(self.u2())
                descriptor = self.utf(self.u2())
                self.attributes()
                if access & 0x1000 or member.startswith('<') or (kind == 'm' and access & 0x40):
                    continue  # synthetic, constructor, initializer or bridge
                if kind == 'm':
                    members.add(f'm:{member}:{arity(descriptor)}')
                else:
                    members.add(f'f:{member}')
        self.attributes()
        if self.stream.read(1):
            raise ValueError('Unexpected trailing class bytes')
        return name, members, bases


def arity(descriptor):
    if not descriptor.startswith('('):
        raise ValueError('Invalid method descriptor')
    i, n = 1, 0
    while descriptor[i] != ')':
        while descriptor[i] == '[':
            i += 1
        if descriptor[i] == 'L':
            i = descriptor.index(';', i) + 1
        elif descriptor[i] in 'BCDFIJSZ':
            i += 1
        else:
            raise ValueError('Invalid argument descriptor')
        n += 1
    return n


def inventory(root):
    if (root / '.git').exists():
        names = subprocess.check_output(['git', 'ls-files', '-z', '--cached', '--others', '--exclude-standard'], cwd=root)
        paths = [root / n for n in set(names.decode('utf-8').split('\0')) if n]
    else:
        skip = {'.git', '.gradle', '.idea', 'build', 'out', 'run', 'runs', 'ic2-original', '__pycache__'}
        paths = []
        for base, directories, files in os.walk(root, followlinks=False):
            directories[:] = sorted(d for d in directories if d not in skip and not (Path(base) / d).is_symlink())
            paths.extend(Path(base) / name for name in files)
    return sorted(p for p in paths if p.is_file() and not p.is_symlink() and p.resolve().is_relative_to(root))


def source_declarations(root, sources):
    java_home = os.environ.get('JAVA_HOME')
    suffix = '.exe' if os.name == 'nt' else ''
    def tool(name):
        return str(Path(java_home) / 'bin' / (name + suffix)) if java_home else shutil.which(name)
    javac, java = tool('javac'), tool('java')
    if not javac or not java:
        raise ValueError('JDK 21+ is required for parsing all source families.')
    with tempfile.TemporaryDirectory(prefix='ic2ma-provenance-') as tmp:
        tmp = Path(tmp)
        listing = tmp / 'source-paths.txt'
        listing.write_text('\n'.join(p.relative_to(root).as_posix() for p in sources), encoding='utf-8')
        subprocess.run([javac, '--release', '21', '-encoding', 'UTF-8', '-d', str(tmp),
                        str(ROOT / 'scripts/provenance/SourceDeclarations.java')], check=True)
        output = subprocess.check_output([java, '-Xmx512m', '-cp', str(tmp), 'SourceDeclarations', str(root), str(listing)], text=True, encoding='utf-8')
    classes, imports, references, count = [], set(), set(), None
    for line in output.splitlines():
        fields = line.split('\t')
        if fields[0] == 'C':
            _, path, name, members, bases = fields
            classes.append((path, name, set(filter(None, members.split(','))), bases))
        elif fields[0] == 'I':
            imports.add(tuple(fields[1:]))
        elif fields[0] == 'R':
            references.add(tuple(fields[1:]))
        elif fields[0] == 'S':
            count = int(fields[1])
        else:
            raise ValueError('Unexpected declaration scanner output')
    if count != len(sources):
        raise ValueError('Declaration scanner did not account for all input files')
    return classes, sorted(imports), sorted(references)


def reference_metadata(data):
    classes, hashes = [], defaultdict(list)
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        seen = set()
        for entry in z.infolist():
            if entry.is_dir():
                continue
            if entry.filename in seen:
                raise ValueError('Duplicate reference entry')
            seen.add(entry.filename)
            if entry.file_size > MAX_ENTRY_BYTES:
                raise ValueError('Reference entry exceeds audit bound')
            contents = z.read(entry)
            hashes[digest(contents)].append(entry.filename)
            if entry.filename.startswith('ic2/') and entry.filename.endswith('.class'):
                name, members, bases = ClassReader(contents).declarations()
                if name.replace('.', '/') + '.class' != entry.filename:
                    raise ValueError('Reference class name does not match entry path')
                classes.append((name, members, bases))
    return classes, hashes


def rare_features(members, frequencies):
    # Common APIs and accessor names produce misleading matches. Retain features
    # present in at most eight reference classes; this remains a heuristic.
    return {f for f in members if 0 < frequencies[f] <= 8 and f not in {'f:serialVersionUID'}}


def compare_declarations(source, reference):
    frequency = Counter(f for _, members, _ in reference for f in members)
    index = defaultdict(set)
    ref_features = []
    for i, (_, members, _) in enumerate(reference):
        features = rare_features(members, frequency)
        ref_features.append(features)
        for feature in features:
            index[feature].add(i)
    candidates = []
    for path, name, members, bases in source:
        features = rare_features(members, frequency)
        matches = Counter(i for f in features for i in index[f])
        for i, common in matches.items():
            if common < 3:
                continue
            union = len(features | ref_features[i])
            shared = sorted(features & ref_features[i])
            # Report all pairs meeting the count threshold. Sort by count and
            # overlap; no threshold is claimed to measure copyright similarity.
            candidates.append({'source': path, 'declaration': name, 'reference': reference[i][0],
                               'shared_count': common, 'rare_union': union,
                               'shared_features': shared})
    return sorted(candidates, key=lambda x: (-x['shared_count'], -x['shared_count'] / x['rare_union'],
                                              x['source'], x['declaration'], x['reference']))


def inspect_bundled(root, paths, reference_hashes, reference_digest):
    matches, loose_classes, jars, original_namespaces, nested_archives = [], [], [], [], []
    png_count = resource_count = 0
    for path in paths:
        rel = path.relative_to(root).as_posix()
        is_resource = '/src/main/resources/' in ('/' + rel) or '/src/test/resources/' in ('/' + rel)
        if is_resource:
            resource_count += 1
            png_count += path.suffix.lower() == '.png'
        if path.suffix.lower() == '.class':
            loose_classes.append(rel)
        if not (is_resource or path.suffix.lower() in {'.jar', '.zip', '.class'}):
            continue
        data = bounded_read(path, 64 * 1024 * 1024)
        sha = digest(data)
        if sha == reference_digest:
            matches.append({'path': rel, 'kind': 'entire original archive'})
        if sha in reference_hashes:
            matches.append({'path': rel, 'kind': 'exact reference entry', 'reference_entries': reference_hashes[sha]})
        if path.suffix.lower() not in {'.jar', '.zip'}:
            continue
        jars.append(rel)
        # Only the checked-in wrapper/archives, not release artifacts. Do not execute anything.
        with zipfile.ZipFile(io.BytesIO(data)) as z:
            total = 0
            for info in z.infolist():
                if info.is_dir():
                    continue
                total += info.file_size
                if total > 64 * 1024 * 1024 or info.file_size > 16 * 1024 * 1024:
                    raise ValueError(f'Bundled archive exceeds audit bound: {rel}')
                if info.filename.startswith('ic2/') and info.filename.endswith('.class'):
                    original_namespaces.append(rel + '!' + info.filename)
                if info.filename.lower().endswith(('.jar', '.zip')):
                    nested_archives.append(rel + '!' + info.filename)
                contents = z.read(info)
                entry_sha = digest(contents)
                if entry_sha == reference_digest:
                    matches.append({'path': rel + '!' + info.filename, 'kind': 'entire original archive'})
                elif entry_sha in reference_hashes:
                    matches.append({'path': rel + '!' + info.filename, 'kind': 'exact reference entry', 'reference_entries': reference_hashes[entry_sha]})
    return {'resources': resource_count, 'pngs': png_count, 'checked_in_archives': jars,
            'loose_class_files': loose_classes, 'original_namespace_classes_in_archives': original_namespaces,
            'exact_reference_matches': matches, 'nested_archives_requiring_review': nested_archives}


def snapshot_digest(root, paths):
    """Fingerprint the exact audited input files, independent of absolute paths."""
    result = hashlib.sha256()
    for path in sorted(paths, key=lambda p: p.relative_to(root).as_posix()):
        relative = path.relative_to(root).as_posix().encode('utf-8')
        result.update(relative + b'\0' + bytes.fromhex(digest(bounded_read(path, 64 * 1024 * 1024))))
    return result.hexdigest()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference', type=Path, required=True, help='Exact reference JAR; no copy is made into the checkout')
    parser.add_argument('--report', type=Path, help='Optional detailed JSON report; use an ignored build/compliance or compliance-local path, or a location outside the repository')
    args = parser.parse_args()
    root = ROOT.resolve()
    if args.report and args.report.resolve().is_relative_to(root) and not any(args.report.resolve().is_relative_to(root / directory) for directory in ('build/compliance', 'compliance-local')):
        parser.error('Write the local detailed report outside the repository or in an ignored compliance directory.')
    data = bounded_read(args.reference, MAX_REFERENCE_BYTES)
    sha = digest(data)
    if sha != REFERENCE_SHA256:
        parser.error('Reference SHA-256 does not match the supported 2.8.222-ex112 archive.')
    paths = inventory(root)
    sources = [p for p in paths if p.suffix == '.java' and ('/src/main/java/' in p.as_posix() or '/src/test/java/' in p.as_posix())]
    if not sources:
        parser.error('No project Java source files found.')
    production = [p for p in sources if '/src/main/java/' in p.as_posix()]
    source, imports, references = source_declarations(root, sources)
    ref, hashes = reference_metadata(data)
    production_decl = [x for x in source if '/src/main/java/' in ('/' + x[0])]
    top = {n.rsplit('.', 1)[-1] for _, n, _, _ in production_decl if '$' not in n}
    ref_top = {n.rsplit('.', 1)[-1] for n, _, _ in ref if '$' not in n}
    candidates = compare_declarations(production_decl, ref)
    bundled = inspect_bundled(root, paths, hashes, sha)
    inspected = set(sources) | {p for p in paths if '/src/main/resources/' in p.as_posix() or '/src/test/resources/' in p.as_posix() or p.suffix.lower() in {'.jar', '.zip', '.class'}}
    report = {
        'audited_inputs_sha256': snapshot_digest(root, inspected),
        'reference_sha256': sha, 'production_java_files': len(production), 'test_java_files': len(sources) - len(production),
        'production_declarations': len(production_decl), 'reference_classes': len(ref),
        'reference_top_level_classes': sum('$' not in n for n, _, _ in ref),
        'top_level_simple_name_matches': sorted(top & ref_top),
        'direct_reference_imports': imports, 'qualified_reference_candidates': references,
        'declaration_candidates': candidates, 'bundled_inventory': bundled,
        'scope': 'Source AST declarations vs reference class metadata; no method bodies, source history, legal decisions or final JAR validation.'
    }
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, ensure_ascii=False) + '\n', encoding='utf-8')
    for key in ('audited_inputs_sha256', 'production_java_files', 'test_java_files', 'production_declarations', 'reference_classes', 'reference_top_level_classes', 'top_level_simple_name_matches', 'direct_reference_imports', 'qualified_reference_candidates'):
        print(f'{key}: {report[key]}')
    print(f'Declaration review candidates: {len(candidates)} pairs (>=3 shared rare member names/arities)')
    for match in candidates[:12]:
        print(f"  {match['declaration']} <-> {match['reference']}: {match['shared_count']}/{match['rare_union']} rare features")
    print(f"Resources: {bundled['resources']}; PNGs: {bundled['pngs']}; checked-in archives: {len(bundled['checked_in_archives'])}; loose classes: {len(bundled['loose_class_files'])}")
    print(f"Exact reference entry/whole archive matches: {len(bundled['exact_reference_matches'])}; original namespace classes inside checked-in archives: {len(bundled['original_namespace_classes_in_archives'])}")
    print(f"Nested archives requiring separate inspection: {len(bundled['nested_archives_requiring_review'])}")
    print('Review required: no independent authorship, copyright or release clearance is established by this check.')
    if imports or references or any(bundled[key] for key in ('exact_reference_matches', 'original_namespace_classes_in_archives', 'nested_archives_requiring_review', 'loose_class_files')):
        raise SystemExit('FAIL: direct reference or bundled material requires review')


if __name__ == '__main__':
    main()
