/* ============================================================
   PORTFOLIO — script.js
   Scroll animations, typewriter, cursor, stats counter, etc.
   ============================================================ */

// ── Custom Cursor ────────────────────────────────────────────
const cursor     = document.getElementById('cursor');
const cursorRing = document.getElementById('cursor-ring');
let raf = null;
let mouseX = 0, mouseY = 0;
let ringX  = 0, ringY  = 0;

document.addEventListener('mousemove', e => {
  mouseX = e.clientX; mouseY = e.clientY;
  if (cursor) { cursor.style.left = mouseX + 'px'; cursor.style.top = mouseY + 'px'; }
});

function animateRing() {
  ringX += (mouseX - ringX) * 0.12;
  ringY += (mouseY - ringY) * 0.12;
  if (cursorRing) {
    cursorRing.style.left = ringX + 'px';
    cursorRing.style.top  = ringY + 'px';
  }
  raf = requestAnimationFrame(animateRing);
}
animateRing();

document.querySelectorAll('a, button, .filter-btn, .nav-link, .tech-card')
  .forEach(el => {
    el.addEventListener('mouseenter', () => {
      if (cursor) { cursor.style.width='22px'; cursor.style.height='22px'; }
      if (cursorRing) { cursorRing.style.width='60px'; cursorRing.style.height='60px'; cursorRing.style.borderColor='rgba(99,179,237,0.6)'; }
    });
    el.addEventListener('mouseleave', () => {
      if (cursor) { cursor.style.width='12px'; cursor.style.height='12px'; }
      if (cursorRing) { cursorRing.style.width='40px'; cursorRing.style.height='40px'; cursorRing.style.borderColor='rgba(99,179,237,0.5)'; }
    });
  });

// ── Navbar ───────────────────────────────────────────────────
const navbar = document.getElementById('navbar');
const navLinks = document.querySelectorAll('.nav-link');
const sections = document.querySelectorAll('section[id]');

window.addEventListener('scroll', () => {
  // Shrink on scroll
  if (window.scrollY > 60) navbar.classList.add('scrolled');
  else                      navbar.classList.remove('scrolled');

  // Active nav link
  let current = '';
  sections.forEach(s => {
    if (window.scrollY >= s.offsetTop - 120) current = s.id;
  });
  navLinks.forEach(l => {
    l.classList.remove('active');
    if (l.getAttribute('href') === '#' + current) l.classList.add('active');
  });
}, { passive: true });

// ── Smooth scroll nav ─────────────────────────────────────────
document.querySelectorAll('a[href^="#"]').forEach(link => {
  link.addEventListener('click', e => {
    e.preventDefault();
    const target = document.querySelector(link.getAttribute('href'));
    if (target) target.scrollIntoView({ behavior: 'smooth', block: 'start' });
  });
});

// ── Mobile hamburger ──────────────────────────────────────────
const hamburger = document.querySelector('.nav-hamburger');
if (hamburger) {
  hamburger.addEventListener('click', () => {
    // Simple toggle for mobile menu — for demo just scroll to top
    window.scrollTo({ top: 0, behavior: 'smooth' });
  });
}

// ── Typewriter Effect ─────────────────────────────────────────
const titles = [
  'Full Stack Developer',
  'UI/UX Enthusiast',
  'Open Source Contributor',
  'Problem Solver',
  'Creative Thinker',
];
const typedEl = document.querySelector('.typed-text');
let titleIdx  = 0, charIdx = 0, deleting = false;

function typeWriter() {
  if (!typedEl) return;
  const current = titles[titleIdx];

  if (!deleting) {
    typedEl.textContent = current.slice(0, charIdx + 1);
    charIdx++;
    if (charIdx === current.length) {
      deleting = true;
      setTimeout(typeWriter, 1800);
      return;
    }
  } else {
    typedEl.textContent = current.slice(0, charIdx - 1);
    charIdx--;
    if (charIdx === 0) {
      deleting = false;
      titleIdx = (titleIdx + 1) % titles.length;
    }
  }
  setTimeout(typeWriter, deleting ? 50 : 90);
}
typeWriter();

// ── Scroll Reveal (IntersectionObserver) ─────────────────────
const revealEls = document.querySelectorAll('.reveal, .reveal-left, .reveal-right, .reveal-scale');

