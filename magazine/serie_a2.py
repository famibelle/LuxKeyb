"""Les pages d'un numéro A2 : les briques du A1, avec les couleurs du A2, un échange de messages et une lecture à remettre dans l'ordre."""
from serie_a1 import *
import serie_a1
adultes.CSS += '.lect p{font-size:15.6pt;line-height:1.36;margin-bottom:3.4mm}.sens3{display:grid;grid-template-columns:repeat(4,1fr);gap:4mm}.sens3 div{background:#fff;border-top:2mm solid var(--acc);padding:2.4mm 3mm;text-align:center}.sens3 b{display:block;font:700 19pt/1.1 Lora;color:var(--acc)}.sens3 span{font-size:11.6pt;line-height:1.2;color:#33260F}'

def une(mois, no, titre, accroches, lieu, corps, haut=0):
    return couverture(('#F4E3BE', '#B31224', '#33260F'), 'Niveau A2', 'Le magazine pour avancer en luxembourgeois', f'N° {no} · {mois} {AN} · Mensuel · Gratuit', titre, accroches, lieu, haut, corps)
def messages(sur, titre, chapo, sms, gauche, droite):
    """[sms] : (g ou d, phrase, traduction). Deux encadrés dessous."""
    return (rub(sur, titre, chapo) + boite(12, 60, 186, 122, ''.join(f'<p class="{q}">{ph(a)}<small>{b}</small></p>' for q, a, b in sms), 'sms')
     + boite(12, 191, 90, 90, gauche, 'clair') + boite(108, 191, 90, 90, droite, 'exo'))
duo = lambda l: ''.join(f'<p style="margin:0 0 2.4mm;line-height:1.22"><b class="lb">{ph(a)}</b><br><span style="font-size:11.4pt">{b}</span></p>' for a, b in l)
reponse = lambda q: f'<p style="margin:0">{q}</p>' + LIGNE
def ex(p, gras, fr, cls='oui'):
    """Une phrase du LOD avec ses mots en gras, et sa traduction."""
    q = ph(p)
    for g in gras:
        q, n = re.subn(rf'(?<![\w>]){re.escape(g)}(?![\w<])(?!.*(?<!\w){re.escape(g)}(?!\w))' if g == gras[-1] else rf'(?<![\w>]){re.escape(g)}(?![\w<])', f'<b>{g}</b>', q, count=1); assert n, (g, p)
    return f'<div class="ex {cls}"><p style="font-size:12.4pt">{q}</p><span style="font-size:11pt;line-height:1.15">{fr}</span></div>'
def ordre(evts, droite, trous, pos='50% 40%', fin=''):
    """[evts] : six moments de la lecture, dans l'ordre ; ils sont imprimés mélangés, toujours de la même façon."""
    o = [evts[i] for i in (3, 0, 5, 2, 4, 1)]
    return (bandeau(88, pos=pos)
     + boite(12, 97, 110, 92, "<h2><span class='cr'>✎</span> Dans quel ordre ?</h2><p style='margin:0 0 1.4mm'>Numérotez de 1 à 6.</p>" + ''.join(f'<p class="lig" style="margin:0 0 1.6mm;min-height:0;align-items:center"><i style="flex:0 0 9mm;height:7.6mm;border:.4mm solid var(--exo)"></i> <span style="line-height:1.15;flex:1">{t}</span></p>' for t in o), 'exo')
     + boite(130, 97, 68, 92, droite, 'jaune')
     + boite(12, 198, 186, 82, "<h2><span class='cr'>✎</span> Le mot du texte</h2>" + a_trous(trous, 30) + fin, 'exo')), 'De haut en bas : 4 · 1 · 6 · 3 · 5 · 2<br>' + num_l(w for _, w, _ in trous)
