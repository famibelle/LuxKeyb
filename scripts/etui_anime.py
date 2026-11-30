#!/usr/bin/env python3
"""Les images de l'étui animé du site (docs/assets/etui-anime/).

L'animation (docs/assets/etui-anime.js et .css) monte un étui en trois
dimensions avec des faces plates : la face, le côté droit, le couvercle. Ces
faces sortent du même dessin que le fichier d'impression (scripts/emballage.py),
rendu ici à l'écran, si bien que l'étui du site reste celui de l'imprimeur.

Les cartes qui sortent de l'étui, et celles de l'éventail de sa face, sont
tirées des rectos publiés de la boîte (cartes-imprimables/<boîte>/rectos_52.pdf,
les mêmes que l'impression) : fond perdu retiré, coins arrondis de 3 mm.

Il fait aussi deux images fixes de la fin de l'animation (la boîte ouverte, ses
52 cartes en demi-cercle et les trois cartes posées dessus), sur le bleu nuit
du site, peintes par Chromium à partir de l'animation elle-même :

    docs/assets/accueil/eventail-boite.webp   1400 × 898   (section « jeu de cartes » de l'accueil)
    docs/assets/og/precommande.jpg            1200 × 630   (image de partage de la précommande)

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
# Le paquet qui sort de l'étui et s'ouvre en éventail : les 52 cartes de jeu,
# mélangées une fois pour toutes (graine fixe), du dessus (k = 0, à droite de
# l'éventail) vers le dessous. Certaines places sont fixées : les trois du
# dessus, que l'animation pose à plat sur l'éventail ouvert (la dernière posée
# reste au-dessus et finit l'animation en plein cadre : Kanéngchen, la plus forte
# de la boîte, un mot bien luxembourgeois), et la quatrième, qu'on voit en entier
# au bout de l'éventail. Ces places sont aussi écrites dans
# docs/assets/etui-anime.js (POSEES et BOUT) : changer l'un, c'est changer l'autre.
PLACES = {'B1': {0: 'Hond', 1: 'spillen', 2: 'Kanéngchen', 3: 'Kaz'}}
GRAINE = 54
PETITE = 180                    # px : une carte dans la planche de l'éventail
GRANDE = 360                    # px : les cartes vues en entier (130 px à l'écran au plus, 2x compris)
# La carte qui finit l'animation en remplissant le cadre (MONTE dans etui-anime.js) : plus fine.
MONTE = {'B1': 2}
TRES_GRANDE = 960               # px : jusqu'à 440 px de large à l'écran, 2x compris
COLONNES = 13


def arrondir(im, largeur_px):
    """Fond perdu de 3 mm retiré, mise à la largeur, coins arrondis de 3 mm."""
    marge = round(3 / 69 * im.width)
    im = im.crop((marge, marge, im.width - marge, im.height - marge)).convert('RGB')
    im = im.resize((largeur_px, round(largeur_px * 88 / 63)), Image.LANCZOS)
    masque = Image.new('L', im.size, 0)
    ImageDraw.Draw(masque).rounded_rectangle((0, 0, im.width - 1, im.height - 1), round(3 / 63 * im.width), fill=255)
    im.putalpha(masque)
    return im


def rectos(dossier):
    """Les rectos publiés de la boîte (les mêmes que l'impression), par mot."""
    import csv
    base = os.path.join(RACINE, 'cartes-imprimables', dossier)
    with open(os.path.join(base, 'liste.csv'), newline='') as f:
        mots = [r['mot'] for r in csv.DictReader(f)]      # dans l'ordre des pages du PDF
    with tempfile.TemporaryDirectory() as tmp:
        subprocess.run(['pdftoppm', '-png', '-r', '360', os.path.join(base, 'rectos_52.pdf'), os.path.join(tmp, 'p')],
                       check=True)
        pages = sorted(os.listdir(tmp))
        return {mot: Image.open(os.path.join(tmp, page)).copy() for mot, page in zip(mots, pages)}


def paquet(code, cartes):
    """L'ordre du paquet : mélangé, puis les places fixées."""
    import random
    places = PLACES[code]
    reste = [m for m in cartes if m not in places.values()]
    random.Random(GRAINE).shuffle(reste)
    ordre = []
    for k in range(len(cartes)):
        ordre.append(places[k] if k in places else reste.pop())
    return ordre


def carte_site(dossier, mot, largeur_px=600):
    b = io.BytesIO()
    arrondir(_rectos(dossier)[mot], largeur_px).save(b, 'PNG', optimize=True)
    return base64.b64encode(b.getvalue()).decode()


_cache = {}


def _rectos(dossier):
    if dossier not in _cache:
        _cache[dossier] = rectos(dossier)
    return _cache[dossier]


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
    cartes = _rectos(p['dossier'])
    ordre = paquet(code, list(cartes))
    rep = os.path.join(dossier, 'cartes')
    os.makedirs(rep, exist_ok=True)
    for vieux in os.listdir(rep):
        os.remove(os.path.join(rep, vieux))
    # La planche de l'éventail : les 52 cartes, dans l'ordre du paquet.
    h = round(PETITE * 88 / 63)
    lignes = -(-len(ordre) // COLONNES)
    planche = Image.new('RGBA', (COLONNES * PETITE, lignes * h), (0, 0, 0, 0))
    for k, mot in enumerate(ordre):
        planche.alpha_composite(arrondir(cartes[mot], PETITE), ((k % COLONNES) * PETITE, (k // COLONNES) * h))
    out = os.path.join(rep, 'planche.webp')
    planche.save(out, 'WEBP', quality=80, method=6)
    sorties.append(out)
    for k in PLACES[code]:
        out = os.path.join(rep, f'{k}.webp')
        taille = TRES_GRANDE if MONTE.get(code) == k else GRANDE
        arrondir(cartes[ordre[k]], taille).save(out, 'WEBP', quality=84, method=6)
        sorties.append(out)
    # Ce qui reste dans l'étui : les deux cartes de règle, vues de dos.
    out = os.path.join(rep, 'dos.webp')
    arrondir(Image.open(os.path.join(RACINE, 'cartes-imprimables/verso/verso_300dpi.png')), GRANDE).save(
        out, 'WEBP', quality=84, method=6)
    sorties.append(out)
    print('ordre du paquet :', ' '.join(ordre))
    return sorties


def image_finale(code, largeur_px=620):
    """La fin de l'animation, fond transparent, à deux fois la taille (écran dense)."""
    docs = os.path.join(RACINE, 'docs')
    with tempfile.TemporaryDirectory() as tmp:
        page = os.path.join(tmp, 'fin.html')
        with open(page, 'w') as f:
            f.write(f'''<!doctype html><html><head><meta charset="utf-8"><base href="file://{docs}/">
<link rel="stylesheet" href="assets/etui-anime.css">
<style>html,body{{margin:0;background:transparent}}.etui-anime{{width:{largeur_px}px;max-width:none}}</style></head>
<body><div class="etui-anime" data-fixe data-images="assets/etui-anime/{code.lower()}/"></div>
<script src="assets/etui-anime.js"></script></body></html>''')
        png = os.path.join(tmp, 'fin.png')
        hauteur = round(largeur_px / 0.87) + 2
        subprocess.run(['google-chrome', '--headless=new', '--no-sandbox', '--hide-scrollbars',
                        '--force-device-scale-factor=2', '--default-background-color=00000000',
                        f'--window-size={largeur_px},{hauteur}', '--virtual-time-budget=8000',
                        f'--screenshot={png}', f'file://{page}'], check=True, capture_output=True, timeout=120)
        im = Image.open(png).convert('RGBA')
    return im.crop(im.getbbox())


def sur_nuit(im, l, h, marge=0.06):
    """L'image posée au centre d'un fond bleu nuit (celui de l'en-tête du site), en dégradé doux."""
    fond = Image.new('RGBA', (l, h))
    haut, bas = (0, 64, 132), (0, 42, 96)
    for y in range(h):
        t = y / (h - 1)
        couleur = tuple(round(a + (b - a) * t) for a, b in zip(haut, bas)) + (255,)
        fond.paste(couleur, (0, y, l, y + 1))
    k = min(l * (1 - 2 * marge) / im.width, h * (1 - 2 * marge) / im.height)
    im = im.resize((round(im.width * k), round(im.height * k)), Image.LANCZOS)
    fond.alpha_composite(im, ((l - im.width) // 2, (h - im.height) // 2))
    return fond.convert('RGB')


def images_fixes(code):
    im = image_finale(code)
    sorties = []
    for chemin, (l, h), fmt in ((os.path.join(RACINE, 'docs/assets/accueil/eventail-boite.webp'), (1400, 898), 'WEBP'),
                                (os.path.join(RACINE, 'docs/assets/og/precommande.jpg'), (1200, 630), 'JPEG')):
        sur_nuit(im, l, h).save(chemin, fmt, quality=85)
        sorties.append(chemin)
    return sorties


if __name__ == '__main__':
    for code in sys.argv[1:] or ['B1']:
        for f in rendre(code):
            print(f, Image.open(f).size, os.path.getsize(f) // 1024, 'Ko')
    for f in images_fixes('B1'):
        print(f, Image.open(f).size, os.path.getsize(f) // 1024, 'Ko')
