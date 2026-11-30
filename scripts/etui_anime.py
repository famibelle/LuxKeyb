#!/usr/bin/env python3
"""Les images de l'étui animé du site (docs/assets/etui-anime/).

L'animation (docs/assets/etui-anime.js et .css) monte un étui en trois
dimensions avec des faces plates : la face, le côté droit, le couvercle. Ces
faces sortent du même dessin que le fichier d'impression (scripts/emballage.py),
rendu ici à l'écran, si bien que l'étui du site reste celui de l'imprimeur.

Les cartes qui sortent de l'étui, et celles de l'éventail de sa face, sont
tirées des rectos publiés de la boîte (cartes-imprimables/<boîte>/rectos_52.pdf,
les mêmes que l'impression) : fond perdu retiré, coins arrondis de 3 mm.

À lancer depuis la racine du dépôt : python3 scripts/etui_anime.py [B1 …]
"""
import base64
import io
import os
import subprocess
import sys
import tempfile

from PIL import Image, ImageDraw

RACINE = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
sys.path.insert(0, os.path.join(RACINE, 'scripts'))
import emballage as E  # noqa: E402

SORTIE = os.path.join(RACINE, 'docs/assets/etui-anime')
PX_MM = 10                      # 645 × 895 px pour la face : net à 300 px de large en écran 2x
# Les cartes qui sortent de l'étui, du dessus du paquet vers le dessous.
SORTANTES = {'B1': ['Hond', 'Kaz', 'Brout', 'Léiw', 'Kéis', 'Elefant', 'Kuch', 'spillen']}
PAQUET = {'B1': 'Päerd'}       # la carte qui reste sur le dessus du paquet, dans l'étui
LARGEUR_CARTE = 360            # px : 63 mm affichés à 130 px au plus, écran 2x compris


def recto(dossier, mot, largeur_px):
    """Le recto d'une carte, lu dans le PDF publié de la boîte, sans fond perdu."""
    import csv
    base = os.path.join(RACINE, 'cartes-imprimables', dossier)
    with open(os.path.join(base, 'liste.csv'), newline='') as f:
        mots = [r['mot'] for r in csv.DictReader(f)]      # dans l'ordre des pages du PDF
    page = mots.index(mot) + 1
    with tempfile.TemporaryDirectory() as tmp:
        sortie = os.path.join(tmp, 'p')
        subprocess.run(['pdftoppm', '-png', '-r', '220', '-f', str(page), '-l', str(page), '-singlefile',
                        os.path.join(base, 'rectos_52.pdf'), sortie], check=True)
        im = Image.open(sortie + '.png').convert('RGB')
    marge = round(3 / 69 * im.width)
    im = im.crop((marge, marge, im.width - marge, im.height - marge))
    im = im.resize((largeur_px, round(largeur_px * 88 / 63)), Image.LANCZOS)
    masque = Image.new('L', im.size, 0)
    ImageDraw.Draw(masque).rounded_rectangle((0, 0, im.width - 1, im.height - 1), round(3 / 63 * im.width), fill=255)
    im.putalpha(masque)
    return im


def carte_site(dossier, mot, largeur_px=600):
    b = io.BytesIO()
    recto(dossier, mot, largeur_px).save(b, 'PNG', optimize=True)
    return base64.b64encode(b.getvalue()).decode()


def panneaux(code):
    p = E.PRODUITS[code]
    ids = {'cartes': [carte_site(p['dossier'], mot) for mot in p['eventail']]}
    d = E.defs(p)
    W, H, D = E.W, E.H, E.D
    # L'encoche du pouce, en haut de la face : on voit les cartes au travers.
    encoche = (f'<clipPath id="encoche"><path d="M0 0 H{W / 2 - E.POUCE} A{E.POUCE} {E.POUCE_PROF} 0 0 0 '
               f'{W / 2 + E.POUCE} 0 H{W} V{H} H0 Z"/></clipPath>')
    return {
        'face': (d + encoche, f'<g clip-path="url(#encoche)">{E.face(p, ids)}</g>', W, H),
        'cote': (d, E.cote_b(p, ids), D, H),
        'couvercle': (d, E.couvercle(p, ids), W, D),
    }


def rendre(code):
    """Chaque face passe par Chromium en capture d'écran, fond transparent."""
    dossier = os.path.join(SORTIE, code.lower())
    os.makedirs(dossier, exist_ok=True)
    sorties = []
    with tempfile.TemporaryDirectory() as tmp:
        for nom, (defs_, corps, l, h) in panneaux(code).items():
            lp, hp = round(l * PX_MM), round(h * PX_MM)
            svg = (f'<svg xmlns="http://www.w3.org/2000/svg" width="{lp}" height="{hp}" '
                   f'viewBox="0 0 {l} {h}"><defs>{defs_}</defs>{corps}</svg>')
            fichier = os.path.join(tmp, f'{nom}.html')
            with open(fichier, 'w') as f:
                f.write(E.page_html(svg, l, h, transparent=True).replace('.page {', '.page-inutile {'))
            png = os.path.join(tmp, f'{nom}.png')
            subprocess.run(['google-chrome', '--headless=new', '--disable-gpu', '--no-sandbox', '--hide-scrollbars',
                            '--default-background-color=00000000', f'--window-size={lp},{hp}',
                            '--virtual-time-budget=5000', f'--screenshot={png}', f'file://{fichier}'],
                           check=True, capture_output=True, timeout=120)
            im = Image.open(png).convert('RGBA').crop((0, 0, lp, hp))
            out = os.path.join(dossier, f'{nom}.webp')
            im.save(out, 'WEBP', quality=86, method=6)
            sorties.append(out)
    p = E.PRODUITS[code]
    os.makedirs(os.path.join(dossier, 'cartes'), exist_ok=True)
    for i, mot in enumerate(SORTANTES.get(code, [])):
        out = os.path.join(dossier, 'cartes', f'{i + 1}.webp')
        recto(p['dossier'], mot, LARGEUR_CARTE).save(out, 'WEBP', quality=84, method=6)
        sorties.append(out)
    if code in PAQUET:
        out = os.path.join(dossier, 'cartes', 'paquet.webp')
        recto(p['dossier'], PAQUET[code], LARGEUR_CARTE).save(out, 'WEBP', quality=84, method=6)
        sorties.append(out)
    return sorties


if __name__ == '__main__':
    for code in sys.argv[1:] or ['B1']:
        for f in rendre(code):
            print(f, Image.open(f).size, os.path.getsize(f) // 1024, 'Ko')
