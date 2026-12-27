#!/usr/bin/env python3
"""Numéro 2 du magazine pour enfants, « Iessen! » (février 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py n02

Toutes les phrases luxembourgeoises viennent du LOD, au mot près (décision de Medhi) : le contrôle de la fin arrête la fabrication sinon.
Les solutions sortent des mêmes données que les jeux, jamais recopiées. Les aliments sont dessinés dans magazine/manger.py."""
import sys, re, random, math, json
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from commun import *
from une import couverture, sol, ouverture, CSS_UNE, CSS_PAPIER, PALETTES, decoupe
from adultes import regles, lod, decor, bandeau, folio, dechire, promo, pp, DAME, LOD, TRAD, trouve, article
from personnages import pose, fil, plat
from fete import groupe, rond, gateau, gerbe, etoile
import manger as A
NOM = 'Wuertschatz · n° 2'
GESTE = {3: 'Cherche', 4: 'Apprends', 6: 'Collectionne', 7: 'Compare', 8: 'Compte', 9: 'Découpe', 10: 'Découpe', 11: 'Dessine', 12: 'Cuisine', 13: 'Sors', 14: 'Lis', 15: 'Écris'}
LIEUX = {3: 'ourdall_commun', 6: 'baerdref_commun', 7: 'fouer_commun', 8: 'stad_commun', 9: 'fouer_commun', 10: 'fouer_commun', 11: 'esch_sauer_commun', 12: 'pafendall_commun', 13: 'veianen_commun', 14: 'conzefenn_commun', 15: 'gelle_fra_commun'}
SUJETS = {3: ('crayon', '#0E5C73', 25), 7: ('loupe', '#C41627', 25), 8: ('crayon', '#C41627', 25), 11: ('crayon', '#0E5C73', 25), 13: ('calendrier', '#C41627', 23), 14: ('livre', '#C41627', 25), 15: ('crayon', '#0E5C73', 25)}
ROUGEF, BLEU, BOIS, NAPPE = '#C41627', '#1F7FC4', '#A56B3C', '#F7F2E6'
maj = lambda p, fin='.': p[0].upper() + p[1:] + ('' if p[-1] in '!?' else fin)
def ph(p, fin='.'):
    """Une phrase du LOD, avec sa majuscule et son point."""
    return f'<b class="lb">{maj(lod(p), fin)}</b>'
def tete(titre, sous, c=None):
    """L'ouverture d'une page, comme la une. Pages 9 et 10, plus basse : le contenu commence tôt."""
    n = len(pages) + 1; court = n in (9, 10)
    return (f'<div class="{"court" if court else "ouv"}">' + ('' if n == 4 else bandeau(27 if court else 39, pos='50% 60%')) + ouverture(GESTE[n], titre, SUJETS.get(n, ''), court=court)
            + (f'<div class="sous">{sous}</div>' if sous else '') + '</div>')
trait = lambda d, w=.7, c=ENCRE: f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linejoin="round" stroke-linecap="round"/>'
ombre_ = lambda x, y, r: f'<ellipse cx="{x}" cy="{y}" rx="{r}" ry="{r*.1:.1f}" fill="#3A1A08" opacity=".2"/>'

# ---------- les mots : mot, sens, dessin(x, y, taille) centré. Mots, genres et sens vérifiés dans le dictionnaire ----------
MOTS = {'Brout': ('pain', A.pain), 'Mëllech': ('lait', A.lait), 'Kéis': ('fromage', A.fromage), 'Ee': ('œuf', A.oeuf), 'Gebeess': ('confiture', A.confiture), 'Schockela': ('chocolat', A.chocolat),
        'Zopp': ('soupe', A.soupe), 'Paangech': ('crêpe', A.crepes), 'Apel': ('pomme', A.pomme), 'Fësch': ('poisson', lambda x, y, t: m('poisson', x, y, t, '#E5832F')), 'Pizza': ('pizza', A.pizza), 'Kuch': ('gâteau', gateau),
        'Muert': ('carotte', A.carotte), 'Tomat': ('tomate', A.tomate), 'Banann': ('banane', A.banane), 'Äerdbier': ('fraise', A.fraise), 'Zitroun': ('citron', A.citron), 'Miel': ('farine', A.farine), 'Zocker': ('sucre', A.sucre),
        'Salz': ('sel', A.sel), 'Botter': ('beurre', A.beurre), 'Schossel': ('saladier', lambda x, y, t: A.soupe(x, y, t, c='#F3E3C3', vapeur=False)), 'Läffel': ('cuillère', A.cuillere), 'Glas': ('verre', A.verre), 'Hunneg': ('miel', None)}
for w, (f, _) in MOTS.items(): assert w == 'Ee' or f in (trouve(TRAD, w) or ''), (w, trouve(TRAD, w))
assert lod('ech hunn eng hallef Dosen Eeër kaaft')      # un œuf : « Ee », sans traduction dans nos données, au pluriel « Eeër »
def vig(w, st, vb='-56 -56 112 112'): return svg(vb, MOTS[w][1](0, 0, 100), st)
pages = []

# 1 couverture : la grande marmite sur la place, le chien et le chat attendent
def nappe(x0, x1, y0, y1, c=ROUGEF):
    """Une table et sa nappe à carreaux, vue de face."""
    n = int((x1 - x0) / 9); o = pose(f'M{x0} {y0}H{x1}V{y1-5}' + ''.join(f'q-{(x1-x0)/n/2:.2f} 10-{(x1-x0)/n:.2f} 0' for _ in range(n)) + 'Z', '#FFFDF5')
    o += ''.join(f'<path d="M{x0+(x1-x0)/n*(i+.5):.2f} {y0}V{y1-2.500}" stroke="{c}" stroke-width="{(x1-x0)/n*.42:.2f}" opacity=".5"/>' for i in range(n))
    o += ''.join(f'<path d="M{x0} {y}H{x1}" stroke="{c}" stroke-width="3.6" opacity=".5"/>' for y in [y0 + 6 + 9 * k for k in range(int((y1 - y0 - 8) / 9))])
    return o + pose(f'M{x0-3} {y0-3}H{x1+3}V{y0+1.5}H{x0-3}Z', BOIS)
c1 = sol(105, 292, 104, 5) + nappe(17, 193, 235, 288) + sol(105, 232, 50, 2.4)
c1 += A.marmite(105, 187, 102) + A.pain(43, 217, 44) + A.fromage(165, 218, 40) + A.pomme(142, 227, 17) + A.tomate(68, 227, 16) + A.carotte(182, 226, 28, r=84) + A.oeuf(24, 226, 14)
c1 += sol(40, 291, 21) + m('chat', 40, 272, 42) + sol(166, 292, 26) + m('chien', 166, 268, 54, inv=True)
pages.append(couverture(('#FFC72E', '#C41627', '#3A1A08'), 'Enfants', 'Le magazine pour jouer en luxembourgeois', 'N° 2 · Février 2027 · Mensuel · Gratuit', 'Iessen!', ['Un masque de carnaval à découper', 'La recette des crêpes en images', 'Le calendrier de tes sorties'], 'stad_haut', 0, c1))

# 2 bienvenue et sommaire
SOM = [(3, 'Le labyrinthe de la soupe', 'crayon', CIEL), (4, 'À table !', 'oeil', SAPIN), (6, 'La carte du numéro', 'oeil', VIOLET), (7, 'Les sept différences', 'oeil', ROUGE), (8, 'Compte au marché', 'crayon', SAPIN),
       (9, 'Le masque à découper', 'ciseaux', ORANGE), (11, 'Dessine une glace', 'crayon', BRUN), (12, 'La recette des crêpes', 'oeil', NUIT), (13, 'À ne pas manquer', 'cartes', ROUGE), (14, 'Jo ou Nee ? Et les solutions', 'crayon', SAPIN), (15, 'Les mots croisés en images', 'crayon', CIEL), (16, 'Pour les parents, et un jeu pour toi', 'oeil', GRIS)]
