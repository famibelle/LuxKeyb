"""Les pièces en papier découpé des fêtes de fin d'année : neige, luge, fusée, feux d'artifice. Même facture que la une."""
import math, random
from personnages import pose, fil, plat, echarpe
from une import decoupe, eclaircir
OR_, NEIGE, BOIS, CHARBON = '#F5B92E', '#F4F7FF', '#8A5A34', '#2B2A33'
rond = lambda x, y, r, ry=None: f'M{x-r} {y}A{r} {ry or r} 0 1 1 {x+r} {y}A{r} {ry or r} 0 1 1 {x-r} {y}Z'

def gerbe(x, y, r, c=OR_, n=18, w=None):
    """Une fleur de feu d'artifice : des tiges longues et courtes, une perle au bout, comme dans les décors des cartes."""
    w = w or max(.35, r * .035); o = ''
    for i in range(n):
        a = 2 * math.pi * i / n; q = r if i % 2 else r * .72
        o += f'<path d="M{x+r*.2*math.cos(a):.2f} {y+r*.2*math.sin(a):.2f}L{x+q*math.cos(a):.2f} {y+q*math.sin(a):.2f}" stroke="{c}" stroke-width="{w:.2f}" stroke-linecap="round"/><circle cx="{x+q*math.cos(a):.2f}" cy="{y+q*math.sin(a):.2f}" r="{w*1.5:.2f}" fill="{eclaircir(c, .5)}"/>'
    return f'<circle cx="{x}" cy="{y}" r="{r*.5:.2f}" fill="{c}" opacity=".22"/>' + o
def etoile_d(x, y, r, p=.46):
    return 'M' + 'L'.join(f'{x+(r if i%2==0 else r*p)*math.sin(math.pi*i/5):.2f} {y-(r if i%2==0 else r*p)*math.cos(math.pi*i/5):.2f}' for i in range(10)) + 'Z'
def etoile(x, y, t, c=OR_): return pose(etoile_d(x, y + t * .02, t * .5), c)
def groupe(x, y, k, d, inv=False): return f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">{d}</g>'
def fusee(x, y, t, c='#C41627', inv=False):
    """Une fusée de feu d'artifice sur sa baguette, penchée, avec sa traîne d'étincelles."""
    d = fil('M0 8V46', BOIS, 2.4) + pose('M-9 10H9V-22H-9Z', c) + plat('M-9-4H9V2H-9Z', '#FFF3DC') + pose('M-13-21L0-44L13-21Z', OR_) + ''.join(f'<path d="{etoile_d(a, b, 3.4)}" fill="{OR_}"/>' for a, b in ((-15, 22), (13, 28), (-11, 40), (16, 14)))
    return groupe(x, y, t / 100, f'<g transform="rotate(22)">{d}</g>', inv)
def luge(x, y, t, c='#C41627'):
    d = fil('M-44 30H34Q50 30 48 12', BOIS, 5) + fil('M-28 10V29M20 10V29', BOIS, 4) + pose('M-46 2H40V12H-46Z', c) + plat('M-46 6H40V7.4H-46Z', eclaircir(c, -.25))
    return groupe(x, y, t / 100, d)
def bonhomme(x, y, t, c='#C41627', main='', leve=True):
    """Le bonhomme de neige, posé sur [y], haut de [t]. main : ce qu'il tient dans sa main levée."""
    d = fil('M-22-74L-46-62M-40-65L-46-72M-40-65L-44-57', BOIS, 3) + (fil('M22-78L48-100M42-95L52-93M42-95L42-106', BOIS, 3) if leve else fil('M22-74L46-62M40-65L46-72M40-65L44-57', BOIS, 3))
    d += (f'<g transform="translate(48 -100)">{main}</g>' if main else '')
    d += pose(rond(0, -29, 34, 30), NEIGE) + pose(rond(0, -74, 25, 23), NEIGE) + ''.join(plat(rond(a, b, 2.3), CHARBON) for a, b in ((0, -70), (0, -60), (0, -38), (0, -26)))
    d += pose('M6-90L17-88L20-62L9-62Z', eclaircir(c, -.2)) + pose(rond(0, -108, 18), NEIGE) + pose('M-20-97Q0-86 20-97L21-88Q0-77-21-88Z', c)
    d += plat(rond(-6.5, -112, 2), CHARBON) + plat(rond(6.5, -112, 2), CHARBON) + pose('M-1-108.5L17-104.5L-1-103Z', '#F0802A') + ''.join(plat(rond(a, b, 1), CHARBON) for a, b in ((-8, -101), (-4.4, -98.6), (0, -97.8), (4.4, -98.6)))
    d += pose('M-14-122L-13-146H13L14-122Z', CHARBON) + plat('M-13.8-128H13.8L14-122H-14Z', c) + pose('M-23-123H23V-118.5H-23Z', CHARBON)
    return groupe(x, y, t / 146, d)
