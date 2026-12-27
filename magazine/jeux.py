"""Les pages 9 et 10 des adultes, à la place des cartes à découper (demande de Medhi, 27 décembre 2026).

A1 : la grande image, douze mots à retrouver, puis les réponses. A2 : le jeu de l'oie, puis les règles et les réponses.
Une carte est un tuple (mot du LOD, sens, dessin ou pictogramme, phrase du LOD, traduction)."""
import adultes, manger as A, eau as W, jardin as J, logement as L, marche as M
from adultes import boite, svg, decor, article, genre, trouve, TRAD, OBJETS, piece
from personnages import pose, plat, fil

def ph(p): p = adultes.lod(p); return p[0].upper() + p[1:] + ('' if p[-1] in '.!?' else '.')
rond = lambda x, y, r, ry=None: f'M{x-r} {y}a{r} {ry or r} 0 1 0 {2*r} 0a{r} {ry or r} 0 1 0 {-2*r} 0Z'
def genre_(w):
    try: return genre(w)
    except (StopIteration, RuntimeError): return 'masculin'     # les mois, sans genre dans nos données ; masculins au LOD
MOIS = 'Januar Februar Mäerz Abrëll Mee Juni Juli August September Oktober November Dezember'.split()
def nom_(w, cls=''):
    """Le mot et son article. Pour un mois, l'article est hors du contrôle : le LOD ne donne pas toutes ces formes."""
    if w in MOIS: return f'<span class="lbx {cls}">{"den" if w[0] in "AOND" else "de"} <b class="lb">{w}</b></span>'
    return f'<b class="lb {cls}">{article(w)}</b>'
def dessin(d, x, y, t): return d(x, y, t) if callable(d) else piece(d, x, y, t, OBJETS.get(d, '#0E5C73'))
def controle(cartes):
    assert len(cartes) == 12
    for w, sens, _, p, f in cartes: assert ph(p) and f, w
    return cartes

# ---- A1 : la grande image
LG, HT = 186, 168
def grande(titre, chapo, cartes, scene, nom, adeux):
    """[scene] : (fond, {mot: (x, bas, taille[, dx, dy][, ombre : False, ou son décalage][, 'dessous' ou cadre])}, devant). Les numéros vont de haut en bas et de gauche à droite."""
    controle(cartes); fond, places, devant = scene; assert set(places) == {c[0] for c in cartes}, set(places) ^ {c[0] for c in cartes}
    par = {c[0]: c for c in cartes}; ordre = sorted(places, key=lambda w: (round(places[w][1] / 30), places[w][0]))
    o, n = fond, ''
    for w in sorted(places, key=lambda w: (0 if places[w][-1] == 'dessous' else 1, places[w][1])):
        x, bas, t, *r = places[w]; k = r.pop() if r and isinstance(r[-1], (str, tuple)) else None; dx, dy = (r + [0, 0])[:2] if len(r) >= 2 else (0, 0); omb = r[2] if len(r) > 2 else True
        if omb is not False: o += plat(rond(x + 1, bas + (0 if omb is True else omb), t * .4, t * .055), '#2A1A08', .22)
        if isinstance(k, tuple): o += f'<svg x="{x-k[0]/2}" y="{bas-k[1]}" width="{k[0]}" height="{k[1]}" viewBox="{k[2]}">{dessin(par[w][2], 0, 0, 100)}</svg>'
        else: o += dessin(par[w][2], x, bas - t * .46, t)
        n += pastille(ordre.index(w) + 1, min(max(x - t * .44 + dx, 6), LG - 6), max(bas - t * .86 + dy, 6))
    mots = sorted(places, key=lambda w: w.lower())
    p1 = (f'<div class="rub seul">La grande image : {titre}</div>' + boite(12, 23, 186, 10, f'<p style="margin:0">{chapo}</p>')
        + boite(12, 36, LG, HT, svg(f'0 0 {LG} {HT}', f'<defs><clipPath id="gi"><path d="M0 0H{LG}V{HT}H0Z"/></clipPath></defs><g clip-path="url(#gi)">{o}{devant}</g>{n}', f'width:{LG}mm;height:{HT}mm;display:block'), 'gi')
        + boite(12, 214, 186, 67, '<h2><span class="cr">✎</span> Quel numéro ?</h2><div class="gim">' + ''.join(f'<p class="lig">{nom_(w)}<i></i></p>' for w in mots) + '</div><p style="margin:0;font-size:11.4pt">Les réponses sont à la page suivante.</p>', 'exo'))
    lig = ''.join(f'<tr><td><b class="nn">{i}</b></td><td class="v">{svg("-60 -60 120 120", dessin(par[w][2], 0, 0, 104), "width:15mm;height:15mm;display:block")}</td><td>{nom_(w, "m")}<small>{genre_(w)}</small></td><td>{par[w][1]}</td><td><b class="lb">{ph(par[w][3])}</b><small>{par[w][4]}</small></td></tr>' for i, w in enumerate(ordre, 1))
    p2 = ('<div class="rub seul">Les réponses, et une phrase à dire</div>' + boite(12, 23, 186, 10, "<p style='margin:0'>Cachez une colonne avec la main, puis retrouvez ce qu'elle disait.</p>")
        + boite(12, 36, 186, 216, f'<table class="gir">{lig}</table>', 'girb') + boite(12, 259, 186, 22, f'<h2>À deux</h2><p style="margin:0">{adeux}</p>', 'jaune'))
    return [p1, p2]
