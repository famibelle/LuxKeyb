"""Le style des trois magazines : la première de couverture, l'ouverture des pages, les sujets en papier.

Une feuille de couleur, celle du numéro, est posée sur un paysage des cartes. Elle porte le titre et
les accroches ; sous son bord découpé, un seul grand sujet en papier. Ni plaque, ni gemme, ni cadre.
Les animaux n'ont pas d'œil (demande du propriétaire).
"""
import base64, re
from commun import *
GRAIN = 'data:image/jpeg;base64,' + base64.b64encode((Path(__file__).resolve().parent / 'ornements/grain.jpg').read_bytes()).decode()
DEFS = ('<defs><filter id="uflou" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur stdDeviation="1.7"/></filter>'
        f'<pattern id="ugrain" width="34" height="34" patternUnits="userSpaceOnUse"><image href="{GRAIN}" width="34" height="34"/></pattern></defs>')
_n = 0
def sol(x, y, rx, ry=3): return f'<ellipse cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" fill="#0C1A10" opacity=".42" filter="url(#uflou)"/>'
def eclaircir(c, t):
    if len(c) == 4: c = '#' + ''.join(2 * z for z in c[1:])
    v = [int(c[i:i + 2], 16) for i in (1, 3, 5)]; cible = 255 if t > 0 else 20
    return '#' + ''.join(f'{round(a + (cible - a) * abs(t)):02X}' for a in v)
def decoupe(nom, x, y, t, c, leger=False, inv=False, clair=.42):
    """Un sujet en papier : l'ombre, la tranche de kraft, l'arête qui prend la lumière, l'aplat, ses pièces collées, le grain.

    [leger] : sans flou ni grain, pour les pages intérieures (le PDF reste vectoriel)."""
    global _n; _n += 1; d = M[nom]; k = t / 100; e = min(.55 / k, 1.6)          # l'arête garde la même épaisseur à toutes les tailles
    details, dessous = DETAILS[nom](c) if nom in DETAILS else ('', '')
    ombre = (f'<path d="{d}" transform="translate({3.2/k:.2f} {2.4/k:.2f})" fill="#10202A" opacity=".4" fill-rule="evenodd" filter="url(#uflou)"/>' if not leger else
             ''.join(f'<path d="{d}" transform="translate({-q if inv else q:.1f} {q*.9:.1f})" fill="#10202A" opacity=".13" fill-rule="evenodd"/>' for q in (min(.7/k, 2), min(1.2/k, 3.4))))
    grain = '' if leger else '<rect x="-60" y="-60" width="120" height="120" fill="url(#ugrain)" opacity=".13" style="mix-blend-mode:multiply"/>'
    return (f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})"><defs><clipPath id="ud{_n}"><path d="{d}" clip-rule="evenodd"/></clipPath></defs>{dessous}{ombre}'
            f'<path d="{d}" transform="translate({min(.5/k, .9):.2f} {min(.9/k, 1.5):.2f})" fill="{TRANCHE}" fill-rule="evenodd"/><path d="{d}" fill="{eclaircir(c, clair)}" fill-rule="evenodd"/>'
            f'<g clip-path="url(#ud{_n})"><path d="{d}" transform="translate({e:.2f} {e:.2f})" fill="{c}" fill-rule="evenodd"/>{details}{grain}</g></g>')
def colle(d, c, o=1):
    """Une pièce de papier plus petite, collée sur le sujet : son ombre, puis elle."""
    return f'<path d="{d}" transform="translate(.5 .8)" fill="#1A0D00" opacity=".28"/><path d="{d}" fill="{c}" opacity="{o}"/>'
def _cheval(c):
    f = eclaircir(c, -.42)
    return colle('M-60-20H-34L-31-10Q-35-6-34 0V60H-60Z', f) + colle('M8-15Q18-22 24-32Q32-40 48-38L45-31Q38-33 33-26Q31-21 27-19Q26-14 21-12Q19-8 14-8Q13-12 8-12Z', f) + colle('M-40 39H-26V50H-40Z M-10 34L2 36V44H-10Z M14 39H26V50H14Z M26 26H33V36H26Z', '#3B1D14') + colle('M41-12Q46-15 50-14V-6H40Z', eclaircir(c, .3)), ''
def _chat(c):
    f = eclaircir(c, -.3)
    return ''.join(colle(f'M{a}-4L{a+4}-4L{a+3} 9Q{a+1.6} 13 {a+1} 8Z', f) for a in (-22, -12, -2, 8)) + colle('M-46-14L-34-17V-11L-45-8Z M-44-27L-36-23V-17L-46-20Z M-33-34L-22-34V-22H-29L-31-27Z', f) + colle('M36 4L46 2V10H34Z M-1 40H12V50H-1Z M38 40H52V50H38Z M-26 42H-12V50H-26Z', '#FFF3DC'), ''
