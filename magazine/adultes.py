"""Ce que partagent les numéros pour adultes (A1, A2) : données, personnages, grille, style."""
import json, re, random, math
from commun import *
A = RACINE / 'android_keyboard/app/src/main/assets'
charge = lambda n: json.loads((A / f'luxemburgish_{n}.json').read_text())
IDENT, CAT, TRAD = charge('identite')['articles'], charge('categories'), charge('translations')['translations']
LOD = {e for v in charge('exemples')['exemples'].values() for e in v}
SABLE, CORAIL, FONCE = '#F6EFE2', '#C41627', '#24405F'
def trouve(d, w):
    if w in d: return d[w]
    for v in d.values():
        if isinstance(v, dict) and w in v: return v[w]
GARDE = 'aeiouäéëöüdtzhn'          # devant ces lettres, le n final reste
def article(w):
    g = trouve(CAT, w)
    g = g if isinstance(g, str) else json.dumps(g)
    if not re.search(r'\bM\b', g): return "d'" + w
    return ('den ' if w[0].lower() in GARDE else 'de ') + w
def lod(p):
    assert p in LOD, p
    return p
orne = lambda n, cls='orne', st='': f'<img src="../ornements/{n}_@M@.webp" class="{cls}" style="{st}">'
RIV = '<i class="rv a"></i><i class="rv c"></i><i class="rv e"></i><i class="rv g"></i>'
def dechire(h=9, bas=True):
    """Le bord d'un paysage : une feuille de papier découpée, sa tranche de kraft, son ombre."""
    d = 'M-2 7Q18 1.5 42 4.6T92 4.2T140 5.4T186 3.4T212 5V12H-2Z'
    return f'<svg viewBox="0 0 210 9" preserveAspectRatio="none" class="dech" style="height:{h}mm"><path d="{d}" transform="translate(0 -1.1)" fill="#24190C" opacity=".28"/><path d="{d}" class="papier" stroke="#C98F45" stroke-width="1.1"/></svg>'
def bandeau(h, lieu='@D@', corps='', pos='50% 45%'):
    """Un paysage des cartes en pleine largeur, bord perdu, posé derrière la page découpée."""
    return f'<div class="bd" style="height:{h}mm">{decor(lieu, "width:100%;height:100%;display:block", pos)}{svg(f"0 0 210 {h}", corps, "position:absolute;inset:0;width:100%;height:100%") if corps else ""}{dechire()}</div>'
def plaque(t): return f'<div class="tetec"><h1{" style=font-size:24pt" if len(t) > 26 else ""}>{t}</h1>{RIV}</div>'
def rub(r, t, chapo='', h=39, corps='', pos='50% 45%'):
    """L'ouverture d'un article : le paysage, la rubrique sur son étiquette, le titre sur sa plaque."""
    return bandeau(h, corps=corps, pos=pos) + f'<div class="rub">{r}</div>' + plaque(t) + (f'<div class="chapo" style="top:{h + 1}mm"><p>{chapo}</p></div>' if chapo else '')

# ---------- dessin ----------
KRAFT, TRAIT = '#8A5E34', '#3E2910'
METAL = dict(acier=('#B9C0C4', '#7E878C', '#454C50', '#2E3437'), bronze=('#E3B475', '#B07C3C', '#68441A', '#3E2910'), argent=('#F2F6F9', '#B9C4CE', '#6E7C88', '#3D474F'), or_=('#FFF0BC', '#E0B74E', '#8E6216', '#4A3208'))
def perso(x, y, k, peau, chev, haut, long=False, inv=False):
    p = []
    if long: p.append(('M-11-34Q-13-52 0-53Q13-52 11-34L12-18H-12Z', chev))
    p += [('M-19 20V-4Q-19-17-6-18H6Q19-17 19-4V20Z', haut), ('M-4-26H4V-17Q0-13-4-17Z', peau), ('M-9.6-35A9.6 11.4 0 0 1 9.6-35A9.6 11.4 0 0 1-9.6-35Z', peau)]
    p.append(('M-10-34Q-12-50 0-50Q12-50 10-34Q8-43 1-44Q-7-43-10-34Z' if long else 'M-10-36Q-12-50 1-50Q13-49 10-36Q8-42 3-43Q-5-41-10-36Z', chev))
    o = f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})"><g transform="translate({-1.8 if inv else 1.8} -1.4)" opacity=".3">' + ''.join(f'<path d="{d}" fill="#24190C"/>' for d, _ in p) + '</g>'
    o += ''.join(f'<path d="{d}" fill="{c}" stroke="{KRAFT}" stroke-width=".8" stroke-linejoin="round"/>' for d, c in p)
    return o + f'<circle cx="1" cy="-35" r="1.1" fill="{ENCRE}"/><circle cx="6.6" cy="-35" r="1.1" fill="{ENCRE}"/><path d="M1.5-29.6Q4.4-27.4 7-29.8" stroke="{ENCRE}" stroke-width="1" fill="none" stroke-linecap="round"/></g>'
