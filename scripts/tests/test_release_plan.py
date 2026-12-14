import copy
import hashlib
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import release_plan


class ReleasePlanTests(unittest.TestCase):
    def setUp(self):
        self.plan = release_plan.load_plan()

    def test_all_targets_and_sequential_policy(self):
        steps = release_plan.action(self.plan)['runs']['steps']
        publications = [step['with'] for step in steps if 'uses' in step]
        rows = self.plan['targets']
        self.assertEqual(len(publications), len(rows))
        self.assertEqual(len({x['target'] for x in rows}), len(rows))
        self.assertEqual(len(steps), len(rows))
        self.assertTrue(all('uses' in step and 'run' not in step for step in steps))
        for row, entry in zip(rows, publications):
            self.assertEqual(entry['files'], 'release/' + row['file'])
            self.assertEqual(entry['loaders'], row['loader'])
            self.assertEqual(entry['game-versions'], row['minecraft'])
            self.assertEqual(entry['java'], row['java'])
            self.assertEqual(entry['version'], '${{ inputs.tag }}+' + row['target'])
            self.assertEqual(entry['modrinth-id'], self.plan['modrinth_id'])
            self.assertEqual(entry['curseforge-id'], self.plan['curseforge_id'])
            self.assertEqual(entry['version-type'], self.plan['channel'])
            if entry['loaders'] == 'fabric':
                self.assertEqual(entry['modrinth-dependencies'], 'fabric-api(required)')
                self.assertEqual(entry['curseforge-dependencies'], '306612(required)')
            else:
                self.assertNotIn('modrinth-dependencies', entry)
                self.assertNotIn('curseforge-dependencies', entry)

    def test_configurable_order_and_channel_without_delays(self):
        import shutil
        with tempfile.TemporaryDirectory() as temp:
            root = Path(temp)
            shutil.copytree(release_plan.ROOT / 'build-config', root / 'build-config')
            policy = root / 'build-config/publication.properties'
            original = policy.read_text()
            policy.write_text(original + '\npublication.loader_order=fabric,forge,neoforge\n')
            with self.assertRaises(ValueError):
                release_plan.load_plan(root)
            lines = [line for line in original.splitlines() if not line.startswith((
                'publication.loader_order=', 'publication.version_type='))]
            policy.write_text('\n'.join(lines + [
                'publication.loader_order=fabric,forge,neoforge',
                'publication.version_type=beta']) + '\n')
            plan = release_plan.load_plan(root)
            groups = ['fabric', 'forge', 'neoforge']
            actual = [row['loader'] for row in plan['targets']]
            self.assertEqual(actual, sorted(actual, key=groups.index))
            steps = release_plan.action(plan)['runs']['steps']
            self.assertTrue(all(step['with']['version-type'] == 'beta' for step in steps if 'uses' in step))
            self.assertEqual(len(steps), len(plan['targets']))
            self.assertTrue(all('uses' in step and 'run' not in step for step in steps))

    def test_tag_matches_exact_version(self):
        release_plan.validate_tag(self.plan, self.plan['version'])
        with self.assertRaises(ValueError):
            release_plan.validate_tag(self.plan, 'v' + self.plan['version'])

    def test_audit_hash_coverage_and_tampering(self):
        with tempfile.TemporaryDirectory() as temp:
            directory = Path(temp)
            records = []
            for row in self.plan['targets']:
                data = row['target'].encode()
                (directory / row['file']).write_bytes(data)
                records.append({'target': row['target'], 'file': row['file'], 'sha256': hashlib.sha256(data).hexdigest(), 'errors': []})
            report = {'commit': 'abc', 'unexpected_jars': [], 'artifacts': records}
            manifest = release_plan.verify_report(self.plan, directory, report, 'abc')
            self.assertEqual(len(manifest['artifacts']), len(self.plan['targets']))
            for key, value in [('commit', 'other'), ('unexpected_jars', ['extra.jar']), ('artifacts', records[:-1])]:
                invalid = copy.deepcopy(report)
                invalid[key] = value
                with self.assertRaises(ValueError):
                    release_plan.verify_report(self.plan, directory, invalid, 'abc')
            invalid = copy.deepcopy(report)
            invalid['artifacts'][0]['errors'] = ['audit failed']
            with self.assertRaises(ValueError):
                release_plan.verify_report(self.plan, directory, invalid, 'abc')
            extra = directory / 'extra.jar'
            extra.write_bytes(b'extra')
            with self.assertRaises(ValueError):
                release_plan.verify_report(self.plan, directory, report, 'abc')
            extra.unlink()
            (directory / records[0]['file']).write_bytes(b'tampered')
            with self.assertRaises(ValueError):
                release_plan.verify_report(self.plan, directory, report, 'abc')


if __name__ == '__main__':
    unittest.main()
