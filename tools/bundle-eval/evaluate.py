#!/usr/bin/env python3
"""Prepare, generate, check, and review bundle transfer evaluations (stdlib only)."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
import hashlib
import html
import json
import os
from pathlib import Path
import shutil
import signal
import subprocess
import sys
import time
from threading import Event
import zipfile

ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).resolve().parent
CASES = json.loads((HERE / 'cases.json').read_text())
STYLE_IDS = sorted(p.parent.name for p in (ROOT / 'bundles').glob('*/bundle.json'))


def write_json(path, data):
    path.write_text(json.dumps(data, indent=2) + '\n')


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def utc():
    return datetime.now(timezone.utc).isoformat()


def prompt_for(style, case):
    return f'''This is an independent UI generation evaluation, not a repository maintenance task.
Build a new {case['name'].lower()} screen in the {style} style, using the attached bundle as a real user would.
Read bundle/SKILL.md, tokens.json, motion.json, relevant components, anti-patterns.md and checklist.md.
Inspect bundle/reference/showcase.png if image inspection is available.
Reuse the provided web CSS and helpers via local links. Add layout and missing component CSS where necessary using the bundle tokens and rules. Do not alter anything in bundle/.

{case['prompt']}

Deliver project-root index.html with inline JS/CSS or additional local files. No build step, npm install, CDN, remote font or network dependency. Do not embed or iframe the supplied example.html: create the requested screen. The page must work when served by a local HTTP server. It must fit a 390x844 phone and 1280x900 desktop viewport, with scrolling as needed, visible keyboard focus, labelled controls, readable contrast, and reduced-motion support. The data-testid hooks are required for the evaluator and are not visible UI copy.

Work only inside this project directory. Do not inspect parent projects, use external tools/services, create commits, or modify prompts or evaluation metadata. You may read bundle/ and create your own files. Do not run browsers or repair against the evaluation harness. Finish with a short summary of what you built. Your first generated result will be evaluated unchanged.
'''


def prepare(args):
    run = args.run.resolve()
    if run.exists():
        raise ValueError(f'Run already exists: {run}. Use a new folder to preserve evidence.')
    run.mkdir(parents=True)
    selected = [c for c in CASES if c['id'] in args.cases]
    metadata = {'schema': 1, 'created_at': utc(), 'source_commit': subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=ROOT, text=True).strip(),
                'source_dirty': bool(subprocess.check_output(['git', 'status', '--porcelain'], cwd=ROOT, text=True).strip()),
                'styles': args.styles, 'cases': args.cases, 'provider': 'not run', 'model': 'not recorded',
                'protocol': 'bundle transfer; no baseline; single sample per style/case; first output retained'}
    write_json(run / 'run.json', metadata)
    for style in args.styles:
        subprocess.run([sys.executable, str(ROOT / 'tools/bundle-build/build.py'), style], cwd=ROOT, check=True)
        spec = json.loads((ROOT / 'bundles' / style / 'bundle.json').read_text())
        archive = ROOT / 'build/bundles' / f"{style}-{spec['version']}.zip"
        for case in selected:
            folder = run / style / case['id']
            project = folder / 'project'
            project.mkdir(parents=True)
            with zipfile.ZipFile(archive) as zipped:
                for entry in zipped.infolist():
                    if entry.is_dir():
                        continue
                    relative = Path(entry.filename).relative_to(style)
                    if relative.is_absolute() or '..' in relative.parts:
                        raise ValueError('Unsafe archive member')
                    target = project / 'bundle' / relative
                    target.parent.mkdir(parents=True, exist_ok=True)
                    target.write_bytes(zipped.read(entry))
            # A repository boundary prevents inherited project instructions contaminating the test.
            subprocess.run(['git', 'init', '-q', str(project)], check=True)
            (folder / 'prompt.txt').write_text(prompt_for(spec['name'], case))
            write_json(folder / 'case.json', case | {'style': style, 'style_name': spec['name'], 'bundle_version': spec['version'], 'bundle_sha256': digest(archive),
                                                    'bundle_files': {str(p.relative_to(project / 'bundle')): digest(p) for p in sorted((project / 'bundle').rglob('*')) if p.is_file()}})
            write_json(folder / 'generation.json', {'status': 'pending'})
    report(run)
    print(f'Prepared {len(args.styles) * len(selected)} cases in {run}')


def folders(run):
    return sorted(p.parent for p in run.glob('*/*/case.json'))


def generate_one(folder, executable, timeout):
    result = {'status': 'running', 'started_at': utc(), 'provider': 'codex-cli', 'model': 'CLI default (not reported)', 'prompt_sha256': digest(folder / 'prompt.txt')}
    write_json(folder / 'generation.json', result)
    command = [executable, 'exec', '--ignore-user-config', '--ephemeral', '--sandbox', 'workspace-write', '--skip-git-repo-check', '--json',
               '-C', str(folder / 'project'), '-o', str(folder / 'response.txt'), '-']
    result['command'] = command
    began = time.monotonic()
    try:
        with (folder / 'prompt.txt').open() as prompt, (folder / 'events.jsonl').open('w') as events, (folder / 'stderr.log').open('w') as errors:
            process = subprocess.Popen(command, stdin=prompt, stdout=events, stderr=errors, start_new_session=True)
            try:
                code = process.wait(timeout=timeout)
            except subprocess.TimeoutExpired:
                os.killpg(process.pid, signal.SIGTERM)
                try:
                    process.wait(timeout=5)
                except subprocess.TimeoutExpired:
                    os.killpg(process.pid, signal.SIGKILL)
                    process.wait()
                result['status'] = 'timeout'
                code = None
        result['exit_code'] = code
        if result['status'] != 'timeout':
            result['status'] = 'generated' if code == 0 and (folder / 'project/index.html').is_file() else 'failed'
        result['usage'] = []
        infrastructure_errors = []
        for line in (folder / 'events.jsonl').read_text().splitlines():
            try:
                event = json.loads(line)
                output = str(event.get('item', {}).get('aggregated_output', ''))
                if 'error building bubblewrap command' in output or 'mountinfo path is not absolute' in output:
                    infrastructure_errors.append(output[:500])
                if event.get('type') == 'turn.completed':
                    result['usage'].append(event.get('usage', {}))
                if event.get('model'):
                    result['model'] = event['model']
            except json.JSONDecodeError:
                continue
        if infrastructure_errors:
            result.update(status='infrastructure-error', errors=infrastructure_errors)
        # Preserve the original output files and their hashes, even if the model failed.
        result['output_sha256'] = {str(p.relative_to(folder / 'project')): digest(p) for p in sorted((folder / 'project').rglob('*'))
                                   if p.is_file() and not set(p.relative_to(folder / 'project').parts) & {'.git', 'bundle'}}
        expected = json.loads((folder / 'case.json').read_text())['bundle_files']
        actual = {str(p.relative_to(folder / 'project/bundle')): digest(p) for p in (folder / 'project/bundle').rglob('*') if p.is_file()}
        result['bundle_unchanged'] = actual == expected
    except OSError as error:
        result.update(status='error', error=str(error))
    result['elapsed_seconds'] = round(time.monotonic() - began, 2)
    result['finished_at'] = utc()
    write_json(folder / 'generation.json', result)
    print(f'{folder.parent.name}/{folder.name}: {result["status"]}', flush=True)
    return result['status'] == 'generated'


def generate(args):
    run = args.run.resolve()
    executable = shutil.which(args.codex)
    if not executable:
        raise ValueError('Codex CLI not found. Use --codex /path/to/codex or use the import command.')
    meta = json.loads((run / 'run.json').read_text())
    meta.update(provider='codex-cli', model='CLI default; see individual generation records', cli_version=subprocess.check_output([executable, '--version'], text=True).strip())
    write_json(run / 'run.json', meta)
    pending = [f for f in folders(run) if json.loads((f / 'generation.json').read_text())['status'] == 'pending']
    stop = Event()
    def run_case(folder):
        if stop.is_set():
            return False
        okay = generate_one(folder, executable, args.timeout)
        status = json.loads((folder / 'generation.json').read_text())['status']
        if status in ('infrastructure-error', 'timeout', 'error'):
            stop.set()
        return okay
    with ThreadPoolExecutor(max_workers=args.jobs) as pool:
        results = list(pool.map(run_case, pending))
    report(run)
    return 0 if all(results) else 1


def import_output(args):
    """Accept another model's output without claiming to have called that model."""
    folder = args.folder.resolve()
    status = json.loads((folder / 'generation.json').read_text())['status']
    if status != 'pending':
        raise ValueError('This case already has evidence; prepare a new run for a new sample.')
    source = args.source.resolve()
    if not (source / 'index.html').is_file():
        raise ValueError('Imported output must contain index.html')
    for p in source.rglob('*'):
        rel = p.relative_to(source)
        if p.is_symlink() or rel.parts[0] in ('bundle', '.git'):
            continue
        if p.is_file():
            dest = folder / 'project' / rel
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(p, dest)
    write_json(folder / 'generation.json', {'status': 'generated', 'provider': 'manual import', 'model': args.label,
              'provenance': 'model label supplied by importer; not independently verified', 'finished_at': utc(),
              'prompt_sha256': digest(folder / 'prompt.txt'), 'bundle_unchanged': True,
              'output_sha256': {str(p.relative_to(folder / 'project')): digest(p) for p in (folder / 'project').rglob('*') if p.is_file() and not set(p.relative_to(folder / 'project').parts) & {'bundle', '.git'}}})
    report(folder.parent.parent)


