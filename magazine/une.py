"""La première de couverture, commune aux trois magazines.

Une feuille de couleur, celle du numéro, est posée sur un paysage des cartes. Elle porte le titre et
les accroches ; sous son bord découpé, un seul grand sujet en papier. Ni plaque, ni gemme, ni cadre.
Les bêtes n'ont pas d'œil (demande du propriétaire).
"""
import base64
from commun import *
GRAIN = 'data:image/jpeg;base64,' + base64.b64encode((Path(__file__).resolve().parent / 'ornements/grain.jpg').read_bytes()).decode()
DEFS = ('<defs><filter id="uflou" x="-20%" y="-20%" width="140%" height="140%"><feGaussianBlur stdDeviation="1.7"/></filter>'
        f'<pattern id="ugrain" width="34" height="34" patternUnits="userSpaceOnUse"><image href="{GRAIN}" width="34" height="34"/></pattern></defs>')
_n = 0
def sol(x, y, rx, ry=3): return f'<ellipse cx="{x}" cy="{y}" rx="{rx}" ry="{ry}" fill="#0C1A10" opacity=".42" filter="url(#uflou)"/>'
def eclaircir(c, t):
    v = [int(c[i:i + 2], 16) for i in (1, 3, 5)]; cible = 255 if t > 0 else 20
    return '#' + ''.join(f'{round(a + (cible - a) * abs(t)):02X}' for a in v)
def decoupe(nom, x, y, t, c, details='', dessous=''):
    """Un sujet en papier : l'ombre, la tranche de kraft, l'arête qui prend la lumière, l'aplat, ses pièces collées, le grain."""
    global _n; _n += 1; d = M[nom]; k = t / 100; e = .55 / k          # l'arête garde la même épaisseur à toutes les tailles
    return (f'<g transform="translate({x} {y}) scale({k})"><defs><clipPath id="ud{_n}"><path d="{d}" clip-rule="evenodd"/></clipPath></defs>{dessous}'
            f'<path d="{d}" transform="translate({3.2/k:.2f} {2.4/k:.2f})" fill="#10202A" opacity=".4" fill-rule="evenodd" filter="url(#uflou)"/>'
            f'<path d="{d}" transform="translate({.5/k:.2f} {.9/k:.2f})" fill="{TRANCHE}" fill-rule="evenodd"/><path d="{d}" fill="{eclaircir(c, .42)}" fill-rule="evenodd"/>'
            f'<g clip-path="url(#ud{_n})"><path d="{d}" transform="translate({e:.2f} {e:.2f})" fill="{c}" fill-rule="evenodd"/>{details}'
            f'<rect x="-60" y="-60" width="120" height="120" fill="url(#ugrain)" opacity=".13" style="mix-blend-mode:multiply"/></g></g>')
def colle(d, c, o=1):
    """Une pièce de papier plus petite, collée sur le sujet : son ombre, puis elle."""
    return f'<path d="{d}" transform="translate(.5 .8)" fill="#1A0D00" opacity=".28"/><path d="{d}" fill="{c}" opacity="{o}"/>'
def cheval(x, y, t, c='#A93A24'):
    f = eclaircir(c, -.42)
    return decoupe('cheval', x, y, t, c, colle('M-60-20H-34L-31-10Q-35-6-34 0V60H-60Z', f) + colle('M8-15Q18-22 24-32Q32-40 48-38L45-31Q38-33 33-26Q31-21 27-19Q26-14 21-12Q19-8 14-8Q13-12 8-12Z', f)
                   + colle('M-40 39H-26V50H-40Z M-10 34L2 36V44H-10Z M14 39H26V50H14Z M26 26H33V36H26Z', '#3B1D14') + colle('M41-12Q46-15 50-14V-6H40Z', eclaircir(c, .3)))
def chat(x, y, t, c=ORANGE):
    f = eclaircir(c, -.3)
    return decoupe('chat', x, y, t, c, ''.join(colle(f'M{a}-4L{a+4}-4L{a+3} 9Q{a+1.6} 13 {a+1} 8Z', f) for a in (-22, -12, -2, 8)) + colle('M-46-14L-34-17V-11L-45-8Z M-44-27L-36-23V-17L-46-20Z M-33-34L-22-34V-22H-29L-31-27Z', f)
                   + colle('M36 4L46 2V10H34Z M-1 40H12V50H-1Z M38 40H52V50H38Z M-26 42H-12V50H-26Z', '#FFF3DC'))
