"""Les pages d'un numéro pour enfants, à partir de son contenu (modèle : n02). Les solutions sortent des mêmes données que les jeux.

Un numéro remplit MOTS, LIEUX et SUJETS, ajoute ses pages à [pages], puis appelle ecrire()."""
import re, random, math, json, calendar, html as H
from pathlib import Path
from commun import *
from une import couverture, sol, ouverture, CSS_UNE, CSS_PAPIER, PALETTES, decoupe
from adultes import regles, lod, decor, bandeau, folio, dechire, promo, pp, DAME, LEA, TOM, VEND, LOD, TRAD, trouve, article
from personnages import pose, fil, plat
from fete import groupe, rond, gateau, gerbe, etoile
import manger as A
GESTE = {3: 'Cherche', 4: 'Apprends', 6: 'Collectionne', 7: 'Compare', 8: 'Compte', 9: 'Découpe', 10: 'Découpe', 11: 'Dessine', 12: 'Fabrique', 13: 'Sors', 14: 'Lis', 15: 'Écris'}
LIEUX, MOTS, pages, SOL = {}, {}, [], {}
SUJETS = {3: ('crayon', '#0E5C73', 25), 7: ('loupe', '#C41627', 25), 8: ('crayon', '#C41627', 25), 11: ('crayon', '#0E5C73', 25), 13: ('calendrier', '#C41627', 23), 14: ('livre', '#C41627', 25), 15: ('crayon', '#0E5C73', 25)}
ROUGEF, BLEU, BOIS, NAPPE = '#C41627', '#1F7FC4', '#A56B3C', '#F7F2E6'
maj = lambda p, fin='.': p[0].upper() + p[1:] + ('' if p[-1] in '!?' else fin)
def ph(p, fin='.'):
    """Une phrase du LOD, avec sa majuscule et son point."""
    return f'<b class="lb">{maj(lod(p), fin)}</b>'
def tete(titre, sous, c=None):
    """L'ouverture d'une page. Pages 9 et 10, plus basse : le contenu commence tôt."""
    n = len(pages) + 1; court = n in (9, 10)
    return (f'<div class="{"court" if court else "ouv"}">' + ('' if n == 4 else bandeau(27 if court else 39, pos='50% 60%')) + ouverture(GESTE[n], titre, SUJETS.get(n, ''), court=court)
            + (f'<div class="sous">{sous}</div>' if sous else '') + '</div>')
trait = lambda d, w=.7, c=ENCRE: f'<path d="{d}" fill="none" stroke="{c}" stroke-width="{w}" stroke-linejoin="round" stroke-linecap="round"/>'
ombre_ = lambda x, y, r: f'<ellipse cx="{x}" cy="{y}" rx="{r}" ry="{r*.1:.1f}" fill="#3A1A08" opacity=".2"/>'
def mots(d, sans=()):
    """[d] : mot du LOD → (sens, dessin(x, y, taille)). Le sens est vérifié dans le dictionnaire, sauf pour [sans]."""
    MOTS.update(d)
    for w, (f, _) in d.items(): assert w in sans or f in (trouve(TRAD, w) or ''), (w, trouve(TRAD, w))
def vig(w, st, vb='-56 -56 112 112'): return svg(vb, MOTS[w][1](0, 0, 100), st)
PIC = dict(crayon='<path d="M4 20L6 14L17 3L21 7L10 18Z M6 14L10 18" fill="none"/>', oeil='<path d="M2 12Q12 2 22 12Q12 22 2 12Z" fill="none"/><circle cx="12" cy="12" r="3.4"/>',
           ciseaux='<circle cx="6" cy="18" r="3" fill="none"/><circle cx="18" cy="18" r="3" fill="none"/><path d="M8 16L17 3M16 16L7 3" fill="none"/>', cartes='<rect x="3" y="5" width="18" height="16" rx="1.6" fill="none"/><path d="M3 10H21M8 2V7M16 2V7" fill="none"/>')