def pastille(i, x, y):
    return f'<circle cx="{x:.1f}" cy="{y:.1f}" r="4.9" fill="#C41627" stroke="#fff" stroke-width=".9"/><text x="{x:.1f}" y="{y+2.1:.1f}" text-anchor="middle" style="font:700 6px Lora;fill:#fff">{i}</text>'
adultes.CSS += ('.lbx{color:#C41627;font-weight:700;white-space:nowrap}.lbx .lb{font-size:inherit!important}.gi{padding:0!important}.gim{display:grid;grid-template-columns:repeat(4,minmax(0,1fr));gap:0 4mm}.gim .lig .lbx{width:auto;font-size:12pt}.gim .lig{display:grid;grid-template-columns:auto minmax(0,1fr);gap:1.6mm;align-items:end}.gim .lig i{min-width:0;width:auto;height:6mm;border-bottom:.3mm solid #4A4234}.gim .lig{margin:0 0 2.4mm;min-height:9mm}.gim .lb{white-space:nowrap;font-size:12.6pt}'
    '.girb{padding:0!important}.gir{width:100%;border-collapse:collapse}.gir td{border-bottom:.25mm solid var(--fil);height:17.6mm;padding:0 2mm 0 0;vertical-align:middle;font-size:12.4pt;line-height:1.16}.gir small{display:block;font-size:10.4pt;color:#4A4234;font-weight:400;line-height:1.15}.gir .m{font-family:Lora;font-size:14.4pt;white-space:nowrap}.gir .v{width:17mm}'
    '.gir .nn,.oir .nn{display:inline-block;width:6.4mm;height:6.4mm;line-height:6.2mm;text-align:center;background:var(--acc);color:#fff;font-size:11.4pt;font-weight:700}.gir td:first-child{width:9mm}.gir td:nth-child(3){width:40mm}.gir td:nth-child(4){width:30mm}')

mur = lambda c='#F1DFC0', p='#B98A5C', y=112: plat(f'M0 0H186V{y}H0Z', c) + ''.join(plat(f'M{x} 0H{x+7}V{y}H{x}Z', '#fff', .13) for x in range(4, 186, 15)) + pose(f'M-2 {y-4}H188V{y}H-2Z', '#FFF8EA') + plat(f'M0 {y}H186V168H0Z', p) + ''.join(fil(f'M0 {q}H186', '#8E6238', .5) for q in range(y + 11, 168, 12))
herbe = lambda y, c='#7DB45A': pose(f'M-2 {y}Q40 {y-7} 92 {y-1}T188 {y-3}V170H-2Z', c)
ciel_ = lambda c='#BFE6F2': plat('M0 0H186V168H0Z', c)
def arbre(x, y, k, c='#4F9A3C'): return pose(f'M{x-1.6*k} {y}V{y-12*k}H{x+1.6*k}V{y}Z', '#7A4B2E') + pose(rond(x, y - 19 * k, 9 * k), c) + pose(rond(x - 6 * k, y - 14 * k, 6 * k), c) + pose(rond(x + 6 * k, y - 14 * k, 6.4 * k), c)