PIC = dict(crayon='<path d="M4 20L6 14L17 3L21 7L10 18Z M6 14L10 18" fill="none"/>', oeil='<path d="M2 12Q12 2 22 12Q12 22 2 12Z" fill="none"/><circle cx="12" cy="12" r="3.4"/>',
           ciseaux='<circle cx="6" cy="18" r="3" fill="none"/><circle cx="18" cy="18" r="3" fill="none"/><path d="M8 16L17 3M16 16L7 3" fill="none"/>', cartes='<rect x="3" y="5" width="18" height="16" rx="1.6" fill="none"/><path d="M3 10H21M8 2V7M16 2V7" fill="none"/>')
lig = ''.join(f'<div class="som"><span class="pn"><b>{p}</b></span><span>{t}</span><svg viewBox="0 0 24 24" class="pic" style="color:{k}">{PIC[i]}</svg></div>' for p, t, i, k in SOM)
c = sol(36, 285, 17, 2) + A.panier(36, 272, 27) + sol(66, 286, 7, 1.4) + A.pomme(66, 280.5, 12) + sol(92, 286, 14, 2) + m('chat', 92, 275, 26) + sol(128, 288, 17, 2) + m('chien', 128, 273, 33, inv=True)
pages.append('<div class="bas">' + decor('stad_commun', 'width:100%;height:100%;display:block', '50% 88%') + dechire() + '</div>' + plein(c) + f'''<div class="moien">Moien !</div>
{boite(12, 43, 186, 36, f"<p>Ce mois-ci, on parle de tout ce qui se mange ! <b class='mt'>Iessen</b>, c'est à la fois « manger » et « le repas ».</p><p>Février, c'est aussi le carnaval, <b class='mt'>d'Fuesent</b>. Prends un crayon, des feutres et des ciseaux. {ph('ech wënschen Iech e gudden Appetit!')} Bon appétit !</p>", 'texte', 'font-size:15pt')}
{boite(12, 84, 186, 162, '<h2>Dans ce numéro</h2>' + lig, 'somb')}''')

