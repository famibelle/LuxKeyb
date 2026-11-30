#!/usr/bin/env python3
"""Les images de l'étui animé du site (docs/assets/etui-anime/).

L'animation (docs/assets/etui-anime.js et .css) monte un étui en trois
dimensions avec des faces plates : la face, le côté droit, le couvercle. Ces
faces sortent du même dessin que le fichier d'impression (scripts/emballage.py),
rendu ici à l'écran, si bien que l'étui du site reste celui de l'imprimeur.

Différence : les cartes de l'éventail de la face sont lues dans
docs/assets/cartes/ (les rectos d'impression, dans impression/, sont privés).
Une carte absente de ce dossier est remplacée par [REMPLACANTES].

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

CARTES = os.path.join(RACINE, 'docs/assets/cartes')
SORTIE = os.path.join(RACINE, 'docs/assets/etui-anime')
PX_MM = 10                      # 645 × 895 px pour la face : net à 300 px de large en écran 2x
REMPLACANTES = {'Brout': 'Kuch'}


def carte_site(dossier, mot, largeur_px=600):
    mot = REMPLACANTES.get(mot, mot)
    for nom in (f'carte_{mot.lower()}_wuertduell.webp', f'carte_{mot.lower()}.webp'):
        f = os.path.join(CARTES, nom)
        if os.path.exists(f):
            im = Image.open(f).convert('RGBA')
            b = io.BytesIO()
            im.save(b, 'PNG', optimize=True)
            return base64.b64encode(b.getvalue()).decode()
    return None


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
    return sorties


if __name__ == '__main__':
    for code in sys.argv[1:] or ['B1']:
        for f in rendre(code):
            print(f, Image.open(f).size, os.path.getsize(f) // 1024, 'Ko')
