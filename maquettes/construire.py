#!/usr/bin/env python3
"""Assemble la maquette autonome du sachet et des cartes.

Le gabarit `sachet-et-cartes.src.html` reçoit les polices (Fredoka, Roboto,
Lora Carnet, Cormorant Garamond, toutes sous licence OFL ou Apache) en base64
et les silhouettes CC0 de `scripts/meubles.json`, pour donner un seul fichier
`sachet-et-cartes.html` qui s'ouvre hors ligne et se publie tel quel.

    python3 maquettes/construire.py
"""
import base64
import json
import re
from pathlib import Path

ICI = Path(__file__).resolve().parent
RACINE = ICI.parent


def b64(chemin):
    return base64.b64encode((RACINE / chemin).read_bytes()).decode("ascii")


def fredoka_700_latin():
    css = (RACINE / "docs/assets/fredoka-embed.css").read_text(encoding="utf-8")
    for bloc in re.findall(r"@font-face\s*\{.*?\}", css, re.S):
        if "font-weight: 700" in bloc and "U+0000-00FF" in bloc:
            return bloc
    raise SystemExit("Fredoka 700 latin introuvable")


def police(famille, fichier, fmt, poids=400, style="normal"):
    return (
        "@font-face{font-family:'%s';font-weight:%d;font-style:%s;"
        "src:url(data:font/%s;base64,%s) format('%s');}"
        % (famille, poids, style, fmt, b64(fichier), "woff2" if fmt == "woff2" else "truetype")
    )


def main():
    polices = "\n".join(
        [
            fredoka_700_latin(),
            police("Roboto", "cartes-imprimables/dessin/polices/roboto-latin-400-normal.woff2", "woff2"),
            police("Roboto", "cartes-imprimables/dessin/polices/roboto-latin-400-italic.woff2", "woff2", 400, "italic"),
            police("Roboto", "cartes-imprimables/dessin/polices/roboto-latin-700-normal.woff2", "woff2", 700),
            police("Lora Carnet", "android_keyboard/app/src/main/assets/fonts/carnet_peu_commun.ttf", "ttf", 700),
            police("Carnet Rare", "android_keyboard/app/src/main/assets/fonts/carnet_rare.ttf", "ttf", 700),
        ]
    )
    meubles = json.loads((RACINE / "scripts/meubles.json").read_text(encoding="utf-8"))
    gabarit = (ICI / "sachet-et-cartes.src.html").read_text(encoding="utf-8")
    page = (
        gabarit.replace("/*@POLICES@*/", polices)
        .replace("@CHIEN@", meubles["chien"])
        .replace("@CHAUSSURE@", meubles["chaussure"])
    )
    sortie = ICI / "sachet-et-cartes.html"
    sortie.write_text(page, encoding="utf-8")
    print(f"{sortie.relative_to(RACINE)} : {len(page) // 1024} Ko")


if __name__ == "__main__":
    main()
