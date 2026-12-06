"""Refait les trois visuels hors Console du carnet sur la tablette.

    19-boite-de-leitner-eventail.png   l'éventail d'un casier de la boîte
    22-carnet-album.png                l'album, deux pages de cartes
    23-carnet-carte-artist.png         la carte Artist ouverte sur l'album

Les trois dataient du 16 octobre 2026 : cartes pastel d'avant la gouache, et
l'ancien nom dans la barre de l'application. Un par langue, cinq langues.

Deux attentes longues, et elles sont nécessaires : l'album peint ses paysages
après coup, et une capture prise trop tôt montre des silhouettes sur un
dégradé. Le tri se repère au texte « A → Z », identique dans les cinq langues,
et « Récent » est la puce juste à sa gauche : son libellé, lui, se traduit.
"""
import pathlib, re, subprocess, sys, time

DEST = pathlib.Path("/home/medhi/SourceCode/LuxKeyb/LuxKeybPlayStore/graphics/captures-emulateur-tablette")
PAQUET = "com.potomitan.luxkeyboard"
ACTIVITE = f"{PAQUET}/com.example.kreyolkeyboard.SettingsActivity"
CLAVIER = f"{PAQUET}/com.example.kreyolkeyboard.KreyolInputMethodServiceRefactored"
DOSSIER = {"fr": "fr-FR", "lb": "lb", "de": "de-DE", "en": "en-US", "pt": "pt-PT"}

RAIL_SPILLER = (104, 460)     # le rail de gauche ; « Spiller » ne se traduit pas
OUVRIR_CARNET = (2450, 524)   # la puce « Ouvrir › », alignée à droite du bandeau
PREMIERE_CARTE = (228, 763)   # première vignette de l'album, Artist en tri A → Z
JEU_LEITNER = (512, 800)      # première carte de la grille des jeux
CASIER_3_JOURS = (763, 814)   # le deuxième casier, celui de l'ancien visuel
PEINTURE = 45                 # le temps que l'album met à peindre ses paysages


def adb(*a):
    return subprocess.run(["adb", "-s", "emulator-5554", *a],
                          check=True, capture_output=True, text=True).stdout


def tap(x, y, attente=3):
    adb("shell", "input", "tap", str(x), str(y))
    time.sleep(attente)


def noeuds():
    adb("shell", "uiautomator", "dump", "/sdcard/a.xml")
    xml = adb("shell", "cat", "/sdcard/a.xml")
    out = []
    for m in re.finditer(r"<node [^>]*>", xml):
        n = m.group(0)
        t = re.search(r' text="([^"]*)"', n)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
        if t and b and t.group(1):
            out.append((t.group(1), tuple(map(int, b.groups()))))
    return out


def puces_de_tri(essais=6):
    """(« Récent », « A → Z ») : la seconde se lit, la première est à sa gauche.

    On réessaie : l'album s'ouvre en fondu, et un dump pris pendant
    l'animation ne rend pas encore la rangée des tris."""
    for _ in range(essais):
        ns = noeuds()
        az = next((b for t, b in ns if t == "A → Z"), None)
        if az:
            break
        time.sleep(3)
    else:
        return None, None
    rangee = sorted((b for t, b in ns if abs(b[1] - az[1]) < 20), key=lambda b: b[0])
    centre = lambda b: ((b[0] + b[2]) // 2, (b[1] + b[3]) // 2)
    return centre(rangee[0]), centre(az)


def capture(langue, nom):
    chemin = DEST / DOSSIER[langue] / nom
    with open(chemin, "wb") as f:
        subprocess.run(["adb", "-s", "emulator-5554", "exec-out", "screencap", "-p"],
                       stdout=f, check=True)
    print(f"  {chemin.relative_to(DEST)}  {chemin.stat().st_size} octets")


def une(langue):
    print(langue)
    adb("shell", "cmd", "locale", "set-app-locales", PAQUET, "--locales", langue)
    adb("shell", "am", "force-stop", PAQUET)
    time.sleep(2)
    adb("shell", "ime", "set", CLAVIER)
    adb("shell", "am", "start", "-W", "-n", ACTIVITE)
    time.sleep(16)

    tap(*RAIL_SPILLER, attente=4)
    tap(*OUVRIR_CARNET, attente=10)
    recent, az = puces_de_tri()
    if not az:
        print("  puces de tri introuvables"); return
    tap(*recent, attente=4)
    time.sleep(PEINTURE)
    capture(langue, "22-carnet-album.png")

    tap(*az, attente=4)
    time.sleep(PEINTURE)
    tap(*PREMIERE_CARTE, attente=8)
    time.sleep(10)
    capture(langue, "23-carnet-carte-artist.png")

    adb("shell", "input", "keyevent", "4")
    time.sleep(2)
    adb("shell", "input", "keyevent", "4")
    time.sleep(4)
    tap(*JEU_LEITNER, attente=10)
    tap(*CASIER_3_JOURS, attente=7)
    capture(langue, "19-boite-de-leitner-eventail.png")


for l in sys.argv[1:] or ["fr", "lb", "de", "en", "pt"]:
    une(l)
