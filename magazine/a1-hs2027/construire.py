#!/usr/bin/env python3
"""Hors-série 2027 du magazine pour adultes débutants (A1), le Nouvel An : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a1-hs2027

Conjugaisons, genres et sens viennent du dictionnaire ; les solutions sortent des mêmes données que les exercices."""
import sys, json, re, random, math, calendar
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
from personnages import en_hiver
AN = 2027
maj = lambda p, fin='.': p[0].upper() + p[1:] + ('' if p[-1] in '!?' else fin)
FR = lambda t: f'<span style="color:#33475C">{t}</span>'
SUJETS.update({'Six vœux à offrir': ('cadeau', '#C41627', 25), 'Dire la date': ('calendrier', '#C41627', 24), 'Quatre verbes pour souhaiter': '', 'Wéini hues du Gebuertsdag?': ('gateau', '#C41627', 25), 'Dix mots de janvier': ('crayon', '#E8A02E', 25), 'Chez la voisine': ('maison', '#C41627', 25)})
pages = []

# 1 couverture
def an(x, y, pt, l):
    t = lambda a: f'<text x="{x}" y="{y}" text-anchor="middle" font-size="{pt}" font-weight="700" textLength="{l}" lengthAdjust="spacingAndGlyphs" style="font-family:Lora;font-variant-numeric:lining-nums" {a}>{AN}</text>'
    return ('<g transform="translate(2.4 2.6)">' + t('fill="#0A1020" opacity=".55" filter="url(#uflou)"') + '</g><g transform="translate(.8 1.4)">' + t(f'fill="{TRANCHE}" stroke="{TRANCHE}" stroke-width=".8"') + '</g>'
            + t('fill="#FFE9A6"') + '<g transform="translate(.5 .6)">' + t('fill="#F5B92E"') + '</g>' + t('fill="url(#ugrain)" opacity=".13" style="mix-blend-mode:multiply"'))
