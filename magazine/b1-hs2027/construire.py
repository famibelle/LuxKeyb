#!/usr/bin/env python3
"""Hors-série 2027 du magazine pour adultes qui discutent (B1), les bonnes résolutions : écrit index.html (16 pages A4) et ecoute.html.

    python3 magazine/fabriquer.py b1-hs2027

La règle du numéro : aucune phrase luxembourgeoise qui ne soit pas dans le LOD, au mot près.
On n'ajoute que la majuscule et le point. Tout texte de classe « lb » passe par ph() ou mot(),
sinon la fabrication s'arrête. Les sons (sons/<id>.m4a) sont la voix féminine du LOD, seule sous CC0.
"""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from adultes import *
import fete
from personnages import pose, plat, fil
AN = 2027
# quatre exemples lus sur lod.lu le 2026-12-26, absents de l'extrait gardé dans l'application : article, phrase
EN_LIGNE = {'VIRHUELEN1': ['huel der net méi vir, wéi s de packs', 'eis Kanner hunn dat erreecht, wat se sech virgeholl haten', 'mäi Papp huet sech virgeholl, mam Fëmmen opzehalen'], 'COURAGE1': ['verléier net de Courage, et kommen nees besser Zäiten!']}
LOD.update(p for l in EN_LIGNE.values() for p in l) if isinstance(LOD, (set, dict)) else LOD.extend(p for l in EN_LIGNE.values() for p in l)
pages, SURS = [], set()
SUJETS.update({'Un an de Tom': ('randonneur', '#C9853A', 25), 'Neuf façons de réagir': ('bulle', '#C41627', 25), 'Dire dans quel but': ('sablier', '#C41627', 21), 'Six buts à retrouver': ('colle', '#FFC72E', 24), 'Le « ze » qui se glisse': ('calendrier', '#C41627', 24), 'Un vœu pour chacun': ('cadeau', '#C41627', 25),
               'Six personnes, six habitudes': ('micro', '#C41627', 24), 'Votre page de carnet': ('livre', '#C41627', 24), 'Douze phrases à trou': ('crayon', '#E8A02E', 25)})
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
def bout(t, *phrases):
    """Un morceau de phrase, ou une forme : il doit se lire tel quel dans le LOD."""
    assert any(t.lower() in e.lower() for e in LOD), t
    SURS.add(t); return t
LB = lambda t, st='': f'<b class="lb"{f" style={chr(34)}{st}{chr(34)}" if st else ""}>{t}</b>'
def deux_col(l): return ''.join(f'<p>{LB(ph(a))}<small>{b}</small></p>' for a, b in l)

# 1 couverture : un carnet ouvert, et l'année qui s'en lève comme dans un livre animé
def carnet(x, y, k):
    pg = 'M0 0C-14-7-46-8-78-1L-92 40C-58 31-18 33 0 42Z'; pd = 'M0 0C14-7 46-8 78-1L92 40C58 31 18 33 0 42Z'
    o = '<ellipse cy="42" rx="98" ry="8" fill="#0A1020" opacity=".5" filter="url(#uflou)"/>' + pose('M-82-2Q-40-10 0-3Q40-10 82-2L97 45Q50 36 0 48Q-50 36-97 45Z', '#C41627')
    for d in (3.2, 1.6): o += f'<g transform="translate(0 {d})"><path d="{pg}{pd}" fill="#E3D3AE" stroke="#C9B587" stroke-width=".4"/></g>'
    o += f'<path d="{pg}{pd}" fill="#FFFBF0" stroke="#D9C9A5" stroke-width=".4"/><path d="M0 0C-3-1.6-5-2.4-8-3.2L-9 37C-6 38-3 40 0 42C3 40 6 38 9 37L8-3.2C5-2.4 3-1.6 0 0Z" fill="#7A5A2A" opacity=".22"/><path d="M0 0V42" stroke="#A98F5F" stroke-width=".7"/>'
    for i in range(4):   # à gauche des lignes écrites, à droite des cases dont deux sont cochées
        a = 8 + i * 7.2; e = a * .34
        o += f'<path d="M{-74-e:.1f} {a}C{-56-e*.7:.1f} {a-3.6} {-40-e*.5:.1f} {a-3.8} {-24-(i%2)*9} {a-2.6}" fill="none" stroke="#3B4FA8" stroke-width="1.2" stroke-linecap="round"/>'
        o += f'<path d="M{26+e*.2:.1f} {a-5}l5 -.2l.8 4.6l-5 .2Z" fill="#fff" stroke="#6B2A5E" stroke-width=".9"/><path d="M{38+e*.3:.1f} {a-2.6}C{50+e*.5:.1f} {a-3.6} {60+e*.7:.1f} {a-3} {72-(i%2)*8+e:.1f} {a-.8}" fill="none" stroke="#3B4FA8" stroke-width="1.2" stroke-linecap="round"/>'
        if i < 2: o += f'<path d="M{27+e*.2:.1f} {a-3.4}l2 2.4l4.6 -6" fill="none" stroke="#C41627" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round"/>'
    return f'<g transform="translate({x} {y}) scale({k})">{o}</g>'
def an(x, y, pt, l):
    t = lambda a: f'<text x="{x}" y="{y}" text-anchor="middle" font-size="{pt}" font-weight="700" textLength="{l}" lengthAdjust="spacingAndGlyphs" style="font-family:Lora;font-variant-numeric:lining-nums" {a}>{AN}</text>'
    return ('<g transform="translate(2.4 2.6)">' + t('fill="#0A1020" opacity=".55" filter="url(#uflou)"') + '</g><g transform="translate(.8 1.4)">' + t(f'fill="{TRANCHE}" stroke="{TRANCHE}" stroke-width=".8"') + '</g>'
            + t('fill="#FFE9A6"') + '<g transform="translate(.5 .6)">' + t('fill="#F5B92E"') + '</g>' + t('fill="url(#ugrain)" opacity=".13" style="mix-blend-mode:multiply"'))
def stylo(x, y, k, r):
    """Un stylo-plume, la plume vers le bas."""
    return f'<g transform="translate({x} {y}) rotate({r}) scale({k})">' + pose('M-3.4-46Q0-50 3.4-46V-14H-3.4Z', '#0E5C73') + pose('M-3.8-14H3.8L2.8 2H-2.8Z', '#123C4B') + plat('M-3.8-16H3.8V-13.4H-3.8Z', '#F5B92E') + pose('M-2.6 2H2.6L0 13Z', '#F5B92E') + fil('M0 5V11', '#7A4A22', .5) + fil('M2.2-44V-30', '#F5B92E', 1) + '</g>'
SURS.add('Gutt Virsätz'); assert any('gutt Virsätz' in e for e in LOD)
pages.append(couverture(('#4A2444', '#FFD76A', '#FFF3E0'), 'Niveau B1', 'Le magazine pour discuter en luxembourgeois', f'Hors-série · Janvier {AN} · Gratuit', 'Gutt Virsätz', ['Promettre, conseiller, encourager', 'Dire dans quel but', 'Six habitudes à écouter'], 'neimenster_nouvelan_haut', 0,
    '<path d="M-4 262C40 254 80 260 120 256S190 258 214 254V301H-4Z" fill="#0A1020" opacity=".3"/><path d="M-4 264C40 256 80 262 120 258S190 260 214 256V301H-4Z" fill="#F4F7FF"/>' + carnet(105, 238, .98) + an(105, 236, 58, 150) + stylo(176, 268, .95, 62)))

