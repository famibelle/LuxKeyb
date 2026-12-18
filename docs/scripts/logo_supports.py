#!/usr/bin/env python3
"""Logo des supports imprimables : l'icône de l'application en carré arrondi.

Depuis que l'icône est la touche « Ë » sur fond bleu (scripts/make_app_icon.js),
elle ne tient plus dans la pastille blanche ronde prévue pour l'ancien lion :
le cercle coupait les coins du carré. Les supports la montrent désormais telle
qu'elle apparaît sur le téléphone et sur Google Play, en carré arrondi, ce qui
marche aussi bien sur le bleu profond que sur le fond blanc des versions éco.

Part de Logos/icone-touche-e-clair.svg, arrondit le fond (rayon 22 % du côté,
celui des icônes du Play Store) et remplace la lettre par son tracé, pour que
le rendu ne dépende pas des polices installées là où le fichier est ouvert.

    pip install fonttools
    python3 docs/scripts/logo_supports.py

Écrit docs/assets/logo/luxkeyb-icone.svg.
"""
import re
from pathlib import Path

from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.ttLib import TTFont

REPO = Path(__file__).resolve().parents[2]
SOURCE = REPO / "Logos" / "icone-touche-e-clair.svg"
SORTIE = REPO / "docs" / "assets" / "logo" / "luxkeyb-icone.svg"
POLICE = Path("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf")
RAYON = 112  # 22 % de 512


def trace_lettre(texte_svg):
    """Remplace <text …>E</text> par le tracé de la lettre, centré comme
    text-anchor="middle" et posé sur la même ligne de base."""
    m = re.search(r'<text x="([\d.]+)" y="([\d.]+)"[^>]*font-size="([\d.]+)" fill="(#\w+)">(.)</text>', texte_svg)
    x, y, taille, couleur, lettre = float(m[1]), float(m[2]), float(m[3]), m[4], m[5]
    police = TTFont(POLICE)
    nom = police.getBestCmap()[ord(lettre)]
    glyphes = police.getGlyphSet()
    echelle = taille / police["head"].unitsPerEm
    avance = glyphes[nom].width * echelle
    pen = SVGPathPen(glyphes)
    # Unités de police (y vers le haut) vers le repère SVG (y vers le bas).
    glyphes[nom].draw(TransformPen(pen, (echelle, 0, 0, -echelle, x - avance / 2, y)))
    chemin = f'<path d="{pen.getCommands()}" fill="{couleur}"/>'
    return texte_svg.replace(m[0], chemin)


def main():
    svg = SOURCE.read_text(encoding="utf-8")
    fond = re.search(r'<rect width="512" height="512" fill="(#\w+)"/>', svg)
    svg = svg.replace(fond[0], f'<rect width="512" height="512" rx="{RAYON}" fill="{fond[1]}"/>')
    svg = trace_lettre(svg)
    SORTIE.write_text(svg + "\n", encoding="utf-8")
    print(f"écrit {SORTIE.relative_to(REPO)}")


if __name__ == "__main__":
    main()
