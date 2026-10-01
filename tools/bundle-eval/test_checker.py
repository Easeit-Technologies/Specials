"""The browser checker must fail broken pages and pass a correct one.

Runs only where Node, Playwright and Chrome are available (see README), and copies
each fixture to a temporary folder so results never land in the repository.
"""
import json
import os
import shutil
import subprocess
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
CHROME = os.environ.get('CHROME_PATH', '/usr/bin/google-chrome')


def playwright_available():
    if not shutil.which('node') or not Path(CHROME).exists():
        return False
    return subprocess.run(['node', '-e', "require('playwright')"], capture_output=True).returncode == 0


@unittest.skipUnless(playwright_available(), 'needs node, Playwright (NODE_PATH) and Chrome')
class CheckerFixtures(unittest.TestCase):
    def run_fixture(self, name):
        with tempfile.TemporaryDirectory() as tmp:
            case = Path(tmp) / name
            shutil.copytree(HERE / 'fixtures' / name, case)
            subprocess.run(['node', str(HERE / 'browser_check.cjs'), str(case)], capture_output=True, timeout=300)
            report = json.loads((case / 'browser.json').read_text())
            return report['status'], {c['name'].split(': ', 1)[1] for c in report['checks'] if not c['passed']}

    def test_reduced_motion_violation_fails(self):
        status, failed = self.run_fixture('ignores-reduced-motion')
        self.assertEqual(status, 'failed')
        self.assertIn('initial: reduced motion', failed)

    def test_login_that_accepts_anything_fails(self):
        status, failed = self.run_fixture('always-signs-in')
        self.assertEqual(status, 'failed')
        self.assertTrue({'blank submit rejected', 'invalid email rejected'} <= failed)

    def test_broken_back_button_fails(self):
        status, _ = self.run_fixture('back-does-nothing')
        self.assertEqual(status, 'failed')

    def test_reduce_motion_setting_that_changes_nothing_fails(self):
        status, failed = self.run_fixture('reduce-toggle-ignored')
        self.assertEqual(status, 'failed')
        self.assertIn('mobile-motion: enabled preference: reduced motion'.split(': ', 1)[1], failed)

    def test_page_that_scrolls_sideways_fails(self):
        status, failed = self.run_fixture('scrolls-sideways')
        self.assertEqual(status, 'failed')
        self.assertIn('horizontal overflow', failed)

    def test_clipped_text_fails(self):
        status, failed = self.run_fixture('clips-text')
        self.assertEqual(status, 'failed')
        self.assertIn('clipped text', failed)

    def test_intentional_text_masks_pass(self):
        status, failed = self.run_fixture('intentional-text-masks')
        self.assertEqual((status, failed), ('passed', set()))

    def test_correct_page_passes(self):
        status, failed = self.run_fixture('well-behaved')
        self.assertEqual((status, failed), ('passed', set()))


@unittest.skipUnless(playwright_available(), 'needs node, Playwright (NODE_PATH) and Chrome')
class ContrastAudit(unittest.TestCase):
    def audit(self, name):
        with tempfile.TemporaryDirectory() as tmp:
            case = Path(tmp) / name
            shutil.copytree(HERE / 'fixtures' / name, case)
            subprocess.run(['node', str(HERE / 'contrast_audit.cjs'), str(case)], capture_output=True, timeout=120, check=True)
            return json.loads((case / 'contrast.json').read_text())

    def test_pale_text_is_reported_and_dark_text_is_not(self):
        result = self.audit('low-contrast')
        self.assertEqual((result['measured'], result['below']), (2, 1))
        self.assertIn('Pale grey', result['lowest'][0]['text'])


if __name__ == '__main__':
    unittest.main()
