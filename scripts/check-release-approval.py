#!/usr/bin/env python3
"""Check completeness of a local human release record; cannot determine legal truth."""
import argparse
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import re
ROOT=Path(__file__).resolve().parents[1]

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--approval',type=Path,required=True);p.add_argument('--artifact-dir',type=Path,default=ROOT/'build/libs');p.add_argument('--artifacts',type=Path,default=ROOT/'build/compliance/artifacts.json');a=p.parse_args()
    template=json.loads((ROOT/'scripts/provenance/release-approval.template.json').read_text());record=json.loads(a.approval.read_text());report=json.loads(a.artifacts.read_text());errors=[]
    commit=subprocess.check_output(['git','rev-parse','HEAD'],cwd=ROOT,text=True).strip()
    if record.get('commit')!=commit: errors.append('Approval does not identify current source commit')
    if subprocess.check_output(['git','status','--porcelain','--untracked-files=normal'],cwd=ROOT,text=True).strip(): errors.append('Working tree is not clean')
    if record.get('platform') not in ('curseforge','modrinth'): errors.append('Identify one intended platform')
    if record.get('reference_sha256')!=template['reference_sha256']:errors.append('Wrong original reference')
    if not record.get('reviewer','').strip() or not re.fullmatch(r'\d{4}-\d{2}-\d{2}',record.get('review_date','')):errors.append('Reviewer and date required')
    if report.get('commit')!=commit: errors.append('Artifact report belongs to another or unknown source revision')
    if report.get('reference_comparison')!='performed' or report.get('unexpected_jars'):errors.append('Final reference comparison not passed')
    targets={'1.20.1-forge','1.20.1-fabric','1.21.1-neoforge','1.21.1-fabric'};artifacts=report.get('artifacts',[]);actual={x.get('target'):x.get('sha256') for x in artifacts}
    if len(artifacts)!=4 or set(actual)!=targets or any(x.get('errors') or not re.fullmatch(r'[0-9a-f]{64}',x.get('sha256','')) for x in artifacts): errors.append('Four valid artifact records required')
    if actual!=record.get('artifact_sha256'): errors.append('Approval artifact hashes do not match report')
    for item in artifacts:
        name=item.get('file','');path=a.artifact_dir/name
        if not name or Path(name).name!=name or path.is_symlink() or not path.is_file() or path.stat().st_size>64*1024*1024 or hashlib.sha256(path.read_bytes()).hexdigest()!=item.get('sha256'):
            errors.append('Actual release artifact missing or changed: '+str(name))
    for key in template['decisions']:
        d=record.get('decisions',{}).get(key,{})
        if d.get('status')!='PASS' or not d.get('evidence','').strip():errors.append('Unresolved manual decision: '+key)
    for error in errors:print('FAIL:',error)
    if not errors:print('Record completeness PASS; reviewer is responsible for truth and applicability of evidence. No publication performed.')
    return int(bool(errors))
if __name__=='__main__':sys.exit(main())
