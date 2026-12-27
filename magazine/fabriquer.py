#!/usr/bin/env python3
"""Fabrique et contrôle un ou plusieurs numéros du magazine, en parallèle.

    python3 magazine/fabriquer.py a1-n01 b1-n01        # index.html, PDF, EPUB, contrôles et planches à regarder
    python3 magazine/fabriquer.py --site a1-n01        # la même chose, puis copie dans docs/magazine/ si tout passe
                                                      # (PDF, EPUB, couverture, et les deux jeux de pages : A4 pour les
                                                      #  tablettes, blocs refaits pour les téléphones, voir telephone.js ;
                                                      #  --sans-ecrans les laisse de côté tant que le site ne les lit pas)

Contrôles : textes qui débordent, EPUB (epubcheck, images et polices de chaque page), codes à scanner lisibles,
Flashcode inchangé si le numéro est paru, pages différentes de la version publiée, ou, pour un numéro neuf,
pages encore identiques au numéro précédent. Il faut segno, opencv-python-headless et numpy (pip), pdftoppm et java."""
import json, re, shutil, subprocess, sys, tempfile, urllib.request, zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import cv2, numpy as np
M = Path(__file__).resolve().parent; SITE = M.parent / 'docs/magazine'
VERSION = '5.2.1'; CACHE = Path.home() / '.cache/epubcheck'; JAR = CACHE / f'epubcheck-{VERSION}/epubcheck.jar'
def lance(*c):
    r = subprocess.run([str(x) for x in c], capture_output=True, text=True)
    return r.returncode, (r.stdout + r.stderr).strip()
def epubcheck():
    if JAR.exists(): return
    CACHE.mkdir(parents=True, exist_ok=True); z = CACHE / 'e.zip'
    with urllib.request.urlopen(f'https://github.com/w3c/epubcheck/releases/download/v{VERSION}/epubcheck-{VERSION}.zip', timeout=60) as r: z.write_bytes(r.read())
    zipfile.ZipFile(z).extractall(CACHE); z.unlink()
def rendu(pdf, vers, dpi):
    vers.mkdir(); subprocess.run(['pdftoppm', '-r', str(dpi), '-png', pdf, vers / 'p'], check=True)
    return [cv2.imread(str(f)) for f in sorted(vers.glob('*.png'))]
def codes(images):
    """Tous les codes d'une page, lus à deux échelles comme le ferait un téléphone plus ou moins près."""
    lu = {}
    for i, im in enumerate(images, 1):
        for k in (1, 1.6):
            ok, t, _, _ = cv2.QRCodeDetector().detectAndDecodeMulti(cv2.resize(im, None, fx=k, fy=k, interpolation=cv2.INTER_CUBIC))
            for x in t if ok else ():
                if x: lu.setdefault(x, i)
    return lu
def ecart(a, b):
    """La part de la page qui a changé."""
    if a.shape != b.shape: return 1
    return float((np.abs(cv2.blur(a, (3, 3)).astype(int) - cv2.blur(b, (3, 3))).max(axis=2) > 20).mean())
def numero(nom):
    d, tmp, dit, ko = M / nom, Path(tempfile.mkdtemp(prefix=f'magazine-{nom}-')), [], []
    (d / 'sortie').mkdir(exist_ok=True); info = json.loads((d / 'numero.json').read_text())
    pdf, epub = (d / f'sortie/wuertschatz-{nom}.{x}' for x in ('pdf', 'epub'))
    code, t = lance('python3', d / 'construire.py')
    if code: return nom, dit, ['construire.py : ' + t[-600:]], tmp
    code, t = lance('node', M / 'pdf.js', d, pdf.name)
    if code or t != 'aucun débordement': ko.append('débordement : ' + t[-900:])
    code, t = lance('node', M / 'epub.js', d, epub, info['titre'], info['description'])
    if code: return nom, dit, ko + ['EPUB : ' + t[-600:]], tmp
    zipfile.ZipFile(epub).extractall(tmp / 'epub')
    with ThreadPoolExecutor(2) as ex:
        a, b = ex.submit(lance, 'java', '-jar', JAR, epub), ex.submit(lance, 'node', M / 'pages.js', tmp / 'epub')
        if a.result()[0] or '0 fatals / 0 errors / 0 warnings' not in a.result()[1]: ko.append('epubcheck : ' + a.result()[1][-900:])
        if b.result()[1] != 'pages complètes': ko.append('pages : ' + b.result()[1][-600:])
    im = rendu(pdf, tmp / 'pages', 110)
    if len(im) != 16: ko.append(f'{len(im)} pages au lieu de 16')
    lu = codes(im); dit += [f'code page {p} : {c}' for c, p in lu.items()]
    voulus = (d / 'index.html').read_text().count('aria-label="Code à scanner')
    if len(lu) != voulus: ko.append(f'{len(lu)} codes lus sur {voulus}')
    flash = {c for c in lu if c.startswith('LUXKEYB:')}
    if any(not c.startswith('LUXKEYB:C:') for c in flash): ko.append('code réservé : ne jamais le publier')
    # un hors-série (a1-hs2027) se compare au premier numéro de sa série, dont il reprend la mise en page
    serie, sorte, n = re.fullmatch(r'((?:[a-z]\d-)?)(n|hs)(\d+)', nom).groups(); paru = SITE / pdf.name; avant = SITE / f'wuertschatz-{serie}n{int(n)-1 if sorte == "n" else 1:02}.pdf'
    if paru.exists():
        old = rendu(paru, tmp / 'avant', 110)
        dit.append('pages différentes du site : ' + (', '.join(str(i) for i, (x, y) in enumerate(zip(im, old), 1) if ecart(x, y) > .0002) or 'aucune'))
        if {c for c in codes(old) if c.startswith('LUXKEYB:')} != flash: ko.append("Flashcode différent de celui du numéro paru : interdit")
    elif avant.exists():
        reste = [str(i) for i, (x, y) in enumerate(zip(im, rendu(avant, tmp / 'avant', 110)), 1) if ecart(x, y) < .01]
        if reste: ko.append('pages encore identiques au numéro précédent : ' + ', '.join(reste))
    # quatre planches de quatre pages, à regarder une par une
    for k in range(0, len(im), 4): cv2.imwrite(str(tmp / f'planche{k//4+1}.jpg'), np.hstack(im[k:k+4]), [cv2.IMWRITE_JPEG_QUALITY, 88])
    return nom, dit, ko, tmp
