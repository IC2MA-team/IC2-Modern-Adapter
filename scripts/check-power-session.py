#!/usr/bin/env python3
"""Compile and run the shared power-session contract checks with a local JDK."""
import os
from pathlib import Path
import shutil
import subprocess
import tempfile


def main():
    root = Path(__file__).resolve().parents[1]
    package = Path('com/shipovskijkorp/ic2modernadapter/energy')
    source = root / 'source-shared/src/main/java' / package
    tests = root / 'source-shared/src/test/java' / package
    sources = [str(source / 'util/EuUtil.java')]
    sources.extend(str(source / 'grid' / (name + '.java')) for name in (
        'TickRouteCache', 'TransferJournal', 'CableReadings', 'CableTelemetry'))
    sources.append(str(tests / 'grid/PowerSessionChecks.java'))
    java_home = os.environ.get('JAVA_HOME')
    suffix = '.exe' if os.name == 'nt' else ''
    javac = str(Path(java_home) / 'bin' / ('javac' + suffix)) if java_home else shutil.which('javac')
    java = str(Path(java_home) / 'bin' / ('java' + suffix)) if java_home else shutil.which('java')
    if not javac or not java:
        raise SystemExit('A local JDK 17+ is required (set JAVA_HOME or PATH).')
    with tempfile.TemporaryDirectory(prefix='ic2ma-power-session-') as out:
        subprocess.run([javac, '--release', '17', '-encoding', 'UTF-8', '-d', out, *sources], check=True)
        subprocess.run([java, '-cp', out, 'com.shipovskijkorp.ic2modernadapter.energy.grid.PowerSessionChecks'], check=True)


if __name__ == '__main__':
    main()
