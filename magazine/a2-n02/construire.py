#!/usr/bin/env python3
"""Numéro 2 du magazine pour adultes qui avancent (A2), « Beim Dokter » (février 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a2-n02

Les mises en page viennent de serie_a2.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a2 import *
import manquer
from personnages import echarpe, en_hiver
from famille import stetho, sirop, pilules, tisane, thermo
adultes.SUJETS.update({'Tom a de la fièvre': ('telephone', '#B31224', 22), 'Au cabinet': '', 'Muss, soll, kann, däerf': ('medicament', '#B31224', 24), 'Les quatre verbes': '', 'Où avez-vous mal ?': '', 'Onze mots pour se soigner': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture
c1 = pp('doktesch', 54, 240, 1.5, geste='parler') + stetho(54, 240, 1.5) + en_hiver('tom', 154, 240, 1.5, '#F2B632', True, tete_nue=True)
c1 += A.nappe(-4, 214, 250, 303, '#2F7F8C') + sirop(30, 256, 34) + pilules(74, 257, 30) + tisane(122, 256, 30) + thermo(168, 254, 44, 78)
pages.append(une('Février', 2, 'Beim Dokter', ['Dire où on a mal', 'Comprendre une ordonnance', 'Obligé, conseillé, interdit'], 'mellerdall_haut', c1))

# 2 édito
SOM = [(3, 'Quelques messages', 'Tom a de la fièvre'), (4, 'Une scène, six répliques', 'Au cabinet'), (6, 'La règle du numéro', 'Muss, soll, kann, däerf'), (7, 'Les quatre verbes', "La règle, en s'exerçant"), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, "Le jeu de l'oie", 'De la fièvre à la guérison'), (11, 'Où avez-vous mal ?', 'De la tête aux doigts'), (12, 'Lecture', "La grippe de Tom"), (14, 'Mots croisés et solutions', 'Onze mots pour se soigner'), (15, 'La carte du numéro', 'Nerv, et le Mullerthal'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("En février, la moitié du pays tousse, et l'autre moitié lui conseille une tisane. Ce numéro vous donne les mots pour dire où vous avez mal, comprendre ce que répond le médecin, et suivre l'ordonnance.",
    SOM, ['dire où vous avez mal', 'raconter depuis quand', 'comprendre une ordonnance', 'dire ce qui est obligé, conseillé ou interdit', 'prendre rendez-vous'], 'mellerdall_commun', pp('doktesch', 34, 293, 1.1) + stetho(34, 293, 1.1)))

# 3 messages
SMS = [('g', 'ech hu Féiwer, den Houscht an all Glidder wéi', "J'ai de la fièvre, je tousse et j'ai mal partout."), ('d', "hues de d'Féiwer scho gemooss?", 'As-tu déjà pris ta température ?'), ('d', 'du kanns net schaffe goen, du hues 40 Grad Féiwer!', 'Tu ne peux pas aller travailler, tu as 40 degrés de fièvre !'),
       ('g', 'ech konnt net schlofen a louch déi ganz Nuecht am Bett ze tiermen', "Je n'ai pas réussi à fermer l'œil et j'ai ruminé toute la nuit."), ('d', "wann d'Péng net vergeet, da muss de bei den Dokter goen!", 'Si la douleur ne passe pas, il faut que tu ailles chez le médecin !'), ('d', 'huel däin Impfpass mat bei den Dokter!', 'Prends ton carnet de vaccination chez le médecin !')]
REM = [('drénk Mëllech mat Hunneg, da vergeet däin Halswéi!', 'Bois du lait avec du miel et le mal de gorge va passer !'), ('ech drénke just Kraidertéi, wann ech krank sinn', 'Je ne bois que des tisanes lorsque je suis malade.'), ('wann en den Hals wéi huet, da guergelt mäi Papp mat Kamillentéi', 'Quand mon père a mal à la gorge, il se gargarise avec de la tisane à la camomille.')]
pages.append(messages('Quelques messages', 'Tom a de la fièvre', "Tom écrit à Léa du fond de son lit. Chacun a un conseil à donner, et une question à poser.", SMS, '<h2>Les remèdes de famille</h2>' + duo(REM),
    '<h2><span class="cr">✎</span> À vous de répondre</h2><p style="margin:0 0 1mm">Un collègue vous écrit : <b class="lb">' + ph('ech hu mech erkaalt, well an der Hal Duerchzuch war') + "</b> « J'ai pris froid, il y avait un courant d'air dans le hall. »</p>" + reponse("Demandez s'il a pris sa température :") + reponse('Dites-lui de boire du lait avec du miel :')))

# 4-5 la scène
PAN = [('g', 'bonsoir, wéi<br>geet et Iech?', 'Bonsoir, comment allez-vous ?'), ('d', 'ech schwätze ganz hees,<br>well ech erkaalt sinn', "J'ai la voix enrouée, parce que je suis enrhumé."),
       ('d', 'ech hunn zënter dräi Deeg<br>permanent Kappwéi', "J'ai mal à la tête sans arrêt depuis trois jours."), ('g', 'otemt wannechgelift ganz<br>normal an an aus!', "Inspirez et expirez normalement, s'il vous plaît !"),
       ('g', "wëllt Der d'Medikament als<br>Pëllen oder als Pudder?", 'Voulez-vous le médicament en comprimés ou en poudre ?'), ('d', 'wat fir eng Apdikt huet haut<br>den Owend Déngscht?', 'Quelle pharmacie est de garde ce soir ?')]
def case(i):
    o = pp('doktesch', 20, 60, .82, geste='parler' if i in (3, 4) else 'bas') + stetho(20, 60, .82) + en_hiver('tom', 70, 60, .82, '#F2B632', True, tete_nue=True) + A.nappe(-6, 96, 52, 70, '#2F7F8C')
    return o + {0: '', 1: tisane(47, 54, 11), 2: tisane(47, 54, 11), 3: '', 4: pilules(38, 54, 10) + sirop(53, 54, 13), 5: pilules(38, 54, 10) + sirop(53, 54, 13)}[i]
CMD = [('ech schwätze ganz hees, well ech erkaalt sinn', 'erkaalt', "J'ai la voix enrouée, parce que je suis enrhumé."), ('ech hunn zënter dräi Deeg permanent Kappwéi', 'Kappwéi', "J'ai mal à la tête sans arrêt depuis trois jours."),
       ("wëllt Der d'Medikament als Pëllen oder als Pudder?", 'Pëllen', 'Voulez-vous le médicament en comprimés ou en poudre ?'), ('wat fir eng Apdikt huet haut den Owend Déngscht?', 'Apdikt', 'Quelle pharmacie est de garde ce soir ?')]
bas5 = (boite(12, 128, 90, 66, '<h2>La phrase à retenir</h2><p class="ph" style="font-size:18pt;line-height:1.15">' + ph('ech hu muer Rendez-vous beim Zänndokter') + "</p><p style='margin:2mm 0 0'>J'ai rendez-vous demain chez le dentiste. Changez le jour, ou le médecin : la phrase marche encore.</p>", 'jaune')
 + boite(108, 128, 90, 66, "<h2>Depuis combien de temps ?</h2><p>Un seul mot, <b class='lb'>zënter</b>, « depuis » : <b class='lb'>zënter dräi Deeg</b>, depuis trois jours, <b class='lb'>zënter e puer Deeg</b>, depuis quelques jours.</p><p style='margin:0'><b class='lb'>" + ph('zënter e puer Deeg hunn ech mäi lénke Knéi wéi') + "</b> Depuis quelques jours, j'ai mal au genou gauche.</p>", 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 34), 'exo'))
pages += scene('Une scène, six répliques', 'Au cabinet', "Tom est chez la médecin. Elle le vouvoie : <b class='lb'>Iech</b> et <b class='lb'>Der</b> prennent une majuscule.", PAN, case, 'mellerdall_commun', bas5, '70% 70%')

# 6 la règle
EX6 = [('du muss déi Pëlle mueres, mëttes an owes virun de Molzechten huelen', ['muss', 'huelen'], 'Tu dois prendre ces comprimés matin, midi et soir avant les repas.'), ("d'Pëlle géint de Wéi soll ech just bei Bedarf anhuelen", ['soll', 'anhuelen'], "Je ne dois prendre les comprimés contre la douleur qu'en cas de besoin."),
       ('du kanns däi wéie Fanger am Kamillentéi bueden', ['kanns', 'bueden'], 'Tu peux baigner ton doigt douloureux dans de la camomille.'), ('mat Nuesdrëpsen däerf een net iwwerdreiwen', ['däerf', 'iwwerdreiwen'], 'Il ne faut pas abuser des gouttes pour le nez.')]
T6 = [('ech muss mueres beim Kaffi eng Pëll fir de Bluttdrock anhuelen', 'anhuelen', 'Je dois prendre un comprimé pour la tension le matin, avec mon café.'), ("d'Patientin muss all Mueren dräi Pëlle schlécken", 'schlécken', 'La patiente doit avaler trois comprimés tous les matins.'), ('du solls dech méi gesond ernären!', 'ernären', 'Tu dois te nourrir plus sainement !'),
      ("du muss de Krankeschäin op d'Krankekeess schécken", 'schécken', 'Tu dois envoyer le certificat de maladie à la caisse de maladie.'), ('en Aide-soignant däerf engem Patient keng Sprëtz maachen', 'maachen', "Un aide-soignant n'a pas le droit de faire une piqûre à un patient.")]
for p, g, _ in EX6: assert p.endswith(g[-1])                                   # la règle dite sur la page : l'infinitif ferme la phrase
for p, w, _ in T6: assert p.rstrip('!').endswith(w)
pages.append(rub('La règle du numéro', 'Muss, soll, kann, däerf', "Une ordonnance dit ce qui est obligé, conseillé, possible ou interdit. Quatre petits verbes y suffisent.")
 + boite(12, 60, 186, 34, ''.join(f'<div><b class="lb">{w}</b><span>{f}</span></div>' for w, f in (('muss', "c'est obligé"), ('soll', "on me l'a demandé, on me le conseille"), ('kann', "c'est possible"), ('däerf', "c'est permis ; avec <b style='display:inline;font:inherit;font-weight:700'>net</b>, interdit"))), 'sens3')
 + boite(12, 101, 186, 30, "<p style='margin:0'><b>Pour le retenir :</b> deux verbes, comme deux serre-livres. Le petit se place au début, l'autre attend <b>tout au bout</b>, à l'infinitif. Plus la phrase est longue, plus il faut attendre.</p>", 'jaune', 'font-size:12.8pt;line-height:1.3')
 + boite(12, 138, 186, 58, ''.join(ex(*x) for x in EX6), 'exs exb')
 + boite(12, 205, 186, 76, '<h2><span class="cr">✎</span> Le verbe du bout</h2><p style="margin:0 0 1.2mm;font-size:12pt">À placer : ' + ' · '.join(f"<b class='lb'>{w}</b>" for w in sorted((w for _, w, _ in T6), key=str.lower)) + '</p>' + a_trous(T6, 26, 11.6), 'exo'))
adultes.CSS += '.exb .ex{padding-top:1.4mm;padding-bottom:1.4mm}'

# 7 les verbes
p7, s7 = conjugaison('Les quatre verbes', "« Je » et « il » se disent pareil : sans terminaison. C'est la marque de ces verbes.", [('MUSSEN1', 'mussen', 'devoir'), ('SOLLEN1', 'sollen', 'devoir'), ('KENNEN1', 'kënnen', 'pouvoir'), ('DAERFEN1', 'däerfen', 'pouvoir')],
    [('du muss eppes fir deng Gesondheet maachen!', 'mussen', 1, 'Tu dois faire quelque chose pour ta santé !'), ("ech soll keng Crème op d'Wonn maachen, just eng Plooschter", 'sollen', 0, 'Je ne dois pas mettre de crème sur la plaie, juste un pansement.'), ("ech kann net mat an d'Schwämm goen, well ech den Houscht hunn", 'kënnen', 0, 'Je ne peux pas venir à la piscine, parce que je tousse.'),
     ('niewent enger Bensinnspompel däerf een net fëmmen', 'däerfen', 2, "Il est interdit de fumer à côté d'une pompe à essence."), ('Kanner sollen net eleng am Internet chatten', 'sollen', 5, 'Les enfants ne doivent pas chatter seuls sur Internet.'), ('däerf ech Iech kuerz belästegen?', 'däerfen', 0, 'Est-ce que je peux vous déranger un instant ?')],
    "<b class='lb'>Een</b>, « on », se conjugue comme « il » : <b class='lb'>däerf een</b>, <b class='lb'>muss een</b>. Un panneau, un règlement ou un médecin l'emploient souvent.")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-02', "Cavalcades, bals et feux de l'hiver : le mois de février, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("mam Buergbrennen op Buergsonndeg gëtt symbolesch de Wanter verbrannt") + "</b> Avec le Buergbrennen, on brûle l'hiver.</p>", AGENDA('27 décembre 2026'), 'Buergbrennen'))

# 9-10
CARTES = [('Dokter', 'médecin', 'stethoscope', 'mäin Dokter ass den Ament am Congé', 'Mon médecin est en congé en ce moment.'), ('Apdikt', 'pharmacie', 'pharmacie', "d'Apdikt läit diagonal vis-à-vis vun der Schoul", "La pharmacie est en diagonale, en face de l'école."), ('Medikament', 'médicament', 'medicament', 'dëst Medikament huet bei mir keng Wierkung', "Ce médicament n'a aucun effet sur moi."),
          ('Spidol', 'hôpital', 'hopital', 'mäi Brudder schafft als Infirmier an engem grousse Spidol', 'Mon frère est infirmier dans un grand hôpital.'), ('Ambulanz', 'ambulance', 'ambulance', "de Kranke gouf mat der Ambulanz an d'Spidol gefouert", "Le malade a été conduit à l'hôpital en ambulance."), ('Bett', 'lit', 'lit', 'du hues Féiwer, also gees de an d\'Bett!', 'Tu as de la fièvre, donc tu vas au lit !'),
          ('Ouer', 'oreille', 'oreille', 'eisen Hond ass op engem Ouer daf', "Notre chien est sourd d'une oreille."), ('Nues', 'nez', 'nez', 'meng Nues huet haut schonn zweemol geblutt', "J'ai déjà saigné deux fois du nez aujourd'hui."), ('Zant', 'dent', 'dent', 'den Zänndokter huet mir en Zant plombéiert', "Le dentiste m'a plombé une dent."),
          ('Been', 'jambe', 'jambe', 'hien huet eng fierchterlech Péng am Been', 'Il a une douleur terrible à la jambe.'), ('Fouss', 'pied', 'pied', 'ech hu mer de Fouss verstaucht', 'Je me suis foulé le pied.'), ('Téi', 'thé', 'cafe', 'kanns de mer wannechgelift en Téi matbestellen?', "Peux-tu me commander un thé, s'il te plaît ?")]
adultes.OBJETS.update(stethoscope='#1D3A46', pharmacie='#2F7F4C', medicament='#C41627', hopital='#2F7F8C', ambulance='#C9582E', lit='#7A4B2E', oreille='#C9853A', nez='#B8561C', dent='#4A5A6A', jambe='#7A2433', pied='#1F7FA6', cafe='#B31224')
pages += G.oie('de la fièvre à la guérison', CARTES, [(b, c) for _, b, c in SMS], ['La fièvre est tombée !', "Vous avez perdu l'ordonnance.", 'Un thé, et ça repart.', "La salle d'attente est pleine."], 'ourdall_commun')

# 11 où avez-vous mal ?
MAL = [('ech hu liichte Kappwéi', "J'ai un léger mal de tête.", (33, 23)), ("als Kand hat ech dacks d'Ouere wéi", "Enfant, j'avais souvent mal aux oreilles.", (28, 46)), ('ech hat mer beim Rolzen en Zant gebrach', "Je m'étais cassé une dent en chahutant.", (35, 60)), ('ech hunn Halswéi a mäin Zäppchen ass geschwollen', "J'ai mal à la gorge et la luette enflée.", (39, 73)), ('wann ech ze vill Kaffi drénken, kréien ech de Mo wéi', "Quand je bois trop de café, j'ai mal à l'estomac.", (39, 118)), ('ech hu mer de Fanger an der Dier gequëtscht', 'Je me suis coincé le doigt dans la porte.', (13, 141))]
def corps():
    o = pp('tom', 38, 116, 1.85)
    for i, (_, _, (x, y)) in enumerate(MAL, 1):
        bx = 78 if i in (3, 4, 5) else 4; by = {1: 14, 2: 46, 3: 54, 4: 78, 5: 112, 6: 122}[i]
        o += f'<path d="M{bx} {by}L{x} {y}" stroke="#B31224" stroke-width=".8"/><circle cx="{x}" cy="{y}" r="1.3" fill="#B31224"/><circle cx="{bx}" cy="{by}" r="5" fill="#B31224"/><text x="{bx}" y="{by+2.2}" text-anchor="middle" font-size="6.4" font-weight="700" fill="#fff" style="font-family:SS">{i}</text>'
    return svg('-4 4 90 150', o, 'width:78mm;height:130mm;display:block;margin:0 auto')
MEL = [4, 1, 5, 3, 0, 2]
pages.append(rub('De la tête aux doigts', 'Où avez-vous mal ?', "Le mot <b class='lb'>wéi</b> dit la douleur. Montrez du doigt, et ajoutez-le.")
 + boite(12, 60, 84, 142, corps(), 'clair arb')
 + boite(102, 60, 96, 142, "<h2><span class='cr'>✎</span> Qui parle de quoi ?</h2><p style='margin:0 0 2mm'>Écrivez dans chaque case le numéro du dessin.</p>" + ''.join(f'<p class="lig" style="margin:0 0 2.4mm;min-height:0;align-items:center"><i style="flex:0 0 9mm;height:8mm;border:.4mm solid var(--exo)"></i> <span style="flex:1;line-height:1.18"><b class="lb">{ph(MAL[i][0])}</b><br><span style="font-size:11.2pt">{MAL[i][1]}</span></span></p>' for i in MEL), 'exo')
 + boite(12, 211, 90, 70, "<h2>Deux façons de le dire</h2><p><b>1.</b> Un seul mot : la partie du corps, plus <b class='lb'>wéi</b>. <b class='lb'>Kappwéi</b>, mal de tête, <b class='lb'>Halswéi</b>, mal de gorge, <b class='lb'>Bauchwéi</b>, mal de ventre.</p><p style='margin:0'><b>2.</b> Le verbe <b class='lb'>hunn</b>, la partie du corps, puis <b class='lb'>wéi</b> au bout. <b class='lb'>" + ph('ech hu vum Krauden de Réck wéi') + "</b> J'ai mal au dos à force de désherber.</p>", 'jaune')
 + boite(108, 211, 90, 70, "<h2><span class='cr'>✎</span> Et vous ?</h2><p style='margin:0'>Complétez pour vous :</p><p class='lig' style='margin:0'><b class='lb'>Ech hunn</b> <i></i> <b class='lb'>wéi</b></p><p style='margin:2mm 0 0'>Depuis quand ? <b class='lb'>Zënter</b>, puis un nombre et <b class='lb'>Deeg</b> :</p><p class='lig' style='margin:0'><i></i></p><p style='margin:2mm 0 0;font-size:11.4pt'>Une seule journée se dit <b class='lb'>Dag</b>.</p>", 'exo'))
adultes.CSS += '.arb{padding:4mm 2mm!important}'

# 12-13 lecture
TXT = [['bei deem Wieder ass et kee Wonner, datt mir eis all erkaalt hunn', 'mäi Brudder huet mech mat der Gripp ugestach'], ['ech hu Féiwer, den Houscht an all Glidder wéi', 'ech hu kee Goût, well ech de Schnapp hunn'], ["d'Doktesch huet mech ofgelauschtert"], ['ech war mer bei d\'Apdiktesch Medikamenter géint meng Allergie sichen'],
       ["d'Medikament géint de Kappwéi huet gehollef"], ['meng Gripp huet fënnef Woche laang geschleeft', 'déi laang Gripp hat mech extreem geschwächt', 'mäi Patron huet mer eng Woch Congé accordéiert']]
TXT[3] = ['wat fir eng Apdikt huet haut den Owend Déngscht?', 'den Apdikter huet mir dat Medikament extra doséiert']
GLO = [('Wonner', 'miracle'), ('Gripp', 'grippe'), ('ugestach', 'contaminé'), ('Glidder', 'membres'), ('Goût', 'goût'), ('Schnapp', 'rhume'), ('ofgelauschtert', 'ausculté'), ('Déngscht', 'service, garde'), ('Apdikter', 'pharmacien'), ('gehollef', 'aidé'), ('geschleeft', 'traîné'), ('geschwächt', 'affaibli'), ('Patron', 'patron'), ('Congé', 'congé')]
pages.append(lecture_("D'Gripp", TXT, GLO, en_hiver('tom', 82, 106, 1, '#F2B632', tete_nue=True) + pp('doktesch', 134, 106, 1, inv=True) + stetho(134, 106, 1), '50% 70%'))
TR = [('mäi Brudder huet mech mat der Gripp ugestach', 'ugestach', "Mon frère m'a transmis la grippe."), ("d'Doktesch huet mech ofgelauschtert", 'ofgelauschtert', "La médecin m'a ausculté."), ("d'Medikament géint de Kappwéi huet gehollef", 'gehollef', "Le médicament contre le mal de tête m'a soulagé."), ('meng Gripp huet fënnef Woche laang geschleeft', 'geschleeft', 'Ma grippe a traîné pendant cinq semaines.')]
for p, _, _ in TR: assert any(p in l for l in TXT), p
p13, s13 = ordre(['Son frère lui passe la grippe.', "Il n'a plus de goût.", "La médecin l'ausculte.", 'Le pharmacien prépare la dose.', 'Le mal de tête disparaît.', 'Son patron lui donne une semaine.'],
    "<h2>Le papier à envoyer</h2><p class='lb' style='font:700 14pt/1.25 Lora;margin:0 0 2mm'>" + ph("hues de d'Dokteschrechnunge schonn op d'Krankekeess geschéckt?") + "</p><p style='margin:0 0 2mm'>As-tu déjà envoyé les factures du médecin à la caisse de maladie ?</p><p style='margin:0'><b class='lb'>Krankekeess</b> est fait de <b class='lb'>krank</b>, malade, et de <b class='lb'>Keess</b>, la caisse.</p>", TR,
    fin="<p style='margin:1.6mm 0 0'>Le récit est au passé : <b class='lb'>huet</b> près du début, l'action <b>tout au bout</b>. Encore deux serre-livres.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(DOKTER='Il examine ses patients', FÉIWER='On la mesure en degrés', HOUSCHT='Il se calme avec un sirop', PËLL='On l\'avale avec de l\'eau', SIROP='Il se prend à la cuillère', BETT='On y reste quand on est malade', APDIKT='On y achète ses médicaments', KAPP='On y porte le bonnet', BAUCH='Il gargouille', FOUSS='Il entre dans la chaussure', ZANT='Le dentiste la soigne')
sol14 = (S('Page 3', ph(SMS[1][1]) + '<br>' + ph(REM[0][0])) + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(w for _, w, _ in T6)) + S('Page 7', s7) + S('Page 11', 'De haut en bas : ' + ' · '.join(str(i + 1) for i in MEL)) + S('Page 13', s13))
pages.append(croises('Onze mots pour se soigner', DEF, sol14))

# 15 la carte
LIEU = 'mellerdall_commun'
carte_du_numero('Nerv', 'nerf', 'crossword', {3: 1})
pages.append(la_carte('a2-n02', 'Nerv', 'Nerv, et le Mullerthal', 'La cascade, le soir.', 'Nom masculin', 'Un nerf.', 'Kräizwuert', TROIS,
    "<p>Dans la vallée de l'Ernz noire, un pont de grès enjambe trois petites chutes d'eau : le Schiessentümpel. Un maçon de Christnach, Jean-Pierre Prommenschenkel, l'a bâti en quatre mois.</p><p>La rivière sert de limite : une rive est à Waldbillig, l'autre à Consdorf.</p><p style='margin:0'><b>À voir sur place :</b> le pont depuis le sentier d'en bas, la balustrade en bois, les rochers couverts de mousse.</p>",
    [('3', "chutes d'eau sous le pont."), ('1879', 'Le pont est bâti, de mars à juillet.'), ('1881', 'La route de la vallée est achevée.')],
    f"<p><b class='lb'>{ph('hal op ze zappelen, dat mécht mech nervös!')}</b><br>Arrête de gigoter, ça me rend nerveux !</p><p style='margin:0'><b class='lb'>nervös</b>, nerveux, vient du même mot.</p>",
    "Le patient mime une douleur, sans parler. Le médecin devine et répond avec un conseil de la page 6. Puis on échange."))

# 16 l'application. 28 touches pour 40 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = 'Ech hu muer Rendez-vous beim Zänndokter.'; assert len(PHRASE) == 40; lod('ech hu muer Rendez-vous beim Zänndokter')
pages.append(promo('a2-n02', 'mellerdall_haut', 'Rendez-vous<br>pris ?', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -64 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">Du gesäis midd aus.</p>', 'Ech hu muer Rendez-vous <u>b</u>',
    '<p>Prévenez un proche :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 28, PHRASE,
    '<p><b>Le mois prochain :</b> Op der Aarbecht</p><p>famibelle.github.io/LuxKeyb</p>'))
D = lambda x: x and x + '_commun'
SUITE = [(D(a), b) for a, b in [('', ''), ('', ''), ('haff_reimech', 'Écrire'), ('mellerdall', 'Lire'), ('', 'Lire'), ('ourdall', 'Comprendre'), ('veianen', 'Conjuguer'), ('fouer', 'Sortir'), ('', 'Jouer'), ('', 'Réviser'),
         ('musel', 'Situer'), ('mellerdall', 'Lire'), ('hohllay', 'Raconter'), ('stad', 'Jouer'), ('mellerdall', 'Découvrir'), ('mellerdall', '')]]
ecrire(ICI, pages, 'Wuertschatz A2, n° 2', SUITE, 'a2')
garde_fou(ICI)
