# Project handoff · Special

Start here when you pick the project up in a new chat, with a new AI tool, or on another
machine. Everything needed to understand the goals, the work so far and what comes next is in
this folder. It is committed to git, so **it only reaches another machine once you push**.

## Read in this order

| # | File | What it gives you |
|---|---|---|
| 1 | [06-status-and-backlog.md](06-status-and-backlog.md) | **Where things stand right now**: work in progress, uncommitted changes, what's next |
| 2 | [01-vision-and-goals.md](01-vision-and-goals.md) | What Special is, who it's for, what success looks like |
| 3 | [02-architecture.md](02-architecture.md) | How the repo, app, bundles and tools fit together |
| 4 | [03-runbook.md](03-runbook.md) | Environment setup and every command you'll need |
| 5 | [04-conventions.md](04-conventions.md) | Working rules: commits, branches, agents, bundles, evaluation |
| 6 | [05-decisions.md](05-decisions.md) | Why things are the way they are (decision log) |
| 7 | [07-website-preflight.md](07-website-preflight.md) | Website workspace and original stack proposal |
| 8 | [iterations/](iterations/) | What was done in each working session, in order |

To print the live state of the repo (branch, uncommitted work, unpushed commits, bundle
versions, latest iteration), run:

```bash
tools/handoff_status.sh
```

## Snapshot

*Last updated 2026-10-03, iteration 014 completed: website accounts live; special_web deploys main from GitHub Actions. Run the status script for the current HEAD.*

- **App:** six style lessons (glass, brutalism, kinetic type, aurora shaders, clay, bento), a
  home catalogue, an in-app bundle browser and share sheet, and Motion Playground v1.
  Builds offline, and 53 unit tests pass.
- **Bundles:** six AI bundles with Compose and web code and reference screenshots. All six
  were evaluated in two full 18-screen web runs. The second run has 16 browser passes and
  14 visual acceptances. Bento and Glass are 0.1.5; confirmations and limits are documented.
- **Website:** sibling `../special_web/` now has an Astro/TypeScript catalogue, six live
  showcase/detail pages, real bundle downloads, guide and spring playground. Its own
  handoff records setup and browser verification. Local preview: http://127.0.0.1:4321.
- **Hosting:** Cloudflare site deployed at https://special-web.olaoluwa-special.workers.dev/.
  Accounts are live on Supabase project `nbeplophztgvxhsbhmar` (owner-tested). Website work
  happens on `develop`; merging to `main` deploys through GitHub Actions.
- **Not yet:** custom domain, custom email (SMTP), AI features, payments. `origin/master` is behind
  (at `eb9c497`), so push before switching machines.

## Iterations

| # | Date | Iteration |
|---|---|---|
| 001 | 2026-09-29 | [Idea, scope and plan](iterations/001-ideation-and-plan.md) |
| 002 | 2026-09-29 | [Glassmorphism: app shell, glass engine, first bundle](iterations/002-glassmorphism.md) |
| 003 | 2026-09-29 | [Neo-brutalism](iterations/003-neo-brutalism.md) |
| 004 | 2026-09-30 | [Four styles in parallel; integration; master](iterations/004-parallel-styles-and-integration.md) |
| 005 | 2026-09-30 | [In-app bundle sharing; evaluation harness started (other model)](iterations/005-bundle-sharing-and-eval-start.md) |
| 006 | 2026-10-01 | [First bundle evaluation; checker calibrated; bundles 0.1.1](iterations/006-first-evaluation.md) |
| 007 | 2026-10-01 | [Full 18-screen matrix, contrast audit, Motion Playground v1](iterations/007-full-matrix-and-playground.md) |
| 008 | 2026-10-01 | [Clipped-text check, bento margins, this handoff (completed)](iterations/008-clipped-text-and-handoff.md) |
| 009 | 2026-10-01 | [Bento restoration and second full web matrix (completed)](iterations/009-bento-restoration-and-second-matrix.md) |
| 010 | 2026-10-01 | [Website handoff and stack proposal (planning completed)](iterations/010-website-preflight.md) |
| 011 | 2026-10-01 | [Polished website milestone (completed)](iterations/011-website-milestone.md) |
| 012 | 2026-10-01 | [Website IDE ignores and hosting guidance](iterations/012-web-ide-ignore.md) |
| 013 | 2026-10-01 | [Cloudflare hosting and local account code](iterations/013-cloudflare-and-local-accounts.md) |
| 014 | 2026-10-01 | [Supabase activation and website CI deploys](iterations/014-supabase-activation.md) |

## Keeping this folder useful

At the end of every working session (any AI tool, any person):

1. Add or finish an iteration file from [iterations/TEMPLATE.md](iterations/TEMPLATE.md),
   and add a row to the table above.
2. Update [06-status-and-backlog.md](06-status-and-backlog.md): the snapshot, the work in
   progress, and the backlog.
3. Add any real decision to [05-decisions.md](05-decisions.md).
4. Update the snapshot line at the top of this file.
5. Commit, and **push** if you'll continue on another machine.

The same rules are in [/AGENTS.md](../AGENTS.md), which every AI tool reads.
