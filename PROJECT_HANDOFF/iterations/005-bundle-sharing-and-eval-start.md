# 005 · In-app bundle sharing; evaluation harness started (other model)

- **Date:** 2026-09-30
- **Who:** a different AI coding assistant (Codex), in a separate session
- **Commits:** `3953594` Browse, copy and share style bundles from lessons
- **Status:** done. Its evaluation work was handed over and continued in [006](006-first-evaluation.md).

## What was done

- `bundles/BundleScreen.kt`:
  - browse a bundle's files;
  - copy SKILL.md;
  - share the zip through a FileProvider (`res/xml/bundle_paths.xml`).
- Each lesson got a bundle button.
- `tools/bundle-build/android_assets.py`, hooked into `app/build.gradle.kts`, packs every
  bundle zip into the APK assets at build time.
- **Evaluation harness, first draft.** The other model started `tools/bundle-eval`:
  - prepare cases;
  - generate with the Codex CLI;
  - Playwright browser checks.
- The user pasted that session's log, asked what we thought, and said: "you take over. Proceed".
