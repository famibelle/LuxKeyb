#!/usr/bin/env python3
"""Numéro 5 du magazine pour enfants, « Am Bësch » (mai 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py n05

Toutes les phrases luxembourgeoises viennent du LOD, au mot près. Les jeux sont dans serie_enfants.py, les bêtes dans foret.py."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
import math
from serie_enfants import *
import serie_enfants as E
import foret as T
LIEUX.update({3: 'mellerdall_commun', 6: 'pafendall_commun', 7: 'hohllay_commun', 8: 'mellerdall_commun', 9: 'ourdall_commun', 10: 'ourdall_commun', 11: 'hohllay_commun', 12: 'ansebuerg_commun', 13: 'esch_sauer_commun', 14: 'kallektuffquell_commun', 15: 'wollefsschlucht_commun'})
SUJETS.update({3: ('arbre', '#2F6E44', 26), 11: ('crayon', '#C41627', 25)})
grandsapin = lambda x, y, k: f'<g transform="translate({x} {y}) scale({k})">' + pose('M-7-20H7V2H-7Z', '#7A4B2E') + ''.join(pose(f'M0 {a}L{b} {c}H{-b}Z', q) for a, b, c, q in ((-70, 40, -14, '#2F6E44'), (-100, 33, -46, '#3B8152'), (-126, 25, -78, '#4C9A64'))) + '</g>'
foret_ = lambda x, y, t: ''.join(grandsapin(x + a * t, y + t * .42, t * k) for a, k in ((-.3, .0052), (.3, .0056), (0, .0068)))
papil = lambda x, y, t: J.papillon(x, y, t)
mots({'Bam': ('arbre', J.arbre_), 'Dännebam': ('sapin', T.sapin), 'Kaweechelchen': ('écureuil', T.ecureuil), 'Fuuss': ('renard', T.renard), 'Réi': ('chevreuil', T.chevreuil), 'Kéiseker': ('hérisson', J.herisson), 'Eil': ('hibou', T.hibou), 'Spiecht': ('pic', T.pic),
      'Champignon': ('champignon', T.champignon), 'Blat': ('feuille', T.feuille_), 'Eechel': ('gland', T.gland), 'Hieselnoss': ('noisette', T.noisette), 'Spann': ('araignée', T.araignee), 'Zelt': ('tente', T.tente), 'Far': ('fougère', T.fougere), 'Päiperlek': ('papillon', papil),
      'Schleek': ('escargot', J.escargot), 'Vull': ('oiseau', J.oiseau), 'Pabeier': ('papier', T.papier), 'Pech': ('ruban adhésif', T.ruban), 'Schéier': ('ciseaux', T.ciseaux_), 'Bësch': ('forêt', foret_), 'Lupp': ('loupe', T.loupe_)})

# 1 couverture : l'écureuil sur sa souche, le renard, le hérisson
c1 = grandsapin(182, 236, 1.02) + grandsapin(18, 232, .82) + pose('M-2 240Q60 226 112 234T212 230V299H-2Z', '#5E9A3C') + T.fougere(196, 246, 44) + sol(66, 268, 40, 4)
c1 += pose('M36 226H96L104 268Q66 280 28 268Z', '#8A5433') + pose(rond(66, 226, 31, 8), '#E3C48C') + plat(rond(66, 226, 21, 5), '#CDA366') + plat(rond(66, 226, 10, 2.4), '#E3C48C') + T.ecureuil(66, 188, 82) + T.gland(97, 192, 20)
c1 += sol(148, 270, 44, 4) + T.renard(148, 236, 74) + sol(120, 291, 17, 2.4) + J.herisson(120, 279, 32) + sol(26, 292, 15, 2.2) + T.champignon(26, 275, 36) + T.champignon(44, 283, 20) + J.papillon(120, 172, 19, r=12)
pages.append(couverture(('#BFE3A0', '#B31224', '#16301C'), 'Enfants', 'Le magazine pour jouer en luxembourgeois', 'N° 5 · Mai 2027 · Mensuel · Gratuit', 'Am Bësch', ['Un domino à découper', 'Un tableau de feuilles', 'Qui habite dans la forêt ?'], 'mellerdall_haut', 0, c1))

# 2 bienvenue
c = sol(34, 287, 16, 2) + T.ecureuil(34, 272, 32) + sol(74, 287, 14, 1.8) + J.herisson(74, 278, 25) + sol(110, 287, 9, 1.8) + T.champignon(110, 276, 24) + sol(144, 287, 16, 2) + T.renard(144, 272, 33)
pages.append(bienvenue('hohllay_commun', c, f"<p>En mai, la forêt est toute verte. Marche sans bruit et écoute : {ph('d' + chr(39) + 'Blieder raschelen am Wand')} Les feuilles bruissent dans le vent.</p><p><b class='mt'>Am Bësch</b>, c'est « dans la forêt ». Prends un crayon, on part en promenade !</p>",
    [(3, 'Le labyrinthe de l\'écureuil', 'crayon', CIEL), (4, 'Dans la forêt', 'oeil', SAPIN), (6, 'La carte du numéro', 'oeil', VIOLET), (7, 'Les sept différences', 'oeil', ROUGE), (8, 'Compte dans le sous-bois', 'crayon', SAPIN), (9, 'Le domino à découper', 'ciseaux', ORANGE), (11, 'Dessine un hérisson', 'crayon', BRUN),
     (12, 'Un tableau de feuilles', 'oeil', NUIT), (13, 'À ne pas manquer', 'cartes', ROUGE), (14, 'Jo ou Nee ? Et les solutions', 'crayon', SAPIN), (15, 'Les mots croisés en images', 'crayon', CIEL), (16, 'Pour les parents, et un jeu pour toi', 'oeil', GRIS)]))

# 3 labyrinthe
lod("d'Kaweechelchen huet eng Eechel fonnt")
pages.append(labyrinthe("Le labyrinthe de l'écureuil", "Aide l'écureuil à trouver son repas. Note les lettres que tu croises en chemin.", T.ecureuil(20, 61, 25) + T.gland(187, 200, 18), 'ENGEECHEL', ['Eng', 'Eechel'],
    f'<h3>Tu as trouvé ?</h3><p style="margin:0">Alors tu sais ce que mange l\'écureuil ! Lis la phrase entière à voix haute :<br>{ph("d" + chr(39) + "Kaweechelchen huet eng Eechel fonnt")} L\'écureuil a trouvé un gland.</p>'))

# 4-5 imagier : une clairière sur deux pages, quinze mots
c = '<rect x="-1" y="-1" width="422" height="299" fill="#BFE6F7"/>' + ''.join(nuage(x, y, k) for x, y, k in ((120, 74, 1), (256, 100, .9), (398, 84, 1.1)))
c += ''.join(colline(y, a, k, 422, 299, f) for y, a, k, f in ((126, 8, '#B5DC8A', 1), (142, 6, '#8CC56A', 3))) + ''.join(grandsapin(x, y, k) for x, y, k in ((108, 158, .42), (134, 160, .5), (206, 158, .46), (232, 160, .54), (290, 158, .44), (356, 160, .5))) + pose('M-2 162Q100 150 210 160T424 156V300H-2Z', '#5E9A3C')
c += pose('M196 300Q250 262 236 232Q222 204 300 190Q352 182 424 188V200Q352 194 312 204Q258 218 268 238Q276 268 244 300Z', '#E3C48C')
c += ombre_(40, 190, 30) + J.arbre_(40, 132, 124) + T.hibou(62, 145, 34) + ombre_(114, 192, 18) + grandsapin(114, 191, .6) + ombre_(170, 186, 26) + T.tente(170, 170, 46)
c += ombre_(48, 246, 25) + T.renard(48, 222, 54) + ombre_(122, 240, 17) + J.herisson(122, 226, 34) + ombre_(170, 246, 12) + T.champignon(170, 231, 32) + T.gland(90, 222, 19) + T.feuille_(84, 260, 25) + ombre_(138, 270, 14) + J.escargot(138, 261, 26)
c += ombre_(262, 188, 19) + T.chevreuil(262, 164, 52) + pose('M334 96H346V196H330Z', '#7A4B2E') + pose(rond(338, 92, 30, 24), '#3F8230') + pose(rond(318, 104, 17), '#4F9A3C') + pose(rond(360, 104, 18), '#4F9A3C') + T.pic(322, 148, 40)
c += f'<path d="M398 100V150" stroke="#fff" stroke-width=".7"/>' + T.araignee(398, 158, 24) + pose('M364 96Q390 92 424 96V103Q390 100 364 103Z', '#7A4B2E') + ombre_(302, 250, 18) + T.ecureuil(302, 229, 46) + T.noisette(357, 238, 20) + ombre_(398, 262, 17) + T.fougere(398, 244, 42) + J.papillon(362, 216, 20)
pages += imagier('Dans la forêt', 'Montre un dessin et dis son nom à voix haute.', c, dict(Bam=(36, 194), Eil=(74, 168), Dännebam=(116, 195), Zelt=(172, 190), Fuuss=(48, 250), Kéiseker=(122, 243), Champignon=(172, 250), Eechel=(90, 234), Blat=(84, 274), Schleek=(138, 273), Réi=(262, 192), Spiecht=(332, 198), Spann=(398, 173), Kaweechelchen=(302, 254), Hieselnoss=(357, 251), Far=(398, 266)),
    "<b>À toi !</b> Qui fait « toc, toc, toc » sur le tronc ? Et qui sort seulement la nuit ?", f"{ph('d' + chr(39) + 'Kanner hunn um Bëschwee e Réi erbléckst')}<br>Les enfants ont aperçu un chevreuil sur le chemin.")

# 6 la carte
carte_du_numero('Pad', 'sentier', 'chassecroise', {1: 1, 2: 1})
def nb(n, w, f): return f'<span class="chif">{n}</span><b class="mt">{w}</b><small>{f}</small>'
pages.append('<div class="ouv">' + bandeau(104, pos='0% 55%') + ouverture(GESTE[6], 'La carte du numéro', '') + '</div>' + carte_lue('pad', 134, 40, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(118, [('Le nombre : 3', 'P, A, D.'), ('La scène', 'Un soir en bas.'), ('Le mot', 'Lis-le fort !'), ('Le jeu', 'Wuertplaz.'), ('Trois étoiles', 'Elle est rare.')])
 + boite(12, 134, 120, 68, """<h3>Derrière la carte, un vrai lieu</h3><p style="margin-bottom:2mm">Tu le reconnais ? C'est le <b class="rouge">Pafendall</b>, le Pfaffenthal en français. Ce quartier de la ville de Luxembourg est tout au fond de la vallée.</p><p style="margin-bottom:2mm">Pour monter à la ville haute, tu as le choix : un <b class="mt">Pad</b>, et tu as chaud aux jambes. Ou l'ascenseur géant, et tu as des papillons dans le ventre !</p><p style="margin:0"><b>Sur place</b>, colle ton nez à la vitre : on voit les arbres d'en haut.</p>""", 'enc or', 'font-size:12.8pt;line-height:1.25')
 + boite(138, 134, 60, 68, '<h3>Trois repères</h3>' + reperes_lieu([('71 m', 'la hauteur de l\'ascenseur.'), ('30 s', 'pour monter tout en haut.'), ('0 €', 'le prix du voyage.')], '#C41627'), 'enc')
 + boite(12, 206, 120, 33, '<p style="margin-bottom:0"><b>Combien de lettres a le mot Pad ?</b></p><div class="ch lant">' + ''.join(f'<div>{x}<i></i></div>' for x in (nb(2, 'zwee', 'deux'), nb(3, 'dräi', 'trois'), nb(4, 'véier', 'quatre'))) + '</div>')
 + boite(138, 206, 60, 33, f"""<div class="gros" style="font-size:20pt">de Pad</div><div class="gsens" style="margin:0 0 1mm;font-size:12pt;line-height:1.1">le sentier</div><p style="margin:0;font-size:10.4pt;line-height:1.16">{ph("de Pad an eisem Gaart huet d'Form vun engem S")}<br>Dans notre jardin, le sentier a la forme d'un S.</p>""")
 + boite(12, 242, 116, 38, flashcode('n05', 'Pad') + "<h3>Prends la carte !</h3><p style='margin:0 0 1.4mm'>Dans l'application, ouvre ton carnet, touche <b>Recevoir</b> et vise ce code.</p><p style='margin:0'>Ou gagne-la en jouant à <b>Wuertplaz</b>.</p>", 'enc', 'font-size:12.2pt;line-height:1.22')
 + boite(134, 246, 64, 34, '<h3>Dessine un sentier</h3>', 'cadre'))

