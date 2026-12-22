#!/usr/bin/env python3
"""Maquette du magazine B1 (quatre pages) : écrit index.html et ecoute.html.

    python3 magazine/b1-n01/construire.py && node magazine/pdf.js magazine/b1-n01 wuertschatz-b1-n01.pdf

La règle du numéro : aucune phrase luxembourgeoise qui ne soit pas dans le LOD, au mot près.
On n'ajoute que la majuscule et le point. Tout texte de classe « lb » passe par ph() ou mot(),
sinon la fabrication s'arrête. Les sons (sons/<id>.m4a) sont la voix féminine du LOD, seule sous CC0.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
pages, SURS = [], set()
nu = lambda t: re.sub(r'\s+', ' ', re.sub(r'<[^>]+>', '', t)).strip()
def ph(p, gras=()):
    """Une phrase du LOD, avec sa majuscule et son point ; [gras] : les mots à encadrer."""
    lod(p); i = 2 if p.startswith("d'") else 0
    q = p[0].upper() + p[1:] + ('' if p[-1] in '!?.' else '.'); SURS.add(q)
    for g in gras:
        q, n = re.subn(rf'(?<![\w\'>]){re.escape(g)}(?=[ ,.!?])(?!.* {re.escape(g)}[,.!?])', f'<span class="vb">{g}</span>', q, count=1); assert n == 1, (g, p)
    return q
def mot(w):
    """Un mot seul : il doit exister dans une phrase du LOD."""
    assert any(re.search(rf'(?<!\w){re.escape(w)}(?!\w)', e) for e in LOD), w
    SURS.add(w); return w
LB = lambda t, st='': f'<b class="lb"{f" style={chr(34)}{st}{chr(34)}" if st else ""}>{t}</b>'

# 1 couverture : le vélo du domaine public, avec ses pneus collés
import une as papier
R = lambda x, r: f'M{x-r} 30.1a{r} {r} 0 1 0 {2*r} 0a{r} {r} 0 1 0 {-2*r} 0Z'
papier.DETAILS['velo'] = lambda c: ('<g fill-rule="evenodd">' + ''.join(papier.colle(R(x, 18) + R(x, 14.9), '#2B2A2E') for x in (-31.1, 31.3)) + '</g>', '')
VELO = decoupe('velo', 105, 210, 168, '#D7263D')
une = couverture(('#4A2444', '#FFF3E0', '#FFF3E0'), 'Niveau B1', 'Le magazine pour discuter en luxembourgeois', 'N° 1 · Mensuel · Gratuit', 'Une rue sans voitures', ['Pour ou contre ?', 'Le verbe attend la fin', 'Six phrases à écouter'], 'pafendall_commun', 96,
    sol(106, 285, 92, 4) + VELO)
pages.append(une.replace('height:297mm;object-fit:cover">', 'height:201mm;object-fit:cover;object-position:12% 100%">', 1))

# 4 pour ou contre
POUR = [("d'Geschäftsleit aus der Stad hu sech fir eng méi grouss Foussgängerzon ausgeschwat", 'Les commerçants de la ville se sont prononcés pour une zone piétonne plus grande.'),
        ("all Summer organiséiert de Geschäftsverband e Stroossemaart an der Foussgängerzon", "Chaque été, l'association des commerçants organise un marché dans la zone piétonne."),
        ("d'Awunner fuerdere méi eng streng Limitatioun vun der Vitess an hirer Cité", 'Les habitants réclament une limitation de vitesse plus stricte dans leur quartier.')]
CONTRE = [("d'Awunner hunn sech majoritär géint de Projet ausgeschwat", 'Les habitants se sont majoritairement prononcés contre le projet.'),
          ("de Coût vum Projet geet iwwer d'Mëttele vun eiser Gemeng eraus", 'Le coût du projet dépasse les moyens de notre commune.'),
          ("d'Situatioun mat de Parkplazen an der Stad huet sech an de leschte Joren ëmmer méi zougespëtzt", "Ces dernières années, le stationnement en ville est devenu de plus en plus difficile.")]
AVIS = [('ech sinn där selwechter Meenung wéi hien', 'Je suis du même avis que lui.'), ('naja, do sinn ech awer ganz anerer Meenung!', "Eh bien là, je ne suis pas du tout d'accord !"), ('menger Meenung no soll een dat net maachen', "À mon avis, il ne faut pas faire ça.")]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + ''.join(f'<p>{LB(ph(a))}<small>{b}</small></p>' for a, b in l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'Une rue sans voitures ?', "Le centre devient piéton, et chacun a son avis sur la question.", h=97, pos='50% 100%',
      corps=pp(LEA, 22, 104, .92) + pp(TOM, 46, 104, .92, geste='salut') + pp(VEND, 160, 104, .92, inv=True) + pp(DAME, 184, 104, .92, inv=True))
 + f'<div class="bul g" style="left:62mm;top:39mm;max-width:66mm">{LB(ph("eisen Haaptgrond fir ze plënnere war de Kaméidi vum Verkéier"))}<small>Nous avons déménagé surtout à cause du bruit des voitures.</small></div>'
 + f'<div class="bul d" style="left:84mm;top:67.5mm;max-width:62mm">{LB(ph("deng Argumenter kënne mech net iwwerzeegen"))}<small>Tes arguments ne me convainquent pas.</small></div>'
 + col(12, 'Pour', POUR, 'pour') + col(108, 'Contre', CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Pour donner votre avis</h2>' + ''.join(f'<p>{LB(ph(a))}<small>{b}</small></p>' for a, b in AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, '<h2><span class="cr">✎</span> Et vous ?</h2><p>Répondez à une phrase de chaque colonne, à voix haute. Puis écrivez votre avis :</p>' + '<p class="lig"><i></i></p>' * 2 + '<p class="src">Phrases du dictionnaire officiel. Le débat est imaginaire.</p>', 'exo'))

# 6 la règle
REGLE = [('well', 'parce que', 'de Chauffer krut e Protokoll, well en déi erlaabt Vitess iwwerschratt hat', 'hat', "Le conducteur a eu un procès-verbal, parce qu'il avait dépassé la vitesse autorisée."),
         ('obwuel', 'bien que', "obwuel mir net all enger Meenung sinn, ass d'Atmosphär frëndschaftlech", 'sinn', "Bien que nous ne soyons pas tous du même avis, l'ambiance est amicale."),
         ('ier', 'avant que', "mir hunn d'Virdeeler an d'Nodeeler ofgewien, ier mer eis entscheet hunn", 'hunn', 'Nous avons pesé le pour et le contre avant de nous décider.'),
         ('fir datt', 'pour que', 'huel de Brot aus der Tru, fir datt en entdeet!', 'entdeet', "Sors le rôti du congélateur, pour qu'il décongèle !")]
EXO = [('ech muss zwou Woche mat Krätsche goen, well ech de Fouss gebrach hunn', 'well', 'Je dois marcher deux semaines avec des béquilles : je me suis cassé le pied.'), ('ech brauch nach eng Rei Informatiounen, ier ech mech decidéieren', 'ier', "J'ai encore besoin d'informations avant de me décider."),
       ('hien ass um Fest opgekräizt, obwuel en net ageluede war', 'obwuel', "Il est venu à la fête sans être invité."), ('hien huet Houssen op sengen Autossëtzer, fir datt se net esou séier ofnotzen', 'fir datt', "Il a mis des housses sur ses sièges, pour qu'ils s'usent moins vite.")]
def coupe(p, w):
    q = ph(p); a, b = q.split(f' {w} ', 1); mots = b.rstrip('.').split(); random.seed(p); m2 = mots[:]
    while m2 == mots or m2[-1] == mots[-1]: random.shuffle(m2)
    debut = f'{a} {w}'; SURS.add(debut); [SURS.add(x) for x in mots]; return debut, m2, b
FINS = [coupe(p, w) for p, w, _ in EXO]
def exemple(w, fr, p, v, trad):
    q = ph(p); d, f = q.rsplit(v, 1) if w != 'obwuel' else q.split(v + ',', 1); f = (',' if w == 'obwuel' else '') + f
    return f'<div><b class="lb">{mot(w)}</b><span>{fr}</span><p class="lb">{d}<span class="vb">{v}</span>{f}</p><small>{trad}</small></div>'
pages.append(rub('La règle du numéro', 'Le verbe attend la fin', "Pour discuter, il faut relier ses idées. Après ces quatre petits mots, le verbe conjugué part <b>tout au bout</b>.")
 + boite(12, 57, 186, 110, ''.join(exemple(*x) for x in REGLE), 'quatre')
 + boite(12, 177, 58, 104, f"<h2>Trois repères</h2><p><b>Une virgule</b> sépare toujours les deux morceaux.</p><p><b>Deux verbes ?</b> Le participe d'abord, l'auxiliaire en dernier : {LB(mot('iwwerschratt'))}, puis {LB(mot('hat'))}.</p><p><b>On commence par {LB(mot('obwuel'))} ?</b> Le deuxième morceau s'ouvre alors sur son verbe : {LB(mot('ass'))}.</p>", 'jaune')
 + boite(76, 177, 122, 87, '<h2><span class="cr">✎</span> Remettez la fin dans l\'ordre</h2>' + ''.join(f'<p class="q1">{f"<b>{i}.</b> " + LB(d)} <span class="mel">{" · ".join(m2)}</span></p><p class="lig"><i></i></p>' for i, (d, m2, _) in enumerate(FINS, 1)), 'exo rem')
 + boite(76, 266, 122, 15, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, _, b) in enumerate(FINS, 1)) + '</div>', 'inv'))

# 12 à l'écoute
SONS = [("d'Pendler, déi all Dag an d'Stad schaffe fueren, stinn dacks am Stau", 'Stau', 'les embouteillages', 'Ceux qui vont chaque jour travailler en ville sont souvent dans les bouchons.', 'c6a9aa84e1f88bb2b9668f725bb2c345'),
        ('an eiser Strooss ass déi zoulässeg Vitess elo op 30 km/h erofgesat ginn', 'Vitess', 'une nouvelle limite', 'Dans notre rue, la vitesse autorisée vient de passer à 30 km/h.', '79de1ab381fdb1a7dbe98de0bbdc35c2'),
        ("d'Verkéierssituatioun verschlëmmert sech vu Joer zu Joer", 'Joer', 'une situation qui empire', "La circulation empire d'année en année.", 'd58e9e3779b82bd38331d7d3b24e3b42'),
        ('déi nei Ëmgeeungsstrooss soll den Trafick aus dem Duerfkär eraushalen', 'Duerfkär', 'une route de contournement', 'La nouvelle route de contournement doit éloigner la circulation du centre du village.', '51fb2c40c00af7c5a47288161f2a50e5'),
        ('de Buergermeeschter huet seng Haaptargumenter eréischt um Enn vun der Diskussioun bruecht', 'Enn', 'un maire qui prend son temps', "Le bourgmestre n'a donné ses arguments principaux qu'à la fin de la discussion.", '7f7e5b09eda4e7e4b39a50c26f7c0bad'),
        ("weess du, zënter wéini d'Groussgaass eng Foussgängerzon ass?", 'Groussgaass', 'une question sur une rue', 'Tu sais depuis quand la Grand-Rue est une zone piétonne ?', '77f5dc757c62a8354075029596b63218')]
ADRESSE = 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-n01.html'
def trou(p, w):
    q = ph(p); a, b = re.split(rf'(?<!\w){w}(?!\w)', q, maxsplit=1); SURS.add(nu(a)); SURS.add(nu(b)); return f'<b class="lb">{a.strip()}</b> <i></i> <b class="lb">{b.strip()}</b>'
ordre = [3, 0, 5, 1, 4, 2]
pages.append(rub("À l'écoute", 'Six phrases dans la rue', "Une seule voix, à vitesse normale. Écoutez <b>avant</b> de lire : c'est là que l'oreille travaille.")
 + boite(12, 62, 70, 74, '<h2>Scannez, écoutez</h2><div class="ecou">' + qr(ADRESSE, 'écouter les six phrases') + '</div><p class="pt">Moins de trente secondes en tout. Réécoutez autant que vous voulez.</p>', 'jaune')
 + boite(88, 62, 110, 74, '<h2><span class="cr">✎</span> 1. De quoi parle-t-on ?</h2><p>Écrivez le numéro de la phrase.</p><div class="num">' + ''.join(f'<p><i></i>{SONS[k][2]}</p>' for k in ordre) + '</div>', 'exo')
 + boite(12, 146, 186, 84, '<h2><span class="cr">✎</span> 2. Quel mot entendez-vous ?</h2>' + ''.join(f'<p class="lig tr"><b>{i}</b> {trou(p, w)}</p>' for i, (p, w, *_) in enumerate(SONS, 1)), 'exo')
 + boite(12, 238, 186, 43, '<div><p><b>1.</b> ' + ' · '.join(f'{SONS[k][2]} : <b>{k+1}</b>' for k in ordre) + '</p><p style="margin:0"><b>2.</b> ' + ' '.join(f'<b>{i} {w}.</b> {f}' for i, (_, w, _, f, _) in enumerate(SONS, 1)) + '</p></div>', 'inv'))

CSS_B1 = '''.bul small,.avis small{display:block;font-weight:400;font-size:11pt;line-height:1.2;color:#4A4234;margin-top:.6mm}.lb{color:#A3174A}.avis p{margin-bottom:2.6mm;line-height:1.2}.avis .lb{font-size:13pt}.jaune.avis p{margin-bottom:1.6mm}.pour,.contre{padding:7mm 5mm 3mm}.pour{background:#E3F1EA}.contre{background:#FBE6E1}.b.pour>h2:first-child{background:#1F6B5A!important}.b.contre>h2:first-child{background:#A32A1C!important}.b.pour>h2:first-child,.b.contre>h2:first-child{all:unset;position:absolute;left:5mm;top:-4mm;font-weight:700;font-size:15pt;color:#FFF8E6;padding:1mm 5mm 1.2mm}
.src{font-size:10pt;color:#5A4B33;margin:0}.vb{background:#FFD96B;border-radius:0;color:#5A1030;padding:0 .7mm}.quatre{display:grid;grid-template-columns:1fr 1fr;gap:5mm}.quatre>div{background:var(--ton);padding:4mm 5mm}.quatre>div>b.lb{font-family:Lora;font-size:25pt;line-height:1;color:var(--acc)}.quatre>div>span{font-size:13pt;margin-left:3mm;color:#4A4234}.quatre p{font-size:15pt;line-height:1.3;margin:2.4mm 0 1.4mm}.quatre small{font-size:11.6pt;display:block;line-height:1.2;color:#4A4234}
.rem .q1{margin:0;line-height:1.2;font-size:12.6pt}.rem .lig{margin:0 0 1.6mm;min-height:7mm}.mel{color:#1A1A1A;white-space:nowrap}.inv{font-size:10.6pt;line-height:1.25;color:#4A4234;display:flex;align-items:center}.inv>div{transform:rotate(180deg)}
.ecou{display:flex;justify-content:center}.ecou svg{width:39mm;height:39mm}.ecou+.pt{font-size:11.4pt;line-height:1.2;margin:1.6mm 0 0}.num p{display:flex;align-items:center;gap:3mm;margin:0 0 1.5mm;font-size:13.4pt}.num i{width:7mm;height:7mm;border:.4mm solid #4A4234;flex:none;background:#fff}.tr{flex-wrap:wrap;margin-bottom:2.2mm;gap:1.4mm}.tr i{flex:0 0 32mm!important}.tr>b:first-child{color:var(--acc);font-family:Lora;font-size:15pt;margin-right:1mm}'''
SUITE = [('', ''), ('pafendall_commun', 'Discuter'), ('nei_breck_commun', 'Comprendre'), ('stad_commun', 'Écouter')]
# le contrôle : tout ce qui est imprimé en luxembourgeois vient du LOD
for t in re.findall(r'<(?:b|p) class="lb"[^>]*>(.*?)</(?:b|p)>', ''.join(pages), re.S):
    assert nu(t) in SURS or not nu(t), f'pas dans le LOD : {nu(t)}'
import adultes; adultes.CSS += CSS_B1
ecrire(ICI, pages, 'Wuertschatz B1, n° 1', SUITE, 'b1', [1, 4, 6, 12])

# la page d'écoute, à publier avec le magazine à l'adresse ADRESSE
(ICI / 'ecoute.html').write_text('<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Wuertschatz B1, n° 1 : à l\'écoute</title><style>body{margin:0;font:18px/1.45 system-ui,sans-serif;background:#FFFDF7;color:#2A1A28}header{background:#4A2444;color:#FFF3E0;padding:28px 20px}h1{margin:0 0 6px;font:700 30px/1.15 Georgia,serif}header p,li p{margin:0}main{max-width:640px;margin:auto;padding:20px}ol{list-style:none;margin:0;padding:0}li{background:#F4E8F0;margin:0 0 14px;padding:16px}li b{font:700 22px Georgia,serif;color:#6B2A5E}audio{width:100%;margin:8px 0}summary{cursor:pointer;padding:8px 0;color:#6B2A5E;font-weight:600}.lb{color:#A3174A;font-weight:700}footer{font-size:15px;color:#5A4B55}</style></head><body><header><h1>À l\'écoute</h1><p>Wuertschatz B1, n° 1 : une rue sans voitures</p></header><main><p>Écoutez d\'abord sans lire, le magazine sous les yeux.</p><ol>'
 + ''.join(f'<li><b>{i}</b><audio controls preload="none" src="sons/{s}.m4a"></audio><details><summary>Voir le texte</summary><p class="lb" lang="lb">{ph(p)}</p><p>{f}</p></details></li>' for i, (p, _, _, f, s) in enumerate(SONS, 1))
 + '</ol><footer>Phrases et voix : Lëtzebuerger Online Dictionnaire, Zenter fir d\'Lëtzebuerger Sprooch (CC0).</footer></main></body></html>')
