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
c = f'<rect width="210" height="297" fill="{SOLEIL}"/><circle cx="150" cy="118" r="34" fill="#FFE59A"/>'
c += ville(172, '#E9A84A', 4) + fleches(52, 176, '#C97C3A', .95) + ville(186, '#C97C3A', 11)
c += f'<path d="M0 190Q50 183 105 191T210 190V297H0Z" fill="{SAPIN}"/>' + pont(186, FONCE) + tram(74, 187, 1.05)
c += f'<path d="M0 262Q60 246 120 256T210 250V297H0Z" fill="{HERBE}"/>' + pp(LEA, 44, 270, 1.35) + pp(TOM, 92, 274, 1.35, inv=True) 
pages.append(plein(c) + f'''<div class="ctitre">Wuertschatz</div><div class="csous">Le magazine pour débuter en luxembourgeois</div>
<div class="cniv"><b>A1</b><span>adultes</span></div><div class="cgros">Un samedi<br>en ville</div>
<div class="cacc" style="top:262mm"><b>À la boulangerie</b>Commandez sans stress</div><div class="cacc" style="top:278mm"><b>Le n qui disparaît</b>La règle, enfin claire</div>''')

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Se saluer, se présenter'), (4, 'Une scène, six répliques', 'À la boulangerie'), (6, 'La règle du numéro', 'Le n qui disparaît'), (7, 'Quatre verbes pour tout dire', 'Être, avoir, aller, prendre'), (8, 'Les nombres', 'Compter et payer'),
       (9, 'Douze cartes à découper', 'Pour réviser partout'), (11, "L'heure et les jours", 'Prendre rendez-vous'), (12, 'Votre première lecture', 'Le samedi de Léa'), (14, 'Mots croisés', 'Dix mots du numéro'), (15, 'À table', 'Cinq spécialités'), (16, 'Les solutions', 'Et pour continuer')]
