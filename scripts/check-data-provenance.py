#!/usr/bin/env python3
"""Inventory every bundled resource; compare canonical JSON, decoded PNG pixels and localized values locally."""
import argparse
from collections import Counter, defaultdict
import hashlib
import json
from pathlib import Path
import os
import shutil
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
REFERENCE = 'f96b1886b6d060b308fb811029d5c5cc76deb17b835aa368dcb6071f2de290d4'

def sha(data): return hashlib.sha256(data).hexdigest()
def canonical(data): return sha(json.dumps(json.loads(data), ensure_ascii=False, sort_keys=True, separators=(',', ':')).encode())

def resources():
    for path in sorted(ROOT.rglob('*')):
        if not path.is_file() or path.is_symlink(): continue
        rel = path.relative_to(ROOT).as_posix()
        if any(part in {'.git', '.gradle', 'build', 'run', 'runs', 'out', 'versions', 'ic2-original', 'compliance-local'} for part in path.relative_to(ROOT).parts): continue
        if '/src/main/resources/' in rel or '/src/test/resources/' in rel: yield path, rel

def category(relative):
    if '/src/test/resources/' in relative: return 'test-fixture'
    key = relative.split('/src/main/resources/', 1)[1]
    if key.endswith('.png'): return 'bundled-image'
    if key.startswith('assets/ic2ma/lang/'): return 'localization'
    if key.startswith('assets/ic2ma/models/') or key.startswith('assets/ic2ma/blockstates/') or key.startswith('assets/ic2ma/particles/'): return 'modern-visual-metadata'
    if key.startswith('data/'):
        if '/loot_modifiers/' in key or '/loot_table/' in key or '/loot_tables/' in key: return 'modern-loot-integration'
        if '/recipes/' in key or '/recipe/' in key: return 'modern-special-recipes'
        if '/worldgen/' in key or '/biome_modifier/' in key: return 'world-generation'
        if '/tags/' in key: return 'registry-tags'
        if '/damage_type/' in key: return 'damage-types'
    if key.startswith('ic2ma/reference/'): return 'reference-derived-catalogue'
    if key.startswith('ic2ma/development/'): return 'implementation-status-catalogue'
    if key.startswith('ic2ma/config/'): return 'configuration-defaults'
    if key.endswith(('.toml', '.mcmeta', '.mixins.json')) or key in {'fabric.mod.json', '.gitkeep'}: return 'loader-metadata'
    return 'unclassified'

