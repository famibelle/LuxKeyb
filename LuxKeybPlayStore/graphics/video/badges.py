"""Rend les badges Google Play du Reel, un par langue, depuis les SVG du site.

Chromium sert de moteur de rendu : la machine n'a ni rsvg-convert ni cairosvg.
Le luxembourgeois reprend le badge français, comme le site : Google ne publie
pas de badge en luxembourgeois.
"""
import pathlib, subprocess, sys

V = pathlib.Path(__file__).parent
SVG = V.parents[2] / "docs" / "assets"
BADGE_DE_LANGUE = {"fr": "fr", "lb": "fr", "de": "de", "en": "en", "pt": "pt"}
LARGEUR = 1200


def rendre(langue):
    src = SVG / f"google-play-badge-{BADGE_DE_LANGUE[langue]}.svg"
    sortie = V / f"badge_google_play_{langue}.png"
    html = V / "badge.html"
    html.write_text(
        f'<meta charset="utf-8"><style>*{{margin:0;padding:0}}'
        f'body{{background:#fff}}img{{width:{LARGEUR}px;display:block}}</style>'
        f'<img src="{src.as_uri()}">', encoding="utf-8")
    brut = V / "badge_brut.png"
    subprocess.run(["google-chrome", "--headless", "--disable-gpu", "--no-sandbox",
                    "--hide-scrollbars", "--force-device-scale-factor=1",
                    f"--window-size={LARGEUR},600", f"--screenshot={brut}",
                    str(html)], check=True, capture_output=True)
    # on retaille sur l'encre du badge : la capture porte le reste de la page
    subprocess.run(["convert", str(brut), "-fuzz", "2%", "-trim", "+repage",
                    str(sortie)], check=True)
    html.unlink(); brut.unlink()
    print(sortie.name)


if __name__ == "__main__":
    for l in (sys.argv[1:] or BADGE_DE_LANGUE):
        rendre(l)