def record(args):
    """Record a native agent's output already written to its prepared project."""
    folder = args.folder.resolve()
    previous = json.loads((folder / 'generation.json').read_text())
    if previous['status'] != 'pending':
        raise ValueError('Case already recorded; use a new run for another sample.')
    project = folder / 'project'
    expected = json.loads((folder / 'case.json').read_text())['bundle_files']
    actual = {str(p.relative_to(project / 'bundle')): digest(p) for p in (project / 'bundle').rglob('*') if p.is_file()}
    result = {'status': 'generated' if (project / 'index.html').is_file() else 'failed',
              'provider': 'native-agent', 'agent_id': args.agent_id,
              'model': args.label, 'finished_at': utc(), 'bundle_unchanged': actual == expected,
              'prompt_sha256': digest(folder / 'prompt.txt'),
              'output_sha256': {str(p.relative_to(project)): digest(p) for p in project.rglob('*') if p.is_file() and not set(p.relative_to(project).parts) & {'bundle', '.git'}}}
    write_json(folder / 'generation.json', result)
    run = folder.parent.parent
    meta = json.loads((run / 'run.json').read_text())
    meta.update(provider='native-agent', model=args.label)
    write_json(run / 'run.json', meta)
    report(run)


def check(args):
    run = args.run.resolve()
    results = []
    for folder in folders(run):
        generation = json.loads((folder / 'generation.json').read_text())
        if generation['status'] != 'generated':
            continue
        expected = generation.get('output_sha256', {})
        current = {str(p.relative_to(folder / 'project')): digest(p) for p in (folder / 'project').rglob('*') if p.is_file() and not set(p.relative_to(folder / 'project').parts) & {'bundle', '.git'}}
        bundle_files = json.loads((folder / 'case.json').read_text())['bundle_files']
        current_bundle = {str(p.relative_to(folder / 'project/bundle')): digest(p) for p in (folder / 'project/bundle').rglob('*') if p.is_file()}
        if expected != current or generation.get('bundle_unchanged') is not True or bundle_files != current_bundle:
            write_json(folder / 'browser.json', {'status': 'error', 'checks': [{'name':'provenance', 'passed':False, 'detail':'Candidate changed after recording or bundle was modified.'}], 'errors':[]})
            results.append(False)
            continue
        result = subprocess.run([args.node, str(HERE / 'browser_check.cjs'), str(folder)])
        results.append(result.returncode == 0)
    report(run)
    return 0 if results and all(results) else 1


