// La scène de la table -> promo_ecrans/table_<langue>.mp4 (1080 x 1500, la vidéo à partir
// de y = 420), en une à deux minutes. Demande Playwright, ffmpeg et three.js :
//   npm pack three@0.170.0 && tar xzf three-0.170.0.tgz
//   node rendre.js package/build/three.module.js fr
const { chromium } = require('playwright'), http = require('http'), fs = require('fs'), path = require('path'), os = require('os');
const { execFileSync } = require('child_process');
const VIDEO = path.dirname(__dirname), TROIS = path.resolve(process.argv[2]), LANGUE = process.argv[3] || 'fr', HAUT = 420, IMAGES = 204, PARTS = 3;
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.png': 'image/png', '.webp': 'image/webp' };
const serveur = http.createServer((q, r) => {
  const u = decodeURIComponent(q.url.split('?')[0]), f = u === '/three.module.js' ? TROIS : path.join(VIDEO, u);
  if (!fs.existsSync(f)) { r.writeHead(404); return r.end(); }
  r.writeHead(200, { 'content-type': TYPES[path.extname(f)] || 'application/octet-stream' }); r.end(fs.readFileSync(f));
});
const d = fs.mkdtempSync(path.join(os.tmpdir(), 'table-'));
async function part(k) {
  const b = await chromium.launch({ args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader'] });
  const p = await b.newPage({ viewport: { width: 1080, height: 1920 } });
  p.on('pageerror', e => console.error(String(e)));
  await p.goto(`http://localhost:${serveur.address().port}/promo_table/table.html?${LANGUE}`);
  await p.waitForFunction('window.pret', null, { timeout: 60000 });
  for (let i = k; i < IMAGES; i += PARTS) {
    await p.evaluate(t => rendu(t), i / 30);
    await p.screenshot({ path: `${d}/${String(i).padStart(3, '0')}.jpg`, type: 'jpeg', quality: 97, clip: { x: 0, y: HAUT, width: 1080, height: 1920 - HAUT } });
  }
  await b.close();
}
serveur.listen(0, async () => {
  await Promise.all(Array.from({ length: PARTS }, (_, k) => part(k)));
  serveur.close();
  execFileSync('ffmpeg', ['-v', 'error', '-y', '-framerate', '30', '-i', `${d}/%03d.jpg`, '-c:v', 'libx264', '-crf', '14', '-pix_fmt', 'yuv420p', `${VIDEO}/promo_ecrans/table_${LANGUE}.mp4`]);
  fs.rmSync(d, { recursive: true });
});
