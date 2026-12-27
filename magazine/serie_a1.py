"""Les pages d'un numéro A1, à partir de son contenu : chaque construire.py n'écrit que ses textes, ses dessins et sa règle.

Toutes les phrases luxembourgeoises viennent du LOD, au mot près (décision de Medhi) : garde_fou() arrête la fabrication sinon."""
import html as H, sys
from adultes import *
import adultes, manger as A
AN = 2027
maj = lambda p, fin='.': p[0].upper() + p[1:] + ('' if p[-1] in '.!?' else fin)
def ph(p, fin='.'):
    """Une phrase du LOD, avec sa majuscule et son point."""
    return maj(lod(p), fin)
def trou(p, w):
    """La phrase [p] du LOD, coupée au mot [w] à retrouver."""
    c = re.split(rf"(?<!\w){re.escape(w)}(?!\w)", ph(p), maxsplit=1, flags=re.I); assert len(c) == 2, (p, w)
    return c[0].strip(), c[1].strip()
lbl = lambda x: f'<b class="lb">{x}</b>' if x else ''
def a_trous(l, large=30, pt=12.6):
    """[(phrase, mot à retrouver, traduction)] : des phrases à compléter, l'une sous l'autre."""
    return ''.join('<p style="margin:0 0 {}mm;font-size:{}pt;line-height:1.25">{} <i style="display:inline-block;width:{}mm;border-bottom:.35mm solid #4A4234"></i> {}<br><small style="font-size:{}pt;line-height:1.15;color:#4A4234">{}</small></p>'.format(1.4 if pt > 12 else 1, pt, lbl(a), large, lbl(b) if re.search(r'\w', b) else b, 10.4 if pt > 12 else 9.8, f) for p, w, f in l for a, b in (trou(p, w),))
adultes.CSS += '.lect p{font-size:17pt;line-height:1.4;margin-bottom:3.8mm}.voc td{font-size:11.2pt;line-height:1.2}.voc td:first-child{padding-right:2.4mm}.mc .pap{position:absolute;left:0;right:0;bottom:1mm;margin:auto;height:36mm;width:40mm}.menu{font-size:12.6pt}.menu h3{font-size:14.4pt;color:var(--acc);margin:1.6mm 0 .4mm}.menu p{display:flex;gap:2mm;margin:0;line-height:1.4}.menu p i{flex:1;border-bottom:.35mm dotted #8C7B63;height:4.6mm}.menu .lb{white-space:nowrap}.qr2 td{font-size:12pt;padding:1.4mm 1mm}'

def une(mois, no, titre, accroches, lieu, corps, haut=0, encre='#FFD76A'):
    return couverture(('#0E5C73', '#FFF6E0', '#FFF6E0'), 'Niveau A1', 'Le magazine pour débuter en luxembourgeois', f'N° {no} · {mois} {AN} · Mensuel · Gratuit', titre, accroches, lieu, haut, corps)
def edito(texte, som, saurez, colonne, perso_, sources="Mots et phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public, CC0. Agenda : visitluxembourg.com, sitraka.lu (CC BY 4.0)."):
    return ('<div class="colonne">' + decor(colonne, 'width:100%;height:100%;display:block', '36% 100%') + svg('0 0 70 297', perso_, 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 60, f'<div class="moien">Moien !</div><p class="gd">{texte}</p>')
     + boite(76, 66, 122, 158, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in som), 'serre')
     + boite(10, 18, 52, 98, "<h2>Vous saurez</h2><ul>" + ''.join(f'<li>{x}</li>' for x in saurez) + '</ul>', 'clair')
     + boite(10, 122, 52, 96, '<h2>Mode d\'emploi</h2><p><b style="color:#C41627">En rouge</b>, le luxembourgeois. Toutes les phrases viennent du dictionnaire officiel.</p><p>Le crayon <span class="cr">✎</span> signale un exercice. Les solutions sont page 14.</p><p>Pour chercher un mot et l\'entendre : <b>lod.lu</b></p>', 'clair')
     + mentions(227, 52, sources, 'Lora et Source Sans 3', 76, 122, 'oursclair'))
