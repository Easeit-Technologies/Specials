#!/usr/bin/env node
'use strict';
// Regression for the shipped Bento settings-restoration recipe, without modifying candidates.
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');
(async () => {
  const browser = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', headless: true });
  try {
    const css = fs.readFileSync(path.join(__dirname, '../../bundles/bento-motion/platforms/web/bento.css'), 'utf8');
    for (const reducedMotion of ['no-preference', 'reduce']) {
      const page = await browser.newPage({ reducedMotion });
      await page.setContent(`<style>${css}</style><style>
        #switch { position:relative; display:block; width:60px; height:30px; }
        #switch::before { content:''; position:absolute; left:0; width:20px; height:20px;
          background:black; transition:left 180ms linear; }
        #switch.on::before { left:40px; }
        @media(prefers-reduced-motion:reduce) { #switch::before { transition:none; } }
      </style><div id="settings" data-bento-restoring><button id="switch">Toggle</button></div>`);
      const restore = await page.evaluate(() => {
        const form = document.querySelector('#settings'), control = document.querySelector('#switch');
        void form.offsetWidth;
        control.classList.add('on');
        void form.offsetWidth;
        form.removeAttribute('data-bento-restoring');
        return { left: getComputedStyle(control, '::before').left, running: document.getAnimations().filter(a => a.playState === 'running').length };
      });
      assert.deepEqual(restore, { left: '40px', running: 0 }, `${reducedMotion}: restoration must settle instantly`);
      const feedback = await page.evaluate(() => {
        const control = document.querySelector('#switch');
        control.classList.remove('on');
        void control.offsetWidth;
        return document.getAnimations().some(a => a.playState === 'running');
      });
      assert.equal(feedback, reducedMotion === 'no-preference', `${reducedMotion}: feedback policy`);
      await page.close();
    }
    console.log('Settings restoration: normal and reduced-motion checks passed.');
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exitCode = 1; });