def s_annee():
    f = plat('M0 0H92V83H0Z', '#CFE4F0') + plat('M94 0H186V83H94Z', '#DDF0C8') + plat('M0 85H92V168H0Z', '#F6D9A0') + plat('M94 85H186V168H94Z', '#A9E0F0')
    f += pose('M0 60Q24 52 50 59T92 55V83H0Z', '#FFFFFF') + pose('M94 58Q120 50 146 58T186 54V83H94Z', '#8FC46A') + pose('M0 145Q30 137 56 144T92 140V168H0Z', '#C9853A') + pose('M94 143Q120 137 150 143T186 140V168H94Z', '#F0D9A0')
    f += ''.join(plat(rond(x, y, 1), '#fff') for x, y in ((10, 12), (30, 22), (52, 9), (70, 24), (84, 12), (20, 38), (46, 36), (86, 42)))
    f += arbre(178, 62, .9, '#F2A0B4') + arbre(84, 148, .9, '#D9662A') + W.barque(172, 132, 18)
    t = lambda x, y, s: f'<text x="{x}" y="{y}" style="font:700 6.400px Lora;fill:#2A2118">{s}</text>'
    return f, {'Dezember': (18, 72, 26), 'Januar': (46, 44, 26, 0, 0, False), 'Februar': (74, 76, 30), 'Mäerz': (114, 72, 24), 'Abrëll': (138, 42, 30, 0, 0, False), 'Mee': (158, 78, 26), 'Oktober': (22, 130, 28, 0, 0, False), 'September': (46, 154, 28), 'November': (72, 162, 30, 0, 6), 'Juli': (116, 122, 28, 0, 0, False), 'August': (142, 158, 38), 'Juni': (108, 156, 24, 0, 0, False)}, t(4, 81, "L'hiver") + t(97, 81, 'Le printemps') + t(4, 166, "L'automne") + t(97, 166, "L'été")
def s_ville():
    f = ciel_() + W.nuage_(30, 14, 26) + W.nuage_(88, 10, 20) + pose('M-2 54Q50 38 100 50T188 42V120H-2Z', '#A5CF86')
    f += pose('M96 33H188V76H96Z', '#D9C3A0') + ''.join(plat(f'M{x} 76V52Q{x} 42 {x+9} 42T{x+18} 52V76Z', '#A5CF86') for x in (102, 126, 150, 174)) + pose('M94 31H188V35H94Z', '#8E7A5C')
    f += herbe(78) + plat('M0 92H186V126H0Z', '#8C939B') + plat('M0 92H186V94H0Z', '#C8CDD2') + ''.join(plat(f'M{x} 119H{x+9}V120.500H{x}Z', '#fff') for x in range(4, 186, 18)) + fil('M0 111H186M0 114H186', '#5B6168', .7)
    f += pose('M164 90V56H167V90Z', '#33404A') + arbre(74, 92, 1) + arbre(150, 92, .8)
    f += pose('M-2 138H188V170H-2Z', '#FFF8EA') + ''.join(plat(f'M{x} 138H{x+7}V168H{x}Z', '#C41627', .22) for x in range(2, 186, 14)) + plat('M0 138H186V140H0Z', '#8A5433')
    return f, {'Buttek': (32, 92, 50), 'Haus': (110, 92, 40), 'Zuch': (140, 32, 34, 0, 4, False), 'Auer': (165.5, 62, 22, 0, 0, False), 'Tram': (48, 114, 46, -6, 24), 'Bus': (134, 114, 46, -6, 24),
               'Kaffi': (20, 160, 27), 'Brout': (52, 160, 30, 0, 6), 'Kéis': (84, 160, 28, 0, 4), 'Waasser': (112, 160, 28), 'Apel': (138, 160, 24), 'Buch': (168, 160, 30, 0, 4)}, ''
