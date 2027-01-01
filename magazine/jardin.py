"""Le jardin et ses animaux en papier découpé : f(x, y, taille), centrés. Même dessin que manger.py. Jamais d'yeux sur les animaux."""
import math
from manger import objet, reflet
from personnages import pose, plat, fil
from fete import rond
VERT, TIGE = '#2F8F4E', '#2F7F3E'
feuille = lambda c=VERT: pose('M-2 44Q-26 26-24-2Q-6 14-2 44ZM2 44Q26 30 28 6Q8 18 2 44Z', c)
@objet
def tulipe(c='#E23B4E'): return fil('M0 46V-6', TIGE, 5) + feuille() + pose('M-20-44L-9-32L0-48L9-32L20-44Q24-8 0-4Q-24-8-20-44Z', c) + reflet('M-14-32Q-16-14-7-10Q-10-20-10-30Z', .4)
@objet
def marguerite(c='#FFFFFF', k='#F2B632'): return fil('M0 46V-14', TIGE, 5) + feuille() + ''.join(f'<g transform="translate(0 -18) rotate({a})">' + pose('M0-6Q-9-22 0-30Q9-22 0-6Z', c, .15) + '</g>' for a in range(0, 360, 36)) + pose(rond(0, -18, 8.5), k)
@objet
def tournesol(): return fil('M0 48V-10', TIGE, 6) + feuille() + ''.join(f'<g transform="translate(0 -14) rotate({a})">' + pose('M0-10Q-8-26 0-35Q8-26 0-10Z', '#FFC72E', .15) + '</g>' for a in range(0, 360, 24)) + pose(rond(0, -14, 15), '#7A4B2E')
@objet
def escargot(c='#E08A3C', k='#F3D9A8'):
    return (fil('M30 6L36-14M36 8L46-10', k, 4) + pose(rond(36, -16, 3), k) + pose(rond(47, -12, 3), k) + pose('M-46 34Q-30 24-12 26H16Q28 24 26 8Q28-2 37 0Q46 2 45 14Q44 36 24 36H-44Z', k)
            + pose(rond(-6, 4, 29), c) + fil('M-6 4Q-2-4-10-6Q-22-6-20 8Q-16 22 0 18Q14 12 10-6Q4-20-12-18', '#8A4B1E', 4))
@objet
def ver(c='#E58A8A'): return fil('M-42 26Q-34-6-18 12T8 12T30 0T36-24', c, 13) + ''.join(plat(rond(a, b, 1.7), '#B85C5C') for a, b in ((-32, 9), (-17, 13), (-2, 18), (14, 7), (29, 1))) + fil('M31-31Q35-28 40-30', '#8A3030', 2)
@objet
def papillon(c='#E4572E', k='#FFD25A'):
    a = lambda s: pose(f'M0-4C{s*10}-40 {s*46}-44 {s*46}-20C{s*46} 0 {s*16} 6 0 4Z', c) + pose(f'M0 4C{s*20} 4 {s*38} 14 {s*32} 30C{s*24} 44 {s*6} 26 0 8Z', c) + plat(rond(s*28, -20, 7), k) + plat(rond(s*20, 22, 5), k)
    return a(-1) + a(1) + fil('M0-18Q-4-32-12-38M0-18Q4-32 12-38', '#3A2214', 2.4) + pose('M-3.6-18Q0-24 3.6-18L2.6 24Q0 30-2.6 24Z', '#3A2214')
@objet
def coccinelle(): return ''.join(fil(f'M{s*20} {y}L{s*40} {y+d}', '#2A1A14', 4) for s in (-1, 1) for y, d in ((-10, -8), (6, 0), (20, 8))) + fil('M-8-32L-16-46M8-32L16-46', '#2A1A14', 3) + pose(rond(0, -24, 17, 13), '#2A1A14') + pose(rond(0, 6, 34, 33), '#D9283A') + fil('M0-26V38', '#2A1A14', 3) + ''.join(plat(rond(a, b, 5.4), '#2A1A14') for a, b in ((-16, -6), (16, -6), (-19, 14), (19, 14), (-9, 27), (9, 27)))
@objet
def herisson():
    p = [(-46 + 0, 30)] ; d = 'M-46 30'
    n = 13
    for i in range(n + 1):
        t = math.pi - i * math.pi / n * .86; x, y = -6 + 40 * math.cos(t), 26 + 50 * -math.sin(t) * .92; X, Y = -6 + 31 * math.cos(t - .1), 26 - 37 * math.sin(t - .1)
        d += f'L{x:.1f} {y:.1f}L{X:.1f} {Y:.1f}'
    return ''.join(pose(rond(a, 34, 6, 4), '#C79A6B') for a in (-26, -8, 14)) + pose('M4 34V-2Q26 0 34 14L48 23Q46 34 34 34Z', '#E3BE8C') + pose(rond(47, 23, 4), '#3A2214') + pose(d + 'L20 34H-40Z', '#7A4B2E') + ''.join(fil(f'M{a} {b}l-5-7', '#C79A6B', 2.4) for a, b in ((-30, 16), (-18, 2), (-4, -6), (-14, 20), (0, 10), (10, 0), (-4, 26), (12, 20)))