def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--reference', type=Path)
    p.add_argument('--report', type=Path)
    args = p.parse_args()
    records, images, localized, jsons = [], [], [], []
    origins = json.loads((ROOT / 'scripts/provenance/asset-origins.json').read_text(encoding='utf-8'))
    found = set()
    for path, rel in resources():
        data = path.read_bytes(); kind = category(rel)
        if kind == 'unclassified': raise SystemExit('Unclassified bundled resource: ' + rel)
        key = rel.split('/src/main/resources/', 1)[-1]
        if key.startswith(('assets/ic2/', 'data/ic2/', 'data/ic2ma/loot_table/chests/', 'data/ic2ma/loot_tables/chests/')): raise SystemExit('Disallowed bundled original/converted resource: ' + rel)
        row = {'path': rel, 'category': kind, 'sha256': sha(data)}
        records.append(row)
        if kind == 'bundled-image':
            if key not in origins or origins[key]['sha256'] != row['sha256']: raise SystemExit('Image provenance not recorded or stale: ' + rel)
            row['declared_origin'] = origins[key]['origin']; found.add(key); images.append((path, row))
        if path.suffix == '.json':
            parsed = json.loads(data); jsons.append((row, canonical(data)))
            if kind == 'localization':
                localized.append((path.stem, parsed))
    if found != set(origins): raise SystemExit('Stale bundled-image origin register')
    manifest = json.loads((ROOT/'source-shared/src/main/resources/ic2ma/reference/ic2-2.8.222-ex112-content.json').read_text())
    if manifest['sourceVersion'] != '2.8.222-ex112' or manifest['namespace'] != 'ic2' or len(manifest['stackVariants']) != 410: raise SystemExit('Unexpected reference catalogue version/size')
    summary = {'resource_categories': dict(sorted(Counter(r['category'] for r in records).items())), 'resources': records,
               'reference_catalogue': {'status': 'reference-derived technical data; rights and origin review required', 'registries': {k: len(v) for k,v in manifest['registries'].items()}, 'stack_variants': len(manifest['stackVariants'])},
               'reference_comparison': 'NOT RUN'}
    if args.reference:
        ref = args.reference.resolve(strict=True)
        if ref.stat().st_size != 8698102 or sha(ref.read_bytes()) != REFERENCE: raise SystemExit('Wrong reference file')
        ref_json, ref_bytes = defaultdict(list), defaultdict(list)
        with zipfile.ZipFile(ref) as z:
            for e in z.infolist():
                if e.is_dir(): continue
                raw = z.read(e); ref_bytes[sha(raw)].append(e.filename)
                if e.filename.endswith('.json'):
                    try: ref_json[canonical(raw)].append(e.filename)
                    except (ValueError, UnicodeError): pass
        home = os.environ.get('JAVA_HOME')
        suffix = '.exe' if os.name == 'nt' else ''
        javac = str(Path(home)/'bin'/('javac'+suffix)) if home else shutil.which('javac')
        java = str(Path(home)/'bin'/('java'+suffix)) if home else shutil.which('java')
        if not javac or not java: raise SystemExit('JDK required for decoded-image and localization audit')
        with tempfile.TemporaryDirectory(prefix='ic2ma-data-audit-') as tmp:
            subprocess.run([javac,'--release','17','-encoding','UTF-8','-d',tmp,str(ROOT/'scripts/provenance/ReferenceDataAudit.java')],check=True)
            out = subprocess.check_output([java,'-Xmx128m','-Djava.awt.headless=true','-cp',tmp,'ReferenceDataAudit',str(ref),*[str(path) for path,_ in images]],text=True)
        image_hashes, langs, failures, own_hashes = defaultdict(list), defaultdict(set), [], {}
        for line in out.splitlines():
            parts=line.split('\t'); mode=parts[0]
            if mode=='P': image_hashes[parts[2]].append(parts[1])
            elif mode=='E': failures.append(parts[1])
            elif mode=='L': langs[parts[1]].add(parts[2])
            elif mode=='S': own_hashes[int(parts[1])]=parts[2]
            else: raise SystemExit('Unexpected reference audit output')
        summary['reference_comparison'] = {
            'reference_sha256': REFERENCE,
            'exact_file_candidates': [{'path':r['path'],'reference_entries':ref_bytes[r['sha256']]} for r in records if r['sha256'] in ref_bytes],
            'canonical_json_candidates': [{'path':r['path'],'reference_entries':ref_json[d]} for r,d in jsons if d in ref_json],
            'decoded_reference_png_count': sum(map(len,image_hashes.values())), 'reference_png_decode_failures': failures,
            'decoded_pixel_candidates': [{'path':row['path'],'reference_entries':image_hashes[own_hashes[i]]} for i,(_,row) in enumerate(images) if own_hashes[i] in image_hashes],
            'localization_value_candidates': [{'locale':locale,'key':key} for locale,strings in localized for key,value in strings.items() if isinstance(value,str) and sha(value.encode()) in langs[locale]]
        }
        r=summary['reference_comparison'];print('Reference exact file matches:',len(r['exact_file_candidates']),'canonical JSON matches:',len(r['canonical_json_candidates']))
        print('Decoded reference PNGs:',r['decoded_reference_png_count'],'decode failures:',len(failures),'pixel matches:',len(r['decoded_pixel_candidates']))
        print('Matching localized values (including ordinary terms):',len(r['localization_value_candidates']))
        for row in r['localization_value_candidates']: print('  ',row['locale'],row['key'])
    print('Resource files:',len(records),'categories:',summary['resource_categories'])
    print('Image origin declarations:',len(found),'(not independent authorship verification)')
    print('Reference catalogue and transformed/expressive material require human legal review.')
    if args.report:
        args.report.parent.mkdir(parents=True,exist_ok=True);args.report.write_text(json.dumps(summary,indent=2,ensure_ascii=False)+'\n',encoding='utf-8')
    if args.reference and any(summary['reference_comparison'][key] for key in ('exact_file_candidates','canonical_json_candidates','decoded_pixel_candidates','reference_png_decode_failures')):
        raise SystemExit('FAIL: reference data match or undecoded image requires review')

if __name__=='__main__': main()
