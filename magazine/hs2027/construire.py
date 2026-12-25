#!/usr/bin/env python3
"""Hors-série 2027 du magazine pour enfants, le feu d'artifice du Nouvel An : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py hs2027

Toutes les phrases luxembourgeoises viennent du LOD, au mot près (décision de Medhi) : le contrôle de la fin arrête la fabrication sinon.
Les solutions sortent des mêmes données que les jeux, jamais recopiées."""
import sys, re, random, math
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from commun import *
from une import couverture, sol, ouverture, CSS_UNE, CSS_PAPIER, PALETTES, decoupe
from adultes import regles, lod, decor, bandeau, folio, dechire, promo, pp, DAME, LOD, TRAD, trouve
from personnages import pose, fil, plat
from fete import *
NOM = 'Wuertschatz · hors-série 2027'
GESTE = {3: 'Cherche', 4: 'Apprends', 6: 'Collectionne', 7: 'Observe', 8: 'Joue', 9: 'Découpe', 10: 'Découpe', 11: 'Dessine', 12: 'Joue', 13: 'Joue', 14: 'Lis', 15: 'Cherche'}
LIEUX = {3: 'fouer_hiver_nuit', 6: 'breedewee_hiver', 7: 'stad_hiver_nuit', 8: 'stad_hiver_nuit', 9: 'rout_breck_hiver_nuit', 10: 'rout_breck_hiver_nuit', 11: 'dumongshaff_hiver', 12: 'gelle_fra_hiver_nuit', 13: 'gelle_fra_hiver_nuit', 14: 'pafendall_hiver', 15: 'nei_breck_hiver_nuit'}
SUJETS = {3: ('crayon', '#0E5C73', 25), 7: ('horloge', '#C41627', 20), 8: ('crayon', '#C41627', 25), 11: ('crayon', '#0E5C73', 25), 14: ('livre', '#C41627', 25), 15: ('loupe', '#C41627', 25)}
VIOL, NUITE, ROUGEF = '#C77BE8', '#1B2560', '#C41627'
maj = lambda p, fin='.': p[0].upper() + p[1:] + ('' if p[-1] in '!?' else fin)
def ph(p, fin='.'):
    """Une phrase du LOD, avec sa majuscule et son point."""
    return f'<b class="lb">{maj(lod(p), fin)}</b>'
def tete(titre, sous, c=None):
    """L'ouverture d'une page, comme la une. Pages 9 et 10, plus basse : le contenu commence tôt."""
    n = len(pages) + 1; court = n in (9, 10)
    return (f'<div class="{"court" if court else "ouv"}">' + ('' if n == 4 else bandeau(27 if court else 39, pos='50% 60%')) + ouverture(GESTE[n], titre, SUJETS.get(n, ''), court=court)
            + (f'<div class="sous">{sous}</div>' if sous else '') + '</div>')

# ---------- les mots : article, mot, sens, dessin(x, y, taille) centré. Mots, genres et sens vérifiés dans le dictionnaire ----------
def lune(x, y, t): return groupe(x, y, t / 100, pose('M14-46A47 47 0 1 0 40 28A38 38 0 1 1 14-46Z', SOLEIL))
def feu(x, y, t): return gerbe(x, y, t * .5, OR_) + gerbe(x + t * .36, y - t * .3, t * .2, VIOL, 12) + gerbe(x - t * .4, y - t * .26, t * .16, '#7FD1F0', 12)
D = lambda n, c: (lambda x, y, t: m(n, x, y, t, c))
MOTS = {'Freedefeier': ("d'", "feu d'artifice", feu), 'Rakéit': ("d'", 'fusée', fusee), 'Mound': ('de', 'lune', lune), 'Stär': ('de', 'étoile', etoile),
        'Schnéimännchen': ('de', 'bonhomme de neige', lambda x, y, t: bonhomme(x, y + t * .5, t, leve=False)), 'Ballon': ('de', 'ballon', D('ballons', ROUGE)), 'Schlitt': ('de', 'luge', lambda x, y, t: luge(x, y, t, '#1F7FC4')),
        'Kuch': ('de', 'gâteau', gateau), 'Auer': ("d'", 'horloge', pendule), 'Kaddo': ('de', 'cadeau', D('cadeau', ROUGE)), 'Käerz': ("d'", 'bougie', bougie), 'Mutz': ("d'", 'bonnet', lambda x, y, t: bonnet_simple(x, y + t * .3, t * .8, '#1F7FC4')),
        'Schnéi': ('de', 'neige', flocon), 'Haus': ("d'", 'maison', lambda x, y, t: maison(x, y + t * .42, t / 46)), 'Kaz': ("d'", 'chat', D('chat', None)), 'Hond': ('den', 'chien', D('chien', None)), 'Kanéngchen': ("d'", 'lapin', D('lapin', None)),
        'Päerd': ("d'", 'cheval', D('cheval', None)), 'Fënster': ("d'", 'fenêtre', D('fenetre', '#1F7FC4')), 'Fonken': ('de', 'étincelle', lambda x, y, t: gerbe(x, y, t * .45, '#E58A00', 14))}
SENS_LOD = dict(Auer='montre')      # une horloge : traduction officielle de « iwwer dem Agang vum Hotel houng eng grouss Auer »
for w, (a, f, _) in MOTS.items(): assert SENS_LOD.get(w, f) in (trouve(TRAD, w) or ''), (w, trouve(TRAD, w))
art = lambda w: MOTS[w][0] + w if MOTS[w][0].endswith("'") else MOTS[w][0] + ' ' + w
def vig(w, st, vb='-56 -56 112 112'): return svg(vb, MOTS[w][2](0, 0, 100), st)
pages = []

# 1 couverture : le bonhomme de neige et ses amis devant la Gëlle Fra
NEIGEC = 'M-4 270C20 264 44 272 72 268S120 264 146 270S190 263 214 268V301H-4Z'
manteau = lambda d: f'<path d="{d}" transform="translate(0 -1.6)" fill="#0A1020" opacity=".25"/><path d="{d}" fill="#F4F7FF"/>'
pages.append(couverture(('#FFC72E', '#C41627', '#3A1A08'), 'Enfants', 'Le magazine pour jouer en luxembourgeois', 'Hors-série · Janvier 2027 · Gratuit', "D'Freedefeier", ["La nuit du feu d'artifice", 'Un compte à rebours à découper', "Un grand jeu pour toute la famille"], 'gelle_fra_nouvelan_haut', 0,
    gerbe(38, 150, 21, '#FF8A5C') + gerbe(66, 128, 11, '#7FD1F0', 14) + manteau(NEIGEC)
    + sol(84, 278, 34, 3.4) + bonhomme(84, 280, 122, ROUGEF, main=gerbe(0, -4, 21, '#FFC933', 20))
    + sol(150, 284, 24) + m('chien', 148, 262, 50) + sol(33, 288, 19) + m('chat', 32, 270, 41) + sol(116, 291, 12) + m('lapin', 116, 276, 32)))

