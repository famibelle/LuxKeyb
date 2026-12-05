#!/usr/bin/env python3
"""Le verso commun des cartes imprimées, en unités de carte (300 × 440).

Même orfèvrerie que le recto (carte_appli.py) : plateau d'or poli, moulure au
pixel, rang de perles, ferronnerie — ici aux quatre coins, pour qu'un dos ne
dise pas dans quel sens la carte est tenue. Au centre, une rosace guillochée,
le motif des billets de banque, belle et difficile à contrefaire, et un
médaillon d'or qui porte la touche « Ë ».

Aucune transparence sur les tracés : le PDF de Chromium délave les dégradés
qui suivent un élément semi-transparent (voir carte_appli.defs_joyaux). Les
fondus sont donc des couleurs mélangées d'avance.
"""
import math

import carte_appli as CA

L, H = CA.L, CA.H
NUIT_CENTRE, NUIT_BORD = '#22356f', '#0b1333'
GRAVURE = '#8c7a4c'          # l'or de la rosace, éteint sur la nuit
GRAVURE_FINE = '#5d5640'
# Le cœur du médaillon : un ivoire plutôt qu'un blanc pur, qui ferait une
# tache sur l'or. Il a été éclairci le 2026-11-19, quand le lion y est passé
# dans ses couleurs d'origine, son tracé vert très sombre se perdant sur la
# nuit ; la touche « Ë », qui l'a remplacé, a le même besoin de fond clair.
CREME, CREME_OMBRE = '#f6efdd', '#e3d6b2'
GUILLOCHE_CREME = '#c9a84c'

# La touche « Ë », qui a remplacé le lion le 5 décembre 2026.
#
# Le lion est parti de l'application le 3 décembre : Google Play y a vu une
# usurpation d'identité, le lion couronné reprenant les armoiries de l'État
# (loi du 23 juin 1972, art. 232bis du Code pénal). L'argument vaut davantage
# encore pour un jeu qu'on vend que pour une application gratuite, donc le
# papier suit.
#
# Le dessin est celui de `scripts/make_app_icon.js`, aux mêmes proportions et
# avec le même recentrage (la lettre remontée de la moitié de son écart, et
# son encre ramenée sur l'axe) : voir le commentaire de ce fichier-là.
#
# Deux différences, voulues, parce qu'ici on imprime :
#   - la lettre est un **tracé**, pas un texte. Un `<text>` embarquerait une
#     police dans le PDF, et un texte détouré en sortirait en Type 3, que les
#     imprimeurs refusent (voir la mention de licence, plus bas) ;
#   - le dessin est vectoriel de bout en bout, là où le lion était un PNG
#     qui plafonnait à 1 800 dpi sur l'étui.
TOUCHE_CAP = '#ffffff'       # le dessus
TOUCHE_FLANC = '#c9d3da'     # le flanc, sous le dessus
TOUCHE_ENCRE = '#1f2a33'     # la lettre
TOUCHE_TREMA = '#ef3340'     # le rouge du drapeau
TOUCHE_REMONTEE = 0.04675    # en hauteur de touche : voir make_app_icon.js
TOUCHE_RECENTRAGE = 0.00925 * 0.69
# Le E de DejaVu Sans Bold, relevé une fois pour toutes dans la police
# (fontTools, unitsPerEm 2048) : un rectangle à trois bras, 56 caractères.
# Son encre va de x 188 à 1249 et de la ligne de base à 1493, d'où le centre
# ci-dessous. La chasse, elle, vaut 1399 : c'est l'écart entre les deux qui
# décalait la lettre vers la droite.
TOUCHE_E = 'M188 1493H1227V1202H573V924H1188V633H573V291H1249V0H188Z'
TOUCHE_E_CENTRE_X = (188 + 1249) / 2
TOUCHE_UPEM = 2048
# Le rayon de la touche, en parts du rayon du cœur crème. Le lion en occupait
# 0,62, mais c'était un dessin ajouré, que le guilloché traversait ; la touche
# est un bloc plein. Essayée à 0,60, elle flottait au milieu d'une large
# plage d'ivoire ; à 0,78, son flanc venait buter contre l'anneau guilloché.
RAYON_TOUCHE = .70