def chien(x, y, t, c='#C9782E'):
    f = eclaircir(c, -.5)
    return decoupe('chien', x, y, t, c, colle('M-40 14Q-30-4 0-7L17-9L24-14L22-4Q10 4-6 4Q-24 4-32 16Q-36 26-46 32Z', f) + colle('M30-30H42L38-15L31-17Z M42-7L52-6V3H40Z', f) + colle('M24 4Q32 2 34 4L22 22L18 24Q18 12 24 4Z', '#F3D3A0'))
def lapin(x, y, t, c='#7A6A8E'):
    return decoupe('lapin', x, y, t, c, colle('M1-42Q6-41 8-30L9-26L6-27Q1-34 1-42Z', '#E9B7C0') + colle('M-34 44V20Q-28 10-14 14Q2 20 0 36L-2 50H-34Z', eclaircir(c, .14)) + colle('M18-2Q27 0 24 9Q20 16 16 20Q15 6 18-2Z', '#F4EDE4') + colle('M-40 30Q-26 26-26 36Q-28 44-40 42Z', '#FFFBF2'))
def hirondelle(x, y, t, c='#123C78'):
    return decoupe('hirondelle', x, y, t, c, colle('M22-22L34-22V-12L22-9Q18-14 22-22Z', '#C4472B') + colle('M6-4Q16-8 27-8L25 6Q14 2 6 6Z', '#F6EEDD'))
def tram(x, y, t, c=ROUGE):
    vitres = '<rect x="-46" y="18" width="82" height="24" rx="1" fill="#17404F"/><path d="M-46 36L-24 18H-16L-38 42H-46Z M-6 28L4 18H9L-1 28Z M14 42L32 18H36V24L22 42Z" fill="#8FC7D2" opacity=".55"/>'
    return decoupe('tram', x, y, t, c, colle('M-60 12H60V17.6H-60Z', '#FFF3DC') + colle('M-60 32H60V35.4H-60Z', '#FFF3DC') + colle('M-60 42.6H60V50H-60Z', '#2B2A2E') + '<circle cx="42.6" cy="39" r="1.7" fill="#FFE28A"/><circle cx="-43.6" cy="39" r="1.7" fill="#FFE28A"/>', vitres)
def bus(x, y, t, c=ROUGE):
    vitres = '<path d="M-41 11.5H42L46.4 28H-46Z" fill="#17404F"/><path d="M-40 28L-28 11H-22L-34 28Z M-10 28L2 11H6L-6 28Z M22 28L34 11H40L28 28Z" fill="#8FC7D2" opacity=".55"/><path d="M-36 42V34Q-24 26-13 34V42Z M16 42V34Q27 26 38 34V42Z" fill="#1B1A1E"/>'
    roues = ''.join(f'<circle cx="{a}" cy="41" r="6.6" fill="#2B2A2E"/><circle cx="{a}" cy="41" r="3" fill="#D9DEE2"/>' for a in (-24.4, 27.2))
    return decoupe('bus', x, y, t, c, colle('M-60 6H60V12H-60Z', '#FFF3DC') + colle('M-60 28.4H60V31H-60Z', '#FFF3DC') + roues + '<circle cx="46" cy="35" r="1.8" fill="#FFE28A"/><rect x="-49" y="33.4" width="2.6" height="3" fill="#FFB199"/>', vitres)
def route(haut, c='#6E6A63'):
    """Une route en papier au premier plan, son bas-côté et ses tirets."""
    b = lambda q: f'M-4 {haut+q}C40 {haut-4+q} 90 {haut+3+q} 130 {haut-1+q}S190 {haut-4+q} 214 {haut-1+q}'
    return (f'<path d="{b(-5)}V300H-4Z" fill="#10202A" opacity=".45" filter="url(#uflou)"/><path d="{b(-3.4)}V300H-4Z" fill="{TRANCHE}"/><path d="{b(-2.6)}V300H-4Z" fill="#7DB548"/><path d="{b(0.6)}V300H-4Z" fill="#4B463F"/><path d="{b(1.6)}V300H-4Z" fill="{c}"/>'
            f'<path d="{b(1.6)}V300H-4Z" fill="url(#ugrain)" opacity=".3" style="mix-blend-mode:multiply"/><path d="{b(17)}" fill="none" stroke="#F6EEDD" stroke-width="1.5" stroke-dasharray="13 9"/>')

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
