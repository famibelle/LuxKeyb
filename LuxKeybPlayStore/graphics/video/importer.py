"""Range les captures de l'application là où `promo.py` les lit, pour une langue.

    python3 importer.py <dossier des captures> fr

Le dossier est celui que remplissent les tests `CapturePromo*` (voir README.md).
"""
import pathlib, re, subprocess, sys, tempfile

import numpy as np
from PIL import Image

V = pathlib.Path(__file__).resolve().parent
SOURCE, LANGUE = pathlib.Path(sys.argv[1]), sys.argv[2]
E = SOURCE / "ecrans"


def film(nom, images, l, h):
    with tempfile.TemporaryDirectory() as d:
        for i, f in enumerate(images):
            pathlib.Path(d, f"{i:03d}.jpg").symlink_to(f.resolve())
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-framerate", "30", "-i", f"{d}/%03d.jpg",
                        "-vf", f"crop={l}:{h}:0:0", "-c:v", "libx264", "-crf", "16", "-pix_fmt", "yuv420p",
                        str(V / "promo_ecrans" / f"{nom}_{LANGUE}.mp4")], check=True)


def serie(nom):
    return sorted(E.glob(f"{nom}_*.jpg"))


def webp(source, sortie, boite=None):
    im = Image.open(source).convert("RGB")
    sortie.parent.mkdir(parents=True, exist_ok=True)
    (im.crop(boite) if boite else im).save(sortie, quality=92, method=6)


film("fuedem", serie("fuedem"), 1232, 2008)
film("ouerwuert", serie("ouerwuert"), 1232, 2008)
film("sachet", serie("sachet")[:90], 822, 1460)

# La jauge se remplit et éclate, puis la carte se retourne (un fondu cache
# l'attente entre les deux), puis elle penche sous le doigt. L'instant du
# retournement dépend du peintre du paysage, qui travaille sur un autre fil.
j = serie("jauge")
petites = [np.asarray(Image.open(f).convert("L").resize((80, 180))).astype(int) for f in j[:260]]
bond = lambda i: abs(petites[i] - petites[i - 1]).mean()
tourne = max(range(165, 255), key=bond)
print("la carte se retourne à l'image", tourne)
film("jauge", j[4:66] + j[tourne - 6:tourne + 48] + j[260:335], 822, 1460)

for nom in ("fuedem", "ouerwuert"):
    (V / "promo_ecrans" / f"{nom}_{LANGUE}.txt").write_text((E / f"{nom}.txt").read_text())
for f in SOURCE.glob("mix_*.png"):
    webp(f, V / "promo_wuertmix" / LANGUE / f"{f.stem}.webp", (0, 0, 1233, 2008))
for f in SOURCE.glob("recherche_*.png"):
    webp(f, V / "promo_wierderbuch" / LANGUE / f"{f.stem}.webp", (0, 0, 1233, 1500))
for nom in ("fiche", "fiche_ecran"):
    webp(SOURCE / f"{nom}.png", V / "promo_wierderbuch" / LANGUE / f"{nom}.webp")
# Le clavier est le même dans toutes les langues.
if LANGUE == "fr":
    for f in serie("clavier"):
        webp(f, V / "promo_ecrans" / f"{f.stem}.webp", (0, 1410, 1233, 2769))
    (V / "promo_ecrans" / "clavier.txt").write_text(re.sub(r" +\n", "\n", (E / "clavier.txt").read_text()))
