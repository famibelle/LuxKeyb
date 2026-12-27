#!/usr/bin/env python3
"""Numéro 4 du magazine pour enfants, « Um Bauerenhaff » (avril 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py n04

Toutes les phrases luxembourgeoises viennent du LOD, au mot près. Les jeux sont dans serie_enfants.py, les bêtes dans ferme.py."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_enfants import *
import serie_enfants as E
import ferme as F
LIEUX.update({3: 'napoleonsgaart_commun', 6: 'conzefenn_commun', 7: 'ourdall_commun', 8: 'conzefenn_commun', 9: 'musel_commun', 10: 'musel_commun', 11: 'napoleonsgaart_commun', 12: 'veianen_commun', 13: 'ansebuerg_commun', 14: 'mellerdall_commun', 15: 'ourdall_commun'})
SUJETS.update({3: ('cheval', '#C4560A', 27), 11: ('crayon', '#C41627', 25)})
petit = lambda x, y, t: F.cochon(x, y, t, c='#F9C9C9', k='#E59AA4')
agneau = lambda x, y, t: F.mouton(x, y, t, c='#FFFFFF', k='#8A7A6A')
scheier = lambda x, y, t: F.grange(x, y + t * .42, t / 104)
def cloture(x0, x1, y, h=20, c='#A56B3C'): return pose(f'M{x0} {y-h*.8}H{x1}V{y-h*.62}H{x0}ZM{x0} {y-h*.4}H{x1}V{y-h*.22}H{x0}Z', '#C98B52') + ''.join(pose(f'M{x} {y-h}H{x+h*.16}V{y}H{x}Z', c) for x in range(round(x0) + 1, round(x1), round(h * .95)))
zonk = lambda x, y, t: cloture(x - t * .48, x + t * .48, y + t * .3, t * .6)
bocal = lambda x, y, t: f'<g transform="translate({x} {y}) scale({t/100})">' + pose('M-26-30Q-34-24-34-12V38Q-34 46-26 46H26Q34 46 34 38V-12Q34-24 26-30Z', '#DDF0F8') + pose('M-29-46H29V-30H-29Z', '#C41627') + plat('M-26-18h7v56h-7Z', '#fff', .8) + '</g>'
creme = lambda x, y, t: f'<g transform="translate({x} {y}) scale({t/100})">' + pose('M-30-28H30L23 44H-23Z', '#8FD0EE') + pose(rond(0, -28, 31, 8), '#FFF8E4') + pose(rond(0, 10, 13), '#fff') + '</g>'
paille = lambda x, y, t: f'<g transform="translate({x} {y}) scale({t/100})">' + pose('M-44-24H44V32H-44Z', '#F0CC62') + pose('M-24-24H-16V32H-24ZM16-24H24V32H16Z', '#B98A2A') + ''.join(trait(f'M{a} {b}h14', 2, '#C99B36') for a, b in ((-42, -12), (-10, -16), (-6, 2), (28, -8), (-42, 14), (-12, 20), (27, 18), (-40, 0))) + '</g>'
mots({'Kou': ('vache', F.vache), 'Schof': ('mouton', F.mouton), 'Lämmchen': ('agneau', agneau), 'Schwäin': ('cochon', F.cochon), 'Fierkel': ('porcelet', petit), 'Hong': ('poule', F.poule), 'Päerd': ('cheval', F.cheval), 'Geess': ('chèvre', F.chevre),
      'Int': ('canard', F.canard), 'Kanéngchen': ('lapin', J.lapin_), 'Trakter': ('tracteur', F.tracteur), 'Scheier': ('grange', scheier), 'Hee': ('foin', F.foin), 'Stréi': ('paille', paille), 'Zonk': ('clôture', zonk), 'Mëllech': ('lait', A.lait),
      'Schmant': ('crème', creme), 'Glas': ('bocal', bocal), 'Salz': ('sel', A.sel), 'Brout': ('pain', A.pain), 'Botter': ('beurre', A.beurre)})

# 1 couverture : la grange, la vache, le cochon boueux et la poule
c1 = pose('M-2 226Q60 214 110 222T212 218V299H-2Z', '#6CBF4B') + sol(150, 226, 62, 4) + F.grange(148, 225, 1.12) + sol(24, 226, 20, 2.6) + F.foin(24, 212, 34) + sol(58, 250, 44, 3.6) + F.vache(58, 214, 84)
c1 += pose('M70 279Q80 262 128 264T196 280Q170 293 124 292T70 279Z', '#7A4B2E') + F.cochon(134, 253, 84, boue=True) + sol(30, 289, 18, 2.4) + F.poule(30, 270, 44) + ''.join(sol(x, 292, 7, 1.3) + F.poussin(x, 286, 17) for x in (58, 74)) + J.papillon(26, 158, 20, r=-12)
pages.append(couverture(('#FFE27A', '#C41627', '#1E2A12'), 'Enfants', 'Le magazine pour jouer en luxembourgeois', 'N° 4 · Avril 2027 · Mensuel · Gratuit', 'Um Bauerenhaff', ['Un memory à découper', 'Fais ton beurre toi-même', 'Le marché des petits cochons'], 'conzefenn_haut', 0, c1))

# 2 bienvenue
c = sol(34, 287, 18, 2) + F.mouton(34, 275, 32) + sol(74, 287, 13, 1.8) + petit(74, 278, 22) + sol(108, 287, 12, 1.8) + F.poule(108, 276, 26) + sol(144, 287, 15, 2) + F.chevre(144, 274, 32)
pages.append(bienvenue('napoleonsgaart_commun', c, f"<p>En avril, les vaches retrouvent l'herbe du pré. {ph('am Fréijoer sinn d' + chr(39) + 'Kéi gäre bëseleg')} Au printemps, les vaches sont souvent un peu folles !</p><p><b class='mt'>Um Bauerenhaff</b>, c'est « à la ferme ». Enfile tes bottes, on y va !</p>",
    [(3, 'Le labyrinthe de la vache', 'crayon', CIEL), (4, 'À la ferme', 'oeil', SAPIN), (6, 'La carte du numéro', 'oeil', VIOLET), (7, 'Les sept différences', 'oeil', ROUGE), (8, 'Compte dans le pré', 'crayon', SAPIN), (9, 'Le memory à découper', 'ciseaux', ORANGE), (11, 'Dessine un cochon', 'crayon', BRUN),
     (12, 'Du beurre, et une foire', 'oeil', NUIT), (13, 'À ne pas manquer', 'cartes', ROUGE), (14, 'Jo ou Nee ? Et les solutions', 'crayon', SAPIN), (15, 'Les mots croisés en images', 'crayon', CIEL), (16, 'Pour les parents, et un jeu pour toi', 'oeil', GRIS)]))

# 3 labyrinthe
lod('eng Kou ass aus der Perch ausgebrach')
pages.append(labyrinthe('Le labyrinthe de la vache', 'Ramène la vache à la grange. Note les lettres que tu croises en chemin.', F.vache(20, 61, 24) + F.grange(187, 205, .25), 'ENGKOUASS', ['Eng', 'Kou', 'ass'],
    '<h3>Tu as trouvé ?</h3><p style="margin:0">Voici la phrase entière : lis-la à voix haute !<br>« <b class="rouge">… aus der Perch ausgebrach.</b> » Une vache s\'est échappée du pâturage ! <b class="mt">D\'Perch</b>, c\'est le pâturage.</p>'))

# 4-5 imagier : une seule cour de ferme sur deux pages, quinze mots
c = '<rect x="-1" y="-1" width="422" height="299" fill="#BFE6F7"/>' + J.soleil_(196, 62, 26) + ''.join(nuage(x, y, k) for x, y, k in ((112, 72, 1), (244, 96, .9), (396, 88, 1.2)))
c += ''.join(colline(y, a, k, 422, 299, f) for y, a, k, f in ((128, 9, '#B5DC8A', 1), (146, 7, '#8CC56A', 3))) + pose('M-2 172Q100 160 210 170T424 166V300H-2Z', '#6CBF4B') + pose('M150 300Q176 236 158 206Q150 184 74 178L46 176Q120 190 126 214Q128 246 84 300Z', '#E3C48C')
c += ombre_(56, 178, 50) + F.grange(54, 177, .98) + ombre_(120, 178, 14) + F.foin(120, 165, 28) + ombre_(170, 172, 22) + F.tracteur(168, 154, 44)
c += ombre_(46, 250, 24) + F.vache(46, 228, 52) + ombre_(181, 232, 14) + F.poule(181, 218, 32) + ombre_(98, 277, 17) + F.chevre(98, 261, 38) + ombre_(176, 278, 13) + J.lapin_(176, 266, 28)
c += cloture(232, 420, 168, 24) + ombre_(262, 194, 25) + F.cheval(260, 168, 58) + ombre_(330, 196, 20) + F.mouton(330, 178, 42) + ombre_(384, 199, 13) + agneau(384, 187, 28)
c += pose('M222 268Q230 248 272 249T330 268Q312 282 270 281T222 268Z', '#7A4B2E') + F.cochon(258, 247, 52, boue=True) + ombre_(312, 264, 12) + petit(312, 254, 26) + pose('M346 256Q350 238 388 240T424 252V276Q370 280 346 256Z', '#5DB8E5') + F.canard(384, 239, 36)
pages += imagier('À la ferme', 'Montre un dessin et dis son nom à voix haute.', c, dict(Scheier=(54, 182), Hee=(121, 181), Trakter=(172, 179), Kou=(46, 254), Hong=(181, 236), Geess=(96, 280), Kanéngchen=(172, 281), Zonk=(384, 146), Päerd=(262, 198), Schof=(328, 199), Lämmchen=(384, 202), Schwäin=(256, 272), Fierkel=(314, 268), Int=(384, 260)),
    "<b>À toi !</b> Comment s'appelle le bébé du cochon ? Et celui du mouton ?", f"{ph('kuck emol deen Trakter, wat ass dat e Badetti!')}<br>Regarde ce tracteur, quel engin !")

# 6 la carte
carte_du_numero('Bann', 'territoire communal', 'chassecroise', {1: 1, 3: 2})
def nb(n, w, f): return f'<span class="chif">{n}</span><b class="mt">{w}</b><small>{f}</small>'
assert 'bann'.count('n') == 2
pages.append('<div class="ouv">' + bandeau(104, pos='0% 55%') + ouverture(GESTE[6], 'La carte du numéro', '') + '</div>' + carte_lue('bann', 134, 40, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(118, [('Le nombre : 4', 'Compte les lettres !'), ('La scène', 'Un pré mouillé.'), ('Le mot', 'Lis-le fort !'), ('Le jeu', 'Wuertplaz.'), ('Trois étoiles', 'Elle est rare.')])
 + boite(12, 134, 120, 68, """<h3>Derrière la carte, un vrai lieu</h3><p style="margin-bottom:2mm">C'est la <b class="rouge">Conzefenn</b>, dans le nord du pays. Le <b class="mt">Bann</b>, c'est tout le terrain d'une commune. Ici, deux communes se partagent les prés : Troisvierges et Weiswampach.</p><p style="margin-bottom:2mm">Le sol est si mouillé qu'il fait « splotch » ! Des bouleaux poussent sur la tourbe, une terre noire faite de vieilles plantes.</p><p style="margin:0"><b>Sur place</b>, reste sur le sentier : c'est une réserve naturelle.</p>""", 'enc or', 'font-size:12.8pt;line-height:1.25')
 + boite(138, 134, 60, 68, '<h3>Trois repères</h3>' + reperes_lieu([('2 communes', 'se partagent la réserve.'), ('2008', 'la Conzefenn devient une réserve naturelle.'), ('190', 'terrains de football, à peu près : voilà sa taille.')], '#C41627'), 'enc')
 + boite(12, 206, 120, 33, '<p style="margin-bottom:0"><b>Combien de fois la lettre n est-elle dans le mot Bann ?</b></p><div class="ch lant">' + ''.join(f'<div>{x}<i></i></div>' for x in (nb(1, 'eent', 'un'), nb(2, 'zwee', 'deux'), nb(3, 'dräi', 'trois'))) + '</div>')
 + boite(138, 206, 60, 33, f"""<div class="gros" style="font-size:20pt">de Bann</div><div class="gsens" style="margin:0 0 1mm;font-size:12pt;line-height:1.1">le territoire de la commune</div><p style="margin:0;font-size:10.4pt;line-height:1.16">{ph("menger Famill gehéieren nach en ettlech Wisen um Bann")}<br>Ma famille y a encore des prés.</p>""")
 + boite(12, 242, 116, 38, flashcode('n04', 'Bann') + "<h3>Prends la carte !</h3><p style='margin:0 0 1.4mm'>Dans l'application, ouvre ton carnet, touche <b>Recevoir</b> et vise ce code.</p><p style='margin:0'>Ou gagne-la en jouant à <b>Wuertplaz</b>.</p>", 'enc', 'font-size:12.2pt;line-height:1.22')
 + boite(134, 246, 64, 34, '<h3>Dessine un mouton</h3>', 'cadre'))

