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
# le bas du visage, propre à chacun : (de la joue gauche au menton, du menton à la pommette droite)
FORMES = dict(
    fine=('C-6-34-4.6-32.4-2.6-30.6C-.8-28.8 1.8-27.4 3.5-28.2', 'C5.6-29.4 7.2-32.6 7.9-35.8'),
    forte=('C-6.2-33.4-5.2-31-3-29.3C-.8-27.7 2.6-27 4.6-27.7', 'C6.8-28.8 7.8-32.2 8.2-35.8'),
    ovale=('C-6-33.8-4.8-31.6-2.7-29.8C-.8-28.1 2-27.1 3.9-27.9', 'C6.3-29.2 7.7-32.6 8.2-35.8'),
    ronde=('C-6.4-33.6-5.3-31.6-3-29.8C-.9-28.3 1.8-27.7 3.8-28.4', 'C6.4-29.6 8-32.4 8.3-35.6'))
def tete(d, r=0): return f'<g transform="translate(0 1.9) rotate({r} 0 -27) translate(0 -28) scale(1.05) translate(0 28)">{d}</g>'
def cou(peau, l=4.4):
    f = eclaircir(peau, -.24)
    return pose(f'M{-l+.2}-33V-25Q{-l-.6}-21.5-7.6-20Q0-12 8-20Q{l+.6}-21.5 {l+.2}-25V-31Z', peau) + plat(f'M{-l+.2}-30.6Q-1-26 3-26L{l+.2}-27.4V-23.6Q0-22 {-l+.2}-27.6Z', f, .7)