def premiers(sur, titre, chapo, phrases, lieu, bulles, trad, avous, pos='40% 100%'):
    """Cinq phrases, puis Léa et Tom qui en disent quatre : Léa, Tom, Léa, Tom, de haut en bas."""
    b = [ph(x.replace('<br>', ' ')) if '<br>' not in x else maj(x) for x in bulles]; [lod(x.replace('<br>', ' ')) for x in bulles]
    return (rub(sur, titre, chapo)
     + boite(12, 62, 186, 66, ''.join(f'<p style="margin:0;height:12.6mm;display:flex;align-items:center;justify-content:space-between;gap:5mm;border-bottom:.25mm solid var(--fil)"><b class="lb" style="font-family:Lora;font-size:14pt;line-height:1.12">{ph(a)}</b><span style="font-size:11.4pt;width:62mm;flex:none;line-height:1.15">{maj(f)}</span></p>' for a, f in phrases))
     + fenetre(12, 134, 186, 80, lieu, pp(LEA, 38, 75, 1.05) + pp(TOM, 148, 75, 1.05, inv=True), pos)
     + bulle(b[0], 'left:65mm;bottom:141mm', 210, 297, (69, 156), (75.5, 156), (61, 171.5), (0, -1))
     + bulle(b[1], 'right:66mm;top:162mm', 210, 297, (144, 165.5), (144, 170), (149.2, 171.5), (-1, 0))
     + bulle(b[2], 'left:65mm;top:181mm', 210, 297, (69, 181), (75.5, 181), (61, 174.5), (0, 1))
     + bulle(b[3], 'right:66mm;top:197mm', 210, 297, (132, 197), (138.5, 197), (149.4, 175.5), (0, 1))
     + boite(12, 222, 90, 58, "<h2>Ce qu'ils disent</h2><p>" + '<br>'.join(trad) + '</p>', 'clair')
     + boite(108, 222, 90, 58, '<h2><span class="cr">✎</span> À vous</h2>' + avous, 'clair'))
LIGNE = '<p class="lig" style="margin-bottom:2mm;min-height:6mm"><i></i></p>'
def scene(sur, titre, chapo, panneaux, dessin, lieu, bas, pos='20% 100%', bouches=None):
    """Six cases. [dessin](i) : ce qui se passe dans la case, personnages compris. [bas] : ce qui suit, page de droite."""
    for _, p, _ in panneaux: lod(p.replace('<br>', ' '))
    c = [pan(i + 1, q, maj(p), f, lieu, dessin(i), pos, (bouches or {}).get(q)) for i, (q, p, f) in enumerate(panneaux)]
    return [rub(sur, titre, chapo, h=52) + boite(12, 74, 186, 206, ''.join(c[:4]), 'pans'), f'<i data-titre="{titre}, suite" hidden=""></i>' + boite(12, 16, 186, 104, ''.join(c[4:]), 'pans') + bas]
PRO = ['ech', 'du', 'hien, si, hatt', 'mir', 'dir', 'si']
def conjugaison(titre, chapo, verbes, trous, note):
    """[verbes] : (article du LOD, infinitif, sens). [trous] : (phrase, verbe, personne 0-5, traduction)."""
    cj = {w: [re.sub(r'\s*\(.*?\)', '', f) for f in IDENT[k]['v']['pres'].split('|')] for k, w, _ in verbes}
    for k, w, f in verbes: assert IDENT[k]['v']['inf'] == w and f.replace('venir', "s'approcher") in IDENT[k]['t'].split('|')[0], (k, IDENT[k]['t'])
    page = (rub('Conjugaison', titre, chapo)
     + boite(12, 66, 186, 92, '<table class="conj"><tr><th></th>' + ''.join(f'<th>{w}<span>{f}</span></th>' for _, w, f in verbes) + '</tr>' + ''.join(f'<tr><td>{p}</td>' + ''.join(f'<td>{cj[w][i].split(" / ")[0]}</td>' for _, w, _ in verbes) + '</tr>' for i, p in enumerate(PRO)) + '</table>')
     + boite(12, 166, 186, 86, '<h2><span class="cr">✎</span> Complétez</h2>' + a_trous([(p, cj[w][i], f'{f} ({w})') for p, w, i, f in trous], 26), 'exo')
     + boite(12, 258, 186, 22, f'<p>{note}</p>', 'clair'))
    return page, num_l(cj[w][i] for _, w, i, _ in trous)
