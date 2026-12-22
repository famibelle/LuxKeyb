"""Les personnages des magazines, en papier découpé : visage de trois quarts, bras, vêtements en pièces collées.

Repère : le sommet du crâne à y = -52, l'épaule à -16, le coude à 9, le poignet au repos à 31, le bas du dessin à 60.
Une main au repos arrive à mi-cuisse : dans une fenêtre coupée à la taille, elle ne se voit pas, et c'est normal.
Le visage regarde à droite ; le bras proche est donc celui de gauche."""
import math
from une import eclaircir

def ombre(d, w=0):
    s = f' stroke="#10202A" stroke-width="{w}" stroke-linejoin="round"' if w else ''
    return f'<path d="{d}" transform="translate(.8 .9)" fill="#10202A"{s} opacity=".1"/><path d="{d}" transform="translate(.35 .45)" fill="#10202A"{s} opacity=".18"/>'
def pose(d, c, l=.3):
    """Une pièce de papier : son ombre, l'arête qui prend la lumière, l'aplat."""
    return ombre(d) + f'<path d="{d}" fill="{c}" stroke="{eclaircir(c, l)}" stroke-width=".26" stroke-linejoin="round"/>'
def plat(d, c, o=1): return f'<path d="{d}" fill="{c}"' + (f' opacity="{o}"' if o != 1 else '') + '/>'
def fil(d, c, w, o=1): return f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round"' + (f' opacity="{o}"' if o != 1 else '') + '/>'
def fondu(formes, c, l=.3, bords=None):
    """Plusieurs formes d'une seule pièce : les ombres, puis les arêtes, puis les aplats, sans couture entre elles."""
    b = bords or formes; tous = lambda f, a: ''.join(f'<path d="{d}" {a}/>' for d in f)
    return ''.join(f'<g transform="translate({x} {y})" opacity="{o}">{tous(b, 'fill="#10202A"')}</g>' for x, y, o in ((.8, .9, .1), (.35, .45, .18))) + tous(b, f'fill="none" stroke="{eclaircir(c, l)}" stroke-width=".5"') + tous(formes, f'fill="{c}"')
def boudin(a, b, ra, rb):
    """Un segment arrondi qui s'affine, de [a] (rayon ra) à [b] (rayon rb)."""
    n = math.hypot(b[0]-a[0], b[1]-a[1]) or 1; ux, uy = -(b[1]-a[1])/n, (b[0]-a[0])/n
    p = lambda q, r: f'{q[0]+ux*r:.2f} {q[1]+uy*r:.2f}'
    return f'M{p(a,ra)}L{p(b,rb)}A{rb} {rb} 0 0 0 {p(b,-rb)}L{p(a,-ra)}A{ra} {ra} 0 0 0 {p(a,ra)}Z'

# ---------- les mains ----------
# doigts, dans le repère de la main (poignet en 0,0, doigts vers le haut) : index, majeur, annulaire, auriculaire, pouce
MAINS = dict(
    ouverte=[((-2.3, -6), (-3.9, -12.3)), ((-.7, -6.5), (-1.2, -13.7)), ((1, -6.4), (1.6, -13)), ((2.5, -5.6), (4.1, -10.9)), ((-2.2, -2.4), (-5.3, -5.4)), ((-5.3, -5.4), (-6.2, -7.9))],
    repos=[((-2.2, -6), (-2.5, -11.4)), ((-.7, -6.5), (-.6, -12.6)), ((.9, -6.4), (1.2, -12)), ((2.4, -5.6), (2.8, -10.2)), ((-2.2, -2.2), (-3.9, -5)), ((-3.9, -5), (-3.7, -7.8))],
    index=[((-2.2, -6), (-3, -13.6)), ((-.6, -6.3), (.2, -8.4)), ((1, -6), (1.8, -8)), ((2.4, -5.2), (3.1, -6.9)), ((-2, -2.4), (-3.9, -4.4)), ((-3.9, -4.4), (-1.4, -6.4))],
    prise=[((-2, -5.4), (-2.9, -8)), ((-.5, -5.8), (-1, -8.6)), ((1, -5.7), (.8, -8.4)), ((2.3, -5), (2.5, -7.4)), ((-2, -2.4), (-3.6, -4.8)), ((-3.6, -4.8), (-2.2, -6.6))])
