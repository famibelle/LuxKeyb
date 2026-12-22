// node magazine/a1-n01/pdf.js : index.html vers sortie/maquette-a1-n01.pdf
const { chromium } = require('playwright'); const d = __dirname;
(async () => { const b = await chromium.launch(); const p = await b.newPage();
  await p.goto('file://' + d + '/index.html'); await p.evaluate(() => document.fonts.ready);
  // signale tout bloc dont le texte déborde
  console.log(await p.evaluate(() => [...document.querySelectorAll('.b,.q,.et')].filter(e => e.scrollHeight > e.clientHeight + 3 || e.scrollWidth > e.clientWidth + 3).map(e => [...document.querySelectorAll('.page')].indexOf(e.closest('.page')) + 1 + ' ' + e.className + ' ' + e.scrollHeight + '/' + e.clientHeight + ' ' + e.innerText.slice(0, 30)).join('\n') || 'aucun débordement'));
  await p.pdf({ path: d + '/sortie/maquette-a1-n01.pdf', preferCSSPageSize: true, printBackground: true }); await b.close(); })();