# 3 le labyrinthe : les lettres du bon chemin, dans l'ordre, font le début d'une phrase du LOD
PHRASE3, SENS3 = "iess deng Zopp, ier se kal ass!", "Mange ta soupe avant qu'elle ne soit froide !"
NC, NL, U = 11, 12, 13
CLE = re.sub(r'\W', '', lod(PHRASE3).split(',')[0]).upper(); assert CLE == 'IESSDENGZOPP'
def labyrinthe():
    for g in range(1, 4000):
        r = random.Random(g); ouv = {}; pile = [(0, 0)]; vus = {(0, 0)}
        while pile:
            x, y = pile[-1]; v = [(x+a, y+b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x+a < NC and 0 <= y+b < NL and (x+a, y+b) not in vus]
            if not v: pile.pop(); continue
            q = r.choice(v); vus.add(q); pile.append(q); ouv.setdefault((x, y), set()).add(q); ouv.setdefault(q, set()).add((x, y))
        prec = {(0, 0): None}; f = [(0, 0)]
        for s in f:
            for q in ouv[s]:
                if q not in prec: prec[q] = s; f.append(q)
        ch = [(NC-1, NL-1)]
        while prec[ch[-1]]: ch.append(prec[ch[-1]])
        ch = ch[::-1]
        if 46 <= len(ch) <= 60: return ouv, ch, r
OUV, CHEMIN, r3 = labyrinthe()
pas = (len(CHEMIN) - 3) / 12; LETTRES = {CHEMIN[1 + int(pas * (i + .5))]: l for i, l in enumerate(CLE)}; assert len(LETTRES) == 12
hors = [(x, y) for x in range(NC) for y in range(NL) if (x, y) not in CHEMIN]; r3.shuffle(hors); LEURRES = {}
for q in hors:
    if len(LEURRES) < 11 and all(abs(q[0]-a) + abs(q[1]-b) > 1 for a, b in LEURRES): LEURRES[q] = 'AKTMRLUBHWF'[len(LEURRES)]
assert ''.join(LETTRES[q] for q in CHEMIN if q in LETTRES) == CLE and not set(LEURRES) & set(CHEMIN)
def laby(sol=False):
    o = f'<rect width="{NC*U}" height="{NL*U}" fill="#fff"/>'
    if sol: o += '<path d="M' + 'L'.join(f'{(x+.5)*U} {(y+.5)*U}' for x, y in CHEMIN) + f'" fill="none" stroke="#F0A53A" stroke-width="6" stroke-linejoin="round"/>'
    d = f'M{U} 0H{NC*U}V{(NL-1)*U}M{NC*U} {NL*U}H0V{U}M0 0V0'
    for x in range(NC):
        for y in range(NL):
            if x < NC-1 and (x+1, y) not in OUV[(x, y)]: d += f'M{(x+1)*U} {y*U}v{U}'
            if y < NL-1 and (x, y+1) not in OUV[(x, y)]: d += f'M{x*U} {(y+1)*U}h{U}'
    o += trait(d + f'M0 0H{U}M{NC*U} {(NL-1)*U}V{NL*U}', 1.5, '#3A1A08') + f'<path d="M0 1.5V{U-1.5}M{NC*U} {(NL-1)*U+1.5}V{NL*U-1.5}" stroke="#fff" stroke-width="2.4"/>'
    if not sol: o += ''.join(f'<circle cx="{(x+.5)*U}" cy="{(y+.5)*U}" r="4.4" fill="#FFE08A"/><text x="{(x+.5)*U}" y="{(y+.5)*U+2.3}" text-anchor="middle" font-size="6.6" font-weight="700" fill="{ENCRE}">{l}</text>' for (x, y), l in {**LETTRES, **LEURRES}.items())
    return o
rep = ''.join('<div class="mot">' + '<i></i>' * len(w) + '</div>' for w in PHRASE3.split(',')[0].split())
pages.append(tete('Le labyrinthe de la soupe', 'Mène la cuillère au bol. Note les lettres que tu croises en chemin.', CIEL)
    + plein(A.cuillere(24, 57, 27, r=70) + A.soupe(187, 198, 24)) + boite(33.5, 50, 143, 156, svg(f'-1 -1 {NC*U+2} {NL*U+2}', laby(), 'width:143mm;height:156mm'))
    + boite(12, 214, 186, 22, rep, 'rep3') + boite(12, 243, 186, 34, f'<h3>Tu as trouvé ?</h3><p style="margin:0">Voici la phrase entière : lis-la à voix haute, même si tu n\'aimes pas la soupe !<br>« <b class="rouge">…, ier se kal ass!</b> » {SENS3}</p>', 'enc'))

# 4-5 imagier, une seule cuisine sur deux pages, quatorze mots
c = f'<rect x="-1" y="-1" width="422" height="299" fill="#FCE3A6"/>' + ''.join(f'<path d="M{x} 0V262" stroke="#F6D07C" stroke-width="7"/>' for x in range(8, 420, 22))
c += f'<rect x="-1" y="258" width="422" height="41" fill="#D9A066"/>' + ''.join(f'<path d="M{x} 262L{x-14} 298" stroke="#B97F48" stroke-width=".8"/>' for x in range(0, 460, 26)) + f'<rect x="-1" y="257" width="422" height="4.5" fill="#8A5A34"/>'
c += f'<g transform="translate(136 54)">' + pose('M-4-4H66V76H-4Z', '#8A5A34') + f'<svg x="0" y="0" width="62" height="72" viewBox="0 0 62 72"><rect width="62" height="72" fill="#9BDCF5"/>' + soleil(47, 15, 6) + nuage(18, 20, .6) + colline(46, 3, '#8CC56A', 62, 72, 1) + chateau(24, 34, .3) + colline(58, 2, '#5DA83F', 62, 72, 3) + arbre(12, 66, .7) + arbre(50, 67, .55) + '</svg>' + pose('M29 0H33V72H29ZM0 34H62V38H0Z', '#8A5A34') + '</g>' + pose('M127 129H207V135H127Z', '#A56B3C')
def etagere(x0, x1, y): return pose(f'M{x0+8} {y+4}V{y+13}L{x0+17} {y+4}ZM{x1-8} {y+4}V{y+13}L{x1-17} {y+4}Z', '#6B4326') + pose(f'M{x0} {y}H{x1}V{y+4.5}H{x0}Z', BOIS)
c += etagere(12, 122, 108) + etagere(222, 408, 108) + A.pain(40, 95.5, 40) + A.lait(94, 88, 42)
c += A.fromage(248, 95.2, 40) + A.oeuf(292, 94, 32) + A.confiture(334, 89.6, 40) + A.chocolat(382, 88.8, 40)
c += nappe(26, 394, 196, 244, BLEU) + ''.join(pose(f'M{x} 246H{x+7}V284H{x}Z', '#8A5A34') for x in (34, 379))
c += ombre_(52, 192.6, 18) + A.soupe(52, 172, 46) + ombre_(112, 192.6, 22) + A.crepes(112, 178, 44) + ombre_(172, 192.6, 15) + A.pomme(172, 177, 34)
plat_ = lambda x, r=26: pose(rond(x, 190, r, 3.6), '#fff')
c += ombre_(250, 194, 27) + plat_(250) + MOTS['Fësch'][1](250, 179, 48) + ombre_(312, 194, 26) + plat_(312, 25) + A.pizza(312, 175, 40, r=-90) + ombre_(368, 193, 21) + gateau(368, 176, 42)
c += ombre_(96, 283, 20) + ombre_(162, 285, 20) + A.carotte(150, 254, 24, r=-16) + A.carotte(162, 251, 25) + A.carotte(174, 254, 24, r=16) + A.panier(162, 268, 36) + ombre_(264, 285, 20) + A.tomate(254, 253, 15) + A.tomate(272, 253, 15) + A.tomate(263, 249, 15) + A.panier(264, 268, 36) + m('chat', 96, 264, 40) + ombre_(330, 283, 22) + m('chien', 330, 262, 44)
# mot : milieu de l'étiquette, haut de l'étiquette
POS = dict(Brout=(40, 114), Mëllech=(94, 114), Kéis=(248, 114), Ee=(292, 114), Gebeess=(334, 114), Schockela=(382, 114), Zopp=(52, 203), Paangech=(112, 203), Apel=(172, 203), Fësch=(250, 203), Pizza=(312, 203), Kuch=(368, 203), Muert=(162, 262), Tomat=(264, 262))
et = {4: '', 5: ''}
for w, (x, y) in POS.items():
    p, xx = (4, x) if x < 210 else (5, x - 210)
    et[p] += f'<div class="etiq" style="left:{xx-26}mm;top:{y}mm"><b>{article(w)}</b><small>{MOTS[w][0]}</small></div>'
pages.append(plein(c, '0 0 210 297') + tete('À table !', 'Montre un dessin et dis son nom à voix haute.', SAPIN) + et[4])
pages.append('<i data-titre="À table, suite" hidden=""></i>' + plein(c, '210 0 210 297') + et[5] + f'<div class="bulle" style="left:12mm;top:12mm;width:134mm"><b>À toi !</b> Qu\'est-ce que tu manges le matin ? Et quel est ton mot préféré ?</div>'
             + f'<div class="bulle" style="left:64mm;top:40mm;width:134mm;font-size:13.5pt;line-height:1.25">{ph("dir kënnt iech usetzen, d\'Iesse steet um Dësch!")}<br>Vous pouvez vous asseoir, le repas est sur la table !</div>')

# 6 la carte
carte_du_numero('Toastbrout', 'pain de mie', 'crossword', {3: 1})
def nb(n, w): return f'<span class="chif">{n}</span><b class="mt">{w}</b><small>{ {1:"un",2:"deux",3:"trois"}[n]}</small>'
NB = [nb(1, 'eent'), nb(2, 'zwee'), nb(3, 'dräi')]; assert 'toastbrout'.count('t') == 3 and len('Toastbrout') == 10
pages.append('<div class="ouv">' + bandeau(104, pos='0% 55%') + ouverture(GESTE[6], 'La carte du numéro', '') + '</div>' + carte_lue('toastbrout', 134, 40, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(118, [('Le nombre : 10', 'Compte les lettres !'), ('La scène', 'Bäerdref.'), ('Le mot', 'Lis-le fort !'), ('Le jeu', 'Kräizwuert.'), ('Trois étoiles', 'Elle est rare.')])
 + boite(12, 134, 120, 68, """<h3>Derrière le pain, un vrai lieu</h3><p style="margin-bottom:2mm">Bäerdref, c'est Berdorf en luxembourgeois. Autour du village, on se promène entre de grands rochers.</p><p style="margin-bottom:2mm">Au Moyen Âge, des hommes creusaient ces rochers pour faire des meules : de grosses pierres rondes. Au moulin, les meules écrasent le grain. Cela donne la farine, et avec la farine, on fait le pain !</p><p style="margin:0"><b>Cherche sur la carte</b> le grand trou dans la roche.</p>""", 'enc or', 'font-size:13pt;line-height:1.26')
 + boite(138, 134, 60, 68, '<h3>Trois repères</h3>' + reperes_lieu([('10 lettres', "Le mot est long !"), ('1979', 'Une carrière devient une salle de concert.'), ('27 février', 'Bal à Berdorf : va page 13 !')], '#C41627'), 'enc')
 + boite(12, 206, 120, 33, '<p style="margin-bottom:0"><b>Combien de « t » y a-t-il dans le mot Toastbrout ?</b></p><div class="ch lant">' + ''.join(f'<div>{x}<i></i></div>' for x in NB) + '</div>')
 + boite(138, 206, 60, 33, f"""<div class="gros" style="font-size:20pt">d'Toastbrout</div><div class="gsens" style="margin:0 0 1mm;font-size:13pt;line-height:1.1">le pain de mie</div><p style="margin:0;font-size:11pt;line-height:1.16">{ph("ech iesse mueres en Toast mat Botter a Gebeess")}<br>Le matin, je mange un toast au beurre et à la confiture.</p>""")
 + boite(12, 242, 116, 38, flashcode('n02', 'Toastbrout') + "<h3>Prends la carte !</h3><p style='margin:0 0 1.4mm'>Dans l'application, ouvre ton carnet, touche <b>Recevoir</b> et vise ce code.</p><p style='margin:0'>Ou gagne-la en jouant à <b>Kräizwuert</b>.</p>", 'enc', 'font-size:12.2pt;line-height:1.22')
 + boite(134, 246, 64, 34, '<h3>Dessine ta tartine</h3>', 'cadre'))

# 7 les sept différences : la même scène deux fois, sept choses en moins ou échangées dans la seconde
DIFF = [("l'oiseau", 'oiseau'), ('la fenêtre de la maison', 'fenetre'), ('le ballon', 'ballon'), ('la banane', 'banane'), ('le pain', 'pain'), ('le chat', 'chat'), ('le nuage', 'nuage')]
def marche(alt=False):
    v = lambda k: not alt
    o = '<rect width="186" height="108" fill="#9BDCF5"/>' + soleil(166, 15, 6.5) + (nuage(118, 17, .8) if v('nuage') else '') + (m('hirondelle', 84, 15, 13) if v('oiseau') else '')
    o += colline(46, 3, '#A4D65E', 188, 108, 1) + chateau(1, 32, .3) + colline(58, 2, '#6CBF4B', 188, 108, 3)
    o += maison(158, 66, .95) + ('' if v('fenetre') else '<rect x="143.400" y="46.400" width="9" height="9.200" fill="#FFE3A8"/>') + arbre(132, 65, .8)
    o += '<rect y="76" width="186" height="32" fill="#E9D3A6"/>' + ''.join(f'<path d="M{x} 76L{x-8} 108" stroke="#CDB07C" stroke-width=".6"/>' for x in range(4, 200, 15))
    # l'étal : montants, toile, planche, marchandises
    o += pose('M34 40H37V92H34ZM116 40H119V92H116Z', '#8A5A34') + ''.join(pose(f'M{28+i*12} 28H{40+i*12}V39Q{34+i*12} 45 {28+i*12} 39Z', ROUGEF if i % 2 == 0 else '#fff', .2) for i in range(8))
    o += pose('M30 70H123V75H30Z', '#A56B3C') + pose('M33 75H120V96H33Z', '#C98B52') + ''.join(trait(f'M33 {y}H120', .5, '#94602F') for y in (82, 89))
    o += A.tomate(43, 64, 12) + A.tomate(53, 64, 12) + (A.banane(66, 63.5, 15) if v('banane') else A.citron(66, 65, 13)) + (A.pain(82, 65.6, 17) if v('pain') else A.fromage(82, 65.6, 15)) + A.salade(98, 64.4, 13) + A.carotte(112, 65.500, 16, r=80)
    o += ombre_(18, 100, 10) + (m('chat', 18, 92, 19) if v('chat') else m('lapin', 18, 93, 16)) + ombre_(146, 101, 12) + m('chien', 146, 91, 23) + ombre_(172, 101, 8) + A.panier(172, 94, 15) + A.pomme(172, 84.5, 7)
    if v('ballon'): o += trait('M140 44Q138 54 141 62', .4, '#5A3A22') + m('ballons', 140, 34, 17, ROUGE)
    return o
assert len(DIFF) == 7 and marche() != marche(True)
pages.append(tete('Les sept différences', "Sept choses ont changé dans la deuxième image. Entoure-les !", ROUGE) + ''.join(boite(12, y, 186, 108, svg('0 0 186 108', marche(a), 'width:186mm;height:108mm')) + f'<span class="lt" style="left:12mm;top:{y}mm">{l}</span>' for y, a, l in ((49, False, 'A'), (163, True, 'B'))))

# 8 compter : un grand étal, six sortes ; les réponses sont les nombres de l'étal
COMPTE = [('Apel', 'Äppel', 'pommes', 7), ('Banann', 'Banannen', 'bananes', 5), ('Muert', 'Muerten', 'carottes', 8), ('Ee', 'Eeër', 'œufs', 6), ('Zitroun', None, 'citrons', 4), ('Äerdbier', None, 'fraises', 10)]
NOMS = ['eent', 'zwee', 'dräi', 'véier', 'fënnef', 'sechs', 'siwen', 'aacht', 'néng', 'zéng']; FR10 = 'un deux trois quatre cinq six sept huit neuf dix'.split()
for w, f in zip(NOMS, FR10): assert f in trouve(TRAD, w), w
r8 = random.Random(8); sac = [w for w, _, _, n in COMPTE for _ in range(n)]; assert len(sac) == 40
while True:
    r8.shuffle(sac)
    if all(sac[i] != sac[i+1] for i in range(39) if i % 8 != 7) and all(sac[i] != sac[i+8] for i in range(32)): break
et8 = '<rect width="186" height="126" fill="#C98B52"/>'
for l in range(5): et8 += pose(f'M2 {2+l*24.6}H184V{24.4+l*24.6}H2Z', '#F3DDB4') + f'<path d="M2 {2+l*24.600}H184V{5+l*24.6}H2Z" fill="#8A5A34" opacity=".25"/>'
for i, w in enumerate(sac): et8 += MOTS[w][1](14 + i % 8 * 22.6 + r8.uniform(-1.2, 1.2), 13.6 + i // 8 * 24.6, 16.5)
bq = ''.join(f'<span><b class="chn">{i}</b><b class="mt">{w}</b></span>' for i, w in enumerate(NOMS, 1))
q8 = ''.join(f'<div>{vig(w, "width:19mm;height:19mm")}<p>Combien de {f} ?<i></i></p></div>' for w, _, f, _ in COMPTE)
pages.append(tete('Compte au marché', 'Compte chaque sorte, puis écris le nombre en luxembourgeois.', SAPIN) + boite(12, 49, 186, 126, svg('0 0 186 126', et8, 'width:186mm;height:126mm'))
    + boite(12, 181, 186, 24, bq, 'enc bq') + boite(12, 211, 186, 66, q8, 'q8'))

# 9-10 le masque : une tomate à colorier d'un côté, une tomate toute prête de l'autre. Le contour est symétrique : les deux faces tombent juste
XM, YM = 105, 143
CORPS = 'M0-52C-30-70-84-60-87-8C-90 44-52 78 0 78S90 44 87-8C84-60 30-70 0-52Z'
OEIL = lambda s: f'M{s*31-18} -8A18 13 0 1 1 {s*31+18} -8A18 13 0 1 1 {s*31-18} -8Z'
BOUCHE = 'M-24 36Q0 48 24 36Q20 58 0 58T-24 36Z'
TROUS = [OEIL(-1), OEIL(1), BOUCHE] + [rond(s * 80, -4, 2.2) for s in (-1, 1)]
FEUILLES = 'M0-50L-34-72L-15-76L-22-98L0-84L22-98L15-76L34-72Z'
g9 = f'<g transform="translate({XM} {YM})">' + ''.join(f'<path d="{d}" fill="#fff" stroke="{ENCRE}" stroke-width="1" stroke-linejoin="round"/>' for d in (CORPS, FEUILLES))
g9 += trait('M0-54V-80M-8-62L-20-70M8-62L20-70', .6) + trait('M-72-30Q-66-46-50-50M-77-14Q-77-20-75-24', .8) + ''.join(trait(rond(s * 58, 26, 11), .7) + trait(f'M{s*58-5} 26H{s*58+5}M{s*58} 21V31', .5) for s in (-1, 1)) + trait('M-46-28Q-31-36-16-28M16-28Q31-36 46-28', 1)
g9 += ''.join(f'<path d="{d}" fill="#EDEDED" stroke="{ENCRE}" stroke-width=".8" stroke-dasharray="2.4 1.6"/>' for d in TROUS) + '</g>'
VAMP = "fir d'Fuesent verkleeden ech mech als Vampir"
pages.append(tete('Le masque de carnaval', '', ORANGE) + "<div class='etapes'><span><b>1</b>Colorie la tomate</span><span><b>2</b>Découpe le contour</span><span><b>3</b>Un adulte ouvre les trous gris</span><span><b>4</b>Passe un élastique dans les deux petits trous</span></div>" + plein(g9)
    + boite(12, 232, 186, 38, f'<h3>Tu te déguises en quoi ?</h3><p style="margin:0">{ph("fir op de Fuesbal verkleeden ech mech gär als Banann")} Pour aller au bal de carnaval, j\'aime bien me déguiser en banane.<br>{ph(VAMP)} Pour le carnaval, je me déguise en vampire.</p>', 'enc', 'font-size:12.6pt;line-height:1.28'))
g10 = f'<g transform="translate({XM} {YM})">' + ''.join(f'<path d="{d}" fill="{k}" stroke="{k}" stroke-width="1.8" stroke-linejoin="round"/>' for d, k in ((CORPS, '#E5432F'), (FEUILLES, '#2F8F4E')))
g10 += plat('M0 77C50 77 86 44 86-8C86-22 82-34 74-42C82-4 62 60 0 77Z', '#B92A1B', .6) + plat('M-74-24Q-68-44-50-50Q-62-34-65-12Q-74-12-74-24Z', '#fff', .5) + ''.join(plat(rond(s * 58, 26, 12), '#FF8A70', .75) for s in (-1, 1)) + trait('M-46-28Q-31-36-16-28M16-28Q31-36 46-28', 1.6, '#7E1A10') + trait('M0-54V-80M-8-62L-20-70M8-62L20-70', .9, '#1C5E33')
g10 += ''.join(f'<path d="{d}" fill="#fff" stroke="#7E1A10" stroke-width=".9"/>' for d in TROUS) + '</g>'
pages.append(tete('Et au dos, une tomate bien mûre', 'Tu préfères ne pas colorier ? Mets ton masque de ce côté.', NUIT) + plein(g10)
    + boite(12, 232, 186, 38, f'<h3>Au bal de carnaval</h3><p style="margin:0">{ph("du has um Fuesbal en drolege Kostüm un!")} Tu avais un drôle de costume au bal !<br>{ph("um Fuesbal hunn zwou Bananne matenee gedanzt")} Au bal, deux bananes ont dansé ensemble.</p>', 'enc', 'font-size:12.6pt;line-height:1.28'))

# 11 dessin pas à pas : une glace à trois boules
ET = [('de Cornet', 'le cornet', 'Un triangle, pointe en bas.', '<path d="M31 54H69L50 97Z"/>'), ("d'Linnen", 'les lignes', 'Des traits qui se croisent.', '<path d="M39 54L56.500 82M50 54L61 72M61 54L43.5 82M50 54L39 72"/>'),
      ('de Schockela', 'le chocolat', 'Une première boule.', '<path d="M31 54C22 40 32 27 43 31C50 34 53 44 50 54Z"/>'), ("d'Vanill", 'la vanille', 'Une deuxième boule, à côté.', '<path d="M69 54C78 40 68 27 57 31C50 34 47 44 50 54Z"/>'),
      ("d'Äerdbier", 'la fraise', 'Une troisième boule, dessus.', '<path d="M36 30.500C32 16 41 9 50 9S68 16 64 30.5Q57 27 50 36.500Q43 27 36 30.5Z"/>'), ("d'Kiischt", 'la cerise', 'Tout en haut, avec sa queue.', '<circle cx="50" cy="5" r="4.4"/><path d="M50 .6Q52-6 59-7"/>')]
for a, f in (('Cornet', 'cornet'), ('Linn', 'ligne'), ('Schockela', 'chocolat'), ('Vanill', 'vanille'), ('Äerdbier', 'fraise'), ('Kiischt', 'cerise')): assert f in trouve(TRAD, a)
def trace(s, c): return f'<g fill="none" stroke="{c}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">{s}</g>'
blocs = ''
for i, (w, f, cons, _) in enumerate(ET):
    dess = ''.join(trace(ET[k][3], ENCRE) for k in range(i)) + trace(ET[i][3], ROUGE)
    blocs += f'<div class="et"><span class="n">{i+1}</span>{svg("0 -10 100 110", dess, "width:48mm;height:53mm")}<div><b class="mt">{w}</b> <small>{f}</small><p>{cons}</p></div></div>'
COULG = ['#E2A455', None, '#8A4B2A', '#FFF0C4', '#F48FA8', '#D3182F']
fini = '<rect x="0" y="-12" width="100" height="112" fill="#9BDCF5"/>' + ''.join(e[3].replace('/>', f' fill="{k}"/>', 1) for e, k in zip(ET, COULG) if k) + ''.join(trace(e[3], ENCRE) for e in ET)
pages.append(tete('Dessine une glace', "Les nouveaux traits sont en rouge. Commence au crayon, puis repasse au feutre.", BRUN) + boite(10, 47, 190, 150, blocs, 'ets')
 + boite(12, 203, 76, 78, svg('0 -12 100 112', fini, 'width:66mm;height:56mm;display:block;margin:0 auto') + f'<p style="text-align:center;margin:1mm 0 0;font-size:12pt;line-height:1.15">{ph("ech hätt gär eng Bull Glace, wannechgelift!")}<br>Je voudrais une boule de glace, s\'il vous plaît !</p>') + boite(94, 203, 104, 76, '<h3>Ta glace à toi</h3>', 'cadre'))

# 12 la recette : les dessins remplacent les mots
o12 = lambda w: f'<span class="reb">{vig(w, "width:15mm;height:15mm", "-50 -50 100 100")}</span>'
ING = [('Miel', '250 grammes de farine'), ('Ee', '3 œufs'), ('Mëllech', 'un demi-litre de lait'), ('Botter', '30 grammes de beurre fondu'), ('Zocker', '1 cuillère de sucre'), ('Salz', '1 pincée de sel')]
ingr = ''.join(f'<div>{vig(w, "width:21mm;height:21mm")}<b class="mt">{article(w)}</b><small>{t}</small></div>' for w, t in ING)
ETAPES = [f'Mets la {o12("Miel")} dans un grand {o12("Schossel")}. Ajoute le {o12("Zocker")} et le {o12("Salz")}.', f'Casse les trois {o12("Ee")} au milieu. Mélange avec une {o12("Läffel")}.', f'Verse le {o12("Mëllech")} petit à petit, sans arrêter de tourner. Ajoute le {o12("Botter")}.', 'Laisse la pâte se reposer une demi-heure. Toi aussi !', f'Un adulte fait cuire chaque {o12("Paangech")} à la poêle. Attention, c\'est très chaud !']
eta = ''.join(f'<div class="ep"><span class="n">{i}</span><p>{t}</p></div>' for i, t in enumerate(ETAPES, 1))
GARN = ['Zocker', 'Gebeess', 'Schockela', 'Banann', 'Zitroun', 'Äerdbier']
garn = ''.join(f'<div>{vig(w, "width:16mm;height:16mm")}<b class="mt">{w}</b><small>{MOTS[w][0]}</small><i></i></div>' for w in GARN)
pages.append(tete('La recette des crêpes', 'Lis la recette à voix haute. À chaque dessin, dis le mot luxembourgeois !', NUIT) + boite(12, 49, 186, 47, ingr, 'enc ingr')
    + boite(12, 101, 186, 108, eta, 'eta') + boite(12, 214, 124, 64, '<h3>Et sur ta crêpe ? Coche !</h3><div class="garn">' + garn + '</div>', 'enc or garnb')
    + boite(142, 214, 56, 64, svg('-50 -34 100 70', A.crepes(0, 0, 88), 'width:46mm;height:32mm;margin:0 auto') + f'<p style="text-align:center;margin:1mm 0 0;font-size:12pt;line-height:1.2">{ph("den Deeg ass ze leefeg, gëff nach e bësse Miel bäi!")}<br>La pâte est trop liquide, ajoute encore un peu de farine !</p>'))

# 13 à ne pas manquer : le mois en grille, avec les seules sorties pour enfants. Chaque date est vérifiée dans le relevé (evenements/2027-02.json)
SORTIES = {6: [('Diekirch', 'bal des enfants', 'M'), ('Préizerdaul', 'bal des enfants', 'M')], 7: [('Diekirch', 'grande cavalcade', 'M')], 9: [('Luxembourg', "jeux du Moyen Âge au City Museum, jusqu'au 11", '')],
 14: [('Luxembourg', 'Big Bang Festival, de la musique, dès 5 ans', '')], 18: [('Mamer', 'danse, dès 8 ans', '')], 19: [('Echternach', 'La Reine des neiges', ''), ('Esch', "carnaval, jusqu'au 21", 'M')],
 20: [('Munsbach', 'bal des enfants', 'M')], 21: [('Strassen', 'bal des enfants', 'M'), ('Helmdange', 'bal des enfants', 'M')], 27: [('Berdorf', 'bal des enfants', 'M'), ('Ettelbruck', 'bal des enfants', 'M'), ('Clemency', 'bal des enfants', 'M'), ('Koerich', 'cavalcade de nuit', 'M')],
 28: [('Oberkorn', 'carnaval des enfants', 'M'), ('Ell', 'bal pour tous', 'M')]}
EV = ICI.parent / 'evenements'; REL = json.loads((EV / '2027-02.json').read_text())['evenements']; CHOIX = json.loads((EV / 'choix-2027-02.json').read_text())
for j, l in SORTIES.items():
    for v, t, _ in l: assert any((v in x['commune'] or v in x['titre'] or v in x['lieu']) and x['date'] <= f'2027-02-{j:02}' <= (x['fin'] or x['date']) and not ('bal' in t and not re.search('Bal|Fuesbal', x['titre'])) for x in REL), (j, v)
FEUX = {j: sum(any(a == j and t.startswith('Buergbrennen') for a, t in l) for l in CHOIX.values()) for j in (13, 14)}
masque = '<path d="M1 7Q11 3 21 7Q22 16 15.500 16Q12.5 16 11 12.5Q9.5 16 6.5 16Q0 16 1 7Z" fill="#7A4FB5"/><ellipse cx="6.6" cy="10" rx="2.6" ry="1.9" fill="#fff"/><ellipse cx="15.4" cy="10" rx="2.6" ry="1.9" fill="#fff"/>'
feu = '<path d="M11 1Q20 9 17.500 15Q16 20 11 20T4.5 15Q3 10 7 7Q8 10 9.5 10Q12 6 11 1Z" fill="#E5632F"/><path d="M11 11Q15 15 13 18Q11 20 9 18Q7 15 11 11Z" fill="#FFD25A"/>'
lampion = '<path d="M11 1V5" stroke="#5A3A22" stroke-width="1.4"/><ellipse cx="11" cy="12" rx="7" ry="7.4" fill="#F5B92E"/><path d="M4.600 9H17.4M4.600 15H17.4M11 4.600V19.4" stroke="#C4560A" stroke-width="1.2" fill="none"/>'
ico = lambda d, t=5.4: f'<svg viewBox="0 0 22 21" class="ico" style="width:{t}mm;height:{t}mm">{d}</svg>'
JOURS = 'Méindeg Dënschdeg Mëttwoch Donneschdeg Freideg Samschdeg Sonndeg'.split()
g13 = ''.join(f'<b class="jr">{j}</b>' for j in JOURS)
import calendar
for sem in calendar.monthcalendar(2027, 2):
    for k, j in enumerate(sem):
        assert j
        h = ''.join(f'<p>{ico(masque) if i == "M" else ico(feu) if i == "F" else ""}<b>{v}</b> {t}</p>' for v, t, i in SORTIES.get(j, []))
        if j in FEUX: h = f'<p class="gfeu">{ico(feu, 6)}<b class="mt">Buergbrennen</b> dans {FEUX[j]} communes</p>' + h
        if j == 2: h = f'<p class="glam">{ico(lampion, 6)}<b class="mt">Liichtmëssdag</b></p>'
        g13 += f'<div class="{"we" if k > 4 else ""}{" plein" if h else ""}"><span class="jn">{j}</span>{h}</div>'
pages.append(tete('À ne pas manquer', 'Tes sorties de février. Entoure celles qui te font envie, et montre-les à tes parents !', ROUGE) + boite(12, 48, 186, 174, g13, 'g13')
    + boite(12, 225, 60, 52, f'<h3>{ico(lampion, 8)} Le 2 février</h3><p style="margin:0">{ph("op Liichtmëssdag ginn d" + chr(39) + "Kanner mat Lampione vun Haus zu Haus sangen")}<br>À la Chandeleur, les enfants vont de maison en maison avec des lampions et chantent.</p>', 'enc p13b')
    + boite(75, 225, 60, 52, f'<h3>{ico(masque, 8)} Le carnaval</h3><p style="margin:0">{ph("mir hu fir d" + chr(39) + "Fuesent eng Woch Vakanz")}<br>Pour le carnaval, nous avons une semaine de vacances.<br><b>Ton masque</b> est page 9 !</p>', 'enc p13b')
    + boite(138, 225, 60, 52, f'<h3>{ico(feu, 8)} Les grands feux</h3><p style="margin:0">{ph("mam Buergbrennen op Buergsonndeg gëtt symbolesch de Wanter verbrannt")}<br>Avec ce grand feu, on brûle l\'hiver : c\'est un symbole.</p>', 'enc p13b')
    + '<p class="src13">Relevé du 27 décembre 2026 : visitluxembourg.com et sitraka.lu (CC BY 4.0). Vérifiez l\'heure et le lieu avant de partir.</p>')

# 14 jo ou nee : six phrases du LOD, six images, trois vraies et trois fausses
def im(corps, ciel='#FFE9C4'): return svg('0 0 58 40', f'<rect width="58" height="40" fill="{ciel}"/><rect y="32" width="58" height="8" fill="#C98B52"/>' + corps, 'width:58mm;height:40mm')
VF = [("d'Kanner hunn der Kaz en Teller mat Mëllech gefëllt", 'Les enfants ont rempli une assiette de lait pour le chat.', False, "c'est un chien", m('chien', 21, 23, 25) + pose(rond(44, 32.5, 9, 2.6), '#fff')),
      ('ech drénke just e Glas Waasser', "Je bois juste un verre d'eau.", True, '', A.verre(29, 20, 27, paille=False)),
      ('mir iessen de Mëtteg Nuddelen', 'Ce midi, nous mangeons des pâtes.', False, "c'est une pizza", pose(rond(29, 32.5, 17, 3), '#fff') + A.pizza(29, 20, 27, r=-90)),
      ("d'Kiischt ass um Kuch", '', None, '', ''),
      ('ech hunn de Kuch mat enger Äerdbier dekoréiert', "J'ai décoré le gâteau avec une fraise.", True, '', pose(rond(29, 33, 18, 2.6), '#fff') + pose('M15 20V31Q29 35 43 31V20Z', '#B9773F') + pose('M14 19Q29 13 44 19V22Q40 27 36 23Q32 28 28 23Q24 28 21 23Q17 26 14 22Z', '#FFFBF0') + A.fraise(29, 12, 13)),
      ('ech hunn dat schwaarzt Brout am léifsten', '', None, '', ''),
      ("d'Mëllech gehéiert an de Frigo!", 'Le lait va au réfrigérateur !', True, '', pose('M17 2H41V34H17Z', '#EAF4FA') + pose('M20 5H38V31H20Z', '#9CC3D8') + pose('M20 21.500H38V23H20Z', '#EAF4FA') + A.lait(29, 13.6, 15) + A.oeuf(25, 27.6, 6) + A.oeuf(32, 27.6, 6)),
      ("d'Kanner drénken hire Jus mat engem Stréihallem", 'Les enfants boivent leur jus avec une paille.', False, "il n'y a pas de paille", A.verre(20, 20, 25, c='#F5A623', paille=False) + A.verre(39, 20, 25, c='#F5A623', paille=False))]
VF = [v for v in VF if v[2] is not None]; assert len(VF) == 6 and sum(v[2] for v in VF) == 3
vf = ''.join(f'<div class="vf"><span class="n">{i}</span>{im(d)}<p>{ph(p)}</p><div class="jn2"><span><i></i><b class="mt">Jo</b></span><span><i></i><b class="mt">Nee</b></span></div></div>' for i, (p, _, _, _, d) in enumerate(VF, 1))
pages.append(tete('Jo ou Nee ?', "Est-ce que la phrase va avec l'image ? Oui, coche <b class='mt'>Jo</b>. Non, coche <b class='mt'>Nee</b>.") + boite(12, 49, 186, 160, vf, 'vfs') + '@SOL@')

# 15 mots croisés en images : huit mots qui se croisent, placés par la machine
MC = ['Mëllech', 'Schockela', 'Pizza', 'Zopp', 'Kéis', 'Apel', 'Fësch', 'Tomat', 'Brout']
def croise():
    meil = None
    for g in range(1, 700):
        r = random.Random(g); l = [w.upper() for w in MC]; r.shuffle(l); l.sort(key=lambda w: -len(w)); G = {}; P = {}
        def tient(w, x, y, dx, dy):
            if G.get((x-dx, y-dy)) or G.get((x+dx*len(w), y+dy*len(w))): return 0
            n = 0
            for k, ch in enumerate(w):
                q = (x+dx*k, y+dy*k)
                if q in G:
                    if G[q] != ch: return 0
                    n += 1
                elif G.get((q[0]+dy, q[1]+dx)) or G.get((q[0]-dy, q[1]-dx)): return 0
            return n if n < len(w) else 0
        for w in l:
            if not P: P[w] = (0, 0, 1, 0); G.update({(k, 0): c for k, c in enumerate(w)}); continue
            c_ = [(tient(w, qx-dx*k, qy-dy*k, dx, dy), r.random(), qx-dx*k, qy-dy*k, dx, dy) for (qx, qy), ch in G.items() for k, c in enumerate(w) if c == ch for dx, dy in ((1, 0), (0, 1))]
            c_ = [z for z in c_ if z[0]]
            if not c_: break
            _, _, x, y, dx, dy = max(c_); P[w] = (x, y, dx, dy); G.update({(x+dx*k, y+dy*k): c for k, c in enumerate(w)})
        if len(P) < len(l): continue
        xs = [a for a, _ in G]; ys = [b for _, b in G]; W, H = max(xs)-min(xs)+1, max(ys)-min(ys)+1
        if W <= 13 and H <= 11 and (meil is None or W*H < meil[0]): meil = (W*H, {(a-min(xs), b-min(ys)): c for (a, b), c in G.items()}, {w: (x-min(xs), y-min(ys), dx, dy) for w, (x, y, dx, dy) in P.items()}, W, H)
    return meil[1:]
GC, PC, WC, HC = croise(); nums = {}
for x, y, _, _ in sorted(PC.values(), key=lambda p: (p[1], p[0])): nums.setdefault((x, y), len(nums) + 1)
def croix_(sol=False):
    o = ''.join(f'<rect x="{x*10}" y="{y*10}" width="10" height="10" fill="#fff" stroke="{ENCRE}" stroke-width=".5"/>' + (f'<text x="{x*10+5}" y="{y*10+7.4}" text-anchor="middle" font-size="7" font-weight="600" fill="{ENCRE}">{c}</text>' if sol else '') for (x, y), c in GC.items())
    return o if sol else o + ''.join(f'<text x="{x*10+.9}" y="{y*10+3.3}" font-size="3.1" font-weight="700" fill="{ROUGEF}">{n}</text>' for (x, y), n in nums.items())
tri = sorted(MC, key=lambda w: (nums[PC[w.upper()][:2]], PC[w.upper()][3]))
ind = ''.join(f'<div><b class="nu">{nums[PC[w.upper()][:2]]}{"→" if PC[w.upper()][2] else "↓"}</b>{vig(w, "width:13.4mm;height:13.4mm")}<small>{MOTS[w][0]}</small></div>' for w in tri)
kc = min(122 / (WC * 10), 122 / (HC * 10))
pages.append(tete('Les mots croisés en images', "Écris chaque mot en luxembourgeois. Tu as oublié ? Regarde les pages 4 et 5.", SAPIN) + boite(12, 50, 126, 126, svg(f'-1 -1 {WC*10+2} {HC*10+2}', croix_(), 'width:126mm;height:126mm'))
 + boite(144, 50, 54, 128, ind, 'ind') + boite(12, 184, 186, 96, '<h3>Ton menu</h3><p style="margin:0">Dessine ton repas préféré dans l\'assiette, puis écris les mots que tu connais.</p>'
   + svg('0 0 172 70', f'<circle cx="60" cy="35" r="33" fill="#fff" stroke="{ENCRE}" stroke-width=".8"/><circle cx="60" cy="35" r="24" fill="none" stroke="{BLEU}" stroke-width=".8"/>' + A.fourchette(16, 36, 58) + A.couteau(103, 36, 58) + ''.join(trait(f'M118 {y}H170', .4, '#7C93AB') for y in (16, 30, 44, 58)), 'position:absolute;left:7mm;bottom:4mm;width:172mm;height:70mm'), 'cadre'))

# les solutions, en bas de la page 14 : elles se calculent après les mots croisés
r8_ = ', '.join(f'{f} <b>{NOMS[n-1]}</b> ({n})' for _, _, f, n in COMPTE)
r14 = ' '.join(f'<b>{i} {"Jo" if v else "Nee"}.</b> {t}' + (f' Mais ici, {p} !' if not v else '') for i, (_, t, v, p, _) in enumerate(VF, 1))
pages[13] = pages[13].replace('@SOL@', boite(12, 213, 128, 72, f'<h2>Les solutions</h2><p><b>Page 3 :</b> {ph(PHRASE3)}</p><p><b>Page 6 :</b> dräi, trois.</p><p><b>Page 7 :</b> {", ".join(d for d, _ in DIFF)}.</p><p><b>Page 8 :</b> {r8_}.</p><p style="margin:0"><b>Page 14 :</b> {r14}</p>', 'solk')
 + boite(144, 215, 54, 30, '<p style="margin:0 0 .6mm"><b>Page 3</b></p>' + svg(f'-1 -1 {NC*U+2} {NL*U+2}', laby(True), 'width:27mm;height:29mm;position:absolute;right:0;top:0'), 'solk')
 + boite(144, 247, 54, 36, '<p style="margin:0"><b>Page 15</b>, à l\'envers</p>' + svg(f'-1 -1 {WC*10+2} {HC*10+2}', croix_(True), 'width:44mm;height:28mm;transform:rotate(180deg)'), 'solk'))

# 16 pour les parents. 23 touches pour 43 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PH16 = 'Ech hätt gär eng Bull Glace, wannechgelift!'; lod(PH16[0].lower() + PH16[1:])
TOUCHES = [('Kéis', 'é'), ('Läffel', 'ä'), ('Fësch', 'ë')]
photo = '<div class="photo">' + svg('0 0 60 30', '<rect width="60" height="30" fill="#FFE9C4"/><rect y="24" width="60" height="6" fill="#C98B52"/>' + ''.join(A.glace(x, 14.5, 25, b) for x, b in ((13, ('#8A4B2A',)), (30, ('#FFF0C4', '#F48FA8')), (47, ('#8A4B2A', '#FFF0C4', '#F48FA8')))), 'width:62mm;height:31mm') + '</div>'
jeu = boite(12, 204, 186, 25, '<div class="jeu"><p><b>Et toi ?</b> Il manque une lettre à chaque mot. Cherche-la sur le clavier et entoure-la !</p>' + ''.join(f'<div>{vig(w, "width:15mm;height:13mm")}<span><b>{w.replace(l, "<i></i>")}</b><small>{MOTS[w][0]}</small></span></div>' for w, l in TOUCHES) + '</div>', 'jeub')
pages.append(promo('n02', 'stad_haut', 'Mangez, puis écrivez.', "Nommez les plats à table, cuisinez la recette ensemble, choisissez une sortie. Et pour écrire en luxembourgeois, votre téléphone peut vous aider.",
    'Bomi', svg('-16.5 -60 34 34', pp(DAME, 0, 0, 1)), photo, 'Ech hätt <u>gä</u>',
    '<p><b>Bomi</b>, c\'est mamie. Elle vous demande quelle glace vous voulez. Répondez :</p><p><b class="lb">' + PH16 + '</b><br>Je voudrais une boule de glace, s\'il vous plaît !</p>', 23, PH16,
    '<p><b>Le mois prochain :</b> Am Gaart, les mots du jardin</p><p>Le jeu Wuertduell : famibelle.github.io/LuxKeyb</p>',
    t=59, h=141, d=67, hd=62, pt=31, pos='50% 100%', pied=242, sur='Pour les parents : notre application',
    plus=jeu + mentions(248.5, 41, "Mots et phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Silhouettes : domaine public et CC0 (PhyloPic, Openclipart, Pinhead, Maki).", 'Fredoka et Lora')))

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
CSS += '''
.lb,.mt{font-family:Fredoka}.kz{background:#fff;text-align:center;padding:8mm 1.4mm 1mm;line-height:1.12;overflow:hidden;box-shadow:.6mm .9mm 0 rgba(16,32,42,.22)}.kw{padding-top:9mm}.nk{position:absolute;left:0;top:0;min-width:9mm;height:7.6mm;background:var(--acc);color:#fff;font:700 13pt/7.4mm Lora}
.cm{display:block;font-size:13.4pt;margin-top:2mm;color:#3A1A08}.kz small{font-size:10.6pt;display:block;margin-top:.6mm}.kp{background:var(--or)}.kz p{margin:0 0 2.4mm;font-size:13.4pt}.kz .tr{font-size:11.8pt}.kz strong{display:block;font-size:13pt;color:#3A1A08}.dpt{font:700 20pt/1 Lora!important;margin:3mm 0 5mm}
.kfin{background:#1B2560;padding-top:4mm}.kfin .cm{color:#FFE9A6;margin:0}.kfin strong{color:#fff;margin-top:1.4mm}
.lant{position:absolute;left:0;top:9mm;width:120mm;font-size:13pt}.lant>div{flex-direction:row;gap:1.8mm;justify-content:flex-start}.lant .chif{font-size:25pt;margin:0}.lant i{margin:0;width:8mm;height:8mm}
.lt{position:absolute;left:0;top:0;background:var(--acc);color:#fff;font:700 15pt/8.4mm Lora;width:8.6mm;text-align:center}.lig{display:grid;align-content:space-between;padding:3.4mm 5mm}.li{display:flex;align-items:center;gap:4mm;font-size:15pt}.li i{margin-left:auto;width:9.6mm;height:9.6mm;border:.6mm solid #003876;background:#fff}
.p14 .solk{font-size:11.2pt;line-height:1.2}.p14 .solk p{margin-bottom:1mm}.p14 .solk h2{font-size:15pt;margin-bottom:1.2mm}.p5 .bulle .lb{color:#C41627}.etiq b{white-space:nowrap}.kw .cm{letter-spacing:-.1pt}
'''
CSS += '''
.somb .som{font-size:15.2pt;padding:0}.somb h2{font-size:18pt;margin-bottom:1mm}.rouge{color:#C41627}.rep3{display:flex;justify-content:center;align-items:center;gap:9mm}.rep3 i{display:block;width:12.4mm;height:13mm;border:.6mm solid #003876;background:#fff}.rep3 .mot{gap:1.6mm}
.bq{display:flex;justify-content:space-between;align-items:center;padding:2mm 4mm}.bq span{text-align:center;line-height:1.05}.bq .chn{display:block;font:700 19pt/1 Lora;color:#C41627}.bq .mt{font-size:13pt}
.q8{display:grid;grid-template-columns:repeat(3,1fr);gap:3mm 5mm}.q8>div{display:flex;gap:2.4mm;align-items:center;background:var(--ton);padding:1mm 3mm}.q8 p{margin:0;flex:1;font-size:13pt;font-weight:600;line-height:1.15}.q8 i{display:block;border-bottom:.5mm solid #3A1A08;height:12mm}
.reb{display:inline-block;vertical-align:middle;margin:-3mm .3mm -2.4mm}.ingr{display:grid;grid-template-columns:repeat(6,1fr);text-align:center;padding:3mm 2mm!important;align-content:center}.ingr svg{margin:0 auto 1mm}.ingr b{font-size:14pt;display:block;line-height:1.1}.ingr small{font-size:10.6pt;line-height:1.12;display:block;padding:0 1mm;margin-top:.6mm}
.eta{display:grid;align-content:space-between}.ep{display:flex;gap:5mm;align-items:center;min-height:17mm;border-bottom:.3mm solid var(--fil)}.ep:last-child{border:0}.ep p{margin:0;font-size:15.5pt;line-height:1.25;font-weight:500}
.garnb{padding:3mm 4mm!important}.garn{display:grid;grid-template-columns:repeat(6,1fr);text-align:center;margin-top:3mm}.garn svg{margin:0 auto 1mm}.garn b{font-size:11.6pt;display:block;letter-spacing:-.2pt}.garn small{font-size:11pt;display:block}.garn i{display:block;width:9mm;height:9mm;border:.6mm solid #003876;background:#fff;margin:2mm auto 0}
.g13{display:grid;grid-template-columns:repeat(5,23.4mm) repeat(2,34.5mm);grid-template-rows:6.6mm;grid-auto-rows:minmax(min-content,1fr);background:#fff}.g13 .jr{background:var(--acc);color:#fff;text-align:center;font-size:9.8pt;line-height:6.4mm;letter-spacing:-.1pt}.g13>div{border:.2mm solid #D8C69C;padding:1mm 1.4mm;min-width:0;overflow:hidden}.g13 .we{background:#FFF6DC}.jn{font:700 17pt/1 Lora;color:#C41627;display:block;margin-bottom:.6mm}.g13 p{margin:0 0 1mm;font-size:10.4pt;line-height:1.12}.g13 p b{font-size:10.8pt;color:#3A1A08}.g13>div:not(.we) p:not(.glam) b::after{content:'\\A';white-space:pre}.ico{display:inline-block;vertical-align:-1.1mm;margin-right:.8mm}.gfeu{background:#7E1A10;color:#fff;padding:.8mm 1mm}.g13 .gfeu b{color:#FFE9A6}.glam b{font-size:9.4pt!important;letter-spacing:-.35pt}.g13 .glam .ico{display:block}
.p13b{padding:3mm 4mm!important;font-size:12pt!important;line-height:1.24}.p13b h3{font-size:14.5pt}.src13{position:absolute;left:12mm;top:280mm;width:160mm;margin:0;font-size:9pt;line-height:1.2;color:#5A4B33}
.vfs{display:grid;grid-template-columns:repeat(3,58mm);gap:4mm 6mm}.vf{position:relative;background:var(--ton);height:78mm}.vf>.n{position:absolute;left:0;top:0;z-index:1}.vf p{margin:2mm 2.4mm 0;font-size:13pt;line-height:1.18;height:21mm;text-align:center}.jn2{display:flex;justify-content:center;gap:8mm}.jn2 span{display:flex;gap:2mm;align-items:center;font-size:15pt}.jn2 i{width:8.4mm;height:8.4mm;border:.6mm solid #003876;background:#fff}
.ind{display:grid;grid-template-columns:1fr;align-content:space-between}.ind>div{display:flex;gap:2mm;align-items:center}.ind .nu{width:11mm;font:700 15pt/1 Fredoka;color:#C41627}.ind small{font-size:13pt;color:#3A1A08}
.etapes span{max-width:47mm!important}.lt{z-index:2}
'''
corps = ''
for i, p in enumerate(pages, 1):
    corps += f'<section class="page p{i}{" couv" if i == 1 else ""}">' + p.replace('@D@', LIEUX.get(i, '')) + (folio(i, NOM, '') if 1 < i < 16 else '') + '</section>'
# en français, une espace insécable devant ? ! : ; en luxembourgeois, aucune
corps = re.sub(r' ([?!:;»])', '\u00a0\\1', corps).replace('« ', '«\u00a0')
assert len(pages) == 16 and '—' not in corps and '–' not in corps
(ICI / 'index.html').write_text(f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Wuertschatz n° 2, Iessen!</title><link rel="stylesheet" href="../../docs/assets/fredoka-embed.css"><style>{CSS}:root{{{PALETTES['n01']}}}</style></head><body>{corps}</body></html>')

# le garde-fou : chaque texte luxembourgeois imprimé se lit tel quel dans une phrase du LOD, ou est un mot du dictionnaire
import html as H
net = lambda t: re.sub(r'\s+', ' ', H.unescape(re.sub(r'<[^>]+>', ' ', t))).strip()
REF = [re.sub(r'[.]$', '', p).lower() for p in LOD]; vus, faux = set(), []
for x in re.findall(r'<b class=["\'](?:lb|mt|mt cm)["\'][^>]*>(.*?)</b>', corps, re.S) + re.findall(r'<div class="etiq"[^>]*><b>(.*?)</b>', corps):
    g = net(x).rstrip('.'); vus.add(g); nu = re.sub(r"^(d'|den |de )", '', g)
    if nu != 'Ee' and not any(re.search(rf'(?<!\w){re.escape(g.lower())}(?!\w)', p) for p in REF) and not trouve(TRAD, nu): faux.append(g)
assert len(vus) > 50 and not faux, ('hors du LOD', faux)
print('16 pages,', len(vus), 'textes luxembourgeois vérifiés')