def main(x, y, r, c, forme='repos', miroir=False, k=1.0):
    f = eclaircir(c, -.24)
    d = [boudin(a, b, 1.12, .92) for a, b in MAINS[forme]] + ['M-2.3 1.4L-2.9-3Q-3.2-6-2.6-7.2Q.4-8.4 3.2-6.4Q3.6-4 2.7-1.4L2.4 1.4Z']
    plis = {'ouverte': 'M-1.9-2.2Q-.2-3.2-.3-5.9M2.4-4.6Q.6-5.4-1-4.6', 'repos': 'M-1.4-6.4L-1.5-9.6M.2-6.6L.4-10.2M1.7-6.2L2-9.2', 'index': 'M-.9-4.6Q-.4-6 .3-6M.7-4.4Q1.2-5.6 1.9-5.4', 'prise': 'M-1.3-5L-1.9-7.6M.2-5.3L0-8M1.7-5L1.7-7.2'}[forme]
    return f'<g transform="translate({x} {y}) rotate({r}) scale({-k if miroir else k} {k})">{fondu(d, c)}{fil(plis, f, .26, .8)}</g>'

def bras(epaule, coude, poignet, c, forme='repos', peau='#fff', miroir=False, revers=None, r=(4.5, 3.6, 2.75), devant='', tour=None, montre=None):
    """Un bras d'une seule pièce, de l'épaule au poignet, puis la main dans le prolongement de l'avant-bras."""
    a = math.degrees(math.atan2(poignet[1]-coude[1], poignet[0]-coude[0])) + 90; f = eclaircir(c, -.3)
    n = math.hypot(poignet[0]-coude[0], poignet[1]-coude[1]); u = ((poignet[0]-coude[0])/n, (poignet[1]-coude[1])/n)
    o = main(poignet[0]-u[0]*.6, poignet[1]-u[1]*.6, a if tour is None else tour, peau, forme, miroir)
    bout = (poignet[0]-u[0]*2.4, poignet[1]-u[1]*2.4); t = .45; haut = (epaule[0]+(coude[0]-epaule[0])*t, epaule[1]+(coude[1]-epaule[1])*t)
    avant = boudin(coude, bout, r[1], r[2])                                                                     # pas d'arête en haut : la manche se fond dans l'épaule
    o += fondu([boudin(epaule, coude, r[0], r[1]), avant], c, bords=[boudin(haut, coude, r[0]+(r[1]-r[0])*t, r[1]), avant])
    plie = (epaule[0]-coude[0])*u[0] + (epaule[1]-coude[1])*u[1]                                            # les plis du coude, s'il est fléchi
    v = (-u[1], u[0]); P = lambda t, s: f'{coude[0]+u[0]*t+v[0]*s:.2f} {coude[1]+u[1]*t+v[1]*s:.2f}'
    s = 1 if (epaule[0]-coude[0])*v[0] + (epaule[1]-coude[1])*v[1] > 0 else -1
    o += fil(f'M{P(2.2, s*3.2)}Q{P(1.6, s*.6)} {P(-.6, -s*.8)}M{P(4.6, s*2.8)}Q{P(3.6, s*1)} {P(2.6, s*.3)}' if plie > -14 else f'M{P(-1, s*2.8)}Q{P(.4, s*1)} {P(.6, -s*.6)}M{P(3, -s*2.8)}Q{P(2.4, -s*1.2)} {P(1.2, -s*.6)}', f, .4, .75)
    if revers:
        q = lambda t, s: f'{poignet[0]-u[0]*t+v[0]*s:.2f} {poignet[1]-u[1]*t+v[1]*s:.2f}'; w = r[2] + .45
        o += pose(f'M{q(3.6, w)}L{q(-.5, w-.1)}L{q(-.5, -w+.1)}L{q(3.6, -w)}Z', revers)
    return o + devant

