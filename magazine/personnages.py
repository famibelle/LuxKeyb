"""Les personnages des magazines, en papier découpé : visage de trois quarts, bras, vêtements en pièces collées.

Repère : l'épaule à y = -17, le sommet du crâne à -53, la coupe à la hanche à y = 20. Le visage regarde à droite."""
from une import eclaircir

_n = 0
def pose(d, c, o=1.0):
    """Une pièce de papier : son ombre, l'arête qui prend la lumière, l'aplat."""
    return (f'<path d="{d}" transform="translate(.7 .8)" fill="#10202A" opacity=".1"/><path d="{d}" transform="translate(.3 .4)" fill="#10202A" opacity=".2"/>'
            f'<path d="{d}" fill="{c}" stroke="{eclaircir(c, .3)}" stroke-width=".28" stroke-linejoin="round"/>')
def plat(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' opacity="{o}"' if o != 1 else '') + '/>'
def fil(d, c, w, o=1): return f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"' + (f' opacity="{o}"' if o != 1 else '') + '/>'
def main(x, y, r, c, ouverte=False, miroir=False):
    """Une main : ouverte (elle salue), ou repliée (elle tient, elle pend)."""
    if ouverte: d = 'M-2.3 0C-2.7-2-2.9-3.4-2.8-4.6L-3.5-8.3Q-3.5-9.3-2.8-9.3Q-2.2-9.3-2-8.4L-1.4-5.6L-1.5-9.9Q-1.4-10.8-.7-10.8Q0-10.8.1-9.9L.2-5.7L.9-9.5Q1.1-10.3 1.8-10.2Q2.4-10 2.3-9.1L1.8-5L3.1-7.4Q3.6-8.1 4.1-7.7Q4.5-7.3 4.2-6.6L2.9-3.2Q2.5-1.4 2 0Z M-2.4-1.2L-5-3.9Q-5.5-4.7-4.9-5.1Q-4.3-5.4-3.7-4.8L-2.3-3.5Z'
    else: d = 'M-2.1 0C-2.6 1.6-2.7 3.4-2 5.2Q-1.3 6.9.4 6.8Q2.4 6.6 2.7 4.5Q2.9 2 2.1 0Z M1.8 1.2Q3.9 2.2 3.7 4.3Q3.5 5.5 2.7 5.2Q2 4.8 2.2 3.6Z'
    traits = '' if ouverte else fil('M-.9 4.4V6.2M.5 4.5V6.4', eclaircir(c, -.28), .22)
    return f'<g transform="translate({x} {y}) rotate({r}) scale({-1 if miroir else 1} 1)">{pose(d, c)}{traits}</g>'
def bras(ep, coude, poignet, c, l=(8.4, 6.4), manchette=None):
    """Une manche : du haut du bras au poignet, qui s'affine, avec un pli au coude."""
    import math
    def cote(a, b, w): n = math.hypot(b[0]-a[0], b[1]-a[1]) or 1; return -(b[1]-a[1])/n*w/2, (b[0]-a[0])/n*w/2
    u, v = cote(ep, coude, l[0]), cote(coude, poignet, l[1]); m = ((u[0]+v[0])/2*1.06, (u[1]+v[1])/2*1.06)
    P = lambda p, q, s: f'{p[0]+s*q[0]:.2f} {p[1]+s*q[1]:.2f}'
    e = (ep[0]*2-coude[0], ep[1]*2-coude[1]); k = lambda s: f'{ep[0]+s*u[0]+(ep[0]-coude[0])*.16:.2f} {ep[1]+s*u[1]+(ep[1]-coude[1])*.16:.2f}'
    d = f'M{P(ep,u,1)}Q{P(coude,m,1.12)} {P(poignet,cote(coude,poignet,l[1]*.82),1)}L{P(poignet,cote(coude,poignet,l[1]*.82),-1)}Q{P(coude,m,-1.12)} {P(ep,u,-1)}C{k(-1)} {k(1)} {P(ep,u,1)}Z'
    o = pose(d, c)
    if manchette:
        q = cote(coude, poignet, l[1]*.98); t = (poignet[0]-(poignet[0]-coude[0])*.16, poignet[1]-(poignet[1]-coude[1])*.16)
        o += pose(f'M{P(t,q,1)}L{P(poignet,q,1)}L{P(poignet,q,-1)}L{P(t,q,-1)}Z', manchette)
    return o

