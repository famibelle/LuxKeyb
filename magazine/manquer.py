"""La rubrique « À ne pas manquer » : le calendrier du mois, commune par commune.

evenements/AAAA-MM.json est le relevé (python3 magazine/evenements.py AAAA-MM), evenements/choix-AAAA-MM.json
ce qu'on imprime : {commune: [[jour, texte]]}. Une date qui n'est pas dans le relevé arrête la fabrication."""
import calendar, datetime as dt, json, unicodedata
from pathlib import Path
import adultes
from commun import boite
MOIS = 'janvier février mars avril mai juin juillet août septembre octobre novembre décembre'.split()
E = Path(__file__).resolve().parent / 'evenements'
adultes.SUJETS['À ne pas manquer'] = ('calendrier', '#C41627', 23)
CSS = """.amn{column-count:3;column-gap:5mm;column-fill:balance;height:100%;font-size:9.7pt;line-height:1.17}.amn>div{break-inside:avoid;border-top:.25mm solid #B9A98C;padding:.45mm 0 .6mm}.amn b.c{font:700 10.4pt/1.12 Lora;color:var(--acc);display:block}.amn p{margin:0;padding-left:6.4mm;text-indent:-6.4mm;color:#1A1A1A}.amn p b{display:inline-block;width:6.4mm;text-indent:0;color:var(--exo)}.nue{padding:0!important;background:none!important;border:0!important;display:block!important}.pti p{font-size:10.4pt;line-height:1.25;margin:0 0 1mm}"""

def verifie(mois):
    releve = json.loads((E / f'{mois}.json').read_text()); choix = json.loads((E / f'choix-{mois}.json').read_text()); vus = {}
    for x in releve['evenements']: vus.setdefault(x['commune'], []).append((x['date'], x['fin'] or x['date']))
    for c, l in choix.items():
        for j, t in l:
            d = f'{mois}-{j:02}'; assert any(a and a <= d <= b for a, b in vus.get(c, [])), f'pas dans le relevé : {c}, le {j}, {t}'
    return releve['releve'], choix

def page(mois, chapo, gauche, droite):
    """[gauche] et [droite] : le contenu des deux encadrés du bas (le mot du mois, puis où regarder)."""
    if CSS not in adultes.CSS: adultes.CSS += CSS
    _, choix = verifie(mois); cle = lambda c: ''.join(k for k in unicodedata.normalize('NFD', c.lower()) if k.isalnum())
    liste = ''.join(f'<div><b class="c">{c.replace("/", "-sur-")}</b>' + ''.join(f'<p><b>{j}</b>{t}</p>' for j, t in choix[c]) + '</div>' for c in sorted(choix, key=cle))
    return (adultes.rub('Le mois dans votre commune', 'À ne pas manquer', chapo) + boite(12, 58, 186, 187, f'<div class="amn">{liste}</div>', 'nue')
            + boite(12, 251, 90, 31, gauche, 'jaune pti') + boite(108, 251, 90, 31, droite, 'clair pti'))