const revealObserver = new IntersectionObserver((entries) => {
  entries.forEach(entry => {
    if (entry.isIntersecting) {
      entry.target.classList.add('visible');
      revealObserver.unobserve(entry.target);
    }
  });
}, { threshold: 0.12, rootMargin: '0px 0px -60px 0px' });

revealEls.forEach(el => revealObserver.observe(el));

// ── Skill Bars ────────────────────────────────────────────────
const skillBars = document.querySelectorAll('.skill-bar-fill');

const skillObserver = new IntersectionObserver((entries) => {
  entries.forEach(entry => {
    if (entry.isIntersecting) {
      const fill = entry.target;
      const pct  = fill.dataset.width;
      fill.style.width = pct + '%';
      skillObserver.unobserve(fill);
    }
  });
}, { threshold: 0.3 });

skillBars.forEach(bar => skillObserver.observe(bar));

// ── Stats Counter ─────────────────────────────────────────────
function animateCounter(el, target, suffix = '') {
  let start = 0;
  const duration = 1800;
  const step = timestamp => {
    if (!start) start = timestamp;
    const progress = Math.min((timestamp - start) / duration, 1);
    const ease = 1 - Math.pow(1 - progress, 3);
    el.textContent = Math.floor(ease * target) + suffix;
    if (progress < 1) requestAnimationFrame(step);
  };
  requestAnimationFrame(step);
}

const statsEl = document.querySelectorAll('.hero-stat-num');
let statsAnimated = false;
const statsObserver = new IntersectionObserver((entries) => {
  entries.forEach(entry => {
    if (entry.isIntersecting && !statsAnimated) {
      statsAnimated = true;
      statsEl.forEach(el => {
        const target = parseInt(el.dataset.target, 10);
        const suffix = el.dataset.suffix || '';
        animateCounter(el, target, suffix);
      });
    }
  });
}, { threshold: 0.5 });
if (statsEl.length) statsObserver.observe(statsEl[0]);

// ── Projects Filter ───────────────────────────────────────────
const filterBtns  = document.querySelectorAll('.filter-btn');
const projectCards = document.querySelectorAll('.project-card[data-category]');

filterBtns.forEach(btn => {
  btn.addEventListener('click', () => {
    filterBtns.forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    const cat = btn.dataset.filter;

    projectCards.forEach(card => {
      const match = cat === 'all' || card.dataset.category === cat;
      card.style.transition = 'opacity 0.35s ease, transform 0.35s ease';
      if (match) {
        card.style.opacity = '1';
        card.style.transform = 'scale(1)';
        card.style.pointerEvents = 'auto';
      } else {
        card.style.opacity = '0.2';
        card.style.transform = 'scale(0.95)';
        card.style.pointerEvents = 'none';
      }
    });
  });
});

// ── Contact Form Validation ───────────────────────────────────
const contactForm = document.getElementById('contactForm');
if (contactForm) {
  contactForm.addEventListener('submit', e => {
    e.preventDefault();
    let valid = true;

    const fields = ['name','email','subject','message'];
    fields.forEach(id => {
      const input = document.getElementById(id);
      const errorEl = document.getElementById(id + 'Error');
      if (!input || !errorEl) return;
      input.classList.remove('error');
      errorEl.classList.remove('show');
      if (!input.value.trim()) {
        input.classList.add('error');
        errorEl.classList.add('show');
        valid = false;
      }
      if (id === 'email' && input.value && !/^[^@]+@[^@]+\.[^@]+$/.test(input.value)) {
        input.classList.add('error');
        errorEl.textContent = 'Please enter a valid email address.';
        errorEl.classList.add('show');
        valid = false;
      }
    });

    if (valid) {
      const successEl = document.getElementById('formSuccess');
      if (successEl) { successEl.classList.add('show'); }
      contactForm.reset();
      setTimeout(() => { if (successEl) successEl.classList.remove('show'); }, 5000);
    }
  });
}

// ── Stagger children with delay classes ───────────────────────
document.querySelectorAll('[data-stagger]').forEach(parent => {
  const children = parent.children;
  Array.from(children).forEach((child, i) => {
    child.style.transitionDelay = (i * 0.09) + 's';
    child.classList.add('reveal');
    revealObserver.observe(child);
  });
});

// ════════════════════════════════════════════════════════════
//  3D TILT  ·  PARALLAX  ·  GLITCH  ·  RIPPLE  ·  MAGNETIC
// ════════════════════════════════════════════════════════════