# 7 les sept différences : le campement
def camp(v):
    o = '<rect width="186" height="108" fill="#BFE6F7"/>' + (soleil(166, 15, 6.5) if v('soleil') else '') + nuage(60, 15, .9) + nuage(122, 12, .7) + colline(46, 4, '#A4D65E', 188, 108, 1) + ''.join(grandsapin(x, y, k) for x, y, k in ((14, 68, .44), (40, 66, .36), (148, 66, .4), (174, 68, .46))) + (grandsapin(66, 66, .34) if v('sapin') else '') + pose('M-1 64Q60 58 110 64T188 62V109H-1Z', '#5E9A3C')
    o += ombre_(100, 73, 21) + T.tente(100, 59, 38, c='#F2A32E' if v('tente') else '#1F7FC4') + ombre_(150, 78, 16) + (T.chevreuil(150, 62, 34) if v('reh') else T.renard(150, 63, 32)) + ombre_(28, 84, 12) + pose('M18 70H38L40 84H16Z', '#8A5433') + pose(rond(28, 70, 10, 2.6), '#E3C48C') + (T.hibou(28, 58, 23) if v('hibou') else '')
    o += ombre_(58, 101, 11) + J.herisson(58, 92, 22) + (T.gland(80, 97, 10) if v('gland') else '') + ombre_(118, 101, 8) + T.champignon(118, 91, 21, p=v('pois')) + ombre_(162, 103, 10) + T.fougere(162, 93, 21) + J.papillon(128, 34, 11)
    return o
