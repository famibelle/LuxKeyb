#!/usr/bin/env python3
"""Numéro 3 du magazine pour enfants, « Am Gaart » (mars 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py n03

Toutes les phrases luxembourgeoises viennent du LOD, au mot près. Les jeux sont dans serie_enfants.py, les dessins dans jardin.py et manger.py."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_enfants import *
import serie_enfants as E
LIEUX.update({3: 'ourdall_commun', 6: 'kallektuffquell_commun', 7: 'ansebuerg_commun', 8: 'napoleonsgaart_commun', 9: 'mellerdall_commun', 10: 'mellerdall_commun', 11: 'hohllay_commun', 12: 'ansebuerg_commun', 13: 'veianen_commun', 14: 'ourdall_commun', 15: 'conzefenn_commun'})
SUJETS.update({3: ('abeille', '#E8A02E', 27), 11: ('crayon', '#C4560A', 25)})
pot_ = lambda x, y, t: J.pot(x, y, t)
mots({'Blumm': ('fleur', J.marguerite), 'Tulp': ('tulipe', J.tulipe), 'Sonneblumm': ('tournesol', J.tournesol), 'Bam': ('arbre', J.arbre_), 'Nascht': ('nid', J.nid), 'Vull': ('oiseau', J.oiseau), 'Päiperlek': ('papillon', J.papillon),
      'Himmelsdéierchen': ('coccinelle', J.coccinelle), 'Kéiseker': ('hérisson', J.herisson), 'Schleek': ('escargot', J.escargot), 'Fräsch': ('grenouille', J.grenouille), 'Wuerm': ('ver', J.ver), 'Eemer': ('seau', J.seau), 'Schëpp': ('pelle', J.pelle),
      'Géisskan': ('arrosoir', J.arrosoir), 'Zalot': ('salade', A.salade), 'Muert': ('carotte', A.carotte), 'Tomat': ('tomate', A.tomate), 'Kalbass': ('citrouille', J.citrouille), 'Sonn': ('soleil', J.soleil_), 'Som': ('semence', J.graines),
      'Buedem': ('terre', lambda x, y, t: J.pot(x, y, t, c='#7A4B2E')), 'Waasser': ('eau', J.goutte), 'Blummendëppen': ('pot à fleurs', J.pot)})

# 1 couverture : l'arrosoir géant et les fleurs, le hérisson et l'escargot passent
c1 = sol(105, 291, 104, 5) + pose('M-2 262Q50 250 105 258T212 256V299H-2Z', '#7A4B2E') + ''.join(plat(rond(x, y, 1.6, 1), '#A56B3C') for x, y in ((14, 272), (44, 280), (77, 270), (120, 284), (150, 270), (182, 282), (199, 268)))
c1 += J.tournesol(26, 222, 92) + J.tulipe(56, 238, 58) + J.marguerite(80, 242, 48) + J.tulipe(98, 247, 40, c='#F2B632') + sol(154, 262, 34, 3) + J.arrosoir(150, 210, 104, eau=True)
c1 += J.papillon(72, 172, 27, r=-14) + J.abeille_(180, 146, 18) + sol(52, 291, 24) + J.herisson(52, 278, 46) + sol(130, 292, 19) + J.escargot(130, 281, 36) + sol(182, 291, 13) + J.grenouille(182, 281, 28)
pages.append(couverture(('#FFC72E', '#C41627', '#3A1A08'), 'Enfants', 'Le magazine pour jouer en luxembourgeois', 'N° 3 · Mars 2027 · Mensuel · Gratuit', 'Am Gaart', ['Six étiquettes pour ton jardin', 'Fais pousser un tournesol', 'Où chercher des œufs de Pâques'], 'kallektuffquell_haut', 0, c1))

# 2 bienvenue
c = sol(34, 286, 17, 2) + J.herisson(34, 277, 30) + sol(76, 287, 9, 1.4) + J.pot(76, 281, 15) + J.tulipe(76, 268, 19) + sol(108, 287, 12, 2) + J.escargot(108, 280, 24) + sol(142, 288, 12, 2) + J.arrosoir(142, 275, 32, inv=True)
pages.append(bienvenue('ansebuerg_commun', c, f"<p>Le 20 mars, c'est le printemps ! Les bourgeons s'ouvrent, les animaux se réveillent. {ph('am Fréijoer lieft d' + chr(39) + 'Natur nees op')} Au printemps, la nature revit.</p><p><b class='mt'>Am Gaart</b>, c'est « au jardin ». Pas de jardin ? Un pot sur la fenêtre suffit !</p>",
    [(3, "Le labyrinthe de l'abeille", 'crayon', CIEL), (4, 'Au jardin', 'oeil', SAPIN), (6, 'La carte du numéro', 'oeil', VIOLET), (7, 'Les sept différences', 'oeil', ROUGE), (8, 'Compte dans la serre', 'crayon', SAPIN), (9, 'Six étiquettes à découper', 'ciseaux', ORANGE), (11, 'Dessine un papillon', 'crayon', BRUN),
     (12, 'Fais pousser un tournesol', 'oeil', NUIT), (13, 'À ne pas manquer', 'cartes', ROUGE), (14, 'Jo ou Nee ? Et les solutions', 'crayon', SAPIN), (15, 'Les mots croisés en images', 'crayon', CIEL), (16, 'Pour les parents, et un jeu pour toi', 'oeil', GRIS)]))

# 3 labyrinthe
PH3 = 'kuck emol déi Bei um Kléi!'; lod(PH3)
pages.append(labyrinthe("Le labyrinthe de l'abeille", "Mène l'abeille à la fleur. Note les lettres que tu croises en chemin.", J.abeille_(22, 58, 21) + J.marguerite(188, 196, 24), 'KUCKEMOLDÉI', ['Kuck', 'emol', 'déi'],
    f'<h3>Tu as trouvé ?</h3><p style="margin:0">Voici la phrase entière : lis-la à voix haute !<br>« <b class="rouge">… Bei um Kléi!</b> » Regarde donc l\'abeille sur le trèfle ! <b class="mt">D\'Bei</b>, c\'est l\'abeille.</p>'))

# 4-5 imagier : un seul jardin sur deux pages, quinze mots
c = '<rect x="-1" y="-1" width="422" height="299" fill="#BFE6F7"/>' + ''.join(nuage(x, y, k) for x, y, k in ((120, 62, 1.1), (232, 96, .9), (392, 88, 1.2)))
c += ''.join(colline(y, a, k, 422, 299, f) for y, a, k, f in ((132, 9, '#B5DC8A', 1), (152, 7, '#8CC56A', 3)))
c += ''.join(pose(f'M{x} 206V158L{x+5} 151L{x+10} 158V206Z', '#F7F2E6') for x in range(-2, 424, 15)) + pose('M-2 166H424V171H-2ZM-2 190H424V195H-2Z', '#E8DCC0') + pose('M-2 199Q100 193 210 199T424 198V300H-2Z', '#6CBF4B')
def planche(x0, x1, y0, y1): return pose(f'M{x0+5} {y0}H{x1-5}L{x1} {y1}H{x0}Z', '#7A4B2E') + ''.join(trait(f'M{x0+4} {y}H{x1-4}', .8, '#5E3820') for y in range(y0 + 7, y1 - 2, 8))
c += planche(84, 146, 230, 262) + planche(216, 322, 240, 269)
c += J.arbre_(48, 158, 134) + J.nid(48, 113, 24) + J.oiseau(116, 141, 32) + J.papillon(148, 97, 28, r=10) + J.soleil_(186, 76, 32)
c += ''.join(J.tulipe(x, y, 38, c=k) for x, y, k in ((98, 229, '#E23B4E'), (115, 233, '#F2B632'), (132, 229, '#C25AA8'))) + ombre_(180, 252, 22) + J.arrosoir(180, 232, 46)
c += J.tournesol(240, 170, 88) + pose(rond(318, 184, 34, 24), '#3F8F3A') + pose(rond(300, 192, 20, 16), '#4FA046') + pose(rond(340, 193, 20, 15), '#4FA046') + J.coccinelle(318, 172, 22) + ombre_(384, 189, 23) + J.herisson(384, 175, 46)
c += ''.join(A.salade(x, y, 21) for x, y in ((234, 243), (254, 243))) + ''.join(A.carotte(x, 248, 26) for x in (288, 299, 310)) + ombre_(346, 226, 14) + J.seau(346, 212, 30) + ombre_(396, 260, 10) + J.pelle(396, 237, 46) + ombre_(346, 263, 14) + J.escargot(346, 254, 28)
pages += imagier('Au jardin', 'Montre un dessin et dis son nom à voix haute.', c, dict(Bam=(48, 214), Nascht=(48, 128), Vull=(114, 172), Päiperlek=(156, 113), Sonn=(182, 95), Tulp=(115, 255), Géisskan=(180, 257), Sonneblumm=(240, 212), Himmelsdéierchen=(316, 184), Kéiseker=(384, 193), Eemer=(346, 228), Schëpp=(392, 261), Zalot=(244, 256), Muert=(299, 262), Schleek=(346, 266)),
    "<b>À toi !</b> Quel animal as-tu déjà vu en vrai ? Et quel mot est le plus long ?", f"{ph('kuck, du hues en Himmelsdéierchen um Aarm sëtzen!')}<br>Regarde, tu as une coccinelle sur le bras !")

# 6 la carte
carte_du_numero('Rief', '(pied de) vigne', 'crossword', {3: 1})
def nb(n, w, f): return f'<span class="chif">{n}</span><b class="mt">{w}</b><small>{f}</small>'
assert sum('rief'.count(v) for v in 'aeiou') == 2
pages.append('<div class="ouv">' + bandeau(104, pos='0% 55%') + ouverture(GESTE[6], 'La carte du numéro', '') + '</div>' + carte_lue('rief', 134, 40, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(118, [('Le nombre : 4', 'Compte les lettres !'), ('La scène', 'Une source.'), ('Le mot', 'Lis-le fort !'), ('Le jeu', 'Kräizwuert.'), ('Trois étoiles', 'Elle est rare.')])
 + boite(12, 134, 120, 68, """<h3>Derrière la carte, un vrai lieu</h3><p style="margin-bottom:2mm">C'est la <b class="rouge">Kallektuffquell</b>, une source dans la région du Mullerthal. <b class="mt">Kallek</b>, c'est le calcaire. <b class="mt">Quell</b>, c'est la source.</p><p style="margin-bottom:2mm">Son eau transporte du calcaire, comme celui qui blanchit la bouilloire ! Il se dépose sur les mousses. Très lentement, il fabrique une pierre pleine de petits trous : le tuf.</p><p style="margin:0"><b>Sur place</b>, regarde sans marcher dessus : elle est fragile.</p>""", 'enc or', 'font-size:12.8pt;line-height:1.25')
 + boite(138, 134, 60, 68, '<h3>Trois repères</h3>' + reperes_lieu([('4 lettres', "Un mot tout court."), ('10,2 km', 'le sentier W7, qui passe devant la source.'), ('0', "bruit de moteur : on y va à pied.")][:2] + [('1 pied', "de vigne : c'est une seule plante.")], '#C41627'), 'enc')
 + boite(12, 206, 120, 33, '<p style="margin-bottom:0"><b>Combien de voyelles y a-t-il dans le mot Rief ?</b></p><div class="ch lant">' + ''.join(f'<div>{x}<i></i></div>' for x in (nb(1, 'eent', 'un'), nb(2, 'zwee', 'deux'), nb(3, 'dräi', 'trois'))) + '</div>')
 + boite(138, 206, 60, 33, f"""<div class="gros" style="font-size:20pt">d'Rief</div><div class="gsens" style="margin:0 0 1mm;font-size:13pt;line-height:1.1">la vigne</div><p style="margin:0;font-size:11pt;line-height:1.16">{ph("mäi Papp huet eng Rief bei d'Pergola geplanzt")}<br>Papa a planté une vigne près de la pergola.</p>""")
 + boite(12, 242, 116, 38, flashcode('n03', 'Rief') + "<h3>Prends la carte !</h3><p style='margin:0 0 1.4mm'>Dans l'application, ouvre ton carnet, touche <b>Recevoir</b> et vise ce code.</p><p style='margin:0'>Ou gagne-la en jouant à <b>Kräizwuert</b>.</p>", 'enc', 'font-size:12.2pt;line-height:1.22')
 + boite(134, 246, 64, 34, '<h3>Dessine du raisin</h3>', 'cadre'))

