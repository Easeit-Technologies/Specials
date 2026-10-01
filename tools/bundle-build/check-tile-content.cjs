#!/usr/bin/env node
'use strict';
// Decorative content must yield space before a Bento label loses its line box.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');
(async () => {
  const browser = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', headless: true });
  try {
    const page = await browser.newPage({ viewport: { width: 390, height: 844 }, reducedMotion: 'reduce' });
    const css = fs.readFileSync(path.join(__dirname, '../../bundles/bento-motion/platforms/web/bento.css'), 'utf8');
    const content = `<style>${css}</style><div class="tile" style="position:relative;width:174px;height:174px">
      <div class="tile__content" style="gap:4px"><span class="label">YOUR WORKSPACE</span>
      <svg style="height:60px" viewBox="0 0 100 60" aria-hidden="true"><rect width="100" height="60"/></svg>
      <p class="word word--hero" style="font-size:34px">Ideas live here.</p>
      <p style="margin:0;font-size:12px;line-height:15px">One place. Every possibility.</p></div></div>`;
    await page.setContent(content);
    assert.equal(await page.locator('.label').evaluate(el => el.getBoundingClientRect().height), 14);
    // Prove this fixture catches the previous CSS rather than merely checking a token.
    await page.addStyleTag({ content: '.label { flex-shrink: 1; }' });
    assert.ok(await page.locator('.label').evaluate(el => el.getBoundingClientRect().height) < 12);
    console.log('Tile content: full label height retained; previous shrink behavior detected.');
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
