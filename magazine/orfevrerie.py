#!/usr/bin/env python3
"""Les pièces de métal du magazine : magazine/ornements/*.webp.

    python3 magazine/orfevrerie.py

Le dessin est celui des cartes imprimées (cartes-imprimables/dessin) : même
gemme, même ferronnerie, mêmes joyaux. Seul change le métal (METAUX de
carnet/CadreOrne.kt). À relancer si l'orfèvrerie des cartes change.
"""
import math, subprocess, sys, tempfile
from pathlib import Path
from PIL import Image
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent / 'cartes-imprimables/dessin'))
import carte_appli as CA, verso_luxe as VL
SORTIE = ICI / 'ornements'
METAUX = dict(bronze=('#E3B475', '#B07C3C', '#68441A', '#3E2910'), argent=('#F2F6F9', '#B9C4CE', '#6E7C88', '#3D474F'), or_=('#FFF0BC', '#E0B74E', '#8E6216', '#4A3208'))
TEINTE = dict(bronze=122, argent=208, or_=350)

def regler(nom, l, h, bord):
    CA.HI, CA.MID, CA.LO, CA.TRAIT = METAUX[nom]; CA.L, CA.H, CA.BORD = l, h, bord; CA._joyaux.clear()
def medaillon(cx, cy, r, teinte, touche=False):
    g, m = CA.uid('md'), CA.uid('em'); q = r / 23
    a, b, c = CA.hsv(teinte, .30, 1), CA.hsv(teinte, .80, .60), CA.hsv(teinte, .92, .30)
    s = f'<defs>{CA.grad_lineaire(g, 0, cy-r, 0, cy+r, [CA.HI, CA.MID])}<radialGradient id="{m}" cx=".35" cy=".32" r=".75"><stop offset="0" stop-color="{a}"/><stop offset=".5" stop-color="{b}"/><stop offset="1" stop-color="{c}"/></radialGradient></defs><circle cx="{cx+.6}" cy="{cy+1}" r="{r+.6}" fill="{CA.melange(CA.LO, "#000000", .45)}"/><circle cx="{cx}" cy="{cy}" r="{r}" fill="url(#{g})" stroke="{CA.TRAIT}" stroke-width="1.4"/>'
    s += ''.join(CA.joyau(cx + math.cos(i*math.pi/12) * r * .955, cy + math.sin(i*math.pi/12) * r * .955, .9 * q, CA.HI) for i in range(24))
    e = r * (.6 if touche else .76)
    s += f'<circle cx="{cx}" cy="{cy}" r="{e}" fill="{"#F6EFDD" if touche else f"url(#{m})"}" stroke="{CA.TRAIT}" stroke-width="{1.6*q+.4}"/>'
    return s + (VL.touche_inscrite(cx, cy, e * .8, CA.MID) if touche else '')
def svg(s, x=0, y=0, w=None, h=None):
    w, h = w or CA.L, h or CA.H
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{x} {y} {w} {h}" width="100%" height="100%"><defs>{CA.defs_joyaux()}</defs>{s}</svg>'

pieces = {}
for nom in METAUX:
    t = TEINTE[nom]
    regler(nom, 300, 440, 14); pieces[f'gemme_{nom}'] = (svg(CA.sertissure(CA.GEMME, 8) + CA.gemme(CA.GEMME, 4, t), 7, 7, 62, 62), 520, 1)
    regler(nom, 300, 440, 14); pieces[f'medaillon_{nom}'] = (svg(medaillon(20, 20, 17, t), 0, 0, 40, 41), 220, 41 / 40)
    regler(nom, 300, 440, 14); pieces[f'touche_{nom}'] = (svg(medaillon(30, 30, 23, t, True), 0, 0, 60, 61), 420, 61 / 60)
    regler(nom, 300, 440, 14); pieces[f'volute_{nom}'] = (svg(CA.ferronnerie(), 194, 16, 92, 86), 700, 86 / 92)
    # la nuit gravée du verso des cartes, en bandeau pleine largeur
    regler(nom, 300, 210, 14); n = CA.uid('nu')
    pieces[f'nuit_{nom}'] = (svg(f'<defs><radialGradient id="{n}" gradientUnits="userSpaceOnUse" cx="150" cy="105" r="190"><stop offset="0" stop-color="{VL.NUIT_CENTRE}"/><stop offset="1" stop-color="{VL.NUIT_BORD}"/></radialGradient></defs><rect width="300" height="210" fill="url(#{n})"/>'
        + VL.rosace(262, 40, 118, 14, 18, 12, '#4E4C45', .5) + VL.rosace(262, 40, 84, 9, 24, 10, '#6A6348', .5) + VL.rosace(262, 40, 165, 10, 30, 6, '#454750', .5)), 1500, .7)

SORTIE.mkdir(exist_ok=True)
with tempfile.TemporaryDirectory() as t:
    for k, (s, w, a) in pieces.items(): Path(t, k + '.html').write_text(f'<!DOCTYPE html><style>html,body{{margin:0;background:transparent}}div{{width:{w}px;height:{round(w*a)}px}}svg{{display:block}}</style><div>{s}</div>')
    Path(t, 'r.js').write_text("const{chromium}=require('playwright'),fs=require('fs'),d=process.argv[2];(async()=>{const b=await chromium.launch();await Promise.all(fs.readdirSync(d).filter(f=>f.endsWith('.html')).map(async f=>{const p=await b.newPage();await p.goto('file://'+d+'/'+f);await p.locator('div').screenshot({path:d+'/'+f.replace('html','png'),omitBackground:true})}));await b.close()})()")
    subprocess.run(['node', t + '/r.js', t], check=True)
    for k in pieces:
        o = SORTIE / f'{k}.webp'; Image.open(f'{t}/{k}.png').save(o, quality=86, alpha_quality=95, method=6); print(k, o.stat().st_size // 1024, 'Ko')
