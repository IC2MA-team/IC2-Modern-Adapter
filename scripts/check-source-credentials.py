#!/usr/bin/env python3
"""Heuristic credential scan of tracked/non-ignored source text; report locations, never values."""
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
TEXT_EXT = {'.java', '.gradle', '.kts', '.properties', '.toml', '.xml', '.json', '.mcmeta',
            '.py', '.ps1', '.sh', '.bat', '.ini', '.txt', '.md', '.yaml', '.yml'}
PATTERNS = {
    'private-key': r'-----BEGIN (?:RSA |EC |OPENSSH |DSA |ENCRYPTED )?PRIVATE KEY-----',
    'github-token': r'\b(?:gh[pousr]_[A-Za-z0-9]{30,}|github_pat_[A-Za-z0-9_]{40,})\b',
    'aws-key': r'\b(?:AKIA|ASIA)[A-Z0-9]{16}\b',
    'slack-token': r'\bxox[baprs]-[A-Za-z0-9-]{15,}\b',
    'jwt': r'\beyJ[A-Za-z0-9_-]{8,}\.[A-Za-z0-9_-]{10,}\.[A-Za-z0-9_-]{10,}\b',
    'credential-url': r'(?i)\b(?:https?|ftp)://[^\s/@:]+:[^\s/@]+@[^\s/]+',
    'discord-webhook': r'(?i)https?://(?:canary\.|ptb\.)?discord(?:app)?\.com/api/webhooks/\d+/[A-Za-z0-9_-]{20,}',
    'literal-credential': r'''(?i)\b(?:api[_-]?key|client[_-]?secret|password|passwd|access[_-]?token|auth[_-]?token)\s*[:=]\s*["'][^"'\n]{12,}["']''',
}


def main():
    files = subprocess.check_output(['git', 'ls-files', '-z', '--cached', '--others', '--exclude-standard'], cwd=ROOT)
    compiled = {kind: re.compile(pattern) for kind, pattern in PATTERNS.items()}
    count = 0
    candidates = 0
    for name in sorted(set(files.decode('utf-8').split('\0'))):
        if not name:
            continue
        path = ROOT / name
        if path.suffix not in TEXT_EXT and path.name not in {'gradlew', 'LICENSE', 'NOTICE', '.gitignore'}:
            continue
        # Do not dereference an arbitrary filesystem path from a checkout symlink.
        if not path.is_file() or path.is_symlink() or not path.resolve().is_relative_to(ROOT):
            continue
        try:
            content = path.read_text(encoding='utf-8')
        except UnicodeDecodeError:
            print(f'SKIP non-UTF-8 text: {name}')
            continue
        count += 1
        for kind, pattern in compiled.items():
            for match in pattern.finditer(content):
                candidates += 1
                print(f'{name}:{content.count(chr(10), 0, match.start()) + 1}: {kind}')
    print(f'Scanned {count} text files; {candidates} credential-pattern candidates (review required).')
    print('This heuristic does not establish absence of secrets or audit Git history.')
    return 1 if candidates else 0


if __name__ == '__main__':
    sys.exit(main())
