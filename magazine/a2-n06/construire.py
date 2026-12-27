#!/usr/bin/env python3
"""Numéro 6 du magazine pour adultes qui avancent (A2), « Eis Fester » (juin 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a2-n06

Les mises en page viennent de serie_a2.py, les objets de cadeaux.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a2 import *
import manquer, cadeaux as K, logement as L
from personnages import pose, plat, fil
from fete import gerbe
adultes.SUJETS.update({'Tu viens samedi ?': ('cadeau', '#B31224', 24), 'Un gâteau pour deux': '', 'À qui ?': ('cadeau', '#B31224', 25), 'Quatre verbes pour faire plaisir': '', 'La table des cadeaux': '', 'Onze mots pour la fête': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture : la table de la fête
c1 = K.guirlande(-4, 214, 128, 16, 11) + pp(LEA, 62, 262, 1.5, geste='salut') + pp(TOM, 150, 262, 1.5, inv=True) + pose('M-2 262H212V299H-2Z', '#FFF8EA') + plat('M-2 262H212V266H-2Z', '#C41627') + K.gateau_(106, 246, 62) + K.cadeau_(28, 252, 40) + K.cadeau_(188, 254, 36, c='#1F5F8B') + K.invitation(66, 276, 24) + K.tambour(148, 268, 34)
pages.append(une('Juin', 6, 'Eis Fester', ['À qui offrir quoi', 'Un gâteau pour deux', 'Le 23 juin, en ville'], 'gelle_fra_haut', c1))

# 2 édito
SOM = [(3, 'Quelques messages', 'Tu viens samedi ?'), (4, 'Une scène, six répliques', 'Un gâteau pour deux'), (6, 'La règle du numéro', 'À qui ?'), (7, 'Quatre verbes pour faire plaisir', 'Offrir, recevoir, aider, fêter'), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, "Le jeu de l'oie", "Des invitations au feu d'artifice"), (11, 'La table des cadeaux', 'Six paquets, six phrases'), (12, 'Lecture', 'Nationalfeierdag'), (14, 'Mots croisés et solutions', 'Onze mots pour la fête'), (15, 'La carte du numéro', 'Eed, et la Gëlle Fra'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Un anniversaire, un mariage, une fête nationale : en juin, l'agenda déborde et la cravate ressort. Ce numéro vous apprend à inviter, à féliciter, et à offrir un tambour aux enfants des autres.",
    SOM, ['inviter et répondre', 'féliciter', "dire à qui l'on offre", 'parler d\'un cadeau', 'raconter la fête nationale'], 'gelle_fra_commun', pp(LEA, 34, 293, 1.1)))

# 3 messages
SMS = [('g', "hues de d'Invitatioune scho verschéckt?", 'As-tu déjà envoyé les invitations ?'), ('d', 'meng Giedel kënnt och op meng Gebuertsdagsfeier', "Ma marraine vient aussi à ma fête d'anniversaire."), ('g', 'hu mer nach Kuele fir op de Grill?', 'Avons-nous encore du charbon pour le barbecue ?'),
       ('d', 'fir eist Grillfest hu mir zwee Eemere Moschter kaaft', 'Nous avons acheté deux seaux de moutarde pour notre barbecue.'), ('g', 'wat kënne mer dem Papp fir säi Gebuertsdag schenken?', 'Que pouvons-nous offrir à papa pour son anniversaire ?'), ('d', 'fir déi Festivitéit muss de eng Krawatt undoen!', 'Pour cette festivité, tu dois mettre une cravate !')]
EXC = [('eis beschte Gléckwënsch fir däi Gebuertsdag!', 'Tous nos vœux pour ton anniversaire !'), ("viv d'Gebuertsdagskand!", "Vive la personne qui fête son anniversaire !"), ('op eis nei Presidentin, prost!', 'À notre nouvelle présidente, santé !')]
pages.append(messages('Quelques messages', 'Tu viens samedi ?', "Léa organise une fête. Tom s'occupe des achats, avec sa propre idée des quantités.", SMS, '<h2>Féliciter</h2>' + duo(EXC),
    '<h2><span class="cr">✎</span> À vous de répondre</h2><p style="margin:0 0 1mm">Une amie vous écrit : <b class="lb">' + ph('ech hunn haut Gebuertsdag') + "</b> « C'est mon anniversaire aujourd'hui. »</p>" + reponse('Envoyez-lui tous vos vœux :') + reponse('Vous passez déposer un petit cadeau :')))

# 4-5 la scène
PAN = [('g', 'e Samschdeg feieren<br>ech mäi Gebuertsdag', 'Samedi, je fête mon anniversaire.'), ('d', 'brauchs du eng<br>schrëftlech Invitatioun?', "As-tu besoin d'une invitation écrite ?"),
       ('g', 'ech freeë mech elo op<br>e gutt Stéck Kuch mat<br>enger Taass Kaffi!', "Là, je me réjouis d'un bon morceau de gâteau avec une tasse de café !"), ('d', 'bä, mäi Stéck Kuch ass<br>méi déck ewéi däint!', 'Na ! Ma part de gâteau est plus grosse que la tienne !'),
       ('g', "e Kaddo freet een<br>net zeréck!", 'Un cadeau, ça ne se redemande pas !'), ('d', 'kënnt Dir mir de<br>Kaddo awéckelen?', "Pouvez-vous m'emballer le cadeau ?")]
def salon(i): return L.mur(i) + K.guirlande(-2, 92, 2 if i % 2 else 3, 4, 10)
def case(i):
    o = salon(i) + pp(LEA, 20, 60, .82, geste='parler' if i in (0, 4) else 'bas') + pp(TOM, 70, 60, .82, inv=True, geste='salut' if i == 3 else 'bas')
    return o + {0: K.ballon_(45, 46, 24), 1: K.invitation(45, 50, 21), 2: K.gateau_(45, 51, 21), 3: K.gateau_(45, 51, 21), 4: K.tambour(45, 51, 21), 5: K.cadeau_(45, 51, 20)}[i]
CMD = [('e Samschdeg feieren ech mäi Gebuertsdag', 'feieren', 'Samedi, je fête mon anniversaire.'), ('brauchs du eng schrëftlech Invitatioun?', 'Invitatioun', "As-tu besoin d'une invitation écrite ?"), ('kënnt Dir mir de Kaddo awéckelen?', 'mir', "Pouvez-vous m'emballer le cadeau ?"), ('e Kaddo freet een net zeréck!', 'Kaddo', 'Un cadeau, ça ne se redemande pas !')]
bas5 = (boite(12, 128, 186, 78, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 34), 'exo')
 + boite(12, 214, 90, 67, "<h2>Plus gros que</h2><p style='margin:0'><b class='lb'>méi … ewéi</b> : plus … que.<br><b class='lb'>méi déck ewéi däint</b> : plus gros que le tien.<br>Et <b class='lb'>bä</b> ? C'est « na ! », la langue tirée en option.</p>", 'jaune')
 + boite(108, 214, 90, 67, "<h2>Se réjouir de</h2><p style='margin:0'>Pour demain, <b class='lb'>op</b>. Pour ce qu'on tient déjà, <b class='lb'>iwwer</b> :<br><b class='lb'>" + ph("d'Gebuertsdagskand war frou iwwer de Kaddo") + "</b><br>L'enfant fêté était content du cadeau.</p>", 'clair'))
pages += scene('Une scène, six répliques', 'Un gâteau pour deux', "Léa compte les invités. Tom compte les parts.", PAN, case, 'nei_breck_commun', bas5, '50% 60%')

# 6 la règle
PRO6 = [('ech', 'mir', 'à moi'), ('du', 'dir', 'à toi'), ('hien', 'him', 'à lui'), ('si', 'hir', 'à elle'), ('mir', 'eis', 'à nous'), ('Dir', 'Iech', 'à vous')]
EX6 = [('mäi Monni huet mir fir mäi Gebuertsdag e schéint Stéck Geld iwwerwisen', ['mir'], "Mon oncle m'a viré une belle somme d'argent pour mon anniversaire."), ('hatt huet him seng Léift ni gewisen', ['him'], "Elle ne lui a jamais montré son amour."),
       ('eise Kolleeg schenkt senger Fra ëmmer e Bouquet Blumme fir de Gebuertsdag', ['senger'], 'Notre collègue offre toujours un bouquet à sa femme pour son anniversaire.'), ("wann s de d'Eltere wëlls nerven, da schenk hire Kanner eng blechen Tromm", ['hire'], 'Pour énerver les parents, offre à leurs enfants un tambour en fer-blanc !')]
T6 = [("mir hu mengem Papp Brëtelle fir de Gebuertsdag geschenkt", 'mengem', 'Nous avons offert des bretelles à mon père pour son anniversaire.'), ('ech hu menger Fra fir den Hochzäitsdag e Bouquet Rouse geschenkt', 'menger', "J'ai offert à ma femme un bouquet de roses pour notre anniversaire de mariage."),
      ('ech ginn Iech just e klenge Kaddo eran', 'Iech', 'Je passe seulement vous déposer un petit cadeau.'), ("d'Enkele gratuléieren der Bomi fir hiren 80. Gebuertsdag", 'der', 'Les petits-enfants félicitent leur grand-mère pour ses 80 ans.'), ("mir hunn e Salon geierft, deen eis guer net gefält", 'eis', "Nous avons hérité d'un salon qui ne nous plaît pas du tout.")]
pages.append(rub('La règle du numéro', 'À qui ?', "On offre quelque chose à quelqu'un. En luxembourgeois, pas de « à » : c'est le petit mot de la personne qui change.")
 + boite(12, 60, 186, 42, '<div class="qui">' + ''.join(f'<div><small>{f}</small><b class="lb">{b}</b><span>{a}</span></div>' for a, b, f in PRO6) + '</div>', 'clair')
 + boite(12, 108, 186, 30, "<p style='margin:0'><b>Et avec un nom ?</b> Au masculin et au neutre, un <b>m</b> à la fin : <b class='lb'>dem</b>, <b class='lb'>mengem</b>, <b class='lb'>sengem</b>. Au féminin, un <b>r</b> : <b class='lb'>der</b>, <b class='lb'>menger</b>, <b class='lb'>senger</b>. <b>Pour le retenir :</b> <b class='lb'>him</b> finit par m, <b class='lb'>hir</b> finit par r.</p>", 'jaune', 'font-size:12.6pt;line-height:1.3')
 + boite(12, 144, 186, 58, ''.join(ex(*x) for x in EX6), 'exs exb')
 + boite(12, 208, 186, 73, '<h2><span class="cr">✎</span> À qui, exactement ?</h2><p style="margin:0 0 1.2mm;font-size:12pt">À placer : ' + ' · '.join(f"<b class='lb'>{w}</b>" for w in sorted((w for _, w, _ in T6), key=str.lower)) + '.</p>' + a_trous(T6, 24, 11.2), 'exo'))
adultes.CSS += '.exb .ex{padding-top:1mm;padding-bottom:1mm}.qui{display:grid;grid-template-columns:repeat(6,1fr);gap:2mm;text-align:center}.qui>div{background:#fff;padding:1.6mm 1mm}.qui b{display:block;font:700 21pt/1.15 Lora}.qui small,.qui span{display:block;font-size:11.4pt;color:#3C362C}'

# 7 les verbes
p7, s7 = conjugaison('Quatre verbes pour faire plaisir', "Donner ou recevoir, il faut choisir. Ce tableau vous donne les deux.", [('SCHENKEN1', 'schenken', 'offrir (à)'), ('KREIEN2', 'kréien', 'recevoir'), ('HELLEFEN1', 'hëllefen', 'aider'), ('FEIEREN1', 'feieren', 'fêter')],
    [('eise Kolleeg schenkt senger Fra ëmmer e Bouquet Blumme fir de Gebuertsdag', 'schenken', 2, 'Notre collègue offre toujours un bouquet à sa femme pour son anniversaire.'), ('mir feieren dëst Joer Silvester mat eise Frënn', 'feieren', 3, 'Cette année, nous fêtons la Saint-Sylvestre avec nos amis.'), ('du kriss kee Kuss, däi Baart ass ze pickeg!', 'kréien', 1, "Tu n'auras pas de bisou, ta barbe pique trop !"),
     ('dat maritimt Klima hëlleft bei verschiddenen Allergien', 'hëllefen', 2, "Le climat marin aide en cas d'allergie."), ('bei där schwaacher Luucht kréien ech näischt gelies', 'kréien', 0, "Avec une lumière aussi faible, je n'arrive à rien lire."), ('ech hëllefen all Joer als Animatrice bei de Vakanzaktivitéiten', 'hëllefen', 0, "Chaque année, j'aide comme animatrice aux activités de vacances.")],
    "Au passé, le cadeau reçu se dit avec deux mots : <b class='lb'>geschenkt kritt</b>, reçu en cadeau. <b class='lb'>" + ph('de Bouf huet e schéine bloe Vëlo geschenkt kritt') + "</b>")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-06', "Fête nationale, fêtes de la musique et festivals : le mois de juin, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("fir Nationalfeierdag ginn op der Maartplaz Tribünen opgeriicht") + "</b> Pour la fête nationale, on installe des tribunes sur la place du marché.</p>", AGENDA('27 décembre 2026')))

# 9-10
CARTES = [('Kuch', 'gâteau', K.gateau_, 'seng Mamm baakt all Samschdeg e Kuch', 'Sa mère fait un gâteau tous les samedis.'), ('Kaddo', 'cadeau', K.cadeau_, 'ech loosse mer d\'Vas als Kaddo apaken', "Je fais emballer le vase pour l'offrir."), ('Invitatioun', 'invitation', K.invitation, 'si sinn ouni Invitatioun um Fest opgetaucht', 'Ils ont débarqué à la fête sans invitation.'),
          ('Fändel', 'drapeau', K.drapeau_lu, 'op Nationalfeierdag hänke vill Leit de Fändel eraus', 'Le jour de la fête nationale, beaucoup de gens sortent le drapeau.'), ('Freedefeier', "feu d'artifice", K.feu, 'fir den Ofschloss vum Fest gouf et e grousst Freedefeier', "La fête s'est terminée par un grand feu d'artifice."), ('Loftballon', 'ballon', K.ballon_, 'all Kand krut e schéine roude Loftballon geschenkt', 'Chaque enfant a reçu un beau ballon rouge.'),
          ('Trompett', 'trompette', K.trompette, 'meng Schwëster spillt Trompett an ech Trombonn', 'Ma sœur joue de la trompette et moi du trombone.'), ('Tromm', 'tambour', K.tambour, "wann s de d'Eltere wëlls nerven, da schenk hire Kanner eng blechen Tromm", 'Pour énerver les parents, offre à leurs enfants un tambour !'), ('Bouquet', 'bouquet', K.bouquet_, "d'Pianistin krut nom Concert e Bouquet Tulpen iwwerreecht", 'La pianiste a reçu un bouquet de tulipes après le concert.'),
          ('Grill', 'barbecue', K.barbecue, 'riicht de Grill op, et gëtt gutt Wieder!', 'Installe le barbecue, il va faire beau !'), ('Krawatt', 'cravate', K.cravate, 'deng Krawatt gefält mer nawell gutt!', 'Ta cravate me plaît bien !'), ('Kleed', 'robe', K.robe_, "fir d'Hochzäit hunn ech mer en turquoiset Kleed kaaft", 'Pour le mariage, je me suis acheté une robe turquoise.')]
import serie_a1; serie_a1.SENS_VUS |= {'ballon', 'robe', 'barbecue'}  # deuxième sens au LOD, vérifié
pages += G.oie("des invitations au feu d'artifice", CARTES, [(b, c) for _, b, c in SMS], ['Tout le monde a dit oui !', 'Le gâteau est tombé.', 'On vous offre un ballon.', 'Vous cherchez un nœud de cravate.'], 'gelle_fra_commun')

# 11 la table des cadeaux
CAD = [('mir hu mengem Papp Brëtelle fir de Gebuertsdag geschenkt', 'À mon père, pour son anniversaire.'), ('de Bouf huet e schéine bloe Vëlo geschenkt kritt', 'Le garçon a reçu un beau cadeau.'), ('ech hu menger Fra fir den Hochzäitsdag e Bouquet Rouse geschenkt', 'À ma femme, pour nos noces.'),
       ("wann s de d'Eltere wëlls nerven, da schenk hire Kanner eng blechen Tromm", "À leurs enfants, si l'on veut énerver les parents."), ('all Kand krut e schéine roude Loftballon geschenkt', 'Chaque enfant en a reçu un.'), ("d'Koppel huet fir d'Hochzäit epongen Handdicher geschenkt kritt", 'Les mariés en ont reçu.')]
MEL = [2, 4, 0, 5, 3, 1]
num = lambda i, x, y: f'<circle cx="{x}" cy="{y}" r="5" fill="#B31224" stroke="#fff" stroke-width=".8"/><text x="{x}" y="{y+2.300}" text-anchor="middle" style="font:700 6.500px Lora;fill:#fff">{i}</text>'
om = lambda x, y, r: f'<ellipse cx="{x}" cy="{y}" rx="{r}" ry="{r*.12:.1f}" fill="#3A1A08" opacity=".22"/>'
def table():
    o = plat('M0 0H184V112H0Z', '#F1DFC0') + K.guirlande(-2, 186, 2, 7, 13) + pose('M-1 74H185V113H-1Z', '#FFF8EA') + plat('M-1 74H185V77H-1Z', '#C41627') + ''.join(plat(f'M{x} 96L{x+6} 104L{x} 112L{x-6} 104Z', '#F2D7A8') for x in range(8, 184, 14))
    o += om(26, 73, 12) + K.bretelles(26, 50, 44) + om(68, 73, 24) + K.velo_bleu(68, 53, 50) + om(112, 73, 9) + K.bouquet_(112, 51, 44) + fil('M150 40V72', '#4A5A66', .5) + K.ballon_(150, 34, 40) + pose('M144 68H156V74H144Z', '#1F5F8B')
    o += om(44, 97, 15) + K.tambour(44, 84, 32) + om(140, 98, 18) + K.serviettes(140, 88, 38)
    return svg('0 0 184 112', o + ''.join(num(i, x, y) for i, x, y in ((1, 40, 34), (2, 74, 27), (3, 130, 38), (4, 64, 86), (5, 170, 28), (6, 166, 88))), 'width:161mm;height:98mm;display:block;margin:auto')
pages.append(rub('La table des cadeaux', 'Six paquets, six phrases', "Le papier est déjà déchiré. Retrouvez qui a offert quoi.")
 + boite(12, 57, 186, 104, table(), 'clair arb')
 + boite(12, 169, 124, 112, "<h2><span class='cr'>✎</span> Quel numéro ?</h2>" + ''.join(f'<p class="lig" style="margin:0 0 2mm;height:auto;min-height:15.4mm;align-items:center"><i style="flex:0 0 9mm;height:8mm;border:.4mm solid var(--exo)"></i> <span style="flex:1;line-height:1.15"><b class="lb" style="font-size:12pt">{ph(CAD[i][0])}</b><br><span style="font-size:10.8pt">{CAD[i][1]}</span></span></p>' for i in MEL), 'exo')
 + boite(142, 169, 56, 112, "<h2><span class='cr'>✎</span> Et vous ?</h2><p style='margin:0'>À qui offrez-vous quelque chose ce mois-ci ? Imitez cette phrase :</p><p style='margin:1mm 0'><b class='lb'>" + ph("ech hu wëlles, menger Fra e Collier mat Brillanten ze schenken") + "</b> J'ai l'intention d'offrir un collier de diamants à ma femme.</p>" + LIGNE + LIGNE, 'jaune', 'font-size:12.4pt;line-height:1.3'))
adultes.CSS += '.arb{padding:3mm 4mm!important}'
ORD11 = [1, 2, 3, 4, 5, 6]

# 12-13 lecture
TXT = [['de Lëtzebuerger Nationalfeierdag gëtt den 23. Juni gefeiert', 'op Nationalfeierdag hänke vill Leit de Fändel eraus'], ["um Virowend vum Nationalfeierdag gi vill Leit an d'Stad de Fakelzuch kucken", "mir ginn all Joer um Virowend vum Nationalfeierdag d'Freedefeier kucken"],
       ["d'Leit ware vum Freedefeier impressionéiert", 'nom Fakelzuch si mer de Bierg erëm erofgaangen'], ['op Nationalfeierdag ass an der Stad eng Parad', "d'Leit sinn opgestanen, wéi d'Nationalhymn gespillt gouf"], ['et soll een d\'Fester feieren, ewéi se falen!']]
GLO = [('Fändel', 'drapeau'), ('hänken', 'pendre, accrocher'), ('Virowend', 'veille au soir'), ('Fakelzuch', 'marche aux flambeaux'), ('kucken', 'regarder'), ('Freedefeier', "feu d'artifice"), ('Bierg', 'côte'), ('Parad', 'parade'), ('Nationalhymn', 'hymne national'), ('falen', 'tomber')]
pages.append(lecture_('Nationalfeierdag', TXT, GLO, gerbe(118, 34, 17, '#C41627') + gerbe(156, 26, 13, '#F2B632') + K.drapeau_lu(106, 78, 60) + pp(LEA, 62, 106, 1, geste='salut') + pp(TOM, 152, 106, 1, inv=True), '60% 60%'))
TR = [('op Nationalfeierdag hänke vill Leit de Fändel eraus', 'Fändel', 'À la fête nationale, beaucoup de gens sortent le drapeau.'), ("d'Leit ware vum Freedefeier impressionéiert", 'Freedefeier', "Les gens ont été impressionnés par le feu d'artifice."), ('op Nationalfeierdag ass an der Stad eng Parad', 'Parad', 'Le jour de la fête nationale, il y a une parade en ville.'), ("d'Leit sinn opgestanen, wéi d'Nationalhymn gespillt gouf", 'opgestanen', "Les gens se sont levés quand on a joué l'hymne national.")]
for p, _, _ in TR: assert any(p in l for l in TXT), p
p13, s13 = ordre(["On sort le drapeau.", 'On regarde la marche aux flambeaux.', "On admire le feu d'artifice.", 'On redescend la côte.', 'La parade défile en ville.', "On se lève pour l'hymne."],
    "<h2>Op, um, den</h2><p style='margin:0 0 2mm'>Avec le nom d'une fête, <b class='lb'>op</b> : <b class='lb'>op Nationalfeierdag</b>, <b class='lb'>op Chrëschtdag</b>.</p><p style='margin:0 0 2mm'>La veille au soir : <b class='lb'>um Virowend</b>.</p><p style='margin:0'>La date prend <b class='lb'>den</b> : <b class='lb'>den 23. Juni</b>. Le petit point remplace « -e » et quelques autres : on lit <b class='lb'>dräianzwanzegsten</b>.</p>", TR,
    fin="<p style='margin:1.6mm 0 0'>Relisez ensuite le texte à voix haute, debout. C'est l'usage pour l'hymne.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(KUCH='On souffle ses bougies', KADDO='Il se cache sous du papier', FÄNDEL='Rouge, blanc, bleu clair', GRILL='On y pose les saucisses', KLEED='Longue, pour un mariage', KRAWATT='Tom la noue mal', TROMM='On tape dessus', PARAD='Elle défile en musique', TROMPETT='On souffle dedans', CONCERT='On y écoute de la musique', BOUQUET='Des fleurs, ensemble')
sol14 = (S('Page 3', 'Eis beschte Gléckwënsch fir däi Gebuertsdag!<br>Ech ginn Iech just e klenge Kaddo eran.') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(w for _, w, _ in T6)) + S('Page 7', s7) + S('Page 11', 'De haut en bas : ' + ' · '.join(str({0: 1, 1: 2, 2: 3, 3: 4, 4: 5, 5: 6}[i]) for i in MEL)) + S('Page 13', s13))
pages.append(croises('Onze mots pour la fête', DEF, sol14))

# 15 la carte
LIEU = 'gelle_fra_commun'
carte_du_numero('Eed', 'serment', 'chassecroise', {3: 3})
pages.append(la_carte('a2-n06', 'Eed', 'Eed, et la Gëlle Fra', 'La colonne, au couchant.', 'Nom masculin', 'Le serment.', 'Wuertplaz', TROIS,
    "<p>Tout en haut de son obélisque, une femme dorée tend une couronne de laurier. Son auteur, Claus Cito, a été choisi parmi 18 projets.</p><p>Inauguré en 1923 à Luxembourg, le monument rend hommage aux soldats de la Grande Guerre. Il est abattu en 1940. La statue disparaît, puis on la retrouve. Elle est de retour en 1985.</p><p style='margin:0'><b>À voir sur place :</b> la vue sur la vallée de la Pétrusse, juste derrière elle.</p>",
    [('1923', 'le monument est inauguré.'), ('21 m', "la hauteur de l'obélisque."), ('1985', 'la statue retrouve sa place.')],
    f"<p><b class='lb'>{ph('déi nei Fonctionnairen hunn d' + chr(39) + 'lescht Woch hiren Eed ofgeluecht')}</b><br>Les nouveaux fonctionnaires ont prêté serment la semaine dernière.</p>",
    "Donnez un objet à l'autre : une clé, un stylo. Qui l'a reçu ? Mir, dir, him, hir ? On répond en un seul mot."))

# 16 l'application : nombre de touches compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('eis beschte Gléckwënsch fir däi Gebuertsdag!'); assert len(PHRASE) == 44
pages.append(promo('a2-n06', 'gelle_fra_haut', 'Souhaitez-le<br>en luxembourgeois.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">' + ph('ech hunn haut Gebuertsdag') + '</p>', 'Eis <u>bes</u>',
    "<p>C'est l'anniversaire de Léa. Écrivez-lui :</p><p><b class=\"lb\">" + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 26, PHRASE,
    '<p><b>Le mois prochain :</b> Meng Kleeder</p><p>famibelle.github.io/LuxKeyb</p>'))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('mellerdall', 'Écrire'), ('nei_breck', 'Lire'), ('', 'Fêter'), ('belval', 'Comprendre'), ('stausei', 'Conjuguer'), ('musel', 'Sortir'), ('', 'Jouer'), ('', 'Réviser'),
         ('conzefenn', 'Associer'), ('stad', 'Lire'), ('haff_reimech', 'Raconter'), ('veianen', 'Jouer'), ('gelle_fra', 'Découvrir'), ('gelle_fra', '')]]
ecrire(ICI, pages, 'Wuertschatz A2, n° 6', SUITE, 'a2')
garde_fou(ICI)
