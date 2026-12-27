#!/usr/bin/env python3
"""« À ne pas manquer » : relève les événements d'un mois, commune par commune.

    python3 magazine/evenements.py 2027-02            # écrit magazine/evenements/2027-02.json
    python3 magazine/evenements.py 2027-02 --garder   # une fois le choix fait : n'y laisse que les communes et dates imprimées

Deux sources publiques, à citer toutes les deux dans le magazine :
- visitluxembourg.com, l'agenda national du tourisme (alimenté par echo.lu) ; il faut des dates ISO dans le filtre ;
- sitraka.lu, jeu de données CC BY 4.0, dates vérifiées sur la page de l'organisateur.
La commune se déduit du code postal ou du nom de la localité (evenements/communes.json, tiré du
Registre national des localités et des rues, CC0). On ne prend que des faits : date, titre, lieu, lien.
Le choix de ce qui s'imprime reste à faire à la main : voir evenements/choix-AAAA-MM.json.
"""
import calendar, html, json, re, sys, time, unicodedata, urllib.parse, urllib.request
from pathlib import Path
ICI = Path(__file__).resolve().parent; DOS = ICI / 'evenements'
VL = 'https://www.visitluxembourg.com'; LISTE = '/fr/explorer-le-luxembourg/evenements-festivals'

def lire(u):
    with urllib.request.urlopen(urllib.request.Request(u, headers={'User-Agent': 'agenda-magazine/1.0'}), timeout=40) as r: return r.read().decode()
def net(t): return re.sub(r'\s+', ' ', html.unescape(re.sub(r'<[^>]+>', ' ', t))).strip()
def plie(t): return ''.join(c for c in unicodedata.normalize('NFD', t.lower()) if c.isalnum())
def iso(d): return '-'.join(reversed(d.split('.'))) if d else None

def trouve(nom, ref):
    k = plie(nom); return ref['localites'].get(k) or ref['localites'].get(plie(re.sub(r'-(sur|op der|un der)-', '', nom)))
ETRANGER = re.compile(r'Germany|France|Belgium|Allemagne|Belgique|Saar|Trier|Online', re.I)
def commune(lieu, ref):
    """Le nom de la localité d'abord (un code postal peut couvrir deux communes), puis le code postal.
    « Luxembourg » seul est souvent le pays : il ne compte que si rien d'autre ne parle."""
    if not lieu or ETRANGER.search(lieu): return None
    m = re.search(r'commune of ([^,()]+)', lieu, re.I)
    if m and trouve(m[1], ref): return trouve(m[1], ref)
    ville = None
    for bout in reversed(re.split(r'[,()|/]| - ', re.sub(r'(?<!\d)(?:L\s?-?\s?)?\d{4}(?!\d)', ',', lieu))):
        c = trouve(bout, ref) or ('Luxembourg' if re.match(r'\s*Luxembourg[- ]', bout) else None)
        if c and c != 'Luxembourg': return c
        ville = ville or c
    m = re.search(r'(?<!\d)(?:L\s?-?\s?)?(\d{4})(?!\d)', lieu)
    return (ref['codes'].get(m[1]) if m else None) or ville

def visit(debut, fin):
    u = VL + LISTE + '?' + urllib.parse.urlencode({'dateRange[from]': debut, 'dateRange[to]': fin}); n, o = 1, {}
    while u:
        t = lire(u)
        for b in re.split(r'(?=<div class="listItem__title">)', t)[1:]:
            ti = re.search(r'listItem__title__header">(.*?)</h', b, re.S); li = re.search(r'href="([^"]*/evenement/[^"]*)"', b); x = net(b.split('listItem__main__links')[0])
            if not ti or not li: continue
            q = re.search(r'Quand \? (\d\d\.\d\d\.\d{4})', x); f = re.search(r'Dernière date le (\d\d\.\d\d\.\d{4})', x); ou = re.search(r'Où \? (.*?) Quand', x); p = re.search(r'(\d\d\.\d\d\.\d{4}) – (\d\d\.\d\d\.\d{4})', x)
            o[li[1]] = dict(titre=net(ti[1]), date=iso(q and q[1]), debut=iso(p and p[1]), fin=iso(f and f[1]), lieu=ou and ou[1], lien=li[1], source='visitluxembourg.com')
        n += 1; m = re.search(rf'href="([^"]*page={n}&amp;[^"]*)#', t); u = VL + html.unescape(m[1]) if m else None; time.sleep(.3)
    return list(o.values())

def sitraka(debut, fin):
    d = json.loads(lire('https://sitraka.lu/events-open.json')); L = next(v for v in d.values() if isinstance(v, list) and v and 'slug' in v[0])
    return [dict(titre=x['title'], date=x['date'][:10], debut=None, fin=(x.get('endDate') or '')[:10] or None, lieu=x['location'], lien=x.get('url') or x.get('detail'), source='sitraka.lu', genre=x['category']) for x in L if debut <= x['date'][:10] <= fin]

if __name__ == '__main__':
    mois = sys.argv[1]
    if '--garder' in sys.argv:
        f = DOS / f'{mois}.json'; d = json.loads(f.read_text()); choix = json.loads((DOS / f'choix-{mois}.json').read_text())
        d['evenements'] = [x for x in d['evenements'] if any((x['date'] or '9') <= f'{mois}-{j:02}' <= (x['fin'] or x['date'] or '') for j, _ in choix.get(x['commune'], []))]
        f.write_text(json.dumps(d, ensure_ascii=False, indent=1)); sys.exit(f"{len(d['evenements'])} événements gardés")
    a, m = map(int, mois.split('-')); debut, fin = f'{mois}-01', f'{mois}-{calendar.monthrange(a, m)[1]}'
    ref = json.loads((DOS / 'communes.json').read_text()); L = visit(debut, fin) + sitraka(debut, fin)
    for x in L: x['commune'] = commune(x['lieu'], ref)
    L.sort(key=lambda x: (x['commune'] or '~', x['date'] or ''))
    (DOS / f'{mois}.json').write_text(json.dumps(dict(releve=time.strftime('%Y-%m-%d'), evenements=L), ensure_ascii=False, indent=1))
    cs = {x['commune'] for x in L if x['commune']}
    print(f"{mois} : {len(L)} événements, {len(cs)} communes sur {len(set(ref['codes'].values()))}, {sum(not x['commune'] for x in L)} sans commune reconnue")