# 7 les sept différences : un potager devant une maison
def potager(v):
    o = '<rect width="186" height="108" fill="#BFE6F7"/>' + soleil(168, 15, 6.5) + nuage(70, 16, .9) + (J.oiseau(112, 20, 14) if v('oiseau') else '') + colline(44, 4, '#A4D65E', 188, 108, 1) + colline(56, 3, '#8CC56A', 188, 108, 3)
    o += maison(38, 66, 1.05) + J.arbre_(150, 52, 52, c='#4F9A3C') + ''.join(rond_ for rond_ in ([pose(rond(x, y, 2.6), ROUGEF) for x, y in ((140, 42), (150, 34), (160, 44))] if v('pommes') else []))
    o += ''.join(pose(f'M{x} 76V62L{x+3} 58L{x+6} 62V76Z', '#F7F2E6') for x in range(62, 128, 9)) + pose('M60 66H130V69H60Z', '#E8DCC0') + pose('M-1 74Q60 70 110 75T188 73V109H-1Z', '#6CBF4B')
    o += pose('M46 82H132L138 102H40Z', '#7A4B2E') + ''.join(trait(f'M43 {y}H135', .6, '#5E3820') for y in (89, 96))
    o += ''.join(A.salade(x, 84, 12) for x in (54, 67)) + ''.join(A.carotte(x, 88, 14) for x in ((82, 89, 96) if v('carotte') else (82, 89))) + J.tulipe(110, 78, 22) + (J.tulipe(122, 78, 22, c='#F2B632') if v('tulipe') else J.marguerite(122, 78, 22))
    o += ombre_(20, 100, 9) + (J.seau(20, 92, 19) if v('seau') else J.pot(20, 92, 19)) + ombre_(168, 101, 12) + J.arrosoir(166, 89, 25) + (ombre_(148, 104, 7) + J.escargot(148, 98.6, 14) if v('escargot') else '')
    return o + (J.papillon(88, 52, 13, r=12) if v('papillon') else J.abeille_(88, 52, 12))
