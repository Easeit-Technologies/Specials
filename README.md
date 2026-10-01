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
  playground/          motion playground: tune springs and béziers, export Compose, CSS, SwiftUI, Flutter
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

## Get a bundle from the Android app

Open any lesson and tap the share icon beside Back to open **Get the bundle**.
Browse and preview the text files, copy `SKILL.md`, or use **Share ZIP** to send the
complete bundle to another app or your computer. Read `INSTALL.md` for setup.
The lesson stays open underneath, preserving your tuning when you return.

All six bundles work offline. Gradle runs `tools/bundle-build/android_assets.py`
before building the APK (Python 3 is required), so the included archives come from
the current bundle documents and Compose sources. Generated assets live under
`app/build/generated/bundleAssets`; don't edit or commit them. Sharing uses a
FileProvider restricted to the bundle cache folder and requires no storage permission.

## Test what AI builds from a bundle

The [bundle evaluation tools](tools/bundle-eval/README.md) prepare independent
login, settings, and onboarding prompts for all six styles. They retain generated
code and bundle hashes, run browser interaction/layout checks, and build a local
comparison gallery. Visual acceptance follows a separate [review rubric](tools/bundle-eval/REVIEW.md).
Findings from each run are kept in [`docs/evals/`](docs/evals/); the first is
[1 October 2026](docs/evals/2026-10-01/README.md).

```sh
python3 tools/bundle-eval/evaluate.py prepare build/bundle-eval/my-run
python3 tools/bundle-eval/evaluate.py generate build/bundle-eval/my-run
python3 tools/bundle-eval/evaluate.py check build/bundle-eval/my-run
python3 -m http.server 8767 --bind 127.0.0.1 --directory build/bundle-eval
```

Generation requires a signed-in Codex CLI (or output imported from another model).
Browser checks require Node.js, Playwright, and Chrome. Reports distinguish
infrastructure errors, generated output, browser failures, and unreviewed designs;
a passing token test or browser check alone is not proof of visual consistency.
