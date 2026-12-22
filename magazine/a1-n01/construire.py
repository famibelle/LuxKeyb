#!/usr/bin/env python3
"""Numéro 1 du magazine pour adultes débutants (A1) : écrit index.html (16 pages A4).

    python3 magazine/a1-n01/construire.py && node magazine/pdf.js magazine/a1-n01 wuertschatz-a1-n01.pdf

Conjugaisons, genres et sens viennent du dictionnaire ; les solutions sortent
des mêmes données que les exercices.
"""
import sys, json, re, random, math
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
pages = []
# 1 couverture
pages.append(couverture(('#0E5C73', '#FFF6E0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en luxembourgeois', 'N° 1 · Mensuel · Gratuit', 'Un samedi en ville', ['À la boulangerie', 'Le n qui disparaît', 'Douze cartes à découper'], 'stad_haut', 0,
    sol(98, 286, 70) + tram(98, 220, 142)))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Se saluer, se présenter'), (4, 'Une scène, six répliques', 'À la boulangerie'), (6, 'La règle du numéro', 'Le n qui disparaît'), (7, 'Quatre verbes pour tout dire', 'Être, avoir, aller, prendre'), (8, 'Les nombres', 'Compter et payer'),
       (9, 'Douze cartes à découper', 'Pour réviser partout'), (11, "L'heure et les jours", 'Prendre rendez-vous'), (12, 'Votre première lecture', 'Le samedi de Léa'), (14, 'Mots croisés et solutions', 'Dix mots du numéro'), (15, 'La carte du numéro', 'Hummer, le marteau'), (16, 'Notre application', 'Le défi du mois')]
