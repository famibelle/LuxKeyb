/* La carte « Mon voyage » en maquette : VueChemin.kt et VieDuChemin.kt portés
   en canvas, en dp, pour un écran de 411 dp. Deux versions : « avant » (le code
   du 1er janvier 2027, défauts compris) et « apres » (la proposition). */
'use strict';
const Voyage = (() => {
const W = 411, PAS = 134, HAUT = 76, BAS = 124, R = 23, SENTIER = 15, N = 36, H = HAUT + BAS + 35 * PAS;
const LIEUX = 'Miersch,Huelmes,Ansebuerg,Useldeng,Mamer,Nouspelt,Iechternach,Bäerdref,Hohllay,Kallektuffquell,Wollefsschlucht,Schéissendëmpel,Veianen,Klierf,Esch-Sauer,Stauséi,Ourdall,Conzefenn,Réimech,Haff Réimech,Gréiwemaacher,Wuermeldeng,Éinen,Schengen,Belval,Esch-Uelzecht,Déifferdeng,Diddeleng,Rëmeleng,Ellergronn,Rout Bréck,Péitrusdall,Breedewee,Neimënster,Pafendall,Gëlle Fra'.split(',');
const REGIONS = ['GUTTLAND', 'MËLLERDALL', 'ÉISLEK', 'MUSEL', 'MINETT', 'STAD'];
const COUVERT = ['F', 'F', 'F', 'V', 'F', 'M'];
const PI2 = 6.2832, { sin, cos, min, max, abs, sqrt, atan2, PI, floor, hypot } = Math;
const borne = (v, a, b) => max(a, min(b, v));
const cy = i => H - BAS - i * PAS, cx = i => W / 2 + W * .24 * sin(i * 1.05);
const alea = (i, k) => { let h = Math.imul(i, 73856093) ^ Math.imul(k, 19349663); h ^= h >>> 13; h = Math.imul(h, 1274126177); h ^= h >>> 16; return (h & 0xffff) / 65535 };
const bande = o => [o === 5 ? 0 : cy(o * 6 + 5) - PAS / 2, o === 0 ? H : cy(o * 6) + PAS / 2];
const regionDe = y => borne(floor(floor((H - BAS - y) / PAS) / 6), 0, 5);

// ---- Couleurs, saison (Saisons.kt) et nuit (Nuit.kt)
const rgb = h => [1, 3, 5].map(j => parseInt(h.slice(j, j + 2), 16));
const fondu = (a, b, t) => { t = borne(t, 0, 1); return a.map((v, j) => floor(v + (b[j] - v) * t)) };
const C = Object.fromEntries(Object.entries({ POUSSE: '#DCEBA6', OR: '#E8B93F', CUIVRE: '#CE8534', ROUILLE: '#AE5330', RESINEUX: '#3C5E49', BOISNU: '#9D9380', TAPIS: '#A5703A', GEL: '#B8B4A8', HERBE: '#E6F0D4', CHAUME: '#EADCC0', NEIGE: '#F6F4F0' }).map(([k, v]) => [k, rgb(v)]));
let RANG = 11.54; // le 1er janvier
const melange = (...q) => { const u = RANG / 3, i = floor(u) % 4; return fondu(q[i], q[(i + 1) % 4], u - floor(u)) };
let ecartH; const saison = r => { RANG = r; ecartH = r / 3; if (ecartH > 2) ecartH = 4 - ecartH }; saison(RANG);
const neige = o => max(0, 1 - ecartH) * [.82, .92, 1, .66, 1, .78][o];
const feuillage = (e, g) => melange(g < .22 ? fondu(e, C.RESINEUX, .72) : fondu(e, C.BOISNU, .78), fondu(e, C.POUSSE, .42), e, fondu(e, g < .2 ? e : g < .46 ? C.OR : g < .74 ? C.CUIVRE : C.ROUILLE, .8));
const lit = e => melange(fondu(e, C.GEL, .72), fondu(e, C.POUSSE, .3), e, fondu(e, C.TAPIS, .58));
const sol = e => melange(fondu(e, C.NEIGE, .8), fondu(e, C.HERBE, .35), e, fondu(e, C.CHAUME, .5));
const PAPIERS = ['#F2ECDA', '#E9EFE3', '#E4EDE7', '#ECEFDF', '#F3E4D8', '#EBE8EF'].map(rgb);
const VERTS = [['#CBDDB4', '#AECB93', '#8FB375'], ['#B8D2A4', '#96BB81', '#6E9A60'], ['#BBD4C0', '#93B79C', '#6F9A7C'], ['#CBD98E', '#AFC271', '#8EA355'], ['#C6D5A8', '#A6BE7F', '#86A05E'], ['#C3D5B2', '#A6BE95', '#86A179']].map(l => l.map(rgb));
const TOITS = ['#DCD2C6', '#C8BCAC', '#B3A390', '#C17B5A'];
const EAU = '#9BC3D9', EAUCLAIRE = '#CFE4EF', EAUBORD = '#75A0B8', VIVE = '#E7F3F8', ECUME = '#F4FAFC';
const PAPIER = '#FBF8F3', ENCRE = '#1C1C1C', ATTENUEE = '#5F5F5F', BOIS = '#E6C07B', BORD = '#B8894A', CREUX = '#E9E4DA', VERT = '#2E7D32', OMBRE = '#3F2E14';
const NUIT = { papier: '#1B2A38', encre: '#F3EBD8', attenuee: '#AEB8BF', lampe: '#FFD27A', lune: '#E6EEF5', creux: '#7C8790', vide: '#B9B2A4' };
/** Les crans de clarté : ce que la nuit garde du rouge, du vert et du bleu. */
const CRANS = { actuel: [.26, .39, .49], a: [.36, .48, .60], b: [.45, .56, .68], c: [.55, .65, .77] };

let filtre = null; // le cran en cours, ou null le jour
const css = (c, a = 1) => {
  if (typeof c === 'string') c = rgb(c);
  if (filtre) { const s = .72, l = (.213 * c[0] + .715 * c[1] + .072 * c[2]) * (1 - s); c = c.map((v, j) => borne((l + v * s) * filtre[j], 0, 255)) }
  return `rgba(${c.map(Math.round)},${a})`;
};
const vrai = (c, a = 1) => `rgba(${rgb(c)},${a})`; // hors du filtre de nuit

// ---- La route
const xSentier = y => {
  const r = (H - BAS - y) / PAS, i = borne(Math.trunc(r), 0, 35), j = min(35, i + 1);
  if (i === j) return cx(i);
  const u = borne(r - i, 0, 1); let t = u;
  for (let k = 0; k < 3; k++) t -= (t * t * t - 1.5 * t * t + 1.5 * t - u) / (3 * t * t - 3 * t + 1.5);
  t = borne(t, 0, 1); const m = 1 - t;
  return cx(i) * (m * m * m + 3 * m * m * t) + cx(j) * (3 * m * t * t + t * t * t);
};

// ---- L'eau d'aujourd'hui : une abscisse par hauteur
const ANCIENNES = { 0: [.76, .11, 2.3, 7, .4], 1: [.26, .13, 2.7, 8, 1.9], 2: [.64, .17, 3.1, 14, .8], 3: [.84, .07, 5, 22, 2.6], 5: [.44, .17, 2.1, 11, 1.2] };
const xEau = (y, o) => {
  const [b, a, p, , f] = ANCIENNES[o], [haut, bas] = bande(o);
  let x = W * (b + a * sin((bas - y) / PAS / p * PI2 + f));
  const k = borne(min((bas - y) / (.9 * PAS), (y - haut) / (.9 * PAS)), 0, 1);
  if (k < 1) x += ((x < W / 2 ? -.22 * W : 1.22 * W) - x) * (1 - k) ** 2;
  return x;
};
const ANCIENS_BARRAGES = [{ n: 15, r: 54, l: 2.1 }, { n: 12, r: 30, l: 1.2 }];

// ---- L'eau proposée : un fil, de l'amont vers l'aval, qui passe d'équerre
// sous chaque pont. Un nœud est [abscisse en largeurs d'écran, rang de niveau]
// ou { pont: rang } : la position est alors celle de la route à ce rang, et la
// direction sa perpendiculaire.
const yRang = u => H - BAS - u * PAS;
const nouvelles = huelmes => ({
  0: huelmes === 'sans'
    ? [[1.2, 5.35], [.93, 5.0], [.70, 4.3], [.72, 3.6], [.90, 2.85], [.925, 1.9], [.90, 1.1], [.83, .35], [.93, -.2], [1.2, -.5]]
    : [[1.2, 5.35], [.93, 5.0], [.70, 4.3], [.76, 3.5], [.80, 2.95], { pont: 2.45 }, [.40, 2.0], [.42, 1.3], [.27, .6], [.10, .1], [-.2, -.25]],
  1: [[1.2, 11.42], [.97, 11.38], [.76, 11.12], [.60, 10.72], { pont: 10.4 }, [.12, 10.18], [.07, 9.7], [.11, 9.2], [.25, 8.98], { pont: 9.37 }, [.62, 9.62], [.82, 9.4], [.92, 8.8], [.90, 7.9], [.91, 7.1], [1.2, 6.5]],
  2: [[1.2, 17.35], [.95, 17.25], [.78, 16.8], [.70, 16.1], [.74, 15.4], [.70, 14.82], { pont: 14.45 }, [.37, 14.05], [.27, 13.5], [.36, 12.85], { pont: 12.5 }, [.80, 12.22], [.86, 11.9], [1.0, 11.62], [1.2, 11.52]],
  // Avec la ville haute, l'Alzette entre par le haut et sa boucle se resserre
  // au pied du rocher ; les ponts ne bougent pas.
  5: [...(huelmes === 'ville'
    ? [[.60, 36.1], [.53, 35.58], { pont: 35.37 }, [.13, 35.2], [.08, 34.8], [.14, 34.45], { pont: 34.35 }, [.47, 34.3], [.575, 34.02], [.53, 33.72], { pont: 33.45 }]
    : [[1.2, 35.3], [.85, 35.42], { pont: 35.37 }, [.13, 35.2], [.08, 34.8], [.14, 34.45], { pont: 34.35 }, [.52, 34.36], [.68, 34.1], [.60, 33.72], { pont: 33.45 }]), [.22, 33.05], [.16, 32.4], [.33, 31.7], [.38, 31.0], { pont: 30.5 }, [.80, 30.2], [.92, 29.85], [1.2, 29.6]]
});
function tracer(noeuds) {
  const P = noeuds.map(n => {
    if (!n.pont) return { x: n[0] * W, y: yRang(n[1]) };
    const y = yRang(n.pont), x = xSentier(y), dx = xSentier(y - 4) - xSentier(y + 4), l = hypot(dx, 8);
    return { x, y, route: [dx / l, -8 / l], pont: true };
  });
  P.forEach((p, i) => {
    const a = P[max(0, i - 1)], b = P[min(P.length - 1, i + 1)], l = hypot(b.x - a.x, b.y - a.y);
    p.t = [(b.x - a.x) / l, (b.y - a.y) / l];
    if (p.pont) { let n = [-p.route[1], p.route[0]]; if (n[0] * p.t[0] + n[1] * p.t[1] < 0) n = n.map(v => -v); p.t = n }
  });
  const q = [];
  for (let i = 0; i < P.length - 1; i++) {
    const a = P[i], b = P[i + 1], m = hypot(b.x - a.x, b.y - a.y);
    for (let k = 0; k < 40; k++) {
      const t = k / 40, t2 = t * t, t3 = t2 * t, h = [2 * t3 - 3 * t2 + 1, t3 - 2 * t2 + t, -2 * t3 + 3 * t2, t3 - t2];
      q.push([0, 1].map(j => h[0] * (j ? a.y : a.x) + h[1] * m * a.t[j] + h[2] * (j ? b.y : b.x) + h[3] * m * b.t[j]));
    }
  }
  return fil(q, P.filter(p => p.pont));
}
/** Un tracé rééchantillonné tous les 2 dp : la position se lit à une distance. */
function fil(q, ponts = []) {
  const pts = [q[0]]; let reste = 2;
  for (let i = 1; i < q.length; i++) {
    let [ax, ay] = q[i - 1]; const [bx, by] = q[i]; let l = hypot(bx - ax, by - ay);
    while (l >= reste) { ax += (bx - ax) * reste / l; ay += (by - ay) * reste / l; l = hypot(bx - ax, by - ay); pts.push([ax, ay]); reste = 2 }
    reste -= l;
  }
  const L = (pts.length - 1) * 2;
  const en = (s, lat = 0) => {
    const v = borne(s / 2, 0, pts.length - 1.001), i = floor(v), f = v - i, a = pts[i], b = pts[i + 1];
    const p = pts[max(0, i - 2)], n = pts[min(pts.length - 1, i + 3)], l = hypot(n[0] - p[0], n[1] - p[1]) || 1, tx = (n[0] - p[0]) / l, ty = (n[1] - p[1]) / l;
    return { x: a[0] + (b[0] - a[0]) * f - ty * lat, y: a[1] + (b[1] - a[1]) * f + tx * lat, tx, ty };
  };
  const proche = (x, y) => { let m = 1e9, s = 0; pts.forEach((p, i) => { const e = (p[0] - x) ** 2 + (p[1] - y) ** 2; if (e < m) { m = e; s = i * 2 } }); return { dist: sqrt(m), s } };
  const e = { pts, L, en, proche };
  e.ponts = ponts.map(p => ({ x: p.x, y: p.y, route: p.route, s: proche(p.x, p.y).s }));
  return e;
}
const LARGEURS = { 0: 7, 1: 8, 2: 14, 3: 22, 5: 11 };
const mondes = {};
/** Toute l'eau de la proposition, calculée une fois par variante. */
function monde(huelmes) {
  if (mondes[huelmes]) return mondes[huelmes];
  const n = nouvelles(huelmes), m = { r: {} };
  for (const o of [0, 1, 2, 5]) m.r[o] = tracer(n[o]);
  const [h3, b3] = bande(3), q = [];
  for (let y = h3 + 1; y < b3; y += 2) q.push([xEau(y, 3), y]);
  // La Moselle garde son cours ; ses deux sorties s'arrondissent.
  const lisse = q.map((_, i) => { let x = 0, y = 0, k = 0; for (let j = max(0, i - 14); j <= min(q.length - 1, i + 14); j++) { x += q[j][0]; y += q[j][1]; k++ } return [x / k, y / k] });
  m.r[3] = fil(lisse);
  const e2 = m.r[2], mur = (x, u) => e2.proche(x * W, yRang(u)).s;
  m.barrages = [{ s: mur(.70, 14.85), l: 236, r: 46 }, { s: mur(.86, 11.9), l: 44, r: 21 }];
  m.cascade = m.r[1].proche(.70 * W, yRang(10.97)).s;
  return mondes[huelmes] = m;
}
/** Demi-largeur d'un lac à la distance t de son mur (0 au mur, 1 en amont). */
const demiLac = (b, t, w) => w / 2 + (b.r - w / 2) * (t < 0 ? 0 : sqrt(max(0, 1 - t)) * (1 - .25 * t) * (.82 + .18 * min(1, t * 8)) * (t > .75 ? 1 - ((t - .75) * 4) ** 2 * .9 : 1));
const demiEau = (m, o, s) => { let w = LARGEURS[o] / 2; if (o === 2) m.barrages.forEach(b => { const t = (b.s - s) / b.l; if (t >= 0 && t <= 1) w = max(w, demiLac(b, t, LARGEURS[2])) }); if (o === 1) { const d = s - m.cascade; if (d > 0 && d < 46) w += 11 * sin(d / 46 * PI) } return w };

const LACS = [[17, 26, .30, 0], [18, 26, .21, 1], [18, 16, .12, 1], [29, 28, .31, 0]].map(([n, r, e, c]) => { const x = cx(n); return { n, r, x: x + (c || (x < W / 2 ? 1 : -1)) * W * e, y: cy(n) - PAS * .18 } });

function dansLEau(v, x, y, r) {
  const o = borne(floor(Math.trunc((H - BAS - y) / PAS) / 6), 0, 5);
  if (!v.apres) {
    if (ANCIENNES[o] && abs(x - xEau(y, o)) < r * .7 + ANCIENNES[o][3] / 2) return true;
    for (const b of ANCIENS_BARRAGES) {
      const t = (cy(b.n) + PAS * .08 - y) / (b.l * PAS);
      if (t >= 0 && t <= 1 && abs(x - xEau(y, 2)) < b.r * sqrt(1 - t) * (.55 + .45 * sin((1 - t) * 3.14)) + r * .6) return true;
    }
  } else for (const k in v.m.r) {
    const [h, b] = bande(+k); if (y < h - 60 || y > b + 60) continue;
    const p = v.m.r[k].proche(x, y); if (+k === 1 && abs(p.s - v.m.cascade - 8) < 26 && p.dist < r * 1.25 + 30) return true;
    if (p.dist < r * 1.12 + 3 + demiEau(v.m, +k, p.s)) return true;
  }
  return LACS.some(l => ((x - l.x) / l.r) ** 2 + ((y - l.y) / (l.r * .72)) ** 2 < 1 + r / l.r * .6);
}

// ---- Le dessin
let g;
const rond = (x, y, r) => { g.beginPath(); g.arc(x, y, max(0, r), 0, 7); g.fill() };
const ovale = (x0, y0, x1, y1) => { g.beginPath(); g.ellipse((x0 + x1) / 2, (y0 + y1) / 2, abs(x1 - x0) / 2, abs(y1 - y0) / 2, 0, 0, 7); g.fill() };
const boite = (x0, y0, x1, y1, r) => { g.beginPath(); g.roundRect(x0, y0, x1 - x0, y1 - y0, r); g.fill() };
const ligne = (x0, y0, x1, y1) => { g.beginPath(); g.moveTo(x0, y0); g.lineTo(x1, y1); g.stroke() };
const lumiere = (x, y, r, c = NUIT.lampe) => { for (const [k, a] of [[4.6, .1], [2.6, .21], [1, 1]]) { g.fillStyle = vrai(c, a); rond(x, y, r * k) } };
const tourne = (x, y, a, f) => { g.save(); g.translate(x, y); g.rotate(a); f(); g.restore() };

function touffe(x, y, r, i, k) {
  const o = floor(i / 6);
  g.fillStyle = css(OMBRE, .1); rond(x + 1.5, y + 3, r);
  g.fillStyle = css(feuillage(VERTS[o][borne(floor(alea(i, 100 + k) * 3), 0, 2)], alea(i, 170 + k)));
  const l = 1 + (alea(i, 190 + k) - .5) * .5;
  ovale(x - r * l, y - r / l, x + r * l, y + r / l);
  for (let j = 0; j < 4; j++) { const a = alea(i, 110 + k * 4 + j) * PI2, e = r * (.5 + alea(i, 130 + k * 4 + j) * .5); rond(x + cos(a) * e, y + sin(a) * e, r * (.45 + alea(i, 150 + k * 4 + j) * .3)) }
  const n = neige(o); if (n < .08) return;
  g.fillStyle = css('#FBFAF7', min(1, n * 205 * (.72 + alea(i, 310 + k) * .28) / 255));
  ovale(x - r * l * .86, y - r / l, x + r * l * .86, y + r / l * .18);
}
function foret(v, i) {
  const y = cy(i), o = floor(i / 6), deg = (x, yy, r) => abs(x - xSentier(yy)) < r + SENTIER / 2 + 14 || dansLEau(v, x, yy, r);
  const t = []; for (let c = 0; c < 9; c++) for (let q = 0; q < 4; q++) { const k = c * 4 + q; t.push([c, q, k, W * (-.06 + 1.12 * (c + .12 + .76 * alea(i, 400 + k)) / 9), y - PAS * ((q + .1 + .8 * alea(i, 500 + k)) / 4), 15 + alea(i, 600 + k) * 13]) }
  g.fillStyle = css(lit(VERTS[o][2]).map((c, j) => floor(c * [.78, .80, .76][j])));
  for (const [c, q, , x, yy, r] of t) if (!((c + q) % 2) && !deg(x, yy, r * 1.9)) rond(x, yy, r * 1.9);
  for (const [, , k, x, yy, r] of t) if (!deg(x, yy, r)) touffe(x, yy, r, i, k);
}
function vigne(v, x, y, r, i, k) {
  const t = VERTS[floor(i / 6)], e = r * .4, n = 6 + floor(alea(i, 210 + k) * 4), m = (n - 1) / 2, x0 = x - m * e, y0 = y - m * e * .38;
  g.strokeStyle = css(t[2], .27); g.lineWidth = 1.4; if (!v.apres) ligne(x0, y0, x + m * e, y + m * e * .38);
  for (let j = 0; j < n; j++) { const a = x0 + j * e, b = y0 + j * e * .38, c = r * (.17 + alea(i, 220 + k * 10 + j) * .06); if (v.apres && dansLEau(v, a, b, c)) continue; g.fillStyle = css(OMBRE, .1); rond(a + .8, b + 1.8, c); g.fillStyle = css(feuillage(t[borne(floor(alea(i, 230 + k * 10 + j) * 3), 0, 2)], alea(i, 240 + k * 10 + j))); rond(a, b, c) }
}
function maison(x, y, r, i, k) {
  const l = r * (.5 + alea(i, 240 + k) * .5), h = r * (.4 + alea(i, 250 + k) * .45), t = alea(i, 260 + k);
  g.fillStyle = css(OMBRE, .1); boite(x - l + 1.5, y - h + 3, x + l + 1.5, y + h + 3, 3);
  g.fillStyle = css(TOITS[t > .88 ? 3 : borne(floor(t * 3), 0, 2)]); boite(x - l, y - h, x + l, y + h, 3);
  g.fillStyle = css('#FFFFFF', .13); g.fillRect(x - l, y - .9, 2 * l, 1.8);
  if (filtre && alea(i, 270 + k) > .33) lumiere(x + (alea(i, 280 + k) - .5) * l, y + h + 1.2, 1.7);
}
function vegetation(v, y0, y1) {
  for (let i = 0; i < (v.ville ? 30 : N); i++) {
    const y = cy(i); if (y < y0 - PAS * 1.5 || y > y1 + PAS * 1.5) continue;
    const c = COUVERT[floor(i / 6)], x = cx(i);
    if (c === 'F') { foret(v, i); continue }
    for (let k = 0; k < 12; k++) {
      const b = k < 8, gauche = b ? k % 2 === 0 : x > W / 2; let X, r;
      if (b) { const m = k < 4 ? W * (-.04 + alea(i, k) * .06) : W * (.09 + alea(i, k) * .07); X = gauche ? m : W - m; r = k < 4 ? 22 + alea(i, 30 + k) * 14 : 14 + alea(i, 30 + k) * 11 }
      else { const e = W * (.22 + alea(i, 20 + k) * .16); X = gauche ? x - e : x + e; r = 12 + alea(i, 30 + k) * 14 }
      const Y = y - PAS * (.5 - alea(i, 10 + k));
      if (X < -W * .15 || X > W * 1.15 || abs(X - xSentier(Y)) < r + SENTIER / 2 + 30 || dansLEau(v, X, Y, r)) continue;
      if (k % 4 === 0) touffe(X, Y, r * (c === 'V' ? .8 : .7), i, k); else if (c === 'V') vigne(v, X, Y, r, i, k); else maison(X, Y, r, i, k);
    }
  }
}

const trace = pts => { g.beginPath(); pts.forEach((p, i) => i ? g.lineTo(p[0], p[1]) : g.moveTo(p[0], p[1])) };
function peindreEau(pts, w) {
  g.lineCap = g.lineJoin = 'round'; trace(pts);
  for (const [c, a, l] of [[EAUBORD, .43, w + 5], [EAU, 1, w], [EAUCLAIRE, .43, w * .22]]) { g.strokeStyle = css(c, a); g.lineWidth = l; g.stroke() }
}
function mur(x, y, angle, demi) {
  tourne(x, y, angle, () => {
    g.fillStyle = css(OMBRE, .1); boite(-demi, -4.5, demi, 9.5, 2);
    g.fillStyle = css('#D5D2CA'); boite(-demi, -7, demi, 7, 2);
    g.fillStyle = css('#EDEAE3'); g.fillRect(-demi, -7, 2 * demi, 2.2);
    g.fillStyle = css('#B3AFA5'); for (let p = -demi + 5; p < demi - 3; p += 9) g.fillRect(p, 4, 2, 6.5);
  });
}
function lacs() {
  for (const l of LACS) {
    const f = (sx, sy, dy) => { g.beginPath(); for (let j = 0; j <= 28; j++) { const a = j / 28 * PI2, r = l.r * (1 + .17 * sin(3 * a + l.n) + .09 * sin(5 * a + 1.3)); g.lineTo(l.x + cos(a) * r * sx, l.y + sin(a) * r * .72 * sy + dy) } g.fill() };
    g.fillStyle = css(EAUBORD, .35); f(1, 1, 0); g.fillStyle = css(EAU); f(.965, .9, 2.5); g.fillStyle = css(EAUCLAIRE, .5); f(.6, .3, -l.r * .24);
  }
}
function eaux(v, y0, y1) {
  if (!v.apres) {
    for (const o in ANCIENNES) { const [h, b] = bande(+o); if (b < y0 || h > y1) continue; const p = []; for (let y = b; y > h; y -= 6) p.push([xEau(y, o), y]); g.save(); g.beginPath(); g.rect(0, h, W, b - h); g.clip(); peindreEau(p, ANCIENNES[o][3]); g.restore() }
    for (const b of ANCIENS_BARRAGES) {
      const yM = cy(b.n) + PAS * .08, l = b.l * PAS, G = [], D = [];
      for (let j = 0; j <= 24; j++) { const t = j / 24, y = yM - t * l, w = b.r * sqrt(1 - t) * (.55 + .45 * sin((1 - t) * 3.14)), x = xEau(y, 2); G.push([x - w, y]); D.unshift([x + w, y]) }
      const [h, bb] = bande(2); g.save(); g.beginPath(); g.rect(0, h, W, bb - h); g.clip();
      trace([...G, ...D]); g.fillStyle = css(EAUBORD, .39); g.fill();
      const X = xEau(yM - l / 2, 2), Y = yM - l / 2; g.translate(X, Y + 2); g.scale(.95, .99); g.translate(-X, -Y); trace([...G, ...D]); g.fillStyle = css(EAU); g.fill(); g.restore();
      mur(xEau(yM, 2), yM, -atan2(xEau(yM - 8, 2) - xEau(yM + 8, 2), 16), b.r * .78 + 6);
    }
    lacs(); return;
  }
  for (const k in v.m.r) { const o = +k, [h, b] = bande(o); if (b < y0 - 60 || h > y1 + 60) continue; peindreEau(v.m.r[k].pts, LARGEURS[o]) }
  const e = v.m.r[2], nappe = (b, plus) => { for (let s = 0; s <= b.l; s += 2) { const p = e.en(b.s - s); rond(p.x, p.y, min(demiLac(b, s / b.l, 14), s + b.r * .55) + plus) } };
  for (const b of v.m.barrages) {
    const P = e.en(b.s), a = atan2(P.ty, P.tx) - PI / 2, demi = demiLac(b, 0, 14) + 7;
    // Rien ne déborde en aval du mur.
    g.save(); g.beginPath(); g.moveTo(P.x + P.ty * 90, P.y - P.tx * 90); g.lineTo(P.x - P.ty * 90, P.y + P.tx * 90); g.lineTo(P.x - P.ty * 90 - P.tx * 400, P.y + P.tx * 90 - P.ty * 400); g.lineTo(P.x + P.ty * 90 - P.tx * 400, P.y - P.tx * 90 - P.ty * 400); g.clip();
    const c = document.createElement('canvas'), t = g.getTransform(); c.width = g.canvas.width; c.height = g.canvas.height; const G = g; g = c.getContext('2d'); g.setTransform(t);
    g.fillStyle = css(fondu(rgb(EAUBORD), sol(PAPIERS[2]), .5)); nappe(b, 2.5); g.fillStyle = css(EAU); nappe(b, 0);
    g = G; g.save(); g.resetTransform(); g.drawImage(c, 0, 0); g.restore(); g.restore();
    mur(P.x, P.y, a, demi);
  }
  lacs(); rocher(v);
}
/** Le seuil du Schéissendëmpel : la vasque au pied et les blocs de grès. */
function rocher(v) {
  const e = v.m.r[1], s = v.m.cascade;
  for (const [c, a, p] of [[EAUBORD, .43, 2.5], [EAU, 1, 0]]) { g.fillStyle = css(c, 1); g.globalAlpha = a; for (let k = 4; k < 46; k += 2) { const q = e.en(s + k); rond(q.x, q.y, demiEau(v.m, 1, s + k) + p) } g.globalAlpha = 1 }
  // Des blocs de grès de part et d'autre, et deux au milieu qui partagent la chute.
  [[-25, 5.5, 5], [-19, 7.2, -1], [-4.2, 4.3, -2], [4.6, 4.6, -1], [17.5, 7.4, -2], [24, 5.4, 4]].forEach(([lat, r, ds], j) => {
    const q = e.en(s + ds, lat);
    g.fillStyle = css('#4E4A42', .5); rond(q.x + 1, q.y + 2, r); g.fillStyle = css(['#A79C88', '#948A78', '#B5AA96'][j % 3]); rond(q.x, q.y, r); g.fillStyle = css('#7D7465', .55); ovale(q.x - r * .8, q.y + r * .1, q.x + r * .8, q.y + r * .85);
    g.fillStyle = css('#FBFAF7', .85); ovale(q.x - r * .75, q.y - r * .95, q.x + r * .7, q.y);
  });
}

function troncon(i) { g.beginPath(); const a = cy(i), b = cy(i + 1); g.moveTo(cx(i), a); g.bezierCurveTo(cx(i), (a + b) / 2, cx(i + 1), (a + b) / 2, cx(i + 1), b) }
const surTroncon = (i, t) => { const m = 1 - t, a = cx(i), b = cx(i + 1), ya = cy(i), yb = cy(i + 1), ym = (ya + yb) / 2; let dx = 6 * m * t * (b - a), dy = 3 * m * m * (ym - ya) + 3 * t * t * (yb - ym); const l = hypot(dx, dy); return [a * (m ** 3 + 3 * m * m * t) + b * (3 * m * t * t + t ** 3), ya * m ** 3 + ym * (3 * m * m * t + 3 * m * t * t) + yb * t ** 3, dx / l, dy / l] };
function sentier(v, y0, y1) {
  g.lineCap = 'round';
  // La route continue au-delà de la Gëlle Fra : le dernier pont mène quelque part.
  if (v.apres && y0 < cy(35)) {
    const x = cx(35), bout = (c, e, d = 0) => { g.strokeStyle = c; g.lineWidth = e; ligne(x, cy(35) + d, x, -20 + d) }, ok = v.faits >= N;
    bout(css(OMBRE, .1), 20, 2.5); bout(css(ok ? '#A8824F' : '#BFB49E'), 18); bout(css(ok ? '#C9A273' : '#D7CDBA'), 15);
  }
  for (let i = 0; i < N - 1; i++) {
    if (cy(i) < y0 - PAS || cy(i + 1) > y1 + PAS) continue;
    const ok = i < v.faits;
    g.save(); g.translate(0, 2.5); troncon(i); g.strokeStyle = css(OMBRE, .1); g.lineWidth = 20; g.stroke(); g.restore();
    troncon(i); g.strokeStyle = css(ok ? '#A8824F' : '#BFB49E'); g.lineWidth = 18; g.stroke(); g.strokeStyle = css(ok ? '#C9A273' : '#D7CDBA'); g.lineWidth = 15; g.stroke();
    if (ok) { g.strokeStyle = css('#DCBE94'); g.lineWidth = 5.1; let s = .06, k = 0; while (s < .93) { const l = (16 + alea(i, 70 + k) * 18) / 155, a = surTroncon(i, s), b = surTroncon(i, min(1, s + l)); ligne(a[0], a[1], b[0], b[1]); s += l + (12 + alea(i, 90 + k) * 10) / 155; k++ } }
    g.fillStyle = css(ok ? '#A8824F' : '#BFB49E', .59);
    for (let k = 0; k < 5; k++) { const p = surTroncon(i, .12 + .19 * k + alea(i, 40 + k) * .06), c = alea(i, 50 + k) > .5 ? 1 : -1, e = (7.5 + 2 + alea(i, 60 + k) * 4) * c; rond(p[0] + p[3] * e, p[1] - p[2] * e, 1.6 + alea(i, 80 + k) * 1.8) }
    g.fillStyle = css(VERTS[floor(i / 6)][2]);
    for (let k = 0; k < 7; k++) {
      const p = surTroncon(i, .06 + .135 * k + alea(i, 160 + k) * .05), c = k % 2 ? -1 : 1, e = (7.5 + 5 + alea(i, 170 + k) * 5) * c, x = p[0] + p[3] * e, y = p[1] - p[2] * e, r = 4 + alea(i, 180 + k) * 3.5;
      if (v.apres && dansLEau(v, x, y, 1)) continue;
      rond(x, y, r); rond(x + r * .8 * c, y - r * .5, r * .7); rond(x - r * .3 * c, y + r * .8, r * .6);
    }
  }
}
function tablier(x, y, angle, long, ok, neuf) {
  tourne(x, y, angle, () => {
    const l = SENTIER / 2 + 5;
    g.fillStyle = css(OMBRE, neuf ? .26 : .1); boite(-l - (neuf ? 1 : 0), -long + 3, l + (neuf ? 3 : 0), long + 3, 3);
    g.fillStyle = css(ok ? BOIS : CREUX); boite(-l, -long, l, long, 3);
    g.strokeStyle = css(BORD, .47); g.lineWidth = 1.2; g.lineCap = 'butt'; for (let p = -long + 5; p < long - 2; p += 6) ligne(-l, p, l, p);
    g.fillStyle = css(BORD); boite(-l - 1.5, -long, -l + 2, long, 2); boite(l - 2, -long, l + 1.5, long, 2);
  });
}
function anciensPonts() {
  const r = [];
  for (const k in ANCIENNES) {
    const o = +k, [h, b] = bande(o), c = []; let y = b, a = xEau(y, o) - xSentier(y);
    while (y > h) { y -= 4; const e = xEau(y, o) - xSentier(y); if (a > 0 !== e > 0) c.push(y); a = e }
    for (let j = 0; j < c.length;) { let q = j; while (q + 1 < c.length && c[q] - c[q + 1] < PAS / 2) q++; r.push([(c[j] + c[q]) / 2, ANCIENNES[o][3], (c[j] - c[q]) / 2]); j = q + 1 }
  }
  return r;
}
function ponts(v, y0, y1) {
  const passe = y => borne(Math.trunc((H - BAS - y) / PAS), 0, 35) < v.faits;
  if (!v.apres) return anciensPonts().forEach(([y, l, portee]) => {
    if (y < y0 - 90 || y > y1 + 90) return;
    const a = atan2(xSentier(y - 10) - xSentier(y + 10), 20), proche = min(...[...Array(N)].map((_, i) => abs(y - cy(i))));
    tablier(xSentier(y), y, -a, max(l / 2 + 11, portee / max(.4, cos(a)) + 10, proche < R * 1.6 ? R + 15 : 0), passe(y));
  });
  for (const k in v.m.r) for (const p of v.m.r[k].ponts) if (p.y > y0 - 90 && p.y < y1 + 90) tablier(p.x, p.y, atan2(p.route[0], -p.route[1]), LARGEURS[k] / 2 + 11, passe(p.y), true);
}
function lanternes(v) { for (let i = 0; i < min(N - 1, v.faits); i++) for (let k = 0; k < 3; k++) { const p = surTroncon(i, .27 + k * .14), e = 11.5 * (k % 2 ? -1 : 1); lumiere(p[0] + p[3] * e, p[1] - p[2] * e, 1.9) } }
function jalon(v, i) {
  const x = cx(i), y = cy(i), ouvert = i <= v.faits, et = i < v.faits ? [3, 2, 3, 1, 3, 2, 3, 3, 2, 1, 2, 3, 2, 3, 1, 2, 3, 2][i % 18] : 0, ici = i === v.faits, r = ici ? R * 1.18 : R, n = !!filtre;
  if (n && ici) for (let k = 0; k < 4; k++) { g.fillStyle = vrai(NUIT.lampe, (22 + k * 10) / 255); rond(x, y, r + 34 - k * 8) }
  if (ici) { g.fillStyle = css(BORD, .33); rond(x, y, r + 9) }
  g.fillStyle = css(BORD, ouvert ? .59 : .27); rond(x, y + 2.5, r);
  g.fillStyle = css(!ouvert ? (n ? NUIT.creux : CREUX) : et ? VERT : PAPIER); rond(x, y, r);
  g.strokeStyle = css(ici ? VERT : BORD, ici ? 1 : .43); g.lineWidth = ici ? 3.5 : 2; g.beginPath(); g.arc(x, y, r, 0, 7); g.stroke();
  g.textAlign = 'center'; g.textBaseline = 'middle';
  if (ouvert) { g.font = `700 ${ici ? 18 : 16}px Roboto,Arial,sans-serif`; g.fillStyle = et ? '#fff' : n ? NUIT.encre : ENCRE; g.fillText(i + 1, x, y + 1) }
  else { const t = 9, c = n ? vrai(NUIT.attenuee) : css(BORD); g.strokeStyle = g.fillStyle = c; g.lineWidth = t * .26; g.beginPath(); g.ellipse(x, y - t * .25, t * .52, t * .9, 0, PI, 0); g.stroke(); boite(x - t * .78, y - t * .3, x + t * .78, y + t * .9, t * .22) }
  let bas = y + r; g.textBaseline = 'alphabetic';
  if (et) { bas += 13; g.font = '700 12px Roboto,Arial,sans-serif'; const s = '★★★'.slice(0, et), f = '☆☆☆'.slice(et), w = g.measureText(s + f).width; g.textAlign = 'left'; g.fillStyle = n && v.apres ? '#F2C94C' : css('#C8A020'); g.fillText(s, x - w / 2, bas); g.fillStyle = n ? vrai(NUIT.vide) : css('#8D8577'); g.fillText(f, x - w / 2 + g.measureText(s).width, bas); g.textAlign = 'center' }
  g.font = `${ici ? 700 : 400} 11px Roboto,Arial,sans-serif`; const b = bas + 18, l = g.measureText(LIEUX[i]).width / 2 + 7;
  g.fillStyle = css(OMBRE, .1); boite(x - l, b - 11.2, x + l, b + 7.7, 6);
  g.fillStyle = n ? vrai(NUIT.papier, ouvert ? .96 : .84) : css(PAPIER, ouvert ? .96 : .84); boite(x - l, b - 13.2, x + l, b + 5.7, 6);
  g.fillStyle = n ? vrai(ouvert ? NUIT.encre : NUIT.attenuee) : ouvert ? ENCRE : ATTENUEE; g.fillText(LIEUX[i], x, b);
}
const yPanneau = o => o === 0 ? H - 26 : cy(o * 6) + PAS * .62;
function panneaux(v) {
  for (let o = 0; o < 6; o++) {
    const ok = o * 6 <= v.faits, t = ok ? `${REGIONS[o]} · ★ ${max(0, min(6, v.faits - o * 6)) * 2} / 18` : `${REGIONS[o]} · s'ouvre après le niveau ${o * 6}`, y = yPanneau(o);
    g.font = '700 12px Roboto,Arial,sans-serif'; g.letterSpacing = '.7px'; const l = g.measureText(t).width / 2 + 14;
    g.fillStyle = css(BOIS, ok ? 1 : .73); boite(W / 2 - l, y - 15, W / 2 + l, y + 15, 7);
    g.fillStyle = filtre ? vrai(NUIT.encre) : '#3E2723'; g.textAlign = 'center'; g.textBaseline = 'middle'; g.fillText(t, W / 2, y + 1); g.letterSpacing = '0px';
  }
}

// ---- Les couches fixes, par tuiles : ce qui est sous l'eau vive, et dessus
const TUILE = 402, tuiles = new Map();
function tuile(v, couche, j, ech) {
  const cle = [v.apres ? v.huelmes : 'av', v.faits, !!v.ville, v.noms, RANG, v.cran || 'jour', couche, j, ech].join();
  let c = tuiles.get(cle); if (c) { tuiles.delete(cle); tuiles.set(cle, c); return c }
  c = document.createElement('canvas'); c.width = W * ech; c.height = TUILE * ech;
  const avant = [g, filtre]; g = c.getContext('2d'); filtre = v.cran ? CRANS[v.cran] : null;
  const y0 = j * TUILE, y1 = y0 + TUILE; g.scale(ech, ech); g.translate(0, -y0);
  if (couche === 'dessous' || couche === 'tout') { for (let o = 0; o < 6; o++) { const [h, b] = bande(o); g.fillStyle = css(sol(PAPIERS[o])); g.fillRect(0, h, W, b - h + 1) } eaux(v, y0, y1) }
  if (couche === 'dessus' || couche === 'tout') { vegetation(v, y0, y1); if (v.ville && y0 < cy(29)) v.ville.peindre(v); sentier(v, y0, y1); ponts(v, y0, y1); if (filtre) lanternes(v) }
  if (couche === 'jalons' || couche === 'tout') { for (let i = 0; i < N; i++) if (abs(cy(i) - (y0 + y1) / 2) < TUILE / 2 + 90) jalon(v, i); panneaux(v); if (v.ville && v.noms && y0 < cy(29)) v.ville.noms() }
  [g, filtre] = avant; tuiles.set(cle, c); if (tuiles.size > 70) tuiles.delete(tuiles.keys().next().value); return c;
}

// ---- Ce qui bouge aujourd'hui (VieDuChemin.kt, défauts compris)
const pose = (x, y) => {
  const i = Math.trunc((H - BAS - y) / PAS);
  for (let k = i - 1; k <= i + 1; k++) { if (k < 0 || k >= N) continue; const dx = x - cx(k), dy = y - cy(k); if (dx * dx + dy * dy < (R * 1.2) ** 2 || (dy > R && dy < R + 42 && abs(dx) < W * .16)) return true }
  for (let o = 0; o < 6; o++) if (abs(y - yPanneau(o)) < 20 && abs(x - W / 2) < W * .42) return true;
};
const surJeton = (x, y) => { for (let i = 0; i < N; i++) if (hypot(cx(i) - x, cy(i) - y) < R * 1.1) return true };
function bateauAvant(x, y, angle, l, d) {
  tourne(x, y, angle, () => {
    g.strokeStyle = css(ECUME); g.lineWidth = 1.6; g.lineCap = 'round';
    for (let k = 1; k < 4; k++) { g.strokeStyle = css(ECUME, (130 - k * 30) / 255); const q = 1.8 + k * 1.7; ligne(-q, -l - k * 6, q, -l - k * 6) }
    d();
  });
}
function vieAvant(v, t, y0, y1) {
  const n = !!filtre;
  for (const k in ANCIENNES) {
    const o = +k, [h, b] = bande(o), w = ANCIENNES[o][3], vit = PAS * .26, e = PAS * .42; if (b < y0 || h > y1) continue;
    g.lineCap = 'round'; g.lineWidth = w * .26;
    for (let q = Math.floor((max(h, y0 - e) + t * vit) / e); ; q++) {
      const y = q * e - t * vit; if (y > min(b, y1 + e)) break; if (y < max(h, y0 - e)) continue;
      const x = xEau(y, o), c = ((q + 1) % 2 === 0 ? .18 : -.16) * w; if (pose(x + c, y)) continue;
      const a = borne((n ? 135 : 150) * (.72 + .275 * sin(y * .013 + t * 2.1)) / 255, 0, 1);
      g.strokeStyle = n ? vrai(NUIT.lune, a) : css(VIVE, a); ligne(x + c, y, xEau(y + 9, o) + c, y + 9);
    }
  }
  // La cascade, là où le code la pose.
  let yc = 0, loin = 1e9; for (let k = 0; k <= 80; k++) { const y = cy(11) - PAS * 1.1 + PAS * 2.2 * k / 80, r = xEau(y, 1); if (r < W * .12 || r > W * .88 || abs(xSentier(y) - r) < R * 1.5) continue; const d = abs(y - cy(11)); if (d < loin) { loin = d; yc = y } }
  if (yc > y0 - 99 && yc < y1 + 99) {
    const x = xEau(yc, 1), w = 8; g.fillStyle = css(ECUME, .92); boite(x - w * .95, yc - 4, x + w * .95, yc + .5, 2);
    for (let k = 0; k < 3; k++) { const q = .6 + .4 * sin(t * 1.7 + k * 2.1); g.fillStyle = css(ECUME, (120 + 110 * q) / 255); ovale(x - w * (.8 + .5 * q), yc + k * 6 + 2, x + w * (.8 + .5 * q), yc + k * 6 + 7) }
    for (let k = 0; k < 5; k++) { const a = (t * .5 + k * .2) % 1, y = yc + a * PAS * .5, X = xEau(y, 1) + ((k % 3) - 1) * w * .22; if (surJeton(X, y)) continue; g.fillStyle = css(ECUME, (1 - a) * .75); rond(X, y, 1.4 + k % 2) }
  }
  const ym = cy(15) + PAS * .08;
  if (!n) { const y = ym - 2.1 * PAS * (.18 + .6 * (sin(t * .17) + 1) / 2), x = xEau(y, 2), p = cos(t * .17) > 0 ? 1 : -1; bateauAvant(x, y, atan2(x - xEau(y - 6, 2), 6), 7, () => { g.fillStyle = css('#D8CFC0'); boite(-3.5, -7, 3.5, 7, 3); g.fillStyle = css('#FAFAFA'); boite(-2.2, -2.5 + p * 1.6, 2.2, 2.5 + p * 1.6, 1.2) }) }
  g.fillStyle = css(ECUME); for (let k = 0; k < 6; k++) { const a = (t * .6 + k * .17) % 1, y = ym + 6 + a * PAS * .35, x = xEau(y, 2) + (((k * 7) % 5) - 2) * 2.4; if (surJeton(x, y)) continue; g.fillStyle = css(ECUME, (1 - a) * .82); rond(x, y, 2.6 - a * 1.4) }
  const [h3, b3] = bande(3), y = h3 + (t * PAS * .12 + (b3 - h3) * .32) % (b3 - h3), x = xEau(y, 3);
  bateauAvant(x, y, atan2(xEau(y + 10, 3) - x, 10), 17, () => { g.fillStyle = css('#5D4037'); boite(-5, -17, 5, 17, 4); g.fillStyle = css('#D8CFC0'); g.fillRect(-3.4, -8, 6.8, 20); g.fillStyle = css('#FAFAFA'); boite(-3, -15, 3, -9, 1.4); if (n) { lumiere(0, -12, 1.4, NUIT.lune); lumiere(0, 15, 1.2) } });
  tram(t, y0, y1, -1, xSentier, cy(30) - 5);
}
function tram(t, y0, y1, signe, xr, centre) {
  const c = (t % 22) / 22, va = c < .4 ? c / .4 : c < .5 ? 1 : c < .9 ? 1 - (c - .5) / .4 : 0, y = centre + PAS * (.42 - .84 * va); if (y < y0 - 30 || y > y1 + 30) return;
  let p = 1e9; for (let i = 30; i < 36; i++) p = min(p, abs(y - cy(i))); const o = borne((p - R * .8) / (R * .9), 0, 1); if (o <= .02) return;
  const x = xr(y); g.globalAlpha = o; tourne(x, y, -signe * atan2(x - xr(y - 8), 8), () => { g.fillStyle = css('#FAFAFA'); boite(-4, -11, 4, 11, 2.6); g.fillStyle = css('#ED2939'); g.fillRect(-4, -1.6, 8, 3.2); g.fillStyle = css('#9E9E9E'); g.fillRect(-2.8, -9, 5.6, 2.4); g.fillRect(-2.8, 6.6, 5.6, 2.4); if (filtre) { g.fillStyle = vrai(NUIT.lampe, .9); g.fillRect(-3.2, -9.4, 6.4, 3.2); g.fillRect(-3.2, 6.2, 6.4, 3.2) } }); g.globalAlpha = 1;
}

// ---- Ce qui bouge dans la proposition
const clair = a => filtre ? vrai(NUIT.lune, a * .62) : css('#FFFFFF', a);
/** Un filet d'eau : un trait effilé qui épouse le cours, du bout à la pointe. */
function filet(e, s, lat, long, w, a) {
  const G = [], D = []; for (let k = 0; k <= 8; k++) { const f = k / 8, p = e.en(s + long * f, lat), l = w / 2 * sin(PI * f); G.push([p.x - p.ty * l, p.y + p.tx * l]); D.unshift([p.x + p.ty * l, p.y - p.tx * l]) }
  trace([...G, ...D]); g.fillStyle = clair(a); g.fill();
}
function courant(v, t, o) {
  const e = v.m.r[o], w = LARGEURS[o], n = Math.round(e.L / (o === 3 ? 15 : 20));
  for (let k = 0; k < n; k++) {
    const q = alea(k, 700 + o) * 2 - 1, lat = q * w * .36, vit = (o === 3 ? 13 : 19) * (1 - .55 * q * q), vie = 3.2 + alea(k, 710 + o) * 2.6, c = t / vie + alea(k, 720 + o), nb = floor(c), f = c - nb;
    const s = ((k + alea(k * 31 + nb, 730 + o)) / n) * e.L + (f - .5) * vie * vit;
    if (o === 2 && v.m.barrages.some(b => s > b.s - b.l * .93 - 26 && s < b.s + 9)) continue;
    if (o === 1 && abs(s - v.m.cascade - 12) < 34) continue;
    filet(e, s, lat, 9 + alea(k, 740 + o) * 15, .9 + w * .035, sin(PI * f) ** 1.3 * .85);
  }
}
const mousse = a => filtre ? vrai('#B9CCDD', a * .85) : css(ECUME, a);
function lacCalme(v, t) {
  const e = v.m.r[2];
  v.m.barrages.forEach((b, j) => {
    // Des rides qui naissent et s'effacent sur place.
    for (let k = 0; k < (j ? 4 : 26); k++) {
      const c = t / (3.5 + alea(k, 760) * 3) + alea(k, 761), nb = floor(c), f = c - nb, u = .06 + .8 * alea(k * 17 + nb, 762 + j), p = e.en(b.s - u * b.l), d = demiLac(b, u, 14) - 8; if (d < 3) continue;
      const x = p.x - p.ty * d * (alea(k * 13 + nb, 763) * 1.7 - .85), y = p.y + p.tx * d * (alea(k * 13 + nb, 764) * 1.7 - .85), l = 3 + alea(k, 765) * 5;
      g.strokeStyle = clair(sin(PI * f) * .6); g.lineWidth = 1.1; g.lineCap = 'round'; g.beginPath(); g.moveTo(x - l, y); g.quadraticCurveTo(x, y - 1.6, x + l, y); g.stroke();
    }
  });
  const b = v.m.barrages[0];
  if (filtre) { // Le reflet de la lune : une colonne de traits couchés qui tremblent.
    const p = e.en(b.s - b.l * .42); g.fillStyle = vrai(NUIT.lune, .9);
    for (let k = 0; k < 9; k++) { const l = (9 - abs(k - 3) * 1.25) * (.8 + .2 * sin(t * 1.3 + k * 1.9)), x = p.x + 6 + sin(t * .9 + k * 1.3) * 1.3; g.globalAlpha = .8 - k * .07; ovale(x - l, p.y - 18 + k * 4.4, x + l, p.y - 16.2 + k * 4.4) } g.globalAlpha = 1;
  } else promenade(v, t, b, e);
  // Le trop-plein, au pied du mur, qui part avec l'eau.
  for (let k = 0; k < 9; k++) { const a = (t * .45 + k / 9) % 1, p = e.en(b.s + 9 + a * 30, (alea(k, 770) - .5) * 11); g.fillStyle = mousse((1 - a) * .85); rond(p.x, p.y, 2.5 - a * 1.5) }
}
/** Le bateau du Stauséi fait une boucle : il vire de bord au lieu de reculer. */
function promenade(v, t, b, e) {
  const en = a => { const u = .42 - .24 * cos(a), p = e.en(b.s - u * b.l); const d = (demiLac(b, u, 14) - 9) * .55 * sin(a); return [p.x - p.ty * d, p.y + p.tx * d] };
  const a = t * .11, p = en(a), q = en(a + .03); sillage(a2 => en(a - a2 * .016), 7, .7, 4);
  tourne(p[0], p[1], atan2(q[1] - p[1], q[0] - p[0]) + PI / 2, () => coque(3.8, 9, '#F4F1EA', () => { g.fillStyle = css('#2F5D7C'); boite(-2.5, -3, 2.5, 6, 1.2); g.fillStyle = css('#C6DCE8'); boite(-1.9, -2.2, 1.9, -.6, .6) }));
}
/** Une coque vue d'en haut, l'étrave vers -y : en pointe devant, droite derrière. */
function coque(l, d, c, dedans) {
  const f = (m, dy) => { g.beginPath(); g.moveTo(0, -d + m * 1.6 + dy); g.bezierCurveTo(l * .75 - m, -d + l * 1.1 + dy, l - m, -d + l * 1.9 + dy, l - m, -d + l * 2.8 + dy); g.lineTo(l - m, d - 2 - m + dy); g.quadraticCurveTo(l - m, d - m + dy, l - 2 - m, d - m + dy); g.lineTo(-l + 2 + m, d - m + dy); g.quadraticCurveTo(-l + m, d - m + dy, -l + m, d - 2 - m + dy); g.lineTo(-l + m, -d + l * 2.8 + dy); g.bezierCurveTo(-l + m, -d + l * 1.9 + dy, -l * .75 + m, -d + l * 1.1 + dy, 0, -d + m * 1.6 + dy); g.fill() };
  g.fillStyle = css('#24424F', .28); f(-.6, 1.8); g.fillStyle = css(c); f(0, 0); dedans(f);
}
/** Le sillage en V : deux lignes posées sur le chemin déjà parcouru. */
function sillage(en, demi, force, ouvre) {
  for (const c of [-1, 1]) for (let k = 0; k < 11; k++) { const a = en(demi + k * 2.6), b = en(demi + (k + 1) * 2.6), l = hypot(a[0] - b[0], a[1] - b[1]) || 1, nx = -(a[1] - b[1]) / l * c, ny = (a[0] - b[0]) / l * c, r = 2 + k / 11 * ouvre, q = 2 + (k + 1) / 11 * ouvre; g.strokeStyle = clair((1 - k / 11) * force); g.lineWidth = 1.3; g.lineCap = 'round'; ligne(a[0] + nx * r, a[1] + ny * r, b[0] + nx * q, b[1] + ny * q) }
}
const ouPeniche = (e, t) => (t * 15 + e.L * .33) % (e.L + 90) - 45;
/** La hauteur du bateau de la Moselle, pour qu'une vue puisse le suivre. */
const yBateau = (apres, t) => { if (apres) { const e = monde('avec').r[3]; return e.en(borne(ouPeniche(e, t), 0, e.L)).y } const [h, b] = bande(3); return h + (t * PAS * .12 + (b - h) * .32) % (b - h) };
function peniche(v, t) {
  const e = v.m.r[3], D = 23, s = ouPeniche(e, t), p = e.en(s + D), q = e.en(s - D), x = (p.x + q.x) / 2, y = (p.y + q.y) / 2;
  sillage(a => { const k = e.en(s - a); return [k.x, k.y] }, D - 3, .85, 5.5);
  tourne(x, y, atan2(p.y - q.y, p.x - q.x) + PI / 2, () => {
    coque(5.6, D, '#33414D', f => {
      g.fillStyle = css('#B23A3A'); f(1, 0); g.fillStyle = css('#4A3A30'); f(1.9, .4);
      // Les cales : cinq panneaux, chacun avec son bord au soleil.
      for (let k = 0; k < 5; k++) { const Y = -12 + k * 4.9; g.fillStyle = css('#A9793F'); g.fillRect(-3.1, Y, 6.2, 4.1); g.fillStyle = css('#CFA063'); g.fillRect(-3.1, Y, 6.2, 1.2); g.fillRect(-.35, Y, .7, 4.1) }
      // Le treuil de l'avant, la timonerie et le logement de l'arrière.
      g.fillStyle = css('#D9D4C8'); rond(0, -15.6, 1.1);
      g.fillStyle = css('#F7F4EC'); boite(-3.5, 13.6, 3.5, 20.6, 1); g.fillStyle = css('#31505F'); boite(-3, 14.1, 3, 15.9, .5); g.fillStyle = css('#D8CFC0'); g.fillRect(-2.6, 17, 5.2, 2.6);
      // Le pavillon rouge, blanc, bleu ciel.
      const o = sin(t * 3) * .5; ['#ED2939', '#FFFFFF', '#00A1DE'].forEach((c, k) => { g.fillStyle = css(c); g.fillRect(-2.2 + k * 1.5 + o * .2, 21.4 + o * k * .3, 1.5, 3.4) });
    });
    if (filtre) { lumiere(0, -18, 1.1, NUIT.lune); g.fillStyle = vrai(NUIT.lampe, .85); g.fillRect(-2.8, 14.3, 5.6, 1.4); lumiere(0, 19, 1) }
  });
}
function cascade(v, t) {
  const e = v.m.r[1], s = v.m.cascade;
  // Trois filets sautent le seuil entre les blocs, l'écume roule au pied.
  [-9.6, .2, 9.6].forEach((lat, j) => {
    const G = [], D = [], l = [5, 3.6, 4.6][j]; for (let k = 0; k <= 6; k++) { const p = e.en(s - 4 + k * 3.4, lat * (1 - k * .03)), q = l / 2 * (1 + k * .09); G.push([p.x - p.ty * q, p.y + p.tx * q]); D.unshift([p.x + p.ty * q, p.y - p.tx * q]) }
    trace([...G, ...D]); g.fillStyle = mousse(.9); g.fill();
    for (let k = 0; k < 3; k++) { const a = (t * 1.5 + k / 3 + j * .21) % 1, p = e.en(s - 3 + a * 19, lat + (k - 1) * .9), q = e.en(s + 3 + a * 19, lat + (k - 1) * .9); g.strokeStyle = css('#8DB9D1', .75 * sin(PI * a)); g.lineWidth = 1; ligne(p.x, p.y, q.x, q.y) }
  });
  for (let k = 0; k < 13; k++) { const q = .6 + .4 * sin(t * 2.3 + k * 1.9), p = e.en(s + 18 + (k % 3) * 2.6, (k / 12 - .5) * 25); g.fillStyle = mousse(.55 + .4 * q); rond(p.x, p.y, 1.6 + 1.5 * q) }
  for (let k = 0; k < 7; k++) { const a = (t * .3 + k / 7) % 1, p = e.en(s + 24 + a * 34, (alea(k, 780) - .5) * 17 * (1 - a * .7)); g.fillStyle = mousse((1 - a) * .7); rond(p.x, p.y, 1.5 - a * .7) }
}
function vieApres(v, t, y0, y1) {
  for (const k in v.m.r) { const [h, b] = bande(+k); if (b > y0 - 60 && h < y1 + 60) courant(v, t, +k) }
  const vu = o => { const [h, b] = bande(o); return b > y0 && h < y1 };
  if (vu(1)) cascade(v, t); if (vu(2)) lacCalme(v, t); if (vu(3)) peniche(v, t);
}

/** Une vue de la carte : version, cran de nuit, et la fenêtre montrée. */
function dessiner(toile, v, t, x0, y0, ech) {
  const c = toile.getContext('2d'), l = toile.width, h = toile.height, hd = h / ech, E = v.qualite || ech; g = c; filtre = v.cran ? CRANS[v.cran] : null;
  if (v.apres) v.m = monde(v.huelmes = v.huelmes || 'avec');
  c.setTransform(1, 0, 0, 1, 0, 0); c.clearRect(0, 0, l, h);
  const poser = couche => { c.setTransform(1, 0, 0, 1, 0, 0); for (let j = max(0, floor(y0 / TUILE)); j * TUILE < min(H, y0 + hd); j++) c.drawImage(tuile(v, couche, j, E), -x0 * ech, Math.round((j * TUILE - y0) * ech), W * ech, TUILE * ech + .5) };
  const vif = () => c.setTransform(ech, 0, 0, ech, -x0 * ech, -y0 * ech);
  if (v.apres) { poser('dessous'); vif(); g = c; vieApres(v, t, y0, y0 + hd); poser('dessus'); vif(); g = c; tram(t, y0, y0 + hd, 1, xSentier, yRang(30.5)); if (v.ville && y0 < cy(29)) v.ville.vif(t); poser('jalons') }
  else { poser('tout'); vif(); g = c; vieAvant(v, t, y0, y0 + hd) }
}

/** L'angle entre la route et l'eau, et la place de chaque pont proposé. */
function controle(huelmes) {
  const m = monde(huelmes), r = [];
  for (const k in m.r) {
    const e = m.r[k], o = +k; let a = null; const c = [];
    e.pts.forEach((p, i) => { if (p[1] < 0 || p[1] > cy(0)) { a = null; return } const s = p[0] - xSentier(p[1]); if (a !== null && a > 0 !== s > 0) c.push(i * 2); a = s });
    const J = min(...[...Array(N)].map((_, i) => e.proche(cx(i), cy(i)).dist)) - LARGEURS[o] / 2 - R;
    r.push({ region: REGIONS[o], ponts: e.ponts.length, croisements: c.length, degagementJeton: +J.toFixed(1), angles: e.ponts.map(p => { const q = e.en(p.s); return +(Math.acos(abs(q.tx * p.route[0] + q.ty * p.route[1])) * 180 / PI).toFixed(1) }), rangs: e.ponts.map(p => +((H - BAS - p.y) / PAS).toFixed(2)) });
  }
  return r;
}
/** Ce qu'un décor à part (ville.js) emprunte au moteur. */
const outils = { css, vrai, rond, boite, ligne, tourne, lumiere, touffe, alea, xSentier, dansLEau, neige, get g() { return g }, get nuit() { return !!filtre }, get ete() { return neige(5) < .08 } };
return { outils, saison, yBateau, W, H, PAS, R, N, cx, cy, yRang, dessiner, controle, monde, CRANS, LIEUX };
})();
if (typeof module !== 'undefined') module.exports = Voyage;
