#!/usr/bin/env python3
"""Fail-closed structural audit of the four collected production JARs.

This is not a legal clearance or a method-body provenance analysis. No archive is
executed or extracted. The optional exact reference is read locally.
"""
import argparse
import hashlib
import importlib.util
import io
import json
from pathlib import Path, PurePosixPath
import re
import stat
import subprocess
import sys
import tomllib
import zipfile

ROOT = Path(__file__).resolve().parents[1]
REFERENCE_SHA = 'f96b1886b6d060b308fb811029d5c5cc76deb17b835aa368dcb6071f2de290d4'
MAX_FILE = 64 * 1024 * 1024
MAX_TOTAL = 128 * 1024 * 1024
MAX_ENTRY = 16 * 1024 * 1024
MAX_ENTRIES = 20000
MOD_PACKAGE = 'com/shipovskijkorp/ic2modernadapter/'
_spec = importlib.util.spec_from_file_location('source_provenance', ROOT/'scripts/check-source-provenance.py')
_source_provenance = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(_source_provenance)


def sha(data): return hashlib.sha256(data).hexdigest()

def props(path):
    out = {}
    for line in path.read_text(encoding='utf-8').splitlines():
        if line.strip() and not line.lstrip().startswith('#'):
            key, value = line.split('=', 1)
            if key.strip() in out: raise ValueError('Duplicate property: ' + key)
            out[key.strip()] = value.strip()
    return out

def configuration():
    common = props(ROOT/'build-config/common.properties')
    targets = props(ROOT/'build-config/targets.properties')
    return common, targets, targets['targets'].split(',')

def target_resources(common, targets, target):
    base = 'target.' + target + '.'
    loader = targets[base+'source.platform']; family = targets[base+'source.family']
    roots = [common['common.source.shared_root'], f'source-families/{family}', f'source-platforms/{loader}',
             f'source-family-platforms/{family}/{loader}', f'version-src/{target}']
    result = {}
    for root in roots:
        src = ROOT/root/'src/main/resources'
        if not src.is_dir(): continue
        for f in sorted(src.rglob('*')):
            if f.is_symlink(): raise ValueError('Symlink in resource tree')
            if not f.is_file(): continue
            path = f.relative_to(src).as_posix()
            if path in result: raise ValueError('Duplicate target resource: ' + path)
            result[path] = f
    return result

def read_bounded(path, maximum):
    if path.is_symlink() or not path.is_file(): raise ValueError('Expected regular file: '+path.name)
    with path.open('rb') as stream: data = stream.read(maximum+1)
    if len(data)>maximum: raise ValueError('Oversized file: '+path.name)
    return data

def reference_hashes(path):
    data = read_bounded(path, MAX_FILE)
    if sha(data)!=REFERENCE_SHA: raise ValueError('Wrong reference SHA-256')
    with zipfile.ZipFile(io.BytesIO(data)) as archive:
        return {sha(archive.read(info)) for info in archive.infolist() if not info.is_dir() and info.file_size}

def safe_entry(info):
    path = info.filename.rstrip('/') if info.is_dir() else info.filename
    if not path or len(path)>512 or any(ord(c)<32 or ord(c)>126 for c in path) or '\\' in path or ':' in path or any(x in {'','.','..'} for x in path.split('/')):
        raise ValueError('Unsafe archive entry path')
    if stat.S_ISLNK(info.external_attr >> 16): raise ValueError('Symlink archive entry')
    if info.flag_bits & 1: raise ValueError('Encrypted archive entry')
    return path

def inspect_archive(data, ref, errors, label='', depth=0, budget=None):
    if budget is None: budget = [0,0]
    if depth>3: raise ValueError('Archive nesting limit exceeded')
    if sha(data)==REFERENCE_SHA: errors.append('Entire original IC2 JAR: '+label)
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        seen=set(); entries={}
        for info in z.infolist():
            path=safe_entry(info); folded=path.casefold()
            if folded in seen: raise ValueError('Duplicate/case-colliding entry: '+label+path)
            seen.add(folded); budget[0]+=1
            if budget[0]>MAX_ENTRIES or info.file_size>MAX_ENTRY: raise ValueError('Archive entry/count limit')
            if info.is_dir(): continue
            budget[1]+=info.file_size
            if budget[1]>MAX_TOTAL: raise ValueError('Archive expansion limit')
            with z.open(info) as inp: raw=inp.read(MAX_ENTRY+1)
            if len(raw)!=info.file_size or len(raw)>MAX_ENTRY: raise ValueError('Entry size mismatch')
            entries[path]=raw
            entry_label=label+path
            if raw and (sha(raw)==REFERENCE_SHA or (ref is not None and sha(raw) in ref)):
                errors.append('Exact original IC2 material candidate: '+entry_label)
            if path.startswith(('ic2/', 'assets/ic2/', 'data/ic2/', 'data/ic2ma/loot_table/chests/', 'data/ic2ma/loot_tables/chests/')):
                errors.append('Prohibited original or locally generated content path: '+entry_label)
            if path.endswith('.class'):
                if not path.startswith(MOD_PACKAGE): errors.append('Unexpected executable namespace: '+entry_label)
                try:
                    internal, _, _ = _source_provenance.ClassReader(raw).declarations()
                    if internal.replace('.', '/')+'.class' != path: errors.append('Class name/path mismatch: '+entry_label)
                except (ValueError, IndexError, TypeError, OSError): errors.append('Invalid class file: '+entry_label)
            # Detect embedded ZIP payloads even when not named .jar/.zip.
            nested=path.lower().endswith(('.jar','.zip')) or raw.startswith((b'PK\x03\x04', b'PK\x05\x06', b'PK\x07\x08'))
            if nested:
                errors.append('Unexpected embedded archive (none approved): '+entry_label)
                inspect_archive(raw, ref, errors, entry_label+'!',depth+1,budget)
        return entries