# ---------- la tête ----------
VISAGE = 'M-6.4-42C-6.6-50 7.6-51 7.9-43.6C8.1-41.8 7.5-41 7.7-39.9C8.3-38.6 8.5-37.3 8.1-35.8C7.5-32.7 5.9-29.7 3.5-28.5C1.6-27.7-.8-28.5-2.8-30.3C-4.9-32.2-6-34-6.2-36.6Z'
def tete(d): return f'<g transform="translate(0 1.3) scale(.985)">{d}</g>'
def cou(peau, l=4.4):
    f = eclaircir(peau, -.24)
    return pose(f'M{-l+.2}-33V-25Q{-l-.6}-21.5-7.6-20Q0-12 8-20Q{l+.6}-21.5 {l+.2}-25V-31Z', peau) + plat(f'M{-l+.2}-30.6Q-1-26 3-26L{l+.2}-27.4V-23.6Q0-22 {-l+.2}-27.6Z', f, .7)
def visage(peau, iris='#4A2E1A', levres='#B5483F', sourcil='#3A2214', age=False, barbe=None, cils=False):
    f = eclaircir(peau, -.26); m = eclaircir(peau, -.1)
    o = pose('M-5.4-39.8Q-8.2-40.6-8-37.6Q-7.7-34.8-5.6-35.2Z', peau) + fil('M-6.9-38.5Q-7.2-37-6.2-36.4', f, .35) + pose(VISAGE, peau)
    o += plat('M-6.4-42L-6.2-36.6C-6-34-4.9-32.2-2.8-30.3C-.8-28.5 1.6-27.7 3.5-28.5Q-1-30.4-2.8-34Q-4.4-37.6-3.8-44Z', m, .8)                                   # le côté à l'ombre
    o += '<ellipse cx="-1.3" cy="-35.6" rx="1.9" ry="1.2" fill="#D9483B" opacity=".2"/><ellipse cx="6.9" cy="-35.7" rx="1" ry="1.1" fill="#D9483B" opacity=".16"/>'
    if barbe:
        o += plat('M-6.2-38.6C-5.9-33.6-4.9-32.2-2.8-30.3C-.8-28.5 1.6-27.7 3.5-28.5C5.9-29.7 7.4-32.4 8-35Q6.9-34.6 6.4-34.9Q4.4-35.7 2-34.9Q.6-34.6-.6-33.2Q-2.8-32.4-4.2-35.4Q-5.2-37.4-6.2-38.6Z', barbe)
        o += fil('M-3.4-32.6L-2.6-31.2M-1.2-31.8L-.4-30.2M1.4-31L1.9-29.4M4-31L4.2-29.6M6-32L5.8-30.8', eclaircir(barbe, -.22), .28, .7)
    o += plat('M4.5-40.2Q5.4-38.2 6.6-36.6Q6.8-35.6 5.6-35.4Q4.5-35.3 3.8-35.8Q5-36.1 5-36.9Q4.9-38.4 4.5-40.2Z', f, .62) + fil('M4.2-35.7Q4.8-35.3 5.4-35.6', eclaircir(peau, -.45), .26)
    for cx, w in ((1.1, 1.65), (6.55, 1.12)):                                                                                                                     # les yeux, sous leurs paupières
        o += plat(f'M{cx-w}-38.9Q{cx}-40.6 {cx+w}-39Q{cx}-37.8 {cx-w}-38.9Z', '#FFFDF7') + f'<ellipse cx="{cx+.1*w:.2f}" cy="-39.1" rx="{.48*w:.2f}" ry=".78" fill="{iris}"/><ellipse cx="{cx+.1*w:.2f}" cy="-39.1" rx="{.24*w:.2f}" ry=".4" fill="#1A100A"/><circle cx="{cx+.3*w:.2f}" cy="-39.45" r=".19" fill="#fff"/>'
        o += fil(f'M{cx-w-.2:.2f}-38.85Q{cx}-40.75 {cx+w}-39.1', '#2A1A12', .4) + fil(f'M{cx-w+.2:.2f}-40.5Q{cx}-41.3 {cx+w-.2:.2f}-40.5', f, .24) + fil(f'M{cx-w-.1:.2f}-41.9Q{cx-.1:.2f}-43 {cx+w+.1:.2f}-42.1', sourcil, .6)
        if cils and cx < 3: o += fil(f'M{cx-w-.2:.2f}-38.85L{cx-w-.75:.2f}-39.4', '#2A1A12', .36)
    o += plat('M1.6-33.2Q3.1-33.9 4.2-33.6Q5.3-33.9 6.3-33.5Q4.6-30.9 1.6-33.2Z', levres) + plat('M2.3-33Q4.2-32.8 5.8-33.2Q4.4-32.2 2.3-33Z', '#FFFDF7') + fil('M3-31.3Q4-31 4.9-31.4', f, .26) + fil('M1.1-33.6Q.8-33.1 1.1-32.7', f, .26)
    if age: o += fil('M-1.4-38.3L-2.4-37.8M-1.3-37.6L-2.2-36.9M.6-34.8Q-.1-33.6.3-32.4M2.6-44.6Q4.4-45 6-44.5', f, .28)
    return o

