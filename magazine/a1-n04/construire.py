#!/usr/bin/env python3
"""Numéro 4 du magazine pour adultes débutants (A1), « Um Maart » (avril 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py a1-n04

Les mises en page viennent de serie_a1.py, l'étal de marche.py ; toutes les phrases luxembourgeoises, du LOD, au mot près."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
from serie_a1 import *
import manquer, marche as M, foire
import famille                                                                  # les parents et grands-parents de Léa
from personnages import pose
adultes.SUJETS.update({'Demander et goûter': ('the', '#C41627', 24), 'Un, deux, plusieurs': '', "L'étal et ses prix": '', 'Devant les fraises': '', 'Douze mots du marché': ('crayon', '#E8A02E', 25)})
import jeux as G
pages = []

# 1 couverture : l'étal
c1 = M.poteaux(14, 196, 140, 262) + pp(VEND, 105, 224, 1.2, geste='montrer') + M.bache(4, 206, 130, 18, n=11)
c1 += M.cagette(42, 246, 46, A.tomate, 4, 15) + M.cagette(94, 246, 46, A.carotte, 5, 17) + M.cagette(146, 246, 46, A.pomme, 4, 15) + M.miel(181, 237, 17)
c1 += M.comptoir(10, 200, 246, 303) + pp(LEA, 44, 280, 1.42, geste='bas') + pp(TOM, 164, 280, 1.42, inv=True) + M.panier_plein(105, 276, 40)
pages.append(une('Avril', 4, 'Um Maart', ['Demander, goûter, payer', 'Le pluriel des noms', "Lire les prix d'un étal"], 'stad_haut', c1))

# 2 édito
SOM = [(3, 'Premiers mots', 'Demander et goûter'), (4, 'Une scène, six répliques', 'Devant les fraises'), (6, 'La règle du numéro', 'Un, deux, plusieurs'), (7, 'Quatre verbes pour les courses', 'Acheter, vendre, prendre, avoir besoin de'), (8, 'À ne pas manquer', 'Le mois dans votre commune'),
       (9, 'La grande image', "L'étal"), (11, "L'étal et ses prix", 'Trois paniers à calculer'), (12, 'Lecture', 'Um Maart'), (14, 'Mots croisés et solutions', 'Douze mots du marché'), (15, 'La carte du numéro', 'Heederzalot, et la gorge du loup'), (16, 'Notre application', 'Le défi du mois')]
pages.append(edito("Au marché, on montre, on goûte, on compte : trois mots suffisent pour commencer. Et le marchand a le temps de répondre. En avril, il y a même une foire où nous vous attendons : elle est page 5.",
    SOM, ['demander poliment', 'goûter avant d\'acheter', 'mettre un nom au pluriel', 'lire un prix', 'dire vos préférences'], 'felsmillen_commun', M.panier_plein(35, 276, 44)))

# 3 premiers mots
P3 = [('ech hätt gär eng hallef Dose Mëtschen', 'je voudrais une demi-douzaine de viennoiseries.'), ('kann ech nach e Stéck Meloun kréien, wannechgelift?', "puis-je avoir un autre morceau de melon, s'il vous plaît ?"), ('sinn d\'Kiischte schonn zeideg?', 'les cerises sont-elles déjà mûres ?'),
      ('kënnt Dir mir de Kaddo awéckelen?', "pouvez-vous m'emballer le cadeau ?"), ('ech kréien nach eppes erëm', "tu dois encore me rendre de l'argent.")]
pages.append(premiers('Premiers mots', 'Demander et goûter', "Le mot magique : <b class='lb'>wannechgelift</b>, « s'il vous plaît ». Il vaut aussi pour « s'il te plaît ».", P3, 'breedewee_commun',
    ['ass dëse Sonndeg<br>Maart um Glacis?', 'um Maart kritt een all Zort<br>Geméis ze kafen', 'ech kafe mäi Geméis<br>ëmmer am Biobuttek', 'an deem Buttek ass<br>d\'Uebst vill ze deier'],
    ['Y a-t-il un marché au Glacis dimanche ?', 'Au marché, on trouve toutes sortes de légumes.', "J'achète toujours mes légumes au magasin bio.", 'Dans ce magasin, les fruits sont beaucoup trop chers.'],
    "<p>Vous voulez six viennoiseries. Que dites-vous ?</p>" + LIGNE + "<p style='margin:0'>Les cerises sont-elles mûres ? Posez la question.</p>" + LIGNE))

# 4-5 la scène
PAN = [('g', 'däerf ech en Äerdbier<br>schmaachen, ier ech der kafen?', "Puis-je goûter une fraise avant d'en acheter ?"), ('d', 'ech hu mer um Maart<br>eng Bott Spargele kaaft', 'Je me suis acheté une botte d\'asperges au marché.'),
       ('g', 'ech hunn déi wäiss Spargele<br>léiwer ewéi déi gréng', 'Je préfère les asperges blanches aux vertes.'), ('d', 'ech hunn eis dräi zeideg<br>Avocadoe vum Maart matbruecht', 'Je nous ai pris trois avocats mûrs au marché.'),
       ('d', 'fir den Owend hunn<br>ech Kéis matbruecht', "Pour ce soir, j'ai apporté du fromage."), ('g', "d'Iesse war gutt<br>a bëlleg!", "Le repas était bon et pas cher !")]
SUR = {0: lambda: M.cagette(45, 55, 26, A.fraise, 4, 9), 1: lambda: M.asperges(47, 47, 17), 2: lambda: M.asperges(38, 47, 16) + M.asperges(53, 47, 16), 3: lambda: M.panier_plein(45, 46, 19), 4: lambda: A.fromage(45, 49, 15), 5: lambda: A.assiette(38, 53, 13) + A.assiette(54, 53, 13)}
def case(i):
    o = pp(TOM, 70, 60, .82, inv=True, geste='bas') + pp(LEA, 20, 60, .82, geste='parler' if i in (0, 2) else 'bas')
    return (M.bache(-6, 96, -3, 8, n=9) if i < 4 else '') + o + (M.comptoir(-6, 96, 54, 74) if i < 4 else A.nappe(-6, 96, 54, 72, '#7A2C54')) + SUR[i]()
CMD = [('ech hu mer um Maart eng Bott Spargele kaaft', 'Bott', "Je me suis acheté une botte d'asperges au marché."), ('fir den Owend hunn ech Kéis matbruecht', 'Kéis', "Pour ce soir, j'ai apporté du fromage."), ("d'Iesse war gutt a bëlleg!", 'bëlleg', 'Le repas était bon et pas cher !')]
bas5 = (boite(12, 128, 186, 66, '<h2><span class="cr">✎</span> Le mot qui manque</h2>' + a_trous(CMD, 38), 'exo') + foire.article(ph('mir hunn um Maart e geflechte Kuerf kaaft'), 'Au marché, nous avons acheté un panier tressé.'))
pages += scene('Une scène, six répliques', 'Devant les fraises', "Léa et Tom font leurs courses, puis se mettent à table : la traduction est sous chaque image.", PAN, case, 'breedewee_commun', bas5, '50% 60%')

# 6 la règle : le pluriel. Chaque forme est lue dans le dictionnaire
FAM = [('La fin change : -en', ['Tomat', 'Muert', 'Blumm']), ('La fin change : -er', ['Dësch', 'Kand', 'Mann']), ("Le milieu change", ['Apel', 'Kuerf', 'Stull']), ('Rien ne change', ['Fësch', 'Schof', 'Brout'])]
SING = dict(Tomat='tomate', Muert='carotte', Blumm='fleur', Dësch='table', Kand='enfant', Mann='homme', Apel='pomme', Kuerf='panier', Stull='chaise', Fësch='poisson', Schof='mouton', Brout='pain')
CLE = dict(Tomat='TOMAT1', Muert='MUERT1', Blumm='BLUMM1', Dësch='DESCH1', Kand='KAND1', Mann='MANN1', Apel='APEL1', Kuerf='KUERF1', Stull='STULL1', Fësch='FESCH1', Schof='SCHOF1', Brout='BROUT1', Ee='EE1', Haus='HAUS1', Buch='BUCH1', Kiischt='KIISCHT1', Spargel='SPARGEL1')
plu = {w: IDENT[k]['pl'] for w, k in CLE.items()}
for w, f in SING.items(): assert f in trouve(TRAD, w), w
assert all(plu[w] in (w + 'en', w + 'n') for w in FAM[0][1]) and all(plu[w].endswith('er') for w in FAM[1][1]) and all(plu[w] != w and not plu[w].endswith(('en', 'er')) or w == 'Apel' for w in FAM[2][1]) and all(plu[w] == w for w in FAM[3][1])
EX6 = [("d'Haiser aus der Cité hunn all de Gasuschloss", 'Haiser', 'Haus', 'Les maisons du lotissement ont toutes le gaz.'), ('meng Bomi sammelt al Bicher mat schéinen Abänn', 'Bicher', 'Buch', 'Ma grand-mère collectionne les vieux livres avec de belles reliures.'),
       ('ech hunn um Maart zwou Heederzalote kaaft', 'Heederzalote', None, 'J\'ai acheté deux laitues au marché.'), ('mir hunn dëst Joer vill Spargele giess', 'Spargele', None, "Cette année, nous avons mangé beaucoup d'asperges.")]
for p, k, w, _ in EX6: assert w is None or plu[w] == k
T6 = [("de Kach schneit d'Muerten a Rondelen", 'Muerten', 'Muert', 'Le cuisinier coupe les carottes en rondelles.'), ("d'Scouten hunn um Maart Kierf verkaaft, déi se selwer gemaach hunn", 'Kierf', 'Kuerf', 'Les scouts ont vendu au marché des paniers faits par eux-mêmes.'),
      ('wéi vill Eeër leet e Schnuddelhong am Mount?', 'Eeër', 'Ee', "Combien d'œufs une dinde pond-elle par mois ?"), ("d'Kanner hunn eng Äppeltaart mat Äppel aus dem Bongert gebak", 'Äppel', 'Apel', 'Les enfants ont fait une tarte avec les pommes du verger.'),
      ('du muss deng Blummen a méi grouss Backe setzen', 'Blummen', 'Blumm', 'Tu dois mettre tes fleurs dans de plus grands bacs.')]
for p, k, w, _ in T6: assert plu[w] == k, (w, plu[w])
def t6(x):
    p, k, w, f = x; return (p, k, f'{f} ({w})')
pages.append(rub('La règle du numéro', 'Un, deux, plusieurs', "Pas de « s » au pluriel en luxembourgeois. Le mot change de fin, change au milieu, ou ne bouge pas.")
 + boite(12, 58, 186, 76, '<table class="conj plur"><tr>' + ''.join(f'<th>{t}</th>' for t, _ in FAM) + '</tr>' + ''.join('<tr>' + ''.join(f'<td>{l[i]} → <b>{plu[l[i]]}</b><small>{SING[l[i]]}</small></td>' for _, l in FAM) + '</tr>' for i in range(3)) + '</table>')
 + boite(12, 125, 186, 25, f"<p style='margin:0'><b>Pour le retenir :</b> apprenez chaque nom avec son pluriel, comme un couple. L'article, lui, est simple : au pluriel, c'est toujours <b class='lb'>d'</b>. <b class='lb'>Den</b> <b class='lb'>Apel</b>, la pomme ; <b class='lb'>d'Äppel</b>, les pommes.</p>", 'jaune', 'font-size:12.8pt;line-height:1.3')
 + boite(12, 155, 186, 48, ''.join(f'<div class="ex oui"><p style="font-size:12pt">{re.sub(rf"(?<!\w){k}(?!\w)", f"<b>{k}</b>", ph(p), count=1)}</p><span style="font-size:10.8pt;line-height:1.15">{f}</span></div>' for p, k, _, f in EX6), 'exs exb')
 + boite(12, 211, 126, 70, '<h2><span class="cr">✎</span> Mettez au pluriel</h2>' + a_trous([t6(x) for x in T6], 17, 10.4), 'exo')
 + boite(144, 211, 54, 70, f"<h2>Le n qui tombe</h2><p style='margin:0'>Le pluriel en <b>-en</b> suit la formule UNITED ZOHA. Devant <b class='lb'>kaaft</b>, le n tombe : <b class='lb'>zwou Heederzalote kaaft</b>. Même chose devant <b class='lb'>giess</b>.</p>", 'clair', 'font-size:12.2pt;line-height:1.25'))
adultes.CSS += '.plur td{text-align:left!important;font-size:13.4pt!important;padding:1.3mm 1.6mm!important;color:#1A1A1A!important;width:25%}.plur td b{color:#C41627}.plur td small{display:block;font:400 10pt SS;color:#4A4234}.plur th{font-size:11.6pt!important;padding:1.6mm 1.4mm!important}.exb .ex{padding-top:1mm;padding-bottom:1mm}'

# 7 quatre verbes
p7, s7 = conjugaison('Quatre verbes pour les courses', "Acheter, vendre, prendre, avoir besoin de : regardez bien « tu » et « il ».", [('KAFEN1', 'kafen', 'acheter'), ('VERKAFEN1', 'verkafen', 'vendre'), ('HUELEN1', 'huelen', 'prendre'), ('BRAUCHEN1', 'brauchen', 'avoir besoin de')],
    [("d'Mamm keeft zwou Bobinnen Zwier", 'kafen', 2, 'La mère achète deux bobines de fil.'), ("d'Geméisgäertnesch verkeeft hiert Geméis zweemol d'Woch um Maart", 'verkafen', 2, 'La maraîchère vend ses légumes deux fois par semaine au marché.'), ("ech huelen de Bus fir op d'Gare", 'huelen', 0, 'Je prends le bus pour aller à la gare.'),
     ('hëls du Sauerdeeg, fir däi Bauerebrout ze baken?', 'huelen', 1, 'Prends-tu du levain pour ton pain de campagne ?'), ('et fisemt nëmmen, du brauchs kee Prabbeli', 'brauchen', 1, "Il bruine à peine, tu n'as pas besoin de parapluie."), ('mir brauchen eng nei Kichen', 'brauchen', 3, "Nous avons besoin d'une nouvelle cuisine.")],
    "La voyelle change avec « tu » et « il » : <b class='lb'>du keefs</b>, <b class='lb'>du</b> <b class='lb'>hëls</b>. Et une exception à retenir : <b class='lb'>ech brauch</b>, sans -en.".replace("<b class='lb'>du keefs</b>", "<b class='lb'>du</b> <b class='lb'>keefs</b>"))
pages.append(p7)

# 8 le mois
pages.append(manquer.page('2027-04', "Fierkelsmaart, courses à pied et jours de marché : le mois d'avril, jour par jour.", "<h2>Le mot du mois</h2><p><b class='lb'>" + ph("am Abrëll ass d'Wieder dacks onberechenbar") + "</b> En avril, le temps est souvent imprévisible. Prenez un parapluie !</p>", AGENDA('27 décembre 2026')))

# 9-10
CARTES = [('Tomat', 'tomate', A.tomate, 'ass et net nach ze kal, fir Tomaten ze setzen?', 'Ne fait-il pas encore trop froid pour planter des tomates ?'), ('Muert', 'carotte', A.carotte, "ech maache gerappte Muerte mat an d'Zalot", "J'ajoute des carottes râpées à la salade."), ('Ënn', 'oignon', A.oignon, 'mir hunn um Maart Porretten, Ënnen an e Kürbis kaaft', 'Nous avons acheté des poireaux, des oignons et un potiron au marché.'),
          ('Spargel', 'asperge', M.asperges, 'ech hu mer um Maart eng Bott Spargele kaaft', "Je me suis acheté une botte d'asperges au marché."), ('Apel', 'pomme', A.pomme, 'wëlls de e Stéck vu mengem Apel?', 'Veux-tu un morceau de ma pomme ?'), ('Äerdbier', 'fraise', A.fraise, 'ech hunn de Kuch mat enger Äerdbier dekoréiert', "J'ai décoré le gâteau avec une fraise."),
          ('Kiischt', 'cerise', A.cerise, 'déi Kiischte si mir ze sauer', 'Ces cerises sont trop acides pour moi.'), ('Hunneg', 'miel', M.miel, 'ech kafe mäin Hunneg direkt beim Imker', "J'achète mon miel directement chez l'apiculteur."), ('Kéis', 'fromage', A.fromage, "hien huet d'Grompere mat Kéis iwwerbak", 'Il a gratiné les pommes de terre au fromage.'),
          ('Brout', 'pain', A.pain, 'ech hunn de Muere frëscht Brout kaaft', "J'ai acheté du pain frais ce matin."), ('Kuerf', 'panier', M.panier_plein, 'mir hunn um Maart e geflechte Kuerf kaaft', 'Au marché, nous avons acheté un panier tressé.'), ('Bouquet', 'bouquet', M.bouquet, "d'Pianistin krut nom Concert e Bouquet Tulpen iwwerreecht", 'La pianiste a reçu un bouquet de tulipes après le concert.')]
pages += G.grande("l'étal", 'Douze choses à acheter, sur trois planches. Dites-les à voix haute, puis trouvez leur numéro.', CARTES, G.s_etal(), 'a1-n04', "L'un fait ses courses avec trois numéros, l'autre dit ce qu'il y a dans le panier. Puis on échange.")

# 11 l'étal
ETAL = [('Tomaten', 'le kilo', 4, A.tomate, 4), ('Muerten', 'la botte', 2, A.carotte, 5), ('Äppel', 'le kilo', 3, A.pomme, 4), ('Heederzaloten', 'la pièce', 1, A.salade, 4), ('Spargelen', 'la botte', 9, M.asperges, 3), ('Eeër', 'les six', 3, M.oeufs, 1), ('Kéis', 'la part', 6, A.fromage, 2), ('Hunneg', 'le pot', 8, M.miel, 3)]
PX = {w: n for w, _, n, _, _ in ETAL}
def etal():
    o = M.poteaux(3, 173, 14, 118) + M.bache(-4, 180, 2, 14, n=13)
    for i, (w, u, n, d, k) in enumerate(ETAL):
        x, y = 24 + i % 4 * 43, 58 if i < 4 else 102
        o += M.cagette(x, y, 37, d, k, 30 if k == 1 else 15 if k > 2 else 18) + f'<rect x="{x-17}" y="{y-8.500}" width="34" height="13" rx="1" fill="#1F2A24" stroke="#C98B52" stroke-width=".7"/><text x="{x-15}" y="{y-3.600}" style="font:700 4.300px SS;fill:#fff">{w}</text><text x="{x-15}" y="{y+2}" style="font:400 3.700px SS;fill:#fff">{u}</text><text x="{x+15.500}" y="{y+2.200}" text-anchor="end" style="font:700 6px Lora;fill:#FFD76A">{n} €</text>'
        if i % 4 == 3: o += pose(f'M0 {y+5}H176V{y+8}H0Z', '#A56B3C')
    return svg('-4 0 184 120', o, 'width:178mm;height:116mm')
LISTES = [('Léa', ['Spargelen', 'Eeër']), ('Tom', ['Hunneg', 'Kéis']), ('Bomi', ['Äppel', 'Muerten', 'Tomaten'])]
TOT = [sum(PX[x] for x in l) for _, l in LISTES]; RENDU = 20 - TOT[1]; assert TOT == [12, 14, 9] and RENDU == 6
pages.append(rub("Trois paniers à calculer", "L'étal et ses prix", "Chaque prix est écrit sur son ardoise. Les prix sont inventés, les mots sont vrais.")
 + boite(12, 58, 186, 122, etal(), 'clair arb')
 + boite(12, 188, 116, 92, "<h2><span class='cr'>✎</span> Combien paient-ils ?</h2><p>Une seule fois chaque chose. Écrivez la somme en lettres.</p>" + ''.join(f'<p class="lig" style="margin:0 0 2mm;min-height:9mm"><span><b>{q} :</b> {", ".join(lbl(x) for x in l)}</span> <i></i></p>' for q, l in LISTES) + f'<p class="lig" style="margin:2mm 0 0;min-height:9mm"><span>Tom paie avec 20 euros. On lui rend :</span> <i></i></p>', 'exo')
 + boite(134, 188, 64, 92, "<h2>À la caisse</h2><p>Un prix se dit simplement : <b class='lb'>dräi Euro</b>, trois euros. Le mot <b class='lb'>Euro</b> ne change pas.</p><p style='margin:0'><b class='lb'>" + ph('dee Schlauch kascht dräi Euro de Meter') + "</b><br>Ce tuyau coûte trois euros le mètre.</p>", 'jaune', 'font-size:12.2pt;line-height:1.3'))
adultes.CSS += '.arb{padding:3mm 4mm!important}'

# 12-13 lecture
TXT = [['ass dëse Sonndeg Maart um Glacis?', "d'Bomi krut en neie Caddie, fir op de Maart akafen ze goen"], ["d'Geméisgäertnesch verkeeft hiert Geméis zweemol d'Woch um Maart", 'mir hunn um Maart Porretten, Ënnen an e Kürbis kaaft'], ['ech kafe mäin Hunneg bei enger Imkerin um Maart', 'ech hunn de leefegen Hunneg am léifsten'],
       ['ech hunn de Muere frëscht Brout kaaft', 'ech hunn dat schwaarzt Brout am léifsten'], ['fir den Owend hunn ech Kéis matbruecht']]
GLO = [('Bomi', 'mamie'), ('Caddie', 'chariot'), ('Geméis', 'légumes'), ('zweemol', 'deux fois'), ('Woch', 'semaine'), ('Porrett', 'poireau'), ('Kürbis', 'citrouille'), ('Imkerin', 'apicultrice'), ('leefeg', 'liquide'), ('frësch', 'frais'), ('schwaarz', 'noir'), ('Owend', 'soir')]
pages.append(lecture_('Um Maart', TXT, GLO, M.poteaux(36, 174, 34, 90) + pp(VEND, 105, 92, .92, geste='montrer') + M.bache(28, 182, 24, 12, n=11) + M.cagette(66, 88, 30, A.salade, 4, 11) + M.cagette(146, 88, 30, M.miel, 4, 11) + M.comptoir(34, 176, 88, 118) + pp('bomi', 34, 114, .96)))
VF = [('Mamie a reçu un nouveau chariot.', True), ('La maraîchère vend ses légumes tous les jours.', False), ('Au marché, on a acheté une citrouille.', True), ("Le miel vient d'une apicultrice.", True), ('Le pain a été acheté hier soir.', False), ('Pour ce soir, il y a du gâteau.', False)]
CRIT = [('ech hunn dat schwaarzt Brout am léifsten', 'schwaarzt', 'Je préfère le pain noir.'), ('ech hunn de leefegen Hunneg am léifsten', 'Hunneg', 'Je préfère le miel liquide.'), ('ech hunn déi wäiss Spargele léiwer ewéi déi gréng', 'léiwer', 'Je préfère les asperges blanches aux vertes.'), ('ech iessen Zelleri am léifsten als Zalot', 'Zalot', "J'aime surtout manger le céleri en salade.")]
p13, s13 = compris(VF, "<h2><span class='cr'>✎</span> Dites ce que vous préférez</h2><p>Complétez. Puis changez l'aliment : dites la phrase pour vous.</p>" + a_trous(CRIT, 21, 11.6),
    "<h2>Aimer, préférer</h2><p><b class='lb'>gär</b> : volontiers.<br><b class='lb'>léiwer</b> : plutôt, de préférence.<br><b class='lb'>am léifsten</b> : par-dessus tout.</p><p style='margin:0'><b class='lb'>" + ph('fir Dessert iessen ech am léifsten Uebst') + "</b><br>En dessert, je préfère manger des fruits.</p>")
pages.append(p13)

# 14 mots croisés
DEF = dict(MAART='Des étals sur une place', KUERF='On y met ses courses', TOMAT='Rouge, en salade', MUERT="Orange, sous la terre", APEL='Elle pousse au verger', HUNNEG="L'or des abeilles", KÉIS='Il est fait avec du lait', BROUT='Il sort du four', PRÄIS="Il est écrit sur l'ardoise", KIISCHT='Rouge, à noyau', UEBST='Pommes, poires et cerises', ZALOT='Verte, avec une sauce')
sol14 = (S('Page 3', 'Ech hätt gär eng hallef Dose Mëtschen. · Sinn d\'Kiischte schonn zeideg?') + S('Page 5', num_l(w for _, w, _ in CMD)) + S('Page 6', num_l(k for _, k, _, _ in T6)) + S('Page 7', s7)
 + S('Page 11', ' · '.join(f'{q} : {n}, {nb(n)}' for (q, _), n in zip(LISTES, TOT)) + f' · la monnaie : {RENDU}, {nb(RENDU)}') + S('Page 13', s13 + '<br>' + num_l(w for _, w, _ in CRIT)))
pages.append(croises('Douze mots du marché', DEF, sol14))

# 15 la carte
LIEU = 'wollefsschlucht_commun'
carte_du_numero('Heederzalot', 'laitue', 'crossword', {3: 1})
pages.append(la_carte('a1-n04', 'Heederzalot', 'Heederzalot, et la Wollefsschlucht', 'Une gorge, le soir.', 'Nom féminin', 'La laitue.', 'Kräizwuert', TROIS,
    "<p>La Wollefsschlucht, la gorge du loup, est une fente dans le rocher, près d'Echternach. Un escalier passe entre deux murs de grès.</p><p>Son nom est récent : un promeneur venu de Trèves l'a trouvé en 1881. Avant, on l'appelait autrement, avec le diable dedans !</p><p style='margin:0'><b>À voir sur place :</b> le petit pont, tout en haut, et le sentier du Mullerthal Trail. Mettez de bonnes chaussures.</p>",
    [('1881', 'La gorge reçoit son nom.'), ('50 m', 'La hauteur que les parois peuvent atteindre.'), ('900 m', 'À pied, depuis le parking Trooskneppchen.')],
    f"<p><b class='lb'>{ph('ech hu rout a gréng Heederzalot geplanzt')}</b><br>J'ai planté de la laitue rouge et verte.</p><p style='margin:0'>Et le rocher ? <b class='lb'>{ph('dee Fiels besteet aus Sandsteen')}</b> Il est en grès.</p>",
    "Ouvrez la page 9. L'un demande : ech hätt gär… L'autre montre le produit et annonce un prix."))

# 16 l'application. 26 touches pour 42 caractères : compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
PHRASE = 'Ech hunn um Maart zwou Heederzalote kaaft.'; assert len(PHRASE) == 42; lod('ech hunn um Maart zwou Heederzalote kaaft')
pages.append(promo('a1-n04', 'wollefsschlucht_haut', 'Racontez<br>vos courses.', 'Un clavier qui connaît les mots du luxembourgeois, et qui vous souffle la suite.',
    'Tom', svg('-16.5 -64 34 34', pp(TOM, 0, 0, 1)), '<p class="lb">Ass dëse Sonndeg Maart um Glacis?</p>', 'Ech <u>h</u>',
    '<p>Racontez ce que vous avez acheté :</p><p><b class="lb">' + PHRASE + '</b></p><ol><li>Tapez les premières lettres.</li><li>Touchez le mot dès qu\'il apparaît.</li><li>Comptez vos touches.</li></ol>', 26, PHRASE,
    '<p><b>Le mois prochain :</b> Doheem</p><p>famibelle.github.io/LuxKeyb</p>'))
SUITE = [('', ''), ('', ''), ('breedewee_commun', 'Parler'), ('musel_commun', 'Lire'), ('', 'Visiter'), ('rout_breck_commun', 'Comprendre'), ('nei_breck_commun', 'Conjuguer'), ('gelle_fra_commun', 'Sortir'), ('', 'Chercher'), ('', 'Réviser'),
         ('esch_sauer_commun', 'Compter'), ('haff_reimech_commun', 'Lire'), ('mellerdall_commun', 'Préférer'), ('stad_commun', 'Jouer'), (LIEU, 'Découvrir'), ('haff_reimech_commun', '')]
ecrire(ICI, pages, 'Wuertschatz A1, n° 4', SUITE)
garde_fou(ICI)
