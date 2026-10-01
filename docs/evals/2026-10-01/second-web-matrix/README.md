# Second full web matrix · 2026-10-01

Iteration 009 completed the interrupted 18-case run: six styles × login, settings,
onboarding. **16 browser passes, 2 clipping failures; 14 visually accepted, 4 need
work.** Every case has a separate visual review. Two cases have contrast leads.
Generated candidates were never repaired.

## Results

| Style / snapshot version | Browser pass | Visual accepted | Findings |
|---|---:|---:|---|
| Aurora shaders 0.1.1 | 3/3 | 3/3 | Dark panels and holographic card transfer well |
| Bento motion 0.1.4 | 1/3 | 0/3 | Login and onboarding clip text on phones; settings truncates its motion label |
| Claymorphism 0.1.2 | 3/3 | 3/3 | Soft surfaces, nested shadows and responsive layouts transfer well |
| Glassmorphism 0.1.4 | 3/3 | 2/3 | Login subtitle measures 4.02:1 against a 4.5:1 requirement |
| Kinetic type 0.1.2 | 3/3 | 3/3 | Normal mobile onboarding capture catches a resize-triggered entrance; stable viewport confirms settled text |
| Neo-brutalism 0.1.1 | 3/3 | 3/3 | Borders, hard shadows and interaction states transfer well |

Bento onboarding also has a 2.46:1 contrast lead on cropped night-tile supporting
copy. Its clipping makes the pixel estimate less reliable; the clipping itself is
visible and independently fails browser checks. No other matrix text boxes were
flagged by contrast screening.

## Bundle changes and fresh confirmations

- **Bento 0.1.5:** retains the pending 0.1.4 settings-restoration attribute and recipe.
  Initialization suppresses transitions, including pseudo-elements; normal user
  feedback remains. Labels now keep their 14px line height. Tile docs budget text
  and gaps before art, including equivalent Compose measurement guidance. Numeric
  tokens and springs are unchanged. The reference was re-rendered and inspected.
- **Glass 0.1.5:** corrects stale checklist opacity values from 100/72/48 to
  100/90/86, matching Kotlin, tokens, CSS and SKILL.md; clarifies that the bare
  backdrop intro must use secondary text without additional opacity reduction.
  This is a documentation correction; visual code and reference are unchanged.

| Separate confirmation | Browser | Visual / interpretation |
|---|---|---|
| Bento 0.1.3 onboarding | Failed | Mobile workspace label collapses vertically; failed historical confirmation retained |
| Bento 0.1.5 onboarding | Failed | Text clipping checks pass in all four variants, but final live status omits the prompt-required `ready` message; needs work |
| Glass 0.1.5 login | Passed | All four captures reviewed; accepted; all 12 measured text boxes pass contrast screening |

The Bento 0.1.5 contrast lead is disabled Back at 2.56:1, which is exempt from active
control contrast requirements. Its compact artwork becomes a small dash; labels
remain readable. The completion-message miss is a generated prompt-contract miss,
not a reason to repair the screen or change style tokens. These single fresh samples
support specific fixes, not a claim that either bundle now always succeeds.

## Evidence and verification

Each run directory contains run metadata and summary. Each case contains the exact
prompt, bundle file hashes, generation record, detailed browser/contrast reports,
visual scores/notes, unchanged candidate source, and JPEG derivatives of all four
mobile/desktop × normal/reduced-motion captures. Original PNGs and complete runnable
bundle snapshots remain in `build/bundle-eval/<run>/`; archived candidate source
needs that original snapshot to run. Browser reports reference those original PNG
paths. This archive is evidence, not a self-contained live demo.

`preservation.json` records post-review candidate and bundle hash checks for all
**21 cases**. Four interrupted outputs were recovered without changing their code;
their original agent identity and completion status could not be independently
verified and are explicitly recorded as unavailable. Six prior outputs retained
their existing agent records; eight missing cases and two fresh confirmations used
fresh independent agents. New agent records use the canonical IDs supplied by this
session's generation service. No test feedback was supplied to generators.

All 72 matrix captures and the 12 confirmation captures were inspected, with
supplemental third-step onboarding captures. `kinetic-stable-motion.png` confirms
settled mobile typography after fixing viewport height before capture; no candidate
or checker was changed to obtain it. Static inspection and scripted contracts do
not establish a full accessibility, zoom or temporal motion audit.

- **13 harness tests pass**, completed in short batches after a bulk invocation was
  interrupted. Full logs are included.
- **53 Android unit tests pass** using `:app:testDebugUnitTest --offline`.
- `node tools/bundle-build/check-settings-restore.cjs` passes normal/reduced motion.
- `node tools/bundle-build/check-tile-content.cjs` protects label height and proves
  the previous shrink behavior fails its fixture.
- Bento and Glass bundles rebuilt. No dependency, emulator or Robolectric added.

This is web transfer evidence with one sample per case, different historical
bundle versions, no no-bundle control and no independently verified exact model
identifier. It completes a second full generation run, not a controlled model
ranking or proof that two distinct model versions were used. Native Compose
generation remains a separate backlog task.
