"""L'école en papier découpé : tableau noir, livres, cahier, crayon… pour B1 n° 5. Mêmes appels que manger.py : nom(x, y, taille)."""
from personnages import pose, plat, fil
from manger import objet
from fete import rond
@objet
def tableau(): return pose('M-50-34H50V30H-50Z', '#A56B3C') + plat('M-46-30H46V26H-46Z', '#23493A') + pose('M-50 30H50V35H-50Z', '#7A4B2E') + pose('M12 26H24V30H12Z', '#fff') + ''.join(f'<text x="{x}" y="{y}" text-anchor="middle" style="font:700 {t}px Lora;fill:{c}">{m}</text>' for x, y, t, c, m in ((-24, -8, 15, '#FFF8EA', 'ob?'), (20, -10, 13, '#FFE08A', 'wéi?'), (-22, 16, 12, '#FFE08A', 'wat?'), (17, 15, 11, '#FFF8EA', 'firwat?')))
@objet
def livres(): return ''.join(pose(f'M{x} {y}H{x+w}V{y+13}H{x}Z', c) + plat(f'M{x+w-5} {y+2}H{x+w}V{y+11}H{x+w-5}Z', '#FFF8EA') + plat(f'M{x+7} {y}H{x+11}V{y+13}H{x+7}Z', '#F2B632') for x, y, w, c in ((-40, 26, 80, '#1F5F8B'), (-32, 13, 70, '#C41627'), (-37, 0, 66, '#2F7F4C')))
@objet
def crayon_(c='#F2B632'): return '<g transform="rotate(35)">' + pose('M-6-34H6V24H-6Z', c) + pose('M-6 24H6L0 40Z', '#F3E3C3') + plat('M-2 34H2L0 40Z', '#22304A') + pose('M-6-42H6V-32H-6Z', '#E58A86') + '</g>'
@objet
def cahier_(c='#C41627'): return pose('M-28-38H30V38H-28Z', c) + pose('M-16-26H20V-8H-16Z', '#FFF8EA') + fil('M-10-20H14M-10-14H8', '#22304A', 1.6) + ''.join(fil(f'M-33 {y}H-23', '#4A5A66', 2.4) for y in range(-30, 36, 11))
@objet
def bulle_(c='#1F7FA6'): return pose('M-40-30Q-40-38-32-38H32Q40-38 40-30V6Q40 14 32 14H-4L-22 34L-18 14H-32Q-40 14-40 6Z', c) + ''.join(plat(rond(x, -12, 5), '#FFF8EA') for x in (-18, 0, 18))
