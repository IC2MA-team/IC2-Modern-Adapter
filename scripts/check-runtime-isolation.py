#!/usr/bin/env python3
"""Compile and run the shared runtime isolation checks using only a local JDK."""
import argparse
import os
from pathlib import Path
import shutil
import subprocess
import tempfile


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--reference', type=Path, help='Optional path to the exact original IC2 JAR (kept local)')
    args = parser.parse_args()
    root = Path(__file__).resolve().parents[1]
    package = Path('com/shipovskijkorp/ic2modernadapter/resource')
    source = root / 'source-shared/src/main/java' / package
    tests = root / 'source-shared/src/test/java' / package
    names = ('RuntimeAssetSource', 'OriginalIc2Archive', 'OriginalIc2Locator',
             'ArchiveResourceReader', 'ArchiveResourceValidation', 'CompiledIc2ResourcePack',
             'RuntimePackDomain', 'LegacyChestLootCompiler', 'RuntimeResourceManifest', 'RuntimePackCache', 'MemoryPngCodec')
    sources = [str(source / (name + '.java')) for name in names]
    sources.extend([str(tests / 'RuntimeIsolationChecks.java'), str(source.parent / 'recipe/RecipeLoadTracker.java')])
    java_home = os.environ.get('JAVA_HOME')
    suffix = '.exe' if os.name == 'nt' else ''
    javac = str(Path(java_home) / 'bin' / ('javac' + suffix)) if java_home else shutil.which('javac')
    java = str(Path(java_home) / 'bin' / ('java' + suffix)) if java_home else shutil.which('java')
    if not javac or not java:
        parser.error('A local JDK 17+ is required (set JAVA_HOME or PATH).')
    reference = args.reference.resolve(strict=True) if args.reference else None
    with tempfile.TemporaryDirectory(prefix='ic2ma-isolation-check-classes-') as out:
        subprocess.run([javac, '--release', '17', '-encoding', 'UTF-8', '-d', out, *sources], check=True)
        command = [java, '-Djava.awt.headless=true', '-Xmx64m', '-cp', out,
                   'com.shipovskijkorp.ic2modernadapter.resource.RuntimeIsolationChecks']
        if reference:
            command.append(str(reference))
        subprocess.run(command, check=True)


if __name__ == '__main__':
    main()
