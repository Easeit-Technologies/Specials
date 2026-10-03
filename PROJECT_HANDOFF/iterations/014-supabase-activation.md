# 014 · Supabase activation (website accounts)

- **Date:** 2026-10-01
- **Branch(es):** Android master (handoff only); website main
- **Commits:** website and Android handoff checkpoints for this iteration
- **Status:** done (accounts live; website deploys from GitHub Actions)

## Goal

The user reconnected their own Supabase account and asked to verify access to project
`nbeplophztgvxhsbhmar` and to Cloudflare, then authorized the remote setup.

## What was done

- Verified read-only: the Supabase MCP shows one organization ("Daniel's Org") with one
  project, **Special** (`nbeplophztgvxhsbhmar`, eu-west-1, Postgres 17, healthy, empty).
  Cloudflare MCP shows the single Worker `special-web`.
- Applied website migration `20261001181148_special_accounts` (profiles, saved_styles,
  seven owner-only RLS policies, minimal grants, timestamp trigger).
- Ran the RLS verification on the real project inside a rolled-back transaction: passed.
  Afterwards 0 users/rows remained; security and performance advisors were clean.
- Built the website with the public URL and publishable key (git-ignored
  `.env.production`); check, nine unit tests and build pass. Not yet deployed.
- Full detail: `../special_web/PROJECT_HANDOFF/iterations/004-supabase-activation.md`.

## Decisions

- Apply the declarative schema verbatim as the first migration, since the project was
  empty, and keep the applied SQL in `supabase/migrations/`.
- Use the `sb_publishable_` key, not the legacy anon JWT; never read secret keys.

## Problems and fixes

- The Supabase MCP cannot change Auth settings, and the built-in browser's Supabase
  dashboard session is signed out → the owner must sign in or set the URLs.
- The current Cloudflare connector has no deploy tools and wrangler is not installed →
  redeploy waits on a deploy path chosen by the owner.

## Verification

Remote: migration list, policy/grant/row counts, rolled-back RLS test, advisors.
Local: `npm run check`, `npm test`, `npm run build`. No Android code changed, so no
Gradle run. No real sign-up or live account page exercised yet.

## Left open / next

- Auth Site URL `https://special-web.olaoluwa-special.workers.dev` and redirect
  `…/account/callback/**` (plus `http://127.0.0.1:4321/account/callback/**`).
- Restore a deploy path, redeploy, run a real account round trip.
- 2026-10-03: owner chose Supabase's built-in sender for now (it only reaches team
  addresses and is rate-limited). Custom domain plus custom SMTP before public accounts.
  Cloudflare connector rechecked: still no deploy tools.
- 2026-10-03: special_web gained a `develop` branch and a build-and-deploy workflow
  (verify on develop/PRs, deploy on `main` with pinned wrangler). Needs the owner's
  Cloudflare token secret and a push. The owner will test accounts themselves.
- 2026-10-03: owner merged PR #1; develop, PR and main runs all succeeded and the site
  deployed. The owner signed up, confirmed and used their account (1 user, 1 profile).
  One advisor warning remains: leaked password protection disabled (owner's choice).
