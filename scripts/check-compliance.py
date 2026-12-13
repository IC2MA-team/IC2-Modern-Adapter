#!/usr/bin/env python3
"""Run local compliance checks; report omitted evidence explicitly, never grant release approval."""
import argparse
import json
from pathlib import Path
import subprocess
import sys
ROOT=Path(__file__).resolve().parents[1]

def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--reference',type=Path);p.add_argument('--artifact-dir',type=Path);p.add_argument('--require-resolved',action='store_true');p.add_argument('--report-dir',type=Path,default=ROOT/'build/compliance');a=p.parse_args()
    report=a.report_dir.resolve();report.mkdir(parents=True,exist_ok=True);rows=[]
    def run(name, script, args=(), enabled=True):
        if not enabled:
            rows.append({'check':name,'status':'NOT RUN'});print('NOT RUN:',name,flush=True);return
        print('==>',name,flush=True)
        result=subprocess.run([sys.executable,str(ROOT/'scripts'/script),*map(str,args)],cwd=ROOT)
        rows.append({'check':name,'status':'PASS' if not result.returncode else 'FAIL','exit_code':result.returncode})
    ref=['--reference',a.reference.resolve(strict=True)] if a.reference else []
    for name in ('source-credentials','power-session','processing-architecture','equipment-transfer-architecture','inventory-ui-architecture'):
        run(name,'check-'+name+'.py')
    for name in ('archive-security','runtime-isolation','data-conversion'):
        run(name,'check-'+name+'.py',ref)
    run('provenance-fixtures','provenance/test_source_provenance.py')
    run('artifact-and-installation-fixtures','provenance/test_release_checks.py',ref)
    run('data-provenance','check-data-provenance.py',[*ref,'--report',report/'data.json'])
    run('source-provenance','check-source-provenance.py',[*ref,'--report',report/'source.json'],bool(ref))
    run('dependencies','check-dependencies.py',['--report',report/'dependencies.json']+(['--require-resolved'] if a.require_resolved else []))
    run('release-artifacts','check-release-artifacts.py',[*ref,'--artifact-dir',a.artifact_dir.resolve() if a.artifact_dir else '', '--report',report/'artifacts.json'],bool(a.artifact_dir))
    if not ref: rows.append({'check':'original-reference-specific comparisons','status':'NOT RUN'})
    rows.append({'check':'manual rights, AI, platform and playtest release decision','status':'NOT RUN'})
    result={'checks':rows,'release_approved':False,'scope':'Technical checks only. Missing evidence is not a pass.'}
    (report/'summary.json').write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(result,indent=2));return int(any(x['status']=='FAIL' for x in rows))
if __name__=='__main__':sys.exit(main())