pages.append('<div class="colonne">' + decor('stad_haut', 'width:100%;height:100%;display:block', '60% 100%') + svg('0 0 70 297', pp(LEA, 40, 277, 1.2, geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, '<div class="moien">Moien !</div><p class="gd">Vous vivez au Luxembourg, vous y travaillez, ou vous aimez quelqu\'un qui y a grandi. Vous connaissez trois mots, et vous aimeriez en dire plus. Ce magazine part de là : un samedi ordinaire, et les phrases qui vont avec.</p>')
 + boite(76, 66, 122, 158, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>saluer et vous présenter</li><li>commander un café et payer</li><li>compter jusqu'à vingt</li><li>demander l'heure</li><li>lire une vraie petite histoire</li></ul>", 'clair')
 + boite(10, 122, 52, 96, '<h2>Mode d\'emploi</h2><p><b class="lb">En rouge</b>, le luxembourgeois. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 14.</p><p>Pour chercher un mot et l\'entendre : <b>lod.lu</b></p>', 'clair')
 + mentions(227, 52, SOURCES, 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 premiers mots
SAL = [('Moien', 'bonjour, à toute heure'), ('Äddi', 'au revoir'), ('Merci', 'merci'), ('Wannechgelift', "s'il vous plaît"), ('Jo', 'oui'), ('Nee', 'non')]
pages.append(rub('Premiers mots', 'Six mots de politesse', "Avec ces six mots, vous pouvez déjà entrer dans n'importe quel magasin.")
 + boite(12, 66, 186, 62, ''.join(f'<div><b>{a}</b><span>{b}</span></div>' for a, b in SAL), 'six')
 + fenetre(12, 134, 186, 80, 'gelle_fra_commun', pp(LEA, 38, 63, 1.12) + pp(TOM, 148, 63, 1.12, inv=True), '50% 78%')
 + '<div class="bul g" style="left:62mm;top:142mm">Moien! Ech heesche Léa. Wéi heeschs du?</div><div class="bul d" style="right:62mm;top:161mm">Ech heeschen Tom. Wou wunns du?</div><div class="bul g" style="left:62mm;top:180mm">Ech wunnen zu Esch. An du?</div><div class="bul d" style="right:62mm;top:198mm">Ech wunnen zu Miersch.</div>'
 + boite(12, 222, 90, 58, "<h2>Ce qu'ils disent</h2><p>Bonjour ! Je m'appelle Léa. Comment t'appelles-tu ?<br>Je m'appelle Tom. Où habites-tu ?<br>J'habite à Esch. Et toi ?<br>J'habite à Mersch.</p>", 'clair')
 + boite(108, 222, 90, 58, '<h2><span class="cr">✎</span> À vous</h2><p class="lig">Ech heeschen <i></i></p><p class="lig">Ech wunnen zu <i></i></p><p class="pt">Avec une personne que vous vouvoyez, dites : <b class="lb">Wéi heescht Dir?</b></p>', 'clair'))

# 4-5 la scène
PAN = [("d", "Moien! Wat kritt Dir?", "Bonjour ! Que désirez-vous ?"), ("g", "Moien! Ech hätt gär zwee Croissanten, wannechgelift.", "Bonjour ! Je voudrais deux croissants, s'il vous plaît."),
       ("d", "Soss nach eppes?", "Et avec ceci ?"), ("g", "Jo, e Kaffi, wannechgelift.", "Oui, un café, s'il vous plaît."), ("d", "Dat mécht siwen Euro.", "Cela fait sept euros."), ("g", "Merci, äddi! E schéine Weekend!", "Merci, au revoir ! Bon week-end !")]
ETAL = {0: [('petit_pain', 48)], 1: [('petit_pain', 45), ('petit_pain', 56)], 2: [('petit_pain', 45), ('petit_pain', 56)], 3: [('cafe', 47)], 4: [('cafe', 44)], 5: []}
def case(i, l):
    o = ''.join(f'<path d="M{x} -21H{x+9}V-10Q{x+4.5} -5 {x} -10Z" fill="{ROUGE if k % 2 else "#FFFDF5"}" stroke="{KRAFT}" stroke-width=".6"/>' for k, x in enumerate(range(0, 90, 9)))
    o += pp(VEND, 69, 51, .74, inv=True, geste='servir' if i > 3 else 'bas') + pp(LEA, 24 if i == 5 else 20, 60, .82, geste={1: 'parler', 3: 'parler', 5: 'salut'}.get(i, 'bas')) + bois('M38 56H91V67H38Z') + bois('M36 52.6H91V57H36Z', '#B9773F')
    return pan(i + 1, *PAN[i], 'stad_commun', o + ''.join(piece(n, x, 48, 11, '#D99A3E' if n != 'cafe' else '#FFFDF5') for n, x in ETAL[i]), '62% 100%')
pages.append(rub('Une scène, six répliques', 'À la boulangerie', "Lisez d'abord les bulles. La traduction est sous chaque image.", h=52) + boite(12, 74, 186, 206, ''.join(case(i, 0) for i in range(4)), 'pans'))
NB = 'eent zwee dräi véier fënnef sechs siwen aacht néng zéng eelef zwielef dräizéng véierzéng fofzéng siechzéng siwwenzéng uechtzéng nonzéng zwanzeg'.split()
for w in NB: assert w in TRAD, w
CMD = [('deux cafés', 'zwee Kaffi'), ('trois croissants', 'dräi Croissanten'), ('une pomme', 'en Apel'), ('un pain', 'e Brout')]
pages.append('<i data-titre="À la boulangerie, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i, 0) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 66, '<h2>La phrase à retenir</h2><p class="ph">Ech hätt gär…</p><p>« Je voudrais… » Ajoutez ce que vous désirez, puis <b class="lb">wannechgelift</b>. Elle marche au café, au marché et au restaurant.</p>', 'jaune')
 + boite(108, 128, 90, 66, '<h2>Au comptoir</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in [('de Kaffi', 'le café'), ('den Téi', 'le thé'), ("d'Brout", 'le pain'), ('de Croissant', 'le croissant'), ("d'Rechnung", "l'addition")]) + '</table>', 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Commandez à votre tour</h2>' + ''.join(f'<p class="lig"><span>{i}. {a}</span><b class="lb">Ech hätt gär</b> <i></i></p>' for i, (a, _) in enumerate(CMD, 1)), 'exo'))

# 6 la règle du n
paire = [(lod("ech huelen den Zuch fir op d'Aarbecht"), 'den Zuch', 'Z', True), (lod("ech huelen de Bus fir op d'Gare"), 'de Bus', 'B', False),
         (lod('ech drénken en Aperitif, mee ouni Äis'), 'drénken en', 'A', True), (lod('ech drénke just e Glas Waasser'), 'drénke just e', 'J, G', False)]
def expl(p, s, l, g): return f'<div class="ex {"oui" if g else "non"}"><p>{(p[0].upper()+p[1:]).replace(s, "<b>"+s+"</b>")}.</p><span>{"Le n reste" if g else "Le n tombe"}, devant {l}</span></div>'
REG = ['Tram', 'Kaffi', 'Apel', 'Kéis', 'Hond', 'Maart', 'Dag', 'Vëlo']
pages.append(rub('La règle du numéro', 'Le n qui disparaît', "Pourquoi dit-on <b class='lb'>den Zuch</b>, mais <b class='lb'>de Bus</b> ? Tout dépend de la lettre qui suit.")
 + boite(12, 66, 186, 46, f'<div class="lettres"><span>a</span><span>e</span><span>i</span><span>o</span><span>u</span><em>et</em><span>d</span><span>t</span><span>z</span><span>n</span><span>h</span></div><p>Devant ces lettres, le <b>n</b> à la fin du mot <b>reste</b>. Devant presque toutes les autres, il <b>tombe</b>, à l\'oral comme à l\'écrit.</p>', 'jaune')
 + boite(12, 120, 186, 70, ''.join(expl(*x) for x in paire), 'exs')
 + boite(12, 198, 120, 82, '<h2><span class="cr">✎</span> <b class="lb">De</b> ou <b class="lb">den</b> ?</h2><div class="reg">' + ''.join(f'<p class="lig"><i></i> <b class="lb">{w}</b></p>' for w in REG) + '</div>', 'exo')
 + boite(138, 198, 60, 82, "<h2>Pas de panique</h2><p>Si vous oubliez la règle, tout le monde vous comprend. Écoutez, répétez : l'oreille s'habitue vite.</p><p class='pt'>Devant un mot féminin ou neutre, c'est encore plus simple : <b class='lb'>d'Kaz</b>, <b class='lb'>d'Haus</b>.</p>", 'clair'))

# 7 quatre verbes
PRO = ['ech', 'du', 'hien, si, hatt', 'mir', 'dir', 'si']
VB = [('SINN1', 'sinn', 'être'), ('HUNN1', 'hunn', 'avoir'), ('GOEN1', 'goen', 'aller'), ('HUELEN1', 'huelen', 'prendre')]
CONJ = {w: [re.sub(r'\s*\(.*?\)', '', f) for f in IDENT[k]['v']['pres'].split('|')] for k, w, _ in VB}
def cj(w, i, avant, apres, l=None):
    f = CONJ[w][i]
    if l: lod(l); assert f in l, l
    return avant, apres, w, f
TROU = [cj('sinn', 0, 'Ech', 'hongereg.', 'ech sinn hongereg'), cj('huelen', 0, 'Ech', 'den Zuch.'), cj('sinn', 1, 'Du', 'midd.'), cj('goen', 3, 'Mir', 'an d\'Stad.'), cj('hunn', 2, 'Hien', 'Zäit.'), cj('huelen', 1, 'Du', 'de Bus.'), cj('hunn', 4, 'Dir', 'e Vëlo.'), cj('goen', 2, 'Si', 'op de Maart.')]
FRT = ["J'ai faim.", 'Je prends le train.', 'Tu es fatigué.', 'Nous allons en ville.', 'Il a le temps.', 'Tu prends le bus.', 'Vous avez un vélo.', 'Elle va au marché.']
pages.append(rub('Conjugaison', 'Quatre verbes pour tout dire', "Être, avoir, aller, prendre : avec eux, vous racontez déjà une journée.")
 + boite(12, 66, 186, 92, '<table class="conj"><tr><th></th>' + ''.join(f'<th>{w}<span>{f}</span></th>' for _, w, f in VB) + '</tr>' + ''.join(f'<tr><td>{p}</td>' + ''.join(f'<td>{CONJ[w][i]}</td>' for _, w, _ in VB) + '</tr>' for i, p in enumerate(PRO)) + '</table>')
 + boite(12, 166, 186, 86, '<h2><span class="cr">✎</span> Complétez</h2><div class="trous">' + ''.join(f'<p class="lig"><b class="lb">{a}</b> <i></i> <b class="lb">{b}</b><small>{f}</small></p>' for (a, b, w, _), f in zip(TROU, FRT)) + '</div>', 'exo')
 + boite(12, 258, 186, 22, "<p><b class='lb'>Hien</b>, c'est il. <b class='lb'>Si</b>, c'est elle, ou ils et elles. <b class='lb'>Hatt</b> s'emploie souvent pour une femme ou une fille que l'on appelle par son prénom.</p>", 'clair'))

# 8 les nombres
PRIX = [('cafe', 'E Kaffi', 3, 'le café'), ('petit_pain', 'E Brout', 4, 'le pain'), ('livre', 'E Buch', 15, 'le livre'), ('velo', 'E Vëlo', 200, 'le vélo')]
PRIX = PRIX[:3]
DEC = [('siwwenzéng',), ('eelef',), ('zwanzeg',), ('dräizéng',)]
ECR = [4, 8, 12, 16]
pages.append(rub('Les nombres', 'Compter et payer', 'De treize à dix-neuf, tout finit par <b class="lb">zéng</b>, dix. Facile à reconnaître.')
 + boite(12, 64, 186, 84, ''.join(f'<div class="{"dz" if 12<i<20 else ""}"><b>{i}</b><span>{w}</span></div>' for i, w in enumerate(NB, 1)), 'nbs')
 + boite(12, 156, 186, 60, ''.join(f'<div>{svg("-70 -58 140 122", objet(n, "bronze", 92), "width:36mm;height:31mm;margin:0 auto")}<b class="lb">{a} kascht {NB[p-1]} Euro.</b><span class="px">{p} €</span></div>' for n, a, p, _ in PRIX), 'prix')
 + boite(12, 224, 90, 56, '<h2><span class="cr">✎</span> En chiffres</h2><div class="reg">' + ''.join(f'<p class="lig"><b class="lb">{w}</b> <i></i></p>' for (w,) in DEC) + '</div>', 'exo')
 + boite(108, 224, 90, 56, '<h2><span class="cr">✎</span> En lettres</h2><div class="reg">' + ''.join(f'<p class="lig"><b>{n}</b> <i></i></p>' for n in ECR) + '</div>', 'exo'))

# 9-10 douze cartes, sens au dos (colonnes retournées)
CARTES = [('cafe', 'Kaffi', 'le café'), ('petit_pain', 'Brout', 'le pain'), ('fromage', 'Kéis', 'le fromage'), ('eau', 'Waasser', "l'eau"), ('pomme', 'Apel', 'la pomme'), ('horloge', 'Auer', "l'heure, la montre"),
          ('train', 'Zuch', 'le train'), ('tram', 'Tram', 'le tram'), ('bus', 'Bus', 'le bus'), ('boutique', 'Buttek', 'le magasin'), ('maison', 'Haus', 'la maison'), ('livre', 'Buch', 'le livre')]
PHR = ['Ech drénken e Kaffi.', 'Ech kafen e Brout.', 'Ech iesse gär Kéis.', 'E Glas Waasser, wannechgelift.', 'Ech kafen en Apel.', 'Wéi vill Auer ass et?', 'Ech huelen den Zuch.', 'Ech huelen den Tram.', 'Ech huelen de Bus.', 'De Buttek ass kleng.', "D'Haus ass grouss.", "D'Buch ass gutt."]
LIEUX = 'stad gelle_fra pafendall nei_breck'.split()
def grille(dos):
    o = ''
    for i, (n, w, f) in enumerate(CARTES):
        col, li = i % 3, i // 3; x = 12 + (2 - col if dos else col) * 62; y = 24 + li * 64
        o += boite(x, y, 62, 64, f'<b>{f}</b><p>{PHR[i]}</p>' if dos else minicarte(i, n, article(w), genre(w), 'mini_' + LIEUX[li]), 'fc' + (' dos' if dos else ' rec'))
    return o
pages.append('<div class="rub seul">À découper : douze cartes</div>' + grille(False))
pages.append('<div class="rub seul">Au dos : le sens, et une phrase à dire</div>' + grille(True))

# 11 l'heure
def horloge(h, mn=0):
    a, b = (h % 12 + mn / 60) * 30, mn * 6
    o = f'<circle r="46" fill="#fff" stroke="{TRAIT}" stroke-width="5"/>' + ''.join(f'<path d="M0-40V-{33 if i%3 else 29}" transform="rotate({i*30})" stroke="{TRAIT}" stroke-width="2.4"/>' for i in range(12))
    return svg('-50 -50 100 100', o + f'<path d="M0 6V-22" transform="rotate({a})" stroke="{TRAIT}" stroke-width="5.5" stroke-linecap="round"/><path d="M0 8V-35" transform="rotate({b})" stroke="{ROUGE}" stroke-width="3.4" stroke-linecap="round"/><circle r="4" fill="{TRAIT}"/>', 'width:27mm;height:27mm;margin:0 auto 2mm')
def heure_lb(h, mn): return f'Et ass {NB[h-1]} Auer' if not mn else f'Et ass hallef {NB[h % 12]}'
EXH, FAH = [(3, 0), (8, 0), (3, 30)], [(5, 0), (10, 0), (6, 30), (12, 0)]
JR = [('Méindeg', 'lundi'), ('Dënschdeg', 'mardi'), ('Mëttwoch', 'mercredi'), ('Donneschdeg', 'jeudi'), ('Freideg', 'vendredi'), ('Samschdeg', 'samedi'), ('Sonndeg', 'dimanche')]
lod('wéi vill Auer ass et?'); lod('den Depart vum Zuch ass ëm aacht Auer')
pages.append(rub("L'heure et les jours", 'Wéi vill Auer ass et?', "« Quelle heure est-il ? » Et pour répondre, commencez toujours par <b class='lb'>Et ass…</b>")
 + boite(12, 66, 112, 52, ''.join(f'<div>{horloge(*x)}<b class="lb">{heure_lb(*x)}.</b></div>' for x in EXH), 'hrs')
 + boite(130, 66, 68, 52, "<h2>Le piège</h2><p><b class='lb'>Hallef véier</b>, c'est <b>3 h 30</b>, pas 4 h 30 : on est à la moitié du chemin vers quatre heures.</p><p>Et <b class='lb'>hallef eent</b>, c'est donc midi et demi.</p>", 'jaune')
 + boite(12, 126, 186, 62, '<h2><span class="cr">✎</span> Quelle heure est-il ?</h2><div class="hrs q">' + ''.join(f'<div>{horloge(*x)}<p class="lig"><i></i></p></div>' for x in FAH) + '</div>', 'exo')
 + boite(12, 196, 186, 34, ''.join(f'<div class="{"we" if i > 4 else ""}"><b>{a}</b><span>{b}</span></div>' for i, (a, b) in enumerate(JR)), 'jours')
 + boite(12, 238, 186, 42, "<h2>Donner rendez-vous</h2><p class='ph2'>Mir treffen eis Samschdeg ëm aacht Auer.</p><p>« On se retrouve samedi à huit heures. » Changez le jour et l'heure, et la phrase est à vous.</p>", 'clair'))

# 12-13 lecture
TXT = ["Moien! Ech heesche Léa. Ech wunnen zu Esch.", "Haut ass Samschdeg. Et ass sonneg. Ech huelen den Zuch an d'Stad.", "Ëm zéng Auer drénken ech e Kaffi.", "Duerno ginn ech op de Maart. Ech kafen Äppel a Kéis. Dat kascht néng Euro.", "Mëttes iessen ech mat mengem Frënd Tom. Mir iessen eng Zopp.", "Owes sinn ech midd, awer frou."]
GLO = [('haut', "aujourd'hui"), ('sonneg', 'ensoleillé'), ("an d'Stad", 'en ville'), ('duerno', 'ensuite'), ('de Maart', 'le marché'), ('Äppel', 'des pommes'), ('mëttes', 'à midi'), ('mäi Frënd', 'mon ami'), ('eng Zopp', 'une soupe'), ('owes', 'le soir'), ('awer frou', 'mais contente')]
VF = [('Léa habite à Esch.', True), ('Elle prend le bus.', False), ('Elle boit un café à onze heures.', False), ('Elle achète des pommes et du fromage.', True), ('Elle paie sept euros.', False), ('Le soir, elle est fatiguée.', True)]
pages.append(rub('Votre première lecture', 'Dem Léa säi Samschdeg', h=116, corps=pp(LEA, 82, 98, 1.02) + pp(TOM, 134, 97, 1.02, inv=True, geste='salut'), pos='50% 72%')  + boite(12, 126, 116, 154, ''.join(f'<p>{t}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 144, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(94, pos='50% 8%')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 110, 92, '<h2><span class="cr">✎</span> Et votre samedi ?</h2><p>Reprenez les phrases de Léa et changez ce qu\'il faut.</p>' + ''.join(f'<p class="lig"><b class="lb">{a}</b> <i></i></p>' for a in ['Ech heeschen', 'Ech huelen', 'Ech drénken', 'Ech kafen', 'Owes sinn ech']), 'exo')
 + boite(130, 188, 68, 92, "<h2>Le saviez-vous ?</h2><p>Au Luxembourg, le train, le tram et le bus sont <b>gratuits pour tout le monde</b> depuis le 29 février 2020. Seule la première classe du train reste payante.</p><p>Montez, et lisez les panneaux à voix basse : c'est une leçon offerte.</p>", 'jaune'))

# 14 mots croisés
DEF = dict(KAFFI='On le boit le matin', KÉIS='Il se fait avec du lait', BROUT='On le trouve à la boulangerie', AUER='On la regarde pour être ponctuel', APEL='Un fruit rond, rouge ou vert', TRAM='Il roule sur des rails, en ville', ZUCH='Il roule sur des rails, entre les villes', MAART='On y achète des légumes en plein air', SAMSCHDEG='Le jour de ce numéro', MERCI='Le mot qui fait toujours plaisir')
GX, PX_, LX, HX = croise(DEF)
num = numeros(PX_)
assert len(PX_) == len(DEF)
grillex = lambda sol=False: grille_croisee(GX, num, sol)
defs = lambda d: definitions(DEF, PX_, num, d)
sol = S('Page 5', num_l(f'{b}' for _, b in CMD)) + S('Page 6', ' · '.join(article(w) for w in REG)) + S('Page 7', num_l(t[3] for t in TROU)) + S('Page 8', ' · '.join(f'{w} : {NB.index(w)+1}' for (w,) in DEC) + '<br>' + ' · '.join(f'{n} : {NB[n-1]}' for n in ECR))
sol += S('Page 11', ' · '.join(heure_lb(*x) for x in FAH)) + S('Page 13', num_l('vrai' if v else 'faux' for _, v in VF))
EC = min(9.6, 100 / LX, 84 / HX)
pages.append(rub('Mots croisés', 'Dix mots du numéro', 'Les accents comptent : <b class="lb">é</b> et <b class="lb">e</b> sont deux lettres différentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 49, '<h2>Horizontalement</h2>' + defs('h'), 'clair df dfp') + boite(118, 121, 80, 47, '<h2>Verticalement</h2>' + defs('v'), 'clair df dfp')
 + boite(12, 180, 186, 100, '<h2>Les solutions</h2><div class="solp"><div>' + sol + '</div><div><h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(True), f'width:52mm;height:{52*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 15 la carte du numéro
lod('schlo dech net mam Hummer op den Daum!'); lod('ech wunnen um Belval')
SCENE = [('Schmelz', "l'usine sidérurgique"), ('Himmel', 'le ciel'), ('Owend', 'le soir')]
carte_du_numero('Hummer', 'marteau', 'chassecroise', {3: 1})
pages.append(rub('La carte du numéro', 'Hummer, le marteau', "Une carte rare de notre application, à scanner ou à gagner en jouant.")
 + carte_lue('hummer', 25, 61, 66, ('force', 'scene', 'nom', 'nature', 'jeu', 'etoiles'))
 + boite(110, 61, 88, 98, lecture([('Le nombre : 6', 'Le mot a six lettres.'), ('La scène', 'Un lieu du Luxembourg : ici, Belval.'), ('Le mot', 'Lisez-le à voix haute.'), ('Nom masculin', '<b class="lb" style="display:inline">den Hummer</b>, <b class="lb" style="display:inline">en Hummer</b>.'), ('Le jeu', 'Celui où vous gagnez la carte.'), ('Trois étoiles sur cinq', 'Rare : cadre d\'argent, scène du soir.')]), '', 'display:flex;align-items:center')
 + boite(12, 169, 186, 35, """<h2>La scène : Belval, le soir</h2><p style="margin-bottom:1.6mm">Derrière le marteau, un vrai lieu : <b>Belval</b>, à Esch-sur-Alzette, dans le sud du pays. Ses hauts fourneaux ont fonctionné jusqu'en 1997. Aujourd'hui, l'université est à leurs pieds. Le même lieu, de jour, ouvre cette page.</p><div class="mots">""" + ''.join(f'<span><b class="lb">{article(w)}</b> {f}</span>' for w, f in SCENE) + '</div>', 'clair', 'font-size:11.8pt')
 + boite(12, 212, 78, 46, """<h2>À retenir</h2><p><b class="lb">Schlo dech net mam Hummer op den Daum!</b><br>Ne te tape pas sur le pouce avec le marteau !</p><p style='margin:0'><b class="lb">Ech wunnen um Belval.</b><br>J'habite à Belval.</p>""", 'jaune', 'font-size:11.8pt')
 + boite(96, 212, 102, 46, "<h2>Ajoutez-la à votre carnet</h2>" + flashcode('a1-n01', 'Hummer') + "<p style='margin:0 0 1.6mm'>Dans l'application, ouvrez votre carnet, touchez <b>Recevoir</b> et visez ce code.</p><p style='margin:0'>Ou gagnez-la à <b>Wuertplaz</b>, au niveau Difficile.</p>", 'clair avecqr', 'font-size:11.8pt')
 + boite(12, 266, 186, 15, "<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Partagez les cartes des pages 9 et 10. Chacun en retourne une et lit son mot. Le plus long l'emporte.</p>", 'jaune'))

# 16 l'application : un défi avec les mots du numéro. 21 touches pour 44 caractères : compté par docs/simulateur.html (à recompter si la phrase change)
PHRASE = 'Ech hätt gär zwee Croissanten, wannechgelift'; assert len(PHRASE) == 44 and PHRASE in PAN[1][1]
PLAY = 'https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard&referrer=utm_source%3Dmagazine%26utm_medium%3Dimprime%26utm_campaign%3Da1-n01'
pages.append('<div class="app">' + decor('stad_haut', 'position:absolute;left:0;top:0;width:210mm;height:297mm', '50% 100%')
 + plein(feuille('M-4 99C26 88 52 94 78 88S130 76 156 82S196 74 214 78V-6H-4Z') + feuille('M-4 279C26 271 52 278 78 275S130 270 156 275S196 271 214 274V301H-4Z', -1))
 + '<p class="sur">Notre application</p><h1>Vous le parlez un peu ?<br>Écrivez-le.</h1><p class="chp">Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.</p></div>'
 + '<div class="tel" style="left:12mm;top:84mm;width:94mm;height:182mm"><div><div class="qui">' + svg('-16.5 -60 34 34', pp(VEND, 0, 0, 1)) + 'La boulangerie</div><div class="fil"><p class="lb">Moien! Wat kritt Dir?</p></div><p class="ecr">Ech hätt gär zwee Croissanten, <u>wann</u><i></i></p><img src="appli/clavier.webp" alt=""></div></div>'
 + boite(114, 97, 84, 92, '<h2>Le défi du mois</h2><p>Commandez vos croissants par message :</p><p><b class="lb">' + PHRASE + '.</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol><div class="match"><div><strong>44</strong>caractères à écrire</div><div><strong>21</strong>touches suffisent</div></div>', 'clair defi')
 + boite(114, 199, 84, 68, '<h2>Installez-le</h2><div class="inst">' + qr(PLAY, 'installer De Lëtzebuerger Clavier') + '<div><p><b>De Lëtzebuerger Clavier</b></p><p>Gratuit, pour téléphone Android.</p></div></div><p class="pt">Ce que vous tapez reste sur votre téléphone. Seule la dictée envoie votre voix, au service de l\'Université du Luxembourg.</p>', 'clair')
 + '<div class="app"><div class="bas"><p><b>Le mois prochain :</b> Am Restaurant</p><p>famibelle.github.io/LuxKeyb</p></div></div>')

SUITE = [('', ''), ('', ''), ('gelle_fra_commun', 'Parler'), ('stad_commun', 'Lire'), ('', 'Commander'), ('rout_breck_commun', 'Comprendre'), ('nei_breck_commun', 'Conjuguer'), ('fouer_commun', 'Compter'), ('', 'Découper'), ('', 'Réviser'),
         ('ourdall_commun', 'Parler'), ('stad_commun', 'Lire'), ('nei_breck_commun', 'Écrire'), ('mellerdall_commun', 'Jouer'), ('belval_commun', 'Découvrir'), ('gelle_fra_commun', '')]
ecrire(ICI, pages, 'Wuertschatz A1, n° 1', SUITE)