pages.append(differences(potager, [("l'oiseau", 'oiseau'), ("les pommes de l'arbre", 'pommes'), ('une carotte', 'carotte'), ('la tulipe jaune', 'tulipe'), ('le seau', 'seau'), ("l'escargot", 'escargot'), ('le papillon', 'papillon')]))

# 8 compter
pages.append(compter('Compte dans la serre', "Compte chaque sorte et écris le nombre en luxembourgeois.", [('Tulp', 'tulipes', 9), ('Schleek', 'escargots', 7), ('Päiperlek', 'papillons', 8), ('Himmelsdéierchen', 'coccinelles', 6), ('Eemer', 'seaux', 3), ('Tomat', 'tomates', 7)], 5, ('#7FA98A', '#EAF6EE', '#4E7A5B')))

# 9-10 les étiquettes : à colorier d'un côté, en couleurs de l'autre. Les colonnes du dos sont inversées : chaque mot tombe derrière son dessin
ETI = [('Muert', '#F6D9B4'), ('Tomat', '#F9CFC4'), ('Zalot', '#DDEFC4'), ('Tulp', '#F6D0DC'), ('Sonneblumm', '#FBE7A8'), ('Kalbass', '#F9DDB8')]
def etiquettes(dos):
    o = ''
    for i, (w, k) in enumerate(ETI):
        col = i % 3; x = 105 + ((1 - col) if dos else (col - 1)) * 60; y = 43 + i // 3 * 94; d = f'M{x-25} {y}H{x+25}V{y+62}L{x} {y+88}L{x-25} {y+62}Z'
        t = f'<text x="{x}" y="{y+57}" text-anchor="middle" font-family="Fredoka" font-size="{7.6 if len(w) < 9 else 6.8}" font-weight="600" fill="{ENCRE}">{article(w)}</text>'
        o += f'<path d="{d}" fill="{k if dos else "#fff"}" stroke="{ENCRE}" stroke-width=".7" stroke-dasharray="{"none" if dos else "2.6 1.6"}"/>' + (MOTS[w][1](x, y + 25, 40) if dos else E.a_colorier(MOTS[w][1], x, y + 25, 40)) + t
    return o