_id = 0
def objet(nom, metal='bronze', t=100, pied=True):
    """Le mot de la carte : une plaque de métal épaisse, sur une tige et un socle."""
    global _id; _id += 1; hi, mi, lo, tr = METAL[metal]; d = M[nom]; k = t / 100
    o = f'<defs><linearGradient id="n{_id}" x1="0" y1="0" x2=".7" y2="1"><stop offset="0" stop-color="#FFFDF6"/><stop offset=".42" stop-color="{hi}"/><stop offset=".5" stop-color="#FFFFFF"/><stop offset=".6" stop-color="{hi}"/><stop offset="1" stop-color="{mi}"/></linearGradient></defs>'
    if pied: o += f'<ellipse cx="0" cy="{59*k:.1f}" rx="{17*k:.1f}" ry="{4.6*k:.1f}" fill="{lo}" stroke="{tr}" stroke-width=".8"/><ellipse cx="0" cy="{57.6*k:.1f}" rx="{15*k:.1f}" ry="{3.4*k:.1f}" fill="{mi}"/><path d="M0 {20*k:.1f}V{57*k:.1f}" stroke="{lo}" stroke-width="{3.6*k:.1f}"/><path d="M{-.6*k:.1f} {20*k:.1f}V{57*k:.1f}" stroke="{hi}" stroke-width="{1.2*k:.1f}"/>'
    o += f'<g transform="scale({k})"><path d="{d}" transform="translate(6 -4)" fill="#24190C" opacity=".22"/>' + ''.join(f'<path d="{d}" transform="translate({q} {q})" fill="{lo}" fill-rule="evenodd" stroke="{lo}" stroke-width="2.4" stroke-linejoin="round"/>' for q in (2.6, 1.8, 1))
    return o + f'<path d="{d}" fill="url(#n{_id})" fill-rule="evenodd" stroke="{tr}" stroke-width="1.6" stroke-linejoin="round"/></g>'
def decor(n, st, pos='50% 50%'): return f'<img src="../decors/{n}.jpg" style="object-fit:cover;object-position:{pos};{st}">'
def fenetre(x, y, w, h, n, corps='', pos='50% 100%'):
    """La fenêtre d'une carte : un lieu derrière, les personnages devant, un cadre de métal autour."""
    return f'<div class="b fen" style="left:{x}mm;top:{y}mm;width:{w}mm;height:{h}mm">{decor(n, "position:absolute;inset:0;width:100%;height:100%", pos)}{svg(f"0 0 {w} {h}", corps, "position:absolute;inset:0;width:100%;height:100%") if corps else ""}</div>'
def titre_journal():
    """Le nom du magazine en lettres de papier découpé : ombre, tranche de kraft, papier, encre."""
    t = lambda x, y, a: f'<text x="{105 + x}" y="{39 + y}" text-anchor="middle" font-size="37.5" font-weight="700" stroke-linejoin="round" textLength="188" lengthAdjust="spacingAndGlyphs" {a}>Wuertschatz</text>'
    return svg('0 0 210 60', t(1.1, 1.5, 'fill="#24190C" stroke="#24190C" stroke-width="5.4" opacity=".35"') + t(0, 0, 'fill="#8A5E34" stroke="#8A5E34" stroke-width="5.6"') + t(0, 0, 'fill="#FFFCF2" stroke="#FFFCF2" stroke-width="4"') + t(0, 0, 'fill="#C41627"'), 'position:absolute;left:0;top:0;width:210mm;height:60mm').replace('<svg ', '<svg class="journal" ', 1)
def couverture(niveau, sous, titre, fond, corps, accroches, bas, pos='50% 100%'):
    """La une : un paysage pleine page, le titre du journal, une gemme, des accroches sur plaques."""
    return (decor(fond, 'position:absolute;inset:0;width:100%;height:100%', pos) + titre_journal() + f'<div class="usous">{sous}</div>' + corps
            + f'<div class="ugem">{orne("gemme")}<b>{niveau}</b></div><div class="utitre">{RIV}<h1>{titre}</h1></div>'
            + '<div class="uacc">' + ''.join(f'<p>{RIV}<b>{a}</b>{b}</p>' for a, b in accroches) + f'</div><div class="ubas">{bas}</div>')
def minicarte(i, nom, mot, genre, lieu, metal='bronze'):
    return f'<div class="mc">{decor(lieu, "width:100%;height:100%;display:block")}{svg("-75 -64 150 128", objet(nom, metal, 90), "position:absolute;left:0;right:0;bottom:1mm;margin:auto;height:34mm;width:40mm")}</div><div class="mp">{mot}{RIV}</div><div class="mn">{genre}</div>'
def genre(w):
    g = trouve(CAT, w); g = g if isinstance(g, str) else json.dumps(g)
    return next(v for k, v in (('M', 'masculin'), ('F', 'féminin'), ('N', 'neutre')) if re.search(rf'\b{k}\b', g))
LEA = dict(peau='#E9B48E', chev='#5A2E1A', haut=ROUGE, long=True)
VEND = dict(peau='#C98A5E', chev='#1E1A1A', haut='#fff')
TOM = dict(peau='#F1C9A5', chev='#C98B2E', haut=NUIT)
def pp(P, x, y, k=1, **q): return perso(x, y, k, **{**P, **q})
def piece(nom, x, y, t, c):
    """Une petite découpe de papier : aplat, tranche de kraft, ombre."""
    k = t / 100; d = M[nom]
    return f'<g transform="translate({x} {y}) scale({k})"><path d="{d}" transform="translate(7 -5)" fill="#24190C" opacity=".3"/><path d="{d}" fill="{c}" fill-rule="evenodd" stroke="{KRAFT}" stroke-width="4" stroke-linejoin="round"/></g>'
def ciel(nom, c, haut, bas):
    """Une vignette de météo : le ciel en bandes de papier, le temps qu'il fait devant."""
    global _id; _id += 1
    return svg('0 0 60 26', f'<defs><linearGradient id="n{_id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="{haut}"/><stop offset="1" stop-color="{bas}"/></linearGradient></defs><rect width="60" height="26" fill="url(#n{_id})"/><path d="M0 21.5Q14 17 30 20.5T60 18.5V26H0Z" fill="#5E9A3C" stroke="{KRAFT}" stroke-width=".5"/><path d="M0 24Q20 20.5 38 23.5T60 22V26H0Z" fill="#3E7A2C" stroke="{KRAFT}" stroke-width=".5"/>' + (nuage(23, 13, .62, '#DDE3DF') + nuage(36, 11, .8, c) if nom == 'nuage' else ''.join(f'<path d="M12 {y}H{x}q5 0 4.4 -4q-1.6 -3.4 -5.4 -1.2" fill="none" stroke="{k}" stroke-width="{w}" stroke-linecap="round"/>' for k, w in ((KRAFT, 3), (c, 2)) for y, x in ((9.5, 38), (15, 44))) if nom == 'vent' else piece(nom, 30, 11.5, 19, c)), '').replace('<svg ', '<svg preserveAspectRatio="xMidYMid slice" ', 1)
