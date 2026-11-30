/* L'étui animé, dans le respect des lois de la physique.

   L'étui est couché sur la table, face en l'air, l'ouverture au fond. Une main
   qu'on ne voit pas fait trois gestes ; entre ses gestes, seule la pesanteur
   agit, et rien ne traverse rien :
   1. elle tire le couvercle ; la languette glisse sous la face sans la
      traverser ; libéré, le couvercle tombe à plat sous son poids, rebondit
      un peu sur la table, et la languette se déplie jusqu'à plat ;
   2. elle prend les huit cartes du dessus par le bout, les fait glisser hors
      de l'étui à leur hauteur (sous la face, au-dessus du reste du paquet),
      puis les pose sur la table, au-delà du couvercle ouvert ;
   3. elle les étale en éventail : chaque carte tourne à plat autour du même
      point, chacune à sa hauteur dans la pile, si bien qu'elles se
      recouvrent sans se traverser, et qu'aucune ne touche l'étui.

   La chute du couvercle est intégrée pas à pas (pas de 0,02 ms ; mm, s) ; le
   reste suit des mouvements de main sans à-coup (accélération puis freinage).
   Tout est calculé d'avance puis rejoué à 60 images par seconde.

   Il se joue une fois quand l'étui entre à l'écran, et à chaque clic ou
   toucher. Si l'appareil demande moins de mouvement, l'état final s'affiche
   directement. */
