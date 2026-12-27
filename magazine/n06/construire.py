#!/usr/bin/env python3
"""Numéro 6 du magazine pour enfants, « Um Séi » (juin 2027) : écrit index.html (16 pages A4).

    python3 magazine/fabriquer.py n06

Toutes les phrases luxembourgeoises viennent du LOD, au mot près. Les jeux sont dans serie_enfants.py, les dessins dans eau.py."""
import sys
from pathlib import Path
ICI = Path(__file__).resolve().parent
sys.path.insert(0, str(ICI.parent))
import math
from serie_enfants import *
import serie_enfants as E
from adultes import CAT
import eau as W, foret as T
LIEUX.update({3: 'stausei_commun', 6: 'stad_commun', 7: 'esch_sauer_commun', 8: 'stausei_commun', 9: 'musel_commun', 10: 'musel_commun', 11: 'haff_reimech_commun', 12: 'ourdall_commun', 13: 'stad_commun', 14: 'haff_reimech_commun', 15: 'esch_sauer_commun'})
SUJETS.update({3: ('parasol', '#C41627', 25), 11: ('crayon', '#C41627', 25)})
mots({'Fësch': ('poisson', W.poisson), 'Int': ('canard', W.canard), 'Fräsch': ('grenouille', J.grenouille), 'Séirous': ('nénuphar', W.nenuphar), 'Libell': ('libellule', W.libellule), 'Schildkröt': ('tortue', W.tortue), 'Boot': ('embarcation', W.barque), 'Prabbeli': ('parasol', W.parasol),
      'Sonnebrëll': ('lunettes de soleil', W.lunettes_), 'Buedduch': ('serviette de bain', W.serviette), 'Eemer': ('seau', J.seau), 'Schëpp': ('pelle', J.pelle), 'Stiwwel': ('botte', J.botte), 'Pull': ("flaque (d'eau)", W.flaque), 'Sonn': ('soleil', J.soleil_), 'Wollek': ('nuage', W.nuage_),
      'Muschel': ('coquillage', W.coquillage), 'Krabb': ('crabe', W.crabe), 'Pabeier': ('papier', T.papier), 'Schéier': ('ciseaux', T.ciseaux_), 'Pech': ('ruban adhésif', T.ruban), 'Stréihallem': ('paille', W.paille)})
vagues = lambda x0, x1, y, c='#DDF3FB', n=14: fil(''.join(f'M{x} {y + (i % 2) * 5}q4-3 8 0t8 0' for i, x in enumerate(range(x0, x1, n * 2))), c, .8)
roseau = lambda x, y, h: ''.join(fil(f'M{x + a} {y}Q{x + a} {y - h * .5} {x + a * 1.6} {y - h * k}', '#3F6B2A', 1.2) + (pose(rond(x + a * 1.6, y - h * k + 5, 1.8, 6), '#7A4B2E') if m else '') for a, k, m in ((-5, .8, 1), (0, 1, 1), (5, .7, 0), (9, .88, 1)))

# 1 couverture : le bateau, le canard, la grenouille sur son nénuphar
c1 = pose('M-2 198Q50 192 105 198T212 197V299H-2Z', '#4FA9D3') + pose('M-2 226Q60 220 120 226T212 224V299H-2Z', '#3A93C0') + pose('M-2 262Q50 256 110 262T212 260V299H-2Z', '#2A7CA8') + vagues(4, 200, 212) + vagues(14, 206, 246) + vagues(2, 200, 284)
c1 += W.barque(140, 184, 88) + plat('M92 206Q116 201 140 206T192 205V212H92Z', '#4FA9D3') + W.canard(48, 220, 58) + plat('M16 237Q34 232 50 237T84 236V242H16Z', '#3A93C0') + W.nenuphar(128, 262, 82) + J.grenouille(104, 243, 38) + W.poisson(172, 230, 32) + W.libellule(38, 176, 32) + roseau(14, 296, 56) + roseau(196, 296, 44)
pages.append(couverture(('#A9DDF2', '#B31224', '#102A3C'), 'Enfants', 'Le magazine pour jouer en luxembourgeois', 'N° 6 · Juin 2027 · Mensuel · Gratuit', 'Um Séi', ['Une cocotte à plier', 'Un bateau qui flotte', "Qui habite dans l'eau ?"], 'stausei_haut', 0, c1))