def bras_leve(x, y, c, cf, peau):
    """Le bras qui salue : deux pièces, comme un pantin articulé au coude."""
    return pose(f'M{x-5.6} {y+7.4}Q{x-7.4} {y+13} {x-4.6} {y+15.6}Q{x-1.4} {y+17.6} {x+1.2} {y+13.6}L{x+5} {y+4}Q{x+5} {y-3} {x} {y-3.4}Q{x-3.6} {y-2.8} {x-5.6} {y+7.4}Z', c) \
        + pose(f'M{x-13.6} {y-5.4}L{x-8.4} {y+13.4}Q{x-5.6} {y+17.6} {x-1.8} {y+15}Q{x+.6} {y+11.6} {x-1.8} {y+8}L{x-8.2} {y-7.4}Z', c) + pose(f'M{x-14} {y-6.6}L{x-13} {y-2.8}L{x-6.6} {y-5}L{x-8} {y-8.8}Z', cf) + main(x-10.9, y-7.2, -14, peau, True)
def tete(d): return f'<g transform="translate(0 2.4)">{d}</g>'

# ---------- la tête ----------
VISAGE = 'M-6.4-42C-6.6-50 7.6-51 7.9-43.6C8.1-41.8 7.5-41 7.7-39.9C8.3-38.6 8.5-37.3 8.1-35.8C7.5-32.7 5.9-29.7 3.5-28.5C1.6-27.7-.8-28.5-2.8-30.3C-4.9-32.2-6-34-6.2-36.6Z'
def visage(peau, iris='#4A2E1A', levres='#B5483F', age=False, barbe=None, sourcil='#3A2214'):
    f = eclaircir(peau, -.26); global _n; _n += 1
    o = pose('M-4.4-34V-25.9Q-1-19.9 5-25L4.2-31Z', peau) + plat('M-4.4-32.4Q-1-27.6 3.6-27.6L4.3-28.6L4.6-26.4Q0-24.8-4.4-29.4Z', f, .75)          # le cou et l'ombre du menton
    o += pose('M-5.4-39.8Q-8.2-40.6-8-37.6Q-7.7-34.8-5.6-35.2Z', peau) + fil('M-6.9-38.5Q-7.2-37-6.2-36.4', f, .35)                             # l'oreille
    o += pose(VISAGE, peau)
    if barbe: o += plat('M-6.2-38C-5.8-33.6-4.9-32.2-2.8-30.3C-.8-28.5 1.6-27.7 3.5-28.5C5.9-29.7 7.4-32.4 8-35.4Q6.8-34.4 5-34.3Q2.6-34.6 1.2-33.4Q-1.8-32.8-3.6-35.6Q-5-37.4-6.2-38Z', barbe)
    o += plat('M-4.6-35.9A2.1 1.5 0 1 0-.4-35.9A2.1 1.5 0 1 0-4.6-35.9Z', '#D9483B', .16)
    o += plat('M4.6-40.3Q5.3-38.2 6.5-36.5Q6.7-35.5 5.5-35.3Q4.4-35.2 3.7-35.7Q4.9-36 4.9-36.8Q4.9-38.4 4.6-40.3Z', f, .8)                    # le nez
    for cx, w in ((1.1, 1.55), (6.55, 1.05)):                                                                                                    # les yeux, sous leurs paupières
        o += plat(f'M{cx-w}-38.9Q{cx}-40.3 {cx+w}-39Q{cx}-37.9 {cx-w}-38.9Z', '#FFFDF7') + f'<ellipse cx="{cx+.12*w:.2f}" cy="-39.05" rx="{.5*w:.2f}" ry=".68" fill="{iris}"/>'
        o += fil(f'M{cx-w-.15:.2f}-38.9Q{cx}-40.4 {cx+w}-39.1', '#2A1A12', .42) + fil(f'M{cx-w-.1:.2f}-41.5Q{cx-.1:.2f}-42.6 {cx+w+.1:.2f}-41.7', sourcil, .62)
    o += plat('M1.5-33.3Q3-33.9 4.2-33.6Q5.4-33.9 6.4-33.6Q4.6-30.7 1.5-33.3Z', levres) + plat('M2.2-33.1Q4.2-32.9 5.9-33.3Q4.4-32.1 2.2-33.1Z', '#FFFDF7')  # le sourire
    if age: o += fil('M-1.2-38.2L-2.2-37.6M-1.1-37.6L-1.9-36.8M.6-34.6Q0-33.6.3-32.6', f, .3)
    return o

