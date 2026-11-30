/* L'étui animé, avec les lois de la physique.

   L'étui est couché sur la table, face en l'air, l'ouverture au fond. Une main
   qu'on ne voit pas fait deux gestes, et tout le reste suit la pesanteur :
   1. elle tire le couvercle ; la languette glisse sous la face sans la
      traverser, puis, libérée, le couvercle tombe à plat sur la table et y
      rebondit un peu ; la languette, pliée, se détend jusqu'à plat ;
   2. elle soulève le bout de l'étui, qui pivote sur le pli du couvercle ;
      quand la pente dépasse l'angle de frottement d'une carte, elle glisse
      sur le paquet, bascule sur le bord, touche la table, et s'arrête par
      frottement ; puis la main repose l'étui.

   Le mouvement est calculé à l'avance (pas de 0,02 ms, unités : mm, s) puis
   rejoué à 60 images par seconde. Une carte est une tige rigide de 88 mm dans
   le plan vertical (glissement, chute, rotation), avec des contacts à ressort
   et un frottement de Coulomb sur la table, sur le paquet et sur son bord.
   Seuls le petit pivotement des cartes sur la table et leur dérive de côté
   sont ajoutés à la main, proportionnels au chemin parcouru.

   Il se joue une fois quand l'étui entre à l'écran, et à chaque clic ou
   toucher. Si l'appareil demande moins de mouvement, l'état final s'affiche
   directement. */
