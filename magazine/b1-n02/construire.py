#!/usr/bin/env python3
"""Numéro 2 du magazine pour adultes qui discutent (B1), « D'Fuesent » (février 2027) : écrit index.html (16 pages A4) et ecoute.html.

    python3 magazine/fabriquer.py b1-n02

Les mises en page viennent de serie_b1.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_b1 import *
import manquer
from personnages import pose, plat, fil
adultes.SUJETS.update({'Deux mois de fêtes': '', 'Raconter son déguisement': ('danseurs', '#C41627', 25), 'Bien que, même si': ('balance', '#C41627', 25), 'Six surprises': ('colle', '#FFC72E', 24), 'Autrefois, aujourd\'hui': ('sablier', '#C41627', 21), 'Six phrases de carnaval': ('micro', '#C41627', 24), 'Une fête de chez vous': ('livre', '#C41627', 24), 'Douze phrases à trou': ('crayon', '#E8A02E', 25)})
pages = []

# 1 couverture : Léa masquée, Tom en pirate, la voisine en chapeau pointu, sous les confettis
def masque(x, y, k):
    o = pose('M-9.6-3.4C-6-6.6-2-5-.4-3.6C1.2-5 5.4-6.6 9-3.4C10.2 2 6.6 4.6 3.4 3.8C1.4 3.4 .4 1.8-.3 1.6C-1 1.8-2 3.4-4 3.8C-7.4 4.6-10.6 2-9.6-3.4Z', '#6B2A8A') + ''.join(pose(d, c) for d, c in (('M8-3.6C9-10 13-13 16-13C15-8 12-4 9-2.4Z', '#F2B632'), ('M8.6-2.8C12-7 17-8 20-6.6C17-3 12-1 9-1.4Z', '#2A9D8F')))
    o += ''.join(f'<ellipse cx="{a}" cy="-.4" rx="2.7" ry="1.75" fill="#fff"/><circle cx="{a+.7}" cy="-.3" r="1.25" fill="#3A2214"/><circle cx="{a+1.1}" cy="-.8" r=".4" fill="#fff"/>' for a in (-4.6, 3.9)) + ''.join(f'<circle cx="{a}" cy="{b}" r=".55" fill="#FFD76A"/>' for a, b in ((-8, -2), (-6, -4), (0, -2.2), (6, -4), (7.8, -1.6), (-7.6, 2), (6.6, 2)))
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'
def tricorne(x, y, k):
    o = pose('M-15 1C-16-8-8-15 0-15C8-15 16-8 15 1Q0-5-15 1Z', '#1E2430') + pose('M-17 3Q-8-7 0-4Q8-7 17 3Q0-3-17 3Z', '#2F3848') + fil('M-15.6 2.4Q-8-5.6 0-2.8Q8-5.6 15.6 2.4', '#F2B632', .9)
    o += '<circle cy="-9.6" r="2.7" fill="#fff"/><path d="M-1.6-7.6H1.6V-5.8H-1.6Z" fill="#fff"/><circle cx="-1" cy="-9.8" r=".75" fill="#1E2430"/><circle cx="1" cy="-9.8" r=".75" fill="#1E2430"/>'
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'
def bandeau_oeil(x, y, k): return f'<g transform="translate({x} {y}) scale({k})">' + fil('M-13-5Q-2-6 10-1', '#1E2430', .8) + pose('M-7.8-3.4Q-4.4-5-1.2-3Q-1 1.4-4.4 2.4Q-8 1.4-7.8-3.4Z', '#1E2430') + '</g>'
def cone(x, y, k): return f'<g transform="translate({x} {y}) scale({k}) rotate(6)">' + pose('M-9 2Q0 5.4 9 2L1-20Z', '#2A9D8F') + ''.join(f'<circle cx="{a}" cy="{b}" r="1.4" fill="{c}"/>' for a, b, c in ((-3, -2, '#FFD76A'), (3, -5, '#fff'), (0, -11, '#E4572E'), (5, 0, '#E4572E'))) + '<circle cx="1" cy="-20" r="2.6" fill="#FFD76A"/></g>'
def confettis(n, x0, y0, x1, y1, graine=2):
    r = random.Random(graine); o = ''
    for _ in range(n):
        x, y, a, c = r.uniform(x0, x1), r.uniform(y0, y1), r.uniform(0, 180), r.choice(['#E4572E', '#FFD76A', '#2A9D8F', '#6B2A8A', '#fff', '#C41627'])
        o += f'<g transform="translate({x:.1f} {y:.1f}) rotate({a:.0f})"><rect x="-1.6" y="-1" width="3.4" height="2.2" fill="#10202A" opacity=".25" transform="translate(.4 .5)"/><rect x="-1.6" y="-1" width="3.4" height="2.2" rx=".4" fill="{c}"/></g>'
    return o
serpentin = lambda x, y, c, k=1: f'<g transform="translate({x} {y}) scale({k})">' + fil('M0 0C10 4 8 12 0 14S-8 24 2 28S10 38 0 42S-8 52 2 56', '#10202A', 3, .25).replace('<path ', '<path transform="translate(.7 .9)" ') + fil('M0 0C10 4 8 12 0 14S-8 24 2 28S10 38 0 42S-8 52 2 56', c, 2.6) + '</g>'
YL, YT, YD = 288, 288, 262
c1 = (pp('dame', 105, YD, 1.5) + cone(108, YD - 76, 1.5) + pp(LEA, 50, YL, 1.75) + masque(53.5, YL - 65.5, 1.62) + pp(TOM, 160, YT, 1.75, inv=True, geste='salut') + tricorne(157, YT - 80, 1.7) + f'<g transform="translate({2*160} 0) scale(-1 1)">' + bandeau_oeil(167.5, YT - 65, 1.75) + '</g>'
      + serpentin(22, 128, '#FFD76A', 1.1) + serpentin(186, 122, '#E4572E', 1.2) + confettis(60, 4, 118, 206, 200) + confettis(26, 4, 200, 206, 292, 5))
pages.append(une('Février', 2, "D'Fuesent", ['Garder les traditions ?', 'Bien que, même si', 'Six phrases à écouter'], 'fouer_haut', c1))

# 2 édito
SOM = [(3, 'Deux mois de fêtes', 'De la Chandeleur à Pâques'), (4, 'Pour ou contre', 'Garder les traditions ?'), (5, 'Raconter son déguisement', 'Avant, pendant, après'), (6, 'La règle du numéro', 'Bien que, même si'), (7, 'À vous de relier', 'Six surprises'), (8, "Autrefois, aujourd'hui", 'Comparer deux époques'), (9, 'À ne pas manquer', 'Le mois dans votre commune'),
       (10, 'Lecture', 'Un pirate au bal'), (12, "À l'écoute", 'Six phrases de carnaval'), (13, "À vous d'écrire", 'Une fête de chez vous'), (14, 'Mots croisés et solutions', 'Douze phrases à trou'), (15, 'La carte du numéro', 'Klassiker, et la Schueberfouer'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Des enfants qui chantent avec des lampions, un pirate dans l'autobus, une croix de bois en flammes : en février, le Luxembourg a de quoi surprendre. Ce numéro raconte ses traditions, et vous apprend à en discuter.",
    SOM, ['parler de vos traditions', 'défendre ou nuancer un avis', 'dire « bien que » et « même si »', 'comparer hier et aujourd\'hui', 'suivre une voix à vitesse normale'], 'fouer_commun', pp(TOM, 34, 293, 1.1) + tricorne(36.6, 243, 1.07)))

# 3 deux mois de fêtes : Pâques est le 28 mars 2027, le reste s'en déduit
import datetime as dt
PAQ = dt.date(2027, 3, 28); J = lambda n: PAQ + dt.timedelta(n)
assert (J(-48), J(-42), J(-21), J(1)) == (dt.date(2027, 2, 8), dt.date(2027, 2, 14), dt.date(2027, 3, 7), dt.date(2027, 3, 29))
FEUIL = [('2 février', 'La Chandeleur : on chante aux portes.', "op Liichtmëssdag ginn d'Kanner mat Lampione vun Haus zu Haus sangen", 'Les enfants vont de maison en maison, avec des lampions, en chantant.'),
         ('8 février', 'Le lundi de carnaval : on danse, masqué.', "op Fuesméindeg si vill Baler uechter d'Land", 'Le lundi de carnaval, de nombreux bals ont lieu à travers le pays.'),
         ('14 février', "Un grand feu sur la colline.", 'mam Buergbrennen op Buergsonndeg gëtt symbolesch de Wanter verbrannt', "Avec le feu de brandon, l'hiver est symboliquement brûlé."),
         ('7 mars', 'Le dimanche des bretzels : un cadeau.', 'fir Bretzelssonndeg hunn ech menger Freiesch eng Bretzel geschenkt', "J'ai offert un bretzel à ma petite amie."),
         ('Fin mars', 'La Semaine sainte, au son des crécelles.', "an der Karwoch ginn d'Kanner mat hire Klibberen duerch d'Stroossen", 'Les enfants parcourent les rues avec leurs crécelles.'),
         ('29 mars', "Le lundi de Pâques : l'Éimaischen.", "Ouschterméindeg gi vill Leit op d'Eemaischen e Péckvillche kafen", "Beaucoup de gens y achètent un oiseau siffleur en terre cuite.")]
pages.append(feuilleton('Le feuilleton des fêtes', 'Deux mois de fêtes', "Une fête en appelle une autre : suivez les dates de 2027.", FEUIL,
    [('Lampion', 'le lampion'), ('Fuesent', 'le carnaval'), ('Wanter', "l'hiver"), ('Bretzel', 'le bretzel'), ('Karwoch', 'la Semaine sainte'), ('Péckvillchen', "l'oiseau en terre cuite")],
    ('Un bretzel qui engage', "<p style=\"margin:0\">Le bretzel s'offre à la personne aimée. Les années bissextiles, tout s'inverse : c'est à la femme de l'offrir. Prochaine fois en 2028. Vous avez un an pour vous préparer.</p>"),
    ('Qui fait la fête ?', '<p>Dans deux phrases, ce sont les enfants. À quelles dates ?</p><div class="reg3" style="grid-template-columns:1fr 1fr"><p class="lig" style="margin:0"><i></i></p><p class="lig" style="margin:0"><i></i></p></div>')))
ENF = [x[0] for x in FEUIL if "d'Kanner" in x[2]]; assert len(ENF) == 2

# 4 pour ou contre
pages.append(debat('Garder les traditions ?', "La rue est bloquée, le bal finit tard. Faut-il continuer ?",
    ('eise Veräin wëllt an eisem Duerf déi al Bräich an Traditiounen oprechterhalen', 'Notre association veut maintenir les vieux usages du village.'), ('naja, do sinn ech awer ganz anerer Meenung!', 'Mouais, là je suis d\'un tout autre avis !'),
    [("d'Veräiner droe vill zum Gesellschaftsliewe bäi", 'Les associations apportent beaucoup à la vie sociale.'), ('déi jonk Generatioun féiert déi al Traditioune weider', 'Les jeunes font vivre les vieilles traditions.'), ('vill schéi Gebräicher vu fréier liewen erëm op', "On fait revivre beaucoup d'anciennes belles coutumes.")],
    [("all d'Leit sinn däers Kaméidi midd", 'Tout le monde en a assez de ce bruit.'), ('an der Lescht heefe sech d\'Kloen iwwer de Kaméidi an der Strooss', 'Ces derniers temps, les plaintes contre le bruit dans la rue se multiplient.'), ('mir ruffe keng Leit méi op d\'Kiermesiessen', "Nous n'invitons plus personne au repas de kermesse.")],
    [('dir sidd och menger Meenung, gellt?', "Vous partagez mon avis, n'est-ce pas ?"), ("jidderee soll d'Méiglechkeet kréien, seng Meenung ze artikuléieren", 'Chacun doit pouvoir exprimer son avis.'), ("obwuel mir net all enger Meenung sinn, ass d'Atmosphär frëndschaftlech", "Bien que nous ne soyons pas tous d'accord, l'ambiance est amicale.")],
    'Faut-il garder une tradition qui dérange ? Répondez à une phrase de chaque colonne, puis écrivez votre avis :'))

# 5 le déguisement
pages.append(neuf('Raconter son déguisement', 'Avant, pendant, après', "Le lundi, au bureau, on vous demandera comment c'était. Voici de quoi tout raconter.",
    [('Avant', [("ech verkleede mech all Joer anescht fir d'Fuesent", 'Je me déguise chaque année autrement pour le carnaval.'), ("fir d'Fuesent hunn ech mer eng Ritterrüstung aus Kartrong gezwafft", 'Pour le carnaval, je me suis bricolé une armure en carton.'), ("ech hu mer fir d'Fuesent eng gréng Paréck kaaft", 'Je me suis acheté une perruque verte pour le carnaval.')]),
     ('Pendant', [('du has um Fuesbal en drolege Kostüm un!', 'Tu avais un drôle de costume au bal !'), ('um Fuesbal hunn zwou Bananne matenee gedanzt', 'Au bal, deux bananes ont dansé ensemble.'), ("d'Fuesgecke waren ausser Rand a Band", 'Les carnavaliers étaient déchaînés.')]),
     ('Après', [('nom Fuesbal hu mir de Konfetti am Sall zesummegekiert', 'Après le bal, nous avons balayé les confettis dans la salle.'), ("no der Kavalkad ass den Amarsch vun de Fuesboken an de Festsall", 'Puis les gens déguisés entrent dans la salle.'), ('déi schéinst Fueskostümer kréien all Joer e Präis', 'Les plus beaux costumes reçoivent un prix chaque année.')])],
    [('fir op de Fuesbal verkleeden ech mech gär als Banann', "Pour le bal, j'aime me déguiser en banane."), ("fuert dir dëst Joer an der Fuesvakanz nees an d'Bierger?", 'Retournez-vous en montagne cette année, aux vacances de carnaval ?')],
    ('Se déguiser en…', f"<p>Un seul petit mot : {LB('als')}, « en » ou « comme ». Et pas d'article après lui.</p><p>{P('ech sinn als Pirat op de Fuesbal gaangen')}<br>Je suis allé au bal en pirate.</p><p style='margin:0'>Le verbe est réfléchi : {LB('ech verkleede mech')}.</p>")))

# 6 la règle
pages.append(regle('Bien que, même si', "Un fait devait empêcher l'autre, et pourtant. Quatre outils pour le dire, dont deux envoient le verbe au bout.",
    [('obwuel', 'bien que', "obwuel et de ganzen Dag gereent huet, si vill Leit op d'Braderie komm", ('Obwuel', 'huet', 'si'), "Bien qu'il ait plu toute la journée, beaucoup de gens sont venus à la braderie."), ('och wann', 'même si', "och wann d'Generalprouf net gutt gelaf war, war d'Première e groussen Erfolleg", ('Och wann', 'war', 'war*'), "Même si la générale s'était mal passée, la première a été un grand succès."),
     ('awer', 'mais, pourtant', 'déi nei Verpackung ass schéin, awer onpraktesch', ('awer',), 'Le nouvel emballage est joli, mais peu pratique.'), ('zwar … awer', 'certes, mais', 'meng nei Reejackett ass zwar net besonnesch schéin, dofir awer waasserdicht', ('zwar', 'awer'), "Ma nouvelle veste de pluie n'est certes pas très belle, mais elle est étanche.")],
    f"<p><b>Le verbe conjugué au bout</b> après {LB('obwuel')} et {LB('och wann')}. {LB('Obschonn')} veut dire la même chose qu'{LB('obwuel')}.</p><p><b>En tête de phrase ?</b> Après la virgule, l'autre verbe vient tout de suite : {LB('si')}, {LB('war')}.</p><p style='margin:0'><b>{LB('Awer')} ne bouge rien</b> : la phrase garde son ordre.</p>",
    [('eis Ekipp huet verluer, obwuel hir spilleresch Leeschtung excellent war', 'obwuel', ''), ('hien ass ëmmer hondsgemeng mat mir, och wann ech em näischt gedoen hunn', 'wann', ''), ("d'Pensiounskeess huet d'Rent nach weiderbezuelt, obwuel de Mann dout war", 'obwuel', ''), ('ech buchen de schnellstméiglechen Trajet, och wann de Billjee mech méi deier gëtt', 'wann', '')]))

# 7 relier
p7, s7 = relier('Six surprises', "On s'attend à une chose, et c'est l'autre qui arrive. Retrouvez les paires.",
    [('hie geet schaffen,', 'obschonn e krank ass', 'Il va travailler, bien qu\'il soit malade.'), ('ech hunn dat Brout gär,', 'och wann et vill grimmelt', "J'aime ce pain, même s'il fait beaucoup de miettes."), ('hien ass um Fest opgekräizt,', 'obwuel en net ageluede war', "Il s'est pointé à la fête, alors qu'il n'était pas invité."),
     ('ech hunn näischt fir unzedoen,', 'obwuel mäi Kleederschaf voll hänkt', "Je n'ai rien à me mettre, alors que mon armoire est pleine."), ("hien huet d'Plaz kritt,", "obwuel anerer d'Virrecht drop haten", "Il a eu le poste, alors que d'autres étaient prioritaires."), ('Grompere mat Brach, dat schmaacht ville Leit,', 'och wann et Aarmeleitskascht ass', "Les pommes de terre au lait caillé plaisent à beaucoup, même si c'est un plat de pauvres.")],
    [('obwuel et mer schwéierfält', "Bien que cela me soit difficile…"), ('ech sinn als Pirat op de Fuesbal gaangen, obwuel'.split(', ')[0], 'Je suis allé au bal en pirate, bien que…'), ('och wann dir nach zéckt', 'Même si vous hésitez encore…')],
    f"<p>Le verbe conjugué est-il <b>le dernier mot</b> après {LB('obwuel')} ?</p><p>Avez-vous mis <b>une virgule</b> entre les deux morceaux ?</p><p style='margin:0'>Si vous commencez par {LB('obwuel')}, le verbe suit-il <b>aussitôt</b> la virgule ?</p>")
pages.append(p7)

# 8 autrefois, aujourd'hui
T8 = [('fréier gouf bal nëmme mat Holz gehëtzt', 'gouf', 'Autrefois, on ne se chauffait presque qu\'au bois.'), ('op dëser Plaz war fréier de Véimaart', 'war', 'Sur cette place se tenait autrefois le marché aux bestiaux.'), ('fréier hat all Duerf säin eegenen Tipp', 'hat', 'Autrefois, chaque village avait sa propre décharge.'), ("fréier goufen d'Haiser dacks virun der Kiermes gewäisst", 'goufen', 'Autrefois, on blanchissait souvent les maisons avant la kermesse.'),
      ("an der Zäit haten d'Leit nuets dacks eng Schlofmutz un", 'haten', "Dans le temps, les gens portaient souvent un bonnet de nuit."), ('hei stoung fréier eng Kapell', 'stoung', 'Ici se dressait autrefois une chapelle.')]
pages.append(quatre_et_trous("Autrefois, aujourd'hui", 'Comparer deux époques', "Posez l'époque en tête, le verbe vient aussitôt après. Puis comparez.",
    [('fréier hunn alt dräi Generatiounen an engem Haus gewunnt', ('Fréier', 'hunn'), 'Autrefois, trois générations vivaient parfois sous le même toit.'), ("haut sinn d'Stéit méi kleng ewéi fréier", ('Haut', 'sinn', 'fréier'), "Aujourd'hui, les ménages sont plus petits qu'autrefois."),
     ('wat mir haut Jeansbox nennen, huet an der Zäit Texasbox geheescht', ('haut', 'an der Zäit'), "Ce que nous appelons aujourd'hui un jean s'appelait autrefois « Texasbox »."), ("d'Stellung vun der Fra an der Gesellschaft ass haut eng aner ewéi fréier", ('haut', 'fréier'), "Aujourd'hui, la femme occupe une autre place dans la société qu'autrefois.")],
    ('Quatre passés à retenir', f"<p>Pour raconter le passé, ces verbes ont une forme bien à eux :</p><p>{LB('war')}, était<br>{LB('hat')}, avait<br>{LB('gouf')}, devenait, ou « on… »<br>{LB('stoung')}, se dressait</p><p>Avec {LB('gouf')} et un participe au bout, personne n'est nommé : c'est « on a fait », « on faisait ».</p><p style='margin:0'>Au pluriel : {LB('waren')}, {LB('haten')}, {LB('goufen')}, {LB('stoungen')}.</p>"),
    'Remontez le temps', T8, '<p style="margin:0 0 2mm">À placer : ' + ' · '.join(LB(w) for w in sorted(w for _, w, _ in T8)) + '</p>'))

# 9 le mois
pages.append(manquer.page('2027-02', "Cavalcades, bals masqués et feux : février, jour par jour.", f"<h2>Le mot du mois</h2><p>{P('eis Kavalkad ass traditionell op Fuessonndeg')} Notre cavalcade a toujours lieu le dimanche de carnaval.</p>", AGENDA('27 décembre 2026'), 'Buergbrennen'))

# 10-11 lecture
RECIT = [('Samedi', "Tom a promis de se déguiser. Il ouvre son armoire. " + P('ech hunn näischt fir unzedoen, obwuel mäi Kleederschaf voll hänkt') + " Léa arrive avec un chapeau noir et un bandeau sur l'œil. Dans la cuisine, la voisine a déjà commencé : " + P("ech hu fir d'Fuesent eng Schossel Kréngele gebak")),
         ('Dimanche', "Il pleut sur la cavalcade. Personne ne rentre chez soi. " + P('bei der Kavalkad hu vill flott gerëschte Ween matgemaach') + ' Des visiteurs se faufilent au premier rang. ' + P("d'Touriste ware begeeschtert, fir déi vill Boke bei der Kavalkad ze fotograféieren")),
         ('Lundi soir', "Le pirate entre dans la salle, et s'arrête. " + P('fir de Fuesbal war den Danzsall opwändeg dekoréiert') + " Il y a trois autres pirates. Léa rit. " + P('mir hu bis fréi an de Mueren ausgeloosse gefeiert')),
         ('Dimanche suivant', "Sur la colline, le bois craque. Tout le village est là, les mains dans les poches. " + P("mir souzen all am Krees ronderëm d'Feier") + " Tom regarde les flammes et dit tout bas qu'il ne fera plus jamais froid.")]
GLO = [('Kleederschaf', "l'armoire à vêtements"), ('Schossel', 'le saladier'), ('Kréngele', 'petites couronnes frites'), ('gerëschte Ween', 'des chars décorés'), ('matgemaach', 'participé'), ('begeeschtert', 'enthousiastes'), ('Danzsall', 'la salle de bal'), ('opwändeg', 'à grands frais'), ('ausgeloosse', 'sans retenue'), ('am Krees', 'en cercle'), ('ronderëm', 'autour de'), ("d'Feier", 'le feu')]
pages.append(lecture_b1('Un pirate au bal', RECIT, GLO, corps=pp(TOM, 74, 104, 1, geste='salut') + tricorne(76, 58.5, .97) + pp(LEA, 132, 104, 1, inv=True)))
QL = [('Qu\'a préparé la voisine ?', 'eng Schossel Kréngele'), ('Que photographient les touristes ?', 'déi vill Boke'), ('Quelle pièce est décorée ?', 'den Danzsall'), ("Jusqu'à quand fait-on la fête ?", 'bis fréi an de Mueren'), ("Où est-on assis, à la fin ?", "ronderëm d'Feier")]
pages.append(questions(QL, 'Et votre dernière fête ?', 'Racontez-la, du début à la fin.', ['Mueres', 'Mëttes', 'Owes', 'Nuets'],
    ('Boken ou Gecken ?', f"<p>Les gens déguisés ont deux noms : {LB('Fuesboken')}, ceux qu'on voit passer dans la rue, et {LB('Fuesgecken')}, les « fous » du carnaval.</p><p style='margin:0'>{P('op Fuesdënschdeg waren nach vill Fuesgecken ënnerwee')} Le mardi gras, il y en avait encore beaucoup dehors.</p>")))

# 12 à l'écoute
SONS = [("ech hu fir d'Fuesent Nonnefäscht gebak", 'gebak', 'des beignets', "J'ai fait des beignets pour le carnaval.", '79f3d63a9613d0d075526abbcbba6010'), ("fir d'Fuesent verkleeden ech mech als Vampir", 'Vampir', 'un buveur de sang', 'Pour le carnaval, je me déguise en vampire.', '1d192fc9402c95be2b252c737c3f6807'),
        ('um Fuesbal hunn zwou Bananne matenee gedanzt', 'gedanzt', 'un couple de fruits', 'Au bal, deux bananes ont dansé ensemble.', '9aae36fff69d3b574e2bed6dd9c0d302'), ('eis Kavalkad ass traditionell op Fuessonndeg', 'traditionell', 'une date fixe', 'Notre cavalcade a toujours lieu le dimanche de carnaval.', '5a8006a5e7eb77a0faf39c4dc7944e2a'),
        ("an der Karwoch ginn d'Kanner klibberen", 'Kanner', 'du bruit avant Pâques', 'Pendant la Semaine sainte, les enfants font tourner leurs crécelles.', '5b1a95e21021204b66b4a3eafed015a8'), ("fir Liichtmëssdag huet d'Joffer mat de Kanner Lampione gebastelt", 'Lampione', 'un bricolage en classe', 'Pour la Chandeleur, la maîtresse a fabriqué des lampions avec les enfants.', '592cd832a7425cd55771a9277875aa47')]
pages.append(ecoute('Six phrases de carnaval', SONS, 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-n02.html'))
import shutil
for f in (ICI / 'sons').glob('*.m4a'):
    if f.stem not in {x[4] for x in SONS}: f.unlink()

# 13 écrire
pages.append(ecrire_('Une fête de chez vous', "Votre famille, votre village ou votre pays a sa fête. Racontez-la à quelqu'un qui ne la connaît pas.",
    [('Quand ?', [('Vältesdag gëtt traditionell de 14. Februar gefeiert', 'La Saint-Valentin est traditionnellement fêtée le 14 février.')]), ('Que fait-on ?', [('fir d\'Fuesent baken ech all Joer Verwuerelter fir d\'ganz Famill', 'Pour le carnaval, je fais chaque année des beignets noués pour toute la famille.'), ('mir hunn all Joer op Ouschterdag d\'Haus voller Besuch', 'Chaque année à Pâques, nous avons la maison pleine d\'invités.')]),
     ('Et avant ?', [('an der Zäit hu mer mat eisem Orchester op villen Duerffester Danzmusek gespillt', 'Dans le temps, notre orchestre jouait de la musique de danse dans beaucoup de fêtes de village.')])],
    [('Quelle fête, et quand ?', 3), ('Que fait-on, que mange-t-on ?', 4), ('Comment était-ce autrefois ? Avec fréier.', 3), ("Et une surprise, avec obwuel.", 3), ('Faut-il la garder ? Votre avis.', 2)], 'Ma tradition',
    ('et soll een d\'Fester feieren, ewéi se falen!', "Il ne faut laisser passer aucune occasion de faire la fête !")))

# 14 mots croisés
CLUE = dict(FUESENT="mir hu fir d'Fuesent eng Woch Vakanz", KOSTÜM='du has um Fuesbal en drolege Kostüm un!', WANTER='mir haten dëst Joer e relativ mëlle Wanter', FEIER='géi e puer dier Äscht sichen, fir d\'Feier unzefänken!', DUERF='eist Duerf läit matzen an de Wéngerten', VERÄIN='eise Veräin organiséiert all Summer e Wisefest',
            PRÄIS='wat ass den Haaptpräis beim Concours?', KIERMES='e Sonndeg ass um Nopeschduerf Kiermes', BRETZEL='fir Bretzelssonndeg hunn ech menger Freiesch eng Bretzel geschenkt', MEENUNG='du bass och menger Meenung, gelldu?', SALL='nom Fuesbal hu mir de Konfetti am Sall zesummegekiert', LAND="um Fuesweekend si vill Baler uechter d'Land")
CLUE['PRÄIS'] = 'den Ënnerscheed am Präis ass minimal'
pages.append(croises_b1(CLUE, S('Page 3', f'Le {ENF[0]} (Chandeleur) et {ENF[1].lower()} (Semaine sainte).') + S('Page 7', s7), S('Page 8', num_l(w for _, w, _ in T8)) + S('Page 11', num_l(LB(b) for _, b in QL))))

# 15 la carte
LIEU = 'fouer_commun'
carte_du_numero('Klassiker', 'classique', 'crossword', {3: 1})
pages.append(la_carte('b1-n02', 'Klassiker', 'Klassiker, et la Fouer', 'La Schueberfouer.', 'Nom masculin', 'Un classique.', 'Kräizwuert', TROIS,
    "<p>Chaque année, de fin août à début septembre, une ville de manèges s'installe au Glacis, à Luxembourg. La Schueberfouer dure trois semaines et attire près de deux millions de visiteurs, bien plus que le pays n'a d'habitants.</p><p>Le dimanche matin, des musiciens la parcourent au son du Hämmelsmarsch, derrière des moutons à rubans.</p><p style='margin:0'><b>À voir sur place :</b> la grande roue, et l'assiette de poisson frit.</p>",
    [('1340', 'La foire est fondée.'), ('1893', "Elle s'installe au Glacis."), ('200', 'attractions environ.')],
    f"<p>{P('dee Film ass mëttlerweil e Klassiker')}<br>Ce film est devenu un classique.</p><p style='margin:0'>Et chez vous, quel plat, quel livre, quelle chanson en est un ?</p>",
    "L'un défend une fête, l'autre la critique. Il faut commencer par och wann ou obwuel. Au bout de deux minutes, on change de camp."))

# 16 l'application. 28 touches pour 42 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('mir wëllen eis al Traditiounen héichhalen'); assert len(PHRASE) == 42
pages.append(promo('b1-n02', 'fouer_haut', 'Une tradition ?<br>Écrivez-la.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Dame', svg('-16.5 -64 34 34', pp(DAME, 0, 0, 1)), '<p class="lb">' + ph('naja, do sinn ech awer ganz anerer Meenung!') + '</p>', 'Mir <u>wël</u>',
    '<p>Votre voisine veut supprimer le bal. Répondez-lui :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 28, PHRASE,
    '<p><b>Le mois prochain :</b> Ëmmer online</p><p>famibelle.github.io/LuxKeyb</p>').replace('>Dame<', '>La voisine<'))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('stad', 'Lire'), ('ansebuerg', 'Discuter'), ('fouer', 'Raconter'), ('rout_breck', 'Comprendre'), ('musel', 'Relier'), ('veianen', 'Comparer'), ('gelle_fra', 'Sortir'), ('fouer', 'Lire'), ('conzefenn', 'Répondre'), ('neimenster', 'Écouter'), ('esch_sauer', 'Écrire'), ('pafendall', 'Jouer'), ('fouer', 'Découvrir'), ('', '')]]
ecrire(ICI, pages, 'Wuertschatz B1, n° 2', SUITE, 'b1')
page_ecoute(ICI, 'n° 2', "D'Fuesent, le carnaval", SONS)
garde_fou(ICI)