# 2 bienvenue
c = sol(34, 287, 16, 2) + W.canard(34, 275, 30) + sol(74, 287, 14, 1.8) + J.seau(70, 275, 24) + J.pelle(84, 275, 24) + sol(110, 287, 12, 1.8) + J.grenouille(110, 277, 24) + sol(144, 287, 15, 2) + W.tortue(144, 277, 32)
pages.append(bienvenue('haff_reimech_commun', c, f"<p>En juin, on a chaud ! Vite, au bord du lac. Regarde comme il est beau : {ph('d' + chr(39) + 'Waasser ass esou kloer, datt ee bis op de Buedem gesäit')} L'eau est si claire qu'on voit jusqu'au fond.</p><p><b class='mt'>Um Séi</b>, c'est « au bord du lac ». Prends un crayon, on plonge !</p>",
    [(3, 'Le labyrinthe de la plage', 'crayon', CIEL), (4, 'Au bord du lac', 'oeil', SAPIN), (6, 'La carte du numéro', 'oeil', VIOLET), (7, 'Les sept différences', 'oeil', ROUGE), (8, "Compte dans l'eau", 'crayon', SAPIN), (9, 'La cocotte à plier', 'ciseaux', ORANGE), (11, 'Dessine un poisson', 'crayon', BRUN),
     (12, 'Un bateau qui flotte', 'oeil', NUIT), (13, 'À ne pas manquer', 'cartes', ROUGE), (14, 'Jo ou Nee ? Et les solutions', 'crayon', SAPIN), (15, 'Les mots croisés en images', 'crayon', CIEL), (16, 'Pour les parents, et un jeu pour toi', 'oeil', GRIS)]))

# 3 labyrinthe
lod("d'Kanner sammele Muschelen um Strand")
pages.append(labyrinthe('Le labyrinthe de la plage', 'Avec ton seau, trouve le trésor. Note les lettres que tu croises en chemin.', J.seau(20, 61, 21) + W.coquillage(187, 200, 20), 'MUSCHELEN', ['Muschelen'],
    f'<h3>Tu as trouvé ?</h3><p style="margin:0">Alors ton seau est plein de coquillages ! Lis la phrase entière à voix haute :<br>{ph("d" + chr(39) + "Kanner sammele Muschelen um Strand")} Les enfants ramassent des coquillages sur la plage.</p>'))

# 4-5 imagier : un lac sur deux pages, seize mots
c = '<rect x="-1" y="-1" width="422" height="299" fill="#BFE6F7"/>' + W.nuage_(126, 74, 38) + W.nuage_(226, 92, 26) + J.soleil_(384, 84, 38)
c += ''.join(colline(y, a, k, 422, 299, f) for y, a, k, f in ((112, 9, '#A4D08A', 1), (128, 6, '#7DB85E', 3))) + ''.join(T.sapin(x, y, k) for x, y, k in ((20, 118, 28), (38, 122, 24), (176, 120, 26), (262, 122, 28), (280, 118, 24), (300, 122, 26)))
c += pose('M-2 138Q100 132 210 138T424 136V300H-2Z', '#5DB5DB') + pose('M-2 178Q90 172 190 178T424 176V300H-2Z', '#3F9DC9') + vagues(6, 250, 158) + vagues(150, 270, 196)
c += pose('M424 152Q340 150 300 172Q252 196 262 232Q268 258 236 268Q214 276 206 300H424Z', '#F3D9A0') + pose('M-2 226Q60 220 104 236Q146 250 158 300H-2Z', '#6FAE4A')
c += W.barque(66, 142, 62) + plat('M30 158Q50 154 68 158T104 157V163H30Z', '#5DB5DB') + W.canard(150, 156, 40) + plat('M128 168Q140 165 152 168T176 167V172H128Z', '#5DB5DB') + W.poisson(52, 197, 40) + W.nenuphar(112, 196, 42) + W.libellule(192, 126, 34) + roseau(9, 236, 40)
c += ombre_(56, 262, 18) + J.grenouille(56, 247, 38) + W.flaque(106, 262, 44) + ombre_(176, 256, 0) + pose('M156 250Q180 240 204 250Q208 262 180 264Q152 262 156 250Z', '#9AA7AE') + W.tortue(180, 238, 42)
c += ombre_(346, 212, 26) + W.parasol(346, 178, 80) + W.serviette(296, 208, 50) + ombre_(258, 258, 13) + J.seau(258, 243, 34) + J.pelle(306, 254, 32) + ombre_(396, 214, 13) + J.botte(396, 200, 32) + W.lunettes_(366, 244, 38)
pages += imagier('Au bord du lac', 'Montre un dessin et dis son nom à voix haute.', c, dict(Boot=(66, 166), Wollek=(126, 88), Int=(150, 174), Fësch=(52, 212), Séirous=(112, 212), Libell=(188, 145), Fräsch=(56, 264), Pull=(106, 272), Schildkröt=(178, 261), Sonn=(384, 105), Prabbeli=(346, 216), Buedduch=(294, 216), Eemer=(258, 261), Schëpp=(306, 271), Stiwwel=(394, 218), Sonnebrëll=(368, 258)),
    "<b>À toi !</b> Qui fait « coin-coin » ? Et qui porte sa maison sur le dos ?", f"{ph('beim Weier quaken d' + chr(39) + 'Inten och')}<br>Près de l'étang, les canards cancanent aussi.")

