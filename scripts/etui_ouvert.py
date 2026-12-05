#!/usr/bin/env python3
"""Maquette : l'étui de la boîte de départ ouvert, des cartes posées à côté.

Une vue en CSS 3D dans Chromium, comme etui_maquette.png (scripts/emballage.py),
faite des vrais fichiers : les faces de l'étui découpées dans
etui_impression.pdf, les rectos exportés par l'appli, le dos commun et les
deux cartes de règle (scripts/cartes_regle.py). Le QR de la carte « Bataille
des mots » est un exemple : le fichier d'impression laisse cette place blanche.

Sortie : impression/emballage/boite/etui_ouvert.png (3200 × 2000, privé).
Demande que emballage.py et cartes_regle.py aient déjà tourné.

À lancer depuis la racine du dépôt : python3 scripts/etui_ouvert.py
"""
import os
import shutil
import subprocess
import sys
import tempfile

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import emballage as E  # noqa: E402

RACINE = E.RACINE

TMP = tempfile.mkdtemp()
BOITE = os.path.join(RACINE, 'impression/boite')

# Les faces de l'étui, découpées dans le fichier d'impression à 300 dpi.
plat = os.path.join(TMP, 'plat.png')
E.raster(os.path.join(E.SORTIE, 'boite/etui_impression.pdf'), plat, 300)
im = Image.open(plat).convert('RGB')
u = 300 / 25.4


def zone(nom, x, y, l, h, rot=0):
    z = im.crop((round((x + E.FP) * u), round((y + E.FP) * u), round((x + l + E.FP) * u), round((y + h + E.FP) * u)))
    if rot:
        z = z.rotate(rot, expand=True)
    f = os.path.join(TMP, f'face_{nom}.png')
    z.save(f)
    return f


F = {'face': zone('face', E.XF, E.T, E.W, E.H), 'droite': zone('droite', E.XB, E.T, E.D, E.H),
     'gauche': zone('gauche', E.XA, E.T, E.D, E.H), 'dessus': zone('dessus', E.XD, E.T - E.D, E.W, E.D, 180),
     'dos': zone('dos', E.XD, E.T, E.W, E.H)}


def carte(chemin, nom, fond_perdu=True):
    c = Image.open(chemin).convert('RGB')
    if fond_perdu:
        m = round(3 / 69 * c.width)
        c = c.crop((m, m, c.width - m, c.height - m))
    c = c.resize((760, round(760 * 88 / 63)), Image.LANCZOS)
    masque = Image.new('L', c.size, 0)
    ImageDraw.Draw(masque).rounded_rectangle((0, 0, c.width - 1, c.height - 1), round(3 / 63 * c.width), fill=255)
    c.putalpha(masque)
    f = os.path.join(TMP, f'carte_{nom}.png')
    c.save(f)
    return f


def recto(mot):
    return carte([os.path.join(BOITE, 'recto', n) for n in os.listdir(os.path.join(BOITE, 'recto'))
                  if n.endswith(f'_{mot}.png')][0], mot)


DOS = carte(os.path.join(BOITE, 'dos_300dpi.png'), 'dos')
REGLE_W = carte(os.path.join(RACINE, 'impression/cartes_regle/regle_wuertduell_600dpi.png'), 'regle_w')
import qrcode
_b = Image.open(os.path.join(RACINE, 'impression/cartes_regle/regle_bataille_600dpi.png')).convert('RGB')
_px = _b.width / 69
_q = qrcode.QRCode(border=1, error_correction=qrcode.constants.ERROR_CORRECT_M)
_q.add_data('https://famibelle.github.io/LuxKeyb/exemple-de-code-de-boite'); _q.make()
_qi = _q.make_image(fill_color='black', back_color='white').convert('RGB').resize((round(15 * _px), round(15 * _px)), Image.NEAREST)
_b.paste(_qi, (round((8 + 3) * _px), round((60 + 3) * _px)))
_bf = os.path.join(TMP, 'regle_b_qr.png'); _b.save(_bf)
REGLE_B = carte(_bf, 'regle_b')

k = 5.4                                        # px par mm
w, h, d = E.W * k, E.H * k, E.D * k
cw, ch = 63 * k, 88 * k
BLANC = '#ece8de'                              # l'intérieur du carton, sans encre
NUIT = E.NUIT_BORD


def div(styles, contenu=''):
    return f'<div class="f" style="{styles}">{contenu}</div>'


