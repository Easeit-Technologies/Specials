# 002 · Glassmorphism: app shell, glass engine, first bundle

- **Date:** 2026-09-29
- **Branch:** `feature/glassmorphism` (merged)
- **Commits:**
  - `1fd056d` Glassmorphism lesson and app shell
  - `79a1b01` Glassmorphism AI bundle and build tooling
- **Status:** done. The user tested it on device: "I have tested and it is good."

## What was done

- **App shell:**
  - Dark-first theme.
  - Home catalogue.
  - `SpecialApp.kt` navigation with SharedTransitionLayout: the tile morphs into the lesson,
    with the corner radius carried by the `Destination` enum.
- **Shared code:**
  - `core/motion`: `LocalMotionScale` slow motion, `motionSpring`/`motionTween`,
    `rememberMotionClock`, and `MotionCurve` drawing.
  - `core/lesson`: the lesson tabs.
- **Glass backdrop engine** (`styles/glass/Backdrop.kt`, `GlassNode`): GraphicsLayer recording,
  plus a blur + saturation RenderEffect per pane.
- **Glass lesson:**
  - A showcase screen.
  - Tune, with a "trap" setting.
  - Anatomy, which shows the pane's layers.
  - Motion.
- **The first bundle format** (`bundles/glassmorphism/`):
  - SKILL.md, DTCG tokens.json, motion.json;
  - components docs, anti-patterns, checklist;
  - Compose sources referenced from `app/`;
  - web CSS, React and example.html.
- **Tooling:**
  - `tools/bundle-build/build.py`: flattens Compose into `com.example.ui.<pkg>`, generates
    adapters, zips.
  - `render-reference.sh`: headless Chrome renders the reference.
- **Token test:** Kotlin tokens must equal tokens.json/motion.json.

## Problems and fixes

- Robolectric/Roborazzi screenshot tests stalled downloading at about 12 KB/s and hung the
  Gradle daemon. Removed them; references come from headless Chrome instead.

## Left open / next

Neo-brutalism → [003](003-neo-brutalism.md).
