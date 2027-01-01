// Monte docs/Screenshots/lux_partage_carte.webp : node partage.js <partage.png> <dossier de travail>
// Chaque étape : [durée en ms, doigt, messagerie, ligne éclairée].
// Le message rempli ouvre la boucle : c'est lui que montre l'image avant de bouger.
const { chromium } = require('playwright'), fs = require('fs'), path = require('path')
const [, , carte, dossier] = process.argv
const plan = [[1800, 0, 1], [1100, 0, 0], [120, .5, 0], [350, 1, 0], [90, 0, .25], [90, 0, .6], [90, 0, .85], [900, 0, 1],
  [1700, 0, 1, 'o'], [1500, 0, 1, 'i'], [1900, 0, 1, 'lien']];
(async () => {
  const image = 'data:image/png;base64,' + fs.readFileSync(carte).toString('base64')
  const nav = await chromium.launch(), page = await nav.newPage({ viewport: { width: 680, height: 512 } })
  await page.setContent(fs.readFileSync(path.join(__dirname, 'partage.html'), 'utf8').replaceAll('CARTE', image))
  await page.waitForTimeout(400)
  for (let k = 0; k < plan.length; k++) {
    await page.evaluate(([, d, m, s]) => etat(d, m, s || ''), plan[k])
    await page.screenshot({ path: path.join(dossier, `p${String(k).padStart(2, '0')}_${plan[k][0]}.png`) })
  }
  await nav.close()
})()
