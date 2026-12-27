"""Les choses à manger et la vaisselle, en papier découpé, comme fete.py. Chacune se dessine centrée : objet(x, y, taille)."""
import math
from personnages import pose, fil, plat
from une import eclaircir
from fete import groupe, rond
FEU, VERT, CREME_, CROUTE, BLANC, ROUGEV, TOLE = '#C41627', '#2F8F4E', '#FFF3DC', '#C9823A', '#FFFFFF', '#E23B2E', '#8FA3B5'
reflet = lambda d, o=.55: plat(d, '#FFFFFF', o)
def objet(f):
    def g(x, y, t, *a, inv=False, r=0, **k):
        d = f(*a, **k); return groupe(x, y, t / 100, f'<g transform="rotate({r})">{d}</g>' if r else d, inv)
    g.__doc__, g.__wrapped__ = f.__doc__, f; return g
@objet
def pomme(c=ROUGEV): return fil('M1-24Q2-38 10-45', '#6B4326', 5) + pose('M6-32Q18-48 36-40Q26-24 6-32Z', VERT) + pose('M0-23C-14-34-42-30-43 2C-43 28-22 48-8 45Q0 42 8 45C22 48 43 28 43 2C42-30 14-34 0-23Z', c) + reflet('M-32-4Q-31-18-20-20Q-27-12-27 0Q-31 2-32-4Z')
@objet
def banane(): return pose('M-32-44L-22-46Q-20-10 6 10Q26 24 45 16L47 24Q22 48-10 32Q-42 12-32-44Z', '#FFD23C') + plat('M-32-44L-22-46L-22-38L-32-37Z', '#6B4326') + plat('M40 17L45 16L47 24L42 26Z', '#6B4326') + fil('M-27-34Q-24 6 6 21Q22 28 38 23', '#D9A21B', 2.4)
@objet
def tomate(): return pose('M0-26C-30-40-46-18-45 6C-44 30-24 42 0 42S44 30 45 6C46-18 30-40 0-26Z', '#E5432F') + pose('M0-27L-24-34L-12-24L-20-12L-3-20L4-8L9-21L25-17L14-26L22-36L4-29L4-42L-4-42Z', VERT) + reflet('M-34 4Q-34-10-24-14Q-30-4-29 7Z')
@objet
def carotte(): return ''.join(pose(d, VERT) for d in ('M-4-22Q-30-34-26-48Q-8-44 0-24Z', 'M4-22Q30-34 26-48Q8-44 0-24Z', 'M-4-20Q-9-40 0-50Q9-40 4-20Z')) + pose('M-19-20Q0-32 19-20Q18 14 2 48Q0 50-2 48Q-18 14-19-20Z', '#F0802A') + fil('M-17-8H-5M17 2H5M-12 14H-3M8 24H1', '#B9561A', 2.6)
@objet
def pain(): return pose('M-46 26V-4Q-46-26-24-26H24Q46-26 46-4V26Q46 32 40 32H-40Q-46 32-46 26Z', CROUTE) + ''.join(pose(f'M{a}-24Q{a+12}-8 {a+4} 8Q{a-8}-6 {a}-24Z', CREME_, .2) for a in (-26, -4, 18)) + plat('M-46 22H46V26Q46 32 40 32H-40Q-46 32-46 26Z', '#9C5F26')
@objet
def fromage(): return pose('M-46 2L18-32Q44-26 46 2V32H-46Z', '#F6B92B') + pose('M-46 2H46V32H-46Z', '#FFD25A') + ''.join(plat(rond(a, b, r), '#D9941A') for a, b, r in ((-26, 15, 7), (4, 22, 5), (24, 13, 8), (10, -14, 5)))
@objet
def lait(): return pose('M-12-48H12V-34Q24-24 24-10V42Q24 47 19 47H-19Q-24 47-24 42V-10Q-24-24-12-34Z', '#DDEDF5') + plat('M-21-6H21V41Q21 44 18 44H-18Q-21 44-21 41Z', BLANC) + pose('M-14-52H14V-42H-14Z', '#1F7FC4') + pose('M-15 6H15V28H-15Z', '#8FD0EE') + reflet('M-17-2H-13V38H-17Z', .9)
@objet
def oeuf(c='#EDBE93'): return pose('M0-42C22-42 34-8 34 12C34 32 20 44 0 44S-34 32-34 12C-34-8-22-42 0-42Z', c) + reflet('M-23 4Q-22-14-12-24Q-16-8-17 6Z')
@objet
def pizza(): return pose('M-44-26Q0-48 44-26L0 48Z', '#FFD25A') + pose('M-47-24Q0-50 47-24L42-13Q0-36-42-13Z', CROUTE) + ''.join(pose(rond(a, b, r), '#D8402E') for a, b, r in ((-14, -8, 8), (14, -4, 8), (1, 20, 7))) + ''.join(plat(f'M{a} {b}q6-5 9 1q-5 5-9-1Z', VERT) for a, b in ((-4, 4), (-26, -16), (22, -18)))
@objet
def soupe(c='#F0802A', vapeur=True): return (fil('M-16-24Q-24-34-16-41T-16-50M0-24Q-8-34 0-41T0-50M16-24Q8-34 16-41T16-50', '#B9C7D2', 3.4) if vapeur else '') + pose('M-46-8H46Q42 36 18 40V45H-18V40Q-42 36-46-8Z', '#1F7FC4') + pose(rond(0, -8, 46, 10), '#EAF4FA') + plat(rond(0, -7, 38, 7), c) + ''.join(plat(rond(a, b, 4, 2), k) for a, b, k in ((-20, -8, VERT), (4, -5, '#FFD25A'), (22, -8, VERT))) + reflet('M-34 6Q-31 20-22 28Q-27 14-28 5Z', .35)
@objet
def glace(boules=('#8A4B2A', '#FFF0C4', '#F48FA8')):
    n = len(boules); k = {1: 1.25, 2: 1.05, 3: .92}[n]; o = ''
    P = {1: [(0, -14)], 2: [(-10, -12), (11, -13)], 3: [(-13, -8), (13, -8), (0, -28)]}[n]
    o = pose('M-22-4H22L0 48Z', '#E2A455') + fil('M-14 0L6 32M-2 0L11 22M14 0L-6 32M2 0L-11 22', '#B9773F', 1.8)
    return o + ''.join(pose(rond(a, b, 15 * k), c) + reflet(f'M{a-10*k} {b}Q{a-10*k} {b-8*k} {a-3*k} {b-10*k}Q{a-7*k} {b-5*k} {a-7*k} {b+1}Z') for (a, b), c in zip(P, boules)) + pose('M-25-6Q-18 2-12-3T0-2T12-3T25-6V1H-25Z', '#E2A455')
