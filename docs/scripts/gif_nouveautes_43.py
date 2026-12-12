# -*- coding: utf-8 -*-
"""Les GIF animés de la 43.0.0 sur la page Nouveautés.

Robolectric ne fait pas tourner les animations : les tests `gif*` de
CaptureNouveautesTest figent chaque instant (la pochette qui respire, la
déchirure, la colonne de lumière, chaque carte retournée, la carte penchée
sous le doigt) et les capturent en 720 × 1600. Ce script les assemble :
filigrane « LuxKeyb » sur chaque carte visible, disque bleu là où le doigt
se pose (comme `gif_revision.py`), palette ffmpeg.

    ./gradlew :app:testDebugUnitTest --tests '*CaptureNouveautesTest.gif*' \\
        -Pplanche=<dossier> -PplancheCarnet
    python3 docs/scripts/gif_nouveautes_43.py <dossier>

Écrit docs/Screenshots/lux_pochette_papier_43.gif, lux_pochette_jeu_43.gif
et lux_inclinaison_43.gif.
"""
import os
import shutil
import subprocess
import sys
import tempfile

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import filigrane_cartes as F  # noqa: E402

RACINE = os.path.normpath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..'))
SORTIE = os.path.join(RACINE, 'Screenshots')
LARGEUR = 420

# Les cartes, dans le repère des captures (720 × 1600).
CARTE_POCHETTE = (44, 360, 678, 1296)
CARTE_PAPIER = (44, 328, 678, 1260)
CARTE_OUVERTE = (50, 256, 676, 1172)
VIGNETTES = [(x0, y0, x1, y1) for (y0, y1) in ((522, 712), (734, 924), (946, 1138))
             for (x0, x1) in ((52, 242), (266, 456), (476, 672))]


def charger(chemin, cartes=()):
    im = Image.open(chemin).convert('RGBA')
    for b in cartes:
        F.filigrane(im, b)
    return im


def doigt(im, x, y, r=34, t=1.0):
    """Le disque bleu de gif_revision.py, dans le repère des captures."""
    couche = Image.new('RGBA', im.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(couche)
    rr = r * (0.75 + 0.35 * t)
    d.ellipse([x - rr, y - rr, x + rr, y + rr], fill=(79, 195, 247, 110), outline=(1, 87, 155, 210), width=4)
    return Image.alpha_composite(im, couche)


def ecrire(images, nom):
    """[(image, durée en ms)] → GIF, une palette pour tout le film."""
    tmp = tempfile.mkdtemp()
    try:
        lignes = []
        for i, (im, ms) in enumerate(images):
            h = round(im.height * LARGEUR / im.width)
            f = os.path.join(tmp, 'f%03d.png' % i)
            im.convert('RGB').resize((LARGEUR, h), Image.LANCZOS).save(f)
            lignes += [f"file '{f}'", f'duration {ms / 1000:.3f}']
        lignes.append(f"file '{os.path.join(tmp, 'f%03d.png' % (len(images) - 1))}'")
        liste = os.path.join(tmp, 'liste.txt')
        with open(liste, 'w') as fh:
            fh.write('\n'.join(lignes) + '\n')
        sortie = os.path.join(SORTIE, nom)
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'concat', '-safe', '0', '-i', liste,
                        '-filter_complex',
                        '[0:v]split[a][b];[a]palettegen=stats_mode=full[p];'
                        '[b][p]paletteuse=dither=none:diff_mode=rectangle',
                        '-loop', '0', sortie], check=True)
        print(nom, f'{len(images)} images', f'{os.path.getsize(sortie) // 1024} ko')
    finally:
        shutil.rmtree(tmp)


def papier(dossier):
    d = os.path.join(dossier, 'gif_papier')
    n = len([f for f in os.listdir(d) if f.endswith('.png')])
    images = []
    for k in range(16):                         # au repos, deux fois
        images.append((charger(os.path.join(d, '%03d.png' % k)), 110))
    images = images + images
    images[-1] = (images[-1][0], 500)
    for k in range(16, 26):                     # le doigt suit les pointillés
        a = (k - 15) / 10
        images.append((doigt(charger(os.path.join(d, '%03d.png' % k)), 170 + 420 * a, 540), 70))
    for k in range(26, n - 1):                  # éclats, lumière, la carte sort
        images.append((charger(os.path.join(d, '%03d.png' % k)), 70))
    images.append((charger(os.path.join(d, '%03d.png' % (n - 1)), [CARTE_PAPIER]), 2800))
    ecrire(images, 'lux_pochette_papier_43.gif')


def jeu(dossier):
    d = os.path.join(dossier, 'gif_jeu')
    images = []
    for k in range(10):
        cartes = [CARTE_POCHETTE] if k < 9 else VIGNETTES
        im = charger(os.path.join(d, '%03d.png' % k), cartes)
        images.append((im, 1100 if k < 9 else 3500))
        if k < 9:                               # le toucher qui retourne la suivante
            images.append((doigt(im, 360, 830), 250))
    ecrire(images, 'lux_pochette_jeu_43.gif')


def inclinaison(dossier):
    d = os.path.join(dossier, 'gif_inclinaison')
    with open(os.path.join(d, 'doigt.txt')) as fh:
        traces = [tuple(map(float, l.split())) for l in fh if l.strip()]
    images = []
    for k, (x, y, _, _) in enumerate(traces):
        im = charger(os.path.join(d, '%03d.png' % k), [CARTE_OUVERTE])
        images.append((doigt(im, x, y), 70))
    ecrire(images + images, 'lux_inclinaison_43.gif')


if __name__ == '__main__':
    dossier = sys.argv[1]
    papier(dossier)
    jeu(dossier)
    inclinaison(dossier)