def _chien(c):
    f = eclaircir(c, -.5)
    return colle('M-40 14Q-30-4 0-7L17-9L24-14L22-4Q10 4-6 4Q-24 4-32 16Q-36 26-46 32Z', f) + colle('M30-30H42L38-15L31-17Z M42-7L52-6V3H40Z', f) + colle('M24 4Q32 2 34 4L22 22L18 24Q18 12 24 4Z', '#F3D3A0'), ''
def _lapin(c):
    return colle('M1-42Q6-41 8-30L9-26L6-27Q1-34 1-42Z', '#E9B7C0') + colle('M-34 44V20Q-28 10-14 14Q2 20 0 36L-2 50H-34Z', eclaircir(c, .14)) + colle('M18-2Q27 0 24 9Q20 16 16 20Q15 6 18-2Z', '#F4EDE4') + colle('M-40 30Q-26 26-26 36Q-28 44-40 42Z', '#FFFBF2'), ''
def _hirondelle(c):
    return colle('M22-22L34-22V-12L22-9Q18-14 22-22Z', '#C4472B') + colle('M6-4Q16-8 27-8L25 6Q14 2 6 6Z', '#F6EEDD'), ''
def _tram(c):
    vitres = '<rect x="-46" y="18" width="82" height="24" rx="1" fill="#17404F"/><path d="M-46 36L-24 18H-16L-38 42H-46Z M-6 28L4 18H9L-1 28Z M14 42L32 18H36V24L22 42Z" fill="#8FC7D2" opacity=".55"/>'
    return colle('M-60 12H60V17.6H-60Z', '#FFF3DC') + colle('M-60 32H60V35.4H-60Z', '#FFF3DC') + colle('M-60 42.6H60V50H-60Z', '#2B2A2E') + '<circle cx="42.6" cy="39" r="1.7" fill="#FFE28A"/><circle cx="-43.6" cy="39" r="1.7" fill="#FFE28A"/>', vitres
def _bus(c):
    vitres = '<path d="M-41 11.5H42L46.4 28H-46Z" fill="#17404F"/><path d="M-40 28L-28 11H-22L-34 28Z M-10 28L2 11H6L-6 28Z M22 28L34 11H40L28 28Z" fill="#8FC7D2" opacity=".55"/><path d="M-36 42V34Q-24 26-13 34V42Z M16 42V34Q27 26 38 34V42Z" fill="#1B1A1E"/>'
    roues = ''.join(f'<circle cx="{a}" cy="41" r="6.6" fill="#2B2A2E"/><circle cx="{a}" cy="41" r="3" fill="#D9DEE2"/>' for a in (-24.4, 27.2))
    return colle('M-60 6H60V12H-60Z', '#FFF3DC') + colle('M-60 28.4H60V31H-60Z', '#FFF3DC') + roues + '<circle cx="46" cy="35" r="1.8" fill="#FFE28A"/><rect x="-49" y="33.4" width="2.6" height="3" fill="#FFB199"/>', vitres
def _lion(c):
    f = eclaircir(c, -.45)
    return colle('M10-16Q30-30 50-20V28H30Q22 20 20 8Q16-6 10-12Z', f) + colle('M36-16L50-20V6Q42 8 37 0Q33-8 36-16Z', c) + colle('M-50 26H-40V34H-50Z', f), ''
def _elephant(c):
    return colle('M2-10Q12-14 16-6Q18 6 10 10Q0 8-1-1Z', eclaircir(c, .22)) + colle('M28-1Q40 1 50-6V-1Q42 4 30 2Z M22 2Q34 8 50 0V6Q34 10 24 6Z', '#FFF8E6') + colle('M-46 43H-34V48H-46Z M-34 43H-26V48H-34Z M0 43H9V48H0Z', eclaircir(c, .4)), ''
def _veau(c):
    return colle('M-36-10Q-22-10-20 0Q-24 12-34 8Q-42 2-36-10Z M-8-10Q8-9 9-2Q4 10-6 7Q-14 0-8-10Z M10 10Q20 8 20 18Q12 26 6 22Z M30-10Q36-8 38 0L34 4Q29-2 30-10Z', '#FFF8E6') + colle('M42-3L50-1V8H41Z', '#E9A9A0'), ''
def _poisson(c):
    f = eclaircir(c, -.3)
    return colle('M-2-6Q6-24 26-20V-10Q12-10 0-4Z M-50-8L-34 0V8L-50 18Z M12 13H26L14 22Z M-26 10H-10L-20 22Z', f) + colle('M-20 9Q8 15 34 9L30 12Q8 18-14 14Z', '#FFE3C2') + colle('M27-8Q23 1 27 11L29 11Q26 1 29-8Z', f), ''
