/* La ville haute de la région Stad, pour la maquette du voyage : palais, place
   d'Armes, cathédrale, Bock, Corniche et tram. Se branche sur voyage.js par
   `v.ville = Ville(Voyage.outils)`. Les ordonnées sont comptées du haut de la
   carte, en dp ; un bâtiment est posé par le milieu et le pied de sa façade,
   que l'on voit un peu, sous son toit. */
'use strict';
const Ville = O => {
const { css, vrai, rond, boite, ligne, tourne, lumiere, touffe, alea, xSentier, dansLEau, neige } = O;
const { sin, cos, PI, min, max, abs } = Math, RAIL = 387;
const ARDOISE = ['#5F6B78', '#6C7784', '#566370', '#76808A'];
const ENDUITS = ['#E9E3DA', '#DDBFB4', '#C9D2D6', '#E6D3B3', '#C98F76', '#C3CDBB', '#EFEAE2'];

/** Les bords du plateau : le Bock en proue à gauche, puis la Corniche. */
const ROCHER = [[268, -30], [256, 20], [248, 62], [236, 74], [206, 76], [180, 84], [168, 96], [175, 111], [200, 119], [226, 124], [246, 140], [262, 172], [272, 210], [277, 255], [286, 305], [306, 348], [340, 380], [376, 396], [420, 400], [420, -30]];
const CORNICHE = ROCHER.slice(10, 18), BAS_DU_ROCHER = ROCHER.slice(6, 19);
/** Une ligne adoucie qui passe par les points. */
const doux = (p, bout) => { const g = O.g; bout ? g.lineTo(p[0][0], p[0][1]) : g.moveTo(p[0][0], p[0][1]); for (let i = 0; i < p.length - 1; i++) { const a = p[max(0, i - 1)], b = p[i], c = p[i + 1], d = p[min(p.length - 1, i + 2)]; g.bezierCurveTo(b[0] + (c[0] - a[0]) / 6, b[1] + (c[1] - a[1]) / 6, c[0] - (d[0] - b[0]) / 6, c[1] - (d[1] - b[1]) / 6, c[0], c[1]) } };
const surLigne = (p, pas, f) => { let r = pas / 2; for (let i = 1; i < p.length; i++) { const [x, y] = p[i - 1], dx = p[i][0] - x, dy = p[i][1] - y, l = Math.hypot(dx, dy); for (; r < l; r += pas) f(x + dx * r / l, y + dy * r / l, dx / l, dy / l, r + i * 99); r -= l } };
const dansLeRocher = (x, y) => { let d = false; for (let i = 0, j = ROCHER.length - 1; i < ROCHER.length; j = i++) { const [a, b] = ROCHER[i], [c, e] = ROCHER[j]; if (b > y !== e > y && x < (c - a) * (y - b) / (e - b) + a) d = !d } return d };
const HAUT = 32; // la hauteur de la falaise

function rocher() {
  const g = O.g, forme = dy => { g.save(); g.translate(0, dy); g.beginPath(); doux(ROCHER); g.closePath(); g.fill(); g.restore() };
  g.fillStyle = css('#3F2E14', .13); g.save(); g.translate(-3, 4); forme(HAUT); g.restore();
  // Les lits de grès, du pied à la crête.
  for (let d = HAUT; d > 0; d--) { const k = d / HAUT; g.fillStyle = css(k > .86 ? '#8C8069' : k > .6 ? (d % 5 ? '#B7A88D' : '#9F9078') : k > .3 ? (d % 4 ? '#C6B89E' : '#AFA085') : '#D2C6AF'); forme(d) }
  // Joints montants, niches des casemates et pied moussu.
  g.lineCap = 'round';
  surLigne(BAS_DU_ROCHER, 6, (x, y, tx, ty, k) => { const a = alea(floor(k), 811), h = 5 + a * 9; g.strokeStyle = css('#8C7D65', .6); g.lineWidth = .9; ligne(x, y + 7 + a * 6, x + (a - .5) * 3, y + 7 + a * 6 + h) });
  surLigne([[175, 111], [200, 119], [226, 124], [246, 140], [262, 172]], 11, (x, y, tx, ty, k) => { const Y = y + 12 + alea(floor(k), 812) * 4; g.fillStyle = css('#4A3F33'); g.beginPath(); g.arc(x, Y, 2.1, PI, 0); g.lineTo(x + 2.1, Y + 3.4); g.lineTo(x - 2.1, Y + 3.4); g.fill(); if (O.nuit) lumiere(x, Y + 1, .9) });
  // Le dessus : les pavés clairs de la ville, l'herbe du Bock.
  g.fillStyle = css(O.ete ? '#DED6CB' : '#E4E0DA'); forme(0);
  g.save(); g.beginPath(); doux(ROCHER); g.closePath(); g.clip();
  g.fillStyle = css(O.ete ? '#AFC79A' : '#D5D8CC'); g.beginPath(); g.ellipse(194, 98, 40, 23, 0, 0, 7); g.fill();
  g.restore();
}
const floor = Math.floor;

/** Le chemin de la Corniche : sa chaussée, son parapet, ses arcades. */
function corniche() {
  const g = O.g, trait = (c, l, dx, dy) => { g.save(); g.translate(dx, dy); g.beginPath(); doux(CORNICHE); g.strokeStyle = css(c); g.lineWidth = l; g.lineCap = 'round'; g.stroke(); g.restore() };
  surLigne(CORNICHE.slice(1), 9, (x, y) => { g.fillStyle = css('#857660'); g.beginPath(); g.arc(x - 1, y + 8, 2.6, PI, 0); g.lineTo(x + 1.6, y + 14); g.lineTo(x - 3.6, y + 14); g.fill() });
  trait('#B09F86', 11, 5, -4); trait('#F3EADB', 8.5, 5, -4);
  trait('#8C7D67', 3.4, 0, 1.4); trait('#D9CCB6', 2.6, 0, 0);
  // Les arbres et les bancs de la promenade.
  surLigne(CORNICHE, 27, (x, y, tx, ty, k) => { if (O.nuit) lumiere(x + 1, y - 3, 1.5); else { g.fillStyle = css('#8A5A34'); tourne(x + 4, y - 3, Math.atan2(ty, tx), () => g.fillRect(-2.6, -.9, 5.2, 1.8)) } });
}
/** Le pont du Château, en grès rouge, qui relie le Bock à la ville. */
function pontDuChateau() {
  const g = O.g; tourne(233, 99, .1, () => {
    // Deux étages d'arches dans l'entaille du rocher, et le tablier au-dessus.
    g.fillStyle = css('#A4604F'); g.fillRect(-15, 6, 30, 50); g.fillStyle = css('#8A4D3F'); g.fillRect(-15, 6, 2, 50); g.fillRect(13, 6, 2, 50);
    g.fillStyle = css('#4B2F29'); for (const [x, y, r, h] of [[-8.6, 17, 2.7, 6], [0, 17, 2.7, 6], [8.6, 17, 2.7, 6], [0, 38, 7, 19]]) { g.beginPath(); g.arc(x, y, r, PI, 0); g.lineTo(x + r, y + h); g.lineTo(x - r, y + h); g.fill() }
    g.strokeStyle = css('#C68471'); g.lineWidth = 1; ligne(-15, 27, 15, 27);
    g.fillStyle = css('#3F2E14', .16); boite(-18, -5, 20, 9, 1); g.fillStyle = css('#E9DFD0'); g.fillRect(-19, -6, 38, 12); g.fillStyle = css('#B9705D'); g.fillRect(-19, -8, 38, 2.6); g.fillRect(-19, 5, 38, 3);
  });
}
/** La Huelen Zant, la tour ruinée au bout du Bock, et ses vieux murs. */
function ruine() {
  const g = O.g; g.save(); g.translate(2, -12); g.fillStyle = css('#3F2E14', .15); boite(176, 108, 190, 116, 2);
  g.fillStyle = css('#B5A78E'); g.beginPath(); [[175, 113], [175, 97], [178, 93], [180, 99], [183, 95], [186, 103], [186, 113]].forEach(p => g.lineTo(...p)); g.fill();
  g.fillStyle = css('#96876E'); g.beginPath(); [[182, 113], [182, 97], [183, 95], [186, 103], [186, 113]].forEach(p => g.lineTo(...p)); g.fill();
  g.fillStyle = css('#4A3F33'); boite(177, 102, 180, 107, 1.5);
  g.strokeStyle = css('#A99A80'); g.lineWidth = 2.6; g.lineCap = 'butt'; g.beginPath(); [[196, 120], [209, 123], [209, 114], [217, 112]].forEach(p => g.lineTo(...p)); g.stroke(); g.restore();
}

const fenetre = (x, y, l, h, k) => { const g = O.g, on = O.nuit && alea(floor(k * 7 + x * 3 + y), 820) > .38; g.fillStyle = on ? vrai('#FFD27A') : css('#4F5F6B'); g.fillRect(x - l / 2, y - h, l, h) };
/** Un bâtiment : façade l × h, toit d'ardoise vu sur p dp. */
function bati(x, y, l, h, p, mur, toit, k, o = {}) {
  const g = O.g, a = x - l / 2, b = x + l / 2, n = neige(5);
  g.fillStyle = css('#3F2E14', .14); g.beginPath(); [[a + 1, y + 1.5], [b + 1, y + 1.5], [b + 4, y - 1], [b + 4, y - h - p * .5], [b, y - h - p]].forEach(q => g.lineTo(...q)); g.fill();
  g.fillStyle = css(mur); g.fillRect(a, y - h, l, h); g.fillStyle = css('#3F2E14', .13); g.fillRect(a, y - h, l, 1.6); g.fillStyle = css('#6E6558', .3); g.fillRect(a, y - 1.4, l, 1.4);
  const e = o.etages || max(1, floor(h / 6)), c = o.baies || max(1, floor(l / 5));
  for (let i = 0; i < e; i++) for (let j = 0; j < c; j++) fenetre(a + l * (j + .5) / c, y - h + 1.8 + (i + .62) * (h - 2.4) / e + .9, 1.9, 2.9, k);
  const t = y - h, f = t - p * .58, r = min(4, l * .12);
  g.fillStyle = css(toit); g.beginPath(); [[a - 1, t + .6], [b + 1, t + .6], [b + 1 - r, f], [a - 1 + r, f]].forEach(q => g.lineTo(...q)); g.fill();
  g.fillStyle = css('#FFFFFF', .17); g.fillRect(a - 1 + r, f - .5, l + 2 - 2 * r, 1);
  g.fillStyle = css(toit); g.beginPath(); [[a - 1 + r, f], [b + 1 - r, f], [b - r * .4, t - p], [a + r * .4, t - p]].forEach(q => g.lineTo(...q)); g.fill();
  g.fillStyle = css('#FFFFFF', .12); g.fill();
  if (n > .08) { g.fillStyle = css('#FBFAF7', min(.9, n)); g.fill(); g.beginPath(); g.moveTo(a - 1 + r, f - .3); g.lineTo(b + 1 - r, f - .3); for (let j = 0; j <= 6; j++) g.lineTo(b + 1 - r - (l + 2 - 2 * r) * j / 6, f + p * (.1 + .16 * alea(floor(k * 9 + j), 821))); g.fill() }
  if (o.lucarnes) for (let j = 0; j < o.lucarnes; j++) { const X = a + l * (j + .5) / o.lucarnes, Y = t - p * .12; g.fillStyle = css(mur); g.fillRect(X - 1.5, Y - 2.8, 3, 2.8); fenetre(X, Y - .2, 1.4, 1.9, k + j); g.fillStyle = css('#48545F'); g.beginPath(); g.moveTo(X - 2.3, Y - 2.6); g.lineTo(X, Y - 4.8); g.lineTo(X + 2.3, Y - 2.6); g.fill() }
  if (!o.nu && alea(floor(k), 822) > .45) { g.fillStyle = css('#A36A55'); g.fillRect(b - l * .28, t - p - 2.4, 2.2, 4) }
}
/** Une tour et sa flèche d'ardoise. */
function tour(x, y, l, h, fleche, mur, toit = '#4E5A66', bulbe) {
  const g = O.g; g.fillStyle = css('#3F2E14', .14); g.fillRect(x + l / 2, y - h, 2.6, h);
  g.fillStyle = css(mur); g.fillRect(x - l / 2, y - h, l, h); g.fillStyle = css('#3F2E14', .13); g.fillRect(x + l * .16, y - h, l * .34, h);
  fenetre(x, y - h + 6, l * .3, 3.6, x);
  const t = y - h; g.fillStyle = css(toit);
  if (bulbe) { g.beginPath(); g.moveTo(x - l / 2 - .8, t); g.bezierCurveTo(x - l, t - 6, x - .8, t - 7, x - 1.2, t - 9); g.bezierCurveTo(x - 3.6, t - 12, x - .6, t - 13, x, t - 9 - fleche); g.bezierCurveTo(x + .6, t - 13, x + 3.6, t - 12, x + 1.2, t - 9); g.bezierCurveTo(x + .8, t - 7, x + l, t - 6, x + l / 2 + .8, t); g.fill() }
  else { g.beginPath(); g.moveTo(x - l / 2 - .9, t + .4); g.lineTo(x, t - fleche); g.lineTo(x + l / 2 + .9, t + .4); g.fill(); g.fillStyle = css('#FFFFFF', .2); g.beginPath(); g.moveTo(x - l / 2 - .9, t + .4); g.lineTo(x, t - fleche); g.lineTo(x - l * .08, t + .4); g.fill() }
  const s = t - fleche - (bulbe ? 9 : 0); g.fillStyle = css('#D9AE3C'); rond(x, s, .95); g.fillRect(x - .3, s - 3.4, .6, 3.4);
}

function palais(x, y) {
  const g = O.g, mur = '#DCC39B';
  bati(x, y, 50, 20, 13, mur, '#56626E', 31, { etages: 3, baies: 9, lucarnes: 4, nu: 1 });
  // Les bandeaux sculptés, l'avant-corps et son balcon.
  g.fillStyle = css('#F3E6CC'); g.fillRect(x - 25, y - 14, 50, .9); g.fillRect(x - 25, y - 7.8, 50, .9);
  g.fillStyle = css('#E8D3AE'); g.fillRect(x - 6, y - 23, 12, 23); g.fillStyle = css('#56626E'); g.beginPath(); g.moveTo(x - 7.2, y - 22.6); g.lineTo(x, y - 31); g.lineTo(x + 7.2, y - 22.6); g.fill();
  for (const d of [-3, 0, 3]) { fenetre(x + d, y - 16, 1.7, 3.8, 32 + d); fenetre(x + d, y - 9.4, 1.7, 3.6, 36 + d) }
  g.fillStyle = css('#5B3B2A'); g.beginPath(); g.arc(x, y - 4, 2, PI, 0); g.lineTo(x + 2, y); g.lineTo(x - 2, y); g.fill();
  g.fillStyle = css('#FBF6EA'); g.fillRect(x - 6.6, y - 8.6, 13.2, 1.3);
  for (const s of [-1, 1]) tour(x + s * 24.5, y + .6, 7.4, 24, 16, mur);
  // Les deux guérites aux couleurs du pays.
  for (const s of [-1, 1]) ['#ED2939', '#FFFFFF', '#00A1DE'].forEach((c, k) => { g.fillStyle = css(c); g.fillRect(x + s * 10 - 1.4, y - 2.6 + k * 1.3, 2.8, 1.3) });
}
function cathedrale(x, y) {
  const g = O.g, mur = '#DFD9CE';
  tour(x + 21, y - 15, 6, 15, 27, mur); tour(x + 30, y - 11, 6, 15, 27, mur);
  bati(x, y, 62, 16, 20, mur, '#5A6672', 41, { etages: 0, baies: 0, nu: 1 });
  for (let k = 0; k < 8; k++) { const X = x - 24 + k * 7.2; g.fillStyle = O.nuit ? vrai('#FFD27A') : css(['#47618A', '#7A4F72', '#3F7480'][k % 3]); g.beginPath(); g.arc(X, y - 10, 1.7, PI, 0); g.lineTo(X + 1.7, y - 3); g.lineTo(X - 1.7, y - 3); g.fill(); g.fillStyle = css('#C9C1B3'); g.fillRect(X + 2.8, y - 14, 1.5, 14) }
  tour(x - 26, y + 1, 8.4, 25, 32, mur);
}
function place() {
  const g = O.g, [a, b, c, d] = [290, 30, 372, 84];
  g.fillStyle = css(O.ete ? '#EFE4D2' : '#F1EEE8'); boite(a, b, c, d, 3); g.strokeStyle = css('#B9A98F', .4); g.lineWidth = .6; for (let x = a + 6; x < c; x += 6) ligne(x, b, x, d); for (let y = b + 6; y < d; y += 6) ligne(a, y, c, y);
  // Les terrasses, et leurs parasols.
  for (let k = 0; k < 10; k++) { const x = a + 17 + (k % 5) * 11.6, y = k < 5 ? 43 : 77; if (!O.ete && k % 2) continue; g.fillStyle = css('#3F2E14', .15); rond(x + 1, y + 1.8, 3.1); g.fillStyle = css(['#ED2939', '#FBF8F3', '#00A1DE'][k % 3]); rond(x, y, 3.1); g.fillStyle = css('#FFFFFF', .35); g.beginPath(); g.moveTo(x, y); g.arc(x, y, 3.1, -2.6, -1.4); g.fill(); g.fillStyle = css('#6E6558'); rond(x, y, .6) }
  // Le kiosque à musique.
  const X = 331, Y = 64; g.fillStyle = css('#3F2E14', .16); g.beginPath(); g.ellipse(X + 2, Y + 3, 11, 5, 0, 0, 7); g.fill();
  g.fillStyle = css('#D6C9B4'); g.beginPath(); g.ellipse(X, Y + 1, 10, 4.4, 0, 0, 7); g.fill(); g.fillStyle = css('#F6F1E6'); for (const dx of [-8.4, -4.4, 0, 4.4, 8.4]) g.fillRect(X + dx - .6, Y - 8 + (abs(dx) < 5 ? 2 : 0), 1.2, 9);
  g.fillStyle = css('#5E8A7D'); g.beginPath(); g.moveTo(X - 11, Y - 7); g.quadraticCurveTo(X, Y - 2.5, X + 11, Y - 7); g.lineTo(X + 1.4, Y - 15); g.lineTo(X - 1.4, Y - 15); g.fill(); g.fillStyle = css('#FFFFFF', .25); g.beginPath(); g.moveTo(X - 11, Y - 7); g.lineTo(X - 1.4, Y - 15); g.lineTo(X - 2, Y - 5); g.fill(); g.fillStyle = css('#D9AE3C'); rond(X, Y - 16, 1.2);
  if (O.nuit) lumiere(X, Y - 3, 2);
}
/** Les rails du boulevard, et le pont Adolphe qui les emmène au-dessus de la Pétrusse. */
const VOIE = [[RAIL, -30], [RAIL, 60], [RAIL, 200], [RAIL, 340], [RAIL, 470], [RAIL, 520], [396, 560], [440, 590]];
function voie() {
  const g = O.g, t = (c, l, dx = 0) => { g.save(); g.translate(dx, 0); g.beginPath(); doux(VOIE); g.strokeStyle = css(c); g.lineWidth = l; g.lineCap = 'butt'; g.stroke(); g.restore() };
  // Le pont, avec ses piles claires et son ombre sur la vallée.
  g.fillStyle = css('#3F2E14', .18); g.fillRect(RAIL - 8, 396, 26, 92);
  t('#BDB5A8', 20); t('#D0CABF', 17);
  g.fillStyle = css('#E8DFCF'); g.fillRect(RAIL - 11.5, 392, 23, 92); g.fillStyle = css('#B7A78C'); g.fillRect(RAIL - 11.5, 392, 2.6, 92); g.fillRect(RAIL + 8.9, 392, 2.6, 92);
  g.fillStyle = css('#CDBFA6'); for (let y = 398; y < 482; y += 14) { g.fillRect(RAIL - 13.5, y, 3, 5); g.fillRect(RAIL + 10.5, y, 3, 5) }
  for (const d of [-5.6, -2.4, 2.4, 5.6]) t('#857E75', .8, d);
  // L'arrêt, à la hauteur de la cathédrale.
  g.fillStyle = css('#EFEAE2'); boite(RAIL - 13, 226, RAIL - 9, 272, 1.5); g.fillStyle = css('#5B7F92', .8); boite(RAIL - 13.4, 232, RAIL - 9.6, 250, 1);
}

/** Les maisons, posées du fond vers l'avant avec les monuments. */
const QUARTIER = (() => {
  const q = [], m = (x, y, l, h, p, k) => q.push([y, () => bati(x, y, l, h, p, ENDUITS[k % 7], ARDOISE[k % 4], k, { lucarnes: l > 15 ? 2 : l > 12 ? 1 : 0 })]);
  let k = 50; const rang = (y, a, b, h = 13, p = 10) => { let x = a; while (x < b - 8) { let l = 12 + alea(k, 830) * 8; if (b - x - l < 9) l = b - x; m(x + l / 2, y + (alea(k, 831) - .5) * 2 + (y > 390 ? 5 * sin(x / 30 + y) : 0), l, h + alea(k, 832) * 4, p + alea(k, 833) * 2, k++); x += l + .4 } };
  rang(2, 272, 374); rang(26, 264, 288); q.push([27, () => bati(331, 27, 54, 15, 11, '#E4D9C6', '#5F6B78', 21, { etages: 2, baies: 11, lucarnes: 5, nu: 1 })]);
  rang(54, 258, 286); rang(82, 256, 286); rang(110, 256, 297); rang(110, 358, 374, 12, 8);
  q.push([142, () => palais(331, 142)]); rang(138, 262, 300); rang(184, 284, 374, 11, 9);
  q.push([212, () => { bati(303, 212, 24, 11, 11, '#E8DCCB', '#5F6B78', 61, { etages: 1, baies: 4, nu: 1 }); tour(292, 213, 6.4, 20, 9, '#E8DCCB', '#4E5A66', true) }]);
  q.push([262, () => cathedrale(334, 262)]); rang(301, 300, 374, 12, 10); rang(327, 312, 374, 12, 10); rang(352, 328, 374, 12, 10);
  // En bas : l'abbaye de Neimënster, le Grund le long de l'Alzette.
  q.push([352, () => { bati(131, 352, 42, 12, 12, '#E9DFCE', '#5A6672', 71, { etages: 2, baies: 9, lucarnes: 3, nu: 1 }); tour(110, 352, 7, 21, 27, '#E9DFCE') }]);
  rang(418, 100, 186, 12, 10); rang(447, 92, 204, 13, 10); rang(476, 114, 222, 13, 10); rang(506, 146, 228, 13, 10); rang(537, 166, 232, 13, 9);
  return q.filter(e => e).sort((a, b) => a[0] - b[0]);
})();

/** Les pentes boisées de la vallée, au pied du rocher et sur les bords. */
function arbres(v) {
  for (let k = 0; k < 420; k++) {
    const x = alea(k, 840) * 430 - 10, y = -10 + k / 420 * 850, r = 7 + alea(k, 841) * 9;
    if (abs(x - xSentier(y)) < r + 22 || dansLEau(v, x, y, r) || dansLeRocher(x, y + 3) || dansLeRocher(x, y - HAUT * .8)) continue;
    if (y > 20 && y < 84 && x < 205 && x > 150) continue;
    if (x > 84 && x < 240 && y > 385 && y < 552) continue; if (x > 98 && x < 168 && y > 312 && y < 372) continue;
    if (abs(x - RAIL) < r + 13 && y > 385) continue; if (x > 218 && x < 252 && y > 130 && y < 172) continue;
    const pied = y < 440 && x > 180; if (!pied && alea(k, 842) > (y > 560 ? .5 : .6)) continue;
    touffe(x, y, r, 30 + k % 6, k);
  }
}
/** Les quelques maisons du bas de la carte, du même trait que la ville. */
const BOURG = [[30, 640, 1], [52, 664, 2], [84, 636, 3], [335, 660, 4], [360, 690, 5], [338, 560, 6], [356, 540, 0], [30, 560, 2], [24, 150, 3], [46, 176, 5], [30, 262, 0], [52, 30, 4], [340, 480, 2], [330, 505, 5]];

return {
  peindre(v) {
    arbres(v); rocher(); voie(); pontDuChateau(); ruine(); corniche(); place();
    for (const [, f] of [...QUARTIER, ...BOURG.filter(b => !dansLEau(v, b[0], b[1] - 8, 11)).map(([x, y, k]) => [y, () => bati(x, y, 15 + k, 12, 10, ENDUITS[k], ARDOISE[k % 4], 90 + k, { lucarnes: 1 })])].sort((a, b) => a[0] - b[0])) f();
    // Les tilleuls de la place, devant ses façades.
    for (const [x, y] of [[295, 40], [295, 55], [295, 70], [367, 40], [367, 55], [367, 70], [309, 81], [353, 81]]) touffe(x, y, 4.6, 33, floor(x + y) % 12);
  },
  /** Le tram en trois caisses, le drapeau du palais. */
  vif(t) {
    const g = O.g, c = (t % 26) / 26, u = c < .42 ? c / .42 : c < .54 ? 1 : 1 + (c - .54) / .46, f = u <= 1 ? 1 - (1 - u) ** 2 : 1 + (u - 1) ** 2, s = f <= 1 ? -50 + f * 312 : 262 + (f - 1) * 330;
    const en = s => s < 500 ? [RAIL + 4, s] : [RAIL + 4 + ((s - 500) / 60) ** 2 * 16, s];
    for (let k = 2; k >= 0; k--) {
      const a = en(s - k * 17), b = en(s - k * 17 - 15.4); tourne((a[0] + b[0]) / 2, (a[1] + b[1]) / 2, Math.atan2(a[1] - b[1], a[0] - b[0]) + PI / 2, () => {
        const q = 7.7; g.fillStyle = css('#3F2E14', .2); boite(-3.6, -q + 2, 5.6, q + 2, 2);
        g.fillStyle = css('#33404A'); g.fillRect(-2.6, -q - 1.2, 5.2, 2 * q + 2.4);
        g.fillStyle = css('#FAFAFA'); g.beginPath(); g.roundRect(-4, -q, 8, 2 * q, k === 0 ? [4, 4, 1, 1] : k === 2 ? [1, 1, 4, 4] : 1); g.fill();
        g.fillStyle = css('#ED2939'); g.fillRect(-4, -q + 4.4, 1.3, 2 * q - 8.8); g.fillStyle = css('#00A1DE'); g.fillRect(2.7, -q + 4.4, 1.3, 2 * q - 8.8);
        g.fillStyle = css('#C5CCD1'); boite(-1.9, -4, 1.9, 4, .8);
        g.fillStyle = O.nuit ? vrai('#FFD27A') : css('#33505F'); if (k === 0) boite(-2.9, -q + 1.1, 2.9, -q + 3.3, 1); if (k === 2) boite(-2.9, q - 3.3, 2.9, q - 1.1, 1);
      });
    }
    if (O.nuit) { const a = en(s + 1); lumiere(a[0], a[1], 1.3, '#E6EEF5') }
    // Le drapeau : rouge, blanc, bleu ciel.
    g.strokeStyle = css('#6E6558'); g.lineWidth = .9; g.lineCap = 'butt'; ligne(331, 111, 331, 96);
    for (let j = 0; j < 3; j++) { g.fillStyle = css(['#ED2939', '#FFFFFF', '#00A1DE'][j]); g.beginPath(); for (let i = 0; i <= 6; i++) g.lineTo(331.4 + i * 2, 96.4 + j * 2.5 + sin(t * 3 - i * .8) * i * .14); for (let i = 6; i >= 0; i--) g.lineTo(331.4 + i * 2, 98.95 + j * 2.5 + sin(t * 3 - i * .8) * i * .14); g.fill() }
  },
  noms() {
    const g = O.g; g.textAlign = 'center'; g.textBaseline = 'alphabetic'; g.font = 'italic 700 10.5px Roboto,Arial,sans-serif'; g.lineJoin = 'round';
    for (const [n, x, y] of [['Plëss', 331, 94], ['Palais', 331, 154], ['Kathedral', 334, 274], ['Bock', 200, 70]]) { g.strokeStyle = O.nuit ? vrai('#1B2A38', .9) : css('#FBF8F3', .95); g.lineWidth = 3.4; g.strokeText(n, x, y); g.fillStyle = O.nuit ? vrai('#F3EBD8') : '#3A2F22'; g.fillText(n, x, y) }
    tourne(264, 232, 1.42, () => { g.strokeStyle = O.nuit ? vrai('#1B2A38', .9) : css('#FBF8F3', .95); g.lineWidth = 3.4; g.strokeText('Corniche', 0, 0); g.fillStyle = O.nuit ? vrai('#F3EBD8') : '#3A2F22'; g.fillText('Corniche', 0, 0) });
  }
};
};
if (typeof module !== 'undefined') module.exports = Ville;