# 6 la carte
carte_du_numero('Pull', "flaque (d'eau)", 'chassecroise', {3: 3})
def nb(n, w, f): return f'<span class="chif">{n}</span><b class="mt">{w}</b><small>{f}</small>'
pages.append('<div class="ouv">' + bandeau(104, pos='0% 55%') + ouverture(GESTE[6], 'La carte du numéro', '') + '</div>' + carte_lue('pull', 134, 40, 50, ('force', 'scene', 'nom', 'jeu', 'etoiles'))
 + legende(118, [('Le nombre : 4', 'P, U, L, L.'), ('La scène', "Un soir près de l'eau."), ('Le mot', 'Lis-le fort !'), ('Le jeu', 'Wuertplaz.'), ('Trois étoiles', 'Elle est rare.')])
 + boite(12, 134, 120, 68, """<h3>Derrière la carte, un vrai lieu</h3><p style="margin-bottom:2mm">Tu reconnais ? C'est la <b class="rouge">Stad</b> : la ville de Luxembourg. En luxembourgeois, on dit juste « la ville », et tout le monde comprend !</p><p style="margin-bottom:2mm">Les maisons du bas sont celles du quartier du <b class="rouge">Grund</b>. Une rivière passe devant : l'Alzette. Quand le soir tombe, toutes les fenêtres brillent dans l'eau.</p><p style="margin:0"><b>Sur place</b>, compte les ponts que tu traverses. Et saute les flaques !</p>""", 'enc or', 'font-size:12.8pt;line-height:1.25')
 + boite(138, 134, 60, 68, '<h3>Trois repères</h3>' + reperes_lieu([('Stad', 'le nom court de la capitale.'), ('Uelzecht', "l'Alzette, sa rivière."), ('1994', 'ses vieux quartiers au patrimoine mondial.')], '#C41627'), 'enc')
 + boite(12, 206, 120, 33, '<p style="margin-bottom:0"><b>Combien de lettres a le mot Pull ?</b></p><div class="ch lant">' + ''.join(f'<div>{x}<i></i></div>' for x in (nb(2, 'zwee', 'deux'), nb(3, 'dräi', 'trois'), nb(4, 'véier', 'quatre'))) + '</div>')
 + boite(138, 206, 60, 33, f"""<div class="gros" style="font-size:20pt">de Pull</div><div class="gsens" style="margin:0 0 1mm;font-size:12pt;line-height:1.1">la flaque</div><p style="margin:0;font-size:10.4pt;line-height:1.16">{ph("trëppel net an dee Pull, soss kriss de d'Féiss naass!")}<br>Pas dans la flaque, ou tu auras les pieds mouillés !</p>""")
 + boite(12, 242, 116, 38, flashcode('n06', 'Pull') + "<h3>Prends la carte !</h3><p style='margin:0 0 1.4mm'>Dans l'application, ouvre ton carnet, touche <b>Recevoir</b> et vise ce code.</p><p style='margin:0'>Ou gagne-la en jouant à <b>Wuertplaz</b>.</p>", 'enc', 'font-size:12.2pt;line-height:1.22')
 + boite(134, 246, 64, 34, '<h3>Dessine ta flaque</h3>', 'cadre'))

