#!/usr/bin/env python3
"""Mentions légales de LuxKeyb asbl en bas de chaque page du site.

La loi du 7 août 2023 (article 3) demande que les documents émanant d'une
asbl, site internet compris, portent sa dénomination, la mention « asbl »,
son siège et son numéro RCS. Ce module tient cette ligne en un seul endroit.

- `appliquer(html, langue)` pose ou met à jour la ligne, entre deux
  marqueurs, dans le dernier <footer> de la page, ou dans un <footer> ajouté
  avant </body> si la page n'en a pas. L'opération est idempotente.
- Les générateurs (accueils, précommande, association) l'appellent avant
  d'écrire leurs pages ; lancé seul, le script passe sur toutes les pages
  web de docs/ (les supports imprimables sont laissés de côté).

    python3 docs/scripts/mentions_asbl.py
"""
import re
import sys
from pathlib import Path

DOCS = Path(__file__).resolve().parent.parent

LIGNE = {
    "fr": "LuxKeyb asbl · association sans but lucratif · RCS Luxembourg F16068 · siège à Rambrouch",
    "en": "LuxKeyb asbl · non-profit association · RCS Luxembourg F16068 · registered office in Rambrouch",
    "de": "LuxKeyb asbl · gemeinnütziger Verein · RCS Luxembourg F16068 · Sitz in Rambrouch",
    "pt": "LuxKeyb asbl · associação sem fins lucrativos · RCS Luxembourg F16068 · sede em Rambrouch",
}

DEBUT, FIN = "<!-- mentions-asbl -->", "<!-- /mentions-asbl -->"

# Supports à imprimer ou à projeter : leur mise en page est fixe.
EXCLUS = re.compile(r"^(affiche|tract|triptyque|kakemono|carton-cartes|pitch-deck)")


def bloc(langue: str) -> str:
    texte = LIGNE.get(langue, LIGNE["fr"])
    return f'{DEBUT}<p class="mentions-asbl" style="margin:1em 0 0">{texte}</p>{FIN}'


def langue_de(html: str) -> str:
    m = re.search(r'<html[^>]*\blang="([a-z]{2})', html)
    return m.group(1) if m else "fr"


def appliquer(html: str, langue: str | None = None) -> str:
    langue = langue or langue_de(html)
    nouveau = bloc(langue)
    motif = re.compile(re.escape(DEBUT) + r".*?" + re.escape(FIN), re.S)
    if motif.search(html):
        return motif.sub(lambda _: nouveau, html, count=1)
    i = html.rfind("</footer>")
    if i != -1:
        return html[:i] + "  " + nouveau + "\n" + html[i:]
    i = html.rfind("</body>")
    if i == -1:
        return html
    pied = (f'<footer class="mentions-asbl-pied" style="text-align:center;'
            f'padding:1.5em 16px">{nouveau}</footer>\n')
    return html[:i] + pied + html[i:]


def pages():
    for p in sorted(DOCS.glob("*.html")):
        if not EXCLUS.match(p.name):
            yield p
    yield DOCS / "privacy" / "privacy-policy.html"


def main():
    changees = 0
    for p in pages():
        avant = p.read_text(encoding="utf-8")
        apres = appliquer(avant)
        if apres != avant:
            p.write_text(apres, encoding="utf-8")
            changees += 1
            print(f"{p.relative_to(DOCS)} ({langue_de(avant)})")
    print(f"{changees} page(s) mise(s) à jour", file=sys.stderr)


if __name__ == "__main__":
    main()
