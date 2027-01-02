"""La vidéo de promotion, en français et en anglais : une minute, 1080x1920, 30 i/s.

Scénario validé le 2026-12-28 : clavier, dictée, Wierderbuch, jeux, pochette,
Wuertduell, voyage, magazines. Tous les écrans sont dessinés par le code de
l'application, version 85.1.0 (tests `CapturePromo*`, voir README.md) ; seuls
le doigt bleu, sa traînée et le motif de la dictée sont ajoutés ici.

La bande-son ne porte que les sons de l'application, rendus par son code
(`sons/`, voir `sons/exporter.sh`), sans musique : chacun ajoute la sienne au
moment de publier.

    python3 promo.py              ->  Letzebuergesch_Clavier_promo_fr.mp4
    python3 promo.py en           ->  la même en anglais
    python3 promo.py en 12.5 31   ->  des images fixes, à côté, pour contrôler
"""
import functools, math, os, pathlib, subprocess, sys, tempfile, wave
from multiprocessing import Pool

import numpy as np
from PIL import Image, ImageDraw

import reel
from reel import (BLEU, ENCRE, FPS, H, V, W, bloc_texte, ease, entrée,
                  fond, icone, police, poser, téléphone)

RACINE = V.parents[2]
ECRANS = V / "promo_ecrans"
MAG = RACINE / "docs" / "magazine"
NB = "\u00a0"
TEXTES = {
    "fr": {
        "slogan": ("Le luxembourgeois", "Vous le parlez.", "Maintenant, vous l'écrivez."),
        "clavier": "Il vous souffle\nles mots",
        "dictée": "Parlez, il écrit\nen luxembourgeois",
        "wierderbuch": f"Un mot vous échappe{NB}?\nIl le traduit",
        "jeux": "Neuf jeux pour apprendre,\nà tout âge",
        "pochette": "Chaque mot gagné\ndevient une carte",
        "table": "Et on y joue aussi\nautour d'une table",
        "voyage": "Le luxembourgeois\nest un voyage",
        "progrès": "Suivez vos progrès\ndans l'application",
        "magazines": f"Chaque mois,\nquatre magazines gratuits{NB}:\nun pour les enfants,\ntrois pour les adultes",
        "séries": ("Enfants", "Niveau A1", "Niveau A2", "Niveau B1"),
        "publics": ("Pour les enfants", "Pour les débutants"),
        "langue": "Le luxembourgeois",
        "gestes": ("Écrivez-le.", "Parlez-le.", "Jouez avec."),
        "play": f"Gratuit sur Google{NB}Play",
    },
    "en": {
        "slogan": ("Luxembourgish", "You speak it.", "Now you write it."),
        "clavier": "It suggests\nthe words",
        "dictée": "Speak, it writes\nin Luxembourgish",
        "wierderbuch": "Looking for a word?\nIt translates it",
        "jeux": "Nine games to learn,\nat any age",
        "pochette": "Every word you win\nbecomes a card",
        "table": "And you can also play\naround a table",
        "voyage": "Luxembourgish\nis a journey",
        "progrès": "Follow your progress\nin the app",
        "magazines": "Every month,\nfour free magazines:\none for children,\nthree for adults",
        "séries": ("Children", "Level A1", "Level A2", "Level B1"),
        "publics": ("For children", "For beginners"),
        # les consignes des magazines n'existent qu'en français
        "réserve": "Instructions in French",
        "langue": "Luxembourgish",
        "gestes": ("Write it.", "Speak it.", "Play with it."),
        "play": f"Free on Google{NB}Play",
    },
}
LANGUE = next((a for a in sys.argv[1:] if a in TEXTES), "fr")
DIT = TEXTES[LANGUE]
if LANGUE == "en":          # les guillemets suivent la langue de la vidéo
    reel.ÉcranDictée.PHRASE = reel.ÉcranDictée.PHRASE.replace("«" + NB, "“").replace(NB + "»", "”")
SORTIE = V / f"Letzebuergesch_Clavier_promo_{LANGUE}.mp4"


def mélange(t, a, b):
    """Avancement de t entre a et b, de 0 à 1."""
    return max(0.0, min(1.0, (t - a) / (b - a)))


# ---------------------------------------------------------------- les sources

@functools.lru_cache(None)
def film(nom):
    """Un film de `promo_ecrans/`, détaillé en images dans un dossier de passage."""
    d = tempfile.TemporaryDirectory()
    subprocess.run(["ffmpeg", "-v", "error", "-i", str(ECRANS / f"{nom}_{LANGUE}.mp4"), "-fps_mode", "passthrough",
                    "-q:v", "1", f"{d.name}/%03d.jpg"], check=True)
    return d, len(os.listdir(d.name))