def bienvenue(lieu, dessin, texte, som):
    """[som] : (page, titre, pictogramme, couleur) × 12."""
    lig = ''.join(f'<div class="som"><span class="pn"><b>{p}</b></span><span>{t}</span><svg viewBox="0 0 24 24" class="pic" style="color:{k}">{PIC[i]}</svg></div>' for p, t, i, k in som)
    return '<div class="bas">' + decor(lieu, 'width:100%;height:100%;display:block', '50% 88%') + dechire() + '</div>' + plein(dessin) + f'''<div class="moien">Moien !</div>
{boite(12, 43, 186, 36, texte, 'texte', 'font-size:15pt')}
{boite(12, 84, 186, 162, '<h2>Dans ce numéro</h2>' + lig, 'somb')}'''
def labyrinthe(titre, sous, dessins, cle, cases, enc, leurres='AKTMRLUBHWF', NC=11, NL=12, U=13):
    """Les lettres du bon chemin, dans l'ordre, forment [cle]. [cases] : les mots de la réponse. La solution va dans SOL['laby']."""
    n = len(cle)
    def tire():
        for g in range(1, 6000):
            r = random.Random(g); ouv = {}; pile = [(0, 0)]; vus = {(0, 0)}
            while pile:
                x, y = pile[-1]; v = [(x+a, y+b) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)) if 0 <= x+a < NC and 0 <= y+b < NL and (x+a, y+b) not in vus]
                if not v: pile.pop(); continue
                q = r.choice(v); vus.add(q); pile.append(q); ouv.setdefault((x, y), set()).add(q); ouv.setdefault(q, set()).add((x, y))
            prec = {(0, 0): None}; f = [(0, 0)]
            for s in f:
                for q in ouv[s]:
                    if q not in prec: prec[q] = s; f.append(q)
            ch = [(NC-1, NL-1)]
            while prec[ch[-1]]: ch.append(prec[ch[-1]])
            if max(46, n * 2 + 4) <= len(ch) <= 64: return ouv, ch[::-1], r
    ouv, ch, r3 = tire(); pas = (len(ch) - 3) / n; let = {ch[1 + int(pas * (i + .5))]: l for i, l in enumerate(cle)}; assert len(let) == n
    hors = [(x, y) for x in range(NC) for y in range(NL) if (x, y) not in ch]; r3.shuffle(hors); leu = {}
    for q in hors:
        if len(leu) < len(leurres) and all(abs(q[0]-a) + abs(q[1]-b) > 1 for a, b in leu): leu[q] = leurres[len(leu)]
    assert ''.join(let[q] for q in ch if q in let) == cle
    def laby(sol_=False):
        o = f'<rect width="{NC*U}" height="{NL*U}" fill="#fff"/>'
        if sol_: o += '<path d="M' + 'L'.join(f'{(x+.5)*U} {(y+.5)*U}' for x, y in ch) + '" fill="none" stroke="#F0A53A" stroke-width="6" stroke-linejoin="round"/>'
        d = f'M{U} 0H{NC*U}V{(NL-1)*U}M{NC*U} {NL*U}H0V{U}M0 0V0'
        for x in range(NC):
            for y in range(NL):
                if x < NC-1 and (x+1, y) not in ouv[(x, y)]: d += f'M{(x+1)*U} {y*U}v{U}'
                if y < NL-1 and (x, y+1) not in ouv[(x, y)]: d += f'M{x*U} {(y+1)*U}h{U}'
        o += trait(d + f'M0 0H{U}M{NC*U} {(NL-1)*U}V{NL*U}', 1.5, '#3A1A08') + f'<path d="M0 1.5V{U-1.5}M{NC*U} {(NL-1)*U+1.5}V{NL*U-1.5}" stroke="#fff" stroke-width="2.4"/>'
        if not sol_: o += ''.join(f'<circle cx="{(x+.5)*U}" cy="{(y+.5)*U}" r="4.4" fill="#FFE08A"/><text x="{(x+.5)*U}" y="{(y+.5)*U+2.3}" text-anchor="middle" font-size="6.6" font-weight="700" fill="{ENCRE}">{l}</text>' for (x, y), l in {**let, **leu}.items())
        return o
    SOL['laby'] = svg(f'-1 -1 {NC*U+2} {NL*U+2}', laby(True), 'width:27mm;height:29mm;position:absolute;right:0;top:0')
    larg = min(12.4, (172 - 9 * (len(cases) - 1)) / n - 1.6)
    rep = ''.join('<div class="mot">' + f'<i style="width:{larg:.1f}mm"></i>' * len(w) + '</div>' for w in cases); assert sum(map(len, cases)) == n
    return (tete(titre, sous) + plein(dessins) + boite(33.5, 50, 143, 156, svg(f'-1 -1 {NC*U+2} {NL*U+2}', laby(), 'width:143mm;height:156mm')) + boite(12, 214, 186, 22, rep, 'rep3') + boite(12, 243, 186, 34, enc, 'enc'))
def imagier(titre, sous, c, pos, bulle1, bulle2):
    """Une seule scène de 420 × 297 mm sur deux pages. [pos] : mot → (milieu, haut) de l'étiquette. Rend les deux pages."""
    et = {4: '', 5: ''}
    for w, (x, y) in pos.items():
        p, xx = (4, x) if x < 210 else (5, x - 210); et[p] += f'<div class="etiq" style="left:{xx-26}mm;top:{y}mm"><b>{article(w)}</b><small>{MOTS[w][0]}</small></div>'
    return [plein(c, '0 0 210 297') + tete(titre, sous) + et[4], f'<i data-titre="{titre}, suite" hidden=""></i>' + plein(c, '210 0 210 297') + et[5]
            + f'<div class="bulle" style="left:12mm;top:12mm;width:134mm">{bulle1}</div><div class="bulle" style="left:64mm;top:40mm;width:134mm;font-size:13.5pt;line-height:1.25">{bulle2}</div>']
def differences(scene, diff, sous="Sept choses ont changé dans la deuxième image. Entoure-les !"):
    """[scene](v) : 186 × 108 mm ; v(cle) dit si la chose est intacte. [diff] : (nom français, clé) × 7."""
    assert len(diff) == 7; cles = [c for _, c in diff]; vues = set()
    def v(k): assert k in cles, k; vues.add(k); return True
    a, b = scene(v), scene(lambda k: False); assert vues == set(cles) and a != b; SOL['diff'] = ', '.join(d for d, _ in diff)
    for k in cles: assert scene(lambda q: q != k) != a, k
    return tete('Les sept différences', sous) + ''.join(boite(12, y, 186, 108, svg('0 0 186 108', o, 'width:186mm;height:108mm')) + f'<span class="lt" style="left:12mm;top:{y}mm">{l}</span>' for y, o, l in ((49, a, 'A'), (163, b, 'B')))