def s_resto():
    f = mur(y=60) + pose('M20 10H64V44H20Z', '#FFF8EA') + plat('M23 13H61V41H23Z', '#9BDCF5') + plat('M23 32Q42 24 61 31V41H23Z', '#7DB45A') + fil('M42 13V41M23 27H61', '#FFF8EA', 1.8)
    f += pose('M104 10H164V46H104Z', '#7A4B2E') + plat('M107 13H161V43H107Z', '#24382F') + fil('M113 21H140M113 28H150M113 35H134', '#FFF3DC', 1) + pose('M-2 58H188V170H-2Z', '#FFF8EA')
    f += ''.join(plat(f'M{x} 58H{x+8}V168H{x}Z', '#C41627', .16) for x in range(4, 186, 16)) + ''.join(plat(f'M0 {y}H186V{y+8}H0Z', '#C41627', .16) for y in range(64, 168, 16)) + plat('M0 58H186V60H0Z', '#C41627')
    return f, {'Zopp': (26, 92, 34), 'Fësch': (72, 90, 42, 0, 8), 'Zalot': (118, 92, 32, 0, 0, -3), 'Kuch': (162, 92, 36), 'Pizza': (22, 128, 32), 'Glas': (58, 128, 32), 'Glace': (92, 129, 32), 'Gromper': (126, 126, 28, 0, 0, -4), 'Forschett': (30, 163, 32, 5), 'Teller': (68, 162, 34), 'Messer': (106, 163, 32, 6), 'Läffel': (140, 163, 32, 6)}, ''
def s_famille(cartes):
    def cadre_(x, y, l, h, c): return pose(f'M{x-l/2-2} {y-2}H{x+l/2+2}V{y+h+2}H{x-l/2-2}Z', c) + plat(f'M{x-l/2} {y}H{x+l/2}V{y+h}H{x-l/2}Z', '#CFE6EC')
    f = mur('#E9D3B0', y=118) + ''.join(cadre_(20 + i * 36.5, 8 + r * 53, 27, 40, ('#8A5433', '#C98B22')[(i + r) % 2]) for i in range(5) for r in (0, 1))
    f += L.canape(93, 131, 64) + L.plante(170, 137, 40) + plat(rond(94, 158, 56, 7), '#C41627') + plat(rond(94, 158, 47, 5.4), '#F2B632')
    R = [('Bopi', 'Bomi', 'Haus', 'Mamm', 'Papp'), ('Monni', 'Tatta', 'Puppelchen', 'Schwëster', 'Brudder')]
    p = {w: (20 + i * 36.5, 48 + r * 53, 36, 2, -6, False, (27, 40, '-40 -56 80 118' if w not in ('Haus', 'Puppelchen') else '-46 -68 92 136')) for r, l in enumerate(R) for i, w in enumerate(l)}
    p['Hond'] = (34, 160, 40); p['Kaz'] = (134, 157, 34)
    return f, p, ''
def s_etal():
    f = ciel_('#CFE9F0') + pose('M-2 60Q50 44 100 58T188 50V170H-2Z', '#A5CF86') + pose('M8 20H12V166H8ZM174 20H178V166H174Z', '#8A5433')
    for y in (72, 113, 154): f += pose(f'M4 {y}H182V{y+5}H4Z', '#C98B52') + pose(f'M6 {y+5}H180V{y+12}H6Z', '#A56B3C')
    f += M.bache(0, 186, 4, 20, n=13)
    P = {'Brout': (34, 72, 38, 0, 6), 'Kéis': (74, 72, 32), 'Hunneg': (112, 72, 32), 'Bouquet': (152, 72, 36), 'Muert': (32, 113, 32), 'Tomat': (70, 113, 30), 'Ënn': (108, 113, 32, -2), 'Spargel': (150, 113, 32), 'Apel': (32, 154, 30), 'Äerdbier': (70, 154, 28), 'Kiischt': (106, 154, 28), 'Kuerf': (150, 154, 36)}
    return f, P, ''