# 2 édito et sommaire
SOM = [(3, 'Un an de Tom', 'Une résolution, de janvier à octobre'), (4, 'Pour ou contre', 'Les bonnes résolutions'), (5, 'Conseiller, encourager', 'Neuf façons de réagir'), (6, 'La règle du numéro', 'Dire dans quel but'), (7, 'À vous de relier', 'Six buts à retrouver'), (8, 'Annoncer un projet', 'Le « ze » qui se glisse'), (9, 'Le bon ton', 'Un vœu pour chacun'),
       (10, 'Lecture', "Le premier jour de l'année"), (12, "À l'écoute", 'Six personnes, six habitudes'), (13, "À vous d'écrire", 'Votre page de carnet'), (14, 'Mots croisés et solutions', 'Douze phrases à trou'), (15, 'La carte du numéro', 'Literatur, et la Hohllay'), (16, 'Notre application', 'Le défi du numéro')]
pages.append('<div class="colonne">' + decor('neimenster_nouvelan_haut', 'width:100%;height:100%;display:block', '6% 100%') + svg('0 0 70 297', pp(LEA, 34, 293, 1.1, geste='montrer'), 'position:absolute;inset:0;width:70mm;height:297mm') + '</div>' + boite(76, 16, 122, 52, '<div class="moien">Moien !</div><p class="gd">Une nouvelle année, une page blanche. Que voulez-vous changer, apprendre, arrêter ? Ce hors-série vous donne les mots pour le promettre, en douter, puis encourager les autres à tenir bon.</p>')
 + boite(76, 68, 122, 157, ''.join(f'<div class="som"><b><span>{p}</span></b><div><strong>{t}</strong><span>{s}</span></div></div>' for p, t, s in SOM), 'serre treize')
 + boite(10, 18, 52, 92, "<h2>Vous saurez</h2><ul><li>annoncer un projet</li><li>dire dans quel but</li><li>conseiller, encourager</li><li>choisir un vœu</li><li>suivre une voix à vitesse normale</li></ul>", 'clair')
 + boite(10, 118, 52, 112, f"<h2>Mode d'emploi</h2><p>{LB('En rouge')}, le luxembourgeois. <b>Chaque phrase vient du dictionnaire officiel</b>, au mot près.</p><p>Lisez d'abord sans la traduction.</p><p>Le crayon <span class='cr'>✎</span> signale un exercice. Solutions page 14, ou au bas de la page.</p><p>Un mot à chercher : <b>lod.lu</b></p>", 'clair')
 + mentions(228, 52, "Phrases, mots et voix : Lëtzebuerger Online Dictionnaire, Zenter fir d'Lëtzebuerger Sprooch (CC0). Pictogrammes : domaine public et CC0.", 'Lora et Source Sans 3', 76, 122, 'oursclair'))
SURS.add('En rouge')

# 3 un an de Tom : la Fierkelsmaart est une demande de Medhi (dimanche 4 avril 2027)
FEUIL = [('Janvier', 'Tom veut courir un marathon.', 'op Neijoerschdag huelen ech ëmmer eng ganz Rei gutt Virsätz', "Le jour de l'An, je prends toujours toute une série de bonnes résolutions."),
         ('Février', 'Premier essai, premières courbatures.', 'ech brauch méi Training, fir nees a Form ze kommen', "J'ai besoin de plus d'entraînement pour retrouver la forme."),
         ('Avril', 'Dimanche 4, il préfère la Fierkelsmaart de Rambrouch.', 'ech muss eng Paus maachen, fir zou mer ze kommen', 'Je dois faire une pause pour retrouver mes esprits.'),
         ('Juin', 'Il veut tout arrêter. Léa répond :', 'verléier däi Courage net, dat do geet och eriwwer', 'Ne perds pas courage, cela passera aussi.'),
         ('Septembre', 'Il court enfin trente kilomètres.', 'elo hues de et bal gepackt, zéi duerch!', 'Tu y es presque, tiens bon !'),
         ('Octobre', "L'arrivée, vue par Léa :", "nom Marathon hat hien d'Zong um Guidon", 'Après le marathon, il tirait la langue.')]
assert __import__('datetime').date(AN, 4, 4).weekday() == 6
MOTSF = [('Virsaz', 'la résolution'), ('Training', "l'entraînement"), ('Form', 'la forme'), ('Paus', 'la pause'), ('Courage', 'le courage'), ('Marathon', 'le marathon')]
for w, _ in MOTSF: SURS.add(article(w)); assert trouve(TRAD, w), w
BUTS = [i for i, x in enumerate(FEUIL) if ', fir ' in x[2]]; assert BUTS == [1, 2]
pages.append(rub("L'histoire", 'Un an de Tom', "Une résolution, c'est facile en janvier. Suivez celle de Tom, mois par mois.")
 + boite(12, 60, 124, 176, ''.join(f'<div class="ep an"><b>{m}</b><div><em>{n}</em>{LB(ph(a))}<small>{b}</small></div></div>' for m, n, a, b in FEUIL))
 + boite(142, 64, 56, 88, '<h2>Les mots clés</h2><table class="voc un">' + ''.join(f'<tr><td><b class="lb">{article(a)}</b><small>{b}</small></td></tr>' for a, b in MOTSF) + '</table>', 'jaune')
 + boite(142, 162, 56, 74, "<h2>Sur le guidon</h2><p style=\"margin:0\">En luxembourgeois, le coureur épuisé a « la langue sur le guidon », même sans vélo. L'histoire de Tom est inventée, l'image est bien du dictionnaire.</p>", 'clair')
 + boite(12, 244, 186, 37, '<h2><span class="cr">✎</span> Dans quel but ?</h2><p>Deux des six phrases disent un but. De quels mois sont-elles ?</p><div class="reg3" style="grid-template-columns:1fr 1fr"><p class="lig" style="margin:0"><i></i></p><p class="lig" style="margin:0"><i></i></p></div>', 'exo'))