pages.append(tete('Six étiquettes de jardin', '') + etapes(['Colorie les dessins', "Colle la feuille sur du carton fin", 'Découpe les six étiquettes', 'Plante la pointe dans la terre']) + plein(etiquettes(False))
    + boite(12, 232, 186, 38, f'<h3>Et maintenant, on plante ?</h3><p style="margin:0">{ph("ass et net nach ze kal, fir Tomaten ze setzen?")} Ne fait-il pas encore trop froid pour planter des tomates ?<br>Si ! Les tomates attendent le mois de mai. Les carottes, elles, peuvent commencer.</p>', 'enc', 'font-size:12.6pt;line-height:1.28'))
pages.append(tete('Et au dos, en couleurs', 'Tu ne veux pas colorier ? Prends les étiquettes de ce côté.') + plein(etiquettes(True))
    + boite(12, 232, 186, 38, f'<h3>Un animal aime trop la salade</h3><p style="margin:0">{ph("d" + chr(39) + "Schleeken hu mer déi ganz Schnëttzalot am Gaart gefriess")} Les escargots ont mangé toute ma salade !<br>{ph("de Schleek zitt d" + chr(39) + "Haren an, wann een se upéckt")} Quand on touche ses cornes, l\'escargot les rentre.</p>', 'enc', 'font-size:12.6pt;line-height:1.28'))