# 7 les sept différences : l'étang
def etang(v):
    o = '<rect width="186" height="108" fill="#BFE6F7"/>' + (soleil(166, 15, 6.5) if v('soleil') else '') + nuage(60, 15, .9) + nuage(122, 12, .7) + colline(38, 4, '#A4D65E', 188, 108, 1) + ''.join(T.sapin(x, 36, k) for x, k in ((14, 24), (32, 20), (100, 22), (174, 24)))
    o += pose('M-1 48Q60 44 110 48T188 47V109H-1Z', '#5DB5DB') + vagues(6, 180, 60) + vagues(60, 180, 88) + pose('M-1 84Q30 80 44 92T56 109H-1Z', '#6FAE4A')
    o += W.barque(92, 45, 36, c='#C41627' if v('bateau') else '#2F7F4C') + plat('M70 54Q80 51.500 92 54T114 53.500V58H70Z', '#5DB5DB') + W.canard(146, 56, 26) + plat('M130 64Q140 62 148 64T164 63.500V67H130Z', '#5DB5DB') + (W.canard(118, 70, 15) + plat('M108 74.500Q114 73 119 74.500T129 74V76.500H108Z', '#5DB5DB') if v('caneton') else '')
    o += ombre_(22, 97, 11) + J.grenouille(22, 88, 24) + (W.nenuphar(78, 80, 25) if v('nenuphar') else '') + W.nenuphar(104, 96, 24) + (W.poisson(150, 95, 23) if v('poisson') else '') + W.libellule(56, 70, 16) + (roseau(174, 104, 34) if v('roseau') else '')
    o += J.papillon(38, 62, 11) if v('papillon') else J.abeille_(38, 62, 11)
    return o
pages.append(differences(etang, [('le soleil', 'soleil'), ('le bateau', 'bateau'), ('le petit canard', 'caneton'), ('un nénuphar', 'nenuphar'), ('le poisson', 'poisson'), ('les roseaux', 'roseau'), ('le papillon', 'papillon')]))

# 8 compter
pages.append(compter("Compte dans l'eau", 'Compte chaque sorte et écris le nombre en luxembourgeois.', [('Fësch', 'poissons', 9), ('Int', 'canards', 6), ('Schildkröt', 'tortues', 5), ('Muschel', 'coquillages', 8), ('Krabb', 'crabes', 5), ('Séirous', 'nénuphars', 7)], 4, ('#4FA9D3', '#CBEAF6', '#1F5F8B')))

# 9-10 la cocotte : quatre images dehors, huit nombres, huit défis. Tout est imprimé d'un seul côté
MC = [('Fësch', '#FBE7A8'), ('Int', '#DDEFC4'), ('Fräsch', '#F6D0DC'), ('Boot', '#E4DAF2')]
NB = ['eent', 'zwee', 'dräi', 'véier', 'fënnef', 'sechs', 'siwen', 'aacht']
DEF = [('Fais la grenouille :', 'trois grands sauts !'), ('Dis « soleil »', 'en luxembourgeois.'), ('Marche en canard', "jusqu'à la porte."), ('Compte à voix haute', "d'eent à aacht."),
       ('Fais le poisson :', 'des bulles, sans bruit.'), ('Qui dort dans', 'une carapace ?'), ('Rame très fort', 'dans ton bateau !'), ('Dis « flaque »', 'en luxembourgeois.')]