def pages_du_site(nom, tmp):
    """Les deux jeux de pages que liront le site et l'application : la page A4 pour les tablettes et le pincement,
    les blocs refaits à la largeur de l'écran pour les téléphones (voir telephone.js). Rend les alertes à regarder."""
    pdf = M / nom / f'sortie/wuertschatz-{nom}.pdf'
    a4, tel = SITE / 'pages' / nom, SITE / 'tel' / nom
    for d in (a4, tel): d.mkdir(parents=True, exist_ok=True)
    for i, im in enumerate(rendu(pdf, tmp / 'site250', 250), 1):   # 250 ppp : net sur une tablette de 10 pouces, et il reste de quoi pincer
        cv2.imwrite(str(a4 / f'{i:02}.webp'), im, [cv2.IMWRITE_WEBP_QUALITY, 82])
    code, t = lance('node', M / 'telephone.js', M / nom / 'index.html', 'tout', tmp / 'tel')
    if code: return ['ERREUR pages téléphone : ' + t[-500:]]
    for f in sorted((tmp / 'tel').glob('*.png')):
        cv2.imwrite(str(tel / (f.stem + '.webp')), cv2.imread(str(f)), [cv2.IMWRITE_WEBP_QUALITY, 84])
    poids = lambda d: sum(f.stat().st_size for f in d.glob('*.webp')) / 1048576
    dit = [f'pages du site : {poids(a4):.1f} Mo en A4, {poids(tel):.1f} Mo en téléphone']
    for page in json.loads(t):
        for a in page['alertes']: dit.append(f"page {page['page']} : {a}")
        for r in page['replies']: dit.append(f"page {page['page']} : « {r} » ne rentre pas en texte, laissé tel qu'il est dessiné")
    return dit

def une_du_site(nom):
    """La couverture, en deux tailles, seulement si elle a changé."""
    j = cv2.imread(str(M / nom / f'sortie/wuertschatz-{nom}.jpg')); v = SITE / f'wuertschatz-{nom}.jpg'
    if v.exists() and ecart(j, cv2.imread(str(v))) < .0002: return
    shutil.copy(M / nom / f'sortie/wuertschatz-{nom}.jpg', v)
    cv2.imwrite(str(SITE / f'wuertschatz-{nom}-640.webp'), cv2.resize(j, (640, round(j.shape[0] * 640 / j.shape[1])), interpolation=cv2.INTER_AREA), [cv2.IMWRITE_WEBP_QUALITY, 82])
if __name__ == '__main__':
    site = '--site' in sys.argv; ecrans = '--sans-ecrans' not in sys.argv; noms = [a for a in sys.argv[1:] if not a.startswith('--')] or sys.exit(__doc__)
    epubcheck(); rate = False; publie = False
    with ThreadPoolExecutor(2) as ex:
        for nom, dit, ko, tmp in ex.map(numero, noms):
            print(f'\n== {nom} : ' + ('À CORRIGER' if ko else 'tout passe')); print('\n'.join(['  ' + x for x in dit] + ['  ERREUR ' + x for x in ko] + [f'  planches : {tmp}/planche1.jpg à planche4.jpg']))
            rate |= bool(ko)
            if site and not ko:
                for x in ('pdf', 'epub'): shutil.copy(M / nom / f'sortie/wuertschatz-{nom}.{x}', SITE)
                une_du_site(nom)
                if ecrans: print('\n'.join('  ' + x for x in pages_du_site(nom, tmp)))
                print('  copié dans docs/magazine/')
                publie = True
    # La liste que lit l'application se refait d'après ce qui est publié : tenue
    # à la main, elle vieillirait au premier numéro suivant.
    if publie:
        code, t = lance('python3', M / 'asset_appli.py')
        print('\n== liste de l\'application : ' + ('À CORRIGER' if code else 'à jour'))
        print('\n'.join('  ' + l for l in t.splitlines()))
        rate |= bool(code)
    sys.exit(rate)