# 7 les sept différences : la cour de la ferme
def cour(v):
    o = '<rect width="186" height="108" fill="#BFE6F7"/>' + (soleil(168, 15, 6.5) if v('soleil') else '') + nuage(66, 16, .9) + nuage(132, 13, .7) + colline(44, 4, '#A4D65E', 188, 108, 1) + colline(54, 3, '#8CC56A', 188, 108, 3) + pose('M-1 66Q60 62 110 67T188 65V109H-1Z', '#6CBF4B')
    o += ombre_(36, 70, 32) + F.grange(36, 70, .62) + (ombre_(82, 71, 11) + F.foin(82, 61, 21) if v('foin') else '') + cloture(100, 184, 68, 13) + ombre_(124, 74, 16) + F.vache(124, 61, 33) + ombre_(166, 73, 11) + (F.mouton(166, 63, 23) if v('mouton') else F.chevre(166, 63, 23))
    o += ombre_(26, 101, 15) + F.tracteur(26, 88, 31, c='#C41627' if v('tracteur') else '#1F7FC4') + ombre_(66, 99, 9) + F.poule(66, 89, 22) + (''.join(ombre_(x, 102, 3.4) + F.poussin(x, 98.5, 9) for x in (83, 93)) if v('poussins') else ombre_(83, 102, 3.4) + F.poussin(83, 98.5, 9))
    o += pose('M106 99Q110 90 132 90T158 99Q148 105 130 105T106 99Z', '#7A4B2E') + F.cochon(132, 87, 31, boue=v('boue')) + (ombre_(172, 103, 7) + J.lapin_(172, 95, 18) if v('lapin') else '')
    return o
