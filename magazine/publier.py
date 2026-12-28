#!/usr/bin/env python3
"""Met un numéro déjà fabriqué (fabriquer.py --site) dans les pages du site.

    python3 magazine/publier.py a1-n02 [a2-n02 …]

Tout vient de la clé « site » de numero.json : resume, points (cinq), couverture (texte de remplacement), titre, langue, mois,
et carte {mot, sens, lieu, alt, jeu}. La fiche de la série montre le numéro le plus récent, et les autres en petites couvertures."""
import datetime, json, re, shutil, sys, unicodedata
from pathlib import Path
import partager
ICI = Path(__file__).resolve().parent; D = ICI.parent / 'docs'
nb = '&nbsp;'
fr = lambda t: re.sub(r' ([;:?!»])', nb + r'\1', t.replace('« ', '«' + nb))
SERIES = {'': ('enfants', 'Pour les enfants', 'Enfants', 6), 'a1-': ('a1', 'Adultes, niveau A1', 'A1', 15), 'a2-': ('a2', 'Adultes, niveau A2', 'A2', 15), 'b1-': ('b1', 'Adultes, niveau B1', 'B1', 15)}
PREMIERS = {'': 'Les animaux', 'a1-': 'Un samedi en ville', 'a2-': 'Un week-end au vert', 'b1-': 'Une rue sans voitures'}
STYLE = '.autres{list-style:none!important;padding:0!important;display:flex!important;flex-wrap:wrap;gap:16px!important}.autres li{width:104px;font-size:14px;line-height:1.3}.autres img{border-radius:6px!important;box-shadow:0 3px 10px rgba(0,0,0,.22)!important;margin-bottom:6px}.autres b{display:block}</style>'

def infos(num): return json.loads((ICI / num / 'numero.json').read_text())
def fiche(p, serie):
    ancre, public, court, page = SERIES[serie]
    # les numéros déjà sur le site
    nums = sorted((f.stem[12:] for f in (D / 'magazine').glob(f'wuertschatz-{serie}n[0-9][0-9].pdf')), reverse=True)
    num = nums[0]; j = infos(num); s = j['site']; t = s['titre']; n = int(num[-2:]); b = f'magazine/wuertschatz-{num}'
    tit = lambda k: infos(k).get('site', {}).get('titre') or ('Iessen!' if k == 'n02' else PREMIERS[serie])
    mois = lambda k: infos(k).get('site', {}).get('mois') or ('février 2027' if k == 'n02' else 'janvier 2027')
    ecoute = lambda x: x.replace('[ecoute]', f'<a href="magazine/ecoute-{num}.html">').replace('[/ecoute]', '</a>')
    autres = ''.join(f'\n        <li><a href="feuilleter/{k}.html" aria-label="Feuilleter le numéro {int(k[-2:])}, {tit(k)}"><img src="magazine/wuertschatz-{k}-640.webp" alt="" width="640" height="906" loading="lazy">N°{nb}{int(k[-2:])}, {mois(k).split()[0]}</a><b>{tit(k)}</b><a href="magazine/wuertschatz-{k}.pdf" aria-label="Imprimer le PDF : {tit(k)}">PDF</a> · <a href="magazine/wuertschatz-{k}.epub" download aria-label="Télécharger l\'EPUB : {tit(k)}">EPUB</a></li>' for k in nums[1:])
    corps = f'''<section id="{ancre}" aria-labelledby="t-{ancre}">
  <div class="enveloppe numero">
    <a class="une" href="feuilleter/{num}.html" tabindex="-1"><img src="{b}-640.webp" alt="Couverture, « {t} » : {s['couverture']}" width="640" height="906"{'' if not serie else ' loading="lazy"'}></a>
    <div>
      <p class="public">{public} · numéro {n} · {s['mois']}</p>
      <h2 id="t-{ancre}" lang="lb">{t}</h2>
      <p class="texte">{fr(s['resume'])}</p>
      <ul>
{chr(10).join(f"        <li>{ecoute(fr(x))}{nb + ';' if i < len(s['points']) - 1 else '.'}</li>" for i, x in enumerate(s['points']))}
      </ul>
      <p><a class="bouton" href="feuilleter/{num}.html" aria-label="Feuilleter : {t}">Feuilleter</a><a class="bouton b2" href="{b}.pdf" aria-label="Imprimer le PDF : {t}">Imprimer le PDF</a><a class="bouton b2" href="{b}.epub" download aria-label="Télécharger l'EPUB : {t}">Télécharger l'EPUB</a></p>
      <p class="texte">Les autres numéros de la série{nb}:</p>
      <ul class="autres">{autres}
      </ul>
    </div>
  </div>
</section>'''
    p, k = re.subn(rf'<section id="{ancre}" .*?</section>', lambda _: corps, p, flags=re.S); assert k == 1
    return p, num, t
