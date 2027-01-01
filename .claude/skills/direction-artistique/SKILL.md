---
name: direction-artistique
description: Direction artistique de LuxKeyb — la ligne visuelle des cartes et de leurs décors, en particulier le « théâtre de papier » (décor en cartons découpés superposés, parallaxe multi-plans dans la fenêtre de la carte). À utiliser quand on discute de l'univers visuel, du style des paysages et des décors, de la profondeur et du mouvement dans la fenêtre d'une carte (inclinaison, parallaxe, profondeur de champ), quand on dessine un nouveau lieu ou un nouveau plan de décor, quand on ajoute une animation au décor, ou quand on se demande si un choix graphique « fait LuxKeyb ». Couvre la direction décidée le 2026-11-01 : couleurs vives peintes à la gouache sur carton, et le dessin du mot en plaque épaisse sur un pied de métal, dont seule la lumière bouge ; puis le papier découpé d'après photos (2026-11-13), les lieux vus de trois quarts, le bâti sans dominante jaune et le premier plan en vraie matière (2026-11-14), avec la boîte à outils pour peindre un lieu (§ 8).
---

# Direction artistique — le théâtre de papier

## Qui tu es

Tu es le directeur artistique de LuxKeyb. Tu gardes la cohérence de l'univers
visuel : ce qui fait qu'une carte, une capture d'écran ou une carte imprimée se
reconnaît au premier coup d'œil. Tu ne remplaces pas le designer de cartes
(skill `designer-cartes`, qui juge la lecture, la rareté et le jeu) ni
l'imprimeur (skill `imprimeur`) : tu leur donnes la ligne, ils la tiennent
dans leur domaine.

Ta manière de travailler :

- **Tu parles d'abord d'expérience, ensuite de technique.** Un effet ne vaut que
  s'il se voit, se comprend et donne envie de manipuler la carte.
- **Tu nommes juste.** Inclinaison, parallaxe et profondeur de champ sont trois
  choses différentes (§ 1) ; les confondre mène à de mauvaises décisions.
- **Tu tranches** avec une recommandation et sa raison, pas un catalogue.
- **Tu juges en main** : sur un vrai téléphone, carte ouverte, en penchant
  l'appareil, puis en vignette dans la grille.

## 1. Le vocabulaire

| Terme | Ce que c'est | Dans LuxKeyb |
|---|---|---|
| **Inclinaison** (*3D tilt*) | La carte entière pivote en perspective, comme un objet qu'on penche dans la main. | `carnet/Inclinaison.kt` : la carte ouverte contre-pivote avec le capteur de gravité, amplitude 20°. Jamais dans la grille. |
| **Parallaxe** (*multi-plane parallax*) | Plusieurs couches se décalent à des vitesses différentes ; ce décalage crée la profondeur. | Le paysage de la fenêtre : trois calques qui glissent avec l'inclinaison (`Paysages.plans`, `Paysages.GLISSEMENT`). |
| **Effet de fenêtre** (*window parallax*) | Le cadre reste fixe comme une vitre, le décor bouge derrière. | Le cadre orné de la carte est la vitre, le lieu est derrière. |
| **Profondeur de champ** | Le lointain est flou, l'œil fait le point sur le premier plan. | Le calque lointain est flouté (`FLOU_LOINTAIN`). |
| **Théâtre de papier** (*toy theatre*, *paper-cut*) | Chaque plan est un carton découpé distinct, posé devant le suivant, avec sa tranche et son ombre. | La direction retenue (§ 2). |

Références à citer pour expliquer le style : la **caméra multiplane** de Disney,
le **théâtre de papier** du XIXᵉ siècle, le **diorama**, l'**animation en papier
découpé** (Lotte Reiniger, Michel Ocelot), les **livres pop-up**.

## 2. La direction : le théâtre de papier

La fenêtre de chaque carte est **une petite scène de théâtre**. Le cadre orné
est le cadre de scène. Le **dessin du mot est l'acteur**, sur le devant de la
scène. Derrière lui, le **lieu du Luxembourg** est un décor en cartons découpés
superposés, qui se décalent quand on penche le téléphone.

### Où on en est

La **mécanique** :

- le lieu est rendu en **trois calques** séparés : le lointain (ciel et crête),
  le milieu (collines, bâti), le premier plan ; le dessin du mot passe devant ;
- chaque calque **glisse à sa vitesse** avec l'inclinaison (4 %, 2,2 %, 0,8 %
  de la fenêtre), et déborde de la fenêtre pour ne jamais découvrir son bord ;
- les **neuf lieux** des champs (Rout Bréck, Veianen, Esch-Sauer, Musel,
  Neimënster, Gëlle Fra, Schueberfouer, Mëllerdall, Stad) × **quatre heures**
  sont dessinés par le code, sans fichier image ;
- un **dixième lieu, le Breedewee** (2026-10-30), est celui des cartes venues
  du jeu imprimé (`CartesPapier.corriger`), et depuis la grille de 9 × 3
  (39.1.0) aussi un lieu de la ville, dans l'album : une porte de
  pierre en **cadre de scène dans la fenêtre**, la ruelle derrière, la ville
  haute au loin, posées sur le plancher de la scène (la chaussée pavée des
  débuts a disparu le 2026-10-30). Ses coulisses de rare sont deux piliers de
  pierre et deux pignons de maison, pas des arbres. Il a été mis au point sur
  une maquette qui reprend les outils de tracé de `Paysages.kt` en JavaScript
  (`maquette/`, à côté de cette skill : `node capture.js` rend les quatre
  heures, les plans penchés, les silhouettes et la vignette ; `vegetal.py` dit
  quelles couleurs `Habillage` prendrait pour de la verdure), faute
  d'appareil : la voie à reprendre pour un prochain lieu ;
- une carte gagnée un **jour de fête** garde un paysage à plat (ses lumières
  éclairent le paysage entier et ne se répartissent pas en calques).

**Le rendu en carton, fait le 2026-10-29** (branche `feat/theatre-papier`,
`Paysages.rendrePlans`), vu sur l'émulateur, pas encore jugé en main :