def _abeille(c):
    return colle('M27-13Q38-14 37-2Q34 6 28 1Z', '#3A2A12') + colle('M4-14Q14-22 24-17Q20-10 8-9Z', eclaircir(c, .45)), '<path d="M-38-11H-13V6H-38Z" fill="#3A2A12"/>'
DETAILS = {n[1:]: f for n, f in list(globals().items()) if n in ('_cheval', '_chat', '_chien', '_lapin', '_hirondelle', '_tram', '_bus', '_lion', '_elephant', '_veau', '_poisson', '_abeille')}
def cheval(x, y, t, c='#A93A24'): return decoupe('cheval', x, y, t, c)
def chat(x, y, t, c=ORANGE): return decoupe('chat', x, y, t, c)
def chien(x, y, t, c='#C9782E'): return decoupe('chien', x, y, t, c)
def lapin(x, y, t, c='#7A6A8E'): return decoupe('lapin', x, y, t, c)
def hirondelle(x, y, t, c='#123C78'): return decoupe('hirondelle', x, y, t, c)
def tram(x, y, t, c=ROUGE): return decoupe('tram', x, y, t, c)
def bus(x, y, t, c=ROUGE): return decoupe('bus', x, y, t, c)
def route(haut, c='#6E6A63'):
    """Une route en papier au premier plan, son bas-côté et ses tirets."""
    b = lambda q: f'M-4 {haut+q}C40 {haut-4+q} 90 {haut+3+q} 130 {haut-1+q}S190 {haut-4+q} 214 {haut-1+q}'
    return (f'<path d="{b(-5)}V300H-4Z" fill="#10202A" opacity=".45" filter="url(#uflou)"/><path d="{b(-3.4)}V300H-4Z" fill="{TRANCHE}"/><path d="{b(-2.6)}V300H-4Z" fill="#7DB548"/><path d="{b(0.6)}V300H-4Z" fill="#4B463F"/><path d="{b(1.6)}V300H-4Z" fill="{c}"/>'
            f'<path d="{b(1.6)}V300H-4Z" fill="url(#ugrain)" opacity=".3" style="mix-blend-mode:multiply"/><path d="{b(17)}" fill="none" stroke="#F6EEDD" stroke-width="1.5" stroke-dasharray="13 9"/>')

# ---------- l'ouverture des pages ----------
_police = {}
def largeur(t, pt):
    """Largeur d'un titre en Lora, en mm."""
    from PIL import ImageFont
    f = _police.setdefault('l', ImageFont.truetype(str(Path(__file__).resolve().parent / 'polices/lora-carnet.ttf'), 100))
    return f.getlength(re.sub('<[^>]+>', '', t)) / 100 * pt * .3528
def feuille(d, sens=1):
    """Une feuille de papier de la couleur du magazine : son ombre portée, sa tranche blanche, son grain."""
    return (''.join(f'<path d="{d}" transform="translate(0 {sens*q})" fill="#10202A" opacity=".1"/>' for q in (1.6, 2.3, 3.1, 4)) + f'<path d="{d}" transform="translate(0 {sens*.9})" fill="#FFFDF5"/><path d="{d}" style="fill:var(--pap)"/>')
def ouverture(rubrique, titre, sujet='', haut=33, court=False):
    """Le haut d'une page, comme la une : la feuille de couleur porte le titre et découvre le paysage à droite."""
    pt = 24 if court else 30; yb = 23 if court else haut
    while largeur(titre, pt) > 172: pt -= 1
    x = 12 + largeur(titre, pt) + 7
    d = f'M-4 {yb-1}C{x*.3:.1f} {yb+3} {x*.62:.1f} {yb-2.5} {x-6:.1f} {yb-.5}' + (f'C{x+9:.1f} {yb+1} {x+10:.1f} {yb*.42:.1f} {x+27:.1f} {yb*.3:.1f}S{max(x+45, 200):.1f} {yb*.22:.1f} {max(x+60, 216):.1f} 3' if x < 186 else f'L216 {yb-4}') + 'V-6H-4Z'
    corps = feuille(d)
    if sujet and x < 158:
        nom, c, t = sujet; corps += decoupe(nom, 184, yb - 10, t, c, True)
    return (svg('0 0 210 60', corps, 'position:absolute;left:0;top:0;width:210mm;height:60mm;overflow:visible')
            + f'<div class="rub">{rubrique}</div><h1 class="ht" style="font-size:{pt}pt{";top:9.6mm" if court else ""}">{titre}</h1>')
