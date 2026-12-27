"""La famille de Léa : les personnages du magazine dans d'autres couleurs, et un bébé. Chaque portrait se pose comme pp()."""
import re
import personnages as P
from personnages import *

def variante(base, couleurs, barbe=None, **q):
    """[base] : une fonction de personnages.py ; [couleurs] : {ancienne: nouvelle}, avant le calcul des ombres. [barbe] : False pour l'enlever."""
    import inspect
    src = inspect.getsource(base)
    for a, b in couleurs.items(): assert a in src, a; src = src.replace(a, b)
    if barbe is False: src = re.sub(r", barbe='#[0-9A-F]+'", '', src)
    if q.get('sans_lunettes'): src = re.sub(r"\n    v \+= '<g fill=\"#fff\" fill-opacity.*", '', src).replace('age=True', 'age=False')
    if q.get('age'): src = src.replace("forme='forte'", "age=True, forme='forte'")
    ns = dict(vars(P)); exec(src, ns); return ns[base.__name__]
QUI.update(
    papp=variante(tom, {'#B4702A': '#5A3B22', '#1B4A73': '#3F6B4A', '#C98A48': '#6B4A30', '#8A5520': '#4A3018', '#FBEBCB': '#F2E3C4'}),
    mamm=variante(dame, {'#CDD1D7': '#7A4524', '#A4AAB4': '#5E3319', '#9EA5B0': '#4A2712', '#8E939C': '#5A3A1E', '#6B4A9E': '#B5472F', "'#FFFFFF', .42": "'#9A6238', .42"}, sans_lunettes=True),
    bopi=variante(tom, {'#B4702A': '#C6CAD0', '#1B4A73': '#7A4B2E', '#C98A48': '#D5D8DC', '#8A5520': '#9A9FA8', '#FBEBCB': '#DCE6EA'}, age=True),
    bomi=dame,
    schwester=variante(lea, {'#5C2F1C': '#C08A3E', '#CF2030': '#2A7F8C', '#5A3A1E': '#8A6428'}),
    brudder=variante(tom, {'#B4702A': '#5C2F1C', '#1B4A73': '#C4711F', '#8A5520': '#4A2614', '#FBEBCB': '#FFF6E4'}, barbe=False),
    tatta=variante(dame, {'#CDD1D7': '#A8452A', '#A4AAB4': '#84331D', '#9EA5B0': '#6E2814', '#8E939C': '#7A3A20', '#6B4A9E': '#2F6F5B', "'#FFFFFF', .42": "'#D07A52', .42"}, sans_lunettes=True),
    monni=variante(tom, {'#B4702A': '#2B211C', '#1B4A73': '#6A2C48', '#C98A48': '#3A2C24', '#8A5520': '#221813', '#FBEBCB': '#E9DCC4'}))
QUI.update(doktesch=variante(lea, {'#CF2030': '#F1F5F6', '#5C2F1C': '#2B211C', '#17404F': '#2F7F8C', '#5A3A1E': '#3A2C24'}))
def stetho(x, y, k=1):
    """Le stéthoscope, posé sur un personnage dessiné en [x, y] à l'échelle [k]."""
    return f'<g transform="translate({x} {y}) scale({k})">' + fil('M-6.6-19C-9-8-6 2 0 5C6 2 8.6-8 6.4-19M0 5C0 12 6 13 7.4 18', '#1D3A46', 1.5) + pose('M4.4 20.4a3 3 0 1 0 6 0a3 3 0 1 0-6 0Z', '#B9C4CB') + '</g>'
# ---------- de quoi se soigner ----------
def sirop(x, y, t):
    k = t / 50; return f'<g transform="translate({x} {y}) scale({k:.3f})">' + pose('M-13 0V-28Q-13-34-6-36V-42H6V-36Q13-34 13-28V0Z', '#8A4B2A') + pose('M-8-42V-50H8V-42Z', '#F5F1E6') + pose('M-13-25H13V-7H-13Z', '#FFF6E0') + plat('M-3-22H3V-19H6V-13H3V-10H-3V-13H-6V-19H-3Z', '#C41627') + fil('M-10-28V-31', '#D9A47A', 1.6) + '</g>'
def pilules(x, y, t):
    k = t / 40; return f'<g transform="translate({x} {y}) scale({k:.3f})">' + pose('M-26 0V-22H26V0Z', '#2F7F8C') + pose('M-26-22L-20-29H32L26-22Z', '#4FA3AF') + pose('M26 0V-22L32-29V-7Z', '#1F5F69') + plat('M-21-17H-1V-5H-21Z', '#FFF6E0') + plat('M-18-13H-4V-11H-18ZM-18-9H-8V-7H-18Z', '#2F7F8C') + ''.join(f'<ellipse cx="{a}" cy="-11" rx="4.6" ry="4.6" fill="#fff" stroke="#1F5F69" stroke-width=".6"/><path d="M{a-3}-11H{a+3}" stroke="#9FB4BC" stroke-width=".8"/>' for a in (6, 18)) + '</g>'
