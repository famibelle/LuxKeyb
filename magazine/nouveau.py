#!/usr/bin/env python3
"""Prépare le dossier d'un nouveau numéro à partir du dernier paru de la même série.

    python3 magazine/nouveau.py a1 "Le marché de Noël"        # séries : enfants, a1, a2, b1

Le nouveau construire.py garde la mise en page, et encore les textes de l'ancien : chaque page est à réécrire.
fabriquer.py refuse le numéro tant qu'une page ressemble à celle du numéro précédent."""
import json, re, shutil, sys
from pathlib import Path
M = Path(__file__).resolve().parent
if len(sys.argv) != 3 or sys.argv[1] not in ('enfants', 'a1', 'a2', 'b1'): sys.exit(__doc__)
serie, titre = sys.argv[1:]; pre = '' if serie == 'enfants' else serie + '-'
vieux = max(d for d in M.glob(pre + 'n[0-9][0-9]') if (d / 'construire.py').exists()); a = int(vieux.name[-2:]); b = a + 1
neuf = M / f'{pre}n{b:02}'; neuf.mkdir(); (neuf / 'sortie').mkdir()
for x in ('appli', 'cartes'): shutil.copytree(vieux / x, neuf / x)
s = (vieux / 'construire.py').read_text()
s = re.sub(rf"(?<!PALETTES\[')(?<!\w){re.escape(vieux.name)}(?!\d)", neuf.name, s)
s = re.sub(rf'([Nn]° ){a}(?!\d)', rf'\g<1>{b}', s).replace(f'Numéro {a} ', f'Numéro {b} ')
j = json.loads((vieux / 'numero.json').read_text()); ancien = j['titre'].split(' : ', 1)[1]
s = s.replace(f"'{ancien}'", repr(titre))
(neuf / 'construire.py').write_text(s)
j['titre'] = j['titre'].replace(f'n° {a}', f'n° {b}').split(' : ')[0] + ' : ' + titre; j['description'] = j['description'].replace(f'Numéro {a}', f'Numéro {b}')
(neuf / 'numero.json').write_text(json.dumps(j, ensure_ascii=False, indent=2) + '\n')
print(f'{neuf.relative_to(M.parent)} est prêt, d\'après {vieux.name}. À réécrire page par page dans construire.py.')
