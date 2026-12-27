"""Le marché en papier découpé : l'étal, sa bâche, et ce qu'on y pose. f(x, y, taille), centrés, comme dans manger.py."""
from manger import objet, reflet
import manger as A
import jardin as J
from personnages import pose, plat, fil
from fete import rond
@objet
def asperges(): return ''.join(pose(f'M{x-5} 46V-26Q{x} -50 {x+5} -26V46Z', c) + ''.join(plat(f'M{x-5} {y}l5-6l5 6z', '#D9E4B0' if c == '#FFF8E4' else '#4A7D2E') for y in (-14, 2, 34)) for x, c in ((-18, '#FFF8E4'), (18, '#FFF8E4'), (-9, '#7DB04A'), (10, '#7DB04A'), (0, '#FFF8E4'))) + pose('M-26 10H26V22H-26Z', '#C41627')
@objet
def miel(): return pose('M-26-28Q-34-22-34-12V38Q-34 46-26 46H26Q34 46 34 38V-12Q34-22 26-28Z', '#F2A81D') + pose('M-29-46H29V-28H-29Z', '#7A4B2E') + pose('M-24-4H24V28H-24Z', '#FFF3DC') + ''.join(plat(f'M{a} {b}l5-3l5 3v6l-5 3l-5-3z', '#F2B632') for a, b in ((-15, 4), (-3, 4), (-9, 14), (3, 14), (9, 4))) + reflet('M-30-10h4v44h-4Z', .5)
@objet
def bouquet(): return ''.join(fil(f'M0 40L{x} -8', '#3F8F3A', 4) for x in (-18, 0, 18)) + ''.join(pose(rond(x, y, 12), c) + plat(rond(x, y, 4.500), '#FFE27A') for x, y, c in ((-24, -16, '#E23B7E'), (24, -16, '#F07B2E'), (0, -30, '#C41627'), (-10, -8, '#fff'), (12, -8, '#C25AA8'))) + pose('M-22 4H22L10 48H-10Z', '#F6D9B4') + fil('M-15 25H15', '#C41627', 5)
@objet
def panier_plein(): return fil('M-34 2Q0-64 34 2', '#8A5A33', 6) + A.carotte(-20, -10, 42) + A.salade(8, -8, 40) + pose(rond(24, -2, 11), '#D3182F') + pose('M-42 0H42L32 42Q0 48-32 42Z', '#C98B4B') + ''.join(fil(d, '#8A5A33', 2.4) for d in ('M-39 12H39', 'M-36 24H36', 'M-33 35H33')) + ''.join(fil(f'M{a} 2L{a*.8:.0f} 42', '#8A5A33', 2) for a in (-26, -9, 9, 26))
@objet
def oeufs(): return ''.join(pose(f'M{x-9} 8Q{x-10} -16 {x} -20Q{x+10} -16 {x+9} 8Z', '#EDBE93') for x in (-27, -9, 9, 27)) + pose('M-46 2H46L38 30H-38Z', '#A9B3BC') + fil('M-18 4V28M0 4V28M18 4V28', '#7C8791', 2)
@objet
def radis(): return ''.join(pose(d, '#4F9A3C') for d in ('M0-8Q-30-30-22-48Q-2-40 0-8Z', 'M0-8Q30-30 22-48Q2-40 0-8Z')) + ''.join(pose(rond(a, b, 12, 14), '#D3214F') + fil(f'M{a} {b+13}v10', '#F6D0DC', 2.4) for a, b in ((-18, 6), (18, 6), (0, 14)))
def cagette(x, y, l, quoi, n, t, c='#C98B52'):
    """[y] : le bas de la cagette. n pièces de la denrée dépassent."""
    h = l * .3; pas = (l - t * .8) / max(1, n - 1)
    return ''.join(quoi(x - l / 2 + t * .4 + i * pas, y - h - t * (.18 if i % 2 else .3), t) for i in range(n)) + pose(f'M{x-l/2} {y-h}H{x+l/2}V{y}H{x-l/2}Z', c) + ''.join(plat(f'M{x-l/2} {y-h+h*k}H{x+l/2}V{y-h+h*k+h*.09}H{x-l/2}Z', '#8A5A33') for k in (.31, .64))
def bache(x0, x1, y, h, c1='#C41627', c2='#FFF6E0', n=9):
    """La toile rayée : bord haut en y, festons en bas."""
    p = (x1 - x0) / n
    return ''.join(pose(f'M{x0+i*p+(n/2-i)*p*.12:.2f} {y}H{x0+(i+1)*p+(n/2-i-1)*p*.12:.2f}L{x0+(i+1)*p:.2f} {y+h}A{p/2:.2f} {p*.42:.2f} 0 0 1 {x0+i*p:.2f} {y+h}Z', c1 if i % 2 == 0 else c2) for i in range(n))
def poteaux(x0, x1, y, bas): return ''.join(pose(f'M{x} {y}h2.4V{bas}h-2.4Z', '#7A4B2E') for x in (x0, x1 - 2.4))
def comptoir(x0, x1, y, bas, c='#2A7D6B'):
    return pose(f'M{x0} {y+3}H{x1}V{bas}H{x0}Z', c) + ''.join(plat(f'M{x} {y+3}h.7V{bas}h-.7Z', '#174F44') for x in range(int(x0) + 8, int(x1), 9)) + pose(f'M{x0-3} {y}H{x1+3}V{y+4}H{x0-3}Z', '#A56B3C')
