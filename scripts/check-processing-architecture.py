#!/usr/bin/env python3
"""Run the shared machine, generator and reactor contracts without Minecraft or Gradle."""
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
        'energy/storage/EuStorageBounds',
        'machine/MachineEnergyBuffer', 'machine/ProcessingBatch',
        'machine/ProcessingClock', 'machine/ProcessingUpgradeRates',
        'generator/GeneratorConstants', 'generator/CombustionState',
        'power/LiquidFuelLedger', 'power/WaterMillLogic', 'power/WaterMillFuelState',
        'power/MillActivityWindow', 'power/WindProfile',
        'reactor/ReactorComponent', 'reactor/ReactorCycle', 'reactor/ReactorLattice',
        'reactor/ReactorHeatConversion', 'reactor/ReactorPortUpgrade', 'reactor/ReactorPulseBudget',
    ]
    checks = [
        'machine/MachineArchitectureChecks', 'generator/CombustionStateChecks',
        'power/LiquidFuelLedgerChecks', 'power/EnvironmentalGenerationChecks', 'reactor/ReactorPulseBudgetChecks',
        'reactor/ReactorLayoutSnapshotChecks', 'reactor/ReactorCycleChecks',
        'reactor/ReactorEnduranceChecks',
    ]
    sources = [str(source / (name + '.java')) for name in classes]
    sources.extend(str(tests / (name + '.java')) for name in checks)
    java_home = os.environ.get('JAVA_HOME')
    suffix = '.exe' if os.name == 'nt' else ''
    javac = str(Path(java_home) / 'bin' / ('javac' + suffix)) if java_home else shutil.which('javac')
    java = str(Path(java_home) / 'bin' / ('java' + suffix)) if java_home else shutil.which('java')
    if not javac or not java:
        raise SystemExit('A local JDK 17+ is required (set JAVA_HOME or PATH).')
    with tempfile.TemporaryDirectory(prefix='ic2ma-processing-') as out:
        subprocess.run([javac, '--release', '17', '-encoding', 'UTF-8', '-d', out, *sources], check=True)
        for name in checks:
            subprocess.run([java, '-Xmx128m', '-cp', out, 'com.shipovskijkorp.ic2modernadapter.' + name.replace('/', '.')], check=True)


if __name__ == '__main__':
    main()
