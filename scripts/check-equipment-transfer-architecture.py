#!/usr/bin/env python3
"""Compile shared equipment, upgrade and flow policies and run their contracts using JDK 17+."""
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
    classes = [
        'content/item/armor/ProtectionAllocator', 'content/item/armor/QuantumMotionProfile',
        'content/item/armor/WearableControlSession', 'machine/ProcessingUpgradeRates',
        'upgrade/UpgradeKind', 'upgrade/UpgradeProfiles', 'upgrade/UpgradeModifiers',
        'upgrade/ItemTransferBudget', 'fluid/FlowRouting', 'fluid/FlowLevels',
    ]
    checks = ['content/item/armor/EquipmentArchitectureChecks', 'upgrade/UpgradeArchitectureChecks',
              'fluid/FluidRoutingChecks']
    sources = [str(source / (name + '.java')) for name in classes]
    sources += [str(tests / (name + '.java')) for name in checks]
    java_home = os.environ.get('JAVA_HOME')
    suffix = '.exe' if os.name == 'nt' else ''
    javac = str(Path(java_home) / 'bin' / ('javac' + suffix)) if java_home else shutil.which('javac')
    java = str(Path(java_home) / 'bin' / ('java' + suffix)) if java_home else shutil.which('java')
    if not javac or not java:
        raise SystemExit('A local JDK 17+ is required (set JAVA_HOME or PATH).')
    with tempfile.TemporaryDirectory(prefix='ic2ma-equipment-transfer-') as out:
        subprocess.run([javac, '--release', '17', '-encoding', 'UTF-8', '-d', out, *sources], check=True)
        for name in checks:
            subprocess.run([java, '-Xmx128m', '-cp', out, 'com.shipovskijkorp.ic2modernadapter.' + name.replace('/', '.')], check=True)


if __name__ == '__main__':
    main()
