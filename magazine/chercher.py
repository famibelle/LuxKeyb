#!/usr/bin/env python3
"""La matière d'un numéro, prise dans les données de l'application et le LOD (CC0).

    python3 magazine/chercher.py phrases Schnéi Wanter     # les phrases qui contiennent un de ces mots, avec leur traduction si elle existe
    python3 magazine/chercher.py cartes                    # les mots rares à gagner dans une grille, et l'appel à carte_du_numero()
    python3 magazine/chercher.py sons BUS1                 # les phrases d'un article du LOD et l'adresse de leur voix

« phrases » se colle tel quel dans lod('…'). Une phrase sans traduction est à traduire, donc à faire relire."""
import json, re, sys, urllib.request
from pathlib import Path
M = Path(__file__).resolve().parent; A = M.parent / 'android_keyboard/app/src/main/assets'
charge = lambda n: json.loads((A / f'luxemburgish_{n}.json').read_text())
def phrases(mots):
    d = charge('exemples'); vu = {}
    for cle, l in d['exemples'].items():
        tr = d['traductions'].get(cle, [])
        for i, p in enumerate(l): vu[p] = vu.get(p) or (tr[i] if i < len(tr) else '')
    for m in mots:
        l = sorted((p for p in vu if re.search(rf'(?<!\w){re.escape(m)}(?!\w)', p, re.I)), key=lambda p: (not vu[p], len(p)))
        print(f'\n== {m} : {len(l)} phrases'); [print(f'  {p}' + (f'\n      {vu[p]}' if vu[p] else '')) for p in l[:40]]
def cartes(_):
    v, tr = charge('vivier'), charge('translations')['translations']; rang = {r[0]: r[1] for r in v['rangs']} if isinstance(v['rangs'], list) else v['rangs']
    pris = {m for f in M.glob('*n[0-9][0-9]/construire.py') for m in re.findall(r"carte_du_numero\('([^']+)'", f.read_text())}
    noms = {x[0] for x in v['mots'] if x[1] == 'n'}
    for jeu, nom in (('chassecroise', 'Wuertplaz'), ('crossword', 'Kräizwuert')):
        n = {}
        for g in charge(jeu)['grilles']:
            for m in {w['f'] for w in g['mots']}: n.setdefault(m, {}); n[m][g['l']] = n[m].get(g['l'], 0) + 1
        l = sorted((m for m in n if m in noms and m not in pris and (rang.get(m) or 0) >= 6500 and ',' not in tr.get(m, ',')), key=lambda m: -sum(n[m].values()))
        print(f'\n== {nom} : {len(l)} noms rares (rang 6 500 et plus), les plus faciles à gagner d\'abord')
        for m in l[:60]: print(f"  carte_du_numero({m!r}, {tr[m]!r}, {jeu!r}, {dict(sorted(n[m].items()))})   rang {rang[m]}")
def sons(ids):
    def morceaux(x):
        for p in x.get('parts', []):
            if 'parts' in p: yield from morceaux(p)
            elif 'content' in p: yield ('' if p.get('joinWithPreviousWord') else ' ') + p['content']
    def exemples(x):
        if isinstance(x, dict):
            if 'audioFiles' in x and 'parts' in x: yield x
            for y in x.values(): yield from exemples(y)
        elif isinstance(x, list):
            for y in x: yield from exemples(y)
    for i in ids:
        with urllib.request.urlopen(f'https://lod.lu/api/lb/entry/{i}', timeout=20) as r: d = json.load(r)
        print(f'\n== {i}'); [print('  ' + ''.join(morceaux(e)).strip() + '\n      ' + e['audioFiles']['aac']) for e in exemples(d['entry']['microStructures'])]
if __name__ == '__main__':
    f = {'phrases': phrases, 'cartes': cartes, 'sons': sons}.get((sys.argv[1:] or [''])[0])
    if not f or (f is not cartes and len(sys.argv) < 3): sys.exit(__doc__)
    f(sys.argv[2:])
