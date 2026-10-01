# Vision and goals

## What Special is

An Android app (Jetpack Compose) that **teaches app designers high-end UI styles and motion**.
Each style ships two ways:

1. **A live lesson in the app.** A real screen built in the style, plus three ways to take it
   apart:
   - **Tune:** live sliders, including one "trap" setting that teaches what not to do.
   - **Anatomy:** a style-specific explanation view.
   - **Motion:** slow motion and spring curves.
2. **An AI bundle.** Files a designer gives to an AI (Claude, Cursor, Copilot, ChatGPT…) so it
   generates *new* screens in exactly that style: `SKILL.md`, design tokens, motion spec, component
   docs, anti-patterns, a checklist, Compose and web code, and a reference screenshot.

**The bundle is the product.** The app proves the style works and teaches it; the bundle lets
people take the style into their own work and get consistent UI from AI.

## Who it's for

App and product designers, and designer-developers, who want polished, motion-rich UI and
want AI tools to produce it consistently.

## Product principles

- **Mobile is the core experience.** The website (planned) displays styles and distributes
  bundles; it doesn't need to replicate the app.
- **Extremely high visual and motion quality.** Every screen should be portfolio-grade.
- **Exactness over vibes.** Bundles carry exact tokens, ready-made components, explicit
  anti-patterns and reference screens, because that is what makes AI output consistent.
- **Proof, not claims.** Bundles are tested by having AIs generate screens from them, then
  checked automatically and reviewed visually (see `docs/evals/`).
- **Accessible by default.** WCAG AA contrast, reduced motion respected, 48dp touch targets.

## The six styles (all built)

| # | Style | Feel |
|---|---|---|
| 01 | Glassmorphism | Frosted panes over a living aurora |
| 02 | Neo-brutalism | Flat loud blocks, thick outlines, hard shadows, slap-down motion |
| 03 | Kinetic type | Editorial type that moves: letter masks, rolls, odometers, scramble |
| 04 | Aurora shaders | AGSL shader backdrops, holo card, glow (API 33+, with fallbacks) |
| 05 | Claymorphism | Puffy pastel clay, coloured shadows, squash and stretch |
| 06 | Bento motion | Span-packed grids, wave entrances, expand-in-place, reflow |

## Roadmap (from the original plan, in rough order)

1. ✅ Styles with lessons and bundles
2. ✅ In-app bundle browse, copy and share
3. ✅ Bundle evaluation ("does an AI reproduce the style?") — continuing
4. ✅ Motion Playground v1: spring tuner, bezier editor, code export
5. ⬜ Website: catalogue, live web demos, bundle downloads (separate repo, display-focused)
6. ⬜ Backend (Supabase): accounts, bundle storage, AI proxy (keys never ship in the app)
7. ⬜ AI features: describe an animation to generate it, design critique, "explain this", tutor
8. ⬜ Bundle delivery: "send to desktop", CLI (`npx special add <style>`), personalised bundle builder
9. ⬜ Monetisation (RevenueCat): premium bundles and AI usage
10. ⬜ More platforms in bundles: SwiftUI, Flutter

See [06-status-and-backlog.md](06-status-and-backlog.md) for the current priority order.