# ---------- les quatre personnages ----------
def lea(geste='bas'):
    p, c, h = '#EDBB95', '#5C2F1C', '#CF2030'; cl = eclaircir(c, .2); f = eclaircir(h, -.2); ff = eclaircir(h, -.38)
    o = tete(pose('M-7.6-46C-12.6-40-10.8-30-14-20C-15.4-14-11-10-6-12L7-15C11.6-17 10.8-23 9.6-28C8.6-33 9.8-40 8.4-45Z', eclaircir(c, -.2)))                      # les cheveux derrière
    o += bras((12.4, -11.2), (15.6, 9), (13.4, 29), f, 'repos', p, revers=eclaircir(h, -.3))
    o += cou(p) + plat('M-5.6-19L.8 1L6-19Q0-12-5.6-19Z', '#FFF6E4') + ''.join(fil(f'M{-4.4+k*.95:.1f} {y}Q.6 {y+1.2} {4.9-k*.8:.1f} {y}', '#17404F', .75) for k, y in enumerate((-14.6, -11.8, -9, -6.2)))
    o += pose('M-7-19.8C-10-17.4-15-17-17-12.4C-18.2-7.6-14.4 0-13.6 7C-14 14-16.4 22-17.4 34L-18.4 60H17.4L16 34C15 22 12.8 14 12.4 7C13 0 16.8-6 15.8-11.6C14.4-16.6 9.6-17.4 6.8-19.8L3.6-10L1.6 1L-2.6-9Z', h)   # le manteau, cintré
    o += plat('M12.4 7C13 0 16.8-6 15.8-11.6Q13-5 9.4 4Q8 22 9.6 60H17.4L16 34C15 22 12.8 14 12.4 7Z', f, .55) + fil('M-13.4 8.6Q-6 11.6 1.6 10.4Q8 11.4 12.4 8.4', ff, .5, .6) + fil('M-11.6 12Q-10.4 15-11.6 19M9.8 12Q8.6 15.4 9.4 20M-9.4 11.6Q-8.8 13.4-9.2 15.6', ff, .4, .55)
    o += pose('M-6.8-20.8L-11.4-16.4L-8.8-12.2L-10.6-10.2L1.2 2.6L1.7-2.4Q-3.6-10-6.8-20.8Z', f) + pose('M6.8-20.8L10.8-16.2L8.4-12L9.8-10L2 2.4L1.7-2.4Q5.4-10 6.8-20.8Z', f) + fil('M1.7 2.4Q1.4 30 1.9 60', ff, .5)
    o += ''.join(f'<circle cx="4.6" cy="{y}" r="1.15" fill="#10202A" opacity=".2" transform="translate(.3 .4)"/><circle cx="4.6" cy="{y}" r="1.1" fill="#FFE9B8"/><circle cx="4.6" cy="{y}" r=".62" fill="none" stroke="{ff}" stroke-width=".2"/>' for y in (6.6, 15.6, 24.6)) + pose('M-13.4 21.4L-4.8 22.8L-5 25.2L-13.8 23.8Z', f) + pose('M8 22.8L14 21.6L14.3 23.8L8.1 25.2Z', f)
    v = visage(p, '#5A3A1E', '#B8403F', cils=True)
    v += pose('M3.4-50.4C-3-54.8-11.8-50.4-10.6-41C-10.2-35.6-12.4-31-13-25.4C-13.6-19.6-12.4-16-9.6-12.6C-9.4-16-6.2-18-6-22.6C-5.8-26-6.4-28.4-6.1-32.6C-6-36-6.6-38-5-41.4C-3.4-44.6.4-45.6 3.4-50.4Z', c)
    v += pose('M2.4-50.8C7.4-52.8 11-47.6 9.9-41.8C9.4-37.4 11.2-33.4 10.6-27C10.2-24 10.8-21 9.8-18C8.4-21 8.6-24 8.5-28C8.2-32 8.2-35 8-38.4C7.8-43 6.4-46.4 2.4-50.8Z', c)
    v += fil('M1.4-50C-4-49.6-8.6-46-8.6-40C-8.6-34-11-29-11-23.6M-1-47.8C-5-46-6.9-43-7.3-39.4Q-7.6-34-8.6-29.6M-8.6-27Q-9.4-22-9-17M5.6-49.2C8-46 8.8-42.6 9-38Q9-34 9.6-30', cl, .42) + fil('M-.6-51.6C-6-51-9.6-47.6-9.8-42', eclaircir(c, .38), .3)
    o += tete(v)
    if geste == 'salut': o += bras((-13.4, -11), (-19.6, 7.6), (-24.4, -11.4), h, 'ouverte', p, revers=f, tour=-8, miroir=True)
    elif geste == 'parler': o += bras((-13.2, -10.6), (-18, 8.6), (.6, 2.4), h, 'ouverte', p, revers=f, tour=64)
    else: o += bras((-13.4, -11), (-17.4, 9), (-15.8, 29.6), h, 'repos', p, revers=f, miroir=True)
    return o