for w in NB: assert trouve(CAT, w) or w in TRAD, w
def cocotte():
    L = 93; r = 1 / math.sqrt(2); o = f'<rect x="12" y="42" width="186" height="186" fill="#FFFDF6" stroke="{ENCRE}" stroke-width=".6" stroke-dasharray="2.6 1.6"/>'
    P = lambda *q: 'M' + 'L'.join(f'{a*L:.2f} {-b*L:.2f}' for a, b in q) + 'Z'
    for i, (w, f) in enumerate(MC):
        g = plat(P((0, r), (r / 2, 1.5 * r), (0, 2 * r), (-r / 2, 1.5 * r)), f)
        for s in (-1, 1):
            k = 2 * i + (s > 0); n = NB[k]; a, b = DEF[k]; x = s * r / 2 * L
            g += plat(P((0, r), (s * r / 2, 1.5 * r), (s * r, r)), '#CFE9F5' if s < 0 else '#F6D9B4') + plat(P((0, r), (s * r / 2, r / 2), (s * r, r)), '#fff')
            g += f'<text x="{x:.1f}" y="{-1.18*r*L:.1f}" text-anchor="middle" font-family="Fredoka" font-size="9" font-weight="600" fill="{ENCRE}">{n}</text><text x="{x:.1f}" y="{-1.07*r*L:.1f}" text-anchor="middle" font-size="5" font-weight="700" fill="{ENCRE}">{k+1}</text>'
            g += f'<text x="{x:.1f}" y="{-r*L+8.5:.1f}" text-anchor="middle" font-size="4.300" font-weight="700" fill="{ENCRE}">{a}</text><text x="{x:.1f}" y="{-r*L+14.5:.1f}" text-anchor="middle" font-size="4" fill="{ENCRE}">{b}</text>'
            g += trait(P((0, r), (s * r / 2, 1.5 * r), (s * r, r)), .35) + trait(P((0, r), (s * r / 2, r / 2), (s * r, r)), .35, '#9AA7AE')
        g += trait(P((0, r), (r / 2, 1.5 * r), (0, 2 * r), (-r / 2, 1.5 * r)), .5) + MOTS[w][1](0, -1.56 * r * L, 29) + f'<text y="{-1.24*r*L:.1f}" text-anchor="middle" font-family="Fredoka" font-size="6.400" font-weight="600" fill="{ENCRE}">{article(w)}</text>'
        o += f'<g transform="translate(105 135) rotate({45 + 90 * i})">{g}</g>'
    return o + W.canard(105, 133, 30)
pages.append(tete('La cocotte à plier', '') + plein(cocotte())
    + boite(12, 233, 186, 47, "<h3>Le pliage</h3><p style='margin:0'><b>1.</b> Découpe le grand carré. <b>2.</b> Retourne-le, côté canard contre la table. Plie les quatre coins jusqu'au milieu. <b>3.</b> Retourne encore, et replie les quatre nouveaux coins jusqu'au milieu. <b>4.</b> Plie en deux, ouvre, plie dans l'autre sens. Glisse tes doigts sous les quatre images : la cocotte ouvre le bec !</p>", 'enc', 'font-size:12.4pt;line-height:1.26'))
dos = '<rect x="12" y="42" width="186" height="186" fill="#5DB5DB"/>' + ''.join(vagues(20, 194, y) for y in range(52, 226, 15)) + ''.join(W.poisson(x, y, 17, c=k) for x, y, k in ((48, 74, '#F2B632'), (150, 66, '#C41627'), (102, 112, '#E8811E'), (44, 160, '#C41627'), (160, 150, '#F2B632'), (104, 200, '#E23B7E')))
pages.append(tete('Le dos de la cocotte', '') + plein(dos)
    + boite(12, 233, 186, 47, "<h3>La règle, à deux</h3><p style='margin:0'>Ton ami choisit une image et dit son nom en luxembourgeois. Ouvre et ferme la cocotte une fois par lettre : <b class='mt'>Boot</b>, quatre fois ! Il choisit ensuite un nombre. Compte jusque-là, en luxembourgeois et en bougeant la cocotte. Il choisit un dernier nombre : soulève le rabat. Voilà son défi !</p>", 'enc', 'font-size:12.4pt;line-height:1.26'))

# 11 dessin pas à pas : un poisson
for a, f in (('Kierper', 'corps'), ('Schwanz', 'queue'), ('Floss', 'nageoire'), ('Mond', 'bouche'), ('Schupp', 'écaille'), ('Loftblos', 'bulle')): assert f in trouve(TRAD, a), a
ETP = [('de Kierper', 'le corps', 'Un gros œuf couché.', '<path d="M6 44C14 20 34 14 50 14C70 14 82 28 86 44C82 60 70 74 50 74C34 74 14 68 6 44Z"/>'), ('de Schwanz', 'la queue', 'Un cœur, tout au bout.', '<path d="M84 44Q94 22 104 22Q108 34 98 44Q108 54 104 66Q94 66 84 44Z"/>'),
       ('de Floss', 'la nageoire', 'Une en haut, une au milieu.', '<path d="M34 17Q44 -2 66 4Q60 10 64 17Q48 12 34 17ZM46 44Q62 40 66 54Q54 60 46 44Z"/>'), ('de Mond', 'la bouche', 'Un petit sourire.', '<path d="M10 50Q18 56 25 50"/>'),
       ("d'Schupp", "l'écaille", 'Des petits ponts, partout !', '<path d="M40 28q4 6 8 0M52 28q4 6 8 0M64 30q4 6 8 0M34 36q4 6 8 0M68 42q4 6 8 0M34 62q4 6 8 0M46 66q4 6 8 0M60 64q4 6 8 0"/>'), ("d'Loftblos", "la bulle d'air", 'Trois ronds qui montent.', '<path d="M4 30a4 4 0 1 0 .1 0M-1 14a3 3 0 1 0 .1 0M9 6a5 5 0 1 0 .1 0"/>')]
