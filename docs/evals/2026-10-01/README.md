# Bundle transfer evaluation · 1 October 2026

**Question:** given only a style bundle and a short brief, does an AI build a new screen that
looks and behaves like the style?

**Setup:** six cases, one screen per style, each generated independently by two models from
bundle version 0.1.0. Each agent saw only its prompt and the bundle, and its first output is
the one evaluated. Prompts, hooks and the checker are in [`tools/bundle-eval`](../../../tools/bundle-eval).

- **Other model:** native agents from a separate coding assistant (exact model not exposed).
- **Claude:** Claude Sonnet 5, as Claude Code subagents.

## Results

| Case | Other model | Claude | Visual review | Bundle fix |
|---|---|---|---|---|
| Glassmorphism · login | 84/84 | 84/84 | Both read as glass. Claude's text fell to 1.6–2.9:1 over the brightest blobs. **Our own reference measured 1.6:1 too** | Glass 0.1.1: night shade under the frost, 90/82% text, softer aurora |
| Neo-brutalism · settings | 80/80 | 78/78 | Both very faithful | none needed |
| Kinetic type · onboarding | 72/72 | 72/72 | Other model rendered "ROOMFOR" and clipped the line. Claude's was clean | Kinetic 0.1.1: the reference splitter dropped spaces; added `fitDisplay()` |
| Aurora shaders · login | 84/84 | 84/84 | Both faithful | none needed |
| Claymorphism · settings | 80/80 | 78/78 | Both faithful | none needed |
| Bento motion · onboarding | 72/72 | 72/72 | **Both** set words in number sizes and tiles clipped them | Bento 0.1.1: tiles are size containers, new `.word` style |

Check counts are the automated browser checks: interaction contract, layout, focus, reduced
motion and runtime errors, at phone and desktop width, with and without reduced motion. Totals
differ slightly, even for the same case, because some checks depend on what the screen contains.

## What this taught us

1. **Automated checks pass where design fails.** All twelve screens passed the browser checks.
   Every real defect (contrast, a lost space, clipped type) was found by looking at the
   screenshots. Visual review is not optional.
2. **When both models make the same mistake, the bundle is wrong.** The bento word clipping
   happened twice, so the rule was missing. The kinetic and glass defects traced back to our
   own reference code and recipe.
3. **The checker needed calibrating before its numbers meant anything.** Four checker bugs
   were fixed first: comparing styled headings two different ways, treating colour fades as
   motion, measuring layout mid-entrance, and sampling a toggle's own animation. Fixture pages
   now guard against both false passes and false failures.

## Comparisons

Reference on the left, other model in the middle, Claude on the right (phone width).

![Glassmorphism login](glassmorphism-login.jpg)
![Neo-brutalism settings](neo-brutalism-settings.jpg)
![Kinetic type onboarding](kinetic-type-onboarding.jpg)
![Aurora shaders login](aurora-shaders-login.jpg)
![Claymorphism settings](claymorphism-settings.jpg)
![Bento motion onboarding](bento-motion-onboarding.jpg)

## Limits

- One sample per model per case, with no control group and no statistics. This finds defects;
  it does not measure quality rates.
- The generated screens were checked against bundle 0.1.0. The 0.1.1 fixes are verified on our
  own reference pages, not yet by fresh generations.
- Web only. Compose generation from the bundles has not been evaluated.

## Next run

Regenerate the three fixed cases (glass, kinetic, bento) from 0.1.1 to confirm the fixes
reach generated output. Then cover the remaining twelve style and screen combinations, a few
at a time to stay within usage limits.
