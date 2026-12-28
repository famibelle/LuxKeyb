"""Maquette animée de la vidéo de promotion : 50 s, 1080x1920, 30 i/s.

Scénario validé le 2026-12-28 : clavier, dictée, Wierderbuch, jeux, pochette,
voyage, magazine. Elle sert à juger du rythme avant de filmer : ses images
sont celles du dépôt (vidéo de présentation, captures de la page Nouveautés),
et deux gestes sont redessinés (le trait de Fuedem, l'inclinaison de la carte). D'où la mention « MAQUETTE ».

La bande-son ne porte que les sons de l'application, rendus par son code
(`sons/`, voir `sons/exporter.sh`), sans musique : chacun ajoute la sienne au
moment de publier.

    python3 promo.py           ->  Letzebuergesch_Clavier_promo_maquette_fr.mp4
    python3 promo.py 12.5 31   ->  des images fixes, à côté, pour contrôler
"""
import functools, math, os, pathlib, subprocess, sys, tempfile, wave
from multiprocessing import Pool

import numpy as np
from PIL import Image, ImageDraw

import reel
from reel import (BLEU, ENCRE, FPS, GRIS, H, V, W, bloc_texte, ease, entrée,
                  fond, icone, police, poser, téléphone)

RACINE = V.parents[2]
SHOTS = RACINE / "docs" / "Screenshots"
MAG = RACINE / "docs" / "magazine"
SORTIE = V / "Letzebuergesch_Clavier_promo_maquette_fr.mp4"
NB = "\u00a0"
SLOGAN = "Vous le parlez.<br>Maintenant, vous l'écrivez."


def mélange(t, a, b):
    """Avancement de t entre a et b, de 0 à 1."""
    return max(0.0, min(1.0, (t - a) / (b - a)))


# ---------------------------------------------------------------- les sources

@functools.lru_cache(None)
def gif(nom):
    im = Image.open(SHOTS / nom)
    images, temps, t = [], [], 0
    for k in range(im.n_frames):
        im.seek(k)
        images.append(im.convert("RGB"))
        temps.append(t)
        t += im.info.get("duration", 0)
    return images, temps


def rang_gif(nom, ms):
    return max(0, int(np.searchsorted(gif(nom)[1], ms, side="right")) - 1)


@functools.lru_cache(None)
def frappe():
    """Les états successifs du clavier, tirés de la vidéo de présentation."""
    x, y, w, h = 994, 92, 768, 896
    brut = subprocess.run(
        ["ffmpeg", "-v", "error", "-ss", "4.4", "-i",
         str(V / "Letzebuergesch_Clavier_presentation_fr.mp4"), "-t", "5.4",
         "-vf", f"crop={w}:{h}:{x}:{y}", "-f", "rawvideo", "-pix_fmt", "rgb24", "-"],
        capture_output=True, check=True).stdout
    f = np.frombuffer(brut, np.uint8).reshape(-1, h, w, 3)
    états, avant = [f[0]], f[0]
    for im in f[1:]:
        if np.abs(im.astype(int) - avant).mean() > 0.35:
            états.append(im)
        elif len(états):
            états[-1] = im      # la dernière image de l'état, la plus nette
        avant = im
    # Entre « Schueberfouer » choisi et le mot suivant, deux états ne montrent
    # que le disque bleu qui s'éteint : on ne garde que ce qui se lit.
    assert len(états) == 27, f"{len(états)} états : la vidéo source a changé"
    del états[24:26]
    return [Image.fromarray(e) for e in états]


# ----------------------------------------------------------------- les scènes

def titre_entier(scène, titre):
    """Redessine le titre avec de la marge : `Écran` coupe les jambages."""
    (_, y), = scène.textes
    c = Image.new("RGBA", (W, 400))
    bas = bloc_texte(ImageDraw.Draw(c), 0, titre, police(76, True), ENCRE, 82)
    scène.textes = [(c.crop((0, 0, W, bas + 24)), y)]
    return scène


class Animé(reel.Écran):
    """Un écran dont l'image est calculée : `f(t)` rend (clé, fabrique)."""

    def __init__(self, titre, f, durée, hauteur=1180, cadre=téléphone):
        self.f, self.memo = f, {}
        super().__init__("", titre, "", [(lambda: f(0)[1](), durée)], hauteur, cadre=cadre)
        titre_entier(self, titre)

    def image(self, t):
        clé, fabrique = self.f(t)
        return self.memo.setdefault(clé, fabrique), t