# 4 pour ou contre
POUR = [("Sport ass e wichtege Faktor fir d'Gesondheet", 'Le sport est un facteur important pour la santé.'), ('eis Kanner hunn dat erreecht, wat se sech virgeholl haten', "Nos enfants ont atteint ce qu'ils s'étaient fixé."), ('am Alter huet hien et nach fäerdegbruecht, seng schlecht Gewunnechten ofzeleeën', "Même âgé, il a réussi à abandonner ses mauvaises habitudes.")]
CONTRE = [('et ass näischt méi vergänglech ewéi déi gutt Virsätz', "Rien n'est plus éphémère que les bonnes résolutions."), ('mäi Papp wollt schonn dacks ophale mat fëmmen, mee et bleift ëmmer beim Virsaz', "Mon père a souvent voulu arrêter de fumer, mais il en reste toujours à l'intention."), ('déi Problemer kënnen net all vun haut op muer eliminéiert ginn', "Ces problèmes ne peuvent pas tous disparaître du jour au lendemain.")]
AVIS = [('ech fannen, däi Plang ass vill ze riskant', 'Je trouve ton projet bien trop risqué.'), ('du bass och menger Meenung, gelldu?', "Toi aussi, tu es de mon avis, n'est-ce pas ?"), ('wann s de mer e Géigebeispill nenns, dann änneren ech meng Meenung', "Donne-moi un contre-exemple, et je change d'avis.")]
col = lambda x, t, l, cls: boite(x, 118, 90, 90, f'<h2>{t}</h2>' + deux_col(l), 'avis ' + cls)
pages.append(rub('Pour ou contre', 'Les bonnes résolutions', "Tous les ans, on promet. Est-ce que cela sert à quelque chose ?", h=97, pos='50% 100%',
      corps=pp(LEA, 22, 104, .92) + pp(TOM, 46, 104, .92, geste='salut') + pp(VEND, 160, 104, .92, inv=True) + pp(DAME, 184, 104, .92, inv=True))
 + bulle(f'{LB(ph("iess dach net ëmmer dat selwecht, probéier emol eppes Neies!"))}<small>Ne mange pas toujours la même chose, essaie du nouveau !</small>', 'left:60mm;bottom:236mm;width:86mm', 210, 297, (66, 61), (72.5, 61), (56.8, 77.5), (0, -1))
 + bulle(f'{LB(ph("meng Ziler sinn ze vill ambitiéis, ech kann se net erreechen"))}<small>Mes buts sont trop ambitieux, je ne peux pas les atteindre.</small>', 'right:66mm;top:66mm;max-width:74mm', 210, 297, (144, 71), (144, 77), (150, 75.5), (-1, 0))
 + col(12, 'Pour', POUR, 'pour') + col(108, 'Contre', CONTRE, 'contre')
 + boite(12, 218, 90, 63, '<h2>Pour discuter</h2>' + deux_col(AVIS), 'jaune avis')
 + boite(108, 218, 90, 63, '<h2><span class="cr">✎</span> Et vous ?</h2><p>Tenez-vous vos résolutions ? Répondez à une phrase de chaque colonne, puis écrivez votre avis :</p>' + '<p class="lig"><i></i></p>' * 2 + '<p class="src">Phrases du dictionnaire officiel. Le débat est imaginaire.</p>', 'exo'))

# 5 conseiller, encourager
CONS = [('du solls dech méi gesond ernären!', 'Tu devrais manger plus sainement !'), ('huel der net méi vir, wéi s de packs', 'Ne te fixe pas plus que tu ne peux tenir.'), ('huel der Zäit, fir deng Entscheedung ze iwwerdenken!', 'Prends le temps de réfléchir à ta décision !')]
ENC = [('nach e puer Hëff, dann hu mer et gepackt!', 'Encore un petit effort et on y est !'), ('ech bewonneren deng Gedold!', "J'admire ta patience !"), ('verléier net de Courage, et kommen nees besser Zäiten!', 'Ne perds pas courage, des jours meilleurs reviendront !')]
SEC = [('maach dir keng Illusiounen!', 'Ne te fais pas d\'illusions !'), ('huel keng esou grouss Schrëtt, ech kommen net no!', 'Ne fais pas de si grands pas, je ne te suis plus !'), ('mir hu laang genuch theoretiséiert, elo ass Zäit fir ze handelen!', "Assez de théorie, il est temps d'agir !")]
QUE = [('et fält mir meeschtens schwéier, eng Entscheedung ze treffen', "J'ai presque toujours du mal à prendre une décision."), ('ech kréie mech haut einfach net motivéiert fir opzestoen', "Aujourd'hui, je n'arrive vraiment pas à me motiver pour me lever.")]
band = lambda y, t, l, cls: boite(12, y, 186, 38, f'<h2>{t}</h2><div class="tri">' + deux_col(l) + '</div>', 'avis ' + cls)
IMP = {w: IDENT[k]['v']['imp'] for w, k in (('huelen', 'HUELEN1'), ('maachen', 'MAACHEN1'))}
assert IMP['huelen'] == 'huel!|huelt!' and IMP['maachen'].startswith('maach (dech)!|maacht')
pages.append(rub('Conseiller, encourager', 'Neuf façons de réagir', "Un ami vous confie sa résolution. Vous pouvez le guider, le porter ou le bousculer un peu.")
 + band(64, 'Conseiller', CONS, 'mais') + band(110, 'Encourager', ENC, 'pour') + band(156, 'Bousculer', SEC, 'contre')
 + boite(12, 204, 128, 77, '<h2><span class="cr">✎</span> On se confie à vous… réagissez !</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{LB(ph(a))}<br><small>{b}</small></p><p class="lig"><i></i></p>' for a, b in QUE), 'exo')
 + boite(146, 204, 52, 77, f"<h2>Tu ou vous ?</h2><p>À un ami : {LB(mot('huel'))}, {LB(mot('maach'))}. Le verbe tout nu.</p><p>À quelqu'un que vous vouvoyez : {LB(mot('huelt'))}, {LB(mot('maacht'))}.</p><p style='margin:0'>Il suffit d'un <b>t</b>.</p>", 'jaune'))

# 6 la règle
REGLE = [('fir … ze', 'pour', 'ech brauch aacht Stonne Schlof, fir fit ze sinn', ('fir', 'ze sinn'), "J'ai besoin de huit heures de sommeil pour être en forme."),
         ('ouni … ze', 'sans', 'hien ass laanschtgaangen, ouni Moien ze soen', ('ouni', 'ze soen'), 'Il est passé sans dire bonjour.'),
         ('En tête', 'le but passe devant', "fir meng Fitness bäizebehalen, ginn ech dräi Mol d'Woch lafen", ('Fir', 'ginn'), 'Pour garder la forme, je vais courir trois fois par semaine.'),
         ('En un mot', 'le « ze » se glisse', "huel d'Schéier, fir de Pak opzeschneiden!", ('fir', 'opzeschneiden'), 'Prends les ciseaux pour ouvrir le paquet !')]
EXO = [('mir hunn net genuch Suen, fir eis en Haus ze kafen', 'fir', "Nous n'avons pas assez d'argent pour nous acheter une maison."), ('et ass Zäit, fir endlech déi fälleg Decisioun ze huelen', 'fir', "Il est temps de prendre enfin la décision attendue."),
       ('hien huet säi Liewe riskéiert, fir aner Leit ze retten', 'fir', "Il a risqué sa vie pour en sauver d'autres."), ('du bass nach ze jonk, fir eleng an d\'Vakanz ze fueren!', 'fir', 'Tu es encore trop jeune pour partir seul en vacances !')]
def coupe(p, w):
    q = ph(p); a, b = q.split(f' {w} ', 1); mots = b.rstrip('.!').split(); random.seed(p); m2 = mots[:]
    while m2 == mots or m2[-1] == mots[-1]: random.shuffle(m2)
    debut = f'{a} {w}'; SURS.add(debut); [SURS.add(x) for x in mots]; return debut, m2, b
FINS = [coupe(p, w) for p, w, _ in EXO]
def marque(p, g):
    q = ph(p)
    for x in g: assert q.count(x) >= 1, (x, q); q = re.sub(rf'(?<!\w){re.escape(x)}(?!\w)', f'<span class="vb">{x}</span>', q, count=1)
    return q