NEIGE = 'M-4 284C20 280 44 285 72 283S120 281 146 284S190 280 214 283V301H-4Z'
lod("mir wënschen Iech e gudde Rutsch an d'neit Joer!")
pages.append(couverture(('#0E5C73', '#FFD76A', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en luxembourgeois', f'Hors-série {AN} · Gratuit', 'E gudde Rutsch!', ['Souhaiter la bonne année', 'Dire la date en luxembourgeois', f'Le calendrier {AN} à détacher'], 'stad_nouvelan_haut', 0,
    en_hiver(LEA, 68, 247, 1.42, '#F2B632', geste='salut') + en_hiver(TOM, 144, 247, 1.42, '#C41627', True, 'salut') + an(105, 284, 62, 172)
    + f'<path d="{NEIGE}" transform="translate(0 -1.6)" fill="#0A1020" opacity=".25"/><path d="{NEIGE}" fill="#F4F7FF"/>'))

# 2 édito et sommaire
SOM = [(3, 'Premiers mots', 'Six vœux à offrir'), (4, 'Une scène, six répliques', 'Chez la voisine'), (6, 'La règle du numéro', 'Dire la date'), (7, 'Quatre verbes pour souhaiter', 'Souhaiter, fêter, venir, dire'), (8, f'Le calendrier {AN}', 'À détacher, avec les fêtes du pays'),
       (9, 'Douze cartes à découper', "Les mois de l'année"), (11, 'Les âges et les anniversaires', "Compter jusqu'à cent"), (12, 'Lecture', "Le jour de l'An de Léa"), (14, 'Mots croisés et solutions', 'Dix mots de janvier'), (15, 'La carte du numéro', 'Merci, et le Dumontshaff'), (16, 'Notre application', 'Le défi du numéro')]
pages.append('<div class="colonne">' + decor('stad_hiver_nuit', 'width:100%;height:100%;display:block', '36% 100%') + svg('0 0 70 297', en_hiver(TOM, 34, 293, 1.1, '#C41627', geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, '<div class="moien">Moien !</div><p class="gd">Le 1er janvier, il suffit de quelques mots pour faire plaisir : au voisin, à une collègue, à la boulangère. Ce numéro spécial vous les donne. Et parce qu\'une année commence, il vous apprend aussi à en nommer chaque jour.</p>')
 + boite(76, 66, 122, 158, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>souhaiter la bonne année</li><li>répondre à un vœu</li><li>dire la date</li><li>parler d'un anniversaire</li><li>compter jusqu'à cent</li></ul>", 'clair')
 + boite(10, 122, 52, 96, '<h2>Mode d\'emploi</h2><p><b class="lb">En rouge</b>, le luxembourgeois. Lisez-le toujours à voix haute.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 14.</p><p>Pour chercher un mot et l\'entendre : <b>lod.lu</b></p>', 'clair')
 + mentions(227, 52, "Mots, conjugaisons et une partie des phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public et CC0. Fêtes et jours fériés : luxembourg.public.lu.", 'Lora et Source Sans 3', 76, 122, 'oursclair'))

# 3 six vœux
lod('Merci, gläichfalls!')
VOEUX = [('E gudde Rutsch!', 'bon passage, avant minuit'), ('Alles Guddes!', 'tous mes vœux'), ('Vill Gléck!', 'beaucoup de bonheur'), ('Eng gutt Gesondheet!', 'une bonne santé'), ('Am neie Joer!', 'pour la nouvelle année'), ('Merci, gläichfalls!', 'merci, à vous aussi')]
pages.append(rub('Premiers mots', 'Six vœux à offrir', "Assemblez-les : <b class='lb'>Alles Guddes am neie Joer!</b> « Bonne année ! »")
 + boite(12, 66, 186, 62, ''.join(f'<div><b style="font-size:16.5pt">{a}</b><span>{b}</span></div>' for a, b in VOEUX), 'six')
 + fenetre(12, 134, 186, 80, 'stad_hiver_nuit', en_hiver(LEA, 38, 75, 1.05, '#F2B632') + en_hiver(TOM, 148, 75, 1.05, '#C41627', True), '40% 100%')
 + bulle('Alles Guddes am neie Joer, Tom!', 'left:65mm;bottom:141mm', 210, 297, (69, 156), (75.5, 156), (61, 171.5), (0, -1))
 + bulle('Merci, gläichfalls, Léa!', 'right:66mm;top:162mm', 210, 297, (144, 165.5), (144, 170), (149.2, 171.5), (-1, 0))
 + bulle('Vill Gléck am neie Joer!', 'left:65mm;top:181mm', 210, 297, (69, 181), (75.5, 181), (61, 174.5), (0, 1))
 + bulle('An eng gutt Gesondheet!', 'right:66mm;top:197mm', 210, 297, (132, 197), (138.5, 197), (149.4, 175.5), (0, 1))
 + boite(12, 222, 90, 58, "<h2>Ce qu'ils disent</h2><p>Tous mes vœux pour la nouvelle année, Tom !<br>Merci, à toi aussi, Léa !<br>Beaucoup de bonheur pour la nouvelle année !<br>Et une bonne santé !</p>", 'clair')
 + boite(108, 222, 90, 58, '<h2><span class="cr">✎</span> À vous</h2><p>On vous dit : <b class="lb">Alles Guddes am neie Joer!</b> Que répondez-vous ?</p><p class="lig" style="margin-bottom:2mm;min-height:6mm"><i></i></p><p style="margin:0">Et le 31 décembre, en partant ?</p><p class="lig" style="margin:0;min-height:7mm"><i></i></p>', 'clair'))

# 4-5 la scène
lod('et ass kal dobaussen, déi däi Parka un!')
PAN = [('g', 'Alles Guddes am neie Joer,<br>Madame Weber!', 'Tous mes vœux pour la nouvelle année, madame Weber !'), ('d', 'Merci, gläichfalls, Léa!', 'Merci, à vous aussi, Léa !'),
       ('g', 'Ech hunn e Kuch fir Iech.', "J'ai un gâteau pour vous."), ('d', 'Oh, merci!<br>Dat ass awer léif!', "Oh, merci ! C'est vraiment gentil !"),
       ('d', 'Kommt eran,<br>et ass kal dobaussen!', 'Entrez, il fait froid dehors !'), ('g', 'Gär! Ech hunn zéng Minutten.', "Volontiers ! J'ai dix minutes.")]
# un gâteau rond, nappé de sucre, sur son assiette
GATEAU = ('<g transform="translate(43 50)"><ellipse cy="4.6" rx="11" ry="2" fill="#10202A" opacity=".18"/><ellipse cy="3.6" rx="10.6" ry="2" fill="#fff" stroke="#8FA3B8" stroke-width=".4"/><path d="M-8-4V2.4Q0 6 8 2.4V-4Z" fill="#B9773F" stroke="#7A4A22" stroke-width=".4"/><path d="M-8 -.6Q0 3 8 -.6V.8Q0 4.4-8 .8Z" fill="#C41627"/>'
          '<path d="M-8.4-4.4Q-8.4-7 0-7T8.4-4.4V-2.6Q7-.4 5.8-2.2Q4 .6 2.4-1.6Q.4 1.2-1.4-1.6Q-3.4 .6-5-2Q-6.8-.2-8.4-2.6Z" fill="#FFFBF0" stroke="#D9C9A5" stroke-width=".4"/>' + ''.join(f'<circle cx="{x}" cy="{y}" r="1.1" fill="#C41627"/>' for x, y in ((-5, -5), (-1.7, -5.7), (1.7, -5.7), (5, -5), (0, -4))) + '</g>')
def case(i):
    porte = bois('M48 -20H93V67H48Z', '#8A4B2A') + f'<path d="M53 -20H88V67H53Z" fill="{"#F6C765" if i > 3 else "#2F6B4F"}" stroke="#2A1A0C" stroke-width=".7"/>'
    o = porte + pp(DAME, 70, 58, .82, inv=True, geste='montrer' if i == 4 else 'bas') + en_hiver(LEA, 20, 60, .82, '#F2B632', geste={0: 'salut', 5: 'salut'}.get(i, 'parler' if i == 2 else 'bas'))
    o += bois('M-3 57H93V67H-3Z', '#8C93A6') + '<path d="M-3 53.6Q6 51.6 18 53.2T44 52.8T70 53.4T93 52.6V58.4Q84 61 76 58.6T56 59.4T34 58.4T14 59.8T-3 58.6Z" fill="#F7FAFF" stroke="#C3CEE2" stroke-width=".4"/>'
    if i in (2, 3): o += GATEAU
    return pan(i + 1, *PAN[i], 'stad_hiver', o, '20% 100%', {0: (34.6, 54), 5: (34.6, 54)}.get(i, (30.8, 54) if PAN[i][0] == 'g' else (60.4, 53)))
pages.append(rub('Une scène, six répliques', 'Chez la voisine', "Le matin du 1er janvier, Léa sonne à la porte d'à côté.", h=52) + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
lod('ech wënschen Iech e gudden Appetit!')
CMD = [('un bon passage', 'e gudde Rutsch'), ('beaucoup de bonheur', 'vill Gléck'), ('une bonne santé', 'eng gutt Gesondheet'), ('un bon appétit', 'e gudden Appetit')]
pages.append('<i data-titre="Chez la voisine, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 128, 90, 66, '<h2>La phrase à retenir</h2><p class="ph" style="font-size:22pt">Ech wënschen Iech…</p><p>« Je vous souhaite… » Ajoutez votre vœu, et la phrase est complète. À une personne que vous tutoyez, dites : <b class="lb">Ech wënschen dir…</b></p>', 'jaune')
 + boite(108, 128, 90, 66, "<h2>Un petit cadeau</h2><p>Au Luxembourg, les enfants reçoivent un petit cadeau au Nouvel An : des douceurs, ou un peu d'argent. Il vient des grands-parents, du parrain ou de la marraine.</p><p>Il s'appelle <b class=\"lb\">e neit Jäerchen</b>, « un petit nouvel an ».</p>", 'clair')
 + boite(12, 202, 186, 78, '<h2><span class="cr">✎</span> Souhaitez-le à votre voisin</h2>' + ''.join(f'<p class="lig"><span>{i}. {a}</span><b class="lb">Ech wënschen Iech</b> <i></i></p>' for i, (a, _) in enumerate(CMD, 1)), 'exo'))

# 6 la règle : dire la date
lod('am Lëtzebuergeschen hëlt ee beim Datum Ordinalzuelen')
DIT = 'éischten zweeten drëtten véierten fënneften sechsten siwenten aachten néngten zéngten eeleften zwieleften dräizéngten véierzéngten fofzéngten siechzéngten siwwenzéngten uechtzéngten nonzéngten zwanzegsten eenanzwanzegsten zweeanzwanzegsten dräianzwanzegsten véieranzwanzegsten fënnefanzwanzegsten sechsanzwanzegsten siwenanzwanzegsten aachtanzwanzegsten nénganzwanzegsten drëssegsten eenandrëssegsten'.split()
DE = {n for n, w in enumerate(DIT, 1) if w[0] not in GARDE}
assert len(DIT) == 31 and DE == {4, 5, 6, 7, 14, 15, 16, 17, 24, 25, 26, 27}                        # la règle dite sur la page
dat = lambda n: ('de' if n in DE else 'den') + f' {n}.'
for m in re.finditer(r'\b(den?) (\d+)\. (?:Januar|Februar|Mäerz|Abrëll|Mee|Juni|Juli|August|September|Oktober|November|Dezember)', ' | '.join(LOD)):   # et le dictionnaire la suit
    assert (m[1] == 'de') == (int(m[2]) in DE), m[0]
def jour31(n):
    if n > 31: return '<span></span>'
    f = n in DE
    return f'<span style="height:8.4mm;text-align:center;font:700 14pt/8mm Lora;border:.4mm solid var(--acc);{"background:var(--acc);color:#fff" if f else "background:#fff;color:var(--acc)"}">{n}</span>'
tableau = '<div style="display:grid;grid-template-columns:repeat(10,1fr);gap:1.2mm">' + ''.join(jour31(n) for n in range(1, 32)) + '</div>'
ex6 = [(lod('de 6. Januar ass Dräikinneksdag'), 'de 6.', "Le 6 janvier, c'est l'Épiphanie.", False), (lod('de Lëtzebuerger Nationalfeierdag gëtt den 23. Juni gefeiert'), 'den 23.', 'La fête nationale se fête le 23 juin.', True),
       (lod('de 6. Dezember ass Kleeserchersdag'), 'de 6.', "Le 6 décembre, c'est la Saint-Nicolas.", False), (lod('de meteorologesche Summerufank ass ëmmer den éischte Juni'), 'den éischte', "Le début de l'été météorologique est toujours le 1er juin.", True)]
EXD = [3, 5, 8, 14, 17, 22, 26, 30]
pages.append(rub('La règle du numéro', 'Dire la date', "On dit <b class='lb'>den 1. Januar</b>, mais <b class='lb'>de 6. Januar</b>. Pourquoi ?")
 + boite(12, 60, 186, 84, tableau + "<p style='margin:3mm 0 1.6mm'>Le mot change avec le nombre <b>que l'on prononce</b>. C'est encore le <b>n</b> qui disparaît : il tombe devant <b class='lb'>véier</b>, <b class='lb'>fënnef</b>, <b class='lb'>sechs</b> et <b class='lb'>siwen</b>, et reste devant les autres.</p><p style='margin:0'><b>Pour le retenir :</b> regardez le tableau. Les cases pleines, avec <b class='lb'>de</b>, forment un bloc : <b>4, 5, 6, 7</b>, à chaque ligne. Partout ailleurs, c'est <b class='lb'>den</b>.</p>", 'jaune')
 + boite(12, 151, 186, 58, ''.join(f'<div class="ex {"oui" if g else "non"}"><p style="font-size:12.6pt">{maj(p).replace(s, "<b>" + s + "</b>").replace(maj(s, ""), "<b>" + maj(s, "") + "</b>")}</p><span>{t}</span></div>' for p, s, t, g in ex6), 'exs')
 + boite(12, 215, 104, 66, '<h2><span class="cr">✎</span> <b class="lb">De</b> ou <b class="lb">den</b> ?</h2><div class="reg">' + ''.join(f'<p class="lig" style="margin-bottom:2.6mm"><i></i> <b class="lb">{n}. Januar</b></p>' for n in EXD) + '</div>', 'exo')
 + boite(122, 215, 76, 66, "<h2>À voix haute</h2><p>Le point après le chiffre se lit : 6. se dit « sixième ».</p><p>De 1 à 3 : <b class='lb'>éischten</b>, <b class='lb'>zweeten</b>, <b class='lb'>drëtten</b>. Puis on ajoute <b class='lb'>ten</b> : <b class='lb'>sechsten</b>. Et <b class='lb'>sten</b> dès 20 : <b class='lb'>zwanzegsten</b>.</p>", 'clair', 'font-size:12.4pt;line-height:1.25'))

# 7 quatre verbes
PRO = ['ech', 'du', 'hien, si, hatt', 'mir', 'dir', 'si']
VB = [('WENSCHEN1', 'wënschen', 'souhaiter'), ('FEIEREN1', 'feieren', 'fêter'), ('KOMMEN1', 'kommen', 'venir'), ('SOEN1', 'soen', 'dire')]
CONJ = {w: [re.sub(r'\s*\(.*?\)', '', f) for f in IDENT[k]['v']['pres'].split('|')] for k, w, _ in VB}
lod('mir feieren dëst Joer Silvester mat eise Frënn')
TROU = [('Ech', 'wënschen', 0, 'Iech vill Gléck.', 'Je vous souhaite beaucoup de bonheur.'), ('Mir', 'feieren', 3, 'Silvester.', 'Nous fêtons la Saint-Sylvestre.'), ('Wéini', 'kommen', 1, 'du?', 'Quand viens-tu ?'), ('Hatt', 'soen', 2, 'Merci.', 'Elle dit merci.'),
        ('Hien', 'feieren', 2, 'haut.', "Il fait la fête aujourd'hui."), ('Dir', 'soen', 4, 'Äddi.', 'Vous dites au revoir.'), ('Si', 'kommen', 5, 'e Samschdeg.', 'Ils viennent samedi.'), ('Du', 'wënschen', 1, 'mir Gléck.', 'Tu me souhaites bonne chance.')]
pages.append(rub('Conjugaison', 'Quatre verbes pour souhaiter', "Souhaiter, fêter, venir, dire : avec eux, vous passez tout le mois de janvier.")
 + boite(12, 66, 186, 92, '<table class="conj"><tr><th></th>' + ''.join(f'<th>{w}<span>{f}</span></th>' for _, w, f in VB) + '</tr>' + ''.join(f'<tr><td>{p}</td>' + ''.join(f'<td>{CONJ[w][i]}</td>' for _, w, _ in VB) + '</tr>' for i, p in enumerate(PRO)) + '</table>')
 + boite(12, 166, 186, 86, '<h2><span class="cr">✎</span> Complétez</h2><div class="trous">' + ''.join(f'<p class="lig"><b class="lb">{a}</b> <i></i> <b class="lb">{b}</b><small>{f}</small></p>' for a, _, _, b, f in TROU) + '</div>', 'exo')
 + boite(12, 258, 186, 22, "<p>Deux verbes changent en route : <b class='lb'>ech kommen</b>, mais <b class='lb'>du kënns</b> ; <b class='lb'>ech soen</b>, mais <b class='lb'>du sees</b>. Avec <b class='lb'>wënschen</b> et <b class='lb'>feieren</b>, seule la fin bouge.</p>", 'clair'))

# 8 le calendrier : dates fixes, et dates mobiles comptées depuis Pâques ; jours fériés vérifiés sur luxembourg.public.lu
import datetime as dt
PAQUES = dt.date(2027, 3, 28); mob = lambda n: (PAQUES + dt.timedelta(n)).timetuple()[1:3]
MOIS = 'Januar Februar Mäerz Abrëll Mee Juni Juli August September Oktober November Dezember'.split()
MOISF = 'janvier février mars avril mai juin juillet août septembre octobre novembre décembre'.split()
FERIE = {(1, 1): 'Neijoerschdag', mob(1): 'Ouschterméindeg', (5, 1): 'Dag vun der Aarbecht', mob(39): 'Christi Himmelfaart', (5, 9): 'Europadag', mob(50): 'Päischtméindeg', (6, 23): 'Nationalfeierdag', (8, 15): 'Léiffrawëschdag', (11, 1): 'Allerhellegen', (12, 25): 'Chrëschtdag', (12, 26): 'Stiefesdag'}
assert set(FERIE) == {(1, 1), (3, 29), (5, 1), (5, 9), (5, 6), (5, 17), (6, 23), (8, 15), (11, 1), (12, 25), (12, 26)}      # la liste officielle pour 2027
FETE = {(1, 6): 'Dräikinneksdag', (2, 2): 'Liichtmëssdag', mob(-42): 'Buergsonndeg', mob(-21): 'Bretzelsonndeg', mob(0): 'Ouschteren', mob(51): 'Sprangpressessioun', (6, 13): 'Mammendag', (12, 6): 'Kleeserchersdag', (12, 31): 'Silvester'}
assert all(dt.date(AN, *k).weekday() == 6 for k in (mob(-42), mob(-21), (6, 13)))
def mois(m):
    o = ''.join(f'<i>{j}</i>' for j in ('Mé', 'Dë', 'Më', 'Do', 'Fr', 'Sa', 'So')) + '<u></u>' * dt.date(AN, m, 1).weekday()
    for n in range(1, calendar.monthrange(AN, m)[1] + 1): o += f'<span class="{"f" if (m, n) in FERIE else "t" if (m, n) in FETE else ""}">{n}</span>'
    noms = sorted((k[1], v) for d in (FERIE, FETE) for k, v in d.items() if k[0] == m)
    return f'<div class="ms"><h3>{MOIS[m-1]} <small>{MOISF[m-1]}</small></h3><div class="gr">{o}</div><p>' + ' '.join(f'<span><b>{n}</b> {v}</span>' for n, v in noms) + '</p></div>'
import adultes; adultes.CSS += '.cal{display:grid;grid-template-columns:repeat(3,1fr);gap:2.4mm 5mm;grid-auto-rows:56.4mm;overflow:hidden}.ms{border-top:.6mm solid var(--acc);padding-top:.8mm}.ms h3{font:700 14pt/1.1 Lora;color:var(--acc);margin:0 0 .8mm}.ms small{font:400 10pt SS;color:#4A4234}.gr{display:grid;grid-template-columns:repeat(7,1fr);text-align:center;font-size:11.4pt;line-height:5.15mm}.gr i{font-style:normal;font-weight:700;font-size:9pt;color:#4A4234}.gr span{height:5.15mm;margin:0 .9mm;box-sizing:border-box}.gr .f{background:var(--exo);color:#fff;font-weight:700}.gr .t{border:.35mm solid var(--exo);line-height:4.45mm;font-weight:700}.ms p{margin:1mm 0 0;font-size:9.2pt;line-height:1.16;color:#33260F}.ms p b{color:var(--exo)}.ms p span{margin-right:1.4mm;white-space:nowrap}.ms:nth-child(5) p{font-size:8.6pt;line-height:1.12;margin-top:.4mm}.ms:nth-child(5) p span{margin-right:1mm}'
pages.append(rub('À détacher ou à photocopier', f'Mäi Kalenner {AN}') + boite(12, 42, 186, 7, '<p style="font-size:11pt;margin:0"><b style="background:var(--exo);color:#fff;padding:0 1.4mm">1</b> jour férié légal &nbsp; <b style="border:.35mm solid var(--exo);padding:0 1.2mm">2</b> fête ou tradition. De <b class="lb">Méindeg</b>, lundi, à <b class="lb">Sonndeg</b>, dimanche.</p>') + boite(12, 50, 186, 233, ''.join(mois(m) for m in range(1, 13)), 'cal'))

# 9-10 les douze mois à découper, sens au dos (colonnes retournées)
OBJETS.update(lampe='#F2A81D', oeuf_paques='#C41627', coquelicot='#C41627', drapeau='#C41627', parasol='#E08A1E', cartable='#8E4A2A', automne='#B8561C', soupe='#B8472F', cadeau='#C41627')
IMG = 'flocon lampe oeuf_paques pluie coquelicot drapeau soleil parasol cartable automne soupe cadeau'.split()
PHR = [('de 6. Januar ass Dräikinneksdag', "Le 6 janvier, c'est l'Épiphanie."), ('de Februar ass dee kierzte Mount am Joer', "Février est le mois le plus court de l'année."), ("ech sinn am Mäerz op d'Welt komm", 'Je suis né au mois de mars.'), ("am Abrëll ass d'Wieder dacks onberechenbar", 'En avril, le temps est souvent imprévisible.'),
       ('am Mee feiere mer mengem Papp seng 60 Joer', 'En mai, nous fêtons les 60 ans de mon père.'), ("de Summer fänkt Enn Juni un", "L'été commence fin juin."), ("mir fuere meeschtens am Juli an d'Vakanz", 'Nous partons le plus souvent en vacances en juillet.'), ('Léiffrawëschdag ass de 15. August', "L'Assomption, c'est le 15 août."),
       ("d'Rentrée ass de 15. September", 'La rentrée est le 15 septembre.'), ("d'Äispist ass vun Oktober bis Abrëll op", "La patinoire est ouverte d'octobre à avril."), ("am November falen d'Temperaturen dacks ënner de Gefréierpunkt", 'En novembre, il fait souvent moins de zéro.'), ("d'Nopere fueren am Dezember an de Wantersport", 'Les voisins partent au ski en décembre.')]
LIEUX = 'musel conzefenn ansebuerg veianen'.split()
def grille(dos):
    o = ''
    for i, w in enumerate(MOIS):
        col, li = i % 3, i // 3; x = 12 + (2 - col if dos else col) * 62; y = 24 + li * 64
        o += boite(x, y, 62, 64, f'<b>{MOISF[i]}</b><p>{maj(lod(PHR[i][0]))}</p><p style="color:#33260F;font-weight:400;font-size:11pt;margin-top:1.4mm">{PHR[i][1]}</p>' if dos else minicarte(i, IMG[i], ('den ' if w[0].lower() in GARDE else 'de ') + w, 'masculin', 'mini_' + LIEUX[li]), 'fc' + (' dos' if dos else ' rec'))
    return o
pages.append("<div class=\"rub seul\">À découper : les douze mois de l'année</div>" + grille(False))
pages.append('<div class="rub seul">Au dos : le sens, et une phrase à dire</div>' + grille(True))

# 11 les âges et les anniversaires
DIZ = {20: 'zwanzeg', 30: 'drësseg', 40: 'véierzeg', 50: 'fofzeg', 60: 'sechzeg', 70: 'siwwenzeg', 80: 'achtzeg', 90: 'nonzeg', 100: 'honnert', 1000: 'dausend'}
for w in DIZ.values(): assert trouve(TRAD, w), w
UN = ' een zwee dräi véier fënnef sechs siwen aacht néng'.split(' ')
def nb(n): return DIZ[n] if n in DIZ else UN[n % 10] + ('an' if DIZ[n // 10 * 10][0] in GARDE else 'a') + DIZ[n // 10 * 10]
assert trouve(TRAD, nb(27)) and trouve(TRAD, nb(21))
CHI, LET = [35, 48, 62, 99], [21, 33, 56, 74]
lod('mäin Neveu huet iwwermuer Gebuertsdag'); lod('säi Gebuertsdag ass den zwanzegsten Oktober')
ANN = [('le 1er mars', 'den éischte Mäerz'), ('le 6 juillet', 'de sechste Juli'), ('le 20 avril', 'den zwanzegsten Abrëll')]
pages.append(rub('Les âges et les anniversaires', 'Wéini hues du Gebuertsdag?', "« C'est quand, ton anniversaire ? » Pour répondre, il faut une date. Pour l'âge, un nombre.")
 + boite(12, 64, 186, 40, ''.join(f'<div class="{"dz" if n > 90 else ""}"><b>{n}</b><span>{w}</span></div>' for n, w in DIZ.items()), 'nbs')
 + boite(12, 112, 110, 56, f"<h2>À l'envers du français</h2><p>27 se dit « sept et vingt » : <b class='lb'>siwen-an-zwanzeg</b>. L'unité passe devant, en un seul mot : <b class='lb'>{nb(27)}</b>.</p><p>Et l'année qui commence ? <b class='lb'>zweedausend{nb(27)}</b>. Respirez au milieu !</p>", 'jaune')
 + boite(130, 112, 68, 56, "<h2>Le n, encore</h2><p><b class='lb'>an</b> devient <b class='lb'>a</b> devant 40, 50, 60 et 70 : <b class='lb'>" + nb(45) + "</b>, 45. C'est la règle de la page 6.</p>", 'clair')
 + boite(12, 176, 90, 50, '<h2><span class="cr">✎</span> En chiffres</h2><div class="reg" style="grid-template-columns:1fr">' .replace('4.4', '1') + ''.join(f'<p class="lig" style="margin-bottom:.6mm"><b class="lb" style="min-width:46mm">{nb(n)}</b> <i></i></p>' for n in CHI) + '</div>', 'exo')
 + boite(108, 176, 90, 50, '<h2><span class="cr">✎</span> En lettres</h2>' + ''.join(f'<p class="lig" style="margin-bottom:.6mm"><b>{n}</b> <i></i></p>' for n in LET), 'exo')
 + boite(12, 234, 108, 47, '<h2><span class="cr">✎</span> <b class="lb">Mäi Gebuertsdag ass…</b></h2>' + ''.join(f'<p class="lig" style="margin-bottom:.8mm"><span style="width:26mm">{a}</span> <i></i></p>' for a, _ in ANN) + '<p class="lig" style="margin:0"><span style="width:26mm">Et le vôtre ?</span> <i></i></p>', 'exo')
 + boite(126, 234, 72, 47, "<h2>Dire son âge</h2><p style='margin-bottom:1.4mm'><b class='lb'>Ech sinn drësseg Joer al.</b><br>J'ai trente ans.</p><p style='margin:0'><b class='lb'>Alles Guddes fir de Gebuertsdag!</b><br>Joyeux anniversaire !</p>", 'clair'))

# 12-13 lecture
lod("mir sinn op Neijoerschdag bei d'Famill wënsche gaangen"); lod('si gi spadséieren')
TXT = ["Haut ass den éischte Januar. Et ass kal, an et läit Schnéi.", "Ech huelen den Zuch. Ech gi bei d'Famill wënschen.", "D'Bomi seet: „Alles Guddes am neie Joer, Léa!“ Ech soen: „Merci, gläichfalls!“", "Mëttes iesse mir zesummen. Et gëtt Zopp a Kuch.", "Duerno gi mir am Schnéi spadséieren. Den Tom kënnt och.", "Owes sinn ech doheem. Ech schreiwe véier Kaarte fir meng Frënn."]
GLO = [('haut', "aujourd'hui"), ('kal', 'froid'), ('de Schnéi', 'la neige'), ("d'Famill", 'la famille'), ("d'Bomi", 'la mamie'), ('mëttes', 'à midi'), ('zesummen', 'ensemble'), ('et gëtt', 'il y a'), ('duerno', 'ensuite'), ('doheem', 'à la maison'), ("d'Frënn", 'les amis')]
VF = [('Il y a de la neige.', True), ('Léa prend le bus.', False), ('Elle va voir sa famille.', True), ('À midi, elle mange seule.', False), ("Tom vient aussi à la promenade.", True), ('Le soir, elle écrit sept cartes.', False)]
pages.append(rub('Lecture', 'Dem Léa säin Neijoerschdag', h=116, corps=en_hiver(LEA, 82, 106, .98, '#F2B632') + en_hiver(TOM, 134, 106, .98, '#C41627', True, 'salut'), pos='50% 60%') + boite(12, 126, 116, 154, ''.join(f'<p>{t}</p>' for t in TXT), 'lect')
 + boite(136, 126, 62, 144, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(94, pos='50% 40%')
 + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(VF, 1)) + '</table>', 'exo')
 + boite(12, 188, 110, 92, '<h2><span class="cr">✎</span> Votre carte de vœux</h2><p>Remplissez-la, puis recopiez-la pour de vrai.</p>' + ''.join(f'<p class="lig"><b class="lb">{a}</b> <i></i></p>' for a in ['Moien', 'Haut ass', 'Ech wënschen dir', 'An och', 'Äddi, a bis geschwënn!']), 'exo')
 + boite(130, 188, 68, 92, "<h2>La comptine du 1er janvier</h2><p class='lb' style='font-family:Lora;font-weight:700;font-size:12.4pt'>Alles Guddes am neie Joer,<br>an eng Paréck<br>mat Geessenhoer!</p><p>« Tous mes vœux pour la nouvelle année, et une perruque en poils de chèvre ! »</p><p style='margin:0'>C'est le début d'un vœu rimé, qui se dit pour rire. Apprenez-le, et surprenez vos amis.</p>", 'jaune'))

# 14 mots croisés
DEF = dict(JANUAR='Le premier mois', KALENNER='Vous en avez un page 8', SCHNÉI='Elle tombe en hiver', KUCH='Léa en offre un à sa voisine', MERCI='On le dit quand on reçoit', GLÉCK="Le bonheur, ou la chance", NOPESCH='Elle habite à côté', FAMILL='On va la voir le 1er janvier', WANTER='La saison froide', KAART="On l'écrit pour envoyer ses vœux")
for w in DEF: assert trouve(TRAD, w.capitalize()), w
GX, PX_, LX, HX = croise(DEF)
num = numeros(PX_)
assert len(PX_) == len(DEF)
grillex = lambda sol=False: grille_croisee(GX, num, sol)
defs = lambda d: definitions(DEF, PX_, num, d)
sol = S('Page 3', 'Merci, gläichfalls! · E gudde Rutsch!') + S('Page 5', num_l(b for _, b in CMD)) + S('Page 6', ' · '.join(dat(n) for n in EXD)) + S('Page 7', num_l(CONJ[w][i] for _, w, i, _, _ in TROU))
sol += S('Page 11', ' · '.join(str(n) for n in CHI) + '<br>' + ' · '.join(nb(n) for n in LET) + '<br>' + ' · '.join(b for _, b in ANN)) + S('Page 13', num_l('vrai' if v else 'faux' for _, v in VF))
EC = min(9.6, 96 / LX, 80 / HX)
pages.append(rub('Mots croisés', 'Dix mots de janvier', 'Les accents comptent : <b class="lb">é</b> et <b class="lb">e</b> sont deux lettres différentes.')
 + boite(12, 62, 100, 106, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 64, 80, 49, '<h2>Horizontalement</h2>' + defs('h'), 'clair df dfp') + boite(118, 121, 80, 47, '<h2>Verticalement</h2>' + defs('v'), 'clair df dfp')
 + boite(12, 180, 186, 100, '<h2>Les solutions</h2><div class="solp"><div>' + sol + '</div><div><h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(True), f'width:52mm;height:{52*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 15 la carte du numéro
carte_du_numero('Merci', 'remerciement', 'chassecroise', {1: 1, 3: 1})
lod('villmools Merci, du bass en Engel!')
pages.append(rub('La carte du numéro', 'Merci, et le Dumontshaff', h=106, pos='50% 60%')
 + carte_lue('merci', 136, 42, 50, ('force', 'scene', 'nature', 'jeu', 'etoiles'))
 + legende(120, [('Le nombre : 5', 'Ses cinq lettres.'), ('La scène', 'Dumontshaff, le soir.'), ('Nom masculin', '<b class="lb">de Merci</b>'), ('Le jeu', 'Wuertplaz.'), ('Trois étoiles', 'Rare.')], '10.6pt')
 + boite(12, 141, 122, 68, """<h2>Derrière la carte, un vrai lieu</h2><p>Le Dumontshaff est une zone naturelle à Schifflange, dans le sud du pays. L'Alzette y coule entre des prés humides et des roseaux.</p><p>La rivière a été renaturée : on lui a rendu de la place. Quand l'eau monte, elle s'étale dans les prés, et les oiseaux reviennent.</p><p style="margin:0"><b>À voir sur place :</b> le sentier nature, la tour d'observation et, avec de la chance, la cigogne blanche.</p>""", 'clair', 'font-size:12.6pt')
 + boite(140, 141, 58, 68, '<h2>Trois repères</h2>' + reperes_lieu([('2005', "L'Alzette est renaturée."), ('24', 'étapes sur le sentier nature.'), ('Natura 2000', "Le réseau européen qui protège ce lieu et ses oiseaux.")], 'var(--acc)'), 'jaune')
 + boite(12, 217, 90, 40, """<h2>À retenir</h2><p><b class="lb">Villmools Merci!</b><br>Merci mille fois !</p><p style='margin:0'><b class="lb">Villmools Merci, du bass en Engel!</b><br>Merci mille fois, tu es un ange !</p>""", 'jaune', 'font-size:11.8pt;line-height:1.25')
 + boite(108, 217, 90, 40, "<h2>Ajoutez-la à votre carnet</h2>" + flashcode('a1-hs2027', 'Merci') + "<p style='margin:0'>Dans l'application, ouvrez votre carnet, touchez <b>Recevoir</b> et visez ce code.</p>", 'clair avecqr', 'font-size:11.8pt')
 + boite(12, 265, 186, 16, "<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>Mélangez les douze mois des pages 9 et 10. Qui les remet le plus vite dans l'ordre, à voix haute ?</p>", 'jaune'))

# 16 l'application. 27 touches pour 38 caractères : compté par magazine/clavier.js le 2026-12-25 (à recompter si la phrase change)
PHRASE = 'Alles Guddes am neie Joer a vill Gléck'; assert len(PHRASE) == 38
pages.append(promo('a1-hs2027', 'stad_nouvelan_haut', 'Vos vœux ?<br>Écrivez-les.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Tom', svg('-16.5 -64 34 34', en_hiver(TOM, 0, 0, 1, '#C41627')), '<p class="lb">E gudde Rutsch, Léa!</p>', 'Alles Guddes am <u>neie</u>',
    '<p>Envoyez vos vœux par message :</p><p><b class="lb">' + PHRASE + '!</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 27, PHRASE,
    '<p><b>Le prochain numéro :</b> Am Restaurant</p><p>famibelle.github.io/LuxKeyb</p>').replace('Le défi du mois', 'Le défi du numéro'))

SUITE = [('', ''), ('', ''), ('fouer_hiver_nuit', 'Parler'), ('stad_hiver', 'Lire'), ('', 'Souhaiter'), ('rout_breck_hiver_nuit', 'Comprendre'), ('nei_breck_hiver_nuit', 'Conjuguer'), ('gelle_fra_hiver_nuit', 'Détacher'), ('', 'Découper'), ('', 'Réviser'),
         ('veianen_hiver_nuit', 'Parler'), ('veianen_hiver', 'Lire'), ('dumongshaff_hiver_nuit', 'Écrire'), ('pafendall_hiver', 'Jouer'), ('dumongshaff_hiver', 'Découvrir'), ('stad_nouvelan_haut', '')]
ecrire(ICI, pages, f'Wuertschatz A1, hors-série {AN}', SUITE)
