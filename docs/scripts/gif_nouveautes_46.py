# -*- coding: utf-8 -*-
"""Le GIF animé de la 46.0.0 sur la page Nouveautés.

Une scène, rendue par le test `gifFlottementPochette` de
CaptureNouveautesTest (Robolectric ne joue pas les animations : chaque
instant y est figé, 720 × 1600) : la carte qu'on vient de gagner, dans sa
pochette, qui flotte au repos, avec la phrase d'aide aux gestes sous elle.

Même compression que le flottement de la 45.1.0 (`ecrire_leger` : 300 points
de large, 48 couleurs) : la carte bouge entière à chaque image, donc la
palette ne comprime presque rien et les neuf secondes pèseraient six méga-
octets à la largeur ordinaire. Pas de filigrane sur un GIF animé
(propriétaire, 2026-12-13).

    ./gradlew :app:testDebugUnitTest \\
        --tests '*CaptureNouveautesTest.gifFlottementPochette' \\
        -Pplanche=<dossier> -PplancheCarnet
    python3 docs/scripts/gif_nouveautes_46.py <dossier>

Écrit docs/Screenshots/lux_flottement_pochette_46.gif.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gif_nouveautes_43 as G
import gif_nouveautes_45 as G45

# La carte et la phrase d'aide, bandeau de la pochette compris : la carte
# dérive, donc le cadrage laisse de la marge sur les quatre côtés.
CADRAGE = (20, 150, 700, 1480)


def flottement_pochette(dossier, nom='lux_flottement_pochette_46.gif'):
    """Neuf secondes de vrai temps, huit images par seconde."""
    d = os.path.join(dossier, 'gif_flottement_pochette')
    n = len([f for f in os.listdir(d) if f.endswith('.png')])
    images = [(G.charger(os.path.join(d, '%03d.png' % k)).crop(CADRAGE), 125)
              for k in range(n)]
    G45.ecrire_leger(images, nom)


if __name__ == '__main__':
    flottement_pochette(sys.argv[1])
