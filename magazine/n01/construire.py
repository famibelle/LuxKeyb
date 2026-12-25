#!/usr/bin/env python3
"""Numéro 1 du magazine pour enfants : écrit index.html (16 pages A4).

    python3 magazine/n01/construire.py && node magazine/pdf.js magazine/n01 wuertschatz-n01.pdf

Les solutions sortent des mêmes données que les jeux, jamais recopiées.
"""
import sys, re, random, math
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from commun import *
import une
from une import couverture, sol, ouverture, bas_de_page, CSS_UNE, CSS_PAPIER, PALETTES
from adultes import regles, lod, decor, bandeau, folio, dechire, promo, pp, DAME
GESTE = {3: 'Cherche', 4: 'Apprends', 6: 'Collectionne', 7: 'Observe', 8: 'Joue', 9: 'Découpe', 10: 'Découpe', 11: 'Dessine', 12: 'Joue', 13: 'Joue', 14: 'Joue', 15: 'Cherche', 16: 'Vérifie'}
LIEUX = {3: 'fouer', 6: 'pafendall', 7: 'veianen', 8: 'veianen', 9: 'ourdall', 10: 'mellerdall', 11: 'conzefenn', 12: 'rout_breck', 13: 'rout_breck', 14: 'nei_breck', 15: 'mellerdall', 16: 'gelle_fra'}
SUJETS = {3: ('crayon', '#0E5C73', 25), 6: ('casque', '#C41627', 24), 7: ('horloge', '#C41627', 20), 8: ('crayon', '#C41627', 25), 11: ('crayon', '#0E5C73', 25), 14: ('ballons', '#C41627', 26), 15: ('poisson', '#C41627', 28)}
def tete(titre, sous, c=None):
    """L'ouverture d'une page, comme la une. Pages 9, 10 et 16, plus basse : le contenu commence tôt."""
    n = len(pages) + 1; court = n in (9, 10, 16)
    return (f'<div class="{"court" if court else "ouv"}">' + ('' if n == 4 else bandeau(27 if court else 39)) + ouverture(GESTE[n], titre, SUJETS.get(n, ''), court=court)
            + (f'<div class="sous">{sous}</div>' if sous else '') + '</div>')

# ---------- les mots (vérifiés dans luxemburgish_identite.json) ----------
ANIMAUX = [('chien', 'den', 'Hond', 'chien'), ('chat', "d'", 'Kaz', 'chat'), ('cheval', "d'", 'Päerd', 'cheval'),
           ('poisson', 'de', 'Fësch', 'poisson'), ('lion', 'de', 'Léiw', 'lion'), ('elephant', 'den', 'Elefant', 'éléphant'),
           ('abeille', "d'", 'Bei', 'abeille'), ('fourmi', "d'", 'Ameis', 'fourmi'), ('lapin', "d'", 'Kanéngchen', 'lapin'),
           ('veau', "d'", 'Kallef', 'veau')]
def art(a, w): return a + w if a.endswith("'") else a + ' ' + w
PAR = {w: (n, art(a, w), f) for n, a, w, f in ANIMAUX}
pages = []

# 1 couverture
pages.append(couverture(('#FFC72E', '#C41627', '#3A1A08'), 'Enfants', 'Le magazine pour jouer en luxembourgeois', 'N° 1 · Décembre 2026 · Mensuel · Gratuit', 'Les animaux !', ['Un théâtre à découper', 'Quel animal es-tu ?', 'Dessine un chien'], 'conzefenn_haut', 0,
    sol(94, 266, 62, 4) + une.cheval(92, 196, 150) + sol(172, 275, 27) + une.chien(168, 246, 62) + sol(39, 284, 23) + une.chat(38, 262, 50) + sol(112, 288, 15) + une.lapin(112, 268, 42) + une.hirondelle(180, 98, 30)))

# 2 bienvenue et sommaire
SOM = [(3, 'Le message caché', 'crayon', CIEL), (4, 'Les animaux', 'oeil', SAPIN), (6, 'La carte du numéro', 'oeil', VIOLET), (7, 'Regarde bien !', 'oeil', ROUGE),
       (9, 'Le théâtre à découper', 'ciseaux', ORANGE), (11, 'Dessine un chien', 'crayon', BRUN), (12, 'Quel animal es-tu ?', 'crayon', NUIT), (14, 'Le jeu de cartes, et les solutions', 'cartes', ROUGE), (15, 'Les mots mêlés', 'crayon', SAPIN), (16, 'Pour les parents, et un jeu pour toi', 'oeil', GRIS)]
PIC = dict(crayon='<path d="M4 20L6 14L17 3L21 7L10 18Z M6 14L10 18" fill="none"/>', oeil='<path d="M2 12Q12 2 22 12Q12 22 2 12Z" fill="none"/><circle cx="12" cy="12" r="3.4"/>',
           ciseaux='<circle cx="6" cy="18" r="3" fill="none"/><circle cx="18" cy="18" r="3" fill="none"/><path d="M8 16L17 3M16 16L7 3" fill="none"/>', cartes='<rect x="4" y="5" width="10" height="15" rx="2" fill="none"/><path d="M11 3L19 5L16 19" fill="none"/>')
lig = ''.join(f'<div class="som"><span class="pn"><b>{p}</b></span><span>{t}</span><svg viewBox="0 0 24 24" class="pic" style="color:{k}">{PIC[i]}</svg></div>' for p, t, i, k in SOM)
def terrain(d, fond):
    return ''.join(f'<path d="{d}" transform="translate(0 {-q})" fill="#10202A" opacity=".09"/>' for q in (1.6, 2.6, 3.6)) + f'<path d="{d}" transform="translate(0 -.9)" fill="{TRANCHE}"/><path d="{d}" fill="{fond}"/>'
def herbes(x0, x1, y0, y1, n, coul):
    o = ''
    for _ in range(n):
        x, y = brins.uniform(x0, x1), brins.uniform(y0, y1); o += f'M{x:.1f} {y:.1f}l-1.6-4M{x:.1f} {y:.1f}l.3-5M{x:.1f} {y:.1f}l2-3.6'
    return f'<path d="{o}" stroke="{coul}" stroke-width=".7" stroke-linecap="round" fill="none"/>'
brins = random.Random(5)
c = terrain('M-4 270C40 264 90 272 130 267S190 265 214 269V300H-4Z', '#5FA53C') + herbes(4, 120, 276, 294, 16, '#4A8B2C') + m('chat', 30, 271, 34) + m('chien', 80, 267, 44) + m('lapin', 118, 275, 26) + m('fourmi', 184, 274, 13) + m('fourmi', 168, 274.5, 13) + m('fourmi', 152, 274, 13)
pages.append('<div class="bas">' + decor('conzefenn_commun', 'width:100%;height:100%;display:block', '50% 88%') + dechire() + '</div>' + plein(c) + f'''<div class="moien">Moien !</div>
{boite(12, 43, 186, 38, "<p><b>Moien</b>, ça veut dire <b>bonjour</b> en luxembourgeois.</p><p>Dans ce magazine, tu vas chercher, dessiner, découper et jouer. Et à chaque page, tu apprends des mots nouveaux. Prends un crayon, c'est parti !</p>", 'texte')}
{boite(12, 82, 186, 164, '<h2>Dans ce numéro</h2>' + lig)}''')

