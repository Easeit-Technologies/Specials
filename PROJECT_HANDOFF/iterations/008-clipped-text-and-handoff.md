# 008 · Clipped-text check, bento margins, project handoff

- **Date:** 2026-10-01
- **Branch:** `master`
- **Commits:** `8f1c4c4` handoff docs; `13ad6a7` Bento margin fix; `b39efd8` checker and calibration
- **Status:** completed

## Goal

1. Fix the bento numbers that still clipped in the confirmation run, and teach the checker to
   catch clipped text automatically. Until now only visual review caught it.
2. The user's request, made part-way through: "create a folder in the root directory called
   PROJECT_HANDOFF … to document the goals and every iteration … so that if i am moving to a new
   chat, there are docs to reference … Also update the claude.md or Agent.md to check the
   handoff and to update also".

## What was done

- **Bento 0.1.3 (committed):**
  - `margin: 0` on `.label` and `.value` in `bento.css`. Generated pages used `<p>` and `<h2>`,
    and their default margins pushed values out of 1×1 tiles.
  - Verified on a copy of the failing screen: no tile text overflows.
- **Clipped-text check (committed)** in `browser_check.cjs`, inside `inspect()`:
  - Compares each text range's rect against its nearest `overflow: hidden/clip` ancestor and
    reports anything more than 2px outside.
  - Skips currently animating ancestor chains (including non-spatial animations) and ancestors 2px or smaller (visually-hidden
    text).
  - New fixture `fixtures/clips-text/` and `test_clipped_text_fails`.
- **Handoff:**
  - `PROJECT_HANDOFF/` (this folder).
  - `AGENTS.md` (canonical rules; Codex reads it too).
  - `CLAUDE.md` (imports AGENTS.md).
  - `tools/handoff_status.sh` (live repo state).
  - The no-attribution rule moved from machine-local memory into the repo, so it travels.

## Verification completed

- Sequential calibration of 30 completed archived outputs: **23 passed, 7 failed**;
  five cases flagged clipping/ellipsis. Historical failures are retained as evidence.
- Reviewed every mobile reduced-motion screenshot and selected affected desktop captures.
- Original files hashed before/after each case: all unchanged. One incomplete generation
  excluded. Interrupted shell batches resumed from saved results; no browser timeouts.
- Added a positive fixture for tight headline line boxes, entirely masked text and 1px
  accessibility helpers, alongside the negative clipping fixture.
- **13 harness tests passed**; **53 Android unit tests passed** with
  `./gradlew :app:testDebugUnitTest --offline`. No emulator or Robolectric.
- Results and limitations: [evaluation report](../../docs/evals/2026-10-01/README.md) and
  [case-level evidence](../../docs/evals/2026-10-01/clipped-text-calibration.json).
- Local full captures and logs remain in `build/clipped-text-verification/`.
- No bundle files changed in this continuation; Bento 0.1.3 was already committed.

## Left open / next

- Fresh Bento 0.1.3 generation to independently confirm the margin fix.
- Investigate the archived Bento settings initialization toggle transition through bundle
  guidance; do not repair generated candidates.
- Full second-model matrix and Compose generation evaluation.
- Push `master` only after user approval; this continuation did not push.

## Limits

Ellipsis is deliberately flagged for review. Entirely hidden text and active animation
chains are exempt; only the nearest overflow-hiding ancestor is measured. Even reduced-motion
runs may skip text under non-spatial animations, so passing does not establish complete
visual correctness. No unexpected clipping flags were found in the reviewed captures.