def touche(x, y, l, h, filet=None):
    """La touche « Ë », dessus posé en (x, y), de [l] par [h].

    Le flanc dépasse en bas de 0,09 h, comme sur l'icône de l'application
    (26 pour 290). La boîte totale fait donc l par 1,09 h.

    [filet] cercle le dessus d'un trait de cette couleur. Dans un médaillon,
    le blanc de la touche et l'ivoire du cœur sont trop proches : sans filet,
    la touche flotte au lieu d'y être sertie.
    """
    e = h * (26 / 290)
    r = l * .19
    s = h * .69 / TOUCHE_UPEM
    base = y + h * (.845 - TOUCHE_REMONTEE)
    tx = x + l / 2 - h * TOUCHE_RECENTRAGE - TOUCHE_E_CENTRE_X * s
    cy = y + h * (.207 - TOUCHE_REMONTEE)
    return (f'<path d="{CA.roundrect(x, y + e, x + l, y + h + e, r)}" fill="{TOUCHE_FLANC}"/>'
            f'<path d="{CA.roundrect(x, y, x + l, y + h, r)}" fill="{TOUCHE_CAP}"/>'
            + (f'<path d="{CA.roundrect(x, y, x + l, y + h, r)}" fill="none" '
               f'stroke="{filet}" stroke-width="{l * .022:.3f}"/>' if filet else '')
            + f'<path d="{TOUCHE_E}" fill="{TOUCHE_ENCRE}" '
              f'transform="translate({tx:.4f} {base:.4f}) scale({s:.6f} {-s:.6f})"/>'
              f'<circle cx="{x + l * .36:.3f}" cy="{cy:.3f}" r="{l * .067:.3f}" fill="{TOUCHE_TREMA}"/>'
              f'<circle cx="{x + l * .64:.3f}" cy="{cy:.3f}" r="{l * .067:.3f}" fill="{TOUCHE_TREMA}"/>')


def touche_inscrite(cx, cy, rayon, filet=None):
    """La touche centrée en (cx, cy), inscrite dans un cercle de [rayon].

    Le flanc compte : c'est la boîte entière, l par 1,09 h, qu'on inscrit,
    sinon la touche déborde par le bas. Les proportions sont celles de
    l'icône, 300 par 290.
    """
    k = rayon / math.hypot(300 / 2, 290 * 1.09 / 2)
    l, h = 300 * k, 290 * k
    return touche(cx - l / 2, cy - h * 1.09 / 2, l, h, filet)


def rosace(cx, cy, r, amplitude, lobes, brins, couleur, epaisseur):
    """Un guilloché : [brins] courbes r(t) = r + a·cos(lobes·t), déphasées."""
    s = ''
    n = 720
    for k in range(brins):
        phase = k / brins * 2 * math.pi / lobes
        pts = []
        for i in range(n + 1):
            t = i / n * 2 * math.pi
            rr = r + amplitude * math.cos(lobes * (t + phase))
            pts.append(f'{cx + rr * math.cos(t):.2f},{cy + rr * math.sin(t):.2f}')
        s += f'<polyline points="{" ".join(pts)}" fill="none" stroke="{couleur}" stroke-width="{epaisseur}"/>'
    return s


def texte_arc(cx, cy, r, texte, taille, couleur, haut=True, espace=1.5):
    """Un texte centré sur un arc, en haut (lu de gauche à droite) ou en bas."""
    import uuid
    i = 'arc' + uuid.uuid4().hex[:6]
    if haut:
        d = f'M{cx - r} {cy} A{r} {r} 0 0 1 {cx + r} {cy}'
    else:
        d = f'M{cx - r} {cy} A{r} {r} 0 0 0 {cx + r} {cy}'
    return (f'<defs><path id="{i}" d="{d}"/></defs><text font-family="EBG" font-size="{taille}" fill="{couleur}" '
            f'letter-spacing="{espace}"><textPath href="#{i}" startOffset="50%" text-anchor="middle">{texte}</textPath></text>')