(function () {
  'use strict';
  var W = 64.5, H = 89.5, D = 19, LANG = 14;          // l'étui (scripts/emballage.py)
  var LC = 88, WC = 63, EP = 0.32, CARTON = 0.4, NB = 54;
  var G = 9810;
  var BORD = 0.75;                                      // jeu entre le paquet et l'ouverture
  var SCENE = 226;                                      // mm sur la largeur du cadre
  var DECALE = { x: 6.6, y: 6.1 };                      // mm, pour centrer ce qui bouge dans le cadre
  var CENTRE = { x: 12, y: 0, z: -14 };
  var CAMERA = 'rotateX(-56deg) rotateY(-52deg)';

  // Les trois cartes du dessus : frottement statique et dynamique sur le paquet,
  // dynamique sur la table, et la petite dérive (pivot en degrés, côté en mm, par mm).
  var MU_S = [0.30, 0.38, 0.46], MU_PAQUET = 0.25, MU_TABLE = [0.30, 0.25, 0.21];
  var PIVOT = [0.30, -0.24, 0.07], COTE = [-0.32, 0.30, 0.03];
  var PENTE = 27 * Math.PI / 180;

  // ------------------------------------------------------------ la simulation

  function adouci(s) { s = Math.max(0, Math.min(1, s)); return s * s * (3 - 2 * s); }

  function simuler() {
    var dt = 2e-5, pas = Math.round(1 / 60 / dt);
    var K = 4e5, C = 2 * 0.8 * Math.sqrt(K), VEPS = 2, I = LC * LC / 12;
    var EPS = 0.3;
    var images = [];

    // Couvercle : angle phi depuis la verticale (0 fermé, pi/2 à plat sur la table).
    function cLang(phi) { return (D * (1 - Math.cos(phi)) - EPS) / LANG; }
    function boutLang(phi) { var c = cLang(phi); return -D * Math.sin(phi) + LANG * Math.sqrt(1 - c * c); }
    var a = 0, b = Math.PI / 2;
    for (var i = 0; i < 50; i++) { var m = (a + b) / 2; if (boutLang(m) > 0) a = m; else b = m; }
    var PHI_LIBRE = b;

    var T_MAIN = 0.35, DUREE_MAIN = 0.6;
    var phi = 0, dphi = 0, lam = Math.acos(cLang(0)), dlam = 0, libre = false, couvercleRepos = -1;
    var T_LEVE = -1, T_POSE = -1, DUREE_LEVE = 1.6, DUREE_POSE = 0.7;
    var beta = 0, dbeta = 0;

    var cartes = [];
    for (var k = 0; k < 3; k++) {
      cartes.push({ k: k, actif: false, fini: false, z: 0, y: 0, th: 0, vz: 0, vy: 0, w: 0,
                    appui: CARTON + (NB - 1 - k) * EP, sol: 0.5 + 0.4 * k, chemin: 0, repos: 0 });
    }

    function versMonde(zb, yb) {
      return { z: zb * Math.cos(beta) - yb * Math.sin(beta), y: zb * Math.sin(beta) + yb * Math.cos(beta) };
    }
    function versBoite(z, y) {
      return { z: z * Math.cos(beta) + y * Math.sin(beta), y: -z * Math.sin(beta) + y * Math.cos(beta) };
    }
    function placerDansBoite(c) {
      var p = versMonde(BORD + LC / 2, c.appui);
      c.z = p.z; c.y = p.y; c.th = Math.PI + beta;
      c.vz = -dbeta * p.y; c.vy = dbeta * p.z; c.w = dbeta;
    }
    cartes.forEach(placerDansBoite);

    function force(c, pz, py, nz, ny, sz, sy, pen, mu, F) {
      var vz = c.vz - c.w * (py - c.y) - sz, vy = c.vy + c.w * (pz - c.z) - sy;
      var vn = vz * nz + vy * ny, tz = ny, ty = -nz, vt = vz * tz + vy * ty;
      var N = K * pen - C * vn;
      if (N <= 0) return false;
      var Ft = -mu * N * Math.tanh(vt / VEPS);
      var fz = N * nz + Ft * tz, fy = N * ny + Ft * ty;
      F.z += fz; F.y += fy; F.t += (pz - c.z) * fy - (py - c.y) * fz;
      return true;
    }

    var t = 0, n = 0, fin = -1;
    while (fin < 0 || t < fin) {
      // La main sur le couvercle, puis la pesanteur.
      if (!libre) {
        if (t >= T_MAIN) {
          var nphi = PHI_LIBRE * adouci((t - T_MAIN) / DUREE_MAIN);
          dphi = (nphi - phi) / dt; phi = nphi;
          var nlam = phi + Math.acos(cLang(phi));
          dlam = (nlam - lam) / dt; lam = nlam;
          if (t >= T_MAIN + DUREE_MAIN) { libre = true; dphi = 0; }
        }
      } else {
        dphi += (1.5 * G / D * Math.sin(phi) - 14 * dphi) * dt;
        phi += dphi * dt;
        if (phi >= Math.PI / 2) {
          phi = Math.PI / 2;
          dphi = dphi > 0 ? -0.3 * dphi : dphi;
          if (Math.abs(dphi) < 0.4) dphi = 0;
        }
        dlam += (-900 * lam - 21 * dlam) * dt;
        lam += dlam * dt;
        var lmin = phi - Math.acos(Math.max(-1, Math.min(1, -D * Math.cos(phi) / LANG)));
        if (lam < lmin) { lam = lmin; if (dlam < 0) dlam = 0; }
        if (couvercleRepos < 0 && phi === Math.PI / 2 && dphi === 0 && Math.abs(dlam) < 0.05 && Math.abs(lam) < 0.01) {
          couvercleRepos = t; T_LEVE = t + 0.3;
        }
      }

      // La main sur l'étui.
      var nbeta = 0;
      if (T_LEVE >= 0 && t >= T_LEVE) nbeta = PENTE * adouci((t - T_LEVE) / DUREE_LEVE);
      if (T_POSE >= 0 && t >= T_POSE) nbeta = PENTE * (1 - adouci((t - T_POSE) / DUREE_POSE));
      dbeta = (nbeta - beta) / dt; beta = nbeta;

      // Les cartes.
      var toutesFinies = true;
      cartes.forEach(function (c, k) {
        if (!c.actif) {
          var avant = k === 0 || cartes[k - 1].fini;      // jamais deux cartes en vol : elles ne se traversent pas
          if (avant && Math.tan(beta) >= MU_S[k]) c.actif = true;
          else { placerDansBoite(c); toutesFinies = false; return; }
        }
        if (c.fini) return;
        toutesFinies = false;
        var az = Math.cos(c.th), ay = Math.sin(c.th);
        var tete = { z: c.z + az * LC / 2, y: c.y + ay * LC / 2 }, queue = { z: c.z - az * LC / 2, y: c.y - ay * LC / 2 };
        var F = { z: 0, y: -G, t: 0 }, surTable = false;
        var nbz = -Math.sin(beta), nby = Math.cos(beta);
        [tete, queue].forEach(function (p) {
          if (p.y < c.sol && force(c, p.z, p.y, 0, 1, 0, 0, c.sol - p.y, MU_TABLE[k], F)) surTable = true;
          var q = versBoite(p.z, p.y);
          if (q.z >= BORD && q.z <= BORD + LC && q.y < c.appui && q.y > c.appui - 3) {
            force(c, p.z, p.y, nbz, nby, -dbeta * p.y, dbeta * p.z, c.appui - q.y, MU_PAQUET, F);
          }
        });
        var qt = versBoite(tete.z, tete.y);
        if (qt.z < BORD) {                             // la tête dépasse : appui sur le bord du paquet
          var E = versMonde(BORD, c.appui), rz = E.z - c.z, ry = E.y - c.y;
          var proj = rz * az + ry * ay, ncz = ay, ncy = -az, d = rz * ncz + ry * ncy;
          if (Math.abs(proj) <= LC / 2 && d > 0 && d < 3) {
            force(c, c.z + proj * az, c.y + proj * ay, ncz, ncy, -dbeta * E.y, dbeta * E.z, d, MU_PAQUET, F);
          }
        }
        c.vz += F.z * dt; c.vy += F.y * dt; c.w += F.t / I * dt;
        c.z += c.vz * dt; c.y += c.vy * dt; c.th += c.w * dt;
        if (versBoite(queue.z, queue.y).z < BORD + LC / 2) c.sortie = true;
        if (surTable) c.chemin += Math.abs(c.vz) * dt;
        if (versBoite(queue.z, queue.y).z < 0 && surTable && Math.hypot(c.vz, c.vy) < 0.5 && Math.abs(c.w) < 0.02) {
          if ((c.repos += dt) > 0.05) { c.fini = true; c.vz = c.vy = c.w = 0; }
        } else c.repos = 0;
      });
      if (toutesFinies && T_LEVE >= 0 && T_POSE < 0 && beta > 0.9 * PENTE) T_POSE = t + 0.35;
      if (T_POSE >= 0 && fin < 0) fin = T_POSE + DUREE_POSE + 0.5;

      if (n % pas === 0) {
        images.push({ beta: beta, phi: phi, lam: lam, cartes: cartes.map(function (c) {
          return { z: c.z, y: c.y, th: c.th, psi: PIVOT[c.k] * c.chemin * Math.PI / 180, x: COTE[c.k] * c.chemin, sol: c.sol };
        }) });
      }
      t += dt; n++;
      if (t > 12) break;                               // garde-fou
    }
    return images;
  }

  // ------------------------------------------------------------ l'affichage

  function V(x, y, z) { return { x: x, y: y, z: z }; }
  function rotBoite(p, beta) {
    return V(p.x, p.z * Math.sin(beta) + p.y * Math.cos(beta), p.z * Math.cos(beta) - p.y * Math.sin(beta));
  }
  function lacet(p, psi) {
    return V(p.x * Math.cos(psi) + p.z * Math.sin(psi), p.y, -p.x * Math.sin(psi) + p.z * Math.cos(psi));
  }
  function plus(a, b, s) { return V(a.x + b.x * s, a.y + b.y * s, a.z + b.z * s); }

  // Une pièce plate : son coin haut gauche O et ses axes (x de l'image, y de
  // l'image vers le bas, normale du côté visible), en mm et y vers le haut.
  function poser(el, O, ex, ey, ez, u) {
    el.style.transform = 'matrix3d(' + [ex.x, -ex.y, ex.z, 0, ey.x, -ey.y, ey.z, 0, ez.x, -ez.y, ez.z, 0,
      O.x * u, -O.y * u, O.z * u, 1].map(function (v) { return +v.toFixed(5); }).join(',') + ')';
  }
  function taille(el, l, h, u) { el.style.width = l * u + 'px'; el.style.height = h * u + 'px'; }

  function monter(el) {
    var base = el.getAttribute('data-images');
    var src = (el.getAttribute('data-cartes') || '').split(',').map(function (s) { return s.trim(); });
    function piece(cls, img) {
      var d = document.createElement('div');
      d.className = cls;
      if (img) d.innerHTML = '<img src="' + img + '" alt="" draggable="false">';
      monde.appendChild(d);
      return d;
    }
    el.innerHTML = '<div class="ea-scene"><div class="ea-monde"></div></div>';
    var scene = el.firstChild, monde = scene.firstChild;
    var p = {
      ombreBoite: piece('ea-ombre'),
      ombres: [0, 1, 2].map(function () { return piece('ea-ombre'); }),
      paquet: piece('ea-recto', src[3]),
      cartes: [2, 1, 0].map(function (k) { return piece('ea-recto', src[k]); }).reverse(),
      face: piece('', base + 'face.webp'),
      cote: piece('', base + 'cote.webp'),
      fond: piece('ea-fond'),
      dedans: piece('ea-interieur'),
      dessus: piece('', base + 'couvercle.webp'),
      languette: piece('ea-languette')
    };
    p.cote.insertAdjacentHTML('beforeend', '<div class="ea-ombre-cote"></div>');

    var images = null, depart = 0, raf = 0;
    function dessiner(f) {
      var u = el.clientWidth / SCENE;
      scene.style.perspective = (1100 * u).toFixed(1) + 'px';
      monde.style.left = (el.clientWidth / 2 + DECALE.x * u).toFixed(1) + 'px';
      monde.style.top = (el.clientHeight / 2 + DECALE.y * u).toFixed(1) + 'px';
      monde.style.transform = CAMERA + ' translate3d(' + (-CENTRE.x * u) + 'px,' + (CENTRE.y * u) + 'px,' + (-CENTRE.z * u) + 'px)';
      var bx = function (O, ex, ey, ez, piece_, l, h) {
        taille(piece_, l, h, u);
        poser(piece_, rotBoite(O, f.beta), rotBoite(ex, f.beta), rotBoite(ey, f.beta), rotBoite(ez, f.beta), u);
      };
      var X = V(1, 0, 0), Y = V(0, 1, 0), Z = V(0, 0, 1);
      bx(V(-W / 2, D, 0), X, Z, Y, p.face, W, H);
      bx(V(W / 2, D, 0), V(0, -1, 0), Z, X, p.cote, D, H);
      bx(V(-W / 2, D, H), X, V(0, -1, 0), Z, p.fond, W, D);
      bx(V(-WC / 2, CARTON + (NB - 3) * EP - 0.15, BORD), X, Z, Y, p.paquet, WC, LC);
      // L'ombre de l'étui, à plomb sur la table.
      taille(p.ombreBoite, W + 2, H * Math.cos(f.beta) + 1, u);
      poser(p.ombreBoite, V(-W / 2 - 1, 0.05, -0.5), X, Z, Y, u);
      p.ombreBoite.style.opacity = (0.45 * (1 - f.beta / 1.2)).toFixed(3);

      // Le couvercle et sa languette.
      var d = V(0, Math.cos(f.phi), -Math.sin(f.phi)), nrm = V(0, Math.sin(f.phi), Math.cos(f.phi));
      var bord = plus(V(0, 0, 0), d, D), moinsD = plus(V(0, 0, 0), d, -1);
      taille(p.dedans, W, D, u); poser(p.dedans, plus(bord, X, -W / 2), X, moinsD, nrm, u);
      taille(p.dessus, W, D, u); poser(p.dessus, plus(bord, X, W / 2), V(-1, 0, 0), moinsD, plus(V(0, 0, 0), nrm, -1), u);
      var g = V(0, Math.cos(f.lam) * d.y + Math.sin(f.lam) * nrm.y, Math.cos(f.lam) * d.z + Math.sin(f.lam) * nrm.z);
      taille(p.languette, W * 0.92, LANG, u);
      poser(p.languette, plus(bord, X, -W * 0.46), X, g, V(0, g.z, -g.y), u);

      // Les cartes, et leur ombre sous elles.
      f.cartes.forEach(function (c, k) {
        var a = V(0, Math.sin(c.th), Math.cos(c.th));          // de la queue vers la tête
        var ey = lacet(V(0, -a.y, -a.z), c.psi), ex = lacet(X, c.psi), ez = lacet(V(0, -a.z, a.y), c.psi);
        var C0 = V(c.x, c.y, c.z);
        var O = plus(plus(C0, ey, -LC / 2), ex, -WC / 2);
        taille(p.cartes[k], WC, LC, u); poser(p.cartes[k], O, ex, ey, ez, u);
        var long = LC * Math.abs(Math.cos(c.th)), haut = c.y - c.sol;
        var ex2 = lacet(X, c.psi), ey2 = lacet(Z, c.psi);
        var O2 = plus(plus(V(c.x, c.sol - 0.15, c.z), ey2, -long / 2), ex2, -WC / 2);
        taille(p.ombres[k], WC, long, u); poser(p.ombres[k], O2, ex2, ey2, Y, u);
        p.ombres[k].style.opacity = (haut > 25 ? 0 : 0.3 * (1 - haut / 25)).toFixed(3);
      });
    }

    function boucle(now) {
      var i = Math.max(0, Math.min(images.length - 1, Math.floor((now - depart) / 1000 * 60)));
      dessiner(images[i]);
      if (i < images.length - 1) raf = requestAnimationFrame(boucle);
    }
    function jouer() {
      if (!images) images = simuler();
      cancelAnimationFrame(raf);
      if (window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches) {
        dessiner(images[images.length - 1]);
        return;
      }
      depart = performance.now();
      raf = requestAnimationFrame(boucle);
    }
    images = simuler();
    dessiner(images[0]);
    el.addEventListener('click', jouer);
    el.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); jouer(); }
    });
    window.addEventListener('resize', function () {
      dessiner(images[depart ? Math.min(images.length - 1, Math.max(0, Math.floor((performance.now() - depart) / 1000 * 60))) : 0]);
    });
    if ('IntersectionObserver' in window) {
      var io = new IntersectionObserver(function (e) { if (e[0].isIntersecting) { jouer(); io.disconnect(); } }, { threshold: 0.5 });
      io.observe(el);
    } else jouer();
    el._etuiAnime = { images: images, dessiner: dessiner, arreter: function () { cancelAnimationFrame(raf); } };   // pour les essais
  }

  function tout() { document.querySelectorAll('.etui-anime[data-images]').forEach(monter); }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', tout);
  else tout();
})();
