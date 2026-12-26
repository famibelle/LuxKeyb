#!/usr/bin/env python3
"""Hors-série 2027 du magazine pour adultes qui avancent (A2), la table de fête : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a2-hs2027

Toutes les phrases luxembourgeoises viennent du LOD, au mot près (décision de Medhi) : le contrôle de la fin arrête la fabrication sinon.
Impératifs, genres et sens viennent du dictionnaire ; les solutions sortent des mêmes données que les exercices."""
import sys, re
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
from personnages import en_hiver, pose, fil, plat
import fete, adultes
AN = 2027
maj = lambda p, fin='.': p[0].upper() + p[1:] + ('' if p[-1] in '!?' else fin)
def ph(p, court=False):
    """Une phrase du LOD, avec sa majuscule et son point."""
    return maj(lod(p), '' if court else '.')
def trou(p, w):
    """La phrase [p] du LOD, coupée au mot [w] à retrouver."""
    a, b = re.split(rf"(?<!\w){re.escape(w)}(?!\w)", ph(p), maxsplit=1, flags=re.I); return a.strip(), b.strip()
def lignes_a_trous(l, larg, aide=lambda x: '', st=''):
    """l : (phrase, mot caché, traduction). Le mot caché laisse un trait."""
    return '<div class="trous" style="grid-template-columns:1fr">' + ''.join(f'<p class="lig" style="{st}">' + '{} <i style="flex:0 0 {}mm"></i> {}<small>{}{}</small></p>'.format(f'<b class="lb">{a}</b>' if a else '', larg, f'<b class="lb">{b}</b>' if re.search(r'\w', b) else b, x[2], aide(x)) for x in l for a, b in [trou(x[0], x[1])]) + '</div>'
SUJETS.update({'Kommt eis dach emol besichen!': ('telephone', '#0E5C73', 22), 'À table': '', 'Donner une consigne': ('casserole', '#0E5C73', 25), 'On met la table': ('restaurant', '#0E5C73', 27), 'Gär, léiwer, am léifsten': ('fromage', '#F2B632', 25), 'Le menu': ('soupe', '#C9582E', 26), 'Onze mots de la table': ('crayon', '#E8A02E', 25)})
adultes.CSS += '.mn3{display:grid;grid-template-columns:repeat(3,1fr);gap:5mm}.mn3 div{background:#fff;border-top:2mm solid var(--acc);padding:3mm 4mm;text-align:center;color:#33260F}.mn3 h3{font:700 17pt/1 Lora;color:var(--acc);margin:0 0 1mm}.mn3 svg{display:block;margin:0 auto 1mm}.mn3 p{margin:0;font-size:11.4pt;line-height:1.22}.mn3 .lb{display:block;font:700 13pt/1.2 Lora;margin-bottom:1mm}'
pages = []

# ---------- la salle à manger, en papier ----------
MUR, MUR2, NAPPE, CHEMIN = '#7A2433', '#64192A', '#FBF4E4', '#2F6B3C'
def salle(x0, x1, y0, y1, a, b, h0, h1):
    """Un mur percé d'une grande fenêtre [a, b] x [h0, h1] : le décor de derrière s'y voit."""
    o = f'<path fill-rule="evenodd" d="M{x0} {y0}H{x1}V{y1}H{x0}ZM{a} {h0}V{h1}H{b}V{h0}Z" fill="{MUR}"/>'
    p = (x1 - x0) / 14
    o += ''.join(f'<path d="M{x:.1f} {y0}V{y1}" stroke="{MUR2}" stroke-width="{p*.16:.2f}" opacity=".6"/>' for x in [x0 + p * (i + .5) for i in range(14)] if not a - p * .3 < x < b + p * .3)
    e = (b - a) / 60
    m = f'M{a} {h0}H{b}V{h1}H{a}ZM{(a+b)/2} {h0}V{h1}M{a} {h0+(h1-h0)*.3:.1f}H{b}'
    o += f'<path d="{m}" fill="none" stroke="#10202A" stroke-width="{e*2.6:.2f}" opacity=".35" transform="translate({e*.6:.2f} {e*.9:.2f})"/><path d="{m}" fill="none" stroke="#D9C9A5" stroke-width="{e*2.4:.2f}"/><path d="{m}" fill="none" stroke="#FFF8E6" stroke-width="{e*1.6:.2f}"/>'
    return o + bois(f'M{a-e*3:.1f} {h1:.1f}H{b+e*3:.1f}V{h1+e*2.4:.1f}H{a-e*3:.1f}Z', '#F2E2BE')
def nappe(x0, x1, y, bas, k=1):
    """Une table vue de face : le plateau, la nappe blanche et son feston, le chemin vert."""
    d = f'M{x0} {y}H{x1}V{bas}H{x0}Z'; n = max(3, round((x1 - x0) / (15 * k))); p = (x1 - x0) / n; r = y + 9 * k
    fest = f'M{x0} {y}H{x1}V{r}' + ''.join(f'q{-p/2:.2f} {5*k:.2f} {-p:.2f} 0' for _ in range(n)) + 'Z'
    return (f'<path d="M{x0} {y-1.6*k}H{x1}V{bas}H{x0}Z" fill="#10202A" opacity=".28"/>' + f'<path d="{d}" fill="{NAPPE}"/>' + ''.join(f'<path d="M{x0+p*(i+.5):.1f} {r}V{bas}" stroke="#E3D3AE" stroke-width="{.7*k:.2f}"/>' for i in range(n))
            + f'<path d="{fest}" transform="translate(0 {1*k})" fill="#10202A" opacity=".2"/><path d="{fest}" fill="{CHEMIN}" stroke="#1E4A29" stroke-width="{.3*k:.2f}"/><path d="M{x0} {y+1.8*k}H{x1}" stroke="#F5B92E" stroke-width="{.6*k:.2f}"/>')
def assiette(x, y, k=1, plein_=''):
    o = f'<ellipse cx="{x}" cy="{y}" rx="{9*k}" ry="{2*k}" fill="#fff" stroke="#8FA3B8" stroke-width="{.4*k}"/><ellipse cx="{x}" cy="{y-.3*k}" rx="{6*k}" ry="{1.1*k}" fill="#E9EFF5"/>'
    return o + plein_
def verre(x, y, k=1): return f'<path d="M{x-2.6*k} {y-9*k}L{x-2*k} {y}H{x+2*k}L{x+2.6*k} {y-9*k}Z" fill="#DFF2FA" fill-opacity=".85" stroke="#5C8CA6" stroke-width="{.4*k}"/><path d="M{x-2.4*k} {y-6*k}L{x-2*k} {y-.3*k}H{x+2*k}L{x+2.4*k} {y-6*k}Z" fill="#8CCBE6"/>'
def soupiere(x, y, k=1):
    return (f'<g transform="translate({x} {y}) scale({k})">' + ''.join(f'<path d="M{a} -17q-2 -2 0 -4t0 -4" fill="none" stroke="#fff" stroke-width=".9" stroke-linecap="round" opacity=".85"/>' for a in (-4, 0, 4))
            + '<path d="M-12-9Q-12 0-4 0H4Q12 0 12-9Z" fill="#1F7FA6" stroke="#12506B" stroke-width=".5"/><path d="M-12-7.4H12" stroke="#FFF3DC" stroke-width="1.1"/><path d="M-14-9.6H14V-8H-14Z" fill="#17627F"/><path d="M-10.6-9.6Q0-15.4 10.6-9.6Z" fill="#D9822B" stroke="#A65B14" stroke-width=".4"/></g>')