# 3 message caché : 16 cases, 16 lettres, chaque case sert une fois
PHRASE, SENS = 'ECH HUNN DÉIERE GÄR', "J'aime les animaux"
def tableau():
    o = f'<rect width="160" height="160" fill="#9BDCF5"/>' + soleil(20, 20, 9) + m('hirondelle', 60, 20, 26) + nuage(101, 21, .7) + m('ballons', 140, 21, 28, ROUGE)
    o += colline(47, 3, '#8FD3C8', 160, 160, 1) + arbre(20, 78, 1.15) + chateau(44, 54, .38) + maison(100, 77, .8) + m('abeille', 140, 58, 24)
    o += colline(80, 2.5, PRE, 160, 160, 2) + m('cheval', 20, 100, 30) + m('chien', 60, 100, 30) + m('velo', 100, 101, 30, ROUGE) + m('lapin', 140, 99, 29)
    o += colline(121, 2, CIEL, 160, 160, 3) + m('poisson', 20, 141, 28) + m('bateau', 60, 139, 28, VIOLET) + m('poisson', 100, 142, 28, ORANGE, True) + m('parasol', 140, 139, 30, ROUGE)
    return o
rnd = random.Random(27)
lettres = [l for l in PHRASE if l != ' ']
assert len(lettres) == 16
cases = list(range(16)); rnd.shuffle(cases)          # cases[i] : la case de la i-ème lettre
grille = {k: l for k, l in zip(cases, lettres)}
def message(sol=False):
    o = '<defs><g id="tab">' + tableau() + '</g></defs>' if not sol else ''
    return o
t = message() + '<use href="#tab"/>' + ''.join(f'<path d="M{i*40} 0V160M0 {i*40}H160" stroke="#fff" stroke-width="1"/>' for i in range(1, 4))
for k, l in grille.items():
    x, y = k % 4 * 40, k // 4 * 40
    t += f'<rect x="{x+1.5}" y="{y+1.5}" width="9" height="9" rx="2" fill="#fff"/><text x="{x+6}" y="{y+8.4}" text-anchor="middle" font-size="7" font-weight="700" fill="{NUIT}">{l}</text>'
frag, i = '', 0
for mot in PHRASE.split():
    frag += '<div class="mot">'
    for _ in mot:
        k = cases[i]; i += 1; ox, oy = {4: (10, 3), 5: (6, 12), 2: (13, 9), 0: (16, 14)}.get(k, (12, 12))
        frag += '<div class="frag">' + svg(f'{k%4*40+ox} {k//4*40+oy} 20 20', '<use href="#tab"/>', 'width:15mm;height:15mm;border-radius:2mm;display:block') + '<i></i></div>'
    frag += '</div>'
pages.append(tete('Le message caché', "Trouve d'où vient chaque petit morceau. Écris sa lettre dans la case.", CIEL)
             + boite(40, 48, 130, 130, svg('0 0 160 160', t, 'width:130mm;height:130mm;border-radius:4mm'))
             + boite(12, 186, 186, 66, frag, 'frags') + boite(12, 262, 186, 14, '<b>Tu as trouvé ?</b> Lis la phrase à voix haute !', 'texte', 'text-align:center'))

# 4-5 imagier, une seule scène sur deux pages
# Le décor donne le ciel et la forêt ; le sol est en collines nettes, pour que chaque animal ait les pieds sur l'herbe.
# Les grands au fond, les petits devant. Les deux animaux venus de loin ont leur colline dorée et leur arbre.
c = terrain('M-4 124C60 114 130 128 210 120S360 116 424 122V300H-4Z', '#86B94A') + herbes(4, 192, 134, 172, 26, '#6FA338')
c += terrain('M190 192C202 152 232 128 284 122S390 116 424 118V300H190Z', '#E8BC5E') + herbes(236, 416, 134, 176, 22, '#C9963A')
c += f'<path d="M324 134Q327 116 322 104M325 118Q329 110 336 105" stroke="#7A4A22" stroke-width="2.6" fill="none" stroke-linecap="round"/>' + terrain('M300 104Q302 95 314 94Q326 86 340 93Q353 94 354 103Q328 108 300 104Z', '#5E8F35')
c += terrain('M-4 184C50 174 110 188 200 180S340 176 424 186V300H-4Z', '#5FA53C') + herbes(4, 416, 196, 236, 46, '#4A8B2C')
c += terrain('M190 262C250 244 340 250 424 244V300H190Z', '#47902F') + herbes(300, 416, 256, 262, 8, '#36761F')
c += f'<path d="M-4 250Q60 239 130 246Q236 258 300 300H-4Z" fill="{TRANCHE}"/><path d="M-4 252Q60 241 130 248Q234 260 292 300H-4Z" fill="#2FB3D0"/>' + ''.join(f'<path d="M{x} {y}q4-2.4 8 0t8 0" stroke="#BFEAF2" stroke-width=".9" fill="none" stroke-linecap="round"/>' for x, y in ((24, 262), (48, 280), (150, 264), (168, 284), (222, 284)))
c += '<path d="M272 188C282 178 286 200 294 192" stroke="#FFFDF5" stroke-width="1" stroke-dasharray="0 2.6" stroke-linecap="round" fill="none"/><ellipse cx="312" cy="222" rx="9" ry="1.4" fill="#10202A" opacity=".16"/>'
# animal : milieu, ligne des pieds, taille
POS = dict(Päerd=(58, 157, 76), Kallef=(154, 157, 60), Elefant=(266, 159, 84), Léiw=(376, 159, 62), Hond=(52, 215, 54), Kaz=(150, 215, 44), Kanéngchen=(248, 217, 40), Bei=(312, 199, 34), Ameis=(376, 224, 38), Fësch=(108, 272, 48))
et = {4: '', 5: ''}
for w, (x, pied, t_) in POS.items():
    n, a, f = PAR[w]; vole = w in ('Bei', 'Fësch')
    if not vole: c += f'<ellipse cx="{x}" cy="{pied}" rx="{t_*.46:.1f}" ry="{t_*.045:.1f}" fill="#10202A" opacity=".2"/>'
    c += m(n, x, pied - t_ * (.2 if vole else .475), t_)
    p, xx = (4, x) if x < 210 else (5, x - 210)
    et[p] += f'<div class="etiq" style="left:{xx-26}mm;top:{pied+2.5}mm"><b>{a}</b><small>{f}</small></div>'
c += ''.join(fleur(x, y, k) for x, y, k in [(341, 198, ROSE), (348, 202, '#fff'), (336, 205, SOLEIL), (12, 226, ROUGE), (98, 208, '#fff'), (196, 232, ROSE), (222, 204, SOLEIL), (288, 236, ROUGE), (406, 232, '#fff'), (100, 190, SOLEIL), (412, 200, ROSE)])
pages.append('<img src="../decors/pre_double.jpg" style="position:absolute;top:0;left:0;width:420mm;height:297mm;object-fit:cover">' + plein(c, '0 0 210 297') + tete('Les animaux', "Montre un animal et dis son nom à voix haute.", SAPIN) + et[4])
pages.append('<i data-titre="Les animaux, suite" hidden=""></i>' + '<img src="../decors/pre_double.jpg" style="position:absolute;top:0;right:0;width:420mm;height:297mm;object-fit:cover">' + plein(c, '210 0 210 297') + et[5] + f'<div class="bulle" style="left:14mm;top:46mm;width:120mm"><b>À toi !</b> Quel est ton animal préféré ? Et le mot le plus long ?</div>'
             + f'<div class="bulle" style="left:92mm;top:266mm;width:106mm"><b>d\'Déier</b> : l\'animal. <b>d\'Déieren</b> : les animaux.</div>')