def s_maison():
    f = mur(y=104) + pose('M70 13H102V43H70Z', '#8A5433') + plat('M73 16H99V40H73Z', '#CFE6EC') + pose('M56 41H64V43H56Z', '#8A5433')
    P = {'Dier': (28, 104, 72, 8, 12), 'Schlëssel': (60, 54, 17, 0, 0, False), 'Haus': (86, 40, 24, -3, 0, False), 'Fënster': (130, 54, 46, 0, 0, False), 'Schaf': (164, 110, 66, 2, 6), 'Kusch': (92, 118, 56, 0, 14, -9), 'Luucht': (134, 110, 44, 8), 'Bett': (36, 145, 58, 0, 18, -8), 'Teppech': (112, 176, 66, 0, 24, False, 'dessous'), 'Dësch': (108, 152, 44, 0, 4), 'Stull': (164, 156, 40, 6), 'Kaz': (60, 164, 26)}
    return f, P, ''
def s_plage():
    f = ciel_() + J.soleil_(166, 16, 24) + W.nuage_(28, 14, 26) + W.nuage_(74, 26, 20) + pose('M-2 60Q60 46 110 58T188 52V96H-2Z', '#8FC46A') + pose('M-2 88Q50 80 96 86T188 82V112H-2Z', '#3F9DC9') + pose('M-2 98Q50 92 96 97T188 94V112H-2Z', '#6FC3E0')
    f += W.barque(66, 90, 16) + pose('M-2 104Q50 98 96 103T188 100V170H-2Z', '#F0D9A0') + W.parasol(152, 113, 50) + W.crabe(174, 141, 13) + W.coquillage(126, 131, 9)
    f += pose('M56 134H180V167H56Z', '#E07A2A') + ''.join(plat(f'M{x} 134H{x+5}V167H{x}Z', '#FFF8EA', .85) for x in (60, 171)) + pose('M12 118H26V121H12Z', '#8A5433') + pose('M18 121H20V146H18Z', '#8A5433')
    P = {'Fliger': (112, 32, 40, 0, 4, False), 'Hotel': (32, 80, 46), 'Zelt': (76, 78, 32), 'Rulott': (118, 80, 36, 0, 3, -5), 'Glace': (19, 118, 28, 0, 0, False), 'Plage': (112, 128, 20, 0, 0, False), 'Wallis': (36, 162, 32), 'Pass': (76, 160, 20, 0, 0, False), 'Sonnecrème': (94, 161, 23, 0, 0, False), 'Sonnebrëll': (117, 159, 24, 0, 6, False), 'Schwammbox': (141, 160, 23, 0, 3, False), 'Postkaart': (162, 162, 22, 0, 4, False)}
    return f, P, ''

