#!/usr/bin/env python3
"""Le demi-tour de la carte ouverte (idée 32), avant et après, en GIF.

Le test Robolectric `CaptureNouveautesTest.gifDemiTour` (avec `-Pplanche`
et `-PplancheCarnet`) écrit dans `<planche>/gif_retour/` la face, la fiche et
le fond à plat, puis l'angle et la caméra de la carte toutes les 16 ms
pendant que le vrai animateur tourne (`angles.txt`). Robolectric ne dessine
pas la perspective : ce script la refait comme Android (caméra à
`cameraDistance / dpi` pouces, 72 points par pouce), et met à côté l'ancien
geste, recalculé : deux quarts de tour de 150 ms (accélération puis
décélération), caméra à 9 000 dp.

    python3 docs/scripts/gif_demi_tour.py <planche> [sortie.gif] [--ralenti 3]

Avec `--nouveautes`, le GIF de la page Nouveautés (44.1.0) : le nouveau geste
seul, filigrané, un doigt qui touche la carte, le demi-tour à vitesse réelle,
puis le même au ralenti (×4), dans `docs/Screenshots/lux_demi_tour_44_1.gif`.
"""
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

POLICE = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
PAS = 1000 / 60


def coeffs(dst, src):
    """Coefficients de PIL (sortie vers entrée) qui envoient [dst] sur [src]."""
    a = []
    b = []
    for (x, y), (u, v) in zip(dst, src):
        a.append([x, y, 1, 0, 0, 0, -u * x, -u * y]); b.append(u)
        a.append([0, 0, 0, x, y, 1, -v * x, -v * y]); b.append(v)
    return np.linalg.solve(np.array(a, float), np.array(b, float)).tolist()


class Scene:
    def __init__(self, dossier: Path):
        self.d = dossier
        lignes = (dossier / "angles.txt").read_text().splitlines()
        t = lignes[0].split()
        self.x, self.y, self.w, self.h = map(int, t[1:5])
        self.dpi = float(t[6])
        self.densite = float(t[8])
        self.mesures = []
        for l in lignes[1:]:
            ms, cote, angle, cam = l.split()
            self.mesures.append((float(ms), cote, float(angle), float(cam)))
        self.face = Image.open(dossier / "face.png").convert("RGBA")
        self.fiche = Image.open(dossier / "fiche.png").convert("RGBA")
        self.fond = Image.open(dossier / "fond.png").convert("RGBA")
        self.fond_halo = Image.open(dossier / "fond_halo.png").convert("RGBA")

    def image(self, cote, angle, camera_px, halo):
        b = Image.blend(self.fond, self.fond_halo, max(0.0, min(1.0, halo)))
        vue = self.face if cote == "face" else self.fiche
        if abs(angle) < 89.5:
            D = camera_px / self.dpi * 72.0
            th = math.radians(angle)
            cx, cy = self.w / 2, self.h / 2
            coins = []
            for px, py in [(-cx, -cy), (cx, -cy), (cx, cy), (-cx, cy)]:
                z = px * math.sin(th)
                s = D / (D + z)
                coins.append((self.x + cx + px * math.cos(th) * s, self.y + cy + py * s))
            src = [(0, 0), (self.w, 0), (self.w, self.h), (0, self.h)]
            calque = vue.transform(b.size, Image.PERSPECTIVE, coeffs(coins, src),
                                   Image.BICUBIC, fillcolor=(0, 0, 0, 0))
            b = Image.alpha_composite(b, calque)
        return b

    def recadre(self, im):
        m = int(0.08 * self.w)
        return im.crop((self.x - m, self.y - m, self.x + self.w + m, self.y + self.h + m))


def ancien(t):
    """L'ancien geste à [t] ms : (côté, angle)."""
    q = 150.0
    if t < q:
        u = t / q
        return "face", 90 * u * u
    u = min(1.0, (t - q) / q)
    return "dos", -90 + 90 * (1 - (1 - u) ** 2)


