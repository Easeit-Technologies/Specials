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

- One sample per model per case (the full matrix is Claude only), with no control group and no statistics. This finds defects;
  it does not measure quality rates.
- The first six screens were generated from bundle 0.1.0. Later screens used newer bundles, and
  three of those fixes have been confirmed in fresh output (see the full matrix). The fixes made
  after the full matrix are confirmed on our reference pages and on copies of the affected
  screens, with fresh generations in progress.
- Web only. Compose generation from the bundles has not been evaluated.

## Full matrix (Claude, all 18 screens)

Every style was then generated for all three screens by Claude Sonnet 5 subagents, a few at a
time and from the newest bundle available at the time. Each screen is the latest sample for
that style and screen. **16 of 18 passed every automated check** on the first output. Both
failures traced to bundle bugs that are now fixed.

![All 18 generated screens beside each style's reference](all-18.jpg)

| Style | Login | Settings | Onboarding |
|---|---|---|---|
| Glassmorphism | ✅ 84/84 · contrast 1/7 *(0.1.1)* | ✅ 78/78 · 1/16 | ✅ 76/76 · 3/13 *(0.1.3)* |
| Neo-brutalism | ✅ 84/84 · 0/9 | ✅ 78/78 · 0/15 | ✅ 76/76 · 0/17 |
| Kinetic type | ✅ 84/84 · 0/28 | ✅ 78/78 · 0/31 | ✅ 76/76 · 0/36 |
| Aurora shaders | ✅ 84/84 · 0/7 | ✅ 78/78 · 0/13 | ✅ 76/76 · 0/18 |
| Claymorphism | ✅ 84/84 · 0/8 | ✅ 78/78 · 0/12 | ❌ 72/76 · 0/16 *(0.1.1)* |
| Bento motion | ✅ 84/84 · 0/12 | ✅ 78/78 · 0/15 | ❌ 72/76 · 0/21 *(0.1.1)* |

"Contrast n/m" is text elements below WCAG AA out of those measured, by the new contrast audit
(10th-percentile background per text range, phone width, reduced motion). Italic versions are the
bundle a sample was generated from, when an earlier fix has since replaced it.

### Bundle fixes these screens produced

| Bundle | Version | Found by | Fix |
|---|---|---|---|
| Glassmorphism | 0.1.2 | Login from 0.1.1: eyebrow caption 3.84:1 | Sheen softened from 22% to 12% white; captions sit under it |
| Glassmorphism | 0.1.4 | Onboarding: caption and status on the bare aurora at 3:1 | Top veil on the backdrop, tertiary text 86%, rule: small text lives on glass |
| Claymorphism | 0.1.2 | Onboarding: the sphere blob kept floating under reduced motion | Its own animation shorthand overrode the pause; the sphere is now paused too |
| Bento motion | 0.1.2 | Onboarding: 5-letter words broke mid-word in 1×1 tiles | `.word` sized to fit one line in a phone-width 1×1 tile |
| All six | patch | Bento onboarding: Back showed on step one despite `hidden` | `[hidden] { display: none !important }` in every bundle |

Fixes confirmed in fresh output: kinetic spaces and fit (a two-word display line kept its space
and fit exactly), bento tiles no longer clip text, glass login contrast fell from 7/7 to 1/7
below AA, and the remaining caption led to the 0.1.2 sheen fix.

### Harness changes

- **Contrast audit** (`evaluate.py contrast`) measures every text element against what renders
  behind it. It found the glass flaws the browser checks could not. It reads outlined text by
  its stroke and skips text that is off-screen or covered.
- **Checker corrections:**
  - Horizontal overflow fails only if the page can actually scroll sideways.
  - Reduced motion allows press and toggle feedback the checker itself caused.
  - Layout is measured after entrances settle.
  - Onboarding now also checks that Back is unavailable on step one.
- **Fixture pages:** six broken ones must fail and one correct one must pass, so a checker
  change can't quietly pass bad screens or fail good ones.

## Next run

- Fresh confirmation outputs exist for glass 0.1.4 and clay 0.1.2 onboarding. Bento
  confirmation exposed default element margins, fixed in 0.1.3 (`13ad6a7`); generate a
  fresh 0.1.3 onboarding sample next to confirm that fix independently.
- Run a second model over the full matrix, for cross-model evidence.
- Generate Compose screens from the bundles, not just web.

## Clipped-text calibration completed (iteration 008)

The new checker was run sequentially against copies of all **30 completed archived
outputs** (one interrupted generation excluded). **23 passed, 7 failed**, with no
browser execution/runtime timeouts. All original file hashes stayed unchanged.
Interrupted shell batches were resumed from saved results. These are historical
samples, not 30 fresh generations from the current bundle versions; earlier tables
above retain their original check counts.

[Detailed calibration results](clipped-text-calibration.json) record the checker
hash, each case, and every failing assertion. Scratch reports and captures remain
under `build/clipped-text-verification/` locally.

Five cases triggered clipped-text screening:

| Archived case | Reviewed finding |
|---|---|
| native-pass/bento-motion/onboarding | Mobile tile text loses parts of “Create.”, “Keep the good ones.” and “A blank page” |
| native-pass/kinetic-type/onboarding | Mobile final R in “ROOMFOR” is cut by 14px |
| run-0.1.1/bento-motion/onboarding | Mobile DISCUSS/PLANNING/TEAM labels are shortened; desktop PLANNING is ellipsized (reported 2px after rounding) |
| run-confirm/bento-motion/onboarding | Mobile 24, 40+ and 1.2k lose 12px to tile clipping; led to the already committed Bento 0.1.3 margin reset |
| run-final/bento-motion/settings | Two mobile descriptions are ellipsized; intentional truncation is flagged for review, not automatically a design defect |

Other failures are the archived first-step Back buttons (two Bento samples), the
old Clay sphere reduced-motion bug, and an initial reduced-motion toggle transition
in Bento settings. The latter comes from the sample's 180ms `left` transition when
initial checkbox state is restored; it is separate from text screening. No generated
candidate was repaired. Fresh glass and clay confirmations pass; fresh Bento 0.1.3
confirmation remains follow-up work.

Visual review covered every mobile reduced-motion screenshot plus selected affected
desktop captures. No unexpected clipped-text flags were found in that review.
Tight headline line boxes, fully masked text and 1px helpers have a positive regression
fixture; a partly cut-off card has a negative fixture. **All 13 harness tests and all
53 offline Android unit tests passed**, without an emulator or Robolectric.

The check only examines the nearest clipping ancestor and skips fully masked text
and text under active animations (including non-spatial animations). Reduced-motion
runs therefore do not guarantee complete coverage. Ellipsis counts as truncation.
Screenshot and interaction review remain necessary; this is not a general proof
that a screen has no visual defects.

## Resumed second full web matrix

Iteration 009 results and preserved evidence are in [second-web-matrix/](second-web-matrix/README.md):
18 cases, 16 browser passes, 14 visual acceptances; Bento and Glass source fixes and
separate fresh confirmations. See that report for failures and provenance limits.
