"""Les fêtes en papier découpé : pour le numéro A2 de juin 2027. Mêmes appels que manger.py : nom(x, y, taille)."""
from personnages import pose, plat, fil
from manger import objet
from fete import rond, gerbe
import jardin as J
@objet
def gateau_(): return pose('M-46 38H46V44H-46Z', '#C8D2D8') + pose('M-40 6H40V38H-40Z', '#F3D9A8') + pose('M-40 6H40V16Q32 26 24 16Q16 26 8 16Q0 26-8 16Q-16 26-24 16Q-32 26-40 16Z', '#F2A0B4') + pose('M-26-16H26V6H-26Z', '#FFF3DC') + plat('M-26-16H26V-8H-26Z', '#F2A0B4') + ''.join(pose(f'M{x-2.4}-34H{x+2.4}V-16H{x-2.4}Z', c, .1) + pose(f'M{x}-46Q{x+5}-39 {x}-35Q{x-5}-39 {x}-46Z', '#F2A32E', .1) for x, c in ((-16, '#1F7FA6'), (0, '#C41627'), (16, '#2F7F4C')))
@objet
def cadeau_(c='#C41627', r='#F2B632'): return pose('M-36-8H36V42H-36Z', c) + pose('M-41-22H41V-8H-41Z', c) + plat('M-7-22H7V42H-7Z', r) + pose('M0-22Q-34-46-28-26Q-22-18 0-22Q34-46 28-26Q22-18 0-22Z', r)
@objet
def invitation(): return pose('M-46-28H46V34H-46Z', '#5E9CC0') + pose('M-34-42H34V6L0 18L-34 6Z', '#FFFFFF') + fil('M-22-30H22M-22-20H22M-22-10H6', '#C41627', 2.6) + pose('M-46-28L0 14L46-28V34H-46Z', '#7FB8D6') + pose(rond(0, 16, 7), '#C41627')
@objet
def drapeau_lu(): return pose('M-38-46H-33V48H-38Z', '#7A4B2E') + pose('M-33-42Q-10-50 10-42T44-42V-24Q24-16 4-24T-33-24Z', '#C41627') + pose('M-33-24Q-10-32 10-24T44-24V-6Q24 2 4-6T-33-6Z', '#FFFFFF') + pose('M-33-6Q-10-14 10-6T44-6V12Q24 20 4 12T-33 12Z', '#4FB3E8') + pose(rond(-35.5, -48, 4), '#F2B632')
@objet
def feu(): return plat('M-46-46H46V46H-46Z', '#1B2A4E') + gerbe(-14, -14, 24, '#F2B632') + gerbe(20, 6, 18, '#E8584A') + gerbe(-18, 26, 12, '#7FD0E8') + gerbe(24, -28, 11, '#FFFFFF')
@objet
def bouquet_(): return ''.join(fil(f'M0 30L{x} {y}', '#3F8230', 3) for x, y in ((-20, -20), (0, -28), (20, -20), (-10, -6), (10, -6))) + ''.join(pose(rond(x, y, 11), c) + plat(rond(x, y, 4), k) for x, y, c, k in ((-22, -22, '#C41627', '#8E1020'), (0, -32, '#F2A0B4', '#C9626E'), (22, -22, '#C41627', '#8E1020'), (-11, -8, '#F2B632', '#C98B22'), (11, -8, '#F2A0B4', '#C9626E'))) + pose('M-26 2L26 2L8 46H-8Z', '#9BDCF5') + pose('M-13 20H13L11 28H-11Z', '#C41627')
@objet
def trompette(): return pose('M20-20Q34-26 46-36V14Q34 4 20-2Z', '#F2B632') + pose('M-46-14H22V-6H-46Z', '#E0A020') + pose('M-50-18H-44V-2H-50Z', '#C98B22') + fil('M-22-10V8Q-22 18-12 18H12Q22 18 22 8V-10', '#E0A020', 7) + ''.join(pose(f'M{x}-28H{x+7}V14H{x}Z', '#C98B22') for x in (-14, -2, 10))
@objet
def tambour(): return fil('M-34-34L6-8M34-34L-4-8', '#A56B3C', 4) + pose('M-36-6V28Q0 44 36 28V-6Z', '#C41627') + pose(rond(0, -6, 36, 11), '#FFF3DC') + fil('M-36 2L-18 34L0 6L18 34L36 2', '#F2B632', 2.6)
@objet
def ballon_(c='#C41627'): return fil('M0 16Q8 28-2 36T2 48', '#4A5A66', 1.8) + pose('M-4 18L0 10L4 18Z', c) + pose('M0 14Q-28-6-26-24Q-22-48 0-48T26-24Q28-6 0 14Z', c) + plat('M-14-30Q-14-40-4-42Q-10-34-10-24Z', '#fff', .45)
@objet
def barbecue(): return fil('M-18 12L-30 46M18 12L30 46M0 14V46', '#4A5A66', 4) + pose('M-38-6H38Q32 20 0 20T-38-6Z', '#22304A') + pose('M-42-11H42V-5H-42Z', '#9AA7AE') + ''.join(pose(f'M{x}-20H{x+16}Q{x+20}-15 {x+16}-11H{x}Q{x-4}-15 {x}-20Z', '#A5492B') for x in (-30, -8, 14)) + ''.join(fil(f'M{x}-26q-5-7 0-12t0-9', '#C8D2D8', 2.6) for x in (-20, 2, 24))
@objet
def cravate(c='#1F5F8B'): return pose('M-9-46H9L6-32H-6Z', c) + pose('M-6-32H6L15 30L0 47L-15 30Z', c) + ''.join(plat(d, '#F2B632') for d in ('M-9-10L8-18L9-12L-10-3Z', 'M-12 10L11-1L12 5L-13 17Z', 'M-14 29L14 15L14.700 21L-9 36Z'))
@objet
def robe_(c='#2A9D9D'): return pose('M-16-44L-8-46Q0-36 8-46L16-44L13-10L36 42Q0 52-36 42L-13-10Z', c) + plat('M-13-13H13V-6H-13Z', '#F2B632')
@objet
def bretelles(): return fil('M-16-44Q-16-10 0 4T16 44M16-44Q16-10 0 4T-16 44', '#C41627', 7) + pose('M-7-2H7V10H-7Z', '#7A4B2E') + ''.join(pose(f'M{x-6} {y}H{x+6}V{y+8}H{x-6}Z', '#C8D2D8') for x in (-16, 16) for y in (-48, 40))
@objet
def serviettes(): return ''.join(pose(f'M-40 {y}H36Q42 {y} 42 {y+8}T36 {y+16}H-40Z', c) + plat(f'M-40 {y+6}H40V{y+9}H-40Z', '#fff', .6) for y, c in ((14, '#1F7FA6'), (-3, '#F2B632'), (-20, '#C41627')))
@objet
def velo_bleu(): return ''.join(fil(rond(x, 18, 20), '#22304A', 4) + ''.join(fil(f'M{x} 18l{a} {b}', '#9AA7AE', 1) for a, b in ((18, 0), (-18, 0), (0, 18), (0, -18), (13, 13), (-13, -13), (13, -13), (-13, 13))) for x in (-28, 28)) + fil('M-28 18L-12-14H18L0 18H-28M-12-14L0 18M18-14L28 18M14-28L18-14M14-28H24', '#1F7FC4', 5) + pose('M-22-22H-4L-8-17H-20Z', '#7A4B2E')
def guirlande(x0, x1, y, creux=12, n=9):
    """Des fanions en ligne, d'un bord à l'autre."""
    P = [(x0 + (x1 - x0) * i / n, y + creux * (1 - (2 * i / n - 1) ** 2)) for i in range(n + 1)]
    return fil('M' + 'L'.join(f'{a:.1f} {b:.1f}' for a, b in P), '#7A4B2E', .8) + ''.join(pose(f'M{a+.6:.1f} {b:.1f}L{c-.6:.1f} {d:.1f}L{(a+c)/2:.1f} {(b+d)/2+(x1-x0)/n*.95:.1f}Z', k, .15) for i, ((a, b), (c, d)) in enumerate(zip(P, P[1:])) for k in (('#C41627', '#FFFFFF', '#4FB3E8')[i % 3],))