def visage(peau, iris='#4A2E1A', levres='#B5483F', sourcil='#3A2214', age=False, barbe=None, cils=False, forme='ovale', nez=1.0, pleines=False, joue='#D9483B'):
    f = eclaircir(peau, -.26); m = eclaircir(peau, -.1); g, d = FORMES[forme]
    o = pose('M-5.4-39.8Q-8.2-40.6-8-37.6Q-7.7-34.8-5.6-35.2Z', peau) + fil('M-6.9-38.5Q-7.2-37-6.2-36.4', f, .35)
    o += pose(f'M-6.4-42L-6.2-36.6{g}{d}C8.5-37.3 8.3-38.6 7.7-39.9C7.5-41 8.1-41.8 7.9-43.6C7.6-51-6.6-50-6.4-42Z', peau)
    o += plat(f'M-6.4-42L-6.2-36.6{g}Q-.6-29.8-2.6-33.4Q-4.4-37.6-3.8-44Z', m, .8)                                                                                # le côté à l'ombre
    o += plat('M1.2-44.6Q4.4-46.6 6.8-44.4Q7-43.4 6.2-43Q4-43.6 1.8-43.2Z', eclaircir(peau, .2), .5)                                                               # la lumière sur le front
    for x, y, a, b, t in ((-1.4, -35.4, 2.3, 1.5, .15), (7, -35.6, 1, 1.3, .12)): o += f'<ellipse cx="{x}" cy="{y}" rx="{a}" ry="{b}" fill="{joue}" opacity="{t}"/>'
    if barbe:
        o += plat(f'M-6.2-38.6L-6.2-36.6{g}{d}Q7.2-34.8 6.6-35Q4.4-35.8 2-34.9Q.4-34.6-.8-33.4Q-2.8-32.6-4.2-35.4Q-5.2-37.4-6.2-38.6Z', barbe)
        o += fil('M-4.4-33.4L-3.8-32M-3-32.2L-2.2-30.8M-1.4-31.2L-.6-29.8M.4-30.4L1-29M2.4-30L2.8-28.6M4.4-30.2L4.6-28.8M6-31.4L5.9-30M-3.6-34L-3-33M7-33.4L6.8-32.2', eclaircir(barbe, -.22), .26, .7) + fil('M.4-34.4L1-33.9M2.2-34.8L2.6-34.2M6-34.8L5.8-34.2', eclaircir(barbe, .25), .24)
    n = nez; q = lambda v: f'{v:.2f}'                                                                                                                              # le nez : l'arête, l'aile, la narine
    o += plat(f'M4.4-40.4Q5.2-38.4 {q(5.4+1.2*n)}-36.7Q{q(5.6+1.3*n)}-35.5 {q(5+.6*n)}-35.3Q4.4-35 {q(4.4-1*n)}-35.6Q{q(4.2-1*n)}-36.7 {q(4.7-.6*n)}-36.9Q5-38.4 4.4-40.4Z', f, .3)
    o += fil(f'M4.5-40Q5.2-38.2 {q(5.4+1.1*n)}-36.6Q{q(5.6+1.2*n)}-35.6 {q(5.1+.5*n)}-35.4', f, .3, .7) + fil(f'M{q(4.6-1*n)}-35.7Q{q(4.6-.5*n)}-35.1 4.7-35.4Q5.1-35.1 {q(5+.4*n)}-35.5', eclaircir(peau, -.48), .3)
    for cx, w in ((1.1, 1.85), (6.5, 1.22)):                                                                                                                      # les yeux, sous leurs paupières
        o += plat(f'M{cx-w-.2:.2f}-39Q{cx}-41.6 {cx+w+.1:.2f}-39.2L{cx+w:.2f}-39.6Q{cx}-42 {cx-w:.2f}-39.6Z', f, .35)
        o += plat(f'M{cx-w:.2f}-38.9Q{cx-.1:.2f}-41.2 {cx+w:.2f}-39.1Q{cx+.1:.2f}-37.5 {cx-w:.2f}-38.9Z', '#FFFDF7') + f'<ellipse cx="{cx+.12*w:.2f}" cy="-39.2" rx="{.5*w:.2f}" ry=".98" fill="{iris}"/><ellipse cx="{cx+.12*w:.2f}" cy="-39.2" rx="{.26*w:.2f}" ry=".52" fill="#140C08"/><circle cx="{cx+.34*w:.2f}" cy="-39.65" r=".25" fill="#fff"/>'
        o += fil(f'M{cx-w-.15:.2f}-38.85Q{cx-.1:.2f}-41.3 {cx+w+.05:.2f}-39.1', '#2A1A12', .44) + fil(f'M{cx-w+.5:.2f}-38.3Q{cx+.1:.2f}-37.6 {cx+w-.3:.2f}-38.5', f, .22)
        o += plat(f'M{cx-w-.2:.2f}-41.9Q{cx-.2:.2f}-43.8 {cx+w+.2:.2f}-42.5Q{cx-.1:.2f}-43 {cx-w-.2:.2f}-41.9Z', sourcil) + fil(f'M{cx-w-.1:.2f}-42Q{cx-.2:.2f}-43.4 {cx+w:.2f}-42.6', sourcil, .5)
        if cils and cx < 3: o += fil(f'M{cx-w-.15:.2f}-38.85L{cx-w-.75:.2f}-39.5M{cx-w+.3:.2f}-39.7L{cx-w-.2:.2f}-40.3', '#2A1A12', .32)
    if pleines: o += plat('M1.4-33.1Q2.6-34.3 3.6-34.2Q4.2-33.9 4.8-34.2Q5.8-34.2 6.7-33.3Q5.6-30.4 3.8-30.5Q2.2-30.7 1.4-33.1Z', levres) + plat('M2.1-33Q4.2-33 6.1-33.2Q4.4-31.9 2.1-33Z', '#FFFDF7') + fil('M3-31.2Q4-30.9 4.8-31.3', eclaircir(levres, .3), .3, .8)
    else: o += plat('M1.4-33.2Q3-34 4.2-33.6Q5.4-34 6.5-33.5Q4.8-30.7 1.4-33.2Z', levres) + plat('M2.1-33Q4.2-32.9 6-33.2Q4.4-31.8 2.1-33Z', '#FFFDF7')
    o += fil('M3.1-29.9Q4-29.6 4.8-30', f, .26) + fil('M.9-33.7Q.5-33.1.9-32.6', f, .26)
    if age: o += fil('M-1.5-38.4L-2.5-37.9M-1.4-37.7L-2.3-37M.4-35Q-.4-33.7.1-32.3M2.6-45Q4.4-45.4 6-44.9M-.2-37.2Q1-36.7 2.2-37.2', f, .26)
    return o

