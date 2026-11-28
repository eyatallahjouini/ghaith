/* Ghaith v3 (verre dépoli) · interactions et animations (JavaScript natif, aucune librairie).
   Tout est désactivé ou simplifié si l'utilisateur a demandé « réduire les animations ». */
(function () {
  'use strict';
  var doc = document.documentElement;
  var calme = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  function tous(sel, racine) { return Array.prototype.slice.call((racine || document).querySelectorAll(sel)); }
  function lire(cle) { try { return localStorage.getItem(cle); } catch (e) { return null; } }
  function ecrire(cle, v) { try { localStorage.setItem(cle, v); } catch (e) { /* stockage indisponible */ } }

  /* ---------- 1. Barre latérale droite ---------- */
  function initSidebar() {
    var sb = document.querySelector('.sidebar');
    if (!sb) return;

    // Animation d'entrée des liens seulement à la première visite de la session
    try {
      if (!sessionStorage.getItem('ghaith-vu')) { doc.classList.add('premiere'); sessionStorage.setItem('ghaith-vu', '1'); }
    } catch (e) { /* ignore */ }

    // Repliée / dépliée (mémorisé)
    tous('[data-sb-replier]').forEach(function (b) {
      b.addEventListener('click', function () {
        var mini = doc.classList.toggle('sb-mini');
        ecrire('ghaith-sb-mini', mini ? '1' : '0');
        b.setAttribute('aria-expanded', String(!mini));
        setTimeout(placerIndicateur, 340);
      });
    });

    // Tiroir mobile
    function fermer() { doc.classList.remove('sb-ouvert'); }
    tous('[data-sb-ouvrir]').forEach(function (b) {
      b.addEventListener('click', function () { doc.classList.add('sb-ouvert'); setTimeout(placerIndicateur, 50); });
    });
    tous('.sb-fond,[data-sb-fermer]').forEach(function (el) { el.addEventListener('click', fermer); });
    document.addEventListener('keydown', function (e) { if (e.key === 'Escape') fermer(); });

    // Numérote les liens pour l'entrée en cascade
    tous('.sb-lien', sb).forEach(function (a, i) { a.style.setProperty('--i', i); });

    // Indicateur qui glisse vers le lien actif (et suit le survol)
    var ind = sb.querySelector('.sb-indicateur');
    var nav = sb.querySelector('.sb-nav');
    function placer(el) {
      if (!ind || !el) return;
      ind.style.transform = 'translateY(' + (el.offsetTop) + 'px)';
      ind.classList.add('pret');
    }
    function placerIndicateur() { placer(nav && nav.querySelector('.sb-lien.actif')); }
    if (ind) {
      var actif = nav.querySelector('.sb-lien.actif');
      if (actif) {
        // part du haut puis glisse jusqu'au lien actif
        ind.style.transition = 'none';
        ind.style.transform = 'translateY(' + Math.max(0, actif.offsetTop - 60) + 'px)';
        requestAnimationFrame(function () {
          requestAnimationFrame(function () { ind.style.transition = ''; placerIndicateur(); });
        });
        tous('.sb-lien', nav).forEach(function (a) {
          a.addEventListener('mouseenter', function () { if (!calme) placer(a); });
        });
        nav.addEventListener('mouseleave', placerIndicateur);
        window.addEventListener('resize', placerIndicateur);
      }
    }
  }
  // Applique l'état replié AVANT l'affichage pour éviter un saut
  if (lire('ghaith-sb-mini') === '1' && window.innerWidth > 960) doc.classList.add('sb-mini');

  /* ---------- 2. En-têtes qui changent au défilement ---------- */
  function initDefilement() {
    var cibles = tous('.pub-header,.topbar');
    if (!cibles.length) return;
    function maj() { var y = window.scrollY > 12; cibles.forEach(function (c) { c.classList.toggle('defile', y); }); }
    maj();
    window.addEventListener('scroll', maj, { passive: true });
  }

  /* ---------- 3. Révélation au défilement + compteurs + barres ---------- */
  function compter(el) {
    var cible = parseFloat(el.getAttribute('data-count')) || 0;
    if (calme || cible === 0) { el.textContent = el.getAttribute('data-count'); return; }
    var debut = null, duree = 1400, decimales = (el.getAttribute('data-count').split('.')[1] || '').length;
    function pas(t) {
      if (!debut) debut = t;
      var p = Math.min(1, (t - debut) / duree);
      var v = cible * (1 - Math.pow(1 - p, 4));
      el.textContent = v.toFixed(decimales);
      if (p < 1) requestAnimationFrame(pas); else el.textContent = el.getAttribute('data-count');
    }
    requestAnimationFrame(pas);
  }
  function initRevelation() {
    var elements = tous('[data-reveal],[data-count],[data-largeur],.etapes');
    function montrer(el) {
      el.classList.add('vu');
      if (el.hasAttribute('data-count')) compter(el);
      if (el.hasAttribute('data-largeur')) el.style.width = el.getAttribute('data-largeur') + '%';
      if (el.classList.contains('etapes')) el.style.setProperty('--progres', el.getAttribute('data-progres') || 0);
    }
    if (!('IntersectionObserver' in window)) { elements.forEach(montrer); return; }
    var obs = new IntersectionObserver(function (entrees) {
      entrees.forEach(function (e) { if (e.isIntersecting) { montrer(e.target); obs.unobserve(e.target); } });
    }, { threshold: 0.15, rootMargin: '0px 0px -40px 0px' });
    elements.forEach(function (el) { obs.observe(el); });
  }

  /* ---------- 4. Titre du hero : les mots apparaissent un par un ---------- */
  function initMots() {
    tous('[data-mots]').forEach(function (titre) {
      if (calme) return;
      var i = 0;
      (function decouper(noeud) {
        Array.prototype.slice.call(noeud.childNodes).forEach(function (n) {
          if (n.nodeType === 3) {
            var frag = document.createDocumentFragment();
            n.textContent.split(/(\s+)/).forEach(function (m) {
              if (!m) return;
              if (/^\s+$/.test(m)) { frag.appendChild(document.createTextNode(m)); return; }
              var s = document.createElement('span');
              s.className = 'mot'; s.style.setProperty('--i', i++); s.textContent = m;
              frag.appendChild(s);
            });
            n.parentNode.replaceChild(frag, n);
          } else if (n.nodeType === 1 && n.tagName !== 'svg') {
            if (n.classList.contains('souligne')) { n.classList.add('mot'); n.style.setProperty('--i', i++); }
            else decouper(n);
          }
        });
      })(titre);
    });
  }

  /* ---------- 5. Ligne du parcours qui se dessine avec le défilement ---------- */
  function initParcours() {
    var ligne = document.querySelector('.parcours-ligne .progres');
    if (!ligne) return;
    var section = ligne.closest('section');
    var longueur = ligne.getTotalLength();
    ligne.style.strokeDasharray = longueur;
    ligne.style.strokeDashoffset = calme ? 0 : longueur;
    if (calme) return;
    function maj() {
      var r = section.getBoundingClientRect(), h = window.innerHeight;
      var p = Math.min(1, Math.max(0, (h * 0.85 - r.top) / (r.height * 0.7)));
      ligne.style.strokeDashoffset = longueur * (1 - p);
    }
    maj();
    window.addEventListener('scroll', maj, { passive: true });
  }

  /* ---------- 6. Vidéos de fond : pause si mouvement réduit ou hors écran ---------- */
  function initVideos() {
    tous('video[data-fond]').forEach(function (v) {
      if (calme) { v.pause(); v.removeAttribute('autoplay'); return; }
      v.muted = true;
      var p = v.play(); if (p && p.catch) p.catch(function () { /* lecture auto refusée : l'affiche reste */ });
      if ('IntersectionObserver' in window) {
        new IntersectionObserver(function (e) { e[0].isIntersecting ? v.play().catch(function () {}) : v.pause(); }).observe(v);
      }
    });
  }

  /* ---------- 7. Micro-interactions ---------- */
  function initOndes() {
    if (calme) return;
    document.addEventListener('pointerdown', function (e) {
      var b = e.target.closest('.btn');
      if (!b) return;
      var r = b.getBoundingClientRect(), d = Math.max(r.width, r.height);
      var o = document.createElement('span');
      o.className = 'onde';
      o.style.width = o.style.height = d + 'px';
      o.style.left = (e.clientX - r.left - d / 2) + 'px';
      o.style.top = (e.clientY - r.top - d / 2) + 'px';
      b.appendChild(o);
      setTimeout(function () { o.remove(); }, 650);
    });
  }
  // Légère inclinaison 3D des cartes de don au survol
  function initInclinaison() {
    if (calme || !window.matchMedia('(hover: hover)').matches) return;
    tous('.don-carte').forEach(function (c) {
      c.addEventListener('pointermove', function (e) {
        var r = c.getBoundingClientRect();
        var x = (e.clientX - r.left) / r.width - 0.5, y = (e.clientY - r.top) / r.height - 0.5;
        c.style.setProperty('--ry', (x * 6).toFixed(2) + 'deg');
        c.style.setProperty('--rx', (-y * 6).toFixed(2) + 'deg');
      });
      c.addEventListener('pointerleave', function () { c.style.setProperty('--rx', '0deg'); c.style.setProperty('--ry', '0deg'); });
    });
  }

  // v3 : reflet lumineux qui suit la souris sur le verre des cartes cliquables
  function initLumiere() {
    if (calme || !window.matchMedia('(hover: hover)').matches) return;
    tous('.don-carte,a.tuile,.etape-carte').forEach(function (c) {
      c.classList.add('lumiere');
      c.addEventListener('pointermove', function (e) {
        var r = c.getBoundingClientRect();
        c.style.setProperty('--mx', (e.clientX - r.left) + 'px');
        c.style.setProperty('--my', (e.clientY - r.top) + 'px');
      });
      c.addEventListener('pointerleave', function () { c.style.setProperty('--mx', '50%'); c.style.setProperty('--my', '-30%'); });
    });
  }

  // v3 (accessibilité) : un tableau qui défile horizontalement doit être atteignable au clavier
  function initTableaux() {
    function maj() {
      tous('.table-wrap').forEach(function (w) {
        if (w.scrollWidth > w.clientWidth + 1) {
          w.tabIndex = 0; w.setAttribute('role', 'region');
          var t = w.closest('.carte'); t = t && t.querySelector('h2');
          w.setAttribute('aria-label', (t ? t.textContent.trim() + ' : ' : '') + 'tableau défilant');
        } else if (w.getAttribute('role') === 'region') {
          w.removeAttribute('tabindex'); w.removeAttribute('role'); w.removeAttribute('aria-label');
        }
      });
    }
    maj(); window.addEventListener('resize', maj);
  }

  /* ---------- 8. Toasts (messages flash) ---------- */
  function initToasts() {
    tous('.toast').forEach(function (t) {
      function sortir() { t.classList.add('sort'); setTimeout(function () { t.remove(); }, 360); }
      var btn = t.querySelector('.fermer');
      if (btn) btn.addEventListener('click', sortir);
      var m = t.querySelector('.minuteur');
      if (m) m.addEventListener('animationend', sortir);
    });
  }

  /* ---------- 9. Formulaires : aperçu photo, afficher le mot de passe, copier ---------- */
  function initDepot() {
    tous('.depot').forEach(function (z) {
      var input = z.querySelector('input[type=file]');
      if (!input) return;
      ['dragenter', 'dragover'].forEach(function (ev) { z.addEventListener(ev, function () { z.classList.add('survol'); }); });
      ['dragleave', 'drop'].forEach(function (ev) { z.addEventListener(ev, function () { z.classList.remove('survol'); }); });
      input.addEventListener('change', function () {
        var f = input.files && input.files[0];
        var ancien = z.querySelector('img.apercu'); if (ancien) ancien.remove();
        var nom = z.querySelector('.nom');
        if (!f) { if (nom) nom.textContent = ''; return; }
        if (nom) nom.textContent = f.name;
        if (f.type.indexOf('image/') === 0) {
          var img = document.createElement('img');
          img.className = 'apercu'; img.alt = '';
          img.src = URL.createObjectURL(f);
          z.appendChild(img);
        }
      });
    });
  }
  function initMotDePasse() {
    tous('[data-basculer]').forEach(function (b) {
      b.addEventListener('click', function () {
        var input = document.getElementById(b.getAttribute('data-basculer'));
        var visible = input.type === 'text';
        input.type = visible ? 'password' : 'text';
        b.setAttribute('aria-pressed', String(!visible));
        b.setAttribute('aria-label', visible ? 'Afficher le mot de passe' : 'Masquer le mot de passe');
      });
    });
  }
  function initCopier() {
    tous('[data-copier]').forEach(function (b) {
      b.addEventListener('click', function () {
        var texte = b.getAttribute('data-copier');
        var lbl = b.querySelector('.lbl') || b;
        var fin = function () { var avant = lbl.textContent; lbl.textContent = 'Copié ✓'; setTimeout(function () { lbl.textContent = avant; }, 1800); };
        if (navigator.clipboard) navigator.clipboard.writeText(texte).then(fin, fin); else fin();
      });
    });
  }
  // Comptes de démo (page de connexion) : remplit le formulaire
  function initDemo() {
    tous('[data-demo-email]').forEach(function (b) {
      b.addEventListener('click', function () {
        document.getElementById('email').value = b.getAttribute('data-demo-email');
        document.getElementById('motDePasse').value = b.getAttribute('data-demo-mdp');
        document.getElementById('motDePasse').focus();
      });
    });
  }
  // Confettis à la confirmation
  function initConfettis() {
    var c = document.querySelector('.confettis');
    if (!c || calme) return;
    var couleurs = ['#9ED2D6', '#F5BFA1', '#9FD8B4', '#B9D4F1', '#F9DDA4'];
    for (var i = 0; i < 28; i++) {
      var p = document.createElement('i');
      var a = Math.random() * Math.PI * 2, d = 120 + Math.random() * 160;
      p.style.background = couleurs[i % couleurs.length];
      p.style.setProperty('--x', Math.cos(a) * d + 'px');
      p.style.setProperty('--y', Math.sin(a) * d - 60 + 'px');
      p.style.setProperty('--r', (Math.random() * 720 - 360) + 'deg');
      p.style.animationDelay = (0.85 + Math.random() * 0.25) + 's';
      c.appendChild(p);
    }
  }
  // Gouttes qui tombent dans le bloc d'appel à l'action
  function initGouttes() {
    var g = document.querySelector('.appel .gouttes');
    if (!g || calme) return;
    for (var i = 0; i < 14; i++) {
      var s = document.createElement('span');
      s.style.left = (Math.random() * 100) + '%';
      s.style.animationDuration = (3 + Math.random() * 3) + 's';
      s.style.animationDelay = (-Math.random() * 5) + 's';
      s.style.opacity = (0.4 + Math.random() * 0.6).toFixed(2);
      g.appendChild(s);
    }
  }

  /* ---------- Démarrage ---------- */
  function demarrer() {
    initSidebar(); initDefilement(); initMots(); initRevelation(); initParcours(); initVideos();
    initOndes(); initInclinaison(); initLumiere(); initTableaux(); initToasts(); initDepot(); initMotDePasse(); initCopier(); initDemo();
    initConfettis(); initGouttes();
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', demarrer); else demarrer();
})();
