# 011 · Polished website milestone

- **Date:** 2026-10-01
- **Branch(es):** Android master; independent website main
- **Status:** done
- **Commits:** `4f9256b` website implementation in sibling special_web; accompanying main handoff commit

## Goal

The user accepted the recommended stack: “the best for now and not something simple”;
the website “needs to be catching.” Implement the first website milestone and document it.

## What was done

Established the independent special_web repository with Astro 7.3.5, TypeScript 6.0.3,
custom CSS and native animations. Built an expressive editorial home, six style cards
and detail pages, filterable catalogue, isolated original live demos, real versioned ZIP
downloads, guide, spring playground, responsive navigation and 404. Exported all six
current bundles, demos, references and checksum/token/motion metadata. Runtime/build
website needs no Android checkout after export. Self-hosted fonts include their license.

## Decisions

Approved stack and custom visual direction; local content, exact dependency pins and
native motion. Independent website Git repository. Bundle ownership remains Android.
Deployment/domain and backend work remain future phases; no push or publication.

## Problems and fixes

Phone decorative overflow corrected, asynchronous dialog cleanup check made reliable,
and small text contrast strengthened. Catalogue art is illustrative; live demos are
unmodified upstream showcase code.

## Verification

Astro check: 22 files, no errors/warnings/hints. Production build and four spring math
tests pass. Chrome checks ten routes at desktop/phone widths (20 checks), six archive
checksums, filters, preview focus/Escape/unloading, sizing/navigation and motion preferences;
seven interaction groups pass with no captured page/HTTP errors. Desktop/mobile screenshots
and all six demo previews reviewed. Targeted solid-background contrast audit passed for
home/guide/playground/Glass detail, excluding decorative elements; not a full WCAG audit.
Evidence and detailed runbook are in special_web/PROJECT_HANDOFF. No Android code or bundle
changes, so the existing offline test checkpoint was retained; no emulator/Robolectric.

## Left open / next

User design review, production domain/hosting and SITE_URL configuration, then publication
when requested. Website has no remote; Android master remains ahead of origin. Preserve
both repositories before switching machines. Accounts, payments and AI services remain
later phases. Existing evaluator __pycache__ is untracked and untouched.