# ---------- le collier ----------
# Les deux contours viennent de Natural Earth (domaine public), au 1/10 000 000, dans une boîte de 10 unités.
PAYS = ('M0.1 -4.3L-0.1 -3.3L0.5 -1.8L0.6 -2.0L1.0 -1.1L1.6 -0.7L1.7 -0.4L2.0 -0.4L2.5 -0.0L3.5 0.2L3.3 0.9L3.4 1.3L2.6 2.1L2.7 2.3L2.1 3.3L2.1 4.8L0.7 4.2L-0.0 4.4L-0.3 4.9L-1.3 5.0L-1.6 4.4L-2.4 4.2L-2.8 3.7L-2.4 3.4L-2.3 3.2L-2.5 3.1L-2.0 2.3L-2.4 1.8L-2.3 1.3L-2.7 1.2L-2.9 0.5L-3.3 0.3L-3.4 -0.2L-3.3 -0.7L-3.1 -0.7L-3.5 -1.0L-3.1 -1.8L-2.6 -2.3L-2.7 -2.6L-2.4 -2.9L-2.1 -3.9L-1.5 -4.4L-1.3 -4.9L-1.0 -5.0L-0.6 -4.6L-0.2 -4.8Z',
        'M-1.9 -1.4L-1.6 -2.2L-1.3 -2.4L-1.6 -2.8L-1.7 -3.5L-0.8 -4.3L-0.2 -3.8L-0.0 -2.8L0.4 -2.2L0.7 -2.0L1.3 -2.0L2.9 -0.9L2.0 -1.0L-0.8 -0.3L-1.7 -0.7ZM-2.0 -1.4L-1.9 -0.8L-2.3 -0.6L-2.1 1.2L-2.1 1.9L-2.5 2.4L-3.8 3.0L-3.8 2.6L-4.6 1.2L-5.0 -1.7L-4.7 -2.2L-4.3 -2.4L-2.8 -1.7L-2.5 -1.4L-2.7 -1.4L-2.4 -1.2L-2.2 -1.4Z')
def collier(inv=False):
    """Une chaîne fine et deux petits pendentifs en or, discrets. Ils se redressent quand le personnage est en miroir : un pays ne se retourne pas."""
    ch = '#E9B53E'; c = 'M-5.6-20.6Q-4.6-15.2-2-14.1Q.4-13.5 2.8-14.1Q5.4-15.2 6.4-20.6'
    o = fil(c, '#10202A', .4, .35) + fil(c, ch, .27)
    for x, pays in ((-1.7, 1 if inv else 0), (2.5, 0 if inv else 1)):
        k, dx, dy = ((.42, 0, 0), (.46, 1, .6))[pays]
        o += f'<g transform="translate({x} -11.7) scale({-k if inv else k} {k}) translate({dx} {dy})"><path d="{PAYS[pays]}" fill="#F6CB55" stroke="#F6CB55" stroke-width=".25" stroke-linejoin="round"/></g>' + fil(f'M{x}-14V-13.3', ch, .25)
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
    v = visage(p, '#5A3A1E', '#C0414A', cils=True, forme='fine', nez=.85)
    v += pose('M3.4-50.4C-3-54.8-11.8-50.4-10.6-41C-10.2-35.6-12.4-31-13-25.4C-13.6-19.6-12.4-16-9.6-12.6C-9.4-16-6.2-18-6-22.6C-5.8-26-6.4-28.4-6.1-32.6C-6-36-6.6-38-5-41.4C-3.4-44.6.4-45.6 3.4-50.4Z', c)
    v += '<g transform="translate(.7 0)">' + pose('M2.4-50.8C7.4-52.8 11-47.6 9.9-41.8C9.4-37.4 11.2-33.4 10.6-27C10.2-24 10.8-21 9.8-18C8.4-21 8.6-24 8.5-28C8.2-32 8.2-35 8-38.4C7.8-43 6.4-46.4 2.4-50.8Z', c) + '</g>'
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
    v = visage(p, '#2E6F99', '#B9584A', '#8A5520', barbe='#C98A48', forme='forte', nez=1.05)
    v += pose('M-7.2-36C-8.4-38-9.6-41-9.4-44C-9.6-48-7.6-51-4.6-51.8C-3-54.2 1-53.4 2.6-54.4C6.4-55.2 10.4-52.6 10.2-48.4C10.4-45.6 9.4-44 8-42.6C7.8-44.8 6.6-46.4 4.6-46.6C2.6-45.4-.4-46.6-2.6-45.8C-4.6-44.8-4.6-42.4-5.2-40.4Q-6.6-40.6-6.4-38.4Z', c)
    v += fil('M-8-43C-7.6-48-4-50.8 1-50M-5.4-45.6C-3-49 2-48.6 6.8-50.2M2.6-52.6C6-53 8.8-51 8.8-47.6M-1.4-52Q.6-52.8 2-52.8M-6.6-41.4Q-6.8-43.6-5.8-45', cl, .42) + fil('M-7.4-40Q-8-43-7.6-45.4M5.2-47.6Q7.6-47.8 8.8-46', eclaircir(c, -.3), .34, .8)
    o += tete(v)
    if geste == 'salut': o += bras((-14.6, -11), (-21, 8), (-26, -11.6), h, 'ouverte', p, revers=f, tour=-8, miroir=True)
    else: o += bras((-14.6, -10.4), (-19.4, 9.4), (-17.4, 30.4), h, 'repos', p, revers=f, miroir=True)
    return o
