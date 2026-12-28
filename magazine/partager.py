#!/usr/bin/env python3
"""Une petite page par numéro, docs/feuilleter/<numéro>.html, pour que l'aperçu d'un lien partagé montre le bon numéro.

    python3 magazine/partager.py               # écrit ces pages, et la liste NUMEROS de docs/feuilleter.html
    python3 magazine/partager.py --verifier    # n'écrit rien ; échoue si quelque chose n'est plus à jour

Ce qui suit un « # » n'est jamais envoyé au serveur : pour WhatsApp, iMessage ou Facebook, feuilleter.html#b1-n02 et
feuilleter.html#a1-n03 sont la même page. Chaque numéro a donc la sienne, qui porte son titre, son résumé et sa couverture,
puis envoie aussitôt au lecteur. Tout vient de numero.json et de ce qui est publié dans docs/magazine/.
Ces adresses s'envoient : le script n'efface jamais une page, il signale celles dont le numéro a disparu.
fabriquer.py --site et publier.py l'appellent. Il faut pillow."""
import html, json, re, sys
from pathlib import Path
from PIL import Image
M = Path(__file__).resolve().parent; D = M.parent / 'docs'; SITE = D / 'magazine'; VERS = D / 'feuilleter'
ADRESSE = 'https://famibelle.github.io/LuxKeyb/'
ANCRES = {'': 'enfants', 'a1-': 'a1', 'a2-': 'a2', 'b1-': 'b1'}                    # sections de magazine.html
HORS_SERIE = {'': 'nouvel-an-enfants', 'a1-': 'nouvel-an', 'a2-': 'nouvel-an-a2', 'b1-': 'nouvel-an-b1'}

def numero(num):
    """Tout ce que le lecteur et l'aperçu disent d'un numéro."""
    serie, sorte, n = re.fullmatch(r'((?:[a-z]\d-)?)(n|hs)(\d+)', num).groups()
    j = json.loads((M / num / 'numero.json').read_text()); s = j.get('site', {})
    if s.get('titre', '').lower() not in j['titre'].lower():      # nouveau.py recopie la clé « site » du numéro précédent
        sys.exit(f'{num} : « {s["titre"]} », le titre de la clé « site » de numero.json, est celui d\'un autre numéro. Récrire cette clé.')
    t = s.get('titre') or j['titre'].split(' : ', 1)[1]; t = t[0].upper() + t[1:]
    rang = f'n°\u00a0{int(n)}' if sorte == 'n' else f'hors-série {n}'
    return dict(
        titre=t,
        # les n° 1 ont un titre français, tous les autres un titre luxembourgeois, sauf mention contraire dans numero.json
        langue=s.get('langue') or ('fr' if num.endswith('n01') else 'lb'),
        pages=len(list((SITE / 'pages' / num).glob('*.webp'))),
        ancre=(ANCRES if sorte == 'n' else HORS_SERIE)[serie],
        partage=f'{t} · magazine Wuertschatz {serie[:2].upper() or "enfants"}, {rang}',
        description=s.get('resume') or j['description'],
        couverture=f'Couverture, « {t} »' + (f' : {s["couverture"]}' if s.get('couverture') else ''))

