# 013 · Cloudflare hosting and local account code

- **Date:** 2026-10-01
- **Branch(es):** Android master; website main
- **Commits:** website `e08b819` implementation; accompanying handoff checkpoints
- **Status:** done (hosting live; account code prepared locally)

## Goal

User authorized Cloudflare setup followed by accounts, documentation and subagents.
Later correction: Supabase must remain local until reconnecting their own account.

## What was done and decisions

Initialized workers.dev and deployed the static website at
https://special-web.olaoluwa-special.workers.dev/. Six account routes cover signup,
signin, recovery/reset, callback and dashboard, with profile editing and a saved-style
library. PKCE callbacks preserve concurrent flow verifiers and scrub URLs; verified
identity and owner policies protect private data. Signup names are presentation only.
Pinned SDK, declarative schema and deployment helpers are in the website repository.

Supabase MCP currently exposes an unrelated organization, without expected project
nbeplophztgvxhsbhmar. No remote project/schema/Auth/user changes. Public forms remain
comingsoon/disabled without account configuration. Three agents prepared UI/client/schema;
root integrated, tested, deployed and reviewed. No Git push or paid service activation.

Detailed actions: sibling special_web/PROJECT_HANDOFF/operations/2026-10-01-cloudflare-accounts.md.

## Verification

Website type check: 36 files, zero diagnostics. Build: 17 HTML pages. Nine unit tests,
32 live desktop/phone route checks, seven interaction groups, six live ZIP hashes,
custom 404, sitemap and headers pass. Eight mocked account flow groups pass without
Supabase requests. Actual schema/policies/grants executed in isolated PostgreSQL WASM
with simulated Auth: one test passes. Screenshots reviewed; evidence saved in web handoff.
Actual Supabase Auth, email, PostgREST and migration application remain pending.
Android/bundles unchanged; previous offline test checkpoint retained. No emulator/Robolectric.

## Left open / next

Reconnect/verify owner's project, reconcile/generate a narrow migration, then apply
schema and configure Auth/email/redirects only when authorized. Test real users and
redeploy with public environment settings. Custom domain, automated builds, Android
accounts, payments and AI are separate later work. Existing evaluator cache remains
untracked. Upload credentials removed; temporary fixture servers stopped.