# ---------- les quatre personnages ----------
def lea(geste='bas'):
    p, c, h = '#EDBB95', '#5C2F1C', '#D3202F'; cl = eclaircir(c, .16); f = eclaircir(h, -.2)
    o = tete(pose('M-7.6-46C-12-40-10.6-30-13-22C-13.8-18.6-10-16-6-17L7-19C10.6-20 10-25 9.2-28C8.4-33 9.6-40 8.4-45Z', eclaircir(c, -.18)))
    o += bras((14.2, -13.4), (17, 0), (13.4, 11), f) + main(13.2, 10.6, 8, p)
    o += pose('M-6-22.5C-9-19.5-14.6-19.4-16.4-15.6C-17-9-13.6-3-13.4 4L-14.4 20H14L13-1C14.4-6 16.4-10 15.6-15.4C13.8-19 9-19.6 5.6-22.5Z', h)              # le manteau
    o += pose('M-4.6-22.6L1.6-9L5-22.4Q0-18-4.6-22.6Z', '#FFF6E4') + fil('M-3-19.4L3.8-19.2M-1.8-16.8L3.2-16.6M-.7-14.2L2.5-14', '#17404F', .7)                 # la marinière
    o += pose('M-5.2-23.6L-9.6-19.4L-7.4-15.6L-9-13.8L1.4-5.2L1.7-9.4Z M5.4-23.4L9.2-19.2L7-15.4L8.2-13.6L2-5.4L1.7-9.4Z', f) + fil('M1.7-5V20', eclaircir(h, -.35), .45)
    o += ''.join(f'<circle cx="4.4" cy="{y}" r=".95" fill="#FFE9B8" stroke="{f}" stroke-width=".25"/>' for y in (0, 7.4, 14.8)) + fil('M-10.6 9.4L-3.4 10.4M7.4 10.4L11 9.6', eclaircir(h, -.35), .5)
    corps, o = o, ''
    o += visage(p, '#5A3A1E')
    o += pose('M3.4-50.4C-3-54.4-11.4-50-10.4-41C-10-35.6-12-31-12.6-25.4C-13-21-9.6-19.6-7.4-21.6C-5-24-6.6-28.4-6.2-32.6C-6.1-36-6.6-38-5-41.4C-3.4-44.6.4-45.6 3.4-50.4Z', c) + pose('M2.4-50.8C7-52.4 10.6-47.6 9.6-41.8C9.2-37.6 10.8-33.6 10-28.6C8.4-31.6 8-34.6 8-38.4C7.8-43 6.4-46.4 2.4-50.8Z', c)
    o += fil('M1.4-50C-4-49.4-8.4-46-8.4-40C-8.4-34-10.6-29-10.6-24.6M-1-47.6C-5-46-6.6-43-7-39.4M5.6-49C8-46 8.6-42.6 8.7-38', cl, .4)
    o = corps + tete(o)
    if geste == 'salut': o += bras_leve(-13.6, -12.8, h, f, p)
    elif geste == 'tenir': o += bras((-13.4, -13), (-17.4, 1), (-3.6, 3.4), h, manchette=f) + main(-4.4, 3.2, -78, p)
    else: o += bras((-13.6, -13), (-18.2, 0), (-14.6, 12.4), h, manchette=f) + main(-14.4, 12, -6, p, miroir=True)
    return o