# 6 la carte
CIELC = [('soleil', 'de Moien', 'le matin', SOLEIL), ('lune', 'den Owend', 'le soir', NUIT)]      # une carte rare est toujours peinte le soir
carte_du_numero('Helm', 'casque', 'chassecroise', {2: 1, 3: 1})
lod('fuert dach mam Lift erop!')
pages.append('<div class="ouv">' + bandeau(104, pos='0% 20%') + ouverture(GESTE[6], 'La carte du numéro', '') + '</div>' + carte_lue('helm', 134, 40, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(118, [('Le nombre : 4', 'H, E, L, M.'), ('La scène', 'Le Pfaffenthal.'), ('Le mot', 'Lis-le fort !'), ('Le jeu', 'Wuertplaz.'), ('Trois étoiles', 'Elle est rare.')])
 + boite(12, 134, 120, 68, """<h3>Derrière le casque, un vrai lieu</h3><p style="margin-bottom:2mm">C'est le Pfaffenthal, un quartier de la ville de Luxembourg. Il est tout en bas, au bord de la rivière. Autrefois, l'eau faisait tourner des moulins.</p><p style="margin-bottom:2mm">Pour monter dans la ville haute, il y a un ascenseur géant, avec des vitres. Cherche sa tour sur la carte !</p><p style="margin:0"><b>Fuert dach mam Lift erop!</b> Montez donc en ascenseur !</p>""", 'enc or', 'font-size:13.6pt;line-height:1.3')
 + boite(138, 134, 60, 68, '<h3>Trois chiffres</h3>' + reperes_lieu([('71 mètres', 'Plus haut que vingt étages !'), ('30 secondes', 'Et tu es en haut.'), ('0 euro', "L'ascenseur est gratuit.")], '#C41627'), 'enc')
 + boite(12, 207, 120, 31, '<p style="margin-bottom:1mm"><b>Sur la carte, le soleil se couche. Quel moment est-ce ?</b></p><div class="ch" style="font-size:15pt;grid-template-columns:1fr 1fr">' + ''.join(f'<div style="flex-direction:row;gap:4mm;justify-content:center">{vign(n, c, st="width:12mm;height:12mm")}<span><b>{w}</b><small style="display:block">{f}</small></span><i style="margin:0"></i></div>' for n, w, f, c in CIELC) + '</div>')
 + boite(138, 207, 60, 31, """<div class="gros" style="font-size:22pt">den Helm</div><div class="gsens" style="margin-bottom:1mm;font-size:14pt">le casque</div><p style="margin:0">Des casques : <b>Helmen</b></p>""")
 + boite(12, 242, 116, 38, flashcode('n01', 'Helm') + "<h3>Prends la carte !</h3><p style='margin:0 0 1.4mm'>Dans l'application, ouvre ton carnet, touche <b>Recevoir</b> et vise ce code.</p><p style='margin:0'>Ou gagne-la en jouant à <b>Wuertplaz</b>.</p>", 'enc', 'font-size:12.2pt;line-height:1.22')
 + boite(134, 242, 64, 38, '<h3>Dessine ton casque</h3>', 'cadre'))

# 7-8 regarde bien : la scène et ses questions partagent les mêmes données
def scene():
    o = '<rect width="190" height="225" fill="#9BDCF5"/>' + soleil(165, 26, 11) + nuage(40, 30, 1.1) + nuage(110, 20, .8)
    o += colline(74, 6, '#8FD3C8', 190, 225, 1) + colline(98, 5, PRE, 190, 225, 2.5) + maison(50, 118, 1.5, toit=ROUGE) + m('chat', 50, 49.5, 22)
    o += arbre(146, 146, 1.9) + colline(142, 4, HERBE, 190, 225, 5) + m('lapin', 146, 144, 24)
    o += m('banc', 36, 162, 46, BRUN) + m('chien', 76, 163, 36) + m('velo', 128, 184, 48, CIEL) + colline(200, 2.5, PRE, 190, 225, .5)
    o += m('chien', 166, 198, 28, ENCRE, True) + m('cheval', 60, 196, 44)
    o += m('hirondelle', 84, 36, 15) + m('hirondelle', 104, 46, 12) + m('hirondelle', 124, 36, 13)
    return o + ''.join(fleur(x, y, k) for x, y, k in [(12, 207, ROSE), (100, 212, ROUGE), (140, 210, '#fff'), (180, 212, ROSE)])
pages.append(tete('Regarde bien !', "Observe cette image pendant une minute. Puis tourne la page !") + boite(10, 48, 190, 225, svg('0 0 190 225', scene(), 'width:190mm;height:225mm;border-radius:5mm'))
             + '')
def pastille(c, n, f): return f'<span class="past" style="background:{c}"></span><b>{n}</b><small>{f}</small>'
def ch(n, w, f, c=None): return vign(n, c, st='width:17mm;height:17mm') + f'<b>{w}</b><small>{f}</small>'
def nb(n, w): return f'<span class="chif">{n}</span><b>{w}</b><small>{ {1:"un",2:"deux",3:"trois"}[n]}</small>'
COULQ = [pastille(ROUGE, 'rout', 'rouge'), pastille(CIEL, 'blo', 'bleu'), pastille(SOLEIL, 'giel', 'jaune')]
NB = [nb(1, 'eent'), nb(2, 'zwee'), nb(3, 'dräi')]
QUEST = [('Combien de chiens as-tu vus ?', NB, 1, 'zwee'), ("Qui est sous l'arbre ?", [ch('chien', 'Hond', 'chien'), ch('cheval', 'Päerd', 'cheval'), ch('lapin', 'Kanéngchen', 'lapin')], 2, 'Kanéngchen'),
 ('De quelle couleur est le vélo ?', COULQ, 1, 'blo'), ('Qui est sur le toit ?', [ch('chat', 'Kaz', 'chat'), ch('lapin', 'Kanéngchen', 'lapin'), ch('abeille', 'Bei', 'abeille')], 0, 'Kaz'),
 ('Combien y a-t-il de maisons ?', NB, 0, 'eent'), ("Qui n'était pas dans l'image ?", [ch('cheval', 'Päerd', 'cheval'), ch('elephant', 'Elefant', 'éléphant'), ch('chat', 'Kaz', 'chat')], 1, 'Elefant'),
 ('De quelle couleur est le toit ?', [COULQ[2], COULQ[0], COULQ[1]], 1, 'rout'), ("Combien d'oiseaux dans le ciel ?", NB, 2, 'dräi')]
for q in QUEST: assert f'<b>{q[3]}</b>' in q[1][q[2]]
s = scene(); assert s.count(M['hirondelle']) == 18 and s.count(M['chien']) == 12 and M['elephant'] not in s   # six tracés par silhouette
qs = ''.join(f'<div class="q"><h3><span>{i}</span>{q[0]}</h3><div class="ch">' + ''.join(f'<div>{x}<i></i></div>' for x in q[1]) + '</div></div>' for i, q in enumerate(QUEST, 1))
pages.append(tete('As-tu bonne mémoire ?', "Sans revenir en arrière ! Coche la bonne case.") + boite(10, 47, 190, 228, qs, 'qs'))

# 9-10 le théâtre : trois décors, et leur envers de nuit exactement au dos
PX, PW = 15, 180
def plan(y, haut, trait):
    """Contour d'un plan : le décor puis sa languette de 11 mm."""
    return f'M{PX} {y+74}V{y+haut[0]}{trait}V{y+74}V{y+85}H{PX}Z'
def plans(nuit):
    P = [f'M{PX} 131V88Q40 72 62 78V62L67 50L72 62V68H80V54L88 45L96 54V62H106V52L112 43L118 52V66H128V62L133 50L138 62V80Q166 70 195 90V131V142H15Z',
         f'M{PX} 211V178Q18 160 33 160Q48 160 50 176Q60 186 72 184Q105 192 138 184Q150 184 152 172Q156 154 174 156Q194 158 195 178V211V222H15Z',
         f'M{PX} 270V250Q36 244 52 246V240Q105 236 158 240V246Q176 244 195 250V270V281H15Z']
    PL = [131, 211, 270]
    st = f'fill="{NUIT}" stroke="{NUIT}"' if nuit else f'fill="#fff" stroke="{ENCRE}"'
    o = ''.join(f'<path d="{p}" {st} stroke-width=".9" stroke-linejoin="round"/>' for p in P)
    f = '#fff' if nuit else GRIS
    o += ''.join(f'<path d="M15 {y}H195" stroke="{f}" stroke-width=".7" stroke-dasharray="3 2"/>' for y in PL)
    return o
FEN = ''.join(f'<rect x="{x}" y="{y}" width="4" height="8" rx="2" X/>' for x, y in [(65, 68), (86, 60), (86, 78), (110, 58), (99, 74), (76, 78), (131, 70)])
j = plans(False) + f'<g fill="none" stroke="{ENCRE}" stroke-width=".7">' + FEN.replace('X', '') + '<path d="M62 62H72M80 54H96M106 52H118M128 62H138M82 100V90Q88 82 94 90V100M15 112Q60 96 105 108T195 104M62 78V104M138 80V102"/>'
j += '<path d="M29 211V192H37V211M170 211V190H178V211M22 176Q28 168 34 174M164 170Q172 162 180 170M54 205Q60 194 66 205M76 206Q82 196 88 206M126 206Q132 196 138 206"/></g>'
j += f'<text x="105" y="264" text-anchor="middle" font-size="19" font-weight="700" fill="#fff" stroke="{ENCRE}" stroke-width="1.5" paint-order="stroke" letter-spacing="5">HOND</text>'
j += ''.join(f'<text x="105" y="{y}" text-anchor="middle" font-size="4.2" fill="{GRIS}">{n}. {t}</text>' for y, n, t in [(138, 1, 'le château, au fond (plie et colle ici)'), (218, 2, 'les arbres, au milieu (plie et colle ici)'), (277, 3, 'le mot, devant (plie et colle ici)')])
j += f'<path d="{M["chien"]}" transform="translate(105 181) scale(.47)" fill="#fff" stroke="{ENCRE}" stroke-width="1.8"/>'
# le chien tient au plan 2 : son contour dépasse, on redessine la découpe avec lui
pages.append(tete('Le théâtre à découper', '', ORANGE) + '<div class="etapes"><span><b>1</b>Colorie</span><span><b>2</b>Découpe les 3 décors</span><span><b>3</b>Plie les pieds</span><span><b>4</b>Colle-les l\'un derrière l\'autre</span></div>' + plein(j))
et_ = random.Random(5)
n = f'<g transform="translate(210 0) scale(-1 1)">{plans(True)}<path d="{M["chien"]}" transform="translate(105 181) scale(.47)" fill="{NUIT}" stroke="{NUIT}" stroke-width="1.8"/>' + FEN.replace('X', f'fill="{SOLEIL}"')
for (y0, y1, x0, x1, q) in [(96, 128, 20, 190, 16), (190, 208, 20, 190, 12), (252, 258, 20, 190, 0)]:
    for _ in range(q):
        n += f'<circle cx="{et_.uniform(x0, x1):.1f}" cy="{et_.uniform(y0, y1):.1f}" r="{et_.uniform(.4, .9):.2f}" fill="#fff"/>'
n += f'<circle cx="172" cy="174" r="8" fill="{SOLEIL}"/></g>'
n += '<text x="105" y="264" text-anchor="middle" font-size="15" font-weight="700" fill="#fff">Gutt Nuecht !</text>'
pages.append(tete('Et la nuit, au dos !', "Retourne tes décors : ton théâtre passe à la nuit. <b>Gutt Nuecht</b>, c'est bonne nuit.", NUIT) + plein(n))

# 11 dessin pas à pas
ET = [('de Bauch', 'le ventre', 'Fais un grand ovale.', '<ellipse cx="50" cy="72" rx="21" ry="25"/>'), ('de Kapp', 'la tête', 'Ajoute un rond.', '<circle cx="50" cy="33" r="20"/>'),
      ("d'Oueren", 'les oreilles', 'Deux gouttes qui tombent.', '<path d="M34 20Q16 18 17 38Q19 50 26 47Q32 42 31 28M66 20Q84 18 83 38Q81 50 74 47Q68 42 69 28"/>'),
      ("d'Been", 'les pattes', 'Quatre pattes rondes.', '<path d="M42 78V92Q36 92 36 97H48V78M58 78V92Q64 92 64 97H52V78M32 84Q20 88 24 97H36M68 84Q80 88 76 97H64"/>'),
      ('de Schwanz', 'la queue', 'Une virgule sur le côté.', '<path d="M70 78Q86 76 84 60Q92 74 82 84Q76 88 71 86"/>'),
      ("d'Aen", 'les yeux', 'Et le nez : <b>d\'Nues</b> !', '<circle cx="42" cy="30" r="2.6" fill="C"/><circle cx="58" cy="30" r="2.6" fill="C"/><ellipse cx="50" cy="38" rx="4.4" ry="3.2" fill="C"/><path d="M50 41V45Q45 50 41 46M50 45Q55 50 59 46"/>')]
def trace(s, c): return f'<g fill="none" stroke="{c}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">{s.replace("fill=" + chr(34) + "C", "fill=" + chr(34) + c)}</g>'
blocs = ''
for i, (w, f, cons, _) in enumerate(ET):
    dess = ''.join(trace(ET[k][3], ENCRE) for k in range(i)) + trace(ET[i][3], ROUGE)
    blocs += f'<div class="et"><span class="n">{i+1}</span>{svg("6 8 90 92", dess, "width:52mm;height:53mm")}<div><b>{w}</b> <small>{f}</small><p>{cons}</p></div></div>'
fini = f'<path d="M70 78Q86 76 84 60Q92 74 82 84Q76 88 71 86Z" fill="{BRUN}"/><path d="M32 84Q20 88 24 97H36M68 84Q80 88 76 97H64" fill="{BRUN}"/><ellipse cx="50" cy="72" rx="21" ry="25" fill="#C98B52"/><ellipse cx="50" cy="74" rx="12" ry="16" fill="{CREME}"/><path d="M42 78V92Q36 92 36 97H48V78ZM58 78V92Q64 92 64 97H52V78Z" fill="#C98B52"/><circle cx="50" cy="33" r="20" fill="#C98B52"/><ellipse cx="50" cy="42" rx="11" ry="8.5" fill="{CREME}"/><path d="M34 20Q16 18 17 38Q19 50 26 47Q32 42 31 28ZM66 20Q84 18 83 38Q81 50 74 47Q68 42 69 28Z" fill="{BRUN}"/>' + ''.join(trace(e[3], ENCRE) for e in ET)
pages.append(tete('Dessine un chien', "Les nouveaux traits sont en rouge. Commence au crayon, puis repasse au feutre.", BRUN) + boite(10, 47, 190, 150, blocs, 'ets')
 + boite(12, 203, 72, 78, svg('4 6 92 94', fini, 'width:62mm;height:63mm;display:block;margin:0 auto') + '<h3 style="text-align:center;margin:1mm 0 0">Fäerdeg ! <small>Terminé !</small></h3>') + boite(90, 203, 108, 76, '<h3>Ton chien à toi</h3>', 'cadre'))

# 12-13 quiz : arbre binaire complet, huit portraits
Q = ["Tu aimes jouer dehors ?", "Tu aimes courir ?", "Tu aimes faire la sieste ?", "Tu préfères jouer à plusieurs ?", "Tu aimes l'eau ?", "Tu aimes les câlins ?", "Tu aimes chanter très fort ?"]
FIN = [('Hond', "Fidèle et joyeux : avec toi, on ne s'ennuie jamais !"), ('Päerd', "Libre comme l'air : tu files le nez au vent."), ('Fësch', "Calme et curieux : tu es heureux dans l'eau."), ('Bei', "Tu connais toutes les fleurs, et tu aides les autres."),
       ('Kanéngchen', "Doux et tendre : tes câlins sont les meilleurs."), ('Kaz', "Malin et tranquille : tu trouves toujours le bon coin."), ('Léiw', "Quelle voix ! Avec toi, tout le monde t'écoute."), ('Elefant', "Grand cœur et grande mémoire : tu penses à tout.")]
JO, NEE = '#157A3E', '#C4560A'
cx = [10, 71, 132]; W = 56
def cy(niv, i): h = 224 / 2 ** niv; return 54 + h * (i + .5)
fl, bl = '', ''
def fleche(x1, y1, x2, y2, oui):
    k = JO if oui else NEE; mx = (x1 + x2) / 2
    a = 1 if x2 - x1 < 12 else 0
    lab = f'<g transform="translate({mx} {(y1+y2)/2})"><rect x="-6.4" y="-3.4" width="12.8" height="6.8" rx="3.4" fill="{k}"/><text y="1.7" text-anchor="middle" font-size="4.6" font-weight="700" fill="#fff">{"Jo" if oui else "Nee"}</text></g>'
    return f'<path d="M{x1} {y1}C{mx} {y1} {mx} {y2} {x2-2.4} {y2}" fill="none" stroke="{k}" stroke-width="1.5"/><path d="M{x2-3} {y2-2}L{x2} {y2}L{x2-3} {y2+2}Z" fill="{k}"/>', lab
labs = ''
def vert(x, y1, y2, xb, oui):
    k = JO if oui else NEE
    s = f'<path d="M{x} {y1}V{y2-4 if y2>y1 else y2+4}Q{x} {y2} {x+4} {y2}H{xb-2.5}" fill="none" stroke="{k}" stroke-width="1.6"/><path d="M{xb-3} {y2-2.2}L{xb+.4} {y2}L{xb-3} {y2+2.2}Z" fill="{k}"/>'
    my = y1 + (y2 - y1) * .5
    return s + f'<g transform="translate({x} {my})"><rect x="-7.5" y="-4" width="15" height="8" rx="4" fill="{k}"/><text y="1.9" text-anchor="middle" font-size="5.2" font-weight="700" fill="#fff">{"Jo" if oui else "Nee"}</text></g>'
idx = 0; H = [34, 34, 30]
for niv in range(3):
    for i in range(2 ** niv):
        y = cy(niv, i); x = cx[niv]
        bl += boite(x, y - H[niv] / 2, W, H[niv], f'<span>{Q[idx]}</span>', 'qz' + (' dep' if not idx else '')); idx += 1
        for b in (0, 1):
            y2 = cy(niv + 1, 2 * i + b)
            if niv < 2: fl += vert(x + W * .72, y + (H[niv] / 2 if b else -H[niv] / 2), y2, cx[niv + 1], not b)
            else:
                f_, l_ = fleche(x + W, y + (5 if b else -5), 226, y2, not b); fl += f_
                labs += f'<g transform="translate({cx[2]+W+10} {y+(6.5 if b else -6.5)})"><rect x="-7" y="-3.6" width="14" height="7.2" rx="3.6" fill="{NEE if b else JO}"/><text y="1.7" text-anchor="middle" font-size="4.8" font-weight="700" fill="#fff">{"Nee" if b else "Jo"}</text></g>'
fond = '<rect width="420" height="297" fill="#E8F4F7"/>'
port = ''.join(boite(17, cy(3, i) - 12.7, 181, 25.4, vign(PAR[w][0], st='width:25mm;height:24mm;flex:none') + f'<div><b>{PAR[w][1]}</b> <small>{PAR[w][2]}</small><p>{t}</p></div>', 'port') for i, (w, t) in enumerate(FIN))
pages.append(plein(fond + fl + labs) + tete('Quel animal es-tu ?', "Réponds et suis les flèches : <b>Jo</b>, c'est oui. <b>Nee</b>, c'est non.", NUIT) + bl)
pages.append(plein(fond + fl + labs, '210 0 210 297') + tete('Tu es…', '') + port)

# 14 jeu de cartes
ann = f'<g stroke="{ROUGE}" stroke-width=".8" fill="none"><path d="M66 58H83"/><path d="M58 82H92"/><path d="M58 91.5H92"/><path d="M58 110H95"/></g>'
pages.append(tete('Le jeu de cartes', "La Bataille des mots : un jeu pour 2, en 5 minutes.") + carte(3, 80, 48, 66) + plein(ann)
 + ''.join(boite(12, y, 53, 18, f'<b>{a}</b><br>{b}', 'ann') for y, a, b in [(50, 'La Force', 'le nombre de lettres'), (70, 'Le dessin', 'ce que dit le mot'), (88, 'Le mot', 'à lire à voix haute'), (106, 'Le sens', 'pour vérifier')])
 + boite(152, 56, 46, 74, "<h3>La règle d'or</h3><p>Pour jouer une carte, lis son mot <b>à voix haute</b> !</p>", 'enc or')
 + boite(12, 149, 186, 10, '<h2>Comment jouer ?</h2>')
 + boite(12, 160, 58, 64, "<span class='n'>1</span><p>Mélangez les cartes. Faites deux paquets, faces cachées : un pour chaque joueur.</p>", 'pas')
 + boite(76, 160, 58, 64, "<span class='n'>2</span><p>Chacun retourne une carte et lit son mot à voix haute.</p>", 'pas')
 + boite(140, 160, 58, 64, "<span class='n'>3</span><p>Le mot le plus long gagne les deux cartes. <b>Päerd</b> (5) bat <b>Kaz</b> (3) !</p>", 'pas')
 + plein('<g transform="translate(41 211) scale(.68) translate(-41 -246)">' + ''.join(f'<g transform="rotate({r} {x} 246)"><rect x="{x-11}" y="230" width="22" height="31" rx="2.4" fill="{NUIT}" stroke="#fff" stroke-width="1.2"/><rect x="{x-8}" y="233" width="16" height="25" rx="1.6" fill="none" stroke="{CIEL}" stroke-width=".8"/><text x="{x}" y="250" text-anchor="middle" font-size="10" font-weight="700" fill="#fff">Ë</text></g>' for x, r in [(27, -8), (30, 0), (52, 0), (55, 8)]) + '</g>')
 + carte(1, 87, 200, 15.5, -4) + carte(7, 107, 200, 15.5, 4) + carte(7, 169, 199, 16.5, 6) + carte(1, 156, 201, 15, -8) + '@SOL@')

# 15 mots mêlés
MOTS = ['Hond', 'Kaz', 'Päerd', 'Fësch', 'Léiw', 'Bei', 'Ameis', 'Kallef']
def melange():
    for graine in range(1, 5000):
        r = random.Random(graine); g = [[None] * 10 for _ in range(10)]; pos = {}
        for w in sorted(MOTS, key=len, reverse=True):
            u = w.upper()
            for _ in range(200):
                dx, dy = r.choice([(1, 0), (0, 1), (1, 1)]); x = r.randrange(10); y = r.randrange(10)
                cc = [(x + dx * k, y + dy * k) for k in range(len(u))]
                if cc[-1][0] < 10 and cc[-1][1] < 10 and all(g[b][a] in (None, l) for (a, b), l in zip(cc, u)):
                    for (a, b), l in zip(cc, u): g[b][a] = l
                    pos[w] = cc; break
        if len(pos) < 8 or len({(p[1][0]-p[0][0], p[1][1]-p[0][1]) for p in pos.values()}) < 3: continue
        g = [[l or r.choice('BDGIKLMNORSTUW') for l in li] for li in g]
        def compte(u):
            return sum(all(0 <= x+dx*k < 10 and 0 <= y+dy*k < 10 and g[y+dy*k][x+dx*k] == u[k] for k in range(len(u))) for x in range(10) for y in range(10) for dx in (-1, 0, 1) for dy in (-1, 0, 1) if dx or dy)
        if all(compte(w.upper()) == 1 for w in MOTS): return g, pos
G, POSM = melange()
def grid(sol=False):
    o = ''
    if sol:
        for i, cc in enumerate(POSM.values()): o += f'<path d="M{cc[0][0]*10+5} {cc[0][1]*10+5}L{cc[-1][0]*10+5} {cc[-1][1]*10+5}" stroke="{[SOLEIL, PRE, "#9BDCF5", ROSE][i%4]}" stroke-width="8" stroke-linecap="round"/>'
    else: o += ''.join(f'<path d="M{i*10} 0V100M0 {i*10}H100" stroke="#C9D6E2" stroke-width=".4"/>' for i in range(11))
    return o + ''.join(f'<text x="{x*10+5}" y="{y*10+7.2}" text-anchor="middle" font-size="6.2" font-weight="600" fill="{ENCRE}">{l}</text>' for y, li in enumerate(G) for x, l in enumerate(li))
liste = ''.join(f'<div>{vign(PAR[w][0], st="width:15mm;height:15mm")}<span><b>{w}</b><small>{PAR[w][2]}</small></span></div>' for w in MOTS)
pages.append(tete('Les mots mêlés', "Trouve les 8 animaux : de gauche à droite, de haut en bas ou en diagonale.", SAPIN) + boite(12, 50, 124, 124, svg('-1 -1 102 102', grid(), 'width:124mm;height:124mm'))
 + boite(144, 50, 54, 124, liste, 'liste') + boite(12, 184, 186, 96, "<h3>Dessine ton mot préféré</h3><p>Choisis un mot du magazine, dessine-le et écris-le dessous.</p><div class='ligne'></div>", 'cadre'))

# les solutions, en bas de la page 14 : elles se calculent après les mots mêlés
r1 = ' '.join(f'<span class="sol"><b>{i}</b> {q[3]}</span>' for i, q in enumerate(QUEST, 1))
pages[13] = pages[13].replace('@SOL@', boite(12, 230, 134, 52, f'<h2>Les solutions</h2><p><b>Page 3 : {PHRASE.capitalize().replace("déiere", "Déiere")}.</b> {SENS}.</p><p><b>Page 6 : {CIELC[1][1]}</b>, {CIELC[1][2]}.</p><p style="margin:0"><b>Page 8 :</b> {r1}</p>', 'solk')
 + boite(150, 230, 48, 52, '<p style="margin:0 0 1mm"><b>Page 15</b>, à l\'envers</p>' + svg('0 0 100 100', grid(True), 'width:43mm;height:43mm;transform:rotate(180deg)'), 'solk'))

# 16 pour les parents : l'application, et un jeu pour l'enfant sur le clavier imprimé
PH16 = 'Moien, wéi geet et?'
TOUCHES = [('Päerd', 'ä'), ('Fësch', 'ë'), ('Léiw', 'é')]
photo = '<div class="photo">' + svg('0 2 60 30', '<rect width="60" height="34" fill="#9BDCF5"/><path d="M0 24Q20 19 36 23T60 21V34H0Z" fill="#5FA53C"/>' + m('cheval', 20, 17, 25) + m('chien', 45, 22, 19), 'width:62mm;height:31mm') + '</div>'
jeu = boite(12, 204, 186, 25, '<div class="jeu"><p><b>Et toi ?</b> Il manque une lettre à chaque animal. Cherche-la sur le clavier et entoure-la !</p>' + ''.join(f'<div>{vign(PAR[w][0], st="width:15mm;height:13mm")}<span><b>{w.replace(l, "<i></i>")}</b><small>{PAR[w][2]}</small></span></div>' for w, l in TOUCHES) + '</div>', 'jeub')
pages.append(promo('n01', 'conzefenn_haut', 'Votre enfant apprend. Et vous ?', 'Lisez les mots à voix haute ensemble : c\'est la meilleure façon de les retenir. Et pour les écrire, votre téléphone peut vous aider.',
    'Bomi', svg('-16.5 -60 34 34', pp(DAME, 0, 0, 1)), photo, 'Moien, <u>wé</u>',
    '<p><b>Bomi</b>, c\'est mamie. Elle vous envoie une photo. Répondez-lui :</p><p><b class="lb">' + PH16 + '</b><br>Bonjour, comment ça va ?</p>', 12, PH16,
    '<p><b>Le mois prochain :</b> Iessen !, les mots de la cuisine</p><p>Le jeu Wuertduell : famibelle.github.io/LuxKeyb</p>',
    t=59, h=141, d=67, hd=63, pt=31, pos='50% 100%', pied=242, sur='Pour les parents : notre application',
    plus=jeu + mentions(248.5, 41, "Mots : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Silhouettes : domaine public et CC0 (PhyloPic, Openclipart, Pinhead, Maki).", 'Fredoka et Lora')))

CSS = '''@page{size:210mm 297mm;margin:0}*{box-sizing:border-box}html,body{margin:0}body{font-family:Fredoka;font-weight:500;color:#1A1A1A;font-size:13pt;line-height:1.32;-webkit-print-color-adjust:exact}
.page{position:relative;width:210mm;height:297mm;overflow:hidden;break-after:page;background:#fff}.page:last-child{break-after:auto}svg{display:block}text{font-family:Fredoka}
.b{position:absolute}p{margin:0 0 2mm}h2,h3{margin:0 0 2mm;color:#003876;font-weight:700;line-height:1.1}h2{font-size:21pt}h3{font-size:15pt}b{font-weight:700}small{font-size:11pt;color:#44566B;font-weight:500}
.tete{position:absolute;left:10mm;top:10mm;color:#fff;font-weight:700;font-size:29pt;line-height:1;padding:2.6mm 6mm 3.2mm;border-radius:4mm;transform:rotate(-1deg);z-index:2}
.sous{position:absolute;left:12mm;right:12mm;top:31mm;font-size:14.5pt;font-weight:600;color:#003876;z-index:2}.tete2{position:absolute;left:17mm;top:14mm;font-size:34pt;font-weight:700;color:#003876}
.titre{position:absolute;left:0;right:0;top:12mm;text-align:center;font-weight:700;font-size:87pt;line-height:1;color:#fff;letter-spacing:-.5pt}.soustitre{position:absolute;left:12mm;top:50mm;font-size:19pt;font-weight:700;color:#003876;background:#fff;border-radius:3mm;padding:1mm 5mm 1.6mm}
.num{position:absolute;right:12mm;top:49mm;text-align:center;font-weight:700;font-size:20pt;line-height:1;color:#003876}.num small{color:#003876;font-weight:600}
.accroche{position:absolute;color:#fff;font-weight:700;font-size:26pt;border-radius:4mm;padding:2mm 6mm 3mm;line-height:1.1}.accroche.p{font-size:14.5pt;padding:2.4mm 4mm 3mm}
.moien{position:absolute;left:12mm;top:12mm;font-size:76pt;line-height:1;font-weight:700;color:#ED2939}.texte{font-size:16pt}
.som{display:flex;align-items:center;gap:5mm;font-size:17pt;font-weight:600;border-bottom:.4mm dotted #9DB2C8;padding:1.5mm 0}.pn{color:#fff;width:11mm;height:10mm;border-radius:2mm 2mm 5mm 5mm;text-align:center;font-weight:700;line-height:9.4mm}.pic{margin-left:auto;width:9mm;height:9mm;stroke:currentColor;stroke-width:2;fill:currentColor;stroke-linejoin:round;stroke-linecap:round}
.frags{display:flex;flex-wrap:wrap;gap:5mm 11mm;justify-content:center;align-content:start}.mot{display:flex;gap:1.6mm}.frag i{display:block;width:12mm;height:12mm;border:.6mm solid #003876;border-radius:2mm;margin:1.4mm auto 0;background:#fff}
.etiq{position:absolute;width:52mm;text-align:center;z-index:2}.etiq b,.etiq small{display:table;margin:0 auto;background:#fff}.etiq b{font-size:17pt;line-height:1.15;color:#003876;border-radius:2.4mm;padding:.4mm 3.4mm .8mm}.etiq small{font-size:12pt;padding:0 2.4mm .4mm;border-radius:0 0 2mm 2mm;margin-top:-.4mm}
.bulle{position:absolute;background:#fff;border-radius:4mm;padding:2.6mm 5mm;font-size:14pt;z-index:3}.bulle b{color:#C41627}
.carte{position:absolute;overflow:hidden}.gros{font-size:40pt;font-weight:700;color:#003876;line-height:1}.gsens{font-size:20pt;margin:1mm 0 6mm}.fiche{border-collapse:collapse;width:100%;font-size:15pt}.fiche td{border-top:.4mm solid #B9A5DC;padding:3.4mm 1mm;vertical-align:top}.fiche td:first-child{color:#5B3A92;font-weight:600;width:33mm}
.enc{background:#fff;border-radius:4mm;padding:4mm 5mm;font-size:14pt}.aide{color:#44566B;font-size:12.5pt}.or{background:#FFC933}
.qs{display:grid;grid-template-columns:1fr 1fr;gap:3.4mm 5mm}.q{border:.6mm solid #BFE3F3;border-radius:4mm;padding:2.6mm 3mm;height:54mm}.q h3{font-size:13.5pt;display:flex;gap:2mm;align-items:center}.q h3 span,.n{background:#ED2939;color:#fff;border-radius:50%;width:8mm;height:8mm;flex:none;display:inline-block;text-align:center;line-height:7.6mm;font-size:14pt;font-weight:700}
.ch{display:grid;grid-template-columns:repeat(3,1fr);text-align:center}.ch>div{display:flex;flex-direction:column;align-items:center;justify-content:end;line-height:1.1}.ch i{width:9mm;height:9mm;border:.6mm solid #003876;border-radius:2mm;margin-top:1.2mm}.ch b{font-size:13pt}.past{width:14mm;height:14mm;border-radius:50%;margin-bottom:2mm}.chif{font-size:36pt;font-weight:700;color:#003876;line-height:1;margin-bottom:1mm}
.etapes{position:absolute;left:12mm;top:29mm;width:62mm;font-size:12pt;line-height:1.1;z-index:3;display:none}
.ets{display:grid;grid-template-columns:repeat(3,1fr);gap:3mm}.et{position:relative;background:#FFF6E3;border-radius:4mm;height:73mm;text-align:center}.et svg{margin:1mm auto 0}.et .n{position:absolute;left:2.5mm;top:2.5mm}.et b{font-size:15pt}.et p{font-size:12pt;margin:0}.cadre{border:.8mm dashed #7C93AB;border-radius:5mm;padding:4mm 5mm}.ligne{position:absolute;left:46mm;right:46mm;bottom:8mm;border-bottom:.6mm solid #003876}
.qz{display:flex;align-items:center;justify-content:center;text-align:center;background:#fff;border:1mm solid #003876;border-radius:6mm;font-size:15pt;font-weight:600;line-height:1.15;padding:2mm;z-index:2}.dep{background:#FFC933}.port{display:flex;align-items:center;gap:5mm;background:#fff;border-radius:5mm;padding:0 5mm}.port b{font-size:18pt;color:#003876}.port p{margin:0;font-size:13pt}
.ann{font-size:12.5pt;line-height:1.15}.ann b{color:#C41627;font-size:15pt}.pas{background:#EAF6FC;border-radius:5mm;padding:4mm;font-size:14pt}.pas p{margin-top:2mm}
.liste{display:grid;align-content:space-between}.liste>div{display:flex;gap:3mm;align-items:center}.liste small{display:block;line-height:1}.liste b{font-size:15pt;line-height:1.1}
.sol{display:inline-block;margin:0 2.4mm .6mm 0}.sol b{color:#C41627}.par{background:#EAF6FC;padding-right:42mm;font-size:12pt}.par p{line-height:1.25}.qr{position:absolute;right:6mm;top:17mm;width:31mm}.proch{background:#C41627;color:#fff;border-radius:5mm;padding:5mm 7mm}.proch h2,.proch .gros{color:#fff}.ours{font-size:9pt;line-height:1.3;color:#44566B}
.pied{position:absolute;bottom:5mm;z-index:4;background:#003876;color:#fff;width:10mm;height:9.4mm;border-radius:1.6mm 1.6mm 5mm 5mm;text-align:center;font-weight:700;font-size:12pt;line-height:8mm}'''
CSS = "@font-face{font-family:Lora;src:url(../polices/lora-carnet.ttf)}" + CSS + regles('.bd', '.dech', '.papier', '.rub', '.folio').replace('Lora,SS', 'Lora,Fredoka').replace('font-family:SS', 'font-family:Fredoka') + '''
.page{--fond:#FFFDF7;background:var(--fond)}.p3,.p11{--fond:#FDF3E3}.p6{--fond:#F4EEFB}.p7,.p8,.p12,.p13{--fond:#E8F4F7}.p15,.p2{--fond:#EFF7E4}
h1{margin:0;font-weight:700}.sous{text-align:left;color:#4A3208;top:39.6mm;line-height:1.15;font-size:14pt}.p4 .sous{right:auto;width:fit-content;top:37mm;background:#FBF1D8;border:.5mm solid #8E6216;border-radius:5mm;padding:1mm 4mm;box-shadow:.6mm 1mm 0 rgba(30,18,4,.3)}
.court .rub{top:2.6mm}.court .sous{top:27.5mm}
.bas{position:absolute;left:0;right:0;bottom:0;height:52mm;overflow:hidden}.bas .dech{bottom:auto;top:-.3mm;transform:rotate(180deg)}
h2,h3,.gros,.etiq b,.port b,.chif{color:#4A3208}.moien{font-family:Lora,Fredoka;color:#C41627}.pn{position:relative;background:none;width:11mm;height:11.4mm;display:flex;align-items:center;justify-content:center}.pn img{position:absolute;inset:0;width:100%;height:100%}.pn b{position:relative;font-family:Lora,Fredoka;line-height:1;margin-top:-.6mm;text-shadow:0 .3mm 0 rgba(0,0,0,.6)}
.enc,.q,.pas,.port,.qz,.par{background:#FFFDF5;border:.8mm solid #E0B74E;outline:.3mm solid #4A3208;border-radius:3.4mm;box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.2)}.or,.dep{background:linear-gradient(#FFF3CB,#FBDF94)}.et{background:#FFFDF5;border:.7mm solid #E0B74E;outline:.25mm solid #4A3208;border-radius:3.4mm}.n,.q h3 span{font-family:Lora,Fredoka}
.etiq b,.etiq small{background:#FBF1D8}.etiq b{border:.5mm solid #8E6216;font-family:Lora,Fredoka;box-shadow:.5mm .8mm 0 rgba(30,18,4,.35)}.cadre{border-color:#B08A3C;background:#FFFDF5}.bulle{border:.6mm solid #E0B74E;outline:.25mm solid #4A3208;box-shadow:.7mm 1.1mm 0 rgba(30,18,4,.3)}.fiche td{border-color:#E0B74E}.fiche td:first-child{color:#8E6216}
.proch{background:linear-gradient(#D9283A,#A81222);border:.8mm solid #E0B74E;outline:.3mm solid #4A3208}.p16 .ours{color:#E3DAC6}.p4 .folio,.p5 .folio,.p2 .folio{background:#FBF1D8;border-radius:7mm;padding:0 0 0 4mm}.p4 .folio{padding:0 4mm 0 0}.p9 .folio,.p10 .folio{bottom:2.2mm}.p7 .b>svg{border:1mm solid #E0B74E;outline:.3mm solid #4A3208}'''
CSS += CSS_CARTE + CSS_UNE + CSS_PAPIER + '''
.sous{color:#3A1A08}.court .rub{top:4.6mm;font-size:11pt}.p4 .sous{background:#FFFDF5;border:0;border-radius:0;box-shadow:none;top:38mm}
.enc,.q,.pas,.port,.qz,.par,.et{border:0;outline:0;border-radius:0;box-shadow:none;background:#fff}.page{--fond:#FFFDF7!important}.enc,.q,.pas,.et{background:var(--ton)}.port,.qz{background:#fff;border:.5mm solid var(--fil)}.enc.or,.or,.dep{background:var(--or)}.par{background:#FFFDF5}
.et svg,.q svg{border:0}.cadre{border:.6mm dashed #C41627;border-radius:0;background:#fff}.bulle{border:0;outline:0;border-radius:0;box-shadow:.5mm .8mm 0 rgba(16,32,42,.25)}.etiq b{border:0;border-radius:0;background:#FFFDF5;box-shadow:.4mm .7mm 0 rgba(16,32,42,.25)}.etiq small{border-radius:0;background:#FFFDF5}
.n,.q h3 span{border-radius:0;background:var(--acc)}.proch{background:var(--acc);border:0;outline:0;border-radius:0}.p7 .b>svg{border:0;outline:0}.fiche td{border-color:var(--fil)}.som{border-bottom:.3mm solid var(--fil)}.pn b{color:var(--acc);font-size:21pt;text-shadow:none;margin:0}.pn{justify-content:flex-start}
h2,h3,.gros,.etiq b,.port b,.chif{color:#3A1A08}.p16 .ours,.leg,.leg p>b:first-child,.ours>h2:first-child{color:var(--ptx)!important}.p4 .folio,.p5 .folio,.p2 .folio{background:#FFFDF5;border-radius:0}.etapes b{border-radius:0!important;background:var(--acc)!important}.aide{color:#5A4B33}
'''
CSS += regles('.app', '.tel', '.defi', '.match', '.inst').replace('font-family:SS', 'font-family:Fredoka') + '''
.lb{color:#C41627}.p16 .clair{background:#FFFDF5}.p16 .b.defi>h2:first-child{position:absolute;left:5mm;top:-4mm;margin:0;background:var(--acc);color:#FFF8E6;font-size:12.6pt;padding:1mm 4mm 1.2mm}.p16 .defi{padding:7mm 5mm 3mm;font-size:12.4pt;line-height:1.28}.p16 .defi .pt{font-size:10.8pt;line-height:1.25;margin:0}.p16 .inst svg{width:30mm;height:30mm}.p16 .inst{padding-top:0;margin-bottom:1.6mm}.p16 .match strong{font-size:31pt}
.p16 .chp{font-size:13pt}.p16 .app .finp{bottom:49.5mm;font-size:11.6pt}.photo{border-radius:0 4mm 4mm 4mm;overflow:hidden;width:62mm;height:31mm}.p16 .tel .fil{padding-top:3mm}
.jeub{background:#FFFDF5;padding:4mm 5mm;display:flex;align-items:center}.jeu{display:flex;align-items:center;gap:5mm;width:100%}.jeu p{margin:0;flex:1;font-size:12.6pt;line-height:1.25}.jeu>div{display:flex;align-items:center;gap:2mm}.jeu span b{display:block;font-size:16pt;line-height:1.1;white-space:nowrap}.jeu i{display:inline-block;width:5mm;height:6mm;border:.5mm solid #C41627;margin:0 .5mm -1mm;background:#fff}.jeu small{display:block}
.p14 .pas{padding:3mm 4mm;font-size:12.4pt}.p14 .pas p{margin-top:1mm;line-height:1.22}.solk{font-size:12.2pt;line-height:1.28}.solk h2{font-size:17pt}.solk p{margin-bottom:1.4mm}'''
CSS = CSS.replace('width:62mm;font-size:12pt;line-height:1.1;z-index:3;display:none', 'width:186mm;font-size:12.5pt;line-height:1.1;z-index:3;display:flex;justify-content:space-between') + '.etapes span{display:flex;align-items:center;gap:1.6mm;max-width:60mm}.etapes b{background:#C4560A;color:#fff;border-radius:50%;width:7mm;height:7mm;line-height:6.8mm;text-align:center;flex:none}'
corps = ''
for i, p in enumerate(pages, 1):
    corps += f'<section class="page p{i}{" couv" if i == 1 else ""}">' + p.replace('@D@', LIEUX.get(i, '') + '_commun') + (folio(i, 'Wuertschatz · n° 1', '') if 1 < i < 16 else '') + '</section>'
corps = re.sub(r' ([?!:;»])', '\u00a0\\1', corps).replace('« ', '«\u00a0')
assert len(pages) == 16 and '—' not in corps and '–' not in corps
(ICI / 'index.html').write_text(f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Wuertschatz n° 1</title><link rel="stylesheet" href="../../docs/assets/fredoka-embed.css"><style>{CSS}:root{{{PALETTES['n01']}}}</style></head><body>{corps}</body></html>')
print('16 pages')
