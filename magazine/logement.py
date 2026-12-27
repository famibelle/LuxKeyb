"""Le déménagement en papier découpé : cartons, plante, lampe, chaise. f(x, y, taille), centrés. Et le plan d'un appartement."""
from manger import objet
from personnages import pose, plat, fil
from fete import rond
@objet
def carton(c='#C98B52', mot=''): return pose('M-46-20H46V44H-46Z', c) + plat('M-7-20H7V6H-7Z', '#E9C795') + plat('M-46-20H46V-14H-46Z', '#8A5A33', .45) + (f'<text y="30" text-anchor="middle" style="font:700 19px SS;fill:#33260F">{mot}</text>' if mot else fil('M20 32v-14m-6 6l6-6l6 6M34 32v-14m-6 6l6-6l6 6', '#7A4B2E', 2.4))
@objet
def carton_ouvert(c='#C98B52'): return pose('M-46-18L-62-34L-30-40L-14-22ZM46-18L62-34L30-40L14-22Z', '#E0AC72') + pose('M-46-20H46V44H-46Z', c) + plat('M-46-20H46V-12H-46Z', '#7A4B2E', .5) + plat('M-30 6H30V24H-30Z', '#FFF3DC') + fil('M-22 12H22M-22 18H8', '#8A5A33', 2.4)
@objet
def plante(): return ''.join(pose(d, c) for d, c in (('M0 12Q-46 4-42-34Q-8-28 0 12Z', '#3F8230'), ('M0 12Q46 4 42-34Q8-28 0 12Z', '#3F8230'), ('M0 12Q-24-16-6-50Q14-20 0 12Z', '#5DA83F'), ('M0 12Q-32 10-36-8Q-10-10 0 12Z', '#5DA83F'), ('M0 12Q32 10 36-8Q10-10 0 12Z', '#5DA83F'))) + pose('M-22 10H22L16 46H-16Z', '#1F7FA6') + pose('M-26 8H26V18H-26Z', '#17617F')
@objet
def lampadaire(): return fil('M0-20V42', '#33424C', 4) + pose('M-18 42H18V47H-18Z', '#33424C') + pose('M-14-48H14L28-14H-28Z', '#F2B632')
@objet
def chaise(c='#B31224'): return pose('M-24-48H-16V46H-24Z', '#7A4B2E') + pose('M18 4H26V46H18Z', '#7A4B2E') + pose('M-18-42H-8V-6H-18Z', c) + pose('M-26-4H30V8H-26Z', c)
def plan(w=170, h=104):
    """Six pièces numérotées, vues du dessus."""
    P = [(2, 2, 66, 52, '#F3E3C3'), (70, 2, 48, 52, '#DDEDF5'), (120, 2, 48, 52, '#CFE9E0'), (2, 56, 66, 46, '#E4DAF2'), (70, 56, 48, 46, '#D5D9DC'), (120, 56, 48, 46, '#CFE5A8')]
    o = pose(f'M-1-1H{w+1}V{h+1}H-1Z', '#4A4234') + ''.join(plat(f'M{x} {y}h{a}v{b}h{-a}Z', c) for x, y, a, b, c in P)
    o += pose('M14 34h34v13h-34Z', '#B31224') + pose('M14 42h34v5h-34Z', '#8E0E1C') + pose('M20 18h24v10h-24Z', '#A56B3C') + pose('M54 8h9v28h-9Z', '#7A4B2E')                          # séjour : canapé, table basse, armoire
    o += pose('M76 6h38v10h-38Z', '#fff') + ''.join(plat(rond(x, 11, 2.6), '#33424C') for x in (81, 88)) + pose('M98 7.500h12v7h-12Z', '#9FB6C2') + pose(rond(94, 36, 9), '#A56B3C') + ''.join(pose(rond(x, y, 3), '#B31224') for x, y in ((82, 36), (106, 36)))   # cuisine
    o += pose('M126 6h36q3 0 3 3v11q0 3-3 3h-36Z', '#fff') + plat('M129 9h30q3 0 3 3v5q0 3-3 3h-30Z', '#5DB8E5') + pose(rond(156, 42, 6, 5), '#fff') + pose('M126 36h11v11h-11Z', '#fff') + plat(rond(131.500, 41.500, 3), '#5DB8E5')              # salle de bain
    o += pose('M12 62h30v34h-30Z', '#fff') + pose('M12 74h30v22h-30Z', '#6B3F9A') + pose('M46 62h10v9h-10Z', '#A56B3C') + pose('M58 76h8v22h-8Z', '#7A4B2E')                                   # chambre
    o += ''.join(pose(f'M{x} {y}h10v10h-10Z', '#C98B52') + plat(f'M{x+4} {y}h2v10h-2Z', '#E9C795') for x, y in ((76, 84), (87, 86), (78, 73))) + ''.join(pose(rond(x, 62.500, 2.500), '#6B1230') for x in (98, 104, 110)) + pose('M95 66h20v2h-20Z', '#7A4B2E')   # cave
    o += pose(rond(144, 80, 9), '#fff') + ''.join(pose(rond(x, y, 3.600), '#2F7F4C') for x, y in ((131, 80), (157, 80))) + ''.join(pose(rond(x, y, 4.500), '#3F8230') + plat(rond(x, y, 2), '#E23B7E') for x, y in ((126, 63), (162, 63), (162, 97)))                              # terrasse
    for i, (x, y, a, b, _) in enumerate(P, 1): o += f'<circle cx="{x+6}" cy="{y+b-6}" r="4.600" fill="#B31224"/><text x="{x+6}" y="{y+b-3.900}" text-anchor="middle" style="font:700 6px Lora;fill:#fff">{i}</text>'
    return o