def tom(geste='bas'):
    p, c, h = '#F3CDAA', '#B8772A', '#17446B'; f = eclaircir(h, -.24); cl = eclaircir(c, .28)
    o = bras((15.6, -12.8), (18.6, .6), (14.6, 12), f) + main(14.4, 11.6, 6, p)
    o += pose('M-6-22.5C-10-19.6-16-19.4-17.8-15.2C-18.4-8-15.6-2-15.4 5L-15.6 20H15.6L15-1C16-6 17.8-10 17-15C15-19 9.6-19.6 5.6-22.5Z', '#FFF1D6')              # le pull
    o += pose('M-5.4-23.6Q0-17.6 5.6-23.4L6.2-20.8Q.4-15.4-6.2-20.8Z', '#E9CF9E')
    o += ''.join(fil(f'M-7 {y}Q1 {y+1.4} 10 {y}', '#E3C893', .4) for y in (-10, -4, 2, 8, 14))
    o += pose('M-6.4-23C-10-19.6-16-19.4-17.8-15.2C-18.4-8-15.6-2-15.4 5L-15.6 20H-5.4C-5-6-3.6-14-6.4-23Z', h) + pose('M6.4-22.8C10-19.4 15-19 17-15C17.8-10 16-6 15-1L15.6 20H9.4C9-6 7.4-14 6.4-22.8Z', h)
    o += pose('M-6.4-23.6L-10.4-19.6L-8.4-13L-5-10Q-4.6-16-6.4-23.6Z M6.6-23.4L10-19.4L9.4-13.4L7.4-10.6Q7.4-17 6.6-23.4Z', f) + fil('M-13.4 9L-7.8 9.6M11 9.6L14 9', eclaircir(h, .3), .45) + fil('M-6.2-9Q-5.8 6-6.3 19.4M9.3-9Q10 6 10.2 19.4', eclaircir(h, .3), .3)
    corps, o = o, ''
    o += visage(p, '#2E6F99', '#B9584A', barbe='#D9A368', sourcil='#8A5520')
    o += pose('M-7.4-36.4C-10-40-10.4-47-6-50.6C-3.6-53.4 1-52.4 3-53.4C7-53.6 10.6-50.6 9.6-46.6C9.4-44.6 8.8-43.6 8-42.4C7.4-45 5.6-46.2 3.4-46C-.4-45.6-2.6-46.4-4.2-44.4C-5.4-42.6-5-40.4-5.8-39.4Q-6.8-39.6-7.4-36.4Z', c)
    o += fil('M-7.6-43C-7-48-3-50.6 1.6-49.6M-4-46.6C-1-49 3-48.4 7-49.8M3-51.4C5.6-51.4 8-50 8.4-47.4', cl, .4)
    o = corps + tete(o)
    if geste == 'salut': o += bras_leve(-15, -12.6, h, f, p)
    else: o += bras((-15, -12.8), (-19.6, .6), (-16, 13), h, manchette=f) + main(-15.8, 12.6, -6, p, miroir=True)
    return o
def vendeur(geste='bas'):
    p, c, h = '#A8683E', '#231A18', '#FFF8EA'; o = bras((15.6, -12.8), (19.4, -1), (12.4, 6.4), '#F1E4CB') + main(12.8, 6, 50, p)
    o += pose('M-6-22.5C-10-19.6-16-19.4-17.8-15.2C-18.4-8-15.6-2-15.4 5L-15.6 20H15.6L15-1C16-6 17.8-10 17-15C15-19 9.6-19.6 5.6-22.5Z', h)
    o += pose('M-8.6-10H10.4L12.6 20H-12.4Z', '#1F6B4A') + fil('M-8-10L-6.6-21.6M9.8-10L6.8-21.4', '#1F6B4A', 1.7) + fil('M-7.4-8.4H9.2', '#8FC2A2', .4) + pose('M-4 3H6.4V11Q1.2 13-4 11Z', '#2C7F5B')
    o += pose('M-5.4-23.6L-7.8-19L-1.6-16.6L.8-19.6Z M5.4-23.4L7.8-18.8L3-16.6L.8-19.6Z', h)
    corps, o = o, ''
    o += visage(p, '#2A1A12', '#7A2E28', sourcil='#1B1210')
    o += pose('M-6.6-36.6C-8.4-38.4-9.4-40-8.8-41.8C-10.4-43.6-9.6-46.4-7.8-47.2C-7.8-50-5-51.6-3-51C-1.4-53.4 2-53.6 3.4-52C6-52.8 8.4-51 8.4-48.8C10.4-47.6 10.2-44.4 8.6-43C7.6-45.6 6.4-46.6 4.4-46.2C2.6-47.2 1-46-.4-46.4C-2.4-46.4-3.6-45.6-4.4-44C-5.6-43-5-41-5.8-39.8Z', c)
    o += fil('M-7-44Q-5.6-45.6-6-47.4M-3.6-48Q-2-49-2.2-50.4M1-48.6Q2.8-49.4 2.8-51M5.4-48.4Q7-48.6 7-50', eclaircir(c, .3), .4)
    o = corps + tete(o)
    return o + bras((-15, -12.8), (-19.6, .4), (-9.6, 7), h, manchette='#E8D8B8') + main(-10.4, 6.4, -60, p)