pages.append(differences(camp, [('le soleil', 'soleil'), ('un sapin', 'sapin'), ('la couleur de la tente', 'tente'), ('le chevreuil', 'reh'), ('le hibou', 'hibou'), ('le gland', 'gland'), ('les pois du champignon', 'pois')]))

# 8 compter
pages.append(compter('Compte dans le sous-bois', 'Compte chaque sorte et écris le nombre en luxembourgeois.', [('Eechel', 'glands', 9), ('Champignon', 'champignons', 6), ('Kéiseker', 'hérissons', 5), ('Blat', 'feuilles', 8), ('Kaweechelchen', 'écureuils', 5), ('Hieselnoss', 'noisettes', 7)], 3, ('#6CA64F', '#E4F0CF', '#3F6B2A')))

# 9-10 le domino : douze pièces en boucle, l'image à gauche, le mot de la pièce suivante à droite
BOUCLE = [('Fuuss', '#CFE9F5'), ('Eil', '#FBE7A8'), ('Bam', '#F6D9B4'), ('Spann', '#E4DAF2'), ('Zelt', '#DDEFC4'), ('Kéiseker', '#F6D0DC'), ('Blat', '#FBE7A8'), ('Réi', '#DDEFC4'), ('Schleek', '#CFE9F5'), ('Eechel', '#E4DAF2'), ('Spiecht', '#F6D9B4'), ('Champignon', '#CFE9F5')]
MELE = [3, 8, 0, 6, 10, 2, 11, 5, 1, 9, 4, 7]; assert sorted(MELE) == list(range(12))
def domino(dos):
    o = ''
    for i, k in enumerate(MELE):
        w, f = BOUCLE[k]; s = BOUCLE[(k + 1) % 12][0]; x, y = 15 + i % 2 * 90, 42 + i // 2 * 33
        o += f'<rect x="{x}" y="{y}" width="90" height="33" fill="{"#2F6E44" if dos else "#FFFDF6"}" stroke="{ENCRE}" stroke-width=".5" stroke-dasharray="{"none" if dos else "2.6 1.6"}"/>'
        if dos: o += f'<rect x="{x+3}" y="{y+3}" width="84" height="27" fill="none" stroke="#DDEFC4" stroke-width=".7"/>' + ''.join(T.sapin(x + a, y + 16.5, 19) for a in (22, 45, 68))
        else: o += f'<rect x="{x+.4}" y="{y+.4}" width="40" height="32.200" fill="{f}"/>' + MOTS[w][1](x + 20.5, y + 16.5, 27) + trait(f'M{x+41} {y+4}V{y+29}', .8) + f'<text x="{x+65.5}" y="{y+16.500}" text-anchor="middle" font-family="Fredoka" font-size="{8 if len(s) < 7 else 6.2}" font-weight="600" fill="{ENCRE}">{article(s)}</text><text x="{x+65.500}" y="{y+24}" text-anchor="middle" font-size="4.600" fill="{ENCRE}">{MOTS[s][0]}</text>'
    return o
