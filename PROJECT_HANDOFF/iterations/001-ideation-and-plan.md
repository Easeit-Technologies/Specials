# 001 · Idea, scope and plan

- **Date:** 2026-09-29
- **Commits:** `f647364` project init (the user's Android Studio template)
- **Status:** done

## Goal

The user wanted an app with high-end animation and motion graphics: different screens in
different styles, teaching app designers to build them. It could also have a playground, AI
features and more.

## What was decided

- **Product shape:**
  - A catalogue of styles. Each style is a lesson: a showcase screen plus Tune, Anatomy and
    Motion tabs.
  - Later, a Motion Playground and AI features.
- **minSdk raised to 31.** The user agreed to bump the SDK, which gives RenderEffect blur.
- **Repos:** the user floated a web app. Agreed:
  - App and bundles share this repo.
  - The website will be a separate, display-focused static repo later.
  - Compose for Web was rejected.
- **Bundles became the core offer** (the user's idea). The user gets skill files and bundles to
  hand to an AI so it generates UI in the same style, consistently. The web displays styles;
  the mobile app is the core experience.
- **Order:** glassmorphism first, then the other styles. The user tests each on device
  before the next.
- **Commit rule (user):** "You can commit but dont add yourself as a collaborator or mention
  yourself in the commit message."

## Left open / next

Build glassmorphism → [002](002-glassmorphism.md).
