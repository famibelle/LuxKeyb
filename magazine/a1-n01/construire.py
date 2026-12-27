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
import jeux as G
pages = []
# 1 couverture
pages.append(couverture(('#0E5C73', '#FFF6E0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en luxembourgeois', 'N° 1 · Décembre 2026 · Mensuel · Gratuit', 'Un samedi en ville', ['À la boulangerie', 'Le n qui disparaît', 'Douze mots à trouver'], 'stad_haut', 0,
    sol(98, 286, 70) + tram(98, 220, 142)))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Se saluer, se présenter'), (4, 'Une scène, six répliques', 'À la boulangerie'), (6, 'La règle du numéro', 'Le n qui disparaît'), (7, 'Quatre verbes pour tout dire', 'Être, avoir, aller, prendre'), (8, 'Les nombres', 'Compter et payer'),
       (9, 'La grande image', 'Un samedi en ville'), (11, "L'heure et les jours", 'Prendre rendez-vous'), (12, 'Votre première lecture', 'Le samedi de Léa'), (14, 'Mots croisés et solutions', 'Dix mots du numéro'), (15, 'La carte du numéro', 'Hummer, et Belval'), (16, 'Notre application', 'Le défi du mois')]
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
 + bulle('Moien! Ech heesche Léa.<br>Wéi heeschs du?', 'left:65mm;bottom:145mm', 210, 297, (69, 152), (75.5, 152), (61.5, 161.5), (0, -1))
 + bulle('Ech heeschen Tom.<br>Wou wunns du?', 'right:70mm;top:153.5mm', 210, 297, (140, 158.5), (140, 163.5), (148.6, 161), (-1, 0))
 + bulle('Ech wunnen zu Esch. An du?', 'left:65mm;top:174.5mm', 210, 297, (69, 174.5), (75.5, 174.5), (61.5, 164.5), (0, 1))
 + bulle('Ech wunnen zu Miersch.', 'right:66mm;top:191mm', 210, 297, (132, 191), (138.5, 191), (149, 165.5), (0, 1))
 + boite(12, 222, 90, 58, "<h2>Ce qu'ils disent</h2><p>Bonjour ! Je m'appelle Léa. Comment t'appelles-tu ?<br>Je m'appelle Tom. Où habites-tu ?<br>J'habite à Esch. Et toi ?<br>J'habite à Mersch.</p>", 'clair')
 + boite(108, 222, 90, 58, '<h2><span class="cr">✎</span> À vous</h2><p class="lig">Ech heeschen <i></i></p><p class="lig">Ech wunnen zu <i></i></p><p class="pt">Avec une personne que vous vouvoyez, dites : <b class="lb">Wéi heescht Dir?</b></p>', 'clair'))

# 4-5 la scène
PAN = [("d", "Moien! Wat kritt Dir?", "Bonjour ! Que désirez-vous ?"), ("g", "Moien! Ech hätt gär zwee Croissanten, wannechgelift.", "Bonjour ! Je voudrais deux croissants, s'il vous plaît."),
       ("d", "Soss nach eppes?", "Et avec ceci ?"), ("g", "Jo, e Kaffi, wannechgelift.", "Oui, un café, s'il vous plaît."), ("d", "Dat mécht siwen Euro.", "Cela fait sept euros."), ("g", "Merci, äddi!<br>E schéine Weekend!", "Merci, au revoir ! Bon week-end !")]
ETAL = {0: [('petit_pain', 48)], 1: [('petit_pain', 45), ('petit_pain', 56)], 2: [('petit_pain', 45), ('petit_pain', 56)], 3: [('cafe', 47)], 4: [('cafe', 44)], 5: []}
def case(i, l):
    o = ''.join(f'<path d="M{x} -21H{x+9}V-13.5Q{x+4.5} -8.5 {x} -13.5Z" fill="{ROUGE if k % 2 else "#FFFDF5"}" stroke="{KRAFT}" stroke-width=".6"/>' for k, x in enumerate(range(0, 90, 9)))
    o += pp(VEND, 69, 51, .74, inv=True, geste='servir' if i > 3 else 'bas') + pp(LEA, 24 if i == 5 else 20, 60, .82, geste={1: 'parler', 3: 'parler', 5: 'salut'}.get(i, 'bas')) + bois('M38 56H91V67H38Z') + bois('M36 52.6H91V57H36Z', '#B9773F')
    return pan(i + 1, *PAN[i], 'stad_commun', o + ''.join(piece(n, x, 48, 11, '#D99A3E' if n != 'cafe' else '#FFFDF5') for n, x in ETAL[i]), '62% 100%', (34.6, 54) if i == 5 else None)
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
MEMO = ('UNITED', 'ZOHA'); assert set(''.join(MEMO).lower()) == set(GARDE) - set('äéëöü')      # la formule dit exactement la règle
def cases(mot, c=9):          # une voyelle sur une case pleine, une consonne sur une case claire : on retrouve les deux groupes dans la formule
    return '<div style="display:flex;gap:1.4mm">' + ''.join(f'<span style="width:{c}mm;height:{c}mm;line-height:{c-.8}mm;text-align:center;font:700 {c*1.75:.0f}pt/{c-.8}mm Lora;border:.4mm solid var(--acc);' + ('background:var(--acc);color:#fff' if x.lower() in 'aeiou' else 'background:#fff;color:var(--acc)') + f'">{x}</span>' for x in mot) + '</div>'