pages.append(pas_a_pas('Dessine un poisson', ETP, ['#F2B632', '#E8811E', '#E8811E', None, None, '#DDF3FB'], f'{ph("an dëser Baach si vill Frellen")}<br>Dans ce ruisseau, il y a beaucoup de truites.', 'Ton poisson à toi', vb='-8 -8 120 90'))

# 12 le bateau
pages.append(fabrique('Un bateau qui flotte', 'À chaque dessin, dis le mot luxembourgeois !', [('Stréihallem', 'une paille, pour le mât'), ('Pabeier', 'un carré, grand comme ta main'), ('Schéier', 'à bouts ronds'), ('Pech', 'un rouleau')],
    [f'Il te faut aussi trois bouchons de liège. Aligne-les côte à côte et attache-les avec du {o12("Pech")}. Fais deux fois le tour !', f'Avec les {o12("Schéier")}, coupe ton carré de {o12("Pabeier")} en deux, d\'un coin à l\'autre. Voilà une voile en triangle.', f'Décore la voile : des rayures, une étoile, un {o12("Fësch")}, ou la première lettre de ton nom.', f'Colle la voile sur la {o12("Stréihallem")}. Demande à un adulte de percer le bouchon du milieu, et plante le mât.', "Pose ton bateau dans une bassine et souffle. Il penche ? Raccourcis la paille !"],
    coche("La chasse au trésor, près de l'eau", ['Int', 'Libell', 'Séirous', 'Fräsch', 'Boot', 'Pull']) + boite(142, 214, 56, 64, f"<h3>Jamais seul !</h3><p style='margin:0'>{ph('eist Klengt schwëmmt zënter Kuerzem ouni Äermercher')} Notre petit nage sans brassards depuis peu. Bravo ! Mais près de l'eau, reste toujours avec un adulte.</p>", 'enc', 'font-size:12.2pt;line-height:1.24')))

# 13 à ne pas manquer
drap = '<path d="M4 2V20" stroke="#6E7C86" stroke-width="1.6" stroke-linecap="round"/><path d="M5 3H20V7H5Z" fill="#C41627"/><path d="M5 7H20V11H5Z" fill="#fff" stroke="#9AA7AE" stroke-width=".4"/><path d="M5 11H20V15H5Z" fill="#4FB3E8"/>'
pois = '<ellipse cx="11" cy="11" rx="9" ry="8" fill="#4F9A3C"/><ellipse cx="8" cy="8" rx="3" ry="2" fill="#A4D65E"/>'
son = '<path d="M8 16V4L18 2V14" fill="none" stroke="#5B3A9B" stroke-width="1.8"/><ellipse cx="6" cy="16" rx="3" ry="2.300" fill="#5B3A9B"/><ellipse cx="16" cy="14" rx="3" ry="2.300" fill="#5B3A9B"/>'
pages.append(calendrier('2027-06', 'Tes sorties de juin. Entoure celles qui te font envie, et montre-les à tes parents !',
    {2: [('Luxembourg', 'djembé parent-enfant, dès 3 ans', '')], 5: [('Bourglinster', "les artisans au château, jusqu'au 6", '')], 11: [('Niederanven', 'premiers pas en musique', '')], 19: [('Niederanven', 'aquarelle pour enfants', ''), ('Dudelange', 'fête de la musique', son)], 20: [('Clervaux', 'La petite Lilly et le pois, spectacle en allemand', pois)],
     22: [('Junglinster', 'veille de la fête nationale', '')], 23: [('Lellingen', 'art en plein air', '')], 26: [('Luxembourg', "l'éléphant Babar en musique, jusqu'au 27", '')]},
    {23: ('Nationalfeierdag', drap)},
    [(f'{ico(drap, 8)} Le 23 juin', "C'est la <b class='rouge'>fête nationale</b> du Luxembourg. Trois couleurs sur le drapeau : <b class='mt'>rout</b>, <b class='mt'>wäiss</b> et <b class='mt'>blo</b>. Colorie-les !"), (f'{ico(pois, 8)} Le 20 juin', "Un petit pois sous un tas de matelas : tu connais l'histoire ? À Marnach, près de Clervaux, on la joue en chansons."),
     (f'{ico(son, 8)} Le 19 juin', "À Dudelange, on fait de la musique partout. Et toi, tu chantes ou tu danses ?")]))