# 11 dessin pas à pas : un papillon sur une fleur
for a, f in (('Kierper', 'corps'), ('Kapp', 'tête'), ('Füler', 'antenne'), ('Flillek', 'aile'), ('Punkt', 'point'), ('Blumm', 'fleur')): assert f in trouve(TRAD, a)
ETP = [('de Kierper', 'le corps', 'Un long ovale, debout.', '<path d="M50 24C55 30 55 52 50 60C45 52 45 30 50 24Z"/>'), ('de Kapp', 'la tête', 'Un petit rond, au-dessus.', '<circle cx="50" cy="19" r="5.2"/>'), ('de Füler', "l'antenne", 'Une à gauche, une à droite.', '<path d="M47 15Q43 5 35 2M53 15Q57 5 65 2"/>'),
       ('de Flillek', "l'aile", 'Deux grandes en haut, deux petites en bas.', '<path d="M46.500 34C36 8 6 4 7 24C8 38 28 42 46.500 40C28 42 16 50 21 61C28 72 45 62 48 52M53.500 34C64 8 94 4 93 24C92 38 72 42 53.500 40C72 42 84 50 79 61C72 72 55 62 52 52"/>'),
       ('de Punkt', 'le point', 'Le même dessin des deux côtés.', '<path d="M17 23a6 6 0 1 0 12 0a6 6 0 1 0-12 0ZM71 23a6 6 0 1 0 12 0a6 6 0 1 0-12 0ZM28 57a3.500 3.500 0 1 0 7 0a3.500 3.500 0 1 0-7 0ZM65 57a3.500 3.500 0 1 0 7 0a3.500 3.500 0 1 0-7 0Z"/>'),
       ("d'Blumm", 'la fleur', 'Il se pose dessus !', '<path d="M24 78Q24 68 34 72Q38 62 50 66Q62 62 66 72Q76 68 76 78Q74 86 50 86Q26 86 24 78Z"/><path d="M50 86V98"/>')]
pages.append(pas_a_pas('Dessine un papillon', ETP, ['#6B3F22', '#6B3F22', None, '#F07B2E', '#FFE27A', '#E23B7E'], f'{ph("de Päiperlek huet laang Füler")}<br>Le papillon a de longues antennes.', 'Ton papillon à toi'))