for w in ('fir', 'ouni', 'ze', 'fir datt', 'fir … ze', 'ouni … ze'): SURS.add(w)
def exemple(t, fr, p, g, trad): return f'<div><b class="{"lb" if "…" in t else "tt"}">{t}</b><span>{fr}</span><p class="lb">{marque(p, g)}</p><small>{trad}</small></div>'
pages.append(rub('La règle du numéro', 'Dire dans quel but', "Pourquoi le faites-vous ? Ouvrez avec <b>fir</b>, fermez avec <b>ze</b> et l'infinitif. Le reste se range entre les deux.")
 + boite(12, 57, 186, 110, ''.join(exemple(*x) for x in REGLE), 'quatre')
 + boite(12, 177, 58, 104, f"<h2>Trois repères</h2><p><b>Une virgule</b> sépare toujours les deux morceaux.</p><p><b>Le but en premier ?</b> Le verbe suit aussitôt la virgule : {LB(mot('ginn ech'))}.</p><p style='margin:0'><b>Une seule personne</b> agit : {LB('fir … ze')}. S'il y en a deux, il faut {LB('fir datt')} et un verbe conjugué au bout.</p>", 'jaune')
 + boite(76, 177, 122, 87, '<h2><span class="cr">✎</span> Remettez la fin dans l\'ordre</h2>' + ''.join(f'<p class="q1">{f"<b>{i}.</b> " + LB(d)} <span class="mel">{" · ".join(m2)}</span></p><p class="lig"><i></i></p>' for i, (d, m2, _) in enumerate(FINS, 1)), 'exo rem')
 + boite(76, 266, 122, 15, '<div>' + ' &nbsp; '.join(f'<b>{i}</b> {b}' for i, (_, _, b) in enumerate(FINS, 1)) + '</div>', 'inv'))

# 7 relier
REL = [('am Wanter doen ech en Jogging un,', 'fir lafen ze goen', "L'hiver, je mets un survêtement pour aller courir."), ('ech huelen all Dag Vitaminnen,', 'fir mäin Immunsystem ze stäerken', 'Je prends chaque jour des vitamines pour renforcer mes défenses.'), ("d'Ae brauchen eng Zäit,", "fir sech un d'Donkelheet ze gewinnen", "Les yeux ont besoin d'un moment pour s'habituer à l'obscurité."),
       ('ech kache Waasser,', 'fir mer en Téi ze maachen', "Je fais bouillir de l'eau pour me préparer un thé."), ("d'Äisschicht um Séi ass ze dënn,", 'fir Schlittschong ze fueren', 'La glace du lac est trop fine pour faire du patin.'), ('ech hunn net dee richtege Koll,', "fir d'Vas ze pechen", "Je n'ai pas la bonne colle pour réparer le vase.")]
for a, b, _ in REL: lod(f'{a} {b}'); SURS.update({a[0].upper() + a[1:], b})
OD = [4, 2, 5, 0, 3, 1]; CLE = {k: 'ABCDEF'[i] for i, k in enumerate(OD)}
maj = lambda a: a[0].upper() + a[1:]
SUI = [('ech sinn an engem Cours', 'fir', 'Je suis un cours pour…'), ('ech hu keng Zäit', 'fir', "Je n'ai pas le temps de…"), ('ech bräicht', '', 'Il me faudrait… pour…')]
pages.append(rub('À vous de relier', 'Six buts à retrouver', "Chaque action a perdu son but. Le sens vous guide : à quoi sert ce que l'on fait ?")
 + boite(12, 62, 186, 122, '<h2><span class="cr">✎</span> Reliez les deux moitiés</h2><div class="moit"><div>' + ''.join(f'<p><b class="nn">{i}</b>{LB(maj(a))}<u></u></p>' for i, (a, _, _) in enumerate(REL, 1)) + '</div><div>' + ''.join(f'<p><u></u>{LB(REL[k][1])}<b class="nn">{"ABCDEF"[i]}</b></p>' for i, k in enumerate(OD)) + '</div></div>', 'exo')
 + boite(12, 194, 122, 87, '<h2><span class="cr">✎</span> Continuez librement</h2>' + ''.join(f'<p style="margin:0;line-height:1.2">{LB(bout(maj(a)))}' + (f', {LB(w)}…' if w else '…') + f'<br><small>{f}</small></p><p class="lig"><i></i></p>' for a, w, f in SUI), 'exo')
 + boite(140, 194, 58, 87, f"<h2>Avant de rendre</h2><p>Y a-t-il <b>une virgule</b> avant {LB('fir')} ?</p><p>Le {LB('ze')} est-il <b>juste avant</b> l'infinitif ?</p><p style='margin:0'>L'infinitif est-il <b>le dernier mot</b> ?</p>", 'jaune'))

# 8 annoncer un projet
PROJ = [('ech hu wëlles, dëst Joer de Marathon matzelafen', ('Ech hu wëlles',), "J'ai l'intention de courir le marathon cette année."), ('ech hu vir, dësen Dossier haut ofzeschléissen', ('Ech hu vir',), "J'ai prévu de boucler ce dossier aujourd'hui."),
        ("ech hu mer virgeholl, iwwer d'Feierdeeg weider näischt ze maachen, ewéi ze chillen", ('Ech hu mer virgeholl',), 'Je me suis donné pour objectif de ne rien faire d\'autre que me détendre pendant les fêtes.'), ('mäi Prinzip ass et, mueres matzäit opzestoen', ('Mäi Prinzip ass et',), 'Mon principe est de me lever de bonne heure le matin.')]
SEP = [('ufänken', 'unzefänken', 'commencer, allumer'), ('mathuelen', 'matzehuelen', 'emporter'), ('zoumaachen', 'zouzemaachen', 'fermer'), ('opmaachen', 'opzemaachen', 'ouvrir'), ('ausnotzen', 'auszenotzen', 'profiter de')]
SEPX = [("hues du e Fixspoun, fir d'Käerz unzefänken?", 0, 'As-tu une allumette pour allumer la bougie ?'), ('an der Hetz hat ech vergiess, e Prabbeli matzehuelen', 1, "Dans la précipitation, j'avais oublié de prendre un parapluie."), ("hëllefs de mer, d'Lueden zouzemaachen?", 2, "Tu m'aides à fermer les volets ?"),
        ('ech sichen e Partner, fir e Geschäft opzemaachen', 3, 'Je cherche un associé pour ouvrir un magasin.'), ('et ass onverzeilech, esou eng Chance net auszenotzen!', 4, 'Ne pas profiter d\'une telle chance, c\'est impardonnable !')]
for a, b, _ in SEP: mot(a); mot(b)
for w in ('ophalen', 'opzehalen', 'op', 'halen'): mot(w)
def trou2(p, w):
    q = ph(p); a, b = re.split(rf'(?<!\w){w}(?!\w)', q, maxsplit=1, flags=re.I); SURS.update({nu(a), nu(b)}); return f'<b class="lb">{a.strip()}</b> <i></i>' + (f' <b class="lb">{b.strip()}</b>' if re.search(r'\w', b) else f'<b>{b.strip()}</b>')
pages.append(rub('Annoncer un projet', 'Le « ze » qui se glisse', "Quatre débuts pour un projet. Le verbe attend au bout, avec son <b>ze</b> devant, ou dedans.")
 + boite(12, 58, 186, 88, ''.join(f'<div><p class="lb">{marque(p, g)}</p><small>{f}</small></div>' for p, g, f in PROJ), 'quatre petit')
 + boite(12, 154, 66, 127, f"<h2>Dedans</h2><p>Certains verbes sont faits de deux morceaux. Le {LB('ze')} se met entre les deux, et le tout s'écrit en un mot.</p><p class='formule'>{LB(mot('op'))} + {LB('ze')} + {LB(mot('halen'))}<br>{LB(mot('opzehalen'))}</p>" + '<table class="voc sep">' + ''.join(f'<tr><td><b class="lb">{a}</b><small>{c}</small></td><td><b class="lb">{b}</b></td></tr>' for a, b, c in SEP[:1] + SEP[1:2]) + "</table><p style='margin:1.4mm 0 0'>Attention au premier : {0} prend un <b>n</b> devant le <b>z</b>.</p>".format(LB('ufänken')), 'jaune')
 + boite(84, 154, 114, 127, '<h2><span class="cr">✎</span> Glissez le « ze »</h2>' + ''.join(f'<p class="lig tr" style="margin:0"><b>{i}</b> {trou2(p, SEP[k][1])}</p><p style="margin:0 0 2.2mm 7mm"><small>{LB(SEP[k][0])}. {f}</small></p>' for i, (p, k, f) in enumerate(SEPX, 1)), 'exo tonex sepx'))

