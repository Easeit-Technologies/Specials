# 009 · Bento settings restoration and second full web matrix

- **Date:** 2026-10-01
- **Who:** user + current assistant and independent generation agents
- **Branch:** `master`
- **Commits:** `17454bc` · Protect restored controls and tile content; accompanying handoff closure commit
- **Status:** done

## Goal

Finish fresh Bento confirmation and the settings initialization follow-up, then
complete the interrupted second full 18-case web evaluation and document the work.

## What was done

- Recovered ten existing first outputs: six already recorded, four still pending in
  metadata. Preserved the four files with explicit unavailable agent provenance.
- Generated the eight missing cases with fresh independent agents, reading only
  their prepared prompts and bundle snapshots. No test feedback or candidate repairs.
- Completed sequential browser checks, contrast screening and all four screenshots
  per case: **16 browser passes, 2 Bento clipping failures; 14 visual acceptances,
  4 needs-work reviews**. Supplemental third-step screenshots reviewed too.
- Confirmed Bento 0.1.3 onboarding fails because its phone workspace label collapses.
- Finished the pending Bento restoration recipe and regression, then advanced to
  **0.1.5** with protected label height and text-first decoration budgeting. Compose
  measurement guidance mirrors the web rule; numeric tokens and springs unchanged.
- Re-rendered and inspected Bento reference; rebuilt Bento and Glass archives.
- Corrected Glass's stale checklist opacity values to 100/90/86 and clarified intro
  contrast, advancing Glass to **0.1.5**. Visual code and reference unchanged.
- Fresh Bento 0.1.5 onboarding clears text-clipping checks, but its final live status
  omits the required `ready` message. First output retained as failed, not repaired.
- Fresh Glass 0.1.5 login passes browser/contrast checks and visual review.
- Saved detailed results, prompts, candidate source, hashes, per-case reviews and
  screenshot derivatives in `docs/evals/2026-10-01/second-web-matrix/`.

## Decisions

- Restoration is initialization, not press feedback; suppress initial transitions
  including pseudo-elements, retaining normal user feedback.
- Text gets tile height before optional decoration; labels never vertically shrink.
- Recover interrupted output without invented provenance. Exact model versions
  remain unavailable, so a second full run is not a controlled model ranking.
- Real decisions copied to `../05-decisions.md`.

## Problems and fixes

- Bento login/onboarding clip phone tile text → source label protection and layout
  guidance. Settings also truncates its phone motion label despite browser pass;
  recorded separately as a visual miss.
- Glass login subtitle measures 4.02:1 → found conflicting old opacity guidance in
  the checklist and aligned it with shipped tokens. Fresh confirmation passes.
- Kinetic normal mobile full-page screenshot catches an entrance restart on resize
  → supplementary stable viewport capture confirms settled text. Checker and
  candidate unchanged; report explains capture limits.
- Bulk harness invocation interrupted → reran all 13 tests in short batches.

## Verification

- **13 harness tests pass**, with logs in the durable report.
- **53 Android unit tests pass**, `:app:testDebugUnitTest --offline` after final edits.
- Settings regression passes normal/reduced motion; tile regression retains 14px
  label height and proves prior shrink behavior fails its fixture.
- All **21** candidate and snapshot hashes unchanged after review. All ten recovered
  original outputs independently match before/after hashes.
- All **84** original captures inspected (72 matrix + 12 confirmations). No emulator,
  Robolectric, dependencies, generated candidate repairs or push.
- Complete runnable snapshots/PNGs remain in ignored `build/bundle-eval/`; archived
  JPEGs and unchanged source are durable evidence, not standalone live demos.

## Left open / next

No implementation work remains open for this iteration. Follow-ups are explicitly
backlog work: repeat Bento compact layouts and contract checks with multiple samples,
run controlled comparisons with exact model IDs/no-bundle controls, and assess
native Compose generation. A failed preserved sample is an evaluation finding,
not an unfinished browser run. Push remains unauthorized.