def boucles(contour, c):
    """Des cheveux crépus : un contour de petites touffes, et des spires serrées dedans."""
    o = pose(contour, c, .16); cl, cm = eclaircir(c, .34), eclaircir(c, .17); n = 0
    for j in range(9):
        for i in range(17):
            x = -10.4 + i*1.3 + (j % 2)*.65; y = -56.6 + j*1.35; n += 1
            dans = ((x+.3)/9.7)**2 + ((y+47)/9.6)**2 < .86 and ((x-1)/7.3)**2 + ((y+38.6)/8.1)**2 > 1.06 and (y < -46 or x < -5)
            if dans:
                t = .52 + .1*((n*7) % 3); r = (n*47) % 360; o += f'<path d="M{t} 0A{t} {t} 0 1 1 {-t*.2:.2f} {-t*.95:.2f}" transform="translate({x:.2f} {y:.2f}) rotate({r})" fill="none" stroke="{cl if (n*5) % 3 == 0 and x < 3 else cm}" stroke-width=".27" stroke-linecap="round"/>'
    return o
def vendeur(geste='bas', inv=False):
    p, c, h = '#8A5230', '#1C1412', '#22313D'; f = eclaircir(h, -.25); ff = eclaircir(h, .2); t = '#1F7350'; tf = eclaircir(t, -.32); pf = eclaircir(p, -.16)
    def manche(a, b, col):                                                                                      # manche courte : fondue dans l'épaule, coupée net au-dessus du coude
        n = math.hypot(b[0]-a[0], b[1]-a[1]); u = ((b[0]-a[0])/n, (b[1]-a[1])/n); P = lambda t, w: f'{a[0]+u[0]*t-u[1]*w:.2f} {a[1]+u[1]*t+u[0]*w:.2f}'
        d = f'M{P(0,-4.5)}L{P(13.5,-5)}Q{P(15,0)} {P(13.5,5)}L{P(0,4.5)}A4.5 4.5 0 0 1 {P(0,-4.5)}Z'; e = f'M{P(6,-4.7)}L{P(13.5,-5)}Q{P(15,0)} {P(13.5,5)}L{P(5,4.7)}'
        return ombre(f'{e}Z') + fil(e, eclaircir(col, .16), .5) + plat(d, col) + plat(f'M{P(11.9,-4.9)}L{P(13.5,-5)}Q{P(15,0)} {P(13.5,5)}L{P(11.9,4.9)}Q{P(13.4,0)} {P(11.9,-4.9)}Z', eclaircir(col, .1))
    def nu(a, b, w, col, forme='repos', **q): return bras(a, b, w, col, forme, p if col == p else pf, r=(4, 3.3, 2.3), **q)
    o = pose('M-14 26L-15 60H15L13.6 26Z', '#4A505A') + nu((13.4, -10.8), (17, 8.6), (13.4, 26), pf) + manche((13.4, -10.8), (17, 8.6), f)
    o += cou(p, 5) + pose('M-6.8-20.2C-10-17.4-15.6-17-17.8-12.2C-19-7-15.8 0-15.4 8L-15.6 32H15L14.8 8C15.4 0 17.8-7 16.6-11.6C15-16.4 9.6-17 6.8-20.2Q0-13.6-6.8-20.2Z', h, .16) + plat('M14.8 8C15.4 0 17.8-7 16.6-11.6Q13 0 11.6 10L12 32H15Z', f, .7)
    o += fil('M-7-19.4Q0-12.6 7-19.4', ff, .4) + fil('M-13.2-2Q-11 1-12.4 5M12.8-1Q11 2 12 6', ff, .35, .7)
    o += fil('M-9.6 2.4L-8.6-18.4M10.6 2.4L8.8-18.2', tf, 2.3) + fil('M-9.6 2.4L-8.6-18.4M10.6 2.4L8.8-18.2', t, 1.8) + pose('M-10.6.8Q.6 3 11.6.8L13.6 15L14.6 56H-14.6L-13.6 15Z', t) + fil('M-10 2.6Q.6 4.8 11 2.6', '#A9D3BA', .35)
    o += fil('M-13.4 14Q0 18 13.6 14', tf, 1.1) + pose('M-6.6 20.4H7.6V31.4Q.6 34-6.6 31.4Z', eclaircir(t, .1)) + fil('M-6.6 22.6H7.6M.5 22.6V32.6', tf, .35) + fil('M-10 18Q-9.4 30-10.4 44M11 18Q10.6 30 11.4 44', tf, .45, .7)
    o += ''.join(f'<circle cx="{x}" cy="{y}" r=".7" fill="#E6B95C"/>' for x, y in ((-9.5, 2.6), (10.5, 2.6))) + collier(inv)
    v = visage(p, '#2A170E', '#8E3F3A', '#17100E', forme='ovale', nez=1.45, pleines=True, joue='#C2452E')
    v += plat('M-6.6-45Q-7.6-41-6.4-37.6L-5.2-38.8Q-5.6-42-4.2-45Z', c, .8)                                                                                     # la tempe, coupée court
    touffes = [(-7.6, -40.2), (-9, -42.2), (-9.4, -44.6), (-9.7, -47), (-9.2, -49.4), (-8.1, -51.6), (-6.4, -53.5), (-4.3, -54.9), (-1.9, -55.7), (.6, -55.9), (3.1, -55.4), (5.3, -54.2), (7.1, -52.5), (8.4, -50.4), (9, -48), (8.8, -45.7), (8, -44)]
    dedans = [(6.9, -45), (5, -46.2), (2.8, -46.6), (.6, -46.7), (-1.6, -46.4), (-3.4, -45.4), (-4.6, -43.6), (-5.2, -41.6), (-7.6, -40.2)]
    d = f'M{touffes[0][0]} {touffes[0][1]}' + ''.join(f'A1.35 1.35 0 0 1 {x} {y}' for x, y in touffes[1:]) + ''.join(f'A1.5 1.5 0 0 1 {x} {y}' for x, y in dedans) + 'Z'
    o += tete(v + boucles(d, c), 1.5)
    if geste == 'servir':
        croissant = lambda x, y, r: f'<g transform="translate({x} {y}) rotate({r})">' + pose('M-6 3.6C-6.6-2.4-3.4-6.4 .2-6.4C4-6.4 6.8-2.2 6 3.8C5 1.2 3-.4 .2-.4C-2.8-.4-5 1-6 3.6Z', '#CF8A3A') + fil('M-3.9-3.7L-2.6.2M-1.4-6L-1-.4M1.8-6L1.4-.4M4.3-3.6L3.2.3', '#9A5B22', .45) + fil('M-3-4.6Q-2.6-5.2-2-5.5M.2-5.8H1M3-5Q3.6-4.6 3.9-4.2', '#F3CF8C', .5) + '</g>'
        o += '<g transform="translate(9.6 1.6)">' + croissant(5.4, -4, -12) + croissant(11.4, -3.2, 16) + pose('M1.4-3.4L3.4-2.6L5.4-3.6L7.6-2.6L9.8-3.6L12-2.6L14.2-3.4L16.4-2.6L15.6 17H2.4Z', '#E3C08A') + plat('M12.6-2.8L14.2-3.4L16.4-2.6L15.6 17H12.4Z', '#C79A5C', .5) + fil('M5.4-1Q5 6 5.6 14', '#C79A5C', .35) + '</g>'
        return o + nu((-14.2, -10.6), (-13.4, 9.4), (7.6, 8.4), p, tour=84) + manche((-14.2, -10.6), (-13.4, 9.4), h)
    return o + nu((-14.2, -10.6), (-18, 9), (-15.4, 28), p, miroir=True) + manche((-14.2, -10.6), (-18, 9), h)