def tom(geste='bas'):
    p, c, h = '#F1C8A4', '#B4702A', '#1B4A73'; f = eclaircir(h, -.24); ff = eclaircir(h, -.42); cl = eclaircir(c, .32); pull = '#FBEBCB'
    o = pose('M-14 22L-15.6 60H15L13.6 22Z', '#5B6470') + fil('M0 30V60', '#444C57', .5) + bras((14, -10.8), (17.4, 9.4), (15.2, 30), f, 'repos', p, revers=eclaircir(h, -.32))
    o += cou(p, 5) + pose('M-7-18.6C-10-17-15-17-17-12L-14 34Q0 37.6 13.6 34L15.6-11C14-16.4 9.6-17 7.2-18.6Q0-12-7-18.6Z', pull) + pose('M-7.2-20.2Q0-12.6 7.4-20L7.8-17.4Q.4-9.4-7.8-17.4Z', '#EBD3A2')
    o += ''.join(fil(f'M{x} -9Q{x+.4} 12 {x} 31', '#E6CE9E', .4) for x in (-5.4, -2.6, .2, 3, 5.8, 8.4)) + fil('M-13 32Q0 35.4 13.2 32', '#E0C48E', .5)
    o += pose('M-7.4-20C-11-17.2-16.4-17-18.8-12.2C-20-7-16.8 0-16.4 8L-17.4 31Q-11 33.6-6.6 33C-5.4 18-3.8-4-7.4-20Z', h) + pose('M7.4-19.8C11-17 15.6-16.6 17.6-11.6C18.8-7 16.4 0 15.8 8L16.8 31Q12.6 33.4 9.4 32.8C9.6 18 8.8-4 7.4-19.8Z', h)
    o += plat('M15.8 8C16.4 0 18.8-7 17.6-11.6Q14.6 2 13 12L13.4 32.6L16.8 31Z', f, .6) + pose('M-7.6-21.4L-12.4-16.8L-10-9.4L-6-5.6Q-5.4-13-7.6-21.4Z M7.6-21.2L11.8-16.4L10.8-9.6L8.6-6Q8.8-14 7.6-21.2Z', f)
    o += pose('M-14.6 2.4L-8.2 3V9.6L-11.4 11L-14.4 9.2Z', eclaircir(h, .08)) + fil('M-14.4 4.6L-8.2 5.2', ff, .35) + f'<circle cx="-11.4" cy="6.4" r=".6" fill="#E6B95C"/>' + ''.join(f'<circle cx="{x}" cy="{y}" r=".75" fill="#E6B95C"/>' for x, y in ((-6.2, 0), (-6, 9), (-6.6, 18), (-7.4, 27)))
    o += fil('M-7.4-3Q-6.6 14-8.6 32M10.4-4Q11 14 10.8 32', eclaircir(h, .32), .3) + fil('M-15 14Q-13 16.4-14.6 20M14.4 13Q12.6 16 13.6 20', ff, .4, .7)
    v = visage(p, '#2E6F99', '#B9584A', '#8A5520', barbe='#D49A5C')
    v += pose('M-7.2-36C-8.4-38-9.6-41-9.4-44C-9.6-48-7.6-51-4.6-51.8C-3-54.2 1-53.4 2.6-54.4C6.4-55.2 10.4-52.6 10.2-48.4C10.4-45.6 9.4-44 8-42.6C7.8-44.8 6.6-46.4 4.6-46.6C2.6-45.4-.4-46.6-2.6-45.8C-4.6-44.8-4.6-42.4-5.2-40.4Q-6.6-40.6-6.4-38.4Z', c)
    v += fil('M-8-43C-7.6-48-4-50.8 1-50M-5.4-45.6C-3-49 2-48.6 6.8-50.2M2.6-52.6C6-53 8.8-51 8.8-47.6M-1.4-52Q.6-52.8 2-52.8M-6.6-41.4Q-6.8-43.6-5.8-45', cl, .42) + fil('M-7.4-40Q-8-43-7.6-45.4M5.2-47.6Q7.6-47.8 8.8-46', eclaircir(c, -.3), .34, .8)
    o += tete(v)
    if geste == 'salut': o += bras((-14.6, -11), (-21, 8), (-26, -11.6), h, 'ouverte', p, revers=f, tour=-8, miroir=True)
    else: o += bras((-14.6, -10.4), (-19.4, 9.4), (-17.4, 30.4), h, 'repos', p, revers=f, miroir=True)
    return o