// ── Utility: map value from one range to another ─────────────
const mapRange = (v, inMin, inMax, outMin, outMax) =>
  ((v - inMin) / (inMax - inMin)) * (outMax - outMin) + outMin;

// ── 3D Mouse-tracking Tilt ───────────────────────────────────
// Applied to: project cards, tech cards, timeline bodies, about quality items
const tiltTargets = document.querySelectorAll(
  '.project-card, .tech-card, .timeline-body, .quality-item, .contact-item'
);

tiltTargets.forEach(el => {
  el.addEventListener('mousemove', e => {
    const rect = el.getBoundingClientRect();
    const x = e.clientX - rect.left;
    const y = e.clientY - rect.top;
    const cx = rect.width  / 2;
    const cy = rect.height / 2;

    const rotY =  mapRange(x, 0, rect.width,  -10, 10);
    const rotX = -mapRange(y, 0, rect.height, -10, 10);

    el.style.transform = `perspective(700px) rotateX(${rotX}deg) rotateY(${rotY}deg) translateZ(6px)`;
    el.style.transition = 'transform 0.08s linear, box-shadow 0.08s linear';

    // Dynamic inner highlight
    const glowX = (x / rect.width)  * 100;
    const glowY = (y / rect.height) * 100;
    el.style.background = `radial-gradient(circle at ${glowX}% ${glowY}%, rgba(99,179,237,0.08) 0%, rgba(255,255,255,0.03) 60%), rgba(255,255,255,0.04)`;
  });

  el.addEventListener('mouseleave', () => {
    el.style.transform = '';
    el.style.transition = 'transform 0.5s cubic-bezier(0.4,0,0.2,1), box-shadow 0.5s ease, background 0.4s ease';
    el.style.background = '';
  });
});

// ── 3D Tilt on Hero Avatar ───────────────────────────────────
const avatarWrap = document.querySelector('.avatar-wrapper');
const heroVisual = document.querySelector('.hero-visual');
if (heroVisual && avatarWrap) {
  heroVisual.addEventListener('mousemove', e => {
    const rect = heroVisual.getBoundingClientRect();
    const x = e.clientX - rect.left;
    const y = e.clientY - rect.top;
    const rotY =  mapRange(x, 0, rect.width,  -15, 15);
    const rotX = -mapRange(y, 0, rect.height, -15, 15);
    avatarWrap.style.transform    = `perspective(600px) rotateX(${rotX}deg) rotateY(${rotY}deg)`;
    avatarWrap.style.transition   = 'transform 0.1s linear';
  });
  heroVisual.addEventListener('mouseleave', () => {
    avatarWrap.style.transform  = '';
    avatarWrap.style.transition = 'transform 0.6s cubic-bezier(0.4,0,0.2,1)';
  });
}

// ── Parallax Blobs on Scroll ─────────────────────────────────
const blob1 = document.querySelector('.blob-1');
const blob2 = document.querySelector('.blob-2');
const blob3 = document.querySelector('.blob-3');

window.addEventListener('scroll', () => {
  const sy = window.scrollY;
  if (blob1) blob1.style.transform = `translate(${sy * 0.05}px, ${sy * 0.08}px) scale(1)`;
  if (blob2) blob2.style.transform = `translate(${-sy * 0.06}px, ${-sy * 0.05}px) scale(1)`;
  if (blob3) blob3.style.transform = `translate(${sy * 0.03}px, ${sy * 0.04}px) scale(1)`;
}, { passive: true });

// ── Parallax Hero Content on Mouse Move ──────────────────────
const heroContent = document.querySelector('.hero-content');
document.addEventListener('mousemove', e => {
  const cx = window.innerWidth  / 2;
  const cy = window.innerHeight / 2;
  const dx = (e.clientX - cx) / cx;
  const dy = (e.clientY - cy) / cy;

  if (heroContent) {
    heroContent.style.transform = `translate(${dx * 6}px, ${dy * 4}px)`;
    heroContent.style.transition = 'transform 0.5s ease';
  }
  // Chips float with parallax depth
  document.querySelectorAll('.float-chip').forEach((chip, i) => {
    const depth = (i + 1) * 5;
    chip.style.transform = `translateY(${dy * depth}px) translateX(${dx * depth}px)`;
  });
});

