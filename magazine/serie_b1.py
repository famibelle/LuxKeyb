"""Les pages d'un numéro B1, à partir de son contenu. Toutes les phrases luxembourgeoises viennent du LOD, au mot près : garde_fou() arrête la fabrication sinon."""
import random
from serie_a1 import *
LB = lambda t: f'<b class="lb">{t}</b>'
P = lambda p: LB(ph(p))
duo = lambda l: ''.join(f'<p>{P(a)}<small>{b}</small></p>' for a, b in l)
def une(mois, no, titre, accroches, lieu, corps, haut=0):
    return couverture(('#4A2444', '#FFD76A', '#FFF3E0'), 'Niveau B1', 'Le magazine pour discuter en luxembourgeois', f'N° {no} · {mois} {AN} · Mensuel · Gratuit', titre, accroches, lieu, haut, corps)
def edito(texte, som, saurez, colonne, perso_):
    return ('<div class="colonne">' + decor(colonne, 'width:100%;height:100%;display:block', '36% 100%') + svg('0 0 70 297', perso_, 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, f'<div class="moien">Moien !</div><p class="gd">{texte}</p>')
     + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in som), 'serre treize')
     + boite(10, 18, 52, 92, '<h2>Vous saurez</h2><ul>' + ''.join(f'<li>{x}</li>' for x in saurez) + '</ul>', 'clair')
     + boite(10, 118, 52, 112, "<h2>Mode d'emploi</h2><p><b style='color:#A3174A'>En rouge</b>, le luxembourgeois. <b>Chaque phrase vient du dictionnaire officiel</b>, au mot près.</p><p>Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 14, ou au bas de la page.</p><p>Un mot à chercher : <b>lod.lu</b></p>", 'clair')
     + mentions(228, 52, "Phrases, mots et voix : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public et CC0. Agenda : visitluxembourg.com, sitraka.lu (CC BY 4.0).", 'Lora et Source Sans 3', 76, 122, 'oursclair'))
def feuilleton(sur, titre, chapo, etapes, mots, cote, exo):
    """[etapes] : (date, ce qui se passe, phrase, traduction) × 6. [mots] : (mot, sens) × 6. [cote], [exo] : (titre, contenu)."""
    for w, _ in mots: assert trouve(TRAD, w), w
    return (rub(sur, titre, chapo) + boite(12, 60, 124, 176, ''.join(f'<div class="ep an"><b>{m}</b><div><em>{n}</em>{P(a)}<small>{b}</small></div></div>' for m, n, a, b in etapes))
     + boite(142, 64, 56, 88, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="lb">{article(a)}</b><small>{b}</small></td></tr>' for a, b in mots) + '</table>', 'jaune')
     + boite(142, 162, 56, 74, f'<h2>{cote[0]}</h2>{cote[1]}', 'clair') + boite(12, 244, 186, 37, f'<h2><span class="cr">✎</span> {exo[0]}</h2>{exo[1]}', 'exo'))
def debat(titre, chapo, b1_, b2_, pour, contre, avis, question, src='Phrases du dictionnaire officiel. Le débat est imaginaire.'):
    """[b1_], [b2_] : (phrase, traduction) des deux bulles."""
    col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + duo(l), 'avis ' + cls)
    return (rub('Pour ou contre', titre, chapo, h=97, pos='50% 100%', corps=pp(LEA, 22, 104, .92) + pp(TOM, 46, 104, .92, geste='salut') + pp(VEND, 160, 104, .92, inv=True) + pp(DAME, 184, 104, .92, inv=True))
     + bulle(f'{P(b1_[0])}<small>{b1_[1]}</small>', 'left:60mm;bottom:236mm;width:80mm', 210, 297, (66, 61), (72.5, 61), (56.8, 77.5), (0, -1))
     + bulle(f'{P(b2_[0])}<small>{b2_[1]}</small>', 'right:66mm;top:67mm;max-width:74mm', 210, 297, (144, 71), (144, 77), (150, 75.5), (-1, 0))
     + col(12, 'Pour', pour, 'pour') + col(108, 'Contre', contre, 'contre') + boite(12, 218, 90, 63, '<h2>Pour discuter</h2>' + duo(avis), 'jaune avis')
     + boite(108, 218, 90, 63, f'<h2><span class="cr">✎</span> Et vous ?</h2><p>{question}</p>' + '<p class="lig"><i></i></p>' * 2 + f'<p class="src">{src}</p>', 'exo'))
