"""Les objets du bureau en papier découpé : f(x, y, taille), centrés. Même dessin que manger.py."""
from manger import objet, reflet
from personnages import pose, plat, fil
rond = lambda x, y, r, ry=None: f'M{x-r} {y}A{r} {ry or r} 0 1 1 {x+r} {y}A{r} {ry or r} 0 1 1 {x-r} {y}Z'
@objet
def portable(c='#5A6B78'): return pose('M-40-34Q-40-38-36-38H36Q40-38 40-34V22H-40Z', c) + pose(rond(0, -8, 6.5), '#DDE6EA') + pose('M-49 22H49L46 30H-46Z', '#8E9CA6')
@objet
def ecran(c='#2F7F8C'): return pose('M-9 18H9L13 40H-13Z', '#6E7C86') + pose('M-24 38H24V45H-24Z', '#8E9CA6') + pose('M-46-42H46V22H-46Z', '#33424C') + plat('M-41-37H41V17H-41Z', '#E9F3F5') + ''.join(plat(f'M-35 {y}h{w}v4h-{w}Z', k) for y, w, k in ((-31, 38, c), (-22, 62, '#B7C6CC'), (-14, 56, '#B7C6CC'), (-6, 64, '#B7C6CC'), (2, 30, '#B7C6CC')))
@objet
def tasse(c='#C41627'): return fil('M-10-30Q-16-37-10-43M4-30Q-2-37 4-43', '#FFFFFF', 3.6, .85) + fil('M24-12Q42-14 40 4T20 20', c, 7) + pose('M-28-22H26V18Q26 34 10 34H-12Q-28 34-28 18Z', c) + pose(rond(-1, -22, 27, 5.5), '#5A2E17') + reflet('M-22-12h5v32q-5-2-5-8Z', .4)
@objet
def dossiers(): return ''.join(pose(f'M{a} {y}H{b}V{y+13}H{a}Z', c) + plat(f'M{a+5} {y+4}H{a+24}V{y+9}H{a+5}Z', '#fff', .85) for a, b, y, c in ((-46, 44, 26, '#1F7FA6'), (-40, 47, 13, '#F2B632'), (-47, 40, 0, '#C41627'), (-42, 45, -13, '#2F7F4C'))) + pose('M-38-19L36-24L40-14L-36-13Z', '#FFFDF5')
@objet
def combine(c='#33424C'): return pose('M-38 36L-28-4H28L38 36Z', c) + pose(rond(0, 16, 14), '#E9EEF0') + ''.join(plat(rond(a, b, 2), c) for a, b in ((-6, 10), (0, 7), (6, 10), (-8, 17), (8, 17), (-5, 23), (5, 23), (0, 25))) + pose('M-46-16Q-46-30-30-30H30Q46-30 46-16V-6H28V-14H-28V-6H-46Z', c)
@objet
def lampe(c='#C41627'): return pose('M-26 38H22V46H-26Z', c) + fil('M-4 40L-18-4L14-32', '#6E7C86', 5) + pose('M2-46L38-26Q34-8 16-6L-6-32Q-6-42 2-46Z', c) + plat('M16-6Q34-8 38-26L42-14Q38 0 24 2Z', '#FFE59A')
def bureau(x0, x1, y0, y1, c='#8A5433'):
    """Une table de travail vue de face, avec deux tiroirs."""
    m = lambda a, b: pose(f'M{a} {y0+8}H{b}V{y0+24}H{a}Z', '#A5683F') + pose(rond((a+b)/2, y0+16, 2.2), '#F2D9A8')
    return pose(f'M{x0} {y0}H{x1}V{y1}H{x0}Z', c) + m(x0 + 14, x0 + 74) + m(x1 - 74, x1 - 14) + pose(f'M{x0-3} {y0-4}H{x1+3}V{y0+2}H{x0-3}Z', '#B97B4B')