# 2 bienvenue et sommaire
SOM = [(3, 'Le message caché', 'crayon', CIEL), (4, "La nuit du feu d'artifice", 'oeil', SAPIN), (6, 'La carte du numéro', 'oeil', VIOLET), (7, 'Regarde bien !', 'oeil', ROUGE),
       (9, 'Le compte à rebours à découper', 'ciseaux', ORANGE), (11, 'Dessine un bonhomme de neige', 'crayon', BRUN), (12, 'Le grand jeu du Nouvel An', 'cartes', NUIT), (14, 'Lis et devine, et les solutions', 'crayon', ROUGE), (15, 'Les mots mêlés', 'crayon', SAPIN), (16, 'Pour les parents, et un jeu pour toi', 'oeil', GRIS)]
PIC = dict(crayon='<path d="M4 20L6 14L17 3L21 7L10 18Z M6 14L10 18" fill="none"/>', oeil='<path d="M2 12Q12 2 22 12Q12 22 2 12Z" fill="none"/><circle cx="12" cy="12" r="3.4"/>',
           ciseaux='<circle cx="6" cy="18" r="3" fill="none"/><circle cx="18" cy="18" r="3" fill="none"/><path d="M8 16L17 3M16 16L7 3" fill="none"/>', cartes='<rect x="4" y="5" width="10" height="15" rx="2" fill="none"/><path d="M11 3L19 5L16 19" fill="none"/>')
lig = ''.join(f'<div class="som"><span class="pn"><b>{p}</b></span><span>{t}</span><svg viewBox="0 0 24 24" class="pic" style="color:{k}">{PIC[i]}</svg></div>' for p, t, i, k in SOM)
c = manteau('M-4 272C40 266 90 274 130 269S190 267 214 271V300H-4Z') + sol(32, 282, 14, 2) + bonhomme(32, 283, 40, ROUGEF, leve=False) + sol(80, 285, 20, 2) + m('chien', 80, 270, 36) + sol(122, 287, 14, 2) + m('chat', 122, 275, 28)
pages.append('<div class="bas">' + decor('stad_hiver_nuit', 'width:100%;height:100%;display:block', '50% 88%') + dechire() + '</div>' + plein(c) + f'''<div class="moien">Moien !</div>
{boite(12, 43, 186, 38, f"<p><b>Moien</b>, ça veut dire <b>bonjour</b> en luxembourgeois.</p><p>C'est bientôt la nuit du Nouvel An, avec de la neige, des fusées et des étoiles. Prends un crayon, un dé et des ciseaux. Et pour commencer, compte tout haut : {ph('eent, zwee, dräi, lass!')}</p>", 'texte')}
{boite(12, 84, 186, 162, '<h2>Dans ce numéro</h2>' + lig)}''')

# 3 message caché : 16 cases, 16 lettres, chaque case sert une fois
PHRASE, SENS = lod('eent, zwee, dräi, lass!'), 'Un, deux, trois, partez !'
def flocons(n, x0, x1, y0, y1, g, k=1): 
    r = random.Random(g); return ''.join(f'<circle cx="{r.uniform(x0, x1):.1f}" cy="{r.uniform(y0, y1):.1f}" r="{r.uniform(.4, .9)*k:.2f}" fill="#fff" opacity=".9"/>' for _ in range(n))
def tableau():
    o = f'<rect width="160" height="160" fill="#26358A"/>' + etoiles(26, 2, 158, 2, 44, 8) + gerbe(21, 21, 14, OR_) + lune(61, 20, 26) + fusee(101, 21, 32, '#E5483F') + etoile(141, 21, 26)
    o += colline(47, 3, '#4A63B8', 162, 160, 1) + gerbe(21, 58, 12, '#FF9ACB', 14) + chateau(44, 54, .38) + maison(100, 77, .8) + m('ballons', 141, 60, 28, ROUGE)
    o += colline(81, 2.2, '#DCE7FB', 162, 160, 2) + bonhomme(20, 118, 34, '#1E8E4E', leve=False) + luge(61, 104, 30, '#1F7FC4') + m('cadeau', 100, 101, 26, ROUGE) + m('chat', 141, 100, 30)
    o += colline(121, 2, '#F4F7FF', 162, 160, 3) + gateau(20, 142, 30) + bonnet_simple(61, 151, 24, VIOLET) + bougie(100, 141, 32, '#1E8E4E') + pendule(141, 140, 30, ORANGE)
    return o
rnd = random.Random(27)
mots3 = [re.sub(r'\W', '', x).upper() for x in PHRASE.split()]; lettres = list(''.join(mots3))
assert len(lettres) == 16
cases = list(range(16)); rnd.shuffle(cases)          # cases[i] : la case de la i-ème lettre
grille = {k: l for k, l in zip(cases, lettres)}
t = '<defs><g id="tab">' + tableau() + '</g></defs><use href="#tab"/>' + ''.join(f'<path d="M{i*40} 0V160M0 {i*40}H160" stroke="#fff" stroke-width="1"/>' for i in range(1, 4))
for k, l in grille.items():
    x, y = k % 4 * 40, k // 4 * 40
    t += f'<rect x="{x+1.5}" y="{y+1.5}" width="9" height="9" rx="2" fill="#fff"/><text x="{x+6}" y="{y+8.4}" text-anchor="middle" font-size="7" font-weight="700" fill="{NUIT}">{l}</text>'
COIN = {0: (12, 14), 1: (13, 12), 2: (13, 4), 3: (13, 14), 4: (12, 9), 5: (8, 10), 6: (16, 8), 7: (12, 10), 8: (10, 3), 9: (14, 14), 10: (12, 9), 11: (17, 9), 12: (11, 6), 13: (12, 12), 14: (11, 7), 15: (11, 8)}
frag, i = '', 0
for mot in mots3:
    frag += '<div class="mot">'
    for _ in mot:
        k = cases[i]; i += 1; ox, oy = COIN[k]
        frag += '<div class="frag">' + svg(f'{k%4*40+ox} {k//4*40+oy} 20 20', '<use href="#tab"/>', 'width:15mm;height:15mm;border-radius:2mm;display:block') + '<i></i></div>'
    frag += '</div>'