# 9 le bon ton : des vœux
TON = [('ech wënschen der, datt deng Dreem sech eng Kéier erfëllen', 'der', 'À une amie. Je te souhaite que tes rêves se réalisent un jour.'), ("mir wënschen Iech e gudde Rutsch an d'neit Joer!", 'Iech', 'À votre directrice. Nous vous souhaitons un bon passage au nouvel an !'), ('ech wënschen iech all eng gutt Hënt!', 'iech', 'À vos amis, en partant. Je vous souhaite à tous une bonne nuit !'), ('ech wënschen der eng erhuelsam Vakanz', 'der', 'À votre frère. Je te souhaite des vacances reposantes.')]
SIT = [('Une amie fête ses quarante ans.', 'eis beschte Gléckwënsch fir däi Gebuertsdag!'), ('Vous quittez le bureau, le 23 décembre.', 'schéi Feierdeeg an e gudde Rutsch!'), ('Vous servez vos invités.', 'ech wënschen Iech e gudden Appetit!'), ('Un voisin de 80 ans a fini sa course.', 'an deem Alter nach e Marathon ze lafen, chapeau!'), ('Vous offrez une petite plante.', 'e Kléiblat mat véier Blieder bréngt Gléck')]
OS = [3, 0, 4, 1, 2]; CS = {k: 'abcde'[i] for i, k in enumerate(OS)}
def trou3(p, w):
    q = ph(p); a, b = re.split(rf'(?<!\w){w}(?!\w)', q, maxsplit=1); SURS.update({nu(a), nu(b)}); return f'<b class="lb">{a.strip()}</b> <i></i>' + ('' if b[:1] == ',' else ' ') + f'<b class="lb">{b.strip()}</b>'
pages.append(rub('Le bon ton', 'Un vœu pour chacun', "À qui parlez-vous ? Un petit mot change tout, et parfois une seule majuscule.")
 + boite(12, 62, 122, 104, '<h2><span class="cr">✎</span> Complétez</h2>' + ''.join(f'<p class="lig tr" style="margin:0"><b>{i}</b> {trou3(p, w)}</p><p style="margin:0 0 3mm 7mm"><small>{f}</small></p>' for i, (p, w, f) in enumerate(TON, 1)), 'exo tonex court')
 + boite(140, 62, 58, 104, f"<h2>Te, vous, vous</h2><p>{LB(mot('der'))}<br>à une personne que vous tutoyez</p><p>{LB(mot('iech'))}<br>à plusieurs personnes que vous tutoyez</p><p style='margin:0'>{LB(mot('Iech'))}<br>à une ou plusieurs personnes que vous vouvoyez : la majuscule est obligatoire</p>", 'jaune')
 + boite(12, 176, 186, 105, '<h2><span class="cr">✎</span> Que dites-vous ?</h2><div class="situ"><div>' + ''.join(f'<p><b class="nn">{i}</b>{a}<i></i></p>' for i, (a, _) in enumerate(SIT, 1)) + '</div><div>' + ''.join(f'<p><b class="nn">{"abcde"[i]}</b>{LB(ph(SIT[k][1]))}</p>' for i, k in enumerate(OS)) + '</div></div>', 'exo'))

# 10-11 lecture : le récit est en français, chaque phrase luxembourgeoise vient du LOD
P = lambda p: LB(ph(p))
RECIT = [('Le matin', "Huit heures. Dehors, il neige. Léa est déjà dans la cuisine. " + P('ech presse mer all Moien eng Orange aus') + " Tom arrive, les cheveux en bataille. Lui préfère le sucré. " + P('mueres beim Kaffi iessen ech dacks eng Hunnegschmier')),
         ('À midi', "Toute la famille est autour de la table. " + P("mir sinn op Neijoerschdag bei d'Famill wënsche gaangen") + " On s'embrasse, on parle fort, on reprend du dessert. " + P("iwwer d'Feierdeeg hu mer eis schéin de Wampes gelueden")),
         ("L'après-midi", "Il reste une visite, toujours la même. " + P('Neijoerschdag komme mer net laanscht eng kleng Visitt bei der Tatta am Altersheem') + " Là-bas, un visiteur raconte fièrement : " + P('meng Groussmamm mécht nach all Dag eng hallef Stonn Gymnastik') + " Tom se tait. Lui n'a pas couru depuis l'été."),
         ('Le soir', "Léa ouvre un carnet neuf. " + P('ech schreiwen am léifste mat bloer Tënt') + " Sur la première page, elle note un vieux rêve. " + P('ech dreeme scho laang dovunner, fir eng Kéier eng Weltrees ze maachen'))]
GLO = [('ech presse', 'je presse'), ('Hunnegschmier', 'une tartine au miel'), ('wënsche gaangen', 'allés présenter nos vœux'), ('Feierdeeg', 'les fêtes'), ('de Wampes', 'la panse'), ('gelueden', 'chargé, rempli'), ('net laanscht', "sans pouvoir l'éviter"), ('Tatta', 'la tante'), ('Altersheem', 'la maison de retraite'), ('Tënt', "l'encre"), ('dreeme', 'rêve'), ('Weltrees', 'un tour du monde')]
QL = [('Que presse Léa chaque matin ?', 'eng Orange'), ('Que mange souvent Tom ?', 'eng Hunnegschmier'), ('Où habite la tante ?', 'am Altersheem'), ('Avec quoi Léa aime-t-elle écrire ?', 'mat bloer Tënt'), ('De quoi rêve-t-elle ?', 'eng Weltrees')]
pages.append(rub('Lecture', "Le premier jour de l'année", h=109, corps=pp(TOM, 74, 104, 1, geste='salut') + pp(LEA, 132, 104, 1, inv=True), pos='50% 100%')
 + boite(12, 118, 122, 164, ''.join(f'<h3>{a}</h3><p>{b}</p>' for a, b in RECIT), 'recit')
 + boite(140, 122, 58, 150, '<h2>Les mots nouveaux</h2><table class="voc un">' + ''.join(f'<tr><td><b class="lb">{bout(a)}</b><small>{b}</small></td></tr>' for a, b in GLO) + '</table>', 'clair glo'))
pages.append(bandeau(92, corps=pp(DAME, 58, 86, .95) + pp(LEA, 150, 86, .95, inv=True, geste='parler'), pos='50% 80%')
 + boite(12, 100, 186, 84, '<h2><span class="cr">✎</span> Répondez avec les mots du texte</h2>' + ''.join(f'<p class="lig">{i}. {q} <i></i></p>' for i, (q, _) in enumerate(QL, 1)), 'exo')
 + boite(12, 194, 122, 87, "<h2><span class=\"cr\">✎</span> Et votre 1er janvier ?</h2><p>Racontez-le, du réveil au coucher.</p>" + ''.join(f'<p class="lig">{LB(bout(a))} <i></i></p>' for a in ['Moies', 'Mëttes', 'Nomëttes', 'Owes']), 'exo')
 + boite(140, 194, 58, 87, f"<h2>Le ventre plein</h2><p>{LB(bout('de Wampes'))}, c'est la panse. Le mot est familier : gardez-le pour la famille et les amis.</p><p style='margin:0'>Et {LB(bout('schéin'))}, « joli », veut dire ici « bien, sérieusement ».</p>", 'jaune'))