def tarte(x, y, k=1):
    """La dernière part de tarte, seule sur son plat."""
    return assiette(x, y, 1.15 * k) + f'<path d="M{x-6*k} {y-1*k}L{x+6*k} {y-1*k}L{x+6*k} {y-4.4*k}L{x-6*k} {y-2.6*k}Z" fill="#C98A3E" stroke="#7A4A22" stroke-width="{.35*k}"/><path d="M{x-6*k} {y-2.6*k}L{x+6*k} {y-4.4*k}L{x+4.6*k} {y-6*k}Z" fill="#F2B632" stroke="#A65B14" stroke-width="{.3*k}"/>' + ''.join(f'<circle cx="{x+a*k}" cy="{y-b*k}" r="{.8*k}" fill="#D9622B"/>' for a, b in ((1.2, 4.4), (3.6, 5)))
def saliere(x, y, c, k=1): return f'<path d="M{x-1.7*k} {y}L{x-1.2*k} {y-5*k}H{x+1.2*k}L{x+1.7*k} {y}Z" fill="{c}" stroke="#4A4234" stroke-width="{.35*k}"/><path d="M{x-1.3*k} {y-5*k}Q{x} {y-7.4*k} {x+1.3*k} {y-5*k}Z" fill="#8FA3B8" stroke="#4A4234" stroke-width="{.35*k}"/>'

# 1 couverture
def gateau_an(x, y, k):
    """Le gâteau de l'an neuf : deux étages, quatre bougies en chiffres."""
    o = f'<ellipse cy="1" rx="37" ry="3.4" fill="#fff" stroke="#8FA3B8" stroke-width=".5"/>'
    for w, h0, h1 in ((32, -16, 0), (24, -30, -15)):
        o += f'<path d="M{-w} {h0}V{h1-1}Q0 {h1+3} {w} {h1-1}V{h0}Z" fill="#B9773F" stroke="#7A4A22" stroke-width=".5"/><path d="M{-w} {(h0+h1)/2:.1f}Q0 {(h0+h1)/2+4:.1f} {w} {(h0+h1)/2:.1f}v2.4Q0 {(h0+h1)/2+6.4:.1f} {-w} {(h0+h1)/2+2.4:.1f}Z" fill="#C41627"/>'
        n = 8; p = 2 * w / n
        o += f'<path d="M{-w-1} {h0-1}Q0 {h0-5} {w+1} {h0-1}V{h0+3}' + ''.join(f'q{-p/2-.12:.2f} {5.4 if i % 2 else 3.4} {-p-.25:.2f} 0' for i in range(n)) + 'Z" fill="#FFFBF0" stroke="#D9C9A5" stroke-width=".5"/>'
    for i, c in enumerate(str(AN)):
        a = -16.5 + 11 * i
        o += f'<path d="M{a} -52Q{a+3.4} -46.6 {a} -44.6Q{a-3.4} -46.6 {a} -52Z" fill="#F5B92E"/><path d="M{a} -49Q{a+1.5} -46 {a} -45Q{a-1.5} -46 {a} -49Z" fill="#FFF3DC"/>'
        for dx, dy, f in ((.7, .8, '#10202A'), (0, 0, '#F5B92E' if i % 2 else '#C41627')): o += f'<text x="{a+dx}" y="{-31.5+dy}" text-anchor="middle" font-size="17" font-weight="700" fill="{f}" stroke="#FFF8E6" stroke-width="{0 if dx else .7}" paint-order="stroke" {"opacity=\'.4\'" if dx else ""} style="font-family:Lora;font-variant-numeric:lining-nums">{c}</text>'
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'
lod('ech wënschen Iech e gudden Appetit!')
T = 252
une_ = couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en luxembourgeois', f'Hors-série · Janvier {AN} · Gratuit', 'E gudden Appetit!', ['Inviter, servir, remercier', 'Donner une consigne poliment', 'Douze cartes pour mettre la table'], 'veianen_nouvelan_haut', 0,
    pp(LEA, 47, T + 6, 1.36) + pp(TOM, 163, T + 6, 1.36, inv=True) + nappe(-4, 214, T, 301, 2.1)
    + gateau_an(105, T + 1, 1.2) + assiette(36, T + 1, 1.9) + assiette(174, T + 1, 1.9) + verre(12, T + 1, 2) + verre(198, T + 1, 2) + fete.bougie(64, T - 8, 26, '#C41627') + fete.bougie(150, T - 8, 26, '#C41627'))
k_ = une_.index('<svg'); pages.append(une_[:k_] + svg('0 0 210 297', salle(-2, 212, 60, 297, 14, 196, 84, 222), 'position:absolute;inset:0;width:210mm;height:297mm') + une_[k_:])

# 2 édito et sommaire
SOM = [(3, 'Une invitation', 'Proposer, accepter, refuser'), (4, 'Une scène, six répliques', 'À table'), (6, 'La règle du numéro', 'Donner une consigne'), (7, 'On met la table', "La consigne, en s'exerçant"), (8, 'Dire ses goûts', "J'aime, je préfère"),
       (9, 'Douze cartes à découper', 'Le vocabulaire de la table'), (11, 'Le menu', "De l'entrée au dessert"), (12, 'Lecture', 'La soirée de Léa et Tom'), (14, 'Mots croisés et solutions', 'Onze mots de la table'), (15, 'La carte du numéro', 'Forschett, et la gorge du Loup'), (16, 'Notre application', 'Le défi du numéro')]