# 12 le tournesol en pot
pages.append(fabrique('Fais pousser un tournesol', 'À chaque dessin, dis le mot luxembourgeois !', [('Blummendëppen', 'un pot à fleurs, avec un trou au fond'), ('Buedem', 'de la terre, presque à ras bord'), ('Som', '2 graines de tournesol'), ('Waasser', "un peu d'eau, tous les deux jours"), ('Sonn', 'une fenêtre au soleil')],
    [f'Pose le {o12("Blummendëppen")} sur une soucoupe. Remplis-le de {o12("Buedem")}.', 'Fais deux trous avec le doigt, profonds de 2 centimètres. Une graine par trou !', f'Rebouche les trous. Avec le {o12("Géisskan")}, arrose un tout petit peu.', f'Mets le pot derrière une fenêtre, face au {o12("Sonn")}. Attends une ou deux semaines.', f'En mai, plante ton {o12("Sonneblumm")} dehors. Il deviendra plus grand que toi !'],
    boite(12, 214, 124, 64, '<h3>Mesure ta plante chaque dimanche</h3>' + svg('0 0 114 46', ''.join(trait(f'M{8+i*21} 38H{25+i*21}', .7, '#7A4B2E') + trait(f'M{9+i*21} 38V{h}', .35, '#7C93AB') + f'<text x="{16.5+i*21}" y="44" text-anchor="middle" font-size="4.300" font-weight="600" fill="{ENCRE}">{t}</text>' for i, (t, h) in enumerate((('4 avril', 6), ('11 avril', 6), ('18 avril', 6), ('25 avril', 6), ('2 mai', 6)))), 'width:114mm;height:46mm;display:block'), 'enc or', 'padding:3mm 4mm')
    + boite(142, 214, 56, 64, svg('-50 -34 100 70', J.pot(0, 14, 40) + J.tournesol(0, -14, 42), 'width:46mm;height:32mm;margin:0 auto') + f'<p style="text-align:center;margin:1mm 0 0;font-size:12pt;line-height:1.2">{ph("deng Planz huet net genuch Buedem")}<br>Ta plante n\'a pas assez de terre.</p>')))

# 13 à ne pas manquer
masque = '<path d="M1 7Q11 3 21 7Q22 16 15.500 16Q12.5 16 11 12.5Q9.5 16 6.5 16Q0 16 1 7Z" fill="#7A4FB5"/><ellipse cx="6.6" cy="10" rx="2.6" ry="1.9" fill="#fff"/><ellipse cx="15.4" cy="10" rx="2.6" ry="1.9" fill="#fff"/>'
oeuf_ = '<ellipse cx="11" cy="11.500" rx="7" ry="9" fill="#E23B7E"/><path d="M4.300 9L7.600 12L11 9L14.4 12L17.700 9" fill="none" stroke="#FFE27A" stroke-width="2"/>'
bretzel = '<path d="M7 18C-2 10 3 3 8 5C12 7 15 13 16 17M15 18C24 10 19 3 14 5C10 7 7 13 6 17" fill="none" stroke="#A8652A" stroke-width="2.8" stroke-linecap="round"/>'
oiseau_ = '<g transform="translate(11 11) scale(.19)">' + plat('M-20 8L-48 20L-44 2L-22-4ZM-26 6C-26-22-4-24 4-26C8-42 34-42 36-22C38 8 22 30-2 30C-18 30-26 20-26 6Z', '#C9682E') + plat('M35-26L50-19L35-14Z', '#7A4B2E') + '</g>'
pages.append(calendrier('2027-03', 'Tes sorties de mars. Entoure celles qui te font envie, et montre-les à tes parents !',
    {6: [('Colmar-Berg', 'bal des enfants', masque)], 7: [('Pétange', 'cavalcade', masque), ('Remich', 'cavalcade', masque)], 9: [('Esch', 'cirque : Wolf', '')], 13: [('Luxembourg', 'Loopino et le renard timide, concert, 3 à 5 ans', '')], 20: [('Bettembourg', 'le Parc Merveilleux rouvre', ''), ('Diekirch', 'puces des enfants', '')], 26: [('Schouweiler', "vente d'œufs, jusqu'au 27", '')],
     27: [('Dalheim', 'chasse aux œufs', oeuf_), ('Frisange', 'chasse aux œufs', oeuf_)], 30: [('Grevenmacher', "atelier d'images, le 31 aussi", '')]},
    {7: ('Bretzelssonndeg', bretzel), 28: ('Ouschteren', oeuf_), 29: ('Ouschterméindeg', oiseau_)},
    [(f'{ico(bretzel, 8)} Le 7 mars', f'{ph("fir Bretzelssonndeg hunn ech menger Freiesch eng Bretzel geschenkt")}<br>Pour le dimanche des bretzels, j\'ai offert un bretzel à mon amie.'), (f'{ico(oeuf_, 8)} Avant Pâques', f'{ph("an der Karwoch ginn d" + chr(39) + "Kanner klibberen")}<br>Cette semaine-là, les cloches se taisent. Les enfants les remplacent avec leurs crécelles.'),
     (f'{ico(oiseau_, 8)} Le 29 mars', f'{ph("Ouschterméindeg gi vill Leit op d" + chr(39) + "Eemaischen e Péckvillche kafen")}<br>On va à l\'Éimaischen acheter un oiseau en terre cuite.')]))