pages.append(tete('Le domino à découper', '') + plein(domino(False))
    + boite(12, 246, 186, 34, "<h3>Avant de jouer</h3><p style='margin:0'>Colle la feuille sur du carton fin, puis découpe les douze pièces. À gauche, une image. À droite, un mot : c'est le nom d'une autre image. À toi de les mettre bout à bout !</p>", 'enc', 'font-size:12.6pt;line-height:1.28'))
pages.append(tete('Le dos des pièces', '') + plein(domino(True))
    + boite(12, 246, 186, 34, "<h3>La règle, à deux ou trois</h3><p style='margin:0'>Partagez les pièces et posez-en une. Chacun son tour, pose l'image qui va avec le mot, en le disant fort. Tu ne peux pas ? Passe ton tour. Bien joué, le serpent se mord la queue !</p>", 'enc', 'font-size:12.6pt;line-height:1.28'))

# 11 dessin pas à pas : un hérisson
for a, f in (('Kierper', 'corps'), ('Schnuff', 'museau'), ('Nues', 'nez'), ('Ouer', 'oreille'), ('Been', 'jambe'), ('Pick', 'pique')): assert f in trouve(TRAD, a), a
ETP = [('de Kierper', 'le corps', 'Une demi-pomme posée à plat.', '<path d="M8 74C6 40 24 22 46 22C68 22 80 42 80 74Z"/>'), ("d'Schnuff", 'le museau', 'Une pointe arrondie, devant.', '<path d="M75 46Q84 52 98 64Q98 74 80 74Q80 58 75 46Z"/>'),
       ("d'Nues", 'le nez', 'Un petit rond, tout au bout.', '<circle cx="98" cy="66" r="4"/>'), ("d'Ouer", "l'oreille", 'Un rond sur le côté.', '<circle cx="68" cy="50" r="6.500"/>'),
       ("d'Been", 'la patte', 'Deux petits pieds.', '<path d="M22 74V83H36V74ZM56 74V83H70V74Z"/>'), ('de Pick', 'le piquant', 'Des traits partout. Vas-y !', '<path d="M9 54L-2 48M13 40L3 31M22 30L15 18M34 24L31 11M47 22L49 9M59 26L66 14M68 33L78 23M24 60L16 53M26 44L19 36M38 38L34 28M36 56L29 48M50 40L50 30M50 58L45 49M20 70L10 65"/>')]