def vue(nom, i):
    d, n = film(nom)
    return Image.open(f"{d.name}/{max(0, min(n - 1, i)) + 1:03d}.jpg").convert("RGB")


def doigt(im, x, y, r=60, a=1.0):
    """Le disque bleu qui montre où se pose le doigt."""
    c = Image.new("RGBA", im.size)
    ImageDraw.Draw(c).ellipse((x - r, y - r, x + r, y + r), fill=(*BLEU, round(100 * a)),
                              outline=(*BLEU, round(230 * a)), width=5)
    return Image.alpha_composite(im.convert("RGBA"), c).convert("RGB")


# Le clavier : une image par geste, où il a lieu, et si c'est une proposition.
HAUT_CLAVIER = 1410
TOUCHES = []
for _l in (ECRANS / "clavier.txt").read_text().splitlines():
    _m = _l.split()
    TOUCHES.append((int(_m[1]), int(_m[2]) - HAUT_CLAVIER, _m[3] == "puce"))


@functools.lru_cache(None)
def trait(nom):
    """Où est le doigt dans un jeu filmé, image par image."""
    return [tuple(map(int, l.split()[1:])) for l in (ECRANS / f"{nom}_{LANGUE}.txt").read_text().splitlines()]


# ----------------------------------------------------------------- les scènes

def titre_entier(scène, titre, noires=1):
    """Redessine le titre avec de la marge (`Écran` coupe les jambages), en
    deux couleurs : les `noires` premières lignes en noir, la suite en bleu."""
    (_, y), = scène.textes
    c = Image.new("RGBA", (W, 400))
    d, l = ImageDraw.Draw(c), titre.split("\n")
    bas = bloc_texte(d, 0, "\n".join(l[:noires]), police(76, True), ENCRE, 82)
    if l[noires:]:
        bas = bloc_texte(d, bas, "\n".join(l[noires:]), police(76, True), BLEU, 82)
    scène.textes = [(c.crop((0, 0, W, bas + 24)), y)]
    return scène


class Animé(reel.Écran):
    """Un écran dont l'image est calculée : `f(t)` rend (clé, fabrique)."""

    def __init__(self, titre, f, durée, hauteur=1180, cadre=téléphone, noires=1):
        self.f, self.memo = f, {}
        super().__init__("", titre, "", [(lambda: f(0)[1](), durée)], hauteur, cadre=cadre)
        titre_entier(self, titre, noires)

    def image(self, t):
        clé, fabrique = self.f(t)
        return self.memo.setdefault(clé, fabrique), t


# 1 et 2. L'accroche et les suggestions, d'un seul tenant : on tape dès la
# première image, le slogan par-dessus, puis le titre change sans que la
# frappe s'arrête.
BASCULE = 3.0


@functools.lru_cache(None)
def temps_frappe():
    ts, t = [0.0], 0.12
    for i in range(1, len(TOUCHES)):
        ts.append(t)
        if i + 1 < len(TOUCHES) and TOUCHES[i + 1][2]:
            # le temps de lire la proposition ; davantage pour le mot long
            t += 1.0 if i + 1 == len(TOUCHES) - 1 else 0.62
        else:
            t += 0.33 if TOUCHES[i][2] else 0.24
    return ts


TRAÎNÉE = 0.42              # la traînée du doigt s'efface en moins d'une demi-seconde


@functools.lru_cache(None)
def poses():
    """Où le doigt se pose : (arrivée, départ, x, y). Il s'arrête juste sous le
    mot proposé, pour qu'on le lise."""
    ts = temps_frappe()
    return [(-1, 0.0, 430, 1010)] + [
        (q - 0.3, q + 0.04, x, y + 58) if puce else (q - 0.05, q + 0.07, x, y)
        for q, (x, y, puce) in zip(ts[1:], TOUCHES[1:])] + [(ts[-1] + 0.75, 99, 820, 1120)]


def place_doigt(t):
    """D'une pose à l'autre, un petit arc vers le haut."""
    for (_, d0, x0, y0), (a1, _, x1, y1) in zip(poses(), poses()[1:]):
        if t <= d0:
            return x0, y0
        if t < a1:
            u = (t - d0) / (a1 - d0)
            u = u * u * (3 - 2 * u)
            dx, dy, arc = x1 - x0, y1 - y0, 0.16 * math.sin(math.pi * u)
            if dx < 0:
                arc = -arc
            return x0 + dx * u + dy * arc, y0 + dy * u - dx * arc
    return poses()[-1][2:]


