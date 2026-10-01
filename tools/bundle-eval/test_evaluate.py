import importlib.util
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch

spec = importlib.util.spec_from_file_location('evaluate', Path(__file__).with_name('evaluate.py'))
evaluate = importlib.util.module_from_spec(spec)
spec.loader.exec_module(evaluate)


class EvaluationTests(unittest.TestCase):
    def test_prompts_have_all_contract_hooks(self):
        expected = {'login': ['login-form','email','password','submit','status'],
                    'settings': ['notifications','reduced-motion','save','status'],
                    'onboarding': ['step-title','next','back','status']}
        for case in evaluate.CASES:
            prompt = evaluate.prompt_for('Example style', case)
            for hook in expected[case['id']]:
                self.assertIn(f'data-testid="{hook}"', prompt)
            self.assertIn('Do not alter anything in bundle/', prompt)

    def test_failed_process_is_not_generated_when_file_exists(self):
        with tempfile.TemporaryDirectory() as temporary:
            folder = Path(temporary)
            project = folder / 'project'
            (project / 'bundle').mkdir(parents=True)
            (project / 'index.html').write_text('<html>partial</html>')
            (folder / 'prompt.txt').write_text('test')
            (folder / 'case.json').write_text(json.dumps({'bundle_files': {}}))
            self.assertFalse(evaluate.generate_one(folder, '/bin/false', 5))
            self.assertEqual(json.loads((folder / 'generation.json').read_text())['status'], 'failed')

    def test_timeout_records_partial_output_without_claiming_success(self):
        with tempfile.TemporaryDirectory() as temporary:
            folder = Path(temporary)
            (folder / 'project/bundle').mkdir(parents=True)
            (folder / 'prompt.txt').write_text('test')
            (folder / 'case.json').write_text(json.dumps({'bundle_files': {}}))
            executable = folder / 'fake'
            executable.write_text('#!/bin/sh\nsleep 10\n')
            executable.chmod(0o755)
            self.assertFalse(evaluate.generate_one(folder, str(executable), .1))
            self.assertEqual(json.loads((folder / 'generation.json').read_text())['status'], 'timeout')

    def test_report_escapes_model_review_text_and_keeps_unreviewed_separate(self):
        with tempfile.TemporaryDirectory() as temporary:
            run = Path(temporary)
            folder = run / 'glassmorphism/login'
            folder.mkdir(parents=True)
            (run / 'run.json').write_text(json.dumps({'created_at':'test','provider':'test','source_commit':'abc'}))
            (folder / 'case.json').write_text(json.dumps({'style':'glassmorphism','style_name':'Glass','id':'login','bundle_version':'0.1'}))
            (folder / 'generation.json').write_text(json.dumps({'status':'failed'}))
            evaluate.report(run)
            summary = json.loads((run / 'summary.json').read_text())
            self.assertEqual(summary['cases'][0]['visual_review'], 'unreviewed')
            (folder / 'review.json').write_text(json.dumps({'status':'needs-work','notes':'<script>alert(1)</script>'}))
            evaluate.report(run)
            self.assertNotIn('<script>alert', (run / 'index.html').read_text())
            self.assertIn('&lt;script&gt;', (run / 'index.html').read_text())


if __name__ == '__main__':
    unittest.main()