pages.append(differences(cour, [('le soleil', 'soleil'), ('le foin', 'foin'), ('le mouton', 'mouton'), ('la couleur du tracteur', 'tracteur'), ('un poussin', 'poussins'), ('la boue sur le cochon', 'boue'), ('le lapin', 'lapin')]))

# 8 compter
pages.append(compter('Compte dans le pré', 'Compte chaque sorte et écris le nombre en luxembourgeois.', [('Fierkel', 'porcelets', 8), ('Hong', 'poules', 7), ('Schof', 'moutons', 6), ('Int', 'canards', 9), ('Kanéngchen', 'lapins', 5), ('Trakter', 'tracteurs', 5)], 5, ('#6CA64F', '#DFF0C8', '#3F6B2A')))

# 9-10 le memory : douze cartes, le même dos partout (découpé de travers, il reste juste)
PAIRES = [('Kou', '#FBE7A8'), ('Schof', '#DDEFC4'), ('Schwäin', '#CFE9F5'), ('Hong', '#F6D9B4'), ('Päerd', '#F6D0DC'), ('Geess', '#E4DAF2')]
ORDRE = [(0, 1), (3, 0), (2, 1), (4, 1), (1, 0), (5, 1), (3, 1), (5, 0), (0, 0), (2, 0), (4, 0), (1, 1)]
assert len(set(ORDRE)) == 12
def memory(dos):
    o = ''
    for i, (p, image) in enumerate(ORDRE):
        w, k = PAIRES[p]; x, y = 24 + i % 3 * 54, 40 + i // 3 * 50
        o += f'<rect x="{x}" y="{y}" width="54" height="50" fill="{"#C41627" if dos else k}" stroke="{ENCRE}" stroke-width=".5" stroke-dasharray="{"none" if dos else "2.6 1.6"}"/>'
        if dos: o += f'<rect x="{x+4}" y="{y+4}" width="46" height="42" fill="none" stroke="#FFF3DC" stroke-width=".8"/>' + F.grange(x + 27, y + 40, .36)
        elif image: o += MOTS[w][1](x + 27, y + 26, 40)
        else: o += f'<text x="{x+27}" y="{y+27}" text-anchor="middle" font-family="Fredoka" font-size="{10 if len(w) < 7 else 8.6}" font-weight="600" fill="{ENCRE}">{article(w)}</text><text x="{x+27}" y="{y+36}" text-anchor="middle" font-size="4.600" fill="{ENCRE}">{MOTS[w][0]}</text>'
    return o