pages.append(pas_a_pas('Dessine un hérisson', ETP, ['#9A6A42', '#E3BE8C', '#3A2214', '#E3BE8C', '#C79A6B', None], f'{ph("de Kéiseker huet eng spatz Schnuff")}<br>Le hérisson a un museau pointu.', 'Ton hérisson à toi', vb='-6 -6 114 100'))

# 12 le tableau de feuilles
pages.append(fabrique('Un tableau de feuilles', 'À chaque dessin, dis le mot luxembourgeois !', [('Blat', 'des feuilles tombées, de toutes les formes'), ('Pabeier', 'une grande feuille blanche'), ('Schéier', 'à bouts ronds'), ('Pech', 'un rouleau')],
    [f'Ramasse des feuilles par terre : une grande {o12("Blat")}, des petites, des rondes. Laisse celles des arbres !', "Glisse-les dans un gros livre, entre deux essuie-tout. Attends une semaine. Oui, c'est long.", f'Pose-les sur le {o12("Pabeier")}. Un ventre, deux ailes, une queue : quelle bête vois-tu ?', f'Fixe chaque feuille avec du {o12("Pech")}. Il faut couper ? Prends les {o12("Schéier")}.', 'Dessine les pattes et le nez au feutre. Donne un nom à ta bête, et accroche-la !'],
    coche('La chasse au trésor, en forêt', ['Blat', 'Dännebam', 'Far', 'Schleek', 'Spann', 'Vull']) + boite(142, 214, 56, 64, f"<h3>Pas touche !</h3><p style='margin:0'>{ph('pléck dee Champignon net, en ass gëfteg!')} Ne cueille pas ce champignon, il est toxique ! Regarde, et garde les mains dans les poches.</p>", 'enc', 'font-size:12.4pt;line-height:1.26')))