# 12 à l'écoute
SONS = [('ech gi reegelméisseg an de Fitness, fir a Form ze bleiwen', 'Form', 'la salle de sport', 'Je vais régulièrement à la salle de sport pour rester en forme.', '4791a9bd781e0f0c1d626009439489e0'),
        ('sonndes schlofen ech ëmmer aus', 'schlofen', 'la grasse matinée', 'Le dimanche, je fais toujours la grasse matinée.', 'ba782fb97a5a0d40e9eafb8062f9507f'),
        ('ech drénken all Dag zwee Liter Waasser', 'Waasser', 'deux litres par jour', "Je bois deux litres d'eau par jour.", 'e5a89b5285c3072ade5b50ac2a6280da'),
        ('mäi Papp huet sech virgeholl, mam Fëmmen opzehalen', 'opzehalen', 'le tabac', "Mon père s'est promis d'arrêter de fumer.", 'cfb71369d8c9c099d5b3dd9a32b08b5d'),
        ('fir mäi Gehier ze trainéieren, maachen ech all Dag e Kreuzworträätsel', 'Gehier', 'un jeu pour la tête', "Pour entraîner mon cerveau, je fais chaque jour des mots croisés.", '0732c81718a27fd8cb6f39f3715340b0'),
        ("d'Nopesch geet all Dag mat hirem Puddel an de Park spadséieren", 'Park', 'une promenade à deux', 'La voisine va chaque jour se promener au parc avec son caniche.', '95ac601dc23d85436ee102fdec71b35c')]
ADRESSE = 'https://famibelle.github.io/LuxKeyb/magazine/ecoute-b1-hs2027.html'
ordre = [4, 1, 5, 2, 0, 3]
pages.append(rub("À l'écoute", 'Six personnes, six habitudes', "Une seule voix, à vitesse normale. Écoutez <b>avant</b> de lire : c'est là que l'oreille travaille.")
 + boite(12, 62, 70, 74, '<h2>Scannez, écoutez</h2><div class="ecou">' + qr(ADRESSE, 'écouter les six phrases') + '</div><p class="pt">Vingt secondes en tout. Réécoutez autant que vous voulez.</p>', 'jaune')
 + boite(88, 62, 110, 74, '<h2><span class="cr">✎</span> 1. De quoi parle-t-on ?</h2><p>Écrivez le numéro de la phrase.</p><div class="num">' + ''.join(f'<p><i></i>{SONS[k][2]}</p>' for k in ordre) + '</div>', 'exo')
 + boite(12, 146, 186, 84, '<h2><span class="cr">✎</span> 2. Quel mot entendez-vous ?</h2>' + ''.join(f'<p class="lig tr"><b>{i}</b> {trou2(p, w)}</p>' for i, (p, w, *_) in enumerate(SONS, 1)), 'exo')
 + boite(12, 238, 186, 43, '<div><p><b>1.</b> ' + ' · '.join(f'{SONS[k][2]} : <b>{k+1}</b>' for k in ordre) + '</p><p style="margin:0"><b>2.</b> ' + ' '.join(f'<b>{i} {w}.</b> {f}' for i, (_, w, _, f, _) in enumerate(SONS, 1)) + '</p></div>', 'inv'))

# 13 écrire
KIT = [('Le projet', [('eis Gemeng bitt neierdéngs Owescoursen un, fir Lëtzebuergesch ze léieren', 'Notre commune propose depuis peu des cours du soir pour apprendre le luxembourgeois.'), ('ech hu wëlles, en Handwierk ze léieren', "J'ai l'intention d'apprendre un métier manuel.")]),
       ('Le rythme', [('ech maache mindestens zweemol an der Woch Sport', 'Je fais du sport au moins deux fois par semaine.'), ('ech schreiwen deen Datum direkt a mäin Agenda', 'Je note cette date tout de suite dans mon agenda.')]),
       ("L'obstacle", [('ech haassen et, owes spéit nach erauszegoen!', 'Je déteste sortir tard le soir !')])]
PLAN = [('Que voulez-vous faire cette année ?', 3), ('Dans quel but ? Avec fir… ze.', 4), ('Quand, et combien de fois ?', 3), ("Qu'est-ce qui pourrait vous arrêter ?", 3), ('Un mot pour vous encourager.', 2)]
pages.append(rub("À vous d'écrire", 'Votre page de carnet', "Une seule résolution, mais une bonne. Écrivez-la, datez-la, et relisez-la en juin.")
 + boite(12, 62, 78, 158, '<h2>Des phrases toutes prêtes</h2>' + ''.join(f'<h3>{t}</h3>' + ''.join(f'<p>{P(a)}<small>{b}</small></p>' for a, b in l) for t, l in KIT), 'jaune avis kit')
 + boite(96, 62, 102, 219, '<h2><span class="cr">✎</span> Ma résolution 2027</h2>' + ''.join(f'<p style="margin:0"><b>{i}. {q}</b></p>' + '<p class="lig large"><i></i></p>' * n for i, (q, n) in enumerate(PLAN, 1)), 'exo')
 + boite(12, 230, 78, 51, f"<h2>Le conseil</h2><p style='margin:0'>{P('ech hunn ëmmer e Carnet an e Bic bei mer, fir mer wichteg Saachen direkt kënnen ze notéieren')}<small>J'ai toujours un carnet et un stylo sur moi, pour noter tout de suite ce qui compte.</small></p>", 'clair avis'))

# 14 mots croisés et solutions
CLUE = dict(SPORT='du bass ze moer, du méchs ze vill Sport!', GEDOLD='du muss vill Gedold opbréngen', MARATHON='beim Marathon hat ech den Dossard mat der Nummer 371', AGENDA='hien huet hektesch a senger Agenda gebliedert', WECKER='wann de Wecker rabbelt, ginn ech direkt wakereg', SCHLOF='eisen Hond zuckt dacks am Schlof',
            UEBST='fir Dessert iessen ech am léifsten Uebst', KALENNER='kuck um Kalenner, ob mir nächste Freideg doheem sinn!', ZIL='mir hunn alleguer e gemeinsaamt Zil', BUCH='lies dat Buch, et ass formidabel!', CHANCE='elo hate mer alt erëm eng Kéier Chance!', HEFT='looss eng Säit am Heft aus!')
def indice(w, p):
    q = ph(p); r, n = re.subn(rf'(?<!\w){w}(?!\w)', '…', q, flags=re.I); assert n == 1, w; r = r.replace('….', '…'); SURS.add(r); return LB(r)
