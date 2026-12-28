#!/usr/bin/env python3
"""Numéro 1 du magazine pour adultes qui avancent (A2) : écrit index.html (16 pages A4).

    python3 magazine/a2-n01/construire.py && node magazine/pdf.js magazine/a2-n01 wuertschatz-a2-n01.pdf

Participes, auxiliaires, degrés, genres et sens viennent du dictionnaire ; les
solutions sortent des mêmes données que les exercices.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import jeux as G
pages = []

# 1 couverture
pages.append(couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en luxembourgeois', 'N° 1 · Décembre 2026 · Mensuel · Gratuit', 'Un week-end au vert', ['Raconter hier', 'Demander son chemin', "Un jeu de l'oie"], 'veianen_haut', 96,
    route(261) + sol(92, 278, 70) + bus(90, 218, 134)))

# 2 édito et sommaire
SOM = [(3, 'Une invitation', 'Proposer, accepter, refuser'), (4, 'Une scène, six répliques', 'Demander son chemin'), (6, 'La règle du numéro', 'Hunn ou sinn, pour parler du passé'), (7, 'À vous de raconter', "Le passé, en s'exerçant"), (8, 'Comparer', 'Plus grand, moins cher, le meilleur'),
       (9, "Le jeu de l'oie", 'Un week-end au vert'), (11, 'La météo', "Et ce qu'on fait quand il pleut"), (12, 'Lecture', 'Un week-end dans le Nord'), (14, 'Mots croisés et solutions', 'Onze mots du numéro'), (15, 'La carte du numéro', 'Safe, et le lac'), (16, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('veianen_haut', 'width:100%;height:100%;display:block', '60% 100%') + svg('0 0 70 297', pp(TOM, 32, 293, 1.1, inv=True, geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 66, '<div class="moien">Moien !</div><p class="gd">Vous savez commander un café et dire l\'heure. Mais le lundi, on vous demande : « Et ce week-end ? » Ce numéro vous donne de quoi répondre. Léa et Tom partent deux jours dans le nord du pays. Partez avec eux.</p>')
 + boite(76, 69, 122, 155, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 108, "<h2>Vous saurez</h2><ul><li>inviter quelqu'un, et répondre</li><li>demander votre chemin</li><li>raconter ce que vous avez fait</li><li>comparer deux choses</li><li>parler de la météo</li><li>dire pourquoi</li></ul>", 'clair')
 + boite(10, 132, 52, 98, '<h2>Mode d\'emploi</h2><p><b class="lb">En rouge</b>, le luxembourgeois. Lisez-le à voix haute.</p><p>Essayez de comprendre avant de regarder la traduction.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Solutions page 14.</p><p>Un mot à chercher : <b>lod.lu</b></p>', 'clair')
 + mentions(227, 52, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 l'invitation
lod('hues de keng Loscht, mat mir an d\'Stad ze goen?'); lod('dat ass eng super Iddi'); lod('mir treffen eis ëm aacht Auer owes')
SMS = [('g', "Moien Tom! Hues du Loscht, de Weekend mat mir an d'Éislek ze fueren?", 'Salut Tom ! Tu as envie de venir ce week-end dans le Nord avec moi ?'), ('d', 'Dat ass eng super Iddi! Wéini?', 'Super idée ! Quand ?'),
       ('g', 'Samschdeg. Mir treffen eis ëm aacht Auer op der Gare.', 'Samedi. On se retrouve à huit heures à la gare.'), ('d', "A wéi gëtt d'Wieder?", 'Et quel temps fera-t-il ?'),
       ('g', "Hoffentlech schéngt d'Sonn!", "Avec un peu de chance, il y aura du soleil !"), ('d', 'Ech huelen awer e Prabbeli mat.', 'Je prends quand même un parapluie.')]
pages.append(rub('Une invitation', 'Hues du Loscht?', "Littéralement : « As-tu envie ? » C'est la façon la plus simple d'inviter quelqu'un.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{a}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 190, 90, 90, '<h2>Accepter, refuser</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td></tr><tr><td style="border:0;padding:0 0 1mm;color:#33475C;font-weight:400">{b}</td></tr>' for a, b in [('Jo, gär!', 'Oui, volontiers !'), ('Gutt Iddi!', 'Bonne idée !'), ('Et deet mir leed, ech kann net.', 'Je suis désolé, je ne peux pas.'), ('Leider hunn ech keng Zäit.', "Malheureusement, je n'ai pas le temps.")]) + '</table>', 'clair')
 + boite(108, 190, 90, 90, '<h2><span class="cr">✎</span> Répondez</h2><p class="lb">Hues du Loscht, muer an de Kino ze goen?</p><p>Une fois oui, une fois non :</p><p class="lig"><i></i></p><p class="lig"><i></i></p><p>Et invitez à votre tour :</p><p class="lig"><b class="lb">Hues du Loscht,</b> <i></i></p>', 'exo'))

# 4-5 demander son chemin
lod('entschëllegt, Monsieur, kéint Dir mir soen, wéi vill Auer et ass?'); lod('fuer nach e Stéck riichtaus an dann op der nächster Kräizung no riets!')
PAN = [('g', "Entschëllegt, kéint Dir mir soen, wou d'Schlass ass?", "Excusez-moi, pourriez-vous me dire où est le château ?"), ('d', "Jo, gär. Gitt riichtaus<br>bis bei d'Kräizung.", "Oui, volontiers. Allez tout droit jusqu'au carrefour."),
       ('g', 'An dann?', 'Et ensuite ?'), ('d', "Dann no lénks, laanscht d'Kierch.", "Ensuite à gauche, le long de l'église."), ('g', 'Ass et wäit?', "C'est loin ?"), ('d', 'Nee, zéng Minutten zu Fouss. E\u00a0schéine Weekend!', 'Non, dix minutes à pied. Bon week-end !')]
case = lambda i: pan(i + 1, *PAN[i], 'veianen_commun', pp(LEA, 20, 58, .86) + pp(DAME, 62 if i in (1, 3) else 70, 58, .84, inv=True, geste='montrer' if i in (1, 3) else 'bas'), '88% 100%', {1: (52.8, 54.5), 3: (52.8, 54.5), 5: (60.8, 54.5)}.get(i))
pages.append(rub('Une scène, six répliques', 'Demander son chemin', 'Léa est à Vianden, <b class="lb">Veianen</b> en luxembourgeois. Elle cherche le château.', h=52) + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
# le plan : une rue, trois carrefours, un lieu à chaque bout
LIEUX = {(1, 'riets'): ("d'Kierch", 'eglise'), (1, 'lénks'): ('de Camping', 'tente'), (2, 'riets'): ('de Restaurant', 'restaurant'), (2, 'lénks'): ("d'Schoul", 'ecole'), (3, 'riets'): ('de Séi', 'lac'), (3, 'lénks'): ('den Hotel', 'lit')}
ORD = {1: 'éischter', 2: 'zweeter', 3: 'drëtter'}
ITI = [(2, 'riets'), (1, 'lénks'), (3, 'riets')]
def plan():
    o = f'<rect width="90" height="96" rx="3" fill="#6FA84A"/><path d="M45 0V96M0 76H90M0 47H90M0 18H90" stroke="{TRANCHE}" stroke-width="9"/><path d="M45 0V96M0 76H90M0 47H90M0 18H90" stroke="#F6EAD0" stroke-width="7.4"/><circle cx="45" cy="91" r="3.4" fill="{ROUGE}"/><path d="M45 86V80M42.6 82.4L45 79.6L47.4 82.4" stroke="{ROUGE}" stroke-width="1.4" fill="none"/>'
    for (n, d), (t, i) in LIEUX.items():
        x, y = (72 if d == 'riets' else 18), 76 - 29 * (n - 1)
        o += piece(i, x, y - 10, 11, '#E9C48A') + f'<text x="{x}" y="{y+1.4}" text-anchor="middle" font-size="4.4" font-weight="700" fill="{CORAIL}">{t}</text>'
    return svg('0 0 90 96', o, 'width:90mm;height:96mm')
iti = lambda n, d: f'Gitt riichtaus. Op der {ORD[n]} Kräizung gitt Dir no {d}.'
pages.append('<i data-titre="Demander son chemin, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 90, 96, plan()) + boite(108, 126, 90, 96, '<h2><span class="cr">✎</span> Où arrivez-vous ?</h2><p>Un autre village. Partez du point rouge.</p>' + ''.join(f'<p class="lb" style="margin-bottom:0">{i}. {iti(*x)}</p><p class="lig"><i></i></p>' for i, x in enumerate(ITI, 1)), 'exo')
 + boite(12, 230, 90, 50, '<h2>Les mots du chemin</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in [('riichtaus', 'tout droit'), ('no lénks', 'à gauche'), ('no riets', 'à droite')]) + '</table>', 'jaune')
 + boite(108, 230, 90, 50, "<h2><span class='cr'>✎</span> Et l'hôtel ?</h2><p>Expliquez le chemin à Léa.</p><p class='lig'><i></i></p><p class='lig'><i></i></p>", 'exo'))

# 6 la règle : hunn ou sinn
def verbe(k):
    v = IDENT[k]['v']; return v['inf'], v['pp'].split(' / ')[0], v['aux']
HU = [('DRENKEN1', 'boire'), ('IESSEN3', 'manger'), ('GESINN1', 'voir'), ('SCHLOFEN1', 'dormir'), ('MAACHEN1', 'faire'), ('KAFEN1', 'acheter')]
SI = [('GOEN1', 'aller'), ('FUEREN1', 'rouler, partir'), ('KOMMEN1', 'venir'), ('UKOMMEN1', 'arriver'), ('OPSTOEN2', 'se lever'), ('BLEIWEN1', 'rester')]
assert all(verbe(k)[2] == 'hunn' for k, _ in HU) and all(verbe(k)[2] == 'sinn' for k, _ in SI)
tab = lambda l: '<table class="ptc">' + ''.join(f'<tr><td>{verbe(k)[0]}</td><td>{verbe(k)[1]}</td><td>{f}</td></tr>' for k, f in l) + '</table>'
def ex(p, gras, fr, cls):
    p = lod(p); p = p[0].upper() + p[1:] + '.'
    for g in gras: assert g in p, (g, p); p = p.replace(g, f'<b>{g}</b>', 1)
    return f'<div class="ex {cls}"><p>{p}</p><span>{fr}</span></div>'
pages.append(rub('La règle du numéro', 'Hunn ou sinn ?', "Pour parler d'hier, il faut deux morceaux : un petit verbe au début, et le participe <b>tout au bout</b>.")
 + boite(12, 62, 186, 68, ex('mir hunn op enger Terrass en Espresso gedronk', ['hunn', 'gedronk'], 'Nous avons bu un espresso en terrasse.', 'non') + ex('mir sinn nomëttes an eisem Hotel ukomm', ['sinn', 'ukomm'], "Nous sommes arrivés l'après-midi à notre hôtel.", 'oui')
         + ex('ech hunn en Éil an der Baach gesinn', ['hunn', 'gesinn'], "J'ai vu une anguille dans le ruisseau.", 'non') + ex('ech sinn nach ni mat der Metro gefuer', ['sinn', 'gefuer'], "Je n'ai encore jamais pris le métro.", 'oui'), 'exs')
 + boite(12, 138, 90, 84, '<h2>Avec <b class="lb">hunn</b> : la plupart</h2>' + tab(HU), 'clair') + boite(108, 138, 90, 84, '<h2>Avec <b class="lb">sinn</b> : on se déplace</h2>' + tab(SI), 'jaune')
 + boite(12, 230, 90, 50, "<h2>Le repère</h2><p>On bouge, on arrive, on se lève : <b class='lb'>sinn</b>. Pour presque tout le reste : <b class='lb'>hunn</b>. Une surprise à retenir : <b class='lb'>bleiwen</b>, rester, prend aussi <b class='lb'>sinn</b>.</p>", 'clair')
 + boite(108, 230, 90, 50, "<h2>Deux raccourcis</h2><p>Pour être et avoir, on dit plutôt :</p><p class='ph2'>ech war · ech hat</p><p>« j'étais », « j'avais ».</p>", 'jaune'))

# 7 exercices
PRES = {k: [re.sub(r'\s*\(.*?\)', '', f) for f in IDENT[k]['v']['pres'].split('|')] for k in ('HUNN1', 'SINN1')}
def passe(suj, p, k, reste):
    inf, part, aux = verbe(k); f = PRES['HUNN1' if aux == 'hunn' else 'SINN1'][p]
    if f in ('hunn', 'sinn') and reste[0].lower() not in GARDE: f = f[:2]
    return suj, f, reste, part
TR = [('Ech drénken e Kaffi.', 'Je bois un café.', passe('Ech', 0, 'DRENKEN1', 'e Kaffi')), ('Mir fueren op Veianen.', 'Nous allons à Vianden.', passe('Mir', 3, 'FUEREN1', 'op Veianen')), ('Du ëss eng Zopp.', 'Tu manges une soupe.', passe('Du', 1, 'IESSEN3', 'eng Zopp')), ('Hie geet an de Bësch.', 'Il va dans la forêt.', passe('Hien', 2, 'GOEN1', 'an de Bësch')),
      ('Mir gesinn e Réi.', 'Nous voyons un chevreuil.', passe('Mir', 3, 'GESINN1', 'e Réi')), ('Ech schlofen am Hotel.', "Je dors à l'hôtel.", passe('Ech', 0, 'SCHLOFEN1', 'am Hotel')), ('Si bleiwen doheem.', 'Ils restent à la maison.', passe('Si', 5, 'BLEIWEN1', 'doheem')), ('Dir kaaft Äppel.', 'Vous achetez des pommes.', passe('Dir', 4, 'KAFEN1', 'Äppel'))]
pages.append(rub('À vous de raconter', "Aujourd'hui, puis hier", 'Mettez chaque phrase au passé. Les participes sont tous à la page 6.')
 + boite(12, 58, 186, 151, '<h2><span class="cr">✎</span> Complétez</h2>' + ''.join(f'<p style="margin:0 0 .6mm">{i}. <b>{a}</b> <small>{f}</small></p><p class="lig" style="margin-bottom:2.8mm;min-height:7.6mm"><b class="lb">Gëschter</b> <i></i> <b class="lb">{s if s != "Si" else "si"}</b> </p>'.replace(f'<b class="lb">{s if s != "Si" else "si"}</b> ', f'<b class="lb">{s.lower() if s != "Dir" else s} {r}</b> <i></i><b class="lb">.</b>') for i, (a, f, (s, x, r, pt)) in enumerate(TR, 1)), 'exo')
 + boite(12, 215, 78, 65, "<h2>Pourquoi cet ordre ?</h2><p>Dans une phrase simple, le verbe garde la deuxième place. Si elle commence par <b class='lb'>gëschter</b>, hier, le sujet passe derrière :</p><p class='lb'>Gëschter hunn ech gutt geschlof.</p>", 'jaune')
 + boite(96, 215, 102, 65, "<h2><span class='cr'>✎</span> Et vous, hier ?</h2><p class='lig'><b class='lb'>Gëschter hunn ech</b> <i></i></p><p class='lig'><b class='lb'>Gëschter sinn ech</b> <i></i></p><p class='lig'><b class='lb'>Gëschter war ech</b> <i></i></p>", 'exo'))

# 8 comparer
def adj(w):
    for k, v in IDENT.items():
        if re.sub(r'\d+$', '', k).lower() == w.replace('ë', 'e').replace('é', 'e').replace('ä', 'a') and v.get('a') and v['a']['c'].split()[-1] in (w, 'besser'): return v['a']['c'], v['a']['s'].split(' / ')[0]
    raise KeyError(w)
ADJ = [('grouss', 'grand'), ('laang', 'long'), ('kuerz', 'court'), ('waarm', 'chaud'), ('kal', 'froid'), ('deier', 'cher'), ('bëlleg', 'bon marché'), ('gutt', 'bon')]
CP = [('Wee 1 ass', 'kuerz', 0, 'ewéi Wee 2.'), ('Wee 3 ass', 'laang', 1, ''), ('Den Hotel ass', 'deier', 0, 'ewéi de Camping.'), ('De Camping ass', 'bëlleg', 0, "ewéi den Hotel.")]
pages.append(rub('Comparer', 'Plus grand, moins cher', 'Une seule recette : <b class="lb">méi</b> devant le mot, <b class="lb">ewéi</b> derrière. Une exception à retenir : <b class="lb">gutt</b>, <b class="lb">besser</b>.')
 + boite(12, 64, 186, 34, ex("du kanns méi séier lafen ewéi ech", ['méi séier', 'ewéi'], 'Tu peux courir plus vite que moi.', 'non') + ex('Äerdbiersglace schmaacht mir am beschten', ['am beschten'], "C'est la glace à la fraise que je préfère.", 'oui'), 'exs')
 + boite(12, 102, 186, 108, '<table class="conj"><tr><th></th><th>&nbsp;<span>de base</span></th><th>méi…<span>plus…</span></th><th>am …sten<span>le plus…</span></th></tr>' + ''.join(f'<tr><td>{f}</td><td>{w}</td><td>{adj(w)[0]}</td><td>{adj(w)[1]}</td></tr>' for w, f in ADJ) + '</table>', '', 'line-height:1.1')
 + boite(12, 214, 70, 66, '<h2>À vous de voir</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in [('Wee 1', '5 km'), ('Wee 2', '9 km'), ('Wee 3', '14 km'), ('Hotel', '120 € la nuit'), ('Camping', '30 € la nuit')]) + '</table>', 'clair')
 + boite(88, 214, 110, 66, '<h2><span class="cr">✎</span> Complétez</h2>' + ''.join(f'<p class="lig"><b class="lb">{a}</b> <i></i>{f" <b class=lb>{z}</b>" if z else ""} <small>({w})</small></p>' for a, w, _, z in CP), 'exo'))

# 9-10
CARTES = [('foret', 'Bësch', 'la forêt', 'Mir sinn an de Bësch gaangen.'), ('lac', 'Séi', 'le lac', 'Mir sinn ëm de Séi gaangen.'), ('chevreuil', 'Réi', 'le chevreuil', 'Ech hunn e Réi gesinn.'), ('soleil', 'Sonn', 'le soleil', "Haut schéngt d'Sonn."), ('pluie', 'Reen', 'la pluie', 'Et huet de ganzen Dag gereent.'), ('flocon', 'Schnéi', 'la neige', 'An der Nuecht huet et geschneit.'),
          ('valise', 'Wallis', 'la valise', 'Ech hu meng Wallis gepak.'), ('cle', 'Schlëssel', 'la clé', 'Ech hunn de Schlëssel fonnt.'), ('chaussure', 'Schong', 'la chaussure', 'Ech hunn nei Schong kaaft.'), ('eglise', 'Kierch', "l'église", 'Mir treffen eis virun der Kierch.'), ('telephone', 'Handy', 'le portable', 'Ech hu mäin Handy vergiess.'), ('photo', 'Foto', 'la photo', 'Ech hunn eng Foto gemaach.')]
PHR = [('solle mer an de Bësch fuere fir ze joggen?', 'On va en forêt faire un jogging ?'), ('de Séi läit ënner enger dënner Schicht Äis', 'Le lac est sous une fine couche de glace.'), ("d'Kanner hunn um Bëschwee e Réi erbléckst", 'Les enfants ont aperçu un chevreuil sur le chemin forestier.'), ("zéi de Store e bëssen erof, d'Sonn blent mech!", "Baisse un peu le store, le soleil m'éblouit !"), ("nom ville Reen ass d'Baach ellen dréif", 'Après toute cette pluie, le ruisseau est bien trouble.'), ('do deng Händschen un, fir am Schnéi ze spillen!', 'Mets tes gants pour jouer dans la neige !'), ('hues de deng Wallis scho gepaakt?', 'As-tu déjà fait ta valise ?'), ("maach d'Dier nëmme bäi, ech hu kee Schlëssel", "Ferme juste la porte sans claquer, je n'ai pas de clé."), ('looss deng knaschteg Schong am Gank stoen!', 'Laisse tes chaussures sales dans le couloir !'), ('hanner der Kierch stinn dräi grouss Bichen', "Trois grands hêtres se trouvent derrière l'église."), ('mäin Handy vibréiert, ier e schellt', 'Mon portable vibre avant de sonner.'), ("pass op, datt s de d'Foto net knécks!", 'Attention à ne pas plier la photo !')]
pages += G.oie('un week-end au vert', [(w, re.sub(r"^(?:l'|les |le |la )", '', f), d, *PHR[i]) for i, (d, w, f, _) in enumerate(CARTES)], [('mir huele muer um 10 Auer de Bus, averstanen?', 'Nous prendrons le bus demain à dix heures, d\'accord ?'), ('wéi soll d\'Wieder Enn der Woch ginn?', 'Quel temps va-t-il faire en fin de semaine ?'), ('et reent, déi däi Blouson mat der Kaputz un!', 'Il pleut, mets ton blouson à capuche !'), ('géi méi séier, soss verpass de den Zuch!', 'Marche plus vite, sinon tu vas rater le train !'), ('mir hunn de Weekend bei Frënn verbruecht', 'Nous avons passé le week-end chez des amis.'), ('d\'Kanner sinn an engem Paddelboot eraus op de Séi gefuer', 'Les enfants sont sortis sur le lac en canoë.')], ['Un raccourci dans les bois !', 'Le GPS vous fait tourner en rond.', "Quelqu'un vous prend en voiture.", 'Il pleut : on attend sous un arbre.'], 'mellerdall_commun')

# 11 la météo
def ic(k, t='22mm'):
    n = f'<path d="M-30 16a14 14 0 0 1 3-28 21 21 0 0 1 39-7 17 17 0 0 1 21 14 11 11 0 0 1-2 21Z" fill="{GRIS}"/>'
    v = ''.join(f'<path d="M-34 {y}H{x}Q{x+13} {y} {x+12} {y-10}Q{x+8} {y-19} {x-3} {y-13}" fill="none" stroke="{TRAIT}" stroke-width="5.5" stroke-linecap="round"/>' for y, x in ((-4, 14), (18, 22)))
    return svg('-52 -52 104 104', {'nuage': n, 'vent': v}.get(k) or m(k, 0, 0, 84, {'soleil': '#E58A00', 'pluie': '#00739F'}.get(k, NUIT), bord=False), f'width:{t};height:{t};margin:0 auto')
CIELS = dict(soleil=('soleil', '#F7B21A', '#7FD6E8', '#E9F7E4'), nuage=('nuage', '#F4F1E6', '#8FB3C4', '#D8E4E4'), pluie=('pluie', '#DCEBF2', '#5C8CA6', '#B9D2D8'), vent=('vent', '#FFFCF2', '#6FBFD6', '#CFEAE4'), orage=('orage', '#FBD34B', '#3E4A72', '#8C8FB0'), flocon=('flocon', '#FFFFFF', '#7FA3CC', '#DDE9F4'))
MET = [('soleil', "D'Sonn schéngt.", 'Le soleil brille.'), ('nuage', 'Et ass bedeckt.', 'Le ciel est couvert.'), ('pluie', 'Et reent.', 'Il pleut.'), ('vent', 'De Wand bléist.', 'Le vent souffle.'), ('orage', 'Et donnert.', 'Il y a du tonnerre.'), ('flocon', 'Et schneit.', 'Il neige.')]
SEM = [('Méindeg', 'pluie', 9), ('Dënschdeg', 'vent', 11), ('Mëttwoch', 'soleil', 19), ('Donneschdeg', 'nuage', 13), ('Freideg', 'flocon', 0)]
QM = [('Huelt e Prabbeli mat!', lambda j: j[1] == 'pluie'), ('Et ass am wäermsten.', lambda j: j[2] == max(s[2] for s in SEM)), ('De Wand bléist.', lambda j: j[1] == 'vent'), ('Et ass kal, an et schneit.', lambda j: j[1] == 'flocon')]
REP = [[j[0] for j in SEM if f(j)] for _, f in QM]; assert all(len(r) == 1 for r in REP)
pages.append(rub('La météo', "Wéi gëtt d'Wieder?", '« Quel temps fera-t-il ? » Le sujet idéal pour engager la conversation.')
 + boite(12, 58, 186, 84, ''.join(f'<div>{ciel(*CIELS[k])}<b>{a}</b><span>{b}</span></div>' for k, a, b in MET), 'met')
 + boite(12, 150, 186, 82, '<h2><span class="cr">✎</span> Quel jour est-ce ?</h2><div class="sem">' + ''.join(f'<div>{ic(k, "15mm")}<b>{j}</b><span>{t} °C</span></div>' for j, k, t in SEM) + '</div><div class="reg">' + ''.join(f'<p class="lig"><b class="lb">{i}. {q}</b> <i></i></p>' for i, (q, _) in enumerate(QM, 1)) + '</div>', 'exo')
 + boite(12, 240, 186, 40, "<h2>Et vous, que faites-vous quand il pleut ?</h2><p><b class='lb'>Wann et reent, bleiwen ech doheem. Wann d'Sonn schéngt, ginn ech eraus.</b></p><p>« Quand il pleut, je reste à la maison. Quand le soleil brille, je sors. »</p>", 'jaune'))

# 12-13 lecture
TXT = ["Leschte Samschdeg sinn ech ëm siwen Auer opgestanen. D'Sonn huet geschéngt. Ech hu séier e Kaffi gedronk.", "Den Tom huet op der Gare gewaart. Mir si mam Zuch an da mam Bus op Veianen gefuer.", "Do hu mir d'Schlass besicht. Et läit uewen um Bierg, an d'Aussiicht ass wonnerschéin.",
       "Mëttes hu mir am Bësch e Picknick gemaach. Op eemol huet den Tom geruff: „Kuck do, e Réi!“ Ech wollt eng Foto maachen, mee d'Réi war méi séier.", "Nomëttes huet et gereent. Mir haten nëmmen ee Prabbeli fir zwee, an hu vill gelaacht.", "Owes ware mir midd, awer glécklech. Mir hunn an engem klengen Hotel geschlof."]
GLO = [('opgestanen', 'levé'), ('séier', 'vite'), ('gewaart', 'attendu'), ('besicht', 'visité'), ('uewen', 'en haut'), ("d'Aussiicht", 'la vue'), ('wonnerschéin', 'magnifique'), ('op eemol', 'tout à coup'), ('geruff', 'crié'), ('nëmmen', 'seulement'), ('gelaacht', 'ri'), ('glécklech', 'heureux')]
QR = [('Wéini ass d\'Léa opgestanen?', 'ëm siwen Auer'), ('Wou ass d\'Schlass?', 'zu Veianen, uewen um Bierg'), ('Wat hu si am Bësch gesinn?', 'e Réi'), ("Wéi war d'Wieder nomëttes?", 'et huet gereent'), ('Wou hu si geschlof?', 'an engem klengen Hotel')]
pluie = ''.join(f'<path d="M{(k * 37) % 186} {(k * 23) % 70}l-1.6 6" stroke="#EAF6FC" stroke-width=".9" stroke-linecap="round" opacity=".8"/>' for k in range(60))
pages.append(rub('Lecture', 'E Weekend am Éislek', h=109, corps=pp(LEA, 80, 91, .95) + pp(TOM, 130, 91, .95, inv=True), pos='50% 30%') + boite(12, 118, 118, 164, ''.join(f'<p style="font-size:16pt;line-height:1.4;margin-bottom:3.2mm">{t}</p>' for t in TXT), 'lect')
 + boite(136, 122, 62, 148, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:12.4pt">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(92, corps=pluie + piece('chevreuil', 146, 52, 30, '#E8A05A'), pos='50% 60%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez en quelques mots</h2>' + ''.join(f'<p class="lig"><b class="lb">{i}. {q}</b> <i></i></p>' for i, (q, _) in enumerate(QR, 1)) + "<p class='pt'>Wéini : quand. Wou : où. Wat : quoi. Wéi : comment.</p>", 'exo')
 + boite(12, 194, 110, 86, '<h2><span class="cr">✎</span> Mäi Weekend</h2><p>Racontez le vôtre. Quatre phrases suffisent.</p>' + ''.join(f'<p class="lig"><b class="lb">{a}</b> <i></i></p>' for a in ['Samschdeg sinn ech', 'Mëttes hunn ech', 'Nomëttes hunn ech', 'Owes war ech']), 'exo')
 + boite(130, 194, 68, 86, "<h2>Le saviez-vous ?</h2><p><b class='lb'>D'Éislek</b>, c'est le nord du pays, ses collines et ses forêts. Le point le plus haut du Luxembourg s'y trouve : le <b>Kneiff, 560 mètres</b>.</p><p>Et en train comme en bus, le trajet est gratuit, sauf en première classe.</p>", 'jaune'))

# 14 mots croisés
DEF = dict(BËSCH='On y trouve beaucoup d\'arbres', RÉI='Tom en a vu un', REEN='Elle tombe des nuages', SONN='Elle brille', WALLIS='On la remplit avant de partir', KIERCH='Son clocher se voit de loin', FOTO='Un souvenir en image', SCHLASS='Celui de Vianden domine la ville', WIEDER='Il est beau, ou mauvais', BIERG='On y monte à pied', HOTEL='On y passe la nuit')
GX, PX_, LX, HX = croise(DEF)
num = numeros(PX_); assert len(PX_) == len(DEF)
WL = [('Ech huelen e Prabbeli.', 'Et reent.', 'Ech huelen e Prabbeli, well et reent.'), ('Ech gi schlofen.', 'Ech si midd.', 'Ech gi schlofen, well ech midd sinn.'), ('Mir bleiwen doheem.', 'Et ass kal.', 'Mir bleiwen doheem, well et kal ass.'), ('Ech si frou.', "D'Sonn schéngt.", "Ech si frou, well d'Sonn schéngt.")]
def rep(t): s, f, r, pt = t; return f'Gëschter <b>{f}</b> {s if s == "Dir" else s.lower()} {r} <b>{pt}</b>'
def phr(t):          # après « gëschter », le verbe précède le pronom : la règle du n s'applique devant lui
    s, f, r, pt = t
    if f in ('hunn', 'sinn', 'hu', 'si'): f = {'hu': 'hunn', 'si': 'sinn'}.get(f, f); f = f if s[0].lower() in GARDE else f[:2]
    return rep(((('hie' if s == 'Hien' and r[0].lower() not in GARDE else s)), f, r, pt))
sol = S('Page 5', num_l(LIEUX[x][0] for x in ITI) + f"<br>L'hôtel : {iti(3, 'lénks')}") + S('Page 7', '<br>'.join(f'{i}. {phr(t)}' for i, (_, _, t) in enumerate(TR, 1))) + S('Page 8', num_l(adj(w)[k] for _, w, k, _ in CP)) + S('Page 11', num_l(r[0] for r in REP))
EC = min(9.6, 94 / LX, 84 / HX)
pages.append(rub('Mots croisés', 'Onze mots du numéro', 'Sans article, et avec les accents : <b class="lb">é</b>, <b class="lb">ë</b> et <b class="lb">e</b> sont trois lettres différentes.')
 + boite(12, 60, 100, 97, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 46, '<h2>Horizontalement</h2>' + definitions(DEF, PX_, num, 'h'), 'clair df dfp') + boite(118, 115, 80, 42, '<h2>Verticalement</h2>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp')
 + boite(12, 168, 186, 113, '<h2>Les solutions</h2><div class="solp"><div>' + sol + '</div><div>' + S('Page 13', num_l(b for _, b in QR)) + S('Page 15', '<br>'.join(f'{i}. {z}' for i, (_, _, z) in enumerate(WL, 1)))
  + '<h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:62mm;height:{62*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 15 dire pourquoi
VE = lambda p, v, f: (lod(p), f'<p style="font-size:16pt;margin:0"><b>{(p[0].upper()+p[1:])[:-len(v)]}<span class="vb">{v}</span></b></p><p style="color:#33475C;margin-bottom:3.4mm">{f}</p>')[1]
lod("d'Waasser am Séi ass kristallkloer")
carte_du_numero('Safe', 'coffre-fort', 'crossword', {3: 1})
pages.append(rub('La carte du numéro', 'Safe, et le lac', h=96, pos='50% 30%')
 + carte_lue('safe', 138, 36, 46, ('force', 'scene', 'nature', 'jeu', 'etoiles'))
 + legende(107, [('Le nombre : 4', 'Ses quatre lettres.'), ('La scène', 'Le lac, le soir.'), ('Nom masculin', '<b class="lb">de Safe</b>'), ('Le jeu', 'Kräizwuert, Difficile.'), ('Trois étoiles', 'Rare.')], '10.4pt')
 + boite(12, 127, 122, 62, """<h2>Derrière la carte, un vrai lieu</h2><p>Avant, il n'y avait pas de lac ici, seulement une rivière : la Sûre. Dans les années 1950, l'État construit un barrage près d'<b style="white-space:nowrap">Esch-sur-Sûre</b>, <b class="lb" style="white-space:nowrap">Esch-Sauer</b>. L'eau monte, et la vallée devient un lac.</p><p style="margin:0">Il donne de l'eau potable et de l'électricité. L'été, on s'y baigne et on y fait du kayak, mais pas tout près du barrage. <b>À voir sur place :</b> les collines couvertes d'arbres, comme sur la carte.</p>""", 'clair', 'font-size:12.2pt')
 + boite(140, 127, 58, 62, '<h2>Trois chiffres</h2>' + reperes_lieu([('380 ha', 'La surface du lac.'), ('70 %', 'Environ sept habitants sur dix boivent son eau.'), ('136 km', 'La longueur de la Sûre au Luxembourg.')], 'var(--acc)'), 'jaune')
 + boite(12, 197, 98, 30, '<h2>À retenir</h2><p style="margin:0 0 1mm"><b class="lb">D\'Waasser am Séi ass kristallkloer.</b> L\'eau du lac est claire comme du cristal.</p><p style="margin:0">Avec <b class="lb">well</b>, <b class="lb">wann</b> et <b class="lb">datt</b>, le verbe part au bout.</p>', 'jaune', 'font-size:11.6pt;line-height:1.25')
 + boite(116, 197, 82, 30, "<h2>Ajoutez-la</h2>" + flashcode('a2-n01', 'Safe') + "<p style='margin:0'>Dans votre carnet, touchez <b>Recevoir</b> et visez ce code.</p>", 'clair avecqr bas', 'font-size:12pt')
 + boite(12, 235, 186, 47, '<h2><span class="cr">✎</span> Faites-en une seule phrase, avec <b class="lb">well</b></h2><div class="duo2" style="row-gap:0">' + ''.join(f'<div><p style="margin:0">{i}. <b class="lb">{a} {b}</b></p><p class="lig" style="margin:0"><i></i></p></div>' for i, (a, b, _) in enumerate(WL, 1)) + '</div><p class="lig" style="margin:0"><b class="lb">Ech brauch e Safe, well</b> <i></i></p>', 'exo'))