def tisane(x, y, t, vap=True):
    k = t / 40; return f'<g transform="translate({x} {y}) scale({k:.3f})">' + fil('M13-20C24-22 24-6 11-7', '#B31224', 3) + pose('M-15-26H15L12-3Q11 0 8 0H-8Q-11 0-12-3Z', '#C41627') + plat('M-13.4-26H13.4V-23.6Q0-21-13.4-23.6Z', '#7A4A16') + pose('M-13.6-15.5H13.6L13-10H-13Z', '#FFF6E0') + (fil('M-5-31Q-9-35-5-39T-5-46M5-31Q1-35 5-39T5-46', '#FFFFFF', 2, .8) if vap else '') + '</g>'
def thermo(x, y, t, r=0):
    k = t / 60; return f'<g transform="translate({x} {y}) rotate({r}) scale({k:.3f})">' + pose('M-3.4-56Q0-61 3.4-56V-14Q7-11 7-6Q7 0 0 0Q-7 0-7-6Q-7-11-3.4-14Z', '#F5F1E6') + '<circle cy="-6" r="4.6" fill="#C41627"/>' + fil('M0-7V-42', '#C41627', 2.2) + fil('M3.2-46H.8M3.2-40H.8M3.2-34H.8M3.2-28H.8M3.2-22H.8', '#4A5A6A', .8) + '</g>'
def bebe(x, y, t):
    """Un nourrisson emmailloté, les yeux fermés ; [t] : hauteur en mm, [x, y] : milieu du bas."""
    p = '#F0C6A6'; c = '#8FC3D6'; f = eclaircir(c, -.2)
    o = pose('M0 0C-15 0-21-10-19-22C-17-34-9-40 0-40C9-40 17-34 19-22C21-10 15 0 0 0Z', c) + plat('M9-1C17-5 21-13 19-22C17.4-31 12-37 6-39.4C14-28 15-12 9-1Z', f, .5)
    o += pose('M-15-37C-17-52-9-62 0-62C9-62 17-52 15-37C13-28 7-24 0-24C-7-24-13-28-15-37Z', c) + pose('M-11-39C-11.6-50-6-55 0-55C6-55 11.6-50 11-39C10-31 5.6-28 0-28C-5.6-28-10-31-11-39Z', p)
    o += fil('M-7-40Q-4.6-37.6-2.2-40M2.2-40Q4.6-37.6 7-40', '#5A3A2A', .9) + fil('M-2.6-33.4Q0-31 2.6-33.4', '#B5584A', .9) + fil('M-.8-37.2Q0-36.2 .8-37.2', eclaircir(p, -.3), .7) + '<circle cx="-7.4" cy="-35.6" r="2" fill="#E2705A" opacity=".35"/><circle cx="7.4" cy="-35.6" r="2" fill="#E2705A" opacity=".35"/>'
    o += fil('M-2-54C1-57 4-54.6 2-52', '#7A4B2E', 1) + fil('M-18-20Q0-8 18.6-24M-14-7Q2-2 18-14', f, .8)
    return f'<g transform="translate({x} {y}) scale({t/62:.4f})">{o}</g>'
def maison(x, y, t):
    o = pose('M-20 0V-24H20V0Z', '#F3E2BC') + pose('M-24-23L0-46L24-23Z', '#4A5A6A') + fil('M-18-27H18M-13-32H13M-8-37H8', '#36444F', .7) + pose('M9-41V-48H14V-36Z', '#B5583C')
    o += pose('M-5 0V-14H5V0Z', '#1F7350') + '<circle cx="3" cy="-7" r=".9" fill="#E6B95C"/>' + ''.join(pose(f'M{a}-18H{a+8}V-9H{a}Z', '#9FD0E0') + fil(f'M{a+4}-18V-9M{a}-13.5H{a+8}', '#FFF6E0', .8) for a in (-16, 8))
    return f'<g transform="translate({x} {y}) scale({t/48:.4f})">{o}</g>'
def portrait(qui, x, y, t=100):
    """Le buste seul, pour une carte à découper ou un cadre : [t] = 100 remplit une vignette de 120."""
    return f'<g transform="translate({x} {y})">{perso(qui, 0, 50*t/100, 1.72*t/100)}</g>'
def cadre(x, y, l, h, qui, fond='#BFE0E6', bois='#8A5A33', rot=0, ident=[0]):
    """Une photo de famille encadrée : [x, y] est le milieu du cadre."""
    ident[0] += 1; k = h / 34
    return (f'<g transform="translate({x} {y}) rotate({rot})">' + pose(f'M{-l/2-1.6} {-h/2-1.6}H{l/2+1.6}V{h/2+1.6}H{-l/2-1.6}Z', bois) + f'<rect x="{-l/2}" y="{-h/2}" width="{l}" height="{h}" fill="{fond}"/>'
            + f'<clipPath id="cad{ident[0]}"><rect x="{-l/2}" y="{-h/2}" width="{l}" height="{h}"/></clipPath><g clip-path="url(#cad{ident[0]})">' + (bebe(0, h/2 + 1, h * .86) if qui == 'bebe' else perso(qui, 0, h/2 + 26*k*.62, .82*k)) + '</g></g>')