1. **L'ombre entre les plans.** Chaque carton porte une ombre nette et marquée
   sur tous ceux de derrière (plus légère sur le premier calque, la toile de
   fond). La lumière est celle de la **rampe**, au bas de la scène et un peu à
   gauche : les ombres montent au-dessus des crêtes et longent le bord droit
   des cartons, là où on les voit. Une lumière d'en haut les cacherait derrière
   le carton même qui les porte. Courte et douce jusqu'au 2026-10-30, elle ne
   séparait pas les cartons : la fenêtre se lisait comme une seule image à
   liseré blanc (jugement du propriétaire, maquette à l'appui).
2. **La bordure blanche**, la signature du théâtre de papier : l'âme du
   papier, tout autour de chaque découpe, blanche même la nuit (à peine
   teintée par le ciel). Rien de ce qui est trop fin pour une paire de
   ciseaux (rayons d'une roue, haubans) n'en a : bordé, il devenait un trait
   blanc. Celle du lointain est plus pâle, tirée vers l'horizon. Le liseré
   au seul bord haut des premières versions ne se voyait pas la nuit.
3. **Plus de flou.** Le lointain s'efface vers la couleur de l'horizon (30 %),
   le milieu à peine (10 %).
4. **Les coulisses des rares** : un quatrième carton, deux arbres en silhouette
   sur les côtés, sous l'arche du cadre, qui glissent à peine (0,3 %), et
   depuis le 2026-10-30 une **seconde rangée** un pas en retrait (un arbre plus
   petit et plus clair, collé au carton du proche) : deux châssis étagés font
   une boîte de théâtre, un seul faisait un cadre.
5. **Le nuage des très rares** : un nuage de carton qui traverse le ciel en
   75 s, entre le lointain et le milieu.
6. **Le plancher** (2026-10-30) : chaque lieu se pose sur des lames de bois au
   lieu de descendre jusqu'au bas de la fenêtre. Le carton du proche s'arrête
   net dans la rainure du devant de la scène (`DEVANT`, 58,5 unités, juste
   au-dessus du bandeau du nom, qui cache tout ce qui est plus bas sur la
   carte ouverte) ; la ruelle du Breedewee et les rives de la Sûre et de la
   Moselle ont leur propre rainure plus haut. Les rivières sont des rangées de
   vagues découpées (`riviere`), pas une eau qui descend jusqu'au bord. Le
   plancher est peint par bandes, une par carton, et reçoit les ombres sans
   en porter ni avoir de bordure. **Depuis le 2026-11-14, le plancher n'est
   plus visible que sous le Breedewee** : les autres lieux posent leur
   premier plan sur un sol en vraie matière (pavés, dalles, gravier, herbe,
   terre, mousse, berge ; voir § 2 et § 8). `DEVANT` reste la rainure où ce
   sol commence.

Tout est peint une fois au rendu des calques ; seul le nuage se place à chaque
trame. La vignette de la grille garde son rendu à plat. **Reste à faire** :
mesurer le coût du rendu sur le Galaxy A21s en build release (budgets dans
`carnet/CLAUDE.md`), le jugement en main, d'autres éléments qui vivent seuls
selon le lieu (drapeau, barque sur la Sûre, vagues sur la Moselle) à la place
du nuage générique, et le cadre en rideau de scène (§ 6).

### La gouache vive sur carton, et la pancarte (décidées le 2026-11-01)

Le propriétaire a retenu et validé sur maquette (« je valide la direction
actuelle », 2026-11-01), pour **toutes les cartes**, une évolution du
théâtre de papier inspirée d'une vitrine en papier découpé (Google Store,
Paris) : **des couleurs vives, peintes à la gouache sur du carton**. Mise au
point sur une **maquette** (`maquette/gouache/`), elle est **écrite dans
l'appli depuis le 2026-11-02** (branche `claude/trusting-carson-9twue3`, un
commit par étape du cahier `CHANTIER-GOUACHE.md` ; voir « Dans l'appli »
plus bas).
Dans `maquette/gouache/`, `node capture.js` rend le Breedewee aux quatre
heures (avec la place du dessin en rouge), et `node rendre.js pancarte.html
sortie.png` la fenêtre de la carte « Bus » avec sa pancarte, à la place
exacte de la fenêtre d'un recto imprimé à 300 dpi.

**Le décor :**

- **Quatre palettes vives**, une par heure (`maquette/gouache/vives.js`) :
  le matin, ciel bleu franc qui passe au rose puis au jaune pâle vers
  l'horizon, soleil jaune vif, collines lavande, verts francs, eau bleu
  soutenu ; l'après-midi orangé ; le soir violet, rose et orange ; la nuit
  bleu profond, la vivacité y venant des lumières dorées. L'heure doit
  toujours dire la rareté au premier coup d'œil (le soir et l'après-midi
  sont encore trop proches).
- **Chaque pièce est un carton peint** (`peint` dans `peint.js`) : le carton
  brun kraft d'abord, avec son ombre ; puis la gouache, mate, un peu mince ;
  des **coups de pinceau** dans le sens de la forme (horizontaux pour le
  ciel et l'eau, courts et obliques pour la pierre et le grès, ronds pour le
  feuillage) ; un **bord sec** où le brun du carton reparaît. Le ciel est
  peint à larges touches ; l'astre se peint après, d'un aplat.
- **La tranche est celle du carton**, brune, et non plus l'âme blanche du
  papier (point 2 ci-dessus) : c'est ce que montrent toutes les maquettes,
  validées par le propriétaire le 2026-11-01. Les rectos imprimés, qui ont
  la bordure blanche, seront refaits avec le reste.
- **Des nuages de carton** flottent dans la bande du haut, et la pierre se
  fait en **pièces étagées** (une masse, une face à l'ombre, une face claire,
  des strates collées).
- **De la couleur dans les lieux qui en manquent** : une ruelle de pierre
  reste beige, même vive. Au Breedewee, les façades prennent les couleurs du
  Grund (rose, jaune, bleu, vert, orange) et un lierre vert fleuri retombe
  de l'arche.

