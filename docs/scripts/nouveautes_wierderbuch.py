# -*- coding: utf-8 -*-
"""Les deux images de la 44.3.0 sur la page Nouveautés : la fiche du Wierderbuch.

Le test `CaptureWierderbuchTest` rend la fiche entière d'un mot (on déroule
ce qui défile) dans `<dossier>/wierderbuch/<mot>_telephone.png`. La version
d'avant se capture de même sur une copie de main antérieure à la 44.3.0
(`git worktree add`, puis le même test), dans `<avant>/wierderbuch/`.

- `lux_wierderbuch_44_3.png` : la fiche d'avant, entière, et le haut de la
  nouvelle, côte à côte, à la même hauteur. Pas de filigrane : il n'y a pas
  de carte sur ces écrans.
- `lux_wierderbuch_44_3.gif` : la nouvelle fiche qui défile de haut en bas,
  dans un écran de téléphone (pas de filigrane sur un GIF animé,
  propriétaire, 2026-12-13).

    python3 docs/scripts/nouveautes_wierderbuch.py <dossier> <avant> [mot]
"""
import math
import os
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gif_nouveautes_43 as G  # noqa: E402

FOND = (245, 245, 245)
BORD = (221, 227, 232)
ECRAN = 1400          # la hauteur visible d'un téléphone de 360 × 800 dp, moins les barres
IMAGES_DEFILEMENT = 34


def encadrer(im):
    """L'écran sur fond gris, coins arrondis et filet : le blanc de la fiche
    ne se confond pas avec celui de la page."""
    marge = 3
    toile = Image.new('RGB', (im.width + 2 * marge, im.height + 2 * marge), FOND)
    masque = Image.new('L', im.size, 0)
    ImageDraw.Draw(masque).rounded_rectangle([0, 0, im.width - 1, im.height - 1], 26, fill=255)
    toile.paste(im, (marge, marge), masque)
    ImageDraw.Draw(toile).rounded_rectangle(
        [marge - 1, marge - 1, im.width + marge, im.height + marge], 27, outline=BORD, width=3)
    return toile


def comparaison(avant, apres, sortie):
    h = avant.height
    gauche = encadrer(avant)
    droite = encadrer(apres.crop((0, 0, apres.width, h)))
    ecart = 28
    toile = Image.new('RGB', (gauche.width + ecart + droite.width, gauche.height), FOND)
    toile.paste(gauche, (0, 0))
    toile.paste(droite, (gauche.width + ecart, 0))
    largeur = 1000
    toile = toile.resize((largeur, round(toile.height * largeur / toile.width)), Image.LANCZOS)
    toile.save(sortie, optimize=True)
    print(os.path.basename(sortie), toile.size, f'{os.path.getsize(sortie) // 1024} ko')


def defilement(fiche):
    bas = fiche.height - ECRAN
    images = [(fiche.crop((0, 0, fiche.width, ECRAN)), 1600)]
    for k in range(1, IMAGES_DEFILEMENT + 1):
        u = k / IMAGES_DEFILEMENT
        y = round(bas * (1 - math.cos(math.pi * u)) / 2)
        images.append((fiche.crop((0, y, fiche.width, y + ECRAN)), 70))
    images.append((fiche.crop((0, bas, fiche.width, fiche.height)), 2600))
    G.ecrire(images, 'lux_wierderbuch_44_3.gif')


if __name__ == '__main__':
    dossier, avant = sys.argv[1], sys.argv[2]
    mot = sys.argv[3] if len(sys.argv) > 3 else 'genschteg'
    nouvelle = Image.open(os.path.join(dossier, 'wierderbuch', f'{mot}_telephone.png')).convert('RGB')
    ancienne = Image.open(os.path.join(avant, 'wierderbuch', f'{mot}_telephone.png')).convert('RGB')
    comparaison(ancienne, nouvelle, os.path.join(G.SORTIE, 'lux_wierderbuch_44_3.png'))
    defilement(nouvelle)