deux = lambda h: h.replace(' lettres)', ')')
DEF = {w: indice(w, p) for w, p in CLUE.items()}
GX, PX_, LX, HX = croise(DEF); num = numeros(PX_); assert len(PX_) == len(DEF)
EC = min(9.6, 94 / LX, 92 / HX); num_l = lambda l: ' · '.join(f'<b>{i}</b> {a}' for i, a in enumerate(l, 1))
sol = S('Page 3', ' et '.join(FEUIL[i][0].lower() for i in BUTS) + ' : elles contiennent fir… ze.') + S('Page 7', num_l(CLE[k] for k in range(6)) + '<br>' + '<br>'.join(f'{i}. {f}' for i, (_, _, f) in enumerate(REL, 1))) + S('Page 15', LB(bout('fir de Kaffi ze muelen')) + ', pour moudre le café.')
sol2 = S('Page 8', num_l(SEP[k][1] for _, k, _ in SEPX)) + S('Page 9', num_l(w for _, w, _ in TON) + '<br>' + num_l(CS[k] for k in range(5))) + S('Page 11', num_l(b for _, b in QL)); [bout(b) for _, b in QL]
pages.append(rub('Mots croisés', 'Douze phrases à trou', "Trouvez le mot qui manque, accents compris. Entre parenthèses, son nombre de lettres.")
 + boite(12, 60, 100, 100, svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num), f'width:{LX*EC:.1f}mm;height:{HX*EC:.1f}mm;margin:0 auto'), 'cx')
 + boite(118, 60, 80, 109, '<h3>Horizontalement</h3>' + deux(definitions(DEF, PX_, num, 'h')) + '<h3 style="margin-top:2mm">Verticalement</h3>' + deux(definitions(DEF, PX_, num, 'v')), 'clair df dfp')
 + boite(12, 177, 186, 104, '<h2>Les solutions</h2><div class="solp"><div>' + sol + '</div><div>' + sol2 + '<h3>Page 14, à l\'envers</h3>' + svg(f'-.5 -.5 {LX*10+1} {HX*10+1}', grille_croisee(GX, num, True), f'width:{min(62, 40*LX/HX):.1f}mm;height:{min(62, 40*LX/HX)*HX/LX:.1f}mm;transform:rotate(180deg)') + '</div></div>', 'jaune deux'))

# 15 la carte du numéro
carte_du_numero('Literatur', 'littérature', 'crossword', {3: 1})
assert article('Literatur') == "d'Literatur"; SURS.add("d'Literatur")
LEG = [('Le nombre : 9', 'Ses neuf lettres.'), ('La scène', 'La Hohllay, le soir.'), ('Nom féminin', LB("d'Literatur")), ('Le jeu', 'Kräizwuert, Difficile.'), ('Trois étoiles', 'Rare.')]
DATES = [('Moyen Âge', 'On y taille des meules.'), ('1979', "La Breechkaul, juste à côté, devient un théâtre en plein air."), ('Route 2', 'Le Mullerthal Trail passe devant.')]
pages.append(rub('La carte du numéro', 'Literatur, et la Hohllay', h=112, pos='50% 40%')
 + carte_lue('literatur', 136, 46, 50, ('force', 'scene', 'nature', 'jeu', 'etoiles'))
 + legende(123, LEG)
 + boite(12, 144, 122, 72, "<h2>Derrière la carte, un vrai lieu</h2><p>À Berdorf, dans le Mullerthal, une grotte s'ouvre dans la roche. Son nom veut dire « roche creuse ». Ce n'est pas l'eau qui l'a creusée : ce sont des hommes. Ils y détachaient des pierres rondes, les meules des moulins.</p><p style='margin:0'>Regardez les parois : les cercles laissés par les outils y sont encore. À quelques pas, une autre carrière, la Breechkaul, accueille aujourd'hui des concerts et des pièces de théâtre. On y taillait la pierre, on y écoute des histoires.</p>", 'jaune', 'font-size:12.6pt')
 + boite(140, 144, 58, 72, '<h2>Trois repères</h2>' + reperes_lieu(DATES, 'var(--acc)'), 'clair')
 + boite(12, 223, 90, 28, "<h2>À voir sur place</h2><p style='margin:0'>Les gros piliers de pierre, la voûte basse et les ronds gravés dans la roche : tout est sur la carte.</p>", 'clair', 'font-size:12pt')
 + boite(108, 223, 90, 28, "<h2>Ajoutez-la</h2>" + flashcode('b1-hs2027', 'Literatur') + "<p style='margin:0'>Dans l'application, ouvrez votre carnet, touchez <b>Recevoir</b> et visez ce code.</p>", 'clair avecqr bas', 'font-size:12pt')
 + boite(12, 258, 90, 23, '<h2>À retenir</h2><p style="margin:0">' + P('de Roman ass dee Genre Literatur, deen ech am léifsten hunn') + "<small>Le roman est le genre littéraire que je préfère.</small></p>", 'jaune avis')
 + boite(108, 258, 90, 23, f"<h2><span class=\"cr\">✎</span> Un moulin, pour quoi faire ?</h2><p style='margin:0;line-height:1.2;font-size:12pt'>{LB(bout('Mir hunn doheem eng Millen,'))} {LB('fir')}</p><p class=\"lig\" style=\"margin:0;min-height:6mm\"><i></i></p>", 'exo'))

# 16 l'application. 24 touches pour 40 caractères : compté par magazine/clavier.js le 2026-12-26 (à recompter si la phrase change)
PHRASE = ph('nach e puer Hëff, dann hu mer et gepackt!'); assert len(PHRASE) - 1 == 40
pages.append(promo('b1-hs2027', 'neimenster_nouvelan_haut', 'Tenez bon.<br>Dites-le par écrit.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Tom', svg('-16.5 -64 34 34', pp(TOM, 0, 0, 1)), '<p class="lb">' + ph('mir hu muer eng grouss Etapp virun eis') + '</p>', 'Nach e puer Hëff, dann hu mer et <u>gep</u>',
    '<p>Demain, une grande étape vous attend. Tom s\'inquiète, rassurez-le :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 24, PHRASE,
    '<p>Un nouveau numéro chaque mois</p><p>famibelle.github.io/LuxKeyb</p>', pos='6% 100%').replace('Le défi du mois', 'Le défi du numéro'))
SOLUTIONS = 14