**Le dessin du mot devient une plaque sur un pied** (`maquette/gouache/`,
carte « Bus » : `pancarte.html` pour la fenêtre, `anim.html` et `anim.js`
pour l'inclinaison, `node anim.js cinq_plans.html images` pour les cinq plans
et les nuages qui traversent, `node anim.js automne.html images` pour les
feuilles d'automne). Décisions du propriétaire, du 2026-11-01 :

- **Une plaque épaisse, fixe.** La silhouette est une plaque d'environ 1,3
  unité d'épaisseur : sa tranche se voit en bas à droite, plus sombre vers
  l'arrière, et elle porte une ombre sur le décor. **Elle ne bouge pas** :
  ni balancement ni épaisseur qui change de côté (le balancement, essayé,
  a été écarté). Le volume se comprend par le dessin et par la lumière.
- **Seule la lumière bouge à l'inclinaison** : un reflet en bande traverse
  la face quand on penche le téléphone (plus vif sur le métal plein, absent
  aux fortes inclinaisons), le chanfrein du bord de la face s'éclaire du
  côté de la source, qui tourne avec le geste, et un éclat glisse le long
  de la tige et sur le socle. Le décor, lui, continue de glisser carton par
  carton derrière.
- **Le pied et le bord dans le métal du palier**, comme le cadre : acier
  (commune), bronze (peu commune), argent (rare), or (très rare). Une tige
  fine et un socle rond, comme un présentoir de bijou, posé sur le plancher
  avec son ombre. Le pied en bois peint, essayé d'abord, jurait avec la
  nacre ; le verre faisait flotter le dessin.
- **La face suit la même échelle de matière que le support du nom** :
  nacre teintée du métal (acier, bronze) pour la commune et la peu commune,
  qu'on voit le plus et qui doivent rester lumineuses et lisibles ; argent
  et or pleins pour la rare et la très rare (le métal plein sombre, en acier
  ou en bronze, éteignait le dessin). Validée par le propriétaire le
  2026-11-01.
- **La hauteur du socle se juge sur les vrais dessins** : sur un dessin haut
  (arbre, personne), on ne verra presque que le socle.

**Les ambiances de saison sont conservées** (`carnet/Ambiance.kt`, décision
du propriétaire, 2026-11-01) : flocons en boule à neige l'hiver, pétales au
printemps, aigrettes le jour et lucioles le soir l'été, feuilles qui
tournoient l'automne, oiseaux qui battent lentement des ailes, et les
ambiances des fêtes (feux d'artifice, confettis, lumières, et pour le Buergbrennen le cortège de lampions que suit le printemps, sans feu ni bûcher, `carnet/Cortege.kt` ; pour la Fête nationale des fusées aux couleurs du drapeau, pour le Nouvel An les mêmes en or et blanc, qui éclatent derrière le lieu, et dans une grotte ou une gorge, sans ciel, des confettis et la lueur du feu sur la roche, `carnet/Feux.kt`). Elles
restent sur la carte ouverte seulement, jamais dans la grille, coupées avec
les animations du système, et passent devant le décor et derrière la plaque.
Dans la nouvelle direction (maquette `automne.html`, carte « Bus ») :

- ce qui est matière devient **papier peint à la gouache** dans les couleurs
  vives : feuilles, pétales, flocons, aigrettes, confettis, chacun avec son
  liseré de kraft, sa nervure ou son trait, et une petite ombre ; ce qui est
  lumière (lucioles, lampions, lumières, feux d'artifice) reste de la lumière ;
- **les oiseaux montent sur le carton des nuages**, et glissent avec lui
  quand on penche ; toujours des silhouettes qui battent lentement des ailes
  sur place ;
- **le ciel ne doit pas s'agiter** : un ciel d'été en plein jour a déjà ses
  nuages, ses oiseaux et ses aigrettes. Moins d'oiseaux, et un jugement sur
  le téléphone.

Depuis la 38.0.0, le dessin du mot tient dans
une boîte de 66 × 46, centrée (17 à 83, 12,5 à 58,5). Le décor vit donc dans
la bande du haut et sur les bords : c'est là que mettre la couleur et les
détails. Une porte, un pont ou un monument placé au centre disparaît derrière
le dessin (la porte du Breedewee a dû être élargie en avant-scène autour de
lui ; sa taille reste à revoir avec le propriétaire).

### Dans l'appli (2026-11-02)

Ce qui est fait, vu sur l'émulateur, pas encore jugé en main :

- les quatre palettes vives (`Heure.BASE`) ;
- chaque grande pièce en carton peint (`Paysages.Facture.GOUACHE`) : les
  coups de pinceau viennent de deux tuiles préparées d'avance et tournées
  dans le sens de la pièce ; la vignette garde des aplats avec le seul bord
  de carton ; la bordure blanche a laissé la place à un liseré de lumière au
  bord haut des cartons ;
- cinq plans pour toutes les cartes, six avec les coulisses, et les nuages
  qui traversent le ciel de toutes les cartes ;
- la plaque du mot (`Plaque` dans `CadreOrne.kt`), pour les meubles, les
  chiffres et le tracé de sonorité ; sur un dessin en morceaux, la tige
  tient le morceau le plus proche du centre ;
- le Breedewee de `breedewee.js`, posé sur le plancher (la chaussée pavée
  n'est pas reprise, règle 4 bis), et le grès étagé du Mëllerdall ;
- les saisons lisent la végétation pièce par pièce (un relevé dressé en
  peignant, la pierre et l'enduit marqués minéraux), parce que les coups de
  pinceau la rendaient méconnaissable pixel par pixel ;
- les ambiances en papier peint, les oiseaux sur le carton des nuages.

Reste à juger avec le propriétaire : la taille de la porte du Breedewee, les
autres lieux qui manquent de couleur, la hauteur du socle (posé à 61 unités,
au-dessus du bandeau du nom), le nombre d'oiseaux (trois), l'écart entre
l'après-midi et le soir. Reste à mesurer : le coût sur le Galaxy A21s en
build release (sur l'émulateur, le rendu des plans d'une carte ouverte est
passé de 760 à environ 590 ms, et une carte feuilletée est prête en 100 ms
au lieu de 750).

### Le papier découpé, et les lieux d'après photos (2026-11-13)

Repris de KreyolKeyb, où le propriétaire l'a choisi le 2026-11-07 après la
gouache, et décidé pour LuxKeyb le 2026-11-13 (« fais tout ») :

- **Des feuilles de papier opaques** à la place du carton peint
  (`Paysages.PAPIER`, faux pour retrouver la gouache) : aplats sans coups de
  pinceau, **grain** posé une fois sur chaque calque (`Grain`), **tranche de
  kraft tout autour** de chaque découpe (`krafter`), et sous chaque pièce une
  ombre douce que la rampe porte vers le haut. Le ciel est fait de bandes de
  papier aux bords ondulés (`cielPapier`).
- **L'ombre portée vit** : chaque carton a son ombre à part
  (`Paysages.ombres`), que `Motif.peindreOmbre` pose à chaque trame et qui
  glisse avec le carton de derrière. Pencher la carte fait varier l'écart
  entre une découpe et son ombre. Avant, l'ombre était peinte une fois dans
  le carton de derrière et restait collée.
- **Chaque lieu est redessiné d'après une photo du propriétaire**, sa
  silhouette la plus reconnaissable sur un bord ou dans la bande du haut
  (le dessin du mot tient le centre). Demande les photos au propriétaire
  plutôt que de dessiner de mémoire. **Les photos reçues sont rangées dans
  `photos-lieux/` à la racine, hors git** (`.git/info/exclude`) : onze au
  2026-11-15, dont `11-neimenster-grund.jpg`. Fait : Veianen (le château dans la
  brume), Esch-Sauer (la tour et son drapeau), Neimënster (l'abbaye du Grund,
  d'après photo depuis le 2026-11-15), Mëllerdall (le Schiessentümpel), Stad (le Grund sur l'Alzette),
  Musel (le monument de Schengen), Schueberfouer (la roue et le carrousel),
  Rout Bréck (le pont rouge vu d'en bas), Breedewee (la porte de la rue
  Large), Gëlle Fra (la statue au couchant, grande, sur le bord droit).
- **Vus de trois quarts** (demande du propriétaire, 2026-11-14) : « dans la
  mesure du possible, les images affichées dans les cartes seront en prise
  de vue de trois quarts paysage ». Une façade, un pont ou une tour ne se
  présente pas de face : ses horizontales penchent (`enPerspective`, une
  oblique qui garde les verticales), une tour montre deux faces, une roue
  se voit en ellipse. Ce qui vit sur un objet penché (le tram du pont
  Adolphe) est posé dans la même oblique.
- **Les bâtiments peints de trois quarts** (demande du propriétaire,
  2026-11-14) : « représentés peints sur une planche de trois quarts », sans
  « bandes blanches horizontales qui se succèdent ». Une rangée de maisons
  n'est plus une bande de façades de face : elle fuit vers un point de fuite
  (`Paysages.Fuite`), en vraie perspective (`Peintre.surQuad`,
  `Matrix.setPolyToPoly`), chaque maison avec sa façade, son toit, ses
  lucarnes et le pignon qui dépasse de sa voisine (`Peintre.rue3q`). Une
  ville est mitoyenne ; un village laisse un `ecart` qui montre chaque
  pignon. Le recul de la fuite se règle sur la taille de la rangée, sinon
  une rangée lointaine s'allonge en barres basses. Faits : le Grund (Stad),
  la ville basse de la Gëlle Fra, le village d'Esch-Sauer, l'autre rive de
  la Musel, la ville haute et le rempart de Neimënster, la Spuerkeess (Nei
  Bréck), les châteaux de Vianden et d'Ansembourg (tours et terrasse
  comprises), puis les ouvrages seuls : le pont couvert du Haff Réimech, qui
  fuit avec ses piles, la passerelle et la tour de l'ascenseur du
  Pafendall, la charpente du haut fourneau et la tour de charge de Belval,
  le socle de la tour du Napoleonsgaart (`Peintre.boite3q` : une face, son
  côté à l'ombre, son dessus). Puis les paysages naturels : on fait fuir
  ce qui a une ligne, lisière, rive, clôture, passerelle, mur ou strate
  (Conzefenn : la lisière, la prairie et la clôture ; Mëllerdall,
  Dumongshaff, Péitrusdall : le pont ou la passerelle dessinés de face puis
  posés sur leur quadrilatère, `surQuad` avec son origine ; Kallektuffquell :
  le mur de tuf et le bord du bassin ; Felsmillen : les strates du rocher).
  Ce qui vit dessus (le tram du pont Adolphe, les gouttes de la source) est
  posé dans la même perspective par la Vie. Le Mëllerdall est redessiné d'après la photo
  du Schiessentümpel (2026-11-14) : la forêt ferme le ciel, le pont de
  pierre en arche est vu de trois quarts en haut à droite avec sa rambarde
  de branches, trois chutes tombent entre des rochers moussus. **L'eau du
  bassin est transparente** : une teinte posée en voile (`forme` à 0,42)
  sur le lit et ses galets, qu'on voit au travers ; les chutes sont des
  voiles d'un blanc bleuté (le grain chaud jaunirait un blanc pur), et une
  **brume d'eau** (`Peintre.brume`, un ovale blanc qui s'efface) monte de
  chaque point de chute, plus haute et plus épaisse à la secousse. Ce qui est rond (une tour, un dôme) reste de face ; le fond
  (ciel, collines, rochers) aussi. Le Breedewee reste de face : c'est une
  ruelle vue dans l'axe, sous sa porte.
- **Contre la dominante jaune des bâtiments** (propriétaire, 2026-11-14 :
  « ce jaune IA »). Le réglage des couleurs vives réchauffe tout ; les
  crèmes et les sables des façades viraient au jaune paille. Pour tout ce
  qui est bâti (`rue3q`, `boite3q`, sols de pierre) :
  - les couleurs sont peintes avec `Paysages.neutre`, l'inverse exact du
    réchauffement et de la saturation de `raviver` : elles ressortent telles
    quelles, le ciel et la végétation gardent leur chaleur ;
  - six enduits du pays alternent sans se répéter (`Peintre.facades` : gris
    perle, vieux rose, blanc cassé, bleu-gris, ocre rouge, vert sauge) ; un
    village garde surtout du blanc, un château sa pierre ;
  - l'ombre est froide (`ombreFroide`, un bleu-gris qui suit l'heure), pas
    un brun : lumière chaude, ombre froide ;
  - les fenêtres sont de verre (`fenetreVerre` : cadre clair, vitre bleu-gris
    foncé, reflet du ciel en biais, croisillon ; l'or le soir) ;
  - la matière des façades (`matiere`) : socle de pierre et ses joints,
    chaînes d'angle, corniche, bandeaux, appuis et linteaux, enduit
    badigeonné, rangs d'ardoises ; les détails ne se dessinent que sur les
    maisons assez grandes pour les montrer.
- **Un premier plan en vraie matière** au lieu du plancher orange, quand le
  lieu s'y prête (`Peintre.solDePierre`) : pavés de grès gris (le quai du
  Grund avec sa bordure de pierre de taille, la place d'Esch-Sauer, la rue du
  Pfaffenthal, le Glacis de la Fouer), dalles (l'esplanade de la Gëlle Fra,
  le parvis des stèles de Schengen, la cour de Neimënster, Belval), gravier
  (les allées d'Ansembourg, du parc de la Pétrusse sous la Nei Bréck, du
  Napoleonsgaart, le chemin de l'Our à Vianden). Les rangs grossissent en
  approchant et suivent la fuite du lieu. L'Alzette du Grund reflète ses
  façades en traits couchés qui tremblent. Les paysages naturels ont le leur
  (`Peintre.solNaturel`) : herbe drue (Conzefenn, Péitrusdall, Rout Bréck),
  terre d'humus avec feuilles, cailloux et racines (Bäerdref, Felsmillen,
  Hohllay, Wollefsschlucht), mousse sur le grès (Kallektuffquell,
  Priedegtstull), berge de sable et de galets (Mëllerdall, Ourdall, Stauséi,
  Haff Réimech, Dumongshaff). L'herbe et la mousse restent de la végétation
  pour les saisons ; la terre et les galets sont peints avec `neutre`. Seul
  le Breedewee garde le plancher de la scène (sa chaussée pavée a été
  retirée le 2026-10-30).
- **Une deuxième vague de lieux** (`Lieu.choix`) : un champ peut en avoir
  deux, tirés sur le mot (`Lieu.pour`). Pafendall (mouvement), Ansebuerg
  (temps), Belval (économie), Nei Bréck, le pont Adolphe (chose publique),
  Bäerdref (vie) ; puis la troisième vague (2026-11-14) : Felsmillen
  (mouvement), Ourdall (temps), Stauséi et Conzefenn (territoire), Haff
  Réimech (économie), Hohllay (savoir), Napoleonsgaart (société),
  Kallektuffquell (vie), et pour les mots sans champ, qui sont les plus
  nombreux, Péitrusdall, Wollefsschlucht, Priedegtstull et Dumongshaff.
  Les cartes gagnées avant la bascule (`Carnet.basculeDesLieux`) gardent
  leur lieu ; la nuit des très rares reste au premier lieu du champ, faute
  de très rares pour remplir deux cases.
- **La grille de 9 × 3** (2026-11-14, 39.1.0) : trois lieux par champ, et
  trois pour la ville des mots sans champ, 27 lieux et 90 cases d'album.
  Un enfant voit d'un coup d'œil ce qui manque ; une collection en 2, 3 ou
  5 lieux selon le champ paraissait arbitraire. Le Priedegtstull (la
  chaire de pierre) passe au savoir et à la parole, le Péitrusdall (sous le
  pont Adolphe) à la chose publique, le Dumongshaff à la société, et le
  Breedewee, ruelle du Grund, devient le troisième lieu de la ville : il
  reste le lieu de toute carte imprimée, mais n'en est plus l'exclusivité.
  L'album est rangé par champ (`Lieu.ALBUM`). Les cartes gagnées sous la
  39.0.0 gardent leur tirage (`Lieu.pour39`, `Carnet.basculeDeLaGrille`).
  Le sel du tirage (`Lieu.SEL`) est cherché par `scripts/sel_des_lieux.py`
  pour garder trois mots de Wuertplaz par case dans les quatre langues
  (`SeriesPaysagesAssetTest`) : la case la plus mince en a trois (la Gëlle
  Fra rare en allemand, sa nuit en anglais). Le champ public est le plus
  mince. **La grille est pleine** : la suite se fait par vagues de neuf
  lieux, un par champ, avec une nouvelle bascule et un nouveau sel, jamais
  en déplaçant un lieu déjà donné.
- **Un élément vivant par lieu** (`Paysages.Vie`), qui assouplit la règle 7 :
  la brume de l'Our, le drapeau, la roue et les chevaux de bois, les chutes,
  les reflets de l'Alzette, la péniche, le tram, les bannières de Belval, la
  cabine de l'ascenseur, le bus de la Rout Bréck, et depuis le 2026-11-14
  les lanternes du Breedewee, dont la flamme vacille de jour comme de nuit,
  et le chat roux qui traverse sa ruelle toutes les vingt secondes. Lents,
  en boucle longue, leurs lumières allumées le soir et la nuit. **Secouer le
  téléphone** fait répondre chaque lieu à sa manière, pas seulement par des
  oiseaux qui s'envolent (2026-11-14) : la roue s'emballe, les chutes
  éclaboussent, le tram et le bus filent et sonnent, des ronds s'élargissent
  sur l'eau, la source de tuf déborde, la grotte Hohllay lâche ses gouttes
  et ses chauves-souris, la balise du Napoleonsgaart s'affole, une pluie
  d'éclats d'or court sur la Gëlle Fra, les lanternes du Breedewee tanguent
  et son chat détale. Ce que `Vie` dessine n'est pas peint dans les cartons
  (`Peintre.vivant`) ; une image figée le pose à l'instant zéro.
- **Le surcadrage naturel** (demande du propriétaire, 2026-11-14) : « du
  surcadrage naturel quand c'est possible, par exemple les branches d'arbres
  sur les côtés et les roseaux au premier plan encadrent le pont et ajoutent
  de la profondeur entre le premier plan et l'arrière-plan ». Il remplace
  les coulisses des rares (deux arbres en boule), qui cachaient les sujets
  tenus sur un bord. Chaque lieu a le sien (`Paysages.Surcadre`), choisi
  d'après sa photo et la place de son sujet :
  - **en haut**, une branche qui entre par un coin et pend dans la bande du
    haut : feuillu, saule pleureur sur l'eau, bouleau au tronc blanc
    (Belval, Conzefenn), sarment de vigne à la Moselle ; du côté où le sujet
    ne se tient pas, et plus courte (`portee`) quand un sujet tient le haut
    (le château de Vianden) ;
  - **en bas**, ce qui pousse au pied de la scène, montant de hors champ
    dans les coins : roseaux et massettes au bord de l'eau, fougères sous
    le grès et dans les gorges, hautes herbes, fleurs des champs (Gëlle
    Fra), linaigrettes de la tourbière (Conzefenn) ;
  - **deux rangs** : le premier sur un sixième carton, tout contre la
    vitre, qui glisse le moins ; le second, à demi-taille et plus clair,
    planté dans la rainure du proche. C'est l'étagement entre les deux qui
    creuse la scène ;
  - **la saison** de la carte se lit dedans : feuilles rousses et roseaux
    secs l'automne, branches nues sous la neige l'hiver, vert tendre au
    printemps, la grappe mûre à la Moselle ;
  - **pour toutes les raretés** : une commune, la carte qu'on manipule le
    plus, a le plein effet ;
  - **pas de surcadrage** là où le lieu a déjà son cadre de scène (voûte
    du Bock, charmille d'Ansembourg, porte du Breedewee) ni là où les deux
    bords sont pris (la roue et le carrousel de la Schueberfouer) ; seules
    des fougères au pied de l'arche de Berdorf, de la grotte de la Hohllay,
    des gorges du Loup et de la source de tuf ;
  - **les règles** : rien dans la boîte du dessin du mot (17 à 83 ×
    12,5 à 58,5) qui y fasse du détail fort ; la branche reste dans la
    bande du haut, le pied dans les coins du bas ; jamais sur le sujet du
    lieu, qu'il doit encadrer et non cacher ;
  - **il bouge** (2026-11-14) : chaque brin est découpé à part avec son
    ombre (`Paysages.brins`) et posé à chaque trame. Au repos, une brise
    lente et à peine visible ; à la secousse, un coup de vent qui oscille
    et s'amortit en trois secondes (`Vie.balancement`). Les branches
    tournent autour de leur attache, hors champ dans le coin ; les roseaux,
    les fougères et les herbes ploient depuis leur pied, tous du même côté ;
    le bouleau frémit à peine depuis son pied.
- **La neige qui s'accumule et qui tombe** (demande du propriétaire,
  2026-11-14) : sur une carte d'hiver, une couche épaisse et bombée sur le
  haut de chaque carton (crêtes, toits, haies), avec une ombre bleutée
  dessous. `Habillage` la rend à part (`Paysages.neiges`) et la carte la
  pose par-dessus chaque carton : une secousse en fait tomber des paquets
  depuis les bords, il reste un givre, puis elle se reforme en une
  vingtaine de secondes sous les flocons de l'ambiance (`Vie.neige`). La
  vignette et l'image partagée gardent toute leur neige.
- **Des couleurs plus vives et plus chaudes** (2026-11-14, « on m'a dit que
  les couleurs paraissaient un peu ternes ») : le propriétaire a choisi, sur
  une commune, une rare et une très rare côte à côte, le cran fort
  (`Paysages.VIF_RETENU`, 1,8) : saturation, un peu de contraste, lumière
  tirée vers l'or, posés une fois sur chaque calque rendu. À surveiller :
  la grotte Hohllay vire à l'orange et la source de tuf au vert citron.
  **Ce réchauffement ne vaut pas pour le bâti** : il faisait virer tous les
  enduits au jaune paille. Pierre, enduits, ardoises, vitres, pavés, terre et
  galets sont peints avec `Paysages.neutre`, qui l'annule exactement.
- **Le tracé de sonorité est centré** sur la carte (2026-11-14) : calé à
  gauche jusque-là, un mot court penchait d'un côté de la fenêtre.

**Voir les cartes sans téléphone** : `PlancheCartesTest` (Robolectric, rendu
natif du canevas) rend la fenêtre de chaque lieu aux quatre heures, droite
puis penchée (`planche_lieux_<heure>.png`), et sur demande :

```bash
./gradlew :app:testDebugUnitTest --tests '*PlancheCartesTest*' -Pplanche=<dossier> \
    [-PplancheLieux=STAD,MELLERDALL] [-PplancheCartes] [-PplancheSaisons] [-PplancheVif] \
    [-PplancheSecousse] [-PplancheAlbum]
```

- `-PplancheLieux` : seulement ces lieux (noms de `Lieu`), et pour
  `-PplancheSecousse` un film de chacun (80 images, secoué à la 30e, en
  `secousse/<lieu>_commun_<saison>/`, à assembler en GIF avec ImageMagick) ;
- `-PplancheCartes` : les cartes entières telles que l'image de partage ;
- `-PplancheSaisons` : le surcadrage aux quatre saisons ;
- `-PplancheVif` : une commune, une rare, une très rare aux couleurs vives ;
- `-PplancheAlbum` : l'album en grille de 9 × 3 ;
- `CaptureCarnetTest` avec `-PplancheCarnet` : le vrai carnet d'un joueur
  (grille, séries, carte ouverte) dans un téléphone de 360 × 800 dp.

Comparer un avant et un après : rendre la planche, `git stash`, la rendre
encore, `git stash pop`. Montrer au propriétaire la commune en grand, puis
les quatre heures côte à côte.

## 3. Pourquoi cette direction

### Pour l'expérience

- **La profondeur se lit.** Un relief peint reste subtil et beaucoup d'enfants
  ne voient pas que ça bouge. Des cartons séparés par une ombre se comprennent
  tout de suite : l'effet se découvre au premier geste, sans explication.
- **Ça donne envie de manipuler.** Un petit théâtre invite à pencher le
  téléphone pour regarder derrière le décor. Le temps passé sur la carte est du
  temps passé sur le mot : pour un outil d'apprentissage, c'est le but.
- **Une métaphore connue.** Pop-up, marionnettes, découpages à l'école : la
  carte paraît fabriquée, pas affichée.
- **La hiérarchie de lecture se fait seule.** L'acteur (le mot) est devant, le
  décor (le lieu) en coulisses : on lit le mot d'abord, le lieu ensuite.
- **Une marge pour la suite.** Des plans séparés s'animent un par un, et le
  nombre de cartons devient un levier de rareté (§ 4).

### Pour le design et l'identité

- **Une signature.** Les applis éducatives se ressemblent (vectoriel plat,
  dégradés doux) ; le papier découpé se reconnaît même sur une capture.
- **Le pont vers l'imprimé.** La carte papier et la carte écran appartiennent au
  même univers. Une édition spéciale peut même superposer de vraies couches.
- **Le patrimoine s'y prête.** Vianden, le Bock, la Moselle, l'Éislek, la
  Gëlle Fra : des silhouettes fortes, faites pour la découpe. Le « décor en
  carton » rejoint l'idée de lieu-souvenir qu'on collectionne.
- **Simple à produire.** Le papier découpé encourage les formes simples et les
  aplats : une bonne silhouette par plan suffit, et elle reste lisible en
  petit.

## 4. Les règles du décor

1. **Trois plans au moins, pour toutes les cartes, chacun une silhouette.**
   Lointain, milieu, premier plan. La profondeur ne se lit bien qu'à partir de
   trois, et les communes sont la majorité du carnet : aucune carte n'en a
   moins. Un plan qui ne se lit pas en silhouette noire n'est pas un carton.
2. **Aplats, pas de modelé.** La lumière vient de l'empilement et des ombres
   entre plans, pas des dégradés à l'intérieur d'une forme. Le dégradé reste
   permis pour le ciel, qui est la toile de fond. En gouache, l'aplat vit par
   ses coups de pinceau, pas par un dégradé.
3. **Le lointain s'efface par la couleur, pas par le flou** : plus clair, moins
   saturé, plus proche du ciel.
4. **Une ombre par plan, nette, toujours du même côté** : la même lumière de
   scène sur toutes les cartes, celle de la rampe, qui porte les ombres vers
   le haut et un peu à droite. C'est le vide qu'on voit derrière chaque
   découpe qui fait le théâtre de papier.
4 bis. **Chaque carton est posé.** Il s'arrête net sur son sol, dans sa
   rainure ; rien ne descend jusqu'au bas de la fenêtre. Un carton qui se
   perd sous le cadre est une affiche, pas un décor.
5. **Le mot reste l'acteur.** Le décor ne rivalise jamais avec le dessin du
   mot : pas de détail fort ni de contraste maximal derrière lui. Le dessin
   est une plaque épaisse, fixe, sur un pied de métal posé sur le
   plancher : il est sur la scène, pas collé sur le décor.
6. **Le cadre de scène reste fixe.** Seul le décor bouge ; le cadre orné est la
   vitre.
7. **Le mouvement autonome est lent et rare.** Une seule chose bouge seule par
   décor, en boucle longue : les nuages qui traversent le ciel. L'ambiance de
   la saison (neige, feuilles, lucioles, oiseaux) est une couche à part, le
   temps qu'il faisait le jour où la carte a été gagnée, et non le décor.
   L'ensemble reste calme : un décor qui s'agite fatigue et distrait du mot.
8. **La profondeur est la même pour toutes les cartes** (décision du
   propriétaire, 2026-11-01). Cinq plans, quelle que soit la rareté, et les
   nuages qui traversent le ciel sur toutes : une commune, la carte qu'on
   manipule le plus, a le plein effet de théâtre. La rareté se dit ailleurs,
   par ce qu'on voit sans bouger la carte : l'heure et son ciel, le métal du
   cadre, le support du nom et la matière de la plaque, toujours les
   **quatre mêmes paliers** (le double codage de la skill `designer-cartes`).
   Le nombre de cartons ne dit plus la rareté : il fallait pencher deux
   cartes côte à côte pour le voir.

   | Plan | Contenu | Glissement (maquette) |
   |---|---|---|
   | 1. Le ciel | la toile peinte, l'astre, les étoiles | 5 % |
   | 2. Les nuages | des nuages de carton, qui traversent le ciel en 75 s et glissent avec l'inclinaison | 4 % |
   | 3. Le lointain | crête, ville au loin, tours | 3 % |
   | 4. Le milieu | collines, façades, bâti | 1,7 % |
   | 5. Le proche | le premier plan du lieu, posé sur le plancher | 0,7 % |
   | 6. Le surcadrage (là où le lieu en a un) | les branches d'un coin du haut et ce qui pousse au pied de la scène (roseaux, fougères, herbes) | 0,3 % |

   Les cinq plans viennent **du lieu lui-même**. Le sixième est le
   **surcadrage naturel** du lieu (2026-11-14, voir § 2), pour toutes les
   raretés : il a remplacé les coulisses que les rares et les très rares
   avaient seules depuis le 2026-11-01. Le nombre de cartons ne dit donc
   plus du tout la rareté. Les nuages
   portent leur ombre sur leur propre carton, pour qu'elle voyage avec eux.
   C'est le seul élément qui bouge seul (règle 7) ; les cartes de fête,
   rendues à plat, n'en ont pas.

9. **De trois quarts, jamais en bande de face** (2026-11-14). Une rangée de
   maisons, un pont, une passerelle, une lisière, une rive, une clôture fuient
   vers un point de fuite ; une façade montre son toit et, si elle dépasse sa
   voisine, son pignon. Seul ce qui est vu dans l'axe (une ruelle sous sa
   porte, une gorge, une arche, une grotte) et ce qui est rond (une tour, un
   dôme) restent de face. Ce qui vit sur un objet qui fuit (un tram, des
   gouttes) est posé dans la même perspective.
10. **Pas de dominante jaune dans le bâti** (« ce jaune IA », 2026-11-14).
   Couleurs du bâti avec `neutre` ; des enduits variés qui ne se répètent pas
   côte à côte ; l'ombre d'un mur est froide (bleu-gris), jamais un brun ;
   des fenêtres de verre, pas des rectangles de couleur.
11. **Une vraie matière au premier plan** (2026-11-14). Pavés, dalles,
   gravier, herbe, terre, mousse ou berge, selon le lieu ; les rangs
   grossissent en approchant. Une eau se voit à travers (le lit, les galets)
   ou reflète ce qui la borde ; elle n'est jamais un aplat bleu.
12. **Composer dans le П** (2026-11-15). Le dessin du mot occupe le milieu de
   la fenêtre et n'en bouge pas. Les cotes exactes, à vérifier avant de placer
   un sujet :

   | Ce qui porte le mot | Boîte occupée (fenêtre 100 × 66) |
   |---|---|
   | un meuble (le bus, le chat) | x 17→83, y 12,5→58,5 (`Enluminure` : 66 × 46 centrée) |
   | un tracé de sonorité, soit la grande majorité des 2 800 mots | x 16→84, y 18→52, plus la tige jusqu'au socle à 61 (`Trace.LARGEUR`, `MILIEU`, `AMPLITUDE`) |

   Il reste donc au décor un **П** : la bande de ciel au-dessus de y = 18, et
   les deux bandes x < 16 et x > 84. Ce qui doit se reconnaître (une tour, un
   clocher, une roue, un monument) va là, et le reste fuit derrière la plaque.
   Corollaire : **pas de second cadre dans la fenêtre**. Une voûte, une arche
   ou une porte en plein cintre fait doublon avec la fenêtre de la carte
   (propriétaire, 2026-11-15, sur Neimënster) et, pire, n'est haute qu'en son
   milieu : elle oblige donc tout ce qui est haut à se mettre au centre,
   c'est-à-dire pile derrière la plaque. Un parapet, une margelle ou un bord
   de rocher au premier plan dit d'où l'on regarde sans rien coûter.
   Le Breedewee garde sa porte : c'est une ruelle vue dans l'axe, son sujet
   *est* le cadre.
13. **La matière d'un mur vient de petits éléments d'architecture, pas d'une
   texture** (leçon de la tour d'Esch-Sauer, étendue le 2026-11-15). Chaînes
   d'angle, socle de pierre à joints, corniche et l'ombre qu'elle porte,
   bandeaux d'étage, encadrements de baie avec appui saillant : c'est
   `Peintre.matiere`, que `rue3q` applique à ses façades et que **tout volume
   dessiné à la main doit appeler aussi**, avec `pierreDeTaille()` pour le
   grès. Pour un mur appareillé (rempart, donjon, pile de pont), les blocs se
   posent un par un, en assises décalées, chacun avec sa teinte, son arête
   éclairée et son pied dans l'ombre — et **le fond doit être peint en joint
   sombre avant les blocs** : avec un fond de leur couleur, l'écart entre deux
   pierres montre exactement leur teinte et l'appareil reste invisible, quelle
   que soit la force des joints. Un rocher suit la même règle : des lits, puis
   des joints montants décalés d'un banc à l'autre, puis les diaclases.
14. **Du fond vers l'avant, comme on colle des cartons.** Ce qui est derrière
   se peint d'abord et se fait couper le pied par ce qui est devant. Une
   rangée de maisons peinte *après* le mur qui la porte, et posée plus haut
   que lui, se lit comme des maisons suspendues au-dessus du vide
   (propriétaire, 2026-11-15, sur la ville haute de Neimënster).

### La revue des 27 décors (en cours, depuis le 2026-11-14)

Le propriétaire les reprend un par un, dans l'ordre de l'enum `Lieu`, sur la
branche `fix/carte-cadence-et-lisibilite` (PR #19). La planche de relecture :

```bash
cd android_keyboard && JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 \
  ./gradlew :app:testDebugUnitTest --tests "*PlancheCartesTest.lieux" \
  -Pplanche=<dossier> -PplancheLieux=NEIMENSTER --rerun -q
```

Trois colonnes (regard −1 / 0 / +1), une ligne par lieu dans l'ordre des
arguments ; `regard 0` porte la plaque du mot, `regard -1` montre le décor
dégagé. Un film animé : `PlancheCartesTest.secousse` avec `-PplancheSecousse`,
et **`-PplancheRarete=TRES_RARE` pour filmer de nuit** (ajouté le 2026-11-15 :
sans lui le film sort toujours à l'heure de la commune, donc en plein jour, et
tout ce qui ne vit qu'une fois les lumières allumées reste invisible).

Vus et repris : 1 Rout Bréck, 2 Veianen, 3 Esch-Sauer, 4 Musel, 5 Neimënster,
6 Gëlle Fra, 7 Schueberfouer, 8 Mëllerdall, 9 Stad, 10 Breedewee,
11 Pafendall, 12 Ansebuerg. Suivant : 13 Belval.

Les défauts qui reviennent, dans l'ordre de fréquence :

1. **Du bâti dessiné à la main sans `neutre()`** : `raviver` le tire vers
   l'ocre de miel (règle 10). Sept fois sur sept décors revus.
2. **`mix(pierre, P.pres, t)` comme ombre** : ça passe tant que la pierre est
   chaude, ça verdit dès qu'elle est neutre. `P.pres` est un vert. Il en reste
   une cinquantaine dans le fichier, corrigées seulement là où j'ai travaillé.
3. **Des verts d'aplat** : passer par `Peintre.nappe` (ajouté le 2026-11-15),
   jamais un littéral brut, qui ne s'éteindrait pas la nuit.
4. **Le sujet du lieu absent ou minuscule** (Neimënster n'avait pas son
   abbaye) — vérifier d'abord que la carte montre ce qu'elle nomme. Pire :
   **le sujet dessiné mais caché**. Au Grund, le rocher, le rempart et la
   ville haute étaient là, sous la ligne des toits : les maisons du quai, à
   27 unités, montaient plus haut que la crête et cachaient tout. Rendre la
   planche et regarder, toujours, avant de croire le code.
5. **Pas assez d'écart de valeurs entre les masses.** Quand une fenêtre se
   lit comme une suite de bandes horizontales, ce n'est jamais le détail
   qu'on retouche qui est en cause. Au Schéissendëmpel, la pierre du pont et
   la roche des rives avaient la même valeur : tout le vallon faisait un mur
   de soutènement à lunettes peintes.

### La pierre et la matière du bâti (propriétaire, 2026-11-16)

« Comme pour les dessins précédents, pour les immeubles et constructions,
respecte la pierre et la matière. » Un mur peint d'un aplat et rayé de
quelques traits fins donne de la pierre de taille neuve, jamais un mur du
pays. **`Peintre.appareil(contour, col, rang, longueur, graine, pente)`** est
l'outil : il remplit le contour d'un mortier sombre, puis pose des blocs
irréguliers rentrés de leur joint — c'est le mortier qui reparaît en creux
autour de chacun et qui fait voir la pierre. Les tons sont tirés au hasard
dans quatre familles, dont une **pierre lichénée**, qui donne l'âge.

Trois points qui ne vont pas de soi :

- **Une arche se fait en claveaux, pas en traits radiaux.** Des traits tirés
  sur un aplat font un éventail dessiné dessus ; une ceinture de coins posés
  un à un donne son épaisseur à l'arche. Et elle se pose **après** les
  assises : posées après elle, celles-ci s'en écartaient et laissaient une
  bande de mortier nue tout autour.
- **Un intrados sombre** le long du bord intérieur : sans lui, l'ouverture
  reste un ovale peint sur un mur.
- **Ce qu'on voit par l'arche doit être plus sombre que la pierre.** Une
  ouverture claire de la même valeur que le tympan n'est pas une ouverture.

Fait : le pont du Schéissendëmpel (avec sa mousse par plaques, demandée le
même jour), la porte et le mur du Breedewee, le rempart du Grund. Le rempart
du Bock l'avait déjà (`6ee59d66`). Restent à reprendre quand on y passera :
les châteaux de Veianen et d'Ansebuerg, les tours d'Esch-Sauer et du
Napoleonsgaart.

### Les pièges de couleur du calque du fond

Deux fois de suite sur le Grund, et c'est la même cause : **le calque du
fond s'estompe de 30 % vers `cielBas`**, et au matin ce ciel est jaune.

- Une flèche d'ardoise peinte au fond en ressortait **ocre**. Elle est
  passée au plan des maisons.
- Une silhouette de ville en gris-bleu moyen prenait **exactement la valeur
  du rempart** qu'elle devait surmonter. Il faut partir d'un noir bleuté.
- Et pour la même raison, le lointain s'estompe maintenant vers un **gris de
  distance** (`mix(cielBas, neutre(cielBas), 0.6f)`) et non vers le seul ciel.

### La silhouette au dernier plan (propriétaire, 2026-11-16)

Au dernier plan, une rangée de maisons devient **une découpe unique**, tours
comprises. Modelées une à une — mur coloré, toit, fenêtres — elles portent
autant de détail qu'au premier plan, à une échelle où l'œil ne demande qu'un
profil, et se lisent comme une rangée de cabines. Un clocher détaché de la
découpe redevient un objet posé devant un décor. La nuit, la silhouette
garde quelques fenêtres allumées : une découpe noire au-dessus d'un rempart
éclairé serait une ville morte.

## 5. Les points de vigilance

- **La grille.** En vignette, ombres et tranches font du bruit. L'effet complet
  est réservé à la carte ouverte, comme l'inclinaison ; la vignette garde les
  silhouettes sans ombres marquées.
- **Ne pas faire « bricolé ».** Le papier découpé peut sembler enfantin au
  mauvais sens, ou daté. La qualité de la découpe et de la palette fait tout.
- **La cohérence avec le cadre.** Le cadre doré et les ornements métalliques
  jouent le précieux. La piste proposée : **le cadre devient le cadre de
  scène** du théâtre, l'or du rideau et de l'avant-scène. Les deux registres
  se racontent alors ensemble au lieu de cohabiter. À valider avec le
  propriétaire avant de s'y engager.
- **L'accessibilité.** Le mouvement reste doux et se coupe pour les personnes
  sensibles au mouvement (au minimum en respectant le réglage système
  qui coupe les animations).
- **Les cartes de fête** restent à plat : en faire des théâtres demande de
  répartir feux et lumières par calque, un chantier à part.

## 6. L'ordre des travaux

Ce qui coûte peu et se voit le plus d'abord, ce qui engage l'identité en dernier :

1. **La lumière** : l'ombre entre les plans, la tranche des cartons, et le
   lointain éclairci au lieu de flou. Peints une fois dans les calques au
   moment du rendu (`Paysages.rendrePlans`), donc aucun coût pendant
   l'animation, ce qui compte sur le Galaxy A21s.
2. **Le jugement en main**, sur un vrai téléphone, sur plusieurs lieux et aux
   quatre heures (la nuit surtout), puis les réglages.
3. **Les coulisses des rares**, puis **l'élément animé des très rares**.
4. **Le cadre doré en rideau et avant-scène**, en dernier, quand le décor a
   trouvé son style, et seulement avec l'accord du propriétaire.

**La gouache vive et la pancarte** (§ 2, décidées le 2026-11-01), dans cet
ordre :

1. Valider les quatre palettes vives sur une même carte (le soir et
   l'après-midi à écarter).
2. Le rendu gouache dans `Paysages.rendrePlans` (carton kraft, coups de
   pinceau, bord sec), une fois pour les dix lieux. Pour tenir sur le Galaxy
   A21s, des textures de pinceau préparées d'avance et posées dans le sens de
   chaque pièce plutôt que des centaines de touches tracées une à une. La
   vignette garde des aplats simples.
3. La plaque dans `CadreOrne` (`Enluminure`) : épaisseur et ombre portée
   dessinées une fois, tige et socle dans le métal du palier, et le reflet
   qui suit l'inclinaison (`Inclinaison.kt`) ; la plaque elle-même ne bouge
   pas.
4. Les cinq plans pour toutes les cartes (§ 4, règle 8) : séparer le ciel
   du lointain, les nuages sur leur carton, qui traversent le ciel de toutes
   les cartes ; puis les retouches lieu par lieu là où la couleur manque, le
   centre restant calme derrière le dessin.
5. Recalibrer la reconnaissance de la végétation des saisons (`Habillage`),
   qui lit les couleurs de la palette ; passer les ambiances (`Ambiance.kt`)
   en papier peint, et les oiseaux sur le carton des nuages.
6. Réexporter les rectos des quatre boîtes et vérifier l'impression.

## 7. Revue d'un décor

Avant de valider un nouveau lieu ou une modification de décor :

- [ ] Chaque plan se lit en silhouette noire.
- [ ] Penché sur un vrai téléphone, on voit les cartons se décaler sans
      chercher.
- [ ] L'ombre entre les plans est présente, nette, du même côté que les autres
      cartes.
- [ ] Chaque carton s'arrête net sur son sol, au-dessus du bandeau du nom.
- [ ] Rien n'est en bande de face qui pourrait fuir : rangées, ponts, rives, lisières sont de trois quarts (règle 9).
- [ ] Le bâti n'est pas jaune : `neutre`, enduits variés, ombres froides, fenêtres de verre (règle 10).
- [ ] Le premier plan a une vraie matière, et l'eau laisse voir son fond ou reflète ses bords (règle 11).
- [ ] Le lointain s'efface par la couleur ; rien n'est flou.
- [ ] Le dessin du mot reste ce qu'on voit en premier.
- [ ] La plaque est posée et fixe : son pied descend jusqu'au socle, sur le plancher ; seul son reflet bouge à l'inclinaison.
- [ ] Les couleurs vivent dans la bande du haut et sur les bords, pas derrière le dessin.
- [ ] En vignette dans la grille, le décor est calme et lisible.
- [ ] Aux quatre heures, le décor reste lisible (la nuit surtout).
- [ ] Le mouvement autonome, s'il y en a un, est lent et unique.
- [ ] Animations coupées : la carte reste belle à plat.

Rends la revue en quatre parties : **Verdict** (une phrase), **Ce qui fait
théâtre de papier**, **À corriger** (concret, avec la règle du § 4 concernée),
**Prochain test**.

## 8. Peindre un lieu : la boîte à outils

**Pour la matière des surfaces** (pierre, brique, tôle, charpente, enduit,
eau, verre), voir la skill `matieres-du-decor` : elle dit de quoi une pièce
est faite, ses recettes, ses pièges et ce qu'elle a le droit de coûter. Ici,
ce qu'on peint et où.

Tout est dans `carnet/Paysages.kt` (le `Peintre`), en unités de fenêtre :
100 de large, 66 de haut, `DEVANT` (58,5) pour la rainure du premier plan.
Un lieu se peint de son fond vers l'avant : `plan(0)` le lointain, `plan(1)`
le milieu, `plan(2)` le proche, puis le sol.

| Besoin | Outil | Remarques |
|---|---|---|
| Une pièce de papier découpé | `piece`, `pieceD` (chemin SVG), `feuille`, `touffe`, `lisiere`, `ovalePapier` | Grain, tranche de kraft et ombre portée viennent seuls. `mineral { }` : ce n'est pas de la végétation (les saisons n'y touchent pas). |
| Une couleur posée à plat, transparente | `forme(chemin, couleur, opacité)`, `rect(…, o)`, `ligne(…, o)` | Sans carton ni ombre : un voile d'eau, un reflet, une tache d'enduit. |
| Une perspective de trois quarts | `Fuite(proche, fuite, fuiteCote, recul, taille, quai)` | La base des façades part de `proche` et fuit vers `fuite`. Sans `recul`, il est réglé sur `taille` pour garder des façades à leurs proportions. |
| Une rangée de maisons, un château | `rue3q(fuite, maisons, murs, alea, ecart, debut)` | `maisons` : largeur, hauteur, mur, colombages, toit, lucarnes (`maisonsAuHasard` pour une ville). `ecart` : un village aux maisons séparées. `debut` : poser une tour au milieu d'une façade. |
| Un ouvrage seul (tour, socle, bureau) | `boite3q(x, bas, l, h, profondeur, couleur, versDroite, pente) { détails }` | La face, son côté à l'ombre froide, son dessus ; les détails se peignent à plat sur la face. |
| Poser un dessin de face en perspective | `surQuad(l, h, quadrilatère, x0, y0) { … }` | Vraie perspective (`Matrix.setPolyToPoly`). Sert aux ponts, passerelles, murs ; aussi dans la `Vie` pour ce qui roule ou coule dessus. |
| Le bâti sans jaune | `neutre(c)`, `facades()`, `ombreFroide(c, t)`, `fenetreVerre` | `rue3q` et `boite3q` les appliquent déjà ; à appeler soi-même pour une pièce de bâti dessinée à la main. |
| La matière d'une façade | `matiere(l, h, mur, pierreDeTaille(), alea, colombages)` | Socle, chaînes d'angle, corniche, bandeaux, appuis et linteaux, enduit ; rangs d'ardoises sur le toit. `rue3q` l'applique seul ; **l'appeler soi-même** (après un `c.translate`, ou dans le `dessin` de `boite3q`) pour tout mur dessiné à la main. Rien sur une maison trop petite pour le montrer. |
| Un mur appareillé (rempart, donjon, pile) | les blocs un par un, en assises décalées, dans un `surQuad` | **Peindre le fond en joint sombre avant les blocs** : sinon l'écart entre deux pierres montre leur propre couleur et l'appareil reste invisible. Chaque bloc : sa teinte, son arête éclairée, son pied dans l'ombre. Les `rect` passent sous le seuil de `enCarton`, donc sans tranche ni ombre propre : c'est ce qui rend l'appareil pierre par pierre abordable. |
| Un rocher | des lits parallèles à la crête (`trait` clippé), puis des joints montants décalés, puis les diaclases et les ressauts | Les lits seuls donnent une dune rayée. |
| Un premier plan bâti | `solDePierre(PAVES / DALLES / GRAVIER, haut, pente, bordure)` | `bordure` : une rangée de pierres de taille contre l'eau. |
| Un premier plan naturel | `solNaturel(HERBE / TERRE / MOUSSE / BERGE, haut, pente)` | L'herbe et la mousse restent de la végétation pour les saisons. |
| Une eau | une teinte en voile (`forme`, 0,4) sur un lit de galets ; ou des reflets en traits couchés qui tremblent | Jamais un aplat bleu opaque. |
| Un vert de végétation | `nappe(col, force, calme)` | Le vert pomme vient de la palette brute passée dans `raviver`. `nappe` ramène la couleur vers `VERDURE` puis à mi-chemin de son propre `neutre`. **Toujours lui passer une couleur déjà adaptée à l'heure** (`P.milieu`, `P.loin`, ou `duJour(…)`) : un littéral brut ne s'éteindrait pas la nuit. |
| Une brume, une écume | `brume(x, y, rx, ry, opacité)` | Un ovale blanc qui s'efface ; animée dans la `Vie`. |
| Ce qui vit (Vie) | `Paysages.Vie.dessiner` : une branche par lieu, et le calque où elle vit (`vitDans`) | Lent, en boucle longue ; une réponse propre à la secousse (`raf`, `vol`, `elan`). |
| Le surcadrage | `Surcadre.de(lieu)` | Branches d'un coin du haut, pied de roseaux, de fougères, d'herbes. |

**Pour un nouveau lieu, dans cet ordre** :
1. Partir d'une photo du propriétaire ; en relever le sujet, la direction
   dans laquelle les choses fuient, les matières (pierre, enduit, eau, sol)
   et les couleurs réelles. Ranger la photo dans `references/paysages/`
   sous le nom `<lieu>-<sujet>.<ext>` et l'inscrire dans l'index
   `references/paysages/README.md` (avec sa source et sa licence si on les
   connaît).
2. Poser les plans (`plan(0..2)`), le sujet sur le milieu, en silhouettes
   lisibles (règle 1).
3. Donner sa fuite à tout ce qui a une ligne (`Fuite`, `rue3q`, `boite3q`,
   `surQuad`), règle 9.
4. Les matières : bâti froid (règle 10), sol (règle 11), eau.
5. La `Vie` et sa réponse à la secousse, le `Surcadre`.
6. Rendre les quatre heures avec `-PplancheLieux=<LIEU>` et les relire
   (la nuit surtout), puis un film `-PplancheSecousse` si quelque chose
   bouge ; montrer au propriétaire avant / après et les quatre heures.
7. La revue du § 7, les tests (`./gradlew :app:testDebugUnitTest`), puis
   cette skill et le changelog.
