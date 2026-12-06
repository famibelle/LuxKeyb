"""Rend les fonds 1920x1080 de chaque scène (texte à gauche, place du téléphone à droite).

`python3 panneaux.py fr` écrit `fond_fr_00.png` et la suite, depuis
`scenes_fr.json` : un jeu de fonds par langue.
"""
import base64, pathlib, subprocess, json, sys

V = pathlib.Path(__file__).parent
LOGO = V.parents[2] / "Logos" / "icone-touche-e-512.png"
ROUGE, BLEU, ENCRE, PAPIER = "#ED2939", "#00A1DE", "#1F2933", "#F5F5F3"


BASE = """<meta charset="utf-8"><style>
*{{box-sizing:border-box;margin:0;padding:0}}
html,body{{width:1920px;height:1080px;overflow:hidden}}
body{{background:{papier};color:{encre};font-family:"Carlito","Liberation Sans",Arial,sans-serif;position:relative}}
.flag{{position:absolute;top:0;left:0;right:0;height:16px;display:flex}}
.flag i{{flex:1}} .flag i:nth-child(1){{background:{bleu}}} .flag i:nth-child(2){{background:{bleu}}} .flag i:nth-child(3){{background:{bleu}}}
{css}
</style><div class="flag"><i></i><i></i><i></i></div>{corps}"""

CSS_SCENE = """
.txt{position:absolute;left:130px;top:0;bottom:0;width:{w}px;display:flex;flex-direction:column;justify-content:center}
.kicker{font-size:34px;font-weight:700;letter-spacing:.14em;text-transform:uppercase;color:#00A1DE;margin-bottom:26px}
h1{font-size:86px;font-weight:700;line-height:1.06;letter-spacing:-.01em}
.sub{font-size:40px;line-height:1.38;color:#54606E;margin-top:30px}
.pied{position:absolute;left:130px;bottom:56px;display:flex;align-items:center;gap:18px;font-size:30px;font-weight:700;color:#7A8593}
.pied img{width:56px;height:56px}
"""

CSS_TITRE = """
.c{position:absolute;inset:0;display:flex;flex-direction:column;align-items:center;justify-content:center;text-align:center}
.c img{width:230px;height:230px;margin-bottom:34px}
.nom{font-size:58px;font-weight:700;color:#54606E;letter-spacing:.02em}
h1{font-size:96px;font-weight:700;line-height:1.08;margin-top:22px}
.sub{font-size:44px;color:#00A1DE;font-weight:700;margin-top:34px}
"""


def html_scene(s, logo):
    corps = f"""<div class="txt"><div class="kicker">{s['kicker']}</div><h1>{s['titre']}</h1>
<div class="sub">{s['sous']}</div></div>
<div class="pied"><img src="data:image/png;base64,{logo}">De Lëtzebuerger Clavier</div>"""
    return BASE.format(papier=PAPIER, encre=ENCRE, rouge=ROUGE, bleu=BLEU,
                       css=CSS_SCENE.replace("{w}", str(s["largeur_texte"])), corps=corps)


def html_titre(s, logo):
    corps = f"""<div class="c"><img src="data:image/png;base64,{logo}"><div class="nom">De Lëtzebuerger Clavier</div>
<h1>{s['titre']}</h1><div class="sub">{s['sous']}</div></div>"""
    return BASE.format(papier=PAPIER, encre=ENCRE, rouge=ROUGE, bleu=BLEU, css=CSS_TITRE, corps=corps)


def rendre(html: str, sortie: pathlib.Path):
    src = V / "panneau.html"
    src.write_text(html, encoding="utf-8")
    subprocess.run(["google-chrome", "--headless", "--disable-gpu", "--no-sandbox", "--hide-scrollbars",
                    "--force-device-scale-factor=1", "--window-size=1920,1280",
                    f"--screenshot={sortie}", str(src)], check=True, capture_output=True)
    subprocess.run(["convert", str(sortie), "-crop", "1920x1080+0+0", "+repage",
                    "-alpha", "off", str(sortie)], check=True)


def main(langue):
    scenes = json.loads((V / f"scenes_{langue}.json").read_text(encoding="utf-8"))
    subprocess.run(["convert", str(LOGO),
                    "-resize", "256x256", str(V / "logo.png")], check=True)
    logo = base64.b64encode((V / "logo.png").read_bytes()).decode()
    for i, s in enumerate(scenes):
        html = html_titre(s, logo) if s["type"] == "titre" else html_scene(s, logo)
        rendre(html, V / f"fond_{langue}_{i:02d}.png")
        print("fond", langue, i, s.get("kicker", s["titre"]))


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else "fr")
