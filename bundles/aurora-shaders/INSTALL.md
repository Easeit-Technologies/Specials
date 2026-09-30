# Installing the Aurora shaders bundle

Put the bundle in your project, then point your AI tool at it.

## 1. Add the bundle to your project

Copy this whole folder to `design/aurora-shaders/` in your repository.

## 2. Connect your AI tool

| Tool | Do this |
|---|---|
| **Claude Code** | Copy the folder to `.claude/skills/aurora-shaders/` instead. `SKILL.md` is loaded automatically when you ask for shader or aurora UI. |
| **Claude (apps)** | Zip the folder and upload it under Settings → Capabilities → Skills. |
| **Cursor** | Copy `adapters/cursor/aurora-shaders.mdc` to `.cursor/rules/`. |
| **GitHub Copilot** | Append `adapters/copilot-instructions.md` to `.github/copilot-instructions.md`. |
| **Codex, Jules, other agents** | Append `adapters/AGENTS.md` to the `AGENTS.md` at your repo root. |
| **ChatGPT, Gemini, any chat** | Attach `SKILL.md`, `tokens.json`, `anti-patterns.md` and the `reference/` image to your message. |

## 3. Add the code for your platform

- **Android (Compose):** copy `platforms/compose/*.kt` into one package and rename the
  `package com.example.ui.shader` line to yours. Requires minSdk 31; the AGSL shaders run on
  Android 13 (API 33) and newer, and the built-in fallbacks run on 31–32. The reference screen
  also needs `androidx.compose.material:material-icons-core`. No other dependencies.
- **Web:** copy `platforms/web/shader.js` and `aurora-shaders.css` (and `Shader.tsx` for React).
  `example.html` is the reference screen, built from those files; open it directly, no server needed.
  Without WebGL it falls back to CSS gradients automatically.

## 4. Ask for UI

> Build a music player screen in the aurora shaders style.

Name the style and the screen. You don't need to describe the look;
the bundle already does that.