REG = ['Tram', 'Kaffi', 'Apel', 'Kéis', 'Hond', 'Maart', 'Dag', 'Vëlo']
pages.append(rub('La règle du numéro', 'Le n qui disparaît', "Pourquoi dit-on <b class='lb'>den Zuch</b>, mais <b class='lb'>de Bus</b> ? Tout dépend de la lettre qui suit.")
 + boite(12, 60, 186, 66, f"<div style='display:flex;gap:8mm;margin-bottom:3mm'><div><p style='margin:0 0 1mm'><b>Les voyelles</b></p>{cases('aeiou')}</div><div><p style='margin:0 0 1mm'><b>Cinq consonnes</b></p>{cases('dtznh')}</div></div><p style='margin-bottom:2.4mm'>Devant ces lettres, le <b>n</b> à la fin du mot <b>reste</b>. Devant presque toutes les autres, il <b>tombe</b>, à l'oral comme à l'écrit. Les voyelles à accent comptent aussi.</p><div style='display:flex;gap:6mm;align-items:center'><p style='margin:0;line-height:1.2'><b>Pour les retenir,</b><br>une formule :</p>{cases(MEMO[0], 11)}{cases(MEMO[1], 11)}</div>", 'jaune')
 + boite(12, 133, 186, 62, ''.join(expl(*x) for x in paire), 'exs')
 + boite(12, 204, 120, 76, '<h2><span class="cr">✎</span> <b class="lb">De</b> ou <b class="lb">den</b> ?</h2><div class="reg">' + ''.join(f'<p class="lig"><i></i> <b class="lb">{w}</b></p>' for w in REG) + '</div>', 'exo')
 + boite(138, 204, 60, 76, "<h2>Pas de panique</h2><p>Si vous oubliez la règle, tout le monde vous comprend. Écoutez, répétez : l'oreille s'habitue vite.</p><p class='pt'>Devant un mot féminin ou neutre, c'est encore plus simple : <b class='lb'>d'Kaz</b>, <b class='lb'>d'Haus</b>.</p>", 'clair'))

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

# 9-10
CARTES = [('cafe', 'Kaffi', 'le café'), ('petit_pain', 'Brout', 'le pain'), ('fromage', 'Kéis', 'le fromage'), ('eau', 'Waasser', "l'eau"), ('pomme', 'Apel', 'la pomme'), ('horloge', 'Auer', "l'heure, la montre"),
          ('train', 'Zuch', 'le train'), ('tram', 'Tram', 'le tram'), ('bus', 'Bus', 'le bus'), ('boutique', 'Buttek', 'le magasin'), ('maison', 'Haus', 'la maison'), ('livre', 'Buch', 'le livre')]