def dame(geste='bas'):
    p, c, h = '#EBC0A0', '#CDD1D7', '#6B4A9E'; f = eclaircir(h, -.24); ff = eclaircir(h, -.4)
    o = pose('M-13.6 24L-16.4 60H15.6L13 24Z', '#3F4A5C') + tete(pose('M-7-46C-11.6-41-10.8-34-11.2-28.6C-9-25-5-26-3-27.4L6-29C10-30 10.8-38 8.6-45Z', '#A4AAB4'))
    o += bras((12.4, -10.8), (16, 9), (13.8, 28.4), f, 'repos', p, revers=eclaircir(h, -.32)) + cou(p, 4.2)
    o += pose('M-6.6-18.4C-10-16.6-14.4-16.6-16-12L-12 32Q0 35.6 11 32L11.4-11C11-16 9-16.6 6.8-18.4Q0-10.6-6.6-18.4Z', '#FBE9CF') + fil('M-6.6-18.4Q0-10.6 6.8-18.4', '#E2C79A', .5) + fil('M-1.6-4Q-.6 10-1.6 26M3-4Q2.4 10 3.2 26', '#E8D0A8', .4)
    o += pose('M-7-19.8C-10-17.2-15-17-17-12.4C-18.4-7-14.8 0-14.4 8C-14.8 16-16.4 24-17 36Q-9 39-4.4 38C-2.4 20-1.6-3-7-19.8Z', h) + pose('M7-19.8C10-17 14.2-16.6 16-11.6C17.2-7 14.2 0 13.6 8C14 16 15.4 24 16.2 36Q10 38.6 6.6 38C5.6 20 5.2-3 7-19.8Z', h)
    o += plat('M13.6 8C14.2 0 17.2-7 16-11.6Q12.4 0 11.4 10L12.4 37.4L16.2 36C15.4 24 14 16 13.6 8Z', f, .55) + ''.join(fil(d, eclaircir(h, .22), .3, .8) for d in ('M-14 33.6Q-9 35.6-4.4 34.8M7 34.8Q11 35.4 15.4 33.4',)) + fil('M-5.4-14Q-1.8 6-5.4 37.4M6.8-14Q5.2 6 7.6 37.4', eclaircir(h, .3), .5) + fil('M-12.6 12Q-11.4 15-12.8 19M12 12Q10.6 15 11.4 19', ff, .4, .7)
    o += pose('M-12.6 20.4L-6.2 21.2L-6.6 30.6L-13.2 29.6Z', eclaircir(h, .07)) + fil('M-12.6 22.4L-6.4 23.2', ff, .35)
    o += ''.join(f'<circle cx="{a}" cy="{b}" r="1" fill="#10202A" opacity=".2" transform="translate(.25 .4)"/><circle cx="{a}" cy="{b}" r=".95" fill="#FFFDF7" stroke="#C9B998" stroke-width=".16"/>' for a, b in ((-5.6, -18), (-4.2, -16.2), (-2.4, -14.9), (-.4, -14.2), (1.6, -14.3), (3.5, -15.1), (5.1, -16.5), (6.2, -18.3)))
    v = visage(p, '#4B6B52', '#B0413E', '#8E939C', age=True, forme='ronde', nez=.95)
    v += '<g fill="#fff" fill-opacity=".2" stroke="#7A2230" stroke-width=".46"><rect x="-1.3" y="-41.2" width="4.8" height="4.2" rx="1.7"/><rect x="5.1" y="-41.2" width="3.2" height="4.2" rx="1.4"/><path d="M3.5-39.6Q4.3-40.2 5.1-39.6M-1.3-39.6L-5.6-39" fill="none"/></g>'
    v += pose('M4.4-50.8C-2.4-54.8-11.4-50.6-10.8-42C-10.8-37.6-13-33.4-11.4-28.8C-10-26-6.6-26.8-5.7-29.8C-4.9-33.2-6.6-37-5-41C-3.6-44.4 1.4-44.6 4.4-50.8Z', c) + pose('M3.4-51C8.2-52.4 11.6-47.4 10.2-41.6C9.8-38.6 11.2-35 9.2-31C7.9-34 8.2-37 7.9-40C7.6-44 6.4-47 3.4-51Z', c)
    v += fil('M2-50C-4-49.8-8.8-46-8.7-40.4C-8.7-36-10.6-33-9.8-29.4M-.6-47.6C-4.6-46-6.7-43-7.1-39Q-7-35-8-31', '#FFFFFF', .42) + fil('M-10-44Q-9.8-39-11-35M6.6-48.6Q9.2-45 8.9-40', '#9EA5B0', .36)
    o += tete(v)
    if geste == 'montrer': o += bras((-13.2, -11), (-22, 5), (-28, -11.6), h, 'index', p, revers=f, tour=-26, miroir=True)
    else: o += bras((-13, -10.6), (-17.6, 9), (-15.8, 28.6), h, 'repos', p, revers=f, miroir=True)
    return o
