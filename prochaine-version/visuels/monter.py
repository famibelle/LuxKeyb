#!/usr/bin/env python3
"""Monte les animations WebP de la prochaine version dans docs/Screenshots/.

    python monter.py partage <dossier des images de partage.js>
    python monter.py feux <dossier de la planche>

La planche du feu d'artifice vient de PlancheCartesTest, sur la branche du feu :
    ./gradlew testDebugUnitTest --tests '*PlancheCartesTest.feux' \\
        -Pplanche=<dossier> -PplancheFeux -PplancheLieux=GELLE_FRA
"""
import sys
from pathlib import Path

from PIL import Image

SORTIE = Path(__file__).resolve().parents[2] / "docs" / "Screenshots"


def ecrire(nom, images, durees, qualite):
    chemin = SORTIE / nom
    images[0].save(chemin, save_all=True, append_images=images[1:], duration=durees,
                   loop=0, quality=qualite, method=4)
    print(chemin.name, images[0].size, len(images), "images,", chemin.stat().st_size // 1024, "Ko")


def partage(dossier):
    fichiers = sorted(Path(dossier).glob("p*.png"))
    ecrire("lux_partage_carte.webp", [Image.open(f).convert("RGB") for f in fichiers],
           [int(f.stem.split("_")[1]) for f in fichiers], 88)


def feux(dossier):
    """Le même lieu de jour et de nuit ; la secousse tombe à l'image 150."""
    vues = [Path(dossier) / "feux" / n for n in ("gelle_fra_commun", "gelle_fra_tres_rare")]
    images = []
    for k in range(84, 250):
        cadre = Image.new("RGB", (900, 286), "#E9E1D3")
        for i, v in enumerate(vues):
            im = Image.open(v / f"image_{k:03d}.png").convert("RGB").resize((444, 286), Image.LANCZOS)
            cadre.paste(im, (i * 456, 0))
        images.append(cadre)
    ecrire("lux_feu_artifice.webp", images, 67, 55)


{"partage": partage, "feux": feux}[sys.argv[1]](sys.argv[2])
