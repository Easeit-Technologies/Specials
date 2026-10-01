// Motion helpers reused from bundle/platforms/web/example.html.
  const reduced = matchMedia("(prefers-reduced-motion: reduce)").matches;

  /** Samples a spring (mass 1) from 0 to 1; duration is when it's within 0.1% of rest. */
  function spring(damping, stiffness, steps = 32) {
    const w = Math.sqrt(stiffness), wd = w * Math.sqrt(1 - damping * damping);
    const x = t => 1 - Math.exp(-damping * w * t) * (Math.cos(wd * t) + (damping * w / wd) * Math.sin(wd * t));
    let settle = 0;
    for (let t = 0; t < 3; t += 0.001) if (Math.abs(1 - x(t)) > 0.001) settle = t;
    const values = Array.from({ length: steps + 1 }, (_, i) => (i === steps ? 1 : x((settle * i) / steps)));
    return { duration: settle * 1000, values };
  }
  const PLACE = spring(0.8, 380);
  const WAVE_STEP = 45, WAVE_SCALE = 0.9, WAVE_PULL = 16, OPAQUE_AT = 0.4, LIVE_AT = 0.55;
  const COUNTER_MS = 1100, DETAIL_DELAY = 120, SCROLL_AFTER = 380;

  // ---------- Packing: identical to packBento() in the Compose code ----------

  function pack(spans, columns) {
    const taken = [];
    const row = r => { while (taken.length <= r) taken.push(new Array(columns).fill(false)); return taken[r]; };
    const free = (c, r, w, h) => { for (let y = r; y < r + h; y++) for (let x = c; x < c + w; x++) if (row(y)[x]) return false; return true; };
    const take = (c, r, w, h) => { for (let y = r; y < r + h; y++) for (let x = c; x < c + w; x++) row(y)[x] = true; };
    const cells = spans.map(([sw, h]) => {
      const w = Math.min(sw, columns);
      for (let r = 0; ; r++) for (let c = 0; c <= columns - w; c++) if (free(c, r, w, h)) { take(c, r, w, h); return { c, r, w, h }; }
    });
    const rows = Math.max(0, ...cells.map(p => p.r + p.h));
    for (let grew = true; grew;) {
      grew = false;
      for (const p of cells) if (p.c + p.w < columns && free(p.c + p.w, p.r, 1, p.h)) { take(p.c + p.w, p.r, 1, p.h); p.w++; grew = true; }
      for (const p of cells) if (p.r + p.h < rows && free(p.c, p.r + p.h, p.w, 1)) { take(p.c, p.r + p.h, p.w, 1); p.h++; grew = true; }
    }
    return cells;
  }

  // ---------- FLIP: reflow and expand ride the place spring ----------

  /**
   * Measures every cell, runs `mutate`, then springs each cell from where it was to
   * where it is now. The tile's corners and content are counter-scaled every frame,
   * so radii stay round and text never stretches.
   */
  function flip(cells, mutate) {
    const first = new Map(cells.map(el => [el, el.getBoundingClientRect()]));
    cells.forEach(el => el.querySelectorAll(":scope, .tile, .tile__content").forEach(n => n.getAnimations().forEach(a => a.id === "flip" && a.cancel())));
    mutate();
    if (reduced) return;
    const radius = parseFloat(getComputedStyle(document.documentElement).getPropertyValue("--radius"));
    for (const el of cells) {
      const a = first.get(el), b = el.getBoundingClientRect();
      if (!a || !b.width || !b.height) continue;
      const dx = a.left - b.left, dy = a.top - b.top, sx = a.width / b.width, sy = a.height / b.height;
      if (Math.abs(dx) < 0.5 && Math.abs(dy) < 0.5 && Math.abs(sx - 1) < 0.004 && Math.abs(sy - 1) < 0.004) continue;
      const frames = PLACE.values.map(p => ({ x: dx * (1 - p), y: dy * (1 - p), sx: sx + (1 - sx) * p, sy: sy + (1 - sy) * p }));
      const options = { duration: PLACE.duration, easing: "linear", id: "flip" };
      // Bigger tiles pass over smaller ones.
      el.style.zIndex = Math.round((b.width * b.height) / 1000);
      el.animate(frames.map(f => ({ transform: `translate(${f.x}px, ${f.y}px) scale(${f.sx}, ${f.sy})` })), options)
        .finished.then(() => (el.style.zIndex = ""), () => {});
      el.querySelector(".tile").animate(frames.map(f => ({ borderRadius: `${radius / f.sx}px / ${radius / f.sy}px` })), options);
      el.querySelectorAll(".tile__content").forEach(c => c.animate(frames.map(f => ({ transform: `scale(${1 / f.sx}, ${1 / f.sy})` })), options));
    }
  }

  /**
   * The wave: every tile leaves and comes back, nearest to `origin` first, one cell
   * pitch every 45 ms. Tiles start pulled towards the origin and spring outwards.
   */
  function wave(origin) {
    const box = grid.getBoundingClientRect();
    const o = origin ?? { x: 0, y: 0 };
    const pitch = cellSize().cell + gap();
    const landedAt = PLACE.values.findIndex(v => v >= LIVE_AT) / (PLACE.values.length - 1) * PLACE.duration;
    for (const t of tiles) {
      const r = t.cell.getBoundingClientRect();
      const cx = r.left + r.width / 2 - box.left, cy = r.top + r.height / 2 - box.top;
      const d = Math.hypot(cx - o.x, cy - o.y);
      const dir = d > 1 ? { x: (cx - o.x) / d, y: (cy - o.y) / d } : { x: 0, y: 0 };
      const delay = (d / pitch) * WAVE_STEP;
      clearTimeout(t.liveTimer);
      setLive(t, false);
      if (reduced) { setLive(t, true); continue; }
      t.tile.animate(PLACE.values.map(p => ({
        opacity: Math.min(1, p / OPAQUE_AT),
        scale: `${WAVE_SCALE + (1 - WAVE_SCALE) * p}`,
        translate: `${-dir.x * WAVE_PULL * (1 - p)}px ${-dir.y * WAVE_PULL * (1 - p)}px`,
      })), { duration: PLACE.duration, delay, easing: "linear", fill: "backwards" });
      t.liveTimer = setTimeout(() => setLive(t, true), delay + landedAt);
    }
  }