def bois(d, c='#9A5B2E'): return f'<path d="{d}" fill="{c}" stroke="#4A2A12" stroke-width=".7" stroke-linejoin="round"/>'
def pan(i, cote, bulle, trad, lieu, corps, pos='50% 100%'):
    return f'<div class="pan"><div class="pbox">{decor(lieu, "position:absolute;inset:0;width:100%;height:100%", pos)}{svg("0 -20 90 86", corps, "position:absolute;inset:0;width:100%;height:100%")}</div><div class="bul {cote}">{bulle}</div><p><b>{i}</b> {trad}</p></div>'

def croise(DEF, maxl=13, maxh=11):
    mots = sorted(DEF, key=lambda w: (-len(w), w)); best = None
    for g in range(4000):
        r = random.Random(g); G = {}; P = {}
        def ok(w, x, y, d):
            dx, dy = (1, 0) if d == 'h' else (0, 1); n = 0
            if (x - dx, y - dy) in G or (x + dx * len(w), y + dy * len(w)) in G: return 0
            for k, l in enumerate(w):
                q = (x + dx * k, y + dy * k)
                if q in G:
                    if G[q] != l: return 0
                    n += 1
                elif (q[0] + dy, q[1] + dx) in G or (q[0] - dy, q[1] - dx) in G: return 0
            return n
        def pose(w, x, y, d):
            P[w] = (x, y, d)
            for k, l in enumerate(w): G[(x + k * (d == 'h'), y + k * (d == 'v'))] = l
        pose(mots[0], 0, 0, 'h'); reste = mots[1:]; r.shuffle(reste)
        for _ in range(3):
            for w in list(reste):
                c = [(ok(w, x - k * (d == 'h'), y - k * (d == 'v'), d), x - k * (d == 'h'), y - k * (d == 'v'), d) for (x, y), l in list(G.items()) for k, q in enumerate(w) if q == l for d in 'hv']
                c = [z for z in c if z[0]]
                if c: z = r.choice(c); pose(w, *z[1:]); reste.remove(w)
        if reste: continue
        xs, ys = [p[0] for p in G], [p[1] for p in G]; L, H = max(xs) - min(xs) + 1, max(ys) - min(ys) + 1
        if L > maxl or H > maxh: continue
        if best is None or L * H < best[0]: best = (L * H, {(x - min(xs), y - min(ys)): l for (x, y), l in G.items()}, {w: (x - min(xs), y - min(ys), d) for w, (x, y, d) in P.items()}, L, H)
    return best[1:]
def numeros(P):
    return {(x, y): i for i, (y, x) in enumerate(sorted({(y, x) for x, y, _ in P.values()}), 1)}
def grille_croisee(GX, num, sol=False):
    return ''.join(f'<rect x="{x*10}" y="{y*10}" width="10" height="10" fill="#FFFCF2" stroke="{TRAIT}" stroke-width=".6"/>' + (f'<text x="{x*10+5}" y="{y*10+7.4}" text-anchor="middle" font-size="6.6" font-weight="600" fill="{CORAIL}">{l}</text>' if sol else (f'<text x="{x*10+1}" y="{y*10+3.3}" font-size="2.9" fill="{TRAIT}" font-weight="600">{num[(x,y)]}</text>' if (x, y) in num else '')) for (x, y), l in GX.items())