def neuf(sur, titre, chapo, bandes, questions, cote, consigne='On vous parle… répondez !', bas=''):
    """Trois bandes de trois phrases. [bandes] : (titre, phrases) × 3. [bas] : un encadré à la place des questions."""
    o = ''.join(boite(12, y, 186, 38, f'<h2>{t}</h2><div class="tri">' + duo(l) + '</div>', 'avis ' + c) for y, (t, l), c in zip((64, 110, 156), bandes, ('mais', 'pour', 'contre')))
    if bas: return rub(sur, titre, chapo) + o + bas
    return (rub(sur, titre, chapo) + o + boite(12, 204, 122, 77, f'<h2><span class="cr">✎</span> {consigne}</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{P(a)}<br><small>{b}</small></p><p class="lig"><i></i></p>' for a, b in questions), 'exo')
     + boite(140, 204, 58, 77, f'<h2>{cote[0]}</h2>{cote[1]}', 'jaune'))
def marque(p, g):
    """La phrase, avec les mots [g] surlignés, dans l'ordre où ils viennent. « w* » : la dernière fois que w paraît."""
    q = ph(p)
    for x in g:
        fin = x.endswith('*'); x = x.rstrip('*'); l = [m for m in re.finditer(rf'(?<![\w>]){re.escape(x)}(?![\w<])', q)]; assert l, (x, q)
        m = l[-1 if fin else 0]; q = q[:m.start()] + f'<span class="vb">{x}</span>' + q[m.end():]
    return q
def regle(titre, chapo, quatre, reperes, exo, consigne="Remettez la fin dans l'ordre"):
    """[quatre] : (mot, sens, phrase, mots surlignés, traduction). [exo] : (phrase, dernier mot du début, traduction) : la suite est à remettre en ordre."""
    fins = []
    for p, w, _ in exo:
        a, b = ph(p).split(f' {w} ', 1); mots = b.rstrip('.!').split(); r = random.Random(p); m2 = mots[:]
        while m2 == mots or m2[-1] == mots[-1]: r.shuffle(m2)
        fins.append((f'{a} {w}', m2, b))
    return (rub('La règle du numéro', titre, chapo)
     + boite(12, 57, 186, 110, ''.join(f'<div><b class="lb">{t}</b><span>{f}</span><p class="lb">{marque(p, g)}</p><small>{tr}</small></div>' for t, f, p, g, tr in quatre), 'quatre')
     + boite(12, 177, 58, 104, '<h2>Trois repères</h2>' + reperes, 'jaune')
     + boite(76, 177, 122, 87, f'<h2><span class="cr">✎</span> {consigne}</h2>' + ''.join(f'<p class="q1"><b>{i}.</b> {LB(d)} <span class="mel">{" · ".join(m2)}</span></p><p class="lig"><i></i></p>' for i, (d, m2, _) in enumerate(fins, 1)), 'exo rem')
     + boite(76, 266, 122, 15, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, _, b) in enumerate(fins, 1)) + '</div>', 'inv'))
