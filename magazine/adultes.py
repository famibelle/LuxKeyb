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
def rub(r, t, chapo=''):
    return f'<div class="rub">{r}</div><h1>{t}</h1>' + (f'<p class="chapo">{chapo}</p>' if chapo else '')

# ---------- dessin ----------
def perso(x, y, k, peau, chev, haut, long=False, inv=False, bras=False):
    o = f'<g transform="translate({x} {y}) scale({-k if inv else k} {k})">'
    if long: o += f'<path d="M-11-34Q-13-52 0-53Q13-52 11-34L12-18H-12Z" fill="{chev}"/>'
    o += f'<path d="M-19 20V-4Q-19-17-6-18H6Q19-17 19-4V20Z" fill="{haut}"/><path d="M-4-26H4V-17Q0-13-4-17Z" fill="{peau}"/>'
    if bras: o += f'<path d="M15-6L31-1L30 6L13 4Z" fill="{haut}"/><circle cx="33" cy="2.6" r="4" fill="{peau}"/>'
    o += f'<ellipse cy="-35" rx="9.6" ry="11.4" fill="{peau}"/>'
    o += (f'<path d="M-10-34Q-12-50 0-50Q12-50 10-34Q8-43 1-44Q-7-43-10-34Z" fill="{chev}"/>' if long else f'<path d="M-10-36Q-12-50 1-50Q13-49 10-36Q8-42 3-43Q-5-41-10-36Z" fill="{chev}"/>')
    return o + f'<circle cx="1" cy="-35" r="1.1" fill="{ENCRE}"/><circle cx="6.6" cy="-35" r="1.1" fill="{ENCRE}"/><path d="M1.5-29.6Q4.4-27.4 7-29.8" stroke="{ENCRE}" stroke-width="1" fill="none" stroke-linecap="round"/></g>'
LEA = dict(peau='#E9B48E', chev='#5A2E1A', haut=ROUGE, long=True)
VEND = dict(peau='#C98A5E', chev='#1E1A1A', haut='#fff')
TOM = dict(peau='#F1C9A5', chev='#C98B2E', haut=NUIT)
def pp(P, x, y, k=1, **q): return perso(x, y, k, **{**P, **q})
def ville(y, c, graine, w=210, bas=80):
    r = random.Random(graine); o = ''; x = -4
    while x < w:
        l = r.uniform(12, 20); h = r.uniform(20, 42)
        o += f'<path d="M{x:.1f} {y+bas}V{y-h:.1f}L{x+l/2:.1f} {y-h-r.uniform(5,11):.1f}L{x+l:.1f} {y-h:.1f}V{y+bas}Z" fill="{c}"/>'
        o += ''.join(f'<rect x="{x+l*(.2+.4*a):.1f}" y="{y-h+4+b*8:.1f}" width="2.6" height="4" fill="#fff" opacity=".5"/>' for a in range(2) for b in range(3))
        x += l
    return o
def fleches(x, y, c, k=1): return ''.join(f'<path d="M{x+d*k} {y}V{y-52*k}L{x+(d+3.5)*k} {y-82*k}L{x+(d+7)*k} {y-52*k}V{y}Z" fill="{c}"/>' for d in (0, 12, 24))
def pont(y, c, w=210):
    a = f'M0 {y}H{w}V{y+9}H0Z'
    o = f'<path d="{a}" fill="{c}"/><path fill-rule="evenodd" fill="{c}" d="M0 {y+8}H{w}V{y+75}H0ZM47 {y+76}V{y+62}A58 50 0 0 1 163 {y+62}V{y+76}ZM8 {y+76}V{y+32}A11 13 0 0 1 30 {y+32}V{y+76}ZM180 {y+76}V{y+32}A11 13 0 0 1 202 {y+32}V{y+76}Z"/>'
    return o + f'<path d="M0 {y+.6}H{w}" stroke="#fff" stroke-width="1.2"/>'