# 2. Les suggestions. Une touche toutes les 0,17 s, puis on laisse lire.
def temps_frappe():
    n = len(frappe())
    ts, t = [0.0], 0.6
    for i in range(1, n):
        ts.append(t)
        # n-3 : « schueb » écrit et « Schueberfouer » proposé ; n-2 : choisi
        t += {n - 3: 1.2, n - 2: 1.3}.get(i, 0.17)
    return ts


def f_frappe(t):
    i = int(np.searchsorted(temps_frappe(), t, side="right")) - 1
    return i, lambda: frappe()[i]


# 4. Le Wierderbuch : les écrans de l'application, dessinés par son propre code
# (`CapturePromoWierderbuchTest`), une image par lettre puis la fiche entière.
MOT = "gromperekich"
TOUCHE, FICHE = 1.95, 2.15
WB = V / "promo_wierderbuch"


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


# 5. Les jeux : Fuedem, puis Wuertmix.
NŒUDS = [(367, 627), (160, 747), (264, 806), (367, 747)]        # S, A, N, D
CASES = [173, 220, 266, 313]
PAS_FUEDEM = [0.7, 1.15, 1.6, 2.05]
POSÉ = 2.6


def f_jeux(t):
    if t >= 4:
        # « Büroen » : les lettres se posent, puis le combo passe à ×2
        u = t - 4
        ms = 4180 + 860 * mélange(u, 0.2, 1.7) if u < 1.7 else 5040 + (u - 1.7) * 600
        i = rang_gif("lux_wuertmix_7140.gif", ms)

        def dessine():
            src = gif("lux_wuertmix_7140.gif")[0][i]
            im = Image.new("RGB", (360, 642), src.getpixel((2, 568)))
            im.paste(src, (0, 24))
            return im
        return ("mix", i), dessine

    k = sum(t >= p for p in PAS_FUEDEM)
    trait = mélange(t, PAS_FUEDEM[k - 1], PAS_FUEDEM[k]) if 0 < k < 4 else 0
    posé = t >= POSÉ

    def dessine():
        src = Image.open(SHOTS / "lux_fuedem_7700.png").convert("RGB")
        vide, plein = src.crop((0, 0, 504, 1048)), src.crop((504, 0, 1008, 1048))
        im = vide.copy()
        if not posé and k:
            m = Image.new("L", im.size, 0)
            d = ImageDraw.Draw(m)
            for x, y in NŒUDS[:k]:
                d.ellipse((x - 38, y - 38, x + 38, y + 38), fill=255)
            pts = list(NŒUDS[:k])
            if trait:
                (x0, y0), (x1, y1) = NŒUDS[k - 1], NŒUDS[k]
                pts.append((x0 + (x1 - x0) * trait, y0 + (y1 - y0) * trait))
            if len(pts) > 1:
                d.line(pts, fill=255, width=26)
            im.paste(plein, (0, 0), m)
            if k == 4:
                im.paste(plein.crop((140, 430, 390, 500)), (140, 430))
            else:
                d = ImageDraw.Draw(im)
                d.rectangle((140, 436, 390, 496), fill=im.getpixel((60, 466)))
                f = police(34, True)
                l = f.getlength("SAND"[:k])
                d.rounded_rectangle((264 - l / 2 - 20, 439, 264 + l / 2 + 20, 493), 22, fill=(69, 90, 100))
                d.text((264 - l / 2, 446), "SAND"[:k], font=f, fill="white")
        if posé:
            d = ImageDraw.Draw(im)
            for x, lettre in zip(CASES, "SAND"):
                d.rounded_rectangle((x, 303, x + 42, 353), 7, fill=(125, 160, 128))
                d.rounded_rectangle((x, 303, x + 42, 349), 7, fill=(200, 230, 201))
                f = police(34, True)
                d.text((x + 21 - f.getlength(lettre) / 2, 308), lettre, font=f, fill=ENCRE)
        return im.crop((24, 24, 504, 880))
    return ("fuedem", k, round(trait, 2), posé), dessine


# 6. La pochette : (instant de la scène, instant du GIF), le GIF est resserré.
SACHET = "lux_sachet_7500.gif"
RYTHME = [(0, 0), (0.9, 2160), (1.2, 2760), (2.3, 3320), (2.7, 3560), (3.2, 4100)]
DEMI_TOUR = 3.4
NUIT = (16, 20, 20)


