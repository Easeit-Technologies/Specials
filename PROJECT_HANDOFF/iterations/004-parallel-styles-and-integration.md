# 004 · Four styles in parallel; integration; master

- **Date:** 2026-09-30
- **Branches:**
  - one per style: `feature/kinetic-type`, `feature/aurora-shaders`, `feature/claymorphism`,
    `feature/bento-motion`
  - integration: `feature/styles-03-06`
  - all merged to `master`
- **Commits:**
  - Kinetic type: `e392ff9`, `25c44da`
  - Aurora shaders: `61a0bd0`, `35f6183` (fix), `2158ed8`
  - Claymorphism: `6ae80cb`, `fcb6d0f`
  - Bento motion: `3304fb2`, `55fe258`
  - Merges: `6bba09a`, `2cd39ae`, `945fbac`
  - Catalogue wiring: `8ad2be0`, `696610e`, `7e099c1`
  - `eb9c497`: stop tracking `.idea`
- **Status:** done

## What was done

- **Four sub-agents, one per style**, each in its own git worktree. Each built the lesson, its
  tile and its bundle. The lead integrated the shared files (`SpecialApp.kt`, `HomeScreen.kt`).
- **Kinetic type:** letter masks, rolls, odometer numbers, scramble, and a marquee.
- **Aurora shaders:**
  - AGSL aurora, holo card and glow on API 33+, with gradient or bitmap fallbacks.
  - A follow-up fix made the veil stronger, the holo text readable and the fallback calmer.
- **Claymorphism:** puffy pastel clay, coloured shadows, and squash and stretch.
- **Bento motion:** span-packed grid, wave entrance, expand-in-place and reflow.
- **Repo housekeeping (user requests):**
  - "remove the worktrees and merge into master"
  - "Add the .idea files to gitignore since they arent to be committed"

## Problems and fixes

- **Agents hit the account's usage limit** mid-run. They were resumed with their context
  intact, and their files on disk survived.
- **The user's staged `.idea` files blocked non-fast-forward merges.** Integration happened in a
  separate worktree, then `.idea` was untracked.

## Verification

- The app compiles offline.
- All token tests pass.
- Each bundle's flattened Compose sources compile on their own.
- The user reviewed the result: "Loos really good."

## Left open / next

- The user asked how to test the web. Answer: `python3 -m http.server 8765 --directory bundles`.
- Next → [005](005-bundle-sharing-and-eval-start.md).