def f_frappe(t):
    ts = temps_frappe()
    i = int(np.searchsorted(ts, t, side="right")) - 1

    def dessine():
        im = Image.open(ECRANS / f"clavier_{i:02d}.webp").convert("RGB")
        vie = 1 - mélange(t, ts[-1] + 0.45, ts[-1] + 0.8)
        if vie <= 0:
            return im
        # la traînée bleue, bordée de blanc pour se voir sur toutes les touches
        blanc, bleu = Image.new("L", im.size), Image.new("L", im.size)
        db, dm = ImageDraw.Draw(blanc), ImageDraw.Draw(bleu)
        for k in range(140):
            u = k / 139
            q = t - TRAÎNÉE * (1 - u)
            if q < 0:
                continue
            (x, y), r = place_doigt(q), 8 + 38 * u
            db.ellipse((x - r - 7, y - r - 7, x + r + 7, y + r + 7), fill=round(215 * u ** 1.3 * vie))
            dm.ellipse((x - r, y - r, x + r, y + r), fill=round(170 * u ** 1.3 * vie))
        x, y = place_doigt(t)
        for d in (db, dm):      # la lettre se lit sous le doigt
            d.ellipse((x - 46, y - 46, x + 46, y + 46), fill=0)
        im.paste("white", (0, 0, *im.size), blanc.filter(reel.ImageFilter.GaussianBlur(3)))
        im.paste(BLEU, (0, 0, *im.size), bleu.filter(reel.ImageFilter.GaussianBlur(2)))
        im = im.convert("RGBA")
        c = Image.new("RGBA", im.size)
        d = ImageDraw.Draw(c)
        a = mélange(t, ts[i], ts[i] + 0.25)
        if i and a < 1:         # l'appui : un cercle qui s'ouvre
            r, (X, Y) = 50 + 55 * a, poses()[i][2:]
            d.ellipse((X - r, Y - r, X + r, Y + r), outline=(*BLEU, round(230 * (1 - a))), width=8)
        d.ellipse((x - 58, y - 58, x + 58, y + 58), outline=(255, 255, 255, round(255 * vie)), width=9)
        im = Image.alpha_composite(im, c)
        c = Image.new("RGBA", im.size)
        ImageDraw.Draw(c).ellipse((x - 50, y - 50, x + 50, y + 50), fill=(*BLEU, round(125 * vie)),
                                  outline=(*BLEU, round(255 * vie)), width=6)
        return Image.alpha_composite(im, c).convert("RGB")
    return round(t, 3), dessine


class Ouverture(Animé):
    def __init__(self, durée):
        super().__init__(DIT["clavier"], f_frappe, durée)
        self.titre, = self.textes
        self.slogan = []
        for i, l in enumerate(DIT["slogan"]):
            c = Image.new("RGBA", (W, 110))
            ImageDraw.Draw(c).text((80, 0), l, font=police(80, True), fill=(ENCRE, ENCRE, BLEU)[i])
            self.slogan.append((c, self.titre[1] - 96 + 88 * i))

    def rendu(self, t):
        # rien n'apparaît en fondu au départ : la première image sert de vignette
        self.apparition, self.textes = False, []
        im = super().rendu(t).convert("RGBA")
        part = ease(mélange(t, BASCULE, BASCULE + 0.3))
        for i, (c, y) in enumerate(self.slogan):
            a, dy = (1, 0) if i < 2 else entrée(c, t, 0.7)
            poser(im, c, (0, y + dy - round(40 * part)), a * (1 - part))
        a, dy = entrée(self.titre[0], t, BASCULE + 0.2)
        poser(im, self.titre[0], (0, self.titre[1] + dy), a)
        return im.convert("RGB")


# 4. Le Wierderbuch : les écrans de l'application, dessinés par son propre code
# (`CapturePromoWierderbuchTest`), une image par lettre puis la fiche entière.
MOT = "gromperekich"
TOUCHE, FICHE = 1.95, 2.15
WB = V / "promo_wierderbuch" / LANGUE


@functools.lru_cache(None)
def capture_wb(nom):
    return Image.open(WB / f"{nom}.webp").convert("RGB")


