"""Rejoue, sur l'émulateur, les séquences de captures de la vidéo de présentation.

Chaque séquence est un dossier de PNG pleine taille plus un `log.json` qui dit,
pour chaque image, où l'appui a eu lieu (le disque bleu de `compose.py`).

    python3 sequences.py frappe              # clavier seul, commun aux langues
    python3 sequences.py accents             #   "
    python3 sequences.py wb --langue fr      # écran entier, une par langue
    python3 sequences.py jeux --langue fr
    python3 sequences.py carnet --langue fr

Les deux premières se tournent dans Messages : le recadrage de la scène ne
garde que le champ de saisie, la barre de suggestions et le clavier, si bien
que la langue de l'application n'y paraît pas. Les trois autres sont des
écrans entiers de l'application, donc propres à chaque langue.

Les touches sont repérées par `uiautomator dump --windows`, jamais codées en
dur : la disposition par défaut a changé une fois (29.5.0, Suisse allemand) et
les coordonnées écrites à la main ne l'avaient pas suivi.
"""
import argparse
import json
import pathlib
import re
import subprocess
import time

V = pathlib.Path(__file__).parent
PAQUET = "com.potomitan.luxkeyboard"
ACTIVITE = f"{PAQUET}/com.example.kreyolkeyboard.SettingsActivity"
CLAVIER = f"{PAQUET}/com.example.kreyolkeyboard.KreyolInputMethodServiceRefactored"
SMS = "sms:+352691000000"


def adb(*a, muet=True):
    return subprocess.run(["adb", "-s", "emulator-5554", *a], check=True,
                          capture_output=muet, text=True)


def shell(*a):
    return adb("shell", *a).stdout


def dors(s):
    shell("sleep", str(s))


def premier_plan():
    return re.search(r"mCurrentFocus=.*?([\w.]+)/", shell("dumpsys", "window", "|", "grep", "mCurrentFocus") or "")


class Sequence:
    def __init__(self, nom):
        self.dir = V / nom
        self.dir.mkdir(exist_ok=True)
        for vieux in self.dir.glob("*.png"):
            vieux.unlink()
        self.n = 0
        self.log = []

    def snap(self, tap=None, attente=0.0):
        if attente:
            time.sleep(attente)
        p = self.dir / f"{self.n:03d}.png"
        with open(p, "wb") as f:
            subprocess.run(["adb", "-s", "emulator-5554", "exec-out", "screencap", "-p"],
                           stdout=f, check=True)
        self.log.append({"img": str(p), "tap": tap, "hold": False})
        self.n += 1

    def tap(self, x, y, attente=0.6):
        adb("shell", "input", "tap", str(x), str(y))
        self.snap(tap=[x, y], attente=attente)

    def appui_long(self, x, y, duree=700, attente=0.6):
        adb("shell", "input", "swipe", str(x), str(y), str(x), str(y), str(duree))
        self.snap(tap=[x, y], attente=attente)

    def sauve(self):
        (self.dir / "log.json").write_text(json.dumps(self.log, indent=1))
        print(f"{self.dir.name} : {self.n} images")