def tram(x, y, k=1):
    f = ''.join(f'<rect x="{6+i*13.4}" y="-18" width="11" height="9" rx="1.4" fill="#CFEFFB"/>' for i in range(6))
    return f'<g transform="translate({x} {y}) scale({k})"><path d="M0-3V-16Q1-23 9-23H81Q89-23 90-16V-3Z" fill="#fff" stroke="#fff" stroke-width="2.4"/><path d="M0-3V-16Q1-23 9-23H81Q89-23 90-16V-3Z" fill="{ROUGE}"/>{f}<path d="M0-6H90" stroke="#fff" stroke-width="1.2"/><path d="M30-23V-3M60-23V-3" stroke="{CORAIL}" stroke-width="1"/><path d="M40-23L45-29L50-23" fill="none" stroke="{NUIT}" stroke-width="1"/>' + ''.join(f'<circle cx="{c}" cy="-2" r="2.4" fill="{NUIT}"/>' for c in (12, 22, 68, 78)) + '</g>'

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
    return ''.join(f'<rect x="{x*10}" y="{y*10}" width="10" height="10" fill="#fff" stroke="{NUIT}" stroke-width=".5"/>' + (f'<text x="{x*10+5}" y="{y*10+7.4}" text-anchor="middle" font-size="6.6" font-weight="600" fill="{CORAIL}">{l}</text>' if sol else (f'<text x="{x*10+1}" y="{y*10+3.3}" font-size="2.9" fill="{NUIT}" font-weight="600">{num[(x,y)]}</text>' if (x, y) in num else '')) for (x, y), l in GX.items())
