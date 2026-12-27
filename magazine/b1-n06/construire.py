#!/usr/bin/env python3
"""Numéro 6 du magazine pour adultes qui discutent (B1), « Op der Rees » (juin 2027) : écrit index.html (16 pages A4) et ecoute.html.

    python3 magazine/fabriquer.py b1-n06

Les mises en page viennent de serie_b1.py, les objets de eau.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_b1 import *
import manquer, eau as W
adultes.SUJETS.update({'Un départ sans histoire': ('valise', '#C41627', 24), "À l'accueil, au guichet": ('cle', '#C41627', 24), 'Avec des si': ('loupe', '#C41627', 24), 'Six phrases en transit': ('train', '#C41627', 25), 'Comme si de rien n\'était': ('question', '#C41627', 24), 'Six phrases en route': ('micro', '#C41627', 24), 'Une réclamation, polie': ('crayon', '#E8A02E', 24), 'Douze phrases à trou': ('crayon', '#E8A02E', 25)})
pages = []

# 1 couverture : au fond de la gorge, avec des valises à roulettes
c1 = pp(LEA, 58, 286, 1.55, geste='parler') + pp(TOM, 150, 286, 1.55, inv=True) + W.valise(104, 262, 62) + W.valise(28, 278, 38, c='#1F5F8B') + W.valise(186, 280, 34, c='#2F7F4C')
pages.append(une('Juin', 6, 'Op der Rees', ['Un départ sans histoire', 'Partir loin, ou pas ?', 'Avec des si'], 'wollefsschlucht_haut', c1))

# 2 édito
SOM = [(3, 'Le feuilleton', 'Un départ sans histoire'), (4, 'Pour ou contre', 'Partir loin ?'), (5, 'En voyage', "À l'accueil, au guichet"), (6, 'La règle du numéro', 'Avec des si'), (7, 'À vous de relier', 'Six phrases en transit'), (8, 'Wéi wann', "Comme si de rien n'était"), (9, 'À ne pas manquer', 'Le mois dans votre commune'),
       (10, 'Lecture', 'Le château hanté'), (12, "À l'écoute", 'Six phrases en route'), (13, "À vous d'écrire", 'Une réclamation, polie'), (14, 'Mots croisés et solutions', 'Douze phrases à trou'), (15, 'La carte du numéro', 'Checkin, et la Wollefsschlucht'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Un bon voyage ne se raconte pas : il ne s'y passe rien. Heureusement, il y a les retards, les chambres pas prêtes et les guides bavards. Ce numéro vous donne de quoi réclamer, rêver tout haut, et rester poli au guichet.",
    SOM, ['réserver, demander, réclamer', "dire ce que vous feriez, si", 'comparer le lointain et le proche', 'raconter une excursion', "écrire à un hôtel"], 'wollefsschlucht_commun', pp(TOM, 34, 293, 1.1)))

# 3 le feuilleton
FEUIL = [('6 h 15', 'La valise de Tom ne ferme pas. Léa a posé la sienne dans le couloir, hier.', 'wat ass dat ëmmer e Geméch, ier s de deng Wallis gepaakt hues!', "Quel bazar chaque fois, avant que ta valise soit faite !"), ('7 h 40', "Le chauffeur klaxonne. Il tient deux papiers à la main.", 'mir haten eis Fluchbilljeeën op en Hoer am Taxi leie gelooss!', "Un peu plus, et nous laissions nos billets d'avion dans le taxi !"),
         ('8 h 10', 'Au comptoir, tout va bien. Tom se méfie.', "d'Personal huet d'Passagéier an d'Gepäck schonn agecheckt", 'Le personnel a déjà enregistré les passagers et les bagages.'), ('9 h 30', "L'écran clignote. Tout le monde soupire en même temps.", "d'Departe vun haut hunn all Verspéidung", "Les départs d'aujourd'hui ont tous du retard."),
         ('15 h 00', "Devant l'hôtel, assis sur les valises.", "well d'Hotelszëmmer beim Checkin nach net prett war, krute mer de Schlëssel nach net", "La chambre n'étant pas prête à l'arrivée, on ne nous a pas encore donné la clé."), ('21 h 45', "Demain : six musées, trois églises, un marché. Léa a fait une liste.", 'ech wéilt, et wier scho Vakanz!', "Je voudrais que ce soit déjà les vacances !")]
pages.append(feuilleton('Le feuilleton', 'Un départ sans histoire', "Un taxi, un avion, un hôtel : trois occasions d'attendre. Tom les prend toutes.", FEUIL,
    [('Wallis', 'la valise'), ('Gepäck', 'les bagages'), ('Depart', 'le départ'), ('Verspéidung', 'le retard'), ('Schlëssel', 'la clé'), ('Billjee', 'le billet')],
    ('Op en Hoer', f"<p style='margin:0'>{LB('op en Hoer')} : à un cheveu près. Le français passe à deux doigts de la catastrophe, le luxembourgeois à un cheveu.</p>"),
    ('Encore un peu de patience', "<p>À deux moments, il faut attendre. À quelle heure ?</p><div class='reg3' style='grid-template-columns:1fr 1fr'><p class='lig' style='margin:0'><i></i></p><p class='lig' style='margin:0'><i></i></p></div>")))

# 4 pour ou contre
pages.append(debat('Partir loin ?', "Un tour du monde ou le jardin ? À table, chacun sort ses photos, et le dessert refroidit.",
    ("meng Tatta wëllt an hirer Pensioun op all d'Kontinenter reesen", 'À la retraite, ma tante veut voyager sur tous les continents.'), ('dëst Joer bleiwe mer an der Summervakanz doheem', "Cette année, nous restons à la maison pendant les vacances d'été."),
    [('op eiser Rees hu mir gewalteg Waasserfäll gesinn', "Pendant notre voyage, nous avons vu d'immenses chutes d'eau."), ("mäin Dram ass et, eng Kéier mam Seegelboot ëm d'Welt ze reesen", 'Mon rêve : faire un jour le tour du monde à la voile.'), ('mat Delfine kënnen ze schwammen, war den Highlight vun eiser Vakanz', 'Nager avec des dauphins a été le grand moment de nos vacances.')],
    [('du bass jo mautsch, esou vill Sue fir eng Rees auszeginn', "Tu es fou de dépenser autant d'argent pour un voyage !"), ("duerch d'Ëmweltverschmotzung gëtt eise Liewensraum zerstéiert", 'La pollution détruit notre lieu de vie.'), ('mir stoungen dräi Stonne laang am Stau', 'Nous sommes restés trois heures dans les bouchons.')],
    [('dir sidd och menger Meenung, gellt?', "Vous êtes de mon avis, n'est-ce pas ?"), ('bei allem gudde Wëlle sinn ech net domat averstanen!', "Avec la meilleure volonté du monde, je ne suis pas d'accord !")],
    'Et vos prochaines vacances ? Une phrase de chaque colonne, puis votre choix :'))

# 5 à l'accueil
pages.append(neuf('En voyage', "À l'accueil, au guichet", "Demander, réserver, réclamer : la même personne, au même guichet, à trois moments de la journée.",
    [('Demander', [('kéint Dir mir eng Faveur maachen?', 'Pourriez-vous me rendre un service ?'), ('kéinte mir zwee Orangëjuse kréien, wannechgelift?', "Pourrions-nous avoir deux jus d'orange, s'il vous plaît ?"), ('ech hätt am léifsten en direkte Fluch', 'Je préférerais un vol direct.')]),
     ('Réserver', [('mir hu fir eng Woch en Zëmmer mat Hallefpensioun reservéiert', 'Une semaine en demi-pension.'), ('mir hunn eis Vakanz kuerzfristeg missen ëmbuchen', 'Nous avons dû modifier notre réservation au dernier moment.'), ('därzäit ass den Hotel komplett ausgebucht', "En ce moment, l'hôtel est complet.")]),
     ('Réclamer', [('dat muffegt Zëmmer muss gelëft ginn!', 'Cette chambre sent le renfermé, il faut aérer !'), ('eisen Hotel war ganz rëffeg', 'Notre hôtel était très miteux.'), ('wann Dir eng Reklamatioun hutt, musst Dir se schrëftlech erareechen', 'Les réclamations, par écrit.')])],
    [('hutt Dir Ären Ticket scho validéiert?', 'Avez-vous déjà validé votre ticket ?'), ('kënnt ee mam Zuch vun Amsterdam op Den Haag?', "Peut-on aller d'Amsterdam à La Haye en train ?")],
    ('Rester poli', f"<p>{LB('Kënnt Dir')} : pouvez-vous. {LB('Kéint Dir')} : pourriez-vous.</p><p>Une voyelle change, et le guichet sourit.</p><p style='margin:0'>{LB('Wannechgelift')} fait le reste.</p>")))

# 6 la règle
pages.append(regle('Avec des si', "Si j'avais, je serais, je ferais : quatre petits mots suffisent pour sortir de la réalité, et y rentrer quand on veut.",
    [('géif', 'ferais, avec un autre verbe', 'wann ech hexe kéint, géif ech dech an e Fräsch verwandelen', ('géif', 'verwandelen'), 'Si je savais jeter des sorts, je te transformerais en grenouille.'), ('hätt', 'aurais', 'wa säi Frënd e bësse Grips hätt, hätt en déi Dommheet do net gemaach!', ('hätt', 'hätt*'), "Si son ami avait un peu de jugeote, il n'aurait pas fait cette bêtise !"),
     ('wier', 'serais, serait', 'et wier schéin, wa mir alleguer gläichberechtegt wieren', ('wier', 'wieren'), 'Ce serait beau si nous avions tous les mêmes droits.'), ('kéint', 'pourrais, pourrait', 'munchmol dreemen ech, ech kéint fléien', ('kéint',), 'Parfois, je rêve que je pourrais voler.')],
    f"<p><b>Trois verbes ont leur forme à eux :</b> {LB('hätt')}, {LB('wier')}, {LB('kéint')}.</p><p><b>Pour les autres,</b> {LB('géif')} et l'infinitif, tout au bout.</p><p style='margin:0'><b>Des deux côtés !</b> Le français dit « si j'avais, je serais ». Le luxembourgeois met le conditionnel dans les deux moitiés.</p>",
    [('wa Grëffer um Cageot wieren, géif ech e besser packen', 'géif', ''), ('ech wéilt, ech hätt esou eng reng Haut!', 'ech', ''), ('du kéints mer méi frëndlech äntweren!', 'kéints', ''), ('ech hätt léiwer, wann s de géifs heibleiwen', 'wann', '')]))

# 7 relier
p7, s7 = relier('Six phrases en transit', "Les bagages sont arrivés, mais pas ensemble. Rendez à chaque phrase la moitié qui lui manque.",
    [('hie gëtt gäre séikrank,', 'an trotzdeem huet hien eng Croisière gebucht', 'Il a facilement le mal de mer, et pourtant il a réservé une croisière.'), ('mer annuléieren den Ausfluch,', 'well mer schonn ze vill Ofmeldunge kritt hunn', "Nous annulons l'excursion, car trop de gens se sont désistés."), ('wa mer de leschte Bus verpassen,', 'da musse mer en Taxi huelen', 'Si nous ratons le dernier bus, il faudra prendre un taxi.'),
     ('den Zuch ass eréischt fortgefuer,', 'wéi de Chef de gare gepaff huet', "Le train n'est parti que lorsque le chef de gare a sifflé."), ('mir hunn de Fliger verpasst,', 'do hëlleft elo kee Gejéimers!', "Nous avons raté l'avion, inutile de se lamenter !"), ('wa mer eng Kéier méi Zäit hunn,', 'zielen ech der vun eiser abenteuerlecher Heemrees aus der Vakanz', "Quand nous aurons plus de temps, je te raconterai notre retour mouvementé.")],
    [('ech wéilt, et wier', 'Je voudrais que ce soit…'), ('wann ech jee sollt am Lotto gewannen,', 'Si un jour je gagne au loto…'), ('ech hätt am léifsten', 'Je préférerais avoir…')],
    f"<p>{LB('Trotzdeem')} : pourtant. {LB('Well')} : parce que. {LB('Obwuel')} : bien que.</p><p>Après {LB('wann')}, la deuxième moitié commence souvent par {LB('da')}, « alors », puis le verbe.</p><p style='margin:0'>Et {LB('wann')} devient {LB('wa')} devant {LB('mer')} et {LB('mir')}.</p>")
pages.append(p7)

# 8 wéi wann
T8 = [('wéinst engem Stau op der Autobunn hat ech gëschter schonn nees Verspéidung', 'Verspéidung', "À cause d'un bouchon sur l'autoroute, j'étais encore en retard hier."), ("d'Fluchgesellschaft huet wéinst engem Streik en ettlech Flich gecancelt", 'Streik', "À cause d'une grève, la compagnie a annulé plusieurs vols."), ('mir hunn eis Rees dräi Méint am Viraus gebucht', 'gebucht', "Nous avons réservé notre voyage trois mois à l'avance."),
      ("d'Airline huet eis recommandéiert, den Checkin online ze maachen", 'Checkin', "La compagnie nous a conseillé de nous enregistrer en ligne."), ('ech hu mer e Billjee kaaft, fir mam Zuch op Léck ze fueren', 'Billjee', "J'ai acheté un billet pour aller à Liège en train.")]
pages.append(quatre_et_trous('Wéi wann', "Comme si de rien n'était", "« Comme si » ouvre la porte à toutes les exagérations. Derrière, le verbe de la page 6 attend au bout.",
    [('mat enger Stonn Verspéidung koum hien eraspadséiert, wéi wann näischt wier', ('wéi', 'wann', 'wier'), "Il est arrivé avec une heure de retard, comme si de rien n'était."), ('ech si bekuckt ginn, wéi wann ech se net méi all hätt!', ('wéi', 'wann', 'hätt'), "On m'a regardé comme si j'avais perdu la tête !"),
     ("hie koum do gestiwwelt, wéi wann d'Welt em géif gehéieren", ('wéi', 'wann', 'géif'), 'Il est arrivé à grands pas, comme si le monde lui appartenait.'), ('dee bekuckt mech, wéi wann ech eent vun de siwe Weltwonner wier', ('wéi', 'wann', 'wier'), "Il me regarde comme si j'étais l'une des sept merveilles du monde.")],
    ('À cause de', f"<p>{LB('Wéinst')} et un nom : à cause de. {LB('Wéinst engem Stau')}, {LB('wéinst engem Streik')}.</p><p>{LB('Well')} et un verbe : parce que.</p><p style='margin:0'>En voyage, les deux servent tous les jours. {P('well den Zuch Verspéidung hat, souz ech eng hallef Stonn am Wartesall')}</p>"),
    'Avant de partir', T8, '<p style="margin:0 0 2mm">À placer : ' + ' · '.join(LB(w) for w in sorted((w for _, w, _ in T8), key=str.lower)) + '</p>'))

# 9 le mois
pages.append(manquer.page('2027-06', "Brel à Lasauvage, Babar à la Philharmonie, un trail dans les mines : le mois de juin, jour par jour.", f"<h2>Le mot du mois</h2><p>{P('mir hunn am Reesbüro nogefrot, fir zousätzlech Informatiounen ze kréien')} Nous avons demandé plus d'informations à l'agence de voyages.</p>", AGENDA('27 décembre 2026')))

# 10-11 lecture
RECIT = [('Samedi, 9 heures', "Léa a réservé une excursion. " + P('mir hu Rendez-vous mat eisem Guide an der Lobby') + " Il est en avance, et il parle déjà. " + P('eise Guide wousst zu all Gebai eppes ze verzielen') + " Même la station-service a droit à son siècle."),
         ('Samedi, 11 heures', "Le bus se vide devant une ruine. " + P('eise Guide huet eis verzielt, datt et an deem ale Schlass geeschtert') + " Tom rit, un peu trop fort. Une voix monte de la cave. " + P('hey, komm emol heihin, ech brauch deng Hëllef!') + " C'est Léa, qui a perdu une boucle d'oreille."),
         ('Samedi, minuit', "Le bus tombe en panne, puis repart. " + P('et war schonn däischter Nuecht, wéi mer am Hotel ukoumen') + " Tom ne dort pas. Dehors, quelque chose grince. " + P('eis al hëlzen Trap kréckelt') + " Il ouvre la porte d'un coup. C'est le guide, en pyjama, qui cherche la machine à café."),
         ('Dimanche soir', P('nom Ausfluch huet de Bus d\'Leit dohinner zeréckbruecht, wou en se agesammelt hat') + " Au bureau, Tom raconte le fantôme. Les collègues écoutent poliment. " + P('ech si bekuckt ginn, wéi wann ech se net méi all hätt!') + " Il garde le pyjama pour la prochaine fois.")]
GLO = [('Guide', 'le guide'), ('Lobby', "l'accueil"), ('Gebai', 'le bâtiment'), ('verzielen', 'raconter'), ('Schlass', 'le château'), ('Hëllef', "l'aide"), ('däischter', 'sombre'), ('Nuecht', 'la nuit'), ('hëlzen', 'en bois'), ('Trap', "l'escalier"), ('Ausfluch', "l'excursion"), ('bekucken', 'regarder')]
pages.append(lecture_b1('Le château hanté', RECIT, GLO, corps=pp(TOM, 62, 104, 1, geste='parler') + pp(LEA, 150, 104, 1, inv=True) + W.valise(106, 92, 30) + W.valise(184, 96, 22, c='#1F5F8B')))
QL = [('Où attend le guide ?', 'an der Lobby'), ('Que se passe-t-il au château ?', 'geeschtert'), ('De quoi Léa a-t-elle besoin ?', 'deng Hëllef'), ("Quand arrive-t-on à l'hôtel ?", 'däischter Nuecht'), ("Qu'est-ce qui grince ?", 'eis al hëlzen Trap')]
pages.append(questions(QL, 'Et votre pire excursion ?', "Racontez-la. Le guide peut exagérer un peu.", ['Eise Guide', 'Wéi', 'Trotzdeem', 'Wéi wann'],
    ('Partir, en trois mots', f"<p>{LB('Rees')} : le voyage. {LB('Ausfluch')} : l'excursion, on rentre le soir. {LB('Vakanz')} : les vacances.</p><p style='margin:0'>{P('déi Rees steet scho laang op eisem Wonschziedel')} Ce voyage est depuis longtemps sur notre liste de souhaits.</p>")))

# 12 à l'écoute
SONS = [('kéint Dir mir eng Faveur maachen?', 'Faveur', 'une demande polie', 'Pourriez-vous me rendre un service ?', '36c8d390b80449f18c2c3ecb141744e9'), ('den Zuch kënnt ëm dräi Auer an der Nuecht un', 'Nuecht', 'une arrivée très matinale', 'Le train arrive à trois heures du matin.', '91fc37b5a166899292236482570df313'),
        ('de Bus hat eng Véierelstonn Verspéidung', 'Véierelstonn', "un peu d'attente", "Le bus avait un quart d'heure de retard.", 'b8ac0995ff299b52a4af5d1e64bbbde5'), ('ech hunn eis zu Paräis en Hotel gebucht, dee ganz zentral läit', 'zentral', 'une réservation', 'Je nous ai réservé à Paris un hôtel très central.', 'e008a26eb392e2875e44aac8c7654dc8'),
        ('hutt Dir Ären Ticket scho validéiert?', 'validéiert', 'un contrôle', 'Avez-vous déjà validé votre ticket ?', 'd7aa48c858f0969071c528bb346a74ab'), ('mir ginn eis Rendez-vous an der Buvette vun der Gare', 'Buvette', 'un lieu de rencontre', 'Nous nous donnons rendez-vous à la buvette de la gare.', '67e6ac2dded986c4aa74f20dc062f0a8')]
pages.append(ecoute('Six phrases en route', SONS, 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-n06.html', (3, 0, 5, 2, 4, 1)))

# 13 écrire
pages.append(ecrire_("Une réclamation, polie", "La chambre sentait le renfermé et la clé est arrivée à minuit. Écrivez à l'hôtel. Un détail précis vaut mieux que trois points d'exclamation.",
    [('Raconter', [('eis lescht Vakanz war en eenzegen Albdram', "Nos dernières vacances ont été un vrai cauchemar."), ('mir sinn nomëttes an eisem Hotel ukomm', "Nous sommes arrivés à l'hôtel l'après-midi.")]), ('Demander', [('kéint Dir mir eng Faveur maachen?', 'Pourriez-vous me rendre un service ?')]),
     ('Conclure', [('ech ginn Iech meng Visittekaart, fir wann Der mech wéilt kontaktéieren', 'Je vous donne ma carte, si vous vouliez me contacter.')])],
    [('Quand êtes-vous arrivé ?', 2), ("Qu'est-ce qui n'allait pas ? Wéinst…", 4), ("Qu'auriez-vous préféré ? Ech hätt léiwer…", 3), ('Que demandez-vous ? Kéint Dir…', 3), ('Et si tout était réparé ? Et wier…', 3)], 'Ma réclamation',
    ('deen Horror wéilt ech net nach eng Kéier erliewen!', "Je ne voudrais pas revivre cette horreur ! À garder pour la fin, ou pour les amis.")))

# 14 mots croisés
CLUE = dict(ZUCH='den Depart vum Zuch ass ëm aacht Auer', VOL='wéi laang dauert däi Vol?', WALLIS='hues de deng Wallis scho gepaakt?', HOTEL='den Hotel läit uewen op der Kopp', GARE="ech huelen de Bus fir op d'Gare", TAXI='eis Sue ginn net duer, fir en Taxi ze huelen',
            GRENZ='mir hunn eis op der Grenz missen ausweisen', STAU='mir mussen dee Stau ëmfueren', SCHËFF="d'Méiwe kreesen iwwer dem Schëff", GUIDE='mir hu Rendez-vous mat eisem Guide an der Lobby', DRAM='ech hat hënt e koppegen Dram', REES='op eiser Rees hu mer eng ganz Ekipp Lëtzebuerger begéint')
pages.append(croises_b1(CLUE, S('Page 3', f'{FEUIL[3][0]} (les départs en retard) et {FEUIL[4][0]} (la clé).') + S('Page 7', s7), S('Page 8', num_l(w for _, w, _ in T8)) + S('Page 11', num_l(LB(b) for _, b in QL))))

# 15 la carte
LIEU = 'wollefsschlucht_commun'
carte_du_numero('Checkin', 'enregistrement', 'crossword', {3: 1})
pages.append(la_carte('b1-n06', 'Checkin', 'Checkin, et la Wollefsschlucht', 'La gorge, au crépuscule.', 'Nom masculin', "L'enregistrement.", 'Kräizwuert', TROIS,
    "<p>La Wollefsschlucht, la gorge du Loup, s'ouvre près d'Echternach. Ici, pas de comptoir : on entre à pied, entre deux murailles de grès.</p><p>Le nom est plus jeune que la pierre. Il date de 1881. Le loup, lui, ne s'est pas présenté à l'accueil.</p><p style='margin:0'><b>À voir sur place :</b> l'escalier entre les parois, puis le petit pont, tout en haut. Laissez la valise à roulettes dans la voiture.</p>",
    [('1881', "l'année de son nom actuel."), ('50 m', 'la hauteur des parois, par endroits.'), ('900 m', 'depuis le parking Trooskneppchen.')],
    f"<p>{P('well d' + chr(39) + 'Hotelszëmmer beim Checkin nach net prett war, krute mer de Schlëssel nach net')}<br>La chambre n'étant pas prête à l'arrivée, on ne nous a pas encore donné la clé.</p>",
    "Commencez un rêve : wann ech jee sollt am Lotto gewannen… L'autre ajoute une phrase avec géif. On arrête quand l'argent manque."))

# 16 l'application. 19 touches pour 31 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('ech wéilt, et wier scho Vakanz!'); assert len(PHRASE) == 31
pages.append(promo('b1-n06', 'wollefsschlucht_haut', 'Rêvez tout haut,<br>en luxembourgeois.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">' + ph('hues de deng Wallis scho gepaakt?') + '</p>', 'Ech wéilt, et <u>w</u>',
    '<p>On est mardi, il pleut sur le bureau. Soupirez par écrit :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 19, PHRASE,
    "<p><b>Le mois prochain :</b> Eis Noperen</p><p>famibelle.github.io/LuxKeyb</p>"))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('neimenster', 'Lire'), ('gelle_fra', 'Discuter'), ('veianen', 'Demander'), ('felsmillen', 'Comprendre'), ('rout_breck', 'Relier'), ('ansebuerg', 'Exagérer'), ('stausei', 'Sortir'), ('veianen', 'Lire'), ('hohllay', 'Répondre'), ('haff_reimech', 'Écouter'), ('stad', 'Écrire'), ('mellerdall', 'Jouer'), ('wollefsschlucht', 'Découvrir'), ('', '')]]
ecrire(ICI, pages, 'Wuertschatz B1, n° 6', SUITE, 'b1')
page_ecoute(ICI, 'n° 6', 'le voyage', SONS)
garde_fou(ICI)