pages.append(f'<div class="bande"></div>' + boite(76, 16, 122, 60, '<div class="moien">Moien !</div><p class="gd">Vous vivez au Luxembourg, vous y travaillez, ou vous aimez quelqu\'un qui y a grandi. Vous connaissez trois mots, et vous aimeriez en dire plus. Ce magazine part de là : un samedi ordinaire, et les phrases qui vont avec.</p>')
 + boite(76, 88, 122, 190, ''.join(f'<div class="som"><b>{p}</b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM))
 + boite(10, 18, 52, 98, "<h2>Dans une heure, vous saurez</h2><ul><li>saluer et vous présenter</li><li>commander un café et payer</li><li>compter jusqu'à vingt</li><li>demander l'heure</li><li>lire une vraie petite histoire</li></ul>", 'clair')
 + boite(10, 124, 52, 92, '<h2>Mode d\'emploi</h2><p><b class="lb">En rouge</b>, le luxembourgeois. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 16.</p>', 'clair'))

# 3 premiers mots
SAL = [('Moien', 'bonjour, à toute heure'), ('Äddi', 'au revoir'), ('Merci', 'merci'), ('Wannechgelift', "s'il vous plaît"), ('Jo', 'oui'), ('Nee', 'non')]
pages.append(rub('Premiers mots', 'Six mots de politesse', "Avec ces six mots, vous pouvez déjà entrer dans n'importe quel magasin.")
 + boite(12, 66, 186, 62, ''.join(f'<div><b>{a}</b><span>{b}</span></div>' for a, b in SAL), 'six')
 + plein(f'<rect x="12" y="138" width="186" height="78" rx="4" fill="#DDF1FA"/>' + f'<svg x="12" y="138" width="186" height="78" viewBox="0 0 186 78">{ville(74, "#B9DDEC", 7, 186)}{pp(LEA, 38, 62, 1.15)}{pp(TOM, 148, 62, 1.15, inv=True)}</svg>')
 + '<div class="bul g" style="left:62mm;top:142mm">Moien! Ech heesche Léa. Wéi heeschs du?</div><div class="bul d" style="right:62mm;top:161mm">Ech heeschen Tom. Wou wunns du?</div><div class="bul g" style="left:62mm;top:180mm">Ech wunnen zu Esch. An du?</div><div class="bul d" style="right:62mm;top:198mm">Ech wunnen zu Miersch.</div>'
 + boite(12, 222, 90, 58, "<h2>Ce qu'ils disent</h2><p>Bonjour ! Je m'appelle Léa. Comment t'appelles-tu ?<br>Je m'appelle Tom. Où habites-tu ?<br>J'habite à Esch. Et toi ?<br>J'habite à Mersch.</p>", 'fr')
 + boite(108, 222, 90, 58, '<h2><span class="cr">✎</span> À vous</h2><p class="lig">Ech heeschen <i></i></p><p class="lig">Ech wunnen zu <i></i></p><p class="pt">Avec une personne que vous vouvoyez, dites : <b class="lb">Wéi heescht Dir?</b></p>', 'clair'))

# 4-5 la scène
PAN = [("d", "Moien! Wat kritt Dir?", "Bonjour ! Que désirez-vous ?"), ("g", "Moien! Ech hätt gär zwee Croissanten, wannechgelift.", "Bonjour ! Je voudrais deux croissants, s'il vous plaît."),
       ("d", "Soss nach eppes?", "Et avec ceci ?"), ("g", "Jo, e Kaffi, wannechgelift.", "Oui, un café, s'il vous plaît."), ("d", "Dat mécht siwen Euro.", "Cela fait sept euros."), ("g", "Merci, äddi! E schéine Weekend!", "Merci, au revoir ! Bon week-end !")]
FOND = ['#FFE59A', '#CFEBDD', '#DDF1FA', '#FFE59A', '#CFEBDD', '#DDF1FA']
def case(i, l):
    o = f'<rect y="-15" width="90" height="85" fill="{FOND[i]}"/><path d="M0 12H90M0 26H90" stroke="#fff" stroke-width="1.6"/>' + ''.join(m('pain', 40 + k * 14, 21, 12, '#C98B2E', bord=False) for k in range(4))
    o += pp(VEND, 68, 56, .72, inv=True) + f'<path d="M55 47H81V60H55Z" fill="{NUIT}" opacity=".0"/>'
    o += pp(LEA, 20, 60, .82) + f'<path d="M38 56H90V70H38Z" fill="{BRUN}"/><path d="M36 53H90V57H36Z" fill="#7A4521"/>'
    o += {0: m('petit_pain', 48, 48, 11, '#C98B2E', bord=False), 1: m('petit_pain', 46, 48, 11, '#C98B2E', bord=False) + m('petit_pain', 57, 48, 11, '#C98B2E', bord=False), 2: m('gateau', 48, 47, 12, CORAIL, bord=False),
          3: m('cafe', 48, 46, 13, NUIT, bord=False), 4: m('cafe', 46, 46, 13, NUIT, bord=False), 5: ''}[i]
    return f'<div class="pan">{svg("0 -14 90 84", o, "width:100%;border-radius:3mm")}<div class="bul {PAN[i][0]}">{PAN[i][1]}</div><p><b>{i+1}</b> {PAN[i][2]}</p></div>'
pages.append(rub('Une scène, six répliques', 'À la boulangerie', "Lisez d'abord les bulles. La traduction est sous chaque image.") + boite(12, 62, 186, 218, ''.join(case(i, 0) for i in range(4)), 'pans'))
NB = 'eent zwee dräi véier fënnef sechs siwen aacht néng zéng eelef zwielef dräizéng véierzéng fofzéng siechzéng siwwenzéng uechtzéng nonzéng zwanzeg'.split()
for w in NB: assert w in TRAD, w
CMD = [('deux cafés', 'zwee Kaffi'), ('trois croissants', 'dräi Croissanten'), ('une pomme', 'en Apel'), ('un pain', 'e Brout')]
pages.append(boite(12, 16, 186, 104, ''.join(case(i, 0) for i in (4, 5)), 'pans')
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
 + boite(12, 156, 186, 60, ''.join(f'<div>{svg("-52 -52 104 104", m(n, 0, 0, 88, NUIT, bord=False), "width:25mm;height:25mm;margin:0 auto")}<b class="lb">{a} kascht {NB[p-1]} Euro.</b><span class="px">{p} €</span></div>' for n, a, p, _ in PRIX), 'prix')
 + boite(12, 224, 90, 56, '<h2><span class="cr">✎</span> En chiffres</h2><div class="reg">' + ''.join(f'<p class="lig"><b class="lb">{w}</b> <i></i></p>' for (w,) in DEC) + '</div>', 'exo')
 + boite(108, 224, 90, 56, '<h2><span class="cr">✎</span> En lettres</h2><div class="reg">' + ''.join(f'<p class="lig"><b>{n}</b> <i></i></p>' for n in ECR) + '</div>', 'exo'))

# 9-10 douze cartes, sens au dos (colonnes retournées)
CARTES = [('cafe', 'Kaffi', 'le café'), ('petit_pain', 'Brout', 'le pain'), ('fromage', 'Kéis', 'le fromage'), ('eau', 'Waasser', "l'eau"), ('pomme', 'Apel', 'la pomme'), ('horloge', 'Auer', "l'heure, la montre"),
          ('train', 'Zuch', 'le train'), ('tram', 'Tram', 'le tram'), ('bus', 'Bus', 'le bus'), ('boutique', 'Buttek', 'le magasin'), ('maison', 'Haus', 'la maison'), ('livre', 'Buch', 'le livre')]
PHR = ['Ech drénken e Kaffi.', 'Ech kafen e Brout.', 'Ech iesse gär Kéis.', 'E Glas Waasser, wannechgelift.', 'Ech kafen en Apel.', 'Wéi vill Auer ass et?', 'Ech huelen den Zuch.', 'Ech huelen den Tram.', 'Ech huelen de Bus.', 'De Buttek ass kleng.', "D'Haus ass grouss.", "D'Buch ass gutt."]
CC = [ROUGE, NUIT, SAPIN]
def grille(dos):
    o = ''
    for i, (n, w, f) in enumerate(CARTES):
        col, li = i % 3, i // 3; x = 12 + (2 - col if dos else col) * 62; y = 27 + li * 64
        o += boite(x, y, 62, 64, f'<b>{f}</b><p>{PHR[i]}</p>' if dos else svg('-52 -52 104 104', m(n, 0, 0, 90, CC[li % 3], bord=False), 'width:32mm;height:32mm;margin:4mm auto 2mm') + f'<b>{article(w)}</b>', 'fc' + (' dos' if dos else ''))
    return o
pages.append('<div class="rub">À découper : douze cartes</div>' + grille(False))
pages.append('<div class="rub">Au dos : le sens, et une phrase à dire</div>' + grille(True))

# 11 l'heure
def horloge(h, mn=0):
    a, b = (h % 12 + mn / 60) * 30, mn * 6
    o = f'<circle r="46" fill="#fff" stroke="{NUIT}" stroke-width="5"/>' + ''.join(f'<path d="M0-40V-{33 if i%3 else 29}" transform="rotate({i*30})" stroke="{NUIT}" stroke-width="2.4"/>' for i in range(12))
    return svg('-50 -50 100 100', o + f'<path d="M0 6V-22" transform="rotate({a})" stroke="{NUIT}" stroke-width="5.5" stroke-linecap="round"/><path d="M0 8V-35" transform="rotate({b})" stroke="{ROUGE}" stroke-width="3.4" stroke-linecap="round"/><circle r="4" fill="{NUIT}"/>', 'width:27mm;height:27mm;margin:0 auto 2mm')
def heure_lb(h, mn): return f'Et ass {NB[h-1]} Auer' if not mn else f'Et ass hallef {NB[h % 12]}'
EXH, FAH = [(3, 0), (8, 0), (3, 30)], [(5, 0), (10, 0), (6, 30), (12, 0)]
JR = [('Méindeg', 'lundi'), ('Dënschdeg', 'mardi'), ('Mëttwoch', 'mercredi'), ('Donneschdeg', 'jeudi'), ('Freideg', 'vendredi'), ('Samschdeg', 'samedi'), ('Sonndeg', 'dimanche')]
lod('wéi vill Auer ass et?'); lod('den Depart vum Zuch ass ëm aacht Auer')
pages.append(rub("L'heure et les jours", 'Wéi vill Auer ass et?', "« Quelle heure est-il ? » Et pour répondre, commencez toujours par <b class='lb'>Et ass…</b>")
 + boite(12, 66, 112, 52, ''.join(f'<div>{horloge(*x)}<b class="lb">{heure_lb(*x)}.</b></div>' for x in EXH), 'hrs')
 + boite(130, 66, 68, 52, "<h2>Attention au piège !</h2><p><b class='lb'>Hallef véier</b>, c'est <b>3 h 30</b>, pas 4 h 30 : on est à la moitié du chemin vers quatre heures.</p><p>Et <b class='lb'>hallef eent</b>, c'est donc midi et demi.</p>", 'jaune')
 + boite(12, 126, 186, 62, '<h2><span class="cr">✎</span> Quelle heure est-il ?</h2><div class="hrs q">' + ''.join(f'<div>{horloge(*x)}<p class="lig"><i></i></p></div>' for x in FAH) + '</div>', 'exo')
 + boite(12, 196, 186, 34, ''.join(f'<div class="{"we" if i > 4 else ""}"><b>{a}</b><span>{b}</span></div>' for i, (a, b) in enumerate(JR)), 'jours')
 + boite(12, 238, 186, 42, "<h2>Donner rendez-vous</h2><p class='ph2'>Mir treffen eis Samschdeg ëm aacht Auer.</p><p>« On se retrouve samedi à huit heures. » Changez le jour et l'heure, et la phrase est à vous.</p>", 'clair'))

# 12-13 lecture
TXT = ["Moien! Ech heesche Léa. Ech wunnen zu Esch.", "Haut ass Samschdeg. Et ass sonneg. Ech huelen den Zuch an d'Stad.", "Ëm zéng Auer drénken ech e Kaffi.", "Duerno ginn ech op de Maart. Ech kafen Äppel a Kéis. Dat kascht néng Euro.", "Mëttes iessen ech mat mengem Frënd Tom. Mir iessen eng Zopp.", "Owes sinn ech midd, awer frou."]
GLO = [('haut', "aujourd'hui"), ('sonneg', 'ensoleillé'), ("an d'Stad", 'en ville'), ('duerno', 'ensuite'), ('de Maart', 'le marché'), ('Äppel', 'des pommes'), ('mëttes', 'à midi'), ('mäi Frënd', 'mon ami'), ('eng Zopp', 'une soupe'), ('owes', 'le soir'), ('awer frou', 'mais contente')]
c = f'<rect width="420" height="96" fill="{SOLEIL}"/><circle cx="330" cy="40" r="17" fill="#FFE59A"/>' + ville(66, '#E9A84A', 21, 420) + fleches(236, 76, '#C97C3A', .62) + ville(84, '#C97C3A', 9, 420) + f'<path d="M0 84H420V96H0Z" fill="{FONCE}"/>'
c += tram(196, 85, .9) + pp(LEA, 60, 74, 1) + pp(TOM, 112, 74, 1, inv=True) + m('arbre', 160, 72, 26, SAPIN, bord=False) + m('arbre', 372, 70, 30, SAPIN, bord=False) + m('banc', 400, 77, 18, NUIT, bord=False)
VF = [('Léa habite à Esch.', True), ('Elle prend le bus.', False), ('Elle boit un café à onze heures.', False), ('Elle achète des pommes et du fromage.', True), ('Elle paie sept euros.', False), ('Le soir, elle est fatiguée.', True)]
ban = 'position:absolute;left:0;top:0;width:210mm;height:96mm'
pages.append(svg('0 0 210 96', c, ban) + boite(12, 104, 120, 34, '<div class="rub st">Votre première lecture</div><h1 class="st" style="font-size:25pt;margin-top:2mm">Dem Léa säi Samschdeg</h1>') + boite(12, 142, 116, 138, ''.join(f'<p>{t}</p>' for t in TXT), 'lect')
 + boite(136, 108, 62, 142, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(svg('210 0 210 96', c, ban)
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 186, 110, 94, '<h2><span class="cr">✎</span> Et votre samedi ?</h2><p>Reprenez les phrases de Léa et changez ce qu\'il faut.</p>' + ''.join(f'<p class="lig"><b class="lb">{a}</b> <i></i></p>' for a in ['Ech heeschen', 'Ech huelen', 'Ech drénken', 'Ech kafen', 'Owes sinn ech']), 'exo')
 + boite(128, 186, 70, 94, "<h2>Le saviez-vous ?</h2><p>Au Luxembourg, le train, le tram et le bus sont <b>gratuits pour tout le monde</b> depuis le 29 février 2020. Seule la première classe du train reste payante.</p><p>Montez, installez-vous, et lisez les panneaux à voix basse : c'est une leçon offerte.</p>", 'jaune'))

# 14 mots croisés
DEF = dict(KAFFI='On le boit le matin', KÉIS='Il se fait avec du lait', BROUT='On le trouve à la boulangerie', AUER='On la regarde pour être ponctuel', APEL='Un fruit rond, rouge ou vert', TRAM='Il roule sur des rails, en ville', ZUCH='Il roule sur des rails, entre les villes', MAART='On y achète des légumes en plein air', SAMSCHDEG='Le jour de ce numéro', MERCI='Le mot qui fait toujours plaisir')
GX, PX_, LX, HX = croise(DEF)
num = numeros(PX_)
assert len(PX_) == len(DEF)
grillex = lambda sol=False: grille_croisee(GX, num, sol)
defs = lambda d: definitions(DEF, PX_, num, d)
EC = min(11.5, 180 / LX, 128 / HX)
pages.append(rub('Mots croisés', 'Dix mots du numéro', 'Les accents comptent : <b class="lb">é</b> et <b class="lb">e</b> sont deux lettres différentes.')
 + boite(12, 64, 186, 134, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(12, 206, 90, 74, '<h2>Horizontalement</h2>' + defs('h'), 'clair df') + boite(108, 206, 90, 74, '<h2>Verticalement</h2>' + defs('v'), 'clair df'))

# 15 à table
for w in ('Gromperekichelchen', 'Kachkéis', 'Bouneschlupp', 'Quetschentaart', 'Rieslingspaschtéit'): assert w in TRAD, w
PLT = [("d'Gromperekichelchen", 'la galette de pommes de terre', 'Dorée et croustillante. On en trouve sur les marchés et les fêtes.', SOLEIL), ("d'Bouneschlupp", 'la soupe aux haricots verts', 'Un plat simple, qui réchauffe en hiver.', '#A4D65E'), ('de Kachkéis', 'le fromage cuit', 'On le tartine sur du pain.', '#FFE59A'),
       ("d'Rieslingspaschtéit", 'le pâté au riesling', "Une croûte, de la viande et une gelée au vin blanc.", '#E9A84A'), ("d'Quetschentaart", 'la tarte aux quetsches', "Le dessert de la fin de l'été.", '#A98BD0')]
pages.append(rub('À table', 'Cinq spécialités à savoir commander', "Commencez par <b class='lb'>Ech hätt gär…</b>, puis choisissez.")
 + boite(12, 64, 116, 130, ''.join(f'<div><span style="background:{k}"></span><div><b class="lb">{a}</b><em>{b}</em><p>{t}</p></div></div>' for a, b, t, k in PLT), 'plats') + carte(6, 136, 66, 60, 3)
 + boite(136, 156, 62, 38, "<p><b>Kaffi</b> est aussi une carte du <b>Wuertduell</b>, notre jeu de cartes pour apprendre à deux.</p>")
 + boite(12, 202, 186, 78, "<h2>Une pause jeu : la Bataille des mots</h2><ol><li>Mélangez les cartes et faites deux paquets, faces cachées.</li><li>Chacun retourne une carte et lit son mot à voix haute.</li><li>Le mot le plus long gagne les deux cartes. <b class='lb'>Schockela</b> (9 lettres) bat <b class='lb'>Kaffi</b> (5 lettres).</li><li>Égalité ? Le premier qui dit le sens du mot en français emporte tout.</li></ol><p>Deux joueurs, cinq minutes. Pour essayer tout de suite, prenez les cartes des pages 9 et 10 : elles marchent aussi.</p>", 'jaune'))

# 16 solutions
sol = S('Page 5', num_l(f'{b}' for _, b in CMD)) + S('Page 6', ' · '.join(article(w) for w in REG)) + S('Page 7', num_l(t[3] for t in TROU)) + S('Page 8', ' · '.join(f'{w} : {NB.index(w)+1}' for (w,) in DEC) + '<br>' + ' · '.join(f'{n} : {NB[n-1]}' for n in ECR))
sol += S('Page 11', ' · '.join(heure_lb(*x) for x in FAH)) + S('Page 13', num_l('vrai' if v else 'faux' for _, v in VF))
pages.append(rub('Les solutions', 'Alors, ce samedi ?') + boite(12, 44, 118, 100, sol, 'sols') + boite(136, 44, 62, 100, '<h3>Page 14</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(True), f'width:62mm;height:{min(88, 62*HX/LX):.1f}mm'), 'sols')
 + boite(12, 152, 186, 72, APPLI, 'bleu')
 + boite(12, 232, 90, 26, "<h2>Pour continuer</h2><p>Le dictionnaire officiel, avec le son de chaque mot : <b>lod.lu</b></p>", 'clair') + boite(108, 232, 90, 26, "<h2>Dans le prochain numéro</h2><p><b class='lb'>Am Restaurant</b> : réserver, choisir, payer.</p>", 'jaune')
 + boite(12, 264, 172, 20, OURS + 'Transports : luxembourg.public.lu. ' + RELU, 'ours'))

ecrire(ICI, pages, 'Wuertschatz A1, n° 1')