pages.append(tete('Le memory à découper', '') + plein(memory(False))
    + boite(12, 246, 186, 34, "<h3>Avant de jouer</h3><p style='margin:0'>Colle la feuille sur du carton fin. Découpe les douze cartes, mélange-les et pose-les, grange visible. À toi de réunir chaque animal et son nom !</p>", 'enc', 'font-size:12.6pt;line-height:1.28'))
pages.append(tete('Le dos des cartes', '') + plein(memory(True))
    + boite(12, 246, 186, 34, f"<h3>La règle, à deux</h3><p style='margin:0'>Retourne deux cartes. L'animal et son nom vont ensemble ? Dis le mot à voix haute, garde la paire et rejoue. Sinon, retourne-les : c'est à l'autre. Qui a le plus de paires gagne !</p>", 'enc', 'font-size:12.6pt;line-height:1.28'))

# 11 dessin pas à pas : un cochon
for a, f in (('Kierper', 'corps'), ('Kapp', 'tête'), ('Nues', 'nez'), ('Ouer', 'oreille'), ('Been', 'jambe'), ('Schwanz', 'queue')): assert f in trouve(TRAD, a)
ETP = [('de Kierper', 'le corps', 'Une grosse patate couchée.', '<path d="M8 50C8 30 28 26 48 27C70 28 80 36 80 52C80 70 66 76 44 76C20 76 8 68 8 50Z"/>'), ('de Kapp', 'la tête', 'Un rond, devant.', '<circle cx="74" cy="42" r="17"/>'),
       ("d'Nues", 'le nez', 'Un ovale, avec deux points.', '<path d="M74 47a8 6 0 1 0 16 0a8 6 0 1 0-16 0Z"/><path d="M79.500 46v2M84.500 46v2"/>'), ("d'Ouer", "l'oreille", 'Deux triangles pointus.', '<path d="M60 32L58 15L71 25ZM77 25L88 14L88 32Z"/>'),
       ("d'Been", 'la patte', 'Quatre petits rectangles.', '<path d="M18 72V90H27V75M31 76V90H40V76M50 76V90H59V75M62 74V90H71V68"/>'), ('de Schwanz', 'la queue', 'En tire-bouchon !', '<path d="M9 46Q0 48 1 40Q4 33 8 38Q9 45 0 43Q-4 40-3 34"/>')]
