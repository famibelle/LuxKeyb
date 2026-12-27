"""Le sport en papier découpé : ballon, but, coupe, médaille… pour A2 n° 5 et les suivants. Mêmes appels que manger.py : nom(x, y, taille)."""
from personnages import pose, plat, fil
from manger import objet
from fete import rond
import math
@objet
def ballon(c='#FFF8EA'):
    o = pose(rond(0, 0, 34), c) + plat('M0-12L11-4L7 9H-7L-11-4Z', '#22304A')
    for i in range(5):
        a = math.radians(-90 + 72 * i); u, v = math.cos(a), math.sin(a)
        o += fil(f'M{12*u:.1f} {12*v:.1f}L{24*u:.1f} {24*v:.1f}', '#22304A', 2.4) + plat(f'M{24*u-8*v:.1f} {24*v+8*u:.1f}L{24*u+8*v:.1f} {24*v-8*u:.1f}L{33*u+7*v:.1f} {33*v-7*u:.1f}Q{36*u:.1f} {36*v:.1f} {33*u-7*v:.1f} {33*v+7*u:.1f}Z', '#22304A')
    return o
@objet
def but(): return ''.join(fil(f'M{x}-26L{x*.86:.0f} 28', '#9FB4BE', 1.2) for x in range(-40, 41, 10)) + ''.join(fil(f'M-42 {y}H42', '#9FB4BE', 1.2) for y in range(-18, 28, 9)) + fil('M-46 32V-28H46V32', '#FFFFFF', 6) + fil('M-49 32V-31H49V32', '#3A1A08', .8)
@objet
def coupe(c='#F2B632'): return fil('M-22-34Q-46-34-40-14Q-34 0-18 0M22-34Q46-34 40-14Q34 0 18 0', c, 7) + pose('M-26-42H26Q28 6 0 12Q-28 6-26-42Z', c) + plat('M-18-36H-10Q-10-4-4 4Q-18-4-18-36Z', '#FFE08A') + pose('M-5 10H5V28H-5Z', '#C98A1B') + pose('M-20 28H20V42H-20Z', '#8A5433')
@objet
def medaille(c='#F2B632'): return pose('M-24-46H-8L6-4H-8Z', '#C41627') + pose('M24-46H8L-6-4H8Z', '#1F5F8B') + pose(rond(0, 16, 26), c) + fil(rond(0, 16, 19), '#C98A1B', 2) + plat('M0 2L4 11L14 12L6 19L9 29L0 23L-9 29L-6 19L-14 12L-4 11Z', '#FFF3C4')
@objet
def casque(c='#C41627'): return pose('M-42 12Q-42-34 2-34Q44-34 44 12Z', c) + ''.join(plat(d, '#FFF8EA') for d in ('M-28 0Q-28-18-14-23L-10-20Q-20-14-20 0Z', 'M-6 0Q-6-20 0-26H6Q4-14 4 0Z', 'M16 0Q18-16 14-24L20-22Q30-14 28 0Z')) + pose('M-46 8H48V17H-46Z', '#22304A') + fil('M-20 18L0 40L22 18', '#22304A', 3.4)
@objet
def bonnet(c='#1F7FA6'): return pose('M-36 18Q-40-32 0-32Q40-32 36 18Q0 28-36 18Z', c) + plat('M-33 6Q0 16 33 6L34 14Q0 24-34 14Z', '#FFF8EA') + pose(rond(-15, 25, 13, 9), '#22304A') + pose(rond(15, 25, 13, 9), '#22304A') + plat(rond(-15, 25, 8, 5), '#9BDCF5') + plat(rond(15, 25, 8, 5), '#9BDCF5')
@objet
def raquette(c='#C41627'): return pose(rond(0, -14, 27, 30), c) + pose('M-6 12H6V44H-6Z', '#A56B3C') + pose(rond(34, 20, 7), '#fff')
@objet
def sifflet(c='#F2B632'): return fil('M-22-10Q-46-34-20-42Q10-46 30-30', '#C41627', 3) + pose('M-22-14H44V2H14A24 24 0 1 1-22-10Z', c) + pose('M4-14H16V-4H4Z', '#8A5433') + plat(rond(-6, 12, 8), '#C98A1B')
@objet
def chrono(c='#4A5A66'): return pose('M-6-42H6V-26H-6Z', c) + pose('M18-24L26-31L33-23L26-15Z', c) + pose(rond(0, 6, 34), c) + plat(rond(0, 6, 26), '#fff') + fil('M0 6V-12M0 6L12 12', '#C41627', 3.4) + ''.join(fil(f'M{22*math.cos(a):.1f} {6+22*math.sin(a):.1f}L{25*math.cos(a):.1f} {6+25*math.sin(a):.1f}', '#22304A', 2) for a in (k * math.pi / 4 for k in range(8)))
@objet
def drapeau_golf(c='#C41627'): return plat(rond(0, 36, 40, 9), '#4E9A3C') + plat(rond(4, 36, 8, 2.4), '#22304A') + pose('M2-44H6V36H2Z', '#FFF8EA') + pose('M6-44L36-32L6-20Z', c) + pose(rond(-20, 31, 6), '#fff')
@objet
def haltere(): return pose('M-30-4H30V4H-30Z', '#9FB4BE') + ''.join(pose(f'M{x}-{h}H{x+9}V{h}H{x}Z', '#22304A') for x, h in ((-32, 22), (-42, 15), (23, 22), (33, 15)))
@objet
def score(a=2, b=1): return pose('M-46-28H46V24H-46Z', '#22304A') + ''.join(pose(f'M{x}-20H{x+32}V16H{x}Z', '#FFF8EA') + f'<text x="{x+16}" y="10" text-anchor="middle" style="font:700 34px Lora;fill:#B31224">{n}</text>' for x, n in ((-38, a), (6, b))) + pose('M-34 24H-28V42H-34ZM28 24H34V42H28Z', '#7A4B2E')
def plan():
    """Le centre sportif vu de haut, 184 × 112 : six endroits à numéroter."""
    o = plat('M0 0H184V112H0Z', '#7DB45C') + plat('M0 60H184V68H0ZM88 0H96V112H88Z', '#EAD9B4')
    o += pose('M4 4H84V56H4Z', '#D9674A') + ''.join(fil(f'M{22+d} {8+d}H{66-d}Q{80-d} {8+d} {80-d} 30T{66-d} {52-d}H{22+d}Q{8+d} {52-d} {8+d} 30T{22+d} {8+d}Z', '#FFF8EA', .6) for d in (0, 3.4, 6.8)) + plat('M24 18H64V42H24Z', '#5C9A42')
    o += pose('M100 4H180V40H100Z', '#3F8A3A') + fil('M103 7H177V37H103ZM140 7V37M103 15H112V29H103M177 15H168V29H177', '#FFF8EA', .8) + fil(rond(140, 22, 7), '#FFF8EA', .8) + ballon(150, 25, 7)
    o += pose('M100 43H180V57H100Z', '#8A5433') + ''.join(plat(rond(105 + 5.4 * i, 47 + 6 * r, 1.900), ('#C41627', '#F2B632', '#1F5F8B', '#FFF8EA')[(i * 3 + r) % 4]) for i in range(14) for r in range(2))
    o += pose('M4 72H84V108H4Z', '#E3E7E2') + pose('M9 77H79V103H9Z', '#35A3C9') + ''.join(fil(f'M9 {y}H79', '#FFF8EA', .6) for y in (83.5, 90, 96.5)) + bonnet(30, 90, 9) + bonnet(58, 83, 9, '#C41627')
    o += pose('M100 72H142V108H100Z', '#F3E3C3') + fil('M105 102H137M108 102V82H128V102', '#7A4B2E', 1.6) + haltere(121, 94, 13) + pose('M106 100H132V104H106Z', '#1F5F8B')
    o += pose('M147 72H180V108H147Z', '#FFF8EA') + pose('M147 72H180V80H147Z', '#C41627') + ''.join(plat(f'M{x} 72H{x+4}V80H{x}Z', '#FFF8EA') for x in range(151, 180, 8)) + pose('M151 92H176V98H151Z', '#A56B3C') + ''.join(pose(f'M{x} 85H{x+4}V92H{x}Z', '#E8811E') for x in (155, 162, 169))
    return o
