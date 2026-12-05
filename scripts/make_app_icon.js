#!/usr/bin/env node
/*
 * Icône de l'application : la touche « Ë ».
 *
 * Remplace l'ancienne icône au lion, refusée par Google Play (usurpation
 * d'identité) : le lion couronné reprend les armoiries de l'État (loi du
 * 23 juin 1972, art. 232bis du Code pénal) et les deux angles rouge et bleu en
 * diagonale rappellent le symbole X de la marque pays LMIH. La nouvelle icône
 * n'emprunte aucun emblème : une touche de clavier, la lettre Ë, et le rouge du
 * drapeau en simple accent sur le tréma.
 *
 * Produit, depuis la racine du dépôt :
 *   Logos/icone-touche-e-{clair,sombre,mono}.svg   sources vectorielles
 *   Logos/icone-touche-e-512.png                   icône du Play Store (claire)
 *   android_keyboard/app/src/main/res/
 *     mipmap-<d>dpi/ic_launcher{,_round}.png       icône classique, mode clair
 *     mipmap-night-<d>dpi/ic_launcher{,_round}.png icône classique, mode sombre
 *     mipmap{,-night}-<d>dpi/ic_launcher_foreground.png  couche avant adaptative
 *     mipmap-<d>dpi/ic_launcher_monochrome.png     icônes à thème (Android 13+)
 *     mipmap-anydpi-v26/ic_launcher{,_round}.xml   icône adaptative
 *     values{,-night}/ic_launcher_background.xml   couleur du fond
 *
 * Usage : node scripts/make_app_icon.js   (Playwright et Chromium requis)
 */
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const REPO = path.resolve(__dirname, '..');
const RES = path.join(REPO, 'android_keyboard/app/src/main/res');
const LOGOS = path.join(REPO, 'Logos');

// fond, dessus de touche, flanc, lettre, tréma
const THEMES = {
  clair: ['#00A3E0', '#FFFFFF', '#C9D3DA', '#1F2A33', '#EF3340'],
  sombre: ['#16212A', '#2B3A46', '#0B1218', '#FFFFFF', '#FF5A66'],
};
const FONT = 'DejaVu Sans, Arial, sans-serif';
const DENSITES = { m: 1, h: 1.5, xh: 2, xxh: 3, xxxh: 4 };

/*
 * Le centrage du « Ë », repris le 5 décembre 2026 : la lettre paraissait basse.
 *
 * Le premier dessin centrait l'E **et son tréma** dans la touche. Le groupe,
 * lui, était juste à 2,6 px près sur 290 ; mais l'œil ne lit pas un groupe, il
 * lit une lettre, et celle-là tombait bas. Mesuré sur un rendu, pas estimé :
 * l'encre du E occupe 0,729 fois la taille de police, donc son centre est à
 * `0,845 h − 0,3645 × 0,69 h = 0,5935 h` du haut de la touche, soit 9,35 % de
 * la hauteur sous le milieu, 27 px sur l'icône de 512.
 *
 * On remonte le groupe de la **moitié** de cet écart plutôt que de la totalité.
 * Entièrement centrée, la lettre est juste, mais les deux points montent à
 * 13 px du bord arrondi et se collent au blanc aux petites tailles ; à moitié,
 * il reste 26,5 px de marge et l'écart tombe à 4,7 %, sous le seuil où l'œil
 * le remarque.
 *
 * Le second défaut est horizontal : `text-anchor="middle"` centre la **chasse**
 * de la lettre, pas son encre, et le E de DejaVu Sans Bold n'est pas symétrique
 * dans sa chasse. Son encre sortait 0,00925 fois la taille de police à droite
 * du milieu, 1,85 px sur l'icône de 512. On décale la lettre d'autant.
 */
const REMONTEE = 0.04675;            // en hauteur de touche : la moitié de l'écart mesuré
const RECENTRAGE = 0.00925 * 0.69;   // idem : l'encre du E, et non sa chasse

/** Une touche vue de face avec son flanc ; (x, y) = coin du dessus. */
function touche([, cap, flanc, lettre, trema], x, y, l, h, e) {
  const r = l * 0.19;
  return `<rect x="${x}" y="${y + e}" width="${l}" height="${h}" rx="${r}" fill="${flanc}"/>`
    + `<rect x="${x}" y="${y}" width="${l}" height="${h}" rx="${r}" fill="${cap}"/>`
    + `<text x="${x + l / 2 - h * RECENTRAGE}" y="${y + h * (0.845 - REMONTEE)}" `
    + `text-anchor="middle" font-family="${FONT}" `
    + `font-weight="700" font-size="${h * 0.69}" fill="${lettre}">E</text>`
    + `<circle cx="${x + l * 0.36}" cy="${y + h * (0.207 - REMONTEE)}" r="${l * 0.067}" fill="${trema}"/>`
    + `<circle cx="${x + l * 0.64}" cy="${y + h * (0.207 - REMONTEE)}" r="${l * 0.067}" fill="${trema}"/>`;
}