# ---- A2 : le jeu de l'oie
ROLES = 'I D I C I I D I I C D I I D I C I I D I C D'.split()     # cases 2 à 23
EFFETS = ['Avancez de 3', 'Reculez de 2', 'Avancez de 2', 'Passez un tour']
def oie(titre, cartes, defis, hasards, lieu, depart='Eent, zwee, dräi, lass!', arrivee='Fäerdeg!'):
    """[defis] : (phrase du LOD, traduction) × 6. [hasards] : quatre petits événements, dans l'ordre de EFFETS."""
    controle(cartes); assert len(defis) == 6 and len(hasards) == 4 and ROLES.count('I') == 12
    L_, H_, X, Y = 42, 36.5, 48, 40.4; pos = lambda n: ((lambda li, c: (12 + (3 - c if li % 2 else c) * X, 40 + li * Y))((n - 1) // 4, (n - 1) % 4))
    chemin = ''.join(f'M{a+21} {b+18}L{c+21} {d+18}' for (a, b), (c, d) in ((pos(n), pos(n + 1)) for n in range(1, 24)))
    o = svg('0 0 210 297', fil(chemin, '#7A4B2E', 9) + fil(chemin, '#E9C98F', 7.4), 'position:absolute;inset:0;width:210mm;height:297mm')
    it, dt, ct = iter(cartes), iter(enumerate(defis, 1)), iter(zip(hasards, EFFETS))
    for n in range(1, 25):
        x, y = pos(n)
        if n in (1, 24): o += boite(x, y, L_, H_, f'<b>{(depart, arrivee)[n > 1]}</b><span>{("Départ", "Arrivée")[n > 1]}</span>', 'oie bout'); continue
        r = ROLES[n - 2]; nb = f'<i class="no">{n}</i>'
        if r == 'I': o += boite(x, y, L_, H_, nb + svg('-60 -60 120 120', dessin(next(it)[2], 0, 0, 100), 'width:31mm;height:31mm;display:block;margin:auto'), 'oie img')
        elif r == 'D': i, (p, f) = next(dt); o += boite(x, y, L_, H_, nb + f'<b>Défi {i}</b><span>{f}</span>', 'oie defi' + (' long' if len(f) > 58 else ''))
        else: t, e = next(ct); o += boite(x, y, L_, H_, nb + f'<span>{t}</span><b>{e}</b>', 'oie has')
    p1 = f'<div class="fondoie">{decor(lieu, "width:100%;height:100%;display:block")}</div><div class="rub seul">Le jeu de l\'oie : {titre}</div>' + boite(12, 24, 186, 10, "<p style='margin:0'>Une image : dites le mot. Un défi : dites la phrase en luxembourgeois.</p>", 'oiech') + o
    p2 = ('<div class="rub seul">Les règles, et les réponses</div>'
        + boite(12, 26, 186, 33, "<h2>Comment jouer</h2><div class='deuxc'><p>À deux ou plus. Un dé, et une pièce ou un bouton chacun. Le premier arrivé gagne.</p><p><b>Seul ?</b> Avancez case par case, à voix haute.</p><p><b>Une image :</b> le mot, avec son article.<br><b>Un défi :</b> la phrase en luxembourgeois. Raté ? Reculez de deux cases.</p></div>", 'jaune')
        + boite(12, 67, 186, 162, '<h2>Les douze images</h2><div class="oir">' + ''.join(f'<div>{svg("-60 -60 120 120", dessin(d, 0, 0, 104), "width:15mm;height:15mm;flex:none")}<p><b class="lb m">{article(w)}</b> {s}<b class="lb">{ph(p)}</b><small>{f}</small></p></div>' for w, s, d, p, f in cartes) + '</div>', 'clair')
        + boite(12, 237, 186, 44, '<h2>Les six défis</h2><div class="oir d6">' + ''.join(f'<div><b class="nn">{i}</b><p><b class="lb">{ph(p)}</b></p></div>' for i, (p, _) in enumerate(defis, 1)) + '</div>', 'jaune'))
    return [p1, p2]
adultes.CSS += ('.fondoie{position:absolute;inset:0;opacity:.5}.oiech{background:#FFFDF7;padding:1mm 3mm!important}.oie{padding:2mm 2.4mm!important;display:flex;flex-direction:column;justify-content:center;text-align:center;border:.5mm solid #7A4B2E;background:#fff}.oie.bout{background:var(--acc);color:#fff}.oie.bout b{font:700 17pt/1.2 Lora}.oie b,.oie span{display:block;line-height:1.16}.oie b{font-size:12pt}.oie span{font-size:11.2pt}.oie.long span{font-size:10pt}'
    '.oie.defi{background:#FBE7B4}.oie.defi b{color:#B31224}.oie.has{background:#DCEBE0}.oie.has b{color:#1E5A34;margin-top:1mm}.oie .no{position:absolute;left:0;top:0;width:7mm;height:6mm;background:#3A2414;color:#fff;font:700 11pt/6mm SS}.deuxc{display:grid;grid-template-columns:1fr 1fr;gap:0 8mm}.deuxc p{margin:0 0 1mm;font-size:12pt;line-height:1.22}.deuxc p:nth-child(3){grid-column:2;grid-row:1/3}'
    '.oir{display:grid;grid-template-columns:1fr 1fr;gap:0 6mm}.oir>div{display:flex;align-items:center;gap:2.4mm;min-height:21mm;border-bottom:.25mm solid var(--fil)}.oir p{margin:0;font-size:11.4pt;line-height:1.15}.oir p .lb{display:block;font-size:11.4pt}.oir p .m{display:inline;font:700 13.6pt/1.1 Lora}.oir small{display:block;font-size:10pt;line-height:1.12;color:#4A4234}.d6>div{min-height:11.4mm;border:0}.d6 .nn{flex:none}.d6 p .lb{font-size:12pt}')
