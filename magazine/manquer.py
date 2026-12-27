"""La rubrique « À ne pas manquer » : la grille du mois, un événement et sa commune dans chaque case.

Medhi a préféré cette vue calendaire à une liste par commune (27 décembre 2026).

evenements/AAAA-MM.json est le relevé (python3 magazine/evenements.py AAAA-MM), evenements/choix-AAAA-MM.json
ce qu'on imprime : {commune: [[jour, texte]]}, jour 0 pour ce qui dure tout le mois. Une date qui n'est pas dans le relevé arrête la fabrication."""
import calendar, datetime as dt, json, unicodedata
from pathlib import Path
import adultes
from commun import boite
MOIS = 'janvier février mars avril mai juin juillet août septembre octobre novembre décembre'.split()
JOURSF = 'lundi mardi mercredi jeudi vendredi samedi dimanche'.split()
COMMUNS = 'Patinage Chœur Départ Courses Bal Grande Marché Marche Carnaval Soirée Exposition Musique Gravures Cavalcade Jeux Course Spectacle Atelier Réouverture Chasse Petits Portes Cirque Concert Brocante Contes Foire Festival Fête Fado Départ Voitures Caves Concours Départ Semi-marathon Marathon Artisans Veille Symposium Clowns Caricatures Marches Sculptures Ateliers Concerts Trail Jazz'.split()   # noms communs : minuscule après la commune
E = Path(__file__).resolve().parent / 'evenements'
adultes.SUJETS['À ne pas manquer'] = ('calendrier', '#C41627', 23)
JOURS = 'Méindeg Dënschdeg Mëttwoch Donneschdeg Freideg Samschdeg Sonndeg'.split()
CSS = """.amn{display:grid;grid-template-columns:repeat(5,23.4mm) repeat(2,34.5mm);grid-template-rows:6.4mm;grid-auto-rows:minmax(min-content,1fr);height:100%;box-sizing:border-box;background:#fff;font-size:8.8pt;line-height:1.13}.amn>i{font:700 9pt/6.4mm SS;background:var(--acc);color:#fff;text-align:center}.amn>div{border:.15mm solid #C9BB9F;padding:.8mm 1.1mm;overflow-wrap:break-word;min-width:0}.amn>div.we{background:#FFF8E4}.amn>div.hors{background:#F1EDE4}.amn .j{font:700 13pt/1 Lora;color:var(--exo);display:block;margin-bottom:.5mm}.amn p{margin:0 0 .75mm;color:#1A1A1A}.amn p b{color:var(--acc)}.amn .gp small{display:block;font-weight:400;font-size:8.2pt;color:#fff}.amn .gp{background:var(--exo);color:#fff;padding:.4mm .8mm;font-weight:700;font-size:8.2pt}.amn .gp b{color:#fff}.nue{padding:0!important;background:none!important;border:0!important;display:block!important}.pti p{font-size:10.4pt;line-height:1.25;margin:0 0 1mm}.gpe{padding-top:6mm!important;padding-bottom:1.5mm!important}.gpe p{font-size:9.6pt;line-height:1.2;margin:0 0 .5mm}.gpe p>b:first-child{color:var(--exo)}"""

def ajouts(mois):
    """Ce que Medhi annonce lui-même et que les agendas n'ont pas encore (la Fierkelsmaart)."""
    return json.loads((E / 'ajouts.json').read_text()).get(mois, [])
def verifie(mois):
    releve = json.loads((E / f'{mois}.json').read_text()); choix = json.loads((E / f'choix-{mois}.json').read_text()); vus = {}
    for x in releve['evenements'] + ajouts(mois): vus.setdefault(x['commune'], []).append((x['date'], x['fin'] or x['date']))
    for c, l in choix.items():
        for j, t in l:
            d = f'{mois}-{j or 1:02}'; assert any(a and a <= d <= b for a, b in vus.get(c, [])), f'pas dans le relevé : {c}, le {j}, {t}'
    return releve['releve'], choix

def page(mois, chapo, gauche, droite, groupe=None):
    """[groupe] : une fête que tout le pays partage (« Buergbrennen »). Elle est comptée dans sa case et ses communes sont nommées sous la grille.
    [gauche] et [droite] : les deux encadrés du bas (le mot du mois, puis où regarder)."""
    if CSS not in adultes.CSS: adultes.CSS += CSS
    _, choix = verifie(mois); a, m = map(int, mois.split('-')); cle = lambda c: ''.join(k for k in unicodedata.normalize('NFD', c.lower()) if k.isalnum())
    jours, gp, long = {}, {}, []
    for c in sorted(choix, key=cle):
        for j, t in choix[c]:
            nom = c.replace('/', '-sur-')
            if not j: long.append(f'{nom} ({t[0].lower() + t[1:]})')
            elif groupe and t.split(',')[0] == groupe: gp.setdefault(j, []).append((nom, t.partition(', ')[2]))
            else: jours.setdefault(j, []).append(f'<p><b>{nom}</b> {t[0].lower() + t[1:] if t.split()[0].strip(',') in COMMUNS else t}</p>')
    o = ''.join(f'<i>{j}</i>' for j in JOURS)
    for sem in calendar.monthcalendar(a, m):
        for k, j in enumerate(sem):
            n = len(gp.get(j, [])); dedans = (f'<p class="gp">{groupe}<small>{n} commune{"s" * (n > 1)}</small></p>' if n else '') + ''.join(jours.get(j, []))
            o += f'<div class="{"hors" if not j else "we" if k > 4 else ""}">' + (f'<span class="j">{j}</span>{dedans}' if j else '') + '</div>'
    lieu = lambda nom, ou: nom + (f' ({ou})' if ou and cle(ou) not in cle(nom) else '')
    nomj = lambda j: JOURSF[dt.date(a, m, j).weekday()]
    sous = ''.join(f'<p><b>{nomj(j).capitalize()} {j}.</b> ' + ', '.join(lieu(*x) for x in l) + '.</p>' for j, l in sorted(gp.items())) + (f'<p><b>Longtemps ouvert.</b> {", ".join(long)}.</p>' if long else '')
    bas = 50 if gp else 23 if long else 0
    return (adultes.rub('Le mois dans votre commune', 'À ne pas manquer', chapo) + boite(12, 56, 186, 193 - bas, f'<div class="amn">{o}</div>', 'nue')
            + (boite(12, 256 - bas, 186, bas - 7, f'<h2>{groupe + ", où ?" if gp else "Tout le mois"}</h2>' + sous, 'clair gpe') if bas else '')
            + boite(12, 256, 90, 27, gauche, 'jaune pti') + boite(108, 256, 90, 27, droite, 'clair pti'))
