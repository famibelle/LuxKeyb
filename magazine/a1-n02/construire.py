#!/usr/bin/env python3
"""Numéro 2 du magazine pour adultes débutants (A1), « Am Restaurant » (février 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a1-n02

Les mises en page viennent de serie_a1.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a1 import *
import manquer
from une import sol
SUJETS.update({'Cinq phrases à table': ('cafe', '#C41627', 25), 'Dire non : keen et keng': '', 'Lire la carte, payer': ('livre', '#FFC72E', 24), 'Au restaurant': '', 'Dix mots du restaurant': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture
c1 = pp(VEND, 105, 236, 1.4, geste='montrer') + pp(LEA, 45, 238, 1.36) + pp(TOM, 166, 238, 1.36, inv=True) + A.nappe(10, 200, 246, 303)
c1 += A.soupe(37, 235, 34, vapeur=False) + A.verre(66, 233, 24) + A.crepes(93, 237, 34) + A.verre(119, 233, 24, c='#F6B64A') + A.fromage(145, 236, 30) + A.salade(176, 236, 26)
pages.append(une('Février', 2, 'Am Restaurant', ['Commander un repas', 'Dire non : keen ou keng', 'La carte et l\'addition'], 'neimenster_haut', c1))

# 2 édito
SOM = [(3, 'Premiers mots', 'Cinq phrases à table'), (4, 'Une scène, six répliques', 'Au restaurant'), (6, 'La règle du numéro', 'Dire non : keen et keng'), (7, 'Quatre verbes à table', 'Manger, boire, recevoir, payer'), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, 'La grande image', 'La table du restaurant'), (11, 'Lire la carte, payer', 'Entrée, plat, dessert, addition'), (12, 'Lecture', 'Un nouveau restaurant'), (14, 'Mots croisés et solutions', 'Dix mots du restaurant'), (15, 'La carte du numéro', 'Event, et le Napoleonsgaart'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("On apprend une langue plus vite autour d'une table. Ce numéro vous emmène au restaurant : trouver une place, commander, refuser poliment et payer. Lisez les bulles à voix haute, puis essayez-les pour de vrai.",
    SOM, ['demander si une place est libre', 'commander un plat', 'dire que vous ne voulez pas de dessert', "lire une carte", "régler l'addition"], 'stad_commun', pp(VEND, 34, 293, 1.1, geste='parler')))

# 3 premiers mots
P3 = [('sorry, ass dee Stull nach fräi?', 'pardon, cette chaise est-elle encore libre ?'), ('ech hätt gär en anere Stull, deen heite wackelt', "je voudrais une autre chaise, celle-ci est bancale."), ('ech iessen alles, mat Ausnam vu Fësch', 'je mange de tout, sauf du poisson.'),
      ('ech wënschen Iech e gudden Appetit!', 'je vous souhaite un bon appétit !'), ('dee vegetaresche Plat war excellent!', 'le plat végétarien était excellent !')]
pages.append(premiers('Premiers mots', 'Cinq phrases à table', "<b class='lb'>Sorry</b> s'emploie aussi en luxembourgeois, pour s'excuser ou aborder quelqu'un.", P3, 'fouer_commun',
    ['ech sinn hongereg', 'ech hunn Duuscht, ech<br>muss eppes drénken', "an deem klenge Restaurant<br>kritt ee gutt a bëlleg z'iessen", 'ech mengen, ech huelen de Risotto<br>mat Mullen a Crevetten'],
    ["J'ai faim.", "J'ai soif, il faut que je boive quelque chose.", 'Dans ce petit restaurant, on mange bien et pour pas cher.', 'Je crois que je vais prendre le risotto aux moules et aux crevettes.'],
    '<p>Vous cherchez une place. Que demandez-vous ?</p>' + LIGNE + "<p style='margin:0'>On apporte les plats. Que dites-vous à toute la table ?</p>" + LIGNE))

# 4-5 la scène
PAN = [('d', 'kann ech Iech eng kleng<br>Erfrëschung zerwéieren?', 'Puis-je vous servir un petit rafraîchissement ?'), ('g', 'Garçon, zwee Mineralwaasser<br>wannechgelift!', "Garçon, deux eaux minérales, s'il vous plaît !"),
       ('g', 'wat fir e Menü géift<br>Dir mer suggeréieren?', 'Quel menu me proposeriez-vous ?'), ('d', 'wëllt Der Räis oder Fritten<br>als Bäiluecht?', 'Voulez-vous du riz ou des frites en accompagnement ?'),
       ('d', "hutt Dir d'Rechnung<br>scho kritt?", "Avez-vous déjà reçu l'addition ?"), ('g', 'ech hu meng Kreditkaart<br>net bei mir, kann ech och<br>boer bezuelen?', "Je n'ai pas ma carte de crédit sur moi, puis-je aussi payer en espèces ?")]
def case(i):
    o = pp(VEND, 70, 60, .82, inv=True, geste='parler' if i in (0, 3) else 'bas') + pp(LEA, 20, 60, .82, geste='parler' if i in (1, 5) else 'bas') + A.nappe(-6, 96, 52, 70, '#1F7FC4')
    return o + {0: '', 1: '', 2: A.verre(8, 44, 11) + A.verre(33, 44, 11), 3: A.verre(8, 44, 11) + A.verre(33, 44, 11), 4: A.soupe(12, 45, 12, vapeur=False) + A.verre(33, 44, 11), 5: A.verre(8, 44, 11) + A.verre(33, 44, 11)}[i]
CMD = [('Garçon, zwee Mineralwaasser wannechgelift!', 'wannechgelift', "Garçon, deux eaux minérales, s'il vous plaît !"), ("hutt Dir d'Rechnung scho kritt?", 'kritt', "Avez-vous déjà reçu l'addition ?"),
       ('wëllt Der Räis oder Fritten als Bäiluecht?', 'Fritten', 'Voulez-vous du riz ou des frites en accompagnement ?'), ('wat fir e Menü géift Dir mer suggeréieren?', 'Menü', 'Quel menu me proposeriez-vous ?')]
bas5 = (boite(12, 128, 90, 66, '<h2>La phrase à retenir</h2><p class="ph" style="font-size:19pt;line-height:1.15">' + ph('wat fir e Menü géift Dir mer suggeréieren?') + '</p><p style="margin:2mm 0 0">Quel menu me proposeriez-vous ? Avec cette phrase, on vous conseille, et vous apprenez de nouveaux mots.</p>', 'jaune')
 + boite(108, 128, 90, 66, "<h2>Et le pourboire ?</h2><p>Il n'est pas obligatoire : le service est compris dans le prix. Si vous êtes content, vous pouvez arrondir la somme.</p><p style='margin:0'><b class='lb'>" + ph("mir hunn deem feine Garçon e schéint Drénkgeld ginn") + "</b><br>Nous avons donné un beau pourboire à ce serveur sympathique.</p>", 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 38), 'exo'))
pages += scene('Une scène, six répliques', 'Au restaurant', "Léa s'est installée. Lisez d'abord les bulles : la traduction est sous chaque image.", PAN, case, 'stad_commun', bas5)

# 6 la règle : keen, kee, keng
EX6 = [('ech wëll kee ganze Menü, ech bestelle mer just eng Spaghetti', 'kee', 'Je ne veux pas un menu complet, je commande juste des spaghettis. (masculin)', 'Menü'), ('ech hunn ze vill giess, ech wëll keen Dessert méi', 'keen', "J'ai trop mangé, je ne veux plus de dessert. (masculin)", 'Dessert'),
       ('mir hu keng Parkplaz fonnt', 'keng', "Nous n'avons pas trouvé de place de parking. (féminin)", 'Parkplaz'), ('ech iesse keng Dattelen, se si mer ze séiss', 'keng', 'Je ne mange pas de dattes, elles sont trop sucrées pour moi. (pluriel)', None)]
T6 = [('hues de keng Iddi, wat mer muer sollen iessen?', 'keng', "N'as-tu pas une idée de ce qu'on pourrait manger demain ? (F)", 'Iddi'), ('an eise Géigende wiisst keen Téi', 'keen', 'Dans nos régions, il ne pousse pas de thé. (M)', 'Téi'), ('du brauchs kee Brout ze kafen, mir hunn nach eng Baguette', 'kee', "Tu n'as pas besoin d'acheter du pain, il nous reste une baguette. (N)", 'Brout'),
      ('wéinst menger Allergie däerf ech keng Koumëllech drénken', 'keng', 'À cause de mon allergie, je ne peux pas boire de lait de vache. (F)', 'Mëllech'), ('mir hu kee Stéckerzocker méi fir an de Kaffi', 'kee', "Nous n'avons plus de sucre en morceaux pour le café. (M)", 'Zocker')]
for p, k, _, w in EX6 + T6:                                                     # la règle dite sur la page, vérifiée sur chaque phrase
    suit = re.search(rf'\b{k} (\w)', lod(p))[1].lower()
    if k == 'keng': assert w is None or 'F' in trouve(CAT, w).split(), p
    else: assert {'M', 'N'} & set(trouve(CAT, w).split()) and (k == 'keen') == (suit in GARDE), p
plus = lambda a, b: f'<p style="margin:0 0 1.6mm;font:700 21pt/1.15 Lora;color:var(--acc)"><span style="color:#C41627">k</span> + {a} = <span style="color:#C41627">{b}</span></p>'
pages.append(rub('La règle du numéro', 'Dire non : keen et keng', "« Je ne veux pas <b>de</b> dessert. » Ce petit « pas de », c'est <b class='lb'>keen</b> ou <b class='lb'>keng</b>.")
 + boite(12, 60, 186, 76, '<div class="duo2"><div>' + plus('en', 'keen') + '<p style="margin:0">Devant un nom <b>masculin</b> ou <b>neutre</b>.</p></div><div>' + plus('eng', 'keng') + "<p style='margin:0'>Devant un nom <b>féminin</b>, et devant <b>tous les pluriels</b>.</p></div></div>"
   + "<p style='margin:4mm 0 1.6mm'><b>Pour le retenir :</b> prenez « un » ou « une », et mettez un <b class='lb'>k</b> devant.</p><p style='margin:0'><b>Le n qui disparaît</b>, vous le connaissez : <b class='lb'>keen</b> garde son n devant une voyelle et devant d, t, z, n, h (la formule UNITED ZOHA du numéro 1). Ailleurs, il le perd : <b class='lb'>kee Brout</b>. Le mot <b class='lb'>keng</b>, lui, ne change jamais.</p>", 'jaune')
 + boite(12, 143, 186, 64, ''.join(f'<div class="ex oui"><p style="font-size:12pt">{re.sub(rf"(?<!\w){k}(?!\w)", f"<b>{k}</b>", ph(p), count=1)}</p><span style="font-size:11.6pt;line-height:1.2">{f}</span></div>' for p, k, f, _ in EX6), 'exs')
 + boite(12, 214, 126, 67, '<h2><span class="cr">✎</span> <b class="lb">Keen</b>, <b class="lb">kee</b> ou <b class="lb">keng</b> ?</h2>' + a_trous([x[:3] for x in T6], 15, 11.4), 'exo')
 + boite(144, 214, 54, 67, "<h2>Et « net » ?</h2><p>Sans nom derrière, on dit <b class='lb'>net</b> :</p><p style='margin:0'><b class='lb'>" + ph('iwwer Dësch gëtt net geschwat!') + "</b><br>À table, on ne parle pas !</p>", 'clair', 'font-size:12.4pt;line-height:1.25'))

# 7 quatre verbes
p7, s7 = conjugaison('Quatre verbes à table', "Manger, boire, recevoir, payer : du premier verre à l'addition.", [('IESSEN3', 'iessen', 'manger'), ('DRENKEN1', 'drénken', 'boire'), ('KREIEN2', 'kréien', 'recevoir'), ('BEZUELEN1', 'bezuelen', 'payer')],
    [('mir iessen de Mëtteg Nuddelen', 'iessen', 3, 'À midi, nous mangeons des pâtes.'), ('mäi Mann ësst mueres am léifsten e Bréitchen', 'iessen', 2, 'Le matin, mon mari mange de préférence un petit pain.'), ('drénks du däi Kaffi ouni Mëllech?', 'drénken', 1, 'Bois-tu ton café sans lait ?'),
     ('ech drénken all Dag zwee Liter Waasser', 'drénken', 0, "Je bois deux litres d'eau par jour."), ('all Spiller kritt siwe Kaarten', 'kréien', 2, 'Chaque joueur reçoit sept cartes.'), ('looss der e Reçu ginn, wann s de boer bezils!', 'bezuelen', 1, 'Fais-toi donner un reçu si tu paies en espèces !')],
    "Trois verbes changent de voyelle avec « tu » et « il » : <b class='lb'>iessen</b>, <b class='lb'>ësst</b> ; <b class='lb'>kréien</b>, <b class='lb'>kritt</b> ; <b class='lb'>bezuelen</b>, <b class='lb'>bezilt</b>. Seul <b class='lb'>drénken</b> garde la même partout.")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-02', "Carnaval, bals et feux : le mois de février, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("ech hu fir d'Fuesent Nonnefäscht gebak") + "</b> J'ai fait des beignets pour le carnaval. <b class='lb'>D'Fuesent</b>, c'est le carnaval.</p>", AGENDA('27 décembre 2026'), 'Buergbrennen'))

# 9-10
poisson = lambda x, y, t: decoupe('poisson', x, y + t * .34, t * .8, '#E5832F', True)
SENS_VUS |= {'eau minérale'}
CARTES = [('Zopp', 'soupe', A.soupe, "d'Zopp ass fad, maach nach e bësse Salz dran!", 'La soupe est fade, ajoute un peu de sel !'), ('Zalot', 'salade', A.salade, 'ech iessen nëmmen Zalot aus eisem Gaart', 'Je ne mange que de la salade de notre jardin.'), ('Fësch', 'poisson', A.poisson if hasattr(A, 'poisson') else poisson, 'mir ginn all Joer op de Mäertchen e Fësch iessen', 'Chaque année, nous allons manger un poisson à la foire.'),
          ('Pizza', 'pizza', A.pizza, "d'Pizza kënnt aus dem Bakuewen op den Dësch", 'La pizza passe du four à la table.'), ('Gromper', 'pomme de terre', A.pommedeterre, "hëllefs de mer d'Grompere schielen?", "Tu m'aides à éplucher les pommes de terre ?"), ('Glace', 'crème glacée', A.glace, 'als Dessert gouf et eng Glace', 'En dessert, il y avait une glace.'),
          ('Teller', 'assiette', A.assiette, 'setz nach zwee Telleren op den Dësch!', 'Mets encore deux assiettes sur la table !'), ('Glas', 'verre', A.verre, 'ech drénke just e Glas Waasser', "Je bois juste un verre d'eau."), ('Forschett', 'fourchette', A.fourchette, 'ech iessen de Poulet mat Messer a Forschett', 'Je mange le poulet avec un couteau et une fourchette.'),
          ('Messer', 'couteau', A.couteau, 'pass op, dat Messer ass schaarf!', 'Attention, ce couteau est tranchant !'), ('Läffel', 'cuillère', A.cuillere, 'kanns de mer wannechgelift de Läffel ginn?', "Peux-tu me donner la cuillère, s'il te plaît ?"), ('Kuch', 'gâteau', A.crepes, 'seng Mamm baakt all Samschdeg e Kuch', 'Sa mère fait un gâteau tous les samedis.')]
from fete import gateau
CARTES[-1] = CARTES[-1][:2] + (gateau,) + CARTES[-1][3:]
pages += G.grande('la table du restaurant', 'Douze mots attendent sur la nappe. Dites-les à voix haute, puis trouvez leur numéro.', CARTES, G.s_resto(), 'a1-n02', "L'un ferme les yeux, l'autre cache un objet avec la main. Qu'est-ce qui manque sur la table ?")

# 11 la carte et l'addition
MENU = [('Entrée', [('eng Zalot', 'une salade', 8), ('eng Fëschzopp', 'une soupe de poisson', 9)]), ('Haaptplat', [('Poulet mat Räis', 'poulet et riz', 18), ('Nuddele mat Tomatenzooss', 'pâtes à la sauce tomate', 14), ('eng Entrecôte mat Fritten an Zalot', 'entrecôte, frites et salade', 26)]),
        ('Dessert', [('e Stéck Taart', 'une part de tarte', 6), ('eng Bull Glace', 'une boule de glace', 3)]), ('Gedrénks', [('e Glas Waasser', "un verre d'eau", 2), ('eng Taass Kaffi', 'une tasse de café', 3)])]
PRIX = {a: n for _, l in MENU for a, _, n in l}
NOTE = [('Léa', ['eng Zalot', 'Nuddele mat Tomatenzooss', 'e Glas Waasser']), ('Tom', ['eng Fëschzopp', 'Poulet mat Räis', 'eng Bull Glace', 'eng Taass Kaffi'])]
SOMME = [sum(PRIX[x] for x in l) for _, l in NOTE]
pages.append(rub("La carte et l'addition", 'Lire la carte, payer', "Une carte inventée, avec de vrais mots. Lisez-la d'abord sans regarder le français.")
 + boite(12, 64, 112, 134, '<div class="menu">' + ''.join(f'<h3>{"Haaptplat" if t == "Haaptplat" else t} <small style="font:400 11pt SS">{ dict(Entrée="entrée", Haaptplat="plat principal", Dessert="dessert", Gedrénks="boissons")[t]}</small></h3>' + ''.join(f'<p><b class="lb">{a}</b><i></i><b>{n} €</b></p><p style="font-size:10.8pt;line-height:1.15;color:#4A4234">{f}</p>' for a, f, n in l) for t, l in MENU) + '</div>', 'clair')
 + boite(132, 66, 66, 62, "<h2>Les prix à voix haute</h2><p>18 € : <b class='lb'>uechtzéng Euro</b>. 26 € : <b class='lb'>sechsanzwanzeg Euro</b>.</p><p style='margin:0'>De 21 à 99, l'unité passe devant : six et vingt. <b class='lb'>Euro</b> ne prend pas de s.</p>".replace("sechsanzwanzeg Euro", "sechsanzwanzeg</b> <b class='lb'>Euro").replace("uechtzéng Euro", "uechtzéng</b> <b class='lb'>Euro"), 'jaune')
 + boite(132, 138, 66, 60, f"<h2>Au moment de payer</h2><p><b class='lb'>{ph('de Client huet d' + chr(39) + 'Wuer boer bezuelt')}</b><br>Le client a payé la marchandise en espèces.</p><p style='margin:0'><b class='lb'>Boer</b> : en espèces, en liquide.</p>", 'clair')
 + boite(12, 208, 186, 73, "<h2><span class='cr'>✎</span> Faites l'addition</h2>" + ''.join(f'<p style="margin:0 0 .6mm"><b>{q}</b> prend : <b class="lb">' + '</b>, <b class="lb">'.join(l) + '</b>.</p><p class="lig" style="margin-bottom:2.2mm;min-height:7mm">En chiffres : <i style="flex:0 0 26mm"></i> € &nbsp; En lettres : <i></i></p>' for q, l in NOTE) + "<p style='margin:0 0 .6mm'>Vous avez 20 €. Quel plat principal et quel dessert pouvez-vous prendre, en dépensant tout ?</p><p class='lig' style='margin:0;min-height:7mm'><i></i></p>", 'exo'))
VINGT = [(a, b) for a, _, n in MENU[1][1] for b, _, k in MENU[2][1] if n + k == 20]; assert len(VINGT) == 1

# 12-13 lecture
TXT = [['ech hu gëschter en neie Restaurant entdeckt', 'dee klenge Restaurant huet e gewëssene Charme'], ['als Entrée gouf et eng pikant Zopp', "de Kach schéngt verléift ze sinn, d'Zopp ass versalzt"], ['als Haaptplat gouf et eng Entrecôte mat Fritten an Zalot', 'dee Bifdeck ass nawell en appetitleche Maufel!'],
       ['als Dessert gouf et eng Vanillsglace mat waarmem Schockela drop'], ["mäi Monni huet insistéiert, fir d'Rechnung ze bezuelen", 'mir hunn deem feine Garçon e schéint Drénkgeld ginn'], ['wann eise Restaurant Iech gefält, da sot et weider!']]
TXT[2] = ['als Haaptplat gouf et eng Entrecôte mat Fritten an Zalot', "d'Fleesch, dat mir de Mëtteg zerwéiert kruten, war richteg lecker!"]
GLO = [('gëschter', 'hier'), ('entdeckt', 'découvert'), ('pikant', 'épicé'), ('verléift', 'amoureux'), ('versalzt', 'trop salé'), ('Fleesch', 'viande'), ('zerwéiert', 'servi'), ('Schockela', 'chocolat'), ('Monni', 'oncle'), ('insistéiert', 'insisté'), ('Drénkgeld', 'pourboire'), ('gefält', 'plaît'), ('sot et weider', "dites-le autour de vous")]
pages.append(lecture_('En neie Restaurant', TXT, GLO, pp(LEA, 82, 106, .98) + pp(VEND, 134, 106, .98, inv=True, geste='parler')))
VF = [('Léa connaît ce restaurant depuis longtemps.', False), ('La soupe est trop salée.', True), ('Le plat est servi avec du riz.', False), ('Il y a du chocolat chaud sur la glace.', True), ("C'est l'oncle qui veut payer.", True), ("Le serveur n'a pas eu de pourboire.", False)]
CRIT = [('dee vegetaresche Plat war excellent!', 'excellent', 'Le plat végétarien était excellent !'), ('an deem neie Restaurant gëtt excellent gekacht', 'gekacht', 'Dans ce nouveau restaurant, on cuisine à merveille.'), ('dëse Restaurant ass nëmmen owes op', 'owes', "Ce restaurant n'est ouvert que le soir."), ('dee Restaurant huet vill Clienten, well e gënschteg läit', 'Clienten', 'Ce restaurant a beaucoup de clients, car il est bien situé.')]
p13, s13 = compris(VF, '<h2><span class="cr">✎</span> Votre avis</h2><p>Complétez, puis gardez les phrases qui vont à votre restaurant préféré.</p>' + a_trous(CRIT, 21, 11.6),
    "<h2>Le cuisinier amoureux</h2><p>Au Luxembourg aussi, on dit d'un cuisinier qui sale trop qu'il est amoureux :</p><p class='lb' style='font-family:Lora;font-weight:700;line-height:1.25'>" + ph("de Kach schéngt verléift ze sinn, d'Zopp ass versalzt") + "</p><p style='margin:0'>« Le cuisinier semble amoureux, la soupe est trop salée. »</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(TELLER="On y pose ce qu'on mange", KACH='Il travaille en cuisine', ZOPP='Elle se mange à la cuillère', RECHNUNG="Elle arrive à la fin, avec un prix", MENÜ='Entrée, plat, dessert', DËSCH='On mange autour', DESSERT='Le plus sucré du repas', HONGER='On mange quand on en a', FËSCH='Il nageait dans la rivière', STULL="On s'assoit dessus")
sol14 = (S('Page 3', 'Sorry, ass dee Stull nach fräi? · Ech wënschen Iech e gudden Appetit!') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(k for _, k, _, _ in T6)) + S('Page 7', s7)
 + S('Page 11', ' · '.join(f'{q} : {n} €, {nb(n)} Euro' for (q, _), n in zip(NOTE, SOMME)) + f'<br>20 € : {VINGT[0][0]}, {VINGT[0][1]}') + S('Page 13', s13 + '<br>' + num_l(w for _, w, _ in CRIT)))
pages.append(croises('Dix mots du restaurant', DEF, sol14))

# 15 la carte
carte_du_numero('Event', 'événement', 'chassecroise', {2: 1, 3: 1})
pages.append(la_carte('a1-n02', 'Event', 'Event, et le Napoleonsgaart', 'Napoleonsgaart, le soir.', 'Nom masculin ou neutre', 'Un événement.', 'Wuertplaz', TROIS,
    "<p>Le Napoleonsgaart est une colline de la commune de Rambrouch, dans l'ouest du pays, près de Schwiedelbrouch.</p><p>Son nom veut dire « jardin de Napoléon ». On raconte que des arbres y ont été plantés en 1811, sur ordre de l'empereur, pour fêter la naissance de son fils.</p><p style='margin:0'><b>À voir sur place :</b> la tour de pierre du sommet. C'est un château d'eau. Longtemps, on a cru que cette colline était la plus haute du pays.</p>",
    [('1811', 'La naissance du fils de Napoléon.'), ('1928', "Le château d'eau est construit."), ('1952', "La colline perd son titre de point le plus haut du pays.")],
    f"<p><b class='lb'>{ph('den Owend ass de Restaurant fir e privaten Event reservéiert')}</b><br>Ce soir, le restaurant est réservé pour un événement privé.</p><p style='margin:0'>C'est la phrase inscrite sur la carte.</p>",
    "Ouvrez la page 9. L'un commande un plat, l'autre pose le doigt dessus. Puis changez de rôle.", pos='50% 0%'))

# 16 l'application. 28 touches pour 42 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = 'Wat fir e Menü géift Dir mer suggeréieren?'; assert len(PHRASE) == 42; lod('wat fir e Menü géift Dir mer suggeréieren?')
pages.append(promo('a1-n02', 'neimenster_haut', 'Demandez<br>le menu.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Le restaurant', svg('-16.5 -64 34 34', pp(VEND, 0, 0, 1)), '<p class="lb">Kann ech Iech eng kleng Erfrëschung zerwéieren?</p>', 'Wat fir e Menü <u>géi</u>',
    '<p>Écrivez au restaurant :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 28, PHRASE,
    '<p><b>Le mois prochain :</b> Meng Famill</p><p>famibelle.github.io/LuxKeyb</p>'))

SUITE = [('', ''), ('', ''), ('stad_commun', 'Parler'), ('musel_commun', 'Lire'), ('', 'Commander'), ('rout_breck_commun', 'Comprendre'), ('nei_breck_commun', 'Conjuguer'), ('gelle_fra_commun', 'Sortir'), ('', 'Chercher'), ('', 'Réviser'),
         ('neimenster_commun', 'Compter'), ('conzefenn_commun', 'Lire'), ('esch_sauer_commun', 'Écrire'), ('mellerdall_commun', 'Jouer'), ('napoleonsgaart_commun', 'Découvrir'), ('neimenster_haut', '')]
ecrire(ICI, pages, 'Wuertschatz A1, n° 2', SUITE)
garde_fou(ICI)
