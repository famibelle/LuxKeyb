# -*- coding: utf-8 -*-
"""Les GIF animés de la 45.1.0 sur la page Nouveautés.

Deux scènes, rendues par les tests `gifMotDuJour` et `gifInclinaisonPochette`
de CaptureNouveautesTest (Robolectric ne joue pas les animations : chaque
instant y est figé, 720 × 1600) :

  * la pochette du mot du jour « Dageswuert » qui respire, se déchire et
    rend sa carte ;
  * la carte d'une pochette qui s'incline sous un doigt qui glisse lentement ;
  * la carte au repos, qui flotte sur cinq mouvements.

Ce script pose le disque bleu du doigt et assemble avec la palette de
gif_nouveautes_43.py. Pas de filigrane sur les GIF animés (propriétaire,
2026-12-13).

    ./gradlew :app:testDebugUnitTest --tests '*CaptureNouveautesTest.gifMotDuJour' \\
        -Pplanche=<dossier> -PplancheCarnet
    ./gradlew :app:testDebugUnitTest --tests '*CaptureNouveautesTest.gifInclinaisonPochette' \\
        -Pplanche=<dossier> -PplancheCarnet
    python3 docs/scripts/gif_nouveautes_45.py <dossier>

Les deux tests se lancent séparément : dans la même JVM, la pochette du
premier reste accrochée et le second n'incline plus rien.

Écrit docs/Screenshots/lux_pochette_motdujour_45.gif et
docs/Screenshots/lux_inclinaison_pochette_45.gif.
"""
import os
import shutil
import subprocess
import sys
import tempfile

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gif_nouveautes_43 as G  # noqa: E402

# La carte de la pochette, dans le repère des captures (720 × 1600).
CADRAGE = (0, 280, 720, 1380)


def mot_du_jour(dossier, nom='lux_pochette_motdujour_45.gif'):
    d = os.path.join(dossier, 'gif_motdujour')
    n = len([f for f in os.listdir(d) if f.endswith('.png')])
    images = []
    for k in range(16):                         # au repos, deux fois
        images.append((G.charger(os.path.join(d, '%03d.png' % k)), 110))
    images = images + images
    images[-1] = (images[-1][0], 500)
    for k in range(16, 26):                     # le doigt suit les pointillés
        a = (k - 15) / 10
        images.append((G.doigt(G.charger(os.path.join(d, '%03d.png' % k)), 170 + 410 * a, 537), 70))
    for k in range(26, n - 1):                  # éclats, lumière, la carte sort
        images.append((G.charger(os.path.join(d, '%03d.png' % k)), 70))
    images.append((G.charger(os.path.join(d, '%03d.png' % (n - 1))), 3000))
    G.ecrire(images, nom)


def inclinaison(dossier):
    d = os.path.join(dossier, 'gif_inclinaison')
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
                continue                        # une image sur deux : le poids
            ms = 130
        elif k == dernier:
            ms = 1400
        else:
            ms = 90
        images.append((im, ms))
    G.ecrire(images, 'lux_inclinaison_pochette_45.gif')


# La carte seule, pour le flottement : le cadrage serré du lecteur.
CADRAGE_CARTE = (30, 230, 700, 1230)


def ecrire_leger(images, nom, largeur=300, couleurs=48, cadence=None):
    """Comme `G.ecrire`, mais plus étroit et sur moins de couleurs.

    Le flottement bouge toute la carte à chaque image, donc aucune image ne
    ressemble à la précédente et la palette ne comprime presque rien : à la
    largeur ordinaire (420) et en 256 couleurs, les neuf secondes pèsent
    6,4 Mo. En 300 points et 48 couleurs, 2,3 Mo, comme le GIF du glissé
    lent de la 44.0.0, et la gouache tient encore.

    [cadence] en images par seconde force un rythme constant, et il faut la
    donner dès qu'un film montre un mouvement lent et continu. Sans elle,
    ffmpeg range les instants sur sa grille par défaut, de 40 ms : une durée
    de 125 ms y devient 120, 120, 120, **160**, et le mouvement bute une
    fois par seconde (vu sur le flottement de la pochette, 2026-12-14).
    Prendre une cadence qui tombe juste en centièmes de seconde, l'unité des
    durées d'un GIF : 10, 12,5, 20 ou 25 images par seconde.
    """
    tmp = tempfile.mkdtemp()
    try:
        lignes = []
        for i, (im, ms) in enumerate(images):
            h = round(im.height * largeur / im.width)
            f = os.path.join(tmp, 'f%03d.png' % i)
            toile = Image.new('RGB', (2 * G.LARGEUR, h + 2 * G.MARGE), G.FOND)
            toile.paste(im.convert('RGB').resize((largeur, h), Image.LANCZOS),
                        (G.LARGEUR - largeur // 2, G.MARGE))
            toile.save(f)
            lignes += ["file '%s'" % f, 'duration %.3f' % (ms / 1000)]
        lignes.append("file '%s'" % os.path.join(tmp, 'f%03d.png' % (len(images) - 1)))
        liste = os.path.join(tmp, 'liste.txt')
        with open(liste, 'w') as fh:
            fh.write('\n'.join(lignes) + '\n')
        sortie = os.path.join(G.SORTIE, nom)
        # Avec une cadence, on coupe net au nombre d'images donné : la
        # dernière ligne de la liste répète la dernière image (concat a
        # besoin d'une entrée de plus pour dater la précédente), et sans
        # cette coupe la boucle marquerait un temps d'arrêt d'une image.
        rythme = ['-r', ('%g' % cadence), '-frames:v', str(len(images))] if cadence else []
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'concat', '-safe', '0',
                        '-i', liste, '-filter_complex',
                        '[0:v]split[a][b];[a]palettegen=stats_mode=full:max_colors=%d[p];'
                        '[b][p]paletteuse=dither=none:diff_mode=rectangle' % couleurs]
                       + rythme + ['-loop', '0', sortie], check=True)
        print(nom, '%d images' % len(images), '%d ko' % (os.path.getsize(sortie) // 1024))
    finally:
        shutil.rmtree(tmp)


def flottement(dossier):
    """La carte au repos : douze images et demie par seconde.

    Huit images par seconde jusqu'au 2026-12-14, et le pas du flottement se
    voyait ; la boucle est choisie comme celle de la pochette, par
    `gif_nouveautes_46.meilleure_boucle`.
    """
    import gif_nouveautes_46 as G46
    d = os.path.join(dossier, 'gif_flottement')
    n = len([f for f in os.listdir(d) if f.endswith('.png')])
    toutes = [G.charger(os.path.join(d, '%03d.png' % k)).crop(CADRAGE_CARTE)
              for k in range(n)]
    o, longueur = G46.meilleure_boucle(toutes)
    images = [(im, 80) for im in toutes[o:o + longueur]]
    ecrire_leger(images, 'lux_flottement_carte_45.gif', cadence=12.5)


if __name__ == '__main__':
    dossier = sys.argv[1]
    mot_du_jour(dossier)
    inclinaison(dossier)
    flottement(dossier)
