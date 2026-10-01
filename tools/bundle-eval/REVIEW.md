# Review the bundle, not just the page

This suite asks the same three new screen tasks of each style. It tests whether the
bundle transfers to unseen layouts. The reference is a **style reference**, not a
pixel-perfect target for these new screens: a login page should not look like a
copied music player or task planner.

## Evidence and limits

- Keep first outputs unchanged. Fix the **bundle** when guidance is weak, then
  prepare a fresh run. Never silently patch candidates and report them as model output.
- A single sample is a smoke test, not a consistency benchmark or a model ranking.
  For a comparison, run multiple samples with the same prompts, bundle hashes,
  viewport settings and model versions. Include a no-bundle control to measure uplift.
- Browser checks report behavior/layout facts. They do not establish visual quality,
  comprehensive accessibility, contrast, GPU performance, or design originality.
- Record failures and unavailable runs too. A timeout is not a zero-quality design.
- The v1 protocol evaluates web output. It does not prove Compose, Flutter or SwiftUI
  generation quality. Screenshots are local evidence, not automatically approved marketing.

## Review each case

Open the generated screen, reference image and mobile/desktop captures. Try the
controls with mouse and keyboard, including reduced motion. Review in context of
`SKILL.md`, `anti-patterns.md` and `checklist.md` from the **snapshot**.

Use these five criteria, each scored 0–2 (0 fails, 1 mixed, 2 strong):

1. **Style identity** — recognisably this style through surfaces, type and motion,
   not just the palette. Distinguishable from the other five styles.
2. **Token and component fidelity** — consistent radii, typography, spacing, colour,
   surface construction and use of reusable components. New input/selection states
   follow the same rules.
3. **Hierarchy and adaptation** — useful, complete requested screen with a clear
   primary action, no clipped text, appropriate whitespace, usable at both widths.
4. **Interaction and motion** — readable pressed/focused/invalid/selected states,
   meaningful transitions and sensible reduced-motion behavior.
5. **Readability and access** — check contrast on actual surfaces, visible keyboard
   focus, labels, hit areas, feedback and text zoom. Automatic checks are partial.

Write specific observations, with screenshot or element references. Record
critical blockers (unusable controls, unreadable primary copy, wrong screen,
severe overflow, ignored reduced motion) separately; never hide them behind a total.
A suggested acceptance gate is all browser checks passed, no critical blockers,
and at least 8/10, with no zero criterion. This is an explicit reviewer judgment.

Create `review.json` beside `case.json`:

```json
{
  "status": "needs-work",
  "reviewer": "Your name or model identifier",
  "reviewed_at": "ISO-8601 timestamp",
  "scores": {"identity": 2, "tokens": 1, "hierarchy": 2, "motion": 1, "access": 1},
  "critical_blockers": [],
  "notes": "Explain the evidence, not just a score. Distinguish observed failures from untested concerns."
}
```

Use `accepted`, `needs-work`, or `unreviewed`. Run `evaluate.py report RUN` to
refresh the gallery. Do not mark accepted unless you actually inspected the
screen. The report intentionally keeps these manual judgments separate from
browser results.

## Diagnose a miss

1. Identify the output defect and the relevant source guidance.
2. Classify it: missing/contradictory guidance, missing primitive, model ignored a
   clear rule, runtime defect in provided code, or evaluator error.
3. Change source bundles only when the evidence warrants it. Preserve original
   prompts and artifacts so before/after comparisons remain honest.
4. Rebuild the bundle and prepare a new run. Same task, new bundle hash.
5. Compare multiple samples before declaring a reliable improvement.
