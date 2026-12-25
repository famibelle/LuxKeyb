#!/usr/bin/env python3
"""Écrit dans l'APK la liste des numéros parus, leurs couvertures et la mise en page téléphone.

    python3 magazine/asset_appli.py          # d'après ce qui est publié dans docs/magazine/

L'application ne garde pas les numéros dans l'APK : elle garde de quoi les
annoncer (titre, niveau, poids, couverture) et va chercher l'EPUB sur le site
quand on le lui demande. La liste est écrite ici plutôt qu'à la main, parce
qu'une liste que seul un pas séparé tiendrait à jour vieillirait au premier
numéro suivant ; `fabriquer.py --site` l'appelle.
"""
import json, re, sys, zipfile
from pathlib import Path
from PIL import Image

M = Path(__file__).resolve().parent
SITE = M.parent / 'docs/magazine'
ASSETS = M.parent / 'android_keyboard/app/src/main/assets'
ADRESSE = 'https://famibelle.github.io/LuxKeyb/'
# L'ordre de la liste à l'écran : l'enfant d'abord, puis la difficulté croissante.
SERIES = {'n': ('Enfants', 0), 'a1': ('A1', 1), 'a2': ('A2', 2), 'b1': ('B1', 3)}

def numero_de(identifiant):
    """`a1-n01` donne la série `a1`, `n01` donne la série `n` (les enfants), `a1-hs2027` la série `a1`."""
    return re.fullmatch(r'(?:([a-z]\d)-)?(?:n|hs)\d+', identifiant)[1] or 'n'

def titre_et_rang(titre_complet):
    """« Wuertschatz A1, n° 1 : Un samedi en ville » donne « n° 1 » et le titre."""
    m = re.search(r'(n° ?\d+|hors-série \d+)\s*:\s*(.+)$', titre_complet)
    return (m.group(1), m.group(2).strip()) if m else ('', titre_complet)

def pages_de(epub):
    """Le nombre de pages du dos de l'EPUB, et non une constante de 16."""
    with zipfile.ZipFile(epub) as z:
        opf = next(n for n in z.namelist() if n.endswith('.opf'))
        return len(re.findall(r'<itemref', z.read(opf).decode('utf-8')))

def main():
    (ASSETS / 'magazine').mkdir(parents=True, exist_ok=True)
    numeros = []
    for epub in sorted(SITE.glob('wuertschatz-*.epub')):
        ident = epub.stem.replace('wuertschatz-', '')
        serie = numero_de(ident)
        if serie not in SERIES:
            print(f'série inconnue, numéro ignoré : {ident}', file=sys.stderr); continue
        fiche = json.loads((M / ident / 'numero.json').read_text(encoding='utf-8'))
        rang, titre = titre_et_rang(fiche['titre'])
        niveau, ordre = SERIES[serie]
        couverture = SITE / f'wuertschatz-{ident}-640.webp'
        if not couverture.exists():
            print(f'couverture absente : {couverture.name}', file=sys.stderr); return 1
        # 320 px de large suffisent à une vignette de liste, et pèsent le quart.
        im = Image.open(couverture).convert('RGB')
        im.resize((320, round(im.height * 320 / im.width)), Image.LANCZOS).save(
            ASSETS / 'magazine' / f'{ident}.webp', quality=80, method=6)
        numeros.append({
            'id': ident, 'serie': serie, 'niveau': niveau, 'ordre': ordre,
            'titre': titre, 'numero': rang, 'resume': fiche['description'],
            'pages': pages_de(epub), 'octets': epub.stat().st_size,
        })
    # Un hors-série vient après les numéros de sa série : le premier A1 de la liste est celui qu'on propose aux débutants.
    numeros.sort(key=lambda n: (n['ordre'], '-hs' in n['id'], n['id']))
    (ASSETS / 'magazine.json').write_text(json.dumps(
        {'version': '1.0', 'site': ADRESSE, 'numeros': numeros},
        ensure_ascii=False, indent=1) + '\n', encoding='utf-8')
    # La mise en page téléphone part dans l'APK telle quelle : le lecteur la
    # charge dans sa WebView, et c'est le même fichier que celui du site.
    (ASSETS / 'magazine' / 'telephone-page.js').write_text(
        (M / 'telephone-page.js').read_text(encoding='utf-8'), encoding='utf-8')
    poids = sum(f.stat().st_size for f in (ASSETS / 'magazine').iterdir())
    print(f"{len(numeros)} numéros, {poids / 1024:.0f} Ko dans l'APK "
          f"({sum(n['octets'] for n in numeros) / 1048576:.1f} Mo à télécharger en tout)")
    for n in numeros:
        print(f"  {n['niveau']:<8} {n['numero']:<5} {n['titre']}  ·  {n['pages']} pages, "
              f"{n['octets'] / 1048576:.1f} Mo")
    return 0

if __name__ == '__main__':
    sys.exit(main())
