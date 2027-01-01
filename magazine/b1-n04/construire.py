#!/usr/bin/env python3
"""Numéro 4 du magazine pour adultes qui discutent (B1), « Eis Natur » (avril 2027) : écrit index.html (16 pages A4) et ecoute.html.

    python3 magazine/fabriquer.py b1-n04

Les mises en page viennent de serie_b1.py, les objets de nature.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_b1 import *
import manquer, foire, nature as N, jardin as J
adultes.SUJETS.update({"Une journée d'arbre": ('arbre', '#2F7F4C', 24), 'Trier, jeter, garder': ('fleches', '#C41627', 24), 'Qui a fait ça ?': ('loupe', '#C41627', 24), 'Six moitiés à recoller': ('colle', '#FFC72E', 24), 'À cause de, grâce à': ('balance', '#C41627', 25), 'Six phrases en plein air': ('micro', '#C41627', 24), 'Une lettre à la commune': ('crayon', '#E8A02E', 24), 'Douze phrases à trou': ('crayon', '#E8A02E', 25)})
pages = []

# 1 couverture : la récolte du matin, au bord de l'eau
c1 = N.nichoir(26, 190, 88) + J.oiseau(26, 152, 20) + pp(LEA, 72, 292, 1.5, geste='parler') + pp(TOM, 138, 292, 1.5, inv=True) + N.pneu(188, 262, 58) + N.sac(105, 262, 76) + N.bouteille(28, 276, 40) + N.canette(50, 283, 26) + J.papillon(176, 160, 18) + J.marguerite(168, 284, 30)
pages.append(une('Avril', 4, 'Eis Natur', ['La voiture au garage ?', 'La voix passive', 'Un matin de grand nettoyage'], 'ourdall_haut', c1))

# 2 édito
SOM = [(3, "Une journée d'arbre", 'Du pic au photographe'), (4, 'Pour ou contre', 'Laisser la voiture au garage ?'), (5, 'Trier, jeter, garder', 'Et un rendez-vous à Rambrouch'), (6, 'La règle du numéro', 'Qui a fait ça ?'), (7, 'À vous de relier', 'Six moitiés à recoller'), (8, 'À cause de, grâce à', 'Wéinst et duerch'), (9, 'À ne pas manquer', 'Le mois dans votre commune'),
       (10, 'Lecture', 'Grand nettoyage'), (12, "À l'écoute", 'Six phrases en plein air'), (13, "À vous d'écrire", 'Une lettre à la commune'), (14, 'Mots croisés et solutions', 'Douze phrases à trou'), (15, 'La carte du numéro', "Ära, et la vallée de l'Our"), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Tout le monde aime la nature. C'est au moment de sortir la poubelle que les avis se séparent. Ce numéro vous donne de quoi en parler : une forêt, un vélo, un ruisseau, et un pneu que personne n'a jeté.",
    SOM, ['parler de la forêt et des animaux', 'discuter de la voiture', 'dire ce qui est fait, sans dire qui', 'donner une cause', 'écrire à votre commune'], 'ourdall_commun', pp(LEA, 34, 293, 1.1)))

# 3 une journée d'arbre
FEUIL = [('7 heures', "On frappe. C'est l'heure du pic.", "am Fréijoer héiert een d'Spiechten am Bësch, wann se Lächer an d'Beem haen", 'Au printemps, on entend les pics faire des trous dans les arbres.'), ('9 heures', 'De nouveaux voisins, encore petits.', 'de Fierschter huet jonk Beem am Bësch geplanzt', 'Le forestier a planté de jeunes arbres dans la forêt.'),
         ('11 heures', 'Une visite moins agréable.', 'an eisem Bësch si vill Beem vum Borkenkäfer befall', 'Dans notre forêt, de nombreux arbres sont infestés par le bostryche.'), ('14 heures', "Au pied du tronc, un expert lève la tête.", "ech kann d'Vullen um Fluch ënnerscheeden", 'Je sais distinguer les oiseaux à leur vol.'),
         ('16 heures', 'Un photographe soupire derrière une fougère.', "et ass schwéier, d'Déieren an der Natur ze fotograféieren", "C'est difficile de photographier les animaux dans la nature."), ('19 heures', "On le regarde, et on compte.", 'dëse Bam ass méi ewéi honnert Joer al', 'Cet arbre a plus de cent ans.')]
pages.append(feuilleton('Le feuilleton', "Une journée d'arbre", "Il ne bouge pas, il ne parle pas, et pourtant sa journée est plus remplie que la nôtre.", FEUIL,
    [('Bësch', 'la forêt'), ('Bam', "l'arbre"), ('Fierschter', 'le forestier'), ('Spiecht', 'le pic'), ('Vull', "l'oiseau"), ('Natur', 'la nature')],
    ('Petit, mais terrible', f"<p style='margin:0'>{LB('Borkenkäfer')} : le bostryche. Ce coléoptère ne mesure que quelques millimètres. Il creuse ses galeries sous l'écorce, et l'arbre s'affaiblit.</p>"),
    ('Aïe !', '<p>Dans deux phrases, un animal abîme les arbres. À quelle heure ?</p><div class="reg3" style="grid-template-columns:1fr 1fr"><p class="lig" style="margin:0"><i></i></p><p class="lig" style="margin:0"><i></i></p></div>')))

# 4 pour ou contre
pages.append(debat('La voiture au garage ?', "Peut-on vraiment s'en passer pour aller travailler ? La discussion démarre au quart de tour.",
    ("wann d'Wieder et erlaabt, fueren ech mam Vëlo op d'Aarbecht", 'Si le temps le permet, je vais au travail à vélo.'), ('op deem knubbelege Pawee geet et mam Vëlo nëmme lues virun', "Sur ce pavé bosselé, on n'avance qu'au ralenti à vélo."),
    [("d'Vëlospist leeft iwwer Kilometere laanscht de Floss", "La piste cyclable s'étend sur des kilomètres le long de la rivière."), ('mir stoungen dräi Stonne laang am Stau', 'Nous sommes restés bloqués trois heures dans les embouteillages.'), ("d'Ëmweltschützer wëllen den Autosverkéier aschränken", 'Les écologistes veulent limiter le trafic automobile.')],
    [('mäin Elektroauto huet eng Autonomie vu bis zu 180 km', 'Ma voiture électrique a une autonomie de 180 km au maximum.'), ('ech hu mäin Diesel verkaaft an en duerch en Hybridauto ersat', "J'ai vendu ma voiture diesel pour la remplacer par une hybride."), ('ech hat nach ëmmer e Faibel fir schnell Autoen', "J'ai toujours eu un faible pour les voitures rapides.")],
    [('ech sinn nëmmen deelweis mat dir averstanen', "Je ne suis d'accord avec toi qu'en partie."), ('mat där doter Ausso sinn ech net averstanen', "Je ne suis pas d'accord avec cette affirmation.")],
    'Et vous, comment allez-vous travailler ? Prenez une phrase dans chaque colonne, puis donnez votre avis :'))

# 5 trier, jeter, garder, et la foire
pages.append(neuf('Trier, jeter, garder', 'Les bons gestes', "Neuf phrases à dire entre l'évier et le compost, avant de sortir les poubelles.",
    [('Trier', [('mir maachen doheem den Tri vum Offall', 'À la maison, nous faisons le tri des déchets.'), ('kanns de den Dreck sënneren a fortféieren?', 'Peux-tu trier les déchets et les emporter ?'), ('ech fueren eemol d\'Woch op de Recycling', 'Je vais une fois par semaine au centre de recyclage.')]),
     ('Jeter', [("d'Bätz kann een op de Kompost geheien", 'Le trognon, on peut le mettre au compost.'), ("déi Piisch ass faul, gehei se an d'Dreckskëscht!", 'Cette pêche est pourrie, jette-la à la poubelle !'), ('hues de den Dreck scho fortgefouert?', 'As-tu déjà emporté les déchets ?')]),
     ('Garder', [('hien düngt säi Gaart nëmme mat Kompost', "Il n'utilise que du compost pour son jardin."), ('mir hunn e Vullenhaischen aus Spärholz gebastelt', 'Nous avons bricolé un nichoir en contreplaqué.'), ('mir hu just nach ee Rullo Kichepabeier', "Il ne nous reste qu'un rouleau d'essuie-tout.")])],
    [], None, bas=foire.article(P('et brauch een eng Ermächtegung, fir e Stand um Maart opzeriichten').replace("<b class=\"lb\">", '').replace("<b class='lb'>", '').replace('</b>', ''), 'Il faut une autorisation pour monter un stand au marché.')))

# 6 la règle
pages.append(regle('Qui a fait ça ?', "Parfois, on ne le sait pas. Parfois, on préfère ne pas le dire. La voix passive est là pour ça.",
    [('gëtt', 'une chose, aujourd\'hui', "duerch d'Ëmweltverschmotzung gëtt eise Liewensraum zerstéiert", ('gëtt', 'zerstéiert'), 'Notre lieu de vie est détruit par la pollution.'), ('ginn', "plusieurs, aujourd'hui", "an eiser Gemeng ginn d'Offäll triéiert an deelweis recycléiert", ('ginn', 'triéiert', 'recycléiert'), 'Dans notre commune, les déchets sont triés et en partie recyclés.'),
     ('gouf', 'une chose, au passé', 'dee schéinen ale Bam gouf vum Blëtz getraff', ('gouf', 'getraff'), 'Ce bel arbre ancien a été frappé par la foudre.'), ('ass … ginn', 'au passé aussi', 'de Fierschter ass vun enger wëller Sau ugegraff ginn', ('ass', 'ugegraff', 'ginn'), 'Le garde forestier a été attaqué par une laie.')],
    f"<p><b>Le participe va au bout</b> de la phrase : {LB('zerstéiert')}, {LB('getraff')}.</p><p><b>Et le coupable ?</b> On le nomme avec {LB('vun')} ou {LB('vum')} : {LB('vum Blëtz')}, par la foudre.</p><p style='margin:0'><b>Le verbe est {LB('ginn')}</b>. Seul, il veut dire donner, devenir ou aller. Ici, il aide.</p>",
    [("d'Konstruktioun vum Gebai gouf vun der Gemeng autoriséiert", 'gouf', ''), ('eis Schwämm am Gaart gëtt mat Solarenergie gehëtzt', 'gëtt', ''), ('hei ginn 20 Logementer fir eeler Leit gebaut', 'ginn', ''), ("fréier ass d'Wäsch mat engem Blëll geklappt ginn", "d'Wäsch", '')]))

# 7 relier
p7, s7 = relier('Six moitiés à recoller', "Le vent a mélangé les phrases. Cherchez le sens d'abord, la virgule ensuite.",
    [('Glas a Pabeier ginn agesammelt,', 'fir recycléiert ze ginn', 'On collecte le verre et le papier pour les recycler.'), ('villes, wat fréier aus Glas war,', 'ass haut aus Plastik', "Beaucoup de choses autrefois en verre sont aujourd'hui en plastique."), ("wann d'Sonn schéngt,", "liwwert eis Solaranlag genuch Energie fir d'waarmt Waasser", "Quand le soleil brille, nos panneaux donnent assez d'énergie pour l'eau chaude."),
     ('fir trëppelen ze goen,', 'hues de besser, uerdentlech Schong unzedoen', 'Tu ferais mieux de mettre de bonnes chaussures pour aller marcher.'), ('ech hunn eist Vullenhaischen esou opgehaangen,', 'datt keng Kaz drukënnt', "J'ai accroché notre nichoir de façon qu'aucun chat ne l'atteigne."), ('eng Welt ouni Villercher, Beien a Bommelen', 'ass net liewenswäert', "Un monde sans oiseaux, abeilles et bourdons ne vaut pas la peine d'être vécu.")],
    [("wann d'Sonn schéngt,", 'Quand le soleil brille…'), ('an eiser Gemeng', 'Dans notre commune…'), ('eng Welt ouni', 'Un monde sans…')],
    f"<p>Après la petite phrase et sa virgule, la grande commence par <b>son verbe</b> : {LB('liwwert')}, {LB('hues')}.</p><p>Après {LB('fir')}, le verbe garde sa forme du dictionnaire, avec {LB('ze')} juste devant.</p><p style='margin:0'>Dans {LB('unzedoen')}, le {LB('ze')} s'est glissé au milieu du mot.</p>")
pages.append(p7)

# 8 la cause
T8 = [('de Fierschter huet jonk Beem am Bësch geplanzt', 'geplanzt', 'Le forestier a planté de jeunes arbres dans la forêt.'), ('an där Anlag gëtt deen ale Plastik zerklengert a recycléiert', 'zerklengert', 'Dans cette installation, le vieux plastique est broyé et recyclé.'), ("den Ornitholog huet d'Vullen an hirem Nascht beobacht", 'beobacht', "L'ornithologue a observé les oiseaux dans leur nid."),
      ('géi, sich eng Schëpp an eng Biischt, fir den Dreck opzehiewen!', 'opzehiewen', 'Va chercher une pelle et une balayette pour ramasser la saleté !'), ('am Wanter gëtt méi Stroum verbraucht ewéi am Summer', 'verbraucht', "En hiver, on consomme plus d'électricité qu'en été.")]
pages.append(quatre_et_trous('À cause de, grâce à', 'Wéinst et duerch', "Toute chose a une cause. En luxembourgeois, deux petits mots se partagent le travail.",
    [('wéinst der Dréchent gëtt et dëst Joer net vill Drauwen', ('Wéinst',), "À cause de la sécheresse, il n'y aura pas beaucoup de raisin cette année."), ('wéinst engem Accident gouf de Verkéier ëmgeleet', ('Wéinst',), "La circulation a été déviée à cause d'un accident."),
     ('duerch dës Moossnam wäerte mer vill Sue spueren', ('Duerch',), "Cette mesure nous fera économiser beaucoup d'argent."), ("duerch d'Erosioun geet ëmmer méi Akerland verluer", ('Duerch',), "L'érosion entraîne une perte croissante de terres cultivables.")],
    ('Lequel choisir ?', f"<p>{LB('Wéinst')} donne <b>la raison</b> : un accident, une sécheresse, une allergie.</p><p>{LB('Duerch')} montre <b>le moyen</b>, bon ou mauvais. C'est aussi « à travers » : {LB('duerch d\'Waasser')}, à travers l'eau.</p><p style='margin:0'><b>Dans les deux cas</b>, si la cause ouvre la phrase, le verbe la suit aussitôt. Le sujet attend son tour.</p>"),
    'Les verbes du dehors', T8, '<p style="margin:0 0 2mm">À placer : ' + ' · '.join(LB(w) for w in sorted(w for _, w, _ in T8)) + '</p>'))

# 9 le mois
pages.append(manquer.page('2027-04', "Prenez l'air : voici le mois d'avril, jour par jour.", f"<h2>Le mot du mois</h2><p>{P('mat där Keelt erfréieren eis d\'Bléien un de Beem')} Avec ce froid, les fleurs des arbres gèlent.</p>", AGENDA('27 décembre 2026')))

# 10-11 lecture
RECIT = [('Samedi, 9 heures', "Léa a tout prévu : des sacs, des gants, du café pour quarante personnes. " + P('et hate sech nëmmen zéng Leit fir eisen Trëppeltour ugemellt') + " Il a plu toute la nuit. " + P("nom ville Reen ass d'Baach ellen dréif") + " Tom regarde ses baskets blanches. Il aurait dû y penser."),
         ('11 heures', "Trois sacs sont pleins : des canettes, un pneu, une demi-chaise. La voisine, elle, montre son trésor. " + P('beim Spadséieren hunn ech eng schéi faarweg Fieder fonnt') + " Soudain, un cri. C'est Tom, de l'eau jusqu'aux genoux. " + P('ech hunn en Éil an der Baach gesinn') + " Personne ne le croit."),
         ('Midi et demi', "On compte les sacs, puis on range les gants. " + P('no eisem Trëppeltour si mir eng Hameschmier iesse gaangen') + " Le café, lui, n'est pas fini."),
         ('Le soir', "Le camion de la commune passe enfin. Les sacs partent, sauf un : Tom a gardé le pneu. Il veut y planter des tomates. Léa ne dit rien. " + P("d'Kanner waren nom Trëppeltour doudmidd") + " Les adultes aussi.")]
GLO = [('ugemellt', 'inscrits'), ('Trëppeltour', 'la randonnée'), ('Reen', 'la pluie'), ('Baach', 'le ruisseau'), ('dréif', 'trouble'), ('faarweg', 'coloré'), ('Fieder', 'la plume'), ('fonnt', 'trouvé'), ('Éil', "l'anguille"), ('gesinn', 'vu'), ('Hameschmier', 'la tartine au jambon'), ('doudmidd', 'mort de fatigue')]
pages.append(lecture_b1('Grand nettoyage', RECIT, GLO, corps=pp(TOM, 66, 104, 1, geste='salut') + pp(LEA, 104, 104, 1, geste='parler') + pp(DAME, 160, 104, 1, inv=True) + N.sac(132, 92, 27) + N.pneu(186, 95, 24)))
QL = [('Combien de personnes étaient inscrites ?', 'zéng Leit'), ('Comment est le ruisseau ?', 'ellen dréif'), ("Qu'a trouvé la voisine ?", 'eng schéi faarweg Fieder'), ("Qu'a vu Tom ?", 'en Éil'), ("Qu'a-t-on mangé ?", 'eng Hameschmier')]
pages.append(questions(QL, 'Et vous, dehors ?', 'Racontez une sortie dans la nature, réussie ou non.', ['Wou', 'Wéini', 'Mat wiem', 'Firwat'],
    ('Dreck', f"<p>{LB('Dreck')} : un seul mot pour la saleté, la boue et les déchets.</p><p>D'où la {LB('Dreckskëscht')}, la caisse à saletés : c'est la poubelle.</p><p style='margin:0'>{P('d\'Schwäi wenzelen sech am Dreck')} Les cochons se roulent dans la boue. Eux sont ravis.</p>")))

# 12 à l'écoute
SONS = [("an eiser Géigend ass d'Natur nach intakt", 'Natur', 'un habitant content', 'Dans notre région, la nature est encore intacte.', '45500395c727abf0f6d5aa3dcd9ed007'), ("am Bongert summen d'Beien", 'Beien', 'un bruit dans le verger', 'Dans le verger, les abeilles bourdonnent.', '31f9f5d24643444dad4f5c3e59076f3b'),
        ('de Fuuss huet hënt en Hong geholl', 'Fuuss', 'un vol, la nuit', 'Cette nuit, le renard a pris une poule.', '399c0cb3261d8fcd93d6a8377cbfff8c'), ("am Hierscht falen d'Blieder vun de Beem", 'Blieder', 'une autre saison', 'En automne, les feuilles tombent des arbres.', '83b91068f32b5e44658aa38df8b66ea1'),
        ('dëse Bam ass méi ewéi honnert Joer al', 'honnert', 'un grand âge', 'Cet arbre a plus de cent ans.', 'fafda794891948f5389576adeb258da0'), ("d'frësch Loft deet mer gutt", 'Loft', 'un promeneur heureux', "L'air frais me fait du bien.", '6e47c9eb982407911709f42ecd01eebf')]
pages.append(ecoute('Six phrases en plein air', SONS, 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-n04.html', (3, 5, 0, 4, 1, 2)))

# 13 écrire
pages.append(ecrire_('Une lettre à la commune', "Une piste cyclable, un arbre à sauver, une poubelle au bon endroit : demandez poliment, mais demandez.",
    [('Constater', [('schiedlech Substanze belaaschten d\'Ëmwelt', "Des substances nocives polluent l'environnement."), ("d'Energie muss méi rationell genotzt ginn", "Il faut utiliser l'énergie de façon plus rationnelle.")]), ('Demander', [('bezilt är Gemeng eng Primm, wann ee sech en E-Bike keeft?', "Votre commune verse-t-elle une prime à l'achat d'un vélo électrique ?")]),
     ('Convaincre', [('Moueren droen zur Biodiversitéit bäi', 'Les marais contribuent à la biodiversité.')])],
    [('Qui êtes-vous, où habitez-vous ?', 2), ('Que se passe-t-il ?', 4), ('Depuis quand, et à cause de quoi ? Wéinst…', 3), ('Que demandez-vous ?', 3), ("Qu'est-ce que la commune y gagne ?", 3)], 'Ma lettre',
    ('ech hu mech op der Gemeng ëmgemellt', "J'ai fait mon changement d'adresse à la commune. Gemeng, c'est la commune, et la mairie aussi.")))

# 14 mots croisés
CLUE = dict(NATUR="an eiser Géigend ass d'Natur nach intakt", BAACH='ech hunn en Éil an der Baach gesinn', BAM='dëse Bam ass méi ewéi honnert Joer al', BEIEN="am Bongert summen d'Beien", FUUSS='de Fuuss huet hënt en Hong geholl', STROUM='duerch de Stuerm war de Stroum zäitweis fort',
            LOFT='do däi Mantel un, et ass vill Loft!', HOLZ='ech hunn de ganze Mëtteg Holz gehaen', BLUMM="d'Kanner hunn eng wonnerschéi Blumm am Park gesinn", HUNNEG='ech kafe mäin Hunneg direkt beim Beienziichter', KOMPOST='hien düngt säi Gaart nëmme mat Kompost', STAU='mir mussen dee Stau ëmfueren')
pages.append(croises_b1(CLUE, S('Page 3', f'{FEUIL[0][0]} (le pic) et {FEUIL[2][0]} (le bostryche).') + S('Page 7', s7), S('Page 8', num_l(w for _, w, _ in T8)) + S('Page 11', num_l(LB(b) for _, b in QL))))

# 15 la carte
LIEU = 'ourdall_commun'
carte_du_numero('Ära', 'ère', 'chassecroise', {3: 3})
pages.append(la_carte('b1-n04', 'Ära', "Ära, et la vallée de l'Our", "La vallée de l'Our.", 'Nom féminin', "L'ère.", 'Wuertplaz', TROIS,
    "<p>L'Our dessine la frontière avec l'Allemagne, au fond d'une vallée étroite et boisée. Elle finit sa course dans la Sûre.</p><p>Une moule d'eau douce y vit encore : la moule perlière. C'est la dernière population du pays, et elle ne supporte que l'eau propre.</p><p style='margin:0'><b>À voir sur place :</b> la promenade de Vianden à Stolzembourg, avec ses passerelles de bois au bord du rocher.</p>",
    [('78 km', "la longueur de l'Our."), ('2005', 'création du Naturpark Our.'), ('420 km²', 'pour huit communes.')],
    f"<p>{P('mam neie Joerdausend gouf d\'Ära vum Euro agelaut')}<br>Le nouveau millénaire a ouvert l'ère de l'euro.</p><p style='margin:0'>{LB('Gouf')} … {LB('agelaut')} : le passif de la page 6, encore lui.</p>",
    "L'un dit une phrase au passif, sans le coupable : le gâteau a été mangé. L'autre trouve qui, en trois questions."))

# 16 l'application. 26 touches pour 45 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('eng propper Ëmwelt ass eis éischt Prioritéit!'); assert len(PHRASE) == 45, len(PHRASE)
pages.append(promo('b1-n04', 'ourdall_haut', 'Un message clair<br>comme de l\'eau.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Tom', svg('-16.5 -64 34 34', pp(TOM, 0, 0, 1)), '<p class="lb">' + ph('hues de den Dreck scho fortgefouert?') + '</p>', 'Eng propper Ëmwelt ass eis <u>éi</u>',
    '<p>Tom demande si vous avez sorti les déchets. Répondez avec panache :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 26, PHRASE,
    "<p><b>Le mois prochain :</b> Eis Sproochen</p><p>famibelle.github.io/LuxKeyb</p>"))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('mellerdall', 'Lire'), ('stad', 'Discuter'), ('conzefenn', 'Trier'), ('hohllay', 'Comprendre'), ('stausei', 'Relier'), ('musel', 'Expliquer'), ('haff_reimech', 'Sortir'), ('ourdall', 'Lire'), ('kallektuffquell', 'Répondre'), ('conzefenn', 'Écouter'), ('veianen', 'Écrire'), ('esch_sauer', 'Jouer'), ('ourdall', 'Découvrir'), ('', '')]]
ecrire(ICI, pages, 'Wuertschatz B1, n° 4', SUITE, 'b1')
page_ecoute(ICI, 'n° 4', 'la nature', SONS)
garde_fou(ICI)
