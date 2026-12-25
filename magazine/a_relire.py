#!/usr/bin/env python3
"""Liste les phrases luxembourgeoises des numéros pour adultes absentes du dictionnaire : magazine/A-RELIRE.md."""
import re, html, json
from adultes import RACINE, LOD
net = lambda t: re.sub(r'\s+', ' ', html.unescape(re.sub(r'<[^>]+>', ' ', t))).replace(' ', ' ').strip()
cle = lambda t: re.sub(r'[\s.!?]+$', '', t).lower()
ref = {cle(p) for p in LOD}
o = ["# Phrases luxembourgeoises à faire relire", "", "Ces phrases ne sont pas dans le dictionnaire officiel. À corriger directement ici, puis dans `construire.py`.", "Fichier produit par `python3 magazine/a_relire.py`."]
MOTIFS = r'<div class="bul[^>]*>(.*?)</div>|<p class="[gd]">(.*?)<small|<b class=["\']?lb["\']?[^>]*>(.*?)</b>|<p class=["\'](?:lb|ph2?)["\'][^>]*>(.*?)</p>|class="b fc dos".*?<p>(.*?)</p>|<div class="b lect"[^>]*>(.*?)</div>|<td>([^<]*[.!?])</td>|<h1[^>]*>(.*?)</h1>|<br>\d\. (.*?)(?=<br>|</p>)|<p>1\. (.*?)(?=<br>)'
FR = re.compile(r"[àèêùçœ]|\b(le|la|les|vous|une?|pour|son|ce|mots|puis|grand|ou)\b", re.I)
for d in sorted((RACINE / 'magazine').glob('a[12]-*[0-9]')):
    n, t = d.name, json.loads((d / 'numero.json').read_text())['titre'].replace('Wuertschatz ', '')
    o += ['', f'## {t}', '']; vu = set()
    for i, p in enumerate(re.split(r'<section class="page[^>]*>', (RACINE / f'magazine/{n}/index.html').read_text())[1:], 1):
        l = []
        for g in re.finditer(MOTIFS, p, re.S):
            x = next(z for z in g.groups() if z is not None)
            for f in re.split(r'</p>|(?<=[.!?]) (?=[A-ZÄËÉ„])', x):
                f = net(f)
                if len(f.split()) < 3 or cle(f) in ref or f in vu: continue
                if FR.search(f) or not re.search(r'[.!?…]$|^(E Weekend|Dem Léa)', f) and i != 14: continue
                vu.add(f); l.append(f)
        if l: o += [f'**Page {i}**', ''] + [f'- [ ] {f}' for f in l] + ['']
assert sum(f.startswith('- [ ]') for f in o) > 50, 'liste presque vide : la structure des pages a changé'
(RACINE / 'magazine/A-RELIRE.md').write_text('\n'.join(o).rstrip() + '\n')
