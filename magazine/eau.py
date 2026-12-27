"""Le bord de l'eau et les vacances en papier découpé : pour les numéros de juin 2027. Mêmes appels que manger.py : nom(x, y, taille). Jamais d'yeux."""
from personnages import pose, plat, fil
from manger import objet
from fete import rond
import math
@objet
def poisson(c='#E8811E'): return pose('M24 0L48-20Q42 0 48 20Z', c) + pose('M-8-20Q6-38 20-26L16-12Z', c) + pose('M-46 2Q-22-28 12-20Q28-14 30 0Q28 14 12 20Q-22 28-46 2Z', c) + plat('M-46 2Q-34-14-20-19Q-12 0-20 20Q-34 14-46 2Z', '#FFFFFF', .28) + ''.join(fil(f'M{x}-10Q{x+7} 0 {x} 10', '#FFF3D6', 2.4) for x in (-4, 7, 18)) + pose('M-6 8Q2 20 12 15L6 6Z', c)
@objet
def canard(c='#8C6A46'): return pose('M-14-4Q-30 4-44-8Q-40 26-8 28Q30 28 36 6Q34-8 14-6Z', c) + pose('M10-2Q12-14 10-24Q8-44 26-44Q42-42 38-26Q34-14 34-2Z', '#2F7F4C') + pose('M9-6H35V0H9Z', '#fff') + pose('M36-36Q46-36 54-29Q46-25 36-27Z', '#F2A32E') + pose('M-24 4Q-6-8 16 4Q8 20-12 18Q-22 14-24 4Z', '#B58E66')
@objet
def nenuphar(c='#F2A0C0'): return pose('M-46 20Q-46 6-6 6L0 14L10 6Q46 8 46 20Q40 32 0 32T-46 20Z', '#4F9A3C') + ''.join(pose(f'M0 14Q{a-9} {b+8} {a} {b}Q{a+9} {b+8} 0 14Z', k) for a, b, k in ((-26, -8, c), (26, -8, c), (-14, -20, '#F8C4D8'), (14, -20, '#F8C4D8'), (0, -26, c))) + pose('M-7 8Q0-6 7 8Q0 15-7 8Z', '#F2B632')
@objet
def libellule(c='#1F7FA6'): return ''.join(pose(d, '#D5F0F7') for d in ('M0-14Q-30-40-48-28Q-46-12 0-10Z', 'M0-14Q30-40 48-28Q46-12 0-10Z', 'M0-6Q-34-8-44 6Q-34 14 0-2Z', 'M0-6Q34-8 44 6Q34 14 0-2Z')) + pose('M-3-14H3L2 46H-2Z', c) + pose(rond(0, -12, 6, 9), c) + pose(rond(0, -25, 7, 6), c) + ''.join(fil(f'M-3 {y}H3', '#0E4A63', 1.6) for y in (10, 20, 30))
@objet
def tortue(c='#6B8E3C'): return pose('M34 6Q50-4 54 6Q54 18 34 16Z', '#9DBB62') + pose('M-40 12L-54 18L-38 20Z', '#9DBB62') + ''.join(pose(d, '#9DBB62') for d in ('M-30 14H-14L-16 30H-28Z', 'M14 14H30L28 30H16Z')) + pose('M-42 16C-40-14-20-28 0-28S40-14 42 16Q0 24-42 16Z', c) + ''.join(plat(d, '#4F6E26') for d in ('M-10-20H10L16-4L8 10H-8L-16-4Z', 'M-32 8Q-30-6-20-14L-20 0L-14 13Z', 'M32 8Q30-6 20-14L20 0L14 13Z'))
@objet
def barque(c='#C41627'): return pose('M-3-46H3V6H-3Z', '#7A4B2E') + pose('M5-44Q36-24 34 0H5Z', '#FFF8EA') + pose('M-5-34Q-26-18-28 0H-5Z', '#F2B632') + pose('M-48 4H48Q42 28 26 30H-28Q-42 28-48 4Z', c) + plat('M-45 11H45L43 16H-43Z', '#FFF8EA')
@objet
def parasol(c='#C41627'): return pose('M-2.500-32H2.500V46H-2.500Z', '#A56B3C') + pose('M-48-6Q-44-44 0-46Q44-44 48-6Q36-12 24-6Q12-12 0-6Q-12-12-24-6Q-36-12-48-6Z', c) + plat('M-24-6Q-20-34 0-46Q20-34 24-6Q12-12 0-6Q-12-12-24-6Z', '#FFF8EA') + pose(rond(0, -47, 3.4), '#F2B632')
@objet
def parapluie(c='#1F5F8B'): return pose('M-46 0Q-42-42 0-44Q42-42 46 0Q34-8 23 0Q12-8 0 0Q-12-8-23 0Q-34-8-46 0Z', c) + fil('M-23 0Q-18-30 0-44Q18-30 23 0M0-44V0', '#143F5E', 1.6) + fil('M0-4V32Q0 42-8 42T-16 34', '#A56B3C', 5)
@objet
def lunettes_(c='#22304A'): return fil('M-10-4Q0-12 10-4M-40-8L-50-14M40-8L50-14', c, 5) + pose('M-44-12H-8Q-6 18-26 18T-44-12Z', c) + pose('M44-12H8Q6 18 26 18T44-12Z', c) + plat('M-36-7L-24-7L-32 8Z', '#fff', .35) + plat('M16-7L28-7L20 8Z', '#fff', .35)
@objet
def serviette(c='#F2B632'): return pose('M-46-12H30L46 14H-34Z', c) + ''.join(plat(f'M{x}-12H{x+8}L{x+23} 14H{x+14}Z', '#C41627') for x in (-36, -14, 8)) + fil('M-46-12L-34 14M30-12L46 14', '#FFF8EA', 3)
@objet
def coquillage(c='#F2A0A8'): return pose('M0 34L-10 28Q-44 8-40-12Q-36-34 0-36Q36-34 40-12Q44 8 10 28Z', c) + ''.join(fil(f'M0 28L{a} {b}', '#C9626E', 2.4) for a, b in ((-28, -14), (-15, -26), (0, -30), (15, -26), (28, -14))) + pose('M-12 26H12V36H-12Z', c)
@objet
def crabe(c='#D8452E'): return ''.join(fil(f'M{s*22} {y}L{s*40} {y+8}L{s*42} {y+18}', c, 4) for s in (-1, 1) for y in (4, 11, 18)) + ''.join(fil(f'M{s*24}-4Q{s*40}-10 {s*38}-20', c, 5) + pose(f'M{s*38}-18Q{s*20}-26 {s*30}-42L{s*37}-32L{s*46}-42Q{s*54}-24 {s*38}-18Z', c) for s in (-1, 1)) + pose('M-34 4Q-28-18 0-18T34 4Q28 26 0 26T-34 4Z', c) + fil('M-12 12Q0 20 12 12', '#8E2416', 2.4)
@objet
def flaque(c='#5FB7DB'): return pose('M-48 4Q-44-10-20-8Q-4-18 14-10Q42-14 48 2Q46 16 20 14Q4 22-14 15Q-44 18-48 4Z', c) + fil('M-26 0Q-14-6-2 0M8 6Q20 0 30 5', '#DDF3FB', 2.4)
@objet
def nuage_(c='#FFFFFF'): return pose('M-40 18Q-52 16-46 4Q-44-8-30-8Q-26-28-4-26Q16-28 20-12Q42-14 44 4Q46 18 32 18Z', c)
@objet
def pluie(c='#7FA3B8'): return nuage_(0, -10, 84, c=c) + ''.join(fil(f'M{x} {y}L{x-5} {y+14}', '#1F7FC4', 4) for x, y in ((-24, 14), (-6, 18), (12, 14), (28, 18)))
@objet
def bouchon(c='#D9A66B'): return pose('M-20-28H20L17 28H-17Z', c) + pose(rond(0, -28, 20, 6), '#EBC695') + ''.join(plat(rond(x, y, 2, 1.4), '#A97440') for x, y in ((-8, -8), (6, 2), (-4, 14), (10, -14), (9, 18)))
@objet
def paille(c='#C41627'): return '<g transform="rotate(28)">' + pose('M-4-44H4V44H-4Z', '#fff') + ''.join(plat(f'M-4 {y}L4 {y-6}V{y+1}L-4 {y+7}Z', c) for y in range(-34, 40, 15)) + '</g>'
@objet
def valise(c='#C41627'): return fil('M-12-30V-42H12V-30', '#4A5A66', 5) + pose('M-44-30H44V34H-44Z', c) + plat('M-30-30H-22V34H-30ZM22-30H30V34H22Z', '#8E1020') + pose(rond(0, 2, 11), '#F2B632') + pose('M-34 34H-24V41H-34ZM24 34H34V41H24Z', '#22304A')
@objet
def avion(c='#FFF8EA'): return pose('M-8-6L-30-36H-18L18-6Z', '#1F5F8B') + pose('M-46-26H-36L-24-6H-40Z', '#C41627') + pose('M-44-8H28Q48-6 48 2Q46 12 28 12H-20Q-42 10-44-8Z', c) + ''.join(plat(rond(x, -1, 3), '#5FB7DB') for x in (-20, -9, 2, 13)) + plat('M30-6Q42-4 44 1H30Z', '#5FB7DB') + pose('M-4 6L-28 36H-16L20 6Z', '#1F5F8B')
@objet
def caravane(c='#FFF8EA'): return pose('M-46 20Q-50-26-26-28H26Q46-26 44 20Z', c) + plat('M-47 4H45L44 12H-47Z', '#2F7F4C') + pose('M-32-18H-8V-2H-32Z', '#9BDCF5') + pose('M8-18H28V20H8Z', '#F2B632') + pose('M44 14H56V19H44Z', '#4A5A66') + pose(rond(-14, 22, 11), '#22304A') + plat(rond(-14, 22, 5), '#C8D2D8')
@objet
def creme(c='#F2B632'): return pose('M-20-16H20V40H-20Z', c) + pose('M-12-32H12V-16H-12Z', '#FFF8EA') + pose(rond(0, 12, 11), '#E8811E') + ''.join(fil(f'M{14*math.cos(a):.1f} {12+14*math.sin(a):.1f}L{17.5*math.cos(a):.1f} {12+17.5*math.sin(a):.1f}', '#E8811E', 2.4) for a in (k * math.pi / 4 for k in range(8)))
@objet
def carte_postale(): return pose('M-46-30H46V30H-46Z', '#FFF8EA') + plat('M-42-26H0V26H-42Z', '#9BDCF5') + plat('M-42 6Q-22-2 0 8V26H-42Z', '#F3D9A0') + plat(rond(-12, -14, 6), '#F2B632') + pose('M26-24H40V-8H26Z', '#C41627') + fil('M8 0H40M8 9H40M8 18H30', '#9A8660', 2)
@objet
def passeport(c='#8E1020'): return pose('M-30-42H30V42H-30Z', c) + fil(rond(0, -4, 15), '#F2B632', 2.4) + fil('M-15-4H15M0-19Q-10-4 0 11M0-19Q10-4 0 11', '#F2B632', 1.8) + fil('M-16 24H16M-10 31H10M-14-32H14', '#F2B632', 2.4)
@objet
def hotel_(c='#F2D7A8'): return pose('M-32-34H32V44H-32Z', c) + pose('M-37-40H37V-32H-37Z', '#C41627') + ''.join(pose(f'M{x} {y}H{x+11}V{y+13}H{x}Z', '#5FB7DB', .1) for x in (-25, -5.5, 14) for y in (-24, -4)) + pose('M-8 20H8V44H-8Z', '#7A4B2E') + pose('M-15 15H15V21H-15Z', '#1F5F8B')
@objet
def maillot_(c='#1F7FA6'): return pose('M-34-26H34L40 26H6L0 0L-6 26H-40Z', c) + plat('M-34-26H34L35-16H-35Z', '#F2B632') + ''.join(plat(rond(x, y, 3.4), '#FFF8EA') for x, y in ((-24, 2), (-14, 14), (20, -2), (26, 14), (-6, -8)))
@objet
def glace_(): return pose('M-19-4H19L0 46Z', '#D9A05B') + fil('M-13 8L8 26M-7 24L4 34M13 8L-8 26', '#A9713A', 1.8) + pose(rond(-11, -14, 14), '#F2A0C0') + pose(rond(12, -14, 14), '#FFF3C4') + pose(rond(0, -30, 14), '#8A5433')
@objet
def plage_(): return plat(rond(0, 0, 46, 40), '#9BDCF5') + plat('M-46 4Q-20-2 0 4T46 4Q44 22 36 26H-36Q-44 20-46 4Z', '#3F9DC9') + plat('M-40 20Q-10 8 42 16Q32 40 0 40Q-28 38-40 20Z', '#F3D9A0') + parasol(6, 4, 52) + crabe(-16, 27, 18)
