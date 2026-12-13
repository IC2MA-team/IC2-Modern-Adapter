#!/usr/bin/env python3
"""Synthetic fixtures for the metadata audit; requires JDK 21, not the original IC2 JAR."""
import importlib.util
import io
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
import zipfile

sys.dont_write_bytecode = True

SPEC = importlib.util.spec_from_file_location('audit', Path(__file__).resolve().parents[1] / 'check-source-provenance.py')
audit = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(audit)


class ProvenanceChecks(unittest.TestCase):
    def test_descriptors(self):
        self.assertEqual(audit.arity('()V'), 0)
        self.assertEqual(audit.arity('([[I[Ljava/lang/String;JDLjava/util/List;)Z'), 5)

    def test_declaration_comparison(self):
        features = {'m:charge:5', 'm:discharge:6', 'f:budget'}
        ref = [('ic2.core.Fixture', features, []), ('ic2.core.Unrelated', {'m:charge:5'}, [])]
        results = audit.compare_declarations([('Source.java', 'example.Local', features, '')], ref)
        self.assertEqual(len(results), 1)
        self.assertEqual(results[0]['shared_count'], 3)
        self.assertEqual(results[0]['reference'], 'ic2.core.Fixture')

    def test_parse_compile_metadata_and_archive_scan(self):
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp).resolve()
            source = root / 'Fixture.java'
            source.write_text('''package ic2.core;
public class Fixture {
    private long budget;
    public int charge(int[] x, long y, String z) { return x.length; }
    public long discharge(long n) { return n; }
    public static class Nested { public boolean enabled; }
}''', encoding='utf-8')
            inspect = root / 'Inspect.java'
            inspect.write_text('''package example;
import ic2.api.Unknown;
class Inspect {
    void run() { Runnable r = new Runnable() { public void run() { ic2.core.Fixture f = null; } }; }
}''', encoding='utf-8')
            classes, imports, references = audit.source_declarations(root, [source, inspect])
            self.assertIn(('Inspect.java', 'ic2.api.Unknown'), imports)
            self.assertIn(('Inspect.java', 'ic2.core'), references)
            fixture = next(members for _, name, members, _ in classes if name == 'ic2.core.Fixture')
            self.assertEqual(fixture, {'m:charge:3', 'm:discharge:1', 'f:budget'})
            output = root / 'classes'
            javac = shutil.which('javac')
            if not javac:
                self.skipTest('javac not on PATH')
            subprocess.run([javac, '-d', str(output), str(source)], check=True)
            original = io.BytesIO()
            with zipfile.ZipFile(original, 'w') as archive:
                for path in output.rglob('*.class'):
                    archive.write(path, path.relative_to(output).as_posix())
                archive.writestr('assets/ic2/fixture.png', b'synthetic fixture')
            raw = original.getvalue()
            ref, hashes = audit.reference_metadata(raw)
            self.assertEqual(len(ref), 2)
            parsed = next(members for name, members, _ in ref if name == 'ic2.core.Fixture')
            self.assertEqual(parsed, fixture)
            resource = root / 'src/main/resources/copied.png'
            resource.parent.mkdir(parents=True)
            resource.write_bytes(b'synthetic fixture')
            jar = root / 'fixture.jar'
            jar.write_bytes(raw)
            result = audit.inspect_bundled(root, [resource, jar], hashes, audit.digest(raw))
            self.assertEqual(result['pngs'], 1)
            self.assertEqual(len(result['original_namespace_classes_in_archives']), 2)
            self.assertTrue(any(x['kind'] == 'entire original archive' for x in result['exact_reference_matches']))
            self.assertTrue(any(x['path'] == 'src/main/resources/copied.png' for x in result['exact_reference_matches']))
            before = audit.snapshot_digest(root, [source, resource])
            self.assertEqual(before, audit.snapshot_digest(root, [resource, source]))
            resource.write_bytes(b'changed')
            self.assertNotEqual(before, audit.snapshot_digest(root, [source, resource]))

    def test_invalid_class(self):
        with self.assertRaises(ValueError):
            audit.ClassReader(b'not a class').declarations()


if __name__ == '__main__':
    unittest.main()