def carte(p, num):
    serie = re.match(r'(a1-|a2-|b1-)?', num)[0]; s = infos(num)['site']; c = s['carte']; f = unicodedata.normalize('NFD', c['mot'].lower()).encode('ascii', 'ignore').decode(); _, _, court, page = SERIES[serie]
    shutil.copy(ICI / num / 'cartes' / f'{f}.webp', D / 'magazine' / f'carte-{f}.webp')
    if f'carte-{f}.webp' in p: return p
    li = f'''      <li><img src="magazine/carte-{f}.webp" alt="Carte {c['mot']}, {c['sens']} : {c['alt']}" width="600" height="880" loading="lazy"><b class="nom">{c['mot']}, {c['sens']}</b><span>{c['lieu']}</span><a href="feuilleter/{num}.html#{page}">{s['titre']}</a><span>{court} n°{nb}{int(num[-2:])}, page{nb}{page}</span></li>\n'''
    p = p.replace('<ul class="cartes">\n', '<ul class="cartes">\n' + li, 1)
    verbe = ' se cachent dans des grilles de Wuertplaz' if c['jeu'] == 'Wuertplaz' else ' sont dans des grilles de Kräizwuert'
    assert c['jeu'] in ('Wuertplaz', 'Kräizwuert')
    p, k = re.subn(rf' et (\w+)({verbe})', lambda m: f", {m[1]} et {c['mot']}{m[2]}", p); assert k == 1
    return p
def main(nums):
    f = D / 'magazine.html'; p = f.read_text(); vus = {}
    if '.autres{' not in p: p = p.replace('</style>', STYLE, 1)
    for n in nums:
        p = carte(p, n); serie = re.match(r'(a1-|a2-|b1-)?', n)[0]; p, dernier, t = fiche(p, serie); vus[serie] = (dernier, t)
        if serie == 'b1-':
            e = (ICI / n / 'ecoute.html')
            if e.exists():
                (D / 'magazine' / f'ecoute-{n}.html').write_text(e.read_text())
                (D / 'magazine/sons').mkdir(exist_ok=True)
                for x in (ICI / n / 'sons').glob('*'): shutil.copy(x, D / 'magazine/sons' / x.name)
    f.write_text(p)
    for lg in ('index', 'de', 'en', 'pt'):
        f = D / f'{lg}.html'; p = f.read_text()
        for serie, (num, t) in vus.items():
            p, k = re.subn(rf'(<a href="magazine.html#{SERIES[serie][0]}"><img src=")[^"]+(".*?)<strong lang="\w+">.*?</strong>', lambda m: f'{m[1]}magazine/wuertschatz-{num}-640.webp{m[2]}<strong lang="lb">{t}</strong>', p); assert k == 1, (lg, serie, k)
        f.write_text(p)
    f = D / 'sitemap.xml'; f.write_text(re.sub(r'(LuxKeyb/magazine\.html</loc><lastmod>)[\d-]+', rf'\g<1>{datetime.date.today()}', f.read_text()))
    return partager.main()      # le résumé et la couverture ont pu changer : l'aperçu des liens partagés aussi
if __name__ == '__main__': sys.exit(not main(sys.argv[1:]))
