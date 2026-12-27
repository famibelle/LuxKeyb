"""La ferme en papier découpé : f(x, y, taille), centrés, sauf la grange. Même dessin que jardin.py. Jamais d'yeux sur les bêtes."""
from manger import objet, reflet
from personnages import pose, plat, fil
from fete import rond
patte = lambda xs, y0, y1, c, l=7, s=None: ''.join(pose(f'M{x} {y0}H{x+l}V{y1}H{x}Z', c) + (plat(f'M{x} {y1-5}H{x+l}V{y1}H{x}Z', s) if s else '') for x in xs)
@objet
def cochon(c='#F2A0A8', k='#DB7C88', boue=False):
    return (fil('M-41-4Q-50-6-47-13Q-42-17-43-9', k, 3) + patte((-31, 13), 18, 43, k, 9, '#8A4A55') + patte((-20, 23), 18, 43, c, 9, '#8A4A55') + pose('M-42 4C-42-22-14-26 6-24C14-24 20-22 26-20Q44-20 45-4Q45 12 30 14C24 26 12 28-8 28C-30 28-42 22-42 4Z', c)
            + pose(rond(46, 1, 6, 9), k) + ''.join(plat(rond(46, y, 1.500, 1.9), '#8A4A55') for y in (-2.4, 4)) + pose('M16-21L20-38L32-23Z', k) + fil('M36 11Q32 14 27 12', '#8A4A55', 1.8) + (''.join(pose(rond(a, b, r, r*.7), '#7A4B2E') for a, b, r in ((-24, 6, 8), (-6, 18, 10), (4, -8, 6), (-30, 20, 5))) if boue else ''))
@objet
def vache(c='#FFFFFF', t='#4A3426'):
    return (fil('M-42-16Q-52 4-46 22', c, 3.4) + pose('M-49 20L-43 20L-44 31L-49 31Z', t) + patte((-34, 10), 14, 46, '#E3DCD2', 8, t) + patte((-24, 19), 14, 46, c, 8, t) + pose('M-12 20Q-2 34 6 20Z', '#F2A0A8')
            + pose('M-44-14Q-42-24-30-24H20Q32-24 32-10V8Q30 22 16 22H-32Q-44 20-44 4Z', c) + ''.join(plat(d, t) for d in ('M-36-24Q-20-26-16-16Q-18-2-32-4Q-42-10-36-24Z', 'M0 22Q-6 6 6 2Q20 4 16 20Z', 'M8-24Q20-26 22-18Q18-10 10-14Z'))
            + pose('M24-28Q26-40 38-38Q52-36 51-24L48-8Q42-2 34-6Q24-14 24-28Z', c) + pose('M36-8Q36-17 46-18Q54-18 52-9Q50-1 42-2Q36-3 36-8Z', '#F2A0A8') + ''.join(plat(rond(a, -10, 1.7, 1.3), '#8A4A55') for a in (42, 48)) + pose('M25-32L10-38Q14-26 24-25Z', t) + fil('M30-38Q26-46 30-50M44-38Q50-44 47-50', '#CDB58A', 3.6))
@objet
def mouton(c='#F6F0E4', t='#3E3430'):
    return patte((-24, 8), 18, 43, '#2A2320', 7) + patte((-15, 17), 18, 43, t, 7) + pose('M-38 12Q-48 4-39-4Q-42-16-29-17Q-24-28-12-22Q-2-31 8-22Q20-28 25-16Q37-14 33-2Q40 8 30 14Q28 25 16 22Q8 30-2 24Q-12 31-20 23Q-34 26-38 12Z', c) + fil('M-20-4Q-14-10-8-4M4 6Q10 0 16 6M-14 12Q-8 6-2 12', '#D9CDB4', 2.2) + pose('M22-20Q24-32 36-30Q48-26 47-10Q44 4 36 2Q26-2 22-20Z', t) + pose('M25-26L12-22Q16-13 26-17Z', '#2A2320') + pose('M22-24Q22-36 34-35Q42-34 40-26Q32-20 22-24Z', c)
@objet
def poule(c='#C9682E', k='#E8A95C'):
    return fil('M-4 26V42M8 26V42M-9 44L-4 40L2 44M3 44L8 40L14 44', '#F2B632', 3) + pose('M-26-2Q-50-14-46-36Q-34-34-30-26Q-32-36-24-40Q-16-26-10-14Z', '#8A4A22') + pose('M-32-10C-10-14 4-14 12-28C14-42 34-42 34-26C36 8 24 30-2 30C-24 30-36 14-32-10Z', c) + pose('M-18 2Q4-8 12 4Q4 22-10 18Q-20 14-18 2Z', k) + pose('M14-36Q12-46 19-45Q22-51 26-45Q33-47 32-36Q24-40 14-36Z', '#D3182F') + pose('M33-29L46-23L33-19Z', '#F2B632') + pose('M30-18Q38-14 33-6Q26-8 28-17Z', '#D3182F')
