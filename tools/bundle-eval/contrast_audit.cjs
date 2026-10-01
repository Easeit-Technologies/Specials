#!/usr/bin/env node
'use strict';
// Measures the contrast of every visible text element against what is actually rendered
// behind it, at phone width with reduced motion (so ambient backdrops hold still).
//
//   node tools/bundle-eval/contrast_audit.cjs CASE_DIR        writes CASE_DIR/contrast.json
//
// Method: record each text element's box and colour, hide all text, screenshot, then for
// every pixel in the box compute the WCAG ratio of the text colour (composited by its alpha)
// against that pixel. The 10th percentile is reported: 90% of the background behind the text
// is at least that contrast. Thin strokes or rings that cross a text box can still pull a
// value down, so low results are leads for review, not verdicts.
const fs = require('node:fs');
const path = require('node:path');
const http = require('node:http');

const caseDir = path.resolve(process.argv[2] || '');
const root = fs.realpathSync(path.join(caseDir, 'project'));
const types = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.svg': 'image/svg+xml', '.png': 'image/png', '.json': 'application/json' };
const server = http.createServer((req, res) => {
  const file = path.resolve(root, '.' + decodeURIComponent(req.url.split('?')[0]).replace(/^\/$/, '/index.html'));
  if (!file.startsWith(root + path.sep)) { res.writeHead(403).end(); return; }
  fs.readFile(file, (error, data) => {
    if (error) { res.writeHead(404).end(); return; }
    res.writeHead(200, { 'Content-Type': types[path.extname(file)] || 'application/octet-stream' }).end(data);
  });
});

server.listen(0, '127.0.0.1', async () => {
  const { chromium } = require('playwright');
  const browser = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', headless: true, args: ['--no-sandbox', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'] });
  try {
    const page = await (await browser.newContext({ viewport: { width: 390, height: 844 }, reducedMotion: 'reduce' })).newPage();
    await page.goto(`http://127.0.0.1:${server.address().port}/`, { waitUntil: 'networkidle' });
    await page.waitForTimeout(1500);
    const texts = await page.evaluate(() => [...document.querySelectorAll('body *')]
      .filter(e => [...e.childNodes].some(n => n.nodeType === 3 && n.textContent.trim()) && e.getClientRects().length && getComputedStyle(e).visibility !== 'hidden')
      .map(e => {
        // Measure the text itself, not the element: borders and padding are not background.
        const range = document.createRange(), s = getComputedStyle(e);
        const nodes = [...e.childNodes].filter(n => n.nodeType === 3 && n.textContent.trim());
        range.setStartBefore(nodes[0]); range.setEndAfter(nodes[nodes.length - 1]);
        const r = range.getBoundingClientRect();
        // Outlined display text has a transparent fill; its stroke is what people read.
        const stroked = parseFloat(s.webkitTextStrokeWidth) > 0 && /rgba\([^)]*,\s*0\)|transparent/.test(s.webkitTextFillColor || s.color);
        // Clip to the viewport: marquee copies scrolled off-screen are not on screen.
        const x0 = Math.max(0, r.x), x1 = Math.min(innerWidth, r.right);
        // Text covered by something else (a fixed bar, a sheet) is not what the user sees there.
        const hit = document.elementFromPoint((x0 + x1) / 2, r.y + r.height / 2);
        const covered = !hit || !(hit === e || e.contains(hit) || hit.contains(e));
        return { text: e.textContent.trim().replace(/\s+/g, ' ').slice(0, 40), x: x0, y: r.y, w: x1 - x0, h: r.height, color: stroked ? s.webkitTextStrokeColor : s.color, opacity: covered ? 0 : +s.opacity, size: parseFloat(s.fontSize), weight: +s.fontWeight };
      })
      .filter(t => t.w > 2 && t.h > 2 && t.y >= 0 && t.y + t.h <= innerHeight && t.opacity > 0));
    await page.addStyleTag({ content: '* { color: transparent !important; -webkit-text-fill-color: transparent !important; -webkit-text-stroke-color: transparent !important; text-shadow: none !important; caret-color: transparent !important } ::placeholder { color: transparent !important }' });
    await page.waitForTimeout(100);
    const shot = (await page.screenshot()).toString('base64');
    const elements = await page.evaluate(async ({ shot, texts }) => {
      const img = new Image(); img.src = `data:image/png;base64,${shot}`; await img.decode();
      const canvas = Object.assign(document.createElement('canvas'), { width: img.width, height: img.height });
      const ctx = canvas.getContext('2d'); ctx.drawImage(img, 0, 0);
      const scale = img.width / innerWidth;
      const lin = c => { c /= 255; return c <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4; };
      const lum = (r, g, b) => 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
      return texts.map(t => {
        const [r, g, b, a = 1] = t.color.match(/[\d.]+/g).map(Number); const alpha = a * t.opacity;
        const x = Math.round(t.x * scale), y = Math.round(t.y * scale), w = Math.max(1, Math.round(t.w * scale)), h = Math.max(1, Math.round(t.h * scale));
        const data = ctx.getImageData(x, y, w, h).data, ratios = [];
        for (let i = 0; i < data.length; i += 4) {
          const bg = [data[i], data[i + 1], data[i + 2]];
          const fg = [r, g, b].map((c, k) => alpha * c + (1 - alpha) * bg[k]);
          const [lo, hi] = [lum(...fg), lum(...bg)].sort((p, q) => p - q);
          ratios.push((hi + 0.05) / (lo + 0.05));
        }
        ratios.sort((p, q) => p - q);
        const large = t.size >= 24 || (t.size >= 18.66 && t.weight >= 700);
        return { text: t.text, ratio: +ratios[Math.floor(ratios.length / 10)].toFixed(2), required: large ? 3 : 4.5, size: t.size };
      });
    }, { shot, texts });
    const below = elements.filter(e => e.ratio < e.required).sort((p, q) => p.ratio - q.ratio);
    const result = { measured: elements.length, below: below.length, lowest: below.slice(0, 8), method: '10th-percentile WCAG ratio per text box, 390x844, reduced motion; leads for review, not verdicts' };
    fs.writeFileSync(path.join(caseDir, 'contrast.json'), JSON.stringify(result, null, 2) + '\n');
    console.log(JSON.stringify({ measured: result.measured, below: result.below, lowest: below.slice(0, 3).map(e => `${e.ratio}:1 ${JSON.stringify(e.text)}`) }));
  } finally {
    await browser.close(); server.close();
  }
});
