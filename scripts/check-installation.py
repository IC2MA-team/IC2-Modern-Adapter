#!/usr/bin/env python3
"""Read-only preflight for an IC2MA game instance; never downloads or moves files."""
import argparse
import hashlib
from pathlib import Path
import sys

SIZE = 8698102
SHA = 'f96b1886b6d060b308fb811029d5c5cc76deb17b835aa368dcb6071f2de290d4'


def candidates(directory, limit=256):
    if directory.is_symlink() or not directory.is_dir() or directory.resolve() != directory:
        raise ValueError('Expected real local directory: ' + directory.name)
    files = []
    for i, path in enumerate(directory.iterdir(), 1):
        if i > limit: raise ValueError('Too many entries in ' + directory.name)
        if path.suffix.lower() in {'.jar', '.zip'}: files.append(path)
    return files


def is_reference(path):
    if path.is_symlink() or not path.is_file() or path.resolve() != path:
        return False
    if path.stat().st_size != SIZE: return False
    with path.open('rb') as stream: data = stream.read(SIZE + 1)
    return len(data) == SIZE and hashlib.sha256(data).hexdigest() == SHA


def inspect(root):
    root = root.resolve(strict=True)
    if not root.is_dir(): raise ValueError('Game instance must be a directory')
    errors = []
    folder = root/'ic2-original'
    try:
        files = candidates(folder)
        if len(files)>16: errors.append('Too many archive candidates in ic2-original/')
        elif not any(is_reference(p) for p in files): errors.append('No supported unmodified original archive in ic2-original/')
    except (OSError, ValueError) as failure: errors.append(str(failure))
    mods = root/'mods'
    if mods.exists() or mods.is_symlink():
        try:
            for path in candidates(mods, 8192):
                if is_reference(path) or path.name.lower().startswith('industrialcraft-2-'):
                    errors.append('Original IC2 archive must not be in mods/: ' + path.name)
        except (OSError, ValueError) as failure: errors.append(str(failure))
    return errors


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--instance',type=Path,required=True);a=p.parse_args()
    try: errors=inspect(a.instance)
    except (OSError,ValueError) as failure: errors=[str(failure)]
    for error in errors: print('FAIL: '+error)
    if errors: print('Obtain the official 2.8.222-ex112 JAR: https://www.curseforge.com/minecraft/mc-mods/industrial-craft/files/3838713\nExpected SHA-256: '+SHA)
    else: print('PASS: archive placement and pinned bytes; loader, dependencies and gameplay NOT tested.')
    return int(bool(errors))

if __name__=='__main__': sys.exit(main())
