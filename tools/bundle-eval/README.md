# Bundle transfer evaluations

Generate **login, settings and onboarding** screens from each shipped bundle, then
check the actual generated pages and review their style fidelity. This is separate
from the existing Kotlin token tests: equal token values do not prove useful AI output.

## Prepare a run (no model calls)

From the repo root, with Python 3:

```sh
python3 tools/bundle-eval/evaluate.py prepare build/bundle-eval/my-run
# Or a smaller matrix:
python3 tools/bundle-eval/evaluate.py prepare build/bundle-eval/pilot \
  --styles glassmorphism neo-brutalism --cases login
```

Each case gets a full copy of the **built bundle**, exact prompt, bundle SHA-256,
file hashes, version, and generation status. The run records the source commit and
whether the source tree was dirty. New runs refuse to overwrite existing evidence.

## Generate

### Codex CLI

Requires a signed-in Codex CLI. Model calls consume the account's normal usage.

```sh
python3 tools/bundle-eval/evaluate.py generate build/bundle-eval/my-run --jobs 2
```

Uses fresh ephemeral sessions, the CLI default model, workspace-write sandboxing,
and no personal configuration/plugins, so unrelated project context is not supplied.
The exact model may not be exposed in CLI events; in that case the record explicitly
says so. The local CLI on the initial run had a bubblewrap `mountinfo` failure; those
cases are infrastructure failures, not judgments about bundle quality. The runner
stops launching cases after detecting that failure; it does not disable the sandbox.

`--codex /path/to/codex` and `--timeout 600` are supported. Only pending cases are
submitted. Completed or failed samples are never silently regenerated. Create a
new run for a retry. Timeout, missing output and process failure are explicit states;
they cannot be reported as successful pages.

### Native agents

Give each fresh agent only the case's `prompt.txt` and the prepared `project/` path.
Do not fork prior generation history. Let it write only inside that project and
exclude browser-test feedback. When it has finished, record the actual agent ID:

```sh
python3 tools/bundle-eval/evaluate.py record \
  build/bundle-eval/my-run/glassmorphism/login --agent-id ACTUAL_AGENT_ID
```

This is how the first local evaluation was executed after the CLI sandbox issue.
Native agents share filesystem access; the prompt boundary is not OS isolation.
Bundle hashes are checked, but this is not a blinded scientific benchmark.

### Another model or external tool

Use the same snapshot and prompt; place output files in a separate directory.
Then import them without replacing the supplied bundle:

```sh
python3 tools/bundle-eval/evaluate.py import \
  build/bundle-eval/my-run/glassmorphism/login /path/to/model-output \
  --label 'Provider / exact model version'
```

The label is recorded as user-supplied, not independently verified. Keep a new run
per model or repeat. No private API keys or account configuration go in this repo.

## Check in headless Chrome

Needs Node.js, Playwright and Chrome (`CHROME_PATH` can override the binary).
Install Playwright in your tooling environment, or set `NODE_PATH` to an existing
package installation. The test uses the system Chrome, so it needs no Playwright
browser download. No Android emulator or Robolectric is involved.

```sh
python3 tools/bundle-eval/evaluate.py check build/bundle-eval/my-run
```

The checker serves each candidate on loopback, blocks external resource requests,
checks required screen interactions, captures mobile/desktop in normal/reduced
motion, and writes `browser.json` with individual assertions and limitations.
It does not fix the generated pages. Generation and bundle hashes guard against
quietly changing a candidate before checking it.

## Measure contrast

```sh
python3 tools/bundle-eval/evaluate.py contrast build/bundle-eval/my-run
```

Renders each generated screen at 390×844 with reduced motion, hides the text, and scores every
text element against the pixels behind it (WCAG ratio, 10th percentile per text box). Results
go to `contrast.json` and the report. It found the glass contrast flaw the browser checks
missed. Low values are leads for review: a ring or stroke crossing a text box can pull one down.

## View and review

```sh
python3 tools/bundle-eval/evaluate.py report build/bundle-eval/my-run
python3 -m http.server 8767 --bind 127.0.0.1 --directory build/bundle-eval
```

Open `http://localhost:8767/my-run/`. The gallery links candidates, screenshots,
style references and prompts. Follow [REVIEW.md](REVIEW.md) and add a `review.json`
per case, then regenerate the report. A browser pass stays distinct from visual
acceptance. Do not publish the gallery as a proof claim until reviewed.

Runs live in ignored `build/`: candidate code, bundle snapshots, screenshots,
JSON results, and CLI logs. Logs may contain prompts and model output; review them
before sharing. Checked-in findings should record coverage and limits explicitly.

## Test the harness

```sh
python3 -m unittest discover -s tools/bundle-eval -p 'test_*.py'
```

Future benchmarking should add no-bundle controls, multiple seeds/samples, exact
model-version capture, independent reviewers, and native Compose generation.

### Clipped-text screening

The browser report includes a `clipped text` check for partly visible text extending
more than 2px beyond its nearest overflow-hiding ancestor. Font ink metrics avoid
mistaking tightly set headline line boxes for clipped glyphs. Ellipsis truncation
is deliberately flagged for review; it is not automatically a design defect.

Entirely masked text, 1px accessibility helpers and text beneath currently running
animations are exempt. The checker assumes fully masked text is intentional; it
cannot infer author intent. The animation exemption also covers non-spatial
animations, so reduced-motion captures are not a guaranteed fallback when those
animations keep running. This is a screening heuristic, not proof that all text is
visible; keep reviewing screenshots and interactive states.