def f_wierderbuch(t):
    n = sum(t >= 0.4 + 0.1 * (i + 1) for i in range(len(MOT)))
    doigt = TOUCHE <= t < FICHE + 0.1
    a = ease(mélange(t, FICHE, FICHE + 0.45))
    # la fiche monte, on lit le sens et l'exemple, puis elle défile jusqu'aux
    # autres langues
    u = mélange(t, 3.35, 4.25)
    défile = round(690 * u * u * (3 - 2 * u))

    def dessine():
        im = capture_wb(f"recherche_{n:02d}").copy()
        if doigt:
            c = Image.new("RGBA", im.size)
            ImageDraw.Draw(c).ellipse((560, 720, 680, 840), fill=(*BLEU, 110), outline=(*BLEU, 230), width=5)
            im = Image.alpha_composite(im.convert("RGBA"), c).convert("RGB")
        if a > 0:
            im = Image.blend(im, Image.new("RGB", im.size), 0.5 * a)
            haut = 190 + round((1500 - 190) * (1 - a))
            im.paste(capture_wb("fiche").crop((0, défile, 1233, défile + 1310)), (0, haut))
            # la croix ne défile pas
            im.paste(capture_wb("fiche_ecran").crop((1060, 20, 1210, 170)), (1060, haut + 20))
        return im
    return (n, doigt, round(a, 3), défile), dessine


# 5. Les jeux : Fuedem, Wuertmix, puis Ouerwuert.
MIX, OUER = 2.55, 5.35      # l'instant où Wuertmix, puis Ouerwuert, prend la suite
PAS_MIX = [0.5, 0.8, 1.1, 1.4]
DÉBUT_OUER = 4              # la première image d'Ouerwuert


def f_jeux(t):
    if MIX <= t < OUER:
        # « Famill » : les lettres se posent, puis la gerbe au rythme du jeu
        u = t - MIX
        k = sum(u >= p for p in PAS_MIX)
        nom = f"mix_{k}" if k < 4 else f"mix_fin_{min(27, int((u - PAS_MIX[3]) / 0.05)):02d}"
        return nom, lambda: Image.open(V / "promo_wuertmix" / LANGUE / f"{nom}.webp").convert("RGB")

    jeu, i = ("fuedem", round(t * FPS)) if t < MIX else ("ouerwuert", DÉBUT_OUER + round((t - OUER) * FPS))
    i = min(len(trait(jeu)) - 1, i)
    x, y, pose = trait(jeu)[i]
    return (jeu, i), lambda: doigt(vue(jeu, i), x, y, 62, 0.8) if pose else vue(jeu, i)


# 6. La pochette (images de `sachet`, à vitesse réelle), puis la jauge pleine
# qui éclate (`jauge`) : la carte en sort, se retourne, et penche sous le doigt.
# Deux fondus coupent la cérémonie complète.
DECHIRE, ENVOL, SORT = 30 / FPS, 57 / FPS, 73 / FPS
JAUGE, TOURNE, PENCHE = 88, 88 + 62, 88 + 62 + 54       # en images
ECLATE = JAUGE + 40


def f_pochette(t):
    k = round(t * FPS)

    def jauge(k):
        im = vue("jauge", k - JAUGE)
        if k < PENCHE:
            return im
        x = 411 + 270 * math.sin(2 * math.pi * (k - PENCHE + 1) / 75)
        return doigt(im, x, 923, 42, 0.7)

    def dessine():
        if k < JAUGE:
            im = vue("sachet", k)
            if DECHIRE * FPS - 5 <= k < ENVOL * FPS:
                # le long des pointillés
                u = max(0, (k - DECHIRE * FPS) / (ENVOL * FPS - DECHIRE * FPS))
                im = doigt(im, 156 + 510 * u, 592, 42, 0.8)
            return im
        for début, avant in ((JAUGE, lambda: vue("sachet", JAUGE - 1)),
                             (TOURNE, lambda: vue("jauge", TOURNE - JAUGE - 1)),
                             (PENCHE, lambda: vue("jauge", PENCHE - JAUGE - 1))):
            if début <= k < début + 6:
                return Image.blend(avant(), jauge(k), (k - début + 1) / 7)
        return jauge(k)
    return k, dessine


# Une note de clochette par saison : do, mi, sol, do.
class SansTéléphone(Animé):
    """Une scène posée sur le fond : seul le titre vient d'`Écran`."""

    def __init__(self, titre, durée, noires=1):
        super().__init__(titre, lambda t: (0, lambda: Image.new("RGB", (900, 1180))), durée, noires=noires)

    def base(self, t):
        im = fond().convert("RGBA")
        poser(im, reel.calque_entete(), (0, 0), 1)
        (c, y), = self.textes
        a, dy = entrée(c, t)
        poser(im, c, (0, y + dy), a)
        return im


# 7. Le Wuertduell, sur une vraie table (`promo_table/`). La règle de la Bataille
# des mots : le mot le plus long gagne, et son joueur prend les deux cartes.
HAUT_TABLE = 420            # le film commence sous le titre
LÈVE = 3.4                  # la carte gagnante quitte la table