def check_metadata(entries, common, targets, target, errors):
    base='target.'+target+'.'; loader=targets[base+'source.platform']; version=common['common.mod.version']+'+'+target
    mod_id=common['common.mod.id']; name=common['common.mod.name']; license=common['common.mod.license']; description=common['common.mod.description']
    selected={'fabric':'fabric.mod.json','forge':'META-INF/mods.toml','neoforge':'META-INF/neoforge.mods.toml'}[loader]
    present=set(entries)&{'fabric.mod.json','META-INF/mods.toml','META-INF/neoforge.mods.toml'}
    if present!={selected}: errors.append('Wrong loader metadata set');return
    text=entries[selected].decode('utf-8')
    if '${' in text: errors.append('Unexpanded manifest tokens')
    if loader=='fabric':
        meta=json.loads(text)
        expected={'id':mod_id,'version':version,'name':name,'license':license,'description':description,'environment':'*'}
        for key,value in expected.items():
            if meta.get(key)!=value: errors.append('Wrong Fabric metadata: '+key)
        dependencies=meta.get('depends',{})
        expected_deps={'fabricloader':'>='+targets[base+'fabric_loader_version'],'minecraft':targets[base+'minecraft_dependency'],'java':'>='+targets[base+'java_version'],'fabric-api':'*'}
        if dependencies!=expected_deps: errors.append('Wrong Fabric dependencies or unexpected executable dependency')
        if meta.get('jars'): errors.append('Fabric declares embedded JARs')
        for items in meta.get('entrypoints',{}).values():
            for entry in items:
                if not isinstance(entry,str) or entry.replace('.','/')+'.class' not in entries: errors.append('Missing/unexpected Fabric entrypoint')
    else:
        meta=tomllib.loads(text); mods=meta.get('mods',[])
        if len(mods)!=1 or meta.get('license')!=license or meta.get('modLoader')!='javafml': errors.append('Wrong FML metadata');return
        for key,value in {'modId':mod_id,'version':version,'displayName':name}.items():
            if mods[0].get(key)!=value: errors.append('Wrong FML metadata: '+key)
        if mods[0].get('description','').strip()!=description: errors.append('Wrong FML description')
        deps=meta.get('dependencies',{}).get(mod_id,[])
        expected_range='['+targets[base+('forge_version' if loader=='forge' else 'neo_version')]+',)'
        mc_range='['+targets[base+'minecraft_version']+',1.20.2)' if loader=='forge' else targets[base+'minecraft_version_range']
        if len(deps)!=2 or {d.get('modId'):d.get('versionRange') for d in deps}!={loader:expected_range,'minecraft':mc_range}: errors.append('Wrong FML dependencies or version range')
        for dep in deps:
            if (loader=='forge' and dep.get('mandatory') is not True) or (loader=='neoforge' and dep.get('type')!='required'): errors.append('Incorrect required dependency')
        if loader=='forge' and meta.get('loaderVersion')!='[47,)': errors.append('Wrong Forge loader version')
        if loader=='neoforge' and meta.get('loaderVersion')!=targets[base+'loader_version_range']: errors.append('Wrong NeoForge loader version')
    return selected