def douze(titre, cartes_, lieux):
    """[(mot du LOD, sens, dessin ou pictogramme, phrase du LOD, traduction)] × 12, recto puis verso retourné."""
    assert len(cartes_) == 12
    def grille(dos):
        o = ''
        for i, (w, sens, dess, p, f) in enumerate(cartes_):
            col, li = i % 3, i // 3; x = 12 + (2 - col if dos else col) * 62; y = 24 + li * 64
            assert sens in (trouve(TRAD, w) or sens + '?').replace('œ', 'œ') or sens in SENS_VUS, (w, trouve(TRAD, w))
            if dos: o += boite(x, y, 62, 64, f'<b>{sens}</b><p>{ph(p)}</p><p style="color:#33260F;font-weight:400;font-size:11pt;margin-top:1.4mm">{f}</p>', 'fc dos')
            else:
                g = genre(w)
                r = minicarte(i, dess, article(w), g, 'mini_' + lieux[li]) if isinstance(dess, str) else f'<div class="mc">{decor("mini_" + lieux[li], "width:100%;height:100%;display:block")}{svg("-60 -60 120 120", dess(0, 0, 100), "").replace("<svg ", chr(60) + "svg class=pap ", 1)}</div><div class="mp">{article(w)}</div><div class="mn">{g}</div>'
                o += boite(x, y, 62, 64, r, 'fc rec')
        return o
    return [f'<div class="rub seul">À découper : {titre}</div>' + grille(False), '<div class="rub seul">Au dos : le sens, et une phrase à dire</div>' + grille(True)]
SENS_VUS = set()
def lecture_(titre, textes, gloses, corps, pos='50% 60%'):
    """[textes] : une liste de paragraphes, chacun une liste de phrases du LOD."""
    t = [' '.join(map(ph, l)) for l in textes]
    return rub('Lecture', titre, h=116, corps=corps, pos=pos) + boite(12, 126, 116, 154, ''.join(f'<p>{x}</p>' for x in t), 'lect') + boite(136, 126, 62, 154, '<h2>Les mots nouveaux</h2><table class="voc">' + ''.join(f'<tr><td>{a}</td><td>{b}</td></tr>' for a, b in gloses) + '</table>', 'clair')
def compris(vf, gauche, droite, pos='50% 40%'):
    return (bandeau(94, pos=pos) + boite(12, 104, 186, 74, '<h2><span class="cr">✎</span> Avez-vous tout compris ?</h2><table class="vf"><tr><th></th><th>vrai</th><th>faux</th></tr>' + ''.join(f'<tr><td>{i}. {q}</td><td><i></i></td><td><i></i></td></tr>' for i, (q, _) in enumerate(vf, 1)) + '</table>', 'exo')
     + boite(12, 188, 110, 92, gauche, 'exo') + boite(130, 188, 68, 92, droite, 'jaune')), num_l('vrai' if v else 'faux' for _, v in vf)
def croises(titre, defs_, solutions):
    for w in defs_: assert trouve(TRAD, w.capitalize()), w
    gx, px, lx, hx = croise(defs_); num = numeros(px); assert len(px) == len(defs_); ec = min(9.6, 96 / lx, 80 / hx)
    g = lambda s=False: grille_croisee(gx, num, s); d = lambda q: definitions(defs_, px, num, q)
    return (rub('Mots croisés', titre, 'Les accents comptent : <b>é</b> et <b>e</b> sont deux lettres différentes.')
     + boite(12, 62, 100, 106, svg(f'-.5 -.5 {lx*10+1} {hx*10+1}', g(), f'width:{lx*ec:.1f}mm;height:{hx*ec:.1f}mm;margin:0 auto'), 'cx')
     + boite(118, 64, 80, 49, '<h2>Horizontalement</h2>' + d('h'), 'clair df dfp') + boite(118, 121, 80, 47, '<h2>Verticalement</h2>' + d('v'), 'clair df dfp')
     + boite(12, 180, 186, 100, '<h2>Les solutions</h2><div class="solp"><div>' + solutions + '</div><div><h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {lx*10+1} {hx*10+1}', g(True), f'width:52mm;height:{52*hx/lx:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune'))