PHR = ['Ech drénken e Kaffi.', 'Ech kafen e Brout.', 'Ech iesse gär Kéis.', 'E Glas Waasser, wannechgelift.', 'Ech kafen en Apel.', 'Wéi vill Auer ass et?', 'Ech huelen den Zuch.', 'Ech huelen den Tram.', 'Ech huelen de Bus.', 'De Buttek ass kleng.', "D'Haus ass grouss.", "D'Buch ass gutt."]
PHR = [('wëlls de e klenge Biscuit bei däi Kaffi?', 'Tu veux un petit biscuit avec ton café ?'), ('ech hunn de Muere frëscht Brout kaaft', "J'ai acheté du pain frais ce matin."), ('fir den Owend hunn ech Kéis matbruecht', "Pour ce soir, j'ai apporté du fromage."), ('ech drénke just e Glas Waasser', "Je bois juste un verre d'eau."), ('wëlls de e Stéck vu mengem Apel?', 'Tu veux un morceau de ma pomme ?'), ('meng Auer ass futti, ech hu se bei den Auermécher gedroen', "Ma montre est cassée, je l'ai apportée chez l'horloger."), ('den Depart vum Zuch ass ëm aacht Auer', 'Le départ du train est à huit heures.'), ('den Tram hält virun der BNL', "Le tram s'arrête devant la BNL."), ("ech huelen de Bus fir op d'Gare", 'Je prends le bus pour aller à la gare.'), ('bréng nach e Liter Mëllech aus dem Buttek mat!', 'Rapporte encore un litre de lait du magasin !'), ('dat Haus ass eenzeg a senger Aart', 'Cette maison est unique en son genre.'), ('ech liese grad e spannend Buch', 'Je suis en train de lire un livre captivant.')]
IMAGES = dict(Waasser=G.A.verre)
pages += G.grande('un samedi en ville', 'Douze mots se cachent dans cette image. Dites-les à voix haute, puis trouvez leur numéro.', [(w, re.sub(r"^(?:l'|le |la )", '', f).replace(', la ', ', '), IMAGES.get(w, d), *PHR[i]) for i, (d, w, f) in enumerate(CARTES)], G.s_ville(), 'a1-n01', "L'un donne un numéro, l'autre dit le mot. Au bout de six, on échange.")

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
carte_du_numero('Hummer', 'marteau', 'chassecroise', {3: 1})
pages.append(rub('La carte du numéro', 'Hummer, et Belval', h=106, pos='50% 40%')
 + carte_lue('hummer', 136, 42, 50, ('force', 'scene', 'nature', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 6', 'Ses six lettres.'), ('La scène', 'Belval, le soir.'), ('Nom masculin', '<b class="lb">den Hummer</b>'), ('Le jeu', 'Wuertplaz, Difficile.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 68, f"""<h2>Derrière la carte, un vrai lieu</h2><p>Belval est à Esch-sur-Alzette, dans le sud du pays. Ici, il y avait une grande usine : <b class="lb">{article('Schmelz')}</b>. On y fabriquait de l'acier.</p><p>En 1997, le dernier haut fourneau s'arrête. Mais deux hauts fourneaux sont restés debout.</p><p style="margin:0">Aujourd'hui, les étudiants passent à leurs pieds : l'université est à Belval. <b>À voir sur place :</b> les tours de métal, comme sur la carte.</p>""", 'clair', 'font-size:12.6pt')
 + boite(140, 141, 58, 68, '<h2>Trois dates</h2>' + reperes_lieu([('1912', "La grande usine est prête."), ('1997', "Le dernier haut fourneau du pays s'arrête."), ('2014', 'Un haut fourneau ouvre aux visiteurs.')], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, """<h2>À retenir</h2><p><b class="lb">Ech wunnen um Belval.</b><br>J'habite à Belval.</p><p style='margin:0'><b class="lb">Schlo dech net mam Hummer op den Daum!</b><br>Ne te tape pas sur le pouce avec le marteau !</p>""", 'jaune', 'font-size:11.4pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Ajoutez-la à votre carnet</h2>" + flashcode('a1-n01', 'Hummer') + "<p style='margin:0'>Dans l'application, ouvrez votre carnet, touchez <b>Recevoir</b> et visez ce code.</p>", 'clair avecqr', 'font-size:11.8pt')
 + boite(12, 265, 186, 16, "<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Chacun choisit en secret un mot de la page 9, puis le dit à voix haute. Le plus long l'emporte.</p>", 'jaune'))

# 16 l'application : un défi avec les mots du numéro. 21 touches pour 44 caractères : compté par docs/simulateur.html (à recompter si la phrase change)
PHRASE = 'Ech hätt gär zwee Croissanten, wannechgelift'; assert len(PHRASE) == 44 and PHRASE in PAN[1][1]
pages.append(promo('a1-n01', 'stad_haut', 'Vous le parlez un peu ?<br>Écrivez-le.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'La boulangerie', svg('-16.5 -60 34 34', pp(VEND, 0, 0, 1)), '<p class="lb">Moien! Wat kritt Dir?</p>', 'Ech hätt gär zwee Croissanten, <u>wann</u>',
    '<p>Commandez vos croissants par message :</p><p><b class="lb">' + PHRASE + '.</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 21, PHRASE,
    '<p><b>Le mois prochain :</b> Am Restaurant</p><p>famibelle.github.io/LuxKeyb</p>'))

SUITE = [('', ''), ('', ''), ('gelle_fra_commun', 'Parler'), ('stad_commun', 'Lire'), ('', 'Commander'), ('rout_breck_commun', 'Comprendre'), ('nei_breck_commun', 'Conjuguer'), ('fouer_commun', 'Compter'), ('', 'Chercher'), ('', 'Réviser'),
         ('ourdall_commun', 'Parler'), ('stad_commun', 'Lire'), ('nei_breck_commun', 'Écrire'), ('mellerdall_commun', 'Jouer'), ('belval_commun', 'Découvrir'), ('gelle_fra_commun', '')]
ecrire(ICI, pages, 'Wuertschatz A1, n° 1', SUITE)