def check_artifact(path, common, targets, target, ref):
    errors=[]; data=read_bounded(path,MAX_FILE)
    try:
        entries=inspect_archive(data,ref,errors)
        expected=target_resources(common,targets,target)
        metadata=check_metadata(entries,common,targets,target,errors)
        for notice in ('LICENSE','NOTICE'):
            if entries.get(notice+'_ic2ma')!=(ROOT/notice).read_bytes(): errors.append('Missing or changed '+notice+'_ic2ma')
        classes=[p for p in entries if p.endswith('.class')]
        if MOD_PACKAGE+'IC2ModernAdapter.class' not in classes: errors.append('Missing mod entrypoint class')
        # Main resources must be traceable to the selected source layers. Loader-generated metadata
        # is deliberately limited to known files. Never permit a generated runtime pack in the JAR.
        allowed_generated={'META-INF/MANIFEST.MF','LICENSE_ic2ma','NOTICE_ic2ma','ic2ma.forge.refmap.json','ic2ma.fabric.refmap.json','ic2ma.family.refmap.json','ic2ma.neoforge.refmap.json'}
        # Loom 1.8 generates this archive-name-based Mixin refmap for legacy Fabric.
        # Do not broaden the allowlist to arbitrary JSON or refmap files.
        if target == '1.20.1-fabric':
            loom_refmap = common['common.mod.archive_name'] + '-refmap.json'
            allowed_generated.add(loom_refmap)
            if loom_refmap in entries:
                refmap = json.loads(entries[loom_refmap])
                if (not isinstance(refmap, dict) or not isinstance(refmap.get('mappings'), dict)
                        or not isinstance(refmap.get('data'), dict)
                        or set(refmap) - {'mappings', 'data'}):
                    errors.append('Invalid Loom Mixin refmap: ' + loom_refmap)
        for name, source in expected.items():
            if name=='.gitkeep': continue
            if name not in entries: errors.append('Missing source resource: '+name);continue
            if name in {metadata,'pack.mcmeta'} or name.endswith('.mixins.json'):
                if b'${' in entries[name]: errors.append('Unexpanded resource token: '+name)
                if name.endswith('.mixins.json'):
                    old=json.loads(source.read_text());new=json.loads(entries[name]);
                    for field,value in old.items():
                        if new.get(field)!=value: errors.append('Unexpected mixin metadata change: '+name+':'+field)
                elif name=='pack.mcmeta':
                    if json.loads(entries[name]).get('pack',{}).get('pack_format')!=int(targets['target.'+target+'.pack_format']): errors.append('Wrong pack format')
            elif entries[name]!=source.read_bytes(): errors.append('Changed bundled resource: '+name)
        for name in entries:
            if name.endswith('.class') or name in expected or name in allowed_generated: continue
            errors.append('Unreviewed release entry: '+name)
        # Reject stale BRRP metadata even if someone changes its package name in a dependency.
        if any('brrp' in x.casefold() or 'better_runtime_resource_pack' in x.casefold() for x in entries): errors.append('Unexpected BRRP content')
        for name in classes:
            major=int.from_bytes(entries[name][6:8],'big')
            if major>int(targets['target.'+target+'.java_version'])+44: errors.append('Incompatible Java class version: '+name)
        return {'target':target,'file':path.name,'sha256':sha(data),'entries':len(entries),'classes':len(classes),'errors':errors}
    except (ValueError, KeyError, TypeError, AttributeError, IndexError, UnicodeError, OSError, zipfile.BadZipFile) as invalid:
        errors.append(str(invalid))
        return {'target':target,'file':path.name,'sha256':sha(data),'errors':errors}

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--artifact-dir',type=Path,default=ROOT/'build/libs')
    parser.add_argument('--reference',type=Path,help='Exact local reference JAR; no copy or export')
    parser.add_argument('--report',type=Path,default=ROOT/'build/compliance/artifacts.json')
    args=parser.parse_args();common,targets,names=configuration()
    ref=reference_hashes(args.reference.resolve(strict=True)) if args.reference else None
    reports=[];expected=set()
    for target in names:
        filename=common['common.mod.archive_name']+'-'+common['common.mod.version']+'+'+target+'.jar';expected.add(filename);path=args.artifact_dir/filename
        try: result=check_artifact(path,common,targets,target,ref)
        except (OSError,ValueError) as failure: result={'target':target,'file':filename,'errors':[str(failure)]}
        reports.append(result)
        print(('FAIL' if result['errors'] else 'PASS')+': '+target)
        for error in result['errors']: print('  '+error)
    extras=sorted(p.name for p in args.artifact_dir.glob('*.jar') if p.name not in expected)
    try:
        commit=subprocess.check_output(['git','rev-parse','HEAD'],cwd=ROOT,text=True,stderr=subprocess.DEVNULL).strip()
    except (OSError,subprocess.CalledProcessError): commit=None
    result={'commit':commit,'reference_comparison':'performed' if ref is not None else 'NOT RUN','artifacts':reports,'unexpected_jars':extras,'scope':'Structural/byte/resource comparison only; manual review and game tests required.'}
    args.report.parent.mkdir(parents=True,exist_ok=True);args.report.write_text(json.dumps(result,indent=2)+'\n')
    if extras: print('Unexpected release JARs: '+', '.join(extras))
    if ref is None: print('NOT RUN: exact original-entry comparison (local reference not supplied)')
    return int(bool(extras or any(r['errors'] for r in reports)))

if __name__=='__main__': sys.exit(main())