import unicodedata
fichier = lambda mot: unicodedata.normalize('NFD', mot.lower()).encode('ascii', 'ignore').decode()
def la_carte(numero, mot, titre, lieu, genre_, sens, jeu, etoiles, histoire, reperes, retenir, pause, pos='50% 60%', force=None):
    n = len(mot)
    return (rub('La carte du numéro', titre, h=106, pos=pos)
     + carte_lue(fichier(mot), 136, 42, 50, ('force', 'scene', 'nature', 'jeu', 'etoiles'))
     + legende(120, [(f'Le nombre : {n}', f'Ses {["", "", "", "trois", "quatre", "cinq", "six", "sept", "huit", "neuf", "dix", "onze", "douze"][n]} lettres.'), ('La scène', lieu), (genre_, sens), ('Le jeu', jeu + '.'), etoiles], '10.6pt')
     + boite(12, 141, 122, 68, '<h2>Derrière la carte, un vrai lieu</h2>' + histoire, 'clair', 'font-size:12.6pt')
     + boite(140, 141, 58, 68, '<h2>Trois repères</h2>' + reperes_lieu(reperes, 'var(--acc)'), 'jaune')
     + boite(12, 217, 90, 40, '<h2>À retenir</h2>' + retenir, 'jaune', 'font-size:11.8pt;line-height:1.25')
     + boite(108, 217, 90, 40, "<h2>Ajoutez-la à votre carnet</h2>" + flashcode(numero, mot) + "<p style='margin:0'>Dans l'application, ouvrez votre carnet, touchez <b>Recevoir</b> et visez ce code.</p>", 'clair avecqr', 'font-size:11.8pt')
     + boite(12, 265, 186, 16, f"<h2>Une pause jeu, à deux</h2><p style='margin:0;font-size:11.8pt;line-height:1.2'>{pause}</p>", 'jaune'))
TROIS, QUATRE = ('Trois étoiles', 'Rare.'), ('Quatre étoiles', 'Très rare.')
AGENDA = lambda jour: f"<h2>Votre commune manque ?</h2><p>Relevé du {jour} sur visitluxembourg.com et sitraka.lu (CC BY 4.0). Le site de votre commune en dit plus. Vérifiez l'heure et le lieu avant de partir.</p>"

def garde_fou(ici, mini=80):
    """Chaque texte luxembourgeois imprimé se lit tel quel dans une phrase du LOD, ou est un mot du dictionnaire."""
    page = (ici / 'index.html').read_text(); vus, faux = set(), []
    net = lambda t: re.sub(r' (?=,)', '', re.sub(r'\s+', ' ', H.unescape(re.sub(r'<[^>]+>', ' ', re.sub(r'<small>.*?</small>', '', t))))).strip()
    lu = lambda g: any(re.search(rf'(?<!\w){re.escape(g.lower())}' + ('' if g[-1] == "'" else r'(?!\w)'), p) for p in ref) or trouve(TRAD, g) or trouve(TRAD, re.sub(r"^(den? |d')", '', g)) or g.lower() in formes
    ref = [re.sub(r'[.]$', '', p).lower() for p in LOD]; formes = {f.strip().lower() for a in IDENT.values() if 'v' in a for f in re.split(r'[|/]', re.sub(r'\(.*?\)', '', a['v'].get('pres', '')))}
    for m in re.finditer(r'<div class="bul[^>]*>(.*?)</div>|<(b|p|span) class=["\']?(?:lb|ph)["\']?(?: [^>]*)?>(.*?)</\2>|<div class="b lect"[^>]*>(.*?)</div>|<table class="voc">(.*?)</table>', page, re.S):
        x = m[1] or m[3] or m[4] or ' '.join(f'<q>{a}.</q>' for a in re.findall(r'<tr><td>(.*?)</td>', m[5] or ''))
        for f in re.split(r'(?<=[.!?…]) (?=[A-ZÉËÄÖ„a-zéëäö])', net(x)) if m[4] or m[5] else [net(x)]:
            g = re.sub(r'[.…]+$', '', f).strip(' .,')
            if not g or g in vus: continue
            vus.add(g)
            if not all(lu(q) for q in (x.strip(' .,?!') for x in g.split('…')) if q): faux.append(g)
    assert not faux, ('hors du LOD', faux); assert len(vus) > mini, len(vus)
DIZ = {20: 'zwanzeg', 30: 'drësseg', 40: 'véierzeg', 50: 'fofzeg', 60: 'sechzeg', 70: 'siwwenzeg', 80: 'achtzeg', 90: 'nonzeg', 100: 'honnert'}
UN = ' een zwee dräi véier fënnef sechs siwen aacht néng zéng eelef zwielef dräizéng véierzéng fofzéng siechzéng siwwenzéng uechtzéng nonzéng'.split(' ')
def nb(n): return UN[n] if n < 20 else DIZ[n] if n in DIZ else UN[n % 10] + ('an' if DIZ[n // 10 * 10][0] in GARDE else 'a') + DIZ[n // 10 * 10]
