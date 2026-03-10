/* ============================================================
   PORTFOLIO — main.js
   ============================================================ */

document.addEventListener('DOMContentLoaded', () => {

  /* ── Scroll Progress ── */
  const progress = document.getElementById('scroll-progress');
  if (progress) {
    window.addEventListener('scroll', () => {
      const pct = (window.scrollY / (document.documentElement.scrollHeight - window.innerHeight)) * 100;
      progress.style.width = pct + '%';
    }, { passive: true });
  }

  /* ── Navbar Blur on Scroll ── */
  const navbar = document.getElementById('navbar');
  if (navbar) {
    window.addEventListener('scroll', () => {
      navbar.classList.toggle('scrolled', window.scrollY > 60);
    }, { passive: true });
  }

  /* ── Hamburger Menu ── */
  const ham = document.getElementById('hamburger');
  const menu = document.getElementById('mobile-menu');
  const lines = document.querySelectorAll('.ham-line');
  let menuOpen = false;
  if (ham && menu) {
    ham.addEventListener('click', () => {
      menuOpen = !menuOpen;
      menu.classList.toggle('hidden', !menuOpen);
      // animate to X
      if (menuOpen) {
        lines[0].style.cssText = 'transform:translateY(7px) rotate(45deg)';
        lines[1].style.cssText = 'opacity:0';
        lines[2].style.cssText = 'transform:translateY(-7px) rotate(-45deg)';
      } else {
        lines.forEach(l => l.style.cssText = '');
      }
    });
    // close on link click
    menu.querySelectorAll('a').forEach(a => a.addEventListener('click', () => {
      menuOpen = false; menu.classList.add('hidden');
      lines.forEach(l => l.style.cssText = '');
    }));
  }

  /* ── Smooth Scroll ── */
  document.querySelectorAll('a[href^="#"]').forEach(a => {
    a.addEventListener('click', e => {
      const target = document.querySelector(a.getAttribute('href'));
      if (!target) return;
      e.preventDefault();
      window.scrollTo({ top: target.getBoundingClientRect().top + window.scrollY - 80, behavior: 'smooth' });
    });
  });

  /* ── Scroll Reveal (IntersectionObserver) ── */
  const reveals = document.querySelectorAll('.reveal');
  if (reveals.length) {
    const ro = new IntersectionObserver(entries => {
      entries.forEach(e => {
        if (!e.isIntersecting) return;
        const delay = parseFloat(e.target.dataset.delay || 0) * 1000;
        setTimeout(() => e.target.classList.add('visible'), delay);
        ro.unobserve(e.target);
      });
    }, { threshold: 0.1, rootMargin: '0px 0px -40px 0px' });
    reveals.forEach(el => ro.observe(el));
  }

  /* ── Skill Bars ── */
  const bars = document.querySelectorAll('.skill-fill');
  if (bars.length) {
    const bo = new IntersectionObserver(entries => {
      entries.forEach(e => {
        if (!e.isIntersecting) return;
        setTimeout(() => { e.target.style.width = e.target.dataset.w + '%'; }, 250);
        bo.unobserve(e.target);
      });
    }, { threshold: 0.5 });
    bars.forEach(b => bo.observe(b));
  }

  /* ── Dark Mode ── */
  const themeBtn = document.getElementById('theme-btn');
  const themeIcon = document.getElementById('theme-icon');
  let dark = localStorage.getItem('theme') === 'dark';

  function applyTheme(d) {
    document.body.classList.toggle('dark', d);
    document.documentElement.classList.toggle('dark', d);
    if (themeIcon) themeIcon.className = d ? 'fa fa-sun text-yellow-300 text-sm' : 'fa fa-moon text-sm';
  }
  applyTheme(dark);

  if (themeBtn) {
    themeBtn.addEventListener('click', () => {
      dark = !dark;
      localStorage.setItem('theme', dark ? 'dark' : 'light');
      applyTheme(dark);
    });
  }

  /* ── Palette Switcher ── */
  window.setPalette = (p) => {
    document.documentElement.removeAttribute('data-palette');
    document.body.removeAttribute('data-palette');
    if (p !== 'evergreen') {
      document.documentElement.setAttribute('data-palette', p);
      document.body.setAttribute('data-palette', p);
    }
    // dark mode is separate
    if (p === 'dark') { dark = true; applyTheme(true); }
    else { /* keep current dark state */ }
    localStorage.setItem('palette', p);
  };
  window.toggleDark = () => { dark = !dark; localStorage.setItem('theme', dark ? 'dark' : 'light'); applyTheme(dark); };

  const savedPalette = localStorage.getItem('palette');
  if (savedPalette && savedPalette !== 'evergreen') setPalette(savedPalette);

  /* ── Active Nav on Scroll ── */
  const sections = document.querySelectorAll('section[id]');
  const navLinks = document.querySelectorAll('.nav-link');
  const sectionObs = new IntersectionObserver(entries => {
    entries.forEach(e => {
      if (e.isIntersecting) {
        const id = e.target.id;
        navLinks.forEach(l => {
          const active = l.getAttribute('href') === '#' + id;
          l.style.color = active ? 'var(--c-accent)' : '';
        });
      }
    });
  }, { threshold: 0.45 });
  sections.forEach(s => sectionObs.observe(s));

  /* ── Hero Parallax ── */
  const heroSection = document.getElementById('home');
  if (heroSection) {
    window.addEventListener('scroll', () => {
      if (window.scrollY > window.innerHeight) return;
      const el = heroSection.querySelector('.hero-content');
      if (el) {
        el.style.transform = `translateY(${window.scrollY * 0.28}px)`;
        el.style.opacity = 1 - (window.scrollY / window.innerHeight) * 1.3;
      }
    }, { passive: true });
  }

  /* ── Project Card 3D Tilt ── */
  document.querySelectorAll('.proj-card').forEach(card => {
    card.addEventListener('mousemove', e => {
      const r = card.getBoundingClientRect();
      const rx = ((e.clientY - r.top) / r.height - .5) * 12;
      const ry = ((e.clientX - r.left) / r.width - .5) * -12;
      card.style.transform = `translateY(-10px) rotateX(${rx}deg) rotateY(${ry}deg)`;
    });
    card.addEventListener('mouseleave', () => { card.style.transform = ''; });
  });

});
