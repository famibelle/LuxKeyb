// node magazine/telephone.js <numéro>/index.html <page 1..16> <sortie.png> [largeur mm, 70 par défaut]
// node magazine/telephone.js <numéro>/index.html tout <dossier>      [largeur mm]  : les seize pages d'un coup
//
// La même page, refaite à la largeur d'un téléphone. Le magazine est écrit une
// seule fois, en A4 : ici chaque bloc est repris seul et remis à la largeur de
// l'écran, si bien que le texte garde sa taille absolue et se replie tout seul.
// Une page A4 entière sur un téléphone donne un texte de l'ordre de 9 sp ; les
// mêmes mots dans un bloc à la largeur de l'écran en font 20 à 27. Ce qui
// limite, c'est la largeur, jamais la hauteur : découper la page en bandes ne
// gagnerait rien.
//
// Trois sortes de morceaux, décidées toutes seules :
//   - ce qui porte du texte et ne contient pas de dessin de plus de 26 mm se
//     replie (les vignettes et les flashcodes sont des icônes, pas des dessins) ;
//   - tout le reste devient une vue : la page entière est clonée, les blocs de
//     texte déjà sortis y sont masqués, et on la cadre sur le morceau voulu,
//     à l'échelle. Le dessin reste donc vectoriel, rien n'est redécoupé dans
//     une image ;
//   - un bloc trop grand pour tenir (la BD) donne ses cases une à une, et une
//     colonne purement décorative est laissée au papier.
//
// L'ordre de lecture est l'ordre d'écriture de construire.py, qui est le bon :
// le trier par position mélangerait les deux colonnes d'une page.
//
// À vérifier une fois par numéro, parce que le script ne le voit pas : l'ordre
// des blocs, les vues plus larges que 120 mm (leurs bulles deviennent petites),
// et les textes qui parlent au lecteur de papier (« visez ce code »).

const { chromium } = require('playwright');
const chemin = require('path');
const MM = 3.7795;                                   // px CSS par mm
// La mise en page vit dans telephone-page.js, en DOM pur : le même fichier
// tournera dans la WebView de l'application. Ici on ne fait que la piloter.
const PAGE = chemin.join(__dirname, 'telephone-page.js');
const unePage = async (p, url, n, sortie, LARG) => {
  await p.goto(url);
  await p.evaluate(() => document.fonts.ready);
  await p.addScriptTag({ path: PAGE });
  await p.evaluate(([n, LARG]) => window.Telephone.mettreEnPage(n, LARG), [n, LARG]);
  await p.evaluate(() => document.fonts.ready);
  const replies = await p.evaluate(() => window.Telephone.repli());
  await p.evaluate(() => document.fonts.ready);
  const alertes = await p.evaluate(() => window.Telephone.alertes());
  await p.locator('#tel').screenshot({ path: sortie });
  return { page: n, plan: await p.evaluate(() => window.__plan), replies, alertes };
};

(async () => {
  const [, , fichier, quoi, sortie, largeurMM = '70'] = process.argv;
  if (!fichier || !quoi || !sortie) { console.error(require('fs').readFileSync(__filename, 'utf8').split('\n').filter(l => l.startsWith('//')).join('\n')); process.exit(2); }
  const LARG = Number(largeurMM);
  const url = 'file://' + chemin.resolve(fichier);
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: Math.round(LARG * MM), height: 1200 },
                              deviceScaleFactor: 1080 / (LARG * MM) });
  let rendu;
  if (quoi === 'tout') {
    require('fs').mkdirSync(sortie, { recursive: true });
    rendu = [];
    for (let n = 1; n <= 16; n++)
      rendu.push(await unePage(p, url, n, chemin.join(sortie, String(n).padStart(2, '0') + '.png'), LARG));
  } else {
    rendu = [await unePage(p, url, Number(quoi), sortie, LARG)];
  }
  console.log(JSON.stringify(rendu.length === 1 ? rendu[0] : rendu));
  await b.close();
})();
