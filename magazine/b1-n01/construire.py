#!/usr/bin/env python3
"""Numéro 1 du magazine pour adultes qui discutent (B1) : écrit index.html (16 pages A4) et ecoute.html.

    python3 magazine/b1-n01/construire.py && node magazine/pdf.js magazine/b1-n01 wuertschatz-b1-n01.pdf

La règle du numéro : aucune phrase luxembourgeoise qui ne soit pas dans le LOD, au mot près.
On n'ajoute que la majuscule et le point. Tout texte de classe « lb » passe par ph() ou mot(),
sinon la fabrication s'arrête. Les sons (sons/<id>.m4a) sont la voix féminine du LOD, seule sous CC0.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
pages, SURS = [], set()
SUJETS.update({'Le feuilleton de la rue': ('livre', '#C9853A', 23), 'Neuf façons de répondre': ('bulle', '#C41627', 25), 'Le verbe attend la fin': ('horloge', '#C41627', 21), 'Six phrases coupées en deux': ('bus', '#FFC72E', 30), 'Je voudrais, on pourrait': ('parasol', '#C41627', 25), 'Demander sans brusquer': ('cafe', '#C41627', 25),
               'Six phrases dans la rue': ('micro', '#C41627', 24), 'Un message à la commune': ('boite_lettres', '#C41627', 24), 'Douze phrases à trou': ('crayon', '#E8A02E', 25)})
nu = lambda t: re.sub(r'\s+', ' ', re.sub(r'<[^>]+>', '', t)).strip()
def ph(p, gras=()):
    """Une phrase du LOD, avec sa majuscule et son point ; [gras] : les mots à encadrer."""
    lod(p); i = 2 if p.startswith("d'") else 0
    q = p[0].upper() + p[1:] + ('' if p[-1] in '!?.' else '.'); SURS.add(q)
    for g in gras:
        q, n = re.subn(rf'(?<![\w\'>]){re.escape(g)}(?=[ ,.!?])(?!.* {re.escape(g)}[,.!?])', f'<span class="vb">{g}</span>', q, count=1); assert n == 1, (g, p)
    return q
def mot(w):
    """Un mot seul : il doit exister dans une phrase du LOD."""
    assert any(re.search(rf'(?<!\w){re.escape(w)}(?!\w)', e) for e in LOD), w
    SURS.add(w); return w
def bout(t, *phrases):
    """Un morceau de phrase, ou une forme : il doit se lire tel quel dans le LOD."""
    assert any(t.lower() in e.lower() for e in LOD), t
    SURS.add(t); return t
LB = lambda t, st='': f'<b class="lb"{f" style={chr(34)}{st}{chr(34)}" if st else ""}>{t}</b>'

# 1 couverture : le vélo du domaine public, avec ses pneus collés
import une as papier
R = lambda x, r: f'M{x-r} 30.1a{r} {r} 0 1 0 {2*r} 0a{r} {r} 0 1 0 {-2*r} 0Z'
# les pneus se posent sur la silhouette, sans être coupés par son contour
PNEUS = ''.join(f'<path d="{R(x, 18.5)}{R(x, 14.3)}" transform="translate({a} {b})" fill="{c}" fill-rule="evenodd"/>' for x in (-31.1, 30.6) for a, b, c in ((.3, .5, papier.TRANCHE), (0, 0, '#4B4A50'), (.3, .3, '#2B2A2E')))
VELO = decoupe('velo', 105, 210, 168, '#D7263D') + f'<g transform="translate(105 210) scale(1.68)">{PNEUS}</g>'
une = couverture(('#4A2444', '#FFF3E0', '#FFF3E0'), 'Niveau B1', 'Le magazine pour discuter en luxembourgeois', 'N° 1 · Mensuel · Gratuit', 'Une rue sans voitures', ['Pour ou contre ?', 'Le verbe attend la fin', 'Six phrases à écouter'], 'pafendall_commun', 96,
    sol(106, 285, 92, 4) + VELO)
pages.append(une.replace('height:297mm;object-fit:cover">', 'height:201mm;object-fit:cover;object-position:12% 100%">', 1))

# 2 édito et sommaire
SOM = [(3, 'Le feuilleton de la rue', 'Un projet, du début à la fin'), (4, 'Pour ou contre', 'Une rue sans voitures ?'), (5, "Oui, oui mais, non", "Neuf façons de répondre"), (6, 'La règle du numéro', 'Le verbe attend la fin'), (7, 'À vous de relier', 'Six phrases coupées en deux'), (8, 'Dire poliment', 'Je voudrais, on pourrait'), (9, 'Le bon ton', 'Cinq situations'),
       (10, 'Lecture', 'Une journée dans la rue'), (12, "À l'écoute", 'Six phrases, une voix'), (13, 'À vous d\'écrire', 'Un message à la commune'), (14, 'Mots croisés et solutions', 'Douze phrases à trou'), (15, 'La carte du numéro', 'Braderie, très rare'), (16, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('pafendall_commun', 'width:100%;height:100%;display:block', '14% 100%') + svg('0 0 70 297', pp(DAME, 32, 293, 1.1, inv=True, geste='montrer'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, '<div class="moien">Moien !</div><p class="gd">Vous racontez votre week-end sans hésiter. Mais quand la discussion s\'anime, vous vous taisez. Ce numéro vous donne de quoi prendre la parole : une rue, un projet, et des avis qui s\'affrontent.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre treize')
 + boite(10, 18, 52, 92, "<h2>Vous saurez</h2><ul><li>donner votre avis</li><li>approuver, nuancer, refuser</li><li>relier deux idées</li><li>demander poliment</li><li>suivre une voix à vitesse normale</li></ul>", 'clair')
 + boite(10, 118, 52, 112, f"<h2>Mode d'emploi</h2><p>{LB('En rouge')}, le luxembourgeois. <b>Chaque phrase vient du dictionnaire officiel</b>, au mot près.</p><p>Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 14, ou au bas de la page.</p><p>Un mot à chercher : <b>lod.lu</b></p>", 'clair')
 + mentions(228, 52, "Phrases, mots, conjugaisons et voix : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public et CC0.", 'Lora et Source Sans 3', 76, 122, 'oursclair'))
SURS.add('En rouge')

# 3 le feuilleton
FEUIL = [("d'Bierger kruten de Projet fir d'Renovatioun vum Quartier virgestallt", 'On présente aux habitants le projet de rénovation du quartier.'), ("d'Biergerinitiativ huet en oppene Bréif un de Gemengerot geschriwwen", "Des habitants s'organisent et écrivent une lettre ouverte au conseil communal."),
         ("eng grouss Majoritéit huet d'Petitioun ënnerschriwwen", 'Une large majorité signe la pétition.'), ('trotz allem Gestreits hate mer eng interessant Diskussioun', 'Malgré toutes les disputes, la discussion est intéressante.'),
         ('eis Gemeng wëllt e Referendum iwwer deen neie Bebauungsplang organiséieren', "La commune veut un référendum sur le nouveau plan d'aménagement."), ('de Stadkär ass elo eng grouss Foussgängerzon', 'Le centre est maintenant une grande zone piétonne.')]
PART = [('présenter', 'virgestallt'), ('écrire', 'geschriwwen'), ('signer', 'ënnerschriwwen')]
assert all(any(b in p for p, _ in FEUIL) for _, b in PART)
MOTSF = [('Bierger', 'le citoyen'), ('Gemeng', 'la commune'), ('Gemengerot', 'le conseil communal'), ('Bréif', 'la lettre'), ('Petitioun', 'la pétition'), ('Referendum', 'le référendum')]
for w, _ in MOTSF: SURS.add(article(w)); assert trouve(TRAD, w), w
pages.append(rub("L'affaire", 'Le feuilleton de la rue', 'Un projet de quartier, en six épisodes. Suivez le fil, puis racontez-le à votre tour.')
 + boite(12, 60, 120, 166, ''.join(f'<div class="ep"><b>{i}</b><div>{LB(ph(a))}<small>{b}</small></div></div>' for i, (a, b) in enumerate(FEUIL, 1)))
 + boite(140, 64, 58, 88, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="lb">{article(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(140, 162, 58, 64, '<h2>Une histoire inventée</h2><p style="margin:0">Les six phrases viennent du dictionnaire, mais elles ne se suivent pas. Aucune commune ne se cache derrière.</p>', 'clair')
 + boite(12, 236, 186, 45, '<h2><span class="cr">✎</span> Retrouvez le participe</h2><div class="reg3">' + ''.join(f'<p class="lig">{a} : <i></i></p>' for a, _ in PART) + '</div><p style="margin:0">Il est toujours à la même place dans la phrase. Laquelle ? Réponse page 14.</p>', 'exo'))

# 4 pour ou contre
POUR = [("d'Geschäftsleit aus der Stad hu sech fir eng méi grouss Foussgängerzon ausgeschwat", 'Les commerçants de la ville se sont prononcés pour une zone piétonne plus grande.'),
        ("all Summer organiséiert de Geschäftsverband e Stroossemaart an der Foussgängerzon", "Chaque été, l'association des commerçants organise un marché dans la zone piétonne."),
        ("d'Awunner fuerdere méi eng streng Limitatioun vun der Vitess an hirer Cité", 'Les habitants réclament une limitation de vitesse plus stricte dans leur quartier.')]
CONTRE = [("d'Awunner hunn sech majoritär géint de Projet ausgeschwat", 'Les habitants se sont majoritairement prononcés contre le projet.'),
          ("de Coût vum Projet geet iwwer d'Mëttele vun eiser Gemeng eraus", 'Le coût du projet dépasse les moyens de notre commune.'),
          ("d'Situatioun mat de Parkplazen an der Stad huet sech an de leschte Joren ëmmer méi zougespëtzt", "Ces dernières années, le stationnement en ville est devenu de plus en plus difficile.")]
AVIS = [('ech sinn där selwechter Meenung wéi hien', 'Je suis du même avis que lui.'), ('naja, do sinn ech awer ganz anerer Meenung!', "Eh bien là, je ne suis pas du tout d'accord !"), ('menger Meenung no soll een dat net maachen', "À mon avis, il ne faut pas faire ça.")]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{LB(ph(a))}<small>{b}</small></p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'Une rue sans voitures ?', "Le centre devient piéton, et chacun a son avis sur la question.", h=97, pos='50% 100%',
      corps=pp(LEA, 22, 104, .92) + pp(TOM, 46, 104, .92, geste='salut') + pp(VEND, 160, 104, .92, inv=True) + pp(DAME, 184, 104, .92, inv=True))
 + f'<div class="bul g" style="left:62mm;top:39mm;max-width:66mm">{LB(ph("eisen Haaptgrond fir ze plënnere war de Kaméidi vum Verkéier"))}<small>Nous avons déménagé surtout à cause du bruit des voitures.</small></div>'
 + f'<div class="bul d" style="left:84mm;top:67.5mm;max-width:62mm">{LB(ph("deng Argumenter kënne mech net iwwerzeegen"))}<small>Tes arguments ne me convainquent pas.</small></div>'
 + col(12, 'Pour', POUR, 'pour') + col(108, 'Contre', CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Pour donner votre avis</h2>' + ''.join(f'<p>{LB(ph(a))}<small>{b}</small></p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, '<h2><span class="cr">✎</span> Et vous ?</h2><p>Répondez à une phrase de chaque colonne, à voix haute. Puis écrivez votre avis :</p>' + '<p class="lig"><i></i></p>' * 2 + '<p class="src">Phrases du dictionnaire officiel. Le débat est imaginaire.</p>', 'exo'))

# 5 répondre
OUI = [('jo, du hues Recht!', 'Oui, tu as raison !'), ('effektiv, dat ka stëmmen!', "En effet, c'est bien possible !"), ('Dir hutt Recht, dat muss ech Iech zougestoen!', 'Vous avez raison, je dois vous l\'accorder !')]
MAIS = [('generell gekuckt sinn ech mat dir averstanen', "En gros, je suis d'accord avec toi."), ('ech sinn nëmmen deelweis mat dir averstanen', "Je ne suis qu'en partie d'accord avec toi."), ('op dëser Basis kéinte mer eis eens ginn', "Sur cette base, nous pourrions nous mettre d'accord.")]
NON = [('mat där doter Ausso sinn ech net averstanen', "Je ne suis pas d'accord avec cette affirmation."), ('du hues dat iergendwéi falsch verstanen', "Tu as dû mal comprendre."), ('schlo en anert Argument vir, dat doten daacht näischt!', 'Propose un autre argument, celui-là ne vaut rien !')]
QUE = [('däerf en Erwuessene mam Vëlo op engem Foussgängerwee fueren?', "Un adulte a-t-il le droit de rouler à vélo sur un chemin pour piétons ?"), ("misst een d'Loyeren net plafonéieren, fir géint d'Spekulatioun virzegoen?", 'Ne faudrait-il pas plafonner les loyers contre la spéculation ?')]
band = lambda y, t, l, cls: boite(12, y, 186, 38, f'<h2>{t}</h2><div class="tri">' + ''.join(f'<p>{LB(ph(a))}<small>{b}</small></p>' for a, b in l) + '</div>', 'avis ' + cls)
pages.append(rub('Oui, oui mais, non', 'Neuf façons de répondre', 'Une bonne réponse commence souvent par un pas vers l\'autre. Choisissez la vôtre.')
 + band(64, 'Oui', OUI, 'pour') + band(110, 'Oui, mais…', MAIS, 'mais') + band(156, 'Non', NON, 'contre')
 + boite(12, 204, 128, 77, '<h2><span class="cr">✎</span> On vous demande… répondez !</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{LB(ph(a))}<br><small>{b}</small></p><p class="lig"><i></i></p>' for a, b in QUE), 'exo')
 + boite(146, 204, 52, 77, f"<h2>Tu ou vous ?</h2><p>{LB(bout('mat dir'))}, avec toi. {LB(bout('mat Iech') if any('mat Iech' in e for e in LOD) else bout('Iech'))}, avec vous.</p><p style='margin:0'>Avec {LB(mot('Dir'))}, prenez la majuscule : c'est le vous de politesse.</p>", 'jaune'))

# 6 la règle
REGLE = [('well', 'parce que', 'de Chauffer krut e Protokoll, well en déi erlaabt Vitess iwwerschratt hat', 'hat', "Le conducteur a eu un procès-verbal, parce qu'il avait dépassé la vitesse autorisée."),
         ('obwuel', 'bien que', "obwuel mir net all enger Meenung sinn, ass d'Atmosphär frëndschaftlech", 'sinn', "Bien que nous ne soyons pas tous du même avis, l'ambiance est amicale."),
         ('ier', 'avant que', "mir hunn d'Virdeeler an d'Nodeeler ofgewien, ier mer eis entscheet hunn", 'hunn', 'Nous avons pesé le pour et le contre avant de nous décider.'),
         ('fir datt', 'pour que', 'huel de Brot aus der Tru, fir datt en entdeet!', 'entdeet', "Sors le rôti du congélateur, pour qu'il décongèle !")]
EXO = [('ech muss zwou Woche mat Krätsche goen, well ech de Fouss gebrach hunn', 'well', 'Je dois marcher deux semaines avec des béquilles : je me suis cassé le pied.'), ('ech brauch nach eng Rei Informatiounen, ier ech mech decidéieren', 'ier', "J'ai encore besoin d'informations avant de me décider."),
       ('hien ass um Fest opgekräizt, obwuel en net ageluede war', 'obwuel', "Il est venu à la fête sans être invité."), ('hien huet Houssen op sengen Autossëtzer, fir datt se net esou séier ofnotzen', 'fir datt', "Il a mis des housses sur ses sièges, pour qu'ils s'usent moins vite.")]
def coupe(p, w):
    q = ph(p); a, b = q.split(f' {w} ', 1); mots = b.rstrip('.').split(); random.seed(p); m2 = mots[:]
    while m2 == mots or m2[-1] == mots[-1]: random.shuffle(m2)
    debut = f'{a} {w}'; SURS.add(debut); [SURS.add(x) for x in mots]; return debut, m2, b
FINS = [coupe(p, w) for p, w, _ in EXO]
def exemple(w, fr, p, v, trad):
    q = ph(p); d, f = q.rsplit(v, 1) if w != 'obwuel' else q.split(v + ',', 1); f = (',' if w == 'obwuel' else '') + f
    return f'<div><b class="lb">{mot(w)}</b><span>{fr}</span><p class="lb">{d}<span class="vb">{v}</span>{f}</p><small>{trad}</small></div>'
pages.append(rub('La règle du numéro', 'Le verbe attend la fin', "Pour discuter, il faut relier ses idées. Après ces quatre petits mots, le verbe conjugué part <b>tout au bout</b>.")
 + boite(12, 57, 186, 110, ''.join(exemple(*x) for x in REGLE), 'quatre')
 + boite(12, 177, 58, 104, f"<h2>Trois repères</h2><p><b>Une virgule</b> sépare toujours les deux morceaux.</p><p><b>Deux verbes ?</b> Le participe d'abord, l'auxiliaire en dernier : {LB(mot('iwwerschratt'))}, puis {LB(mot('hat'))}.</p><p><b>On commence par {LB(mot('obwuel'))} ?</b> Le deuxième morceau s'ouvre alors sur son verbe : {LB(mot('ass'))}.</p>", 'jaune')
 + boite(76, 177, 122, 87, '<h2><span class="cr">✎</span> Remettez la fin dans l\'ordre</h2>' + ''.join(f'<p class="q1">{f"<b>{i}.</b> " + LB(d)} <span class="mel">{" · ".join(m2)}</span></p><p class="lig"><i></i></p>' for i, (d, m2, _) in enumerate(FINS, 1)), 'exo rem')
 + boite(76, 266, 122, 15, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, _, b) in enumerate(FINS, 1)) + '</div>', 'inv'))

# 7 relier
REL = [('hie geet schaffen,', 'obschonn e krank ass', 'Il va travailler alors qu\'il est malade.'), ("d'Plakat muss gutt gepaapt ginn,", 'fir datt et hänke bleift', "L'affiche doit être bien collée pour qu'elle tienne."), ('botz deng Schong um Teppech of,', 'ier s de erakënns!', "Essuie tes chaussures sur le tapis avant d'entrer !"),
       ('et fënnt een näischt erëm,', "well d'Karteikaarten net richteg klasséiert sinn", "On ne retrouve rien, parce que les fiches sont mal classées."), ('ech hunn näischt fir unzedoen,', 'obwuel mäi Kleederschaf voll hänkt', "Je n'ai rien à me mettre, alors que mon armoire est pleine."), ('Eisegelännere gi galvaniséiert,', 'fir datt se net raschten', "On galvanise les rampes en fer pour qu'elles ne rouillent pas.")]
for a, b, _ in REL: lod(f'{a} {b}'); SURS.update({a[0].upper() + a[1:], b})
OD = [3, 5, 0, 4, 1, 2]; CLE = {k: 'ABCDEF'[i] for i, k in enumerate(OD)}
maj = lambda a: a[0].upper() + a[1:]
SUI = [('mir hu keng Parkplaz fonnt', 'well', "Nous n'avons pas trouvé de place, parce que…"), ('ech ginn heiansdo sonndes Vëlo fueren', 'obwuel', 'Je fais parfois du vélo le dimanche, bien que…'), ('ech stellen den Auto owes eran', 'ier', 'Le soir, je rentre la voiture avant que…')]
pages.append(rub('À vous de relier', 'Six phrases coupées en deux', 'Chaque début a perdu sa fin. Le sens et le petit mot de liaison vous guident.')
 + boite(12, 62, 186, 122, '<h2><span class="cr">✎</span> Reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b>{LB(maj(a))}<u></u></p>' for i, (a, _, _) in enumerate(REL, 1)) + '</div><div>' + ''.join(f'<p><u></u>{LB(REL[k][1])}<b class="nn">{"ABCDEF"[i]}</b></p>' for i, k in enumerate(OD)) + '</div></div>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{LB(bout(maj(a)))}, {LB(mot(w))}… <br><small>{f}</small></p><p class="lig"><i></i></p>' for a, w, f in SUI), 'exo')
 + boite(140, 194, 58, 87, f"<h2>Avant de rendre</h2><p>Votre verbe est-il <b>le dernier mot</b> ?</p><p>Avez-vous mis <b>la virgule</b> ?</p><p style='margin:0'>{LB(mot('obschonn'))} veut dire la même chose que {LB(mot('obwuel'))}. Les deux se disent.</p>", 'jaune'))

# 8 dire poliment
VBS = [('HUNN1', 'avoir'), ('SINN1', 'être'), ('KENNEN1', 'pouvoir'), ('SOLLEN1', 'devoir'), ('GINN1', 'le passe-partout')]
cond = lambda k: [re.sub(r'\s*\(.*?\)', '', f).split(' / ')[0] for f in IDENT[k]['v']['cond'].split('|')]
TAB = [cond(k) for k, _ in VBS]; [SURS.add(f) for l in TAB for f in l]
PR = ['ech', 'du', 'hien', 'mir', 'dir', 'si']
POLI = [('ech hätt gär en Dësch mat enger gliese Plack', ['hätt gär'], "Je voudrais une table avec un plateau en verre."), ('kéint ech en Autogramm kréien, wannechgelift?', ['kéint'], "Pourrais-je avoir un autographe, s'il vous plaît ?"),
        ('et wier schéin, wa mir alleguer gläichberechtegt wieren', ['wier'], 'Ce serait bien que nous soyons tous égaux en droits.'), ('et sollt een och onerfuerene Kandidaten eng Chance ginn', ['sollt'], 'On devrait aussi donner une chance aux candidats sans expérience.')]
def gras(p, g):
    q = ph(p)
    for x in g: assert x in q or maj(x) in q, x; q = re.sub(rf'(?<!\w)({re.escape(x)}|{re.escape(maj(x))})(?!\w)', r'<span class="vb">\1</span>', q, count=1)
    return q
pages.append(rub('Dire poliment', 'Je voudrais, on pourrait', 'Une seule forme adoucit tout : le conditionnel. Il sert à demander, à proposer et à rêver.')
 + boite(12, 58, 186, 84, ''.join(f'<div><p class="lb">{gras(p, g)}</p><small>{f}</small></div>' for p, g, f in POLI), 'quatre petit')
 + boite(12, 150, 186, 82, '<table class="conj b1"><tr><th></th>' + ''.join(f'<th>{IDENT[k]["v"]["inf"]}<span>{f}</span></th>' for k, f in VBS) + '</tr>' + ''.join(f'<tr><td>{x}</td>' + ''.join(f'<td>{l[i]}</td>' for l in TAB) + '</tr>' for i, x in enumerate(PR)) + '</table>')
 + boite(12, 240, 90, 41, f"<h2>Le passe-partout</h2><p style='margin:0'>{LB(mot('géif'))} et un infinitif : la recette marche avec presque tous les verbes. L'infinitif part au bout de la phrase.</p>", 'jaune')
 + boite(108, 240, 90, 41, f"<h2>Un exemple</h2><p style='margin:0'>{LB(ph('ech géif dat Kapitel haut gär ofschléissen'))}<br><small>J'aimerais finir ce chapitre aujourd'hui.</small></p>", 'clair'))

# 9 le bon ton
TON = [("et wier besser, manner Pestiziden op de Felder ze gebrauchen", 'wier', "Il vaudrait mieux utiliser moins de pesticides dans les champs."), ('ech géif esou gär eng Kéier an engem Iglu schlofen', 'géif', "J'aimerais tellement dormir un jour dans un igloo."),
       ('ech hätt gären zwee Billjeeë fir Erwuessener, wannechgelift!', 'hätt', "Je voudrais deux billets pour adultes, s'il vous plaît !"), ('mer sollten eis der Relativitéit vun de Schéinheetskrittäre bewosst sinn', 'sollten', "Nous devrions garder en tête que les critères de beauté sont relatifs."), ('bei deem schéine Wieder hätt ech Loscht, fir d\'Museksprouf ze schwänzen!', 'hätt', "Par ce beau temps, j'aurais envie de sécher la répétition !")]
SIT = [('Vous dérangez quelqu\'un.', 'entschëllegt den Derangement, mee ech hätt eng wichteg Fro un Iech!'), ('Vous demandez un service.', 'kéint Dir mir eng Faveur maachen?'), ('Vous commandez au café.', 'kéinte mir zwee Äppeljuse kréien, wannechgelift?'), ('On vous a mal répondu.', 'du kéints mer méi frëndlech äntweren!'), ('Vous demandez d\'être à l\'heure.', 'aus organisatoresche Grënn géif ech Iech bieden, muer pénktlech ze sinn')]
OS = [2, 4, 0, 3, 1]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
def trou2(p, w):
    q = ph(p); a, b = re.split(rf'(?<!\w){w}(?!\w)', q, maxsplit=1, flags=re.I); SURS.update({nu(a), nu(b)}); return f'<b class="lb">{a.strip()}</b> <i></i> <b class="lb">{b.strip()}</b>'
pages.append(rub('Le bon ton', 'Demander sans brusquer', 'Le bon mot au bon moment. Les formes sont dans le tableau de la page 8.')
 + boite(12, 62, 186, 106, '<h2><span class="cr">✎</span> Complétez</h2>' + ''.join(f'<p class="lig tr" style="margin:0"><b>{i}</b> {trou2(p, w)}</p><p style="margin:0 0 2.6mm 7mm"><small>{f}</small></p>' for i, (p, w, f) in enumerate(TON, 1)), 'exo tonex')
 + boite(12, 178, 186, 103, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{LB(ph(SIT[k][1]))}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo'))

# 10-11 lecture : le récit est en français, chaque phrase luxembourgeoise vient du LOD
P = lambda p: LB(ph(p))
RECIT = [('Le matin', "Avant tout le monde, il y a la boulangerie. " + P("de Bäcker steet moies scho ganz fréi an der Bakes, fir datt d'Brout an d'Mëtsche matzäit fäerdeg sinn") + " Dehors, la rue se fait belle. " + P("eng Gemengegäertnerin huet de Moien nei Planze laanscht d'Strooss gesat") + " Plus loin, l'ambiance est moins tendre. " + P("d'Automobiliste fluchen all Mueren am Stau fir op d'Aarbecht")),
         ('À midi', "Sur la place, Léa remplit son panier. " + P('ech hu mer um Maart eng Bott Spargele kaaft') + " Tom, lui, a trouvé mieux à faire. " + P('ech sëtze gären am Park op enger Bänk, fir de Leit nozekucken')),
         ("L'après-midi", P('géint fënnef Auer nomëttes ass ëmmer décken Trafick an der Stad') + " Ici, on n'entend que la musique. " + P('an der Foussgängerzon huet e jonke Museker op senger Panflütt gespillt') + " Au café, on commente. " + P('op der Terrass souzen e puer Bomien zesummen, eng Taass Kaffi ze drénken')),
         ('Le soir', "Personne ne veut rentrer. " + P("d'Leit souze bis owes spéit op der Terrass ze sproochen") + " Et puis passe celui que tout le quartier connaît. " + P("eisen Noper laatscht owes ëmmer an de Schlappen duerch d'Strooss"))]
GLO = [('Bakes', 'le fournil'), ('matzäit', 'à temps'), ('gesat', 'planté'), ('fluchen', 'pester'), ('Bott', 'une botte'), ('nozekucken', 'regarder passer'), ('décken Trafick', 'une grosse circulation'), ('souzen', 'étaient assis'), ('Taass', 'une tasse'), ('sproochen', 'bavarder'), ('laatscht', 'traîne les pieds'), ('Schlappen', 'les pantoufles')]
QL = [('Pourquoi le boulanger se lève-t-il si tôt ?', "fir datt d'Brout an d'Mëtsche matzäit fäerdeg sinn"), ('Qui a planté des fleurs ce matin ?', 'eng Gemengegäertnerin'), ('Où Léa a-t-elle acheté ses asperges ?', 'um Maart'), ('À quelle heure la ville se remplit-elle ?', 'géint fënnef Auer'), ('Comment le voisin se promène-t-il ?', 'an de Schlappen')]
pages.append(rub('Lecture', 'Une journée dans la rue', h=109, corps=pp(VEND, 74, 104, 1, geste='servir') + pp(DAME, 132, 104, 1, inv=True), pos='50% 100%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT), 'recit')
 + boite(140, 122, 58, 150, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="lb">{bout(a)}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps=pp(TOM, 58, 86, .95) + pp(LEA, 150, 86, .95, inv=True, geste='parler'), pos='50% 80%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Et votre rue ?</h2><p>Du matin au soir, que s\'y passe-t-il ?</p>' + ''.join(f'<p class="lig">{LB(bout(a))} <i></i></p>' for a in ['An eiser Strooss', 'Moies', 'Nomëttes', 'Owes']), 'exo')
 + boite(140, 194, 58, 87, f"<h2>Lire sans traduire</h2><p>Le français raconte, le luxembourgeois montre. Relisez en ne gardant que les phrases en rouge.</p><p style='margin:0'>Un mot vous bloque ? Finissez la phrase d'abord.</p>", 'jaune'))

# 12 à l'écoute
SONS = [("d'Pendler, déi all Dag an d'Stad schaffe fueren, stinn dacks am Stau", 'Stau', 'les embouteillages', 'Ceux qui vont chaque jour travailler en ville sont souvent dans les bouchons.', 'c6a9aa84e1f88bb2b9668f725bb2c345'),
        ('an eiser Strooss ass déi zoulässeg Vitess elo op 30 km/h erofgesat ginn', 'Vitess', 'une nouvelle limite', 'Dans notre rue, la vitesse autorisée vient de passer à 30 km/h.', '79de1ab381fdb1a7dbe98de0bbdc35c2'),
        ("d'Verkéierssituatioun verschlëmmert sech vu Joer zu Joer", 'Joer', 'une situation qui empire', "La circulation empire d'année en année.", 'd58e9e3779b82bd38331d7d3b24e3b42'),
        ('déi nei Ëmgeeungsstrooss soll den Trafick aus dem Duerfkär eraushalen', 'Duerfkär', 'une route de contournement', 'La nouvelle route de contournement doit éloigner la circulation du centre du village.', '51fb2c40c00af7c5a47288161f2a50e5'),
        ('de Buergermeeschter huet seng Haaptargumenter eréischt um Enn vun der Diskussioun bruecht', 'Enn', 'un maire qui prend son temps', "Le bourgmestre n'a donné ses arguments principaux qu'à la fin de la discussion.", '7f7e5b09eda4e7e4b39a50c26f7c0bad'),
        ("weess du, zënter wéini d'Groussgaass eng Foussgängerzon ass?", 'Groussgaass', 'une question sur une rue', 'Tu sais depuis quand la Grand-Rue est une zone piétonne ?', '77f5dc757c62a8354075029596b63218')]
ADRESSE = 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-n01.html'
def trou(p, w):
    q = ph(p); a, b = re.split(rf'(?<!\w){w}(?!\w)', q, maxsplit=1); SURS.add(nu(a)); SURS.add(nu(b)); return f'<b class="lb">{a.strip()}</b> <i></i> <b class="lb">{b.strip()}</b>'
ordre = [3, 0, 5, 1, 4, 2]
pages.append(rub("À l'écoute", 'Six phrases dans la rue', "Une seule voix, à vitesse normale. Écoutez <b>avant</b> de lire : c'est là que l'oreille travaille.")
 + boite(12, 62, 70, 74, '<h2>Scannez, écoutez</h2><div class="ecou">' + qr(ADRESSE, 'écouter les six phrases') + '</div><p class="pt">Moins de trente secondes en tout. Réécoutez autant que vous voulez.</p>', 'jaune')
 + boite(88, 62, 110, 74, '<h2><span class="cr">✎</span> 1. De quoi parle-t-on ?</h2><p>Écrivez le numéro de la phrase.</p><div class="num">' + ''.join(f'<p><i></i>{SONS[k][2]}</p>' for k in ordre) + '</div>', 'exo')
 + boite(12, 146, 186, 84, '<h2><span class="cr">✎</span> 2. Quel mot entendez-vous ?</h2>' + ''.join(f'<p class="lig tr"><b>{i}</b> {trou(p, w)}</p>' for i, (p, w, *_) in enumerate(SONS, 1)), 'exo')
 + boite(12, 238, 186, 43, '<div><p><b>1.</b> ' + ' · '.join(f'{SONS[k][2]} : <b>{k+1}</b>' for k in ordre) + '</p><p style="margin:0"><b>2.</b> ' + ' '.join(f'<b>{i} {w}.</b> {f}' for i, (_, w, _, f, _) in enumerate(SONS, 1)) + '</p></div>', 'inv'))

# 13 écrire
KIT = [('Le problème', [("déi ganz Noperschaft fillt sech duerch de Kaméidi belästegt", 'Tout le voisinage est gêné par le bruit.'), ('zu bestëmmten Dageszäiten ass am ganze Quartier keng Parkplaz ze kréien', "À certaines heures, impossible de se garer dans le quartier.")]),
       ('Votre avis', [('mir hunn d\'Virdeeler an d\'Nodeeler ofgewien, ier mer eis entscheet hunn', 'Nous avons pesé le pour et le contre avant de nous décider.')]),
       ('Le merci', [('ech soen Iech Merci fir Är wäertvoll Hëllef!', 'Je vous remercie de votre aide précieuse !')])]
PLAN = ['Qui êtes-vous, et où habitez-vous ?', "Qu'est-ce qui ne va pas ?", 'Que proposez-vous, et pourquoi ?', 'Une question polie, puis un merci.']
pages.append(rub("À vous d'écrire", 'Un message à la commune', "Votre rue mérite mieux ? Dites-le en quelques lignes, poliment.")
 + boite(12, 62, 78, 158, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{P(a)}<small>{b}</small></p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Votre brouillon</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(zip(PLAN, (3, 4, 5, 3)), 1)), 'exo')
 + boite(12, 230, 78, 51, f"<h2>N'oubliez pas</h2><p style='margin:0'>{P('bei Ärer Demande musst Dir Ären Numm, Är Adress an Är Telefonsnummer uginn')}<small>Dans votre demande, indiquez votre nom, votre adresse et votre numéro de téléphone.</small></p>", 'clair avis'))

# 14 mots croisés et solutions
CLUE = dict(STAU='mir mussen dee Stau ëmfueren', MAART='ass dëse Sonndeg Maart um Glacis?', BRÉIF='ech krut gëschter en anonymme Bréif', PARKPLAZ='mir hu keng Parkplaz fonnt', RECHT='jo, du hues Recht!', GEMENG='ech hu mech op der Gemeng ëmgemellt', VËLO='ech ginn heiansdo sonndes Vëlo fueren', TRAM='wéi laang dauert et, bis den nächsten Tram kënnt?', KAMÉIDI="all d'Leit sinn däers Kaméidi midd", STROOSS='mir wunnen an enger sécherer Strooss', STAD='eis Stad soll hire Charme behalen', PROJET='eise Projet huet eng zolidd Basis')
def indice(w, p):
    q = ph(p); r, n = re.subn(rf'(?<!\w){w}(?!\w)', '…', q, flags=re.I); assert n == 1, w; r = r.replace('….', '…'); SURS.add(r); return LB(r)
deux = lambda h: h.replace(' lettres)', ')')
DEF = {w: indice(w, p) for w, p in CLUE.items()}
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF)
EC = min(9.6, 94 / LX, 92 / HX); num_l = lambda l: ' · '.join(f'<b>{i}</b> {a}' for i, a in enumerate(l, 1))
sol = S('Page 3', num_l(b for _, b in PART) + ". Ils sont tout à la fin de la phrase.") + S('Page 7', num_l(CLE[k] for k in range(6)) + '<br>' + '<br>'.join(f'{i}. {f}' for i, (_, _, f) in enumerate(REL, 1)))
sol2 = S('Page 9', num_l(w for _, w, _ in TON) + '<br>' + num_l(CS[k] for k in range(5))) + S('Page 11', num_l(b for _, b in QL)); [bout(b) for _, b in QL]
pages.append(rub('Mots croisés', 'Douze phrases à trou', "Trouvez le mot qui manque, accents compris. Entre parenthèses, son nombre de lettres.")
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 60, 80, 104, '<h3>Horizontalement</h3>' + deux(definitions(DEF, PX_, num, 'h')) + '<h3 style="margin-top:2mm">Verticalement</h3>' + deux(definitions(DEF, PX_, num, 'v')), 'clair df dfp')
 + boite(12, 174, 186, 107, '<h2>Les solutions</h2><div class="solp"><div>' + sol + '</div><div>' + sol2 + '<h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(62, 44*LX/HX):.1f}mm;height:{min(62, 44*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 15 la carte du numéro
carte_du_numero('Braderie', 'braderie', 'chassecroise', {1: 1})
assert article('Braderie') == "d'Braderie"; SURS.add("d'Braderie"); SURS.add('Well'); mot('well')
LEG = [('Le nombre : 8', 'Ses huit lettres.'), ('La scène', 'Le Grund, la nuit.'), ('Nom féminin', LB("d'Braderie")), ('Le jeu', 'Wuertplaz, Facile.'), ('Quatre étoiles', 'Très rare.')]
DATES = [('1606', "Les moines commencent leur nouvelle abbaye."), ('1994', "L'UNESCO inscrit les vieux quartiers et les fortifications au patrimoine mondial."), ('2004', "L'abbaye rouvre : c'est un centre culturel.")]
pages.append(rub('La carte du numéro', 'Braderie, et le Grund', h=112, pos='50% 28%')
 + carte_lue('braderie', 136, 46, 50, ('force', 'scene', 'nature', 'jeu', 'etoiles'))
 + '<div class="legc">' + ''.join(f'<p><span class="rep">{i}</span><span><b>{a}</b>{b}</span></p>' for i, (a, b) in enumerate(LEG, 1)) + '</div>'
 + boite(12, 144, 122, 72, "<h2>Derrière la carte, un vrai lieu</h2><p>Au Moyen Âge, les artisans vivent ici, au bord de l'Alzette. Les marchands s'installent en haut, sur le plateau. Vers 1400, une nouvelle muraille protège le quartier. Plus tard, une tannerie travaille en face des moines, et l'abbé se plaint des mauvaises odeurs.</p><p style='margin:0'>Les moines partent en 1796. L'abbaye devient une prison, un hôpital, puis encore une prison. De 1940 à 1944, les nazis y enferment des résistants. Aujourd'hui, on y vient pour un concert ou une exposition.</p>", 'jaune', 'font-size:12.6pt')
 + boite(140, 144, 58, 72, '<h2>Trois dates</h2>' + ''.join(f'<p class="dat"><b>{a}</b><span>{b}</span></p>' for a, b in DATES), 'clair')
 + boite(12, 223, 90, 28, "<h2>À voir sur place</h2><p style='margin:0'>Le clocher, les maisons serrées le long de l'eau et le rempart au-dessus des toits : tout est sur la carte.</p>", 'clair', 'font-size:12pt')
 + boite(108, 223, 90, 28, "<h2>Ajoutez-la</h2>" + flashcode('b1-n01', 'Braderie') + "<p style='margin:0'>Dans l'application, ouvrez votre carnet, touchez <b>Recevoir</b> et visez ce code.</p>", 'clair avecqr bas', 'font-size:12pt')
 + boite(12, 258, 90, 23, '<h2>À retenir</h2><p style="margin:0">' + P("d'Péitruss leeft am Gronn an d'Uelzecht") + "<small>Au Grund, la Pétrusse se jette dans l'Alzette.</small></p>", 'jaune avis')
 + boite(108, 258, 90, 23, f'<h2><span class="cr">✎</span> Pourquoi l\'abbé se plaint-il ?</h2><p class="lig" style="margin:0">{LB("Well")} <i></i></p>', 'exo'))

# 16 l'application
PHRASE = ph('naja, do sinn ech awer ganz anerer Meenung!')
pages.append(promo('b1-n01', 'pafendall_commun', 'Pas d\'accord ?<br>Écrivez-le.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'La voisine', svg('-16.5 -60 34 34', pp(DAME, 0, 0, 1)), '<p class="lb">' + ph("d'Awunner hunn sech majoritär géint de Projet ausgeschwat") + '</p>', 'Naja, do sinn ech awer ganz anerer <u>mee</u>',
    '<p>Le projet déplaît à votre voisine. Pas à vous :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Ajoutez votre meilleur argument.</li></ol>', 25, PHRASE,
    '<p>Un nouveau numéro chaque mois</p><p>famibelle.github.io/LuxKeyb</p>', pos='14% 100%'))
SOLUTIONS = 14

CSS_B1 = '''.treize .som{padding:.35mm 0}.treize .som>div{line-height:1.12}.treize .som strong{font-size:12.4pt;line-height:1.1}.treize .som div span{font-size:11pt;line-height:1.1;display:block}.treize .som>b{font-size:17pt;line-height:1.35}.ep{display:flex;gap:5mm;margin-bottom:4.6mm}.ep>b{font-family:Lora;font-size:30pt;line-height:.9;color:var(--acc);width:9mm;flex:none}.ep .lb{font-size:15.4pt;line-height:1.22;display:block}.ep small{display:block;font-size:12pt;line-height:1.2;color:#4A4234;margin-top:.8mm}.voc.un td{padding:.9mm 0}.voc.un b{display:block;line-height:1.15}.voc.un small{font-size:11pt;color:#4A4234;font-weight:400;display:block;line-height:1.15}.reg3{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}
.tri{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}.tri p{margin:0!important}.mais{padding:7mm 5mm 3mm;background:var(--or)}.mais>h2:first-child{background:#8A5A00!important}
.nn{display:inline-block;flex:none;width:6.4mm;height:6.4mm;line-height:6.2mm;text-align:center;background:var(--acc);color:#fff;font-size:11.4pt;font-weight:700}.moit{display:grid;grid-template-columns:1fr 1fr;gap:14mm}.moit p{display:flex;align-items:center;gap:3mm;min-height:14.4mm;margin:0 0 2.4mm;line-height:1.2;font-size:13.4pt}.moit .lb{flex:1}.moit u{flex:none;width:3mm;height:3mm;border-radius:50%;background:#1A1A1A;order:9}.moit div+div u{order:0}.moit div+div .nn{order:9}
.quatre.petit{gap:4mm 5mm}.quatre.petit>div{padding:3mm 5mm}.quatre.petit p{margin:0 0 1mm;font-size:14.4pt}.conj.b1{font-size:14pt}.conj.b1 th{font-size:15pt;padding:1.6mm 3mm;background:var(--acc)!important;color:#FFF8E6!important}.conj.b1 td{padding:1.7mm 3mm;color:#A3174A}.conj.b1 td:first-child{color:#4A4234}
.situ{display:grid;grid-template-columns:70mm 1fr;gap:8mm}.situ p{display:flex;gap:3mm;align-items:center;min-height:13.6mm;margin:0 0 2mm;line-height:1.2}.situ i{width:8mm;height:8mm;border:.4mm solid #4A4234;margin-left:auto;flex:none;background:#fff}
.duoav{display:grid;grid-template-columns:1fr 1fr;gap:8mm}.duoav p{margin:0!important}.legc{position:absolute;left:12mm;top:123mm;width:186mm;display:grid;grid-template-columns:repeat(5,auto);justify-content:space-between;font-size:10.8pt;line-height:1.2}.legc p{display:flex;gap:2mm;align-items:center;margin:0}.legc .rep{position:static;flex:none}.legc p b{display:block}.dat{display:block;margin:0 0 2.4mm!important;font-size:11.4pt;line-height:1.2}.dat b{display:block;font:700 18pt/1.05 Lora;color:var(--acc)}.recit h3{color:var(--acc);font-size:14pt;margin:0 0 .6mm}.recit p{font-size:13.6pt;line-height:1.33;margin-bottom:2.6mm}.glo .voc.un td{padding:.75mm 0}.kit h3{margin:1.6mm 0 1mm;font-size:13.4pt}.large{min-height:9.6mm!important;margin-bottom:1.6mm!important}.solp h3{color:var(--ptx2,#3A1A34)}.df .lb{color:#1A1A1A;font-weight:400}
.bul small,.avis small{display:block;font-weight:400;font-size:11pt;line-height:1.2;color:#4A4234;margin-top:.6mm}.lb{color:#A3174A}.avis p{margin-bottom:2.6mm;line-height:1.2}.avis .lb{font-size:13pt}.jaune.avis p{margin-bottom:1.6mm}.pour,.contre{padding:7mm 5mm 3mm}.pour{background:#E3F1EA}.contre{background:#FBE6E1}.b.pour>h2:first-child{background:#1F6B5A!important}.b.contre>h2:first-child{background:#A32A1C!important}.b.pour>h2:first-child,.b.contre>h2:first-child{all:unset;position:absolute;left:5mm;top:-4mm;font-weight:700;font-size:15pt;color:#FFF8E6;padding:1mm 5mm 1.2mm}
.src{font-size:10pt;color:#5A4B33;margin:0}.vb{background:#FFD96B;border-radius:0;color:#5A1030;padding:0 .7mm}.quatre{display:grid;grid-template-columns:1fr 1fr;gap:5mm}.quatre>div{background:var(--ton);padding:4mm 5mm}.quatre>div>b.lb{font-family:Lora;font-size:25pt;line-height:1;color:var(--acc)}.quatre>div>span{font-size:13pt;margin-left:3mm;color:#4A4234}.quatre p{font-size:15pt;line-height:1.3;margin:2.4mm 0 1.4mm}.quatre small{font-size:11.6pt;display:block;line-height:1.2;color:#4A4234}
.rem .q1{margin:0;line-height:1.2;font-size:12.6pt}.rem .lig{margin:0 0 1.6mm;min-height:7mm}.mel{color:#1A1A1A;white-space:nowrap}.inv{font-size:10.6pt;line-height:1.25;color:#4A4234;display:flex;align-items:center}.inv>div{transform:rotate(180deg)}
.ecou{display:flex;justify-content:center}.ecou svg{width:39mm;height:39mm}.ecou+.pt{font-size:11.4pt;line-height:1.2;margin:1.6mm 0 0}.num p{display:flex;align-items:center;gap:3mm;margin:0 0 1.5mm;font-size:13.4pt}.num i{width:7mm;height:7mm;border:.4mm solid #4A4234;flex:none;background:#fff}.tr{flex-wrap:wrap;margin-bottom:2.2mm;gap:1.4mm}.tr i{flex:0 0 32mm!important}.tr>b:first-child{color:var(--acc);font-family:Lora;font-size:15pt;margin-right:1mm}'''
SUITE = [('', ''), ('', ''), ('nei_breck_commun', 'Lire'), ('pafendall_commun', 'Discuter'), ('gelle_fra_commun', 'Répondre'), ('rout_breck_commun', 'Comprendre'), ('belval_commun', 'Relier'), ('pafendall_commun', 'Demander'), ('fouer_commun', 'Demander'), ('stad_commun', 'Lire'), ('stad_commun', 'Répondre'), ('nei_breck_commun', 'Écouter'), ('gelle_fra_commun', 'Écrire'), ('belval_commun', 'Jouer'), ('stad_commun', 'Collectionner'), ('', '')]
# le contrôle : tout ce qui est imprimé en luxembourgeois vient du LOD
for t in re.findall(r'<(?:b|p) class="lb"[^>]*>(.*?)</(?:b|p)>', ''.join(pages), re.S):
    assert nu(t) in SURS or not nu(t), f'pas dans le LOD : {nu(t)}'
import adultes; adultes.CSS += CSS_B1
ecrire(ICI, pages, 'Wuertschatz B1, n° 1', SUITE, 'b1')

# la page d'écoute, à publier avec le magazine à l'adresse ADRESSE
(ICI / 'ecoute.html').write_text('<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Wuertschatz B1, n° 1 : à l\'écoute</title><style>body{margin:0;font:18px/1.45 system-ui,sans-serif;background:#FFFDF7;color:#2A1A28}header{background:#4A2444;color:#FFF3E0;padding:28px 20px}h1{margin:0 0 6px;font:700 30px/1.15 Georgia,serif}header p,li p{margin:0}main{max-width:640px;margin:auto;padding:20px}ol{list-style:none;margin:0;padding:0}li{background:#F4E8F0;margin:0 0 14px;padding:16px}li b{font:700 22px Georgia,serif;color:#6B2A5E}audio{width:100%;margin:8px 0}summary{cursor:pointer;padding:8px 0;color:#6B2A5E;font-weight:600}.lb{color:#A3174A;font-weight:700}footer{font-size:15px;color:#5A4B55}</style></head><body><header><h1>À l\'écoute</h1><p>Wuertschatz B1, n° 1 : une rue sans voitures</p></header><main><p>Écoutez d\'abord sans lire, le magazine sous les yeux.</p><ol>'
 + ''.join(f'<li><b>{i}</b><audio controls preload="none" src="sons/{s}.m4a"></audio><details><summary>Voir le texte</summary><p class="lb" lang="lb">{ph(p)}</p><p>{f}</p></details></li>' for i, (p, _, _, f, s) in enumerate(SONS, 1))
 + '</ol><footer>Phrases et voix : Lëtzebuerger Online Dictionnaire, Zenter fir d\'Lëtzebuerger Sprooch (CC0).</footer></main></body></html>')
