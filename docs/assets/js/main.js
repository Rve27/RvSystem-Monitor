(() => {
  const root = document.documentElement;
  const toggle = document.getElementById('theme-toggle');
  const stored = localStorage.getItem('rvm-theme');
  if (stored) {
    root.dataset.theme = stored;
  } else if (window.matchMedia('(prefers-color-scheme: light)').matches) {
    root.dataset.theme = 'light';
  }

  const syncThemeButton = () => {
    const light = root.dataset.theme === 'light';
    toggle.setAttribute('aria-label', light ? 'Switch to dark theme' : 'Switch to light theme');
    document.querySelector('meta[name="theme-color"]').setAttribute('content', light ? '#f3f5fa' : '#0b0c10');
  };
  syncThemeButton();

  const applyTheme = (next) => {
    root.dataset.theme = next;
    localStorage.setItem('rvm-theme', next);
    syncThemeButton();
  };

  toggle.addEventListener('click', () => {
    const next = root.dataset.theme === 'light' ? 'dark' : 'light';
    if (document.startViewTransition && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      document.startViewTransition(() => applyTheme(next));
    } else {
      applyTheme(next);
    }
  });

  const revealables = document.querySelectorAll('.reveal');
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    revealables.forEach((el) => el.classList.add('is-visible'));
  } else {
    const observer = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        entry.target.classList.add('is-visible');
        observer.unobserve(entry.target);
      });
    }, { rootMargin: '0px 0px -12% 0px', threshold: 0.08 });
    revealables.forEach((el) => observer.observe(el));
  }

  // The total lives in a same-origin file refreshed daily by the update-downloads
  // workflow, so page loads never hit rate-limited third-party APIs.
  const downloadTotal = document.getElementById('download-total');
  if (downloadTotal) {
    const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const fallback = downloadTotal.textContent;
    if (!reduceMotion) downloadTotal.textContent = '0';
    const show = (value) => { downloadTotal.textContent = value.toLocaleString('en-US'); };

    fetch('assets/downloads.json', { cache: 'no-store' })
      .then((response) => {
        if (!response.ok) throw new Error(`downloads: ${response.status}`);
        return response.json();
      })
      .then((data) => {
        const target = data.total;
        if (reduceMotion) {
          show(target);
          return;
        }
        const duration = 1000;
        const t0 = performance.now();
        const tick = (now) => {
          const progress = Math.min(1, (now - t0) / duration);
          // easeOutCubic: fast start, gentle settle — close to the emphasized-decelerated token.
          const eased = 1 - Math.pow(1 - progress, 3);
          show(Math.round(target * eased));
          if (progress < 1) requestAnimationFrame(tick);
          else downloadTotal.classList.add('counted');
        };
        requestAnimationFrame(tick);
      })
      .catch(() => { downloadTotal.textContent = fallback; });
  }

  const links = [...document.querySelectorAll('.site-nav a')];
  const sections = links
    .map((link) => document.querySelector(link.getAttribute('href')))
    .filter(Boolean);

  if (sections.length) {
    const spy = new IntersectionObserver((entries) => {
      entries.forEach((entry) => {
        if (!entry.isIntersecting) return;
        links.forEach((link) => {
          const active = link.getAttribute('href') === `#${entry.target.id}`;
          if (active) link.setAttribute('aria-current', 'true');
          else link.removeAttribute('aria-current');
        });
      });
    }, { rootMargin: '-45% 0px -50% 0px' });
    sections.forEach((section) => spy.observe(section));
  }

  const copyText = async (value) => {
    try {
      if (navigator.clipboard) {
        await navigator.clipboard.writeText(value);
        return true;
      }
    } catch {
      // Rejected when the document loses focus: fall through to the legacy path.
    }

    const area = document.createElement('textarea');
    area.value = value;
    area.readOnly = true;
    area.style.cssText = 'position:fixed;top:-2rem;opacity:0';
    document.body.append(area);
    area.select();
    let copied = false;
    try {
      copied = document.execCommand('copy');
    } catch {
      copied = false;
    }
    area.remove();
    return copied;
  };

  const copyTimers = new Map();
  document.querySelectorAll('.copy-button').forEach((button) => {
    const command = button.closest('.command-line')?.querySelector('code');
    if (!command) return;
    const text = command.textContent.trim();
    const status = button.querySelector('[role="status"]');
    button.setAttribute('aria-label', `Copy ${text}`);

    button.addEventListener('click', async () => {
      const copied = await copyText(text);
      button.classList.toggle('is-copied', copied);
      button.classList.toggle('is-error', !copied);
      status.textContent = copied ? 'Copied to clipboard' : 'Copy failed';
      clearTimeout(copyTimers.get(button));
      copyTimers.set(button, setTimeout(() => {
        button.classList.remove('is-copied', 'is-error');
        status.textContent = '';
      }, 1800));
    });
  });

  const lightbox = document.getElementById('lightbox');
  const lightboxImg = lightbox.querySelector('img');
  const lightboxCaption = lightbox.querySelector('.lightbox-caption');
  const lightboxClose = lightbox.querySelector('.lightbox-close');
  let opener = null;

  const closeLightbox = () => {
    lightbox.hidden = true;
    lightboxImg.removeAttribute('src');
    document.body.style.removeProperty('overflow');
    if (opener) opener.focus();
  };

  document.querySelectorAll('.shot-button').forEach((button) => {
    button.addEventListener('click', () => {
      opener = button;
      lightboxImg.src = button.dataset.full;
      lightboxImg.alt = button.querySelector('img').alt;
      lightboxCaption.textContent = button.dataset.caption;
      // The open animation scales from the thumbnail, so the origin tracks it.
      const box = button.getBoundingClientRect();
      lightbox.style.setProperty('--lb-x', `${Math.round(box.left + box.width / 2)}px`);
      lightbox.style.setProperty('--lb-y', `${Math.round(box.top + box.height / 2)}px`);
      lightbox.hidden = false;
      document.body.style.overflow = 'hidden';
      lightboxClose.focus();
    });
  });

  lightboxClose.addEventListener('click', closeLightbox);
  lightbox.addEventListener('click', (event) => {
    if (event.target === lightbox) closeLightbox();
  });
  document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && !lightbox.hidden) closeLightbox();
  });
})();
