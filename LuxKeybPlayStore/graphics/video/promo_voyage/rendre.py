"""La scène du voyage -> promo_ecrans/voyage_<langue>.mp4 (1080 x 1520, la vidéo à
partir de y = 400), en une minute environ.

    python3 rendre.py <dossier de la capture>/voyage fr

La carte est celle de l'application (`CapturePromoEcransTest.voyage`). Sont
ajoutés ici : le voyageur, ses bulles, et sur le côté le chemin entier qui se
remplit. L'image à faire comprendre : avancer sur la carte, c'est progresser
en luxembourgeois ; il en dit un peu plus à chaque halte.
"""
import glob, math, pathlib, subprocess, sys, tempfile
from multiprocessing import Pool

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ICI = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from promo import BULLES, ECRANS, LANGUE, HAUT_VOYAGE as HAUT, HALTES, VOYAGE, mélange
from reel import ENCRE, FPS, H, W, ease, fond, police

SOURCE = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else None
K, HV = W / 1233, H - HAUT
HM = round(14670 * K)
ROUGE = (237, 41, 57, 255)
MOTS = (("Moien!", 74), ("Wou bass du?", 70), ("Ech sinn op der\nSchueberfouer", 66),
        ("Op der Kiermes iessen\nech ëmmer Gromperekichelcher\nmat Äppelkompott", 60))
CARTES, NIVEAUX, ROUTE = {}, [], None


def charger():
    global ROUTE
    lignes = [l.split() for l in (SOURCE / "place.txt").read_text().splitlines()]
    NIVEAUX[:] = [(float(x) * K, float(y) * K) for q, x, y in lignes if q == "niveau"]
    ROUTE = np.array([(float(x) * K, float(y) * K) for q, x, y in lignes if q == "route"])
    for s in range(4):
        for f in (0, 1):
            im = Image.new("RGB", (1233, 14670))
            for k, p in enumerate(sorted(glob.glob(f"{SOURCE}/saison{s}_{f}_*.png"))):
                im.paste(Image.open(p).convert("RGB"), (0, 1500 * k))
            CARTES[s, f] = np.asarray(im.resize((W, HM), Image.LANCZOS))


def rang(t):
    """Le niveau où il est, fractions comprises : à pas lents pendant une
    halte, d'un élan entre deux."""
    for i, (a, b, p, q) in enumerate(HALTES):
        if t > b:
            continue
        fin = i == len(HALTES) - 1
        if t >= a:
            u = (t - a) / (b - a)
            return p + (q - p) * (1 - (1 - u) ** 2 if fin else u)
        a0, b0, p0, q0 = HALTES[i - 1]
        h = a - b0
        u = (t - b0) / h
        m0, m1 = (q0 - p0) / (b0 - a0) * h, (q - p) / (b - a) * h * (2 if fin else 1)
        return ((2 * u**3 - 3 * u * u + 1) * q0 + (u**3 - 2 * u * u + u) * m0
                + (3 * u * u - 2 * u**3) * p + (u**3 - u * u) * m1)
    return HALTES[-1][3]


def hauteur(t):
    r = rang(t) - 1
    i = min(34, int(r))
    return NIVEAUX[i][1] * (1 - r + i) + NIVEAUX[i + 1][1] * (r - i)


def pied(t):
    """Où se tient le voyageur, à l'écran : il monte avant la dernière halte,
    pour que la ville haute se voie en entier à côté de lui."""
    return 1420 - 400 * ease(mélange(t, HALTES[2][1], HALTES[3][0]))


def x_route(y):
    return float(np.interp(y, ROUTE[:, 1], ROUTE[:, 0]))


