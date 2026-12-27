#!/usr/bin/env python3
"""Refait communes.json depuis le Registre national des localités et des rues (data.public.lu, CC0) :
    python3 magazine/evenements/communes.py /dossier/du/caclr/dézippé"""
import json, sys, unicodedata, collections
from pathlib import Path
d = Path(sys.argv[1]); lit = lambda f: (d / f).read_bytes().decode('latin1').splitlines()
plie = lambda t: ''.join(c for c in unicodedata.normalize('NFD', t.lower()) if c.isalnum())
COM = {(l[92:94], l[:2]): l[2:42].strip() for l in lit('COMMUALL') if l[94:95] == 'O'}
loc = collections.defaultdict(set)
for l in lit('LOCALITE'):
    c = l.split('?')[-1][10:]; k = (c[:2], c[3:5])
    if k in COM: loc[plie(l[5:45])].add(COM[k])
loc.update({plie(n): {n} for n in COM.values()})
seul = {k: next(iter(v)) for k, v in loc.items() if len(v) == 1}
codes = {l[:4]: seul[plie(l[4:44])] for l in lit('CODEPT') if plie(l[4:44]) in seul}
print(len(COM), 'communes,', len(seul), 'localités,', len(codes), 'codes postaux,', len(set(codes.values())), 'communes avec un code'); print(sorted(set(COM.values()) - set(codes.values())))
(Path(__file__).parent / 'communes.json').write_text(json.dumps(dict(communes=sorted(COM.values()), localites=seul, codes=codes), ensure_ascii=False, separators=(',', ':')))