OD = [4, 2, 5, 0, 3, 1]
def relier(titre, chapo, rel, continuez, rappel):
    """[rel] : (début, fin, traduction) × 6. Rend la page et ses solutions."""
    for a, b, _ in rel: lod(f'{a} {b}')
    cle = {k: 'ABCDEF'[i] for i, k in enumerate(OD)}; cap = lambda a: a[0].upper() + a[1:]
    page = (rub('À vous de relier', titre, chapo)
     + boite(12, 62, 186, 122, '<h2><span class="cr">✎</span> Reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b>{LB(cap(a))}<u></u></p>' for i, (a, _, _) in enumerate(rel, 1)) + '</div><div>' + ''.join(f'<p><u></u>{LB(rel[k][1])}<b class="nn">{"ABCDEF"[i]}</b></p>' for i, k in enumerate(OD)) + '</div></div>', 'exo')
     + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{LB(cap(a))}…<br><small>{f}</small></p><p class="lig"><i></i></p>' for a, f in continuez), 'exo')
     + boite(140, 194, 58, 87, '<h2>Avant de rendre</h2>' + rappel, 'jaune'))
    return page, num_l(cle[k] for k in range(6)) + '<br>' + '<br>'.join(f'{i}. {f}' for i, (_, _, f) in enumerate(rel, 1))
def quatre_et_trous(sur, titre, chapo, quatre, cote, exo_titre, trous, aide=''):
    """Page 8 : quatre phrases à surlignage, un encadré, un exercice à trous (phrase, mot, traduction)."""
    return (rub(sur, titre, chapo) + boite(12, 58, 186, 88, ''.join(f'<div><p class="lb">{marque(p, g)}</p><small>{f}</small></div>' for p, g, f in quatre), 'quatre petit')
     + boite(12, 154, 66, 127, f'<h2>{cote[0]}</h2>{cote[1]}', 'jaune')
     + boite(84, 154, 114, 127, f'<h2><span class="cr">✎</span> {exo_titre}</h2>{aide}' + a_trous(trous, 22, 13), 'exo'))
def lecture_b1(titre, recit, gloses, corps='', pos='50% 100%'):
    """[recit] : (moment, texte français avec P('phrase du LOD'))."""
    return (rub('Lecture', titre, h=109, corps=corps or pp(TOM, 74, 104, 1, geste='salut') + pp(LEA, 132, 104, 1, inv=True), pos=pos)
     + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in recit), 'recit')
     + boite(140, 122, 58, 150, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="lb">{a}</b><small>{b}</small></td></tr>' for a, b in gloses) + '</table>', 'clair glo'))
def questions(ql, titre2, consigne, lignes_, cote, corps='', pos='50% 80%'):
    return (bandeau(92, corps=corps or pp(DAME, 58, 86, .95) + pp(LEA, 150, 86, .95, inv=True, geste='parler'), pos=pos)
     + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(ql, 1)), 'exo')
     + boite(12, 194, 122, 87, f'<h2><span class="cr">✎</span> {titre2}</h2><p>{consigne}</p>' + ''.join(f'<p class="lig">{LB(a)} <i></i></p>' for a in lignes_), 'exo')
     + boite(140, 194, 58, 87, f'<h2>{cote[0]}</h2>{cote[1]}', 'jaune'))
def ecoute(titre, sons, adresse, melange=(4, 1, 5, 2, 0, 3)):
    """[sons] : (phrase, mot à entendre, sujet, traduction, identifiant de la voix)."""
    def t2(p, w):
        a, b = trou(p, w); return (LB(a) if a else '') + ' <i></i>' + (' ' + LB(b) if re.search(r'\w', b) else f'<b>{b}</b>')
    return (rub("À l'écoute", titre, "Une seule voix, à vitesse normale. Écoutez <b>avant</b> de lire : c'est là que l'oreille travaille.")
     + boite(12, 62, 70, 74, '<h2>Scannez, écoutez</h2><div class="ecou">' + qr(adresse, 'écouter les six phrases') + '</div><p class="pt">Vingt secondes en tout. Réécoutez autant que vous voulez.</p>', 'jaune')
     + boite(88, 62, 110, 74, '<h2><span class="cr">✎</span> 1. De quoi parle-t-on ?</h2><p>Écrivez le numéro de la phrase.</p><div class="num">' + ''.join(f'<p><i></i>{sons[k][2]}</p>' for k in melange) + '</div>', 'exo')
     + boite(12, 146, 186, 84, '<h2><span class="cr">✎</span> 2. Quel mot entendez-vous ?</h2>' + ''.join(f'<p class="lig tr"><b>{i}</b> {t2(p, w)}</p>' for i, (p, w, *_) in enumerate(sons, 1)), 'exo')
     + boite(12, 238, 186, 43, '<div><p><b>1.</b> ' + ' · '.join(f'{sons[k][2]} : <b>{k+1}</b>' for k in melange) + '</p><p style="margin:0"><b>2.</b> ' + ' '.join(f'<b>{i} {w}.</b> {f}' for i, (_, w, _, f, _) in enumerate(sons, 1)) + '</p></div>', 'inv'))
