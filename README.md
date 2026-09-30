# Special

Motion and style, taken apart. Special teaches app designers high-end UI styles.
Each style ships as a live Android lesson and as a **bundle**: files you give an AI
so it generates UI in exactly that style.

## Repository

```
app/                 Android app (Jetpack Compose, minSdk 31)
  core/motion/         slow-motion aware springs, motion clock, curve plotter
  core/lesson/         what every lesson shares: tabs (Tune, Anatomy, Motion), speeds
  styles/<style>/      the style's reference implementation (this is what bundles ship)
  styles/<style>/lesson/  the teaching layer: tune, anatomy, motion
bundles/<style>/     the AI bundle source: SKILL.md, tokens, motion, docs, web code
tools/bundle-build/  assembles a bundle into build/bundles/<style>-<version>.zip
supabase/            backend (auth, bundle storage, AI proxy); not started yet
```

A style's app code and its bundle live together on purpose. Each style has a
`*TokensTest` that fails if `tokens.json`/`motion.json` and the Kotlin tokens drift apart, and the bundle's
Compose files are copied straight from the app when the bundle is built.

## Styles

| # | Style | App lesson | Bundle |
|---|---|---|---|
| 01 | Glassmorphism | ✅ | ✅ Compose, Web |
| 02 | Neo-brutalism | ✅ | ✅ Compose, Web |
| 03 | Kinetic type | ✅ | ✅ Compose, Web |
| 04 | Aurora shaders | ✅ | ✅ Compose, Web (WebGL) |
| 05 | Claymorphism | ✅ | ✅ Compose, Web |
| 06 | Bento motion | ✅ | ✅ Compose, Web |

## Common tasks

```bash
# Unit tests (includes app ↔ bundle token consistency)
./gradlew :app:testDebugUnitTest

# Re-render a bundle's reference screenshot (headless Chrome)
tools/bundle-build/render-reference.sh neo-brutalism

# Build a bundle zip
python3 tools/bundle-build/build.py neo-brutalism
```

To preview the web half of a bundle, serve `bundles/` (for example
`python3 -m http.server 8765 --directory bundles`) and open
`/glassmorphism/platforms/web/example.html`.
