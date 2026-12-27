#!/usr/bin/env python3
"""Numéro 3 du magazine pour adultes qui avancent (A2), « Op der Aarbecht » (mars 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a2-n03

Les mises en page viennent de serie_a2.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a2 import *
import manquer, bureau as B
adultes.SUJETS.update({'Léa est en retard': ('horloge', '#B31224', 21), 'Une matinée au bureau': '', 'Well, wann, datt, ob': ('journal', '#B31224', 24), 'Quatre verbes de bureau': '', 'Qui fait quoi ?': '', 'Onze mots pour travailler': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture
c1 = pp(LEA, 60, 246, 1.55, geste='parler') + pp(VEND, 152, 246, 1.5, inv=True) + B.bureau(-6, 216, 252, 303) + B.portable(62, 234, 44) + B.dossiers(118, 236, 36) + B.tasse(150, 240, 21) + B.combine(182, 239, 27) + B.lampe(18, 229, 46)
pages.append(une('Mars', 3, 'Op der Aarbecht', ['Prévenir de son retard', 'Well, wann, datt, ob', 'Une journée de travail à lire'], 'haff_reimech_haut', c1))

# 2 édito
SOM = [(3, 'Quelques messages', 'Léa est en retard'), (4, 'Une scène, six répliques', 'Une matinée au bureau'), (6, 'La règle du numéro', 'Well, wann, datt, ob'), (7, 'Quatre verbes de bureau', 'Venir, recevoir, prendre, écrire'), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, "Le jeu de l'oie", 'Une journée de travail'), (11, 'Qui fait quoi ?', 'Six métiers à reconnaître'), (12, 'Lecture', 'Une journée de travail'), (14, 'Mots croisés et solutions', 'Onze mots pour travailler'), (15, 'La carte du numéro', 'Audit, et le Haff Réimech'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Le réveil n'a pas sonné, l'autoroute est bouchée et la machine à café vient de rendre l'âme. Une journée ordinaire. Ce numéro vous donne les mots pour prévenir, expliquer, demander un stylo et rentrer à l'heure.",
    SOM, ['prévenir de votre retard', 'donner une raison', 'parler de votre métier', 'demander un petit service', 'dire que la journée est finie'], 'haff_reimech_commun', pp(LEA, 34, 293, 1.1)))

# 3 messages
SMS = [('g', 'de Moien hunn ech de Wecker net héieren', "Ce matin, je n'ai pas entendu le réveil."), ('g', 'op der Autobunn war e kilometerlaange Stau', "Sur l'autoroute, il y avait un bouchon long de plusieurs kilomètres."), ('d', "kommt, mir verleeën d'Versammlung op e spéideren Datum!", 'Reportons la réunion à une date ultérieure !'),
       ('g', 'ech schécken der déi Dokumenter mat E-Mail', "Je t'envoie les documents par e-mail."), ('d', 'no der Reunioun luede mir iech op den Aperitif an', "Après la réunion, nous vous invitons à l'apéritif."), ('g', 'villmools Merci, du bass en Engel!', 'Merci mille fois, tu es un ange !')]
EXC = [('et ass mer penibel, mee ech hat eise Rendez-vous ganz vergiess', "C'est gênant pour moi, mais j'avais complètement oublié notre rendez-vous."), ('gëschter ass bei eis um Büro d\'Heizung ausgefall', 'Hier, le chauffage est tombé en panne à notre bureau.'),
       ('ech kann elo kee Congé huelen, ech hunn ze vill Aarbecht um Büro', "Je ne peux pas prendre de congé maintenant, j'ai trop de travail au bureau.")]
pages.append(messages('Quelques messages', 'Léa est en retard', "Léa écrit à son collègue. Deux ennuis dans la même matinée, et une bonne nouvelle au bout.", SMS, '<h2>Dire que ça ne va pas</h2>' + duo(EXC),
    '<h2><span class="cr">✎</span> À vous de répondre</h2><p style="margin:0 0 1mm">Votre cheffe vous écrit : <b class="lb">' + ph("wéi vill Leit sinn an dësem Projet involvéiert?") + "</b> « Combien de personnes participent à ce projet ? »</p>" + reponse('Dites que vous lui envoyez les documents :') + reponse('Et remerciez-la, chaleureusement :')))

# 4-5 la scène
PAN = [('g', 'den Telefon schellt,<br>kanns du ophiewen?', 'Le téléphone sonne, tu peux décrocher ?'), ('d', 'ech hunn näischt fir ze schreiwen,<br>kanns du mer däi Bic léinen?', "Je n'ai rien pour écrire, peux-tu me prêter ton stylo ?"),
       ('g', "looss d'Fangere vu mengem Computer,<br>dat ass keng Spillsaach!", "Pas touche à mon ordinateur, ce n'est pas un jouet !"), ('d', 'eis nei Kaffismaschinn<br>ass defekt', 'Notre nouvelle machine à café est en panne.'),
       ('g', "ech gi fir d'Kaffispaus bei de<br>Bäcker Croissante sichen", 'Je vais chercher des croissants chez le boulanger pour la pause café.'), ('d', 'ciao, ech maachen<br>elo Feierowend!', 'Salut, ma journée est finie !')]
def case(i):
    o = pp(LEA, 20, 60, .82, geste='parler' if i in (2, 4) else 'bas') + pp(VEND, 70, 60, .82, inv=True, geste='salut' if i == 5 else 'bas') + B.bureau(-6, 96, 55, 74)
    return o + {0: B.combine(45, 46, 13) + B.portable(20, 45, 17), 1: B.combine(45, 46, 13) + B.dossiers(70, 46, 14), 2: B.portable(37, 45, 18), 3: B.tasse(45, 46, 12) + B.portable(20, 45, 17), 4: B.tasse(45, 46, 12) + B.dossiers(70, 46, 14), 5: B.portable(20, 45, 17) + B.dossiers(45, 46, 15)}[i]
CMD = [('den Telefon schellt, kanns du ophiewen?', 'ophiewen', 'Le téléphone sonne, tu peux décrocher ?'), ('ech hunn näischt fir ze schreiwen, kanns du mer däi Bic léinen?', 'Bic', "Je n'ai rien pour écrire, peux-tu me prêter ton stylo ?"), ('eis nei Kaffismaschinn ass defekt', 'defekt', 'Notre nouvelle machine à café est en panne.'), ('ciao, ech maachen elo Feierowend!', 'Feierowend', 'Salut, ma journée est finie !')]
bas5 = (boite(12, 128, 90, 66, '<h2>Le plus beau mot du bureau</h2><p class="ph" style="font-size:18pt;line-height:1.15">Feierowend</p><p style="margin:2mm 0">La fin de la journée de travail. Le mot contient <b class="lb">feieren</b>, faire la fête, et <b class="lb">Owend</b>, le soir.</p><p style="margin:0"><b class="lb">' + ph('ech tippe mäi Rapport nach an da maachen ech Feierowend') + "</b> Je tape encore mon rapport, et puis je rentre.</p>", 'jaune')
 + boite(108, 128, 90, 66, "<h2>Demander un service</h2><p><b class='lb'>Kanns du</b> au début, l'action tout au bout : <b class='lb'>ophiewen</b>, <b class='lb'>léinen</b>. Avec un seul de ces deux morceaux, on ne vous comprendra qu'à moitié.</p><p style='margin:0'><b class='lb'>" + ph("kanns de d'Grafike wannechgelift op den Ecran beamen?") + "</b> Peux-tu projeter les graphiques sur l'écran, s'il te plaît ?</p>", 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 34), 'exo'))
pages += scene('Une scène, six répliques', 'Une matinée au bureau', "Léa partage son bureau avec un nouveau collègue. Ils se tutoient, il lui emprunte tout.", PAN, case, 'haff_reimech_commun', bas5, '60% 60%')

# 6 la règle
EX6 = [('well ech net vollzäit schaffen, gëtt mäi Congé pro rata gerechent', ['Well', 'schaffen'], 'À temps partiel, mon congé est calculé au prorata.'), ('wann ech owes no der Aarbecht heemkommen, da raschten ech gär e bëssen', ['Wann', 'heemkommen'], "Quand je rentre du travail le soir, j'aime me reposer un peu."),
       ('de Chef wëllt, datt mir haut méi laang schaffen', ['datt', 'schaffen'], "Le chef veut que nous restions plus longtemps."), ('weess de schonn, ob s de den Owend mat an de Kino gees?', ['ob', 'gees'], 'Sais-tu déjà si tu viens au cinéma ce soir ?')]
T6 = [('mäi Chef dréckt en A zou, wann ech mech eng Grimmel verspéiden', 'verspéiden', "Mon chef ferme les yeux lorsque j'ai un peu de retard."), ('ech mailen der de Fichier, esoubal ech e fäerdeg hunn', 'hunn', "Je t'enverrai le fichier par e-mail dès qu'il sera prêt."), ('ech erféieren all Kéier, wann den Telefon rabbelt', 'rabbelt', 'Je sursaute à chaque fois que le téléphone sonne.'),
      ('däi Congé ass eriwwer, wa mäin ufänkt', 'ufänkt', 'Ton congé est fini quand le mien commence.'), ('hien huet mer Sue geléint, well ech mäi Portmonni vergiess hat', 'hat', "Il m'a prêté de l'argent parce que j'avais oublié mon portefeuille.")]
for p, w, _ in T6: assert p.endswith(w)
for p, g, _ in EX6: assert re.split('[,?]', p)[0 if p.startswith(g[0].lower()) else 1].endswith(g[1])
pages.append(rub('La règle du numéro', 'Well, wann, datt, ob', "Pour expliquer un retard, il faut relier deux morceaux de phrase. Quatre petits mots s'en chargent.")
 + boite(12, 60, 186, 34, ''.join(f'<div><b class="lb">{w}</b><span>{f}</span></div>' for w, f in (('well', 'parce que, comme'), ('wann', 'quand, si'), ('datt', 'que'), ('ob', 'si, dans une question'))), 'sens3')
 + boite(12, 101, 186, 30, "<p style='margin:0'><b>Pour le retenir :</b> ces mots sont des aimants à l'envers. Dès qu'ils arrivent, le verbe conjugué s'enfuit <b>tout au bout</b> de son morceau de phrase, juste avant la virgule ou le point.</p>", 'jaune', 'font-size:12.8pt;line-height:1.3')
 + boite(12, 138, 186, 58, ''.join(ex(*x) for x in EX6), 'exs exb')
 + boite(12, 205, 186, 76, '<h2><span class="cr">✎</span> Le verbe du bout</h2><p style="margin:0 0 1.2mm;font-size:12pt">À placer : ' + ' · '.join(f"<b class='lb'>{w}</b>" for w in sorted((w for _, w, _ in T6), key=str.lower)) + '</p>' + a_trous(T6, 26, 11.6), 'exo'))
adultes.CSS += '.exb .ex{padding-top:1.4mm;padding-bottom:1.4mm}'

# 7 les verbes
p7, s7 = conjugaison('Quatre verbes de bureau', "Avec « tu » et « il », la voyelle change. Lisez les colonnes à voix haute, l'oreille s'y fait vite.", [('KOMMEN1', 'kommen', 'venir'), ('KREIEN2', 'kréien', 'recevoir'), ('HUELEN1', 'huelen', 'prendre'), ('SCHREIWEN1', 'schreiwen', 'écrire')],
    [("eis Botzfra kënnt zweemol d'Woch", 'kommen', 2, 'Notre femme de ménage vient deux fois par semaine.'), ("vum nächste Mount u kréien d'Employéë méi an der Pai", 'kréien', 5, 'À partir du mois prochain, les employés seront mieux payés.'), ("ech huelen de Bus fir op d'Gare", 'huelen', 0, 'Je prends le bus pour aller à la gare.'),
     ('ech schreiwen deen Datum direkt a mäin Agenda', 'schreiwen', 0, 'Je note cette date tout de suite dans mon agenda.'), ("de Personalchef schreift all Dag d'Absencen an", 'schreiwen', 2, 'Le chef du personnel note les absences tous les jours.'), ('gell, du kënns den Owend!', 'kommen', 1, 'Tu viens ce soir, hein !')],
    "Devinez le sens de <b class='lb'>Congé</b>, <b class='lb'>Employé</b> ou <b class='lb'>Agenda</b> : beaucoup de mots du bureau viennent du français. Ne vous en privez pas.")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-03', "Un marché, un concert, Pâques au bout : le mois de mars, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("Ouschterméindeg gi vill Leit op d'Eemaischen e Péckvillche kafen") + "</b> Le lundi de Pâques, on achète un oiseau siffleur.</p>", AGENDA('27 décembre 2026')))

# 9-10
CARTES = [('Büro', 'bureau', 'bureau', 'de Mëtteg rangéieren ech mäi Büro', "Cet après-midi, je range mon bureau."), ('Computer', 'ordinateur', 'ordinateur', 'ech ka mäi Computer net méi entbieren', "Je ne peux plus me passer de mon ordinateur."), ('Telefon', 'téléphone', 'telephone', 'mir kënne villes iwwer Telefon arrangéieren', 'Nous pouvons régler beaucoup de choses par téléphone.'),
          ('Bréif', 'lettre', 'lettre', 'ech hunn e Bréif vun der Märei kritt', "J'ai reçu une lettre de la mairie."), ('Dossier', 'dossier', 'dossier', 'ech muss deen Dossier haut nach beaarbechten', "Je dois encore traiter ce dossier aujourd'hui."), ('Vertrag', 'contrat', 'document', 'mir hunn de Vertrag mat der Botzfirma gekënnegt', 'Nous avons résilié le contrat avec la société de nettoyage.'),
          ('Schlëssel', 'clé', 'cle', "maach d'Dier nëmme bäi, ech hu kee Schlëssel", "Ne ferme pas complètement la porte, je n'ai pas de clé."), ('Kaffi', 'café', 'cafe', 'ech drénken ni méi ewéi eng Taass Kaffi', "Je ne bois jamais plus d'une tasse de café."), ('Wecker', 'réveil', 'horloge', 'ech brauch zwou nei Batterië fir a mäi Wecker', "J'ai besoin de deux piles neuves pour mon réveil."),
          ('Hummer', 'marteau', 'marteau', 'schlo den Nol mam Hummer an d\'Briet!', 'Plante le clou dans la planche avec le marteau !'), ('Kran', 'grue', 'grue', 'de Kran hält déi grouss Belaaschtung net aus', 'La grue ne supporte pas cette lourde charge.'), ('Camion', 'camion', 'camion', 'de Camion gëtt muer eréischt gelueden', 'Le camion ne sera chargé que demain.')]
adultes.OBJETS.update(bureau='#8A5433', ordinateur='#2F7F8C', telephone='#33424C', lettre='#C9853A', dossier='#D99A1E', document='#4A5A6A', cle='#C98A1B', cafe='#B31224', horloge='#0E5C73', marteau='#7A4B2E', grue='#C9582E', camion='#2F7F4C')
pages += G.oie('une journée de travail', CARTES, [(b, c) for _, b, c in SMS], ['La réunion est annulée !', "L'ordinateur redémarre.", 'Un collègue apporte le café.', 'Vous êtes dans les bouchons.'], 'stad_commun')

# 11 qui fait quoi ?
QUI = [('marteau', '#7A4B2E', 'le menuisier', 'de Schräiner huet eis eng nei Trap gezammert', 'Il nous a fabriqué un nouvel escalier.'), ('petit_pain', '#C9853A', 'le boulanger', 'de Bäcker huet fir e Client fofzeg Baguettë gebak', 'Il a cuit cinquante baguettes pour un client.'), ('casserole', '#4A5A6A', 'le cuisinier', "de Kach dréchent sech d'Hänn um Schiertech of", "Il s'essuie les mains à son tablier."),
       ('arrosoir', '#2F7F4C', 'le jardinier', 'de Gäertner huet de Summer ëmmer e Sonnenhutt op', "L'été, il porte toujours un chapeau de soleil."), ('seringue', '#2F7F8C', "l'infirmière", 'ech schaffen als Infirmière an engem Sanatorium', 'Je travaille comme infirmière dans un sanatorium.'), ('aspirateur', '#B31224', 'la femme de ménage', "eis Botzfra kënnt zweemol d'Woch", 'Elle vient deux fois par semaine.')]
MEL = [3, 5, 0, 4, 1, 2]
pages.append(rub('Six métiers à reconnaître', 'Qui fait quoi ?', "Pour dire son métier, un petit mot suffit : <b class='lb'>als</b>, « comme ».")
 + boite(12, 60, 72, 142, '<div class="outils">' + ''.join(f'<div><b>{i}</b>{svg("-50 -50 100 100", decoupe(n, 0, 2, 90, c, True), "width:27mm;height:27mm")}<span>{f}</span></div>' for i, (n, c, f, _, _) in enumerate(QUI, 1)) + '</div>', 'clair')
 + boite(90, 60, 108, 142, "<h2><span class='cr'>✎</span> Qui parle, ou de qui parle-t-on ?</h2><p style='margin:0 0 2mm'>Écrivez dans chaque case le numéro du dessin.</p>" + ''.join(f'<p class="lig" style="margin:0 0 2.8mm;min-height:0;align-items:center"><i style="flex:0 0 9mm;height:8mm;border:.4mm solid var(--exo)"></i> <span style="flex:1;line-height:1.18"><b class="lb">{ph(QUI[i][3])}</b><br><span style="font-size:11.2pt">{QUI[i][4]}</span></span></p>' for i in MEL), 'exo')
 + boite(12, 211, 90, 70, "<h2>Dire son métier</h2><p><b class='lb'>" + ph('mäi Cousin schafft als Employé op enger Bank') + "</b> Mon cousin travaille comme employé dans une banque.</p><p><b class='lb'>" + ph('mäi Mann schafft als Comptabel bei engem Entreprener') + "</b> Mon mari est comptable chez un entrepreneur.</p><p style='margin:0'>Pas d'article après <b class='lb'>als</b>, comme en français après « comme ».</p>", 'jaune')
 + boite(108, 211, 90, 70, "<h2><span class='cr'>✎</span> Et vous ?</h2><p style='margin:0'>Votre métier, ou celui dont vous rêvez :</p><p class='lig' style='margin:0'><b class='lb'>Ech schaffen als</b> <i></i></p><p style='margin:2mm 0 0'>Où ? Avec <b class='lb'>bei</b>, chez, ou <b class='lb'>op</b>, dans une banque, à la commune :</p><p class='lig' style='margin:0'><i></i></p><p style='margin:2mm 0 0;font-size:11.4pt'>Le nom de métier vous manque ? Il est dans <b>lod.lu</b>.</p>", 'exo'))
adultes.CSS += '.outils{display:grid;grid-template-columns:1fr 1fr;gap:3mm 2mm;text-align:center}.outils div{position:relative;font-size:11.6pt;line-height:1.1;height:42mm}.outils svg{margin:2mm auto 1mm}.outils b{position:absolute;left:0;top:0;background:var(--acc);color:#fff;width:7mm;height:7mm;line-height:7mm;font-family:Lora}'

# 12-13 lecture
TXT = [['ech schaffen zënter dem September an enger neier Boîte', 'bei eis um Büro ass eng kollegial Atmosphär'], ['de Moie koum et op der Autobunn zu deem gewinnte Stau', 'mäi Chef dréckt en A zou, wann ech mech eng Grimmel verspéiden'], ['op mengem Büro läit eng Hellewull Blieder a Bicher', 'mir hunn eng nei Fotokopiesmaschinn kritt'],
       ['um zéng Auer maache mir gewéinlech um Büro eng Kaffispaus'], ['haut de Mëtteg gëtt et Bulletten an der Kantin', 'bei eis an der Kantin gëtt et zerguttst Portiounen'], ['ech tippe mäi Rapport nach an da maachen ech Feierowend']]
GLO = [('Boîte', 'entreprise'), ('kollegial', 'entre bons collègues'), ('Autobunn', 'autoroute'), ('Stau', 'embouteillage'), ('Grimmel', 'miette, petit peu'), ('Hellewull', 'grand tas'), ('Blieder', 'feuilles'), ('gewéinlech', "d'habitude"), ('Bulletten', 'boulettes'), ('Kantin', 'cantine'), ('zerguttst', 'copieux'), ('Rapport', 'rapport'), ('Feierowend', 'fin de la journée')]
pages.append(lecture_('Meng nei Boîte', TXT, GLO, pp(LEA, 88, 106, 1, geste='parler') + pp(VEND, 142, 106, 1, inv=True), '60% 60%'))
TR = [('de Moie koum et op der Autobunn zu deem gewinnte Stau', 'Stau', "Ce matin, l'autoroute était bouchée, comme d'habitude."), ('mir hunn eng nei Fotokopiesmaschinn kritt', 'kritt', 'Nous avons eu une nouvelle photocopieuse.'), ('um zéng Auer maache mir gewéinlech um Büro eng Kaffispaus', 'Kaffispaus', "À dix heures, nous faisons d'habitude une pause café au bureau."), ('haut de Mëtteg gëtt et Bulletten an der Kantin', 'Kantin', 'Ce midi, il y a des boulettes à la cantine.')]
for p, _, _ in TR: assert any(p in l for l in TXT), p
p13, s13 = ordre(['Elle parle de sa nouvelle entreprise.', "Elle reste coincée sur l'autoroute.", 'Elle trouve une montagne de papiers.', "C'est l'heure du café.", "Elle mange bien, et beaucoup.", 'Elle finit son rapport et rentre.'],
    "<h2>Ce que dit le contrat</h2><p class='lb' style='font:700 14pt/1.25 Lora;margin:0 0 2mm'>" + ph("mäin Aarbechtsvertrag gesäit 32 Deeg Congé d'Joer vir") + "</p><p style='margin:0 0 2mm'>Mon contrat de travail prévoit 32 jours de congé par an.</p><p style='margin:0'><b class='lb'>Aarbechtsvertrag</b> est fait d'<b class='lb'>Aarbecht</b>, travail, et de <b class='lb'>Vertrag</b>, contrat, avec un <b>s</b> pour les coller.</p>", TR,
    fin="<p style='margin:1.6mm 0 0'>Une phrase commence par l'heure ou par le lieu ? Le verbe reste en deuxième place : <b class='lb'>koum</b>, <b class='lb'>maache</b>, <b class='lb'>gëtt</b>.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(BÜRO='On y range ses dossiers', WECKER='Il sonne trop tôt', STAU='Il bloque l\'autoroute', KAFFI='La machine qui le fait est en panne', CHEF='Il dirige', KANTIN='On y mange à midi', BRÉIF='Il arrive avec un timbre', PAI='Elle arrive à la fin du mois', CONGÉ='On le demande pour partir en vacances', FIRMA='Une entreprise', HUMMER='Il enfonce les clous')
sol14 = (S('Page 3', ph(SMS[3][1]) + '<br>' + ph(SMS[5][1])) + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(w for _, w, _ in T6)) + S('Page 7', s7) + S('Page 11', 'De haut en bas : ' + ' · '.join(str(i + 1) for i in MEL)) + S('Page 13', s13))
pages.append(croises('Onze mots pour travailler', DEF, sol14))

# 15 la carte
LIEU = 'haff_reimech_commun'
carte_du_numero('Audit', 'audit', 'chassecroise', {2: 1, 3: 1})
pages.append(la_carte('a2-n03', 'Audit', 'Audit, et le Haff Réimech', "L'étang et ses rives.", 'Nom masculin', 'Un audit.', 'Wuertplaz', TROIS,
    "<p>Près de Remerschen, au bord de la Moselle, on creusait du gravier. Les trous se sont remplis d'eau, et les oiseaux sont venus voir : plus de deux cents espèces y sont passées.</p><p>Sur une île artificielle se pose un bâtiment à l'allure futuriste, le Biodiversum. Ses expositions racontent la nature.</p><p style='margin:0'><b>À voir sur place :</b> le Biodiversum, et les oiseaux, si vous savez vous taire.</p>",
    [('300', "hectares d'étangs et de rives, environ."), ('1', 'île, faite par des hommes.'), ('5', 'lettres, et une carte rare.')],
    f"<p><b class='lb'>{ph('den Ingenieur kontrolléiert d' + chr(39) + 'Maschinnen')}</b><br>L'ingénieur contrôle les machines.</p><p style='margin:0'>Un <b class='lb'>Audit</b>, c'est ce contrôle-là, mais pour les comptes ou l'organisation.</p>",
    "Mimez un métier sans parler. L'autre devine et le dit avec als. Qui trouve mime le suivant. Trois métiers chacun."))

# 16 l'application : nombre de touches compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph('ciao, ech maachen elo Feierowend!')
pages.append(promo('a2-n03', 'haff_reimech_haut', 'Un message<br>du bureau ?', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Tom', svg('-16.5 -64 34 34', pp(TOM, 0, 0, 1)), '<p class="lb">' + ph('et gëtt Zäit, datt mir eis Pabeieren uerdnen') + '</p>', 'Ciao, ech <u>maa</u>',
    '<p>Tom veut que vous rangiez vos papiers. Il est tard. Répondez-lui :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 21, PHRASE,
    '<p><b>Le mois prochain :</b> Déi nei Wunneng</p><p>famibelle.github.io/LuxKeyb</p>'))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('pafendall', 'Écrire'), ('haff_reimech', 'Lire'), ('', 'Lire'), ('nei_breck', 'Comprendre'), ('stad', 'Conjuguer'), ('ansebuerg', 'Sortir'), ('', 'Jouer'), ('', 'Réviser'),
         ('belval', 'Associer'), ('haff_reimech', 'Lire'), ('musel', 'Raconter'), ('stad', 'Jouer'), ('haff_reimech', 'Découvrir'), ('haff_reimech', '')]]
ecrire(ICI, pages, 'Wuertschatz A2, n° 3', SUITE, 'a2')
garde_fou(ICI)