(function () {
  'use strict';
  var W = 64.5, H = 89.5, D = 19, LANG = 14;          // l'étui (scripts/emballage.py)
  var LC = 88, WC = 63, EP = 0.32, CARTON = 0.4, NB = 54;
  var G = 9810;
  var BORD = 0.75;                                      // jeu entre le paquet et l'ouverture
  var N = 8;                                            // cartes sorties
  var ANGLE = 10 * Math.PI / 180;                       // entre deux cartes de l'éventail
  var POSE_Z = -68;                                     // centre du paquet posé sur la table
  var PIVOT = 30;                                       // le point de l'éventail, à 14 mm du bas des cartes

  var SCENE = 165;                                      // mm sur la largeur du cadre
  var DECALE = { x: -3.3, y: -18.4 };                  // mm, pour centrer ce qui bouge dans le cadre
  var CENTRE = { x: 0, y: 0, z: -30 };
  var CAMERA = 'rotateX(-52deg) rotateY(-18deg)';

  function adouci(s) { s = Math.max(0, Math.min(1, s)); return s * s * (3 - 2 * s); }

  // ------------------------------------------------------------ le calcul

  function calculer() {
    var dt = 2e-5, pas = Math.round(1 / 60 / dt), EPS = 0.3;
    // Couvercle : angle phi depuis la verticale (0 fermé, pi/2 à plat sur la table) ;
    // languette : angle lam par rapport au couvercle (pi/2 pliée, 0 à plat dans son prolongement).
    function cLang(phi) { return (D * (1 - Math.cos(phi)) - EPS) / LANG; }
    function boutLang(phi) { var c = cLang(phi); return -D * Math.sin(phi) + LANG * Math.sqrt(1 - c * c); }
    var a = 0, b = Math.PI / 2;
    for (var i = 0; i < 50; i++) { var m = (a + b) / 2; if (boutLang(m) > 0) a = m; else b = m; }
    var PHI_LIBRE = b;                                  // la languette sort de sous la face

    var T_MAIN = 0.35, DUREE_MAIN = 0.6;
    var phi = 0, dphi = 0, lam = Math.acos(cLang(0)), dlam = 0, libre = false;
    var couvercle = [], t = 0, n = 0, repos = -1;
    while (repos < 0 || t < repos) {
      if (!libre) {
        if (t >= T_MAIN) {
          phi = PHI_LIBRE * adouci((t - T_MAIN) / DUREE_MAIN);
          var nlam = phi + Math.acos(cLang(phi));
          dlam = (nlam - lam) / dt; lam = nlam;
          if (t >= T_MAIN + DUREE_MAIN) libre = true;
        }
      } else {
        dphi += (1.5 * G / D * Math.sin(phi) - 14 * dphi) * dt;    // poids, et le pli qui freine
        phi += dphi * dt;
        if (phi >= Math.PI / 2) {                                  // la table : rebond amorti
          phi = Math.PI / 2;
          dphi = dphi > 0 ? -0.3 * dphi : dphi;
          if (Math.abs(dphi) < 0.4) dphi = 0;
        }
        dlam += (-900 * lam - 21 * dlam) * dt;                      // le pli de la languette se détend
        lam += dlam * dt;
        var lmin = phi - Math.acos(Math.max(-1, Math.min(1, -D * Math.cos(phi) / LANG)));
        if (lam < lmin) { lam = lmin; if (dlam < 0) dlam = 0; }      // jamais dans la table
        if (phi === Math.PI / 2 && dphi === 0 && Math.abs(dlam) < 0.05 && Math.abs(lam) < 0.01) repos = t;
      }
      if (n % pas === 0) couvercle.push({ phi: phi, lam: lam });
      t += dt; n++;
      if (t > 5) break;
    }

    // La main sur les cartes.
    var T_TIRE = repos + 0.25, DUREE_TIRE = 1.0;
    var T_POSE = T_TIRE + DUREE_TIRE, DUREE_POSE = 0.5;
    var T_ETALE = T_POSE + DUREE_POSE + 0.15, DUREE_ETALE = 0.9, DECALAGE = 0.05;
    var FIN = T_ETALE + DUREE_ETALE + DECALAGE * N + 0.3;
    var DEHORS_Z = -LC / 2 - 3;                         // le bas des cartes à 3 mm de l'ouverture
    var images = [];
    for (var f = 0; f / 60 <= FIN; f++) {
      var tt = f / 60, c = couvercle[Math.min(f, couvercle.length - 1)];
      var s1 = adouci((tt - T_TIRE) / DUREE_TIRE), s2 = adouci((tt - T_POSE) / DUREE_POSE);
      var zc = BORD + LC / 2 + (DEHORS_Z - BORD - LC / 2) * s1 + (POSE_Z - DEHORS_Z) * s2;
      var cartes = [];
      for (var k = 0; k < N; k++) {
        var yBoite = CARTON + (NB - 1 - k) * EP, ySol = 0.5 + (N - 1 - k) * 0.33;
        var y = yBoite + (ySol - yBoite) * s2;
        var psi = (k - (N - 1) / 2) * ANGLE * adouci((tt - T_ETALE - k * DECALAGE) / DUREE_ETALE);
        cartes.push({ z: zc, y: y, psi: psi, sol: ySol });
      }
      images.push({ phi: c.phi, lam: c.lam, cartes: cartes });
    }
    return images;
  }

  // ------------------------------------------------------------ l'affichage

  function V(x, y, z) { return { x: x, y: y, z: z }; }
  function lacet(p, psi) {
    return V(p.x * Math.cos(psi) + p.z * Math.sin(psi), p.y, -p.x * Math.sin(psi) + p.z * Math.cos(psi));
  }
  function plus(a, b, s) { return V(a.x + b.x * s, a.y + b.y * s, a.z + b.z * s); }

  // Une pièce plate : son coin haut gauche O et ses axes (x de l'image, y de
  // l'image vers le bas, normale du côté visible), en mm, y vers le haut.
  function poser(el, O, ex, ey, ez, u) {
    el.style.transform = 'matrix3d(' + [ex.x, -ex.y, ex.z, 0, ey.x, -ey.y, ey.z, 0, ez.x, -ez.y, ez.z, 0,
      O.x * u, -O.y * u, O.z * u, 1].map(function (v) { return +v.toFixed(5); }).join(',') + ')';
  }
  function taille(el, l, h, u) { el.style.width = l * u + 'px'; el.style.height = h * u + 'px'; }

  function monter(el) {
    var base = el.getAttribute('data-images');
    el.innerHTML = '<div class="ea-scene"><div class="ea-monde"></div></div>';
    var scene = el.firstChild, monde = scene.firstChild;
    function piece(cls, img) {
      var d = document.createElement('div');
      d.className = cls;
      if (img) d.innerHTML = '<img src="' + img + '" alt="" draggable="false">';
      monde.appendChild(d);
      return d;
    }
    var p = { ombreBoite: piece('ea-ombre'), ombre: piece('ea-ombre'), paquet: piece('ea-recto', base + 'cartes/paquet.webp'), cartes: [] };
    for (var k = N - 1; k >= 0; k--) p.cartes[k] = piece('ea-recto', base + 'cartes/' + (k + 1) + '.webp');
    p.face = piece('', base + 'face.webp');
    p.cote = piece('', base + 'cote.webp');
    p.fond = piece('ea-fond');
    p.dedans = piece('ea-interieur');
    p.dessus = piece('', base + 'couvercle.webp');
    p.languette = piece('ea-languette');
    p.cote.insertAdjacentHTML('beforeend', '<div class="ea-ombre-cote"></div>');

    var X = V(1, 0, 0), Y = V(0, 1, 0), Z = V(0, 0, 1), O0 = V(0, 0, 0);
    function dessiner(f) {
      var u = el.clientWidth / SCENE;
      scene.style.perspective = (1100 * u).toFixed(1) + 'px';
      monde.style.left = (el.clientWidth / 2 + DECALE.x * u).toFixed(1) + 'px';
      monde.style.top = (el.clientHeight / 2 + DECALE.y * u).toFixed(1) + 'px';
      monde.style.transform = CAMERA + ' translate3d(' + (-CENTRE.x * u) + 'px,' + (CENTRE.y * u) + 'px,' + (-CENTRE.z * u) + 'px)';

      // L'étui, couché : z = 0 à l'ouverture, z = H au fond fermé, y = D sur la face.
      taille(p.face, W, H, u); poser(p.face, V(-W / 2, D, 0), X, Z, Y, u);
      taille(p.cote, D, H, u); poser(p.cote, V(W / 2, D, 0), V(0, -1, 0), Z, X, u);
      taille(p.fond, W, D, u); poser(p.fond, V(-W / 2, D, H), X, V(0, -1, 0), Z, u);
      taille(p.paquet, WC, LC, u); poser(p.paquet, V(-WC / 2, CARTON + (NB - 1 - N) * EP - 0.15, BORD), X, Z, Y, u);
      taille(p.ombreBoite, W + 2, H + 1, u); poser(p.ombreBoite, V(-W / 2 - 1, 0.05, -0.5), X, Z, Y, u);
      p.ombreBoite.style.opacity = '0.45';

      // Le couvercle et sa languette.
      var d = V(0, Math.cos(f.phi), -Math.sin(f.phi)), nrm = V(0, Math.sin(f.phi), Math.cos(f.phi));
      var bord = plus(O0, d, D), moinsD = plus(O0, d, -1);
      taille(p.dedans, W, D, u); poser(p.dedans, plus(bord, X, -W / 2), X, moinsD, nrm, u);
      taille(p.dessus, W, D, u); poser(p.dessus, plus(bord, X, W / 2), V(-1, 0, 0), moinsD, plus(O0, nrm, -1), u);
      var g = V(0, Math.cos(f.lam) * d.y + Math.sin(f.lam) * nrm.y, Math.cos(f.lam) * d.z + Math.sin(f.lam) * nrm.z);
      taille(p.languette, W * 0.92, LANG, u);
      poser(p.languette, plus(bord, X, -W * 0.46), X, g, V(0, g.z, -g.y), u);

      // Les cartes : à plat, tournées autour du point de l'éventail.
      f.cartes.forEach(function (c, k) {
        var piv = V(0, c.y, c.z + PIVOT);
        var ex = lacet(X, c.psi), ey = lacet(Z, c.psi);
        var O = plus(plus(piv, ey, -(PIVOT + LC / 2)), ex, -WC / 2);
        taille(p.cartes[k], WC, LC, u); poser(p.cartes[k], O, ex, ey, Y, u);
      });
      // Une ombre douce sous le paquet, quand il approche de la table.
      var c0 = f.cartes[N - 1], haut = c0.y - c0.sol;
      var ey0 = lacet(Z, c0.psi), ex0 = lacet(X, c0.psi);
      taille(p.ombre, WC + 4, LC + 4, u);
      poser(p.ombre, plus(plus(V(0, 0.2, c0.z + PIVOT), ey0, -(PIVOT + LC / 2 + 2)), ex0, -WC / 2 - 2), ex0, ey0, Y, u);
      p.ombre.style.opacity = (c0.z > -LC / 2 ? 0 : 0.35 * Math.max(0, 1 - haut / 18)).toFixed(3);
    }

    var images = calculer(), depart = 0, raf = 0;
    function boucle(now) {
      var i = Math.max(0, Math.min(images.length - 1, Math.floor((now - depart) / 1000 * 60)));
      dessiner(images[i]);
      if (i < images.length - 1) raf = requestAnimationFrame(boucle);
    }
    function jouer() {
      cancelAnimationFrame(raf);
      if (window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches) {
        dessiner(images[images.length - 1]);
        return;
      }
      depart = performance.now();
      raf = requestAnimationFrame(boucle);
    }
    dessiner(images[0]);
    el.addEventListener('click', jouer);
    el.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); jouer(); }
    });
    window.addEventListener('resize', function () {
      dessiner(images[depart ? Math.max(0, Math.min(images.length - 1, Math.floor((performance.now() - depart) / 1000 * 60))) : 0]);
    });
    if ('IntersectionObserver' in window) {
      var io = new IntersectionObserver(function (e) { if (e[0].isIntersecting) { jouer(); io.disconnect(); } }, { threshold: 0.5 });
      io.observe(el);
    } else jouer();
    el._etuiAnime = { images: images, dessiner: dessiner, arreter: function () { cancelAnimationFrame(raf); } };
  }

  function tout() { document.querySelectorAll('.etui-anime[data-images]').forEach(monter); }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', tout);
  else tout();
})();