@functools.lru_cache(None)
def masque_table():
    """Le haut du film se fond dans le papier, sans couture."""
    rampe = np.clip(np.arange(H - HAUT_TABLE) / 50, 0, 1) * 255
    return Image.fromarray(np.repeat(rampe[:, None], W, 1).astype("uint8"))


class Wuertduell(SansTéléphone):
    def rendu(self, t):
        im = self.base(t).convert("RGB")
        im.paste(vue("table", round(t * FPS)), (0, HAUT_TABLE), masque_table())
        return im


# 8. Le voyage (`promo_voyage/`) : la carte est une image des progrès. À chaque
# halte, une saison plus loin, le voyageur en dit un peu plus.
VOYAGE, HAUT_VOYAGE = 8.9, 400
# (début, fin, niveau au début, niveau à la fin)
HALTES = ((0, 1.45, 1, 1.55), (2.15, 3.55, 11, 11.55), (4.25, 5.75, 21, 21.55), (6.45, 7.0, 35.55, 36))
BULLES = ((0.3, 1.4), (2.2, 3.5), (4.3, 5.7), (6.6, 99))
ARRIVÉE = 6.9


@functools.lru_cache(None)
def masque_voyage():
    rampe = np.clip(np.arange(H - HAUT_VOYAGE) / 70, 0, 1) * 255
    return Image.fromarray(np.repeat(rampe[:, None], W, 1).astype("uint8"))


class Voyage(SansTéléphone):
    def rendu(self, t):
        im = self.base(t).convert("RGB")
        im.paste(vue("voyage", round(t * FPS)), (0, HAUT_VOYAGE), masque_voyage())
        a, dy = entrée(None, t, ARRIVÉE)
        if a <= 0:
            return im
        c = Image.new("RGBA", (W, 200))
        bloc_texte(ImageDraw.Draw(c), 0, DIT["progrès"], police(76, True), BLEU, 82)
        im = im.convert("RGBA")
        poser(im, c, (0, self.textes[0][1] + 200 + dy), a)
        return im.convert("RGB")


# 9. Les magazines : les quatre séries côte à côte, puis deux d'entre elles
# viennent au centre, l'une après l'autre, et s'ouvrent sur leurs pages 4 et 5.
FOCUS = (2.1, 4.7)          # l'instant où chaque magazine prend la scène
OUVRE = 0.45                # après le focus, la couverture se tourne
MAGS = (("n01", (214, 40, 40)), ("a1-n01", (14, 92, 112)), ("a2-n01", (45, 110, 60)), ("b1-n01", (110, 50, 110)))
PETIT = 0.47                # une couverture, quand les quatre sont côte à côte
LP, HP = 500, 708           # une page ouverte ; deux font presque l'écran


@functools.lru_cache(None)
def page(chemin):
    return Image.open(MAG / chemin).convert("RGB").resize((LP, HP), Image.LANCZOS).convert("RGBA")