def petite_page(num, i):
    e = lambda x: html.escape(x, quote=False).replace('"', '&quot;')      # l'apostrophe reste telle quelle : certains aperçus montrent mal son code
    image = SITE / f'wuertschatz-{num}.jpg'; larg, haut = Image.open(image).size
    assert (SITE / f'wuertschatz-{num}.pdf').exists(), f'{num} : PDF absent de docs/magazine/'
    if image.stat().st_size > 600 * 1024: print(f'  {image.name} dépasse 600 Ko : WhatsApp risque de ne pas l\'afficher')
    t, d, c = e(i['partage']), e(i['description']), e(i['couverture'])
    return f'''<!doctype html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<!-- Écrit par magazine/partager.py : ne pas modifier à la main. -->
<title>{t}</title>
<meta name="description" content="{d}">
<link rel="canonical" href="{ADRESSE}feuilleter/{num}.html">
<meta property="og:type" content="article">
<meta property="og:site_name" content="De Lëtzebuerger Clavier">
<meta property="og:locale" content="fr_FR">
<meta property="og:title" content="{t}">
<meta property="og:description" content="{d}">
<meta property="og:url" content="{ADRESSE}feuilleter/{num}.html">
<meta property="og:image" content="{ADRESSE}magazine/{image.name}">
<meta property="og:image:type" content="image/jpeg">
<meta property="og:image:width" content="{larg}">
<meta property="og:image:height" content="{haut}">
<meta property="og:image:alt" content="{c}">
<meta name="twitter:card" content="summary_large_image">
<link rel="icon" type="image/x-icon" href="../favicon.ico">
<script>(function(){{var p=/^#(\\d+)$/.exec(location.hash);location.replace('../feuilleter.html#{num}'+(p?'-'+p[1]:''));}})();</script>
<style>:root{{color-scheme:light dark}}body{{margin:0;padding:24px;background:#DCE6F0;color:#1C2624;font:18px/1.5 -apple-system,"Segoe UI",Arial,sans-serif;text-align:center}}a{{color:#003876}}img{{max-width:100%;height:auto}}@media (prefers-color-scheme:dark){{body{{background:#0B121A;color:#E8EEF2}}a{{color:#7FD0F0}}}}</style>
</head>
<body>
<noscript>
<h1>{t}</h1>
<p><a href="../magazine/wuertschatz-{num}.pdf"><img src="../magazine/wuertschatz-{num}-640.webp" width="320" height="453" alt="{c}"><br>Lire le magazine en PDF</a></p>
</noscript>
</body>
</html>
'''

def voulu():
    """Le contenu attendu de chaque fichier : les petites pages, puis le lecteur avec sa liste."""
    nums = {d.name: numero(d.name) for d in sorted((SITE / 'pages').iterdir())}
    faits = {VERS / f'{n}.html': petite_page(n, i) for n, i in nums.items()}
    cles = ('titre', 'langue', 'pages', 'ancre', 'partage', 'description', 'couverture')
    lignes = ',\n'.join(f'    {json.dumps(n)}: ' + json.dumps([i[c] for c in cles], ensure_ascii=False) for n, i in nums.items())
    f = D / 'feuilleter.html'
    faits[f], k = re.subn(r'/\*numeros\*/.*?/\*fin\*/', lambda _: '/*numeros*/\n' + lignes + '\n    /*fin*/', f.read_text(), flags=re.S)
    assert k == 1
    return faits

def main(verifier=False):
    """Rend vrai si tout est à jour, ou vient d'être écrit."""
    faits = voulu(); VERS.mkdir(exist_ok=True)
    vieux = [f for f, t in faits.items() if not f.exists() or f.read_text() != t]
    for f in sorted(set(VERS.glob('*.html')) - set(faits)):
        print(f'  docs/feuilleter/{f.name} : ce numéro n\'est plus publié. Page gardée, car son lien a pu être envoyé.')
    if not verifier:
        for f in vieux: f.write_text(faits[f])
    for f in vieux: print(f'  {f.relative_to(D.parent)} : ' + ('PAS À JOUR' if verifier else 'écrit'))
    # les liens de la page des magazines : la nouvelle forme, vers une page qui existe
    p = (D / 'magazine.html').read_text()
    morts = sorted({x for x in re.findall(r'href="(feuilleter[^"]*)"', p) if D / x.split('#')[0] not in faits or not x.startswith('feuilleter/')})
    for x in morts: print(f'  docs/magazine.html : lien à revoir, {x}')
    ok = not morts and not (verifier and vieux)
    print(f'{len(faits) - 1} pages de partage : ' + ('à jour' if ok else 'À CORRIGER'))
    return ok

if __name__ == '__main__': sys.exit(not main('--verifier' in sys.argv))
