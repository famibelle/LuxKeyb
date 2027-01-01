"""La forêt en papier découpé : f(x, y, taille), centrés. Même dessin que jardin.py et ferme.py. Jamais d'yeux sur les animaux."""
from manger import objet, reflet
from personnages import pose, plat, fil
from fete import rond
from ferme import patte
@objet
def ecureuil(c='#C8622A'): return (pose('M-10 40Q-46 40-46 6Q-46-34-20-38Q2-40 0-20Q-2-8-14-8Q-24-4-16 12Q-8 26-10 40Z', c) + fil('M-34 20Q-38-20-18-28', '#F0A875', 5) + pose('M-12 44C-20 14-2-4 14-4C30 0 30 30 22 44Z', c) + pose('M4 40Q4 14 18 12Q26 26 20 40Z', '#FBE3C4')
    + pose('M6-34L8-48L16-38ZM22-36L28-48L30-34Z', c) + pose('M0-20Q2-38 20-38Q36-36 42-20Q36-8 20-8Q2-8 0-20Z', c) + plat(rond(41, -20, 3), '#5A2A14') + pose('M-14 38H24Q30 40 28 46H-14Z', '#9A461C') + fil('M12 8Q26 6 32 2', '#9A461C', 6))
@objet
def renard(c='#E07A2A'): return (pose('M-24 6Q-52 2-50 26Q-48 42-28 40Q-36 28-18 18Z', c) + pose('M-50 24Q-50 42-28 40Q-38 34-40 26Z', '#FFF3DC') + patte((-22, 10), 12, 44, '#A8541A', 8, '#3A2214') + patte((-12, 20), 12, 44, c, 8, '#3A2214') + pose('M-28 2Q-26-8-10-8H16Q30-4 30 10Q28 22 12 22H-14Q-30 20-28 2Z', c)
    + pose('M14-26L14-46L26-34ZM32-34L42-46L42-26Z', c) + pose('M10-30Q28-40 46-30Q48-16 34-4Q28 0 22-4Q8-16 10-30Z', c) + pose('M10-24Q20-22 28-6Q36-22 46-24Q46-14 34-4Q28 0 22-4Q10-14 10-24Z', '#FFF3DC') + plat(rond(28, -3, 4, 3), '#3A2214'))
@objet
def hibou(c='#8A6238'): return (pose('M-26-28L-24-48L-8-36H8L24-48L26-28Q38 0 26 28Q12 42 0 42Q-12 42-26 28Q-38 0-26-28Z', c) + pose('M0-14Q-8-32-20-26Q-26-12-12-4Q-4-2 0 0Q4-2 12-4Q26-12 20-26Q8-32 0-14Z', '#F3DDB4') + pose('M-5-12H5L0 0Z', '#E8A02E') + pose('M-16 6Q0 2 16 6Q18 26 0 34Q-18 26-16 6Z', '#D9B98A')
    + ''.join(fil(f'M{x} {y}l3 3l3-3', '#8A6238', 2) for x, y in ((-10, 12), (0, 12), (-6, 19), (3, 19), (-2, 26))) + pose('M-27-12Q-40 8-28 28Q-18 10-22-8ZM27-12Q40 8 28 28Q18 10 22-8Z', '#6B4726') + ''.join(fil(f'M{x} 40v7m-4-2v3m8-3v3', '#E8A02E', 2.6) for x in (-9, 9)))
@objet
def chevreuil(c='#B9783F'): return (patte((-28, 8), 8, 47, '#8E5829', 5, '#3A2214') + patte((-18, 16), 8, 47, c, 5, '#3A2214') + pose('M-36-2Q-34-14-18-14H4Q14-16 18-30L32-28Q30-8 24 6Q18 18 2 18H-22Q-38 16-36-2Z', c) + plat(rond(-34, 0, 5, 8), '#FFF3DC') + ''.join(plat(rond(a, b, 2), '#F0D3A8') for a, b in ((-22, -6), (-12, -8), (-2, -6), (-16, 1), (-6, 2)))
    + pose('M16-36L4-44Q6-32 16-30Z', c) + pose('M14-36Q18-44 30-42L44-32Q46-26 38-25L24-26Q14-28 14-36Z', c) + plat(rond(43, -30, 3), '#3A2214') + fil('M20-42L18-50M27-42L29-50', '#7A5A34', 3))
