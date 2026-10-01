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
- Previously identified bundle defects have patches; archived samples retain their failures.
  Fresh Bento 0.1.3 generation and the settings initialization transition remain follow-ups.
- Motion Playground v1: a spring tuner (presets read from the style constants), a bezier editor
  with a spring comparison, and code export for Compose, CSS, SwiftUI and JSON.
- 53 unit tests pass. The app builds offline.

## Iteration 008 completed

- Bento **0.1.3** margin reset: `13ad6a7` (already committed before continuation).
- Clipped-text checker, positive/negative fixtures and calibration report: `b39efd8`.
- All **30 completed archived outputs** checked sequentially on copies: **23 pass,
  7 fail**; five cases flag clipping/ellipsis. Remaining assertions concern historical
  Back/reduced-motion issues, including the Bento settings initialization transition.
- All original files unchanged by before/after hash checks. All 30 mobile reduced-motion
  captures reviewed, plus selected affected desktop captures. No browser timeouts.
- **13 harness tests and 53 offline Android unit tests pass.** No emulator/Robolectric.
- Durable evidence: `docs/evals/2026-10-01/clipped-text-calibration.json` and its README.
  Local full reports/captures: `build/clipped-text-verification/`.
- No implementation work remains open for this iteration. No push is authorized.

## Backlog (suggested order)

1. **Push `master` to `origin`.** `origin/master` stops at `eb9c497` (2026-09-30); everything
   from the bundle sharing onward is local only. Needed before working from another machine.
2. **Evaluation follow-up:** generate fresh Bento 0.1.3 onboarding; investigate the archived
   Bento settings toggle transition at initialization through bundle guidance, preserving
   generated candidates. Then evaluate the **full matrix with a second model**.
   Only Claude has done all 18 screens.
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