def img(f, ombre=0.0):
    voile = f'linear-gradient(rgba(0,0,0,{ombre}),rgba(0,0,0,{ombre})),' if ombre else ''
    return f"background-image:{voile}url('file://{f}');"


def recto_verso(l, hh, transf, devant, derriere, clip=''):
    """Une plaque à deux faces : devant (vers +z local), derrière."""
    c = f'clip-path:{clip};' if clip else ''
    return (div(f'width:{l}px;height:{hh}px;{devant}transform:{transf};{c}')
            + div(f'width:{l}px;height:{hh}px;{derriere}transform:{transf} translateZ(-.6px) translateX({l}px) rotateY(180deg);{c}'))


s = []
# --- l'étui, le couvercle ouvert --------------------------------------------
p, pp = E.POUCE * k, E.POUCE_PROF * k
encoche = (f"path('M0 0 L{w / 2 - p:.1f} 0 A{p:.1f} {pp:.1f} 0 0 0 {w / 2 + p:.1f} 0 L{w:.1f} 0 "
           f"L{w:.1f} {h:.1f} L0 {h:.1f} Z')")
encoche_dos = (f"path('M0 0 L{w / 2 - p:.1f} 0 A{p:.1f} {pp:.1f} 0 0 1 {w / 2 + p:.1f} 0 L{w:.1f} 0 "
               f"L{w:.1f} {h:.1f} L0 {h:.1f} Z')")
s.append(recto_verso(w, h, f'translate3d(0,0,{d / 2}px)', img(F['face']), f'background:{BLANC};', encoche))
s.append(recto_verso(w, h, f'translate3d({w}px,0,{-d / 2}px) rotateY(180deg)', img(F['dos']), f'background:{BLANC};'))
s.append(recto_verso(d, h, f'translate3d({w}px,0,{d / 2}px) rotateY(90deg)', img(F['droite'], .28), f'background:{BLANC};'))
s.append(recto_verso(d, h, f'translate3d(0,0,{-d / 2}px) rotateY(-90deg)', img(F['gauche'], .1), f'background:{BLANC};'))

# Les rabats anti-poussière, relevés et un peu ouverts vers l'extérieur.
R = E.RABAT * k
rabat = (f"polygon(0 100%, 3% {4 / E.RABAT * 100:.0f}%, {4 / E.D * 100:.0f}% 0, {100 - 1.2 / E.D * 100:.0f}% 0, "
         f"100% {100 - 3.2 / E.RABAT * 100:.0f}%, 100% 100%)")
s.append(recto_verso(d, R, f'translate3d({w}px,0,{d / 2}px) rotateY(90deg) rotateX(-24deg) translateY({-R}px)',
                     f'background:{NUIT};', f'background:{BLANC};', rabat))
s.append(recto_verso(d, R, f'translate3d(0,0,{-d / 2}px) rotateY(-90deg) rotateX(-18deg) translateY({-R}px)',
                     f'background:{NUIT};', f'background:{BLANC};',
                     rabat.replace('polygon(', 'polygon(').replace('3%', '3%')))

# Le couvercle, basculé vers l'arrière autour de l'arête haute du dos, et sa languette.
A = 200
couv = f'translate3d(0,0,{-d / 2}px) rotateX({A}deg)'
s.append(recto_verso(w, d, couv, img(F['dessus']), f'background:{BLANC};'))
L = E.LANGUETTE * k
lang = (f"polygon(0 0, {1.6 / E.W * 100:.1f}% {(1 - 4.5 / E.LANGUETTE) * 100:.0f}%, {5.5 / E.W * 100:.1f}% 100%, "
        f"{100 - 5.5 / E.W * 100:.1f}% 100%, {100 - 1.6 / E.W * 100:.1f}% {(1 - 4.5 / E.LANGUETTE) * 100:.0f}%, 100% 0)")
s.append(recto_verso(w, L, f'{couv} translateY({d}px) rotateX(-28deg)', f'background:{NUIT};', f'background:{BLANC};', lang))

# Le paquet dans l'étui : la tranche du dessus, et la carte de règle sortie à moitié.
x0, dd = (w - cw) / 2, 17.3 * k
haut = h - ch - .6 * k
tranche = ("background: repeating-linear-gradient(to bottom, #f3efe6 0, #f3efe6 1.1px, #3a3a40 1.1px, #3a3a40 1.5px, "
           "#f3efe6 1.5px, #f3efe6 1.73px);")