@objet
def crepes(): return pose(rond(0, 24, 47, 12), BLANC) + ''.join(pose(f'M-36 {y}A36 9 0 0 1 36 {y}V{y+7}A36 9 0 0 1-36 {y+7}Z', c) for y, c in ((14, '#D9963F'), (5, '#EDB45C'), (-4, '#D9963F'), (-13, '#F3C26F'))) + pose('M-8-19L6-23L12-16L-2-11Z', '#FFF0A8')
@objet
def fraise(): return pose('M0 47C-22 38-42 8-36-12C-32-28-10-28 0-20C10-28 32-28 36-12C42 8 22 38 0 47Z', '#E0304A') + ''.join(plat(f'M{a} {b}q2.6 3 0 6q-2.6-3 0-6Z', '#FFE08A') for a, b in ((-22, -8), (-6, -8), (10, -8), (24, -6), (-16, 6), (0, 6), (16, 6), (-8, 20), (8, 20), (0, 32))) + pose('M0-19L-26-26L-12-32L-18-44L0-33L18-44L12-32L26-26Z', VERT)
@objet
def oignon(): return pose('M-5-44Q-2-30-20-20C-48-8-46 34 0 40C46 34 48-8 20-20Q2-30 5-44Z', '#C98A4B') + fil('M-4-26Q-34 0-14 36M4-26Q34 0 14 36M0-26V38', '#99602A', 2.2) + fil('M-6 41L-9 48M0 41V49M6 41L9 48', '#99602A', 2)
@objet
def raisin(): return fil('M0-26L6-46', '#6B4326', 5) + pose('M4-32Q20-50 38-38Q30-22 4-32Z', VERT) + ''.join(pose(rond(a, b, 11), '#6B3F9A', .2) for a, b in ((-24, -16), (-8, -20), (8, -20), (24, -14), (-16, 0), (0, -3), (16, 1), (-8, 17), (8, 17), (0, 33)))
@objet
def citron(): return pose('M-48 2Q-38-4-34-14Q-18-34 6-32Q30-30 38-10Q41-3 48 0Q42 6 38 14Q24 34 0 33Q-26 32-35 12Q-38 5-48 2Z', '#FFE04A') + reflet('M-22-8Q-14-22 2-22Q-10-14-14-2Z', .7)
@objet
def cerise(): return fil('M-18 14Q-12-24 14-42Q14-10 20 12', '#4F7F35', 4) + pose('M14-42Q32-52 44-38Q30-28 14-42Z', VERT) + pose(rond(-20, 26, 19), '#C41627') + pose(rond(20, 24, 19), '#C41627') + reflet('M-32 24Q-31 15-24 13Q-28 20-28 27Z') + reflet('M8 22Q9 13 16 11Q12 18 12 25Z')
@objet
def pommedeterre(): return pose('M-44 6C-44-20-18-34 8-30C34-26 48-8 44 14C40 34 14 36-10 34C-32 32-44 24-44 6Z', '#D2A15E') + ''.join(fil(d, '#94683A', 2.4) for d in ('M-20-8q5 3 9 0', 'M10-14q5 3 9 0', 'M-6 14q5 3 9 0', 'M22 10q5 3 9 0'))
@objet
def salade(): return pose('M-46 8Q-50-14-30-18Q-28-38-6-34Q8-48 22-34Q44-32 42-12Q54 6 38 18Q28 40 0 38Q-32 40-46 8Z', '#5DA83F') + pose('M-28 8Q-32-10-14-14Q-6-28 8-20Q28-20 26-2Q32 14 16 20Q-4 32-28 8Z', '#A4D65E') + fil('M0 34Q-2 8 4-14M0 20Q-14 12-20 4M1 14Q14 10 20 0', '#EAF6C8', 2.6)
@objet
def farine(): return pose('M-30-34H30L34 44Q34 47 30 47H-30Q-34 47-34 44Z', '#F3E3C3') + pose('M-32-46Q-16-40 0-46T32-46V-32H-32Z', '#E0C99B') + fil('M0 30V-10', '#C9823A', 3) + ''.join(pose(f'M0 {y}Q{s*14} {y-2} {s*15} {y-13}Q{s*3} {y-12} 0 {y}Z', '#E6A93C', .2) for y in (22, 10, -2) for s in (-1, 1))
@objet
def sucre(): return ''.join(pose(f'M{a} {b}L{a+12} {b-8}H{a+38}V{b+16}L{a+26} {b+24}H{a}Z', '#E3EEF5') + plat(f'M{a} {b}H{a+26}V{b+24}H{a}Z', '#FFFFFF') + plat(f'M{a+26} {b}L{a+38} {b-8}V{b+16}L{a+26} {b+24}Z', '#C7D8E4') for a, b in ((-42, 14), (2, 14), (-20, -18)))
@objet
def sel(): return pose('M-20-22H20L26 40Q26 46 20 46H-20Q-26 46-26 40Z', '#DDEDF5') + plat('M-21 6H21L24 42H-24Z', '#FFFFFF') + pose('M-20-22Q-20-44 0-44T20-22Z', TOLE) + ''.join(plat(rond(a, b, 2.2), '#33424F') for a, b in ((-8, -32), (0, -37), (8, -32), (0, -29)))
@objet
def beurre(): return pose(rond(0, 26, 47, 11), BLANC) + pose('M-34 0L-22-14H36V12L26 24H-34Z', '#FFE27A') + plat('M-34 0H26V24H-34Z', '#FFD23C') + plat('M26 0L36-14V12L26 24Z', '#E0AC1E')
@objet
def verre(c='#8FD0EE', paille=True): return (fil('M8 30L20-48L32-50', FEU, 4) if paille else '') + pose('M-28-34H28L21 42Q20 46 16 46H-16Q-20 46-21 42Z', '#E7F2F8') + plat('M-24.500-12H24.500L19 42H-19Z', c) + reflet('M-20-26H-15L-11 34H-15Z', .85)
@objet
def assiette(c='#1F7FC4'): return pose(rond(0, 0, 47), BLANC) + f'<circle r="39" fill="none" stroke="{c}" stroke-width="2.6"/>' + plat(rond(0, 0, 30), '#F1F5F8')
@objet
def cuillere(): return pose('M-4-4H4L5 46Q0 50-5 46Z', TOLE) + pose(rond(0, -26, 13, 21), TOLE) + reflet('M-7-26Q-7-38 0-42Q-4-32-4-22Z')
@objet
def fourchette(): return pose('M-14-48H-9V-24H-3V-48H3V-24H9V-48H14V-18Q14-8 4-4L5 46Q0 50-5 46L-4-4Q-14-8-14-18Z', TOLE)
@objet
def couteau(): return pose('M-4 4H5V46Q0 50-4 46Z', '#6B4326') + pose('M5 4H-5V-40Q-4-48 5-49Z', TOLE)
@objet
def marmite(c=FEU, vapeur=True, couvercle=False):
    d = fil('M-18-34Q-28-44-18-52T-18-64M2-34Q-8-44 2-52T2-64M22-34Q12-44 22-52T22-64', '#DDE6EC', 4) if vapeur else ''
    d += pose('M-58-8H-42V4H-52Q-58 4-58-2ZM58-8H42V4H52Q58 4 58-2Z', eclaircir(c, -.3)) + pose('M-46-18H46V30Q46 44 32 44H-32Q-46 44-46 30Z', c) + plat('M-46 14H46V22H-46Z', eclaircir(c, -.2)) + reflet('M-38-8H-31V32Q-37 32-38 26Z', .35)
    return d + (pose('M-48-18Q-46-36 0-38Q46-36 48-18Z', eclaircir(c, -.15)) + pose(rond(0, -42, 7, 6), '#F5B92E') if couvercle else pose(rond(0, -18, 47, 9), eclaircir(c, -.3)) + plat(rond(0, -17, 41, 6.4), '#F0A53A') + ''.join(plat(rond(a, b, 4.4, 2.2), k) for a, b, k in ((-24, -18, VERT), (-6, -15, '#E5432F'), (12, -19, '#FFE08A'), (28, -16, VERT))))
