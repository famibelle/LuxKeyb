#!/usr/bin/env python3
"""Numéro 3 du magazine pour adultes qui discutent (B1), « Ëmmer online » (mars 2027) : écrit index.html (16 pages A4) et ecoute.html.

    python3 magazine/fabriquer.py b1-n03

Les mises en page viennent de serie_b1.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_b1 import *
import manquer
from personnages import pose, plat, fil
adultes.SUJETS.update({'La journée de Tom': ('telephone', '#C41627', 22), "Ça ne marche pas !": ('ordinateur', '#C41627', 25), 'Qui, que, ce que': ('colle', '#FFC72E', 24), 'Six phrases à rallonge': ('repere', '#C41627', 23), 'Plus on clique…': ('balance', '#C41627', 25), 'Six phrases connectées': ('micro', '#C41627', 24), 'Une règle pour les écrans': ('crayon', '#E8A02E', 24), 'Douze phrases à trou': ('crayon', '#E8A02E', 25)})
pages = []

# 1 couverture : un téléphone géant entre Léa et Tom, chacun regarde le sien
def geant(x, y, k):
    o = pose('M-34-66Q-34-74-26-74H26Q34-74 34-66V66Q34 74 26 74H-26Q-34 74-34 66Z', '#1E2430') + plat('M-30-62H30V62H-30Z', '#EAF4F6') + plat('M-30-62H30V-48H-30Z', '#4A2444') + plat('M-9-70H9V-67H-9Z', '#59637A') + '<circle cy="68" r="3" fill="#59637A"/><circle cx="-22" cy="-55" r="4.400" fill="#FFD76A"/>' + plat('M-14-58H12V-55H-14ZM-14-53H2V-51H-14Z', '#C9A9C2')
    for a, b, l, c, d in ((-26, -42, 34, '#fff', 1), (-8, -24, 34, '#C41627', 0), (-26, -6, 28, '#fff', 1), (-14, 12, 40, '#C41627', 0), (-26, 30, 22, '#fff', 1)):
        o += f'<rect x="{a}" y="{b}" width="{l}" height="13" rx="3.4" fill="{c}"/>' + ''.join(f'<rect x="{a+4}" y="{b+3+4*i}" width="{l-8-7*i}" height="2" rx="1" fill="{"#B9C6CC" if d else "#F6B9C0"}"/>' for i in (0, 1))
    return f'<g transform="translate({x} {y}) scale({k})">{o}<rect x="-26" y="50" width="52" height="8" rx="4" fill="#fff"/></g>'
coeur = lambda x, y, k, c: f'<g transform="translate({x} {y}) scale({k})">' + pose('M0 9C-14-1-10-11-4-10Q0-9 0-5Q0-9 4-10C10-11 14-1 0 9Z', c) + '</g>'
pouce = lambda x, y, t, c: decoupe('pouce_haut', x, y, t, c, True)
c1 = geant(105, 204, 1.16) + pp(LEA, 44, 292, 1.55, geste='salut') + pp(TOM, 168, 292, 1.55, inv=True, geste='parler')
c1 += coeur(152, 132, 1.3, '#E4572E') + coeur(170, 118, .9, '#FFD76A') + coeur(46, 150, 1, '#E4572E') + pouce(30, 176, 20, '#1F7FA6') + pouce(182, 146, 18, '#2A9D8F')
pages.append(une('Mars', 3, 'Ëmmer online', ['Le portable à l\'école ?', 'Qui, que, ce que', 'Vingt-quatre heures sans écran'], 'neimenster_haut', c1))

# 2 édito
SOM = [(3, 'La journée de Tom', "Du premier bip à la panne"), (4, 'Pour ou contre', "Le portable à l'école ?"), (5, 'Ça ne marche pas !', 'Demander et expliquer'), (6, 'La règle du numéro', 'Qui, que, ce que'), (7, 'À vous de relier', 'Six phrases à rallonge'), (8, 'Plus on clique…', 'Plus…, plus…'), (9, 'À ne pas manquer', 'Le mois dans votre commune'),
       (10, 'Lecture', 'Vingt-quatre heures sans écran'), (12, "À l'écoute", 'Six phrases connectées'), (13, "À vous d'écrire", 'Une règle pour les écrans'), (14, 'Mots croisés et solutions', 'Douze phrases à trou'), (15, 'La carte du numéro', 'Hit, et neimënster'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Combien de fois avez-vous regardé votre téléphone aujourd'hui ? Ne comptez pas, c'est vexant. Ce numéro parle des écrans, de ce qu'ils nous prennent et de ce qu'ils nous donnent. Il se lit très bien sur papier.",
    SOM, ['raconter une panne', 'demander de l\'aide, en donner', 'défendre un avis sur les écrans', 'ajouter une précision : qui, que', 'dire « plus…, plus… »'], 'neimenster_commun', pp(TOM, 34, 293, 1.1)))

# 3 la journée de Tom
FEUIL = [('7 heures', 'Le réveil, sur la table de nuit.', 'mäin Handy vibréiert, ier e schellt', 'Mon portable vibre avant de sonner.'), ('10 heures', 'Il écrit un long message, très personnel.', 'als Äntwert op mäi Message krut ech just en Emoji', "En réponse à mon message, je n'ai reçu qu'un émoji."),
         ('13 heures', 'La pause, avec les collègues.', 'an eisem Chat ass bal all zweete Message e Meme', 'Dans notre chat, presque un message sur deux est un mème.'), ('17 heures', 'La batterie passe au rouge.', 'ech fannen de Chargeur vu mengem Handy net méi', 'Je ne trouve plus le chargeur de mon portable.'),
         ('19 heures', "Léa s'inquiète : il devait l'appeler.", 'mäin Handy ass platt, dofir konnt ech der net uruffen', "Mon portable est à plat, c'est pour ça que je n'ai pas pu t'appeler."), ('22 heures', 'Rechargé, il se rattrape au lit.', 'wann ech ze laang op de Bildschierm kucken, kréien ech de Kapp wéi', "Si je fixe l'écran trop longtemps, j'ai mal à la tête.")]
pages.append(feuilleton('Le feuilleton', 'La journée de Tom', "Un homme, un téléphone, quinze heures ensemble. Rien ne se passe comme prévu.", FEUIL,
    [('Handy', 'le portable'), ('Message', 'le message'), ('Chargeur', 'le chargeur'), ('Bildschierm', "l'écran"), ('Internet', 'Internet'), ('Passwuert', 'le mot de passe')],
    ('Un faux Anglais', f"<p style='margin:0'>{LB('Handy')} a tout d'un mot anglais. Un Londonien ne le comprendra pourtant pas : chez lui, on dit <i>mobile</i>. Le mot vient de l'allemand, qui l'a inventé.</p>"),
    ('Il manque du courant', '<p>Dans deux phrases, le téléphone va manquer de batterie, ou en manque déjà. À quelle heure ?</p><div class="reg3" style="grid-template-columns:1fr 1fr"><p class="lig" style="margin:0"><i></i></p><p class="lig" style="margin:0"><i></i></p></div>')))

# 4 pour ou contre
pages.append(debat("Le portable à l'école ?", "Faut-il l'interdire pendant la journée ? Au café, on n'est pas d'accord.",
    ("d'Professesch huet matzen an der Stonn zwee Handye confisquéiert", 'La prof a confisqué deux portables au milieu du cours.'), ('haut kann ech mir bal net méi virstellen, ouni Handy ze liewen', "Aujourd'hui, je ne m'imagine presque plus vivre sans portable."),
    [("an der Schoul mussen d'Schüler den Handy ausmaachen", "À l'école, les élèves doivent éteindre leur portable."), ('dee Kult ronderëm den Handy ass bedenklech', 'Ce culte autour du portable est inquiétant.'), ('Kanner sollen net eleng am Internet chatten', 'Les enfants ne doivent pas chatter seuls sur Internet.')],
    [('den Handy ass haut net méi ewechzedenken', "Aujourd'hui, on ne peut plus se passer du portable."), ('hautdesdaags huet quasi jiddereen en Handy', 'De nos jours, presque tout le monde a un portable.'), ('du kanns mech dëse Weekend um Handy erreechen', 'Ce week-end, tu peux me joindre sur mon portable.')],
    [('jo, du hues Recht!', 'Oui, tu as raison !'), ('theoreetesch kanns de Recht hunn, mee an der Praxis notzt et dech näischt', 'En théorie, tu as peut-être raison, mais en pratique ça ne te sert à rien.')],
    'Interdire, limiter ou laisser faire ? Prenez une phrase dans chaque colonne, puis donnez votre règle :'))

# 5 ça ne marche pas
pages.append(neuf('Ça ne marche pas !', 'Demander et expliquer', "Il y a ceux qui sont en panne et ceux qu'on appelle au secours. Neuf phrases pour les deux camps.",
    [('En panne', [('wéi, hues du keen Internet?', "Comment ça, tu n'as pas Internet ?"), ('matzen am Film ass eis Tëlee futtigaangen!', 'Notre télé est tombée en panne en plein film !'), ("d'Batterien aus der Fernsteierung si platt", 'Les piles de la télécommande sont vides.')]),
     ('Demander', [("wéi kann ech d'Spär op mengem Handy ausmaachen?", 'Comment désactiver le verrouillage de mon portable ?'), ('ass de Scanner un de Computer ugeschloss?', "Le scanner est-il branché sur l'ordinateur ?"), ('weess du, wou de Slash op der Tastatur ass?', 'Sais-tu où est la barre oblique sur le clavier ?')]),
     ('Expliquer', [('fir op eiser Internetsäit eppes ze bestellen, muss een e Benotzerkont hunn', 'Pour commander sur notre site, il faut un compte.'), ('an der App gëtt et e Button, fir den Toun auszemaachen', "Dans l'appli, un bouton coupe le son."), ('hal de Knäppchen agedréckt, wannechgelift!', "Maintenez le bouton appuyé, s'il vous plaît !")])],
    [('wéi e Browser benotz du, fir am Internet ze surfen?', 'Quel navigateur utilises-tu pour surfer sur Internet ?'), ('firwat likes de meng Fotoen ni?', 'Pourquoi ne likes-tu jamais mes photos ?')],
    ('Liken, liked, geliked', f"<p>Un verbe anglais, et <b>ge</b> devant au passé.</p><p style='margin:0'>{P('mäi leschte Post gouf vu bal all menge Kolleege geliked a geshared')}<br>Presque tous mes amis ont liké et partagé mon dernier post.</p>")))

# 6 la règle
pages.append(regle('Qui, que, ce que', "Pour préciser, on colle une petite phrase à la grande. Le mot qui sert de colle dépend du nom d'avant.",
    [('deen', 'masculin', 'ech freeë mech iwwer de Kaddo, dee mäi Frënd mer gemaach huet', ('dee', 'huet'), "Je me réjouis du cadeau que mon ami m'a fait."), ('déi', 'féminin, pluriel', "d'Bëschaarbechterin markéiert déi Beem, déi krank sinn", ('sinn',), "L'ouvrière forestière marque les arbres qui sont malades."),
     ('dat', 'neutre', "d'Fleesch, dat mir de Mëtteg zerwéiert kruten, war richteg lecker!", ('dat', 'kruten'), "La viande qu'on nous a servie à midi était délicieuse !"), ('wat', 'après « tout »', 'an eisem Geschäft fënnt de Camper alles, wat e brauch', ('wat', 'brauch'), 'Dans notre magasin, le campeur trouve tout ce dont il a besoin.')],
    f"<p><b>Une virgule avant</b>, toujours. Une seconde après, si la grande phrase continue.</p><p><b>« Qui » ou « que » ?</b> Pas de différence pour {LB('déi')} et {LB('dat')}. Seul le genre du nom compte.</p><p style='margin:0'><b>Le verbe conjugué au bout</b>, comme après {LB('datt')} ou {LB('obwuel')}.</p>",
    [('ech hu mer e Säitespigel kaaft, deen och den doudege Wénkel ofdeckt', 'deen', ''), ("d'Scouten hunn um Maart Kierf verkaaft, déi se selwer gemaach hunn", 'déi', ''), ("d'Mathematik war am Lycée dat Fach, dat ech am léifsten hat", 'Fach, dat', ''), ('a Coronazäite gouf et Leit, déi e Bandana als Mundschutz benotzt hunn', 'déi', '')]))

# 7 relier
p7, s7 = relier('Six phrases à rallonge', "Le genre du premier mot vous donne la clé : masculin, féminin, neutre ou pluriel.",
    [("d'Police blëtzt d'Chaufferen,", 'déi ze séier fueren', 'La police flashe les conducteurs qui roulent trop vite.'), ('ech iessen nëmmen Uebst,', 'dat net traitéiert ass', 'Je ne mange que des fruits non traités.'), ('nenn mer e Virnumm,', 'dee mat engem D ufänkt!', 'Donne-moi un prénom qui commence par un D !'),
     ('hien huet eng Firma fonnt,', 'déi seng Erfindung kommerzialiséiert', 'Il a trouvé une entreprise qui commercialise son invention.'), ('de Schrëftsteller fënnt keen Editeur,', 'dee säi Roman wëllt publizéieren', "L'écrivain ne trouve aucun éditeur qui veuille publier son roman."), ('de Schoulmeeschter bestrooft all Kand,', 'dat säin Heft vergiess huet', "L'instituteur punit chaque enfant qui a oublié son cahier.")],
    [('et gëtt Leit, déi', 'Il y a des gens qui…'), ('ech freeë mech iwwer de Kaddo, dee', 'Je me réjouis du cadeau que…'), ('an eisem Geschäft fënnt de Camper alles, wat', 'Dans notre magasin, le campeur trouve tout ce que…')],
    f"<p>Quel est <b>le genre</b> du nom ? {LB('deen')}, {LB('déi')} ou {LB('dat')} en dépend.</p><p>Le verbe conjugué est-il <b>le dernier mot</b> ?</p><p style='margin:0'>{LB('Deen')} perd son <b>n</b> devant certaines lettres : {LB('dee mäi Frënd')}, mais {LB('deen och')}.</p>")
pages.append(p7)

# 8 plus on clique
T8 = [('mir hunn eis schéinst Vakanzefotoe gepost', 'gepost', 'Nous avons publié nos plus belles photos de vacances.'), ('eisen Handballsmatch gouf live am Internet gestreamt', 'gestreamt', 'Notre match de handball a été diffusé en direct sur Internet.'), ("d'Computere vun der Bourse si gehackt ginn", 'gehackt', 'Les ordinateurs de la Bourse ont été piratés.'),
      ('hues du mech op dëser Foto getaggt?', 'getaggt', "M'as-tu tagué sur cette photo ?"), ('Dir kënnt Iech déi néideg Formulairë vun eiser Internetsäit eroflueden', 'eroflueden', 'Vous pouvez télécharger les formulaires sur notre site.'), ("vertipp dech net, wann s de d'Coordonnéeën an de GPS agëss", 'agëss', 'Ne te trompe pas en saisissant les coordonnées dans le GPS.')]
pages.append(quatre_et_trous('Plus on clique…', 'Plus…, plus…', f"Un seul mot, {LB('wat')}, posé deux fois. Et deux verbes, chacun au bout de sa moitié.",
    [("wat ee méi al gëtt, wat d'Zäit méi séier verflitt", ('Wat', 'wat', 'méi*'), 'Plus on vieillit, plus le temps passe vite.'), ("wat d'Loft méi bléist, wat d'Wandmille méi Stroum produzéiert", ('Wat', 'wat', 'méi*'), "Plus le vent souffle, plus l'éolienne produit de courant."),
     ('wat eng Annonce méi grouss ass, wat se méi erausstécht', ('Wat', 'wat', 'méi*'), 'Plus une annonce est grande, plus elle attire le regard.'), ('wat méi räich, wat méi gäizeg!', ('Wat', 'wat', 'méi*'), 'Plus on est riche, plus on est avare !')],
    ('Le moule', f"<p>{LB('Wat')} … {LB('méi')} … verbe, {LB('wat')} … {LB('méi')} … verbe.</p><p>Dans un proverbe, les verbes tombent : {LB('wat méi räich, wat méi gäizeg!')} Quatre mots suffisent pour se fâcher avec un oncle.</p><p style='margin:0'><b>À vous :</b> plus vous regardez votre téléphone, plus… Cherchez la fin dans votre journée d'hier.</p>"),
    'Les verbes du réseau', T8, '<p style="margin:0 0 2mm">À placer : ' + ' · '.join(LB(w) for w in sorted(w for _, w, _ in T8)) + '</p>'))

# 9 le mois
pages.append(manquer.page('2027-03', "Une soirée sans écran ? Voici le mois de mars, jour par jour.", f"<h2>Le mot du mois</h2><p>{P('fir Bretzelssonndeg hunn ech menger Freiesch eng Bretzel geschenkt')} Le bretzel s'offre le dimanche 7 mars.</p>", AGENDA('27 décembre 2026')))

# 10-11 lecture
RECIT = [('Samedi, 9 heures', "Léa et Tom ont parié : pas d'écran jusqu'à demain. Tom poste une dernière photo et éteint tout. Quel temps fera-t-il ? Il sonne chez la voisine. " + P('hues de d\'Zeitung vu gëschter nach?')),
         ('Midi', "Pour la balade, Léa a sorti une vraie carte, en papier. Personne n'a parlé dans la voiture. " + P('mir si Kilometeren a Kilometere gefuer, ouni een aneren Auto ze begéinen') + ' À l\'arrivée, Tom se bat avec les plis. ' + P("ech kréien d'Landkaart net méi zesummegefaalt") + ' Léa lève les yeux au ciel.'),
         ('Le soir', "La voisine a apporté une bougie et des couvertures. On parle de tout, et même du silence. " + P("mir souze bis an d'Owesstonnen eran am Gaart ze poteren")),
         ('Dimanche, 9 heures', "Tom rallume son téléphone. Il vibre comme une abeille. " + P('ech hunn néng nei E-Mailen a menger Mailbox') + ' Et surtout : ' + P('schonn iwwer honnert Leit hu mäi Post vun de Moie geliked') + " Il sourit, puis il repose l'appareil. Où est passée la carte ?")]
GLO = [('Zeitung', 'le journal'), ('gëschter', 'hier'), ('gefuer', 'roulé'), ('begéinen', 'croiser'), ('Landkaart', 'la carte routière'), ('zesummegefaalt', 'replié'), ('Owesstonnen', 'les heures du soir'), ('poteren', 'bavarder'), ('Mailbox', 'la boîte aux lettres'), ('iwwer', 'plus de'), ('honnert', 'cent'), ('geliked', 'aimé, liké')]
pages.append(lecture_b1('24 heures sans écran', RECIT, GLO, corps=pp(TOM, 70, 104, 1) + pp(LEA, 104, 104, 1, geste='parler') + pp(DAME, 150, 104, 1, inv=True)))
QL = [('Que demande Tom à la voisine ?', "d'Zeitung vu gëschter"), ("Qu'est-ce qui ne se replie pas ?", "d'Landkaart"), ('Où bavarde-t-on, le soir ?', 'am Gaart'), ("Combien d'e-mails l'attendent ?", 'néng'), ('Combien de gens ont liké son post ?', 'iwwer honnert Leit')]
pages.append(questions(QL, 'Et vous, sans écran ?', 'Racontez une journée, vraie ou rêvée.', ['Mueres', 'Mëttes', 'Owes', 'Nuets'],
    ('Poteren', f"<p>{LB('Poteren')}, c'est bavarder pour le plaisir, sans ordre du jour. Le contraire d'une réunion.</p><p>L'autre verbe, {LB('schwätzen')}, veut simplement dire parler.</p><p style='margin:0'>{P('iwwer Dësch gëtt net geschwat!')} On ne parle pas à table !</p>")))

# 12 à l'écoute
SONS = [('mir bestellen eis Bicher online', 'Bicher', 'une librairie sans vitrine', 'Nous commandons nos livres en ligne.', '31544d51551b4002562a07885b5140a4'), ('mäin Handy vibréiert, ier e schellt', 'vibréiert', 'un appel qui prévient', 'Mon portable vibre avant de sonner.', '280641b671b535453bc1c42e43f6fda8'),
        ('wéi, hues du keen Internet?', 'Internet', 'une question étonnée', "Comment ça, tu n'as pas Internet ?", '0e2d686ed6cfc70ecb9cae8c8f5193a3'), ("ech kucken all Owend d'Noriichten op der Tëlee", 'Noriichten', 'une habitude du soir', 'Je regarde les informations à la télé tous les soirs.', 'f6fdf63e2f09c6a73ca4a3bdf0c4e2c1'),
        ('mäin neie Smartphone mécht immens gutt Fotoen', 'Fotoen', 'un acheteur content', 'Mon nouveau smartphone fait de très bonnes photos.', 'db553661e6f6e8b00154398aa4c006a9'), ('firwat likes de meng Fotoen ni?', 'meng', 'un reproche entre amis', 'Pourquoi ne likes-tu jamais mes photos ?', '8b95f4be7d7c6cfb4d9647d0deb73dad')]
pages.append(ecoute('Six phrases connectées', SONS, 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-n03.html', (3, 5, 0, 4, 1, 2)))

# 13 écrire
pages.append(ecrire_('Une règle pour les écrans', "À la maison, au travail ou en classe : proposez une règle, et défendez-la devant ceux qui vont râler.",
    [('Constater', [('mir verplempere vill Zäit virun der Tëlee', 'Nous perdons beaucoup de temps devant la télé.'), ('ech hu keng Zäit, fir de ganzen Dag ze chatten', "Je n'ai pas le temps de chatter toute la journée.")]), ('Proposer', [('am Fliger muss een den Handy ausmaachen', "Dans l'avion, il faut éteindre son portable.")]),
     ('Prévenir', [("du kriss d'Ae wéi, wann s de stonnelaang op däi Bildschierm stuerks", "Tu vas avoir mal aux yeux, à fixer ton écran pendant des heures.")])],
    [('Où, et pour qui ?', 2), ('Quel est le problème ?', 4), ('Votre règle, en une phrase.', 2), ("Que répondez-vous à ceux qui râlent ?", 4), ("Et une exception, avec déi, deen ou dat.", 3)], 'Ma règle',
    ('et soll ee seng Zäit optimal andeelen', "Il faut organiser son temps de manière optimale. Facile à dire.")))

# 14 mots croisés
CLUE = dict(HANDY='mäin Handy vibréiert, ier e schellt', INTERNET='wéi, hues du keen Internet?', ECRAN='dee Film kucken ech léiwer am Kino um groussen Ecran', TËLEE='mir verplempere vill Zäit virun der Tëlee', RADIO='dréi wannechgelift de Radio méi lues!', FOTO='no der Präisverdeelung gouf eng Foto gemaach',
            MESSAGE='ech hunn der e Message op deng Mailbox geschwat', ZEITUNG="mir hunn d'Zeitung ofbestallt", KAMERA='ech huelen op all Rees meng Kamera mat', KABEL='hëllef mer dee Kabel opwéckelen!', FILM='de Film war mat Momenter langweileg', SMS='du kriss nach den Owend en SMS vu mir')
pages.append(croises_b1(CLUE, S('Page 3', f'{FEUIL[3][0]} (plus de chargeur) et {FEUIL[4][0]} (à plat).') + S('Page 7', s7), S('Page 8', num_l(w for _, w, _ in T8)) + S('Page 11', num_l(LB(b) for _, b in QL))))

# 15 la carte
LIEU = 'neimenster_commun'
carte_du_numero('Hit', 'succès (commercial)', 'chassecroise', {1: 1, 2: 1})
pages.append(la_carte('b1-n03', 'Hit', 'Hit, et neimënster', 'Neimënster, au Grund.', 'Nom masculin', 'Un succès.', 'Wuertplaz', TROIS,
    "<p>Au fond de la vallée, dans le quartier du Grund, des moines bénédictins ont bâti leur abbaye. Plus tard, l'endroit a servi de prison, et pour longtemps.</p><p>Depuis 2004, on y entre pour le plaisir : c'est un centre culturel, avec des concerts, des débats et des expositions gratuites.</p><p style='margin:0'><b>À voir sur place :</b> l'ancienne abbaye, et la vieille ville tout en haut du rocher.</p>",
    [('2004', "L'ancienne prison devient un centre culturel."), ('0 €', 'le prix de ses expositions.'), ('3', 'lettres : difficile de faire plus court.')],
    f"<p>{P('säin neie Krimi ass en Hit an de Bicherbutteker')}<br>Son nouveau polar est un succès dans les librairies.</p><p style='margin:0'>Attention au faux ami : {LB('ech wunnen zu Hitten')} parle d'un village.</p>",
    "Chacun cache son téléphone. Le premier qui le reprend raconte sa journée d'hier, avec trois verbes de la page 8."))

# 16 l'application. 35 touches pour 54 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('mäin Handy ass platt, dofir konnt ech der net uruffen'); assert len(PHRASE) == 54
pages.append(promo('b1-n03', 'neimenster_haut', 'Une bonne excuse,<br>vite écrite.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">' + ph('firwat likes de meng Fotoen ni?') + '</p>', 'Mäin Handy ass platt, dofir konnt ech der net <u>uru</u>',
    '<p>Léa attendait votre appel. Vite :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 35, PHRASE,
    '<p><b>Le mois prochain :</b> Eis Natur</p><p>famibelle.github.io/LuxKeyb</p>'))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('nei_breck', 'Lire'), ('stad', 'Discuter'), ('belval', 'Demander'), ('pafendall', 'Comprendre'), ('rout_breck', 'Relier'), ('ourdall', 'Comparer'), ('neimenster', 'Sortir'), ('musel', 'Lire'), ('stausei', 'Répondre'), ('neimenster', 'Écouter'), ('veianen', 'Écrire'), ('esch_sauer', 'Jouer'), ('neimenster', 'Découvrir'), ('', '')]]
ecrire(ICI, pages, 'Wuertschatz B1, n° 3', SUITE, 'b1')
page_ecoute(ICI, 'n° 3', 'les écrans et Internet', SONS)
garde_fou(ICI)