s.append(div(f'width:{cw}px;height:{dd}px;{tranche}transform:translate3d({x0}px,{haut}px,{-dd / 2}px) rotateX(90deg);'))
sortie = 31 * k
s.append(div(f'width:{cw}px;height:{ch}px;{img(DOS, .35)}transform:translate3d({x0}px,{haut}px,{dd / 2}px);'))
s.append(div(f'width:{cw}px;height:{ch}px;{img(REGLE_W)}transform:translate3d({x0}px,{haut - sortie}px,{dd / 2 + 1.2}px);'))
s.append(div(f'width:{cw}px;height:{ch}px;{img(DOS)}transform:translate3d({x0 + cw}px,{haut - sortie}px,{dd / 2 + .6}px) rotateY(180deg);'))

boite = ''.join(s)

# --- les cartes posées sur la table, à droite -------------------------------
t = []


def a_plat(f, x, z, angle, haut_mm=0.0, ombre=True):
    """Une carte à plat sur la table, son centre en (x, z), tournée de angle degrés."""
    om = 'box-shadow: 0 0 14px 2px rgba(50,35,10,.28);' if ombre else ''
    t.append(div(f'width:{cw}px;height:{ch}px;{img(f)}border-radius:{3 * k}px;{om}'
                 f'transform:translate3d({x - cw / 2}px,{h - haut_mm * k}px,{z - ch / 2}px) translate3d(0,0,0) '
                 f'rotateX(90deg) translateZ(0) rotateZ({angle}deg);transform-origin:{cw / 2}px {ch / 2}px 0;'))


# La pioche, face cachée, derrière.
for j in range(7):
    a_plat(DOS, w + 62 * k + j * .08 * k, -62 * k - j * .05 * k, -5, haut_mm=.32 * j + .05, ombre=j == 0)
# La carte de règle de la Bataille, à côté de la pioche.
a_plat(REGLE_B, w + 140 * k, -92 * k, 8, haut_mm=.1)
# Trois cartes retournées, en ligne vers le fond.
for i, (mot, x, z, ang) in enumerate([('Hond', 58, 30, -5), ('Kaz', 126, 12, 2), ('Kéis', 194, -6, 7)]):
    a_plat(recto(mot), w + x * k, z * k, ang, haut_mm=.1)

table = ''.join(t)

page = f"""<!doctype html><html><head><meta charset="utf-8"><style>
html,body {{ margin:0; width:1600px; height:1000px; overflow:hidden;
  background: radial-gradient(ellipse at 45% 30%, #fbf7ee 0%, #ece4d2 60%, #d6cbb2 100%); }}
.scene {{ position:absolute; left:170px; top:165px; perspective: 2600px; perspective-origin: 520px 140px; }}
.monde {{ position:relative; transform-style: preserve-3d; transform: rotateX(-24deg) rotateY(22deg); transform-origin: 400px {h}px 0; }}
.f {{ position:absolute; left:0; top:0; background-size:100% 100%; backface-visibility:hidden; transform-origin:0 0 0; }}
.sol {{ position:absolute; left:0; top:0; width:{w + 80}px; height:{d + 70}px; border-radius:50%;
  background: radial-gradient(ellipse, rgba(60,45,20,.42), rgba(60,45,20,0) 68%);
  transform: translate3d(-40px,{h}px,{-d / 2 - 35}px) rotateX(90deg); transform-origin:0 0 0; }}
</style></head><body><div class="scene"><div class="monde">
<div class="sol"></div>{table}{boite}
</div></div></body></html>"""
html_f = os.path.join(TMP, 'scene.html')
open(html_f, 'w', encoding='utf-8').write(page)
png = os.path.join(E.SORTIE, 'boite/etui_ouvert.png')
subprocess.run(['google-chrome', '--headless=new', '--disable-gpu', '--no-sandbox', '--hide-scrollbars',
                '--allow-file-access-from-files', '--virtual-time-budget=6000', '--window-size=1600,1087',
                '--force-device-scale-factor=2', f'--screenshot={png}', f'file://{html_f}'],
               check=True, capture_output=True, timeout=180)
Image.open(png).crop((0, 0, 3200, 2000)).save(png)
shutil.rmtree(TMP)
print(os.path.relpath(png, RACINE))
