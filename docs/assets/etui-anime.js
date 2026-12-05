/* L'étui animé, dans le respect des lois de la physique.

   L'étui est couché sur la table, face en l'air, l'ouverture au fond. Une main
   qu'on ne voit pas fait trois gestes ; entre ses gestes, seule la pesanteur
   agit, et rien ne traverse rien :
   1. elle tire le couvercle ; la languette glisse sous la face sans la
      traverser ; libéré, le couvercle tombe à plat sous son poids, rebondit
      un peu sur la table, et la languette se déplie jusqu'à plat ;
   2. elle prend les 52 cartes de jeu par le bout (les deux cartes de règle
      restent au fond), les fait glisser hors de l'étui à leur hauteur, sous
      la face, puis pose le paquet sur la table, au-delà du couvercle ouvert ;
   3. elle l'ouvre en demi-cercle : chaque carte tourne à plat autour du même
      point, chacune à sa hauteur dans la pile ; elles se recouvrent sans se
      traverser, chacune repose sur la suivante, presque entièrement sous
      elle, et aucune ne touche l'étui ;
   4. elle prend la carte du dessus de l'éventail (la seule qui soit libre :
      rien ne repose sur elle), la soulève au-dessus de tout, la retourne
      droite et la pose à plat sur l'éventail ; puis la suivante, devenue à
      son tour celle du dessus, et une troisième. Chacune se pose sur ce qui
      est le plus haut sous elle : elle repose dessus sans rien traverser ;
   5. elle reprend la dernière posée, Kanéngchen, la plus forte de la boîte,
      toujours libre : la soulève d'abord droit au-dessus de tout, puis
      l'approche de nous, face à nous, jusqu'à ce qu'elle remplisse le cadre.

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
  var N = 52;                                           // les cartes de jeu ; les 2 cartes de règle restent
  var ANGLE = 176 / (N - 1) * Math.PI / 180;            // un demi-cercle, à 2° près de chaque côté
  var PIVOT = 30;                                       // le point de l'éventail : à 14 mm du bas des cartes
  var PIVOT_Z = -42;                                    // ... posé là, le coin le plus proche reste à 7 mm de l'étui
  var POSE_Z = PIVOT_Z - PIVOT;                         // centre du paquet posé sur la table
  // Places dans le paquet (0 = dessus), comme dans scripts/etui_anime.py (PLACES) :
  // les trois cartes posées sur l'éventail, et celle qui reste au bout, vue en entier.
  var POSEES = [0, 1, 2], BOUT = 3;
  // Où elles se posent : centre (x, et z depuis le point de l'éventail) et rotation.
  var CIBLES = [{ x: -42, z: -64, psi: 14 }, { x: 42, z: -64, psi: -14 }, { x: 0, z: -40, psi: 0 }];
  var COLONNES = 13, LIGNES = 4;                        // la planche des 52 petites cartes
  // La carte qui finit l'animation en remplissant le cadre (MONTE dans scripts/etui_anime.py),
  // la part du cadre qu'elle occupe, et combien plus fin on la peint (elle est agrandie).
  var MONTE = 2, REMPLIT = 0.94, NET_MONTE = 3;   // la carte qui monte : agrandie près de 3 fois par la perspective

  var SCENE = 197;                                      // mm sur la largeur du cadre
  var DECALE = { x: -17.3, y: 3.7 };                     // mm, pour centrer ce qui bouge dans le cadre
  // Au début, la vue est serrée sur l'étui ; elle recule pendant que le paquet
  // sort et s'ouvre. La caméra seule bouge : le mouvement des pièces n'en dépend pas.
  var PRES = { zoom: 1.47, x: 22.5, y: -45.1 };
  var CENTRE = { x: 0, y: 0, z: -30 };
  var CAM_X = -52, CAM_Y = -18;                         // degrés
  var CAMERA = 'rotateX(' + CAM_X + 'deg) rotateY(' + CAM_Y + 'deg)';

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

    var T_MAIN = 0.12, DUREE_MAIN = 0.35;
    var phi = 0, dphi = 0, lam = Math.acos(cLang(0)), dlam = 0, libre = false, atterri = -1;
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
        if (atterri < 0 && phi === Math.PI / 2 && dphi === 0) atterri = t;               // le couvercle est à plat
        if (phi === Math.PI / 2 && dphi === 0 && Math.abs(dlam) < 0.05 && Math.abs(lam) < 0.01) repos = t;
      }
      if (n % pas === 0) couvercle.push({ phi: phi, lam: lam });
      t += dt; n++;
      if (t > 5) break;
    }

    // La main sur les cartes.
    // 5 s en tout. Le paquet part dès que le couvercle est à plat : la languette
    // l'est déjà à 0,1 mm près, sous la carte du bas qui passe à 1 mm.
    var T_TIRE = atterri + 0.05, DUREE_TIRE = 0.5;
    var T_POSE = T_TIRE + DUREE_TIRE, DUREE_POSE = 0.3;
    var T_ETALE = T_POSE + DUREE_POSE + 0.03, DUREE_ETALE = 0.75;
    var T_PRISE = T_ETALE + DUREE_ETALE + 0.05, DUREE_PRISE = 0.42, ECART_PRISE = 0.42;      // la suivante attend que la précédente soit posée
    var T_MONTE = T_PRISE + ECART_PRISE * (POSEES.length - 1) + DUREE_PRISE + 0.12, DUREE_MONTE = 0.85;
    var FIN = T_MONTE + DUREE_MONTE + 0.5;
    var T_RECUL = T_TIRE - 0.3, DUREE_RECUL = T_ETALE + 0.6 * DUREE_ETALE - T_RECUL;
    var DEHORS_Z = -LC / 2 - 3;                         // le bas des cartes à 3 mm de l'ouverture

    function centreEventail(k, psi, y) {                // une carte de l'éventail, autour de son point
      return { x: -PIVOT * Math.sin(psi), y: y, z: PIVOT_Z - PIVOT * Math.cos(psi), psi: psi };
    }
    function couvre(c, x, z) {                          // la carte c est-elle sous le point (x, z) ?
      var rx = x - c.x, rz = z - c.z, cs = Math.cos(c.psi), sn = Math.sin(c.psi);
      return Math.abs(rx * cs - rz * sn) <= WC / 2 && Math.abs(rx * sn + rz * cs) <= LC / 2;
    }
    // L'éventail ouvert, puis la hauteur où chaque carte posée vient reposer :
    // juste au-dessus du plus haut de ce qu'elle recouvre.
    var ouvert = [];
    for (var k = 0; k < N; k++) ouvert.push(centreEventail(k, (k - (N - 1) / 2) * ANGLE, 0.5 + (N - 1 - k) * EP));
    var dessous = ouvert.filter(function (c, k) { return POSEES.indexOf(k) < 0; });
    var cibles = CIBLES.map(function (q) {
      var c = { x: q.x, z: PIVOT_Z + q.z, psi: q.psi * Math.PI / 180 }, haut = 0;
      var cs = Math.cos(c.psi), sn = Math.sin(c.psi);
      for (var i = -6; i <= 6; i++) for (var j = -8; j <= 8; j++) {
        var lx = i * WC / 12, lz = j * LC / 16, x = c.x + lx * cs + lz * sn, z = c.z - lx * sn + lz * cs;
        dessous.forEach(function (d) { if (couvre(d, x, z)) haut = Math.max(haut, d.y); });
      }
      c.y = haut + EP;
      dessous.push(c);
      return c;
    });

    var images = [];
    for (var f = 0; f / 60 <= FIN; f++) {
      var tt = f / 60, c = couvercle[Math.min(f, couvercle.length - 1)];
      var s1 = adouci((tt - T_TIRE) / DUREE_TIRE), s2 = adouci((tt - T_POSE) / DUREE_POSE);
      var s3 = adouci((tt - T_ETALE) / DUREE_ETALE);
      var zc = BORD + LC / 2 + (DEHORS_Z - BORD - LC / 2) * s1 + (POSE_Z - DEHORS_Z) * s2;
      var cartes = [];
      for (var k = 0; k < N; k++) {
        var yBoite = CARTON + (NB - 1 - k) * EP, ySol = 0.5 + (N - 1 - k) * EP;
        var psi = (k - (N - 1) / 2) * ANGLE * s3;
        var q = centreEventail(k, psi, yBoite + (ySol - yBoite) * s2);
        q.z += zc - POSE_Z;
        var i = POSEES.indexOf(k);
        if (i >= 0) {                                   // soulevée, portée, posée
          var u0 = (tt - T_PRISE - i * ECART_PRISE) / DUREE_PRISE;
          var a1 = adouci(u0 / 0.25), a2 = adouci((u0 - 0.25) / 0.5), a3 = adouci((u0 - 0.75) / 0.25);
          var air = 24 + 3 * i, cb = cibles[i];
          if (u0 > 0) {
            var x0 = q.x, z0 = q.z, p0 = q.psi;
            q.y = q.y + (air - q.y) * a1 + (cb.y - air) * a3;
            q.x = x0 + (cb.x - x0) * a2; q.z = z0 + (cb.z - z0) * a2; q.psi = p0 + (cb.psi - p0) * a2;
          }
        }
        q.sol = ySol;
        cartes.push(q);
      }
      images.push({ phi: c.phi, lam: c.lam, cartes: cartes, recul: adouci((tt - T_RECUL) / DUREE_RECUL),
                    monte: Math.max(0, Math.min(1, (tt - T_MONTE) / DUREE_MONTE)) });
    }
    // L'image de la table, juste avant que la carte monte : pour l'image fixe et
    // pour qui a demandé moins de mouvement.
    images.tableau = Math.min(images.length - 1, Math.floor(T_MONTE * 60));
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
  // Chaque pièce est dessinée NET fois plus grande puis réduite d'autant par sa
  // matrice : le navigateur la peint à cette taille, et elle reste nette sur
  // les écrans denses, où une pièce en 3D est sinon peinte trop petite.
  // Pas plus de 2 : Safari (iPhone) peint déjà chaque pièce à la densité de
  // l'écran, si bien qu'à 3 sur un écran 3x chaque pièce pesait 9 fois sa
  // surface, 700 Mo pour l'ensemble, et l'iPhone fermait la page.
  // Les 52 petites cartes de l'éventail ne grossissent jamais (NET_PETITE) :
  // leur image n'a que 180 px de large, l'écran en montre déjà autant.
  var NET = window.__etuiNet || Math.max(1, Math.min(2, Math.ceil(window.devicePixelRatio || 1)));
  var NET_PETITE = 1;
  function poser(el, O, ex, ey, ez, u, net) {
    var k = 1 / (net || NET);
    el.style.transform = 'matrix3d(' + [ex.x * k, -ex.y * k, ex.z * k, 0, ey.x * k, -ey.y * k, ey.z * k, 0, ez.x * k, -ez.y * k, ez.z * k, 0,
      O.x * u, -O.y * u, O.z * u, 1].map(function (v) { return +v.toFixed(6); }).join(',') + ')';
  }
  function taille(el, l, h, u, net) { el.style.width = l * u * (net || NET) + 'px'; el.style.height = h * u * (net || NET) + 'px'; }

  // Tourner un vecteur comme la caméra (rotateX puis rotateY, repère CSS, y vers
  // le bas), ou à l'inverse.
  function rx(v, a) { return V(v.x, v.y * Math.cos(a) - v.z * Math.sin(a), v.y * Math.sin(a) + v.z * Math.cos(a)); }
  function ry(v, a) { return V(v.x * Math.cos(a) + v.z * Math.sin(a), v.y, -v.x * Math.sin(a) + v.z * Math.cos(a)); }
  function versMondeCss(v) { return ry(rx(v, -CAM_X * Math.PI / 180), -CAM_Y * Math.PI / 180); }
  function cssVersPhysique(v) { return V(v.x, -v.y, v.z); }
  function unitaire(v) { var n = Math.hypot(v.x, v.y, v.z); return V(v.x / n, v.y / n, v.z / n); }
  function melange(a, b, t) { return V(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t); }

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
    var p = { ombreBoite: piece('ea-ombre'), ombre: piece('ea-ombre'), paquet: piece('ea-recto', base + 'cartes/dos.webp'), cartes: [] };
    for (var k = N - 1; k >= 0; k--) {
      if (k === BOUT || POSEES.indexOf(k) >= 0) { p.cartes[k] = piece('ea-recto', base + 'cartes/' + k + '.webp'); continue; }   // la carte MONTE est en très grand
      p.cartes[k] = piece('ea-recto ea-petite');
      p.cartes[k].style.backgroundImage = 'url("' + base + 'cartes/planche.webp")';
      p.cartes[k].style.backgroundPosition = (k % COLONNES) / (COLONNES - 1) * 100 + '% ' + Math.floor(k / COLONNES) / (LIGNES - 1) * 100 + '%';
    }
    p.face = piece('', base + 'face.webp');
    p.cote = piece('', base + 'cote.webp');
    p.fond = piece('ea-fond');
    p.dedans = piece('ea-interieur');
    p.dessus = piece('', base + 'couvercle.webp');
    p.languette = piece('ea-languette');
    p.cote.insertAdjacentHTML('beforeend', '<div class="ea-ombre-cote"></div>');

    var X = V(1, 0, 0), Y = V(0, 1, 0), Z = V(0, 0, 1), O0 = V(0, 0, 0);
    function dessiner(f) {
      var r = f.recul, u = el.clientWidth / SCENE * (PRES.zoom + (1 - PRES.zoom) * r);
      var dx = PRES.x + (DECALE.x - PRES.x) * r, dy = PRES.y + (DECALE.y - PRES.y) * r;
      scene.style.perspective = (1100 * u).toFixed(1) + 'px';
      monde.style.left = (el.clientWidth / 2 + dx * u).toFixed(1) + 'px';
      monde.style.top = (el.clientHeight / 2 + dy * u).toFixed(1) + 'px';
      monde.style.transform = CAMERA + ' translate3d(' + (-CENTRE.x * u) + 'px,' + (CENTRE.y * u) + 'px,' + (-CENTRE.z * u) + 'px)';

      // L'étui, couché : z = 0 à l'ouverture, z = H au fond fermé, y = D sur la face.
      taille(p.face, W, H, u); poser(p.face, V(-W / 2, D, 0), X, Z, Y, u);
      taille(p.cote, D, H, u); poser(p.cote, V(W / 2, D, 0), V(0, -1, 0), Z, X, u);
      taille(p.fond, W, D, u); poser(p.fond, V(-W / 2, D, H), X, V(0, -1, 0), Z, u);
      taille(p.paquet, WC, LC, u); poser(p.paquet, V(-WC / 2, CARTON + EP + 0.15, BORD), X, Z, Y, u);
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

      // Les cartes, à plat : centre, hauteur, rotation.
      f.cartes.forEach(function (c, k) {
        var ex = lacet(X, c.psi), ey = lacet(Z, c.psi);
        if (k === MONTE) return montee(c, ex, ey, f.monte, u, dx, dy);
        var O = plus(plus(V(c.x, c.y, c.z), ey, -LC / 2), ex, -WC / 2);
        var net = p.cartes[k].classList.contains('ea-petite') ? NET_PETITE : NET;
        taille(p.cartes[k], WC, LC, u, net); poser(p.cartes[k], O, ex, ey, Y, u, net);
      });
      // Une ombre douce sous le paquet, quand il approche de la table.
      var c0 = f.cartes[N - 1], haut = c0.y - c0.sol;
      var ey0 = lacet(Z, c0.psi), ex0 = lacet(X, c0.psi);
      taille(p.ombre, WC + 4, LC + 4, u);
      poser(p.ombre, plus(plus(V(c0.x, 0.2, c0.z), ey0, -LC / 2 - 2), ex0, -WC / 2 - 2), ex0, ey0, Y, u);
      p.ombre.style.opacity = (c0.z > -LC / 2 - 2 ? 0 : 0.35 * Math.max(0, 1 - haut / 18)).toFixed(3);
    }

    // La carte qui monte (Kanéngchen) : soulevée droit au-dessus de tout (rien ne la couvre,
    // c'est la dernière posée), puis amenée face à nous, au centre du cadre, à
    // la distance où elle le remplit. Cette place se calcule depuis la caméra,
    // donc pour la taille réelle du cadre.
    function montee(c, ex, ey, s, u, dx, dy) {
      var el2 = p.cartes[MONTE], centre = V(c.x, c.y, c.z), ez = Y;
      if (s > 0) {
        var leve = adouci(s / 0.3), vers = adouci((s - 0.2) / 0.8);
        centre = plus(centre, Y, 34 * leve);
        // Où la caméra la veut : face à nous, centrée, assez près pour remplir le cadre.
        var w = el.clientWidth, h = el.clientHeight, persp = 1100 * u;
        var agr = Math.min(REMPLIT * h / (LC * u), REMPLIT * w / (WC * u));
        var zc = persp * (1 - 1 / agr);
        var camPx = V(w / 2 - (w / 2 + dx * u), h / 2 - (h / 2 + dy * u), zc);
        var q = versMondeCss(camPx);
        q = V(q.x + CENTRE.x * u, q.y - CENTRE.y * u, q.z + CENTRE.z * u);
        var but = cssVersPhysique(V(q.x / u, q.y / u, q.z / u));
        var bx = cssVersPhysique(versMondeCss(V(1, 0, 0))), by = cssVersPhysique(versMondeCss(V(0, 1, 0)));
        var bz = cssVersPhysique(versMondeCss(V(0, 0, 1)));
        centre = melange(centre, but, vers);
        ex = unitaire(melange(ex, bx, vers));
        ey = unitaire(melange(ey, by, vers));
        ez = unitaire(melange(Y, bz, vers));
      }
      var O = plus(plus(centre, ey, -LC / 2), ex, -WC / 2);
      taille(el2, WC, LC, u, NET_MONTE); poser(el2, O, ex, ey, ez, u, NET_MONTE);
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
        dessiner(images[images.tableau]);
        return;
      }
      depart = performance.now();
      raf = requestAnimationFrame(boucle);
    }
    el._etuiAnime = { images: images, dessiner: dessiner, arreter: function () { cancelAnimationFrame(raf); } };
    if (el.hasAttribute('data-fixe')) {                 // la table, en image fixe (scripts/etui_anime.py)
      dessiner(images[images.tableau]);
      window.addEventListener('resize', function () { dessiner(images[images.tableau]); });
      return;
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
  }

  function tout() { document.querySelectorAll('.etui-anime[data-images]').forEach(monter); }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', tout);
  else tout();
})();