def vendeur(geste='bas'):
    p, c, h = '#A2643B', '#231A18', '#FBF3E2'; f = '#EADFC8'; ff = '#C9BA9A'; t = '#1F6B4A'; tf = eclaircir(t, -.3)
    o = pose('M-14 26L-15 60H15L13.6 26Z', '#3A3F47') + bras((13.8, -10.8), (17.6, 8.6), (12.6, 25), f, 'repos', p, revers='#DCCFB2')
    o += cou(p, 5) + pose('M-7-19.6C-10-17.2-15.6-17-17.8-12.2C-19-7-15.8 0-15.4 8L-15.6 32H15L14.8 8C15.4 0 17.8-7 16.6-11.6C15-16.4 9.6-17 7-19.6Q0-12.4-7-19.6Z', h) + plat('M14.8 8C15.4 0 17.8-7 16.6-11.6Q13 0 11.6 10L12 32H15Z', ff, .3)
    o += fil('M.8-13V-6', ff, .4) + '<circle cx=".9" cy="-9" r=".5" fill="#B9A98C"/>' + fil('M-13 4Q-11.6 7-12.8 10', ff, .4)
    o += pose('M-8.4-6Q1-3.6 10-6L13.4 14L14.6 56H-14.6L-13.4 14Z', t) + fil('M-8-5.4L-7-18.8M9.6-5.4L7.2-18.6', tf, 2.2) + fil('M-8-5.4L-7-18.8M9.6-5.4L7.2-18.6', t, 1.7) + fil('M-7.6-4.2Q1-2 9.4-4.2', '#A9D3BA', .4) + fil('M-13.2 13Q0 17 13.4 13', tf, 1.1) + pose('M-6 19.4H8V30.4Q1 33-6 30.4Z', eclaircir(t, .1)) + fil('M-6 21.6H8', tf, .35) + fil('M-10 17Q-9.4 30-10.4 44M11 17Q10.6 30 11.4 44', tf, .45, .7)
    o += pose('M-6.8-20.8L-9.8-15.4L-2-12L.8-15.6Q-4.4-17-6.8-20.8Z M6.8-20.8L9.6-15.2L3.4-12L.8-15.6Q5-17 6.8-20.8Z', '#FFFBF0')
    v = visage(p, '#2A1A12', '#7E302A', '#1B1210')
    v += pose('M-6.4-36.4C-8.4-38-9.4-40-8.9-41.8C-10.6-43.6-9.8-46.6-7.9-47.4C-8-50.2-5.2-52-3.2-51.4C-1.6-53.8 2-54 3.4-52.4C6-53.2 8.6-51.4 8.6-49C10.6-47.8 10.4-44.6 8.6-43C7.8-45.4 6.6-46.6 4.6-46.2C2.8-47.2 1-46-.4-46.4C-2.4-46.4-3.6-45.6-4.4-44C-5.6-43-5-41-5.6-39.8Z', c)
    v += fil('M-7.6-43.4Q-7.8-45.4-6-45.6M-6.2-48.6Q-4.6-49.8-3.4-48.6M-2.4-50.4Q-1-52-.0-50.4M-3.6-46.8Q-2.4-48-1.2-47.2M1.2-48.4Q2.4-49.6 3.4-48.4M2.6-51Q4.4-52 5-50.4M5-47.8Q6.6-48.8 7.2-47.2M6.6-50Q8-49.8 7.8-48.4M-7.4-40Q-8.2-41.4-7-42', eclaircir(c, .3), .36)
    o += tete(v)
    if geste == 'servir': 
        croissant = lambda x, y, r: f'<g transform="translate({x} {y}) rotate({r})">' + pose('M-6 3.6C-6.6-2.4-3.4-6.4 .2-6.4C4-6.4 6.8-2.2 6 3.8C5 1.2 3-.4 .2-.4C-2.8-.4-5 1-6 3.6Z', '#CF8A3A') + fil('M-3.9-3.7L-2.6.2M-1.4-6L-1-.4M1.8-6L1.4-.4M4.3-3.6L3.2.3', '#9A5B22', .45) + fil('M-3-4.6Q-2.6-5.2-2-5.5M.2-5.8H1M3-5Q3.6-4.6 3.9-4.2', '#F3CF8C', .5) + '</g>'
        o += croissant(6, -4.4, -12) + croissant(12.2, -3.6, 16) + pose('M1.4-3.4L3.4-2.6L5.4-3.6L7.6-2.6L9.8-3.6L12-2.6L14.2-3.4L16.4-2.6L15.6 17H2.4Z', '#E3C08A') + plat('M12.6-2.8L14.2-3.4L16.4-2.6L15.6 17H12.4Z', '#C79A5C', .5) + fil('M5.4-1Q5 6 5.6 14', '#C79A5C', .35)
        return o + bras((-14.6, -10.4), (-18.8, 8.6), (.4, 6.2), h, 'repos', p, revers=f, tour=82)
    return o + bras((-14.6, -10.4), (-19.4, 8.6), (-15.6, 28), h, 'repos', p, revers=f, miroir=True)