@objet
def panier(): return f'<path d="M-34-6Q-34-46 0-46T34-6" fill="none" stroke="#8A5A34" stroke-width="6"/>' + pose('M-46-8H46L36 40Q35 45 30 45H-30Q-35 45-36 40Z', '#C98B52') + ''.join(fil(d, '#94602F', 2.4) for d in ('M-42 6H42', 'M-39 20H39', 'M-36 33H36', 'M-22-6L-18 44', 'M0-6V44', 'M22-6L18 44'))
@objet
def confiture(): return pose('M-28-26H28Q34-18 34-10V38Q34 46 26 46H-26Q-34 46-34 38V-10Q-34-18-28-26Z', '#D93A55') + pose('M-31-42H31V-25H-31Z', '#F4F0E6') + fil('M-20-41V-26M-8-41V-26M4-41V-26M16-41V-26', FEU, 3) + pose('M-23-2H23V28H-23Z', CREME_) + groupe(0, 13, .24, fraise.__wrapped__())
@objet
def chocolat(): return pose('M-32-46H32V46H-32Z', '#6B3A1E') + ''.join(plat(f'M{a} {b}h25v17h-25Z', '#8A4E2B') for a in (-28, 3) for b in (-42, -20, 2)) + pose('M-36 20L-24 14L-12 20L0 14L12 20L24 14L36 20V48H-36Z', FEU) 
@objet
def toque(): return pose('M-26 40V8Q-48 4-46-16Q-44-34-24-34Q-14-48 4-46Q20-46 26-34Q46-34 46-14Q46 4 26 8V40Z', BLANC) + fil('M-12 6V20M0 4V20M12 6V20', '#C9D6E2', 2.6) + pose('M-28 26H28V44H-28Z', '#EEF3F7')
TOUT = {k: v for k, v in globals().items() if hasattr(v, '__wrapped__')}
def nappe(x0, x1, y0, y1, c='#C41627', bois='#A56B3C'):
    """Une table et sa nappe à carreaux, vue de face. y0 : le dessus de la table."""
    n = max(3, int((x1 - x0) / 9)); p = (x1 - x0) / n; o = pose(f'M{x0} {y0}H{x1}V{y1-5}' + f'q-{p/2:.2f} {p:.1f}-{p:.2f} 0' * n + 'Z', '#FFFDF5')
    o += ''.join(f'<path d="M{x0+p*(i+.5):.2f} {y0}V{y1-2.5}" stroke="{c}" stroke-width="{p*.42:.2f}" opacity=".5"/>' for i in range(n))
    o += ''.join(f'<path d="M{x0} {y}H{x1}" stroke="{c}" stroke-width="{p*.42:.2f}" opacity=".5"/>' for y in [y0 + p * (k + .65) for k in range(max(1, int((y1 - y0 - 5) / p)))])
    return o + pose(f'M{x0-3} {y0-2.4}H{x1+3}V{y0+1.5}H{x0-3}Z', bois)