def dame(geste='bas'):
    p, c, h = '#EDC2A2', '#C9CDD3', '#6B4A9E'; f = eclaircir(h, -.24); o = tete(pose('M-7-46C-11.4-41-10.6-34-10.8-29.6C-9-26.4-5-27-3-28.4L6-30C9.4-31 10.6-38 8.6-45Z', '#A9AFB8'))
    o += bras((14.2, -13), (17.4, .6), (13.4, 12), f) + main(13.2, 11.6, 8, p)
    o += pose('M-6-22.5C-9-19.6-14.8-19.4-16.6-15.4C-17.4-8-14.6-2-14.6 5L-15 20H14.6L14-1C15-6 16.8-10 15.8-15C14-19 9-19.6 5.6-22.5Z', '#FBE9CF')
    o += pose('M-6.4-23C-10-19.6-14.8-19.4-16.6-15.4C-17.4-8-14.6-2-14.6 5L-15 20H-2.4C-2.2-2-3-14-6.4-23Z', h) + pose('M6.2-22.8C9.4-19.4 14-19 15.8-15C16.8-10 15-6 14-1L14.6 20H5.4C5.4-2 6.6-14 6.2-22.8Z', h) + fil('M-3.8-14Q-2.4 2-3.4 19.4M6-14Q5.2 2 6.4 19.4', eclaircir(h, .3), .4)
    corps, o = o, ''
    o += visage(p, '#4B6B52', '#B0413E', age=True, sourcil='#8E939C')
    corps += ''.join(f'<circle cx="{a}" cy="{b}" r=".85" fill="#FFFDF7" stroke="#B9A98C" stroke-width=".2"/>' for a, b in ((-4.2,-21.6),(-2.6,-20.2),(-.8,-19.4),(1.2,-19.3),(3,-20),(4.6,-21.3)))
    o += pose('M4.4-50.8C-2.4-54.4-11-50.4-10.4-42C-10.4-37.6-12.4-33.4-10.8-29.4C-9.4-27.2-6.4-28-5.6-30.6C-4.8-33.6-6.6-37-5-41C-3.6-44.4 1.4-44.6 4.4-50.8Z', c) + pose('M3.4-51C8-52.2 11.2-47.4 9.8-41.6C9.4-38.6 10.4-35 8.6-32C7.8-34.6 8.2-37 7.9-40C7.6-44 6.4-47 3.4-51Z', c) + fil('M2-50C-4-49.6-8.6-46-8.4-40.4C-8.4-36-10-33-9.4-30M-.6-47.4C-4.6-46-6.4-43-6.8-39', '#FFFFFF', .4)
    o += '<g fill="#fff" fill-opacity=".18" stroke="#7A2230" stroke-width=".5"><rect x="-1.3" y="-41" width="4.7" height="4" rx="1.6"/><rect x="5.1" y="-41" width="3.1" height="4" rx="1.3"/><path d="M3.4-39.4Q4.2-40 5.1-39.4M-1.3-39.4L-6-38.8" fill="none"/></g>'
    o = corps + tete(o)
    if geste == 'montrer': o += bras_leve(-13.8, -12.8, h, f, p)
    else: o += bras((-13.8, -12.8), (-18.4, .4), (-14.8, 12.6), h, manchette=f) + main(-14.6, 12.2, -6, p, miroir=True)
    return o
QUI = dict(lea=lea, tom=tom, vendeur=vendeur, dame=dame)
def perso(qui, x, y, k=1, inv=False, geste='bas'):
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{QUI[qui](geste)}</g>'
