#!/usr/bin/env python3
"""Numéro 5 du magazine pour adultes qui discutent (B1), « Eis Sproochen » (mai 2027) : écrit index.html (16 pages A4) et ecoute.html.

    python3 magazine/fabriquer.py b1-n05

Les mises en page viennent de serie_b1.py, les objets de ecole.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_b1 import *
import manquer, ecole as C
adultes.SUJETS.update({'Le premier cours du soir': ('cartable', '#C41627', 24), 'Demander, vérifier, ralentir': ('question', '#C41627', 24), 'La question cachée': ('loupe', '#C41627', 24), 'Six phrases coupées au milieu': ('colle', '#FFC72E', 24), 'Trois façons de dire « quand »': ('horloge', '#C41627', 25), 'Six phrases bien dites': ('micro', '#C41627', 24), "S'inscrire à un cours": ('crayon', '#E8A02E', 24), 'Douze phrases à trou': ('crayon', '#E8A02E', 25)})
pages = []

# 1 couverture : la classe en plein air
c1 = C.tableau(106, 196, 124) + pp(LEA, 42, 292, 1.5, geste='parler') + pp(TOM, 168, 292, 1.5, inv=True) + C.livres(106, 272, 62) + C.crayon_(82, 246, 34) + C.cahier_(128, 243, 32)
pages.append(une('Mai', 5, 'Eis Sproochen', ['Le premier cours du soir', 'Faut-il des notes ?', 'La question cachée'], 'priedegtstull_haut', c1))

# 2 édito
SOM = [(3, 'Le feuilleton', 'Le premier cours du soir'), (4, 'Pour ou contre', "Des notes à l'école ?"), (5, 'Poser une question', 'Demander, vérifier, ralentir'), (6, 'La règle du numéro', 'La question cachée'), (7, 'À vous de relier', 'Six phrases coupées au milieu'), (8, 'Als, wéi, wann', 'Trois façons de dire « quand »'), (9, 'À ne pas manquer', 'Le mois dans votre commune'),
       (10, 'Lecture', "Le soir de l'examen"), (12, "À l'écoute", 'Six phrases bien dites'), (13, "À vous d'écrire", "S'inscrire à un cours"), (14, 'Mots croisés et solutions', 'Douze phrases à trou'), (15, 'La carte du numéro', 'Datz, et le Priedegtstull'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Apprendre une langue, c'est accepter de dire des bêtises devant témoins. Vous le faites déjà, bravo. Ce numéro vous donne de quoi demander qu'on répète, qu'on ralentisse, et qu'on ne vous mette pas une mauvaise note.",
    SOM, ['faire répéter, poliment', "discuter de l'école", 'glisser une question dans une phrase', 'raconter un souvenir de classe', 'vous inscrire à un cours'], 'priedegtstull_commun', pp(TOM, 34, 293, 1.1)))

# 3 le feuilleton
FEUIL = [('18 h 30', 'Tom entre et compte les chaises. Douze.', 'ech hu mech an de Sproochecours fir Debutanten ageschriwwen', 'Je me suis inscrit au cours de langue pour débutants.'), ('18 h 45', "Première page, premier tableau, première sueur.", 'ech verstinn dës grammatesch Reegel net', 'Je ne comprends pas cette règle de grammaire.'),
         ('19 h 10', 'Au fond de la classe, on entend mal.', 'schwätz e bësse méi haart, wannechgelift, ech verstinn dech net!', "Parle un peu plus fort, s'il te plaît, je ne te comprends pas !"), ('19 h 40', 'Un mot de vingt lettres apparaît au tableau.', 'ech froe mech, wat dat Wuert bedeit', 'Je me demande ce que ce mot veut dire.'),
         ('19 h 41', "La voisine a une idée.", 'kanns de dat Wuert am Dictionnaire nokucken?', 'Peux-tu vérifier ce mot dans le dictionnaire ?'), ('20 h 30', "Dans l'escalier, tout le monde a la même excuse.", 'als Kand huet ee vill méi Facilitéit, fir Sproochen ze léieren, ewéi en Erwuessenen', "Enfant, on apprend les langues bien plus facilement qu'un adulte.")]
pages.append(feuilleton('Le feuilleton', 'Le premier cours du soir', "Deux heures, douze chaises, une cafetière. On en sort plus léger, ou le contraire.", FEUIL,
    [('Sprooch', 'la langue'), ('Cours', 'le cours'), ('Reegel', 'la règle'), ('Wuert', 'le mot'), ('Dictionnaire', 'le dictionnaire'), ('Feeler', "l'erreur")],
    ('Et dehors ?', f"<p style='margin:0'>Les communes proposent aussi des cours du soir. {P('eis Gemeng bitt neierdéngs Owescoursen un, fir Lëtzebuergesch ze léieren')} Demandez à la vôtre.</p>"),
    ('Perdu !', "<p>À deux moments, on ne comprend pas. À quelle heure ?</p><div class='reg3' style='grid-template-columns:1fr 1fr'><p class='lig' style='margin:0'><i></i></p><p class='lig' style='margin:0'><i></i></p></div>")))

# 4 pour ou contre
pages.append(debat("Des notes à l'école ?", "Un chiffre en rouge au bas d'une page : est-ce que cela aide à apprendre ? À table, le ton monte vite.",
    ('eise Schoulmeeschter war streng, awer gerecht', 'Notre instituteur était sévère, mais juste.'), ('an der Schoul léieren d\'Kanner, am Grupp zesummenzeschaffen', "À l'école, les enfants apprennent à travailler en groupe."),
    [('déi nei Programmer fuerderen d\'Schüler net genuch', 'Les nouveaux programmes ne demandent pas assez aux élèves.'), ('mat deem Diplom stinn engem all Dieren op', 'Ce diplôme ouvre toutes les portes.'), ("d'Studentin huet sech gutt op hiren Exame virbereet", "L'étudiante a bien préparé son examen.")],
    [("d'Schüler kënne bei dëser Aufgab hir Fantasie spille loossen", 'Pour ce devoir, les élèves peuvent laisser jouer leur imagination.'), ('nëmme well s de eng schlecht Zensur hues, heescht dat net, datt s de domm bass!', "Une mauvaise note ne veut pas dire que tu es bête !"), ('et wier eng Katastroph, wann ech den Examen net géif packen!', "Ce serait une catastrophe si je ratais l'examen !")],
    [('naja, do sinn ech awer ganz anerer Meenung!', "Là, je suis d'un tout autre avis !"), ('jo, du hues Recht!', 'Oui, tu as raison !')],
    'Que gardez-vous de vos bulletins ? Une phrase de chaque colonne, puis votre avis :'))

# 5 poser une question
pages.append(neuf('Poser une question', 'Demander, vérifier, ralentir', "Trois réflexes pour rester dans la conversation, même quand elle va plus vite que vous.",
    [('Demander', [('wéi gëtt dat Wuert richteg getrennt?', 'Où coupe-t-on ce mot en fin de ligne ?'), ('ass dat Wuert männlech oder sächlech?', 'Ce mot est-il masculin ou neutre ?'), ('weess du, wéi een dat Wuert richteg prononcéiert?', 'Sais-tu comment on prononce bien ce mot ?')]),
     ('Vérifier', [('wéi soll ech dat Wuert ofkierzen?', 'Comment dois-je abréger ce mot ?'), ('gëtt d\'Wuert „Kullang“ vir mat engem K oder mat engem C geschriwwen?', "Le mot « Kullang » s'écrit-il avec un K ou un C au début ?"), ('Dir hutt bei mengem Numm e Buschtaf vergiess', 'Vous avez oublié une lettre dans mon nom.')]),
     ('Ralentir', [('schwätz e bësse méi lues, ech sinn net daf!', 'Parle un peu moins fort, je ne suis pas sourd !'), ('schreif net esou haseleg, et kann een näischt liesen!', "N'écris pas si vite, on ne peut rien lire !"), ('ech hunn dech net däitlech héieren, so dat Wuert nach eng Kéier!', "Je ne t'ai pas bien entendu, répète ce mot !")])],
    [('spills de nach ëmmer Bassgittar an enger Band?', 'Joues-tu encore de la basse dans un groupe ?'), ('wat war eigentlech däi Liblingsfach an der Schoul?', "Quelle était ta matière préférée à l'école ?")],
    ('Lues, haart', f"<p>{LB('lues')} : lentement, et aussi doucement, à voix basse.</p><p>{LB('haart')} : fort, et aussi dur.</p><p style='margin:0'>On demande donc : {LB('méi lues')} ou {LB('méi haart')}.</p>")))

# 6 la règle
pages.append(regle('La question cachée', "« Qu'est-ce que c'est ? » est une question. « Je me demande ce que c'est » en cache une. Le verbe, lui, change de place.",
    [('ob', 'si, oui ou non', 'ech weess net, ob däi Projet realisabel ass', ('ob', 'ass'), 'Je ne sais pas si ton projet est réalisable.'), ('wou', 'où', 'weess du, wou de Slash op der Tastatur ass?', ('wou', 'ass'), 'Sais-tu où est la barre oblique sur le clavier ?'),
     ('wéi', 'comment', 'ech verstinn net, wéi däi Baart esou séier kann nowuessen', ('wéi', 'kann'), 'Je ne comprends pas comment ta barbe repousse si vite.'), ('firwat', 'pourquoi', 'ech weess net, firwat eise Chef granzeg ass', ('firwat', 'ass'), "Je ne sais pas pourquoi notre chef est de mauvaise humeur.")],
    f"<p><b>Une virgule</b>, le mot de la question, et le verbe conjugué part vers la fin.</p><p><b>« Si »</b> a deux traductions : {LB('ob')} pour oui ou non, {LB('wann')} pour une condition.</p><p style='margin:0'><b>Pour commencer :</b> {LB('ech weess net')}, {LB('ech froe mech')}, {LB('weess du')}. Trois clés, toutes les portes.</p>",
    [('weess du, wéi vill Mounden de Saturn huet?', 'wéi', ''), ('weess du, ob dës Champignonen iessbar sinn?', 'ob', ''), ('ech weess net méi genee, ëm wéi vill Auer de Concert ugeet', 'wéi', ''), ('bei him weess een ni, ob e flunkert oder net', 'ob', '')]))

# 7 relier
p7, s7 = relier('Six phrases coupées au milieu', "La cloche a sonné trop tôt. Rendez à chaque phrase sa seconde moitié.",
    [('wéi dat geschitt ass,', 'war ech ewell am Lycée', "Quand c'est arrivé, j'étais déjà au lycée."), ("d'Aufgab ass net komplizéiert,", 'du muss just kënne logesch denken', "L'exercice n'est pas compliqué, il faut juste de la logique."), ('du däerfs eréischt eraus spille goen,', 'wann s de deng Hausaufgabe gemaach hues!', 'Tu ne pourras aller jouer dehors que tes devoirs faits !'),
     ('de Schüler huet gelaacht,', 'well säi Bänknoper Grimasse geschnidden huet', "L'élève a ri, car son voisin faisait des grimaces."), ('déi Aufgab war esou schwiereg,', 'datt kee vun de Schüler se fäerdegbruecht huet', "Ce devoir était si difficile qu'aucun élève n'y est arrivé."), ('schwätz net', 'an esou engem aggressiven Tounfall mat mir!', 'Ne me parle pas sur ce ton agressif !')],
    [('ech weess net, firwat', 'Je ne sais pas pourquoi…'), ('weess du, wou', 'Sais-tu où…'), ('ech froe mech, wat', 'Je me demande ce que…')],
    f"<p>Après {LB('datt')}, {LB('well')} et {LB('wann')}, le verbe conjugué file au bout.</p><p>{LB('Esou')} … {LB('datt')} : si… que. La cause d'abord, l'effet ensuite.</p><p style='margin:0'>{LB('Eréischt')} veut dire « seulement », pour le temps : pas avant.</p>")
pages.append(p7)

# 8 als, wéi, wann
T8 = [('ech hu meng Grammaire doheem leie gelooss', 'gelooss', "J'ai oublié ma grammaire à la maison."), ("d'Joffer huet de Kanner d'Vokabelen agetriichtert", 'agetriichtert', "La maîtresse a fait entrer le vocabulaire dans la tête des enfants."), ('de Schoulmeeschter huet de Kanner en däitschen Text diktéiert', 'diktéiert', "L'instituteur a dicté un texte allemand aux enfants."),
      ("d'Professesch huet matzen an der Stonn zwee Handye confisquéiert", 'confisquéiert', 'La prof a confisqué deux portables en plein cours.'), ("d'Léierin huet de Kanner Aarbechtsblieder mat Rechenaufgaben ausgedeelt", 'ausgedeelt', "L'institutrice a distribué des feuilles de calcul aux enfants.")]
pages.append(quatre_et_trous('Als, wéi, wann', 'Trois façons de dire « quand »', "En français, un seul mot suffit. En luxembourgeois, il faut choisir : un âge, un jour, ou une habitude.",
    [('als Student hat ech e Korrespondent an England', ('Als',), "Étudiant, j'avais un correspondant en Angleterre."), ('wéi de Match eriwwer war, haten d\'Ersatzspiller all kal Féiss', ('Wéi',), "Quand le match a été fini, les remplaçants avaient tous froid aux pieds."),
     ('wann ech déi Ballad liesen, ginn ech ganz melancholesch', ('Wann',), 'Quand je lis cette ballade, je deviens tout mélancolique.'), ('wann ech jee sollt am Lotto gewannen, da maachen ech eng Weltrees', ('Wann',), 'Si un jour je gagne au loto, je ferai le tour du monde.')],
    ('Lequel choisir ?', f"<p>{LB('Als')} devant un nom, sans article : un âge ou un rôle. {LB('Als Kand')}, enfant.</p><p>{LB('Wéi')} pour une seule fois, dans le passé.</p><p style='margin:0'>{LB('Wann')} pour ce qui se répète, et pour ce qui viendra. C'est aussi le « si » de la condition.</p>"),
    'Souvenirs de classe', T8, '<p style="margin:0 0 2mm">À placer : ' + ' · '.join(LB(w) for w in sorted(w for _, w, _ in T8)) + '</p>'))

# 9 le mois
pages.append(manquer.page('2027-05', "Une soirée Eurovision, un symposium de sculpture, du jazz : le mois de mai, jour par jour.", f"<h2>Le mot du mois</h2><p>{P('d' + chr(39) + 'Musek ass eng universal Sprooch')} La musique est une langue universelle.</p>", AGENDA('27 décembre 2026')))

# 10-11 lecture
RECIT = [('Mardi, 18 heures', "La prof annonce un contrôle pour jeudi. Tom ouvre son sac, le vide, le secoue. " + P('ech hu meng Grammaire doheem leie gelooss') + " Il décide de travailler le lendemain, au calme. Le lendemain, il revient fier de lui. " + P('ech hu mir an der Bibliothéik e flott Buch geléint') + " C'est un roman policier."),
         ('Mercredi, minuit', "Le coupable n'est toujours pas trouvé, et la grammaire non plus n'avance pas. " + P('bei där schwaacher Luucht kréien ech näischt gelies') + " Tom éteint. Il dort très bien."),
         ('Jeudi, 19 heures', "Dans la classe, on n'entend que les stylos. " + P('an der Prüfung däerfe mer en zweesproochegen Dictionnaire benotzen') + " Tom cherche un mot, puis un autre, puis l'heure. " + P('verschidde Schüler haten e Glécksbrénger mat an den Exame bruecht') + " Lui a oublié le sien, avec la grammaire."),
         ('Le lundi suivant', "Un message arrive chez Léa. " + P('gëschter sinn ech gewuer ginn, datt ech duerchgefall sinn') + " Elle prépare une phrase gentille. Dix minutes plus tard, le téléphone sonne. Il y a deux Tom dans la classe, et la prof a confondu. " + P('ee Gléck, datt alles nëmmen e Mëssverständnes war!') + " L'autre Tom, lui, n'a pas encore été prévenu.")]
GLO = [('Grammaire', 'la grammaire'), ('Bibliothéik', 'la bibliothèque'), ('geléint', 'emprunté'), ('schwaach', 'faible'), ('Luucht', 'la lumière'), ('Prüfung', "l'examen"), ('zweesproocheg', 'bilingue'), ('Glécksbrénger', 'le porte-bonheur'), ('gewuer ginn', 'apprendre'), ('duerchgefall', 'recalé'), ('Gléck', 'la chance'), ('Mëssverständnes', 'le malentendu')]
pages.append(lecture_b1("Le soir de l'examen", RECIT, GLO, corps=C.tableau(106, 76, 58) + pp(TOM, 58, 104, 1, geste='parler') + pp(LEA, 154, 104, 1, inv=True) + C.cahier_(185, 95, 20)))
QL = [("Qu'est-ce que Tom a oublié ?", 'meng Grammaire'), ('Où a-t-il emprunté un livre ?', 'an der Bibliothéik'), ("Qu'a-t-on le droit d'utiliser ?", 'en zweesproochegen Dictionnaire'), ("Qu'ont apporté certains élèves ?", 'e Glécksbrénger'), ('Et à la fin ?', 'e Mëssverständnes')]
pages.append(questions(QL, 'Et vous, en classe ?', "Racontez un souvenir d'école, bon ou mauvais.", ['Als Kand', 'Wéi', 'Firwat', 'Wien'],
    ('Datz et compagnie', f"<p>{LB('Datz')} : la note insuffisante. {LB('Nott')} : la note, bonne ou mauvaise.</p><p>{LB('Prüfung')} et {LB('Examen')} : le contrôle, l'examen.</p><p style='margin:0'>{P('hatt huet eng reell Chance, den Examen ze packen')} Elle a de vraies chances de réussir l'examen.</p>")))

# 12 à l'écoute
SONS = [('dësen Dolmetscher schwätzt siwe Sproochen', 'siwe', 'un métier', 'Cet interprète parle sept langues.', '4f8917fba45f093c851f4b4582e8f3cb'), ('entschëllegt, ech hu mech verwielt!', 'verwielt', 'une erreur au téléphone', "Excusez-moi, je me suis trompé de numéro !", '632ed615dd3312dca1674e1d7f261c91'),
        ('hal op mat jäizen a schwätz normal mat mer!', 'normal', 'quelqu\'un qui en a assez', 'Arrête de crier et parle-moi normalement !', '173652179b96f4cbbc71aba858ff080c'), ('ech schécken der déi Dokumenter mat E-Mail', 'Dokumenter', 'une promesse de bureau', "Je t'envoie les documents par e-mail.", 'a5ee9d41238a91dca930c7af583e631a'),
        ('eis Schoul huet en aneren Horaire kritt', 'Horaire', "du nouveau à l'école", "Notre école a changé d'horaire.", '1f0ecc2017ae3f46ad3dcb8c9cb7bf71'), ("d'Joffer freet d'Vokabelen op", 'Vokabelen', 'le début du cours', "La maîtresse interroge sur le vocabulaire.", '86c86d862b3795ca8843d6f228a484c5')]
pages.append(ecoute('Six phrases bien dites', SONS, 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-n05.html', (4, 2, 5, 0, 3, 1)))

# 13 écrire
pages.append(ecrire_("S'inscrire à un cours", "Le cours du soir est complet ? Écrivez quand même. Une place se libère toujours au troisième cours, celui de la grammaire.",
    [('Se présenter', [('mäi Monni schwätzt fléissend véier Sproochen', 'Mon oncle parle couramment quatre langues.'), ('ech ka mech am beschten a menger Mammesprooch ausdrécken', "C'est dans ma langue maternelle que je m'exprime le mieux.")]), ('Dire pourquoi', [('ech sinn an engem Cours, fir Lëtzebuergesch ze léieren', "Je suis un cours pour apprendre le luxembourgeois.")]),
     ('Conclure', [('ech si jidderzäit per E-Mail ze erreechen, och de Weekend', 'Je suis joignable à tout moment par e-mail, même le week-end.')])],
    [('Qui êtes-vous ?', 2), ('Quelles langues parlez-vous déjà ?', 3), ('Pourquoi ce cours ? Fir … ze', 4), ('Quand êtes-vous libre ?', 3), ('Votre question. Ech froe mech, ob…', 3)], 'Mon inscription',
    ('schonn als Jugendlech huet meng Tatta sech fir Sproochen interesséiert', "Adolescente déjà, ma tante s'intéressait aux langues. Un modèle pour votre première phrase.")))

# 14 mots croisés
CLUE = dict(SCHOUL='eis Schoul huet en aneren Horaire kritt', BUCH='den Institut huet en neit Buch editéiert', WUERT='dat Wuert gëtt bal ni benotzt', SPROOCH="d'Musek ass eng universal Sprooch", PAUS="an der Paus spillen d'Bouwe Fussball", JOFFER="d'Joffer freet d'Vokabelen op",
            COURS='deen neie Cours huet en enormen Zoulaf', TEXT='deen Text ass mir ze vill abstrakt', DATZ='fir déi do Ried häss de eng Datz verdéngt!', BUSCHTAF='jee no Wuert gëtt de Buschtaf J anescht ausgeschwat', NOTT='firwat krus du esou eng schlecht Nott am Turnen?', SAZ='de Sujet am Saz steet ëmmer am Nominativ')
pages.append(croises_b1(CLUE, S('Page 3', f'{FEUIL[1][0]} (la règle) et {FEUIL[2][0]} (le fond de la classe). Et 19 h 40, si vous voulez.') + S('Page 7', s7), S('Page 8', num_l(w for _, w, _ in T8)) + S('Page 11', num_l(LB(b) for _, b in QL))))

# 15 la carte
LIEU = 'priedegtstull_commun'
carte_du_numero('Datz', 'note insuffisante', 'chassecroise', {2: 1, 3: 1})
pages.append(la_carte('b1-n05', 'Datz', 'Datz, et le Priedegtstull', 'Un escalier, le soir.', 'Nom féminin', 'La mauvaise note.', 'Wuertplaz', TROIS,
    "<p>Le Priedegtstull, la chaire du prédicateur, est un grand rocher à la sortie de Berdorf. Il se dresse au-dessus de la route de Grundhof.</p><p>Il a changé de nom : on l'appelait autrefois la Tête de Turc. En 1919, on l'équipe de marches et d'escaliers de fer.</p><p style='margin:0'><b>À voir sur place :</b> la montée entre les parois, puis la vue. Là-haut, tout le monde parle fort. Le nom du rocher y est peut-être pour quelque chose.</p>",
    [('1919', 'les marches et les escaliers de fer.'), ('W3', 'le sentier local qui y passe.'), ('2 noms', 'pour un seul rocher.')],
    f"<p>{P('fir déi do Ried häss de eng Datz verdéngt!')}<br>Pour ce discours, tu aurais mérité une mauvaise note !</p><p style='margin:0'>{LB('Ried')} : le discours. Du haut d'une chaire, attention à ce qu'on dit.</p>",
    "L'un cache une question : ech froe mech, wou… L'autre la rend directe : wou ass…? Cinq fois, puis on échange."))

# 16 l'application. 27 touches pour 43 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('schwätz e bësse méi lues, ech sinn net daf!')
pages.append(promo('b1-n05', 'priedegtstull_haut', 'Écrivez comme<br>vous parlez.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">' + ph('lauschter mir gutt no, ech soen der et keng zweemol!') + '</p>', 'Schwätz e bësse méi <u>l</u>',
    '<p>Léa écrit tout en majuscules. Calmez le jeu :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 27, PHRASE,
    "<p><b>Le mois prochain :</b> Op der Rees</p><p>famibelle.github.io/LuxKeyb</p>"))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('neimenster', 'Lire'), ('gelle_fra', 'Discuter'), ('veianen', 'Demander'), ('felsmillen', 'Comprendre'), ('rout_breck', 'Relier'), ('ansebuerg', 'Expliquer'), ('stausei', 'Sortir'), ('priedegtstull', 'Lire'), ('hohllay', 'Répondre'), ('haff_reimech', 'Écouter'), ('stad', 'Écrire'), ('mellerdall', 'Jouer'), ('priedegtstull', 'Découvrir'), ('', '')]]
ecrire(ICI, pages, 'Wuertschatz B1, n° 5', SUITE, 'b1')
page_ecoute(ICI, 'n° 5', "l'école et les langues", SONS)
garde_fou(ICI)