CSS_B1 = '''.treize .som{padding:.35mm 0}.treize .som>div{line-height:1.12}.treize .som strong{font-size:12.4pt;line-height:1.1}.treize .som div span{font-size:11pt;line-height:1.1;display:block}.treize .som>b{font-size:17pt;line-height:1.35}.ep{display:flex;gap:5mm;margin-bottom:4.6mm}.ep>b{font-family:Lora;font-size:30pt;line-height:.9;color:var(--acc);width:9mm;flex:none}.ep .lb{font-size:15.4pt;line-height:1.22;display:block}.ep small{display:block;font-size:12pt;line-height:1.2;color:#4A4234;margin-top:.8mm}.voc.un td{padding:.9mm 0}.voc.un b{display:block;line-height:1.15}.voc.un small{font-size:11pt;color:#4A4234;font-weight:400;display:block;line-height:1.15}.reg3{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}
.tri{display:grid;grid-template-columns:repeat(3,1fr);gap:6mm}.tri p{margin:0!important}.mais{padding:7mm 5mm 3mm;background:var(--or)}.mais>h2:first-child{background:#8A5A00!important}
.nn{display:inline-block;flex:none;width:6.4mm;height:6.4mm;line-height:6.2mm;text-align:center;background:var(--acc);color:#fff;font-size:11.4pt;font-weight:700}.moit{display:grid;grid-template-columns:1fr 1fr;gap:14mm}.moit p{display:flex;align-items:center;gap:3mm;min-height:14.4mm;margin:0 0 2.4mm;line-height:1.2;font-size:13.4pt}.moit .lb{flex:1}.moit u{flex:none;width:3mm;height:3mm;border-radius:50%;background:#1A1A1A;order:9}.moit div+div u{order:0}.moit div+div .nn{order:9}
.quatre.petit{gap:4mm 5mm}.quatre.petit>div{padding:3mm 5mm}.quatre.petit p{margin:0 0 1mm;font-size:14.4pt}.conj.b1{font-size:14pt}.conj.b1 th{font-size:15pt;padding:1.6mm 3mm;background:var(--acc)!important;color:#FFF8E6!important}.conj.b1 td{padding:1.7mm 3mm;color:#A3174A}.conj.b1 td:first-child{color:#4A4234}
.situ{display:grid;grid-template-columns:70mm 1fr;gap:8mm}.situ p{display:flex;gap:3mm;align-items:center;min-height:13.6mm;margin:0 0 2mm;line-height:1.2}.situ i{width:8mm;height:8mm;border:.4mm solid #4A4234;margin-left:auto;flex:none;background:#fff}
.duoav{display:grid;grid-template-columns:1fr 1fr;gap:8mm}.duoav p{margin:0!important}.recit h3{color:var(--acc);font-size:14pt;margin:0 0 .6mm}.recit p{font-size:13.6pt;line-height:1.33;margin-bottom:2.6mm}.glo .voc.un td{padding:.75mm 0}.kit h3{margin:1.6mm 0 1mm;font-size:13.4pt}.large{min-height:9.6mm!important;margin-bottom:1.6mm!important}.solp h3{color:var(--ptx2,#3A1A34)}.df .lb{color:#1A1A1A;font-weight:400}
.bul small,.avis small{display:block;font-weight:400;font-size:11pt;line-height:1.2;color:#4A4234;margin-top:.6mm}.lb{color:#A3174A}.avis p{margin-bottom:2.6mm;line-height:1.2}.avis .lb{font-size:13pt}.jaune.avis p{margin-bottom:1.6mm}.pour,.contre{padding:7mm 5mm 3mm}.pour{background:#E3F1EA}.contre{background:#FBE6E1}.b.pour>h2:first-child{background:#1F6B5A!important}.b.contre>h2:first-child{background:#A32A1C!important}.b.pour>h2:first-child,.b.contre>h2:first-child{all:unset;position:absolute;left:5mm;top:-4mm;font-weight:700;font-size:15pt;color:#FFF8E6;padding:1mm 5mm 1.2mm}
.src{font-size:10pt;color:#5A4B33;margin:0}.vb{background:#FFD96B;border-radius:0;color:#5A1030;padding:0 .7mm}.quatre{display:grid;grid-template-columns:1fr 1fr;gap:5mm}.quatre>div{background:var(--ton);padding:4mm 5mm}.quatre>div>b.lb{font-family:Lora;font-size:25pt;line-height:1;color:var(--acc)}.quatre>div>span{font-size:13pt;margin-left:3mm;color:#4A4234}.quatre p{font-size:15pt;line-height:1.3;margin:2.4mm 0 1.4mm}.quatre small{font-size:11.6pt;display:block;line-height:1.2;color:#4A4234}
.rem .q1{margin:0;line-height:1.2;font-size:12.6pt}.rem .lig{margin:0 0 1.6mm;min-height:7mm}.mel{color:#1A1A1A;white-space:nowrap}.inv{font-size:10.6pt;line-height:1.25;color:#4A4234;display:flex;align-items:center}.inv>div{transform:rotate(180deg)}
.ecou{display:flex;justify-content:center}.ecou svg{width:39mm;height:39mm}.ecou+.pt{font-size:11.4pt;line-height:1.2;margin:1.6mm 0 0}.num p{display:flex;align-items:center;gap:3mm;margin:0 0 1.5mm;font-size:13.4pt}.num i{width:7mm;height:7mm;border:.4mm solid #4A4234;flex:none;background:#fff}.tr{flex-wrap:wrap;margin-bottom:2.2mm;gap:1.4mm}.tr i{flex:0 0 32mm!important}.tr>b:first-child{color:var(--acc);font-family:Lora;font-size:15pt;margin-right:1mm}'''
CSS_B1 += """.ep.an{gap:4mm;margin-bottom:3.6mm}.ep.an>b{font-size:14pt;line-height:1.15;width:24mm}.ep.an em{display:block;font-style:normal;font-size:12.4pt;line-height:1.2;color:#1A1A1A;margin-bottom:.4mm}.quatre>div>b.tt{font-family:Lora;font-size:19pt;line-height:1.3;color:var(--acc)}.formule{background:#fff;padding:2.4mm 3mm;text-align:center;font:700 16pt/1.4 Lora;margin:0 0 2mm!important}.sep td{padding:1mm 0;vertical-align:top}.sep small{display:block;font-size:11pt;color:#4A4234}.sepx .tr,.court .tr{display:block;line-height:1.45}.sepx .tr i,.court .tr i{display:inline-block;width:32mm;height:5mm;vertical-align:baseline}.court .tr i{width:18mm}.sepx small .lb{font-size:11.6pt}"""
SUITE = [('', ''), ('', ''), ('neimenster_nouvelan', 'Lire'), ('neimenster_soir_hiver', 'Discuter'), ('gelle_fra_hiver_nuit', 'Réagir'), ('rout_breck_hiver_nuit', 'Comprendre'), ('stad_hiver_nuit', 'Relier'), ('pafendall_hiver', 'Annoncer'), ('fouer_hiver_nuit', 'Souhaiter'), ('stad_hiver', 'Lire'), ('dumongshaff_hiver', 'Répondre'), ('nei_breck_hiver_nuit', 'Écouter'), ('veianen_hiver', 'Écrire'), ('breedewee_hiver', 'Jouer'), ('hohllay_rare_hiver', 'Collectionner'), ('', '')]
# le contrôle : tout ce qui est imprimé en luxembourgeois vient du LOD
for t in re.findall(r'<(?:b|p) class="lb"[^>]*>(.*?)</(?:b|p)>', ''.join(pages), re.S):
    assert nu(t) in SURS or not nu(t), f'pas dans le LOD : {nu(t)}'
import adultes; adultes.CSS += CSS_B1
ecrire(ICI, pages, f'Wuertschatz B1, hors-série {AN}', SUITE, 'b1')

# la page d'écoute, à publier avec le magazine à l'adresse ADRESSE
(ICI / 'ecoute.html').write_text('<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Wuertschatz B1, hors-série 2027 : à l\'écoute</title><style>body{margin:0;font:18px/1.45 system-ui,sans-serif;background:#FFFDF7;color:#2A1A28}header{background:#4A2444;color:#FFF3E0;padding:28px 20px}h1{margin:0 0 6px;font:700 30px/1.15 Georgia,serif}header p,li p{margin:0}main{max-width:640px;margin:auto;padding:20px}ol{list-style:none;margin:0;padding:0}li{background:#F4E8F0;margin:0 0 14px;padding:16px}li b{font:700 22px Georgia,serif;color:#6B2A5E}audio{width:100%;margin:8px 0}summary{cursor:pointer;padding:8px 0;color:#6B2A5E;font-weight:600}.lb{color:#A3174A;font-weight:700}footer{font-size:15px;color:#5A4B55}</style></head><body><header><h1>À l\'écoute</h1><p>Wuertschatz B1, hors-série 2027 : les bonnes résolutions</p></header><main><p>Écoutez d\'abord sans lire, le magazine sous les yeux.</p><ol>'
 + ''.join(f'<li><b>{i}</b><audio controls preload="none" src="sons/{s}.m4a"></audio><details><summary>Voir le texte</summary><p class="lb" lang="lb">{ph(p)}</p><p>{f}</p></details></li>' for i, (p, _, _, f, s) in enumerate(SONS, 1))
 + '</ol><footer>Phrases et voix : Lëtzebuerger Online Dictionnaire, Zenter fir d\'Lëtzebuerger Sprooch (CC0).</footer></main></body></html>')