def mur(i):
    """Le fond d'une case : un mur nu, et une fenêtre sur la vallée. La fenêtre change de place d'une case à l'autre."""
    x = (36, 34, 36, 34, 36, 34)[i % 6]
    return plat('M-10-20H110V70H-10Z', '#F1DFC0') + plat('M-10 55H110V90H-10Z', '#B98352') + ''.join(plat(f'M-10 {y}H110V{y+.4}H-10Z', '#8A5A33') for y in (59, 64, 69)) + plat('M-10 53H110V55H-10Z', '#FFF8EA') + pose(f'M{x} 22H{x+20}V44H{x}Z', '#fff') + plat(f'M{x+1.5} 23.5H{x+18.5}V42.5H{x+1.5}Z', '#9BDCF5') + plat(f'M{x+1.500} 36Q{x+8} 31 {x+18.500} 35V42.500H{x+1.500}Z', '#5E9A3C') + plat(f'M{x+9.4} 23H{x+10.6}V43H{x+9.4}Z', '#fff')
@objet
def chat(c='#E0903A'): return fil('M20 36Q50 34 44 6Q42-6 34-2', c, 8) + pose('M-24 44C-28 6-14-8 0-8C16-8 30 8 26 44Z', c) + plat('M-10 44Q-14 14 0 10Q14 14 10 44Z', '#F8DDB0') + pose('M-24-46L-6-36H6L24-46L25-20Q20-4 0-4T-25-20Z', c) + pose('M-3-20H3L0-15Z', '#B31224') + ''.join(fil(d, '#7A4218', 1.6) for d in ('M-9-15L-26-19', 'M-9-12L-26-10', 'M9-15L26-19', 'M9-12L26-10', 'M-5-41V-33', 'M5-41V-33', 'M0-15V-11'))
@objet
def chien(c='#8A5A33'): return fil('M-42 12Q-52 2-46-8', c, 6) + pose('M-44 10Q-40-6-10-4Q22-6 26 8Q30 24 20 26H-36Q-46 26-44 10Z', c) + pose('M10 0Q12-16 28-16Q40-16 43-4L49 2Q50 12 38 14Q18 18 10 0Z', c) + pose('M14-12Q4-8 6 10Q14 14 20 4Z', '#5A3A1E') + plat(rond(48, 3, 3.2), '#2A1A14') + pose('M20 18H44V26H20Z', c)
@objet
def canape(c='#2F7F4C'): return pose('M-42-22Q-42-30-34-30H34Q42-30 42-22V6H-42Z', c) + fil('M0-28V4', '#1F5E36', 2) + pose('M-42 0H42V18H-42Z', '#3D9660') + pose('M-50-8Q-50-14-44-14T-37-8V22H-50ZM50-8Q50-14 44-14T37-8V22H50Z', c) + pose('M-46 22H-40V32H-46ZM40 22H46V32H40Z', '#7A4B2E')
@objet
def armoire_(c='#A56B3C'): return pose('M-32-50H32V44H-32Z', c) + ''.join(plat(d, '#8A5433') for d in ('M-28-44H-2V38H-28Z', 'M2-44H28V38H2Z')) + plat('M-5-6H-3V4H-5ZM3-6H5V4H3Z', '#F2B632') + pose('M-30 44H-22V50H-30ZM22 44H30V50H22Z', '#5A3A1E')
@objet
def lit_(c='#6B3F9A'): return pose('M-50-26H-44V34H-50Z', '#7A4B2E') + pose('M44-6H50V34H44Z', '#7A4B2E') + pose('M-44 10H44V26H-44Z', '#FFF8EA') + pose(rond(-30, 4, 13, 8), '#FFFFFF') + pose('M-18 0Q10-6 44 2V20H-18Z', c) + plat('M-18 0H-10V20H-18Z', '#F3DDF8')
@objet
def vase_(c='#1F7FA6'): return ''.join(fil(f'M0 0L{a} -24', '#3F8230', 2.4) + ''.join(pose(rond(a + dx, -28 + dy, 6), k) for dx, dy, k in ((-4, 0, '#B07CD0'), (4, -2, '#C79AE0'), (0, -8, '#9A62C0'), (0, 3, '#B07CD0'))) for a in (-15, 0, 15)) + pose('M-10-2H10Q18 14 14 40H-14Q-18 14-10-2Z', c)
@objet
def fenetre_(): return pose('M-32-44H32V40H-32Z', '#fff') + plat('M-26-38H26V34H-26Z', '#9BDCF5') + plat('M-26 14Q-8 2 26 12V34H-26Z', '#6CA64F') + plat('M-2-40H2V36H-2ZM-28-4H28V0H-28Z', '#fff') + pose('M-38 38H38V44H-38Z', '#E3C48C')
@objet
def pouf(c='#E8811E'): return pose('M-34-12Q-34-22 0-22T34-12L30 24Q0 32-30 24Z', c) + plat(rond(0, -13, 32, 8), '#F2A052') + fil('M-32 6Q0 14 32 6', '#A8541A', 2)
@objet
def chaussures(c='#B31224'): return ''.join(f'<g transform="translate({x} {y})">' + pose('M-16-16H-2Q0-4 16-2Q22 0 22 10H-18Z', c) + pose('M-18 10H22V14H-18Z', '#fff') + fil('M-2-8L4-10M2-4L8-7', '#fff', 2) + '</g>' for x, y in ((-20, -4), (14, 8)))
@objet
def tapis(c='#C41627'): return pose('M-40-10H40L50 12H-50Z', c) + plat('M-33-6H33L40 8H-40Z', '#F2B632') + plat('M-27-3H27L32 5H-32Z', c)
@objet
def tableau_(c='#8A5433'): return pose('M-30-38H30V38H-30Z', c) + plat('M-25-33H25V33H-25Z', '#F3E3C3') + plat('M-25 12Q-6-6 8 8T25 6V33H-25Z', '#2F7F4C') + plat(rond(10, -14, 8), '#E8811E')
@objet
def cle_(c='#E8A02E'): return pose(rond(-24, 0, 20), c) + plat(rond(-24, 0, 10), '#FFF8EA') + pose('M-6-5H46V5H-6ZM26 5H33V18H26ZM38 5H45V15H38Z', c)
@objet
def table_(c='#A56B3C'): return pose('M-46-16H46V-6H-46Z', c) + pose('M-40-6H-33V36H-40ZM33-6H40V36H33Z', '#7A4B2E')