@objet
def poussin(): return fil('M-4 26V38M6 26V38', '#E58A2E', 3) + pose('M-30 6C-32-12-14-16 0-14C-2-32 26-36 28-16C32 14 20 28 0 28C-18 28-28 20-30 6Z', '#FFD23C') + pose('M27-20L40-14L27-10Z', '#E58A2E') + pose('M-18 6Q0-2 8 8Q0 20-10 16Q-18 14-18 6Z', '#F2B632')
@objet
def cheval(c='#9A5B32', k='#4A2A18'):
    return (pose('M-40-10Q-54 0-48 30Q-40 22-36 2Z', k) + patte((-34, 14), 8, 46, '#7E4826', 7, k) + patte((-25, 22), 8, 46, c, 7, k) + pose('M-42-4Q-40-16-26-16H6Q14-20 18-34Q24-46 32-46L44-30Q50-24 46-18Q40-14 34-20Q30-22 30-10Q32 6 26 12Q6 20-28 14Q-42 12-42-4Z', c)
            + pose('M27-46L30-56L35-46Z', c) + pose('M28-47Q12-46 10-28Q6-18 0-15Q16-12 20-28Q22-40 30-45Z', k) + plat(rond(44, -22, 1.6), k))
@objet
def canard(c='#FFFFFF', k='#F29A1F'): return fil('M-6 28V42M8 28V42', k, 3.4) + pose('M-12 44L-6 39L2 44ZM2 44L8 39L16 44Z', k) + pose('M-46-6Q-30-2-20-4Q-4-10 8-12C6-20 6-40 22-40C38-40 38-22 32-14C42 8 28 30 0 30C-26 30-42 18-46-6Z', c) + pose('M-26 4Q-2-8 10 4Q4 22-10 20Q-24 18-26 4Z', '#DDE6EA') + pose('M35-32Q50-30 52-24Q44-20 35-22Z', k)
@objet
def chevre(c='#E8DCC8', k='#8A6A48'): return patte((-28, 10), 14, 45, '#CDBB9E', 6, k) + patte((-19, 18), 14, 45, c, 6, k) + pose('M-38-8L-46-20L-34-16H10Q18-20 22-32Q26-42 36-38L48-24Q48-16 40-16Q32-16 30-10Q32 8 22 16Q-6 24-30 16Q-38 12-38-8Z', c) + fil('M27-36Q16-44 8-40M31-39Q24-52 14-52', k, 4) + pose('M38-16Q38-4 42 0Q46-8 44-17Z', '#FFF8EA') + pose('M25-34L10-30Q14-24 25-27Z', k) + plat(rond(45, -21, 1.4), k)
@objet
def tracteur(c='#C41627'): return pose('M-34-40H4V-36H-34Z', c) + fil('M-30-38V-8M0-38V-8', '#33424C', 4) + pose('M-36-10H8L12-18H42Q46-18 46-12V16H-36Z', c) + pose('M30-34H35V-18H30Z', '#33424C') + plat('M18-10H40V-6H18ZM18-2H40V2H18Z', '#fff', .5) + pose(rond(-20, 20, 25), '#2A2F36') + pose(rond(-20, 20, 12), '#FFC72E') + pose(rond(32, 30, 15), '#2A2F36') + pose(rond(32, 30, 7), '#FFC72E')
@objet
def foin(): return pose(rond(0, 0, 40), '#E2B34A') + ''.join(fil(d, '#B98A2A', 2.6) for d in ('M0-4Q6-10 10 0Q8 14-6 12Q-20 6-14-10Q-4-24 14-16Q30-2 20 18Q0 34-22 22Q-38 2-24-20',)) + fil('M34 26L46 34M-30 30L-40 40M10 38L14 48', '#E2B34A', 3)
@objet
def niche(): return pose('M-34-4H34V44H-34Z', '#C9682E') + pose('M-44 0L0-40L44 0L36 6L0-26L-36 6Z', '#7E1A10') + plat('M-14 44V20Q-14 6 0 6T14 20V44Z', '#3A2214')
def grange(x, y, k=1, c='#B5352A'):
    """[y] : le sol."""
    p = lambda d, q: pose(d, q)
    o = p('M-46 0V-46L-30-68L0-80L30-68L46-46V0Z', c) + p('M-51-43L-32-71L0-84L32-71L51-43L46-40L29-66L0-77L-29-66L-46-40Z', '#F7F2E6') + ''.join(plat(f'M{i}-42V0H{i+.9}V-42Z', '#7E1A10', .5) for i in range(-38, 46, 8)) + p('M-20 0V-36H20V0Z', '#7E1A10') + fil('M-18-34L18-2M18-34L-18-2M-19-35H19V-1H-19Z', '#F7F2E6', 2.6) + p('M-9-48H9V-62H-9Z', '#3A2214') + plat('M-8-48Q0-56 8-48Z', '#E2B34A')
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'
