#!/usr/bin/env python3
"""Les pages en images que lit docs/feuilleter.html. La liste des numéros et les pages de partage viennent de partager.py, appelé à la fin.

    python3 magazine/feuilleter.py a1-n03 [n02 …]     # refait les images de ces numéros, depuis leur PDF publié
    python3 magazine/feuilleter.py                    # seulement celles des numéros qui n'en ont pas encore

Tout part de docs/magazine/wuertschatz-<numéro>.pdf : ce qu'on feuillette est ce qu'on imprime.
fabriquer.py --site l'appelle après avoir copié le PDF. Il faut opencv-python-headless et pdftoppm."""
import subprocess, sys, tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import cv2
import partager
M = Path(__file__).resolve().parent; D = M.parent / 'docs'; SITE = D / 'magazine'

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

if __name__ == '__main__':
    noms = sys.argv[1:] or [n for n in sorted(f.stem[12:] for f in SITE.glob('wuertschatz-*.pdf')) if not (SITE / 'pages' / n).exists()]
    with ThreadPoolExecutor(4) as ex:
        for x in ex.map(pages, noms): print(x)
    sys.exit(not partager.main())
