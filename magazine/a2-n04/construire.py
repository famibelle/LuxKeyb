#!/usr/bin/env python3
"""Numéro 4 du magazine pour adultes qui avancent (A2), « Déi nei Wunneng » (avril 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a2-n04

Les mises en page viennent de serie_a2.py, les cartons et le plan de logement.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a2 import *
import manquer, logement as L, foire, manger as A
adultes.SUJETS.update({'Léa a trouvé !': ('cle', '#B31224', 24), 'Le jour des cartons': '', 'Où, et vers où ?': ('maison', '#B31224', 25), 'Quatre verbes pour déménager': '', 'Quelle pièce ?': '', 'Onze mots de la maison': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture
c1 = pp(LEA, 62, 254, 1.55) + pp(TOM, 148, 254, 1.55, inv=True, geste='salut') + L.lampadaire(26, 222, 78) + L.plante(186, 236, 44)
c1 += L.carton(105, 241.5, 42, mot='Kichen') + L.carton(98, 272, 62, mot='Bicher') + L.carton_ouvert(40, 276, 56) + L.carton(164, 274, 58, mot='Kleeder')
pages.append(une('Avril', 4, 'Déi nei Wunneng', ['Le jour du déménagement', "Où, et vers où ?", 'Un appartement pièce par pièce'], 'esch_sauer_haut', c1))
for w in ('Bicher', 'Kleeder'): assert any(w in p for p in LOD)

# 2 édito
SOM = [(3, 'Quelques messages', 'Léa a trouvé !'), (4, 'Une scène, six répliques', 'Le jour des cartons'), (6, 'La règle du numéro', 'Où, et vers où ?'), (7, 'Quatre verbes pour déménager', 'Chercher, habiter, déménager, poser'), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, "Le jeu de l'oie", 'Le déménagement'), (11, 'Quelle pièce ?', "Le plan de l'appartement"), (12, 'Lecture', 'Eis nei Wunneng'), (14, 'Mots croisés et solutions', 'Onze mots de la maison'), (15, 'La carte du numéro', "Zonk, et Esch-sur-Sûre"), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Douze cartons marqués « divers », un ascenseur capricieux, une clé au fond de l'égout : bienvenue chez vous. Ce numéro vous aide à trouver un logement, puis à survivre au samedi du déménagement.",
    SOM, ['parler du loyer', 'décrire un logement', 'dire où poser un meuble', 'demander de l\'aide', 'signaler une panne'], 'esch_sauer_commun', pp(TOM, 34, 293, 1.1)))

# 3 messages
SMS = [('g', 'meng Agentin huet déi perfekt Wunneng fir mech fonnt!', "Mon agente a trouvé l'appartement parfait pour moi !"), ('d', 'wéi vill Quadratmeter huet däin neit Appartement?', 'Combien de mètres carrés fait ton nouvel appartement ?'), ('g', 'meng Wunneng ass um drëtte Stack', 'Mon appartement est au troisième étage.'),
       ('g', 'dëse Weekend muss ech e puer Miwwele plënneren', 'Ce week-end, je dois déménager quelques meubles.'), ('d', 'dro du déi liicht Këschten, ech droen déi schwéier!', "Prends les cartons légers, je m'occupe des lourds !"), ('g', 'ouni deng Hëllef kréien ech dat doten nimools hin!', "Sans ton aide, je n'y arriverai jamais !")]
EXC = [("d'Wunneng ass zwar ganz schéin, mee de Loyer ass iwwerdriwwen", "L'appartement est très beau, mais le loyer est exagéré."), ('de Loyer am Stadkär ass bal net méi ze bezuelen', 'Au centre-ville, le loyer est presque impayable.'),
       ("am Bail steet, datt d'Chargen net am Loyer abegraff sinn", 'Le bail dit que les charges ne sont pas comprises dans le loyer.')]
pages.append(messages('Quelques messages', 'Léa a trouvé !', "Léa quitte son studio. Tom pose une question pratique, puis fait une promesse imprudente.", SMS, '<h2>Parler du loyer</h2>' + duo(EXC),
    '<h2><span class="cr">✎</span> À vous de répondre</h2><p style="margin:0 0 1mm">Votre colocataire demande : <b class="lb">' + ph("hu mir de Virement fir de Loyer scho gemaach?") + "</b> « Avons-nous déjà viré le loyer ? »</p>" + reponse('Le loyer est à payer à la fin de la semaine :') + reponse('Et il vous faut une nouvelle cuisine :')))

# 4-5 la scène
PAN = [('g', 'mooss emol, wéi grouss<br>dat Zëmmer ass!', 'Mesure donc la taille de cette pièce !'), ('d', 'mir mussen nach<br>d\'Këschten ausraumen', 'Nous devons encore vider les cartons.'),
       ('g', "et ass mer äiskal, maach<br>emol d'Heizung un!", 'Je suis gelée, allume le chauffage !'), ('d', "d'Pompel vun eiser<br>Heizung ass futti", 'La pompe de notre chauffage est cassée.'),
       ('g', 'zut, elo ass de Schlëssel<br>mer an de Gulli gefall!', "Zut, la clé vient de tomber dans l'égout !"), ('d', 'huel der e Stull a<br>setz dech bei eis!', 'Prends une chaise et installe-toi avec nous !')]
def case(i):
    o = L.mur(i) + pp(LEA, 20, 60, .82, geste='parler' if i in (0, 2) else 'bas') + pp(TOM, 70, 60, .82, inv=True, geste='salut' if i == 5 else 'bas')
    return o + {0: L.carton(45, 57, 16), 1: L.carton_ouvert(45, 57, 17) + L.carton(88, 58, 15), 2: L.plante(45, 54, 19), 3: L.carton(45, 58, 15) + L.carton(45, 45, 13), 4: L.lampadaire(45, 49, 28), 5: L.chaise(45, 54, 20) + L.carton(3, 59, 15)}[i]
CMD = [("mir mussen nach d'Këschten ausraumen", 'ausraumen', 'Nous devons encore vider les cartons.'), ("d'Pompel vun eiser Heizung ass futti", 'futti', 'La pompe de notre chauffage est cassée.'), ('huel der e Stull a setz dech bei eis!', 'Stull', 'Prends une chaise et installe-toi avec nous !')]
bas5 = (boite(12, 128, 186, 66, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 34), 'exo') + foire.article(ph('eise Betrib huet dëst Joer e Stand op enger grousser Foire'), 'Cette année, notre entreprise a un stand dans une grande foire.'))
pages += scene('Une scène, six répliques', 'Le jour des cartons', "Premier soir dans le nouvel appartement. Il fait froid, tout est en carton, mais il y a une chaise.", PAN, case, 'esch_sauer_commun', bas5, '60% 60%')

# 6 la règle : la place ou le mouvement
EX6 = [('dobannen an der Stuff steet en neie Schaf', ['an der'], 'Dans le séjour, il y a une nouvelle armoire. (elle y est)'), ('am Buedzëmmer ass et donsteg', ['Am'], 'La salle de bains est embuée. (elle ne bouge pas)'),
       ("stell e puer Rullen Toilettëpabeier an d'Buedzëmmer!", ["an d'Buedzëmmer"], 'Mets quelques rouleaux de papier dans la salle de bains ! (ils y vont)'), ("mir sinn aus dem Guttland an d'Éislek geplënnert", ["an d'Éislek"], "Nous avons déménagé du Gutland vers l'Éislek. (on change de lieu)")]
T6 = [('mir iessen all Dag an der Kichen', 'an der', 'Nous mangeons tous les jours dans la cuisine. (F)'), ('lee de Botter an de Frigo!', 'an de', 'Mets le beurre au frigo ! (M)'), ("et sinn nach zwee Heeder Zalot am Frigo", 'am', "Il y a encore deux salades au frigo. (M)"),
      ('am Summer sëtze mir dacks hannenaus op der Terrass', 'op der', "L'été, nous sommes souvent assis derrière, sur la terrasse. (F)"), ('meng Wunneng ass um drëtte Stack', 'um', 'Mon appartement est au troisième étage. (M)')]
for w, g in (('Kichen', 'F'), ('Frigo', 'M'), ('Terrass', 'F'), ('Stack', 'M'), ('Keller', 'M'), ('Zëmmer', 'N'), ('Stuff', 'F')): assert g in trouve(CAT, w), w
TB = [('dans', 'masculin', 'am', 'an de(n)'), ('', 'neutre', 'am', "an d'"), ('', 'féminin', 'an der', "an d'"), ('sur, à', 'masculin', 'um', 'op de(n)'), ('', 'neutre', 'um', "op d'"), ('', 'féminin', 'op der', "op d'")]
pages.append(rub('La règle du numéro', 'Où, et vers où ?', "L'armoire est dans le séjour, ou bien on la porte dans le séjour : le luxembourgeois ne dit pas les deux de la même façon.")
 + boite(12, 60, 186, 66, '<table class="conj ou"><tr><th></th><th></th><th>elle y est</th><th>elle y va</th></tr>' + ''.join(f'<tr><td>{a}</td><td>{b}</td><td>{c}</td><td>{d}</td></tr>' for a, b, c, d in TB) + '</table>')
 + boite(12, 132, 186, 25, "<p style='margin:0'><b>Pour le retenir :</b> <b class='lb'>am</b> finit la bouche fermée, on ne bouge plus. <b class='lb'>an d'</b> reste ouvert, comme une porte : on passe. Et <b class='lb'>um</b> suit <b class='lb'>am</b>, <b class='lb'>op</b> suit <b class='lb'>an</b>.</p>", 'jaune', 'font-size:12.6pt;line-height:1.3')
 + boite(12, 163, 186, 46, ''.join(ex(*x) for x in EX6), 'exs exb')
 + boite(12, 215, 186, 66, '<h2><span class="cr">✎</span> Elle y est, ou elle y va ?</h2><p style="margin:0 0 1.2mm;font-size:12pt">À placer : ' + ' · '.join(f"<b class='lb'>{w}</b>" for w in sorted((w for _, w, _ in T6), key=str.lower)) + '. (M) masculin, (F) féminin.</p>' + a_trous(T6, 20, 11.2), 'exo'))
adultes.CSS += '.exb .ex{padding-top:1mm;padding-bottom:1mm}.ou td,.ou th{padding:1.1mm 2mm!important}.ou td{font-size:13pt!important}'

# 7 les verbes
p7, s7 = conjugaison('Quatre verbes pour déménager', "Trois verbes bien sages, et un quatrième qui pond des œufs.", [('SICHEN1', 'sichen', 'chercher'), ('WUNNEN1', 'wunnen', 'habiter'), ('PLENNEREN2', 'plënneren', 'déménager'), ('LEEEN1', 'leeën', 'coucher')],
    [('de Student sicht e miwweléiert Zëmmer', 'sichen', 2, "L'étudiant cherche une chambre meublée."), ('mir sichen e klengt, miwweléiert Appartement', 'sichen', 3, 'Nous cherchons un petit appartement meublé.'), ('mir wunnen an engem Appartement', 'wunnen', 3, 'Nous habitons dans un appartement.'),
     ('meng Eltere leeën all Mount 300 Euro bei mäi Loyer bäi', 'leeën', 5, 'Mes parents ajoutent chaque mois 300 euros à mon loyer.'), ('wéi vill Eeër leet e Mierhong am Mount?', 'leeën', 2, "Combien d'œufs une poule pond-elle par mois ?"), ('ech wunnen um Haff Ahl', 'wunnen', 0, "J'habite au Haff Ahl.")] ,
    "<b class='lb'>Leeën</b>, c'est poser quelque chose à plat : un tapis, un livre, 300 euros. Pour ce qui se tient debout, une armoire ou une chaise, on dit <b class='lb'>stellen</b>.")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-04', "Fierkelsmaart, courses à pied et jours de marché : le mois d'avril, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("looss dech net uschmieren, haut ass den éischten Abrëll!") + "</b> Ne te laisse pas avoir, c'est le premier avril !</p>", AGENDA('27 décembre 2026')))

# 9-10
CARTES = [('Dësch', 'table', 'table', 'eisen neien Dësch huet nonzénghonnert Euro kascht', 'Notre nouvelle table a coûté mille neuf cents euros.'), ('Stull', 'chaise', 'chaise', 'ech hätt gär en anere Stull, deen heite wackelt', 'Je voudrais une autre chaise, celle-ci est bancale.'), ('Schaf', 'armoire', 'armoire', 'dëse Schaf ass aus massivem Holz', 'Cette armoire est en bois massif.'),
          ('Bett', 'lit', 'lit', 'méindes kommen ech ni gutt aus dem Bett', "Le lundi, j'ai toujours du mal à sortir du lit."), ('Kusch', 'canapé', 'canape', 'mir hunn eis an de Solden eng gréng Kusch kaaft', "Nous nous sommes acheté un canapé vert pendant les soldes."), ('Luucht', 'lampe', 'lampe', "d'Luucht huet e Wackelkontakt", 'La lampe a un faux contact.'),
          ('Fënster', 'fenêtre', 'fenetre', 'mir kréie méi eng grouss Fënster an der Stuff', 'Nous aurons une fenêtre plus grande dans le séjour.'), ('Dier', 'porte', 'porte', "maach d'Dier nëmme bäi, ech hu kee Schlëssel", "Ne ferme pas complètement la porte, je n'ai pas de clé."), ('Buedbidden', 'baignoire', 'baignoire', '', ''),
          ('Dusch', 'douche', 'douche', "mir kréien eng nei Dusch an d'Buedzëmmer installéiert", 'On nous installe une nouvelle douche dans la salle de bains.'), ('Mauer', 'mur', 'mur', '', ''), ('Loyer', 'loyer', 'billets', 'Enn der Woch ass de Loyer fälleg', 'Le loyer est à payer à la fin de la semaine.')]
CARTES[8] = ('Këscht', 'caisse', lambda x, y, t: L.carton(x, y, t), 'dës Këscht léisst sech net gutt droen, et ass keng Upak drun', "Cette caisse n'est pas facile à porter, elle n'a pas de poignée.")
CARTES[10] = ('Spigel', 'miroir', lambda x, y, t: f'<g transform="translate({x} {y})">' + L.pose(L.rond(0, 0, 34, 46), '#A56B3C') + L.pose(L.rond(0, 0, 27, 39), '#CFE9F5') + L.plat('M-14-18L6-34L14-30L-16 2Z', '#fff', .8) + '</g>', "d'Kanner hunn um Späicher e blanne Spigel fonnt", 'Les enfants ont trouvé un miroir terni au grenier.')
adultes.OBJETS.update(table='#8A5433', chaise='#B31224', armoire='#7A4B2E', lit='#6B3F9A', canape='#2F7F4C', lampe='#C98A1B', fenetre='#2F7F8C', porte='#8A5433', douche='#0E5C73', billets='#2F7F4C')
pages += G.oie('le déménagement', CARTES, [(b, c) for _, b, c in SMS], ['Les amis portent les cartons !', "L'armoire ne passe pas la porte.", "L'ascenseur fonctionne.", 'Vous cherchez la clé.'], 'pafendall_commun')

# 11 le plan
PIECES = [('le séjour', 'dobannen an der Stuff steet en neie Schaf', 'Il y a une nouvelle armoire.'), ('la cuisine', 'de Krunn an der Kichen drëpst', 'Le robinet goutte.'), ('la salle de bains', "am Buedzëmmer mussen d'Plättercher nei gefout ginn", 'Il faut refaire les joints du carrelage.'), ('la chambre', 'an hirer Schlofkummer hänke fromm Biller', 'Des images pieuses y sont accrochées.'),
          ('la cave', 'mir hu Mais am Keller', 'Nous y avons des souris.'), ('la terrasse', "d'Dauwen hunn déi ganz Terrass versaut", 'Les pigeons l\'ont toute salie.')]
MEL = [4, 1, 5, 3, 0, 2]
pages.append(rub("Le plan de l'appartement", 'Quelle pièce ?', "Six pièces, six phrases, et déjà beaucoup de réparations. Le propriétaire a promis de rappeler.")
 + boite(12, 58, 186, 116, svg('-2 -2 174 108', L.plan(), 'width:178mm;height:110mm'), 'clair arb')
 + boite(12, 182, 124, 99, "<h2><span class='cr'>✎</span> De quelle pièce parle-t-on ?</h2><p style='margin:0 0 1.6mm'>Écrivez dans chaque case le numéro de la pièce.</p>" + ''.join(f'<p class="lig" style="margin:0 0 1.6mm;min-height:0;align-items:center"><i style="flex:0 0 9mm;height:8mm;border:.4mm solid var(--exo)"></i> <span style="flex:1;line-height:1.15"><b class="lb">{ph(PIECES[i][1])}</b><br><span style="font-size:10.8pt">{PIECES[i][2]}</span></span></p>' for i in MEL), 'exo')
 + boite(142, 182, 56, 99, "<h2><span class='cr'>✎</span> Et chez vous ?</h2><p style='margin:0'>À quel étage habitez-vous ? Imitez cette phrase :</p><p style='margin:1mm 0'><b class='lb'>" + ph('eist Appartement ass um eelefte Stack') + "</b> Notre appartement est au onzième étage.</p>" + LIGNE + "<p style='margin:0'>Et combien de chambres ?</p>" + LIGNE + "<p style='margin:1mm 0 0;font-size:11pt'>Une chambre à coucher : <b class='lb'>eng Schlofkummer</b>.</p>".replace("<b class='lb'>eng Schlofkummer</b>", "<b class='lb'>Schlofkummer</b>"), 'jaune'))
adultes.CSS += '.arb{padding:3mm 4mm!important}'

# 12-13 lecture
TXT = [['meng Schwëster huet hiert Appartement iwwer eng Agence immobilière verkaaft', 'mir sinn an e fonkelneit Appartement geplënnert'], ["fir d'Plënner musse mir dräi Deeg aplangen", 'wéi de Lift uewen ukoum, goungen d\'Dieren net op'], ['mir hunn eng Wunneng mat zwou Schlofkummeren', 'an eiser Kichen hu mir e Spullsteen aus Inox'],
       ["mir hunn d'Miwwelen an eiser Wunneng ëmgestallt", 'nom Plënneren hu mer eis Bicher frësch sortéiert'], ['eis Nopesch läit de ganzen Dag an der Fënster', 'den Owend gi mer bei den Noper grillen']]
GLO = [('fonkelnei', 'flambant neuf'), ('Plënner', 'déménagement'), ('aplangen', 'prévoir'), ('Lift', 'ascenseur'), ('Dier', 'porte'), ('Spullsteen', 'évier'), ('Inox', 'acier inoxydable'), ('Miwwelen', 'meubles'), ('ëmgestallt', 'changé de place'), ('sortéiert', 'trié'), ('Nopesch', 'voisine'), ('Noper', 'voisin')]
pages.append(lecture_('Eis nei Wunneng', TXT, GLO, pp(LEA, 76, 106, 1, geste='parler') + pp(TOM, 150, 106, 1, inv=True) + L.carton(113, 101, 24) + L.carton(113, 87.5, 19) + L.plante(113, 73.5, 22) + L.carton_ouvert(180, 102, 24), '60% 60%'))
TR = [("fir d'Plënner musse mir dräi Deeg aplangen", 'Plënner', 'Il faut prévoir trois jours pour le déménagement.'), ('mir hunn eng Wunneng mat zwou Schlofkummeren', 'Schlofkummeren', 'Nous avons un appartement avec deux chambres.'), ("mir hunn d'Miwwelen an eiser Wunneng ëmgestallt", 'Miwwelen', "Nous avons changé les meubles de place."), ('den Owend gi mer bei den Noper grillen', 'Noper', 'Ce soir, nous allons faire un barbecue chez le voisin.')]
for p, _, _ in TR: assert any(p in l for l in TXT), p
p13, s13 = ordre(['Une sœur vend son appartement.', "Les portes de l'ascenseur restent fermées.", "On apprend qu'il y a deux chambres.", 'Les livres sont triés.', "La voisine regarde dehors.", 'On va manger chez le voisin.'],
    "<h2>Dire l'étage</h2><p class='lb' style='font:700 14pt/1.25 Lora;margin:0 0 2mm'>" + ph("eis Schlofkummer ass um éischte Stack") + "</p><p style='margin:0 0 2mm'>Notre chambre est au premier étage.</p><p style='margin:0'><b class='lb'>Stack</b> veut dire étage, mais aussi plante en pot, pied ou souche. Le contexte fait le tri : on arrose rarement un étage.</p>", TR,
    fin="<p style='margin:1.6mm 0 0'>Après <b class='lb'>bei</b>, chez : <b class='lb'>bei den Noper</b>, on y va. Après <b class='lb'>beim</b>, on y est déjà.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(LOYER='À payer tous les mois', KICHEN='On y prépare le repas', STUFF='Le canapé y trône', DUSCH='Plus rapide que le bain', KELLER='Sous la maison', NOPER="Il habite à côté", LIFT='En panne le jour du déménagement', STULL='On s\'assoit dessus', TRAP='Quand il n\'y a pas de LIFT', BAIL='On le signe avant les clés', ZONK='Autour du jardin')
sol14 = (S('Page 3', 'Enn der Woch ass de Loyer fälleg.<br>Mir brauchen eng nei Kichen.') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(w for _, w, _ in T6)) + S('Page 7', s7) + S('Page 11', 'De haut en bas : ' + ' · '.join(str(i + 1) for i in MEL)) + S('Page 13', s13))
pages.append(croises('Onze mots de la maison', DEF, sol14))

# 15 la carte
LIEU = 'esch_sauer_commun'
carte_du_numero('Zonk', 'clôture', 'crossword', {3: 3})
pages.append(la_carte('a2-n04', 'Zonk', 'Zonk, et Esch-sur-Sûre', 'Le bord de la Sûre.', 'Nom masculin', 'La clôture.', 'Kräizwuert', TROIS,
    "<p>À Esch, la rivière fait presque le tour du village : elle lui sert de clôture. Sur le rocher du milieu, des seigneurs ont bâti leur château vers 927.</p><p>Quand la famille s'éteint, on partage l'héritage. Les pierres du château finissent, elles aussi, par déménager : on vient s'y servir comme dans une carrière.</p><p style='margin:0'><b>À voir sur place :</b> les ruines, en accès libre, par les escaliers. Le souffle est à votre charge.</p>",
    [('927', 'environ : le premier château.'), ('1292', "Mort du dernier seigneur, Gottfried IV."), ('2006', "Les ruines passent à l'État.")],
    f"<p><b class='lb'>{ph('mir hunn en Zonk ronderëm eise Gaart gezunn')}</b><br>Nous avons mis une clôture autour de notre jardin.</p><p style='margin:0'><b class='lb'>Ronderëm</b> : tout autour.</p>",
    "L'un pense à une pièce et dit ce qu'on y trouve : un lit, un robinet… L'autre la nomme avec am ou an der. Six pièces."))

# 16 l'application : nombre de touches compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('mir brauchen eng nei Kichen'); assert len(PHRASE) == 28
pages.append(promo('a2-n04', 'esch_sauer_haut', "Écrivez au<br>propriétaire.", 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">' + ph('de Krunn an der Kichen drëpst') + '</p>', 'Mir <u>bra</u>',
    "<p>Le robinet goutte, l'évier penche. Soyez clair :</p><p><b class=\"lb\">" + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 13, PHRASE,
    '<p><b>Le mois prochain :</b> Sport</p><p>famibelle.github.io/LuxKeyb</p>'))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('pafendall', 'Écrire'), ('esch_sauer', 'Lire'), ('', 'Visiter'), ('nei_breck', 'Comprendre'), ('stad', 'Conjuguer'), ('ansebuerg', 'Sortir'), ('', 'Jouer'), ('', 'Réviser'),
         ('belval', 'Associer'), ('esch_sauer', 'Lire'), ('musel', 'Raconter'), ('stad', 'Jouer'), ('esch_sauer', 'Découvrir'), ('esch_sauer', '')]]
ecrire(ICI, pages, 'Wuertschatz A2, n° 4', SUITE, 'a2')
garde_fou(ICI)