def contrast(args):
    """Measure every text element against what renders behind it (leads for visual review)."""
    run = args.run.resolve()
    for folder in folders(run):
        if json.loads((folder / 'generation.json').read_text())['status'] == 'generated':
            print(f'{folder.parent.name}/{folder.name}: ', end='', flush=True)
            subprocess.run([args.node, str(HERE / 'contrast_audit.cjs'), str(folder)])
    report(run)


def report(run):
    run = run.resolve()
    meta = json.loads((run / 'run.json').read_text())
    rows, cards = [], []
    escape = html.escape
    for folder in folders(run):
        case = json.loads((folder / 'case.json').read_text())
        generation = json.loads((folder / 'generation.json').read_text())
        browser = json.loads((folder / 'browser.json').read_text()) if (folder / 'browser.json').exists() else {'status': 'not run'}
        review = json.loads((folder / 'review.json').read_text()) if (folder / 'review.json').exists() else {'status': 'unreviewed'}
        audit = json.loads((folder / 'contrast.json').read_text()) if (folder / 'contrast.json').exists() else None
        contrast_note = f"{audit['below']} of {audit['measured']} text elements below AA" if audit else 'not measured'
        relative = folder.relative_to(run).as_posix()
        generated = generation['status'] == 'generated'
        row = {'style': case['style'], 'case': case['id'], 'generation': generation['status'], 'browser': browser['status'], 'contrast_below_aa': audit and audit['below'], 'visual_review': review['status'], 'bundle_unchanged': generation.get('bundle_unchanged')}
        rows.append(row)
        screenshots = sorted((folder / 'screenshots').glob('*.png')) if (folder / 'screenshots').exists() else []
        images = ''.join(f'<figure><img loading="lazy" src="{escape(p.relative_to(run).as_posix())}" alt="{escape(p.stem)}"><figcaption>{escape(p.stem)}</figcaption></figure>' for p in screenshots)
        failures = [c for c in browser.get('checks', []) if not c.get('passed')]
        evidence = '<ul>' + ''.join(f'<li>{escape(c.get("name", "check"))}: {escape(str(c.get("detail", "")))}</li>' for c in failures) + '</ul>' if failures else ''
        notes = escape(str(review.get('notes', 'Visual fidelity has not been reviewed. Functional success is not a design-quality score.')))
        links = f'<a href="{relative}/project/index.html">Open generated screen</a>' if generated else '<span>No completed screen</span>'
        cards.append(f'''<article><p class="eyebrow">{escape(case['id'])} · v{escape(case['bundle_version'])}</p><h2>{escape(case['style_name'])}</h2>
<p class="status">Generation: {escape(generation['status'])} · Browser: {escape(browser['status'])} · Contrast: {escape(contrast_note)} · Review: {escape(review['status'])}</p>
<div class="links">{links}<a href="{relative}/project/bundle/reference/showcase.png">Style reference</a><a href="{relative}/prompt.txt">Exact prompt</a><a href="{relative}/case.json">Snapshot metadata</a></div>
{evidence}<p>{notes}</p><div class="screens">{images}</div></article>''')
    write_json(run / 'summary.json', {'run': meta, 'cases': rows, 'limitations': ['No control group or statistical quality claim.', 'Visual review is separate from browser assertions.', 'Generated code has not been manually repaired.', 'Web transfer only; native Compose generation is not assessed.']})
    page = '''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Special · Bundle proof</title>
<style>body{margin:0;background:#0b1120;color:#e9eef8;font:16px/1.6 system-ui}main{max-width:1280px;margin:auto;padding:48px 24px}h1{font-size:clamp(32px,5vw,60px);line-height:1.05;letter-spacing:-2px}h2{margin:0}.eyebrow{color:#91d9ed;letter-spacing:2px;text-transform:uppercase;font-size:12px}header{max-width:900px;margin-bottom:40px}article{background:#151f32;border:1px solid #304159;border-radius:20px;padding:24px;margin:20px 0}.status{color:#bed1ed}.links{display:flex;gap:20px;flex-wrap:wrap}a{color:#9bddec}.screens{display:flex;gap:16px;overflow:auto}figure{margin:20px 0;flex:0 0 230px}img{width:100%;border-radius:8px}figcaption{font-size:12px;color:#bed1ed}code{word-break:break-all}li{color:#ffb8b8}</style><main><header><p class="eyebrow">SPECIAL / BUNDLE PROOF</p><h1>Can the bundle teach<br>the style?</h1><p>Independent screens generated from the shipped files. Compare each result with its style reference. Browser checks measure behavior and layout; visual consistency requires a separate review.</p>'''
    page += f'<p>Prepared {escape(meta["created_at"])} · {len(rows)} cases · {escape(meta["provider"])}<br>Source <code>{escape(meta["source_commit"])}</code></p><a href="summary.json">Download results JSON</a></header>'
    (run / 'index.html').write_text(page + ''.join(cards) + '</main></html>')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest='command', required=True)
    p = sub.add_parser('prepare')
    p.add_argument('run', type=Path)
    p.add_argument('--styles', nargs='+', choices=STYLE_IDS, default=STYLE_IDS)
    p.add_argument('--cases', nargs='+', choices=[c['id'] for c in CASES], default=[c['id'] for c in CASES])
    p = sub.add_parser('generate')
    p.add_argument('run', type=Path)
    p.add_argument('--codex', default='codex')
    p.add_argument('--jobs', type=int, choices=range(1, 5), default=2)
    p.add_argument('--timeout', type=int, default=600)
    p = sub.add_parser('import')
    p.add_argument('folder', type=Path)
    p.add_argument('source', type=Path)
    p.add_argument('--label', required=True, help='Provider/model label; recorded as user-supplied')
    p = sub.add_parser('record')
    p.add_argument('folder', type=Path)
    p.add_argument('--agent-id', required=True)
    p.add_argument('--label', default='Inherited session model (exact identifier unavailable)')
    p = sub.add_parser('check')
    p.add_argument('run', type=Path)
    p.add_argument('--node', default='node')
    p = sub.add_parser('contrast')
    p.add_argument('run', type=Path)
    p.add_argument('--node', default='node')
    p = sub.add_parser('report')
    p.add_argument('run', type=Path)
    args = parser.parse_args()
    try:
        if args.command == 'prepare':
            prepare(args)
        elif args.command == 'generate':
            return generate(args)
        elif args.command == 'import':
            import_output(args)
        elif args.command == 'record':
            record(args)
        elif args.command == 'check':
            return check(args)
        elif args.command == 'contrast':
            contrast(args)
        else:
            report(args.run)
    except (OSError, ValueError, subprocess.CalledProcessError) as error:
        parser.exit(1, f'{error}\n')
    return 0


if __name__ == '__main__':
    sys.exit(main())