@objet
def grenouille(c='#5DA83F'): return pose('M-46 34Q-48 4-22 2Q-30 20-20 34ZM46 34Q48 4 22 2Q30 20 20 34Z', '#4A8A30') + pose('M-26 34Q-34-6-24-18Q-26-34-14-34Q-6-34-5-25H5Q6-34 14-34Q26-34 24-18Q34-6 26 34Z', c) + fil('M-16-12Q0 0 16-12', '#2A5A1E', 3) + plat('M-13 34Q-16 8 0 6Q16 8 13 34Z', '#CBE6A0')
@objet
def oiseau(c='#1F7FC4', k='#F2B632'): return pose('M-20 8L-48 20L-44 2L-22-4Z', c) + pose('M-26 6C-26-22-4-24 4-26C8-42 34-42 36-22C38 8 22 30-2 30C-18 30-26 20-26 6Z', c) + pose('M35-26L50-19L35-14Z', k) + pose('M-16 2Q6-10 14 6Q4 22-10 18Q-20 14-16 2Z', '#0E4C7A') + fil('M-2 30V44M8 28V42', k, 3)
@objet
def pelle(c='#C41627'): return pose('M-4-46H4V10H-4Z', '#A56B3C') + pose('M-15-49H15V-42H-15Z', '#7A4B2E') + pose('M-16 6H16V28Q12 44 0 50Q-12 44-16 28Z', c) + reflet('M-11 12h5v24q-5-4-5-10Z', .4)
@objet
def seau(c='#1F7FA6'): return fil('M-33-22Q0-62 33-22', '#6E7C86', 4) + pose('M-36-24H36L27 40Q0 48-27 40Z', c) + pose(rond(0, -24, 37, 7), '#0E4C66') + reflet('M-28-12h6l5 46q-6-1-6-4Z', .35)
@objet
def arrosoir(c='#2A9D8F', eau=False): return (''.join(fil(f'M{a} {b}l-3 9', '#5DB8E5', 3) for a, b in ((-47, 0), (-40, 8), (-50, 18), (-43, 26))) if eau else '') + fil('M18-20Q48-26 44 6Q42 22 28 24', c, 6) + fil('M-8-20Q6-46 22-20', c, 5) + pose('M-14 6L-38-22L-46-18L-16 26Z', c) + pose('M-52-14L-34-32L-31-24L-46-10Z', '#1F7A6F') + pose('M-16-20H28V34Q28 40 22 40H-10Q-16 40-16 34Z', c) + reflet('M-10-12h6v42h-6Z', .35)
@objet
def nid(): return ''.join(pose(rond(a, -2, 9, 12), '#CFE8EE') for a in (-15, 0, 15)) + pose('M-42 0Q-38 34 0 34T42 0Q20 10 0 10T-42 0Z', '#A56B3C') + ''.join(fil(d, '#6B4326', 2.4) for d in ('M-36 8Q0 26 38 6', 'M-30 18Q2 32 32 14', 'M-40 2L-50-4', 'M38 6L49 2'))
@objet
def botte(c='#F2B632'): return pose('M-22-46H8V8Q30 10 38 24V38H-22Z', c) + pose('M-24 34H40V44H-24Z', '#7A4B2E') + plat('M-22-46H8V-38H-22Z', '#fff', .45)
@objet
def graines(): return pose('M-30-46H30V46H-30Z', '#FFF3DC') + plat('M-30-46H30V-28H-30Z', VERT) + pose(rond(0, 6, 17), '#E23B2E') + fil('M0-10Q2-18 8-20', TIGE, 3) + ''.join(plat(rond(a, 35, 3, 2), '#7A4B2E') for a in (-15, -5, 5, 15))
@objet
def goutte(): return pose('M0-44C20-14 30 2 30 16A30 30 0 0 1-30 16C-30 2-20-14 0-44Z', '#5DB8E5') + reflet('M-20 14Q-20 32-4 36Q-14 28-14 12Z', .7)
@objet
def soleil_(c='#FFC72E'): return ''.join(f'<g transform="rotate({a})">' + pose('M-7-28L0-49L7-28Z', '#F29A1F', .1) + '</g>' for a in range(0, 360, 30)) + pose(rond(0, 0, 30), c)
@objet
def citrouille(): return pose('M-4-24Q-4-38 4-44L10-40Q4-34 4-24Z', TIGE) + pose(rond(-24, 8, 23, 30), '#E8811E') + pose(rond(24, 8, 23, 30), '#E8811E') + pose(rond(0, 8, 23, 33), '#F29A2E')
@objet
def pot(c='#C9682E'): return pose('M-30-10H30L22 44H-22Z', c) + pose('M-36-22H36V-8H-36Z', '#D97B3E')
@objet
def arbre_(c='#4F9A3C'): return pose('M-9 48V-4L-24-20L-18-24L-2-10V-26H4V-8L18-22L24-18L9 0V48Z', '#7A4B2E') + ''.join(pose(rond(a, b, r), k) for a, b, r, k in ((-26, -18, 18, '#3F8230'), (26, -18, 18, '#3F8230'), (0, -32, 21, c), (-13, -12, 13, c), (14, -11, 13, c)))
@objet
def lapin_(c='#B98B5E'): return pose('M-8-20Q-20-50-8-50Q2-48 0-20ZM6-20Q8-50 18-48Q26-44 14-18Z', c) + pose(rond(4, -10, 19, 17), c) + pose(rond(-8, 22, 30, 25), c) + pose(rond(-38, 28, 9), '#fff') + fil('M17-8L30-11M17-5L30-3', '#6B4326', 1.6) + pose(rond(22, -9, 3), '#6B3A2E')
@objet
def abeille_(): return ''.join(pose(f'M{a}-10C{a-22+b}-46 {a+20+b}-50 {a+8}-10Z', '#DDF0F8') for a, b in ((-8, -4), (6, 4))) + pose(rond(0, 8, 34, 22), '#FFC72E') + ''.join(plat(f'M{a}-13Q{a+7} 8 {a} 29H{a+9}Q{a+16} 8 {a+9}-13Z', '#3A2214') for a in (-19, 0)) + fil('M30-4Q36-18 44-20M26-8Q28-22 36-28', '#3A2214', 2.6) + pose('M-34 4L-46 8L-33 13Z', '#3A2214')
