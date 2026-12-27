#!/usr/bin/env python3
"""Numéro 3 du magazine pour adultes débutants (A1), « Meng Famill » (mars 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a1-n03

Les mises en page viennent de serie_a1.py, la famille de Léa de famille.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a1 import *
import manquer
from famille import cadre, portrait, bebe, maison
from fete import gateau
adultes.SUJETS.update({'Présenter sa famille': ('coeur', '#C41627', 24), 'Mon, ma, mes': '', "L'arbre de famille": '', 'Chez Léa': '', 'Onze mots de famille': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture
c1 = pp('papp', 134, 226, 1.22, inv=True) + pp('mamm', 82, 226, 1.22) + pp(LEA, 46, 246, 1.42, geste='bas') + pp('brudder', 166, 246, 1.42, inv=True) + pp('schwester', 107, 250, 1.42)
c1 += A.nappe(10, 200, 256, 303) + gateau(107, 250, 40) + cadre(34, 246, 22, 27, 'bopi', '#CFE3D2', rot=-3) + cadre(178, 246, 22, 27, 'bomi', '#F3D9B0', rot=3)
pages.append(une('Mars', 3, 'Meng Famill', ['Présenter ses proches', 'Mon, ma, mes', "L'arbre de famille"], 'ansebuerg_haut', c1))

# 2 édito
SOM = [(3, 'Premiers mots', 'Présenter sa famille'), (4, 'Une scène, six répliques', 'Chez Léa'), (6, 'La règle du numéro', 'Mon, ma, mes'), (7, 'Quatre verbes réguliers', "S'appeler, habiter, travailler, jouer"), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, 'La grande image', 'Le mur de photos'), (11, "L'arbre de famille", 'Qui est qui, et quel âge ?'), (12, 'Lecture', 'La famille de Léa'), (14, 'Mots croisés et solutions', 'Onze mots de famille'), (15, 'La carte du numéro', 'Dänzer, et le Grund'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("« Et vous, vous avez des frères et sœurs ? » La question arrive vite, au travail comme chez les voisins. Ce numéro vous donne de quoi répondre. Léa vous présente les siens : à vous de présenter les vôtres.",
    SOM, ['demander un prénom', 'présenter vos proches', 'dire mon, ma, mes', 'dire un âge', 'inviter quelqu\'un'], 'felsmillen_commun', pp('bomi', 34, 293, 1.1)))

# 3 premiers mots
P3 = [('wéi heeschs du?', "comment t'appelles-tu ?"), ('ech gi meng Bom zweemol d\'Woch besichen', 'je rends visite à ma mamie deux fois par semaine.'), ('meng Eltere si schonn iwwer véierzeg Joer bestuet', 'mes parents sont mariés depuis plus de quarante ans.'),
      ('eis zwee Meedercher sinn Zwillingen', 'nos deux filles sont jumelles.'), ('mäin Neveu huet iwwermuer Gebuertsdag', "après-demain, c'est l'anniversaire de mon neveu.")]
pages.append(premiers('Premiers mots', 'Présenter sa famille', "<b class='lb'>Mamm</b> et <b class='lb'>Papp</b> se comprennent tout seuls. Voici de quoi parler des autres.", P3, 'haff_reimech_commun',
    ['meng Schwëster huet<br>mëttellaang brong Hoer', 'mäi Brudder ass<br>e lëschtege Kärel', 'meng Bomi sammelt al Bicher<br>mat schéinen Abänn', 'meng Tatta huet e Schaf<br>voller Hitt'],
    ['Ma sœur a les cheveux bruns, mi-longs.', 'Mon frère est un joyeux luron.', 'Ma grand-mère collectionne les vieux livres avec de belles reliures.', 'Ma tante a une armoire remplie de chapeaux.'],
    '<p>Vous parlez à un enfant. Comment demandez-vous son prénom ?</p>' + LIGNE + "<p style='margin:0'>Mon frère est un joyeux luron : comment le dites-vous ?</p>" + LIGNE))

# 4-5 la scène
PAN = [('g', 'mäi Papp ass<br>aus dem Éislek', "Mon père vient de l'Éislek."), ('d', 'mäi Papp huet<br>dräi Geschwëster', 'Mon père a trois frères et sœurs.'),
       ('g', 'meng Schwëster schafft als<br>Caissière an engem Supermarché', 'Ma sœur travaille comme caissière dans un supermarché.'), ('d', 'mäi Brudder schafft als<br>Elektriker an der Stad', 'Mon frère travaille comme électricien à Luxembourg-ville.'),
       ('d', 'meng Mamm baakt all<br>Samschdeg e Kuch', 'Ma mère fait un gâteau tous les samedis.'), ('g', 'ech hunn haut<br>Gebuertsdag', "C'est mon anniversaire aujourd'hui.")]
def case(i):
    o = pp(TOM, 70, 60, .82, inv=True, geste='bas') + pp(LEA, 20, 60, .82, geste='parler' if i in (0, 2) else 'bas') + A.nappe(-6, 96, 52, 70, '#7A2C54')
    return o + {0: cadre(45, 45, 10, 12, 'papp'), 1: '', 2: cadre(45, 45, 10, 12, 'schwester', '#F3D9B0'), 3: A.verre(38, 53, 11) + A.verre(52, 53, 11), 4: A.verre(33, 53, 11) + A.verre(56, 53, 11), 5: gateau(45, 53, 15)}[i]
CMD = [('mäi Papp huet dräi Geschwëster', 'Geschwëster', 'Mon père a trois frères et sœurs.'), ('mäi Brudder schafft als Elektriker an der Stad', 'Brudder', 'Mon frère travaille comme électricien à Luxembourg-ville.'),
       ('meng Mamm baakt all Samschdeg e Kuch', 'Mamm', 'Ma mère fait un gâteau tous les samedis.'), ('ech hunn haut Gebuertsdag', 'Gebuertsdag', "C'est mon anniversaire aujourd'hui.")]
bas5 = (boite(12, 128, 90, 66, '<h2>La phrase à retenir</h2><p class="ph" style="font-size:19pt;line-height:1.15">' + ph('kommt eis dach emol besichen!') + "</p><p style='margin:2mm 0 0'>Venez donc nous voir un de ces jours ! C'est une vraie invitation : sortez votre agenda.</p>", 'jaune')
 + boite(108, 128, 90, 66, "<h2>Bom, Boma ou Bomi ?</h2><p>Chaque famille a son mot. Pour mamie : <b class='lb'>Bom</b>, <b class='lb'>Boma</b> ou <b class='lb'>Bomi</b>. Pour papi : <b class='lb'>Bop</b>, <b class='lb'>Bopa</b> ou <b class='lb'>Bopi</b>.</p><p style='margin:0'>Plus sérieux : <b class='lb'>Groussmamm</b> et <b class='lb'>Grousspapp</b>, la grand-mère et le grand-père.</p>", 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 38), 'exo'))
pages += scene('Une scène, six répliques', 'Chez Léa', "Tom est invité chez Léa. Ils parlent de leurs familles : la traduction est sous chaque image.", PAN, case, 'haff_reimech_commun', bas5, '50% 100%')

# 6 la règle : mäin, meng
TAB = [('mon, ma, mes', 'mäin', 'mäin', 'meng'), ('ton, ta, tes', 'däin', 'däin', 'deng'), ('son, sa, ses (à lui)', 'säin', 'säin', 'seng'), ('son, sa, ses (à elle)', 'hiren', 'hiert', 'hir'), ('notre, nos', 'eisen', 'eist', 'eis'), ('votre, vos', 'ären', 'äert', 'är'), ('leur, leurs', 'hiren', 'hiert', 'hir')]
EX6 = [('mäi Papp ass en impulsive Mënsch', 'mäi', 'Mon père est quelqu\'un d\'impulsif. (masculin)', 'Papp', 'M'), ('meng Mamm huet haut Kniddele gemaach', 'meng', "Ma mère a fait des Kniddelen aujourd'hui. (féminin)", 'Mamm', 'F'),
       ('mäin Neveu huet iwwermuer Gebuertsdag', 'mäin', "Après-demain, c'est l'anniversaire de mon neveu. (masculin)", 'Neveu', 'M'), ('ech kafe meng Kleeder ëmmer nëmmen an de Solden', 'meng', "J'achète mes vêtements uniquement en soldes. (pluriel)", None, None)]
T6 = [('iess deng Zopp, ier se kal ass!', 'deng', "Mange ta soupe avant qu'elle refroidisse ! (F)", 'Zopp', 'F'), ('seng Mamm baakt all Samschdeg e Kuch', 'seng', 'Sa mère fait un gâteau tous les samedis. (à lui, F)', 'Mamm', 'F'),
      ('mäi Monni ka jodelen', 'mäi', 'Mon oncle sait iodler. (M)', 'Monni', 'M'), ('säi Brudder ass e begaabte Schachspiller', 'säi', "Son frère est un excellent joueur d'échecs. (à lui, M)", 'Brudder', 'M'), ('eist Meedche spillt stonnelaang op senger Gittar', 'eist', 'Notre fille joue de la guitare pendant des heures. (N)', 'Meedchen', 'N')]
for p, k, _, w, g in EX6 + T6:                                                  # la règle dite sur la page, vérifiée sur chaque phrase
    suit = re.search(rf'\b{k} (\w)', lod(p))[1].lower()
    assert w is None or g in trouve(CAT, w).split(), (p, trouve(CAT, w))
    if k[-2:] in ('äi', 'äin'[-2:]): assert (k[-1] == 'n') == (suit in GARDE), p
pages.append(rub('La règle du numéro', 'Mon, ma, mes', "Le français choisit entre <b>mon</b> et <b>ma</b>. Le luxembourgeois aussi : <b class='lb'>mäin</b> ou <b class='lb'>meng</b>.")
 + boite(12, 58, 186, 82, '<table class="conj pos"><tr><th></th><th>un nom masculin</th><th>un nom neutre</th><th>féminin, pluriel</th></tr>' + ''.join(f'<tr><td>{a}</td>' + ''.join(f'<td>{x}</td>' for x in r) + '</tr>' for a, *r in TAB) + '</table>')
 + boite(12, 137, 186, 26, "<p style='margin:0'><b>Pour le retenir :</b> <b class='lb'>meng</b> rime avec <b class='lb'>eng</b>, « une ». Et le n de <b class='lb'>mäin</b> suit la formule UNITED ZOHA : il reste dans <b class='lb'>mäin</b> <b class='lb'>Neveu</b>, il tombe dans <b class='lb'>mäi</b> <b class='lb'>Papp</b>.</p>", 'jaune', 'font-size:12.8pt;line-height:1.3')
 + boite(12, 167, 186, 42, ''.join(f'<div class="ex oui"><p style="font-size:12pt">{re.sub(rf"(?<!\w){k}(?!\w)", f"<b>{k}</b>", ph(p), count=1, flags=re.I).replace(f"<b>{k}</b>", f"<b>{k.capitalize() if ph(p).startswith(k.capitalize()) else k}</b>")}</p><span style="font-size:10.8pt;line-height:1.15">{f}</span></div>' for p, k, f, _, _ in EX6), 'exs exb')
 + boite(12, 217, 126, 64, '<h2><span class="cr">✎</span> Mon, ton, son, notre</h2>' + a_trous([x[:3] for x in T6], 15, 11), 'exo')
 + boite(144, 217, 54, 64, "<h2>Attention</h2><p style='margin:0'><b class='lb'>Meedchen</b>, la fille, est un nom neutre. On dit donc <b class='lb'>eist</b> <b class='lb'>Meedchen</b>, « notre fille ».</p>", 'clair', 'font-size:12.2pt;line-height:1.25'))
adultes.CSS += '.pos td,.pos th{padding-top:1.5mm!important;padding-bottom:1.5mm!important}.pos th{font-size:12pt!important}.pos td{font-size:12.6pt!important}.exb .ex{padding-top:1mm;padding-bottom:1mm}'

# 7 quatre verbes
p7, s7 = conjugaison('Quatre verbes réguliers', "S'appeler, habiter, travailler, jouer : un seul modèle à apprendre.", [('HEESCHEN1', 'heeschen', "s'appeler"), ('WUNNEN1', 'wunnen', 'habiter'), ('SCHAFFEN3', 'schaffen', 'travailler'), ('SPILLEN1', 'spillen', 'jouer')],
    [('wéi heeschs du?', 'heeschen', 1, "Comment t'appelles-tu ?"), ('ech wunnen zu Wolz', 'wunnen', 0, "J'habite à Wiltz."), ('meng Frëndin wunnt am Ausgang vum Duerf', 'wunnen', 2, 'Ma copine habite à la sortie du village.'),
     ('mäi Cousin schafft als Employé op enger Bank', 'schaffen', 2, 'Mon cousin travaille comme employé dans une banque.'), ('spills de nach ëmmer Bassgittar an enger Band?', 'spillen', 1, 'Joues-tu encore de la basse dans un groupe de musique ?'), ('meng Schwëster spillt Trompett an ech Trombonn', 'spillen', 2, 'Ma sœur joue de la trompette et moi, du trombone.')],
    "Trois terminaisons suffisent : <b>-en</b>, <b>-s</b>, <b>-t</b>. Avec « je », « nous » et « ils », le verbe garde la forme du dictionnaire : <b class='lb'>ech wunnen</b>, <b class='lb'>mir wunnen</b>, <b class='lb'>si wunnen</b>.".replace("<b class='lb'>mir wunnen</b>", "<b class='lb'>mir</b> <b class='lb'>wunnen</b>").replace("<b class='lb'>si wunnen</b>", "<b class='lb'>si</b> <b class='lb'>wunnen</b>"))
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-03', "Cavalcades, chasse aux œufs et Éimaischen : le mois de mars, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("als Kand krut ech all Joer e Péckvillchen op der Eemaischen") + "</b> Enfant, je recevais chaque année un sifflet d'argile en forme d'oiseau à la foire du lundi de Pâques.</p>", AGENDA('27 décembre 2026')))

# 9-10
qui = lambda q: lambda x, y, t: portrait(q, x, y, t)
CARTES = [('Mamm', 'mère', qui('mamm'), 'meng Mamm huet sech e beigë Reemantel kaaft', "Ma mère s'est acheté un imperméable beige."), ('Papp', 'père', qui('papp'), 'mäi Papp ësst keng Schmier ouni Botter', 'Mon père ne mange pas de tartine sans beurre.'), ('Hond', 'chien', 'chien', 'den Hond läit ënner der Kusch ze schlofen', 'Le chien est couché sous le canapé et dort.'),
          ('Schwëster', 'sœur', qui('lea'), 'meng Schwëster ka mat dräi Bäll jongléieren', 'Ma sœur est capable de jongler avec trois balles.'), ('Brudder', 'frère', qui('brudder'), 'mäi Brudder léiert am Conservatoire Uergel spillen', "Mon frère apprend à jouer de l'orgue au conservatoire."), ('Puppelchen', 'nourrisson', lambda x, y, t: bebe(x, y + 50, t), 'de Puppelchen huet hellblo Aen', 'Le nourrisson a les yeux bleu clair.'),
          ('Bomi', 'mamie', qui('bomi'), "d'Bomi deet hire gëllene Bracelet nëmme sonndes un", 'Mamie ne met son bracelet en or que le dimanche.'), ('Bopi', 'papi', qui('bopi'), 'mäi Bopi huet zwou Bänke viru sengem Gaardenhaische stoen', 'Mon papi a deux bancs devant son abri de jardin.'), ('Haus', 'maison', lambda x, y, t: maison(x, y + 45, t * .86), 'eist Haus steet op engem Terrain vu sechs Ar', 'Notre maison se trouve sur un terrain de six ares.'),
          ('Tatta', 'tante', qui('tatta'), "meng Tatta huet eis op d'Nuechtiessen invitéiert", 'Ma tante nous a invités à dîner.'), ('Monni', 'oncle', qui('monni'), 'mäi Monni schneit d\'Zoossiss ëmmer a ganz déck Rondelen', 'Mon oncle coupe toujours le saucisson en tranches très épaisses.'), ('Kaz', 'chat', 'chat', "d'Kaz huet e schéinen, glate Pelz", 'Le chat a une belle fourrure lisse.')]
pages += G.grande('le mur de photos', 'Toute la famille est accrochée au mur. Trouvez le numéro de chacun.', CARTES, G.s_famille(CARTES), 'a1-n03', "L'un montre une photo, l'autre dit qui c'est. Puis chacun présente deux personnes de sa vraie famille.")

# 11 l'arbre
AGES = [('bopi', 'Bopi', 74), ('bomi', 'Bomi', 71), ('monni', 'Monni', 45), ('tatta', 'Tatta', 43), ('papp', 'Papp', 52), ('mamm', 'Mamm', 49), ('brudder', 'Brudder', 27), ('lea', 'Léa', 25), ('schwester', 'Schwëster', 22)]
POSI = {'bopi': (66, 20), 'bomi': (100, 20), 'monni': (18, 66), 'tatta': (48, 66), 'papp': (104, 66), 'mamm': (136, 66), 'brudder': (88, 112), 'lea': (120, 112), 'schwester': (152, 112)}
def arbre():
    t = '<g fill="none" stroke="#8A5A33" stroke-width="1.1">' + 'M66 20H100 M83 20V46 M48 46H104 M48 46V60 M104 46V60 M18 66H48 M104 66H136 M120 66V90 M88 90H152 M88 90V106 M120 90V106 M152 90V106'.replace(' M', '|M').replace('|', '"/><path d="').join(('<path d="', '"/>')) + '</g>'
    for q, _, n in AGES:
        x, y = POSI[q]; t += cadre(x, y, 20, 25, q, '#F3D9B0' if q == 'lea' else '#CFE3E8', '#C41627' if q == 'lea' else '#8A5A33') + f'<rect x="{x-9}" y="{y+13.4}" width="18" height="6" rx="1.4" fill="#fff" stroke="#8A5A33" stroke-width=".3"/><text x="{x}" y="{y+17.9}" text-anchor="middle" style="font:700 4.4px SS;fill:#1A1A1A">{n} ans</text>'
    return svg('0 4 170 130', t, 'width:176mm;height:134.6mm')
QUI_EST = [('la sœur de Léa', 'Schwëster'), ('la mère de Léa', 'Mamm'), ('le frère de son père', None), ('les parents de son père', None)]
Q11 = [('Il a 74 ans.', 'Bopi'), ('Elle a 43 ans.', 'Tatta'), ("Il a deux ans de plus que Léa.", 'Brudder'), ('Elle a trois ans de moins que Léa.', 'Schwëster')]
assert dict((b, c) for _, b, c in AGES)['Brudder'] - 25 == 2 and 25 - dict((b, c) for _, b, c in AGES)['Schwëster'] == 3
LET = [('Papp', 52), ('Mamm', 49), ('Monni', 45)]
pages.append(rub('Qui est qui, et quel âge ?', "L'arbre de famille", "Voici les proches de Léa, au cadre rouge. En haut, les parents de son père.")
 + boite(12, 58, 186, 144, arbre(), 'clair arb')
 + boite(12, 211, 90, 70, "<h2><span class='cr'>✎</span> Qui est-ce ?</h2>" + ''.join(f'<p class="lig" style="margin:0 0 1mm;min-height:8mm">{a} <i></i></p>' for a, _ in Q11) + '<p style="margin:1mm 0 0;font-size:10.8pt">Répondez avec un mot de la page 9.</p>', 'exo')
 + boite(108, 211, 90, 70, "<h2><span class='cr'>✎</span> Leur âge en lettres</h2>" + ''.join(f'<p class="lig" style="margin:0 0 1mm;min-height:8mm"><b class="lb">{a}</b>&nbsp; {n} ans : <i></i></p>' for a, n in LET) + "<p style='margin:1mm 0 0;font-size:11.4pt;line-height:1.2'>Exemple : 100 ans. <b class='lb'>" + ph('deen décke Bam ass bal honnert Joer al') + "</b> Ce gros arbre a presque cent ans.</p>", 'exo'))
adultes.CSS += '.arb{padding:3mm 5mm!important}'

# 12-13 lecture
TXT = [['mäi Papp ass aus dem Éislek', 'mäi Papp séngt a senger Fräizäit an engem Chouer'], ['meng Mamm huet haut Kniddele gemaach', 'dat richt gutt!'], ['mäi Brudder fiert mat sengem Fernlaster duerch ganz Europa', 'mäi Brudder ka fantastesch molen'],
       ['meng Schwëster spillt Trompett an ech Trombonn'], ["mäi Bopi huet zwou Bänke viru sengem Gaardenhaische stoen", 'ech gi meng Bom zweemol d\'Woch besichen'], ['mäi Monni geckst gär mat de Leit'], ['eis Familljefester halen ëmmer am Gestreits op']]
TXT[1] = ['meng Mamm huet haut Kniddele gemaach', "meng Mamm ass ënnerwee fir an d'Stad"]
GLO = [('Chouer', 'chœur'), ('Fräizäit', 'temps libre'), ('ënnerwee', 'en route'), ('fiert', 'conduit, roule'), ('Fernlaster', 'poids lourd'), ('molen', 'peindre'), ('Bänk', 'banc'), ('Gaardenhaischen', 'abri de jardin'), ('zweemol', 'deux fois'), ('geckst', 'plaisante'), ('gär', 'volontiers'), ('Gestreits', 'dispute')]
pages.append(lecture_('Eis Familljefester', TXT, GLO, pp('mamm', 62, 106, .96) + pp('brudder', 158, 106, .96, inv=True) + pp(LEA, 96, 107, .98, geste='parler') + pp('schwester', 128, 107, .96, inv=True)))
VF = [('Le père de Léa chante dans un chœur.', True), ("Aujourd'hui, c'est le père qui a cuisiné.", False), ("Le frère de Léa conduit un camion à travers l'Europe.", True), ('Léa joue de la trompette.', False), ('Léa voit sa grand-mère deux fois par semaine.', True), ('Les fêtes de famille finissent toujours bien.', False)]
CRIT = [('mäi Papp ass aus dem Éislek', 'Papp', "Mon père vient de l'Éislek."), ('mäi Brudder ka fantastesch molen', 'Brudder', 'Mon frère peint à merveille.'), ('mäi Monni geckst gär mat de Leit', 'Monni', 'Mon oncle aime plaisanter avec les gens.'), ("meng Mamm ass ënnerwee fir an d'Stad", 'Mamm', 'Ma mère est en route pour la ville.')]
p13, s13 = compris(VF, "<h2><span class='cr'>✎</span> Et chez vous ?</h2><p>Complétez avec le bon proche. Puis changez-le : dites la phrase pour votre famille.</p>" + a_trous(CRIT, 21, 11.6),
    "<h2>Cousin, cousine</h2><p>Les mots français sont partout : <b class='lb'>Cousin</b>, <b class='lb'>Neveu</b>, <b class='lb'>Niess</b>.</p><p class='lb' style='font-family:Lora;font-weight:700;line-height:1.25'>" + ph('meng Kusinnen a mäi Cousin sinn Drillingen') + "</p><p style='margin:0'>« Mes cousines et mon cousin sont des triplés. »</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(MAMM='Elle a donné la vie', PAPP="L'autre parent", BRUDDER='Le fils de mes parents', TATTA='La sœur de ma mère', MONNI='Le frère de mon père', BOPI='Papi', KAND='Pas encore adulte', FAMILL='Tous ensemble', DUECHTER='Une fille pour ses parents', JONG='Un garçon', BOMI='Mamie')
sol14 = (S('Page 3', 'Wéi heeschs du? · Mäi Brudder ass e lëschtege Kärel.') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(k for _, k, _, _, _ in T6)) + S('Page 7', s7)
 + S('Page 11', num_l(b for _, b in Q11) + '<br>' + ' · '.join(f'{a} : {nb(n)}' for a, n in LET)) + S('Page 13', s13 + '<br>' + num_l(w for _, w, _ in CRIT)))
pages.append(croises('Onze mots de famille', DEF, sol14))

# 15 la carte
LIEU = 'stad_commun'
carte_du_numero('Dänzer', 'danseur', 'crossword', {3: 1})
pages.append(la_carte('a1-n03', 'Dänzer', 'Dänzer, et le Grund', 'Le Grund, le soir.', 'Nom masculin', 'Un danseur.', 'Kräizwuert', TROIS,
    "<p>Le Grund est un quartier de la capitale, au fond de la vallée de l'Alzette. Artisans et tanneurs y travaillaient au bord de l'eau.</p><p>Avec les vieux quartiers et les fortifications de Luxembourg, il est inscrit au patrimoine mondial de l'UNESCO.</p><p style='margin:0'><b>À voir sur place :</b> les maisons serrées au bord de la rivière, l'ancienne abbaye de Neumünster, et la Corniche au-dessus.</p>",
    [('1606', "L'abbaye est rebâtie dans le Grund."), ('1994', "La vieille ville entre au patrimoine mondial."), ('2004', "L'abbaye devient un centre culturel.")],
    f"<p><b class='lb'>{ph('fir säin Alter ass mäi Bop nach ëmmer e gudden Dänzer')}</b><br>Pour son âge, mon papi est encore un bon danseur.</p><p style='margin:0'>Changez le proche : <b class='lb'>mäi Papp</b>, <b class='lb'>mäi Monni</b>.</p>",
    "Ouvrez la page 9. L'un choisit une photo et la décrit sans dire le mot. L'autre devine, avec mäi ou meng."))

# 16 l'application. 22 touches pour 29 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = 'Kommt eis dach emol besichen!'; assert len(PHRASE) == 29; lod('kommt eis dach emol besichen!')
pages.append(promo('a1-n03', 'haff_reimech_haut', 'Invitez<br>la famille.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Bomi', svg('-16.5 -64 34 34', pp('bomi', 0, 0, 1)), '<p class="lb">E Sonndeg ass um Nopeschduerf Kiermes.</p>', 'Kommt eis dach <u>em</u>',
    '<p>Écrivez à vos proches :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 22, PHRASE,
    '<p><b>Le mois prochain :</b> Um Maart</p><p>famibelle.github.io/LuxKeyb</p>'))
SUITE = [('', ''), ('', ''), ('stad_commun', 'Parler'), ('musel_commun', 'Lire'), ('', 'Inviter'), ('rout_breck_commun', 'Comprendre'), ('nei_breck_commun', 'Conjuguer'), ('gelle_fra_commun', 'Sortir'), ('', 'Chercher'), ('', 'Réviser'),
         ('conzefenn_commun', 'Compter'), ('haff_reimech_commun', 'Lire'), ('mellerdall_commun', 'Raconter'), ('stad_commun', 'Jouer'), (LIEU, 'Découvrir'), ('haff_reimech_commun', '')]
ecrire(ICI, pages, 'Wuertschatz A1, n° 3', SUITE)
garde_fou(ICI)