# 13 à ne pas manquer
fus = '<path d="M11 1Q16 6 15 14H7Q6 6 11 1Z" fill="#C41627"/><path d="M7 11L3 17H7ZM15 11L19 17H15Z" fill="#1F7FC4"/><circle cx="11" cy="8" r="2" fill="#fff"/><path d="M8.500 15H13.500L11 21Z" fill="#F2A32E"/>'
eur = '<rect x="1" y="4" width="20" height="13" fill="#1B3F94"/>' + ''.join(f'<circle cx="{11+4.4*math.cos(a*math.pi/6):.1f}" cy="{10.5+4.4*math.sin(a*math.pi/6):.1f}" r=".8" fill="#FFD617"/>' for a in range(12))
aig = '<path d="M3 19L15 7" stroke="#6E7C86" stroke-width="1.8" stroke-linecap="round"/><circle cx="16.500" cy="5.500" r="2.200" fill="none" stroke="#6E7C86" stroke-width="1.4"/><path d="M17 5Q23 11 15 13T13 20" fill="none" stroke="#C41627" stroke-width="1.2"/>'
pages.append(calendrier('2027-05', 'Tes sorties de mai. Entoure celles qui te font envie, et montre-les à tes parents !',
    {1: [('Diekirch', "voitures de sport, jusqu'au 16", '')], 2: [('Roeser', 'on court pour la nature', '')], 5: [('Luxembourg', 'djembé parent-enfant, dès 3 ans', '')], 13: [('Esch', 'spectacle de jonglage', '')], 15: [('Niederanven', 'aquarelle pour enfants', '')], 21: [('Useldange', 'concours de fusées', fus)],
     22: [('Niederanven', 'couture pour enfants', aig), ('Diekirch', "marche, jusqu'au 23", '')], 26: [('Differdange', "sculpteurs au travail, jusqu'au 6 juin", '')], 30: [('Schifflange', 'brocante', '')]},
    {9: ('Europadag', eur)},
    [(f'{ico(eur, 8)} Le 9 mai', "C'est la <b class='rouge'>journée de l'Europe</b>, et un jour férié au Luxembourg. Combien d'étoiles sur le drapeau ? Compte-les !"), (f'{ico(fus, 8)} Le 21 mai', "Des élèves lancent des fusées à Useldange. Compte à rebours : <b class='mt'>dräi</b>, <b class='mt'>zwee</b>, <b class='mt'>eent</b>… Pfiou !"),
     (f'{ico(aig, 8)} Le 22 mai', "À Niederanven, on apprend à coudre. Demande à tes parents s'il faut s'inscrire.")]))