# 16 l'application
PHRASE = 'Dat ass eng super Iddi! Mir treffen eis ëm aacht Auer op der Gare'; assert all(z in ' '.join(b for _, b, _ in SMS) for z in ('Dat ass eng super Iddi!', 'Mir treffen eis ëm aacht Auer op der Gare'))
pages.append(promo('a2-n01', 'veianen_haut', 'Vous savez le dire ?<br>Écrivez-le.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Léa', svg('-16.5 -60 34 34', pp(LEA, 0, 0, 1)), '<p class="lb">Hues du Loscht, de Weekend mat mir an d\'Éislek ze fueren?</p>', 'Dat ass eng super Iddi! Mir <u>tref</u>',
    '<p>Léa vous invite. Répondez-lui :</p><p><b class="lb">' + PHRASE + '.</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Recommencez avec votre réponse.</li></ol>', 35, PHRASE,
    '<p><b>Le mois prochain :</b> Beim Dokter</p><p>famibelle.github.io/LuxKeyb</p>'))

SUITE = [('', ''), ('', ''), ('nei_breck_commun', 'Inviter'), ('veianen_commun', 'Lire'), ('', "S'orienter"), ('ourdall_commun', 'Comprendre'), ('mellerdall_commun', 'Écrire'), ('fouer_commun', 'Comparer'), ('', 'Jouer'), ('', 'Réviser'),
         ('rout_breck_commun', 'Parler'), ('veianen_peu_commun', 'Lire'), ('ourdall_commun', 'Écrire'), ('felsmillen_commun', 'Jouer'), ('esch_sauer_commun', 'Expliquer'), ('veianen_commun', '')]
ecrire(ICI, pages, 'Wuertschatz A2, n° 1', SUITE, 'a2')