def nouveautes(planche, sortie):
    sys.path.insert(0, str(Path(__file__).parent))
    import filigrane_cartes as F
    import gif_nouveautes_43 as G43
    s = Scene(Path(planche) / "gif_retour")
    for vue in (s.face, s.fiche):
        F.filigrane(vue, (0, 0, vue.width, vue.height))
    loin = 9000 * s.densite
    largeur = 380
    cx, cy = s.x + s.w * 0.55, s.y + s.h * 0.62

    def cadre(im):
        im = s.recadre(im).convert("RGB")
        return im.resize((largeur, round(im.height * largeur / im.width)), Image.LANCZOS)

    images, durees = [], []

    def ajouter(im, ms):
        images.append(cadre(im)); durees.append(ms)

    angles = [(c, a, cam) for _, c, a, cam in s.mesures]
    for lent in (1, 4):
        ajouter(s.image("face", 0, loin, 1), 900 if lent == 1 else 500)
        for k in range(3):
            ajouter(G43.doigt(s.image("face", 0, loin, 1), cx, cy, t=k / 2), 60 * lent)
        # À vitesse réelle, une image sur deux suffit (40 ms) : le GIF pesait
        # 5 Mo. Au ralenti, toutes, à 80 ms.
        pas = 2 if lent == 1 else 1
        for c, a, cam in angles[::pas]:
            ajouter(s.image(c, a, cam, 1 - abs(a) / 90), 20 * lent * pas)
        ajouter(s.image("dos", 0, loin, 1), 1400)
    pal = Image.new("RGB", (images[0].width, 2 * images[0].height))
    pal.paste(images[0], (0, 0)); pal.paste(images[-1], (0, images[0].height))
    pal = pal.quantize(colors=255, method=Image.MEDIANCUT)
    q = [im.quantize(palette=pal, dither=Image.FLOYDSTEINBERG) for im in images]
    q[0].save(sortie, save_all=True, append_images=q[1:], duration=durees, loop=0, optimize=True)
    print(sortie, len(q), "images", Path(sortie).stat().st_size // 1024, "ko")


def main():
    if "--nouveautes" in sys.argv:
        planche = [a for a in sys.argv[1:] if not a.startswith("--")][0]
        racine = Path(__file__).resolve().parents[1]
        nouveautes(planche, racine / "Screenshots" / "lux_demi_tour_44_1.gif")
        return
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    ralenti = 3
    if "--ralenti" in sys.argv:
        ralenti = int(sys.argv[sys.argv.index("--ralenti") + 1])
        args = [a for a in args if a != str(ralenti)]
    dossier = Path(args[0]) / "gif_retour"
    sortie = Path(args[1]) if len(args) > 1 else dossier / "demi_tour.gif"
    s = Scene(dossier)
    loin = 9000 * s.densite
    police = ImageFont.truetype(POLICE, 22)
    petite = ImageFont.truetype(POLICE, 16)
    largeur = 340

    def panneau(im, titre):
        im = s.recadre(im).convert("RGB")
        im = im.resize((largeur, round(im.height * largeur / im.width)), Image.LANCZOS)
        p = Image.new("RGB", (largeur, im.height + 34), (24, 24, 32))
        p.paste(im, (0, 34))
        ImageDraw.Draw(p).text((10, 6), titre, fill=(240, 240, 240), font=police)
        return p

    n = max(len(s.mesures), int(300 / PAS) + 2)
    avant, apres = 10, 30
    images = []
    for k in range(-avant, n + apres):
        t = k * PAS
        if k < 0:
            nouv = s.image("face", 0, loin, 1)
            anc = s.image("face", 0, loin, 1)
        else:
            if k < len(s.mesures):
                _, cote, angle, cam = s.mesures[k]
            else:
                cote, angle, cam = "dos", 0.0, loin
            # Le halo suit l'angle de la vue montrée, face ou fiche.
            halo = 1 - abs(angle) / 90
            nouv = s.image(cote, angle, cam, halo)
            ca, aa = ancien(t)
            anc = s.image(ca, aa, loin, 1 - abs(aa) / 90 if ca == "face" else 1)
        g = panneau(anc, "Avant")
        dr = panneau(nouv, "Maintenant")
        tout = Image.new("RGB", (2 * largeur + 12, g.height + 30), (24, 24, 32))
        tout.paste(g, (0, 0)); tout.paste(dr, (largeur + 12, 0))
        dd = ImageDraw.Draw(tout)
        txt = f"{max(0, round(t))} ms · ralenti ×{ralenti}" if ralenti > 1 else f"{max(0, round(t))} ms"
        dd.text((10, g.height + 5), txt, fill=(200, 200, 200), font=petite)
        dd.text((tout.width - 92, g.height + 5), "LuxKeyb", fill=(200, 200, 200), font=petite)
        images.append(tout)
    duree = max(20, round(PAS * ralenti / 10) * 10)
    durees = [duree] * len(images)
    durees[0] = 700
    durees[-1] = 1500
    # Une palette pour la face et la fiche : l'une ou l'autre seule
    # appauvrissait les couleurs de la seconde.
    pal = Image.new("RGB", (images[0].width, 2 * images[0].height))
    pal.paste(images[0], (0, 0)); pal.paste(images[-1], (0, images[0].height))
    pal = pal.quantize(colors=255, method=Image.MEDIANCUT)
    q = [im.quantize(palette=pal, dither=Image.FLOYDSTEINBERG) for im in images]
    q[0].save(sortie, save_all=True, append_images=q[1:], duration=durees, loop=0, optimize=True)
    print(sortie, len(q), "images", sortie.stat().st_size // 1024, "ko")


if __name__ == "__main__":
    main()