def definitions(DEF, PX_, num, d): return ''.join(f'<p><b>{n}</b> {DEF[w]} <small>({len(w)} lettres)</small></p>' for n, w in sorted((num[(x, y)], w) for w, (x, y, q) in PX_.items() if q == d))
S = lambda t, h: f'<div><h3>{t}</h3><p>{h}</p></div>'
num_l = lambda l: ' · '.join(f'<b>{i}</b> {x}' for i, x in enumerate(l, 1))
APPLI = '''<h2>Vous le parlez un peu ? Écrivez-le.</h2><p><b>De Lëtzebuerger Clavier</b> est un clavier gratuit pour votre téléphone Android. Tapez « Schueb », il propose « Schueberfouer ». Vous préférez parler ? Dictez, il écrit.</p><p class="pt">Ce que vous tapez ne quitte jamais votre téléphone. Seule la dictée envoie votre voix, au service de l'Université du Luxembourg.</p><img src="../../docs/Screenshots/lux_supports_clavier.png" class="cap"><img src="../../docs/assets/qr-luxkeyb-site.png" class="qr">'''
OURS = "Éditeur : LuxKeyb asbl, RCS Luxembourg F16068. Mots, conjugaisons et une partie des phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public et CC0. "
RELU = '<b>Le luxembourgeois est en cours de relecture.</b>'
CSS = '''@font-face{font-family:SS;font-weight:400;src:url(../polices/source-sans-3-latin-400-normal.woff2)}@font-face{font-family:SS;font-weight:600;src:url(../polices/source-sans-3-latin-600-normal.woff2)}@font-face{font-family:SS;font-weight:700;src:url(../polices/source-sans-3-latin-700-normal.woff2)}
@font-face{font-family:Lora;src:url(../polices/lora-carnet.ttf)}
@page{size:210mm 297mm;margin:0}*{box-sizing:border-box}html,body{margin:0}body{font-family:SS;color:#1A1A1A;font-size:13.4pt;line-height:1.36;-webkit-print-color-adjust:exact}.page{position:relative;width:210mm;height:297mm;overflow:hidden;break-after:page;background:#fff}.page:last-child{break-after:auto}svg{display:block}text{font-family:SS}
.b{position:absolute}p{margin:0 0 2mm}h1,h2,h3{font-family:Lora,SS;color:#3E2910;margin:0;font-weight:700;line-height:1.08}h1{position:absolute;left:12mm;top:20mm;font-size:32pt}h1.st,.rub.st{position:static}h2{font-size:16pt;margin-bottom:2mm}h3{font-size:12pt}small{color:#6B6150}
.rub{position:absolute;left:12mm;top:12mm;font-weight:700;color:#C41627;font-size:12.5pt;border-top:.9mm solid #C41627;padding-top:.8mm}.chapo{position:absolute;left:12mm;top:41mm;width:186mm;font-size:16pt;color:#4A4234;line-height:1.3}.lb{color:#C41627;font-weight:700}.cr{color:#00739F;font-weight:400}
.clair,.jaune,.exo,.bleu{border-radius:3mm;padding:4mm 5mm}.clair{background:#F6EFE2}.jaune{background:#FFE59A}.bleu{background:#3E2910;color:#fff}.bleu h2{color:#fff}.exo{border:.5mm solid #7FB9D3}.pt{font-size:12pt}ul{margin:0;padding-left:4.5mm}li{margin-bottom:1.6mm}ol{margin:0 0 2mm;padding-left:6mm}


.bande{position:absolute;left:0;top:0;width:70mm;height:297mm;background:#FFE59A}_x .moien{font-family:Lora,SS;font-weight:700;font-size:50pt;line-height:1;color:#C41627;margin-bottom:4mm}.gd{font-size:14pt}.som{display:flex;gap:5mm;border-top:.3mm solid #B9C6D3;padding:2.4mm 0}.som>b{font-family:Lora,SS;font-size:21pt;color:#C41627;width:12mm;line-height:1.1}.som strong{display:block;font-size:14pt;color:#3E2910;line-height:1.15}
.six{display:grid;grid-template-columns:repeat(3,1fr);gap:4mm}.six div{background:#3E2910;color:#fff;border-radius:3mm;padding:4mm 5mm;display:flex;flex-direction:column;justify-content:center}.six b{font-family:Lora,SS;font-size:20pt;line-height:1.1}.six span{font-size:12.5pt}
.bul{position:absolute;background:#fff;border-radius:4mm;padding:2mm 4mm;font-weight:600;font-size:13pt;color:#C41627;line-height:1.2;max-width:84mm}.bul.g{border-bottom-left-radius:0}.bul.d{border-bottom-right-radius:0}.lig{display:flex;align-items:flex-end;gap:2mm;margin:0 0 4.4mm;font-size:13.4pt;min-height:8.4mm}.lig i{flex:1;border-bottom:.35mm solid #4A4234;min-width:11mm}.lig span{width:52mm}
.pans{display:grid;grid-template-columns:1fr 1fr;gap:5mm 6mm;align-content:start}.pan{position:relative}.pan .bul{top:3mm;max-width:70mm}.pan .bul.g{left:3mm}.pan .bul.d{right:3mm}.pan p{margin:2mm 0 0;font-size:12.5pt;line-height:1.25}.pan p b{color:#fff;background:#3E2910;border-radius:50%;display:inline-block;width:6mm;text-align:center;margin-right:1mm}.ph{font-family:Lora,SS;font-weight:700;font-size:25pt;color:#C41627;margin:0}.ph2{font-family:Lora,SS;font-weight:600;font-size:18pt;color:#C41627;margin:0 0 1mm}
.voc{border-collapse:collapse;width:100%}.voc td{border-top:.25mm solid #CDBF9F;padding:1.5mm 0}.voc td:first-child{color:#C41627;font-weight:700}
.lettres{display:flex;gap:2.4mm;align-items:center;margin:1.5mm 0 4mm}.lettres span{background:#3E2910;color:#fff;font-family:Lora,SS;font-weight:700;font-size:19pt;width:13mm;height:13mm;border-radius:2.4mm;text-align:center;line-height:12mm}.lettres em{font-style:normal;padding:0 1mm}.exs{display:grid;grid-template-columns:1fr 1fr;gap:4mm}.ex{border-left:1.6mm solid;padding:2mm 4mm;background:#F3F7FA}.ex p{font-size:16pt;margin:0 0 1mm}.ex.oui{border-color:#1E8E4E}.ex.non{border-color:#C41627}.ex b{color:#C41627}.ex span{color:#4A4234}.reg{display:grid;grid-template-columns:1fr 1fr;column-gap:7mm}.reg .lb{min-width:16mm}
.conj{border-collapse:collapse;width:100%;font-size:14.5pt}.conj th{background:#3E2910;color:#fff;font-family:Lora,SS;font-size:16pt;padding:2mm 4mm;text-align:left}.conj th span{display:block;font:400 11.5pt SS}.conj td{padding:2.3mm 4mm;border-bottom:.25mm solid #C9D6E2;font-weight:600}.conj td:first-child{color:#4A4234;font-weight:400}.trous{display:grid;grid-template-columns:1fr 1fr;gap:1mm 9mm}.trous .lig{flex-wrap:wrap;margin:0 0 2.6mm}.trous small{width:100%;font-size:10.5pt;line-height:1}
.nbs{display:grid;grid-template-columns:repeat(5,1fr);gap:2.6mm}.nbs div{background:#F3F7FA;border-radius:2.4mm;padding:1.4mm 3mm;display:flex;flex-direction:column;justify-content:center}.nbs .dz{background:#FFE59A}.nbs b{font-family:Lora,SS;font-size:18pt;color:#3E2910;line-height:1}.nbs span{color:#C41627;font-weight:700;font-size:13pt}.prix{display:grid;grid-template-columns:repeat(3,1fr);gap:5mm;text-align:center}.prix>div{position:relative;background:#F6EFE2;border-radius:3mm;padding:5mm 2mm;font-size:12.5pt}.prix svg{margin-bottom:4mm!important}.px{position:absolute;right:3mm;top:3mm;background:#C41627;color:#fff;font-family:Lora,SS;font-weight:700;border-radius:2mm;padding:.4mm 2.4mm}
.fc{border:.3mm dashed #7C93AB;text-align:center}.fc b{font-family:Lora,SS;font-weight:700;font-size:21pt;color:#3E2910}.fc.dos{background:#F6EFE2;display:flex;flex-direction:column;justify-content:center;padding:4mm}.fc.dos b{font-size:18pt;margin-bottom:3mm;line-height:1.1}.fc.dos p{color:#C41627;font-weight:600;font-size:13pt;margin:0}
.hrs{display:flex;justify-content:space-between;text-align:center}.hrs>div{flex:1}.hrs.q .lig{margin:2mm 3mm 0}.jours{display:grid;grid-template-columns:repeat(7,1fr);gap:2mm;text-align:center}.jours div{background:#3E2910;color:#fff;border-radius:2.4mm;display:flex;flex-direction:column;justify-content:center}.jours .we{background:#C41627}.jours b{font-size:11pt}.jours span{font-size:11pt}
.lect p{font-size:18pt;line-height:1.42;margin-bottom:4.4mm}.vf{width:100%;border-collapse:collapse;font-size:13pt}.vf td,.vf th{border-top:.25mm solid #C9D6E2;padding:1.2mm;text-align:center}.vf tr:first-child th{border:0;color:#4A4234;font-size:11.5pt;padding:0}.vf td:first-child{text-align:left}.vf i{display:inline-block;width:5.4mm;height:5.4mm;border:.45mm solid #3E2910;border-radius:1mm;vertical-align:middle}
.df p{margin-bottom:1.8mm;line-height:1.2}.df p b{color:#C41627}.cx{display:flex;align-items:center}.plats>div{display:flex;gap:5mm;margin-bottom:5mm}.plats span{width:6mm;border-radius:2mm;flex:none}.plats .lb{font-family:Lora,SS;font-size:17pt;line-height:1.1;display:block}.plats em{font-style:normal;font-weight:600;color:#3E2910}.plats p{margin:0}
.sols{font-size:12.4pt;line-height:1.3}.sols div{margin-bottom:2mm}.bleu{padding-right:88mm}.cap{position:absolute;right:42mm;top:6mm;width:42mm;border-radius:2mm}.qr{position:absolute;right:6mm;top:6mm;width:32mm;border-radius:2mm}.ours{font-size:8.6pt;line-height:1.3;color:#44566B}
.sms{display:flex;flex-direction:column;gap:2.6mm;background:#DDF1FA;border-radius:4mm;padding:5mm}.sms p{margin:0;max-width:128mm;padding:2mm 4mm;border-radius:4mm;font-weight:600;font-size:14.5pt;line-height:1.2}.sms .g{background:#fff;color:#C41627;align-self:flex-start;border-bottom-left-radius:0}.sms .d{background:#3E2910;color:#fff;align-self:flex-end;border-bottom-right-radius:0}.sms small{display:block;font-weight:400;font-size:11.5pt}.sms .d small{color:#D5E4F2}
.ptc{width:100%;border-collapse:collapse}.ptc td{padding:1.7mm 0;border-top:.25mm solid #C9D6E2}.ptc td:nth-child(2){color:#C41627;font-weight:700}.ptc td:last-child{color:#6B6150;text-align:right;font-size:11.5pt}.met{display:grid;grid-template-columns:repeat(3,1fr);gap:4mm;text-align:center}.met div{background:#DDF1FA;border-radius:3mm;padding:2mm}.met b{color:#C41627;font-size:14.5pt;display:block}.sem{display:grid;grid-template-columns:repeat(5,1fr);gap:3mm;text-align:center;margin-bottom:4mm}.sem b{color:#3E2910;font-size:12.5pt;display:block}.sem span{font-family:Lora,SS;font-weight:700;font-size:16pt;color:#C41627}.vb{background:#FFE59A;border-radius:1.4mm;padding:0 1.4mm;color:#C41627}
.carte{position:absolute;overflow:hidden}
.page{background:#EDF6E2;--hi:#E3B475;--mi:#B07C3C;--lo:#68441A;--tr:#3E2910}.page.or_{--hi:#FFF0BC;--mi:#E0B74E;--lo:#8E6216;--tr:#4A3208}.page.argent{--hi:#F2F6F9;--mi:#B9C4CE;--lo:#6E7C88;--tr:#3D474F}
.t1{background:#EDF6E2}.t2{background:#FBE9E6}.t3{background:#E4F2F6}.t4{background:#F3E9F6}

.tetec{position:absolute;background:linear-gradient(#FBF1D8,#F0E1BB 55%,#DCC69B);border:.7mm solid var(--lo);outline:.3mm solid var(--tr);border-radius:1.4mm}.tetec{left:10mm;right:10mm;top:11mm;height:17.4mm;display:flex;align-items:center;justify-content:center}.tetec h1{position:static;font-size:27pt;color:#2B1C0A;white-space:nowrap;line-height:1}
.rv{position:absolute;width:2.2mm;height:2.2mm;border-radius:50%;background:radial-gradient(circle at 35% 30%,#fff,var(--mi) 55%,var(--lo));border:.15mm solid var(--tr)}.rv.a{left:1.5mm;top:1.5mm}.rv.c{right:1.5mm;top:1.5mm}.rv.e{left:1.5mm;bottom:1.5mm}.rv.g{right:1.5mm;bottom:1.5mm}
.rub,.rub.st{position:absolute;left:0;right:0;top:25.6mm;margin:auto;width:fit-content;border:.5mm solid var(--tr);border-radius:5mm;background:linear-gradient(var(--hi),var(--mi));color:#2B1C0A;padding:.5mm 6mm;font-size:11.5pt;z-index:2}.chapo{top:38mm;left:14mm;width:182mm;text-align:center;font-size:15pt}
.clair,.jaune,.exo,.bleu,.sms,.pli{border:.7mm solid var(--mi);outline:.25mm solid var(--tr);border-radius:2.6mm;padding:6.4mm 5mm 3mm;background:#FFFDF5}.jaune{background:#FFF1C4}.exo{background:#fff}.b>h2:first-child{position:absolute;left:50%;top:0;transform:translate(-50%,-56%);white-space:nowrap;font-family:SS;font-weight:700;font-size:12.6pt;color:#2B1C0A;background:linear-gradient(var(--hi),var(--mi));border:.45mm solid var(--tr);border-radius:5mm;padding:.9mm 5mm 1.1mm;margin:0}
.exo>h2:first-child{background:linear-gradient(#8FD08C,#3F9A4C);color:#0F2A12;border-color:#1F4F28}.exo>h2 .cr,.exo>h2 .lb{color:#0F2A12}.jaune>h2:first-child{background:linear-gradient(#FFF0BC,#E0B74E);border-color:#4A3208}
.bleu{padding-right:88mm;background:radial-gradient(circle at 40% 40%,#22356F,#0B1333);border-color:#E0B74E;color:#F6EFDD}

.fen{overflow:hidden;border:1mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:2.4mm;background:#CFE8F4}



.moien{position:static!important;font-family:Lora;font-weight:700;font-size:44pt;line-height:1;color:#C41627;margin-bottom:4mm}.som{border-color:#C9B48A;padding:2.1mm 0}.som:first-of-type{border:0}
.six div{background:linear-gradient(#FBF1D8,#F0E1BB 55%,#DCC69B);border:.6mm solid var(--lo);outline:.25mm solid var(--tr);border-radius:1.4mm;color:#4A4234;position:relative;text-align:center}.six b{color:#2B1C0A}
.bul{border:.4mm solid #8A5E34;z-index:2}.pan .pbox{position:relative;height:86mm;overflow:hidden;border:.9mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:2.4mm}.pan p b,.sols b.n{background:#3E2910}
.lettres span{background:linear-gradient(#FBF1D8,#DCC69B);color:#2B1C0A;border:.5mm solid var(--lo);line-height:11.6mm}.ex{background:#FFFDF5;border:.3mm solid #D9C9A5;border-left:1.6mm solid}.conj{background:#FFFDF5}.conj th{background:linear-gradient(var(--hi),var(--mi));color:#2B1C0A}.conj td{border-color:#E2D3AE}.nbs div{background:#FFFDF5;border:.3mm solid #D9C9A5}.nbs .dz{background:#FFE59A}.prix>div{background:#FFFDF5;border:.6mm solid var(--mi)}
.fc{border:.3mm dashed #6B6150;background:#fff}.fc.rec{padding:0}.mc{position:absolute;left:3.4mm;right:3.4mm;top:3.4mm;height:39mm;overflow:hidden;border:.8mm solid var(--mi);outline:.25mm solid var(--tr);border-radius:2mm}.mp{position:absolute;left:2.4mm;right:2.4mm;top:38.6mm;height:11.4mm;display:flex;align-items:center;justify-content:center;font-family:Lora,SS;font-size:18pt;color:#2B1C0A;background:linear-gradient(#FBF1D8,#F0E1BB 55%,#DCC69B);border:.5mm solid var(--lo);outline:.2mm solid var(--tr);border-radius:1mm}.mp .rv{width:1.5mm;height:1.5mm;margin:-.5mm}.mn{position:absolute;left:0;right:0;bottom:3.6mm;margin:auto;width:fit-content;font-size:10.5pt;font-weight:700;background:linear-gradient(var(--hi),var(--mi));border:.35mm solid var(--tr);border-radius:4mm;padding:.3mm 4mm;color:#2B1C0A}.fc.dos{background:#FFFDF5}.fc.dos b{font-size:17pt}
.jours div{background:linear-gradient(#FBF1D8,#DCC69B);color:#4A4234;border:.5mm solid var(--lo);border-radius:1.4mm}.jours b{color:#2B1C0A}.jours .we{background:linear-gradient(#E94A56,#B51526);color:#fff}.jours .we b{color:#fff}.voc td{border-color:#E2D3AE}.voc tr:first-child td{border-top:0}
.sms .g{border:.3mm solid #D9C9A5}.sms .d{background:#22356F}.met div{background:#FFFDF5;border:.6mm solid var(--mi)}.vb{background:#FFE59A}.ours{font-size:8.4pt}
.bande{left:5mm;top:5mm;width:65mm;height:287mm;background:#FFF1C4}.rub.seul{top:12mm}.met svg{height:20.6mm!important}'''
CSS += '''
.page{background:#FFFDF7}.papier{fill:var(--fond,#FFFDF7)}.t2{background:#FFFDF7}.t1,.t3,.t4{background:#FFFDF7}
.t1{--ton:#E8F3DB}.t2{--ton:#FBE7E4}.t3{--ton:#E0F0F6}.t4{--ton:#EFE6F5}
.bd{position:absolute;left:0;right:0;top:0;overflow:hidden}.dech{position:absolute;left:0;bottom:-.3mm;width:100%}
.tetec{left:12mm;right:auto;width:fit-content;top:16.5mm;height:18mm;padding:0 11mm;background:linear-gradient(#FBF1D8,#F0E1BB 55%,#DCC69B);border:.8mm solid var(--lo);outline:.3mm solid var(--tr);border-radius:1.6mm;box-shadow:.9mm 1.4mm 0 rgba(30,18,4,.35)}.tetec h1{position:static;font-size:28pt;color:#2B1C0A;white-space:nowrap;line-height:1;text-shadow:0 .35mm 0 #FFFBEF}
.argent .tetec{background:linear-gradient(#FAFCFD,#D3DCE4 60%,#AEBBC7)}.or_ .tetec{background:linear-gradient(#FFF3C9,#EBC766 60%,#D0A03C)}
.rub{left:17mm;right:auto;margin:0;top:9mm;font-size:12pt;padding:.6mm 6mm;box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.55),.4mm .8mm 0 rgba(30,18,4,.35)}
.rub.seul{top:11mm;left:12mm}.chapo{left:12mm;top:40mm;width:186mm;height:18mm;display:flex;align-items:center;text-align:left}.chapo p{margin:0;font-size:16pt;color:#3B3226;line-height:1.25}
.clair,.jaune,.exo{display:flex;flex-direction:column;justify-content:center;border:0;outline:0;box-shadow:none;border-radius:3.4mm}.clair{background:var(--ton)}
.jaune{background:linear-gradient(#FFF3CB,#FBE2A0);border:.5mm solid #D9A93F}.exo{background:#fff;border:.9mm solid var(--mi);outline:.3mm solid var(--tr);box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.2)}
.b>h2:first-child{left:5mm;transform:translate(0,-56%);box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.5),.3mm .6mm 0 rgba(40,26,8,.28)}
.fen,.pan .pbox{border:1mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:3mm;box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.25)}
.colonne{position:absolute;left:0;top:0;width:70mm;height:297mm;overflow:hidden}.colonne .dech{bottom:auto;left:auto;right:-149mm;top:145mm;width:300mm;transform:rotate(-90deg)}
.som{border-color:#D9C08D}.som>b{display:flex;align-items:center;justify-content:center;flex:none;width:11mm;height:11mm;font-size:15pt;color:#fff;position:relative}.som>b img{position:absolute;inset:0;width:100%;height:100%}.som>b span{position:relative;text-shadow:0 .3mm 0 rgba(0,0,0,.5)}.som strong{font-size:14.5pt}
.nbs div{background:var(--ton);border:0}.nbs .dz{background:linear-gradient(#FFF0B8,#F6CF66);box-shadow:.5mm .8mm 0 rgba(40,26,8,.2)}.nbs span{color:#A81222}
.jours div,.lettres span{box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.55),.5mm .8mm 0 rgba(40,26,8,.25)}
.met div{padding:0;overflow:hidden;border:.7mm solid var(--mi);outline:.25mm solid var(--tr);border-radius:3mm;background:#fff;box-shadow:.6mm .9mm 0 rgba(40,26,8,.22)}.met svg{width:100%!important;height:25mm!important;margin:0 0 1.2mm!important}.met b{line-height:1.15}
.ex{border:0;border-left:1.8mm solid;border-radius:0 2.4mm 2.4mm 0;background:var(--ton)}.conj th{color:#2B1C0A}
.sms{border:0;outline:0;background:var(--ton);border-radius:3.4mm;padding:5mm}
.mc{border-width:1mm}.mp{box-shadow:.4mm .7mm 0 rgba(40,26,8,.3)}.fc.rec{background:linear-gradient(#FFFDF5,#F1E4C6)}.argent .fc.rec{background:linear-gradient(#F4FAFE,#CFE3F0)}.fc.dos{background:#FFFDF5;padding-bottom:18mm}.fc.dos img{position:absolute;left:0;right:0;margin:auto;bottom:4.5mm;width:13mm}.hrs .lb{font-size:10.4pt}.ex{display:flex;flex-direction:column;justify-content:center}
.nuit{position:absolute;left:0;top:150mm;width:210mm;height:147mm}.bleu{background:none;border:0;outline:0;padding:0 84mm 0 0;color:#F6EFDD}.bleu>h2:first-child{position:static!important;transform:none!important;background:none!important;border:0!important;box-shadow:none!important;padding:0!important;font-family:Lora,SS!important;font-size:21pt!important;color:#FFF0BC!important;margin:0 0 3mm!important}.bleu>h2:first-child{white-space:normal!important}.bleu p{font-size:13.4pt}.cap{right:38mm;top:1mm;width:42mm}.qr{right:0;top:1mm;width:33mm}.dos16 .ours{color:#E3DAC6}.dos16 .clair{background:#FFFCF2}
.folio{position:absolute;bottom:4.2mm;height:12mm;display:flex;align-items:center;gap:2.4mm;font-size:10pt;font-weight:600;color:#5A4B33}.folio span{position:relative;width:11.6mm;height:12mm;display:flex;align-items:center;justify-content:center;color:#fff;font-family:Lora,SS;font-weight:700;font-size:13pt;text-shadow:0 .3mm 0 rgba(0,0,0,.6)}.folio img{position:absolute;inset:0;width:100%;height:100%}.folio b{position:relative;margin-top:-.4mm}.folio.g{left:11mm}.folio.d{right:11mm;flex-direction:row-reverse}
.journal text{font-family:Lora}.usous{position:absolute;left:0;right:0;top:48.5mm;margin:auto;width:fit-content;background:linear-gradient(var(--hi),var(--mi));border:.6mm solid var(--tr);border-radius:8mm;padding:1.2mm 8mm;font-weight:700;font-size:15.5pt;color:#2B1C0A;box-shadow:inset 0 0 0 .35mm rgba(255,255,255,.55),.6mm 1mm 0 rgba(30,18,4,.35)}
.ugem{position:absolute;right:11mm;top:64mm;width:40mm;height:40mm;display:flex;align-items:center;justify-content:center}.ugem b{position:relative;font-family:Lora,SS;font-size:46pt;color:#fff;line-height:1;text-shadow:0 .7mm 0 rgba(0,0,0,.45);margin-top:-2mm}
.utitre,.uacc p{background:linear-gradient(#FBF1D8,#F0E1BB 55%,#DCC69B);border:1mm solid var(--lo);outline:.35mm solid var(--tr);border-radius:2mm;box-shadow:1.1mm 1.7mm 0 rgba(30,18,4,.4)}.utitre{position:absolute;left:12mm;top:213mm;padding:4mm 13mm 5mm}.utitre h1{position:static;font-size:47pt;line-height:1;color:#C41627;white-space:nowrap}
.argent .utitre,.argent .uacc p{background:linear-gradient(#FAFCFD,#D9E1E8 60%,#B9C5D0)}.or_ .utitre,.or_ .uacc p{background:linear-gradient(#FFF6D8,#F3D98C 60%,#DDB352)}
.uacc{position:absolute;left:12mm;right:12mm;top:246mm;display:grid;grid-template-columns:1fr 1fr 1fr;gap:5mm}.uacc p{position:relative;margin:0;padding:4mm 6mm;font-size:13.5pt;line-height:1.2;color:#2B1C0A;height:27mm;display:flex;flex-direction:column;justify-content:center}.uacc b{font-family:Lora,SS;font-size:15.5pt;line-height:1.1;margin-bottom:1mm}.uacc .rv{width:1.8mm;height:1.8mm;margin:-.3mm}
.ubas{position:absolute;left:0;right:0;bottom:0;background:#2B1C0A;color:#FBF1D8;font-weight:600;font-size:11.5pt;padding:1.4mm 12mm 1.8mm;display:flex;justify-content:space-between}.orne{position:absolute;inset:0;width:100%;height:100%}
.sols.clair{display:block;padding:4mm 4.4mm}
.six div,.nbs div,.jours div,.lettres span{box-shadow:inset 0 0 0 .3mm rgba(255,255,255,.55),.5mm .8mm 0 rgba(40,26,8,.25)}.nbs div{background:linear-gradient(#FFFCF2,#F0EADA);border:.5mm solid var(--mi)}.nbs .dz{background:linear-gradient(#FFF0B8,#F6CF66)}.nbs span{color:#A81222}
.prix>div,.met div{border:.8mm solid var(--mi);outline:.3mm solid var(--tr);border-radius:3.4mm;box-shadow:.6mm .9mm 0 rgba(40,26,8,.22);background:linear-gradient(#FFFCF2,#F0EADA)}.met div{padding:0;overflow:hidden}.met svg{width:100%!important;height:25mm!important;margin:0 0 1.2mm!important;border-bottom:.6mm solid var(--mi)}.met b{line-height:1.15}
.conj{border:.8mm solid var(--mi);outline:.3mm solid var(--tr);box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.22)}.ex{border-radius:2.4mm;box-shadow:.6mm .9mm 0 rgba(40,26,8,.2)}
.cx{background:radial-gradient(circle at 50% 45%,#22356F,#0B1333);border:1.2mm solid var(--mi);outline:.35mm solid var(--tr);border-radius:4.4mm;box-shadow:.7mm 1.1mm 0 rgba(40,26,8,.25)}
.serie{position:absolute;top:288.9mm;height:6.5mm;width:71mm;left:13mm;text-align:center;font-weight:700;font-size:9.4pt;line-height:6.2mm;color:#2B1C0A}.serie.d{left:126mm}'''
CSS += CSS_CARTE + '.lecture{font-size:12.6pt}.gour{display:grid;grid-template-columns:repeat(5,1fr);gap:3mm;text-align:center}.gour b{display:block;font-size:11.4pt;line-height:1.15}.gour span{font-size:10.6pt;line-height:1.15;display:block;margin-top:.8mm}.betes>div{display:flex;align-items:center;justify-content:center;gap:1.6mm;text-align:left}.betes p{margin:0}.duo2{display:grid;grid-template-columns:1fr 1fr;gap:0 8mm}'
def regles(*debuts):
    """Les règles de style du cadre et de la plaque, pour le numéro enfants."""
    return ''.join(r for r in re.findall(r'[^{}]+\{[^{}]*\}', CSS) if r.strip().startswith(debuts))
def folio(i, serie, geste):
    return f'<div class="folio {"d" if i % 2 or i == 2 else "g"}"><span>{orne("medaillon", "")}<b>{i}</b></span>{serie}' + (f' · {geste}' if geste else '') + '</div>'
def ecrire(ici, pages, titre, suite, metal='bronze'):
    """[suite] : pour chaque page, le paysage de son bandeau et ce qu'on y fait."""
    corps = ''
    for i, (p, (lieu, geste)) in enumerate(zip(pages, suite), 1):
        extra = {1: ' couv', 16: ' dos16'}.get(i, '')
        corps += f'<section class="page{extra} {metal} t{(i // 2) % 4 + 1}">' + p.replace('@D@', lieu) + (folio(i, titre.replace(', ', ' · '), geste) if 1 < i < 16 else '') + '</section>'
    corps = re.sub(r' ([?!:;»€])', '\u00a0\\1', corps).replace('« ', '«\u00a0').replace('@M@', metal)
    assert len(pages) == len(suite) == 16 and '@' not in corps and '—' not in corps and '–' not in corps
    (ici / 'index.html').write_text(f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>{titre}</title><style>{CSS}</style></head><body>{corps}</body></html>')
    print('16 pages')
