# Status and backlog

*Last updated 2026-10-01 (iteration 008). Run `tools/handoff_status.sh` for the live repo state.*

## Done

- Six style lessons, each with Tune, Anatomy and Motion tabs, plus a home catalogue with
  shared-element transitions.
- Six AI bundles with tokens, motion, docs, Compose and web code, and references. They are
  packaged into the APK and can be browsed, copied and shared from each lesson.
- Bundle build tooling and an evaluation harness:
  - browser checks;
  - contrast audit;
  - fixture-guarded checker;
  - 18-screen Claude matrix, plus a six-case comparison with another model.
- Every bundle flaw found by evaluation has been fixed.
- Motion Playground v1: a spring tuner (presets read from the style constants), a bezier editor
  with a spring comparison, and code export for Compose, CSS, SwiftUI and JSON.
- 53 unit tests pass. The app builds offline.

## In progress (uncommitted at the time of writing)

| Change | State |
|---|---|
| `bundles/bento-motion` → **0.1.3**: `margin: 0` on `.label` and `.value` (default `<p>`/`<h*>` margins pushed numbers out of 1×1 tiles) | Edited and checked on a copy of the failing screen; not yet re-rendered or committed |
| `tools/bundle-eval/browser_check.cjs`: new **clipped text** check (text cut off by an `overflow: hidden/clip` ancestor; skips looping marquees and ≤2px ancestors) | Written; **calibration across all generated screens was interrupted** |
| `tools/bundle-eval/fixtures/clips-text/` plus `test_clipped_text_fails` in `test_checker.py` | Written; harness tests not yet run (12 expected) |

### To finish iteration 008

1. Calibrate the clipped-text check. Run `node tools/bundle-eval/browser_check.cjs` (via
   `evaluate.py check`) on the runs in `build/bundle-eval/`:
   - It **must flag** the bento onboarding screens in `claude-pass` and `native-pass`, and
     `run-confirm` bento onboarding (numbers clipped).
   - It **must not flag** the clean screens.
   - The `build/bundle-eval` runs are local only. On another machine, regenerate them or skip
     calibration and rely on the fixtures.
2. Run the harness tests: `python3 -m unittest discover -s tools/bundle-eval -p 'test_*.py'`.
3. Bento 0.1.3:
   - `tools/bundle-build/render-reference.sh bento-motion`
   - `python3 tools/bundle-build/build.py bento-motion`
   - `./gradlew :app:testDebugUnitTest --offline`
4. Commit (two commits: the bento fix, then the checker), and add a line for each to
   `docs/evals/2026-10-01/README.md`.
5. Optionally confirm with a fresh bento onboarding generation.

## Backlog (suggested order)

1. **Push `master` to `origin`.** `origin/master` stops at `eb9c497` (2026-09-30); everything
   from the bundle sharing onward is local only. Needed before working from another machine.
2. **Second-model run of the full matrix.** Only Claude has done all 18 screens.
3. **Compose generation eval.** Does an AI produce good Compose from a bundle? So far only the web
   output has been evaluated.
4. **Website MVP** (separate repo, static): style catalogue, live web demos (the bundles'
   `example.html`), bundle downloads.
5. **Backend (Supabase):** accounts, bundle storage, and an AI proxy edge function. The
   Supabase and RevenueCat connectors need authorising in claude.ai connector settings first.
6. **AI features:** "describe it → generate the motion" in the playground, design critique,
   and a lesson tutor.
7. **Bundle delivery:** "send to desktop", and a CLI (`npx special add <style>`).
8. **More bundle platforms:** SwiftUI and Flutter code.
9. **Polish:** compress the reference PNGs (APK size); run Android lint once a faster network
   allows it.
10. **New styles** (ideas): skeuomorphic/tactile, Swiss/grid editorial, retro-futurist/Y2K,
    spatial/depth parallax.

## Known limits

- Evaluations use one sample per model per case. They find defects but don't measure rates.
- Never run on an emulator; the user tests on a phone.
- AGSL paths are only exercised on API 33+ devices.