QUI = dict(lea=lea, tom=tom, vendeur=vendeur, dame=dame)
def perso(qui, x, y, k=1, inv=False, geste='bas'):
    return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{QUI[qui](geste, inv) if qui == 'vendeur' else QUI[qui](geste)}</g>'

# ---------- la tenue d'hiver ----------
def echarpe(c):
    f = eclaircir(c, -.22)
    return pose('M4-15L10-13L11.5 8L5 9Z', f) + fil('M5.4 5.5L11.2 4.6M5.2 1.5L11 .8', eclaircir(c, .55), .9) + pose('M-9-21Q0-15 9.6-21Q12-17 10-12.4Q0-6-10-12.4Q-12-17-9-21Z', c) + fil('M-9.4-16.6Q0-10.6 10-16.6', f, .6)
def bonnet(c):
    f = eclaircir(c, -.22)
    return ('<g transform="translate(0 1.4)">' + pose('M-10.2-45C-11.6-58 -5-63 .4-63C6.6-63 12-57 10.8-45Z', c) + fil('M-5.4-47Q-6.4-56-2.4-62M.3-47V-62.4M6-47Q7-56 3.2-62', f, .6)
            + pose('M-11.4-48.6Q0-51.4 11.8-48.6L11.4-43Q0-45.8-11-43Z', '#FFF3DC') + pose('M-3.6-63.6A4 4 0 1 1 4.4-63.6A4 4 0 1 1-3.6-63.6Z', '#FFFBF2') + '</g>')
def en_hiver(qui, x, y, k=1, c='#F2B632', inv=False, geste='bas', tete_nue=False):
    """Un personnage avec son écharpe, et son bonnet s'il est dehors."""
    return perso(qui, x, y, k, inv, geste) + f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{echarpe(c)}{"" if tete_nue else bonnet(c)}</g>'