@objet
def champignon(c='#C41627', p=True): return pose('M-12-4H12Q10 20 18 42H-18Q-10 20-12-4Z', '#FFF3DC') + pose('M-46 2Q-44-40 0-42T46 2Q24 10 0 9T-46 2Z', c) + (''.join(plat(rond(a, b, r, r*.8), '#fff') for a, b, r in ((-24, -14, 6), (0, -28, 7), (22, -12, 6.5), (-4, -6, 4.5))) if p else '')
@objet
def sapin(c='#2F6E44'): return pose('M-6 30H6V48H-6Z', '#7A4B2E') + pose('M0-2L36 34H-36Z', c) + pose('M0-26L28 12H-28Z', '#3B8152') + pose('M0-49L20-12H-20Z', '#4C9A64')
@objet
def gland(): return pose('M-20-8H20Q22 24 0 44Q-22 24-20-8Z', '#D9A050') + reflet('M-12 0h6q0 20 6 30q-12-12-12-30Z', .4) + pose('M-26-8Q-24-32 0-32T26-8Q0 0-26-8Z', '#7A5228') + fil('M0-32Q0-42 8-46', '#7A5228', 4) + fil('M-18-14Q0-8 18-14M-14-22Q0-16 14-22', '#5A3A18', 1.6)
@objet
def noisette(): return pose('M0-22Q28-18 28 8Q24 38 0 42Q-24 38-28 8Q-28-18 0-22Z', '#B9743A') + reflet('M-18 0Q-16 22-6 32Q-24 22-18 0Z', .35) + pose('M-32-6Q-34-30-16-38L-8-28L0-42L8-28L16-38Q34-30 32-6L20-14L10-4L0-14L-10-4L-20-14Z', '#8FBF5A')
@objet
def feuille_(c='#5DA83F'): return pose('M0 34Q-10 36-14 28Q-30 30-26 14Q-42 8-30-6Q-36-24-18-24Q-14-42 0-46Q14-42 18-24Q36-24 30-6Q42 8 26 14Q30 30 14 28Q10 36 0 34Z', c) + fil('M0-34V48M0 20L-18 8M0 20L18 8M0 0L-18-12M0 0L18-12', '#2F6E2A', 2.4)
@objet
def araignee(): return ''.join(fil(f'M{s*10} {y}Q{s*30} {y-16+d} {s*40} {y+d}', '#33261C', 3) for s in (-1, 1) for y, d in ((-8, -14), (0, 0), (6, 14), (12, 28))) + pose(rond(0, 12, 18, 20), '#5A4030') + pose(rond(0, -12, 12, 11), '#4A3426') + plat('M-3 2H3V22H-3ZM-9 9H9V15H-9Z', '#E9C795')
@objet
def fougere(c='#3F8A4A'): return ''.join(f'<g transform="translate(0 44) rotate({a})">' + fil('M0 0Q3-40 0-78', '#2F6E3A', 3) + ''.join(pose(f'M0 {-y}Q{s*(26-y*.28):.1f} {-y-10} {s*(24-y*.26):.1f} {-y-14}Q{s*8} {-y-14} 0 {-y-7}Z', c, .1) for y in range(10, 74, 10) for s in (-1, 1)) + '</g>' for a in (-34, 34, 0))
@objet
def tente(c='#F2A32E'): return pose('M0-36L50 36H-50Z', c) + pose('M0-36L18 36H-18Z', '#7A3E10') + pose('M0-36L-4 36H-30Z', '#FFC766') + fil('M0-36V-44', '#7A4B2E', 4)
@objet
def pic(c='#4E8F3A'): return pose('M34-50H44V50H34Z', '#7A4B2E') + pose('M4 26L-10 48L14 34Z', '#2E5E22') + pose('M8-26C-14-18-16 20 6 36C22 30 30 4 24-18Z', c) + pose('M-2-8Q-14 12 4 28Q14 10 8-6Z', '#2E5E22') + pose('M4-24Q2-42 18-42Q32-40 32-28L46-24L30-20Q20-10 6-18Z', '#5DA83F') + pose('M4-32Q6-46 20-45Q30-44 31-36Q16-38 4-32Z', '#C41627') + fil('M20 14L34 12M20 22L34 24', '#4A3426', 3)
@objet
def loupe_(): return pose('M12 14L20 8L46 38Q48 46 40 48Z', '#7A4B2E') + pose(rond(-8, -10, 30), '#33424C') + pose(rond(-8, -10, 23), '#CFE9F5') + plat('M-22-16Q-18-28-6-28Q-16-22-18-12Z', '#fff', .9)
@objet
def ruban(): return pose(rond(0, 0, 34), '#F2B632') + pose(rond(0, 0, 18), '#fff') + plat(rond(0, 0, 11), '#C98B52') + pose('M20 26L48 36L44 48L10 34Z', '#F9DC8A')
@objet
def ciseaux_(): return fil('M-18 24L26-42M18 24L-26-42', '#8A979E', 8) + fil('M-18 24L26-42M18 24L-26-42', '#D5DDE1', 3) + ''.join(fil(rond(a, 33, 11), '#C41627', 7) for a in (-21, 21)) + plat(rond(0, -2, 3.4), '#33424C')
@objet
def papier(): return pose('M-32-42H32V42H-32Z', '#FFFFFF') + pose('M-26-46H38V38H-26Z', '#FFF8E8')
