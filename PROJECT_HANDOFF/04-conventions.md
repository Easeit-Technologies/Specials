# Working conventions

These are the rules the user has set or confirmed. `/AGENTS.md` carries the short version.

## Git

- **Never add a Co-Authored-By trailer, and never mention Claude or any AI in commit messages
  or PR descriptions.** This is a standing instruction from the user.
- Commit messages: `type(scope): Sentence-case summary`, a blank line, then a short body
  explaining why. Types used: `feat`, `fix`, `test`, `docs`, `chore`.
- Work on `feature/<topic>` branches, then merge or fast-forward into `master`. Small fixes
  can go straight to `master` when the user has asked for that flow.
- Never commit `local.properties`, `build/`, `.idea/` (untracked since `eb9c497`) or
  `.claude/worktrees/`.
- If the user has staged changes of their own, don't sweep them into your commits. Commit
  only your own paths.

## Code

- Match the surrounding code: comment density, naming, KDoc tone.
- All motion goes through `core/motion` (`motionSpring`, `motionTween`, `rememberMotionClock`)
  so slow motion and reduced motion work everywhere.
- New styles follow the existing package shape (Tokens, Components, Choreography, Showcase,
  Tile, lesson/) and the three lesson tabs from `core/lesson`.
- Kotlin tokens must mirror `bundles/<id>/tokens.json` and `motion.json`; the token tests
  enforce it.

## Bundles

- **Any change to a bundle's files bumps its patch version** in `bundle.json`.
- Change the app, `tokens.json`/`motion.json`, the web CSS and the docs together.
- After a visual change, re-render the reference (`render-reference.sh`), rebuild
  (`build.py`) and run the token tests.
- When an evaluation finds a flaw, fix the bundle (rules, tokens, CSS), not the generated screen.

## Evaluation

- A generated screen is evaluated exactly as first produced. Never repair it; prepare a new run
  for a new sample.
- Generator agents read only `prompt.txt` and `project/bundle/`, and write only inside `project/`.
- Automated checks never stand in for visual review. Look at the screenshots.
- **Checker policy** (settled during calibration):
  - Reduced motion means no *movement* (transform, position, scrolling backgrounds) that loops
    or runs over 150 ms. Colour and opacity changes are allowed, and so is press or toggle
    feedback the checker itself caused.
  - Horizontal overflow fails only if the user can actually scroll sideways.
  - Layout is measured after entrance animations settle.
- When a checker change could hide a real failure, add a fixture page that must fail.

## Working with sub-agents

- Agents building code work in their own git worktree on their own branch. The lead
  integrates the shared files (`SpecialApp.kt`, `HomeScreen.kt`, `README.md`) unless the brief
  explicitly hands them over.
- Briefs are self-contained: setup (`local.properties`, `JAVA_HOME`, `--offline`), what to
  read, exact deliverables, how to verify, and the commit rules.
- Don't run `./gradlew --stop` while other agents may be building.
- Agents don't use the in-app browser pane. Headless Chrome from the CLI is fine.
- Scratch files go in a subfolder named after the task, because the scratchpad is shared.
- Several agents at once can hit the account's usage limit. On a 429, resume the same agent
  (it keeps its context); its files on disk survive.

## Handoff

Update `PROJECT_HANDOFF/` at the end of every session; see its README.
