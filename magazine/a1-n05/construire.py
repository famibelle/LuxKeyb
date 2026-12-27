#!/usr/bin/env python3
"""Numéro 5 du magazine pour adultes débutants (A1), « Doheem » (mai 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a1-n05

Les mises en page viennent de serie_a1.py, les meubles de logement.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a1 import *
import manquer, logement as L
from personnages import pose, plat, fil
from fete import rond
adultes.SUJETS.update({'Entrez, entrez !': ('porte', '#C41627', 25), 'Le tour du propriétaire': '', 'La règle du chat': ('chat', '#C41627', 25), 'La chambre en désordre': '', 'Douze mots de la maison': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []
sol = lambda x, y, r: plat(rond(x, y, r, r * .1), '#3A1A08', .22)

# 1 couverture : le salon
c1 = plat('M-2 228H212V300H-2Z', '#B98352') + ''.join(plat(f'M-2 {y}H212V{y+.8}H-2Z', '#8A5A33') for y in (240, 254, 270)) + pose('M-2 224H212V230H-2Z', '#FFF8EA')
c1 += L.lampadaire(24, 196, 84) + pp(LEA, 76, 226, 1.32, geste='parler') + pp(TOM, 134, 226, 1.32, inv=True) + sol(104, 280, 74) + L.canape(104, 246, 150) + L.plante(188, 212, 44) + L.tapis(104, 288, 118) + L.chat(174, 270, 40) + L.pouf(30, 270, 38)
pages.append(une('Mai', 5, 'Doheem', ['Devant, derrière, entre', 'Le tour du propriétaire', 'Où sont mes clés ?'], 'breedewee_haut', c1))

# 2 édito
SOM = [(3, 'Premiers mots', 'Entrez, entrez !'), (4, 'Une scène, six répliques', 'Le tour du propriétaire'), (6, 'La règle du numéro', 'La règle du chat'), (7, 'Quatre verbes pour la maison', 'Être assis, être couché, être debout'), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, 'La grande image', 'Une pièce bien remplie'), (11, 'La chambre en désordre', 'Six choses à repérer'), (12, 'Lecture', 'Doheem'), (14, 'Mots croisés et solutions', 'Douze mots de la maison'), (15, 'La carte du numéro', 'Pris, et le Breedewee'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Le mot le plus doux du numéro est son titre : Doheem, à la maison. On y perd ses clés, on y cherche ses lunettes, et le chat dort toujours au mauvais endroit. Voici de quoi le dire, pièce par pièce.",
    SOM, ['recevoir quelqu\'un', 'nommer les pièces', 'dire où sont les choses', 'demander où est un objet', 'donner votre étage'], 'breedewee_commun', L.chat(35, 270, 46)))

# 3 premiers mots
P3 = [('kommt eis dach emol besichen!', 'Venez donc nous voir !'), ('komm, mer ginn nach hei eran!', 'Viens, entrons encore ici !'), ('huel der e Stull a setz dech bei eis!', 'Prends une chaise et installe-toi avec nous !'),
      ('wëlls de e klenge Biscuit bei däi Kaffi?', 'Tu veux un petit biscuit avec ton café ?'), ('dir kënnt iech usetzen, d\'Iesse steet um Dësch!', 'Vous pouvez vous asseoir, le repas est sur la table !')]
pages.append(premiers('Premiers mots', 'Entrez, entrez !', "Un visiteur arrive. Le mot à garder : <b class='lb'>bei eis</b>, « chez nous » ou « avec nous ».", P3, 'stad_commun',
    ['wou solle mer dat Bild<br>hei ophänken?', 'hänk der däin Diplom<br>iwwer d\'Bett!', 'wou ass d\'Biischt<br>fir ze kieren?', "d'Kierbiischt steet<br>hannenaus am Schapp"],
    ['Où allons-nous accrocher ce tableau ?', 'Accroche ton diplôme au-dessus du lit !', 'Où est la brosse pour balayer ?', 'Le balai-brosse est derrière, dans la remise.'],
    "<p>Vos amis habitent loin. Invitez-les à passer :</p>" + LIGNE + "<p style='margin:0'>Votre invité boit un café. Proposez-lui un biscuit :</p>" + LIGNE))

# 4-5 la scène
PAN = [('g', 'mir kréie méi eng grouss<br>Fënster an der Stuff', 'Nous aurons une fenêtre plus grande dans le séjour.'), ('d', 'wien huet hei Jus op<br>den Teppech gesuddelt?', 'Qui a renversé du jus sur le tapis ?'),
       ('g', 'den Hond läit ënner<br>der Kusch ze schlofen', 'Le chien dort sous le canapé.'), ('d', 'deng Schlëssele leien<br>am ieweschten Tirang', 'Tes clés sont dans le tiroir du haut.'),
       ('g', 'mir hunn an der Stuff<br>en aalt Spannrad stoen', 'Nous avons un vieux rouet dans le séjour.'), ('d', 'huel der e Stull a<br>setz dech bei eis!', 'Prends une chaise et installe-toi avec nous !')]
def rouet(x, y, t):
    return f'<g transform="translate({x} {y}) scale({t/100})">' + ''.join(fil(f'M0-6L{32*c:.0f} {-6+32*s:.0f}', '#7A4B2E', 3) for c, s in ((1, 0), (-1, 0), (0, 1), (0, -1), (.7, .7), (-.7, .7), (.7, -.7), (-.7, -.7))) + fil(rond(0, -6, 34), '#A56B3C', 7) + fil('M0-6L-26 48M0-6L26 48', '#7A4B2E', 6) + pose(rond(0, -6, 6), '#5A3A1E') + '</g>'
def case(i):
    o = L.mur(i) + pp(LEA, 20, 60, .82, geste='parler' if i in (0, 2) else 'bas') + pp(TOM, 70, 60, .82, inv=True, geste='bas')
    return o + {0: '', 1: L.tapis(45, 58, 22) + plat(rond(47, 58, 4, 1.3), '#F2A32E'), 2: L.canape(45, 48, 27) + L.chien(46, 59, 17), 3: L.cle_(45, 51, 15), 4: rouet(45, 50, 22), 5: L.chaise(45, 53, 20)}[i]
CMD = [('den Hond läit ënner der Kusch ze schlofen', 'Kusch', 'Le chien dort sous le canapé.'), ('mir hunn an der Stuff en aalt Spannrad stoen', 'Stuff', 'Nous avons un vieux rouet dans le séjour.'), ('deng Schlëssele leien am ieweschten Tirang', 'Tirang', 'Tes clés sont dans le tiroir du haut.'), ('wien huet hei Jus op den Teppech gesuddelt?', 'Teppech', 'Qui a renversé du jus sur le tapis ?')]
bas5 = (boite(12, 128, 186, 84, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 36), 'exo')
 + boite(12, 220, 90, 61, "<h2>Doheem</h2><p style='margin:0'><b class='lb'>Doheem</b> : à la maison, on y est. <b class='lb'>Heem</b> : à la maison, on y va.<br><b class='lb'>" + ph("d'Kanner si midd, mir ginn elo heem") + "</b> Les enfants sont fatigués, on rentre.</p>", 'jaune')
 + boite(108, 220, 90, 61, "<h2>Chez qui ?</h2><p style='margin:0'><b class='lb'>bei</b> : chez, auprès de.<br><b class='lb'>" + ph('hie wunnt nach bei sengen Elteren') + "</b><br>Il habite encore chez ses parents.</p>", 'clair'))
pages += scene('Une scène, six répliques', 'Le tour du propriétaire', "Tom visite le salon de Léa : la traduction est sous chaque image.", PAN, case, 'pafendall_commun', bas5, '50% 60%')

# 6 la règle du chat : six prépositions de lieu
boite_ = lambda x, y, t: L.carton(x, y, t)
CHAT = [('um', 'sur (le)', lambda: boite_(0, 14, 34) + L.chat(0, -11, 26), "dir kënnt iech usetzen, d'Iesse steet um Dësch!", 'Le repas est sur la table.'),
        ('ënner', 'sous', lambda: L.chat(0, 15, 25) + L.table_(0, 4, 62), 'den Hond läit ënner der Kusch ze schlofen', 'Le chien dort sous le canapé.'),
        ('virun', 'devant', lambda: boite_(5, 4, 44) + L.chat(-9, 14, 27), "d'Kaz sëtzt virun der Fënster ze miauen", 'Le chat miaule devant la fenêtre.'),
        ('hannert', 'derrière', lambda: L.chat(9, -2, 32) + boite_(-3, 11, 38), 'hannert eiser Spillschoul ass eng ganz flott Spillplaz', "Derrière notre école maternelle, il y a une belle aire de jeux."),
        ('niewent', 'à côté de', lambda: boite_(-14, 11, 32) + L.chat(16, 12, 27), "d'Märei ass just niewent der Kierch", "La mairie est juste à côté de l'église."),
        ('tëschent', 'entre', lambda: boite_(-24, 13, 26) + boite_(24, 13, 26) + L.chat(0, 12, 26), 'tëschent de Fënsteren houng e grousse Gobelin', 'Une grande tapisserie pendait entre les fenêtres.')]

T6 = [("d'Kaz sëtzt virun der Fënster ze miauen", 'virun', 'Le chat est assis devant la fenêtre et miaule.'), ('mäi beschte Kolleeg sëtzt an der Schoul niewent mir', 'niewent', "Mon meilleur copain est assis à côté de moi à l'école."), ("ech hunn d'Muussen ënner dem Bett erausgekiert", 'ënner', "J'ai balayé les moutons sous le lit."),
      ('hannerem Schlass ass e prächtege Park', 'Hannerem', 'Derrière le château, il y a un magnifique parc.'), ('eis Schlofkummer ass um éischte Stack', 'um', 'Notre chambre est au premier étage.')]
pages.append(rub('La règle du numéro', 'La règle du chat', "Où est le chat ? Six petits mots, et vous retrouvez aussi vos lunettes.")
 + boite(12, 58, 186, 128, ''.join(f'<div>{svg("-40 -26 80 56", d(), "width:46mm;height:31mm")}<p style="margin:0"><b class="lb" style="font:700 17pt Lora">{w}</b> <span>{f}</span></p><p class="lb" style="font-size:11.4pt;line-height:1.15;margin:0">{ph(p)}</p><small>{t}</small></div>' for w, f, d, p, t in CHAT), 'chats')
 + boite(12, 194, 124, 87, '<h2><span class="cr">✎</span> Où, exactement ?</h2>' + a_trous(T6, 22, 11.8), 'exo')
 + boite(142, 194, 56, 87, "<h2>Deux mots en un</h2><p>Après ces mots, <b class='lb'>den</b> et <b class='lb'>d'</b> changent : <b class='lb'>dem</b> au masculin et au neutre, <b class='lb'>der</b> au féminin.</p><p style='margin:0'>Et <b class='lb'>dem</b> se colle volontiers : <b class='lb'>um</b>, <b class='lb'>am</b>, <b class='lb'>virum</b>, <b class='lb'>hannerem</b>, <b class='lb'>ënnerem</b>.</p>", 'jaune', 'font-size:12.4pt;line-height:1.28'))
adultes.CSS += '.chats{display:grid;grid-template-columns:repeat(3,1fr);gap:2.4mm 5mm;padding:0!important}.chats>div{background:#E4EEF3;padding:2mm 3mm;text-align:center}.chats svg{display:block;margin:0 auto}.chats span{font-size:12pt}.chats small{font-size:10.6pt;line-height:1.12;display:block;color:#3C362C}'

# 7 quatre verbes
p7, s7 = conjugaison('Quatre verbes pour la maison', "Une lampe, un tapis, un chat : chacun a sa façon d'occuper les lieux.", [('SETZEN1', 'sëtzen', 'être (assis)'), ('LEIEN2', 'leien', 'être couché'), ('STOEN1', 'stoen', 'être debout'), ('HANKEN1', 'hänken', 'pendre')],
    [('déi al Koppel sëtzt gären am Park op enger Bänk', 'sëtzen', 2, "Le vieux couple aime s'asseoir sur un banc dans le parc."), ('de Séi läit ënner enger dënner Schicht Äis', 'leien', 2, 'Le lac est sous une fine couche de glace.'), ('virun der Post steet e Stänner fir Vëloen', 'stoen', 2, 'Il y a un râtelier à vélos devant la poste.'),
     ('um Plaffong hänkt eng Neonsluucht', 'hänken', 2, 'Un néon est accroché au plafond.'), ('déi zwou Nopesche stinn erëm virun der Dier ze traatschen', 'stoen', 5, 'Les deux voisines sont encore à bavarder devant la porte.'), ('déi zwee hänken éiweg zesummen', 'hänken', 5, 'Ces deux-là sont toujours fourrés ensemble.')],
    "En français, tout « est » quelque part. En luxembourgeois, on précise : la lampe <b class='lb'>hänkt</b>, le tapis <b class='lb'>läit</b>, l'armoire <b class='lb'>steet</b>. Et le repas ? Debout, lui aussi : <b class='lb'>d'Iesse steet um Dësch</b>.")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-05', "Marathon de nuit, fusées et brocantes : le mois de mai, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("mir hunn doheem eng Millen, fir de Kaffi ze muelen") + "</b> À la maison, nous avons un moulin à café.</p>", AGENDA('27 décembre 2026')))

# 9-10
CARTES = [('Haus', 'maison', 'maison', 'dat Haus ass eenzeg a senger Aart', 'Cette maison est unique en son genre.'), ('Dier', 'porte', 'porte', 'eis Dier ass dräifach geséchert', 'Notre porte est sécurisée trois fois.'), ('Fënster', 'fenêtre', L.fenetre_, "eis Nopesch läit de ganzen Dag an der Fënster", 'Notre voisine est toute la journée à la fenêtre.'),
          ('Dësch', 'table', L.table_, 'setz nach zwee Telleren op den Dësch!', 'Mets encore deux assiettes sur la table !'), ('Stull', 'chaise', L.chaise, 'ech hätt gär en anere Stull, deen heite wackelt', 'Je voudrais une autre chaise, celle-ci est bancale.'), ('Kusch', 'canapé', L.canape, 'mir hunn eis an de Solden eng gréng Kusch kaaft', 'Nous nous sommes acheté un canapé vert pendant les soldes.'),
          ('Bett', 'lit', L.lit_, "elo geet et hopp an d'Bett!", 'Et maintenant, hop, au lit !'), ('Schaf', 'armoire', L.armoire_, 'meng Tatta huet e Schaf voller Hitt', 'Ma tante a une armoire remplie de chapeaux.'), ('Teppech', 'tapis', L.tapis, "d'Nopesch klappt den Teppech am Gaart aus", 'La voisine bat le tapis dans le jardin.'),
          ('Luucht', 'lampe', L.lampadaire, 'bei den Noperen ass nach Luucht', 'Il y a encore de la lumière chez les voisins.'), ('Schlëssel', 'clé', L.cle_, 'zut, elo ass de Schlëssel mer an de Gulli gefall!', "Zut, la clé vient de tomber dans l'égout !"), ('Kaz', 'chat', L.chat, "d'Kaz sëtzt virun der Fënster ze miauen", 'Le chat miaule devant la fenêtre.')]
adultes.OBJETS.update(maison='#B31224', porte='#8A5433')
pages += G.grande('une pièce bien remplie', 'Douze mots se cachent dans cette pièce. Dites-les à voix haute, puis trouvez leur numéro.', CARTES, G.s_maison(), 'a1-n05', "L'un pense à un objet, l'autre pose des questions. On répond seulement par <b class='lb'>jo</b> ou <b class='lb'>nee</b>.")

# 11 la chambre en désordre
def chambre():
    n = lambda i, x, y: f'<circle cx="{x}" cy="{y}" r="5" fill="#C41627"/><text x="{x}" y="{y+2.300}" text-anchor="middle" style="font:700 6.500px Lora;fill:#fff">{i}</text>'
    o = plat('M0 0H184V84H0Z', '#F1DFC0') + plat('M0 84H184V120H0Z', '#B98352') + ''.join(plat(f'M0 {y}H184V{y+.5}H0Z', '#8A5A33') for y in (92, 101, 111)) + pose('M0 81H184V85H0Z', '#FFF8EA')
    o += L.fenetre_(30, 30, 46) + L.fenetre_(100, 30, 46) + pose('M52 6H78V8H52Z', '#7A4B2E') + pose('M54 8H76V46H54Z', '#2F5F7F') + ''.join(plat(f'M54 {y}H76V{y+2.4}H54Z', '#F2B632') for y in (12, 40)) + pose(rond(65, 26, 7), '#C41627') + pose(rond(65, 26, 3.400), '#F2B632')
    o += L.armoire_(160, 58, 66) + sol(133, 97, 9) + L.chaussures(131, 94, 17) + sol(54, 99, 32) + L.canape(52, 78, 62) + L.chien(50, 97, 28) + sol(100, 99, 12) + L.pouf(101, 89, 24) + sol(24, 114, 17) + L.table_(24, 102, 38) + L.vase_(24, 86, 27) + sol(117, 65, 0) + L.tapis(104, 112, 60) + L.chat(118, 45, 17)
    return svg('0 0 184 120', o + n(1, 78, 98) + n(2, 142, 90) + n(3, 82, 18) + n(4, 37, 80) + n(5, 130, 42) + n(6, 114, 80), 'width:178mm;height:116mm')
OBJ = [('den Hond läit ënner der Kusch ze schlofen', 'Le chien dort.'), ('stell deng Schong niewent de Schaf!', 'Range tes chaussures !'), ('tëschent de Fënsteren houng e grousse Gobelin', 'Une grande tapisserie pendait.'), ('um Dësch stoung eng Vas mat Neelchesblummen', 'Un vase avec des lilas.'), ("d'Kaz sëtzt virun der Fënster ze miauen", 'Le chat miaule.'), ('setz dech op de Puff niewent dem Kannapee!', 'Assieds-toi sur le pouf !')]
MEL = [3, 0, 4, 1, 5, 2]
pages.append(rub('La chambre en désordre', 'Six choses à repérer', "Rien n'est à sa place, sauf le chat, qui a choisi la sienne.")
 + boite(12, 58, 186, 122, chambre(), 'clair arb')
 + boite(12, 188, 124, 93, "<h2><span class='cr'>✎</span> Quel numéro dans l'image ?</h2>" + ''.join(f'<p class="lig" style="margin:0 0 1.8mm;min-height:0;align-items:center"><i style="flex:0 0 9mm;height:8.500mm;border:.4mm solid var(--exo)"></i> <span style="flex:1;line-height:1.15"><b class="lb">{ph(OBJ[i][0])}</b><br><span style="font-size:10.8pt">{OBJ[i][1]}</span></span></p>' for i in MEL), 'exo')
 + boite(142, 188, 56, 93, "<h2>Un mot, deux noms</h2><p>Le canapé s'appelle <b class='lb'>Kusch</b> ou <b class='lb'>Kannapee</b>. Les deux sont justes.</p><p><b class='lb'>Schaf</b> : l'armoire. Attention, le mouton, c'est <b class='lb'>Schof</b> !</p><p style='margin:0'><b class='lb'>" + ph('dobannen an der Stuff steet en neie Schaf') + "</b> Il y a une nouvelle armoire dans le séjour.</p>", 'jaune', 'font-size:12pt;line-height:1.26'))
adultes.CSS += '.arb{padding:3mm 4mm!important}'

# 12-13 lecture
TXT = [['eist Haus steet op engem Terrain vu sechs Ar', 'an deem Haus si véier Schlofkummeren', 'eis Schlofkummer ass um éischte Stack'], ['mir haten deslescht eng Eil um Späicher', 'bei eis am Gaart wunnt en Däreldéier'],
       ['den Hond läit ënner der Kusch ze schlofen', 'ech stellen den Auto owes eran'], ['bei den Noperen ass nach Luucht', "d'Nopesch klappt den Teppech am Gaart aus"], ['mir souze bis an d\'Owesstonnen eran am Gaart ze poteren']]
GLO = [('Haus', 'maison'), ('Schlofkummer', 'chambre'), ('Stack', 'étage'), ('deslescht', 'récemment'), ('Eil', 'hibou, chouette'), ('Späicher', 'grenier'), ('Gaart', 'jardin'), ('Däreldéier', 'hérisson'), ('owes', 'le soir'), ('Noper', 'voisin'), ('Luucht', 'lumière'), ('poteren', 'bavarder')]
import foret as T, jardin as J
pages.append(lecture_('Doheem', TXT, GLO, L.chien(24, 96, 34) + pp(LEA, 66, 108, 1.02, geste='parler') + L.canape(105, 84, 62) + L.chat(112, 66, 26) + pp(TOM, 150, 108, 1.02, inv=True) + J.herisson(188, 98, 24)))
VF = [('Il y a quatre chambres dans la maison.', True), ('La chambre est au troisième étage.', False), ('Un oiseau est venu dans le grenier.', True), ('Le hérisson habite dans la cave.', False), ('Le soir, la voiture est rentrée.', True), ('On bavarde longtemps dans la cuisine.', False)]
CRIT = [('eist Appartement ass um eelefte Stack', 'eelefte', 'Notre appartement est au onzième étage.'), ('mir wunnen an engem Appartement', 'Appartement', 'Nous habitons dans un appartement.'), ('an deem Haus si véier Schlofkummeren', 'véier', 'Il y a quatre chambres dans cette maison.'), ('meng Frëndin wunnt am Ausgang vum Duerf', 'Duerf', 'Mon amie habite à la sortie du village.')]
p13, s13 = compris(VF, "<h2><span class='cr'>✎</span> Et chez vous ?</h2><p>Complétez. Puis changez le mot : dites la phrase pour vous.</p>" + a_trous(CRIT, 24, 11.6),
    "<h2>Les étages</h2><p><b class='lb'>um éischte Stack</b> : au premier.<br><b class='lb'>um drëtte Stack</b> : au troisième.<br><b class='lb'>um eelefte Stack</b> : au onzième.</p><p style='margin:0'>Le mot <b class='lb'>Stack</b> ne bouge pas. C'est le nombre qui prend <b style='white-space:nowrap'>-te</b>.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(HAUS='Quatre murs et un toit', DIER='On y frappe', KUSCH='Le chien dort dessous', BETT='On y passe la nuit', STULL='On s\'assoit dessus', SCHAF='Pleine de vêtements', TEPPECH='À plat, sur le sol', SPIGEL='On s\'y regarde', KICHEN='On y prépare le repas', GAART='Le hérisson y habite', KAZ='Elle miaule', LUUCHT='Elle éclaire')
sol14 = (S('Page 3', 'Kommt eis dach emol besichen! · Wëlls de e klenge Biscuit bei däi Kaffi?') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(w for _, w, _ in T6)) + S('Page 7', s7)
 + S('Page 11', 'De haut en bas : ' + ' · '.join(str(i + 1) for i in MEL)) + S('Page 13', s13 + '<br>' + num_l(w for _, w, _ in CRIT)))
pages.append(croises('Douze mots de la maison', DEF, sol14))

# 15 la carte
LIEU = 'breedewee_commun'
carte_du_numero('Pris', 'prise (électrique)', 'crossword', {3: 1})
pages.append(la_carte('a1-n05', 'Pris', 'Pris, et le Breedewee', 'Une arche, le soir.', 'Nom féminin', 'La prise.', 'Kräizwuert', TROIS,
    "<p>Le Breedewee, la rue Large en français, part de la ville haute, à Luxembourg. Il descend vers le Grund, le quartier du bord de l'eau.</p><p>En chemin, on passe sous une porte de pierre. Une rue vraiment large ? Son nom le dit. À vous de juger sur place.</p><p style='margin:0'><b>À voir sur place :</b> les vieux murs, et la vue sur le Grund. Descendre est facile. Gardez du souffle pour le retour.</p>",
    [('1632', 'Une porte fortifiée est bâtie sur la montée du Grund.'), ('12 %', 'La pente moyenne de cette montée.'), ('1994', 'La vieille ville entre au patrimoine mondial.')],
    f"<p><b class='lb'>{ph('am Hotel huet de Stecker vu mengem Fön net an d' + chr(39) + 'Pris gepasst')}</b><br>À l'hôtel, la fiche de mon sèche-cheveux n'allait pas dans la prise.</p>",
    "Cachez une clé. L'autre demande : ënner dem Bett ? Hannert der Dier ? Vous répondez : jo ou nee."))

# 16 l'application : nombre de touches 21 pour 38 caractères, compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('eis Schlofkummer ass um éischte Stack')
pages.append(promo('a1-n05', 'breedewee_haut', 'Faites visiter<br>par message.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">' + ph('kommt eis dach emol besichen!') + '</p>', 'Eis Schlofkummer ass um <u>éis</u>',
    '<p>Dites où se trouve votre chambre :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 21, PHRASE,
    "<p><b>Le mois prochain :</b> D'Vakanz</p><p>famibelle.github.io/LuxKeyb</p>"))
SUITE = [('', ''), ('', ''), ('haff_reimech_commun', 'Parler'), ('nei_breck_commun', 'Lire'), ('', 'Compléter'), ('stad_commun', 'Comprendre'), ('neimenster_commun', 'Conjuguer'), ('musel_commun', 'Sortir'), ('', 'Chercher'), ('', 'Réviser'),
         ('gelle_fra_commun', 'Repérer'), ('ansebuerg_commun', 'Lire'), ('esch_sauer_commun', 'Raconter'), ('pafendall_commun', 'Jouer'), (LIEU, 'Découvrir'), ('haff_reimech_commun', '')]
ecrire(ICI, pages, 'Wuertschatz A1, n° 5', SUITE)
garde_fou(ICI)
