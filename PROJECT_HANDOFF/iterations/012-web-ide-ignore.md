# 012 · Website IDE ignores and hosting guidance

- **Date:** 2026-10-01
- **Branch(es):** Android master; website main
- **Commits:** website `a0a0cef`; accompanying main handoff commit
- **Status:** done

## Goal and changes

User requested ignoring IDE files and guidance on the next phase, Supabase and Cloudflare.
Added .idea/ and *.iml to the independent website .gitignore. Android already ignores both.
No tracked IDE files in either repository. Local settings remain intact.

## Decisions and next

Recommend Cloudflare account setup now for Workers Static Assets hosting after design
review, production domain/SITE_URL configuration and deployment preparation. Supabase is
not required by the current static site; consider it for authentication and persistent
user data in a later scoped phase. Provider guidance checked against official docs.
These are recommendations; no service created, deployment or push performed.

## Verification

Website git check-ignore confirms both patterns; git diff --check passes. No runtime
changes or application tests required. Website handoff updated and committed.