def carte(s, haut, n, y, r):
    """n lignes de la carte à la saison s : le chemin est fait derrière lui."""
    lignes = np.arange(haut, haut + n)
    idx = np.clip(lignes, 0, HM - 1)
    avant, fait = CARTES[s, 0][idx].astype(np.float32), CARTES[s, 1][idx].astype(np.float32)
    p = np.clip((lignes - y) / 8, 0, 1)[:, None, None]
    z = avant * (1 - p) + fait * p
    for q, (nx, ny) in enumerate(NIVEAUX, 1):   # un jalon est fait ou ne l'est pas
        a, b = round(ny - 85 - haut), round(ny + 78 - haut)
        if b <= 0 or a >= n:
            continue
        a, b, g, d = max(0, a), min(n, b), max(0, round(nx - 90)), min(W, round(nx + 90))
        z[a:b, g:d] = (fait if q <= r + 0.12 else avant)[a:b, g:d]
    a = round(NIVEAUX[0][1] + 80 - haut)        # le panneau du départ : aucune étoile
    if 0 < a < n:
        z[a:] = avant[a:]
    ciel = np.clip((lignes - 2) / 40, 0, 1)[:, None, None]     # au bout, le papier
    return z * ciel + np.array(fond().getpixel((5, 900))[:3], np.float32) * (1 - ciel)


def bulle(txt, taille):
    f, h = police(taille, True), round(taille * 1.2)
    lignes = txt.split("\n")
    c = Image.new("RGBA", (round(max(map(f.getlength, lignes))) + 110, h * len(lignes) + 110))
    m = Image.new("L", c.size, 0)
    ImageDraw.Draw(m).rounded_rectangle((20, 26, c.width - 20, c.height - 34), 44, fill=110)
    c.paste(ENCRE, (0, 0, *c.size), m.filter(ImageFilter.GaussianBlur(9)))
    d = ImageDraw.Draw(c)
    d.rounded_rectangle((16, 16, c.width - 16, c.height - 46), 44, fill="white")
    for i, l in enumerate(lignes):
        d.text((c.width / 2, 30 + h * i), l, font=f, fill=ENCRE, anchor="ma")
    return c


def parcours(im, y, a):
    """Sur le côté, le chemin entier, du départ au drapeau."""
    c = Image.new("RGBA", im.size)
    d = ImageDraw.Draw(c)
    x0, x1, y0, y1 = 36, 132, 670, 1630        # à gauche : la ville haute est à droite
    bas, haut = NIVEAUX[0][1], NIVEAUX[35][1]
    d.rounded_rectangle((x0, y0, x1, y1), 40, fill=(255, 253, 248, 238), outline=(201, 162, 115, 255), width=3)

    def p(x, y):
        return (x0 + x1) / 2 + (x - W / 2) * 0.075, y0 + 70 + (y - haut) / (bas - haut) * (y1 - y0 - 120)
    d.line([p(*q) for q in ROUTE if haut <= q[1] <= bas], fill=(208, 200, 186, 255), width=9, joint="curve")
    fait = [p(*q) for q in ROUTE if y <= q[1] <= bas]
    if len(fait) > 1:
        d.line(fait, fill=ROUGE, width=11, joint="curve")
    x, z = p(*NIVEAUX[35])
    d.line((x, z, x, z - 42), fill=ENCRE, width=5)
    d.polygon([(x, z - 44), (x + 30, z - 33), (x, z - 21)], fill=ROUGE)
    x, z = p(x_route(y), y)
    d.ellipse((x - 17, z - 17, x + 17, z + 17), fill=ROUGE, outline="white", width=5)
    c.putalpha(c.getchannel("A").point(lambda v: int(v * a)))
    im.alpha_composite(c)


