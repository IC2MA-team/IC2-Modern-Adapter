#!/usr/bin/env python3
"""Synthetic release fixtures, not runnable Minecraft mods."""
import argparse
import importlib.util
import io
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest
import zipfile

ROOT=Path(__file__).resolve().parents[2]
def load(name):
    s=importlib.util.spec_from_file_location(name,ROOT/'scripts'/('check-'+name+'.py'));m=importlib.util.module_from_spec(s);s.loader.exec_module(m);return m
art=load('release-artifacts');install=load('installation')
REFERENCE=None

class ReleaseChecks(unittest.TestCase):
    def test_artifacts(self):
        common,targets,names=art.configuration()
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);classes=root/'classes';pkg=art.MOD_PACKAGE.replace('/','.').rstrip('.')
            for name,package in [('IC2ModernAdapter',pkg),('IC2ModernAdapterClient',pkg+'.client')]:
                f=root/(name+'.java');f.write_text('package '+package+'; public class '+name+' {}')
                subprocess.run([shutil.which('javac') or 'javac','--release','17','-d',str(classes),str(f)],check=True)
            def write(entries):
                file=root/'fixture.jar'
                with zipfile.ZipFile(file,'w',zipfile.ZIP_DEFLATED) as z:
                    for n,d in entries.items(): z.writestr(n,d)
                return file
            for target in names:
                prefix='target.'+target+'.';t={k[len(prefix):]:v for k,v in targets.items() if k.startswith(prefix)}
                tokens={k[7:].replace('.','_'):v for k,v in common.items() if k.startswith('common.mod.')};tokens.update(t);tokens.update(mod_version=common['common.mod.version']+'+'+target,loader_version=t.get('fabric_loader_version',''))
                entries={}
                for name,p in art.target_resources(common,targets,target).items():
                    if name=='.gitkeep':continue
                    data=p.read_bytes()
                    if name.endswith(('.toml','.mcmeta')) or name=='fabric.mod.json':
                        for k,v in tokens.items():data=data.replace(('${'+k+'}').encode(),v.encode())
                    entries[name]=data
                for p in classes.rglob('*.class'):entries[p.relative_to(classes).as_posix()]=p.read_bytes()
                for n in ('LICENSE','NOTICE'):entries[n+'_ic2ma']=(ROOT/n).read_bytes()
                path=write(entries);result=art.check_artifact(path,common,targets,target,None);self.assertEqual(result['errors'],[],(target,result['errors']))
                tests=[{'ic2/Old.class':b'fake'}, {'hidden.bin':self.nested()}, {'../escape':b'a'}, {'unexpected.txt':b'a'}, {'NOTICE_ic2ma':b'wrong'}, {art.MOD_PACKAGE+'Fake.class':entries[art.MOD_PACKAGE+'IC2ModernAdapter.class']}, {'META-INF/brrp.txt':b'a'}, {'data/ic2ma/loot_tables/chests/test.json':b'{}'}]
                for changes in tests:
                    with self.subTest(target=target,changes=list(changes)):
                        self.assertTrue(art.check_artifact(write(entries|changes),common,targets,target,None)['errors'])
                # Legacy Loom's generated refmap is allowed only on the matching target.
                loom_refmap=common['common.mod.archive_name']+'-refmap.json'
                refmap=b'{"mappings":{},"data":{}}'
                result=art.check_artifact(write(entries|{loom_refmap:refmap}),common,targets,target,None)
                if target=='1.20.1-fabric':
                    self.assertEqual(result['errors'],[])
                    for invalid in (b'not json',b'[]',b'{}',b'{"mappings":[],"data":{}}',b'{"mappings":{},"data":{},"payload":"unexpected"}'):
                        self.assertTrue(art.check_artifact(write(entries|{loom_refmap:invalid}),common,targets,target,None)['errors'])
                    self.assertTrue(art.check_artifact(write(entries|{loom_refmap:refmap}),common,targets,target,{art.sha(refmap)})['errors'])
                else:
                    self.assertIn('Unreviewed release entry: '+loom_refmap,result['errors'])
                self.assertIn('Unreviewed release entry: unexpected-refmap.json',art.check_artifact(write(entries|{'unexpected-refmap.json':refmap}),common,targets,target,None)['errors'])
                # A source-listed file still cannot pass if it is an exact known original entry.
                self.assertTrue(art.check_artifact(write(entries),common,targets,target,{art.sha(entries['NOTICE_ic2ma'])})['errors'])
                meta=next(n for n in entries if n in ('fabric.mod.json','META-INF/mods.toml','META-INF/neoforge.mods.toml'))
                self.assertTrue(art.check_artifact(write(entries|{meta:entries[meta].replace(common['common.mod.version'].encode(),b'${mod_version}')}),common,targets,target,None)['errors'])
    def nested(self):
        out=io.BytesIO()
        with zipfile.ZipFile(out,'w') as z:z.writestr('file.txt','test')
        return out.getvalue()
    def test_installation(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp);self.assertTrue(install.inspect(root));folder=root/'ic2-original';folder.mkdir();mods=root/'mods';mods.mkdir()
            (folder/'bad.jar').write_bytes(b'wrong');self.assertTrue(install.inspect(root))
            (mods/'industrialcraft-2-bad.jar').write_bytes(b'wrong');self.assertTrue(any('mods/' in r for r in install.inspect(root)))
            (mods/'industrialcraft-2-bad.jar').unlink()
            if REFERENCE:
                # Test only a private temporary instance. No fixture is distributed.
                shutil.copyfile(REFERENCE,folder/'original-renamed.jar');self.assertEqual(install.inspect(root),[])
                shutil.copyfile(REFERENCE,mods/'misplaced.jar');self.assertTrue(any('mods/' in r for r in install.inspect(root)))

if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--reference',type=Path);args,rest=parser.parse_known_args();REFERENCE=args.reference
    unittest.main(argv=[__file__,*rest])