pages.append(tete('Le message caché', "Trouve d'où vient chaque petit morceau. Écris sa lettre dans la case.", CIEL)
             + boite(40, 48, 130, 130, svg('0 0 160 160', t, 'width:130mm;height:130mm;border-radius:4mm'))
             + boite(12, 186, 186, 66, frag, 'frags') + boite(12, 260, 186, 14, "<b>Tu as trouvé ?</b> Crie ces mots avant de courir, de sauter ou de lancer un jeu !", 'texte', 'text-align:center;font-size:14pt'))

# 4-5 imagier, une seule scène sur deux pages : la nuit, le village sous la neige, dix mots
def toit_blanc(x, y, k): return f'<path d="M-21-24L-13-40H13L21-24Q16-27 11-25T2-26T-8-25T-15-26Z" transform="translate({x} {y}) scale({k})" fill="#F4F7FF"/>'
def logis(x, y, k, mur='#FFE3A8', toit=ROUGE): return maison(x, y, k, mur, toit) + toit_blanc(x, y, k) + ''.join(f'<rect x="{x+a*k}" y="{y-19*k}" width="{7*k}" height="{7*k}" fill="#FFD25A" stroke="{TRANCHE}" stroke-width="{k}"/>' for a in (-14, 7))
def sapin(x, y, k): return groupe(x, y, k, plat('M-2.5 0V-8H2.5V0Z', BRUN) + ''.join(pose(f'M{-a} {b}L0 {b-c}L{a} {b}Z', '#2C6B4F') + plat(f'M{-a*.5} {b-c*.5}L0 {b-c}L{a*.5} {b-c*.5}Q{a*.25} {b-c*.42} 0 {b-c*.5}T{-a*.5} {b-c*.5}Z', '#F4F7FF') for a, b, c in ((15, -6, 18), (12, -17, 16), (9, -27, 15))))
c = f'<defs><linearGradient id="nuit" x2="0" y2="1"><stop offset="0" stop-color="#141B4D"/><stop offset=".62" stop-color="#3A56A8"/></linearGradient></defs><rect x="-1" y="-1" width="422" height="299" fill="url(#nuit)"/>' + etoiles(90, 4, 416, 6, 118, 11)
def colD(d, fond): return f'<path d="{d}" transform="translate(0 -1.8)" fill="#0A1020" opacity=".18"/><path d="{d}" transform="translate(0 -.9)" fill="{TRANCHE}"/><path d="{d}" fill="{fond}"/>'
c += colD('M-4 136C60 118 120 138 210 126S350 112 424 130V300H-4Z', '#8FA6DC') + chateau(330, 106, .62, '#E5D3BC')
c += ''.join(sapin(x, y, k) for x, y, k in ((16, 152, 1), (34, 158, 1.2), (196, 150, 1.1), (222, 152, 1.25), (404, 152, 1.2)))
c += colD('M-4 156C60 146 120 164 210 152S350 146 424 158V300H-4Z', '#BFD0F2') + ''.join(logis(x, y, k, w, q) for x, y, k, w, q in ((70, 172, .82, '#FFE3A8', '#A93A24'), (112, 176, .9, '#F4C9B0', '#3A56A8'), (330, 170, .8, '#FFE3A8', '#3A56A8'), (366, 174, .92, '#F4C9B0', '#A93A24')))
c += colD('M-4 184C70 174 130 188 210 180S350 176 424 186V300H-4Z', '#DFE9FC')
c += colD('M-4 226C70 216 130 232 210 222S350 218 424 230V300H-4Z', '#F6F9FF')
ombre_ = lambda x, y, r: f'<ellipse cx="{x}" cy="{y}" rx="{r}" ry="{r*.09:.1f}" fill="#24356F" opacity=".24"/>'
c += feu(146, 78, 62) + fusee(36, 82, 52, ROUGEF) + lune(268, 62, 40) + etoile(386, 60, 34)
c += ombre_(160, 209, 30) + luge(160, 192, 58, '#1F7FC4')
c += ombre_(52, 256, 24) + f'<path d="M78.500 200Q90 190 96.500 178" stroke="#5A3A22" stroke-width=".7" fill="none"/>' + bonhomme(52, 256, 84, ROUGEF) + m('ballons', 98, 160, 38, ROUGE)
c += ombre_(290, 215, 44) + pose('M254 212V190H257V212ZM323 212V190H326V212Z', BRUN) + pose('M246 186H334V191H246Z', '#A56B3C') + gateau(268, 167.2, 44) + pendule(312, 169.2, 36)
c += ombre_(376, 262, 24) + m('cadeau', 376, 243, 40, ROUGE) + ombre_(140, 270, 17) + m('chat', 140, 252, 38) + ombre_(233, 250, 15) + m('chien', 233, 233.5, 36)
c += flocons(70, 2, 418, 46, 230, 4)
# mot : milieu de l'étiquette, haut de l'étiquette
POS = dict(Freedefeier=(146, 108), Rakéit=(36, 108), Mound=(268, 86), Stär=(386, 81), Schlitt=(160, 212), Ballon=(130, 160), Schnéimännchen=(54, 259), Kuch=(268, 216), Auer=(312, 216), Kaddo=(376, 266))
et = {4: '', 5: ''}
for w, (x, y) in POS.items():
    p, xx = (4, x) if x < 210 else (5, x - 210)
    et[p] += f'<div class="etiq" style="left:{xx-26}mm;top:{y}mm"><b>{art(w)}</b><small>{MOTS[w][1]}</small></div>'
assert len(POS) == 10
pages.append(plein(c, '0 0 210 297') + tete("La nuit du feu d'artifice", "Montre un dessin et dis son nom à voix haute.", SAPIN) + et[4])
pages.append('<i data-titre="La nuit du feu d\'artifice, suite" hidden=""></i>' + plein(c, '210 0 210 297') + et[5] + f'<div class="bulle" style="left:12mm;top:12mm;width:128mm"><b>À toi !</b> Quel est le mot le plus long ? Et lequel te fait le plus envie ?</div>'
             + f'<div class="bulle" style="left:12mm;top:258mm;width:104mm;font-size:13pt;line-height:1.25">{ph("mat deem ville Schnéi kënne mer e risege Schnéimännche bauen!")}<br>Avec toute cette neige, nous pouvons faire un énorme bonhomme de neige !</div>')