@functools.lru_cache(None)
def pastille(public, couleur, taille=50):
    f = police(taille, True)
    c = Image.new("RGBA", (round(f.getlength(public)) + round(1.28 * taille), round(1.68 * taille)))
    d = ImageDraw.Draw(c)
    d.rounded_rectangle((0, 0, c.width - 1, c.height - 1), c.height // 2, fill=couleur)
    d.text((round(0.64 * taille), round(0.24 * taille)), public, font=f, fill="white")
    return c


def ombre(im, boite, alpha=1.0):
    m = Image.new("L", im.size, 0)
    ImageDraw.Draw(m).rounded_rectangle((boite[0], boite[1] + 10, boite[2], boite[3] + 14), 8, fill=round(95 * alpha))
    im.paste(ENCRE, (0, 0, *im.size), m.filter(reel.ImageFilter.GaussianBlur(14)))


def ouvert(n, tour):
    """Le magazine sur un calque de deux pages : `tour` va de 0 (fermé, la
    couverture à droite de la reliure) à 1 (pages 4 et 5 à plat)."""
    c = Image.new("RGBA", (2 * LP, HP))
    c.paste(page(f"pages/{n}/05.webp" if tour else f"wuertschatz-{n}.jpg"), (LP, 0))
    if 0 < tour:
        l = max(2, round(LP * abs(math.cos(math.pi * tour))))
        if tour < 0.5:
            c.paste(page(f"wuertschatz-{n}.jpg").resize((l, HP), Image.BILINEAR), (LP, 0))
        else:
            c.paste(page(f"pages/{n}/04.webp").resize((l, HP), Image.BILINEAR), (LP - l, 0))
        # le creux de la reliure
        pli = Image.new("RGBA", c.size)
        d = ImageDraw.Draw(pli)
        for k in range(26):
            d.line((LP + k, 0, LP + k, HP), fill=(0, 0, 0, 52 - 2 * k))
            if tour == 1:
                d.line((LP - 1 - k, 0, LP - 1 - k, HP), fill=(0, 0, 0, 52 - 2 * k))
        c.alpha_composite(pli)
    return c


class Magazine(SansTéléphone):
    def rendu(self, t):
        im = self.base(t)
        cy = (self.y_tel + reel.BAS) // 2 + 20
        part = ease(mélange(t, FOCUS[0], FOCUS[0] + 0.3))
        for i, (n, couleur) in enumerate(MAGS):
            x = W / 2 + (i - 1.5) * 252
            a, dy = entrée(None, t, 0.1 + 0.15 * i, dy=140)
            f = ease(mélange(t, FOCUS[i], FOCUS[i] + 0.4)) if i < 2 else 0
            if i == 0:      # il laisse la place au second
                a *= 1 - ease(mélange(t, FOCUS[1], FOCUS[1] + 0.3))
            else:           # les autres s'effacent pendant qu'on lit le premier
                a *= 1 - part * (1 - f)
            if a <= 0:
                continue
            u = mélange(t, FOCUS[i] + OUVRE, FOCUS[i] + OUVRE + 0.65) if i < 2 else 0
            tour = u * u * (3 - 2 * u)
            k = PETIT + (1 - PETIT) * f
            c = ouvert(n, tour)
            if k < 1:
                c = c.resize((round(c.width * k), round(c.height * k)), Image.LANCZOS)
            # la reliure : à gauche de la couverture fermée, au milieu ensuite
            fermé = x + (W / 2 - x) * f - LP * k / 2
            reliure = round(fermé + (W / 2 - fermé) * tour)
            g, h = reliure - c.width // 2, cy - c.height // 2 + dy
            gauche = reliure - (round(LP * abs(math.cos(math.pi * tour))) if tour > 0.5 else 0)
            calque = Image.new("RGBA", im.size)
            ombre(calque, (gauche, h, reliure + round(LP * k), h + c.height))
            bord = max(0, -g)       # la page de gauche, vide, peut sortir de l'image
            calque.alpha_composite(c, (g + bord, h), (bord, 0))
            p = pastille(DIT["publics"][i], couleur) if f > 0.5 else pastille(DIT["séries"][i], couleur, 38)
            milieu = x + (W / 2 - x) * f
            calque.alpha_composite(p, (round(milieu - p.width / 2), h - p.height - 24))
            poser(im, calque, (0, 0), a)
        if "réserve" in DIT:
            c = Image.new("RGBA", (W, 80))
            bloc_texte(ImageDraw.Draw(c), 0, DIT["réserve"], police(46), reel.GRIS, 56, centre=True)
            a, dy = entrée(None, t, 0.8)
            poser(im, c, (0, cy + HP // 2 + 50 + dy), a)
        return im.convert("RGB")


# 10. La fin.
GESTES, NOM = (0.25, 0.8, 1.35), 2.0


class Fin:
    def __init__(self, durée):
        self.duree = durée
        b = Image.open(V / f"badge_google_play_{LANGUE}.png").convert("RGBA")
        badge = b.resize((720, round(b.height * 720 / b.width)), Image.LANCZOS)
        def bloc(texte, f, coul, il, l=940):
            c = Image.new("RGBA", (W, 500))
            return c.crop((0, 0, W, bloc_texte(ImageDraw.Draw(c), 0, texte, f, coul, il, centre=True, largeur=l)))
        # (calque, espace dessous, instant d'arrivée) : la langue dès la première
        # image, les trois gestes un par un, chacun sur sa note, puis le nom et
        # le badge. Noir puis bleu, comme le slogan d'ouverture.
        gestes = [bloc(g, police(112, True), BLEU, 132) for g in DIT["gestes"]]
        self.calques = [
            (bloc(DIT["langue"], police(112, True), ENCRE, 132, 1000), 24, 0),
            *((c, 0 if i < 2 else 80, GESTES[i]) for i, c in enumerate(gestes)),
            (icone(170), 30, NOM), (bloc("De Lëtzebuerger Clavier", police(66, True), ENCRE, 76), 44, NOM + 0.1),
            (bloc(DIT["play"], police(56, True), BLEU, 66), 30, NOM + 0.2),
            (badge, 0, NOM + 0.3)]

    def rendu(self, t):
        im = fond().convert("RGBA")
        y = 150 + (reel.BAS - 150 - sum(c.height + g for c, g, _ in self.calques)) // 2
        for c, g, quand in self.calques:
            a, dy = entrée(c, t, quand)
            poser(im, c, ((W - c.width) // 2, y + dy), a)
            y += c.height + g
        return im.convert("RGB")


MOTS_DICTÉE = 2.6           # mots écrits par seconde


@functools.lru_cache(None)
def scènes():
    titre = DIT["dictée"]
    dictée = titre_entier(reel.ÉcranDictée("", titre, "", 5), titre)
    dictée.MOTS_PAR_S = MOTS_DICTÉE
    return [Ouverture(7.3),
            dictée,
            Animé(DIT["wierderbuch"], f_wierderbuch, 5),
            Animé(DIT["jeux"], f_jeux, OUER + 3.85),
            Animé(DIT["pochette"], f_pochette, (PENCHE + 51) / FPS),
            Wuertduell(DIT["table"], 6.8),
            Voyage(DIT["voyage"], VOYAGE, noires=2),
            Magazine(DIT["magazines"], 7.3, noires=2),
            Fin(5)]


# le rang des scènes, pour la bande-son
O, D, WI, J, P, DU, VO, M, F = range(9)


# -------------------------------------------------------------- la bande-son

def sons():
    """(instant, son, gain). Les sons viennent tous de l'appli ; les gestes les
    plus discrets (lettres, plastique) sont remontés pour passer sous une
    musique. Les touches du clavier empruntent le tic des jeux : leur vrai
    clic appartient à Android."""
    d = [s.duree for s in scènes()]
    s0 = [sum(d[:i]) for i in range(len(d))]
    ts = temps_frappe()
    out = [(s0[O] + t, "tic", 1.8) for t in ts[1:]]
    out.append((s0[O] + ts[-1], "mot_trouve", 0.8))
    # la dictée : le micro s'allume, il souffle à chaque pulsation de ses halos
    # (1,2 s) tant qu'il écoute, un tic par mot écrit, la note à la fin
    mots = [0.35 + (i + 1) / MOTS_DICTÉE for i in range(len(reel.ÉcranDictée.PHRASE.split(" ")))]
    out.append((s0[D] + 0.15, "tic", 1.8))
    out += [(s0[D] + 1.2 * k + 0.2 + 0.1 * i, "souffle", g)
            for k in range(math.ceil((mots[-1] - 0.6) / 1.2)) for i, g in enumerate((0.3, 0.5, 0.6, 0.5, 0.3))]
    out += [(s0[D] + t, "tic", 1.8) for t in mots]
    out.append((s0[D] + mots[-1] + 0.15, "mot_trouve", 0.8))
    out += [(s0[WI] + 0.4 + 0.1 * (i + 1), "tic", 1.8) for i in range(len(MOT))]
    out.append((s0[WI] + TOUCHE, "tic", 1.8))
    out.append((s0[WI] + FICHE, "souffle", 1))
    # le doigt atteint une lettre toutes les douze images, à partir de la sixième
    out += [(s0[J] + i / FPS, "tic", 1.8) for i in (6, 22, 34, 46)] + [(s0[J] + 47 / FPS, "mot_trouve", 1)]
    out += [(s0[J] + MIX + p, "tic", 1.8) for p in PAS_MIX[:3]] + [(s0[J] + MIX + PAS_MIX[3], "mot_trouve", 1)]
    # un mot posé, un autre, le dernier et la phrase est trouvée ; puis on touche un mot
    o = s0[J] + OUER - DÉBUT_OUER / FPS
    out += [(o + i / FPS, "tic", 1.8) for i in (17, 34)] + [(o + 51 / FPS, "mot_trouve_2", 1), (o + 92 / FPS, "tic", 1.8)]
    p = s0[P]
    out += [(p + DECHIRE - 0.15, "coup_sourd", 1.8)]
    out += [(p + 0.15 + 0.2 * i, f"froissement_{i}", 2.4) for i in range(4)]
    out += [(p + DECHIRE + 0.12 * i, f"dechirure_{i}", 2.8) for i in range(7)]
    out += [(p + ENVOL, "rabat", 1.6), (p + ENVOL + 0.1, "eclats", 2), (p + SORT, "montee", 1),
            (p + ECLATE / FPS, "eclats", 2), (p + ECLATE / FPS, "grand_moment", 0.8),
            (p + TOURNE / FPS + 0.15, "retournement", 1), (p + TOURNE / FPS + 0.45, "carillon", 1)]
    # la jauge se remplit
    out += [(p + JAUGE / FPS + 0.1 * i, "souffle", 0.6 + 0.2 * i) for i in range(6)]
    # deux cartes retournées, les lettres une à une, la gagnante, le ramassage
    u = s0[DU]
    out += [(u + q, "retournement", 2) for q in (0.4, 1.5)] + [(u + q, "coup_sourd", 2) for q in (0.98, 2.08)]
    out += [(u + 1.05 + 0.12 * i, "tic", 1.8) for i in range(3)] + [(u + 2.2 + 0.1 * i, "tic", 1.8) for i in range(10)]
    out += [(u + LÈVE, "palier", 1), (u + 5.5, "eventail", 2.4), (u + 5.75, "souffle", 1.6), (u + 6.3, "coup_sourd", 1.6)]
    # le mot trouvé, un cran plus haut à chaque halte ; un souffle par trajet
    out += [(s0[VO] + a + 0.05, n, 1) for (a, _), n in
            zip(BULLES, ("mot_trouve", "mot_trouve_2", "mot_trouve_5", "mot_trouve_7"))]
    out += [(s0[VO] + h[1] + 0.12 * i, "souffle", g) for h in HALTES[:3] for i, g in enumerate((1.2, 2, 2.4, 2, 1.2))]
    out += [(s0[M] + 0.1, "souffle", 1.6), (s0[M] + 0.35, "souffle", 1.6)]
    out += [(s0[M] + q, "tic", 1.8) for q in FOCUS]
    out += [(s0[M] + q + OUVRE + 0.1, "eventail", 2.4) for q in FOCUS]
    out += [(s0[F] + g, f"etoile_{i}", 1) for i, g in enumerate(GESTES)]
    out.append((s0[F] + NOM, "grand_moment", 0.9))
    return out


def bande_son(chemin, durée, gain=3.4):
    piste = np.zeros(int(44100 * durée))
    for t, nom, g in sons():
        w = wave.open(str(V / "sons" / f"{nom}.wav"))
        a = np.frombuffer(w.readframes(w.getnframes()), "<i2") / 32768
        i = int(t * 44100)
        a = a[:len(piste) - i]
        piste[i:i + len(a)] += a * g * gain
    piste = np.clip(piste, -0.95, 0.95)
    with wave.open(chemin, "wb") as w:
        w.setparams((1, 2, 44100, 0, "NONE", ""))
        w.writeframes((piste * 32767).astype("<i2").tobytes())


# ---------------------------------------------------------------- le montage

def image(k):
    """L'image k de la vidéo, fondu d'entrée de scène compris."""
    t, avant = k / FPS, None
    for s in scènes():
        if t < s.duree - 1e-6 or s is scènes()[-1]:
            break
        t, avant = t - s.duree, s
    im = s.rendu(t)
    nf = round(reel.FONDU * FPS)
    i = round(t * FPS)
    if avant and i < nf:
        im = Image.blend(avant.rendu(avant.duree - 1 / FPS), im, (i + 1) / (nf + 1))
    return im


def tranche(arg):
    a, b, sortie = arg
    ff = subprocess.Popen(
        ["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}",
         "-r", str(FPS), "-i", "-", "-c:v", "libx264", "-threads", "1", "-preset", "medium", "-crf", "18",
         "-pix_fmt", "yuv420p", "-profile:v", "high", sortie], stdin=subprocess.PIPE)
    for k in range(a, b):
        ff.stdin.write(image(k).tobytes())
    ff.stdin.close()
    if ff.wait():
        raise RuntimeError(sortie)
    return sortie


def main():
    instants = [a for a in sys.argv[1:] if a not in TEXTES]
    if instants:
        for t in instants:
            image(round(float(t) * FPS)).save(f"promo_{LANGUE}_{float(t):05.2f}.png")
        return
    durée = sum(s.duree for s in scènes())
    n = round(durée * FPS)
    for nom in ("fuedem", "ouerwuert", "sachet", "jauge", "table", "voyage"):
        film(nom)       # une fois pour tous les processus
    with tempfile.TemporaryDirectory() as d:
        pas = 50
        lots = [(a, min(a + pas, n), f"{d}/{a:05d}.mp4") for a in range(0, n, pas)]
        with Pool(os.cpu_count()) as p:
            faits = p.map(tranche, lots, chunksize=1)
        pathlib.Path(d, "l.txt").write_text("".join(f"file '{f}'\n" for f in faits))
        bande_son(f"{d}/s.wav", durée)
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "concat", "-safe", "0", "-i", f"{d}/l.txt",
                        "-i", f"{d}/s.wav", "-c:v", "copy", "-c:a", "aac", "-b:a", "192k", "-ac", "2",
                        "-movflags", "+faststart", str(SORTIE)], check=True)
    print(SORTIE, durée)


if __name__ == "__main__":
    main()
