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

# Douze images et demie par seconde : 80 ms, qui tombe juste en centièmes de
# seconde (voir `ecrire_leger`). À huit images, le pas du flottement se
# voyait.
CADENCE = 12.5


def meilleure_boucle(images, mini=55):
    """Le morceau qui se referme le mieux : (premier, nombre d'images).

    Le flottement tient de cinq sinusoïdes de périodes différentes (5,6 s,
    7,3 s, 4,6 s, 6,7 s, 8,9 s) : elles ne reviennent jamais ensemble à leur
    point de départ, et aucune longueur ne referme le cycle exactement. Un
    GIF qui tourne en rond saute donc à chaque tour, et ce saut-là s'est vu
    sur la page (9 s, un bond de presque quatre images d'un coup).

    On en capture plus qu'il n'en faut et on cherche le morceau dont la
    dernière image enchaîne le mieux sur la première. Mesuré sur les 110
    images du 2026-12-14 : 69 images à partir de la deuxième, soit 5,5 s, où
    le raccord coûte 1,4 fois un pas ordinaire au lieu de 3,9.
    """
    import numpy
    gris = [numpy.asarray(im.convert('L'), dtype=numpy.float32) for im in images]
    choix = min(
        ((numpy.abs(gris[o + n] - gris[o]).mean(), o, n)
         for o in range(0, len(images) - mini)
         for n in range(mini, len(images) - o)),
        key=lambda t: t[0],
    )
    pas = numpy.median([numpy.abs(gris[i] - gris[i - 1]).mean()
                        for i in range(1, len(gris))])
    print('boucle : %d images à partir de la %d e, raccord %.2f pas'
          % (choix[2], choix[1] + 1, choix[0] / pas))
    return choix[1], choix[2]


def flottement_pochette(dossier, nom='lux_flottement_pochette_46.gif'):
    """Cinq secondes et demie, douze images et demie par seconde."""
    d = os.path.join(dossier, 'gif_flottement_pochette')
    n = len([f for f in os.listdir(d) if f.endswith('.png')])
    toutes = [G.charger(os.path.join(d, '%03d.png' % k)).crop(CADRAGE)
              for k in range(n)]
    o, longueur = meilleure_boucle(toutes)
    images = [(im, round(1000 / CADENCE)) for im in toutes[o:o + longueur]]
    G45.ecrire_leger(images, nom, cadence=CADENCE)


# Le sachet seul, la consigne comprise.
CADRAGE_SACHET = (30, 400, 690, 1240)


def sachet_respire(dossier, nom='lux_sachet_respire_4621.gif'):
    """Le sachet au repos, douze images et demie par seconde.

    Les GIF de pochette d'avant échantillonnaient le repos tous les 200 ms,
    soit cinq images par seconde : c'était, sans qu'on le sache, la cadence
    à laquelle le sachet avançait vraiment sur un téléphone (voir
    `Dechirure.dosPret`). Celui-ci montre le geste tel qu'il est maintenant.
    """
    d = os.path.join(dossier, 'gif_sachet_respire')
    n = len([f for f in os.listdir(d) if f.endswith('.png')])
    toutes = [G.charger(os.path.join(d, '%03d.png' % k)).crop(CADRAGE_SACHET)
              for k in range(n)]
    o, longueur = meilleure_boucle(toutes)
    images = [(im, round(1000 / CADENCE)) for im in toutes[o:o + longueur]]
    G45.ecrire_leger(images, nom, cadence=CADENCE)


if __name__ == '__main__':
    flottement_pochette(sys.argv[1])
    sachet_respire(sys.argv[1])
