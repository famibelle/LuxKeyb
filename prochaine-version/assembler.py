#!/usr/bin/env python3
"""Assemble la prochaine version à partir des fiches de prochaine-version/nouveautes/.

    python prochaine-version/assembler.py verifier          contrôle les fiches, n'écrit rien
    python prochaine-version/assembler.py version X.Y.Z     CHANGELOG et build.gradle
    python prochaine-version/assembler.py page X.Y.Z        page Nouveautés, après la release

Une fiche par nouveauté, rangée par numéro. Retirer une nouveauté, c'est
supprimer sa fiche. Pousser sur main le résultat de « version » publie la
version : ne le faire qu'une fois tout fusionné et les tests verts.
"""
import json
import re
import subprocess
import sys
from datetime import date
from pathlib import Path

RACINE = Path(__file__).resolve().parents[1]
FICHES = RACINE / "prochaine-version" / "nouveautes"
CHANGELOG = RACINE / "android_keyboard" / "CHANGELOG.md"
GRADLE = RACINE / "android_keyboard" / "app" / "build.gradle"
MEDIAS = RACINE / "docs" / "stats" / "nouveautes-medias.json"
LANGUES = ("en", "de", "pt")
SECTIONS = {
    "nouveautes": {"fr": "✨ Nouveautés", "en": "New", "de": "Neuheiten", "pt": "Novidades"},
    "ameliorations": {"fr": "✨ Améliorations", "en": "Improvements", "de": "Verbesserungen", "pt": "Melhorias"},
    "corrections": {"fr": "🐛 Corrections", "en": "Fixes", "de": "Korrekturen", "pt": "Correções"},
    "confidentialite": {"fr": "🔒 Confidentialité", "en": "Privacy", "de": "Datenschutz", "pt": "Privacidade"},
}


def lire(chemin):
    return json.loads(chemin.read_text("utf-8"))


def ecrire(chemin, contenu):
    """Garde la mise en forme du fichier : son indentation et sa fin de ligne."""
    avant = chemin.read_text("utf-8")
    pas = len(re.search(r"\n( +)", avant).group(1))
    chemin.write_text(json.dumps(contenu, ensure_ascii=False, indent=pas)
                      + ("\n" if avant.endswith("\n") else ""), "utf-8")


def fiches():
    return {f.name: lire(f) for f in sorted(FICHES.glob("*.json"))}



def verifier(toutes, version=None, images=False):
    erreurs, avis = [], []
    journal = CHANGELOG.read_text("utf-8")
    if version:
        journal = re.sub(rf"^## \[{re.escape(version)}\].*?(?=^## \[)", "", journal, flags=re.S | re.M)
    for nom, f in toutes.items():
        for p in f["points"]:
            if p["section"] not in SECTIONS:
                erreurs.append(f"{nom} : section inconnue « {p['section']} »")
            for l in ("fr",) + LANGUES:
                if not all(p.get(l, {}).get(k) for k in ("titre", "texte")):
                    erreurs.append(f"{nom} : texte {l} manquant")
                elif re.search("[—–]", p[l]["titre"] + p[l]["texte"]):
                    erreurs.append(f"{nom} : tiret cadratin ({l})")
            if p["fr"]["titre"] in journal:
                (erreurs if version else avis).append(
                    f"{nom} : « {p['fr']['titre']} » est déjà au CHANGELOG, supprimer la fiche si elle est publiée")
        for i in f["images"]:
            if not all(i.get(l, {}).get(k) for l in ("fr",) + LANGUES for k in ("alt", "legende")):
                erreurs.append(f"{nom} : description d'image incomplète")
            if not (RACINE / "docs" / i["image"]).exists():
                (erreurs if images else avis).append(
                    f"{nom} : {i['image']} absente, elle arrive avec {f['branche']}")
    for a in avis:
        print("⚠️ ", a)
    if erreurs:
        sys.exit("\n".join("❌ " + e for e in erreurs))
    print(f"✅ {len(toutes)} fiches, {sum(len(f['points']) for f in toutes.values())} points, "
          f"{sum(len(f['images']) for f in toutes.values())} images")


