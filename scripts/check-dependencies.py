#!/usr/bin/env python3
"""Collect configured and (when available) resolved components, not inferred licence clearance."""
import argparse
import json
from pathlib import Path
import sys
from importlib.util import spec_from_file_location, module_from_spec
ROOT=Path(__file__).resolve().parents[1]
spec=spec_from_file_location('artifacts',ROOT/'scripts/check-release-artifacts.py'); mod=module_from_spec(spec);spec.loader.exec_module(mod)


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--require-resolved',action='store_true');p.add_argument('--report',type=Path,default=ROOT/'build/compliance/dependencies.json');a=p.parse_args()
    common,targets,names=mod.configuration();generations=mod.props(ROOT/'build-config/generations.properties');rows=[];missing=[]
    for target in names:
        base='target.'+target+'.';generation=targets[base+'build.generation'];loader=targets[base+'source.platform'];version=common['common.mod.version']+'+'+target
        fields={k[len(base):]:v for k,v in targets.items() if k.startswith(base) and (k.endswith('_version') or k.endswith('jei_version'))}
        inventory=ROOT/generations['generation.'+generation+'.root']/'versions'/target/'build/compliance/dependencies.json'
        row={'target':target,'version':version,'configured':fields,'resolved':'NOT RUN'}
        if inventory.is_file():
            record=json.loads(inventory.read_text(encoding='utf-8'))
            if record.get('target')!=target or record.get('version')!=version or not all(record.get('scopes',{}).get(s,{}).get('status')=='resolved' for s in ('compileClasspath','runtimeClasspath','testRuntimeClasspath')): raise ValueError('Incomplete/stale inventory: '+target)
            row['resolved']=record['scopes']
        else: missing.append(target)
        rows.append(row)
    report={'targets':rows,'shared_test_dependencies':{'junit':common['common.deps.junit'],'gson':common['common.deps.gson']},'licence_review':'Manual; resolved inventory is not an assertion of licence compatibility or embedding. See COMPLIANCE.md and NOTICE.','missing_resolved':missing}
    a.report.parent.mkdir(parents=True,exist_ok=True);a.report.write_text(json.dumps(report,indent=2)+'\n')
    # Export a per-target CycloneDX component inventory only for actual resolved classpaths.
    # Scope-to-component relations remain in the detailed report; do not infer licences.
    for row in rows:
        if row['resolved']=='NOT RUN': continue
        components={}
        for scope in row['resolved'].values():
            for item in scope['components']:
                if item['type']!='module': continue
                key=(item['group'],item['name'],item['version'])
                components[key]={'type':'library','group':key[0],'name':key[1],'version':key[2], 'bom-ref':':'.join(key)}
        bom={'bomFormat':'CycloneDX','specVersion':'1.5','version':1,'metadata':{'component':{'type':'application','name':'IC2 Modern Adapter','version':row['version']}},'components':[components[key] for key in sorted(components)]}
        (a.report.parent/('sbom-'+row['target']+'.json')).write_text(json.dumps(bom,indent=2)+'\n')
    print('Configured dependency inventory:',len(rows),'targets; actual resolution missing:',len(missing))
    return int(a.require_resolved and bool(missing))
if __name__=='__main__':sys.exit(main())
