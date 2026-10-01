# Architecture

## Repository

```
app/                          Android app (Kotlin, Jetpack Compose, minSdk 31, package com.easit.special)
  core/motion/                  Motion.kt: LocalMotionScale (slow-mo), motionSpring/motionTween, rememberMotionClock
                                MotionCurve.kt: sample() a spec, draw its curve with a playhead
  core/lesson/                  LessonTab (Tune · Anatomy · Motion), LessonSpeeds, speedLabel
  home/HomeScreen.kt            catalogue: one tile per style, each drawn in its own style
  SpecialApp.kt                 navigation: Destination enum (carries each tile's corner radius),
                                SharedTransitionLayout + AnimatedContent, tile → lesson shared bounds
  styles/<style>/               the style's reference implementation (what its bundle ships)
    <Style>Tokens.kt              colours, a <Style>Style data class + Local<Style>Style, spacing, motion, type
    <Style>Components.kt          reusable components
    <Style>Choreography.kt        entrance animation
    <Style>Showcase.kt            the reference screen
    <Style>Tile.kt                home catalogue tile (glass and brutal tiles live in HomeScreen.kt)
    lesson/                       <Style>LessonScreen + its Tune/Anatomy/Motion views
  bundles/BundleScreen.kt       in-app bundle browser: preview files, copy SKILL.md, share the zip
  playground/                   Motion Playground: SpringTab, EasingTab, ExportTab, MotionMath, MotionExport
  ui/theme/                     dark-first Material theme
  src/test/                     token tests (one per style) + DesignTokens helper + MotionMathTest
bundles/<id>/                 AI bundle source (ids: glassmorphism, neo-brutalism, kinetic-type,
                              aurora-shaders, claymorphism, bento-motion)
  bundle.json                   id, version, compose sources (copied from app/), targetPackage
  SKILL.md                      entry point (Claude skill frontmatter)
  tokens.json · motion.json     W3C design tokens + motion spec (mirrored by Kotlin; tests enforce)
  components/*.md · anti-patterns.md · checklist.md · INSTALL.md
  platforms/web/                CSS, React (.tsx), example.html (the web reference screen)
  reference/showcase.png        rendered from example.html
tools/bundle-build/
  build.py <id>                 assemble build/bundles/<id>/ + zip; flattens Compose sources into one package;
                                generates adapters (AGENTS.md, Cursor .mdc, Copilot)
  render-reference.sh <id>      headless Chrome → bundles/<id>/reference/showcase.png (reduced motion)
  android_assets.py             runs at app build: packs every bundle zip into APK assets
tools/bundle-eval/            bundle transfer evaluation (see its README)
  evaluate.py                   prepare · generate (Codex CLI) · record · import · check · contrast · report
  browser_check.cjs             Playwright + system Chrome: interaction contract, layout, focus, reduced motion,
                                clipped text (WIP), errors; phone + desktop × motion + reduced
  contrast_audit.cjs            per-text WCAG ratio against what actually renders behind it
  fixtures/                     pages that must fail (and one that must pass): guards the checker
docs/evals/<date>/            evaluation reports with comparison images
supabase/                     placeholder for the backend (not started)
PROJECT_HANDOFF/              this folder
```

## Key mechanisms

- **Bundles stay identical to the app.**
  - Each style's `*TokensTest` compares the Kotlin tokens with `tokens.json`/`motion.json`.
    Bundle files are a declared Gradle test input, so any bundle edit reruns the tests.
  - `build.py` copies the bundle's Compose code straight from `app/`.
  - The APK packages the zips at build time (`android_assets.py`, which needs `python3`).
- **Slow motion:** all motion reads `LocalMotionScale` through `motionSpring`, `motionTween` and
  `rememberMotionClock`, so a lesson can slow a whole screen down.
- **Reduced motion:** Compose snaps animations when the system animator scale is 0, and
  `rememberMotionClock` freezes. Each bundle's web CSS has a `prefers-reduced-motion` block.
- **Glass backdrop engine** (`styles/glass/Backdrop.kt`): the backdrop is recorded into a
  GraphicsLayer. Each pane replays it through a blur + saturation RenderEffect, clipped to its
  shape, then paints shade, frost, sheen, grain and edge. Nested panes become fills, never glass on glass.
- **Shader style:** AGSL RuntimeShader on API 33+, and gradient or bitmap fallbacks on 31–32.
  Every API 33 call is behind `@RequiresApi(33)` and a version check.
- **Nesting depth:** brutal and clay use a CompositionLocal, so nested blocks automatically
  cast half the shadow.

## Bundle versions (at iteration 008)

| Bundle | Version |
|---|---|
| glassmorphism | 0.1.4 |
| neo-brutalism | 0.1.1 |
| kinetic-type | 0.1.2 |
| aurora-shaders | 0.1.1 |
| claymorphism | 0.1.2 |
| bento-motion | 0.1.3 (uncommitted) |

`tools/handoff_status.sh` prints the live values.