def par_section(toutes):
    points = [p for f in toutes.values() for p in f["points"]]
    return [(s, [p for p in points if p["section"] == s]) for s in SECTIONS
            if any(p["section"] == s for p in points)]


def version(numero, toutes):
    if subprocess.run(["git", "ls-remote", "--exit-code", "--tags", "origin", f"refs/tags/v{numero}"],
                      cwd=RACINE, capture_output=True).returncode == 0:
        sys.exit(f"❌ v{numero} est déjà publiée : prendre le numéro suivant")
    bloc = [f"## [{numero}] - {date.today().isoformat()}", ""]
    for s, points in par_section(toutes):
        bloc += [f"### {SECTIONS[s]['fr']}", ""]
        bloc += [f"- **{p['fr']['titre']}**\u00a0: {p['fr']['texte']}" for p in points] + [""]
    texte = CHANGELOG.read_text("utf-8")
    # Une branche peut avoir apporté sa propre entrée sous ce numéro : on la remplace.
    texte = re.sub(rf"^## \[{re.escape(numero)}\].*?(?=^## \[)", "", texte, flags=re.S | re.M)
    i = re.search(r"^## \[", texte, re.M).start()
    CHANGELOG.write_text(texte[:i] + "\n".join(bloc) + "\n" + texte[i:], "utf-8")
    x, y, z = map(int, numero.split("."))
    g = GRADLE.read_text("utf-8")
    g, a = re.subn(r"versionCode = \d+", f"versionCode = {x * 10000 + y * 100 + z}", g, count=1)
    g, b = re.subn(r'versionName "[^"]+"', f'versionName "{numero}"', g, count=1)
    if not (a and b):
        sys.exit("❌ versionCode ou versionName introuvable dans build.gradle")
    GRADLE.write_text(g, "utf-8")
    print(f"✅ {numero} écrite dans le CHANGELOG et build.gradle. La pousser sur main la publie.")


def en_tete(table, cle, valeur):
    """La version en premier, après les clés « _ », comme le font les fichiers."""
    table.pop(cle, None)
    prives = {k: v for k, v in table.items() if k.startswith("_")}
    return {**prives, cle: valeur, **{k: v for k, v in table.items() if k not in prives}}


def echapper(t):
    return t.replace("&", "&amp;").replace("<", "&lt;")


def page(numero, toutes):
    if f"## [{numero}]" not in CHANGELOG.read_text("utf-8"):
        sys.exit(f"❌ {numero} n'est pas au CHANGELOG : lancer d'abord « version {numero} »")
    images = [i for f in toutes.values() for i in f["images"]]
    ecrire(MEDIAS, en_tete(lire(MEDIAS), numero,
                           {"images": [{"image": i["image"], **i["fr"]} for i in images]}))
    for l in LANGUES:
        chemin = RACINE / "docs" / "stats" / "traductions" / f"nouveautes-{l}.json"
        ecrire(chemin, en_tete(lire(chemin), numero, {
            "intro": "",
            "sections": [{"titre": SECTIONS[s][l],
                          "points": [{k: echapper(p[l][k]) for k in ("titre", "texte")} for p in points]}
                         for s, points in par_section(toutes)],
            "images": [i[l] for i in images]}))
    subprocess.run([sys.executable, RACINE / "docs" / "scripts" / "generate_nouveautes.py"], check=True)


if __name__ == "__main__":
    action, numero = (sys.argv[1:] + ["", ""])[:2]
    if action not in ("verifier", "version", "page") or (
            action != "verifier" and not re.fullmatch(r"\d+\.\d+\.\d+", numero)):
        sys.exit(__doc__)
    toutes = fiches()
    verifier(toutes, numero or None, images=action == "page")
    if action != "verifier":
        {"version": version, "page": page}[action](numero, toutes)