def dame(geste='bas'):
    p, c, h = '#EBC0A0', '#CDD1D7', '#6B4A9E'; f = eclaircir(h, -.24); ff = eclaircir(h, -.4)
    o = pose('M-13.6 24L-16.4 60H15.6L13 24Z', '#3F4A5C') + tete(pose('M-7-46C-11.6-41-10.8-34-11.2-28.6C-9-25-5-26-3-27.4L6-29C10-30 10.8-38 8.6-45Z', '#A4AAB4'))
    o += bras((12.4, -10.8), (16, 9), (13.8, 28.4), f, 'repos', p, revers=eclaircir(h, -.32)) + cou(p, 4.2)
    o += pose('M-6.6-18.4C-10-16.6-14.4-16.6-16-12L-12 32Q0 35.6 11 32L11.4-11C11-16 9-16.6 6.8-18.4Q0-10.6-6.6-18.4Z', '#FBE9CF') + fil('M-6.6-18.4Q0-10.6 6.8-18.4', '#E2C79A', .5) + fil('M-1.6-4Q-.6 10-1.6 26M3-4Q2.4 10 3.2 26', '#E8D0A8', .4)
    o += pose('M-7-19.8C-10-17.2-15-17-17-12.4C-18.4-7-14.8 0-14.4 8C-14.8 16-16.4 24-17 36Q-9 39-4.4 38C-2.4 20-1.6-3-7-19.8Z', h) + pose('M7-19.8C10-17 14.2-16.6 16-11.6C17.2-7 14.2 0 13.6 8C14 16 15.4 24 16.2 36Q10 38.6 6.6 38C5.6 20 5.2-3 7-19.8Z', h)
    o += plat('M13.6 8C14.2 0 17.2-7 16-11.6Q12.4 0 11.4 10L12.4 37.4L16.2 36C15.4 24 14 16 13.6 8Z', f, .55) + ''.join(fil(d, eclaircir(h, .22), .3, .8) for d in ('M-14 33.6Q-9 35.6-4.4 34.8M7 34.8Q11 35.4 15.4 33.4',)) + fil('M-5.4-14Q-1.8 6-5.4 37.4M6.8-14Q5.2 6 7.6 37.4', eclaircir(h, .3), .5) + fil('M-12.6 12Q-11.4 15-12.8 19M12 12Q10.6 15 11.4 19', ff, .4, .7)
    o += pose('M-12.6 20.4L-6.2 21.2L-6.6 30.6L-13.2 29.6Z', eclaircir(h, .07)) + fil('M-12.6 22.4L-6.4 23.2', ff, .35)
    o += ''.join(f'<circle cx="{a}" cy="{b}" r="1" fill="#10202A" opacity=".2" transform="translate(.25 .4)"/><circle cx="{a}" cy="{b}" r=".95" fill="#FFFDF7" stroke="#C9B998" stroke-width=".16"/>' for a, b in ((-5.6, -18), (-4.2, -16.2), (-2.4, -14.9), (-.4, -14.2), (1.6, -14.3), (3.5, -15.1), (5.1, -16.5), (6.2, -18.3)))
    v = visage(p, '#4B6B52', '#B0413E', '#8E939C', age=True)
    v += '<g fill="#fff" fill-opacity=".2" stroke="#7A2230" stroke-width=".46"><rect x="-1.3" y="-41.2" width="4.8" height="4.2" rx="1.7"/><rect x="5.1" y="-41.2" width="3.2" height="4.2" rx="1.4"/><path d="M3.5-39.6Q4.3-40.2 5.1-39.6M-1.3-39.6L-5.6-39" fill="none"/></g>'
    v += pose('M4.4-50.8C-2.4-54.8-11.4-50.6-10.8-42C-10.8-37.6-13-33.4-11.4-28.8C-10-26-6.6-26.8-5.7-29.8C-4.9-33.2-6.6-37-5-41C-3.6-44.4 1.4-44.6 4.4-50.8Z', c) + pose('M3.4-51C8.2-52.4 11.6-47.4 10.2-41.6C9.8-38.6 11.2-35 9.2-31C7.9-34 8.2-37 7.9-40C7.6-44 6.4-47 3.4-51Z', c)
    v += fil('M2-50C-4-49.8-8.8-46-8.7-40.4C-8.7-36-10.6-33-9.8-29.4M-.6-47.6C-4.6-46-6.7-43-7.1-39Q-7-35-8-31', '#FFFFFF', .42) + fil('M-10-44Q-9.8-39-11-35M6.6-48.6Q9.2-45 8.9-40', '#9EA5B0', .36)
    o += tete(v)
    if geste == 'montrer': o += bras((-13.2, -11), (-22, 5), (-28, -11.6), h, 'index', p, revers=f, tour=-26, miroir=True)
    else: o += bras((-13, -10.6), (-17.6, 9), (-15.8, 28.6), h, 'repos', p, revers=f, miroir=True)
    return o
QUI = dict(lea=lea, tom=tom, vendeur=vendeur, dame=dame)
def perso(qui, x, y, k=1, inv=False, geste='bas'):
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{QUI[qui](geste)}</g>'