const svg = (t, corps, fond) => `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${t} ${t}" `
  + `width="${t}" height="${t}">${fond ? `<rect width="${t}" height="${t}" fill="${fond}"/>` : ''}${corps}</svg>`;

/** L'icône pleine (Play Store, icône classique) sur 512. */
const complet = (t) => svg(512, touche(THEMES[t], 106, 100, 300, 290, 26), THEMES[t][0]);

/** Couche avant adaptative sur 108 dp : la touche tient dans le cercle sûr de 66 dp. */
const avant = (t) => svg(108, touche(THEMES[t], 32, 31, 44, 42, 4));

/**
 * Couche monochrome : seule la forme compte, le système la teinte.
 * Ses cotes ont été arrondies à la main sur une touche de 40 ; on leur applique
 * le même recentrage que ci-dessus plutôt que de tout recalculer.
 */
const mono = () => svg(108,
  '<rect x="34" y="33" width="40" height="40" rx="8" fill="none" stroke="#000" stroke-width="3.5"/>'
  + `<text x="${54 - 40 * RECENTRAGE}" y="${67 - 40 * REMONTEE}" text-anchor="middle" `
  + `font-family="${FONT}" font-weight="700" font-size="27">E</text>`
  + `<circle cx="48.5" cy="${41.5 - 40 * REMONTEE}" r="2.6"/>`
  + `<circle cx="59.5" cy="${41.5 - 40 * REMONTEE}" r="2.6"/>`);

function ecrire(fichier, texte) {
  fs.mkdirSync(path.dirname(fichier), { recursive: true });
  fs.writeFileSync(fichier, texte);
}

async function rendre(page, source, sortie, px, forme, opaque = false) {
  const clip = { rond: 'border-radius:50%;', carre: 'border-radius:18%;' }[forme] || '';
  const src = 'data:image/svg+xml;base64,' + Buffer.from(source).toString('base64');
  await page.setViewportSize({ width: px, height: px });
  await page.setContent(`<html><body style="margin:0;background:transparent">`
    + `<div style="width:${px}px;height:${px}px;overflow:hidden;${clip}">`
    + `<img src="${src}" width="${px}" height="${px}" style="display:block"></div></body></html>`);
  await page.waitForFunction(() => document.images[0].complete);
  fs.mkdirSync(path.dirname(sortie), { recursive: true });
  await page.screenshot({ path: sortie, omitBackground: !opaque });
}

(async () => {
  for (const t of Object.keys(THEMES)) ecrire(path.join(LOGOS, `icone-touche-e-${t}.svg`), complet(t) + '\n');
  ecrire(path.join(LOGOS, 'icone-touche-e-mono.svg'), mono() + '\n');

  const adaptive = '<?xml version="1.0" encoding="utf-8"?>\n'
    + '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
    + '    <background android:drawable="@color/ic_launcher_background"/>\n'
    + '    <foreground android:drawable="@mipmap/ic_launcher_foreground"/>\n'
    + '    <monochrome android:drawable="@mipmap/ic_launcher_monochrome"/>\n'
    + '</adaptive-icon>\n';
  for (const nom of ['ic_launcher', 'ic_launcher_round']) ecrire(path.join(RES, 'mipmap-anydpi-v26', `${nom}.xml`), adaptive);
  for (const [t, dossier] of [['clair', 'values'], ['sombre', 'values-night']]) {
    ecrire(path.join(RES, dossier, 'ic_launcher_background.xml'),
      '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
      + `    <color name="ic_launcher_background">${THEMES[t][0]}</color>\n</resources>\n`);
  }

  const nav = await chromium.launch();
  const page = await nav.newPage();
  await rendre(page, complet('clair'), path.join(LOGOS, 'icone-touche-e-512.png'), 512, null, true);
  for (const [d, k] of Object.entries(DENSITES)) {
    for (const [t, suffixe] of [['clair', ''], ['sombre', '-night']]) {
      const dossier = path.join(RES, `mipmap${suffixe}-${d}dpi`);
      await rendre(page, complet(t), path.join(dossier, 'ic_launcher.png'), Math.round(48 * k), 'carre');
      await rendre(page, complet(t), path.join(dossier, 'ic_launcher_round.png'), Math.round(48 * k), 'rond');
      await rendre(page, avant(t), path.join(dossier, 'ic_launcher_foreground.png'), Math.round(108 * k));
    }
    await rendre(page, mono(), path.join(RES, `mipmap-${d}dpi`, 'ic_launcher_monochrome.png'), Math.round(108 * k));
  }
  await nav.close();
  console.log('icônes écrites');
})();