pages.append(pas_a_pas('Dessine un cochon', ETP, ['#F2A0A8', '#F9C9C9', '#DB7C88', '#F2A0A8', None, None], f'{ph("d" + chr(39) + "Schwäi wenzelen sech am Dreck")}<br>Les cochons se roulent dans la boue.', 'Ton cochon à toi', vb='-6 -10 108 118'))

# 12 le beurre, et la foire
pages.append(fabrique('Fais ton beurre toi-même', 'À chaque dessin, dis le mot luxembourgeois !', [('Schmant', '25 cl de crème entière, bien froide'), ('Glas', 'un bocal avec son couvercle'), ('Salz', 'une pincée'), ('Brout', 'pour goûter !')],
    [f'Verse la {o12("Schmant")} dans le {o12("Glas")}. Remplis-le à moitié, pas plus. Ferme bien le couvercle.', 'Secoue très fort, dix à quinze minutes. Chacun son tour : les bras fatiguent !', 'Tu entends « ploc » ? Une boule jaune flotte dans un liquide blanc.', f'Vide le liquide. Rince la boule à l\'eau froide, puis ajoute le {o12("Salz")}.', f'Étale ton {o12("Botter")} sur du {o12("Brout")}. {ph("aus Schmant gëtt Botter gemaach")}'],
    boite(12, 214, 186, 64, svg('-60 -46 120 96', pose('M-58 34Q-40 18 0 20T58 34Q30 48-4 46T-58 34Z', '#7A4B2E') + F.cochon(2, -4, 82, boue=True), 'float:right;width:62mm;height:50mm;margin:2mm 0 0 5mm') + f"<h3>Le marché des petits cochons</h3><p style='margin-bottom:1.6mm'>Un <b class='mt'>Fierkel</b>, c'est un bébé cochon. Un <b class='mt'>Maart</b>, c'est un marché. La <b class='rouge'>Fierkelsmaart</b>, c'est la grande foire de Rambrouch !</p><p style='margin-bottom:1.6mm'>Le <b>dimanche 4 avril</b>, tu pourras y voir des animaux, bricoler et te promener entre les stands.</p><p style='margin:0'>{ph('d' + chr(39) + 'Fierkel huet sech am Mätsch gewenzelt')} Le porcelet s'est roulé dans la gadoue.</p>", 'enc or', 'font-size:13pt;line-height:1.27')))