def ecrire_(titre, chapo, kit, plan, feuille, conseil):
    """[kit] : (rubrique, phrases). [plan] : (question, nombre de lignes). [conseil] : (phrase, traduction)."""
    return (rub("À vous d'écrire", titre, chapo)
     + boite(12, 62, 78, 158, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + duo(l) for t, l in kit), 'jaune avis kit')
     + boite(96, 62, 102, 219, f'<h2><span class="cr">✎</span> {feuille}</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(plan, 1)), 'exo')
     + boite(12, 230, 78, 51, f"<h2>Le conseil</h2><p style='margin:0'>{P(conseil[0])}<small>{conseil[1]}</small></p>", 'clair avis'))
def croises_b1(clue, sol, sol2):
    """[clue] : {MOT: phrase du LOD qui le contient}."""
    def ind(w, p):
        r, n = re.subn(rf'(?<!\w){w}(?!\w)', '…', ph(p), flags=re.I); assert n == 1, (w, p); return LB(r.replace('….', '…'))
    defs_ = {w: ind(w, p) for w, p in clue.items()}; gx, px, lx, hx = croise(defs_); num = numeros(px); assert len(px) == len(defs_); ec = min(9.6, 94 / lx, 92 / hx)
    deux = lambda h: h.replace(' lettres)', ')'); r = min(62, 40 * lx / hx)
    return (rub('Mots croisés', 'Douze phrases à trou', "Trouvez le mot qui manque, accents compris. Entre parenthèses, son nombre de lettres.")
     + boite(12, 60, 100, 100, svg(f'-.5 -.5 {lx*10+1} {hx*10+1}', grille_croisee(gx, num), f'width:{lx*ec:.1f}mm;height:{hx*ec:.1f}mm;margin:0 auto'), 'cx')
     + boite(118, 60, 80, 109, '<h3>Horizontalement</h3>' + deux(definitions(defs_, px, num, 'h')) + '<h3 style="margin-top:2mm">Verticalement</h3>' + deux(definitions(defs_, px, num, 'v')), 'clair df dfp')
     + boite(12, 177, 186, 104, '<h2>Les solutions</h2><div class="solp"><div>' + sol + '</div><div>' + sol2 + '<h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {lx*10+1} {hx*10+1}', grille_croisee(gx, num, True), f'width:{r:.1f}mm;height:{r*hx/lx:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))
def page_ecoute(ici, numero, theme, sons):
    """La page web de la rubrique « À l'écoute », publiée à côté du magazine."""
    for x in sons: assert (ici / f'sons/{x[4]}.m4a').exists(), x[4]
    (ici / 'ecoute.html').write_text('<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Wuertschatz B1, ' + numero + ' : à l\'écoute</title><style>body{margin:0;font:18px/1.45 system-ui,sans-serif;background:#FFFDF7;color:#2A1A28}header{background:#4A2444;color:#FFF3E0;padding:28px 20px}h1{margin:0 0 6px;font:700 30px/1.15 Georgia,serif}header p,li p{margin:0}main{max-width:640px;margin:auto;padding:20px}ol{list-style:none;margin:0;padding:0}li{background:#F4E8F0;margin:0 0 14px;padding:16px}li b{font:700 22px Georgia,serif;color:#6B2A5E}audio{width:100%;margin:8px 0}summary{cursor:pointer;padding:8px 0;color:#6B2A5E;font-weight:600}.lb{color:#A3174A;font-weight:700}footer{font-size:15px;color:#5A4B55}</style></head><body><header><h1>À l\'écoute</h1><p>Wuertschatz B1, ' + numero + ' : ' + theme + '</p></header><main><p>Écoutez d\'abord sans lire, le magazine sous les yeux.</p><ol>'
     + ''.join(f'<li><b>{i}</b><audio controls preload="none" src="sons/{s}.m4a"></audio><details><summary>Voir le texte</summary><p class="lb" lang="lb">{ph(p)}</p><p>{f}</p></details></li>' for i, (p, _, _, f, s) in enumerate(sons, 1))
     + '</ol><footer>Phrases et voix : Lëtzebuerger Online Dictionnaire, Zenter fir d\'Lëtzebuerger Sprooch (CC0).</footer></main></body></html>')
adultes.CSS += """.treize .som{padding:.35mm 0}.treize .som>div{line-height:1.12}.treize .som strong{font-size:12.4pt;line-height:1.1}.treize .som div span{font-size:11pt;line-height:1.1;display:block}.treize .som>b{font-size:17pt;line-height:1.35}.ep{display:flex;gap:5mm;margin-bottom:4.6mm}.ep>b{font-family:Lora;font-size:30pt;line-height:.9;color:var(--acc);width:9mm;flex:none}.ep .lb{font-size:15.4pt;line-height:1.22;display:block}.ep small{display:block;font-size:12pt;line-height:1.2;color:#4A4234;margin-top:.8mm}.voc.un td{padding:.9mm 0}.voc.un b{display:block;line-height:1.15}.voc.un small{font-size:11pt;color:#4A4234;font-weight:400;display:block;line-height:1.15}.reg3{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}
.tri{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}.tri p{margin:0!important}.mais{padding:7mm 5mm 3mm;background:var(--or)}.mais>h2:first-child{background:#8A5A00!important}
.nn{display:inline-block;flex:none;width:6.4mm;height:6.4mm;line-height:6.2mm;text-align:center;background:var(--acc);color:#fff;font-size:11.4pt;font-weight:700}.moit{display:grid;grid-template-columns:1fr 1fr;gap:14mm}.moit p{display:flex;align-items:center;gap:3mm;min-height:14.4mm;margin:0 0 2.4mm;line-height:1.2;font-size:13.4pt}.moit .lb{flex:1}.moit u{flex:none;width:3mm;height:3mm;border-radius:50%;background:#1A1A1A;order:9}.moit div+div u{order:0}.moit div+div .nn{order:9}
.quatre.petit{gap:4mm 5mm}.quatre.petit>div{padding:3mm 5mm}.quatre.petit p{margin:0 0 1mm;font-size:14.4pt}.conj.b1{font-size:14pt}.conj.b1 th{font-size:15pt;padding:1.6mm 3mm;background:var(--acc)!important;color:#FFF8E6!important}.conj.b1 td{padding:1.7mm 3mm;color:#A3174A}.conj.b1 td:first-child{color:#4A4234}
.situ{display:grid;grid-template-columns:70mm 1fr;gap:8mm}.situ p{display:flex;gap:3mm;align-items:center;min-height:13.6mm;margin:0 0 2mm;line-height:1.2}.situ i{width:8mm;height:8mm;border:.4mm solid #4A4234;margin-left:auto;flex:none;background:#fff}
.duoav{display:grid;grid-template-columns:1fr 1fr;gap:8mm}.duoav p{margin:0!important}.recit h3{color:var(--acc);font-size:14pt;margin:0 0 .6mm}.recit p{font-size:13.6pt;line-height:1.33;margin-bottom:2.6mm}.glo .voc.un td{padding:.75mm 0}.kit h3{margin:1.6mm 0 1mm;font-size:13.4pt}.large{min-height:9.6mm!important;margin-bottom:1.6mm!important}.solp h3{color:var(--ptx2,#3A1A34)}.df .lb{color:#1A1A1A;font-weight:400}
.bul small,.avis small{display:block;font-weight:400;font-size:11pt;line-height:1.2;color:#4A4234;margin-top:.6mm}.lb{color:#A3174A}.avis p{margin-bottom:2.6mm;line-height:1.2}.avis .lb{font-size:13pt}.jaune.avis p{margin-bottom:1.6mm}.pour,.contre{padding:7mm 5mm 3mm}.pour{background:#E3F1EA}.contre{background:#FBE6E1}.b.pour>h2:first-child{background:#1F6B5A!important}.b.contre>h2:first-child{background:#A32A1C!important}.b.pour>h2:first-child,.b.contre>h2:first-child{all:unset;position:absolute;left:5mm;top:-4mm;font-weight:700;font-size:15pt;color:#FFF8E6;padding:1mm 5mm 1.2mm}
.src{font-size:10pt;color:#5A4B33;margin:0}.vb{background:#FFD96B;border-radius:0;color:#5A1030;padding:0 .7mm}.quatre{display:grid;grid-template-columns:1fr 1fr;gap:5mm}.quatre>div{background:var(--ton);padding:4mm 5mm}.quatre>div>b.lb{font-family:Lora;font-size:25pt;line-height:1;color:var(--acc)}.quatre>div>span{font-size:13pt;margin-left:3mm;color:#4A4234}.quatre p{font-size:15pt;line-height:1.3;margin:2.4mm 0 1.4mm}.quatre small{font-size:11.6pt;display:block;line-height:1.2;color:#4A4234}
.rem .q1{margin:0;line-height:1.2;font-size:12.6pt}.rem .lig{margin:0 0 1.6mm;min-height:7mm}.mel{color:#1A1A1A;white-space:nowrap}.inv{font-size:10.6pt;line-height:1.25;color:#4A4234;display:flex;align-items:center}.inv>div{transform:rotate(180deg)}
.ecou{display:flex;justify-content:center}.ecou svg{width:39mm;height:39mm}.ecou+.pt{font-size:11.4pt;line-height:1.2;margin:1.6mm 0 0}.num p{display:flex;align-items:center;gap:3mm;margin:0 0 1.5mm;font-size:13.4pt}.num i{width:7mm;height:7mm;border:.4mm solid #4A4234;flex:none;background:#fff}.tr{flex-wrap:wrap;margin-bottom:2.2mm;gap:1.4mm}.tr i{flex:0 0 32mm!important}.tr>b:first-child{color:var(--acc);font-family:Lora;font-size:15pt;margin-right:1mm}
.ep.an{gap:4mm;margin-bottom:3.6mm}.ep.an>b{font-size:14pt;line-height:1.15;width:24mm}.ep.an em{display:block;font-style:normal;font-size:12.4pt;line-height:1.2;color:#1A1A1A;margin-bottom:.4mm}.quatre>div>b.tt{font-family:Lora;font-size:19pt;line-height:1.3;color:var(--acc)}.formule{background:#fff;padding:2.4mm 3mm;text-align:center;font:700 16pt/1.4 Lora;margin:0 0 2mm!important}.sep td{padding:1mm 0;vertical-align:top}.sep small{display:block;font-size:11pt;color:#4A4234}.sepx .tr,.court .tr{display:block;line-height:1.45}.sepx .tr i,.court .tr i{display:inline-block;width:32mm;height:5mm;vertical-align:baseline}.court .tr i{width:18mm}.sepx small .lb{font-size:11.6pt}.ep.an{margin-bottom:2.6mm}.ep.an .lb{font-size:13.6pt;line-height:1.18}.ep.an small{font-size:11.2pt;margin-top:.3mm}"""