# 14 jo ou nee
CI, HE, EA = '#BFE6F7', '#5E9A3C', '#3F9DC9'
SA = '#F3D9A0'
pages.append(jo_nee([("d'Kanner sammele Muschelen um Strand", 'Les enfants ramassent des coquillages.', True, '', im(W.coquillage(18, 26, 15) + J.seau(40, 23, 21), CI, SA)),
    ('beim Weier gesäit ee vill Libellen', "On voit beaucoup de libellules.", False, 'ce sont des grenouilles', im(J.grenouille(17, 25, 19) + J.grenouille(42, 23, 22), CI, HE)),
    ('wien huet d\'Boot lassgebonnen?', 'Qui a détaché le bateau ?', True, '', im(W.barque(29, 18, 32), CI, EA)),
    ('huel e Prabbeli mat, et gëtt Reen!', 'Prends un parapluie, il va pleuvoir !', False, 'il fait beau', im(J.soleil_(29, 17, 27), CI, SA)),
    ('am Park bléien de Moment schéi Séirousen um Weier', "De beaux nénuphars fleurissent.", True, '', im(W.nenuphar(17, 27, 21) + W.nenuphar(42, 24, 23), CI, EA)),
    ('ech hunn d\'lescht Joer en Hai am Mier gesinn', "J'ai vu un requin dans la mer.", False, "c'est une tortue", im(W.tortue(29, 22, 32), CI, EA))]))

# 15 mots croisés en images
g15 = pose('M4 20H168V60Q168 66 162 66H10Q4 66 4 60Z', '#fff', 0).replace('fill="#fff"', 'fill="#fff" stroke="#1F7FA6" stroke-width="1.8"') + '<path d="M4 28q5-4 10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0t10 0h4" fill="none" stroke="#1F7FA6" stroke-width="1"/>' + '<path d="M20 66q-4-8 0-14t0-12M30 66q-3-6 0-10t0-9M150 66q-4-8 0-14t0-12" fill="none" stroke="#3F6B2A" stroke-width="1.4"/>'
pages.append(croises_images(['Schildkröt', 'Prabbeli', 'Libell', 'Séirous', 'Stiwwel', 'Fräsch', 'Eemer', 'Boot', 'Pull'], "Qui nage dans l'aquarium ?", 'Dessine tes animaux dans l\'eau, puis écris leurs noms.', svg('0 0 172 66', g15, 'position:absolute;left:7mm;bottom:3mm;width:172mm;height:66mm')))

solutions([('6', '<b>véier</b> (4) lettres.'), ('7', SOL['diff'] + '.'), ('8', SOL['compte'] + '.'), ('9', "<b>d'Sonn</b>, <b>de Pull</b>, la tortue."), ('14', SOL['vf'])])

# 16 pour les parents : nombre de touches compté par magazine/clavier.js le 2026-12-27 (à recompter si la phrase change)
photo = '<rect width="60" height="30" fill="#9FB6C4"/><rect y="22" width="60" height="8" fill="#6E7C86"/>' + W.pluie(18, 12, 19) + W.parapluie(42, 16, 24)
pages.append(parents('n06', 'stausei_haut', 'Barbotez, puis écrivez.', "Un bateau à mettre à l'eau, une cocotte à plier, une chasse au trésor près de l'étang. Et pour écrire en luxembourgeois, votre téléphone peut vous aider.", 'Léa', pp(LEA, 0, 0, 1), photo, "Huel e Prabbeli mat, et <u>g</u>",
    'Léa voit arriver un gros nuage. Prévenez-la :', "Huel e Prabbeli mat, et gëtt Reen!", 22, "Duerch d'Land, à travers le pays", '<b>Et toi ?</b> Une lettre manque ! Trouve-la sur le clavier.', [('Fësch', 'ë'), ('Fräsch', 'ä'), ('Séirous', 'é')]))
E.ecrire(ICI, 'Wuertschatz n° 6, Um Séi', 'Wuertschatz · n° 6')
