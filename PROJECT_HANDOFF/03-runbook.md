# Runbook

## Environment

| Need | Notes |
|---|---|
| JDK 25 | Android Studio's bundled JBR works. **This machine:** `export JAVA_HOME=/snap/android-studio/244/jbr` |
| Android SDK | path in `local.properties` (gitignored, per machine). **This machine:** `/home/olaoluwa/Android/Sdk` |
| Python 3 | needed by the app build (bundle assets) and all tools. PIL is used by the image scripts |
| Node.js + Playwright | for the evaluation tools only. **This machine:** `export NODE_PATH=/home/olaoluwa/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules` |
| Google Chrome | headless rendering and checks. `CHROME_PATH` overrides `/usr/bin/google-chrome` |

**Network:** this machine's connection was very slow (about 12 KB/s), so everything ran with
`--offline` and no new dependencies were added. On a faster machine you can drop
`--offline`. That would also make Robolectric/Roborazzi screenshot tests and Android lint
possible; neither is cached here.

**Testing policy:** don't use an emulator or Robolectric for now (user's decision). The user
tests on a phone, and generated web screens are checked in headless Chrome.

## App

```bash
./gradlew :app:compileDebugKotlin --offline              # compile
./gradlew :app:testDebugUnitTest --offline               # token tests + MotionMathTest
./gradlew :app:assembleDebug --offline                   # APK (runs android_assets.py)
```

## Bundles

```bash
node tools/bundle-build/check-settings-restore.cjs       # Bento initial state and feedback
node tools/bundle-build/check-tile-content.cjs           # Bento label height regression
python3 tools/bundle-build/build.py glassmorphism        # → build/bundles/glassmorphism-<version>.zip
tools/bundle-build/render-reference.sh glassmorphism     # re-render reference/showcase.png
python3 -m http.server 8765 --directory bundles          # preview web: /<id>/platforms/web/example.html
```

To prove a bundle's Compose code compiles on its own, copy
`build/bundles/<id>/platforms/compose/*.kt` into `app/src/main/java/com/example/ui/<pkg>/`,
compile, then **delete that folder**.

## Evaluation

```bash
python3 tools/bundle-eval/evaluate.py prepare build/bundle-eval/<run> [--styles …] [--cases …]
# generate: give each case's prompt.txt to a fresh agent that may only read prompt.txt and project/bundle/
python3 tools/bundle-eval/evaluate.py record build/bundle-eval/<run>/<style>/<case> --agent-id <id> --label "<model>"
python3 tools/bundle-eval/evaluate.py check build/bundle-eval/<run>       # browser checks
python3 tools/bundle-eval/evaluate.py contrast build/bundle-eval/<run>    # contrast audit
python3 tools/bundle-eval/evaluate.py report build/bundle-eval/<run>      # gallery: build/bundle-eval/<run>/index.html
python3 -m unittest discover -s tools/bundle-eval -p 'test_*.py'          # harness tests (needs NODE_PATH)
```

`build/` is gitignored. Copy any results worth keeping into `docs/evals/<date>/`.

## Handoff

```bash
tools/handoff_status.sh        # branch, uncommitted, unpushed, bundle versions, last iteration
git push origin master         # do this before switching machines
```
