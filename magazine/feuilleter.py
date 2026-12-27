#!/usr/bin/env python3
"""Les pages en images et la liste des numéros que lit docs/feuilleter.html.

    python3 magazine/feuilleter.py a1-n03 [n02 …]     # refait les images de ces numéros, depuis leur PDF publié
    python3 magazine/feuilleter.py                    # seulement celles des numéros qui n'en ont pas encore

Tout part de docs/magazine/wuertschatz-<numéro>.pdf : ce qu'on feuillette est ce qu'on imprime.
fabriquer.py --site l'appelle après avoir copié le PDF. Il faut opencv-python-headless et pdftoppm."""
import json, re, subprocess, sys, tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import cv2
M = Path(__file__).resolve().parent; D = M.parent / 'docs'; SITE = D / 'magazine'
ANCRES = {'': 'enfants', 'a1-': 'a1', 'a2-': 'a2', 'b1-': 'b1'}                    # sections de magazine.html
HORS_SERIE = {'': 'nouvel-an-enfants', 'a1-': 'nouvel-an', 'a2-': 'nouvel-an-a2', 'b1-': 'nouvel-an-b1'}

def pages(num):
    """La page A4 à 250 ppp : nette sur une tablette de 10 pouces, et il reste de quoi agrandir."""
    vers = SITE / 'pages' / num; vers.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as t:
        subprocess.run(['pdftoppm', '-r', '250', '-png', SITE / f'wuertschatz-{num}.pdf', f'{t}/p'], check=True)
        faites = sorted(Path(t).glob('*.png'))
        for i, f in enumerate(faites, 1): cv2.imwrite(str(vers / f'{i:02}.webp'), cv2.imread(str(f)), [cv2.IMWRITE_WEBP_QUALITY, 82])
    for f in vers.glob('*.webp'):
        if int(f.stem) > len(faites): f.unlink()
    return f'{num} : {len(faites)} pages à feuilleter, {sum(f.stat().st_size for f in vers.glob("*.webp")) / 1048576:.1f} Mo'

def liste():
    """Réécrit NUMEROS dans feuilleter.html, d'après les images présentes et numero.json."""
    lignes = []
    for d in sorted((SITE / 'pages').iterdir()):
        serie, sorte = re.fullmatch(r'((?:[a-z]\d-)?)(n|hs)\d+', d.name).groups()
        j = json.loads((M / d.name / 'numero.json').read_text()); t = j.get('site', {}).get('titre') or j['titre'].split(' : ', 1)[1]
        ancre = (ANCRES if sorte == 'n' else HORS_SERIE)[serie]
        # les n° 1 ont un titre français, tous les autres un titre luxembourgeois, sauf mention contraire dans numero.json
        langue = j.get('site', {}).get('langue') or ('fr' if d.name.endswith('n01') else 'lb')
        lignes.append(f'    {json.dumps(d.name)}: ' + json.dumps([t[0].upper() + t[1:], langue, len(list(d.glob('*.webp'))), ancre], ensure_ascii=False))
    f = D / 'feuilleter.html'; p, k = re.subn(r'/\*numeros\*/.*?/\*fin\*/', lambda _: '/*numeros*/\n' + ',\n'.join(lignes) + '\n    /*fin*/', f.read_text(), flags=re.S)
    assert k == 1; f.write_text(p)

if __name__ == '__main__':
    noms = sys.argv[1:] or [n for n in sorted(f.stem[12:] for f in SITE.glob('wuertschatz-*.pdf')) if not (SITE / 'pages' / n).exists()]
    with ThreadPoolExecutor(4) as ex:
        for x in ex.map(pages, noms): print(x)
    liste()