def touches():
    """La position de chaque touche affichée, lue dans la fenêtre du clavier."""
    adb("shell", "uiautomator", "dump", "--windows", "/sdcard/w.xml")
    xml = shell("cat", "/sdcard/w.xml")
    pos = {}
    for m in re.finditer(r"<node [^>]*>", xml):
        n = m.group(0)
        t = re.search(r' text="([^"]*)"', n)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
        if not t or not b or not t.group(1):
            continue
        x0, y0, x1, y1 = map(int, b.groups())
        if y0 > 1700:  # la fenêtre du clavier
            cle = t.group(1)
            # la casse affichée suit la majuscule automatique : on range sur
            # la majuscule, et la séquence demande la touche sans s'en soucier
            pos.setdefault(cle.upper() if len(cle) == 1 else cle, ((x0 + x1) // 2, (y0 + y1) // 2))
    return pos


def puce(motif):
    """Le centre de la puce de suggestion dont le texte correspond."""
    adb("shell", "uiautomator", "dump", "--windows", "/sdcard/w.xml")
    xml = shell("cat", "/sdcard/w.xml")
    for m in re.finditer(r"<node [^>]*>", xml):
        n = m.group(0)
        t = re.search(r' text="([^"]*)"', n)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
        if not t or not b:
            continue
        if re.fullmatch(motif, t.group(1)):
            x0, y0, x1, y1 = map(int, b.groups())
            if 1600 < y0 < 1800:
                return (x0 + x1) // 2, (y0 + y1) // 2
    return None


MESSAGES = "com.google.android.apps.messaging"
CHAMP = (466, 2266)  # le champ de saisie, en bas de la conversation


def ouvrir_messages():
    """Ouvre la conversation de démonstration, champ vide et clavier levé.

    Messages garde un brouillon d'une séance à l'autre, et la séquence
    écrivait devant ce reste (« Ech huSchueberfouer » au milieu de la frappe,
    vu le 2026-12-06) : la dernière image avait l'air juste par accident. On
    vide donc, et on vérifie. `pm clear` serait plus net mais lui retire son
    rôle d'application SMS par défaut, et l'intention n'ouvre plus rien."""
    adb("shell", "am", "force-stop", MESSAGES)
    adb("shell", "am", "start", "-a", "android.intent.action.SENDTO", "-d", SMS)
    dors(8)
    adb("shell", "ime", "set", CLAVIER)
    reveiller_clavier()
    vider_champ()
    reveiller_clavier()


def reveiller_clavier():
    """Touche le champ jusqu'à ce que la fenêtre du clavier soit là."""
    for _ in range(4):
        adb("shell", "input", "tap", *map(str, CHAMP))
        dors(4)
        if touches():
            return
    print("le clavier ne se lève pas")


def texte_du_champ():
    """Ce que contient le champ de saisie de Messages, vu par uiautomator."""
    adb("shell", "uiautomator", "dump", "/sdcard/a.xml")
    xml = shell("cat", "/sdcard/a.xml")
    for m in re.finditer(r"<node [^>]*>", xml):
        n = m.group(0)
        if 'class="android.widget.EditText"' in n:
            t = re.search(r' text="([^"]*)"', n)
            return t.group(1) if t else ""
    return ""


def vider_champ(k=80, essais=4):
    """Vide le champ, et le vérifie.

    Messages garde un brouillon d'une séance à l'autre : sans ce contrôle, la
    séquence écrit devant un reste (« Ech huSchueberfouer » au milieu de la
    frappe, vu le 2026-12-06), et la dernière image a l'air juste par
    accident. On place le curseur en fin de texte avant d'effacer, le toucher
    qui donne le focus le posant où il tombe."""
    avant = None
    for _ in range(essais):
        adb("shell", "input", "keyevent", "123")  # fin de ligne
        for _ in range(k):
            adb("shell", "input", "keyevent", "67")
        reste = texte_du_champ().strip()
        # champ vide, uiautomator rend l'invite (« Message ») comme texte :
        # on s'arrête quand le contenu ne diminue plus
        if not reste or reste == avant:
            return
        avant = reste
        print("champ non vide, on recommence :", reste[:40])
    print("le champ refuse de se vider :", texte_du_champ()[:60])


# ---------------------------------------------------------------- séquences

def seq_frappe():
    """« Ech hunn op der schue » puis la puce, puis l'espace et la suite devinée."""
    ouvrir_messages()
    T = touches()
    s = Sequence("frappe")
    s.snap()
    for c in "ech hunn op der schueb":
        if c == " ":
            s.tap(*T["LuxKeyb™"], attente=0.5)
        else:
            s.tap(*T[c.upper()], attente=0.45)
    p = puce("Schueberfouer")
    if p:
        s.tap(*p, attente=1.0)
    else:
        print("puce Schueberfouer introuvable")
    s.tap(*T["LuxKeyb™"], attente=1.2)
    # la barre propose alors la suite : on en touche une, pour montrer que le
    # mot deviné se pose d'un doigt
    suite = puce(r"[A-Za-zÀ-ÿ'’]+")
    if suite:
        s.tap(*suite, attente=1.2)
    s.snap(attente=0.8)
    s.sauve()


def seq_accents():
    """« Lëtzebuergesch » à la touche Ë, puis l'appui long sur « e ».

    Le mot est écrit en entier plutôt qu'une suite de voyelles accentuées :
    les cinq touches dédiées (é ä ë ö ü) se voient sur le clavier à chaque
    image, et une vidéo de vitrine n'a pas à montrer « fréëüöä »."""
    ouvrir_messages()
    T = touches()
    s = Sequence("accents")
    s.snap()
    for c in "lëtzebuergesch":
        s.tap(*T[c.upper()], attente=0.34)
    s.appui_long(*T["E"], attente=1.0)
    s.snap(attente=0.9)
    s.sauve()


def ouvrir_app(langue):
    # le clavier d'abord : l'onglet Haut se construit à l'ouverture, et s'il
    # voit un autre clavier par défaut il pose le bandeau « Revenir au clavier
    # luxembourgeois » en tête de l'écran
    adb("shell", "cmd", "locale", "set-app-locales", PAQUET, "--locales", langue)
    adb("shell", "am", "force-stop", PAQUET)
    dors(2)
    # l'arrêt forcé rend le clavier par défaut à Gboard : on le reprend avant
    # d'ouvrir, sinon l'onglet Haut se construit avec le bandeau « Revenir au
    # clavier luxembourgeois » en tête
    adb("shell", "ime", "set", CLAVIER)
    adb("shell", "am", "start", "-W", "-n", ACTIVITE)
    dors(14)


ONGLETS = {"haut": (135, 395), "spiller": (405, 395),
           "wierderbuch": (675, 395), "stats": (945, 395)}


def noeud(motif, classe=None):
    """Le centre du premier nœud de la fenêtre de l'application qui correspond."""
    adb("shell", "uiautomator", "dump", "/sdcard/a.xml")
    xml = shell("cat", "/sdcard/a.xml")
    for m in re.finditer(r"<node [^>]*>", xml):
        n = m.group(0)
        if classe and f'class="{classe}"' not in n:
            continue
        t = re.search(r' text="([^"]*)"', n)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
        if not b or (motif and not (t and re.fullmatch(motif, t.group(1)))):
            continue
        x0, y0, x1, y1 = map(int, b.groups())
        return (x0 + x1) // 2, (y0 + y1) // 2
    return None


def seq_wb(langue):
    """Wierderbuch : on tape le mot, la liste se resserre, la fiche s'ouvre."""
    ouvrir_app(langue)
    adb("shell", "input", "tap", *map(str, ONGLETS["wierderbuch"]))
    dors(4)
    champ = noeud(None, "android.widget.EditText")
    s = Sequence(f"wb_{langue}")
    s.snap()
    s.tap(*champ, attente=2.0)
    T = touches()
    for c in "gromperekich":
        s.tap(*T[c.upper()], attente=0.4)
    dors(2)
    s.snap(attente=0.8)
    ligne = noeud(r"Gromperekichelchen")
    if ligne:
        s.tap(*ligne, attente=1.6)
    else:
        print("ligne Gromperekichelchen introuvable")
    s.snap(attente=1.0)
    s.sauve()


JEUX = {"wuertriet": (804, 1864), "kraizwuert": (274, 2384),
        "wuertsich": (804, 1520), "wuertmix": (274, 1864)}
# « ‹ Tous les jeux », en tête de chaque jeu ; sa position ne bouge pas
# avec la langue, son libellé si
RETOUR_JEUX = (168, 546)


def seq_jeux(langue):
    """Trois jeux depuis l'onglet Spiller, dont deux essais à Wuertriet.

    Les trois tiennent dans la première page de la grille des jeux : aller
    chercher Kräizwuert demanderait un défilement, et un défilement filmé
    image par image ne ressemble à rien."""
    ouvrir_app(langue)
    s = Sequence(f"jeux_{langue}")
    s.snap()
    s.tap(*ONGLETS["spiller"], attente=2.5)

    s.tap(*JEUX["wuertsich"], attente=3.0)
    s.snap(attente=1.2)
    s.tap(*RETOUR_JEUX, attente=2.5)

    s.tap(*JEUX["wuertriet"], attente=3.0)
    champ = noeud(None, "android.widget.EditText")
    for mot in ("moien", "kaffi"):
        if not champ:
            break
        adb("shell", "input", "tap", *map(str, champ))
        dors(1)
        adb("shell", "input", "text", mot)
        s.snap(tap=list(champ), attente=0.8)
        valider = noeud(None, "android.widget.Button")
        if valider:
            s.tap(*valider, attente=1.6)
        adb("shell", "input", "keyevent", "4")
        dors(1)
    s.snap(attente=1.0)
    s.tap(*RETOUR_JEUX, attente=2.5)

    s.tap(*JEUX["wuertmix"], attente=3.0)
    s.snap(attente=1.4)
    s.sauve()


def seq_carnet(langue):
    """Le carnet : la grille des cartes, puis une carte qui s'ouvre."""
    ouvrir_app(langue)
    s = Sequence(f"carnet_{langue}")
    s.snap()
    s.tap(*ONGLETS["spiller"], attente=2.5)
    s.tap(916, 1142, attente=3.5)      # « Ouvrir » de la carte Mäi Carnet
    s.snap(attente=1.0)
    # une vignette : la carte se retourne et s'ouvre. L'émulateur met une
    # demi-seconde par capture, le retournement lui échappe : on garde l'avant
    # et l'après, et c'est `compose.py` qui donne le temps à la carte ouverte
    s.tap(270, 1100, attente=0.6)
    s.snap(attente=0.8)
    s.snap(attente=1.8)
    s.sauve()


SEQUENCES = {"frappe": seq_frappe, "accents": seq_accents,
             "wb": seq_wb, "jeux": seq_jeux, "carnet": seq_carnet}
PAR_LANGUE = {"wb", "jeux", "carnet"}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("sequence", choices=sorted(SEQUENCES))
    ap.add_argument("--langue", default="fr", choices=("fr", "lb", "de", "en", "pt"))
    a = ap.parse_args()
    if a.sequence in PAR_LANGUE:
        SEQUENCES[a.sequence](a.langue)
    else:
        SEQUENCES[a.sequence]()


if __name__ == "__main__":
    main()
