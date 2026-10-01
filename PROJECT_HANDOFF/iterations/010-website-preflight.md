# 010 · Website handoff and stack proposal

- **Date:** 2026-10-01
- **Branch:** `master` (handoff only)
- **Commits:** accompanying website preflight handoff commit
- **Status:** done (planning checkpoint; website implementation awaits user choices)

## Goal

The user added `special_web` and requested a handoff before starting, plus the
proposed programming language and other technology choices to approve or change.

## What was done

- Read the current handoff and inspected Git status and the website directory.
- Located the empty sibling `/home/olaoluwa/AndroidStudioProjects/special_web`;
  it has no repository, package manifest or existing framework.
- Saved a website starting brief at `special_web/PROJECT_HANDOFF/README.md`, and a
  versioned companion in `../07-website-preflight.md` within this handoff folder.
- Proposed TypeScript + Astro static output, custom CSS, CSS/native motion, local
  catalogue data, Node/npm tooling, browser verification and static hosting.
  All stack choices remain proposals, not accepted project decisions.
- Recorded first milestone, bundle export boundary, existing evidence and remaining
  roadmap work. Website implementation is now the requested next phase.

## Decisions

- Use the user's sibling `special_web` directory for the separate website codebase.
- Record technology proposals as pending until the user responds; no scaffold or
  dependency installation was performed.

## Verification

- Confirmed the website directory exists and was empty before documentation.
- Checked official Astro and Cloudflare static hosting docs for the proposal.
- Documentation only; no application or bundle files changed; no tests required.

## Left open / next

- User chooses stack, initial scope and visual direction.
- Then set up the independent website repository/tooling and build the first
  reviewable home/catalogue slice.
- The web brief is currently saved locally, not committed in a web repository;
  retain it when establishing that repository.
- No pushes, dependencies, repository initialization or deployment performed.