# 13 à ne pas manquer
cochon_ = '<g transform="translate(10.500 11) scale(.2)">' + F.cochon(0, 0, 100) + '</g>'; canard_ = '<g transform="translate(10.500 10.500) scale(.2)">' + F.canard(0, 0, 100) + '</g>'
poisson_ = '<path d="M2 11Q9 3 16 11L21 6V16L16 11Q9 19 2 11Z" fill="#1F7FC4"/><path d="M8 7.600Q10.5 11 8 14.400" fill="none" stroke="#fff" stroke-width="1.2"/>'
pages.append(calendrier('2027-04', 'Tes sorties d\'avril. Entoure celles qui te font envie, et montre-les à tes parents !',
    {4: [('Rambrouch', 'Fierkelsmaart, la foire', cochon_), ('Schifflange', 'brocante', '')], 9: [('Grevenmacher', 'heure du conte', '')], 17: [('Mamer', 'cirque : le Carnaval des animaux, dès 3 ans', ''), ('Ettelbruck', 'musique pour les tout-petits', '')],
     18: [('Marnach', 'les clowns Ha Ha Ha', ''), ('Mamer', 'encore le cirque', '')], 19: [('Esch', "spectacle, jusqu'au 20", '')], 24: [('Luxembourg', 'course de canards au Grund', canard_)], 25: [('Luxembourg', 'festival des familles, à la Philharmonie', '')]},
    {1: ('Abrëll', poisson_)},
    [(f'{ico(poisson_, 8)} Le 1er avril', f'{ph("looss dech net uschmieren, haut ass den éischten Abrëll!")}<br>Ne te fais pas avoir, c\'est le premier avril !'), (f'{ico(cochon_, 8)} Le 4 avril', 'La <b class="rouge">Fierkelsmaart</b>, à Rambrouch : lis la page 12. Des petits cochons, et bien plus !'),
     (f'{ico(canard_, 8)} Le 24 avril', f'{ph("hues de d" + chr(39) + "Int gesinn ënnerdauchen?")}<br>As-tu vu le canard plonger ? Ceux du Grund, eux, flottent : ils font la course !')]))

