"""Compose « 22-cartes-quatre-metaux.png », la capture Play 7 (Cartes).

Quatre cartes du carnet, une par rareté, pour montrer les quatre métaux de
l'étain à l'or : Haus (commun), Brout (peu commun), Mound (rare), Blumm (très
rare). Les captures viennent de l'émulateur `pixel9`, carte ouverte, et sont
rangées dans `cartes/` ; le script découpe la carte dans sa capture plein
écran, arrondit ses coins et pose les quatre sur fond blanc.

**Sans filigrane** (décision du propriétaire, 2026-12-06) : les captures du
Play Store n'en portent pas, et la capture 3 montre déjà une carte nue. Le
filigrane « LuxKeyb » reste la règle pour les images du site.

    python3 cartes_metaux.py
"""
import pathlib
from PIL import Image, ImageDraw, ImageFilter

H = pathlib.Path(__file__).parent
SRC = H / "cartes"
SORTIE = H / "captures-emulateur-pixel9" / "22-cartes-quatre-metaux.png"

# de l'étain à l'or, dans l'ordre de lecture
CARTES = ("haus", "brout", "mound", "blumm")
W, HT = 1075, 1474
LARGEUR, ECART_X, ECART_Y = 470, 55, 40
RAYON = 42  # le rayon des coins, mesuré sur la carte en pleine taille
# La carte ouverte, dans une capture 1080 x 2424 : sa place ne bouge pas, et
# sa hauteur varie de quelques pixels seulement selon la longueur de
# l'exemple. On la découpe donc sur une boîte fixe plutôt que sur la clarté :
# le bandeau du bas (« n° 046 · Commun · 350e ») est sombre sur une carte
# d'étain et doré sur une carte d'or, et un seuil de clarté coupait le
# premier.
BOITE = (62, 430, 62 + 952, 430 + 1406)
# le papier du panneau de `build_graphics.py` : la capture 7 est posée sans
# cadre de téléphone (`SANS_CADRE`), un fond blanc y ferait un rectangle
PAPIER = (245, 245, 243, 255)


def arrondir(im, rayon):
    m = Image.new("L", im.size, 0)
    ImageDraw.Draw(m).rounded_rectangle([0, 0, im.width - 1, im.height - 1], rayon, fill=255)
    out = im.convert("RGBA")
    out.putalpha(m)
    return out


def main():
    cartes = [arrondir(Image.open(SRC / f"{n}.png").convert("RGB").crop(BOITE), RAYON)
              for n in CARTES]
    hauteur = round(LARGEUR * cartes[0].height / cartes[0].width)
    x0 = (W - 2 * LARGEUR - ECART_X) // 2
    y0 = (HT - 2 * hauteur - ECART_Y) // 2
    fond = Image.new("RGBA", (W, HT), PAPIER)
    for i, c in enumerate(cartes):
        c = c.resize((LARGEUR, hauteur), Image.LANCZOS)
        x = x0 + (i % 2) * (LARGEUR + ECART_X)
        y = y0 + (i // 2) * (hauteur + ECART_Y)
        ombre = Image.new("RGBA", c.size, (0, 0, 0, 0))
        ombre.putalpha(c.getchannel("A").point(lambda v: int(v * 0.30)))
        ombre = ombre.filter(ImageFilter.GaussianBlur(9))
        fond.alpha_composite(ombre, (x + 3, y + 7))
        fond.alpha_composite(c, (x, y))
    fond.convert("RGB").save(SORTIE, optimize=True)
    print(SORTIE, fond.size, "carte", LARGEUR, "x", hauteur)


if __name__ == "__main__":
    main()