def bonnet_simple(x, y, t, c=OR_, r=0):
    """Un bonnet à pompon, posé par le milieu de son revers."""
    d = pose('M-13-3C-13-20-6-25 0-25C6-25 13-20 13-3Z', c) + fil('M-5-5Q-6-16-2-24M5-5Q6-16 2-24', eclaircir(c, -.25), .9) + pose('M-15-6Q0-9 15-6V1Q0-2-15 1Z', '#FFF3DC') + pose(rond(0, -27, 5), '#FFFBF2')
    return f'<g transform="translate({x} {y}) rotate({r}) scale({t/30})">{d}</g>'
def gateau(x, y, t):
    d = pose(rond(0, 36, 46, 7), '#FFFFFF') + pose('M-34-2V28Q0 42 34 28V-2Z', '#B9773F') + plat('M-34 12Q0 26 34 12V18Q0 32-34 18Z', '#C41627') + pose('M-36-4Q-36-14 0-14T36-4V4Q30 14 24 5Q17 17 10 7Q2 20-6 8Q-14 18-21 6Q-29 14-36 4Z', '#FFFBF0')
    d += ''.join(pose(f'M{a-2}-10V-30H{a+2}V-10Z', c) + plat(f'M{a}-43Q{a+5}-34 {a}-31Q{a-5}-34 {a}-43Z', OR_) for a, c in ((-18, '#00A1DE'), (0, '#C41627'), (18, '#00A1DE')))
    return groupe(x, y, t / 100, d)
def flocon(x, y, t, c='#8FD0EE'):
    b = 'M0 0V-46M0-30L-11-41M0-30L11-41M0-16L-9-25M0-16L9-25'
    return groupe(x, y, t / 100, ''.join(f'<path d="{b}" transform="rotate({a})" stroke="{c}" stroke-width="6" stroke-linecap="round" fill="none"/>' for a in range(0, 360, 60)))
def bougie(x, y, t, c='#C41627'):
    d = pose(rond(0, 40, 26, 6), OR_) + pose('M-11 40V-14H11V40Z', c) + fil('M0-14V-20', CHARBON, 2) + plat('M0-48Q14-30 0-20Q-14-30 0-48Z', OR_) + plat('M0-38Q6-28 0-22Q-6-28 0-38Z', '#FFF3DC')
    return groupe(x, y, t / 100, d)
def etoiles(n, x0, x1, y0, y1, graine=3, c='#FFF3C4'):
    r = random.Random(graine); return ''.join(f'<circle cx="{r.uniform(x0, x1):.1f}" cy="{r.uniform(y0, y1):.1f}" r="{r.uniform(.35, .95):.2f}" fill="{c}"/>' for _ in range(n))
def pendule(x, y, t, c='#1F7FC4'):
    """Une horloge ronde sur son socle, presque minuit. Un réveil se dit autrement (Wecker)."""
    d = pose('M-30 38H30L36 47H-36Z', c) + pose(rond(0, -4, 44), c) + plat(rond(0, -4, 35), '#FFFDF5')
    d += ''.join(fil(f'M{31*math.sin(a):.1f} {-4-31*math.cos(a):.1f}L{(25 if i % 3 == 0 else 28)*math.sin(a):.1f} {-4-(25 if i % 3 == 0 else 28)*math.cos(a):.1f}', CHARBON, 3 if i % 3 == 0 else 1.8) for i in range(12) for a in [math.pi * i / 6])
    d += fil('M0-4L-2.5-19', CHARBON, 4.6) + fil('M0-4L-13.500-27', CHARBON, 3) + plat(rond(0, -4, 3.4), '#C41627')
    return groupe(x, y, t / 100, d)