pages.append('<div class="colonne">' + decor('veianen_nouvelan', 'width:100%;height:100%;display:block', '78% 100%') + svg('0 0 70 297', en_hiver(LEA, 32, 293, 1.1, '#F2B632', geste='salut'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 62, '<div class="moien">Moien !</div><p class="gd">Le 31 décembre, tout se passe autour d\'une table. On invite, on place ses invités, on fait passer le sel, on propose la dernière part de tarte. Ce hors-série vous donne les phrases pour recevoir, et pour être un invité qu\'on réinvite.</p>')
 + boite(76, 68, 122, 156, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre')
 + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul><li>inviter chez vous</li><li>proposer à boire et à manger</li><li>demander le sel</li><li>donner une consigne</li><li>dire ce que vous préférez</li><li>présenter un menu</li></ul>", 'clair')
 + boite(10, 122, 52, 100, '<h2>Mode d\'emploi</h2><p><b class="rg">En rouge</b>, le luxembourgeois. Toutes les phrases viennent du dictionnaire officiel.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 14.</p><p>Pour chercher un mot et l\'entendre : <b>lod.lu</b></p>', 'clair')
 + mentions(227, 52, "Mots, formes et toutes les phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public et CC0. La gorge du Loup : Visit Luxembourg.", 'Lora et Source Sans 3', 76, 122, 'oursclair'))
adultes.CSS += '.rg{color:var(--acc)}'

# 3 l'invitation
SMS = [('g', 'mir feieren dëst Joer Silvester mat eise Frënn', 'Cette année, nous fêtons la Saint-Sylvestre avec nos amis.'), ('g', 'du gees den Owend jo och mat iessen, në?', 'Tu viens manger avec nous ce soir, non ?'), ('d', 'ok, ech kommen dann den Owend nach bis laanscht!', "D'accord, je passerai donc ce soir !"),
       ('g', 'kanns de fir den Owend e Stéck Emmentaler matbréngen?', "Peux-tu apporter un morceau d'emmental pour ce soir ?"), ('d', 'fir den Owend hunn ech Kéis matbruecht', "Pour ce soir, j'ai apporté du fromage."), ('g', 'villmools Merci, du bass en Engel!', 'Merci mille fois, tu es un ange !')]
NON = [('et deet mer leed, datt ech net ka matgoen!', 'Je suis désolé de ne pas pouvoir venir !'), ('veriwwelt eis et net, wa mer net kënne laanschtkommen!', 'Ne nous en veuillez pas si nous ne pouvons pas passer !'), ('fir de Joreswiessel sinn ech am léifsten doheem bei der Famill', "Au passage à la nouvelle année, je préfère être à la maison, en famille.")]
pages.append(rub('Une invitation', 'Kommt eis dach emol besichen!', "« Venez donc nous voir un de ces jours ! » Le petit mot <b class='lb'>dach</b> rend l'invitation plus chaleureuse.")
 + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{ph(a)}<small>{b}</small></p>' for q, a, b in SMS), 'sms')
 + boite(12, 190, 90, 90, '<h2>Dire non, gentiment</h2>' + ''.join(f'<p style="margin:0 0 2.6mm;line-height:1.22"><b class="lb">{ph(a)}</b><br><span style="font-size:11.4pt">{b}</span></p>' for a, b in NON), 'clair')
 + boite(108, 190, 90, 90, '<h2><span class="cr">✎</span> À vous de répondre</h2><p style="margin:0 0 1mm">On vous écrit : <b class="lb">' + ph('gell, du kënns den Owend!') + '</b> « Tu viens ce soir, hein ! »</p><p style="margin:0">Dites que vous passerez :</p><p class="lig" style="margin:0"><i></i></p><p style="margin:1mm 0 0">Dites que vous êtes désolé :</p><p class="lig" style="margin:0"><i></i></p><p style="margin:1mm 0 0">Remerciez pour le fromage :</p><p class="lig" style="margin:0"><i></i></p>', 'exo'))
lod('kommt eis dach emol besichen!')

# 4-5 la scène
PAN = [('g', 'däerf ech Iech<br>eppes ze drénken<br>offréieren?', 'Puis-je vous offrir quelque chose à boire ?'), ('d', 'ech hunn Duuscht,<br>ech muss eppes drénken', "J'ai soif, il faut que je boive quelque chose."),
       ('g', 'ech wënschen Iech<br>e gudden Appetit!', 'Je vous souhaite un bon appétit !'), ('d', "kann ee mir wannechgelift<br>d'Salz an de Peffer reechen?", "Quelqu'un peut-il me passer le sel et le poivre, s'il vous plaît ?"),
       ('g', 'gëtt et nach en Amateur<br>fir dat lescht Stéck Taart?', 'Y a-t-il encore un amateur pour la dernière part de tarte ?'), ('d', 'ech hätt nawell Loscht<br>op e Stéck Taart!', 'Je prendrais volontiers une part de tarte !')]
for _, p, _ in PAN: lod(p.replace('<br>', ' '))
PAN = [(c, maj(p), f) for c, p, f in PAN]
SUR = {0: verre(45, 53, 1.1), 1: verre(45, 53, 1.1), 2: assiette(24, 53) + assiette(67, 53) + soupiere(45.5, 54, .95), 3: assiette(24, 53) + assiette(67, 53) + soupiere(40, 54, .95) + saliere(53, 54, '#fff') + saliere(57, 54, '#6B5A48'), 4: tarte(45, 53) + verre(24, 53) + verre(68, 53), 5: tarte(56, 53) + verre(24, 53) + verre(74, 53)}
def case(i):
    o = salle(-3, 93, -23, 70, 12, 78, -17, 36) + pp(TOM, 20, 60, .82, geste='parler' if i in (0, 4) else 'bas') + pp(DAME, 70, 60, .82, inv=True, geste='bas')
    return pan(i + 1, *PAN[i], 'veianen_nouvelan', o + nappe(-3, 93, 52, 70, .9) + SUR[i], '62% 30%', (30.8, 56) if PAN[i][0] == 'g' else (60.4, 55))
pages.append(rub('Une scène, six répliques', 'À table', "Tom reçoit sa voisine le soir du 31 décembre. Il la vouvoie : <b class='lb'>Iech</b>, avec une majuscule.", h=52, pos='50% 20%') + boite(12, 74, 186, 206, ''.join(case(i) for i in range(4)), 'pans'))
QUI_ = [('däerf ech Iech nach eppes zerwéieren?', 'Puis-je encore vous servir quelque chose ?', "l'hôte"), ('kanns de de Platto mam Kéis wannechgelift weiderreechen?', "Peux-tu faire passer le plateau de fromage, s'il te plaît ?", "l'invité"), ('däerf ech Iech eng Taass Kaffi ubidden?', 'Puis-je vous proposer une tasse de café ?', "l'hôte"),
        ('soll ech Iech nach e bësse Kaffi noschëdden?', 'Je vous ressers un peu de café ?', "l'hôte"), ('ech hunn ze vill giess, ech wëll keen Dessert méi', "J'ai trop mangé, je ne veux plus de dessert.", "l'invité")]
pages.append('<i data-titre="À table, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(case(i) for i in (4, 5)), 'pans')
 + boite(12, 126, 90, 62, '<h2>La formule magique</h2><p class="ph" style="font-size:20pt;line-height:1.1;margin:0 0 2mm"><b class="lb">Däerf ech Iech…?</b></p><p style="margin:0 0 2mm">« Puis-je vous… ? » Le second verbe part <b>tout au bout</b> :</p><p style="margin:0"><b class="lb">' + ph('däerf ech Iech eng Taass Kaffi ubidden?').replace('ubidden', '<span class="vb">ubidden</span>') + '</b><br>Puis-je vous proposer une tasse de café ?</p>', 'jaune')
 + boite(108, 126, 90, 62, "<h2>Demander sans ordonner</h2><p style='margin:0 0 2mm'>Ajoutez <b class='lb'>wannechgelift</b>, « s'il vous plaît » ou « s'il te plaît ». Le mot se glisse dans la phrase :</p><p style='margin:0'><b class='lb'>" + ph('kënnt Dir mir wannechgelift de Moschter eriwwerreechen?') + "</b><br>Pourriez-vous me passer la moutarde, s'il vous plaît ?</p>", 'clair')
 + boite(12, 196, 186, 85, "<h2><span class='cr'>✎</span> Qui parle ?</h2><p style='margin:0 0 1mm'>Celui qui reçoit, ou celui qui est reçu ? Écrivez <b>hôte</b> ou <b>invité</b>.</p>" + ''.join(f'<p class="lig" style="margin:0 0 1mm;min-height:0;align-items:center"><span style="flex:0 0 136mm;line-height:1.2"><b class="lb">{i}. {ph(p)}</b><br><span style="font-size:11.2pt">{f}</span></span> <i></i></p>' for i, (p, f, _) in enumerate(QUI_, 1)), 'exo'))

# 6 la règle : l'impératif
CLE = dict(setzen='SETZEN2', huelen='HUELEN1', bréngen='BRENGEN1', maachen='MAACHEN1', kommen='KOMMEN1', iessen='IESSEN3', raumen='RAUMEN1', ginn='GINN1', goen='GOEN1')
FRV = dict(setzen='mettre', huelen='prendre', bréngen='apporter', maachen='faire', kommen='venir', iessen='manger', raumen='ranger', ginn='donner', goen='aller')
IMP = {}
for w, k in CLE.items():
    v = IDENT[k]['v']; assert v['inf'] == w or (w == 'goen' and v['inf'] == 'goen'), (w, v['inf'])
    IMP[w] = [re.sub(r'\s*\(.*?\)|!', '', f).strip() for f in v['imp'].split('|')]
REG = 'setzen huelen bréngen maachen kommen iessen raumen'.split()
for w in REG: assert IMP[w] == [w[:-2] if not w.endswith('mmen') else w[:-2], w[:-2] + 't'], (w, IMP[w])          # la règle dite sur la page
assert IMP['ginn'] == ['gëff', 'gitt'] and IMP['goen'] == ['géi', 'gitt']
def ex(p, gras, fr, cls):
    p = ph(p)
    for g in gras: assert g in p, (g, p); p = p.replace(g, f'<b>{g}</b>', 1)
    return f'<div class="ex {cls}"><p>{p}</p><span>{fr}</span></div>'
lig3 = lambda w: f'<tr><td>{w}<span class="fr3">{FRV[w]}</span></td><td><b>{IMP[w][0].capitalize()}!</b></td><td><b>{IMP[w][1][:-1].capitalize()}<u>{IMP[w][1][-1]}</u>!</b></td></tr>'
adultes.CSS += '.fr3{color:#4A4234;font-size:11pt;margin-left:2mm}.cons td b{color:var(--acc)}.cons td{padding:1.2mm 4mm!important;font-size:14pt}.cons th{font-size:14pt!important;padding:1.5mm 4mm!important}.cons u{text-decoration-thickness:.6mm;text-underline-offset:1mm}'
PART = [('mat', 'avec soi', 'bréng mir e puer Tranchë Wurscht mat!', 'Rapporte-moi quelques tranches de saucisse !'), ('of', 'en essuyant, en ôtant', 'maach den Dësch mat der Spulllomp of!', 'Essuie la table avec la lavette !'), ('ewech', 'au loin', 'raum däi Kreemchen ewech, mir iesse gläich!', 'Range tes affaires, on mange tout de suite !')]
for q, _, p, _ in PART: assert re.search(rf'\b{q}[,!]', p)
pages.append(rub('La règle du numéro', 'Donner une consigne', "« Prends une chaise ! », « Venez ! » : à table, on donne sans cesse des consignes. En luxembourgeois, c'est très simple.")
 + boite(12, 62, 186, 34, ex('huel der e Stull a setz dech bei eis!', ['Huel', 'setz'], 'Prends une chaise et installe-toi avec nous !', 'non') + ex('kommt eis dach emol besichen!', ['Kommt'], 'Venez donc nous voir un de ces jours !', 'oui'), 'exs')
 + boite(12, 101, 116, 92, '<table class="conj cons"><tr><th></th><th>à « tu »</th><th>à « vous »</th></tr>' + ''.join(lig3(w) for w in REG) + '</table>')
 + boite(134, 101, 64, 92, "<h2>La recette</h2><p>Prenez le verbe du dictionnaire et enlevez <b class='rg'>en</b> : voilà pour « tu ».</p><p>Ajoutez <b class='rg'>t</b> : voilà pour « vous », et pour plusieurs personnes.</p><p style='margin:0'><b>Pour le retenir :</b> « tu » reste tout nu, « vous » met son <b class='rg'>t</b>.</p>", 'jaune')
 + boite(12, 200, 76, 81, f"<h2>Deux rebelles</h2><p><b class='lb'>ginn</b>, donner :<br><b class='rg'>{IMP['ginn'][0].capitalize()}!</b> à « tu », <b class='rg'>{IMP['ginn'][1].capitalize()}!</b> à « vous ».</p><p><b class='lb'>goen</b>, aller :<br><b class='rg'>{IMP['goen'][0].capitalize()}!</b> à « tu », <b class='rg'>{IMP['goen'][1].capitalize()}!</b> à « vous ».</p><p style='margin:0'>À « vous », les deux se disent pareil. La suite de la phrase fait la différence.</p>", 'clair')
 + boite(94, 200, 104, 81, "<h2>Le petit mot du bout</h2><p style='margin:0 0 1.6mm'>Certains verbes se coupent en deux. Le petit mot part à la fin et change le sens.</p>" + ''.join(f"<p style='margin:0 0 1.5mm;line-height:1.2;font-size:12pt'><b class='lb'>{ph(p).replace(' ' + q, ' <span class=vb>' + q + '</span>', 1) if q != 'of' else ph(p).replace(' of!', ' <span class=vb>of</span>!')}</b><br><span style='font-size:11pt'>{f}</span></p>" for q, _, p, f in PART), 'clair'))

# 7 exercices
CONS = [('setz nach zwee Telleren op den Dësch!', 'setz', 'Mets encore deux assiettes sur la table !', 'setzen'), ('bréngt eis nach zwou Colaen an een Icetea, wannechgelift!', 'bréngt', "Apportez-nous encore deux cocas et un thé glacé, s'il vous plaît !", 'bréngen'), ('iess deng Zopp, ier se kal ass!', 'iess', "Mange ta soupe avant qu'elle refroidisse !", 'iessen'),
        ("maach net ze vill Esseg an d'Zooss!", 'maach', 'Ne mets pas trop de vinaigre dans la sauce !', 'maachen'), ('gitt mer e Stéck Speck, awer ouni Schwaart!', 'gitt', 'Donnez-moi un morceau de lard, mais sans couenne !', 'ginn'), ('komm den Owend laanscht, da kucke mer eng DVD!', 'komm', 'Passe ce soir, on regardera un DVD !', 'kommen')]
for p, w, _, inf in CONS: assert w in IMP[inf], (w, inf)
BOUT = [('zéi der e Stull erbäi!', 'erbäi', 'Approche une chaise !'), ('maach den Dësch mat enger fiichter Lomp of!', 'of', 'Essuie la table avec un chiffon humide !'), ('raum däi Krom ewech, mir iesse gläich!', 'ewech', 'Range ton bazar, on mange tout de suite !'), ('bréng mer e Cageot Aprikose vum Maart mat!', 'mat', 'Rapporte-moi un cageot d\'abricots du marché !')]
pages.append(rub('À vous de parler', 'On met la table', 'Avec les verbes de la page 6. Regardez la traduction : « tu » ou « vous » ?')
 + boite(12, 58, 186, 107, '<h2><span class="cr">✎</span> La bonne forme</h2>' + lignes_a_trous(CONS, 24, lambda x: f' (<b class="lb">{x[3]}</b>)', 'margin:0 0 1mm;font-size:12.8pt;min-height:0'), 'exo')
 + boite(12, 173, 186, 74, "<h2><span class='cr'>✎</span> Le petit mot du bout</h2><p style='margin:0 0 1.4mm'>À placer : " + ' · '.join(f"<b class='lb'>{w}</b>" for w in sorted(w for _, w, _ in BOUT)) + '. <b class="lb">Erbäi</b> rapproche.</p>'.replace('<b class="lb">Erbäi</b>', '<b class="rg">Erbäi</b>') + lignes_a_trous(BOUT, 22, st='margin:0 0 1mm;font-size:12.8pt;min-height:0'), 'exo')
 + boite(12, 255, 186, 26, "<h2>Pour interdire, un mot de plus</h2><p style='margin:0'>« Ne… pas » : on ajoute <b class='lb'>net</b>. <b class='lb'>" + ph('klunsch net um Stull, soss fäls de ëm!') + "</b> Ne te balance pas sur ta chaise, sinon tu vas tomber !</p>", 'jaune'))

# 8 dire ses goûts
EXG = [("hien ësst beim Kaffi gären eng Briosch", ['gären'], 'Il aime manger de la brioche avec son café.', 'non'), ('ech hu Poulet léiwer ewéi Dinde', ['léiwer', 'ewéi'], 'Je préfère le poulet à la dinde.', 'oui'), ('ech hunn dat schwaarzt Brout am léifsten', ['am léifsten'], "C'est le pain noir que je préfère.", 'non')]
GOUT = [("ech hunn d'Porretten net gär", 'gär', "Je n'aime pas les poireaux."), ('ech hu léiwer Schockela ewéi Mokuch', 'léiwer', 'Je préfère le chocolat à la réglisse.'), ('fir Dessert iessen ech am léifsten Uebst', 'am léifsten', "Au dessert, ce que je préfère, c'est manger des fruits."),
        ('häss de gär e Glas Jus?', 'gär', 'Tu voudrais un verre de jus ?'), ('ech iesse Saint-pierre nach léiwer ewéi Lott', 'léiwer', 'Je préfère encore le saint-pierre à la lotte.'), ('ech iessen Zelleri am léifsten als Zalot', 'am léifsten', "Le céleri, c'est en salade que je le préfère.")]
ECH = [('gär', "j'aime", 1), ('léiwer', 'je préfère', 2), ('am léifsten', 'plus que tout', 3)]
marche = svg('0 0 178 40', ''.join(f'<path d="M{i*60} {30-i*9}H{(i+1)*60-2}V40H{i*60}Z" fill="{c}"/><text x="{i*60+29}" y="{37.6}" text-anchor="middle" font-size="5" fill="#fff" font-weight="600" style="font-family:SS">{f}</text>' + ''.join(m('coeur', i*60+29+(q-(n-1)/2)*11, 24-i*9, 9, '#B31224', bord=False) for q in range(n)) for i, ((w, f, n), c) in enumerate(zip(ECH, ('#8A5E34', '#7A2433', '#2F6B3C')))), 'width:178mm;height:40mm;display:block')
pages.append(rub('Dire ses goûts', 'Gär, léiwer, am léifsten', "Trois marches : j'aime, je préfère, je préfère entre tous. Le verbe ne change pas, seul ce petit mot monte.")
 + boite(12, 60, 186, 52, marche + '<div style="display:grid;grid-template-columns:repeat(3,58mm);gap:2mm;text-align:center;font:700 17pt/1.1 Lora;margin-top:1.4mm">' + ''.join(f'<b class="lb">{w}</b>' for w, _, _ in ECH) + '</div>')
 + boite(12, 113, 186, 34, ''.join(ex(p, g, f, c) for p, g, f, c in EXG), 'exs trois')
 + boite(12, 154, 90, 38, "<h2>Avec un nom</h2><p style='margin:0'>Une chose qu'on aime : le verbe <b class='lb'>hunn</b>, puis <b class='lb'>gär</b>. <b class='lb'>" + ph("ech hunn d'Karbrout am léifsten") + "</b> C'est le pain de seigle que je préfère.</p>", 'clair')
 + boite(108, 154, 90, 38, "<h2>Avec un verbe</h2><p style='margin:0'>Une chose qu'on aime <b>faire</b> : le verbe lui-même, puis <b class='lb'>gär</b> (ou <b class='lb'>gären</b>). Et « que » se dit <b class='lb'>ewéi</b>, après <b class='lb'>léiwer</b>.</p>", 'jaune')
 + boite(12, 200, 186, 81, '<h2><span class="cr">✎</span> Quelle marche ?</h2>' + lignes_a_trous(GOUT, 28, st='margin:0;font-size:12pt;line-height:1.15;min-height:0'), 'exo'))
adultes.CSS += '.voc td:first-child{padding-right:2.4mm}.trois{grid-template-columns:repeat(3,1fr)!important}.trois .ex p{font-size:12.4pt}'

# 9-10 douze cartes
OBJETS.update(table='#8A4B2A', chaise='#B8561C', restaurant='#2F6B3C', verre='#1F7FA6', couteau='#4A5A6A', casserole='#B31224', soupe='#C9582E', pain='#B9773F', poisson='#1F7FA6', legumes='#D9702B', gateau='#B31224')
CARTES = [('table', 'Dësch', 'la table', 'hëllef mer, den Dësch ofdecken!', 'Aide-moi à débarrasser la table !'), ('chaise', 'Stull', 'la chaise', 'sorry, ass dee Stull nach fräi?', 'Pardon, cette chaise est encore libre ?'), ('restaurant', 'Teller', "l'assiette", 'setz nach zwee Telleren op den Dësch!', 'Mets encore deux assiettes sur la table !'),
          ('verre', 'Glas', 'le verre', "hëllef mer d'Glieser ofdréchnen!", 'Aide-moi à essuyer les verres !'), ('couteau', 'Messer', 'le couteau', 'pass op, dat Messer ass schaarf!', 'Attention, ce couteau est tranchant !'), ('casserole', 'Dëppen', 'la marmite', 'de Fong vum Dëppen ass aus Metall', 'Le fond de la marmite est en métal.'),
          ('soupe', 'Zopp', 'la soupe', "d'Zopp ass fad, maach nach e bësse Salz dran!", 'La soupe est fade, ajoute un peu de sel !'), ('pain', 'Brout', 'le pain', 'ech toaste mer nach eng Tranche Brout', 'Je me fais encore griller une tranche de pain.'), ('poisson', 'Fësch', 'le poisson', 'mir ginn all Joer op de Mäertchen e Fësch iessen', 'Chaque année, nous allons à la fête foraine manger un poisson.'),
          ('legumes', 'Geméis', 'les légumes', 'beim Brot zerwéieren ech Bounen als Geméis', 'Avec le rôti, je sers des haricots comme légumes.'), ('fromage', 'Kéis', 'le fromage', 'fir den Owend hunn ech Kéis matbruecht', "Pour ce soir, j'ai apporté du fromage."), ('gateau', 'Kuch', 'le gâteau', 'seng Mamm baakt all Samschdeg e Kuch', 'Sa mère fait un gâteau tous les samedis.')]
PAYS = 'pafendall ansebuerg gelle_fra haff_reimech'.split()
def grille(dos):
    o = ''
    for i, (n, w, f, p, t) in enumerate(CARTES):
        assert trouve(TRAD, w); col, li = i % 3, i // 3; x = 12 + (2 - col if dos else col) * 62; y = 24 + li * 64
        o += boite(x, y, 62, 64, f'<b>{f}</b><p>{ph(p)}</p><p style="color:#33260F;font-weight:400;font-size:11pt;margin-top:1.4mm">{t}</p>' if dos else minicarte(i, n, article(w), genre(w), 'mini_' + PAYS[li]), 'fc' + (' dos' if dos else ' rec'))
    return o
pages.append('<div class="rub seul">À découper : douze cartes pour mettre la table</div>' + grille(False))
pages.append('<div class="rub seul">Au dos : le sens, et une phrase à dire</div>' + grille(True))

# 11 le menu
MENU = [('Entrée', 'soupe', '#C9582E', 'als Entrée gouf et eng pikant Zopp', 'En entrée, il y avait une soupe épicée.'), ('Haaptplat', 'poisson', '#1F7FA6', 'als Haaptplat gouf et gegrillten Zander mat Mangold', 'Le plat principal était du sandre grillé, avec des blettes.'), ('Dessert', 'gateau', '#B31224', 'als Dessert gëtt et e Stéck Taart', 'En dessert, il y a une part de tarte.')]
PLATS = [('als Entrée gëtt et haut Ham a Meloun', 'Entrée', "Aujourd'hui, il y a du jambon et du melon."), ('fir Dessert gëtt et haut eng Uebstzalot', 'Dessert', "Aujourd'hui, il y a une salade de fruits."), ('als Haaptplat gouf et eng Entrecôte mat Fritten an Zalot', 'Haaptplat', 'Il y avait une entrecôte avec des frites et de la salade.'), ('als Entrée gouf et gereechert Frell', 'Entrée', 'Il y avait de la truite fumée.'), ('als Dessert gouf et eng Vanillsglace mat waarmem Schockela drop', 'Dessert', 'Il y avait une glace à la vanille nappée de chocolat chaud.')]
pages.append(rub("De l'entrée au dessert", 'Le menu', "Trois mots suffisent pour l'annoncer. Vous en connaissez déjà deux. Le troisième, <b class='lb'>Haaptplat</b>, est le plat principal.")
 + boite(12, 60, 186, 72, ''.join(f'<div><h3>{w}</h3>{svg("-13 -12 26 18", tarte(0, 4, 1.05), "width:29mm;height:20mm;margin-bottom:4mm") if w == "Dessert" else svg("-52 -46 104 92", decoupe(n, 0, 0, 78, c, True), "width:26mm;height:23mm")}<p><span class="lb">{ph(p)}</span>{f}</p></div>' for w, n, c, p, f in MENU), 'mn3')
 + boite(12, 138, 186, 80, '<h2><span class="cr">✎</span> <b class="lb">Entrée</b>, <b class="lb">Haaptplat</b> ou <b class="lb">Dessert</b> ?</h2>' + lignes_a_trous(PLATS, 28, st='margin:0 0 .8mm;font-size:12.6pt;min-height:0'), 'exo')
 + boite(12, 226, 66, 55, "<h2>Il y a, il y avait</h2><p style='margin:0 0 1.6mm'><b class='lb'>gëtt et</b> : il y a, on sert.</p><p style='margin:0 0 1.6mm'><b class='lb'>gouf et</b> : il y avait, on a servi.</p><p style='margin:0'>« En dessert » se dit <b class='lb'>als Dessert</b> ou <b class='lb'>fir Dessert</b>.</p>", 'jaune')
 + boite(84, 226, 114, 55, "<h2><span class='cr'>✎</span> Votre menu de fête</h2>" + ''.join(f"<p class='lig' style='margin:0 0 1mm'><b class='lb' style='flex:0 0 27mm'>{w}</b> <i></i></p>" for w in ('Entrée', 'Haaptplat', 'Dessert')) + "<p style='margin:1mm 0 0;font-size:11.4pt'>Piochez dans les cartes des pages 9 et 10.</p>", 'exo'))

# 12-13 lecture
TXT = [['mir erwaarde fir den Owend léiwe Besuch', 'ech muss nach e puer Saachen akafe goen, fir den Owend ze kachen'], ['mir hunn um Maart Porretten, Ënnen an e Kürbis kaaft', 'ech hunn eis als Dessert eng gutt Mirabellentaart gebak'], ['den Invité huet der Damm vum Haus e Bouquet iwwerreecht'],
       ['als Entrée gouf et eng pikant Zopp', 'wéi den Haaptplat zerwéiert gouf, hat ech scho keen Honger méi'], ['eis Gäscht hunn de ganzen Owend lëschteg Geschichte verzielt', "mir hu gedanzt, datt d'Suele gedämpt hunn"], ["et bleiwe just nach zwee Plättelen ze spullen", "no deem ustrengenden Dag si mir doudmidd an d'Bett gefall"]]
TXT = [' '.join(map(ph, l)) for l in TXT]
GLO = [('Besuch', 'des visiteurs'), ('akafe goen', 'faire des courses'), ('Porretten', 'poireaux'), ('Ënnen', 'oignons'), ('Kürbis', 'potiron'), ('Mirabellentaart', 'tarte aux mirabelles'), ('Invité', 'invité'), ('iwwerreecht', 'remis, offert'), ('keen Honger méi', 'plus faim'), ('lëschteg', 'drôle'), ('gedämpt', 'fumé'), ('Suelen', 'semelles'), ('spullen', 'laver'), ('doudmidd', 'mort de fatigue')]
ORDRE = [('On danse à en avoir les semelles qui fument.', 5), ('On fait le marché.', 2), ('On tombe dans son lit.', 6), ('Un invité offre un bouquet.', 3), ('On attend des visiteurs.', 1), ('On sert une soupe épicée.', 4)]
MERCI = "d'Gäscht hunn der Käche fir dat gutt Iessen ausdrécklech Merci gesot"
INV = [('den Invité huet der Damm vum Haus e Bouquet iwwerreecht', 'iwwerreecht'), ('eis Gäscht hunn de ganzen Owend lëschteg Geschichte verzielt', 'verzielt'), ('ech hunn eis als Dessert eng gutt Mirabellentaart gebak', 'gebak')]
FRI = ['offert', 'raconté', 'fait, au four']
pages.append(rub('Lecture', 'Silvester', h=112, corps=en_hiver(LEA, 82, 100, .95, '#F2B632', tete_nue=True) + en_hiver(TOM, 132, 100, .95, '#C41627', True, tete_nue=True), pos='50% 10%') + boite(12, 122, 116, 160, ''.join(f'<p style="font-size:15.4pt;line-height:1.36;margin-bottom:3.4mm">{t}</p>' for t in TXT), 'lect')
 + boite(134, 124, 64, 156, '<h2>Les mots nouveaux</h2><table class="voc" style="font-size:11.6pt">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in GLO) + '</table>', 'clair'))
pages.append(bandeau(88, pos='50% 40%')
 + boite(12, 96, 110, 92, "<h2><span class='cr'>✎</span> Dans quel ordre ?</h2><p style='margin:0 0 1.4mm'>Numérotez la soirée de 1 à 6.</p>" + ''.join(f'<p class="lig" style="margin:0 0 1.6mm;min-height:0;align-items:center"><i style="flex:0 0 9mm;height:7.6mm;border:.4mm solid var(--exo)"></i> <span style="line-height:1.15;flex:1;white-space:nowrap">{t}</span></p>' for t, _ in ORDRE), 'exo')
 + boite(130, 96, 68, 92, "<h2>La phrase de la fin</h2><p class='lb' style='font:700 14.6pt/1.25 Lora;margin:0 0 2mm'>" + ph(MERCI) + "</p><p style='margin:0 0 2mm'>Les invités ont tout spécialement remercié la cuisinière pour ce bon repas.</p><p style='margin:0'><b class='lb'>Käche</b>, avec un e : une cuisinière. <b class='lb'>Kach</b> : un cuisinier.</p>", 'jaune')
 + boite(12, 196, 186, 84, "<h2><span class='cr'>✎</span> Et hier ?</h2><p style='margin:0 0 1.6mm'>Le récit est au passé : <b class='lb'>hunn</b> ou <b class='lb'>huet</b> près du début, et l'action <b>tout au bout</b>. Retrouvez-la dans le texte.</p>" + ''.join(f'<p class="lig" style="margin:0 0 2mm"><b class="lb">{trou(p, w)[0]}</b> <i></i><b class="lb">.</b> <small>({f})</small></p>' for (p, w), f in zip(INV, FRI)) + "<p style='margin:1mm 0 0'>Et vous, avec qui fêtez-vous le 31 décembre ? Dites-le à voix haute : <b class='lb'>Mir feieren dëst Joer Silvester mat…</b></p>", 'exo'))
for p, _ in INV: assert ph(p) in ' '.join(TXT)

# 14 mots croisés
DEF = dict(DËSCH='On y pose les assiettes', TELLER='Il en faut un par invité', GLAS='On y verse l\'eau', MESSER='Il coupe', ZOPP='Elle fume dans l\'assiette creuse', KÉIS='Il se mange avant le dessert', KUCH='On y plante les bougies', BROUT='Le boulanger le fait', STULL='On s\'assoit dessus', KÄERZ='Elle éclaire la table', SALZ='Il manque à une soupe fade')
for w in DEF: assert trouve(TRAD, w.capitalize()), w
GX, PX_, LX, HX = croise(DEF)
num = numeros(PX_); assert len(PX_) == len(DEF) == 11
grillex = lambda sol=False: grille_croisee(GX, num, sol)
COUV = [('Forschett', 'la fourchette'), ('Teller', "l'assiette"), ('Messer', 'le couteau'), ('Läffel', 'la cuillère'), ('Glas', 'le verre')]
sol = (S('Page 3', ph('ech kommen den Owend nach laanscht') + '<br>' + ph(NON[0][0]) + '<br>' + ph('villmools Merci, du bass en Engel!')) + S('Page 5', num_l(q for _, _, q in QUI_)) + S('Page 7', num_l(w for _, w, _, _ in CONS) + '<br>' + num_l(w for _, w, _ in BOUT))
       + S('Page 8', num_l(w for _, w, _ in GOUT)) + S('Page 11', num_l(w for _, w, _ in PLATS)) + S('Page 13', 'De haut en bas : ' + ' · '.join(str(n) for _, n in ORDRE) + '<br>' + num_l(w for _, w in INV)) + S('Page 15', num_l(w for w, _ in COUV)))
EC = min(9.6, 94 / LX, 84 / HX)
pages.append(rub('Mots croisés', 'Onze mots de la table', 'Sans article, et avec les accents : <b class="lb">é</b>, <b class="lb">ë</b> et <b class="lb">e</b> sont trois lettres différentes.'.replace('class="lb"', 'class="rg"'))
 + boite(12, 60, 100, 97, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 62, 80, 50, '<h2>Horizontalement</h2>' + definitions(DEF, PX_, num, 'h'), 'clair df dfp') + boite(118, 119, 80, 41, '<h2>Verticalement</h2>' + definitions(DEF, PX_, num, 'v'), 'clair df dfp')
 + boite(12, 170, 186, 110, '<h2>Les solutions</h2><div class="solp"><div>' + sol + '</div><div><h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grillex(True), f'width:56mm;height:{56*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))

# 15 la carte du numéro
carte_du_numero('Forschett', 'fourchette', 'crossword', {3: 2})
def couvert():
    """Le couvert vu de dessus : fourchette à gauche, couteau et cuillère à droite, verre en haut."""
    g = '#8496A8'; b = '#4A5A6A'
    f = f'<path d="M14 6V15Q14 19 17.4 19.6L16.8 42H20.8L20.2 19.6Q23.6 19 23.6 15V6H21.9V14H19.7V6H17.9V14H15.7V6Z" fill="{g}" stroke="{b}" stroke-width=".5"/>'
    a = f'<circle cx="45" cy="26" r="18.6" fill="#fff" stroke="{b}" stroke-width=".6"/><circle cx="45" cy="26" r="12.6" fill="#EEF3F7" stroke="{g}" stroke-width=".5"/>'
    c = f'<path d="M69.4 6Q74 12 73.6 25H71.8V42H68.4V6Z" fill="{g}" stroke="{b}" stroke-width=".5"/>'
    l = f'<ellipse cx="82" cy="12" rx="4.4" ry="6.6" fill="{g}" stroke="{b}" stroke-width=".5"/><path d="M81.1 18.4H82.9L83.6 42H80.4Z" fill="{g}" stroke="{b}" stroke-width=".5"/>'
    v = '<circle cx="98" cy="12" r="7" fill="#DFF2FA" stroke="#5C8CA6" stroke-width=".8"/><circle cx="98" cy="12" r="4.6" fill="#8CCBE6"/>'
    pt = ''.join(f'<circle cx="{x}" cy="{y}" r="3.3" fill="#B31224"/><text x="{x}" y="{y+1.75}" text-anchor="middle" font-size="5" font-weight="700" fill="#fff" style="font-family:SS">{i}</text>' for i, (x, y) in enumerate(((10, 37), (45, 26), (64, 41.4), (88, 37), (98, 24)), 1))
    return svg('4 1 104 45', f + a + c + l + v + pt, 'width:97mm;height:42mm;display:block')
pages.append(rub('La carte du numéro', 'Forschett, et la gorge du Loup', h=96, pos='50% 30%')
 + carte_lue('forschett', 138, 36, 46, ('force', 'scene', 'nature', 'jeu', 'etoiles'))
 + legende(107, [('Le nombre : 9', 'Ses neuf lettres.'), ('La scène', 'Wollefsschlucht.'), ('Nom féminin', '<b class="lb">d\'Forschett</b>'), ('Le jeu', 'Kräizwuert, Difficile.'), ('Trois étoiles', 'Rare.')], '10.4pt')
 + boite(12, 127, 122, 62, """<h2>Derrière la carte, un vrai lieu</h2><p>Près d'Echternach, un sentier de forêt passe entre deux hautes parois de grès. C'est la <b>Wollefsschlucht</b>, la gorge du Loup, sur la route 2 du Mullerthal Trail.</p><p>Son nom est récent : un promeneur venu de Trèves le lui donne en 1881. Avant, les habitants d'Echternach l'appelaient la brèche du diable.</p><p style="margin:0"><b>À voir sur place :</b> les parois, où les couches de la roche se lisent comme des pages, et l'escalier qui y monte.</p>""", 'clair', 'font-size:12.2pt')
 + boite(140, 127, 58, 62, '<h2>Trois repères</h2>' + reperes_lieu([('50 m', "La hauteur que les parois peuvent atteindre."), ('1881', 'La gorge reçoit son nom.'), ('900 m', 'À pied, depuis le parking Trooskneppchen.')], 'var(--acc)'), 'jaune')
 + boite(12, 197, 98, 30, '<h2>À retenir</h2><p style="margin:0 0 1mm"><b class="lb">' + ph('ech iessen de Poulet mat Messer a Forschett') + '</b> Je mange le poulet avec couteau et fourchette.</p><p style="margin:0"><b class="lb">' + ph('dee Fiels besteet aus Sandsteen') + '</b> Cette roche est faite de grès.</p>', 'jaune', 'font-size:11.6pt;line-height:1.25')
 + boite(116, 197, 82, 30, "<h2>Ajoutez-la</h2>" + flashcode('a2-hs2027', 'Forschett') + "<p style='margin:0'>Dans votre carnet, touchez <b>Recevoir</b> et visez ce code.</p>", 'clair avecqr bas', 'font-size:12pt')
 + boite(12, 235, 186, 47, '<h2><span class="cr">✎</span> Le couvert est mis. Nommez les cinq objets.</h2><div style="display:flex;gap:6mm;align-items:center">' + couvert() + '<div style="flex:1">' + ''.join(f'<p class="lig" style="margin:0 0 .6mm;min-height:0"><b>{i}.</b> <i></i></p>' for i in range(1, 6)) + '</div></div>', 'exo'))

# 16 l'application. 20 touches pour 34 caractères : compté par magazine/clavier.js le 2026-12-26 (à recompter si la phrase change)
PHRASE = 'Ech wënschen Iech e gudden Appetit'; assert len(PHRASE) == 34
pages.append(promo('a2-hs2027', 'veianen_nouvelan_haut', 'À table !<br>Dites-le par écrit.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'La voisine', svg('-16.5 -64 34 34', pp(DAME, 0, 0, 1)), '<p class="lb">' + ph('mir kachen eng Bouneschlupp fir eis Gäscht') + '</p>', 'Ech wënschen Iech e <u>gudd</u>',
    '<p>Votre voisine prépare une soupe aux haricots pour ses invités. Répondez-lui :</p><p><b class="lb">' + PHRASE + '!</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 20, PHRASE,
    '<p><b>Le prochain numéro :</b> Beim Dokter</p><p>famibelle.github.io/LuxKeyb</p>').replace('Le défi du mois', 'Le défi du numéro'))

SUITE = [('', ''), ('', ''), ('gelle_fra_hiver_nuit', 'Inviter'), ('veianen_nouvelan', 'Lire'), ('', 'Proposer'), ('veianen_hiver_nuit', 'Comprendre'), ('pafendall_hiver', 'Écrire'), ('fouer_hiver_nuit', 'Comparer'), ('', 'Découper'), ('', 'Réviser'),
         ('stad_hiver', 'Annoncer'), ('veianen_nouvelan', 'Lire'), ('veianen_hiver', 'Raconter'), ('breedewee_hiver', 'Jouer'), ('wollefsschlucht_rare_hiver', 'Découvrir'), ('veianen_nouvelan_haut', '')]
ecrire(ICI, pages, f'Wuertschatz A2, hors-série {AN}', SUITE, 'a2')

# le garde-fou : chaque texte luxembourgeois imprimé se lit tel quel dans une phrase du LOD, ou est un mot du dictionnaire
import html as H
page = (ICI / 'index.html').read_text(); vus, faux = set(), []
net = lambda t: re.sub(r'\s+', ' ', H.unescape(re.sub(r'<[^>]+>', ' ', t))).strip()
REF = [re.sub(r'[.]$', '', p).lower() for p in LOD]
for m in re.finditer(r'<div class="bul[^>]*>(.*?)</div>|<(b|p) class=["\']?(?:lb|ph)["\']?(?: [^>]*)?>(.*?)</\2>|<div class="b lect"[^>]*>(.*?)</div>|<table class="voc">(.*?)</table>', page, re.S):
    x = m[1] or m[3] or m[4] or ' '.join(f'<q>{a}.</q>' for a in re.findall(r'<tr><td>(.*?)</td>', m[5] or ''))
    for f in re.split(r'(?<=[.!?…]) (?=[A-ZÉ„]|[a-zé])', net(x)) if m[4] or m[5] else [net(x)]:
        g = re.sub(r'^\d+\. | (?=[?!,])|[.…]+\??$', '', f).strip(' .,')
        if not g or g in vus: continue
        vus.add(g)
        if not any(re.search(rf'(?<!\w){re.escape(g.lower())}(?!\w)', p) for p in REF) and not trouve(TRAD, g): faux.append(g)
assert len(vus) > 80, len(vus)
assert not faux, ('hors du LOD', faux)
