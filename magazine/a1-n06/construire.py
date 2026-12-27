#!/usr/bin/env python3
"""Numéro 6 du magazine pour adultes débutants (A1), « D'Vakanz » (juin 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a1-n06

Les mises en page viennent de serie_a1.py, les dessins de eau.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a1 import *
import manquer, logement as L, eau as W, foret as T
from personnages import pose, plat, fil
from fete import rond
adultes.SUJETS.update({'Bientôt le départ': ('valise', '#C41627', 25), 'La valise de Tom': '', 'Le deuxième wagon': ('train', '#C41627', 25), 'La carte postale': '', 'Douze mots de vacances': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []
sol = lambda x, y, r: plat(rond(x, y, r, r * .1), '#3A1A08', .22)

# 1 couverture : la plage
c1 = pose('M-2 206Q50 201 105 206T212 205V299H-2Z', '#3F9DC9') + ''.join(fil(f'M{x} {y}q6-4 12 0t12 0', '#DDF3FB', 1) for x, y in ((20, 214), (84, 212), (160, 216))) + pose('M-2 228Q60 218 120 226T212 222V299H-2Z', '#F3D9A0') + plat('M-2 262Q70 252 130 260T212 256V299H-2Z', '#E9C987')
c1 += W.barque(34, 184, 40) + plat('M10 199Q22 196.500 34 199T60 198.500V204H10Z', '#3F9DC9') + sol(40, 262, 26) + W.caravane(40, 238, 78) + sol(90, 280, 14) + pp(LEA, 90, 280, 1.32, geste='parler') + sol(134, 280, 14) + pp(TOM, 134, 280, 1.32, inv=True) + sol(176, 270, 24) + W.parasol(176, 234, 78) + sol(60, 288, 16) + W.valise(60, 272, 36) + W.crabe(172, 283, 26)
pages.append(une('Juin', 6, "D'Vakanz", ['Le verbe en deuxième place', 'La valise de Tom', 'Une carte postale à écrire'], 'haff_reimech_haut', c1))

# 2 édito
SOM = [(3, 'Premiers mots', 'Bientôt le départ'), (4, 'Une scène, six répliques', 'La valise de Tom'), (6, 'La règle du numéro', 'Le deuxième wagon'), (7, 'Quatre verbes pour partir', 'En voiture, en avion, à pied'), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, 'La grande image', 'Tout le monde à la plage'), (11, 'La carte postale', 'Une phrase par ligne'), (12, 'Lecture', "D'Vakanz"), (14, 'Mots croisés et solutions', 'Douze mots de vacances'), (15, 'La carte du numéro', 'Heemrees, et le pont rouge'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("La valise est ouverte, et elle est déjà trop petite. Dans ce numéro, on la remplit, on choisit entre la mer et le camping, et on écrit une carte postale. Le retour est prévu page 15.",
    SOM, ['raconter vos projets de vacances', 'préparer une valise', 'commencer une phrase par « demain » ou « en été »', 'commander une glace', 'écrire une carte postale'], 'haff_reimech_commun', W.valise(35, 268, 44)))

# 3 premiers mots
P3 = [("mir maachen dëst Joer Vakanz um Mier", 'Cette année, nous passons nos vacances à la mer.'), ("mir fuere meeschtens am Juli an d'Vakanz", 'Nous partons généralement en vacances en juillet.'), ('wéi laang dauert däi Vol?', 'Combien de temps dure ton vol ?'),
      ('mir sinn nomëttes an eisem Hotel ukomm', "Nous sommes arrivés à notre hôtel l'après-midi."), ('ech kann Iech deen Hotel nëmmen empfielen!', 'Je ne peux que vous recommander cet hôtel !')]
pages.append(premiers('Premiers mots', 'Bientôt le départ', "Où, quand, combien de temps ? Le mot à garder : <b class='lb'>d'Vakanz</b>, les vacances. En luxembourgeois, il est au singulier.", P3, 'musel_commun',
    ['hues de deng Wallis<br>scho gepaakt?', 'ech huele just eng laang<br>Box mat an d\'Vakanz', 'wëllt Der Är Glace am<br>Dëppchen oder am Cornet?', 'ech hätt gär eng Bull<br>Glace, wannechgelift!'],
    ['As-tu déjà fait ta valise ?', "Je n'emporte qu'un seul pantalon en vacances.", 'Vous voulez votre glace en pot ou en cornet ?', "J'aimerais une boule de glace, s'il vous plaît !"],
    "<p>Votre collègue demande où vous allez. Vous partez à la mer :</p>" + LIGNE + "<p style='margin:0'>Il fait chaud. Commandez une boule de glace :</p>" + LIGNE))

# 4-5 la scène
PAN = [('g', 'hues de deng Wallis<br>scho gepaakt?', 'As-tu déjà fait ta valise ?'), ('d', 'ech huele mäi mofe Pyjama<br>mat an d\'Vakanz', "J'emporte mon pyjama violet en vacances."),
       ('g', "huel d'Stiwwelen nees eraus,<br>soss kriss de d'Wallis net zou", 'Ressors les bottes, sinon tu ne fermeras pas la valise.'), ('d', "vergiess d'Sonnecrème net<br>fir op d'Plage!", "N'oublie pas la crème solaire pour la plage !"),
       ('g', 'mäi Pass ass nach<br>zwee Joer gülteg', 'Mon passeport est encore valable deux ans.'), ('d', "mir huele muer de Moien<br>den Avion fir an d'Vakanz", "Demain matin, nous prenons l'avion pour les vacances.")]
import jardin as J
def valise_ouverte(x, y, t):
    return f'<g transform="translate({x} {y}) scale({t/100})">' + pose('M-44-6L-36-46H36L44-6Z', '#8E1020') + plat('M-37-10L-31-41H31L37-10Z', '#F2D7A8') + pose('M-44-6H44V30H-44Z', '#C41627') + pose(rond(0, 12, 8), '#F2B632') + '</g>'
pyj = lambda x, y, t: f'<g transform="translate({x} {y}) scale({t/100})">' + pose('M-20-40H20L42-14L28-2L22-12V40H-22V-12L-28-2L-42-14Z', '#8E5BB5') + ''.join(plat(rond(0, a, 2.6), '#FFF8EA') for a in (-24, -8, 8, 24)) + '</g>'
def case(i):
    o = L.mur(i) + pp(LEA, 20, 60, .82, geste='parler' if i in (0, 2) else 'bas') + pp(TOM, 70, 60, .82, inv=True, geste='bas')
    return o + {0: valise_ouverte(45, 52, 24), 1: valise_ouverte(45, 54, 22) + pyj(47, 40, 17), 2: valise_ouverte(45, 54, 22) + J.botte(40, 41, 14) + J.botte(49, 42, 14), 3: valise_ouverte(45, 54, 22) + W.creme(46, 41, 17), 4: W.passeport(45, 48, 19), 5: W.valise(45, 52, 22)}[i]
CMD = [('hues de deng Wallis scho gepaakt?', 'Wallis', 'As-tu déjà fait ta valise ?'), ('mäi Pass ass nach zwee Joer gülteg', 'Pass', 'Mon passeport est encore valable deux ans.'), ("vergiess d'Sonnecrème net fir op d'Plage!", 'Plage', "N'oublie pas la crème solaire pour la plage !"), ("mir huele muer de Moien den Avion fir an d'Vakanz", 'Avion', "Demain matin, nous prenons l'avion pour les vacances.")]
bas5 = (boite(12, 128, 186, 84, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 36), 'exo')
 + boite(12, 220, 90, 61, "<h2>Avion ou Fliger ?</h2><p style='margin:0'>Les deux se disent. <b class='lb'>" + ph('de Fliger ass pénktlech gelant') + "</b> L'avion a atterri à l'heure. Pour la valise aussi, il y a deux mots : <b class='lb'>Wallis</b> et <b class='lb'>Koffer</b>.</p>", 'jaune')
 + boite(108, 220, 90, 61, "<h2>À emporter</h2><p style='margin:0'><b class='lb'>mathuelen</b> : emporter. Le verbe se coupe en deux, <b class='lb'>mat</b> part plus loin : <b class='lb'>" + ph("ech huele just eng laang Box mat an d'Vakanz") + "</b></p>", 'clair'))
pages += scene('Une scène, six répliques', 'La valise de Tom', "Léa a fini. Tom commence : la traduction est sous chaque image.", PAN, case, 'pafendall_commun', bas5, '50% 60%')

# 6 le deuxième wagon
WAG = [('mir', 'maachen', 'dëst Joer Vakanz um Mier', 'Cette année, nous passons nos vacances à la mer.'), ('an der Vakanz', 'sinn', "ech all Dag an d'Mier schwamme gaangen", 'Pendant les vacances, j\'ai nagé dans la mer tous les jours.'),
       ('am Summer', 'maache', 'mir eng Safari', 'En été, nous faisons un safari.'), ('Päischte', 'maache', 'mir all Joer eng kleng Rees', 'Chaque année, à la Pentecôte, nous faisons un petit voyage.'), ('dëst Joer', 'hate', 'mer en dréchene Summer', "Cette année, nous avons eu un été sec.")]
def train(i, y):
    a, v, b, f = WAG[i]; lod(f'{a} {v} {b}'); a = a[0].upper() + a[1:]
    w = [(26, 46, '#1F5F8B', '#fff', a), (76, 28, '#C41627', '#fff', v), (108, 74, '#F2D7A8', '#1E1A16', b + '.')]; o = trait_(16, y + 12, 182)
    for x, l, c, k, t in w: o += pose(f'M{x} {y}H{x+l}V{y+13}H{x}Z', c) + ''.join(pose(rond(z, y + 15, 2.3), '#22304A') for z in (x + 6, x + l - 6)) + f'<text x="{x+l/2}" y="{y+8.6}" text-anchor="middle" style="font:700 {min(5.6, (l-4)/len(t)*1.95):.2f}px Lora;fill:{k}">{t.replace("&", "&amp;")}</text>'
    o += pose(f'M4 {y+13}V{y+3}H9V{y-3}H20V{y+13}Z', '#2F7F4C') + pose(f'M5 {y+3}V{y-3}H8V{y+3}Z', '#22304A') + pose(f'M11 {y}H18V{y+5}H11Z', '#BFE6F7') + ''.join(pose(rond(z, y + 15, 2.3), '#22304A') for z in (8, 16))
    return o + f'<text x="26" y="{y+21.5}" style="font-size:4.2px;fill:#3C362C">{f.replace(chr(39), "’")}</text>'
trait_ = lambda x, y, x2: fil(f'M{x} {y}H{x2}', '#4A5A66', 1.4)
T6 = [('mir fueren all Summer mat der Rulott an d\'Vakanz', 'fueren', 'Chaque été, nous partons en vacances en caravane.'), ("am Fliger muss een den Handy ausmaachen", 'muss', "Dans l'avion, il faut éteindre son téléphone."), ('mueres beim Kaffi iessen ech dacks eng Hunnegschmier', 'iessen', 'Le matin, avec le café, je mange souvent une tartine au miel.'),
      ('all Joer gi mir op d\'Kiermes e gebakene Fësch iessen', 'gi', 'Chaque année, nous allons à la fête foraine manger un poisson frit.'), ('gëschter ass d\'Fëscherei opgaangen', 'ass', 'Hier, la saison de pêche a commencé.')]
pages.append(rub('La règle du numéro', 'Le deuxième wagon', "Qui monte en premier ? Vous choisissez. Mais le verbe a sa place réservée.")
 + boite(12, 58, 186, 128, svg('0 0 184 124', ''.join(train(i, 4 + 23.4 * i) for i in range(5)), 'width:182mm;height:122.600mm'), 'clair trn')
 + boite(12, 194, 124, 87, "<h2><span class='cr'>✎</span> À vous : le verbe seulement</h2><p style='font-size:11pt;margin:0 0 1mm'>À placer : <b class='lb'>ass</b>, <b class='lb'>fueren</b>, <b class='lb'>gi</b>, <b class='lb'>iessen</b>, <b class='lb'>muss</b>.</p>" + a_trous(T6, 22, 11.4), 'exo')
 + boite(142, 194, 56, 87, "<h2>Et « nous » ?</h2><p>On dit « en été nous faisons », le luxembourgeois dit « en été faisons nous ». Le verbe garde le wagon rouge, le sujet passe derrière.</p><p style='margin:0'>Devant <b class='lb'>mir</b>, le verbe perd son <b>-n</b> : <b class='lb'>mir maachen</b>, mais <b class='lb'>maache mir</b>.</p>", 'jaune', 'font-size:12.2pt;line-height:1.28'))
adultes.CSS += '.trn{padding:2.5mm 2mm!important}'

# 7 quatre verbes
p7, s7 = conjugaison('Quatre verbes pour partir', "Aller, oui, mais comment ? À pied, en voiture ou en avion, le verbe change.", [('GOEN1', 'goen', 'marcher'), ('FUEREN1', 'fueren', 'circuler'), ('FLEIEN1', 'fléien', 'voler'), ('PAKEN1', 'paken', 'préparer')],
    [("mir fueren all Summer mat der Rulott an d'Vakanz", 'fueren', 3, 'Chaque été, nous partons en vacances en caravane.'), ("mir fléien dëse Freideg an d'Vakanz", 'fléien', 3, "Ce vendredi, nous partons en vacances en avion."), ("woufir fiers de muer an d'Ausland?", 'fueren', 1, "Pourquoi pars-tu à l'étranger demain ?"),
     ('gees de muer den Owend mat an de Kino?', 'goen', 1, 'Tu viens avec nous au cinéma demain soir ?'), ("si paken d'Wallissen aus", 'paken', 5, 'Ils défont les valises.'), ('wéini flitts de iwwer de Grousse Pull?', 'fléien', 1, "Quand traverses-tu la grande flaque, c'est-à-dire l'Atlantique ?")],
    "À pied, <b class='lb'>goen</b>. En voiture, en bus, en train, <b class='lb'>fueren</b>. En avion, <b class='lb'>fléien</b>. Et <b class='lb'>paken</b> prépare la valise : avec <b class='lb'>aus</b>, il la défait.")
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-06', "Fête nationale, trails et musique : le mois de juin, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("Groussherzogsgebuertsdag gëtt den 23. Juni gefeiert") + "</b> L'anniversaire du grand-duc se fête le 23 juin. C'est la fête nationale.</p>", AGENDA('27 décembre 2026')))

# 9-10
CARTES = [('Wallis', 'valise', W.valise, 'hues de deng Wallis scho gepaakt?', 'As-tu déjà fait ta valise ?'), ('Pass', 'passeport', W.passeport, 'mäi Pass ass nach zwee Joer gülteg', 'Mon passeport est encore valable deux ans.'), ('Fliger', 'avion', W.avion, 'de Fliger ass pénktlech gelant', "L'avion a atterri à l'heure."),
          ('Hotel', 'hôtel', W.hotel_, 'et ass en Hotel mat Confort', "C'est un hôtel avec un certain confort."), ('Rulott', 'caravane', W.caravane, 'eis Rulott huet e Platten', 'Notre caravane a un pneu crevé.'), ('Zelt', 'tente', T.tente, 'mir schlofen hënt am Zelt op enger Loftmatrass', 'Cette nuit, nous dormons sous la tente, sur un matelas gonflable.'),
          ('Plage', 'plage', W.plage_, "d'Touristen hunn hir Bueddicher op der Plage ausgebreet", 'Les touristes ont étalé leurs serviettes sur la plage.'), ('Schwammbox', 'maillot', W.maillot_, 'hien huet seng Schwammbox an der Kabinn leie gelooss', 'Il a oublié son maillot dans la cabine.'), ('Sonnebrëll', 'lunettes de soleil', W.lunettes_, 'ech hu mer e Sonnebrëll mat polariséierte Glieser kaaft', 'Je me suis acheté des lunettes de soleil à verres polarisés.'),
          ('Sonnecrème', 'crème solaire', W.creme, "vergiess d'Sonnecrème net fir op d'Plage!", "N'oublie pas la crème solaire pour la plage !"), ('Glace', 'crème glacée', W.glace_, 'ech hätt gär eng Bull Glace, wannechgelift!', "J'aimerais une boule de glace, s'il vous plaît !"), ('Postkaart', 'carte', W.carte_postale, "ech hunn d'Postkaart de Muere fortgeschéckt", "J'ai envoyé la carte postale ce matin.")]
pages += G.grande('tout le monde à la plage', 'Douze mots de vacances sur la même plage. Dites-les à voix haute, puis trouvez leur numéro.', CARTES, G.s_plage(), 'a1-n06', "L'un choisit trois numéros pour sa valise, l'autre dit ce qu'elle contient. La caravane ne rentre pas.")

# 11 la carte postale : une phrase au choix par ligne
CHOIX = [('Où ?', ("mir maachen dëst Joer Vakanz um Mier", 'à la mer'), ("mir sinn an der Vakanz mat Frënn campe gaangen", 'au camping, avec des amis')), ('La nuit', ('et ass en Hotel mat Confort', 'un hôtel confortable'), ('mir schlofen hënt am Zelt op enger Loftmatrass', 'la tente et le matelas')),
         ('Le jour', ("an der Vakanz sinn ech all Dag an d'Mier schwamme gaangen", 'nager tous les jours'), ('an der Vakanz hunn ech bal all Dag Golf gespillt', 'jouer au golf')), ('La surprise', ("op der Plage huet eng Krabb mech an d'déck Zéif gepëtzt", "un crabe m'a pincé l'orteil"), ('eis Rulott huet e Platten', 'un pneu crevé')),
         ('Le retour', ('eis Heemrees huet zwee Deeg gedauert', 'deux jours de route'), ('mir sinn eréischt an der Nuecht aus der Vakanz erëmkomm', 'rentrés dans la nuit'))]
vue = lambda: svg('0 0 88 62', plat('M0 0H88V62H0Z', '#9BDCF5') + W.nuage_(20, 12, 20) + J.soleil_(72, 13, 17) + pose('M-1 30Q22 27 44 30T89 29V63H-1Z', '#3F9DC9') + W.barque(28, 25, 18) + pose('M-1 42Q30 35 89 40V63H-1Z', '#F3D9A0') + W.parasol(64, 38, 30) + W.serviette(50, 53, 21) + W.crabe(22, 50, 15) + W.coquillage(77, 55, 9), 'width:86mm;height:60.600mm;display:block')
pages.append(rub('La carte postale', 'Une phrase par ligne', "Une carte de vacances en cinq phrases. Choisissez, cochez, puis recopiez en bas.")
 + boite(12, 58, 186, 122, '<table class="chx">' + ''.join(f'<tr><th>{q}</th>' + ''.join(f'<td><i></i><b class="lb">{ph(p)}</b><small>{f}</small></td>' for p, f in (a, b)) + '</tr>' for q, a, b in CHOIX) + '</table>', 'clair')
 + boite(12, 188, 92, 66.6, vue(), 'enc cpv') + boite(106, 188, 92, 66.6, '<span class="tmb"></span>' + '<i class="ecr"></i>' * 5, 'enc cpt')
 + boite(12, 260, 186, 21, "<p style='margin:0'><b>Pour finir la carte :</b> <b class='lb'>" + ph('Awar a bis geschwënn!') + "</b> « Au revoir et à bientôt ! » Le mot <b class='lb'>awar</b> est du français, écrit à la luxembourgeoise.</p>", 'jaune', 'font-size:12.6pt'))
adultes.CSS += '.chx{width:100%;border-collapse:collapse;font-size:11.6pt;line-height:1.16}.chx th{width:22mm;text-align:left;color:var(--acc);font:700 13pt Lora;vertical-align:top;padding:1.6mm 0}.chx td{width:50%;vertical-align:top;padding:1.6mm 2mm 1.6mm 8mm;position:relative;border-left:.3mm solid #BFD0DA}.chx tr+tr>*{border-top:.3mm solid #BFD0DA}.chx i{position:absolute;left:2mm;top:2mm;width:4mm;height:4mm;border:.4mm solid var(--exo);background:#fff}.chx small{display:block;font-size:10.4pt;color:#3C362C}.cpv{padding:3mm!important}.cpt{padding:22mm 5mm 0!important}.cpt .tmb{position:absolute;right:4mm;top:4mm;width:14mm;height:17mm;border:.5mm dashed #8C7B63}.cpt .ecr{display:block;border-bottom:.35mm solid #8C7B63;height:8mm}'

# 12-13 lecture
TXT = [["mir fueren all Summer mat der Rulott an d'Vakanz", 'de Camping läit matzen am Bësch', 'am Summer ass vill Betrib op de Campingen'], ['mueres beim Kaffi iessen ech dacks eng Hunnegschmier', "an der Vakanz sinn ech all Dag an d'Mier schwamme gaangen"],
       ["d'Touristen hunn hir Bueddicher op der Plage ausgebreet", "op der Plage huet eng Krabb mech an d'déck Zéif gepëtzt"], ['eis Rulott huet e Platten', 'eis Heemrees huet zwee Deeg gedauert']]
GLO = [('Rulott', 'caravane'), ('matzen', 'en plein milieu'), ('Bësch', 'forêt'), ('Betrib', 'animation'), ('mueres', 'le matin'), ('Hunneg', 'miel'), ('schwammen', 'nager'), ('Buedduch', 'serviette de bain'), ('Krabb', 'crabe'), ('Zéif', 'orteil'), ('Platten', 'crevaison'), ('Heemrees', 'retour')]
pages.append(lecture_("D'Vakanz", TXT, GLO, W.caravane(40, 82, 66) + pp(LEA, 94, 108, 1.02, geste='parler') + W.parasol(190, 80, 50) + pp(TOM, 146, 108, 1.02, inv=True) + W.crabe(121, 103, 14)))
VF = [('Ils partent en caravane chaque hiver.', False), ('Le camping est au milieu de la forêt.', True), ('Le matin, il y a souvent du miel sur la tartine.', True), ('Personne ne va nager.', False), ('Un crabe a pincé un orteil.', True), ('Le retour a duré deux heures.', False)]
CRIT = [("mir maachen dëst Joer Vakanz um Mier", 'Mier', 'Cette année, nous passons nos vacances à la mer.'), ("mir fuere meeschtens am Juli an d'Vakanz", 'Juli', 'Nous partons généralement en vacances en juillet.'), ('mir sinn dëst Joer mam Fliger an d\'Vakanz geflunn', 'Fliger', "Cette année, nous sommes partis en vacances en avion."), ('eis lescht Vakanz hu mer an den Alpe verbruecht', 'Alpe', 'Nous avons passé nos dernières vacances dans les Alpes.')]
p13, s13 = compris(VF, "<h2><span class='cr'>✎</span> Et vous ?</h2><p>Complétez. Puis changez le mot : dites la phrase pour vous.</p>" + a_trous(CRIT, 24, 11.6),
    "<h2>Quand ?</h2><p><b class='lb'>am Juli</b> : en juillet.<br><b class='lb'>am Summer</b> : en été.<br><b class='lb'>dëst Joer</b> : cette année.<br><b class='lb'>dëse Freideg</b> : ce vendredi.</p><p style='margin:0'>Avec le mois et la saison, <b class='lb'>am</b>. Avec « ce », pas de petit mot devant.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(WALLIS='On la remplit avant de partir', PASS='On le montre à la frontière', FLIGER='Il vole', HOTEL='On y loue une chambre', RULOTT='Une maison derrière la voiture', ZELT='En toile, au camping', PLAGE='On y pose sa serviette', GLACE='En pot ou en cornet', SONN='Elle brille en été', JULI='Le mois après juin', KRABB='Il marche de côté', POSTKAART='Il y faut un timbre')
sol14 = (S('Page 3', 'Mir maachen dëst Joer Vakanz um Mier. · Ech hätt gär eng Bull Glace, wannechgelift!') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(w for _, w, _ in T6)) + S('Page 7', s7)
 + S('Page 11', 'Toutes les cartes sont justes.') + S('Page 13', s13 + '<br>' + num_l(w for _, w, _ in CRIT)))
pages.append(croises('Douze mots de vacances', DEF, sol14))

# 15 la carte
LIEU = 'rout_breck_commun'
carte_du_numero('Heemrees', 'retour', 'chassecroise', {1: 1, 3: 1})
pages.append(la_carte('a1-n06', 'Heemrees', 'Heemrees, et le pont rouge', 'Le pont, la nuit.', 'Nom féminin', 'Le retour.', 'Wuertplaz', ('Quatre étoiles', 'Elle est très rare.'),
    "<p>Tout le monde dit <b>Rout Bréck</b>, le pont rouge. Son nom officiel est plus long : le pont Grande-Duchesse Charlotte.</p><p>À Luxembourg, il relie le centre et le plateau du Kirchberg. En dessous, il y a le Pfaffenthal et l'Alzette.</p><p style='margin:0'><b>À voir sur place :</b> depuis la vallée, levez la tête. Au retour des vacances, on le traverse, et on se sent déjà un peu à la maison.</p>",
    [('1966', "Le pont est inauguré le 24 octobre."), ('355 m', 'Sa longueur.'), ('74 m', "La hauteur au-dessus de l'Alzette.")],
    f"<p><b class='lb'>{ph('eis Heemrees huet zwee Deeg gedauert')}</b><br>Notre retour a duré deux jours.</p>",
    "Dites une phrase de vacances. L'autre la recommence par am Summer ou dëst Joer. Le verbe est-il resté dans le wagon rouge ?"))

# 16 l'application : nombre de touches compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = ph("mir maachen dëst Joer Vakanz um Mier")
pages.append(promo('a1-n06', 'haff_reimech_haut', 'Donnez des nouvelles<br>de la plage.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Tom', svg('-16.5 -64 34 34', pp(TOM, 0, 0, 1)), '<p class="lb">' + ph('hues de deng Wallis scho gepaakt?') + '</p>', 'Mir <u>maa</u>',
    '<p>Dites où vous partez cette année :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 21, PHRASE,
    "<p><b>Le mois prochain :</b> D'Wieder</p><p>famibelle.github.io/LuxKeyb</p>"))
SUITE = [('', ''), ('', ''), ('haff_reimech_commun', 'Parler'), ('nei_breck_commun', 'Lire'), ('', 'Compléter'), ('stad_commun', 'Comprendre'), ('neimenster_commun', 'Conjuguer'), ('musel_commun', 'Sortir'), ('', 'Chercher'), ('', 'Réviser'),
         ('gelle_fra_commun', 'Écrire'), ('ansebuerg_commun', 'Lire'), ('esch_sauer_commun', 'Raconter'), ('pafendall_commun', 'Jouer'), (LIEU, 'Découvrir'), ('haff_reimech_commun', '')]
ecrire(ICI, pages, 'Wuertschatz A1, n° 6', SUITE)
garde_fou(ICI)
