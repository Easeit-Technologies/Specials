# 008 · Clipped-text check, bento margins, project handoff

- **Date:** 2026-10-01
- **Branch:** `master`
- **Commits:** the handoff docs; the rest is uncommitted (see the status file)
- **Status:** in progress

## Goal

1. Fix the bento numbers that still clipped in the confirmation run, and teach the checker to
   catch clipped text automatically. Until now only visual review caught it.
2. The user's request, made part-way through: "create a folder in the root directory called
   PROJECT_HANDOFF … to document the goals and every iteration … so that if i am moving to a new
   chat, there are docs to reference … Also update the claude.md or Agent.md to check the
   handoff and to update also".

## What was done

- **Bento 0.1.3 (uncommitted):**
  - `margin: 0` on `.label` and `.value` in `bento.css`. Generated pages used `<p>` and `<h2>`,
    and their default margins pushed values out of 1×1 tiles.
  - Verified on a copy of the failing screen: no tile text overflows.
- **Clipped-text check (uncommitted)** in `browser_check.cjs`, inside `inspect()`:
  - Compares each text range's rect against its nearest `overflow: hidden/clip` ancestor and
    reports anything more than 2px outside.
  - Skips infinitely animating chains (marquees) and ancestors 2px or smaller (visually-hidden
    text).
  - New fixture `fixtures/clips-text/` and `test_clipped_text_fails`.
- **Handoff:**
  - `PROJECT_HANDOFF/` (this folder).
  - `AGENTS.md` (canonical rules; Codex reads it too).
  - `CLAUDE.md` (imports AGENTS.md).
  - `tools/handoff_status.sh` (live repo state).
  - The no-attribution rule moved from machine-local memory into the repo, so it travels.

## Left open / next

See "To finish iteration 008" in [../06-status-and-backlog.md](../06-status-and-backlog.md):

- calibrate the check;
- run the harness tests;
- re-render and rebuild bento;
- commit;
- update the eval report;
- push `master` (ask the user first).