// ── Glitch Effect on Hero Name ───────────────────────────────
const heroName = document.querySelector('.name-gradient');
if (heroName) {
  // Set data-text for CSS pseudo-elements
  heroName.setAttribute('data-text', heroName.textContent);
  heroName.classList.add('glitch');

  heroName.addEventListener('mouseenter', () => {
    heroName.classList.add('active');
    // Auto-remove after short burst
    setTimeout(() => heroName.classList.remove('active'), 600);
  });
}

// ── Ripple Effect on All Buttons ─────────────────────────────
document.querySelectorAll('.btn, .nav-cta, .filter-btn').forEach(btn => {
  btn.style.position = 'relative';
  btn.style.overflow = 'hidden';

  btn.addEventListener('click', e => {
    const rect   = btn.getBoundingClientRect();
    const size   = Math.max(rect.width, rect.height) * 1.6;
    const x      = e.clientX - rect.left - size / 2;
    const y      = e.clientY - rect.top  - size / 2;

    const ripple = document.createElement('span');
    ripple.className = 'ripple';
    Object.assign(ripple.style, {
      width:  size + 'px',
      height: size + 'px',
      left:   x    + 'px',
      top:    y    + 'px',
    });
    btn.appendChild(ripple);
    ripple.addEventListener('animationend', () => ripple.remove());
  });
});

// ── Magnetic Pull on Primary Buttons ─────────────────────────
document.querySelectorAll('.btn-primary, .nav-cta').forEach(btn => {
  btn.addEventListener('mousemove', e => {
    const rect = btn.getBoundingClientRect();
    const cx   = rect.left + rect.width  / 2;
    const cy   = rect.top  + rect.height / 2;
    const dx   = (e.clientX - cx) * 0.28;
    const dy   = (e.clientY - cy) * 0.28;
    btn.style.transform  = `translate(${dx}px, ${dy}px) scale(1.04)`;
    btn.style.transition = 'transform 0.1s linear';
  });
  btn.addEventListener('mouseleave', () => {
    btn.style.transform  = '';
    btn.style.transition = 'transform 0.5s cubic-bezier(0.34,1.56,0.64,1)';
  });
});

// ── 3D Floating Sections: subtle Y rotation on scroll ────────
const observeSections = document.querySelectorAll('.section');
const sectionObserver = new IntersectionObserver(entries => {
  entries.forEach(entry => {
    const el    = entry.target;
    const ratio = entry.intersectionRatio;
    if (ratio > 0) {
      const tilt = mapRange(ratio, 0, 1, 4, 0);
      el.style.transform  = `perspective(1200px) rotateX(${tilt}deg)`;
      el.style.transition = 'transform 0.6s cubic-bezier(0.4,0,0.2,1)';
    }
  });
}, { threshold: Array.from({ length: 21 }, (_, i) => i * 0.05) });
observeSections.forEach(s => sectionObserver.observe(s));

// ── Cursor color reacts to section bg ────────────────────────
const cursorEl = document.getElementById('cursor');
const sectionColors = {
  hero:       'var(--accent-blue)',
  about:      'var(--accent-purple)',
  skills:     'var(--accent-cyan)',
  projects:   'var(--accent-blue)',
  experience: 'var(--accent-purple)',
  contact:    'var(--accent-pink)',
};
window.addEventListener('scroll', () => {
  let currentSection = 'hero';
  sections.forEach(s => {
    if (window.scrollY >= s.offsetTop - 200) currentSection = s.id;
  });
  if (cursorEl) {
    cursorEl.style.background  = sectionColors[currentSection] || 'var(--accent-blue)';
    cursorEl.style.boxShadow   = `0 0 20px ${sectionColors[currentSection] || 'var(--accent-blue)'}`;
  }
}, { passive: true });

// ── Scroll progress indicator (thin top bar) ─────────────────
const progressBar = document.createElement('div');
Object.assign(progressBar.style, {
  position: 'fixed',
  top: '0', left: '0',
  height: '3px',
  width: '0%',
  background: 'linear-gradient(90deg, #63b3ed, #b794f4, #76e4f7)',
  zIndex: '99999',
  transition: 'width 0.1s linear',
  boxShadow: '0 0 10px rgba(99,179,237,0.7)',
});
document.body.appendChild(progressBar);

window.addEventListener('scroll', () => {
  const scrollTop  = window.scrollY;
  const docHeight  = document.documentElement.scrollHeight - window.innerHeight;
  const pct        = docHeight > 0 ? (scrollTop / docHeight) * 100 : 0;
  progressBar.style.width = pct + '%';
}, { passive: true });

