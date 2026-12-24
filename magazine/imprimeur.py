#!/usr/bin/env python3
"""L'édition imprimée d'un numéro : le prix sur la couverture, et 3 mm de fond perdu autour de chaque page.

    python3 magazine/imprimeur.py a1-n01 3 /dossier/de/sortie

Écrit wuertschatz-<numéro>-imprimeur.pdf (216 × 303 mm, format fini A4). La version gratuite du site n'est pas touchée :
ce fichier porte un prix et ne va jamais dans docs/. Le fond perdu est le reflet du bord de la page, en image ; la page
elle-même reste vectorielle. Les couleurs sont en RVB : demander à l'imprimeur s'il convertit, ou un fichier CMJN.
Il faut pypdf, numpy et opencv-python-headless (pip)."""
import re, subprocess, sys, tempfile
from pathlib import Path
import cv2, numpy as np
from pypdf import PdfReader, PdfWriter, Transformation
from pypdf.generic import RectangleObject
if len(sys.argv) != 4: sys.exit(__doc__)
M = Path(__file__).resolve().parent; nom, prix, sortie = sys.argv[1], sys.argv[2] + '\u00a0€', Path(sys.argv[3]).resolve(); d = M / nom
COULEUR = {'a1': '#FFC72E', 'a2': '#B31224', 'b1': '#FFC72E'}.get(nom[:2], '#C41627')      # lisible sur le papier de la couverture
PERDU, DPI = 3, 300
s = (d / 'index.html').read_text()
def change(s, a, b): assert s.count(a) == 1, (a, s.count(a)); return s.replace(a, b)
s = change(s, ' · Gratuit</span>', '</span>'); s = s.replace('.leg{columns:2;column-gap:8mm;font-size:8.6pt', '.leg{columns:2;column-gap:8mm;font-size:8.4pt'); s = change(s, 'Magazine gratuit. Cartes', f'{prix}, gratuit en PDF. Cartes')
niveau = re.search(r'<b class="univ".*?</b>', s).group(0)
s = change(s, niveau, niveau + f'<b class="uprix" style="position:absolute;right:12mm;top:75.5mm;font-family:Lora;font-size:27pt;line-height:1;color:{COULEUR}">{prix}</b>')
with tempfile.TemporaryDirectory(dir=M) as t:
    t = Path(t); (t / 'sortie').mkdir(); (t / 'index.html').write_text(s)
    for x in ('cartes', 'appli'):
        if (d / x).exists(): (t / x).symlink_to(d / x)
    r = subprocess.run(['node', M / 'pdf.js', t, 'p.pdf'], capture_output=True, text=True); assert r.stdout.strip() == 'aucun débordement', r.stdout + r.stderr
    subprocess.run(['pdftoppm', '-r', str(DPI), '-png', t / 'sortie/p.pdf', t / 'p'], check=True)
    from PIL import Image
    pt = 72 / 25.4; L, H, e = 210 * pt, 297 * pt, PERDU * pt; w = PdfWriter(); src = PdfReader(t / 'sortie/p.pdf'); px = round(PERDU / 25.4 * DPI)
    for page, f in zip(src.pages, sorted(t.glob('p-*.png'))):
        im = cv2.imread(str(f))[3:-3, 3:-3]; im = cv2.copyMakeBorder(im, *[px + 3] * 4, cv2.BORDER_REFLECT_101)      # sans le bord, que le lissage éclaircit
        g = t / 'fond.pdf'; Image.fromarray(im[:, :, ::-1]).save(g, resolution=DPI, quality=92)
        q = PdfReader(g).pages[0]; q.scale_to(L + 2 * e, H + 2 * e)
        q.merge_transformed_page(page, Transformation().scale(L / float(page.mediabox.width), H / float(page.mediabox.height)).translate(e, e))
        q.mediabox = q.cropbox = q.bleedbox = RectangleObject((0, 0, L + 2 * e, H + 2 * e)); q.trimbox = q.artbox = RectangleObject((e, e, L + e, H + e)); w.add_page(q)
    assert len(w.pages) == 16; w.compress_identical_objects(); sortie.mkdir(parents=True, exist_ok=True); o = sortie / f'wuertschatz-{nom}-imprimeur.pdf'; w.write(o)
print(o, round(o.stat().st_size / 1e6, 1), 'Mo')