def incline(im, ax, ay):
    """Une carte penchée : perspective légère, ax et ay de -1 à 1."""
    w, h = im.size
    kx, ky = 0.045 * ax, 0.03 * ay
    dst = [(w * max(0, ky), h * max(0, kx)), (w * (1 - max(0, ky)), h * max(0, -kx)),
           (w * (1 - max(0, -ky)), h * (1 - max(0, -kx))), (w * max(0, -ky), h * (1 - max(0, kx)))]
    src = [(0, 0), (w, 0), (w, h), (0, h)]
    A, B = [], []
    for (x, y), (u, v) in zip(dst, src):
        A += [[x, y, 1, 0, 0, 0, -u * x, -u * y], [0, 0, 0, x, y, 1, -v * x, -v * y]]
        B += [u, v]
    c = np.linalg.solve(np.array(A, float), np.array(B, float))
    return im.transform((w, h), Image.PERSPECTIVE, c, Image.BICUBIC, fillcolor=NUIT)


def f_pochette(t):
    if t < DEMI_TOUR:
        ms = np.interp(t, *zip(*RYTHME))
        i = rang_gif(SACHET, ms)

        def dessine():
            im = Image.new("RGB", (360, 640), NUIT)
            im.paste(gif(SACHET)[0][i], (0, 20))
            return im.resize((720, 1280), Image.LANCZOS)
        return ("sachet", i), dessine

    u = t - DEMI_TOUR

    def dessine():
        im = Image.new("RGB", (720, 1280), NUIT)
        tour = mélange(u, 0, 0.5)
        if tour < 0.5:
            c = gif(SACHET)[0][-1].crop((78, 32, 292, 350)).resize((428, 636), Image.LANCZOS)
        else:
            images, _ = gif("lux_premiere_tres_rare.gif")
            i = min(48 + int(max(0, u - 0.5) * 12), len(images) - 1)
            c = images[i].crop((20, 158, 400, 680)).resize((640, 879), Image.LANCZOS)
        # le dos grandit pendant le demi-tour pour finir à la taille de la face
        if tour < 0.5:
            k = 1 + 0.5 * tour * 2
            c = c.resize((round(c.width * k), round(c.height * k)), Image.LANCZOS)
        else:
            v = max(0, u - 0.6)
            c = incline(c, math.sin(v * 3.0) * ease(v / 0.6), math.sin(v * 2.1 + 0.4) * ease(v / 0.6))
        sx = max(0.03, abs(math.cos(math.pi * ease(tour)) if tour < 1 else 1))
        c = c.resize((max(4, round(c.width * sx)), c.height), Image.BILINEAR)
        im.paste(c, ((720 - c.width) // 2, 230 + (879 - c.height) // 2 if tour >= 0.5 else 230))
        return im
    return ("carte", round(u, 3)), dessine


# 7. Le voyage : quatre saisons fondues, pendant qu'on remonte le sentier.
def f_voyage(t):
    @functools.lru_cache(None)
    def saisons():
        s = Image.open(SHOTS / "lux_chemin_saisons_7830.webp").convert("RGB")
        return [s.crop((x, y, x + 484, y + 680)) for y in (4, 692) for x in (4, 492)]

    def dessine():
        s = saisons()
        im = s[0]
        for i in (1, 2, 3):
            a = mélange(t, i - 0.35, i + 0.1)
            if a > 0:
                im = Image.blend(im, s[i], a)
        y = 120 * (1 - mélange(t, 0, 4))
        return im.resize((968, 1360), Image.LANCZOS).crop((0, round(2 * y), 968, round(2 * y) + 1120))
    return round(t, 3), dessine


# 8. Le magazine : les quatre couvertures, puis une page qui se tourne.
OUVRE, TOURNE = 2.1, 3.0


class Magazine(Animé):
    def __init__(self, durée):
        super().__init__("Chaque mois,\nun magazine gratuit, pour\nles petits et les grands",
                         lambda t: (0, lambda: Image.new("RGB", (800, 1130))), durée)
        self.couv = {}

    @staticmethod
    def feuille(im, largeur):
        im = im.convert("RGB").resize((largeur, round(im.height * largeur / im.width)), Image.LANCZOS)
        out = Image.new("RGBA", (im.width + 40, im.height + 40), (0, 0, 0, 0))
        d = ImageDraw.Draw(out)
        for k in range(10):
            d.rounded_rectangle((20 - k, 24 - k, 20 + im.width + k, 26 + im.height + k), 8 + k, outline=(*ENCRE, 40 - 4 * k))
        out.paste(im, (20, 20))
        return out

    def rendu(self, t):
        im = fond().convert("RGBA")
        poser(im, reel.calque_entete(), (0, 0), 1)
        for i, (c, y) in enumerate(self.textes):
            a, dy = entrée(c, t, 0.08 * i)
            poser(im, c, (0, y + dy), a)
        if not self.couv:
            for n in ("b1-n01", "a2-n01", "a1-n01", "n01"):
                self.couv[n] = self.feuille(Image.open(MAG / f"wuertschatz-{n}.jpg"), 500)
            self.une = self.feuille(Image.open(MAG / "wuertschatz-n01.jpg"), 760)
            self.page = self.feuille(Image.open(MAG / "pages" / "n01" / "03.webp"), 760)
        cy = (self.y_tel + reel.BAS) // 2
        o = ease(mélange(t, OUVRE, OUVRE + 0.5))
        # les trois autres séries, en éventail derrière celle des enfants
        for i, (n, angle, dx, y) in enumerate((("b1-n01", 12, -190, 10), ("a2-n01", -12, 190, 10),
                                              ("a1-n01", 5, -75, -25), ("n01", -3, 40, 45))):
            a = ease((t - 0.25 - 0.18 * i) / 0.45)
            if a <= 0 or (n == "n01" and o > 0):
                continue
            c = self.couv[n].rotate(angle * a, Image.BICUBIC, expand=True)
            poser(im, c, (round(W / 2 + dx * a - c.width / 2), round(cy + y + (1 - a) * 120 - c.height / 2)), a * (1 - o))
        if o > 0:
            k = 540 / 800 + (1 - 540 / 800) * o
            x0, y0 = W / 2 + 40 * (1 - o), cy + 45 * (1 - o)
            tour = mélange(t, TOURNE, TOURNE + 0.6)
            if tour > 0:
                p = self.page
                im.alpha_composite(p, (round(x0 - p.width / 2), round(y0 - p.height / 2)))
            if tour < 1:
                c = self.une.resize((round(self.une.width * k), round(self.une.height * k)), Image.LANCZOS)
                c = c.rotate(-3 * (1 - o), Image.BICUBIC, expand=True)
                g, h = round(x0 - c.width / 2), round(y0 - c.height / 2)
                if tour:       # la couverture pivote sur sa reliure, à gauche
                    c = c.resize((max(2, round(c.width * math.cos(tour * math.pi / 2))), c.height), Image.BILINEAR)
                im.alpha_composite(c, (g, h))
        return im.convert("RGB")


# 9. La fin.
GESTES, NOM = (0.25, 0.8, 1.35), 2.0


class Fin:
    def __init__(self, durée):
        self.duree = durée
        b = Image.open(V / "badge_google_play_fr.png").convert("RGBA")
        badge = b.resize((720, round(b.height * 720 / b.width)), Image.LANCZOS)
        def bloc(texte, f, coul, il, l=940):
            c = Image.new("RGBA", (W, 500))
            return c.crop((0, 0, W, bloc_texte(ImageDraw.Draw(c), 0, texte, f, coul, il, centre=True, largeur=l)))
        # (calque, espace dessous, instant d'arrivée) : les trois gestes un par
        # un, chacun sur sa note, puis le nom et le badge.
        gestes = [bloc(g, police(112, True), ENCRE, 132) for g in ("Écrivez-le.", "Parlez-le.", "Jouez avec.")]
        self.calques = [
            *((c, 0 if i < 2 else 80, GESTES[i]) for i, c in enumerate(gestes)),
            (icone(170), 30, NOM), (bloc("De Lëtzebuerger Clavier", police(66, True), ENCRE, 76), 44, NOM + 0.1),
            (bloc("Gratuit sur Google" + NB + "Play", police(56, True), BLEU, 66), 30, NOM + 0.2),
            (badge, 0, NOM + 0.3)]

    def rendu(self, t):
        im = fond().convert("RGBA")
        y = 150 + (reel.BAS - 150 - sum(c.height + g for c, g, _ in self.calques)) // 2
        for c, g, quand in self.calques:
            a, dy = entrée(c, t, quand)
            poser(im, c, ((W - c.width) // 2, y + dy), a)
            y += c.height + g
        return im.convert("RGB")


@functools.lru_cache(None)
def scènes():
    états = frappe()
    reel.TEXTES = {"fr": {"slogan": SLOGAN, "nom": ""}}
    with tempfile.NamedTemporaryFile(suffix=".png") as tmp:
        états[-3].save(tmp.name)
        reel.image_accroche, reel.CLAVIER = (lambda: tmp.name), (0, 0, *états[0].size)
        accroche = reel.Accroche(3, "fr")
    titre = "Parlez, il écrit\nen luxembourgeois"
    dictée = titre_entier(reel.ÉcranDictée("", titre, "", 6), titre)
    dictée.MOTS_PAR_S = 2.6
    return [accroche,
            Animé("Il vous souffle les mots", f_frappe, 8),
            dictée,
            Animé(f"Un mot vous échappe{NB}?\nIl le traduit", f_wierderbuch, 5),
            Animé("Apprendre en jouant,\nà tout âge", f_jeux, 8),
            Animé("Chaque mot gagné\ndevient une carte", f_pochette, 6),
            Animé("Votre voyage\nà travers le Luxembourg", f_voyage, 4),
            Magazine(5), Fin(5)]


# -------------------------------------------------------------- la bande-son

def sons():
    """(instant, son, gain). Les sons viennent tous de l'appli ; les gestes les
    plus discrets (lettres, plastique) sont remontés pour passer sous une
    musique. Les touches du clavier empruntent le tic des jeux : leur vrai
    clic appartient à Android."""
    d = [s.duree for s in scènes()]
    s0 = [sum(d[:i]) for i in range(len(d))]
    ts, n = temps_frappe(), len(frappe())
    out = [(s0[1] + t, "tic", 1.8) for t in ts[1:]]
    out.append((s0[1] + ts[n - 2], "mot_trouve", 0.8))
    out.append((s0[2] + 0.35, "tic", 1.8))
    out += [(s0[3] + 0.4 + 0.1 * (i + 1), "tic", 1.8) for i in range(len(MOT))]
    out.append((s0[3] + TOUCHE, "tic", 1.8))
    out.append((s0[3] + FICHE, "souffle", 1))
    out += [(s0[4] + p, "tic", 1.8) for p in PAS_FUEDEM] + [(s0[4] + POSÉ, "mot_trouve", 1)]
    # Wuertmix : une lettre par image du GIF, puis le combo ×2, un palier
    vu = None
    for k in range(int(1.7 * FPS)):
        i = f_jeux(4 + k / FPS)[0][1]
        if vu is not None and i != vu:
            out.append((s0[4] + 4 + k / FPS, "tic", 1.8))
        vu = i
    out.append((s0[4] + 5.7, "palier", 1))
    p = s0[5]
    out += [(p + 0.9, "coup_sourd", 1.8)]
    out += [(p + 0.15 + 0.2 * i, f"froissement_{i}", 2.4) for i in range(4)]
    out += [(p + 1.2 + 0.165 * i, f"dechirure_{i}", 2.8) for i in range(7)]
    out += [(p + 2.3, "rabat", 1.6), (p + 2.4, "eclats", 2), (p + DEMI_TOUR, "retournement", 1),
            (p + 2.75, "montee", 1), (p + DEMI_TOUR + 0.35, "carillon", 1)]
    out += [(s0[6] + 0.65 + i, f"etoile_{i}", 1) for i in range(3)] + [(s0[6] + 3.35, "palier", 0.8)]
    out += [(s0[7] + 0.3, "eventail", 1.4), (s0[7] + OUVRE, "tic", 1.8), (s0[7] + TOURNE, "souffle", 1.6)]
    out += [(s0[8] + g, f"etoile_{i}", 1) for i, g in enumerate(GESTES)]
    out.append((s0[8] + NOM, "grand_moment", 0.9))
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
    d = ImageDraw.Draw(im)
    f = police(30, True)
    l = f.getlength("MAQUETTE")
    d.rounded_rectangle((W - 80 - l - 36, 62, W - 80, 110), 24, outline=GRIS, width=2)
    d.text((W - 80 - l - 18, 69), "MAQUETTE", font=f, fill=GRIS)
    return im


def tranche(arg):
    a, b, sortie = arg
    ff = subprocess.Popen(
        ["ffmpeg", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}",
         "-r", str(FPS), "-i", "-", "-c:v", "libx264", "-threads", "1", "-preset", "medium", "-crf", "20",
         "-pix_fmt", "yuv420p", "-profile:v", "high", sortie], stdin=subprocess.PIPE)
    for k in range(a, b):
        ff.stdin.write(image(k).tobytes())
    ff.stdin.close()
    if ff.wait():
        raise RuntimeError(sortie)
    return sortie


def main():
    if len(sys.argv) > 1:
        for t in sys.argv[1:]:
            image(round(float(t) * FPS)).save(f"promo_{float(t):05.2f}.png")
        return
    durée = sum(s.duree for s in scènes())
    n = round(durée * FPS)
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