def definitions(DEF, PX_, num, d): return ''.join(f'<p><b>{n}</b> {DEF[w]} <small>({len(w)} lettres)</small></p>' for n, w in sorted((num[(x, y)], w) for w, (x, y, q) in PX_.items() if q == d))
S = lambda t, h: f'<div><h3>{t}</h3><p>{h}</p></div>'
num_l = lambda l: ' · '.join(f'<b>{i}</b> {x}' for i, x in enumerate(l, 1))
APPLI = '''<h2>Vous le parlez un peu ? Écrivez-le.</h2><p><b>De Lëtzebuerger Clavier</b> est un clavier gratuit pour votre téléphone Android. Tapez « Schueb », il propose « Schueberfouer ». Vous préférez parler ? Dictez, il écrit.</p><p class="pt">Ce que vous tapez ne quitte jamais votre téléphone. Seule la dictée envoie votre voix, au service de l'Université du Luxembourg.</p><img src="../../docs/Screenshots/lux_supports_clavier.png" class="cap"><img src="../../docs/assets/qr-luxkeyb-site.png" class="qr">'''
OURS = "Éditeur : LuxKeyb asbl, RCS Luxembourg F16068. Mots, conjugaisons et une partie des phrases : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public et CC0. "
RELU = '<b>Le luxembourgeois est en cours de relecture.</b>'
CSS = '''@font-face{font-family:SS;font-weight:400;src:url(../polices/source-sans-3-latin-400-normal.woff2)}@font-face{font-family:SS;font-weight:600;src:url(../polices/source-sans-3-latin-600-normal.woff2)}@font-face{font-family:SS;font-weight:700;src:url(../polices/source-sans-3-latin-700-normal.woff2)}
@page{size:210mm 297mm;margin:0}*{box-sizing:border-box}html,body{margin:0}body{font-family:SS;color:#1A1A1A;font-size:13.4pt;line-height:1.36;-webkit-print-color-adjust:exact}.page{position:relative;width:210mm;height:297mm;overflow:hidden;break-after:page;background:#fff}.page:last-child{break-after:auto}svg{display:block}text{font-family:SS}
.b{position:absolute}p{margin:0 0 2mm}h1,h2,h3{font-family:Fredoka;color:#003876;margin:0;font-weight:700;line-height:1.08}h1{position:absolute;left:12mm;top:20mm;font-size:32pt}h1.st,.rub.st{position:static}h2{font-size:16pt;margin-bottom:2mm}h3{font-size:12pt}small{color:#4A5B6E}
.rub{position:absolute;left:12mm;top:12mm;font-weight:700;color:#C41627;font-size:12.5pt;border-top:.9mm solid #C41627;padding-top:.8mm}.chapo{position:absolute;left:12mm;top:41mm;width:186mm;font-size:16pt;color:#33475C;line-height:1.3}.lb{color:#C41627;font-weight:700}.cr{color:#00739F;font-weight:400}
.clair,.jaune,.exo,.bleu{border-radius:3mm;padding:4mm 5mm}.clair{background:#F6EFE2}.jaune{background:#FFE59A}.bleu{background:#003876;color:#fff}.bleu h2{color:#fff}.exo{border:.5mm solid #7FB9D3}.pt{font-size:12pt}ul{margin:0;padding-left:4.5mm}li{margin-bottom:1.6mm}ol{margin:0 0 2mm;padding-left:6mm}
.ctitre{position:absolute;left:12mm;top:11mm;font-family:Fredoka;font-weight:700;font-size:81pt;line-height:1;color:#003876}.csous{position:absolute;left:14mm;top:43mm;font-weight:700;font-size:18pt;color:#003876}.cniv{position:absolute;right:12mm;top:41mm;background:#C41627;color:#fff;border-radius:3mm;padding:1mm 4mm;display:flex;gap:2.4mm;align-items:center;font-size:14pt;font-weight:600}.cniv b{font-family:Fredoka;font-size:21pt}.cgros{position:absolute;left:14mm;top:62mm;font-family:Fredoka;font-weight:700;font-size:45pt;line-height:1.02;color:#C41627}
.cacc{position:absolute;right:12mm;width:78mm;background:#fff;border-radius:3mm;padding:1.4mm 4mm;font-size:12.5pt;line-height:1.15}.cacc b{display:block;color:#003876;font-size:14pt}
.bande{position:absolute;left:0;top:0;width:70mm;height:297mm;background:#FFE59A}.bande+.b .moien{font-family:Fredoka;font-weight:700;font-size:50pt;line-height:1;color:#C41627;margin-bottom:4mm}.gd{font-size:14pt}.som{display:flex;gap:5mm;border-top:.3mm solid #B9C6D3;padding:2.4mm 0}.som>b{font-family:Fredoka;font-size:21pt;color:#C41627;width:12mm;line-height:1.1}.som strong{display:block;font-size:14pt;color:#003876;line-height:1.15}
.six{display:grid;grid-template-columns:repeat(3,1fr);gap:4mm}.six div{background:#003876;color:#fff;border-radius:3mm;padding:4mm 5mm;display:flex;flex-direction:column;justify-content:center}.six b{font-family:Fredoka;font-size:20pt;line-height:1.1}.six span{font-size:12.5pt}
.bul{position:absolute;background:#fff;border-radius:4mm;padding:2mm 4mm;font-weight:600;font-size:13pt;color:#C41627;line-height:1.2;max-width:84mm}.bul.g{border-bottom-left-radius:0}.bul.d{border-bottom-right-radius:0}.lig{display:flex;align-items:flex-end;gap:2mm;margin:0 0 4.4mm;font-size:13.4pt;min-height:8.4mm}.lig i{flex:1;border-bottom:.35mm solid #33475C;min-width:11mm}.lig span{width:52mm}
.pans{display:grid;grid-template-columns:1fr 1fr;gap:5mm 6mm;align-content:start}.pan{position:relative}.pan .bul{top:3mm;max-width:70mm}.pan .bul.g{left:3mm}.pan .bul.d{right:3mm}.pan p{margin:2mm 0 0;font-size:12.5pt;line-height:1.25}.pan p b{color:#fff;background:#003876;border-radius:50%;display:inline-block;width:6mm;text-align:center;margin-right:1mm}.ph{font-family:Fredoka;font-weight:700;font-size:25pt;color:#C41627;margin:0}.ph2{font-family:Fredoka;font-weight:600;font-size:18pt;color:#C41627;margin:0 0 1mm}
.voc{border-collapse:collapse;width:100%}.voc td{border-top:.25mm solid #CDBF9F;padding:1.5mm 0}.voc td:first-child{color:#C41627;font-weight:700}
.lettres{display:flex;gap:2.4mm;align-items:center;margin:1.5mm 0 4mm}.lettres span{background:#003876;color:#fff;font-family:Fredoka;font-weight:700;font-size:19pt;width:13mm;height:13mm;border-radius:2.4mm;text-align:center;line-height:12mm}.lettres em{font-style:normal;padding:0 1mm}.exs{display:grid;grid-template-columns:1fr 1fr;gap:4mm}.ex{border-left:1.6mm solid;padding:2mm 4mm;background:#F3F7FA}.ex p{font-size:16pt;margin:0 0 1mm}.ex.oui{border-color:#1E8E4E}.ex.non{border-color:#C41627}.ex b{color:#C41627}.ex span{color:#33475C}.reg{display:grid;grid-template-columns:1fr 1fr;column-gap:7mm}.reg .lb{min-width:16mm}
.conj{border-collapse:collapse;width:100%;font-size:14.5pt}.conj th{background:#003876;color:#fff;font-family:Fredoka;font-size:16pt;padding:2mm 4mm;text-align:left}.conj th span{display:block;font:400 11.5pt SS}.conj td{padding:2.3mm 4mm;border-bottom:.25mm solid #C9D6E2;font-weight:600}.conj td:first-child{color:#33475C;font-weight:400}.trous{display:grid;grid-template-columns:1fr 1fr;gap:1mm 9mm}.trous .lig{flex-wrap:wrap;margin:0 0 2.6mm}.trous small{width:100%;font-size:10.5pt;line-height:1}
.nbs{display:grid;grid-template-columns:repeat(5,1fr);gap:2.6mm}.nbs div{background:#F3F7FA;border-radius:2.4mm;padding:1.4mm 3mm;display:flex;flex-direction:column;justify-content:center}.nbs .dz{background:#FFE59A}.nbs b{font-family:Fredoka;font-size:18pt;color:#003876;line-height:1}.nbs span{color:#C41627;font-weight:700;font-size:13pt}.prix{display:grid;grid-template-columns:repeat(3,1fr);gap:5mm;text-align:center}.prix>div{position:relative;background:#F6EFE2;border-radius:3mm;padding:5mm 2mm;font-size:12.5pt}.prix svg{margin-bottom:4mm!important}.px{position:absolute;right:3mm;top:3mm;background:#C41627;color:#fff;font-family:Fredoka;font-weight:700;border-radius:2mm;padding:.4mm 2.4mm}
.fc{border:.3mm dashed #7C93AB;text-align:center}.fc b{font-family:Fredoka;font-weight:700;font-size:21pt;color:#003876}.fc.dos{background:#F6EFE2;display:flex;flex-direction:column;justify-content:center;padding:4mm}.fc.dos b{font-size:18pt;margin-bottom:3mm;line-height:1.1}.fc.dos p{color:#C41627;font-weight:600;font-size:13pt;margin:0}
.hrs{display:flex;justify-content:space-between;text-align:center}.hrs>div{flex:1}.hrs.q .lig{margin:2mm 3mm 0}.jours{display:grid;grid-template-columns:repeat(7,1fr);gap:2mm;text-align:center}.jours div{background:#003876;color:#fff;border-radius:2.4mm;display:flex;flex-direction:column;justify-content:center}.jours .we{background:#C41627}.jours b{font-size:11pt}.jours span{font-size:11pt}
.lect p{font-size:18pt;line-height:1.42;margin-bottom:4.4mm}.vf{width:100%;border-collapse:collapse;font-size:13pt}.vf td,.vf th{border-top:.25mm solid #C9D6E2;padding:1.2mm;text-align:center}.vf tr:first-child th{border:0;color:#33475C;font-size:11.5pt;padding:0}.vf td:first-child{text-align:left}.vf i{display:inline-block;width:5.4mm;height:5.4mm;border:.45mm solid #003876;border-radius:1mm;vertical-align:middle}
.df p{margin-bottom:1.8mm;line-height:1.2}.df p b{color:#C41627}.cx{display:flex;align-items:center}.plats>div{display:flex;gap:5mm;margin-bottom:5mm}.plats span{width:6mm;border-radius:2mm;flex:none}.plats .lb{font-family:Fredoka;font-size:17pt;line-height:1.1;display:block}.plats em{font-style:normal;font-weight:600;color:#003876}.plats p{margin:0}
.sols{font-size:12.4pt;line-height:1.3}.sols div{margin-bottom:2mm}.bleu{padding-right:88mm}.cap{position:absolute;right:42mm;top:6mm;width:42mm;border-radius:2mm}.qr{position:absolute;right:6mm;top:6mm;width:32mm;border-radius:2mm}.ours{font-size:8.6pt;line-height:1.3;color:#44566B}
.sms{display:flex;flex-direction:column;gap:2.6mm;background:#DDF1FA;border-radius:4mm;padding:5mm}.sms p{margin:0;max-width:128mm;padding:2mm 4mm;border-radius:4mm;font-weight:600;font-size:14.5pt;line-height:1.2}.sms .g{background:#fff;color:#C41627;align-self:flex-start;border-bottom-left-radius:0}.sms .d{background:#003876;color:#fff;align-self:flex-end;border-bottom-right-radius:0}.sms small{display:block;font-weight:400;font-size:11.5pt}.sms .d small{color:#D5E4F2}
.ptc{width:100%;border-collapse:collapse}.ptc td{padding:1.7mm 0;border-top:.25mm solid #C9D6E2}.ptc td:nth-child(2){color:#C41627;font-weight:700}.ptc td:last-child{color:#4A5B6E;text-align:right;font-size:11.5pt}.met{display:grid;grid-template-columns:repeat(3,1fr);gap:4mm;text-align:center}.met div{background:#DDF1FA;border-radius:3mm;padding:2mm}.met b{color:#C41627;font-size:14.5pt;display:block}.sem{display:grid;grid-template-columns:repeat(5,1fr);gap:3mm;text-align:center;margin-bottom:4mm}.sem b{color:#003876;font-size:12.5pt;display:block}.sem span{font-family:Fredoka;font-weight:700;font-size:16pt;color:#C41627}.vb{background:#FFE59A;border-radius:1.4mm;padding:0 1.4mm;color:#C41627}
.carte{position:absolute;overflow:hidden}.pied{position:absolute;bottom:7mm;font-family:Fredoka;font-weight:700;color:#003876;font-size:12pt}'''
def ecrire(ici, pages, titre):
    corps = ''
    for i, p in enumerate(pages, 1):
        corps += f'<section class="page">{p}' + (f'<div class="pied" style="{"left" if i%2==0 else "right"}:12mm">{i}</div>' if i > 1 else '') + '</section>'
    corps = re.sub(r' ([?!:;»€])', '\u00a0\\1', corps).replace('« ', '«\u00a0')
    assert len(pages) == 16 and '—' not in corps and '–' not in corps
    (ici / 'index.html').write_text(f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>{titre}</title><link rel="stylesheet" href="../../docs/assets/fredoka-embed.css"><style>{CSS}</style></head><body>{corps}</body></html>')
    print('16 pages')