# 14 jo ou nee
CI, HE = '#BFE6F7', '#5E9A3C'
pages.append(jo_nee([("d'Kaweechelchen huet eng Eechel fonnt", "L'écureuil a trouvé un gland.", True, '', im(T.ecureuil(23, 19, 31) + T.gland(43, 26, 12), CI, HE)),
    ("d'Kanner hunn um Bëschwee e Réi erbléckst", 'Les enfants ont aperçu un chevreuil.', False, "c'est un renard", im(T.renard(29, 19, 32), CI, HE)),
    ('pléck dee Champignon net, en ass gëfteg!', 'Ne cueille pas ce champignon, il est toxique !', True, '', im(T.champignon(29, 20, 30), CI, HE)),
    ("d'Eidechs ass an enger Spléck vun der Mauer verschwonnen", 'Le lézard a disparu dans une fente du mur.', False, "c'est un escargot", im('<rect width="58" height="33" fill="#D9C7A8"/>' + ''.join(trait(d, .6, '#9A8660') for d in ('M0 11H58', 'M0 22H58', 'M14 0V11M40 0V11M27 11V22M50 11V22M6 11V22M18 22V33M44 22V33')) + J.escargot(29, 22, 24), '#D9C7A8', HE)),
    ('hënt war e Fuuss beim Héngerstall', 'Cette nuit, un renard est venu près du poulailler.', False, "c'est un hérisson", im('<path d="M34 34V12L46 3L58 12V34Z" fill="#B5352A"/><path d="M41 34V20H51V34Z" fill="#5A1A12"/>' + J.herisson(17, 24, 24), '#2B4A78', '#3F6B2A')),
    ('aus de Raupe gi Päiperleken', 'Les chenilles deviennent des papillons.', True, '', im(J.ver(16, 26, 20, c='#5DA83F') + trait('M27 20H33M31 17.500L34 20L31 22.500', 1, ENCRE) + J.papillon(45, 18, 22), CI, HE))]))

# 15 mots croisés en images
g15 = '<g transform="translate(86 0)">' + pose('M-9 66V26H9V66Z', '#fff', 0).replace('fill="#fff"', 'fill="#fff" stroke="#7A4B2E" stroke-width="1.6"') + '<path d="M-60 40Q-74 26-56 18Q-54 4-34 8Q-20-6 0 3Q20-6 34 8Q54 4 56 18Q74 26 60 40Q36 50 10 42H-10Q-36 50-60 40Z" fill="#fff" stroke="#2F6E44" stroke-width="1.8"/><ellipse cx="0" cy="52" rx="4.500" ry="5.500" fill="none" stroke="#7A4B2E" stroke-width="1.2"/></g>'
pages.append(croises_images(['Champignon', 'Kéiseker', 'Eechel', 'Spiecht', 'Schleek', 'Spann', 'Fuuss', 'Zelt', 'Blat'], "Qui habite dans l'arbre ?", 'Dessine tes animaux dans les feuilles et dans le trou, puis écris leurs noms.', svg('0 0 172 66', g15, 'position:absolute;left:7mm;bottom:3mm;width:172mm;height:66mm')))

solutions([('6', '<b>dräi</b> (3) lettres.'), ('7', SOL['diff'] + '.'), ('8', SOL['compte'] + '.'), ('14', SOL['vf'])])

# 16 pour les parents : nombre de touches compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
photo = '<rect width="60" height="30" fill="#BFE6F7"/><rect y="20" width="60" height="10" fill="#5E9A3C"/>' + T.ecureuil(26, 14, 24) + T.gland(42, 19, 9)
pages.append(parents('n05', 'mellerdall_haut', 'Marchez, puis écrivez.', "Une chasse au trésor en forêt, un domino, des feuilles à faire sécher. Et pour écrire en luxembourgeois, votre téléphone peut vous aider.", 'Léa', pp(LEA, 0, 0, 1), photo, "D'Kaweechelchen <u>h</u>",
    'Léa a photographié un écureuil. Répondez :', "D'Kaweechelchen huet eng Eechel fonnt.", 22, "Um Waasser, au bord de l'eau", '<b>Et toi ?</b> Une lettre manque ! Trouve-la sur le clavier.', [('Kéiseker', 'é'), ('Dännebam', 'ä'), ('Bësch', 'ë')]))
E.ecrire(ICI, 'Wuertschatz n° 5, Am Bësch', 'Wuertschatz · n° 5')
