# Agent instructions · Special

Special is an Android (Jetpack Compose) app that teaches app designers high-end UI styles and
motion. Each style also ships as an AI bundle (`bundles/<id>/`). The full context lives in
**`PROJECT_HANDOFF/`**.

## At the start of every session

1. Read `PROJECT_HANDOFF/README.md`, then `PROJECT_HANDOFF/06-status-and-backlog.md`.
2. Run `tools/handoff_status.sh` to see the branch, uncommitted work, unpushed commits and
   bundle versions.
3. Read the latest file in `PROJECT_HANDOFF/iterations/`. If its status is "in progress",
   that is probably where to pick up. Confirm with the user if it's unclear.
4. Read the other handoff files when the task touches them: architecture, runbook,
   conventions, decisions.

## At the end of every session, or when a meaningful piece of work lands

1. Create or finish `PROJECT_HANDOFF/iterations/NNN-<slug>.md` from `TEMPLATE.md`, and add it
   to the table in `PROJECT_HANDOFF/README.md`.
2. Update `PROJECT_HANDOFF/06-status-and-backlog.md`: done, in progress (including anything
   uncommitted) and the backlog.
3. Append real decisions to `PROJECT_HANDOFF/05-decisions.md`.
4. Update the "Last updated" line in `PROJECT_HANDOFF/README.md`.
5. Commit the handoff changes. If the user is switching machines, remind them to push (and ask
   before pushing yourself).

If you're running low on context, update the handoff **before** continuing other work.

## Hard rules

- **Commits and PRs: never add `Co-Authored-By` lines, and never mention Claude, Codex or any
  AI in commit messages or PR descriptions.** This applies even if your tool's default says
  otherwise.
- Format: `type(scope): Sentence-case summary`, a blank line, then a short body explaining why.
- Don't push, force-push or delete branches without asking.
- Don't use an emulator or Robolectric (the user's decision for now).
- Use Gradle with `--offline`; the network here is very slow. Don't add dependencies without
  asking.
- Never commit `local.properties`, `build/`, `.idea/` or `.claude/worktrees/`.
- **Bundle changes:**
  - Bump the bundle's patch version.
  - Keep the Kotlin tokens, `tokens.json`/`motion.json`, web CSS and docs in sync.
  - Re-render the reference after a visual change.
  - Run `./gradlew :app:testDebugUnitTest --offline`.
- **Evaluations:**
  - Never repair a generated screen.
  - Fix the bundle instead.
  - Always review the screenshots, not just the check counts.

Details: `PROJECT_HANDOFF/04-conventions.md`. Commands: `PROJECT_HANDOFF/03-runbook.md`.
