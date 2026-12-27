"""Le nettoyage de printemps en papier découpé : sac plein, nichoir, bouteille, canette, pneu. f(x, y, taille), centrés."""
from manger import objet
from personnages import pose, plat, fil
from fete import rond
@objet
def sac(c='#2F6E8C'): return pose('M-12-34Q-22-46-14-50L0-44L14-50Q22-46 12-34Z', c) + pose('M-12-32H12Q40-12 38 22Q36 48 0 48T-38 22Q-40-12-12-32Z', c) + plat('M-13-35H13V-29H-13Z', '#FFC72E') + fil('M-12-22Q-28-4-26 20M10-22Q24-6 24 18M0-22V-6', '#194C63', 2.4)
@objet
def nichoir(c='#C98B52'): return pose('M-4 30H4V96H-4Z', '#7A4B2E') + pose('M-24-14H24V36H-24Z', c) + pose('M-32-10L0-42L32-10L26-4L0-30L-26-4Z', '#B31224') + plat(rond(0, 2, 8), '#3A2214') + fil('M0 16V24', '#3A2214', 3.4) + fil('M-24 26H24', '#8A5A33', 1.6)
@objet
def bouteille(c='#3F9A6B'): return pose('M-7-48H7V-24Q18-14 18 0V42Q18 48 12 48H-12Q-18 48-18 42V0Q-18-14-7-24Z', c) + plat('M-18 6H18V28H-18Z', '#FFF3DC') + plat('M-8-48H8V-40H-8Z', '#7A4B2E')
@objet
def canette(c='#C41627'): return pose('M-20-34H20V34Q20 40 14 40H-14Q-20 40-20 34Z', c) + pose(rond(0, -34, 20, 6), '#D5DDE1') + plat('M-20-6L20-18V2L-20 14Z', '#FFF3DC')
@objet
def pneu(): return pose(rond(0, 0, 46), '#2B3036') + plat(rond(0, 0, 30), '#4A525A') + plat(rond(0, 0, 25), '#7FA24E') + fil('M-40-18L-34-14M-42 6L-36 5M-30 32L-26 27M40-18L34-14M42 6L36 5M30 32L26 27M0-44V-37M0 44V37', '#59616A', 3)
