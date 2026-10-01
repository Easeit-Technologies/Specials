// Vanilla helpers reused from bundle/platforms/web/example.html.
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


    function circle(el) {
      const text = el.dataset.text, n = [...text].length, delay = +(el.dataset.delay ?? 0);
      const ring = document.createElement("div");
      ring.className = "k-circle__ring";
      [...text].forEach((c, i) => {
        ring.insertAdjacentHTML("beforeend",
          `<span class="k-circle__slot" style="--a:${(i + 0.5) * 360 / n}deg"><span class="k-circle__mask"><span style="--i:${i};--delay:${delay}ms">${c === " " ? "&nbsp;" : escape(c)}</span></span></span>`);
      });
      const r = 62 - 8, arm = r - 16 * 1.1;
      const lines = [0, 45, 90, 135].map((deg) => {
        const a = deg * Math.PI / 180, dx = Math.cos(a) * arm, dy = Math.sin(a) * arm;
        return `<line x1="${62 - dx}" y1="${62 - dy}" x2="${62 + dx}" y2="${62 + dy}"/>`;
      }).join("");
      el.style.setProperty("--grow-delay", `${delay + n * 14}ms`);
      el.innerHTML = `<svg viewBox="0 0 124 124" stroke="var(--accent)" stroke-width="3">${lines}</svg>`;
      el.prepend(ring);
    }

