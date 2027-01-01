/* La ville haute de la région Stad, pour la maquette du voyage : palais, place
   d'Armes, cathédrale, Bock et Corniche. Se branche sur voyage.js par
   `v.ville = Ville(Voyage.outils)`. Les ordonnées sont comptées du haut de la
   carte, en dp ; un bâtiment est posé par le milieu et le pied de sa façade,
   que l'on voit un peu, sous son toit. */
'use strict';
const Ville = O => {
const { css, vrai, rond, boite, ligne, tourne, lumiere, touffe, alea, xSentier, dansLEau, neige } = O;
const { sin, cos, PI, min, max, abs } = Math;
const ARDOISE = ['#5F6B78', '#6C7784', '#566370', '#76808A'];
const ENDUITS = ['#E9E3DA', '#DDBFB4', '#C9D2D6', '#E6D3B3', '#C98F76', '#C3CDBB', '#EFEAE2'];

const floor = Math.floor;
/** Une ligne adoucie qui passe par les points, en petits segments : la crête,
    le mur, le parapet et le chemin suivent tous la même. */
const lisse = (p, ferme) => {
  const n = p.length, q = i => ferme ? p[(i + n) % n] : p[max(0, min(n - 1, i))], s = [];
  for (let i = 0; i < (ferme ? n : n - 1); i++) for (let k = 0; k < 10; k++) { const u = k / 10, [a, b, c, d] = [q(i - 1), q(i), q(i + 1), q(i + 2)], f = j => .5 * (2 * b[j] + (c[j] - a[j]) * u + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * u * u + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * u ** 3); s.push([f(0), f(1)]) }
  return ferme ? s : [...s, p[n - 1]];
};
const surLigne = (p, pas, f) => { let r = pas / 2, k = 0; for (let i = 1; i < p.length; i++) { const [x, y] = p[i - 1], dx = p[i][0] - x, dy = p[i][1] - y, l = Math.hypot(dx, dy); for (; r < l; r += pas) f(x + dx * r / l, y + dy * r / l, dx / l, dy / l, k++); r -= l } };
const trace = p => { const g = O.g; g.beginPath(); for (const q of p) g.lineTo(q[0], q[1]) };
/** Le bord du plateau, du haut de la carte à la Corniche, et le Bock, seul
    sur son éperon : le pont du Château enjambe l'entaille entre les deux. */
const BORD = lisse([[266, -40], [259, 20], [253, 60], [251, 86], [251, 108], [255, 138], [262, 172], [270, 210], [277, 255], [287, 305], [307, 348], [340, 380], [378, 396], [424, 402], [470, 403]]);
const PLATEAU = [...BORD, [470, -40]];
const BOCK = lisse([[224, 86], [205, 80], [185, 84], [173, 96], [179, 110], [202, 118], [224, 117], [226, 102]], true);
/** La Corniche commence au pont ; PENTE est le fruit du mur, qui le montre de trois quarts. */
const CORNICHE = BORD.filter(q => q[1] > 104), HAUT = 32, PENTE = -.34, PONT = 99;
const dansForme = (F, x, y) => { let d = false; for (let i = 0, j = F.length - 1; i < F.length; j = i++) { const [a, b] = F[i], [c, e] = F[j]; if (b > y !== e > y && x < (c - a) * (y - b) / (e - b) + a) d = !d } return d };
const dansLeRocher = (x, y) => dansForme(PLATEAU, x, y) || dansForme(BOCK, x, y);
/** L'abscisse du bord à cette hauteur : les rangées de maisons s'y calent. */
const bordA = y => BORD.find(q => q[1] >= y)[0];

/** Une masse de grès : ses lits du pied à la crête, puis son dessus. */
function masse(F, dessus, pente) {
  const g = O.g, pose = d => { g.save(); g.translate(d * pente, d); trace(F); g.closePath(); g.fill(); g.restore() };
  g.fillStyle = css('#3F2E14', .13); g.save(); g.translate(-4, 4); pose(HAUT); g.restore();
  for (let d = HAUT; d > 0; d -= .5) { const k = d / HAUT, j = floor(d); g.fillStyle = css(k > .88 ? '#8C8069' : j % 6 === 0 ? '#A39479' : ['#CDC0A8', '#C4B69C', '#BCAD92'][floor(k * 2.99)]); pose(d) }
  g.fillStyle = css(dessus); pose(0);
}
/** Ce qui est taillé dans le mur : on dessine à plat, x le long du bord, y vers le pied. */
const surMur = (p, pas, pente, f) => surLigne(p, pas, (x, y, tx, ty, k) => { const g = O.g; if (abs(tx) < .42) return; g.save(); g.transform(tx, ty, pente, 1, x, y); f(k); g.restore() });
function rocher() {
  const g = O.g;
  masse(PLATEAU, O.ete ? '#DED6CB' : '#E4E0DA', PENTE); masse(BOCK, O.ete ? '#AFC79A' : '#D5D8CC', 0);
  // Les ouvertures des casemates, dans le rocher du Bock.
  surMur(BOCK.slice(34, 58), 10, 0, k => { g.fillStyle = css('#4A3F33'); g.beginPath(); g.arc(0, 13, 2, PI, 0); g.lineTo(2, 17); g.lineTo(-2, 17); g.fill(); if (O.nuit) lumiere(0, 14.5, .9) });
}
/** La Corniche : le mur et ses arcades, le chemin posé sur sa crête, le parapet au bord. */
function corniche() {
  const g = O.g;
  surMur(CORNICHE, 9, PENTE, () => { g.fillStyle = css('#857660'); g.beginPath(); g.arc(0, 10, 2.9, PI, 0); g.lineTo(2.9, 22); g.lineTo(-2.9, 22); g.fill(); g.fillStyle = css('#5F5342', .5); g.fillRect(-2.9, 10, 1.3, 12) });
  // Un seul chemin : il sort du Bock, passe le pont et tourne sur le rempart.
  const dedans = []; surLigne(CORNICHE, 3, (x, y, tx, ty) => dedans.push([x + ty * 6.4, y - tx * 6.4]));
  const chemin = [...lisse([[203, PONT + 4], [214, PONT + 1], [236, PONT], [250, PONT], [256.5, PONT + 4], dedans[2]]), ...dedans.slice(3)];
  for (const [c, l] of [['#B09F86', 11.4], ['#F3EADB', 9.4]]) { trace(chemin); g.strokeStyle = css(c); g.lineWidth = l; g.lineCap = 'round'; g.lineJoin = 'round'; g.stroke() }
  for (const [c, l, d] of [['#8C7D67', 3, .9], ['#E2D6C1', 2.4, 0]]) { g.save(); g.translate(0, d); trace(CORNICHE); g.strokeStyle = css(c); g.lineCap = 'butt'; g.lineWidth = l; g.stroke(); g.restore() }
  // Les bancs de la promenade, ou ses lanternes la nuit.
  surLigne(dedans, 27, (x, y, tx, ty) => { if (O.nuit) lumiere(x, y, 1.5); else { g.fillStyle = css('#8A5A34'); tourne(x + ty * 2.6, y - tx * 2.6, Math.atan2(ty, tx), () => g.fillRect(-2.6, -.8, 5.2, 1.6)) } });
}
/** Le pont du Château, en grès rouge, d'aplomb entre le Bock et la ville. */
function pontDuChateau() {
  const g = O.g, a = 222, b = 254, m = (a + b) / 2, h = PONT + 6, pied = 142;
  g.fillStyle = css('#3F2E14', .15); g.fillRect(a - 2, pied - 1, b - a + 2, 4);
  g.fillStyle = css('#A4604F'); g.fillRect(a, h, b - a, pied - h); g.fillStyle = css('#8A4D3F'); g.fillRect(a, h, 1.6, pied - h); g.fillRect(b - 1.6, h, 1.6, pied - h);
  const arche = (x, y, r, bas) => { g.fillStyle = css('#C68471'); g.beginPath(); g.arc(x, y, r + 1.1, PI, 0); g.lineTo(x + r + 1.1, bas); g.lineTo(x - r - 1.1, bas); g.fill(); g.fillStyle = css('#4B2F29'); g.beginPath(); g.arc(x, y, r, PI, 0); g.lineTo(x + r, bas); g.lineTo(x - r, bas); g.fill() };
  for (const d of [-9.6, 0, 9.6]) arche(m + d, h + 7, 2.9, h + 13); for (const d of [-7.6, 7.6]) arche(m + d, h + 24, 5, pied);
  g.strokeStyle = css('#C68471'); g.lineWidth = 1; g.lineCap = 'butt'; ligne(a, h + 15.5, b, h + 15.5);
}
/** Les garde-corps du pont, par-dessus le chemin. */
function gardeCorps() { const g = O.g; g.fillStyle = css('#B9705D'); g.fillRect(224, PONT - 7.2, 27, 2.2); g.fillRect(222, PONT + 4.4, 30, 2.8); g.fillStyle = css('#D39A88'); g.fillRect(222, PONT + 4.4, 30, .9) }
/** La Huelen Zant, la tour ruinée au bout du Bock, et ses vieux murs. */
function ruine() {
  const g = O.g; g.save(); g.translate(8, -13); g.fillStyle = css('#3F2E14', .15); boite(176, 108, 190, 116, 2);
  g.fillStyle = css('#B5A78E'); g.beginPath(); [[175, 113], [175, 97], [178, 93], [180, 99], [183, 95], [186, 103], [186, 113]].forEach(p => g.lineTo(...p)); g.fill();
  g.fillStyle = css('#96876E'); g.beginPath(); [[182, 113], [182, 97], [183, 95], [186, 103], [186, 113]].forEach(p => g.lineTo(...p)); g.fill();
  g.fillStyle = css('#4A3F33'); boite(177, 102, 180, 107, 1.5);
  g.restore();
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
/** Les maisons, posées du fond vers l'avant avec les monuments. */
const QUARTIER = (() => {
  const q = [], m = (x, y, l, h, p, k) => q.push([y, () => bati(x, y, l, h, p, ENDUITS[k % 7], ARDOISE[k % 4], k, { lucarnes: l > 15 ? 2 : l > 12 ? 1 : 0 })]);
  let k = 50; const rue = (y, b) => rang(y, max(bordA(y), bordA(y - 22)) + (y > 100 ? 17 : 6), b); const rang = (y, a, b, h = 13, p = 10) => { let x = a; while (x < b - 8) { let l = 12 + alea(k, 830) * 8; if (b - x - l < 9) l = b - x; m(x + l / 2, y, l, h + alea(k, 832) * 4, p + alea(k, 833) * 2, k++); x += l + .4 } };
  rue(2, 424); rue(26, 288); q.push([27, () => bati(331, 27, 54, 15, 11, '#E4D9C6', '#5F6B78', 21, { etages: 2, baies: 11, lucarnes: 5, nu: 1 })]);
  rue(54, 286); rue(82, 286); rue(110, 297); rang(27, 360, 424); rang(56, 376, 424); rang(84, 376, 424); rang(112, 360, 424); rang(141, 362, 424);
  q.push([142, () => palais(331, 142)]); rue(138, 300); rue(184, 424);
  q.push([212, () => { bati(303, 212, 24, 11, 11, '#E8DCCB', '#5F6B78', 61, { etages: 1, baies: 4, nu: 1 }); tour(292, 213, 6.4, 20, 9, '#E8DCCB', '#4E5A66', true) }]);
  rang(213, 372, 424, 12, 10); rang(239, 374, 424, 12, 10); rang(264, 374, 424, 12, 10); q.push([262, () => cathedrale(334, 262)]); rue(301, 424); rue(327, 424); rue(352, 424);
  // En bas : l'abbaye de Neimënster, le Grund le long de l'Alzette.
  q.push([352, () => { bati(131, 352, 42, 12, 12, '#E9DFCE', '#5A6672', 71, { etages: 2, baies: 9, lucarnes: 3, nu: 1 }); tour(110, 352, 7, 21, 27, '#E9DFCE') }]);
  rang(418, 100, 186, 12, 10); rang(447, 92, 204, 13, 10); rang(476, 114, 222, 13, 10); rang(506, 146, 228, 13, 10); rang(537, 166, 232, 13, 9);
  return q.filter(e => e).sort((a, b) => a[0] - b[0]);
})();

/** Les pentes boisées de la vallée, au pied du rocher et sur les bords. */
function arbres(v) {
  for (let k = 0; k < 420; k++) {
    const x = alea(k, 840) * 430 - 10, y = -10 + k / 420 * 850, r = 7 + alea(k, 841) * 9;
    if (abs(x - xSentier(y)) < r + 22 || dansLEau(v, x, y, r) || dansLeRocher(x, y + 3) || dansLeRocher(x - HAUT * PENTE, y - HAUT) || dansLeRocher(x - r - HAUT * PENTE * .5 + r * 1.6, y - HAUT * .5)) continue;
    if (y > 20 && y < 84 && x < 205 && x > 150) continue;
    if (x > 84 && x < 240 && y > 385 && y < 552) continue; if (x > 98 && x < 168 && y > 312 && y < 372) continue;
    if (x > 205 && x < 258 && y > 90 && y < 172) continue;
    const pied = y < 440 && x > 180; if (!pied && alea(k, 842) > (y > 560 ? .5 : .6)) continue;
    touffe(x, y, r, 30 + k % 6, k);
  }
}
/** Les quelques maisons du bas de la carte, du même trait que la ville. */
const BOURG = [[30, 640, 1], [52, 664, 2], [84, 636, 3], [335, 660, 4], [360, 690, 5], [338, 560, 6], [356, 540, 0], [30, 560, 2], [24, 150, 3], [46, 176, 5], [30, 262, 0], [52, 30, 4], [340, 480, 2], [330, 505, 5]];

return {
  peindre(v) {
    arbres(v); rocher(); pontDuChateau(); ruine(); corniche(); gardeCorps(); place();
    for (const [, f] of [...QUARTIER, ...BOURG.filter(b => !dansLEau(v, b[0], b[1] - 8, 11)).map(([x, y, k]) => [y, () => bati(x, y, 15 + k, 12, 10, ENDUITS[k], ARDOISE[k % 4], 90 + k, { lucarnes: 1 })])].sort((a, b) => a[0] - b[0])) f();
    // Les tilleuls de la place, devant ses façades.
    for (const [x, y] of [[295, 40], [295, 55], [295, 70], [367, 40], [367, 55], [367, 70], [309, 81], [353, 81]]) touffe(x, y, 4.6, 33, floor(x + y) % 12);
  },
  /** Le drapeau du palais. */
  vif(t) {
    const g = O.g;
    // Le drapeau : rouge, blanc, bleu ciel.
    g.strokeStyle = css('#6E6558'); g.lineWidth = .9; g.lineCap = 'butt'; ligne(331, 111, 331, 96);
    for (let j = 0; j < 3; j++) { g.fillStyle = css(['#ED2939', '#FFFFFF', '#00A1DE'][j]); g.beginPath(); for (let i = 0; i <= 6; i++) g.lineTo(331.4 + i * 2, 96.4 + j * 2.5 + sin(t * 3 - i * .8) * i * .14); for (let i = 6; i >= 0; i--) g.lineTo(331.4 + i * 2, 98.95 + j * 2.5 + sin(t * 3 - i * .8) * i * .14); g.fill() }
  },
  noms() {
    const g = O.g; g.textAlign = 'center'; g.textBaseline = 'alphabetic'; g.font = 'italic 700 10.5px Roboto,Arial,sans-serif'; g.lineJoin = 'round';
    for (const [n, x, y] of [['Plëss', 331, 94], ['Palais', 331, 154], ['Kathedral', 334, 274], ['Bock', 200, 70]]) { g.strokeStyle = O.nuit ? vrai('#1B2A38', .9) : css('#FBF8F3', .95); g.lineWidth = 3.4; g.strokeText(n, x, y); g.fillStyle = O.nuit ? vrai('#F3EBD8') : '#3A2F22'; g.fillText(n, x, y) }
    tourne(256, 262, 1.4, () => { g.strokeStyle = O.nuit ? vrai('#1B2A38', .9) : css('#FBF8F3', .95); g.lineWidth = 3.4; g.strokeText('Corniche', 0, 0); g.fillStyle = O.nuit ? vrai('#F3EBD8') : '#3A2F22'; g.fillText('Corniche', 0, 0) });
  }
};
};
if (typeof module !== 'undefined') module.exports = Ville;
