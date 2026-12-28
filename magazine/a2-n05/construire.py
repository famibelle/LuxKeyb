#!/usr/bin/env python3
"""Numéro 5 du magazine pour adultes qui avancent (A2), « Sport » (mai 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a2-n05

Les mises en page viennent de serie_a2.py, les objets de sport.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a2 import *
import manquer, sport as X, logement as L
from personnages import pose, plat, fil
adultes.SUJETS.update({'On va courir ?': ('chaussure', '#B31224', 24), 'À bout de souffle': '', 'Les verbes en deux morceaux': ('fleches', '#B31224', 25), 'Quatre verbes pour bouger': '', 'Où sont-ils ?': '', 'Onze mots pour le sport': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture
c1 = pp(LEA, 66, 258, 1.5, geste='salut') + pp(TOM, 146, 258, 1.5, inv=True) + X.coupe(104, 250, 58) + X.ballon(36, 272, 46) + X.chrono(182, 262, 42) + L.chaussures(136, 282, 46) + X.haltere(84, 285, 40)
pages.append(une('Mai', 5, 'Sport', ['On va courir ?', 'Les verbes en deux morceaux', 'Un match, un vrai'], 'felsmillen_haut', c1))

# 2 édito
SOM = [(3, 'Quelques messages', 'On va courir ?'), (4, 'Une scène, six répliques', 'À bout de souffle'), (6, 'La règle du numéro', 'Les verbes en deux morceaux'), (7, 'Quatre verbes pour bouger', "Courir, nager, sauter, s'entraîner"), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, "Le jeu de l'oie", "De l'échauffement à la coupe"), (11, 'Où sont-ils ?', 'Le plan du centre sportif'), (12, 'Lecture', 'Eis Ekipp'), (14, 'Mots croisés et solutions', 'Onze mots pour le sport'), (15, 'La carte du numéro', "Sprint, et les rochers d'Echternach"), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Il y a ceux qui courent, ceux qui regardent courir, et ceux qui apportent les oranges. Ce numéro est pour les trois. Vous pourrez parler d'un match, d'un genou douloureux ou d'une bonne excuse.",
    SOM, ['proposer une sortie', 'raconter un match', 'dire où vous avez mal', 'dire tous les combien', 'vous inscrire'], 'felsmillen_commun', pp(LEA, 34, 293, 1.1)))

# 3 messages
SMS = [('g', 'solle mer an de Bësch fuere fir ze joggen?', 'On va en forêt faire un jogging ?'), ('d', 'mir gi freides gewéinlech an d\'Schwämm', "Le vendredi, d'habitude, nous allons à la piscine."), ('g', 'et ass kal, déi eng Joggingsbox un, fir eraus lafen ze goen!', 'Il fait froid, mets un pantalon de jogging pour aller courir dehors !'),
       ('d', 'nom Training hat ech zwee Deeg laang Muskelkater', "Après l'entraînement, j'ai eu des courbatures pendant deux jours."), ('g', 'fir gesond ze bleiwen, soll ee Sport maachen an den Alkohol meiden', "Pour rester en bonne santé, il faut faire du sport et éviter l'alcool."), ('d', 'ech si midd, ech gi geschwë schlofen', 'Je suis fatigué, je vais bientôt dormir.')]
EXC = [('eis Nationalekipp huet hiren Allersmatch haushéich gewonnen', 'Notre équipe nationale a gagné son match aller haut la main.'), ('eis Ekipp gouf schonn an der Qualifikatioun eliminéiert', 'Notre équipe a été éliminée dès les qualifications.'), ("d'Ekipp huet hir Supporteren net enttäuscht", "L'équipe n'a pas déçu ses supporters.")]
pages.append(messages('Quelques messages', 'On va courir ?', "Léa est motivée. Tom l'est aussi, mais plus tard, ailleurs, et de préférence assis.", SMS, '<h2>Donner le résultat</h2>' + duo(EXC),
    '<h2><span class="cr">✎</span> À vous de répondre</h2><p style="margin:0 0 1mm">Une collègue vous dit : <b class="lb">' + ph('dat Wichtegst am Sport ass d\'Ausdauer') + "</b> « Le plus important, c'est l'endurance. »</p>" + reponse('Dites que vous faites du sport pour rester en forme :') + reponse("Dites que le sport l'épuise, elle en fait trop :")))

# 4-5 la scène
PAN = [('g', 'ech brauch méi Training,<br>fir nees a Form ze kommen', "J'ai besoin de plus d'entraînement pour retrouver la forme."), ('d', 'ech maache mindestens<br>zweemol an der Woch Sport', 'Je fais du sport au moins deux fois par semaine.'),
       ('g', 'gehei de Ball esou<br>wäit s de kanns!', 'Lance le ballon aussi loin que tu peux !'), ('d', 'den Arbitter huet en<br>Eelefmeter gepaff', "L'arbitre a sifflé un penalty."),
       ('g', 'zënter e puer Deeg hunn<br>ech mäi lénke Knéi wéi', "Depuis quelques jours, j'ai mal au genou gauche."), ('d', 'du gesäis midd aus', 'Tu as l\'air fatiguée.')]
def salle(): return plat('M-2-26H92V64H-2Z', '#DCE9EC') + plat('M-2 40H92V64H-2Z', '#E0B070') + ''.join(plat(f'M-2 {y}H92V{y+.4}H-2Z', '#B98352') for y in (46, 53)) + ''.join(fil(f'M{x} 4V40', '#A9764A', 1.4) for x in (36, 54)) + ''.join(fil(f'M36 {y}H54', '#C89058', 1.6) for y in range(8, 40, 5))
def case(i):
    o = salle() + pp(LEA, 20, 60, .82, geste='parler' if i in (0, 4) else 'bas') + pp(TOM, 70, 60, .82, inv=True, geste='salut' if i == 1 else 'bas')
    return o + {0: X.haltere(45, 57, 19), 1: X.chrono(45, 51, 17), 2: X.ballon(45, 52, 16), 3: X.sifflet(45, 51, 18), 4: L.chaussures(45, 56, 19), 5: X.coupe(45, 51, 18)}[i]
CMD = [('ech brauch méi Training, fir nees a Form ze kommen', 'Form', "J'ai besoin de plus d'entraînement pour retrouver la forme."), ('ech maache mindestens zweemol an der Woch Sport', 'zweemol', 'Je fais du sport au moins deux fois par semaine.'), ('zënter e puer Deeg hunn ech mäi lénke Knéi wéi', 'Knéi', "Depuis quelques jours, j'ai mal au genou gauche."), ('den Arbitter huet en Eelefmeter gepaff', 'gepaff', "L'arbitre a sifflé un penalty.")]
bas5 = (boite(12, 128, 186, 78, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 34), 'exo')
 + boite(12, 214, 90, 67, "<h2>Tous les combien ?</h2><p style='margin:0'><b class='lb'>eemol</b>, <b class='lb'>zweemol</b>, <b class='lb'>dräi Mol</b> : une, deux, trois fois.<br><b class='lb'>" + ph("ech maachen zweemol d'Woch Aerobic am Fitness-Zenter") + "</b><br>Je fais de l'aérobic deux fois par semaine.</p>", 'jaune')
 + boite(108, 214, 90, 67, "<h2>Aïe !</h2><p style='margin:0'>La partie du corps, puis <b class='lb'>wéi</b>, au bout. Ce mot veut dire « mal ». Il veut aussi dire « comment ».<br><b class='lb'>" + ph('duerch dat ganzt Geplënners hunn ech al de Réck wéi!') + "</b><br>Avec ce déménagement, j'ai mal au dos !</p>", 'clair'))
pages += scene('Une scène, six répliques', 'À bout de souffle', "Dans la salle de sport, Léa découvre des muscles oubliés. Tom compte.", PAN, case, 'nei_breck_commun', bas5, '50% 60%')

# 6 la règle
EX6 = [('den nächste Weekend fänkt de Championnat am Badminton un', ['fänkt', 'un'], 'Le championnat de badminton commence le week-end prochain. (ufänken)'), ('ab elo kann ee sech fir d\'Vëloscourse umellen', ['umellen'], "On peut maintenant s'inscrire à la course à vélo. (umellen)"),
       ('mir hu beim Laf ëm de Séi matgemaach', ['matgemaach'], 'Nous avons participé à la course autour du lac. (matmaachen)'), ('an dëser Schwämm ass et obligatoresch, eng Schwammkap unzehunn', ['unzehunn'], 'Dans cette piscine, le bonnet de bain est obligatoire. (unhunn)')]
T6 = [('am Wanter doen ech en Trainingskostüm un, wann ech lafe ginn', 'un', "L'hiver, je mets un survêtement pour aller courir. (undoen)"), ('all erwuesse Persoun kann um Concours deelhuelen', 'deelhuelen', 'Tout adulte peut participer au concours. (deelhuelen)'),
      ('de Leefer huet dëst Joer un iwwer zéng Courssen deelgeholl', 'deelgeholl', 'Le coureur a participé à plus de dix courses cette année. (deelhuelen)'), ('den Arbitter huet viru fënnef Minutten de Match ugepaff', 'ugepaff', "L'arbitre a sifflé le début du match il y a cinq minutes. (upaffen)"), ('mir hunn eis an engem Danzcours fir Ufänger ageschriwwen', 'ageschriwwen', 'Nous nous sommes inscrits à un cours de danse pour débutants. (aschreiwen)')]
TB = [("aujourd'hui", 'coupé, le bout part à la fin', 'fänkt … un'), ('avec un autre verbe', 'recollé, tout au bout', 'umellen'), ('au passé', 'recollé, avec ge au milieu', 'matgemaach'), ('avec ze', 'recollé, avec ze au milieu', 'unzehunn')]
pages.append(rub('La règle du numéro', 'Les verbes en deux morceaux', "Certains verbes voyagent avec une petite valise. Tantôt ils la gardent, tantôt ils l'envoient au bout de la phrase.")
 + boite(12, 60, 186, 50, '<table class="conj ou"><tr><th>quand ?</th><th>le verbe est…</th><th>exemple</th></tr>' + ''.join(f'<tr><td>{a}</td><td>{b}</td><td><b class="lb">{c}</b></td></tr>' for a, b, c in TB) + '</table>')
 + boite(12, 116, 186, 26, "<p style='margin:0'><b>Pour le retenir :</b> la valise, c'est <b class='lb'>un</b>, <b class='lb'>mat</b>, <b class='lb'>op</b>, <b class='lb'>aus</b>, <b class='lb'>eran</b>… Avant de comprendre une phrase, allez voir au bout s'il en reste une. <b class='lb'>Ech doen</b> : je fais. <b class='lb'>Ech doen … un</b> : je mets un vêtement.</p>", 'jaune', 'font-size:12.6pt;line-height:1.3')
 + boite(12, 148, 186, 54, ''.join(ex(*x) for x in EX6), 'exs exb')
 + boite(12, 208, 186, 73, '<h2><span class="cr">✎</span> Entier ou en morceaux ?</h2><p style="margin:0 0 1.2mm;font-size:12pt">Le verbe du dictionnaire est entre parenthèses. À placer : ' + ' · '.join(f"<b class='lb'>{w}</b>" for w in sorted(w for _, w, _ in T6)) + '.</p>' + a_trous(T6, 26, 11.2), 'exo'))
adultes.CSS += '.exb .ex{padding-top:1mm;padding-bottom:1mm}.ou td,.ou th{padding:1.1mm 2mm!important}.ou td{font-size:13pt!important}'

# 7 les verbes
p7, s7 = conjugaison('Quatre verbes pour bouger', "Trois verbes changent de voyelle au milieu de la course. Le quatrième s'entraîne et reste régulier.", [('LAFEN1', 'lafen', 'courir'), ('SCHWAMMEN1', 'schwammen', 'nager'), ('SPRANGEN1', 'sprangen', 'sauter'), ('TRAINEIEREN1', 'trainéieren', 'entraîner')],
    [('wann et schellt, lafen d\'Kanner eraus an den Haff', 'lafen', 5, "Quand la cloche sonne, les enfants courent dans la cour."), ('eist Klengt schwëmmt zënter Kuerzem ouni Äermercher', 'schwammen', 2, 'Notre petite nage depuis peu sans brassards.'), ('de Bouf spréngt an all Puddel, deem e begéint', 'sprangen', 2, "Le garçon saute dans chaque flaque qu'il croise."),
     ('eise Fussballsveräin trainéiert de Wanter iwwer an der Turnhal', 'trainéieren', 2, "Notre club de football s'entraîne en salle l'hiver."), ("d'Saumone schwammen zeréck an d'Flëss fir ze läichen", 'schwammen', 5, 'Les saumons remontent les rivières pour frayer.'), ("d'Vëlospist leeft iwwer Kilometere laanscht de Floss", 'lafen', 2, "La piste cyclable court sur des kilomètres le long de la rivière.")],
    "Sans le verbe, on s'en sort aussi : <b class='lb'>Sport maachen</b>, faire du sport. Et pour un jeu, c'est <b class='lb'>spillen</b>, sans article : <b class='lb'>Fussball</b> <b class='lb'>spillen</b>, jouer au football.")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-05', "Semi-marathon, course dans les vignes, marathon de nuit : le mois de mai, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("d'Coupefinall gëtt haut den Owend am Nationalstadion gespillt") + "</b> La finale de la coupe se joue ce soir au stade national.</p>", AGENDA('27 décembre 2026')))

# 9-10
CARTES = [('Ball', 'ballon', X.ballon, "de Stiermer huet de Ball widder d'Lat geschoss", "L'attaquant a envoyé le ballon sur la barre."), ('Gol', 'but', X.but, 'de Gol zielt net, well de Ball net hanner der Linn war', "Le but ne compte pas, le ballon n'a pas passé la ligne."), ('Match', 'match', X.score, 'den Trainer wollt nom Match keen Interview ginn', "L'entraîneur n'a pas voulu d'interview après le match."),
          ('Schwämm', 'piscine', 'nageur', 'an der neier Schwämm ass eng Rutschban vu 25 Meter', 'La nouvelle piscine a un toboggan de 25 mètres.'), ('Schwammkap', 'bonnet de bain', X.bonnet, '', ''), ('Vëlo', 'vélo', 'velo', 'wat hues du en nicë Vëlo!', 'Quel joli vélo tu as !'),
          ('Helm', 'casque', X.casque, 'ass et erlaabt, ouni Helm mam Quad ze fueren?', 'A-t-on le droit de conduire un quad sans casque ?'), ('Arbitter', 'arbitre', X.sifflet, 'dem Arbitter seng Entscheedung war falsch', "La décision de l'arbitre était mauvaise."), ('Dëschtennis', 'tennis de table', X.raquette, 'hie spillt a senger Fräizäit Dëschtennis', 'Il joue au tennis de table pendant son temps libre.'),
          ('Golf', 'golf', X.drapeau_golf, 'an der Vakanz hunn ech bal all Dag Golf gespillt', "En vacances, j'ai joué au golf presque tous les jours."), ('Medail', 'médaille', X.medaille, "dës Kéier huet meng Rivalin d'Medail gewonnen", 'Cette fois, ma rivale a gagné la médaille.'), ('Coupe', 'coupe', X.coupe, 'eise Keeleclub ass Finalist an der Coupe de Luxembourg', 'Notre club de quilles est finaliste de la Coupe de Luxembourg.')]
CARTES[4] = ('Schwammkap', 'bonnet de bain', X.bonnet, 'an dëser Schwämm ass et obligatoresch, eng Schwammkap unzehunn', 'Dans cette piscine, le bonnet de bain est obligatoire.')
adultes.OBJETS.update(nageur='#1F7FA6', velo='#B31224')
import serie_a1; serie_a1.SENS_VUS |= {'ballon'}  # le LOD dit « balle » pour le mot, « ballon » dans ses phrases traduites
pages += G.oie("de l'échauffement à la coupe", CARTES, [(b, c) for _, b, c in SMS], ['Le vent est dans votre dos !', 'Faux départ.', 'Le public crie votre nom.', "Une crampe : on s'étire."], 'musel_commun')

# 11 le plan
LIEUX = [('la piste', 'hien ass en Tour vu fënnef Kilometer gelaf', 'Il a fait un tour de cinq kilomètres.'), ('le terrain', "d'Stiermerin huet de Ball no engem Corner eragekäppt", "L'attaquante a marqué de la tête après un corner."), ('la tribune', 'am Stadion hunn d\'Supportere mat Trotere fir Stëmmung gesuergt', "Les supporters ont mis l'ambiance avec leurs trompettes."),
         ('la piscine', 'deen déiwe Baseng ass nëmme fir déi, déi kënne schwammen', 'Le grand bassin est réservé à ceux qui savent nager.'), ('la salle', 'maach dech waarm, ier s de dech un der Turnstaang eropzitts!', 'Échauffe-toi avant de te hisser à la barre !'), ('la buvette', 'de Fussballsveräin huet haut eng Versammlung an der Buvette vun der Sportshal', 'Le club de football y a une réunion aujourd\'hui.')]
MEL = [3, 5, 0, 4, 2, 1]
num = lambda i, x, y: f'<circle cx="{x}" cy="{y}" r="5" fill="#B31224" stroke="#fff" stroke-width=".8"/><text x="{x}" y="{y+2.300}" text-anchor="middle" style="font:700 6.500px Lora;fill:#fff">{i}</text>'
pages.append(rub('Le plan du centre sportif', 'Où sont-ils ?', "Six endroits vus du ciel. Lisez la phrase, trouvez la bonne porte.")
 + boite(12, 58, 186, 116, svg('0 0 184 112', X.plan() + ''.join(num(i + 1, x, y) for i, (x, y) in enumerate(((44, 30), (120, 22), (172, 50), (44, 97), (137, 78), (174, 103)))), 'width:178mm;height:109mm'), 'clair arb')
 + boite(12, 182, 124, 99, "<h2><span class='cr'>✎</span> Où cela se passe-t-il ?</h2>" + ''.join(f'<p class="lig" style="margin:0 0 1.6mm;min-height:0;align-items:center"><i style="flex:0 0 9mm;height:8mm;border:.4mm solid var(--exo)"></i> <span style="flex:1;line-height:1.15"><b class="lb">{ph(LIEUX[i][1])}</b><br><span style="font-size:10.8pt">{LIEUX[i][2]}</span></span></p>' for i in MEL), 'exo')
 + boite(142, 182, 56, 99, "<h2><span class='cr'>✎</span> Et vous ?</h2><p style='margin:0'>Trois fois par semaine, ou une fois par an ? Imitez cette phrase :</p><p style='margin:1mm 0'><b class='lb'>" + ph("fir meng Fitness bäizebehalen, ginn ech dräi Mol d'Woch lafen") + "</b> Pour garder la forme, je vais courir trois fois par semaine.</p>" + LIGNE + LIGNE, 'jaune', 'font-size:12.4pt;line-height:1.3'))
adultes.CSS += '.arb{padding:3mm 4mm!important}'

# 12-13 lecture
TXT = [['no kuerzer Zäit war eis Ekipp scho gutt arodéiert', "d'Auswäertsekipp geet als klore Favorit an de Match"], ['den Arbitter huet viru fënnef Minutten de Match ugepaff', "d'Visiteure kréien de Ball net aus dem Strofraum degagéiert"],
       ['den Arbitter huet e Penalty gepaff', "eise Golkipp huet kee Ball eragelooss"], ['an der zweeter Hallschent huet eis Ekipp egaliséiert', "d'Heemekipp gouf de ganze Match vun hire Supporteren ënnerstëtzt"], ['wéi de Match eriwwer war, haten d\'Ersatzspiller all kal Féiss', "d'Ekipp huet hir Supporteren net enttäuscht"]]
TXT[2] = ["d'Schidsriichterin huet am Derby zéng Giel Kaarte gewisen", 'den Arbitter huet e Penalty gepaff']; TXT[2] = ['den Arbitter huet e Penalty gepaff', "de Stiermer huet de Ball widder d'Lat geschoss"]
GLO = [('arodéiert', 'rodé'), ('Favorit', 'favori'), ('ugepaff', 'sifflé (le début)'), ('Visiteur', 'visiteur'), ('Strofraum', 'surface de réparation'), ('Stiermer', 'attaquant'), ('Lat', 'barre'), ('Hallschent', 'moitié, mi-temps'), ('eriwwer', 'terminé'), ('Ersatzspiller', 'remplaçant'), ('Féiss', 'pieds'), ('enttäuscht', 'déçu')]
GLO = [g for g in GLO if g[0] != 'Lat']
pages.append(lecture_('Eis Ekipp', TXT, GLO, pp(LEA, 62, 106, 1, geste='salut') + pp(TOM, 150, 106, 1, inv=True) + X.but(106, 88, 46) + X.ballon(98, 100, 13), '60% 60%'))
TR = [('an der zweeter Hallschent huet eis Ekipp egaliséiert', 'egaliséiert', 'Notre équipe a égalisé en seconde période.'), ("de Stiermer huet de Ball widder d'Lat geschoss", 'geschoss', "L'attaquant a tiré le ballon sur la barre."), ('den Arbitter huet e Penalty gepaff', 'gepaff', "L'arbitre a sifflé un penalty."), ("d'Ekipp huet hir Supporteren net enttäuscht", 'enttäuscht', "L'équipe n'a pas déçu ses supporters.")]
for p, _, _ in TR: assert any(p in l for l in TXT), p
p13, s13 = ordre(["L'équipe est bien rodée.", "Le match commence.", 'Penalty !', "Le ballon touche la barre.", 'On égalise.', 'Les remplaçants ont froid aux pieds.'],
    "<h2>Il y a cinq minutes</h2><p class='lb' style='font:700 14pt/1.25 Lora;margin:0 0 2mm'>viru fënnef Minutten</p><p style='margin:0 0 2mm'><b class='lb'>viru</b> et une durée : « il y a ». Et <b class='lb'>virun</b> et un lieu : « devant ». Dans les deux cas, c'est le même mot : il perd son <b>n</b> devant certaines lettres.</p><p style='margin:0'><b class='lb'>zënter</b> et une durée : « depuis », et c'est encore vrai.</p>", TR,
    fin="<p style='margin:1.6mm 0 0'>Le passé se fait avec <b class='lb'>huet</b>. Le mot qui manque attend toujours au bout.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(BALL='Rond, et tout le monde le veut', GOL='Le ballon doit y entrer', MATCH='Deux équipes, un sifflet', TRAINER='Il crie au bord du terrain', EKIPP='Tous ensemble', COUPE='Le vainqueur la soulève', MEDAIL="En or, en argent, en bronze", LEEFER='Il va vite, à pied', HELM='Sur la tête, à vélo', KNÉI='Tom et Léa y ont mal', SPRINT='Vite, mais pas longtemps')
DEF['KNÉI'] = 'Au milieu de la jambe'
sol14 = (S('Page 3', 'Ech maache reegelméisseg Sport, fir a Form ze bleiwen.<br>Du bass ze moer, du méchs ze vill Sport!') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(w for _, w, _ in T6)) + S('Page 7', s7) + S('Page 11', 'De haut en bas : ' + ' · '.join(str(i + 1) for i in MEL)) + S('Page 13', s13))
for p in ('ech maache reegelméisseg Sport, fir a Form ze bleiwen', 'du bass ze moer, du méchs ze vill Sport!'): ph(p)
pages.append(croises('Onze mots pour le sport', DEF, sol14))

# 15 la carte
LIEU = 'felsmillen_commun'
carte_du_numero('Sprint', 'sprint', 'chassecroise', {3: 1})
pages.append(la_carte('a2-n05', 'Sprint', "Sprint, et les rochers d'Echternach", 'Une gorge, un soir de mai.', 'Nom masculin', 'Le sprint.', 'Wuertplaz', TROIS,
    "<p>La carte montre les Felsmillen, une gorge près d'Echternach. Dans leur nom tournent des moulins.</p><p>Dans les rochers des environs, on a taillé des meules pendant des siècles, du Moyen Âge au XIXe. La pierre, elle, n'a jamais été pressée.</p><p style='margin:0'><b>À voir sur place :</b> les parois couvertes de mousse, depuis le sentier E1. On y marche. Le sprint attendra un sol plus plat.</p>",
    [('698', 'Willibrord fonde Echternach.'), ('XIXe', 'le siècle des dernières meules.'), ('E1', 'le sentier des rochers.')],
    f"<p><b class='lb'>{ph('op de leschten 300 Meter vun der Course sinn d' + chr(39) + 'Coureure gesprint')}</b><br>Les coureurs ont sprinté sur les 300 derniers mètres.</p>",
    "Mimez un sport, sans parler. L'autre le nomme en luxembourgeois : schwammen, lafen, Golf spillen. Une minute chacun."))

# 16 l'application : nombre de touches compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('ech maache mindestens zweemol an der Woch Sport'); assert len(PHRASE) == 48
pages.append(promo('a2-n05', 'felsmillen_haut', 'Musclez<br>vos messages.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">' + ph('solle mer an de Bësch fuere fir ze joggen?') + '</p>', 'Ech <u>maa</u>',
    "<p>Léa vous croit rouillé. Rassurez-la :</p><p><b class=\"lb\">" + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 28, PHRASE,
    '<p><b>Le mois prochain :</b> Eis Fester</p><p>famibelle.github.io/LuxKeyb</p>'))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('mellerdall', 'Écrire'), ('nei_breck', 'Lire'), ('', 'Bouger'), ('belval', 'Comprendre'), ('stausei', 'Conjuguer'), ('musel', 'Sortir'), ('', 'Jouer'), ('', 'Réviser'),
         ('conzefenn', 'Associer'), ('stad', 'Lire'), ('haff_reimech', 'Raconter'), ('veianen', 'Jouer'), ('felsmillen', 'Découvrir'), ('felsmillen', '')]]
ecrire(ICI, pages, 'Wuertschatz A2, n° 5', SUITE, 'a2')
garde_fou(ICI)
