#!/usr/bin/env python3
"""Run dependency-free inventory and GUI architecture contracts with a local JDK 17+."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile


def main():
    root = Path(__file__).resolve().parents[1]
    package = Path('com/shipovskijkorp/ic2modernadapter')
    source = root / 'source-shared/src/main/java' / package
    tests = root / 'source-shared/src/test/java' / package
    files = [source / (name + '.java') for name in (
        'menu/PlayerInventoryLayout', 'menu/TransferRoutes', 'client/screen/GuiAtlasGeometry')]
    files.append(tests / 'architecture/InventoryUiArchitectureChecks.java')
    java_home = os.environ.get('JAVA_HOME')
    suffix = '.exe' if os.name == 'nt' else ''
    def command(name):
        return str(Path(java_home) / 'bin' / (name + suffix)) if java_home else shutil.which(name)
    javac, java = command('javac'), command('java')
    if not javac or not java:
        raise SystemExit('A local JDK 17+ is required (set JAVA_HOME or PATH).')
    with tempfile.TemporaryDirectory(prefix='ic2ma-inventory-ui-') as out:
        subprocess.run([javac, '--release', '17', '-encoding', 'UTF-8', '-d', out, *map(str, files)], check=True)
        subprocess.run([java, '-Xmx128m', '-cp', out,
                        'com.shipovskijkorp.ic2modernadapter.architecture.InventoryUiArchitectureChecks'], check=True)


if __name__ == '__main__':
    main()
