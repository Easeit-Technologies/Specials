#!/usr/bin/env node
'use strict';
const fs = require('node:fs');
const path = require('node:path');
const http = require('node:http');
const report = { status: 'error', checks: [], screenshots: [], errors: [], limitations: [
  'Accessible-name checks use DOM heuristics, not a full accessibility-tree or WCAG audit; counts cover visible inputs and buttons.',
  'Keyboard focus evidence compares computed outline, shadow, border and background styles; it cannot prove perceptibility or every control reachable.',
  'Contrast is not automatically assessed. Screenshots require human review for contrast, clipping, layout and animation quality.',
  'Motion sampling detects Web Animations/CSS animations every 50 ms; short-lived animations, requestAnimationFrame, canvas, WebGL and video motion may evade detection.',
  'Under reduced motion only movement counts as a violation (transform, position, offset paths, scrolling backgrounds) when it loops or runs over 150 ms. Colour, opacity, blur and shadow changes are allowed.',
  'Motion coverage uses prefers-reduced-motion OS emulation only; no CSS or screenshot animation disabling is injected.',
  'Layout, focus and screenshots are taken after finite entrance animations settle (up to 2.5 s); overflow that exists only mid-entrance is not reported.',
  'Reduced motion is checked at load and again after interactions settle; brief feedback for a press or toggle the checker itself made is allowed, as every bundle specifies.',
  'Clipped text is partly visible text whose glyphs extend past an ancestor that hides overflow, including ellipsis truncation; text that is mid-animation, or wholly hidden on purpose (masks, odometers), is exempt.',
  'Interaction checks exercise demo contracts only, not authentication security or comprehensive application correctness.'
] };
let server, browser, caseDir, finishing = false;
const check = (name, passed, detail) => report.checks.push({ name, passed: !!passed, detail });
const message = e => e && e.stack || String(e);
async function finish() {
  if (finishing) return;
  finishing = true;
  if (browser) await browser.close().catch(e => report.errors.push(message(e)));
  if (server) await new Promise(resolve => { server.close(resolve); server.closeAllConnections?.(); });
  if (report.status !== 'error') report.status = report.errors.length || report.checks.some(c => !c.passed) ? 'failed' : 'passed';
  try { if (caseDir) fs.writeFileSync(path.join(caseDir, 'browser.json'), JSON.stringify(report, null, 2) + '\n'); }
  catch (e) { report.status = 'error'; report.errors.push(message(e)); }
  console.log(JSON.stringify({ status: report.status, checks: report.checks.length, failed: report.checks.filter(c => !c.passed), screenshots: report.screenshots, errors: report.errors }));
  process.exitCode = report.status === 'passed' ? 0 : 1;
}
for (const signal of ['SIGINT', 'SIGTERM']) process.once(signal, () => {
  report.status = 'error'; report.errors.push(`Interrupted: ${signal}`); finish().then(() => process.exit(1));
});
async function serve(root) {
  const types = { '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript', '.css': 'text/css', '.json': 'application/json', '.svg': 'image/svg+xml', '.png': 'image/png', '.jpg': 'image/jpeg', '.webp': 'image/webp', '.woff': 'font/woff', '.woff2': 'font/woff2', '.wasm': 'application/wasm', '.ico': 'image/x-icon' };
  server = http.createServer(async (req, res) => {
    try {
      if (!['GET', 'HEAD'].includes(req.method)) { res.writeHead(405).end(); return; }
      const pathname = decodeURIComponent(req.url.split('?')[0]);
      if (pathname.includes('\0') || pathname.includes('\\') || pathname.split('/').includes('..')) { res.writeHead(403).end(); return; }
      const candidate = path.resolve(root, '.' + (pathname === '/' ? '/index.html' : pathname));
      const real = await fs.promises.realpath(candidate);
      if (!real.startsWith(root + path.sep)) { res.writeHead(403).end(); return; }
      const stat = await fs.promises.stat(real);
      if (!stat.isFile()) { res.writeHead(404).end(); return; }
      res.writeHead(200, { 'Content-Type': types[path.extname(real)] || 'application/octet-stream', 'Cache-Control': 'no-store' });
      if (req.method === 'HEAD') res.end();
      else { const stream = fs.createReadStream(real); stream.on('error', () => res.destroy()); stream.pipe(res); }
    } catch (e) { res.writeHead(e instanceof URIError ? 400 : 404).end(); }
  });
  await new Promise((resolve, reject) => { server.once('error', reject); server.listen(0, '127.0.0.1', resolve); });
  return `http://127.0.0.1:${server.address().port}`;
}
async function motionCheck(page, prefix, reduced) {
  const evidence = await page.evaluate(() => ({ samples: window.__motionSamples, animations: [...window.__motionEvidence.values()], violations: window.__motionViolations }));
  check(`${prefix}: ${reduced ? 'reduced motion' : 'motion inventory'}`, evidence.samples > 0 && (!reduced || evidence.violations === 0), JSON.stringify(evidence));
}
async function contract(page, id, prefix) {
  const hook = name => page.getByTestId(name);
  const required = id === 'login' ? ['login-form', 'email', 'password', 'submit', 'status'] : id === 'settings' ? ['notifications', 'reduced-motion', 'save', 'status'] : ['step-title', 'next', 'status'];
  for (const name of required) {
    const count = await hook(name).count();
    check(`${prefix}: hook ${name}`, count === 1, `Expected exactly one; found ${count}`);
    if (count !== 1) throw new Error(`Contract hook ${name} missing or duplicated`);
    if (['save', 'next'].includes(name)) check(`${prefix}: native button ${name}`, await hook(name).evaluate(e => e.tagName === 'BUTTON'), 'Expected native button');
  }
  check(`${prefix}: live status semantics`, await hook('status').evaluate(e => !!e.closest('[aria-live="polite"],[aria-live="assertive"],[role="status"],[role="alert"]')), 'Status must have an explicit or implicit live region');
  const success = word => async () => {
    const s = page.getByTestId('status');
    try { await s.filter({ hasText: new RegExp(word, 'i') }).waitFor({ state: 'visible', timeout: 1800 }); return true; } catch { return false; }
  };
  if (id === 'login') {
    for (const [name, selector] of [['email', 'input[type="email"]'], ['password', 'input[type="password"]'], ['submit', 'button']]) check(`${prefix}: native ${name}`, await hook(name).evaluate((e, selector) => e.matches(selector), selector), `Expected ${selector}`);
    check(`${prefix}: form semantics`, await hook('login-form').evaluate(e => e.tagName === 'FORM' && ['email', 'password', 'submit'].every(id => e.contains(document.querySelector(`[data-testid="${id}"]`)))), 'Login controls must belong to the form');
    await hook('email').fill(''); await hook('password').fill(''); await hook('submit').click();
    await page.waitForTimeout(200);
    check(`${prefix}: blank submit rejected`, !/signed in|success/i.test(await hook('status').innerText()), 'Blank input must not report success');
    await hook('email').fill('not-an-email'); await hook('password').fill('correct-horse'); await hook('submit').click();
    await page.waitForTimeout(200);
    const invalid = await hook('email').evaluate(e => !e.validity.valid || e.getAttribute('aria-invalid') === 'true');
    const status = await hook('status').innerText();
    check(`${prefix}: invalid email rejected`, !/signed in|success/i.test(status) && (invalid || /invalid|error|valid email|failed|incorrect/i.test(status)), `Native/ARIA invalid=${invalid}; status=${JSON.stringify(status)}`);
    await hook('email').fill('person@example.test'); await hook('password').fill('correct-horse'); await hook('submit').click();
    check(`${prefix}: demo login`, await success('signed in')(), `Visible status must contain signed in; actual=${JSON.stringify(await hook('status').textContent())}`);
  } else if (id === 'settings') {
    const changed = {};
    for (const name of ['notifications', 'reduced-motion']) {
      check(`${prefix}: checkbox ${name}`, await hook(name).evaluate(e => e.matches('input[type="checkbox"]')), 'Expected checkbox semantics');
      changed[name] = !(await hook(name).isChecked()); await hook(name).setChecked(changed[name]);
    }
    if (changed['reduced-motion']) {
      // Let the toggle's own feedback finish, then ask whether decorative motion keeps going.
      await settle(page);
      await page.evaluate(() => { window.__motionEvidence.clear(); window.__motionViolations = 0; window.__motionSamples = 0; });
      await page.waitForTimeout(250); await motionCheck(page, `${prefix}: enabled preference`, true);
    }
    await hook('save').click(); check(`${prefix}: save status`, await success('saved')(), `Visible status must contain saved; actual=${JSON.stringify(await hook('status').textContent())}`);
    await page.reload({ waitUntil: 'networkidle' });
    for (const [name, value] of Object.entries(changed)) check(`${prefix}: persist ${name}`, await hook(name).isChecked() === value, `Expected checked=${value} after reload`);
  } else {
    // Styled headings may split letters into spans or carry an aria-label; compare the accessible
    // text, whitespace-collapsed, both when reading and when waiting, so the two can never disagree.
    const readTitle = () => page.evaluate(() => { const e = document.querySelector('[data-testid="step-title"]'); return (e?.getAttribute('aria-label') || e?.innerText || '').replace(/\s+/g, ' ').trim(); });
    const titleIs = (expected, equal) => page.waitForFunction(([expected, equal]) => { const e = document.querySelector('[data-testid="step-title"]'); const t = (e?.getAttribute('aria-label') || e?.innerText || '').replace(/\s+/g, ' ').trim(); return equal ? t === expected : !!t && t !== expected; }, [expected, equal]);
    const first = await readTitle();
    const back = hook('back');
    const backOnStepOne = await back.count() === 0 || await back.evaluate(e => e.disabled || e.getAttribute('aria-disabled') === 'true' || !e.getClientRects().length);
    check(`${prefix}: back unavailable on step one`, backOnStepOne, 'Back must be absent, hidden or disabled on the first step');
    await hook('next').click();
    await titleIs(first, false);
    const second = await readTitle();
    check(`${prefix}: second heading`, !!second && first !== second, `First=${JSON.stringify(first)}; second=${JSON.stringify(second)}`);
    check(`${prefix}: back hook`, await hook('back').count() === 1 && await hook('back').evaluate(e => e.tagName === 'BUTTON'), 'Expected one native Back button after Next');
    await hook('back').click();
    await titleIs(first, true);
    check(`${prefix}: back restores heading`, await readTitle() === first, `Expected ${JSON.stringify(first)}`);
    await hook('next').click();
    await titleIs(second, true);
    await hook('next').click();
    await titleIs(second, false);
    const third = await readTitle();
    check(`${prefix}: third heading`, !!third && third !== second, `Third=${JSON.stringify(third)}`);
    await hook('next').click(); check(`${prefix}: onboarding completion`, await success('ready')(), `Visible status must contain ready; actual=${JSON.stringify(await hook('status').textContent())}`);
  }
}
// Measure the screen people actually see: entrances can briefly scale past the edge.
// Looping animations never finish, so only finite ones are awaited.
async function settle(page) {
  await page.waitForFunction(() => document.getAnimations().every(a => a.playState !== 'running' || a.effect?.getComputedTiming().iterations === Infinity), null, { timeout: 2500 }).catch(() => {});
}
async function inspect(page, prefix) {
  await settle(page);
  const audit = await page.evaluate(() => {
    const visible = e => e.getClientRects().length && getComputedStyle(e).visibility !== 'hidden';
    const controls = [...document.querySelectorAll('input:not([type="hidden"]),button,[role="button"]')].filter(visible);
    const name = e => (e.getAttribute('aria-labelledby') || '').split(/\s+/).map(id => document.getElementById(id)?.textContent || '').join(' ').trim() || e.getAttribute('aria-label')?.trim() || [...(e.labels || [])].map(l => l.textContent).join(' ').trim() || (e.matches('button,[role="button"]') ? e.textContent.trim() || e.querySelector('img[alt]')?.alt : '') || (e.matches('input[type="submit"],input[type="reset"]') ? e.value || (e.type === 'submit' ? 'Submit' : 'Reset') : '') || e.getAttribute('title')?.trim();
    // Wide content is only a defect if the user can scroll to it. The viewport takes overflow-x
    // from the root, or from the body when the root leaves it visible (CSS overflow propagation).
    const rootX = getComputedStyle(document.documentElement).overflowX;
    const viewportX = rootX === 'visible' && document.body ? getComputedStyle(document.body).overflowX : rootX;
    const documentWidth = Math.max(document.documentElement.scrollWidth, document.body?.scrollWidth || 0);
    const scrollable = documentWidth > innerWidth + 1 && !['hidden', 'clip'].includes(viewportX);
    return { count: controls.length, unnamed: controls.filter(e => !name(e)).map(e => e.outerHTML.slice(0, 250)), width: innerWidth, documentWidth, viewportX, scrollable };
  });
  check(`${prefix}: accessible names (heuristic)`, audit.unnamed.length === 0, JSON.stringify(audit));
  // Text cut off by a box that hides overflow (tiles, cards, masks) is lost to the user.
  const clipped = await page.evaluate(() => {
    // Text that is moving right now (marquees, rotating words, rolling digits) is measured mid-flight.
    const moving = e => { for (let n = e; n; n = n.parentElement) if (n.getAnimations().some(a => a.playState === 'running')) return true; return false; };
    // A line box is taller than its letters, and tight display type clips the box on purpose,
    // so measure where the glyphs actually draw: from the baseline, using the font's ink metrics.
    const ctx = document.createElement('canvas').getContext('2d');
    const ink = (s, text, r) => {
      ctx.font = `${s.fontStyle} ${s.fontWeight} ${s.fontSize} ${s.fontFamily}`;
      const m = ctx.measureText(s.textTransform === 'uppercase' ? text.toUpperCase() : text);
      const baseline = r.top + (r.height + m.fontBoundingBoxAscent - m.fontBoundingBoxDescent) / 2;
      return { left: r.left, right: r.right, top: baseline - m.actualBoundingBoxAscent, bottom: baseline + m.actualBoundingBoxDescent };
    };
    const out = [];
    for (const e of document.querySelectorAll('body *')) {
      const texts = [...e.childNodes].filter(n => n.nodeType === 3 && n.textContent.trim());
      if (!texts.length || !e.getClientRects().length || moving(e)) continue;
      const s = getComputedStyle(e);
      const glyphs = texts.flatMap(n => {
        const range = document.createRange(); range.selectNodeContents(n);
        return [...range.getClientRects()].filter(l => l.width >= 1 && l.height >= 1).map(l => ink(s, n.textContent.trim(), l));
      });
      if (!glyphs.length) continue;
      const r = { left: Math.min(...glyphs.map(g => g.left)), right: Math.max(...glyphs.map(g => g.right)), top: Math.min(...glyphs.map(g => g.top)), bottom: Math.max(...glyphs.map(g => g.bottom)) };
      for (let a = e; a && a !== document.body; a = a.parentElement) {
        const s = getComputedStyle(a);
        const clipX = ['hidden', 'clip'].includes(s.overflowX), clipY = ['hidden', 'clip'].includes(s.overflowY);
        if (!clipX && !clipY) continue;
        const b = a.getBoundingClientRect();
        if (b.width <= 2 || b.height <= 2) break; // visually-hidden helper text
        // Text wholly outside its box is hidden on purpose (odometer digits, letters waiting under a mask).
        if (r.right <= b.left || r.left >= b.right || r.bottom <= b.top || r.top >= b.bottom) break;
        const over = Math.max(clipX ? Math.max(b.left - r.left, r.right - b.right) : 0, clipY ? Math.max(b.top - r.top, r.bottom - b.bottom) : 0);
        if (over > 2) out.push(`${e.textContent.trim().replace(/\s+/g, ' ').slice(0, 30)} (${Math.round(over)}px past ${a.tagName.toLowerCase()}${a.className ? '.' + String(a.className).split(' ')[0] : ''})`);
        break;
      }
    }
    return out;
  });
  check(`${prefix}: clipped text`, clipped.length === 0, JSON.stringify(clipped.slice(0, 8)));
  check(`${prefix}: horizontal overflow`, !audit.scrollable, `${audit.scrollable ? 'Page scrolls sideways' : 'No sideways scroll'}; ${audit.documentWidth}px content / ${audit.width}px viewport; viewport overflow-x ${audit.viewportX}`);
  await page.evaluate(() => {
    const style = e => { const s = getComputedStyle(e); return [s.outlineStyle, s.outlineWidth, s.outlineColor, s.boxShadow, s.borderColor, s.backgroundColor]; };
    window.__focusStyles = new Map([...document.querySelectorAll('*')].map(e => [e, style(e)]));
    document.activeElement?.blur();
  });
  let focused = 0, evidence = 0;
  for (let i = 0; i < Math.min(30, Math.max(8, audit.count + 3)); i++) {
    await page.keyboard.press('Tab');
    const result = await page.evaluate(() => {
      const e = document.activeElement;
      if (!e || !e.matches('input,button,select,textarea,a[href],[tabindex],[role="button"]') || !e.getClientRects().length) return { focused: false };
      const s = getComputedStyle(e), before = window.__focusStyles.get(e);
      const after = [s.outlineStyle, s.outlineWidth, s.outlineColor, s.boxShadow, s.borderColor, s.backgroundColor];
      const outline = s.outlineStyle !== 'none' && parseFloat(s.outlineWidth) > 0 && s.outlineColor !== 'transparent' && s.outlineColor !== 'rgba(0, 0, 0, 0)';
      return { focused: true, evidence: e.matches(':focus-visible') && (outline || (before && after.some((v, i) => v !== before[i]))) };
    });
    if (result.focused) focused++; if (result.evidence) evidence++;
  }
  check(`${prefix}: keyboard focus`, focused > 0, `${focused} tab stops on controls (may repeat)`);
  check(`${prefix}: visible focus evidence (heuristic)`, evidence > 0, `${evidence} tab stops with computed focus styling (may repeat)`);
}
async function main() {
  if (!process.argv[2]) throw new Error('Usage: node tools/bundle-eval/browser_check.cjs CASE_DIR');
  caseDir = path.resolve(process.argv[2]);
  const spec = JSON.parse(fs.readFileSync(path.join(caseDir, 'case.json'), 'utf8'));
  if (!['login', 'settings', 'onboarding'].includes(spec.id)) throw new Error(`Unsupported case id: ${spec.id}`);
  const root = fs.realpathSync(path.join(caseDir, 'project'));
  fs.mkdirSync(path.join(caseDir, 'screenshots'), { recursive: true });
  const origin = await serve(root);
  const { chromium } = require('playwright');
  browser = await chromium.launch({ executablePath: process.env.CHROME_PATH || '/usr/bin/google-chrome', headless: true, args: ['--no-sandbox', '--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'] });
  report.status = 'passed';
  for (const [label, width, height] of [['mobile', 390, 844], ['desktop', 1280, 900]]) for (const reduced of [false, true]) {
    const prefix = `${label}-${reduced ? 'reduced' : 'motion'}`;
    const context = await browser.newContext({ viewport: { width, height }, reducedMotion: reduced ? 'reduce' : 'no-preference', serviceWorkers: 'block' });
    const faults = [], external = new Set();
    try {
      await context.addInitScript(() => {
        window.__motionEvidence = new Map(); window.__motionViolations = 0; window.__motionSamples = 0;
        setInterval(() => {
          window.__motionSamples++;
          for (const animation of document.getAnimations()) {
            const timing = animation.effect?.getComputedTiming();
            if (!timing) continue;
            const running = animation.playState === 'running' && animation.playbackRate !== 0;
            const excessive = timing.iterations === Infinity || Number(timing.activeDuration) / Math.abs(animation.playbackRate) > 150;
            // prefers-reduced-motion targets movement (WCAG 2.3.3): transforms, position and scrolling
            // backgrounds. Colour, opacity, blur and shadow changes are not motion and are allowed.
            let properties = [];
            try {
              properties = animation.transitionProperty ? [animation.transitionProperty]
                : animation.effect.getKeyframes().flatMap(k => Object.keys(k)).filter(k => !['offset', 'computedOffset', 'easing', 'composite'].includes(k));
            } catch { properties = ['unknown']; }
            properties = [...new Set(properties.map(p => p.replace(/[A-Z]/g, c => '-' + c.toLowerCase())))];
            const moving = properties.some(p => /^(transform|translate|rotate|scale|left|top|right|bottom|inset|margin|offset-|background-position|unknown)/.test(p));
            if (running && excessive && moving) window.__motionViolations++;
            const entry = { name: animation.animationName || animation.transitionProperty || animation.id || 'unnamed', properties, target: animation.effect?.target?.tagName, state: animation.playState, duration: String(timing.duration), activeDuration: String(timing.activeDuration), iterations: String(timing.iterations), running, excessive, moving };
            if (window.__motionEvidence.size < 200) window.__motionEvidence.set(JSON.stringify(entry), entry);
          }
        }, 50);
      });
      await context.route('**/*' , route => {
        const url = route.request().url();
        if (url.startsWith(origin + '/') || /^(data:|blob:|about:)/.test(url)) return route.continue();
        external.add(url); return route.abort('blockedbyclient');
      });
      if (!context.routeWebSocket) throw new Error('Playwright with routeWebSocket support is required to block external sockets');
      await context.routeWebSocket(/.*/, socket => { external.add(socket.url()); socket.close(); });
      context.on('page', p => {
        p.on('pageerror', e => faults.push(`pageerror: ${message(e)}`));
        p.on('console', m => { if (m.type() === 'error') faults.push(`console: ${m.text()}`); });
      });
      context.on('requestfailed', r => faults.push(`requestfailed: ${r.url()} ${r.failure()?.errorText}`));
      context.on('response', r => { if (r.status() >= 400) faults.push(`HTTP ${r.status()}: ${r.url()}`); });
      const page = await context.newPage(); page.setDefaultTimeout(3500); page.setDefaultNavigationTimeout(12000);
      await page.goto(origin, { waitUntil: 'networkidle' });
      await motionCheck(page, `${prefix}: initial`, reduced);
      await inspect(page, prefix);
      const screenshot = `screenshots/${prefix}.png`;
      await page.screenshot({ path: path.join(caseDir, screenshot), fullPage: true, timeout: 15000 }); report.screenshots.push(screenshot);
      await contract(page, spec.id, prefix);
      // Press feedback from the last click is allowed; what must not happen is motion that keeps going.
      await settle(page);
      await page.evaluate(() => { window.__motionEvidence.clear(); window.__motionViolations = 0; window.__motionSamples = 0; });
      await page.waitForTimeout(300);
      await motionCheck(page, `${prefix}: after interactions`, reduced);
    } catch (e) { check(`${prefix}: execution`, false, message(e)); faults.push(message(e)); }
    finally {
      await context.close();
      check(`${prefix}: runtime and asset errors`, faults.length === 0, JSON.stringify(faults));
      check(`${prefix}: unexpected external requests`, external.size === 0, JSON.stringify([...external]));
      report.errors.push(...faults.map(e => `${prefix}: ${e}`), ...[...external].map(u => `${prefix}: blocked external request ${u}`));
    }
  }
}
main().catch(e => { report.status = 'error'; report.errors.push(message(e)); }).finally(finish);
