"""Le petit article sur la Fierkelsmaart de Rambrouch, dans les trois numéros adultes d'avril 2027 (AVRIL-2027.md)."""
from commun import boite, svg
from personnages import pose
import ferme as F
def article(phrase, trad, y=202, h=78):
    """[phrase] : la phrase du LOD, déjà passée par ph()."""
    cochon = svg('-60 -46 120 96', pose('M-58 34Q-40 18 0 20T58 34Q30 48-4 46T-58 34Z', '#7A4B2E') + F.cochon(2, -4, 82, boue=True), 'float:right;width:50mm;height:40mm;margin:0 0 1mm 5mm')
    return boite(12, y, 186, h, '<h2>Rendez-vous à la Fierkelsmaart</h2><div>' + cochon + "<p><b class='lb'>Fierkel</b>, c'est le porcelet. <b class='lb'>Maart</b>, c'est le marché. Mettez les deux ensemble, et vous voilà à Rambrouch, le <b>dimanche 4 avril 2027</b>.</p>"
        + "<p>Ce jour-là, la commune se remplit de stands : de quoi manger et boire, des produits de la région, des objets faits main. Les enfants ont leurs ateliers, et des animaux à regarder de près.</p>"
        + f"<p style='margin:0'><b>À dire sur place :</b> <b class='lb'>{phrase}</b> {trad}</p></div>", 'jaune', 'font-size:12.4pt;line-height:1.28')