def verso(largeur_px):
    b = CA.BORD
    eclat = CA.melange(CA.HI, '#ffffff', .7)
    fond = CA.melange(CA.LO, CA.TRAIT, .35)
    cx, cy = L / 2, H / 2
    s = ['<defs>',
         CA.grad_lineaire('v_plateau', 0, 0, L, H, [fond, eclat, CA.MID, CA.LO, CA.HI, eclat, CA.MID, CA.LO, eclat, CA.MID],
                          [0, .1, .2, .32, .45, .52, .62, .75, .86, 1]),
         f'<radialGradient id="v_nuit" gradientUnits="userSpaceOnUse" cx="{cx}" cy="{cy}" r="250">'
         f'<stop offset="0" stop-color="{NUIT_CENTRE}"/><stop offset="1" stop-color="{NUIT_BORD}"/></radialGradient>',
         CA.grad_lineaire('v_anneau', 0, cy - 66, 0, cy + 66, [CA.HI, CA.MID, CA.LO], [0, .5, 1]),
         CA.grad_lineaire('v_anneau2', 0, cy + 60, 0, cy - 60, [CA.HI, CA.MID, CA.LO], [0, .5, 1]),
         f'<radialGradient id="v_coeur" gradientUnits="userSpaceOnUse" cx="{cx}" cy="{cy - 15}" r="70">'
         f'<stop offset="0" stop-color="{CREME}"/><stop offset="1" stop-color="{CREME_OMBRE}"/></radialGradient>',
         f'<clipPath id="v_clipFace"><path d="{CA.roundrect(b, b, L - b, H - b, 11)}"/></clipPath>',
         '</defs>']

    # La nuit, gravée.
    s.append(f'<path d="{CA.roundrect(b, b, L - b, H - b, 11)}" fill="url(#v_nuit)"/>')
    s.append('<g clip-path="url(#v_clipFace)">')
    s.append(rosace(cx, cy, 118, 14, 18, 12, GRAVURE_FINE, .45))
    s.append(rosace(cx, cy, 92, 9, 24, 10, GRAVURE, .5))
    s.append(rosace(cx, cy, 160, 10, 30, 6, GRAVURE_FINE, .4))
    # Un semis d'étoiles, symétrique par demi-tour comme tout le dos.
    import random
    hasard = random.Random(2027)
    for _ in range(26):
        x, y = hasard.uniform(b + 8, L - b - 8), hasard.uniform(b + 8, H / 2 - 70)
        r = hasard.uniform(.6, 1.5)
        for px, py in ((x, y), (L - x, H - y)):
            s.append(f'<circle cx="{px:.1f}" cy="{py:.1f}" r="{r:.2f}" fill="#e9dcb0"/>')
    s.append('</g>')

    # Le cadre d'or : plateau, moulure, perles, contour, sertissure intérieure.
    plateau = CA.roundrect(0, 0, L, H, 18) + ' ' + CA.roundrect(b, b, L - b, H - b, 11)
    s.append(f'<path d="{plateau}" fill-rule="evenodd" fill="url(#v_plateau)"/>')
    s.append(f'<image href="data:image/png;base64,{CA.moulure_png(largeur_px)}" x="0" y="0" width="{L}" height="{H}"/>')
    rp = .85
    e = b - 1.1
    rang = CA.roundrect(e, e, L - e, H - e, 12.1)
    for r_, dx, dy, coul in ((rp, .35, .45, CA.melange(CA.MID, '#000000', .45)), (rp, 0, 0, CA.MID),
                             (rp * .55, -rp * .25, -rp * .3, eclat)):
        s.append(f'<path d="{rang}" fill="none" stroke="{coul}" stroke-width="{2 * r_}" stroke-linecap="round" '
                 f'stroke-dasharray="0 3.2" transform="translate({dx} {dy})"/>')
    s.append(f'<path d="{CA.roundrect(1.2, 1.2, L - 1.2, H - 1.2, CA.RAYON)}" fill="none" stroke="{CA.TRAIT}" stroke-width="2.5"/>')
    s.append(f'<path d="{CA.roundrect(b + 6, b + 6, L - b - 6, H - b - 6, 7)}" fill="none" stroke="{CA.MID}" stroke-width="1.6"/>')
    s.append(f'<path d="{CA.roundrect(b + 6, b + 6, L - b - 6, H - b - 6, 7)}" fill="none" stroke="{CA.TRAIT}" stroke-width=".6"/>')

    # La ferronnerie aux quatre coins (celle du recto est en haut à droite).
    fer = CA.ferronnerie()
    for transf in ('', f'translate({L} 0) scale(-1 1)', f'translate(0 {H}) scale(1 -1)', f'translate({L} {H}) scale(-1 -1)'):
        s.append(f'<g transform="{transf}">{fer}</g>')

    # Les acanthes des flancs : trois en haut, et leur reflet en bas, pour que
    # le dos reste symétrique par demi-tour. Recopiées du recto, dont le pas
    # s'arrête au-dessus des écus, elles finissaient aux deux tiers de la
    # hauteur : le bas des flancs était nu et disait dans quel sens la carte
    # était tenue (2026-10-27). Le reflet est dessiné à part, pour ne pas
    # dupliquer les identifiants des dégradés.
    depart = 66
    pas = (H - 2 * depart) / 5

    def acanthes():
        return ''.join(CA.feuille(b / 2 - 3, depart + i * pas, 9, -28) + CA.feuille(L - b / 2 + 3, depart + i * pas, 9, 208)
                       for i in range(3))

    s.append(acanthes())
    s.append(f'<g transform="translate(0 {H}) scale(1 -1)">{acanthes()}</g>')

    # Les rivets des flancs, comme au recto.
    for y in (H * .30, H * .70):
        s.append(CA.joyau(b + 6, y, 3.2, CA.HI) + CA.joyau(L - b - 6, y, 3.2, CA.HI))

    # Le médaillon : anneau d'or à grènetis, cœur ivoire, la touche « Ë ».
    s.append(f'<circle cx="{cx}" cy="{cy}" r="68" fill="{CA.melange(NUIT_BORD, "#000000", .3)}"/>')
    s.append(f'<circle cx="{cx}" cy="{cy}" r="66" fill="url(#v_anneau)" stroke="{CA.TRAIT}" stroke-width="1.4"/>')
    s.append(f'<circle cx="{cx}" cy="{cy}" r="56" fill="url(#v_anneau2)" stroke="{CA.TRAIT}" stroke-width="1.2"/>')
    for i in range(40):
        a = i / 40 * 2 * math.pi
        s.append(CA.joyau(cx + math.cos(a) * 61, cy + math.sin(a) * 61, 1.25, CA.HI))
    s.append(f'<circle cx="{cx}" cy="{cy}" r="52" fill="url(#v_coeur)" stroke="{CA.TRAIT}" stroke-width="1.6"/>')
    s.append(rosace(cx, cy, 44, 3.5, 16, 6, GUILLOCHE_CREME, .35))
    s.append(touche_inscrite(cx, cy, 52 * RAYON_TOUCHE, filet=CA.MID))

    # Le nom du jeu, en haut et en bas du médaillon : lisible dans les deux sens.
    s.append(texte_arc(cx, cy, 75, 'WUERTDUELL', 15, CA.HI, haut=True, espace=3))
    s.append(f'<g transform="rotate(180 {cx} {cy})">{texte_arc(cx, cy, 75, "WUERTDUELL", 15, CA.HI, haut=True, espace=3)}</g>')
    s.append(CA.joyau(cx - 82, cy, 3, CA.HI) + CA.joyau(cx + 82, cy, 3, CA.HI))

    # La ligne du cadre, comme la ligne de série du recto : la licence des
    # visuels (LICENSE-VISUELS.md), que chaque carte porte depuis que les
    # fichiers sont publics. Le crédit du LOD passe sur l'emballage (CC0 ne
    # demande pas de mention).
    #
    # Posée à même le plateau, sa moitié gauche tombait sur la bande sombre du
    # dégradé, à 1,9:1 de contraste là où un texte de 4 pt en demande 7. Un
    # bandeau d'or clair réglait le contraste mais encadrait la mention comme
    # une étiquette (propriétaire, 2026-10-27) : chaque lettre a donc un fin
    # halo d'or clair, comme une gravure, et le texte reste sur l'or. Le halo
    # est fait de copies pleines décalées en cercle, comme la lèvre de
    # carte_appli.mot_grave : un texte détouré (stroke) sortirait en police
    # Type 3 du PDF, que les imprimeurs refusent.
    #
    # Elle est écrite aux deux bouts, la seconde tournée d'un demi-tour :
    # seule en bas, elle disait le sens de la carte (2026-10-27).
    milieu = H - (b + 2.45) / 2
    halo = CA.HI

    def mention():
        m = ''
        for txt, x, ancre in (('© Lëtzebuergesch Clavier', 22, 'start'),
                              ('Usage scolaire libre · vente interdite', 278, 'end')):
            for k in range(16):
                a = k / 16 * 2 * math.pi
                m += CA.texte(f'{x + .6 * math.cos(a):.2f}', f'{milieu + 2.7 + .6 * math.sin(a):.2f}', txt, 7.5,
                              halo, 'bold', ancre=ancre)
            m += CA.texte(x, milieu + 2.7, txt, 7.5, CA.TRAIT, 'bold', ancre=ancre)
        return m

    s.append(mention())
    s.append(f'<g transform="rotate(180 {cx} {cy})">{mention()}</g>')
    s.insert(0, f'<defs>{CA.defs_joyaux()}</defs>')
    return '\n'.join(s)
