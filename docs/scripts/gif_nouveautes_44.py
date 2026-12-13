# -*- coding: utf-8 -*-
"""Le GIF de la 44.0.0 sur la page Nouveautés : le glissé lent qui incline la carte.

Le test `gifGlisseLent` de CaptureNouveautesTest fait glisser un doigt sur la
carte ouverte (centre, bord droit, bord gauche, centre), une image toutes
les quatre images du geste, et note la position du doigt dans `doigt.txt`.
Ce script recadre sur la carte, pose le disque bleu du doigt (sans
filigrane : pas sur les GIF animés, propriétaire, 2026-12-13), et assemble
avec la palette de gif_nouveautes_43.py.

    ./gradlew :app:testDebugUnitTest --tests '*CaptureNouveautesTest.gifGlisseLent' \\
        -Pplanche=<dossier> -PplancheCarnet
    python3 docs/scripts/gif_nouveautes_44.py <dossier>

Écrit docs/Screenshots/lux_glisse_lent_44.gif.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gif_nouveautes_43 as G  # noqa: E402

# La carte et son halo, dans le repère des captures (720 × 1600).
CADRAGE = (0, 190, 720, 1190)


def glisse(dossier):
    d = os.path.join(dossier, 'gif_glisse')
    lignes = [l.split() for l in open(os.path.join(d, 'doigt.txt')) if l.strip()]
    images = []
    dernier = len(lignes) - 1
    for k, (i, x, y, pose, _) in enumerate(lignes):
        im = G.charger(os.path.join(d, '%03d.png' % int(i)))
        if pose == '1':
            im = G.doigt(im, int(x), int(y))
        im = im.crop(CADRAGE)
        if k == 0:
            ms = 900
        elif pose == '1':
            if k % 2:
                continue  # une image sur deux : le GIF passait 4 Mo
            ms = 130
        elif k == dernier:
            ms = 1400
        else:
            continue  # le repos après le lâcher : une seule image suffit
        images.append((im, ms))
    G.ecrire(images, 'lux_glisse_lent_44.gif')


if __name__ == '__main__':
    glisse(sys.argv[1])
