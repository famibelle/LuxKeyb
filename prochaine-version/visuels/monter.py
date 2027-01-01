#!/usr/bin/env python3
"""Monte les animations WebP de la prochaine version dans docs/Screenshots/.

    python monter.py partage <dossier des images de partage.js>
    python monter.py voyage <dossier de la planche>
    python monter.py glisser <dossier de la planche>

Le voyage vient de FilmVoyageTest.kt, à copier le temps du rendu dans les tests
de l'appli (paquet chemin), sur une base qui a claude/epic-mayer-buf33t. Le glisser d'Ouerwuert vient de
même de FilmGlisserTest.kt (paquet ouerwuert), sur main.
"""
import sys
from pathlib import Path

from PIL import Image, ImageDraw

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


def voyage(dossier):
    """À gauche, le niveau 2. À droite, le niveau 7, sa phrase, et le niveau 8."""
    d = Path(dossier) / "voyage"
    larg, haut, marge = 440, 978, 16

    def ecran(nom):
        return Image.open(d / f"{nom}.png").convert("RGB")

    def poser(im):
        cadre = Image.new("RGB", (2 * larg + 3 * marge, haut + 2 * marge), "#E9E1D3")
        for i, e in enumerate((gauche, im)):
            masque = Image.new("L", (larg * 2, haut * 2), 0)
            ImageDraw.Draw(masque).rounded_rectangle((0, 0, larg * 2 - 1, haut * 2 - 1), 48, fill=255)
            cadre.paste(e.resize((larg, haut), Image.LANCZOS), (marge + i * (larg + marge), marge),
                        masque.resize((larg, haut), Image.LANCZOS))
        return cadre

    def doigt(im, nom):
        """Un rond là où le doigt se pose."""
        x, y = map(int, (d / f"{nom}.txt").read_text().split())
        voile = Image.new("RGBA", im.size, (0, 0, 0, 0))
        ImageDraw.Draw(voile).ellipse((x - 42, y - 42, x + 42, y + 42),
                                      fill=(40, 40, 40, 90), outline=(255, 255, 255, 230), width=5)
        return Image.alpha_composite(im.convert("RGBA"), voile).convert("RGB")

    gauche = ecran("1_niveau2")
    suite = [("2_niveau7", 1800, 350)]
    touches = sorted(f.stem for f in d.glob("3_jeu_*.txt"))
    suite += [(n, 1100 if i == 0 else 380, 300) for i, n in enumerate(touches)]
    images, durees = [], []
    for nom, calme, appui in suite:
        im = ecran(nom)
        images += [poser(im), poser(doigt(im, nom))]
        durees += [calme, appui]
    for nom, duree in (("4_juste", 2600), ("5_reussi", 1800), ("6_niveau8", 2200)):
        images.append(poser(ecran(nom)))
        durees.append(duree)
    ecrire("lux_voyage_ouerwuert.webp", images, durees, 82)


def glisser(dossier):
    """Ouerwuert : le son se charge, les mots se glissent et s'échangent."""
    d = Path(dossier) / "glisser"
    larg, haut, marge = 440, 978, 16
    masque = Image.new("L", (larg * 2, haut * 2), 0)
    ImageDraw.Draw(masque).rounded_rectangle((0, 0, larg * 2 - 1, haut * 2 - 1), 48, fill=255)
    masque = masque.resize((larg, haut), Image.LANCZOS)
    images, durees = [], []
    for f in sorted(d.glob("*.png")):
        im = Image.open(f).convert("RGBA")
        touche = f.with_suffix(".txt")
        if touche.exists():
            x, y = map(int, touche.read_text().split())
            voile = Image.new("RGBA", im.size, (0, 0, 0, 0))
            ImageDraw.Draw(voile).ellipse((x - 42, y - 42, x + 42, y + 42),
                                          fill=(40, 40, 40, 90), outline=(255, 255, 255, 230), width=5)
            im = Image.alpha_composite(im, voile)
        cadre = Image.new("RGB", (larg + 2 * marge, haut + 2 * marge), "#E9E1D3")
        cadre.paste(im.convert("RGB").resize((larg, haut), Image.LANCZOS), (marge, marge), masque)
        images.append(cadre)
        durees.append(int(f.stem.split("_")[1]))
    ecrire("lux_ouerwuert_glisser.webp", images, durees, 82)


{"partage": partage, "voyage": voyage, "glisser": glisser}[sys.argv[1]](sys.argv[2])