# 14 jo ou nee
CI, HE = '#BFE6F7', '#6CBF4B'
pages.append(jo_nee([("d'Schwäi wenzelen sech am Dreck", 'Les cochons se roulent dans la boue.', True, '', im(pose('M2 34Q10 28 30 29T56 34Q40 39 28 39T2 34Z', '#7A4B2E') + F.cochon(17, 24, 25, boue=True) + F.cochon(42, 25, 24, boue=True), CI, HE)),
    ("d'Päerd hunn de Plou gezunn", 'Les chevaux ont tiré la charrue.', False, "c'est un tracteur", im(F.tracteur(29, 21, 32), CI, HE)),
    ("d'Kanéngchen huet e muussege Pelz", 'Le lapin a un pelage tout doux.', True, '', im(J.lapin_(30, 21, 31), CI, HE)),
    ('eis al Sau krut erëm eng Dose Fierkelcher', 'Notre vieille truie a encore eu une douzaine de porcelets.', False, 'il y en a trois', im(F.cochon(15, 20, 26) + petit(34, 29, 12) + petit(48, 29, 12) + petit(41, 21, 12), CI, HE)),
    ('et héiert een d' + chr(39) + 'Geessen am Stall meckeren', "On entend les chèvres bêler dans l'étable.", False, 'ce sont des poules', im(F.poule(16, 23, 24) + F.poule(42, 23, 24), '#C98B52', '#F0CC62')),
    ('ech hunn eng hallef Dosen Eeër kaaft', "J'ai acheté une demi-douzaine d'œufs.", True, '', im(''.join(A.oeuf(x, y, 12) for y in (14, 27) for x in (16, 29, 42))))]))

# 15 mots croisés en images
g15 = '<g transform="translate(86 64) scale(1.28 .8)"><path d="M-62 0V-44L-42-64L0-78L42-64L62-44V0Z" fill="#fff" stroke="#B5352A" stroke-width="2.6" stroke-linejoin="round"/><path d="M-62-44H62M0-44V0M-42-64H42" fill="none" stroke="#B5352A" stroke-width="1.4"/></g>'
pages.append(croises_images(['Trakter', 'Scheier', 'Schwäin', 'Fierkel', 'Päerd', 'Geess', 'Schof', 'Hong', 'Kou'], 'Qui dort dans la grange ?', 'Dessine un animal dans chaque box, puis écris son nom dessous.', svg('0 0 172 66', g15, 'position:absolute;left:7mm;bottom:4mm;width:172mm;height:66mm')))

solutions([('6', '<b>zwee</b> (2) fois.'), ('7', SOL['diff'] + '.'), ('8', SOL['compte'] + '.'), ('14', SOL['vf'])])

# 16 pour les parents. 29 touches pour 40 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
photo = '<rect width="60" height="30" fill="#BFE6F7"/><rect y="20" width="60" height="10" fill="#6CBF4B"/>' + pose('M8 26Q16 20 32 20T54 26Q40 30 28 30T8 26Z', '#7A4B2E') + F.cochon(30, 15, 25, c='#F9C9C9', k='#E59AA4', boue=True)
pages.append(parents('n04', 'conzefenn_haut', 'Jouez, puis écrivez.', "Une partie de memory, un beurre à secouer, une foire à visiter. Et pour écrire en luxembourgeois, votre téléphone peut vous aider.", 'Tom', pp(TOM, 0, 0, 1), photo, "D'Fierkel <u>h</u>",
    'Tom a photographié un porcelet. Répondez :', "D'Fierkel huet sech am Mätsch gewenzelt.", 29, 'Am Bësch, dans la forêt', '<b>Et toi ?</b> Une lettre manque ! Trouve-la sur le clavier.', [('Päerd', 'ä'), ('Stréi', 'é'), ('Mëllech', 'ë')]))
E.ecrire(ICI, 'Wuertschatz n° 4, Um Bauerenhaff', 'Wuertschatz · n° 4')
