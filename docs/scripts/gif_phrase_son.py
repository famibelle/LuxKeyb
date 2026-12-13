# -*- coding: utf-8 -*-
"""Le GIF de la 44.1.0 sur la page Nouveautés : le 🔊 d'une phrase d'exemple.

Le test `ficheComplete` de CaptureNouveautesTest capture le dos de la carte
(15a), puis la fiche entière qui défile jusqu'aux exemples, une image tous
les 24 px (`gif_phrase/NNN.png`), et note dans `gif_phrase/centres.txt` le
centre du bouton « Voir toute la fiche » et celui de chaque 🔊.

Le film : le doigt touche « Voir toute la fiche », la fiche défile jusqu'aux
exemples, puis le doigt touche le 🔊 de la deuxième phrase (celle dont
l'enregistrement est sur la page, voix féminine, CC0). Le bouton pâlit le
temps que le son arrive, comme dans l'appli (`FicheComplete.jouer` : alpha
0,5 jusqu'à la préparation du lecteur). Pas de filigrane sur un GIF animé
(propriétaire, 2026-12-13).

    ./gradlew :app:testDebugUnitTest --tests '*CaptureNouveautesTest.ficheComplete' \\
        -Pplanche=<dossier> -PplancheCarnet
    python3 docs/scripts/gif_phrase_son.py <dossier>

Écrit docs/Screenshots/lux_phrase_son_44_1.gif.
"""
import math
import os
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gif_nouveautes_43 as G  # noqa: E402

# Le fond du bloc d'une phrase d'exemple (FicheComplete, 0xFFF3EEE2).
FOND_EXEMPLE = (0xF3, 0xEE, 0xE2, 255)
RAYON_BOUTON = 40
IMAGES_DEFILEMENT = 26


def palir(im, x, y):
    """Le bouton à alpha 0,5 sur le fond de son bloc."""
    masque = Image.new('L', im.size, 0)
    ImageDraw.Draw(masque).ellipse(
        [x - RAYON_BOUTON, y - RAYON_BOUTON, x + RAYON_BOUTON, y + RAYON_BOUTON], fill=255)
    pale = Image.blend(im, Image.new('RGBA', im.size, FOND_EXEMPLE), 0.5)
    return Image.composite(pale, im, masque)


def film(dossier):
    d = os.path.join(dossier, 'gif_phrase')
    centres = {}
    for ligne in open(os.path.join(d, 'centres.txt')):
        if ligne.strip():
            nom, x, y = ligne.split()
            centres[nom] = (int(x), int(y))
    defilement = sorted(f for f in os.listdir(d) if f.endswith('.png'))
    images = []

    dos = G.charger(os.path.join(dossier, '15a_dos_bouton.png'))
    images.append((dos, 1300))
    x, y = centres['voir_tout']
    images.append((G.doigt(dos, x, y, t=0.0), 110))
    images.append((G.doigt(dos, x, y, t=1.0), 260))

    # La fiche s'ouvre, s'arrête un instant, puis défile en douceur.
    haut = G.charger(os.path.join(d, defilement[0]))
    images.append((haut, 1100))
    dernier = len(defilement) - 1
    for k in range(1, IMAGES_DEFILEMENT + 1):
        u = k / IMAGES_DEFILEMENT
        lisse = (1 - math.cos(math.pi * u)) / 2
        i = round(lisse * dernier)
        images.append((G.charger(os.path.join(d, defilement[i])), 60))

    fin = G.charger(os.path.join(d, defilement[-1]))
    images.append((fin, 900))
    x, y = centres['son_1']
    images.append((G.doigt(fin, x, y, t=0.0), 110))
    images.append((G.doigt(palir(fin, x, y), x, y, t=1.0), 250))
    images.append((palir(fin, x, y), 450))
    # Le son joue (4,2 s pour cette phrase) : le bouton a repris sa couleur.
    images.append((fin, 4200))
    G.ecrire(images, 'lux_phrase_son_44_1.gif')


if __name__ == '__main__':
    film(sys.argv[1])