# 6 la carte
carte_du_numero('Fonken', 'étincelle', 'crossword', {3: 1})
def nb(n, w): return f'<span class="chif">{n}</span><b class="mt">{w}</b><small>{ {1:"un",2:"deux",3:"trois"}[n]}</small>'
NB = [nb(1, 'eent'), nb(2, 'zwee'), nb(3, 'dräi')]
pages.append('<div class="ouv">' + bandeau(104, pos='0% 62%') + ouverture(GESTE[6], 'La carte du numéro', '') + '</div>' + carte_lue('fonken', 134, 40, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(118, [('Le nombre : 6', 'F, O, N, K, E, N.'), ('La scène', 'Le Breedewee.'), ('Le mot', 'Lis-le fort !'), ('Le jeu', 'Kräizwuert.'), ('Trois étoiles', 'Elle est rare.')])
 + boite(12, 134, 120, 68, """<h3>Derrière l'étincelle, un vrai lieu</h3><p style="margin-bottom:2mm">C'est le Breedewee, une vieille rue de la ville de Luxembourg. En français : la rue Large.</p><p style="margin-bottom:2mm">Elle part de la ville haute et descend vers le Grund, le quartier du bord de l'eau. En chemin, on passe sous une porte de pierre.</p><p style="margin:0"><b>Cherche sur la carte</b> la porte, la neige et les lanternes !</p>""", 'enc or', 'font-size:13.4pt;line-height:1.28')
 + boite(138, 134, 60, 68, '<h3>Trois repères</h3>' + reperes_lieu([('5 fois', 'La lettre « e » dans son nom. Compte !'), ('1994', "La vieille ville entre au patrimoine mondial."), ('Wee', 'Le chemin. Cherche-le dans Breedewee !')], '#C41627'), 'enc')
 + boite(12, 206, 120, 33, '<p style="margin-bottom:0"><b>Combien de lanternes vois-tu sur la carte ?</b></p><div class="ch lant">' + ''.join(f'<div>{x}<i></i></div>' for x in NB) + '</div>')
 + boite(138, 207, 60, 31, f"""<div class="gros" style="font-size:22pt">de Fonken</div><div class="gsens" style="margin-bottom:1mm;font-size:14pt">l'étincelle</div><p style="margin:0;font-size:11.6pt;line-height:1.2">{ph("d'Fonke sinn ewechgeflunn")}<br>Les étincelles se sont envolées.</p>""")
 + boite(12, 242, 116, 38, flashcode('hs2027', 'Fonken') + "<h3>Prends la carte !</h3><p style='margin:0 0 1.4mm'>Dans l'application, ouvre ton carnet, touche <b>Recevoir</b> et vise ce code.</p><p style='margin:0'>Ou gagne-la en jouant à <b>Kräizwuert</b>.</p>", 'enc', 'font-size:12.2pt;line-height:1.22')
 + boite(134, 242, 64, 38, '<h3>Dessine des étincelles</h3>', 'cadre'))

# 7-8 regarde bien : la scène et ses questions partagent les mêmes données
def scene():
    o = '<rect width="190" height="225" fill="#26358A"/>' + etoiles(60, 3, 187, 3, 90, 21) + lune(166, 26, 28) + gerbe(98, 40, 24, OR_, 20) + gerbe(142, 62, 13, VIOL, 14)
    o += ''.join(fusee(x, y, 26, ROUGEF) for x, y in ((24, 30), (52, 22), (66, 52)))
    o += colline(92, 6, '#8FA6DC', 192, 225, 1) + colline(116, 4, '#BFD0F2', 192, 225, 2.5) + logis(46, 136, 1.4, '#FFE3A8', '#A93A24') + m('chat', 46, 70.5, 22) + logis(104, 138, .95, '#F4C9B0', '#3A56A8')
    o += colline(142, 3, '#DFE9FC', 192, 225, 5) + sapin(158, 158, 2) + m('cadeau', 176, 156, 17, ROUGE)
    o += luge(56, 172, 42, '#1F7FC4') + m('chien', 100, 170, 34) + colline(190, 2.5, '#F6F9FF', 192, 225, .5)
    o += bonhomme(136, 214, 62, SOLEIL, leve=False) + m('lapin', 172, 203, 24) + f'<path d="M18 208V186" stroke="#5A3A22" stroke-width=".7"/>' + pose('M13 204H23V212H13Z', '#1E8E4E') + m('ballons', 18, 176, 22, ROUGE)
    return o + flocons(46, 2, 188, 60, 220, 9)
pages.append(tete('Regarde bien !', "Observe cette image pendant une minute. Puis tourne la page !") + boite(10, 48, 190, 225, svg('0 0 190 225', scene(), 'width:190mm;height:225mm')))
def pastille(c, n, f): return f'<span class="past" style="background:{c}"></span><b class="mt">{n}</b><small>{f}</small>'
def ch(w): return vig(w, 'width:17mm;height:17mm') + f'<b class="mt">{w}</b><small>{MOTS[w][1]}</small>'
COULQ = [pastille(ROUGE, 'rout', 'rouge'), pastille(CIEL, 'blo', 'bleu'), pastille(SOLEIL, 'giel', 'jaune')]
QUEST = [('Combien de fusées as-tu vues ?', NB, 2, 'dräi'), ('Qui est sur le toit ?', [ch('Hond'), ch('Kaz'), ch('Kanéngchen')], 1, 'Kaz'), ('De quelle couleur est la luge ?', COULQ, 1, 'blo'),
 ("Qu'y a-t-il sous le sapin ?", [ch('Kaddo'), ch('Kuch'), ch('Käerz')], 0, 'Kaddo'), ('Combien y a-t-il de maisons ?', NB, 1, 'zwee'), ("Qui n'était pas dans l'image ?", [ch('Kanéngchen'), ch('Hond'), ch('Päerd')], 2, 'Päerd'),
 ("De quelle couleur est l'écharpe ?", [COULQ[2], COULQ[0], COULQ[1]], 0, 'giel'), ('Combien de ballons as-tu vus ?', NB, 0, 'eent')]
for q in QUEST: assert f'>{q[3]}</b>' in q[1][q[2]]
s = scene(); assert s.count(M['ballons']) == s.count(M['chat']) == s.count(M['cadeau']) == s.count(M['lapin']) and M['cheval'] not in s
qs = ''.join(f'<div class="q"><h3><span>{i}</span>{q[0]}</h3><div class="ch">' + ''.join(f'<div>{x}<i></i></div>' for x in q[1]) + '</div></div>' for i, q in enumerate(QUEST, 1))
pages.append(tete('As-tu bonne mémoire ?', "Sans revenir en arrière ! Coche la bonne case.") + boite(10, 47, 190, 228, qs, 'qs'))

# 9-10 le compte à rebours : une roue de onze cases et son couvercle échancré, tenus par une attache ; au dos, la nuit de fête exactement au même endroit
RC, Y1, Y2 = 55, 100, 217
ROUE = [('10', 'zéng', 'dix'), ('9', 'néng', 'neuf'), ('8', 'aacht', 'huit'), ('7', 'siwen', 'sept'), ('6', 'sechs', 'six'), ('5', 'fënnef', 'cinq'), ('4', 'véier', 'quatre'), ('3', 'dräi', 'trois'), ('2', 'zwee', 'deux'), ('1', 'eent', 'un'), ('', 'lass!', '')]
for n, w, f in ROUE: assert not f or f in trouve(TRAD, w), w
P = 360 / len(ROUE); pol = lambda r, a: (r * math.sin(math.radians(a)), -r * math.cos(math.radians(a)))
def echancre(r, r0=25.5):
    """Le couvercle : un disque dont une part est ôtée jusqu'au bord, large d'une case."""
    a = P / 2 - 1.2; (x1, y1), (x2, y2), (x3, y3), (x4, y4) = pol(r0, -a), pol(r, -a), pol(r, a), pol(r0, a)
    return f'M{x1:.2f} {y1:.2f}L{x2:.2f} {y2:.2f}A{r} {r} 0 1 0 {x3:.2f} {y3:.2f}L{x4:.2f} {y4:.2f}A{r0} {r0} 0 0 0 {x1:.2f} {y1:.2f}Z'
croix = f'<circle r="1.6" fill="#fff" stroke="{ENCRE}" stroke-width=".5"/><path d="M-3 0H3M0-3V3" stroke="{ENCRE}" stroke-width=".4"/>'
j = f'<g transform="translate(105 {Y1})"><circle r="{RC}" fill="#fff" stroke="{ENCRE}" stroke-width=".9"/>'
for i, (n, w, f) in enumerate(ROUE):
    a = -i * P; x, y = pol(RC, a + P / 2); u, v = pol(RC, a - P / 2)
    if i % 2 == 0: j += f'<path d="M0 0L{u:.2f} {v:.2f}A{RC} {RC} 0 0 1 {x:.2f} {y:.2f}Z" fill="{"#FFC72E" if w == "lass!" else "#FFF0C4"}"/>'
    j += f'<path d="M0 0L{x:.2f} {y:.2f}" stroke="{ENCRE}" stroke-width=".4"/><g transform="rotate({a:.2f})">' + (f'<text y="-37.5" text-anchor="middle" font-size="12.5" font-weight="700" fill="{ROUGEF}">{n}</text><text y="-31" text-anchor="middle" font-size="5.4" font-weight="700" fill="{ENCRE}">{w}</text><text y="-26.6" text-anchor="middle" font-size="3.4" fill="{ENCRE}">{f}</text>' if n else etoile(0, -45, 9, ROUGEF) + f'<text y="-32" text-anchor="middle" font-size="9.4" font-weight="700" fill="{ROUGEF}">{w}</text>') + '</g>'
j += f'<circle r="{RC}" fill="none" stroke="{ENCRE}" stroke-width=".9"/>{croix}</g>'
trait = lambda d, w=.7: f'<path d="{d}" fill="none" stroke="{ENCRE}" stroke-width="{w}" stroke-linejoin="round" stroke-linecap="round"/>'
boum = lambda x, y, r, n=12: ''.join(trait(f'M{x+r*.25*math.cos(a):.2f} {y+r*.25*math.sin(a):.2f}L{x+q*math.cos(a):.2f} {y+q*math.sin(a):.2f}') + f'<circle cx="{x+(q+1.5)*math.cos(a):.2f}" cy="{y+(q+1.5)*math.sin(a):.2f}" r="1.4" fill="#fff" stroke="{ENCRE}" stroke-width=".6"/>' for i_ in range(n) for a, q in [(2 * math.pi * i_ / n, r if i_ % 2 else r * .7)])
j += f'<g transform="translate(105 {Y2})"><path d="{echancre(RC)}" fill="#fff" stroke="{ENCRE}" stroke-width=".9"/>' + boum(-34, 8, 13) + boum(34, 8, 13) + ''.join(trait(etoile_d(x, y, 4.4)) for x, y in ((-22, -34), (24, -32), (-40, -13), (41, -14), (-22, 33), (23, 33)))
j += trait('M-8 36V14H8V36Z') + trait('M-11 14L0 2.5L11 14Z') + trait('M-8 22H8M-8 28H8') + trait('M0 36V50') + croix + '</g>'
for y, txt in ((Y1, '1. La roue'), (Y2, '2. Le couvercle')): j += f'<text x="14" y="{y-42}" font-size="5.2" font-weight="700" fill="{ROUGEF}">{txt}</text>'
j += f'<text x="14" y="{Y2-35}" font-size="4.1" fill="{ENCRE}">Découpe aussi</text><text x="14" y="{Y2-30}" font-size="4.1" fill="{ENCRE}">l\'ouverture.</text>'
pages.append(tete('Le compte à rebours', '', ORANGE) + "<div class='etapes'><span><b>1</b>Colorie le couvercle</span><span><b>2</b>Découpe les deux ronds</span><span><b>3</b>Pose le couvercle sur la roue</span><span><b>4</b>Perce le milieu et mets une attache parisienne</span></div>" + plein(j))
def dos(y, forme, corps): return f'<g transform="translate(105 {y})"><path d="{forme}" fill="{NUITE}" stroke="{NUITE}" stroke-width="1.8" stroke-linejoin="round"/>{corps}</g>'
et_ = lambda g: ''.join(f'<circle cx="{r*math.cos(a):.1f}" cy="{r*math.sin(a):.1f}" r="{k:.2f}" fill="#FFF3C4"/>' for q in [random.Random(g)] for _ in range(34) for a, r, k in [(q.uniform(.0, 3.14), q.uniform(6, 51), q.uniform(.35, .9))])
n = dos(Y1, rond(0, 0, RC), et_(3) + gerbe(0, -20, 27, OR_, 22) + gerbe(-31, 14, 17, '#FF8A5C', 16) + gerbe(31, 14, 17, '#7FD1F0', 16) + gerbe(0, 34, 14, VIOL, 14))
n += dos(Y2, echancre(RC), gerbe(-33, -14, 15, VIOL, 14) + gerbe(33, -14, 15, '#7FD1F0', 14) + gerbe(-22, 32, 13, '#FF8A5C', 14) + gerbe(22, 32, 13, OR_, 14) + ''.join(f'<text y="{y}" text-anchor="middle" font-size="9" font-weight="700" fill="#FFE9A6">{t_}</text>' for y, t_ in ((6, 'Eent, zwee,'), (17, 'dräi, lass!'))))
pages.append(tete('Et au dos, la fête !', "Tourne et compte, de <b class='mt'>zéng</b> à <b class='mt'>eent</b>. À <b class='mt'>lass!</b>, tout le monde saute !", NUIT) + plein(n))

# 11 dessin pas à pas
ET = [('de Bauch', 'le ventre', 'Fais un grand rond.', '<circle cx="50" cy="74" r="21"/>'), ('de Kapp', 'la tête', 'Un rond plus petit, dessus.', '<circle cx="50" cy="39" r="14"/>'),
      ('den Hutt', 'le chapeau', 'Un trait, puis un carré.', '<path d="M32 28H68M39 28V12H61V28"/>'), ("d'Aen", 'les yeux', 'Et le nez : <b class="mt">d\'Nues</b> !', '<circle cx="44.5" cy="36" r="1.8" fill="C"/><circle cx="55.5" cy="36" r="1.8" fill="C"/><path d="M49 39.5L62 42.5L49 44.5Z"/><path d="M43 46Q48 50 54 47.5"/>'),
      ('de Schal', "l'écharpe", 'Un ruban autour du cou.', '<path d="M36.5 49Q50 57 63.5 49L65 54.5Q50 63 35 54.5ZM55 59L58 73H65L62 57"/>'), ("d'Äerm", 'les bras', 'Deux branches, trois boutons.', '<path d="M30 68L13 55M19 59.600V51M19 59.6L11 62M70 68L87 55M81 59.6V51M81 59.6L89 62"/><circle cx="50" cy="68" r="1.6" fill="C"/><circle cx="50" cy="77" r="1.6" fill="C"/><circle cx="50" cy="86" r="1.6" fill="C"/>')]
for a, f in (('Bauch', 'ventre'), ('Kapp', 'tête'), ('Aen', 'œil'), ('Nues', 'nez'), ('Schal', 'écharpe'), ('Äerm', 'bras')): assert f in trouve(TRAD, a)
def trace(s, c): return f'<g fill="none" stroke="{c}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">{s.replace("fill=" + chr(34) + "C", "fill=" + chr(34) + c)}</g>'
blocs = ''
for i, (w, f, cons, _) in enumerate(ET):
    dess = ''.join(trace(ET[k][3], ENCRE) for k in range(i)) + trace(ET[i][3], ROUGE)
    blocs += f'<div class="et"><span class="n">{i+1}</span>{svg("6 8 90 92", dess, "width:52mm;height:53mm")}<div><b class="mt">{w}</b> <small>{f}</small><p>{cons}</p></div></div>'
fini = '<rect x="4" y="6" width="92" height="94" fill="#3A56A8"/>' + etoiles(16, 6, 94, 8, 50, 6) + '<path d="M4 88Q50 82 96 88V100H4Z" fill="#DFE9FC"/><circle cx="50" cy="74" r="21" fill="#fff"/><circle cx="50" cy="39" r="14" fill="#fff"/><path d="M39 28V12H61V28Z" fill="#2B2A33"/><path d="M39 23H61V28H39Z" fill="#C41627"/><path d="M49 39.500L62 42.5L49 44.5Z" fill="#F0802A"/><path d="M36.5 49Q50 57 63.5 49L65 54.5Q50 63 35 54.5ZM55 59L58 73H65L62 57Z" fill="#C41627"/>' + ''.join(trace(e[3], ENCRE) for e in ET)
pages.append(tete('Dessine un bonhomme de neige', "Les nouveaux traits sont en rouge. Commence au crayon, puis repasse au feutre.", BRUN) + boite(10, 47, 190, 150, blocs, 'ets')
 + boite(12, 203, 72, 78, svg('4 6 92 94', fini, 'width:62mm;height:60mm;display:block;margin:0 auto') + f'<p style="text-align:center;margin:1.4mm 0 0;font-size:12pt;line-height:1.15">{ph("bravo, dat hues de super gemaach!")}<br>Bravo, tu as très bien fait ça !</p>') + boite(90, 203, 108, 76, '<h3>Ton bonhomme de neige à toi</h3>', 'cadre'))

# 12-13 le grand jeu : 24 cases en serpentin sur la double page
CASES = {1: ('eent, zwee, dräi, lass!', 'Un, deux, trois, partez !', 'Départ', None), 4: ("d'Kanner fuere mam Schlitt de Bierg erof", 'Les enfants descendent la montagne en luge.', 'Va à la case 7.', 'Schlitt'), 6: ("d'Kand ass um Glatäis ausgerëtscht", "L'enfant a glissé sur le verglas.", 'Retourne à la case 3.', None),
 10: ('dee Klenge kräischt, well säi Ballon geplatzt ass', 'Le petit pleure, car son ballon a éclaté.', 'Passe un tour.', None), 13: ('Miissi, komm spillen!', 'Minou, viens jouer !', 'Rejoue.', None), 17: ("elo geet et hopp an d'Bett!", 'Et maintenant, hop, au lit !', 'Passe un tour.', None),
 20: ("d'Kanner si vu Freed an d'Luucht gesprongen", 'Les enfants ont sauté de joie.', 'Va à la case 22.', None), 23: ('wow, wat eng Vue!', 'Ouah, quelle vue !', 'Rejoue.', None), 24: (None, None, "Tu as gagné !", None)}
MOTC = dict(zip([k for k in range(1, 25) if k not in CASES], ['Schnéi', 'Mutz', 'Schnéimännchen', 'Haus', 'Kanéngchen', 'Kaz', 'Ballon', 'Kuch', 'Kaddo', 'Käerz', 'Hond', 'Mound', 'Stär', 'Auer', 'Rakéit']))
assert len(MOTC) == 15 and all(k in MOTC for k in (7, 3, 22))
CW, CH, GX, GY = 41, 64, 6.6, 8.5
def place(k):
    r, q = divmod(k - 1, 8); col = q if r % 2 == 0 else 7 - q
    return (12 + col % 4 * (CW + GX) + (210 if col > 3 else 0), 59 + r * (CH + GY))
F12 = '<rect width="420" height="297" fill="#E3ECFB"/>'; r_ = random.Random(2)
F12 += ''.join(f'<circle cx="{r_.uniform(2, 418):.1f}" cy="{r_.uniform(42, 292):.1f}" r="{r_.uniform(.8, 2):.1f}" fill="#fff"/>' for _ in range(150))
mil = [(place(k)[0] + CW / 2, place(k)[1] + CH / 2) for k in range(1, 25)]
F12 += f'<path d="M' + 'L'.join(f'{x} {y}' for x, y in mil) + f'" fill="none" stroke="{ROUGEF}" stroke-width="3.4" stroke-linejoin="round"/>'
def fl(k):
    (x, y), (u, v) = mil[k - 1], mil[k]; a = 90 if v > y else 0 if u > x else 180
    gx, gy = ((x, y + CH / 2 + GY / 2) if a == 90 else ((x + CW / 2 + GX / 2) if u > x else (x - CW / 2 - GX / 2), y))
    return f'<path d="M-1.8-3.2L2.6 0L-1.8 3.2Z" transform="translate({gx} {gy}) rotate({a})" fill="{ROUGEF}" stroke="#E3ECFB" stroke-width=".7"/>'
fleches = ''.join(fl(k) for k in range(1, 24))
cs = {0: '', 1: ''}
for k in range(1, 25):
    x, y = place(k); pg = int(x > 210); x -= 210 * pg
    if k in MOTC: h = vig(MOTC[k], 'width:33mm;height:33mm;margin:0 auto', '-58 -58 116 116') + f'<b class="mt cm">{art(MOTC[k])}</b><small>{MOTS[MOTC[k]][1]}</small>'
    elif k == 24: h = svg('0 0 41 44', gerbe(20, 21, 17, OR_, 20) + gerbe(33, 9, 7, VIOL, 12) + gerbe(8, 8, 6, '#7FD1F0', 12), 'width:39mm;height:42mm') + f'<b class="mt cm">{art("Freedefeier")}</b><strong>{CASES[24][2]}</strong>'
    else: p_, f_, o_, _ = CASES[k]; h = (f'<strong class="dpt">{o_}</strong>' if k == 1 else '') + f'<p>{ph(p_)}</p><p class="tr">{f_}</p>' + (f'<strong>{o_}</strong>' if k > 1 else '')
    cs[pg] += boite(round(x, 2), y, CW, CH, f'<span class="nk">{k}</span>' + h, 'kz' + (' kw' if k in MOTC else ' kfin' if k == 24 else ' kp'))
pages.append(plein(F12 + fleches) + tete('Le grand jeu du Nouvel An', "Prenez un dé, et un bouton par joueur. Lance, avance et lis ta case à voix haute.", NUIT) + cs[0])
pages.append(plein(F12 + fleches, '210 0 210 297') + tete('Qui verra le feu ?', "Tu as oublié de lire ta case ? Recule d'une case !", '') + cs[1])

# 14 lis et devine : six phrases du LOD, six images
def im(corps, ciel='#3A56A8'): return svg('0 0 58 42', f'<rect width="58" height="42" fill="{ciel}"/>' + corps, 'width:58mm;height:42mm')
nei = lambda y, c='#F4F7FF': f'<path d="M-1 {y}Q15 {y-3} 30 {y}T59 {y-1}V43H-1Z" fill="{c}"/>'
IMG = {'Bam': im(nei(37) + f'<path d="M34 39L35 14H41L42 39Z" fill="{BRUN}"/><path d="M22 17a7 7 0 0 1 3-11 10 10 0 0 1 18-2 7 7 0 0 1 10 9 6 6 0 0 1-5 6Z" fill="#1E8E4E" stroke="{TRANCHE}" stroke-width=".6"/><g transform="translate(29.500 27) rotate(-78)">' + m('chat', 0, 0, 19) + '</g>', '#9BDCF5'),
 'Schnéi': im(flocons(46, 1, 57, 1, 34, 3, 1.3) + nei(34) + logis(29, 38, .8)), 'Stäre': im(etoiles(24, 2, 56, 2, 30, 5) + ''.join(etoile(x, y, t_) for x, y, t_ in ((12, 11, 9), (30, 18, 12), (47, 9, 8))) + nei(36)),
 'Ballon': im(''.join(logis(x, 41, .5, w, q) for x, w, q in ((9, '#FFE3A8', '#A93A24'), (28, '#F4C9B0', '#1F7FC4'), (48, '#FFE3A8', '#A93A24'))) + m('ballons', 30, 11, 18, ROUGE), '#9BDCF5'),
 'Kaddoen': im('<rect y="34" width="58" height="9" fill="#C98B52"/>' + m('cadeau', 14, 27.5, 19, ROUGE) + m('cadeau', 34, 29, 16, '#1F7FC4') + m('cadeau', 49, 31, 11, '#1E8E4E'), '#FFE9C4'), 'Auer': im('<rect y="34" width="58" height="9" fill="#C98B52"/>' + pendule(29, 19.5, 32, ROUGEF), '#FFE9C4')}
LIRE = [("d'Kaz klëmmt de Bam erop", 'Le chat grimpe à l\'arbre.', 'Bam'), ('wéi vill Auer ass et?', 'Quelle heure est-il ?', 'Auer'), ('hënt ass Schnéi gefall', 'Cette nuit, il a neigé.', 'Schnéi'), ('héich iwwer den Haiser schwieft e Ballon', 'Haut au-dessus des maisons flotte un ballon.', 'Ballon'), ("d'Kanner paken d'Kaddoen aus", 'Les enfants déballent les cadeaux.', 'Kaddoen'), ("d'Stäre glënneren um Himmel", 'Les étoiles brillent dans le ciel.', 'Stäre')]
ORD = ['Stäre', 'Kaddoen', 'Bam', 'Schnéi', 'Auer', 'Ballon']; LET = dict(zip(ORD, 'ABCDEF'))
assert {l[2] for l in LIRE} == set(ORD) == set(IMG) and all(k in p for p, _, k in LIRE)
pages.append(tete('Lis et devine', "Lis chaque phrase à voix haute, puis écris la lettre de son image.")
 + ''.join(boite(12 + i % 3 * 64, 50 + i // 3 * 46, 58, 42, IMG[k] + f'<span class="lt">{LET[k]}</span>') for i, k in enumerate(ORD))
 + boite(12, 146, 186, 76, ''.join(f'<div class="li"><span class="n">{i}</span>{ph(p)}<i></i></div>' for i, (p, _, _) in enumerate(LIRE, 1)), 'enc lig') + '@SOL@')

# 15 mots mêlés
MOTSM = ['Rakéit', 'Stär', 'Mound', 'Ballon', 'Kaddo', 'Kuch', 'Käerz', 'Schlitt']
def melange():
    for graine in range(1, 5000):
        r = random.Random(graine); g = [[None] * 10 for _ in range(10)]; pos = {}
        for w in sorted(MOTSM, key=len, reverse=True):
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
        if all(compte(w.upper()) == 1 for w in MOTSM): return g, pos
G, POSM = melange()
def grid(sol=False):
    o = ''
    if sol:
        for i, cc in enumerate(POSM.values()): o += f'<path d="M{cc[0][0]*10+5} {cc[0][1]*10+5}L{cc[-1][0]*10+5} {cc[-1][1]*10+5}" stroke="{[SOLEIL, PRE, "#9BDCF5", ROSE][i%4]}" stroke-width="8" stroke-linecap="round"/>'
    else: o += ''.join(f'<path d="M{i*10} 0V100M0 {i*10}H100" stroke="#C9D6E2" stroke-width=".4"/>' for i in range(11))
    return o + ''.join(f'<text x="{x*10+5}" y="{y*10+7.2}" text-anchor="middle" font-size="6.2" font-weight="600" fill="{ENCRE}">{l}</text>' for y, li in enumerate(G) for x, l in enumerate(li))
liste = ''.join(f'<div>{vig(w, "width:15mm;height:15mm")}<span><b class="mt">{w}</b><small>{MOTS[w][1]}</small></span></div>' for w in MOTSM)
pages.append(tete('Les mots mêlés', "Trouve les 8 mots : de gauche à droite, de haut en bas ou en diagonale.", SAPIN) + boite(12, 50, 124, 124, svg('-1 -1 102 102', grid(), 'width:124mm;height:124mm'))
 + boite(144, 50, 54, 124, liste, 'liste') + boite(12, 184, 186, 96, f"<h3>Dessine ton feu d'artifice</h3><p>Dessine-le au-dessus des toits, avec toutes tes couleurs.</p>" + svg('0 0 170 26', trait('M0 25H8V14L16 6L24 14V25H36V11L46 2L56 11V25H64V17H84V25H92V12L99 5L106 12V25H118V9L124 0L130 9V25H142V15L151 7L160 15V25H170') + ''.join(trait(f'M{x} {y}h4v5h-4Z', .5) for x, y in ((14, 17), (40, 15), (48, 15), (97, 16), (122, 13), (149, 18))), 'position:absolute;left:7mm;bottom:5mm;width:170mm;height:26mm'), 'cadre'))

# les solutions, en bas de la page 14 : elles se calculent après les mots mêlés
r1 = ' '.join(f'<span class="sol"><b>{i}</b> {q[3]}</span>' for i, q in enumerate(QUEST, 1))
r2 = ' '.join(f'<b>{i}{LET[k]}</b> {f}' for i, (_, f, k) in enumerate(LIRE, 1))
pages[13] = pages[13].replace('@SOL@', boite(12, 227, 136, 58, f'<h2>Les solutions</h2><p><b>Page 3 :</b> {ph("eent, zwee, dräi, lass!")} {SENS}</p><p><b>Page 6 :</b> zwee, deux lanternes.</p><p><b>Page 8 :</b> {r1}</p><p style="margin:0"><b>Page 14 :</b> {r2}</p>', 'solk')
 + boite(152, 230, 48, 52, '<p style="margin:0 0 1mm"><b>Page 15</b>, à l\'envers</p>' + svg('0 0 100 100', grid(True), 'width:43mm;height:43mm;transform:rotate(180deg)'), 'solk'))

# 16 pour les parents. 12 touches pour 22 caractères : compté par magazine/clavier.js le 2026-12-25 (à recompter si la phrase change)
PH16 = 'Hënt ass Schnéi gefall'; lod('hënt ass Schnéi gefall')
TOUCHES = [('Rakéit', 'é'), ('Stär', 'ä'), ('Fënster', 'ë')]
photo = '<div class="photo">' + svg('0 0 60 30', '<rect width="60" height="30" fill="#3A56A8"/>' + etoiles(20, 1, 59, 1, 20, 4) + '<path d="M0 22Q20 18 36 21T60 19V31H0Z" fill="#F4F7FF"/>' + logis(16, 25, .55) + bonhomme(42, 28.5, 25, ROUGEF, leve=False) + flocons(26, 1, 59, 1, 26, 6), 'width:62mm;height:31mm') + '</div>'
jeu = boite(12, 204, 186, 25, '<div class="jeu"><p><b>Et toi ?</b> Il manque une lettre à chaque mot. Cherche-la sur le clavier et entoure-la !</p>' + ''.join(f'<div>{vig(w, "width:15mm;height:13mm")}<span><b>{w.replace(l, "<i></i>")}</b><small>{MOTS[w][1]}</small></span></div>' for w, l in TOUCHES) + '</div>', 'jeub')
pages.append(promo('hs2027', 'gelle_fra_nouvelan_haut', 'Jouez, puis écrivez.', "Comptez à rebours ensemble, lisez les cases du grand jeu à voix haute. Et pour écrire vos messages d'hiver, votre téléphone peut vous aider.",
    'Bomi', svg('-16.5 -60 34 34', pp(DAME, 0, 0, 1)), photo, 'Hënt ass <u>schn</u>',
    '<p><b>Bomi</b>, c\'est mamie. Elle vous envoie une photo de sa maison. Répondez :</p><p><b class="lb">' + PH16 + '.</b><br>Cette nuit, il a neigé.</p>', 12, PH16,
    '<p><b>Le prochain numéro :</b> Iessen !, les mots de la cuisine</p><p>Le jeu Wuertduell : famibelle.github.io/LuxKeyb</p>',
    t=59, h=141, d=67, hd=63, pt=31, pos='50% 100%', pied=242, sur='Pour les parents : notre application',
    plus=jeu + mentions(248.5, 41, "Mots et phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Silhouettes : domaine public et CC0 (PhyloPic, Openclipart, Pinhead, Maki).", 'Fredoka et Lora')).replace('Le défi du mois', 'Le défi du numéro'))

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
corps = ''
for i, p in enumerate(pages, 1):
    corps += f'<section class="page p{i}{" couv" if i == 1 else ""}">' + p.replace('@D@', LIEUX.get(i, '')) + (folio(i, NOM, '') if 1 < i < 16 else '') + '</section>'
# en français, une espace insécable devant ? ! : ; en luxembourgeois, aucune
corps = re.sub(r' ([?!:;»])', '\u00a0\\1', corps).replace('« ', '«\u00a0')
assert len(pages) == 16 and '—' not in corps and '–' not in corps
(ICI / 'index.html').write_text(f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Wuertschatz, hors-série 2027</title><link rel="stylesheet" href="../../docs/assets/fredoka-embed.css"><style>{CSS}:root{{{PALETTES['n01']}}}</style></head><body>{corps}</body></html>')

# le garde-fou : chaque texte luxembourgeois imprimé se lit tel quel dans une phrase du LOD, ou est un mot du dictionnaire
import html as H
net = lambda t: re.sub(r'\s+', ' ', H.unescape(re.sub(r'<[^>]+>', ' ', t))).strip()
REF = [re.sub(r'[.]$', '', p).lower() for p in LOD]; vus, faux = set(), []
for x in re.findall(r'<b class=["\'](?:lb|mt|mt cm)["\'][^>]*>(.*?)</b>', corps, re.S) + re.findall(r'<div class="etiq"[^>]*><b>(.*?)</b>', corps):
    g = net(x).rstrip('.'); vus.add(g); nu = re.sub(r"^(d'|den |de )", '', g)
    if not any(re.search(rf'(?<!\w){re.escape(g.lower())}(?!\w)', p) for p in REF) and not trouve(TRAD, nu): faux.append(g)
assert len(vus) > 50 and not faux, ('hors du LOD', faux)
print('16 pages,', len(vus), 'textes luxembourgeois vérifiés')
