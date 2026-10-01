
    const reduced = matchMedia("(prefers-reduced-motion: reduce)").matches;
    const GLYPHS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789#%&*+=/<>";
    const escape = (c) => ({ "<": "&lt;", ">": "&gt;", "&": "&amp;" })[c] ?? c;

    // ---------- Letters: split into masked, staggered inline-blocks ----------
    function splitLetters(root) {
      let i = 0;
      const walk = (node) => {
        for (const child of [...node.childNodes]) {
          if (child.nodeType === Node.TEXT_NODE) {
            const frag = document.createDocumentFragment();
            for (const c of child.textContent) {
              // Spaces stay in the line (they just take no stagger slot).
              if (/\s/.test(c)) { frag.append(document.createTextNode(c)); continue; }
              const s = document.createElement("span");
              s.className = "k-char";
              s.style.setProperty("--i", i++);
              s.textContent = c;
              frag.append(s);
            }
            child.replaceWith(frag);
          } else {
            walk(child);
          }
        }
      };
      walk(root);
      root.style.setProperty("--delay", `${root.dataset.delay ?? 0}ms`);
    }

    // ---------- Fit: display type shrinks until its widest line fits ----------
    // Lines never wrap and are clipped as masks, so a line wider than the column would be cut off.
    function fitDisplay(h) {
      h.style.removeProperty("--size");
      const widest = Math.max(...[...h.querySelectorAll(".k-line")].map((l) => (l.firstElementChild ?? l).scrollWidth));
      const room = h.clientWidth;
      if (widest > room) h.style.setProperty("--size", `${Math.floor(parseFloat(getComputedStyle(h).fontSize) * room / widest)}px`);
    }

    // ---------- Scramble: glyphs flicker, then lock left to right ----------
    const glyph = (i, step) => {
      const h = ((i * 7919 + step * 104729) ^ (step << 5) ^ (i << 11)) % GLYPHS.length;
      return GLYPHS[(h + GLYPHS.length) % GLYPHS.length];
    };
    function scramble(el, text = el.dataset.text ?? el.textContent, delay = +(el.dataset.delay ?? 0)) {
      el.dataset.text = text;
      el.classList.add("k-scramble");
      cancelAnimationFrame(el._raf);
      if (reduced) { el.textContent = text; return; }
      const chars = [...text];
      const end = delay + 360 + (chars.length - 1) * 32;
      const start = performance.now();
      const frame = (now) => {
        const t = now - start;
        if (t >= end) { el.textContent = text; return; }
        const step = Math.floor(t / 50);
        el.innerHTML = chars.map((c, i) => {
          if (c === " " || t >= delay + 360 + i * 32) return escape(c);
          if (t >= delay + i * 16) return `<i>${escape(glyph(i, step))}</i>`;
          return " ";
        }).join("");
        el._raf = requestAnimationFrame(frame);
      };
      el.textContent = " ".repeat(chars.length);
      el._raf = requestAnimationFrame(frame);
    }

    // ---------- Roll: old letters up and out, new letters up from below ----------
    function word(text, className) {
      const w = document.createElement("span");
      w.className = `k-roll__word ${className}`;
      let i = 0;
      for (const c of text) {
        const s = document.createElement("span");
        s.className = "k-roll__char";
        s.textContent = c === " " ? " " : c;
        if (c !== " ") s.style.setProperty("--i", i++);
        w.append(s);
      }
      return w;
    }
    function roll(el, text, { delay = 0, animate = true } = {}) {
      el.setAttribute("aria-label", text);
      clearTimeout(el._done);
      el.querySelectorAll(".k-roll__word--out").forEach((w) => w.remove());
      const current = el.querySelector(".k-roll__word");
      if (reduced || !animate) {
        el.style.width = "";
        el.replaceChildren(word(text, ""));
        return;
      }
      const from = el.getBoundingClientRect().width;
      if (current) current.className = "k-roll__word k-roll__word--out";
      const next = word(text, "k-roll__word--in");
      next.style.setProperty("--delay", `${delay}ms`);
      el.append(next);
      const to = next.getBoundingClientRect().width;
      el.style.width = `${from}px`;
      el.getBoundingClientRect();
      el.style.width = `${to}px`;
      const letters = Math.max(text.length, current ? current.textContent.length : 0);
      el._done = setTimeout(() => {
        el.querySelectorAll(".k-roll__word--out").forEach((w) => w.remove());
        next.className = "k-roll__word";
        el.style.width = "";
      }, delay + letters * 24 + 340);
    }

    