NOMS = ['eent', 'zwee', 'dräi', 'véier', 'fënnef', 'sechs', 'siwen', 'aacht', 'néng', 'zéng']; FR10 = 'un deux trois quatre cinq six sept huit neuf dix'.split()
def compter(titre, sous, compte, graine, fond=('#C98B52', '#F3DDB4', '#8A5A34'), t=16.5):
    """[compte] : (mot, pluriel français, nombre) × 6, quarante dessins en tout."""
    r = random.Random(graine); sac = [w for w, _, n in compte for _ in range(n)]; assert len(sac) == 40 and len(compte) == 6
    while True:
        r.shuffle(sac)
        if all(sac[i] != sac[i+1] for i in range(39) if i % 8 != 7) and all(sac[i] != sac[i+8] for i in range(32)): break
    o = f'<rect width="186" height="126" fill="{fond[0]}"/>'
    for l in range(5): o += pose(f'M2 {2+l*24.6}H184V{24.4+l*24.6}H2Z', fond[1]) + f'<path d="M2 {2+l*24.6}H184V{5+l*24.6}H2Z" fill="{fond[2]}" opacity=".25"/>'
    for i, w in enumerate(sac): o += MOTS[w][1](14 + i % 8 * 22.6 + r.uniform(-1.2, 1.2), 13.6 + i // 8 * 24.6, t)
    bq = ''.join(f'<span><b class="chn">{i}</b><b class="mt">{w}</b></span>' for i, w in enumerate(NOMS, 1))
    SOL['compte'] = ', '.join(f'{f} <b>{NOMS[n-1]}</b> ({n})' for _, f, n in compte)
    return (tete(titre, sous) + boite(12, 49, 186, 126, svg('0 0 186 126', o, 'width:186mm;height:126mm')) + boite(12, 181, 186, 24, bq, 'enc bq')
        + boite(12, 211, 186, 66, ''.join(f'<div>{vig(w, "width:19mm;height:19mm")}<p>Combien {"d’" if f[0] in "aeiouéœ" else "de "}{f} ?<i></i></p></div>' for w, f, _ in compte), 'q8'))
def etapes(l): return "<div class='etapes'>" + ''.join(f'<span><b>{i}</b>{t}</span>' for i, t in enumerate(l, 1)) + '</div>'
def pas_a_pas(titre, etp, coul, note, cadre, vb='0 -10 100 110', ciel='#9BDCF5'):
    """[etp] : (mot avec article, sens, consigne, tracé) × 6. [coul] : la couleur de chaque tracé à la fin (None : trait seul)."""
    trace = lambda s, c: f'<g fill="none" stroke="{c}" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round">{s}</g>'
    o = ''.join(f'<div class="et"><span class="n">{i+1}</span>{svg(vb, "".join(trace(etp[k][3], ENCRE) for k in range(i)) + trace(etp[i][3], ROUGE), "width:48mm;height:53mm")}<div><b class="mt">{w}</b> <small>{f}</small><p>{c}</p></div></div>' for i, (w, f, c, _) in enumerate(etp))
    x, y, l, h = map(float, vb.split()); fini = f'<rect x="{x}" y="{y}" width="{l}" height="{h}" fill="{ciel}"/>' + ''.join(re.sub('/>', f' fill="{k}"/>', e[3], count=1) for e, k in zip(etp, coul) if k) + ''.join(trace(e[3], ENCRE) for e in etp)
    return (tete(titre, "Les nouveaux traits sont en rouge. Commence au crayon, puis repasse au feutre.") + boite(10, 47, 190, 150, o, 'ets')
     + boite(12, 203, 76, 78, svg(vb, fini, 'width:66mm;height:52mm;display:block;margin:0 auto') + f'<p style="text-align:center;margin:1mm 0 0;font-size:12pt;line-height:1.15">{note}</p>') + boite(94, 203, 104, 76, f'<h3>{cadre}</h3>', 'cadre'))
o12 = lambda w: f'<span class="reb">{vig(w, "width:15mm;height:15mm", "-50 -50 100 100")}</span>'
def fabrique(titre, sous, ingr, etp, bas):
    """[ingr] : (mot, quantité en français) × 6 au plus. [etp] : cinq étapes, où o12('Mot') met un dessin. [bas] : le bas de la page."""
    g = ''.join(f'<div>{vig(w, "width:21mm;height:21mm")}<b class="mt">{article(w)}</b><small>{t}</small></div>' for w, t in ingr)
    return tete(titre, sous) + boite(12, 49, 186, 47, g, 'enc ingr', f'grid-template-columns:repeat({len(ingr)},1fr)') + boite(12, 101, 186, 108, ''.join(f'<div class="ep"><span class="n">{i}</span><p>{t}</p></div>' for i, t in enumerate(etp, 1)), 'eta') + bas
def coche(titre, l, x=12, y=214, w=124):
    return boite(x, y, w, 64, f'<h3>{titre}</h3><div class="garn">' + ''.join(f'<div>{vig(a, "width:16mm;height:16mm")}<b class="mt">{a}</b><small>{MOTS[a][0]}</small><i></i></div>' for a in l) + '</div>', 'enc or garnb')
ico = lambda d, t=5.4: f'<svg viewBox="0 0 22 21" class="ico" style="width:{t}mm;height:{t}mm">{d}</svg>'
JOURS = 'Méindeg Dënschdeg Mëttwoch Donneschdeg Freideg Samschdeg Sonndeg'.split()
def calendrier(mois, sous, sorties, fetes, encadres, releve='27 décembre 2026'):
    """[sorties] : jour → (lieu, quoi, dessin). Chaque date est vérifiée dans le relevé. [fetes] : jour → (mot, dessin). [encadres] : (titre, contenu) × 3."""
    a, mm = map(int, mois.split('-')); rel = json.loads((Path(__file__).resolve().parent / f'evenements/{mois}.json').read_text())['evenements'] + json.loads((Path(__file__).resolve().parent / 'evenements/ajouts.json').read_text()).get(mois, [])
    for j, l in sorties.items():
        for v, t, _ in l: assert any((v in (x['commune'] or '') or v in (x['titre'] or '') or v in (x['lieu'] or '')) and x['date'] <= f'{mois}-{j:02}' <= (x['fin'] or x['date']) for x in rel), (j, v)
    g = ''.join(f'<b class="jr">{j}</b>' for j in JOURS)
    for sem in calendar.monthcalendar(a, mm):
        for k, j in enumerate(sem):
            if not j: g += '<div style="background:#EFE9DC"></div>'; continue
            h = ''.join(f'<p>{ico(d) if d else ""}<b>{v}</b> {t}</p>' for v, t, d in sorties.get(j, []))
            if j in fetes: h = f'<p class="glam">{ico(fetes[j][1], 6)}<b class="mt">{fetes[j][0]}</b></p>' + h
            g += f'<div class="{"we" if k > 4 else ""}"><span class="jn">{j}</span>{h}</div>'
    return (tete('À ne pas manquer', sous) + boite(12, 48, 186, 174, g, 'g13') + ''.join(boite(x, 225, 60, 52, f'<h3>{t}</h3><p style="margin:0">{c}</p>', 'enc p13b') for x, (t, c) in zip((12, 75, 138), encadres))
        + f'<p class="src13">Relevé du {releve} : visitluxembourg.com et sitraka.lu (CC BY 4.0). Vérifiez l\'heure et le lieu avant de partir.</p>')
def im(corps, ciel='#FFE9C4', sol_='#C98B52'): return svg('0 0 58 40', f'<rect width="58" height="40" fill="{ciel}"/><rect y="32" width="58" height="8" fill="{sol_}"/>' + corps, 'width:58mm;height:40mm')
def jo_nee(vf):
    """[vf] : (phrase, traduction, vraie ?, ce qu'on voit sinon, image) × 6, trois vraies et trois fausses."""
    assert len(vf) == 6 and sum(v[2] for v in vf) == 3
    SOL['vf'] = ' '.join(f'<b>{i} {"Jo" if v else "Nee"}.</b> {t}' + (f' Mais ici, {p} !' if not v else '') for i, (_, t, v, p, _) in enumerate(vf, 1))
    o = ''.join(f'<div class="vf"><span class="n">{i}</span>{d}<p>{ph(p)}</p><div class="jn2"><span><i></i><b class="mt">Jo</b></span><span><i></i><b class="mt">Nee</b></span></div></div>' for i, (p, _, _, _, d) in enumerate(vf, 1))
    return tete('Jo ou Nee ?', "Est-ce que la phrase va avec l'image ? Oui, coche <b class='mt'>Jo</b>. Non, coche <b class='mt'>Nee</b>.") + boite(12, 49, 186, 160, o, 'vfs') + '@SOL@'
def croises_images(mc, titre_bas, texte_bas, dessin_bas='', essais=900):
    """Neuf mots de MOTS qui se croisent, en images. La solution va dans SOL['croix']."""
    meil = None
    for g in range(1, essais):
        r = random.Random(g); l = [w.upper() for w in mc]; r.shuffle(l); l.sort(key=lambda w: -len(w)); G = {}; P = {}
        def tient(w, x, y, dx, dy):
            if G.get((x-dx, y-dy)) or G.get((x+dx*len(w), y+dy*len(w))): return 0
            n = 0
            for k, c in enumerate(w):
                q = (x+dx*k, y+dy*k)
                if q in G:
                    if G[q] != c: return 0
                    n += 1
                elif G.get((q[0]+dy, q[1]+dx)) or G.get((q[0]-dy, q[1]-dx)): return 0
            return n if n < len(w) else 0
        for w in l:
            if not P: P[w] = (0, 0, 1, 0); G.update({(k, 0): c for k, c in enumerate(w)}); continue
            c_ = [(tient(w, qx-dx*k, qy-dy*k, dx, dy), r.random(), qx-dx*k, qy-dy*k, dx, dy) for (qx, qy), ch in G.items() for k, c in enumerate(w) if c == ch for dx, dy in ((1, 0), (0, 1))]
            c_ = [z for z in c_ if z[0]]
            if not c_: break
            _, _, x, y, dx, dy = max(c_); P[w] = (x, y, dx, dy); G.update({(x+dx*k, y+dy*k): c for k, c in enumerate(w)})
        if len(P) < len(l): continue
        xs = [a for a, _ in G]; ys = [b for _, b in G]; W, HH = max(xs)-min(xs)+1, max(ys)-min(ys)+1
        if W <= 13 and HH <= 13 and (meil is None or W*HH < meil[0]): meil = (W*HH, {(a-min(xs), b-min(ys)): c for (a, b), c in G.items()}, {w: (x-min(xs), y-min(ys), dx, dy) for w, (x, y, dx, dy) in P.items()}, W, HH)
    _, GC, PC, WC, HC = meil; nums = {}
    for x, y, _, _ in sorted(PC.values(), key=lambda p: (p[1], p[0])): nums.setdefault((x, y), len(nums) + 1)
    def croix_(sol_=False):
        o = ''.join(f'<rect x="{x*10}" y="{y*10}" width="10" height="10" fill="#fff" stroke="{ENCRE}" stroke-width=".5"/>' + (f'<text x="{x*10+5}" y="{y*10+7.4}" text-anchor="middle" font-size="7" font-weight="600" fill="{ENCRE}">{c}</text>' if sol_ else '') for (x, y), c in GC.items())
        return o if sol_ else o + ''.join(f'<text x="{x*10+.9}" y="{y*10+3.3}" font-size="3.1" font-weight="700" fill="{ROUGEF}">{n}</text>' for (x, y), n in nums.items())
    ind = ''.join(f'<div><b class="nu">{nums[PC[w.upper()][:2]]}{"→" if PC[w.upper()][2] else "↓"}</b>{vig(w, "width:13.4mm;height:13.4mm")}<small>{MOTS[w][0]}</small></div>' for w in sorted(mc, key=lambda w: (nums[PC[w.upper()][:2]], PC[w.upper()][3])))
    SOL['croix'] = svg(f'-1 -1 {WC*10+2} {HC*10+2}', croix_(True), 'width:44mm;height:28mm;transform:rotate(180deg)')
    return (tete('Les mots croisés en images', "Écris chaque mot en luxembourgeois. Tu as oublié ? Regarde les pages 4 et 5.") + boite(12, 50, 126, 126, svg(f'-1 -1 {WC*10+2} {HC*10+2}', croix_(), 'width:126mm;height:126mm'))
     + boite(144, 50, 54, 128, ind, 'ind') + boite(12, 184, 186, 96, f'<h3>{titre_bas}</h3><p style="margin:0">{texte_bas}</p>' + dessin_bas, 'cadre'))
def solutions(lignes):
    """[lignes] : (page, texte). Le labyrinthe et les mots croisés s'ajoutent s'ils existent."""
    o = boite(12, 213, 128, 72, '<h2>Les solutions</h2>' + ''.join(f'<p><b>Page {p} :</b> {t}</p>' for p, t in lignes), 'solk')
    if 'laby' in SOL: o += boite(144, 215, 54, 30, '<p style="margin:0 0 .6mm"><b>Page 3</b></p>' + SOL['laby'], 'solk')
    if 'croix' in SOL: o += boite(144, 247, 54, 36, '<p style="margin:0"><b>Page 15</b>, à l\'envers</p>' + SOL['croix'], 'solk')
    pages[13] = pages[13].replace('@SOL@', o)
def parents(num, lieu, titre, sous, qui, portrait, photo, tape, defi, phrase, touches, suite, jeu_texte, jeu_mots, sources="Mots et phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Silhouettes : domaine public et CC0 (PhyloPic, Openclipart, Pinhead, Maki)."):
    """La page 16. [jeu_mots] : (mot, lettre qui manque) × 3. [photo] : le dessin de 60 × 30 envoyé dans le message."""
    lod(phrase[0].lower() + phrase[1:].rstrip('.'))
    jeu = boite(12, 204, 186, 25, f'<div class="jeu"><p>{jeu_texte}</p>' + ''.join(f'<div>{vig(w, "width:15mm;height:13mm")}<span><b>{w.replace(l, "<i></i>")}</b><small>{MOTS[w][0]}</small></span></div>' for w, l in jeu_mots) + '</div>', 'jeub')
    return promo(num, lieu, titre, sous, qui, svg('-16.5 -60 34 34', portrait), '<div class="photo">' + svg('0 0 60 30', photo, 'width:62mm;height:31mm') + '</div>', tape,
        f'<p>{defi}</p><p><b class="lb">{phrase}</b></p>', touches, phrase, f'<p><b>Le mois prochain :</b> {suite}</p><p>Le jeu Wuertduell : famibelle.github.io/LuxKeyb</p>',
        t=59, h=141, d=67, hd=62, pt=31, pos='50% 100%', pied=242, sur='Pour les parents : notre application', plus=jeu + mentions(248.5, 41, sources, 'Fredoka et Lora'))
CSS = '''@page{size:210mm 297mm;margin:0}*{box-sizing:border-box}html,body{margin:0}body{font-family:Fredoka;font-weight:500;color:#1A1A1A;font-size:13pt;line-height:1.32;-webkit-print-color-adjust:exact}
.page{position:relative;width:210mm;height:297mm;overflow:hidden;break-after:page;background:#fff}.page:last-child{break-after:auto}svg{display:block}text{font-family:Fredoka}
.b{position:absolute}p{margin:0 0 2mm}h2,h3{margin:0 0 2mm;color:#003876;font-weight:700;line-height:1.1}h2{font-size:21pt}h3{font-size:15pt}b{font-weight:700}small{font-size:11pt;color:#44566B;font-weight:500}
.tete{position:absolute;left:10mm;top:10mm;color:#fff;font-weight:700;font-size:29pt;line-height:1;padding:2.6mm 6mm 3.2mm;border-radius:4mm;transform:rotate(-1deg);z-index:2}
.sous{position:absolute;left:12mm;right:12mm;top:31mm;font-size:14.5pt;font-weight:600;color:#003876;z-index:2}.tete2{position:absolute;left:17mm;top:14mm;font-size:34pt;font-weight:700;color:#003876}
.titre{position:absolute;left:0;right:0;top:12mm;text-align:center;font-weight:700;font-size:87pt;line-height:1;color:#fff;letter-spacing:-.5pt}.soustitre{position:absolute;left:12mm;top:50mm;font-size:19pt;font-weight:700;color:#003876;background:#fff;border-radius:3mm;padding:1mm 5mm 1.6mm}
.num{position:absolute;right:12mm;top:49mm;text-align:center;font-weight:700;font-size:20pt;line-height:1;color:#003876}.num small{color:#003876;font-weight:600}
.accroche{position:absolute;color:#fff;font-weight:700;font-size:26pt;border-radius:4mm;padding:2mm 6mm 3mm;line-height:1.1}.accroche.p{font-size:14.5pt;padding:2.4mm 4mm 3mm}
.moien{position:absolute;left:12mm;top:12mm;font-size:76pt;line-height:1;font-weight:700;color:#ED2939}.texte{font-size:16pt}
.som{display:flex;align-items:center;gap:5mm;font-size:17pt;font-weight:600;border-bottom:.4mm dotted #9DB2C8;padding:1.5mm 0}.pn{color:#fff;width:11mm;height:10mm;border-radius:2mm 2mm 5mm 5mm;text-align:center;font-weight:700;line-height:9.4mm}.pic{margin-left:auto;width:9mm;height:9mm;stroke:currentColor;stroke-width:2;fill:currentColor;stroke-linejoin:round;stroke-linecap:round}
.frags{display:flex;flex-wrap:wrap;gap:5mm 11mm;justify-content:center;align-content:start}.mot{display:flex;gap:1.6mm}.frag i{display:block;width:12mm;height:12mm;border:.6mm solid #003876;border-radius:2mm;margin:1.4mm auto 0;background:#fff}
.etiq{position:absolute;width:52mm;text-align:center;z-index:2}.etiq b,.etiq small{display:table;margin:0 auto;background:#fff}.etiq b{font-size:17pt;line-height:1.15;color:#003876;border-radius:2.4mm;padding:.4mm 3.4mm .8mm}.etiq small{font-size:12pt;padding:0 2.4mm .4mm;border-radius:0 0 2mm 2mm;margin-top:-.4mm}
.bulle{position:absolute;background:#fff;border-radius:4mm;padding:2.6mm 5mm;font-size:14pt;z-index:3}.bulle b{color:#C41627}
.carte{position:absolute;overflow:hidden}.gros{font-size:40pt;font-weight:700;color:#003876;line-height:1}.gsens{font-size:20pt;margin:1mm 0 6mm}.fiche{border-collapse:collapse;width:100%;font-size:15pt}.fiche td{border-top:.4mm solid #B9A5DC;padding:3.4mm 1mm;vertical-align:top}.fiche td:first-child{color:#5B3A92;font-weight:600;width:33mm}
.enc{background:#fff;border-radius:4mm;padding:4mm 5mm;font-size:14pt}.aide{color:#44566B;font-size:12.5pt}.or{background:#FFC933}
.qs{display:grid;grid-template-columns:1fr 1fr;gap:3.4mm 5mm}.q{border:.6mm solid #BFE3F3;border-radius:4mm;padding:2.6mm 3mm;height:54mm}.q h3{font-size:13.5pt;display:flex;gap:2mm;align-items:center}.q h3 span,.n{background:#ED2939;color:#fff;border-radius:50%;width:8mm;height:8mm;flex:none;display:inline-block;text-align:center;line-height:7.6mm;font-size:14pt;font-weight:700}
.ch{display:grid;grid-template-columns:repeat(3,1fr);text-align:center}.ch>div{display:flex;flex-direction:column;align-items:center;justify-content:end;line-height:1.1}.ch i{width:9mm;height:9mm;border:.6mm solid #003876;border-radius:2mm;margin-top:1.2mm}.ch b{font-size:13pt}.past{width:14mm;height:14mm;border-radius:50%;margin-bottom:2mm}.chif{font-size:36pt;font-weight:700;color:#003876;line-height:1;margin-bottom:1mm}
.etapes{position:absolute;left:12mm;top:29mm;width:62mm;font-size:12pt;line-height:1.1;z-index:3;display:none}
.ets{display:grid;grid-template-columns:repeat(3,1fr);gap:3mm}.et{position:relative;background:#FFF6E3;border-radius:4mm;height:73mm;text-align:center}.et svg{margin:1mm auto 0}.et .n{position:absolute;left:2.5mm;top:2.5mm}.et b{font-size:15pt}.et p{font-size:12pt;margin:0}.cadre{border:.8mm dashed #7C93AB;border-radius:5mm;padding:4mm 5mm}.ligne{position:absolute;left:46mm;right:46mm;bottom:8mm;border-bottom:.6mm solid #003876}
.qz{display:flex;align-items:center;justify-content:center;text-align:center;background:#fff;border:1mm solid #003876;border-radius:6mm;font-size:15pt;font-weight:600;line-height:1.15;padding:2mm;z-index:2}.dep{background:#FFC933}.port{display:flex;align-items:center;gap:5mm;background:#fff;border-radius:5mm;padding:0 5mm}.port b{font-size:18pt;color:#003876}.port p{margin:0;font-size:13pt}
.ann{font-size:12.5pt;line-height:1.15}.ann b{color:#C41627;font-size:15pt}.pas{background:#EAF6FC;border-radius:5mm;padding:4mm;font-size:14pt}.pas p{margin-top:2mm}
.liste{display:grid;align-content:space-between}.liste>div{display:flex;gap:3mm;align-items:center}.liste small{display:block;line-height:1}.liste b{font-size:15pt;line-height:1.1}
.sol{display:inline-block;margin:0 2.4mm .6mm 0}.sol b{color:#C41627}.par{background:#EAF6FC;padding-right:42mm;font-size:12pt}.par p{line-height:1.25}.qr{position:absolute;right:6mm;top:17mm;width:31mm}.proch{background:#C41627;color:#fff;border-radius:5mm;padding:5mm 7mm}.proch h2,.proch .gros{color:#fff}.ours{font-size:9pt;line-height:1.3;color:#44566B}
.pied{position:absolute;bottom:5mm;z-index:4;background:#003876;color:#fff;width:10mm;height:9.4mm;border-radius:1.6mm 1.6mm 5mm 5mm;text-align:center;font-weight:700;font-size:12pt;line-height:8mm}'''
CSS = "@font-face{font-family:Lora;src:url(../polices/lora-carnet.ttf)}" + CSS + regles('.bd', '.dech', '.papier', '.rub', '.folio').replace('Lora,SS', 'Lora,Fredoka').replace('font-family:SS', 'font-family:Fredoka') + '''
.page{--fond:#FFFDF7;background:var(--fond)}.p3,.p11{--fond:#FDF3E3}.p6{--fond:#F4EEFB}.p7,.p8,.p12,.p13{--fond:#E8F4F7}.p15,.p2{--fond:#EFF7E4}
h1{margin:0;font-weight:700}.sous{text-align:left;color:#4A3208;top:39.6mm;line-height:1.15;font-size:14pt}.p4 .sous{right:auto;width:fit-content;top:37mm;background:#FBF1D8;border:.5mm solid #8E6216;border-radius:5mm;padding:1mm 4mm;box-shadow:.6mm 1mm 0 rgba(30,18,4,.3)}
.court .rub{top:2.6mm}.court .sous{top:27.5mm}
.bas{position:absolute;left:0;right:0;bottom:0;height:52mm;overflow:hidden}.bas .dech{bottom:auto;top:-.3mm;transform:rotate(180deg)}
h2,h3,.gros,.etiq b,.port b,.chif{color:#4A3208}.moien{font-family:Lora,Fredoka;color:#C41627}.pn{position:relative;background:none;width:11mm;height:11.4mm;display:flex;align-items:center;justify-content:center}.pn img{position:absolute;inset:0;width:100%;height:100%}.pn b{position:relative;font-family:Lora,Fredoka;line-height:1;margin-top:-.6mm;text-shadow:0 .3mm 0 rgba(0,0,0,.6)}
.enc,.q,.pas,.port,.qz,.par{background:#FFFDF5;border:.8mm solid #E0B74E;outline:.3mm solid #4A3208;border-radius:3.4mm;box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.2)}.or,.dep{background:linear-gradient(#FFF3CB,#FBDF94)}.et{background:#FFFDF5;border:.7mm solid #E0B74E;outline:.25mm solid #4A3208;border-radius:3.4mm}.n,.q h3 span{font-family:Lora,Fredoka}
.etiq b,.etiq small{background:#FBF1D8}.etiq b{border:.5mm solid #8E6216;font-family:Lora,Fredoka;box-shadow:.5mm .8mm 0 rgba(30,18,4,.35)}.cadre{border-color:#B08A3C;background:#FFFDF5}.bulle{border:.6mm solid #E0B74E;outline:.25mm solid #4A3208;box-shadow:.7mm 1.1mm 0 rgba(30,18,4,.3)}.fiche td{border-color:#E0B74E}.fiche td:first-child{color:#8E6216}
.proch{background:linear-gradient(#D9283A,#A81222);border:.8mm solid #E0B74E;outline:.3mm solid #4A3208}.p16 .ours{color:#E3DAC6}.p4 .folio,.p5 .folio,.p2 .folio{background:#FBF1D8;border-radius:7mm;padding:0 0 0 4mm}.p4 .folio{padding:0 4mm 0 0}.p9 .folio,.p10 .folio{bottom:2.2mm}.p7 .b>svg{border:1mm solid #E0B74E;outline:.3mm solid #4A3208}'''
CSS += CSS_CARTE + CSS_UNE + CSS_PAPIER + '''
.sous{color:#3A1A08}.court .rub{top:4.6mm;font-size:11pt}.p4 .sous{background:#FFFDF5;border:0;border-radius:0;box-shadow:none;top:38mm}
.enc,.q,.pas,.port,.qz,.par,.et{border:0;outline:0;border-radius:0;box-shadow:none;background:#fff}.page{--fond:#FFFDF7!important}.enc,.q,.pas,.et{background:var(--ton)}.port,.qz{background:#fff;border:.5mm solid var(--fil)}.enc.or,.or,.dep{background:var(--or)}.par{background:#FFFDF5}
.et svg,.q svg{border:0}.cadre{border:.6mm dashed #C41627;border-radius:0;background:#fff}.bulle{border:0;outline:0;border-radius:0;box-shadow:.5mm .8mm 0 rgba(16,32,42,.25)}.etiq b{border:0;border-radius:0;background:#FFFDF5;box-shadow:.4mm .7mm 0 rgba(16,32,42,.25)}.etiq small{border-radius:0;background:#FFFDF5}
.n,.q h3 span{border-radius:0;background:var(--acc)}.proch{background:var(--acc);border:0;outline:0;border-radius:0}.p7 .b>svg{border:0;outline:0}.fiche td{border-color:var(--fil)}.som{border-bottom:.3mm solid var(--fil)}.pn b{color:var(--acc);font-size:21pt;text-shadow:none;margin:0}.pn{justify-content:flex-start}
h2,h3,.gros,.etiq b,.port b,.chif{color:#3A1A08}.p16 .ours,.leg,.leg p>b:first-child,.ours>h2:first-child{color:var(--ptx)!important}.p4 .folio,.p5 .folio,.p2 .folio{background:#FFFDF5;border-radius:0}.etapes b{border-radius:0!important;background:var(--acc)!important}.aide{color:#5A4B33}
'''
CSS += regles('.app', '.tel', '.defi', '.match', '.inst').replace('font-family:SS', 'font-family:Fredoka') + '''
.lb{color:#C41627}.p16 .clair{background:#FFFDF5}.p16 .b.defi>h2:first-child{position:absolute;left:5mm;top:-4mm;margin:0;background:var(--acc);color:#FFF8E6;font-size:12.6pt;padding:1mm 4mm 1.2mm}.p16 .defi{padding:7mm 5mm 3mm;font-size:12.4pt;line-height:1.28}.p16 .defi .pt{font-size:10.8pt;line-height:1.25;margin:0}.p16 .inst svg{width:30mm;height:30mm}.p16 .inst{padding-top:0;margin-bottom:1.6mm}.p16 .match strong{font-size:31pt}
.p16 .chp{font-size:13pt}.p16 .app .finp{bottom:49.5mm;font-size:11.6pt}.photo{border-radius:0 4mm 4mm 4mm;overflow:hidden;width:62mm;height:31mm}.p16 .tel .fil{padding-top:3mm}
.jeub{background:#FFFDF5;padding:4mm 5mm;display:flex;align-items:center}.jeu{display:flex;align-items:center;gap:5mm;width:100%}.jeu p{margin:0;flex:1;font-size:12.6pt;line-height:1.25}.jeu>div{display:flex;align-items:center;gap:2mm}.jeu span b{display:block;font-size:16pt;line-height:1.1;white-space:nowrap}.jeu i{display:inline-block;width:5mm;height:6mm;border:.5mm solid #C41627;margin:0 .5mm -1mm;background:#fff}.jeu small{display:block}
.p14 .pas{padding:3mm 4mm;font-size:12.4pt}.p14 .pas p{margin-top:1mm;line-height:1.22}.solk{font-size:12.2pt;line-height:1.28}.solk h2{font-size:17pt}.solk p{margin-bottom:1.4mm}'''
CSS = CSS.replace('width:62mm;font-size:12pt;line-height:1.1;z-index:3;display:none', 'width:186mm;font-size:12.5pt;line-height:1.1;z-index:3;display:flex;justify-content:space-between') + '.etapes span{display:flex;align-items:center;gap:1.6mm;max-width:60mm}.etapes b{background:#C4560A;color:#fff;border-radius:50%;width:7mm;height:7mm;line-height:6.8mm;text-align:center;flex:none}'
CSS += '''
.lb,.mt{font-family:Fredoka}.kz{background:#fff;text-align:center;padding:8mm 1.4mm 1mm;line-height:1.12;overflow:hidden;box-shadow:.6mm .9mm 0 rgba(16,32,42,.22)}.kw{padding-top:9mm}.nk{position:absolute;left:0;top:0;min-width:9mm;height:7.6mm;background:var(--acc);color:#fff;font:700 13pt/7.4mm Lora}
.cm{display:block;font-size:13.4pt;margin-top:2mm;color:#3A1A08}.kz small{font-size:10.6pt;display:block;margin-top:.6mm}.kp{background:var(--or)}.kz p{margin:0 0 2.4mm;font-size:13.4pt}.kz .tr{font-size:11.8pt}.kz strong{display:block;font-size:13pt;color:#3A1A08}.dpt{font:700 20pt/1 Lora!important;margin:3mm 0 5mm}
.kfin{background:#1B2560;padding-top:4mm}.kfin .cm{color:#FFE9A6;margin:0}.kfin strong{color:#fff;margin-top:1.4mm}
.lant{position:absolute;left:0;top:9mm;width:120mm;font-size:13pt}.lant>div{flex-direction:row;gap:1.8mm;justify-content:flex-start}.lant .chif{font-size:25pt;margin:0}.lant i{margin:0;width:8mm;height:8mm}
.lt{position:absolute;left:0;top:0;background:var(--acc);color:#fff;font:700 15pt/8.4mm Lora;width:8.6mm;text-align:center}.lig{display:grid;align-content:space-between;padding:3.4mm 5mm}.li{display:flex;align-items:center;gap:4mm;font-size:15pt}.li i{margin-left:auto;width:9.6mm;height:9.6mm;border:.6mm solid #003876;background:#fff}
.p14 .solk{font-size:11.2pt;line-height:1.2}.p14 .solk p{margin-bottom:1mm}.p14 .solk h2{font-size:15pt;margin-bottom:1.2mm}.p5 .bulle .lb{color:#C41627}.etiq b{white-space:nowrap}.kw .cm{letter-spacing:-.1pt}
'''
CSS += '''
.somb .som{font-size:15.2pt;padding:0}.somb h2{font-size:18pt;margin-bottom:1mm}.rouge{color:#C41627}.rep3{display:flex;justify-content:center;align-items:center;gap:9mm}.rep3 i{display:block;width:12.4mm;height:13mm;border:.6mm solid #003876;background:#fff}.rep3 .mot{gap:1.6mm}
.bq{display:flex;justify-content:space-between;align-items:center;padding:2mm 4mm}.bq span{text-align:center;line-height:1.05}.bq .chn{display:block;font:700 19pt/1 Lora;color:#C41627}.bq .mt{font-size:13pt}
.q8{display:grid;grid-template-columns:repeat(3,1fr);gap:3mm 5mm}.q8>div{display:flex;gap:2.4mm;align-items:center;background:var(--ton);padding:1mm 3mm}.q8 p{margin:0;flex:1;font-size:13pt;font-weight:600;line-height:1.15}.q8 i{display:block;border-bottom:.5mm solid #3A1A08;height:12mm}
.reb{display:inline-block;vertical-align:middle;margin:-3mm .3mm -2.4mm}.ingr{display:grid;grid-template-columns:repeat(6,1fr);text-align:center;padding:3mm 2mm!important;align-content:center}.ingr svg{margin:0 auto 1mm}.ingr b{font-size:14pt;display:block;line-height:1.1}.ingr small{font-size:10.6pt;line-height:1.12;display:block;padding:0 1mm;margin-top:.6mm}
.eta{display:grid;align-content:space-between}.ep{display:flex;gap:5mm;align-items:center;min-height:17mm;border-bottom:.3mm solid var(--fil)}.ep:last-child{border:0}.ep p{margin:0;font-size:15.5pt;line-height:1.25;font-weight:500}
.garnb{padding:3mm 4mm!important}.garn{display:grid;grid-template-columns:repeat(6,1fr);text-align:center;margin-top:3mm}.garn svg{margin:0 auto 1mm}.garn b{font-size:11.6pt;display:block;letter-spacing:-.2pt}.garn small{font-size:11pt;display:block}.garn i{display:block;width:9mm;height:9mm;border:.6mm solid #003876;background:#fff;margin:2mm auto 0}
.g13{display:grid;grid-template-columns:repeat(5,23.4mm) repeat(2,34.5mm);grid-template-rows:6.6mm;grid-auto-rows:minmax(min-content,1fr);background:#fff}.g13 .jr{background:var(--acc);color:#fff;text-align:center;font-size:9.8pt;line-height:6.4mm;letter-spacing:-.1pt}.g13>div{border:.2mm solid #D8C69C;padding:1mm 1.4mm;min-width:0;overflow:hidden}.g13 .we{background:#FFF6DC}.jn{font:700 17pt/1 Lora;color:#C41627;display:block;margin-bottom:.6mm}.g13 p{margin:0 0 1mm;font-size:10.4pt;line-height:1.12}.g13 p b{font-size:10.8pt;color:#3A1A08}.g13>div:not(.we) p:not(.glam) b::after{content:'\\A';white-space:pre}.ico{display:inline-block;vertical-align:-1.1mm;margin-right:.8mm}.gfeu{background:#7E1A10;color:#fff;padding:.8mm 1mm}.g13 .gfeu b{color:#FFE9A6}.glam b{font-size:9.4pt!important;letter-spacing:-.35pt}.g13 .glam .ico{display:block}
.p13b{padding:3mm 4mm!important;font-size:12pt!important;line-height:1.24}.p13b h3{font-size:14.5pt}.src13{position:absolute;left:12mm;top:280mm;width:160mm;margin:0;font-size:9pt;line-height:1.2;color:#5A4B33}
.vfs{display:grid;grid-template-columns:repeat(3,58mm);gap:4mm 6mm}.vf{position:relative;background:var(--ton);height:78mm}.vf>.n{position:absolute;left:0;top:0;z-index:1}.vf p{margin:2mm 2.4mm 0;font-size:13pt;line-height:1.18;height:21mm;text-align:center}.jn2{display:flex;justify-content:center;gap:8mm}.jn2 span{display:flex;gap:2mm;align-items:center;font-size:15pt}.jn2 i{width:8.4mm;height:8.4mm;border:.6mm solid #003876;background:#fff}
.ind{display:grid;grid-template-columns:1fr;align-content:space-between}.ind>div{display:flex;gap:2mm;align-items:center}.ind .nu{width:11mm;font:700 15pt/1 Fredoka;color:#C41627}.ind small{font-size:13pt;color:#3A1A08}
.g13>div:not(.we) p b{font-size:9.6pt;letter-spacing:-.35pt}.g13>div:not(.we) .glam b{font-size:8pt!important;letter-spacing:-.45pt}.etapes span{max-width:47mm!important}.lt{z-index:2}
'''
def ecrire(ici, titre, nom):
    global CSS
    corps = ''.join(f'<section class="page p{i}{" couv" if i == 1 else ""}">' + p.replace('@D@', LIEUX.get(i, '')) + (folio(i, nom, '') if 1 < i < 16 else '') + '</section>' for i, p in enumerate(pages, 1))
    corps = re.sub(r' ([?!:;»])', '\u00a0\\1', corps).replace('« ', '«\u00a0')        # en français, une espace insécable ; en luxembourgeois, aucune
    assert len(pages) == 16 and '—' not in corps and '–' not in corps
    (ici / 'index.html').write_text(f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>{titre}</title><link rel="stylesheet" href="../../docs/assets/fredoka-embed.css"><style>{CSS}:root{{{PALETTES["n01"]}}}</style></head><body>{corps}</body></html>')
    # le garde-fou : chaque texte luxembourgeois imprimé se lit tel quel dans une phrase du LOD, ou est un mot du dictionnaire
    net = lambda t: re.sub(r'\s+', ' ', H.unescape(re.sub(r'<[^>]+>', ' ', t))).strip()
    ref = [re.sub(r'[.]$', '', p).lower() for p in LOD]; vus, faux = set(), []
    for x in re.findall(r'<b class=["\'](?:lb|mt|mt cm)["\'][^>]*>(.*?)</b>', corps, re.S) + re.findall(r'<div class="etiq"[^>]*><b>(.*?)</b>', corps):
        g = net(x).rstrip('.'); vus.add(g); nu = re.sub(r"^(d'|den |de )", '', g)
        if nu != 'Ee' and not any(re.search(rf'(?<!\w){re.escape(g.lower())}(?!\w)', p) for p in ref) and not trouve(TRAD, nu): faux.append(g)
    assert not faux, ('hors du LOD', faux); assert len(vus) > 50, len(vus)
    print('16 pages,', len(vus), 'textes luxembourgeois vérifiés')
import jardin as J
import ferme as F
def a_colorier(d, *a, **k):
    """Le même dessin au trait, à colorier : on change le papier et le fil le temps d'un appel."""
    mods = (A, J, F); g = [(mo, n, getattr(mo, n)) for mo in mods for n in ('pose', 'plat', 'fil', 'reflet') if hasattr(mo, n)]
    for mo, n, _ in g: setattr(mo, n, {'pose': lambda p, c, l=.3: f'<path d="{p}" fill="#fff" stroke="{ENCRE}" stroke-width="2.2" stroke-linejoin="round"/>', 'plat': lambda p, c, o=1: '' if o != 1 or c == '#fff' else f'<path d="{p}" fill="#fff" stroke="{ENCRE}" stroke-width="1.6"/>',
        'fil': lambda p, c, w, o=1: f'<path d="{p}" fill="none" stroke="{ENCRE}" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>', 'reflet': lambda *a, **k: ''}[n])
    try: return d(*a, **k)
    finally:
        for mo, n, f in g: setattr(mo, n, f)