# 14 jo ou nee
CI, HE = '#BFE6F7', '#6CBF4B'
pages.append(jo_nee([('de Fräsch frësst Insekten', 'La grenouille mange des insectes.', True, '', im(J.grenouille(22, 24, 27) + J.abeille_(46, 11, 11), CI, HE)),
    ('huel e Prabbeli mat, et gëtt Reen!', 'Prends un parapluie, il va pleuvoir !', False, 'il fait grand soleil', im(J.soleil_(38, 13, 20) + J.tulipe(15, 25, 20), CI, HE)),
    ('bei eis am Gaart wunnt en Däreldéier', 'Un hérisson habite dans notre jardin.', False, "c'est un escargot", im(J.escargot(29, 24, 30), CI, HE)),
    ('am Summer hu mer de Gaart voller Päiperleken', "L'été, notre jardin est plein de papillons.", True, '', im(J.marguerite(12, 26, 18) + J.marguerite(46, 26, 18) + J.papillon(29, 25, 13) + J.papillon(14, 9, 12, r=-15) + J.papillon(31, 9, 11, r=10) + J.papillon(47, 10, 13), CI, HE)),
    ('et war keng eenzeg Wollek um Himmel', "Il n'y avait pas un seul nuage dans le ciel.", False, 'il y en a trois', im(nuage(12, 13, .42) + nuage(30, 22, .42) + nuage(45, 11, .42), CI, HE)),
    ('mir hunn e ganzen Eemer Hammbiere gepléckt', 'Nous avons cueilli tout un seau de framboises.', True, '', im(J.seau(29, 24, 30) + ''.join(pose(rond(a, b, 2.6), '#D3214F') for a, b in ((20, 16), (25, 14.4), (30, 14), (35, 14.6), (38.500, 16.4), (23, 12), (28, 10.6), (33, 11.4))), CI, HE))]))

# 15 mots croisés en images
lits = ''.join(pose(f'M{x} {y}H{x+50}V{y+27}H{x}Z', '#E9D3A6') + f'<rect x="{x+2.4}" y="{y+2.4}" width="45.200" height="22.200" fill="#fff"/>' for y in (2, 36) for x in (4, 61, 118))
pages.append(croises_images(['Kéiseker', 'Päiperlek', 'Schleek', 'Géisskan', 'Tulp', 'Eemer', 'Muert', 'Zalot', 'Nascht'], 'Ton jardin vu du ciel', "Dessine ce que tu voudrais planter dans chaque carré, puis écris les mots que tu connais.", svg('0 0 172 66', lits, 'position:absolute;left:7mm;bottom:4mm;width:172mm;height:66mm')))

solutions([('6', 'il y a <b>zwee</b> (2) voyelles : i et e.'), ('7', SOL['diff'] + '.'), ('8', SOL['compte'] + '.'), ('14', SOL['vf'])])

# 16 pour les parents. 17 touches pour 26 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
photo = '<rect width="60" height="30" fill="#BFE6F7"/><rect y="23" width="60" height="7" fill="#6CBF4B"/>' + J.marguerite(14, 16, 23) + J.marguerite(45, 16, 23) + J.abeille_(30, 12, 17)
pages.append(parents('n03', 'kallektuffquell_haut', 'Jardinez, puis écrivez.', "Plantez les étiquettes, semez le tournesol, choisissez une sortie. Et pour écrire en luxembourgeois, votre téléphone peut vous aider.", 'Léa', pp(LEA, 0, 0, 1), photo, 'Kuck <u>e</u>',
    "Léa a photographié une abeille. Répondez :", 'Kuck emol déi Bei um Kléi!', 17, 'Um Bauerenhaff, à la ferme', '<b>Et toi ?</b> Une lettre manque ! Trouve-la sur le clavier.', [('Géisskan', 'é'), ('Fräsch', 'ä'), ('Schëpp', 'ë')]))
E.ecrire(ICI, 'Wuertschatz n° 3, Am Gaart', 'Wuertschatz · n° 3')
