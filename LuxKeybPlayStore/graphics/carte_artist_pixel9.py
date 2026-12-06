"""Capture 07-carnet-carte-artist.png (capture Play 3) dans les cinq langues.

Le pendant téléphone de `tablette_carnet.py`, qui refait les trois visuels
tablette du carnet. Refait le 6 décembre 2026 (42.1.1) : la capture datait du
31 octobre, cartes pastel d'avant la gouache et « 39 mots » dans l'entête.

Mäi Carnet, tri « A → Z » (la carte Artist est alors la première vignette,
quelle que soit la langue), carte ouverte. Les deux repères sont lus dans le
dump plutôt que codés en dur : la puce « A → Z » est poussée par la largeur de
« Récent », qui se traduit.
"""
import pathlib, re, subprocess, sys, time

DEST = pathlib.Path("/home/medhi/SourceCode/LuxKeyb/LuxKeybPlayStore/graphics/captures-emulateur-pixel9")
PAQUET = "com.potomitan.luxkeyboard"
ACTIVITE = f"{PAQUET}/com.example.kreyolkeyboard.SettingsActivity"
CLAVIER = f"{PAQUET}/com.example.kreyolkeyboard.KreyolInputMethodServiceRefactored"
DOSSIER = {"fr": "fr-FR", "lb": "lb", "de": "de-DE", "en": "en-US", "pt": "pt-PT"}
ONGLET_SPILLER = (405, 395)
OUVRIR_CARNET = (916, 1142)


def adb(*a):
    return subprocess.run(["adb", "-s", "emulator-5554", *a],
                          check=True, capture_output=True, text=True).stdout


def noeud(motif):
    adb("shell", "uiautomator", "dump", "/sdcard/a.xml")
    xml = adb("shell", "cat", "/sdcard/a.xml")
    for m in re.finditer(r"<node [^>]*>", xml):
        n = m.group(0)
        t = re.search(r' text="([^"]*)"', n)
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', n)
        if t and b and re.fullmatch(motif, t.group(1)):
            x0, y0, x1, y1 = map(int, b.groups())
            return (x0 + x1) // 2, (y0 + y1) // 2
    return None


def une(langue):
    adb("shell", "cmd", "locale", "set-app-locales", PAQUET, "--locales", langue)
    adb("shell", "am", "force-stop", PAQUET)
    time.sleep(2)
    adb("shell", "ime", "set", CLAVIER)
    adb("shell", "am", "start", "-W", "-n", ACTIVITE)
    time.sleep(14)
    adb("shell", "input", "tap", *map(str, ONGLET_SPILLER))
    time.sleep(3)
    adb("shell", "input", "tap", *map(str, OUVRIR_CARNET))
    time.sleep(6)
    tri = noeud(r"A → Z")
    if not tri:
        print(langue, ": puce « A → Z » introuvable"); return
    adb("shell", "input", "tap", *map(str, tri))
    time.sleep(2)
    vignette = noeud(r"Artist")
    if not vignette:
        print(langue, ": vignette Artist introuvable"); return
    adb("shell", "input", "tap", *map(str, vignette))
    time.sleep(4)
    sortie = DEST / DOSSIER[langue] / "07-carnet-carte-artist.png"
    with open(sortie, "wb") as f:
        subprocess.run(["adb", "-s", "emulator-5554", "exec-out", "screencap", "-p"],
                       stdout=f, check=True)
    print(langue, "→", sortie, sortie.stat().st_size, "octets")


for l in sys.argv[1:] or ["fr", "lb", "de", "en", "pt"]:
    une(l)