def voyageur(im, x, PIED, saut):
    g, o = 3, 300
    j = Image.new("RGBA", (600, 600))
    d = ImageDraw.Draw(j)
    d.ellipse((o - 62 * g, o - 62 * g, o + 62 * g, o + 62 * g), fill=ROUGE, outline="white", width=8 * g)
    d.ellipse((o - 17 * g, o - 36 * g, o + 17 * g, o - 2 * g), fill="white")
    d.pieslice((o - 32 * g, o + 4 * g, o + 32 * g, o + 68 * g), 180, 360, fill="white")
    ombre = Image.new("RGBA", (200, 200))
    ImageDraw.Draw(ombre).ellipse((38, 70, 162, 176), fill=(0, 0, 0, 90))
    im.alpha_composite(ombre.filter(ImageFilter.GaussianBlur(9)), (round(x - 100), PIED - 100))
    im.alpha_composite(j.resize((200, 200), Image.LANCZOS), (round(x - 100), round(PIED - 100 - saut)))


def rendu(t):
    y, r = hauteur(t), rang(t)
    s, mêle = 0, 0      # la saison, et la suivante qui la remplace pendant le trajet
    for i in range(3):
        a, b = HALTES[i][1], HALTES[i + 1][0]
        if t >= b:
            s = i + 1
        elif t > a:
            s, mêle = i, ease(mélange(t, a + 0.1, b - 0.1))
    # le flou du mouvement : la moyenne de ce qui défile en une demi-image
    PIED, avant = round(pied(t)), max(0, t - 1 / 60)
    haut, bouge = round(y) - (PIED - HAUT), hauteur(avant) - pied(avant) - y + pied(t)
    pas = max(1, min(26, int(abs(bouge) / 3)))
    recul = math.floor(min(0, bouge))
    haut, n = haut + recul, HV + math.ceil(abs(bouge)) + 1
    z = carte(s, haut, n, y, r)
    if mêle:
        z = z * (1 - mêle) + carte(s + 1, haut, n, y, r) * mêle
    d = [round(bouge * k / pas) - recul for k in range(pas)]
    z = sum(z[k:k + HV] for k in d) / pas
    im = Image.new("RGBA", (W, H))
    im.paste(Image.fromarray(np.clip(z, 0, 255).astype("uint8")), (0, HAUT))
    parcours(im, y, mélange(t, 0.1, 0.4))
    x = x_route(y)
    voyageur(im, x, PIED, 8 * abs(math.sin(7 * t)) if any(a <= t <= b for a, b, *_ in HALTES) else 0)
    for (txt, taille), (a, b) in zip(MOTS, BULLES):
        u = mélange(t, a, a + 0.28) * (1 - mélange(t, b, b + 0.12))
        if u <= 0:
            continue
        q = max(0.05, 1 + 1.9 * (u - 1) ** 3 + 0.9 * (u - 1) ** 2 if t < a + 0.28 else u)
        c = bulle(txt, taille)
        xb = x + (min(max(x, 140 + c.width / 2), W - 24 - c.width / 2) - x) * q
        c = c.resize((max(2, round(c.width * q)), max(2, round(c.height * q))), Image.LANCZOS)
        bas = PIED - 84
        im.alpha_composite(c, (max(0, round(xb - c.width / 2)), round(bas - c.height + 20 * q)))
        if q > 0.6:
            ImageDraw.Draw(im).polygon([(x - 22, bas - 28 * q), (x + 22, bas - 28 * q), (x, bas + 8)], fill="white")
    return im.crop((0, HAUT, W, H)).convert("RGB")


def lot(arg):
    d, ks = arg
    for k in ks:
        rendu(k / FPS).save(f"{d}/{k:03d}.jpg", quality=96, subsampling=0)


if __name__ == "__main__":
    charger()
    ks = range(round(VOYAGE * FPS))
    with tempfile.TemporaryDirectory() as d:
        with Pool(4) as p:
            p.map(lot, [(d, ks[j::16]) for j in range(16)], chunksize=1)
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-framerate", str(FPS), "-i", f"{d}/%03d.jpg", "-c:v", "libx264",
                        "-crf", "16", "-pix_fmt", "yuv420p", str(ECRANS / f"voyage_{LANGUE}.mp4")], check=True)