def bas_de_page(y):
    """La même feuille, posée en bas de la dernière page."""
    d = f'M-4 {y+7}C26 {y-3} 52 {y+5} 78 {y+1}S130 {y-3} 156 {y+2}S196 {y-2} 214 {y+2}V301H-4Z'
    return plein(feuille(d, -1))

BORD = 'M-4 126C26 112 52 118 78 110S130 96 156 102S196 92 214 98'
def couverture(couleur, niveau, sous, infos, titre, accroches, lieu, haut, corps):
    """couleur : le papier, le titre du magazine, le texte. haut : de combien descendre le paysage (mm)."""
    fond, encre, txt = couleur; feuille = BORD + 'V-4H-4Z'
    return (f'<img src="../decors/{lieu}.jpg" style="position:absolute;left:0;top:{haut}mm;width:210mm;height:297mm;object-fit:cover">'
            + svg('0 0 210 297', DEFS + f'<path d="{feuille}" transform="translate(1 4)" fill="#10202A" opacity=".55" filter="url(#uflou)"/><path d="{feuille}" transform="translate(0 1.5)" fill="#FFFBF0"/><path d="{feuille}" fill="{fond}"/><path d="{feuille}" fill="url(#ugrain)" opacity=".05" style="mix-blend-mode:multiply"/>'
                  + corps + f'<text x="105" y="50" text-anchor="middle" font-size="38" font-weight="700" textLength="186" lengthAdjust="spacingAndGlyphs" fill="{encre}" style="font-family:Lora">Wuertschatz</text>', 'position:absolute;inset:0;width:210mm;height:297mm')
            + f'<div class="une" style="color:{txt}"><p class="uhaut"><span>{sous}</span><span>{infos}</span></p><h1>{titre}</h1><p class="uacc2">{"<br>".join(accroches)}</p>'
            + f'<b class="univ" style="background:{encre};color:{fond if fond != "#FFC72E" else "#FFF8E6"}">{niveau}</b></div>')
CSS_UNE = ('.une{position:absolute;inset:0}.une p{margin:0}.uhaut{position:absolute;left:12mm;right:12mm;top:11mm;display:flex;justify-content:space-between;font-size:12pt;font-weight:600;line-height:1.2}'
           '.une h1{position:absolute;left:12mm;top:60mm;font-family:Lora;font-size:36pt;line-height:1;color:inherit;margin:0;white-space:nowrap}.uacc2{position:absolute;left:12mm;top:78mm;font-size:15pt;font-weight:600;line-height:1.32}'
           '.univ{position:absolute;right:12mm;top:61.5mm;font-size:15pt;line-height:1;font-weight:700;padding:2.2mm 4.6mm}')
PALETTES = dict(n01='--pap:#FFC72E;--ptx:#3A1A08;--acc:#C41627;--exo:#1F6B3A;--ton:#FFF0C4;--or:#FFE08A;--fil:#E9C46A', a1='--pap:#0E5C73;--ptx:#FFF6E0;--acc:#0E5C73;--exo:#C41627;--ton:#E1EEF1;--or:#FBE6B5;--fil:#A9C9D2', a2='--pap:#F4E3BE;--ptx:#33260F;--acc:#B31224;--exo:#2F6B3C;--ton:#F8EDD3;--or:#E6EFD6;--fil:#DCC592', b1='--pap:#4A2444;--ptx:#FFF3E0;--acc:#6B2A5E;--exo:#1F6B5A;--ton:#F4E8F0;--or:#FBE6B5;--fil:#D9BFD2')
# Ce que la une a changé partout : des aplats, des étiquettes droites, aucun métal, aucun rivet.
CSS_PAPIER = '''
.ht{position:absolute;left:12mm;top:15mm;margin:0;font-family:Lora;font-weight:700;line-height:1;color:var(--ptx)!important;white-space:nowrap}
.rub{position:absolute;left:12mm;right:auto;top:8.6mm;margin:0;padding:0;border:0;background:none;box-shadow:none;font-size:12pt;font-weight:600;line-height:1.2;color:var(--ptx);z-index:2}
.rub.seul{top:8mm;border-radius:0;background:var(--acc);color:#FFF8E6;padding:1.2mm 4mm;font-weight:700}
.dech path:last-child{stroke:none}
.folio{height:9mm;gap:3mm;color:#5A4B33}.folio span{width:auto;min-width:9mm;height:9mm;padding:0 1.6mm;background:var(--acc);color:#FFF8E6;font-size:13pt;text-shadow:none}.folio b{margin:0}
.b.ours>h2:first-child{position:static;transform:none;background:none!important;padding:0!important}
'''
