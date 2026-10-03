# Decision log

Newest last. Each entry gives the decision, why it was made, and where it's recorded.

| Date | Decision | Why |
|---|---|---|
| 2026-09-29 | **minSdk 31** (Android 12) | `RenderEffect` blur is available everywhere. AGSL shaders (API 33) get fallbacks |
| 2026-09-29 | **App and bundles in this repo; website in a separate repo later** | The bundle must match the app exactly, so they live together. The web only displays and distributes; it shares published files, not code. Compose for Web was rejected (canvas rendering hurts SEO, accessibility and load size) |
| 2026-09-29 | **The bundle is the product.** It carries exact tokens, components, anti-patterns and reference screens | AI output is only consistent when given hard values and ready components, not descriptions |
| 2026-09-29 | **Own glass backdrop engine** (GraphicsLayer + RenderEffect) instead of the Haze library | No new dependency on a slow network, and it's easy to teach in the lesson |
| 2026-09-29 | **Dark-first app theme** | Motion and light read best on a deep backdrop |
| 2026-09-29 | **Robolectric screenshot tests dropped** | Their runtime download (~360 MB) was infeasible at about 12 KB/s. Reference images are rendered from the web example in headless Chrome instead |
| 2026-09-30 | **No emulator or Robolectric testing for now** (user) | The user tests on device |
| 2026-09-30 | **Styles 03–06 built in parallel by agents in worktrees**, integrated on `feature/styles-03-06` | Speed (user request). Isolation avoids conflicts on shared files |
| 2026-09-30 | **`.idea/` untracked and ignored** (user) | Per-machine IDE state blocked merges |
| 2026-09-30 | **Bundles packaged into the APK at build time** (other model's session) | Offline browse and share. Requires `python3` at build |
| 2026-10-01 | **Evaluation method:** first output only, fixed `data-testid` hooks, automated checks plus separate visual review, contrast audit | Find real bundle flaws without fooling ourselves |
| 2026-10-01 | **Checker policy:** reduced motion = movement only; interaction feedback allowed; overflow = actually scrollable | Calibrated against false positives found on real screens, and guarded by fixtures |
| 2026-10-01 | **Glass recipe trades some vividness for readable text:** night shade under the frost, softer sheen, top veil, 90/86% text, small text only on panes | Our own reference failed WCAG AA (captions at 1.6:1) |
| 2026-10-01 | **Every bundle keeps `[hidden]` hidden**, and bento `.label`/`.value` reset margins | Generated pages hit both bugs |
| 2026-10-01 | **Motion Playground lives in the app** (from the catalogue), not as a separate app | Reuses the motion system and the style presets, which are read from the Kotlin constants so they can't drift |
| 2026-10-01 | **Handoff folder plus `AGENTS.md`** (canonical) **with `CLAUDE.md` importing it** | Continuity across chats, tools (Claude, Codex) and machines |
| 2026-10-01 | **Clipped text is a conservative screening check**, not automatic design rejection: ellipsis is flagged; tight headline line boxes use ink metrics; fully masked/helper text and text under active animations are exempt | Preserve real Bento and Kinetic regressions without false alarms; the documented exemptions make screenshot review necessary even when checks pass |
| 2026-10-01 | **Calibrate checker changes on copies, sequentially, with source hash checks** | Preserve first-output evidence and avoid contention-induced browser timeouts; resumable short batches retain completed work if a shell session ends |
| 2026-10-01 | **Settings restoration is initialization, not press feedback** | Bento suppresses transitions while restoring saved/OS values, including pseudo-elements; direct user feedback retains its existing springs |
| 2026-10-01 | **Text gets tile height before decoration; labels never vertically shrink** | Fresh Bento screenshots exposed collapsed labels and cropped support text; protect label height and budget optional art in CSS and Compose guidance |
| 2026-10-01 | **Recover interrupted outputs without invented provenance** | Four candidate files existed with pending records; preserve their first output and mark missing agent identity explicitly. Exact model identifiers remain unavailable, so the second matrix is transfer evidence rather than a controlled ranking |
| 2026-10-01 | **Website work proceeds in sibling `special_web` before Compose generation evaluation** (user direction) | The user created the dedicated folder and requested a pre-implementation handoff and stack proposal. Framework, language, dependencies and hosting remain pending approval |

## 2026-10-01 · Website stack and visual direction approved

The user accepted the recommended stack and emphasized a polished, catching site.
Use TypeScript + Astro static output, bespoke CSS, self-hosted Manrope, native browser
animations and typed/JSON local content. The independent sibling special_web repository
owns the website. Bundle source stays here; exported ZIPs, original demos, references and
checksum metadata make its deployed build independent of this checkout. Backend and
payments are later phases. Cloudflare static hosting remains proposed; publishing/domain
setup and pushes were not requested in this session.

## 2026-10-01 · Cloudflare setup and local-only Supabase accounts

User authorized Cloudflare setup, then account work and subagents. Deploy the static
website on Workers Static Assets with workers.dev and retain standalone bundle assets.
After the connected Supabase organization did not expose their expected project,
the user explicitly restricted Supabase work to local code until reconnecting their
own account. Prepare browser PKCE account flows, profiles and saved-style ownership
schema without remote mutations. No accounts are advertised as working until real
Auth/schema/email integration is verified. Public downloads remain open.

## 2026-10-01 · Supabase activation on the owner's project

The owner reconnected their own Supabase account; the MCP showed only project
`nbeplophztgvxhsbhmar` (Special) in "Daniel's Org", empty. With explicit authorization,
the declarative accounts schema was applied verbatim as the first migration and the
applied SQL kept in `special_web/supabase/migrations/`. The rollback-only RLS script ran
once on the empty project; it must not run against production once real users exist.
The site uses the `sb_publishable_` key only (no legacy anon JWT, no secret keys), set in
a git-ignored `.env.production`. Accounts are not advertised until Auth URLs, deployment,
a real-user round trip and custom SMTP are done.

## 2026-10-03 · Email delivery stays on Supabase's built-in sender for now

The owner chose Supabase's default sender over setting up custom SMTP now. It only
delivers to the organization's team addresses and is hourly rate-limited, so it covers the
owner's own account test, not public signups. Cloudflare Email Service SMTP needs a custom
sending domain on Cloudflare and the Workers Paid plan; revisit once a domain exists.

## 2026-10-03 · Website deploys from GitHub Actions on `main`

The owner wants a `develop` branch for everyday work and automatic deployment when the
release branch is pushed. special_web's release branch is `main`. One workflow verifies
develop and pull requests, and deploys only on `main` with a pinned wrangler; the
Cloudflare API token is the only secret, owned and added by the owner. Public build
settings (site URL, Supabase URL, publishable key) are committed in the workflow.
