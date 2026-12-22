# Le sachet en main : idées pour la pochette

*Noté le 2026-12-20, d'après une vidéo du propriétaire (2,9 s, 4K, muette) :
un sachet de cartes du commerce tenu au pouce sous une lampe, et incliné
doucement dans la main. Complété le 2026-12-21 par un enregistrement du
propriétaire (3 s) : le bruit du même geste, le sachet qu'on manipule
(section E).*

Ce fichier détaille ce que la vidéo montre et que notre pochette
(`carnet/Dechirure.kt`) ne fait pas encore. Rien n'est codé : ce sont des
idées à reprendre une par une, avec pour chacune ce qu'on voit, ce qui
existe, ce qu'on ferait, ce que ça coûte et comment le vérifier.

Les trois cartes sorties de ce sachet ont leur propre note :
`IDEES-CARTES.md`. Le magazine qui l'offrait en couverture a la sienne :
`IDEES-MAGAZINE.md`.

Il est à la racine, comme `IDEES-A-EXPLORER.md` : une note modifiée ici ne
déclenche pas de build d'APK. Quand une idée est faite, on la marque
« ✅ Fait le … » avec le fichier et le tag, comme dans `IDEES-A-EXPLORER.md`,
section « La pochette scellée et sa déchirure ».

**Règle qui ne bouge pas** (déjà écrite dans `Dechirure.kt`) : on reprend
les **codes du genre**, jamais l'habillage d'une marque. Ni le logo, ni les
personnages, ni le jaune et le bleu du sachet filmé, ni sa typographie. Le
sachet reste rouge drapeau (`SACHET`, `#ED2939`), avec les dos de cartes
gravés de l'appli.

**Maquette** (2026-12-22) : `maquettes/sachet-et-cartes.html`, à ouvrir dans
un navigateur. Le sachet et trois cartes (Hond, Hënn, lafen), chaque idée
allumée ou éteinte à part, « Aujourd'hui » face à « Avec les idées ». Elle se
reconstruit avec `python3 maquettes/construire.py`.

---

## Sommaire

- [Ce que montre la vidéo, instant par instant](#ce-que-montre-la-vidéo-instant-par-instant)
- [Ce qui existe déjà, et qu'il ne faut pas refaire](#ce-qui-existe-déjà-et-quil-ne-faut-pas-refaire)
- [A. La lumière sur le film](#a-la-lumière-sur-le-film) : idées 1 à 5
- [B. Le volume du sachet](#b-le-volume-du-sachet) : idées 6 à 10
- [C. La face du sachet](#c-la-face-du-sachet) : idées 11 à 16
- [D. Garde-fous](#d-garde-fous) : idées 17 et 18
- [E. Le son du sachet en main](#e-le-son-du-sachet-en-main) : idées 19 à 23
- [Ordre de travail proposé](#ordre-de-travail-proposé)
- [Comment vérifier](#comment-vérifier)
- [Ce qu'on ne reprend pas](#ce-quon-ne-reprend-pas)

---

## Ce que montre la vidéo, instant par instant

La vidéo a été découpée à 4 images par seconde (12 images), puis trois
images ont été regardées en pleine résolution : le haut du sachet, son bas
et son centre. La bande son a été mesurée : elle est au niveau du bruit de
fond (−66 à −70 dB du début à la fin), il n'y a **aucun son** à reprendre.

| Instant | Position du sachet | Ce que fait la lumière |
|---|---|---|
| 0,00 s | De face, tenu au pouce par le bord gauche | Reflet doux en haut à gauche, couleurs pleines |
| 0,50 s | Le haut bascule vers l'arrière | Un grand voile blanc couvre le centre et le haut : l'illustration se délave, le logo pâlit |
| 0,75 s | Plus loin, plus petit, en trapèze | Le voile est au plus fort ; le titre de l'édition et le type de paquet sont à moitié effacés |
| 1,00–1,25 s | Décalé vers la droite | Le voile reste sur la moitié gauche ; « Pack loisir » est presque illisible |
| 1,50–1,75 s | Revient vers la caméra | Le voile remonte en haut à gauche ; des lignes vives apparaissent sur les plis du film |
| 2,00 s | Trapèze dans l'autre sens | Le voile s'éteint ; la soudure du haut s'allume |
| 2,25–2,90 s | De nouveau de face | Couleurs pleines ; un reflet mince court sur les stries de la soudure du haut |

Détails relevés en pleine résolution :

- **Soudure du haut** : fond noir métallisé, stries verticales courtes en
  rangées. Selon l'angle, ce sont des points gris (0,6 s) ou des bâtonnets
  blancs très vifs (2,8 s) : chaque strie s'allume à son tour. Le bord de la
  soudure **ondule** légèrement, il n'est pas droit.
- **Centre** : dans la tache de lumière, on voit de **fines rayures
  verticales** (le grain du film) et une tache à bord flou, pas un trait net.
  Deux ou trois plis en biais traversent le sachet.
- **Bas** : un bandeau gris translucide, bordé d'un filet blanc en haut et en
  bas, porte le nombre de cartes dans un **cercle** suivi du texte. Les deux
  coins sont des triangles rouges ; celui de droite porte un emblème rond
  **ton sur ton** (rouge plus sombre), à peine visible. Les stries de la
  soudure du bas traversent aussi ces triangles.
- **Bords** : des bandes en biais et en courbe, jaune fluo, rose et noir,
  partent des coins et encadrent l'illustration.
- **Titre de l'édition** : très grand, en capitales penchées, dégradé du vert
  clair en haut à l'orange en bas, avec un filet blanc intérieur, un contour
  sombre épais et une ombre portée.
- **Superposition** : les personnages débordent sur le bandeau rouge du haut,
  et le titre passe devant leurs pieds.

---

## Ce qui existe déjà, et qu'il ne faut pas refaire

Relevé dans `carnet/Dechirure.kt` le 2026-12-20 :

- un sachet plastifié rouge drapeau, au dégradé vif ;
- **deux reflets en biais** de position fixe (un large à 40 % de blanc, un
  étroit à 60 %), décalés seulement par le flottement (`reflet`, ±0,18) ;
- le flottement au repos (`respirer`) : 4 dp sur 3,2 s, 1,2° de penche sur
  4,6 s, le reflet qui glisse sur 5,4 s ; immobile dès que le doigt touche ;
- les **soudures** du haut (jusqu'aux pointillés) et du bas (19 dp), dentées,
  avec des stries blanches et noires alternées de 1,5 dp et les deux filets
  du pli ;
- la fente de suspension (un oblong de 32 × 10 dp) avec son bourrelet ;
- un bandeau de tête sombre translucide, le titre en or (serif gras) et le
  nombre de cartes **en texte** en bas (« 3 CARTES ») ;
- l'éventail de trois dos gravés, rendus une seule fois en mémoire
  (`dosPret`) ;
- la déchirure, sa lueur guide, la lumière de l'intérieur, les éclats, la
  colonne de lumière de la rareté et le dos qui sort (idées 19 à 22 de
  `IDEES-A-EXPLORER.md`).

Et ailleurs dans le carnet :

- `Inclinaison` fait pivoter les cartes ouvertes avec le téléphone
  (`rotationX` et `rotationY` sur le `RenderNode`, donc sans redessiner) :
  6° pour la pesanteur, 20° sous le doigt, repos relatif, la carte
  contre-pivote. `Inclinaison.posture` donne le **roulis** et le **tangage**
  dans [−1, 1].
- `Ornement.dessinerReflet` (`CadreOrne.kt`) fait déjà suivre le roulis au
  reflet d'une carte distinguée.

**Ce qui manque**, en une phrase : la pochette ne réagit pas au téléphone, sa
lumière est un trait et pas un voile, elle est plate, et sa face n'a ni
profondeur ni repères à lire sans texte.

---

## A. La lumière sur le film

### 1. Le reflet suit l'inclinaison du téléphone

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. La lampe suit le roulis et le tangage du capteur de pesanteur (formules de la maquette).

**Ce qu'on voit.** De 0,5 à 2 s, la tache de lumière traverse le sachet du
haut à gauche vers le centre, puis repart. Elle bouge **avec la main**, et
c'est ce mouvement qui dit « objet brillant » plus que la brillance
elle-même.

**Aujourd'hui.** Le reflet ne suit que le flottement automatique : une
boucle de 5,4 s, la même que le téléphone bouge ou non.

**Ce qu'on ferait.**
- Abonner la pochette à `Inclinaison`, comme `Booster` le fait pour les
  cartes (`Inclinaison.suivre`). On lit `posture.roulis` et `posture.tangage`.
- La position du reflet devient : `reflet = 0,35 × roulis + 0,15 × tangage`
  (valeurs de départ, à régler), bornée à ±0,4 au lieu de ±0,18. Le roulis
  fait glisser la lumière de gauche à droite, le tangage la fait monter ou
  descendre le long de la diagonale.
- Le flottement de `respirer` **s'ajoute** à l'inclinaison au lieu de la
  remplacer : téléphone posé sur la table, on garde la boucle actuelle ;
  téléphone en main, c'est la main qui mène.
- Même sens que la carte : quand le bord droit du téléphone descend, la
  lumière part vers la gauche (la source, elle, ne bouge pas).

**Coût.** Une invalidation de la zone du sachet par échantillon du capteur,
déjà bornée par `relancer()`. Les reflets sont deux dégradés : rien de neuf
à allouer.

**Animations réduites.** Le reflet reste à sa position neutre (0).

**À décider.** Arrêter le suivi pendant la déchirure ? Sur la vidéo Kyara,
le paquet se fige quand on tire ; c'est aussi ce que fait `respirer`
aujourd'hui (immobile dès que le doigt touche). Proposition : le reflet suit
l'inclinaison jusqu'au premier contact, puis se fige.

**Effet attendu.** C'est l'idée qui change le plus la sensation « je tiens
un objet ». À faire en premier.

---

### 2. Le voile de lumière qui délave l'image

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Voile et point chaud réunis en un seul dégradé, peint en blanc : même image que le mode « écran » pour une lumière blanche.

**Ce qu'on voit.** À 0,5–0,75 s et à 1,5–1,75 s, là où la lumière tombe,
l'illustration perd sa couleur et son contraste : les personnages bleus
deviennent presque gris, le jaune du logo pâlit. Ce n'est **pas** un trait
blanc posé par-dessus, c'est une grande zone douce, sans bord, qui éclaircit
tout ce qu'elle couvre.

**Aujourd'hui.** Deux bandes en biais, de largeur fixe (15 % et 7 % de la
diagonale). On lit « trait de lumière », pas « film qui renvoie une lampe ».

**Ce qu'on ferait.** Trois niveaux de lumière au lieu de deux :
1. **Le voile** : un dégradé radial très large (rayon ≈ 0,8 × la largeur du
   sachet), blanc de 0 à 35 % d'opacité, centré sur le point de lumière.
   Peint en mode `SCREEN` (`PorterDuff.Mode.SCREEN`) : il éclaircit sans
   jamais noircir, et les couleurs vives se délavent comme dans la vidéo.
2. **La bande** : l'actuelle bande large en biais, inchangée.
3. **Le point chaud** : un petit dégradé radial (≈ 12 % de la largeur), blanc
   à 85 %, au cœur du voile. C'est l'image de la lampe.

Le centre du voile suit l'idée 1 : il se promène sur une ellipse qui couvre
le sachet, et sort par un bord quand on penche fort (le sachet est alors
« hors de la lampe », couleurs pleines, comme à 2,5 s).

**Coût.** Deux dégradés radiaux de plus par image, peints **dans le contour**
(jamais avec `clipPath`, qui coûte 22 ms sur le A21s). Les `RadialGradient`
peuvent être créés une fois et déplacés avec `setLocalMatrix`.

**Risque.** Trop de voile et le sachet devient laiteux. Plafond proposé :
35 % au centre du voile. Voir aussi l'idée 17.

---

### 3. Les plis du film qui s'allument au passage de la lumière

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié.

**Ce qu'on voit.** Le plastique n'est pas tendu. À 1,5 s, de petites lignes
vives et irrégulières apparaissent sur le logo, sur le torse du personnage
et sur le titre, puis s'éteignent quand la lumière s'en va. En pleine
résolution, la tache de lumière laisse voir de **fines rayures verticales**
(le grain du film).

**Aujourd'hui.** Rien : le film est parfaitement lisse.

**Ce qu'on ferait.**
- **Les plis** : 8 à 12 courbes fines (0,8 à 1,5 dp), de 20 à 60 dp de long,
  surtout en biais et vers les soudures, où le film se froisse le plus.
  Dessinées **une seule fois** dans une image en mémoire de la taille du
  sachet (comme `dosPret`), en blanc pur.
- À chaque image, on pose cette image avec une opacité qui dépend de la
  distance au point de lumière : pleine sous le voile, nulle ailleurs. Le
  plus simple : poser l'image avec un `Paint` dont le shader est un
  `ComposeShader` (image × dégradé radial du voile). Les plis ne s'allument
  donc **que** sous la lumière, comme sur la vidéo.
- **Le grain** : des rayures verticales très fines (0,5 dp, tous les 2 à
  3 dp, 6 % d'opacité), dans la même image, visibles seulement sous le point
  chaud.
- Les plis sont tirés au sort avec une graine fixe par pochette : la même
  pochette a toujours les mêmes plis (une capture se refait à l'identique).

**Coût.** Une image en mémoire (environ 1 Mo pour un sachet de 300 × 480 dp
en densité 3) et un dessin d'image par frame.

**Animations réduites.** Plis invisibles (le voile ne bouge pas, il n'y a
rien à révéler).

---

### 4. Les stries de soudure qui scintillent une à une

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Soudure du haut en acier brossé.

**Ce qu'on voit.** La soudure du haut est un miroir sombre à stries. Selon
l'angle, ce sont des points gris (0,6 s) ou des bâtonnets blancs très vifs
(2,8 s), et l'éclat court le long de la soudure comme une vague. Le bord de
la soudure ondule légèrement.

**Aujourd'hui.** Les stries existent (blanches à 23 %, noires à 16 %, une
sur deux), mais leur éclat est fixe.

**Ce qu'on ferait.**
- L'opacité de chaque strie blanche dépend de sa distance horizontale à la
  position du reflet : `alpha = base + pic × exp(−(x − xReflet)² / σ²)`, avec
  base 23 %, pic +60 %, σ ≈ 15 % de la largeur. On voit une **vague
  d'éclats** qui suit l'inclinaison.
- **Soudure du haut métallisée** : sur la vidéo elle est argentée, pas de la
  couleur du sachet. Proposition : un gris acier sombre dégradé (`#2B2F36` →
  `#5A616B` → `#2B2F36`), qui contraste avec le rouge et dit « bande qu'on
  arrache ». La soudure du bas reste rouge éclairci, comme aujourd'hui.
- **Bord ondulé** : faire varier de ±0,6 dp la hauteur du pli tout le long
  (une sinusoïde lente), pour que le pli ne soit plus une règle.

**Coût.** Aucun nouveau dessin : on change l'opacité des rectangles déjà
tracés.

**À décider.** La soudure du haut en acier : à juger sur capture. Elle
s'envole avec la bande à la déchirure ; un morceau argenté qui part se lira
peut-être mieux qu'un morceau rouge.

---

### 5. Une lumière qui change avec l'heure

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Teinte prise une fois à l'ouverture.

**Ce qu'on voit.** Le reflet de la vidéo est celui d'une lampe chaude,
légèrement jaune.

**Aujourd'hui.** Le reflet est toujours blanc pur.

**Ce qu'on ferait.** Teinter le voile et le point chaud (idée 2) selon
l'heure du téléphone :
- matin et journée : blanc froid (`#F4F8FF`) ;
- fin d'après-midi et soir : doré (`#FFE8C2`) ;
- nuit : plus faible (−30 % d'opacité) et bleuté (`#DCE6FF`), comme sous un
  écran ou un réverbère.

Les cartes ont déjà leurs heures (les quatre heures des décors : voir la
skill `direction-artistique` et `Paysages.kt`) ; la pochette appartiendrait
au même monde.

**À décider.** L'heure du téléphone, ou celle de la meilleure carte de la
pochette ? L'heure du téléphone est plus simple et plus juste pour un
reflet (c'est la lumière de la pièce où l'on est). L'heure de la carte
annoncerait ce qu'on va trouver, mais la colonne de lumière de la rareté
annonce déjà quelque chose : deux annonces se brouilleraient.

**Coût.** Nul : trois couleurs au lieu d'une.

---

## B. Le volume du sachet

### 6. Un sachet bombé, pincé aux soudures

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié.

**Ce qu'on voit.** Le sachet est gonflé au milieu par les cartes. Il se
resserre vers les soudures, qui restent plates, et ses bords gauche et droit
s'assombrissent en tournant vers l'arrière.

**Aujourd'hui.** Un rectangle plat, un dégradé vertical.

**Ce qu'on ferait.**
- **Ombrage en cylindre** : un dégradé horizontal peint dans le contour,
  noir à 22 % sur les bords gauche et droit, 0 % sur le tiers central. Le
  sachet prend une épaisseur sans qu'on touche au dessin de la face.
- **Taille pincée** : sur 10 à 14 dp au-dessus de la soudure du bas et
  au-dessous de la ligne de déchirure, rentrer le contour de 1,5 à 2 dp de
  chaque côté (une courbe douce). C'est là que le film passe de « gonflé » à
  « écrasé par la presse ».
- **Liseré de bord** : un filet clair de 1 dp, à 30 %, le long des bords
  gauche et droit, juste à l'intérieur : la tranche du film qui accroche la
  lumière.

**Coût.** Un dégradé de plus et un contour un peu plus riche (le chemin est
déjà construit à la main, sans `clipPath`).

**Attention.** La bande qui s'envole et le corps qui tombe sont dessinés par
le même `dessinerPochette` : le pincement doit suivre les deux moitiés.

---

### 7. Une légère perspective quand on penche le téléphone

⏳ Pas fait le 2026-12-22 : une perspective sur le canevas transformerait le découpage rectangulaire des deux moitiés en découpage quelconque, ce qui coûte cher sur le A21s ; à mesurer avant.

**Ce qu'on voit.** Le sachet devient un trapèze : le haut s'éloigne (0,75 s)
puis se rapproche (2 s).

**Aujourd'hui.** Le sachet penche à plat (`rotate`) mais ne tourne jamais en
profondeur.

**Ce qu'on ferait.** Appliquer à la **vue** `rotationX` et `rotationY`,
comme `Inclinaison` le fait pour les cartes : c'est la carte graphique qui
s'en charge, sans repasser par `onDraw`.
- Amplitude **plus faible que les cartes** : ±3 à 4° (les cartes ont 6° à la
  pesanteur). Le sachet est grand à l'écran, et la consigne écrite dessous
  doit rester lisible.
- La pochette est une vue plein écran : la rotation doit porter sur le
  sachet seul, pas sur la consigne ni sur le voile du fond. Deux pistes :
  séparer le sachet dans une vue fille, ou faire la perspective dans le
  canevas avec un `android.graphics.Camera` (plus cher, à mesurer).
- Pas de perspective pendant la déchirure (le doigt suit une ligne droite à
  l'écran ; si la ligne fuit, le geste ne tombe plus juste).

**Coût.** Nul avec `rotationX/Y` sur une vue dédiée ; à mesurer avec
`Camera`.

**Animations réduites.** Pas de perspective.

---

### 8. L'ombre portée sous le sachet

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié.

**Ce qu'on voit.** L'ombre de la main et du sachet sur la table, en bas de
l'image.

**Aujourd'hui.** Pas d'ombre : le sachet flotte sur le voile sombre du
carnet sans dire à quelle hauteur.

**Ce qu'on ferait.**
- Une ombre douce (un rectangle aux coins arrondis, noir à 35 %, flou de
  18 à 24 dp) sous le sachet, décalée de 8 à 12 dp vers le bas.
- Quand le sachet monte dans son flottement, l'ombre **s'écarte et
  s'élargit** un peu et pâlit ; quand il redescend, elle se resserre.
- Elle part du côté opposé à la lumière (idée 1) : la lampe en haut à
  gauche, l'ombre en bas à droite.
- Le flou est rendu **une seule fois** dans une image en mémoire
  (`BlurMaskFilter` est cher à chaque image), puis posé et étiré.

**Coût.** Une image en mémoire et un dessin d'image par frame.

**Pendant l'ouverture.** L'ombre suit le corps qui tombe, et disparaît avec
lui ; la bande qui s'envole n'en a pas (elle est trop loin du fond).

---

### 9. Un mouvement de main, pas une boucle

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié.

**Ce qu'on voit.** Les petits mouvements de la main sont irréguliers :
jamais deux fois le même balancement.

**Aujourd'hui.** Trois sinusoïdes (3,2 s, 4,6 s, 5,4 s). Les périodes ne
tombent pas juste ensemble, mais l'œil finit par sentir la boucle au bout de
dix à quinze secondes d'attente.

**Ce qu'on ferait.** Ajouter à chacune une petite part de **bruit doux**
(un bruit de valeur interpolé, ou deux sinusoïdes de plus à périodes
irrationnelles, par exemple 7,3 s et 11,9 s, à 25 % de l'amplitude). Le
total ne dépasse pas les amplitudes actuelles (4 dp, 1,2°).

**Coût.** Nul.

**Attention.** Les captures figent l'instant (`instantFige`) : le bruit doit
être une fonction du temps, pas un tirage au hasard à chaque image.

---

### 10. Le doigt qui enfonce le film

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Le creux, son point clair et ses trois plis ; le sachet ne penche pas encore vers le doigt (voir l'idée 7).

**Ce qu'on voit.** Le pouce pince le coin gauche du sachet ; le film se
plisse autour de lui.

**Aujourd'hui.** Quand le doigt se pose (`doigtPose`), le sachet s'arrête de
flotter, et c'est tout.

**Ce qu'on ferait.**
- Sous le doigt, un **creux** : un petit dégradé radial (rayon ≈ 22 dp),
  sombre au centre (noir 12 %) et bordé d'un anneau clair (blanc 25 %) du
  côté de la lumière. On sent le plastique céder.
- Deux ou trois **plis rayonnants** courts (10 à 18 dp) qui partent du doigt,
  pris dans l'image des plis de l'idée 3.
- Le sachet **penche vers le doigt** de 1 à 2° (`Inclinaison.appui` existe
  déjà pour les cartes, avec 20° d'amplitude ; ici beaucoup moins).
- Quand le doigt glisse sur les pointillés pour déchirer, le creux le suit et
  rejoint la lumière de la déchirure (idée 21 de `IDEES-A-EXPLORER.md`).

**Coût.** Un dégradé radial de plus, seulement pendant le contact.

**Retour haptique et son.** Un tic haptique très léger au premier contact,
et le coup sourd du film qui cède : voir l'idée 20, d'après l'enregistrement
du 2026-12-21.

---

## C. La face du sachet

### 11. Des bords irisés aux couleurs du drapeau

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Reflet irisé par un dégradé circulaire en mode « écran », sur les seules bandes.

**Ce qu'on voit.** Le pourtour de l'illustration est un cadre métallisé de
bandes en biais et en courbe (jaune fluo, rose, noir) qui partent des coins.
Leur couleur change légèrement avec l'angle.

**Aujourd'hui.** Le sachet est d'un seul rouge, sans cadre.

**Ce qu'on ferait.**
- Deux **bandes en courbe** de 5 à 8 dp, partant du coin en haut à gauche et
  du coin en bas à droite, aux couleurs du drapeau : rouge plus clair, blanc,
  bleu ciel (`#00A1DE`).
- Un **reflet irisé** sur ces bandes seulement : un `SweepGradient` à faible
  opacité (15 %), dont l'angle tourne avec le roulis, qui fait passer la
  teinte du rose au bleu ciel. C'est le seul endroit irisé du sachet.
- Les bandes sont peintes une fois dans une image en mémoire ; seul le reflet
  irisé change.

**À décider.** Bleu ciel sur rouge : vérifier le contraste et la lecture par
un daltonien (voir la skill `design-application`). Les bandes ne portent
aucune information, elles peuvent rester discrètes.

---

### 12. Un fond métallisé à rayons derrière l'éventail

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié.

**Ce qu'on voit.** Derrière les personnages, un fond argenté avec des rayons
qui partent du centre.

**Aujourd'hui.** L'éventail de trois dos est posé sur le dégradé rouge.

**Ce qu'on ferait.**
- 16 à 24 rayons fins derrière l'éventail, partant de son centre, rouge
  éclairci à 10 %, alternés avec des rayons plus sombres à 6 %. Ils
  s'arrêtent avant le bandeau de tête et le bandeau du bas.
- Sous le voile de l'idée 2, ils s'éclairent (même principe que les plis de
  l'idée 3 : image en mémoire × dégradé radial). On a l'impression d'une
  encre métallisée.

**Coût.** Une image de plus en mémoire, ou dessinés dans la même que les
plis.

---

### 13. Une face en couches : un petit théâtre de papier

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Trois plans : collines bleu nuit et château, éventail, collines de papier ; ils glissent de 0,35, 0,7 et 1,15 fois le décalage.

**Ce qu'on voit.** Les personnages débordent sur le bandeau du haut, et le
titre de l'édition passe devant leurs pieds. Ce **chevauchement** donne la
profondeur, plus que l'ombrage.

**Aujourd'hui.** Tout est posé à plat et côte à côte : bandeau, titre,
éventail, nombre de cartes.

**Ce qu'on ferait.** Composer la face en trois plans, dans l'esprit du
« théâtre de papier » de la skill `direction-artistique` :
1. **Fond** : un décor découpé (une silhouette de la ville, une colline, des
   toits), pâle, derrière l'éventail.
2. **Sujet** : l'éventail de dos, ou mieux, quand la pochette vient d'un jeu
   précis, le pictogramme ou l'objet de ce jeu en grand. Il **déborde** sur
   le bandeau de tête de quelques dp.
3. **Devant** : le titre de l'édition, qui passe devant le bas du sujet.

Avec l'inclinaison (idée 1), les trois plans glissent un peu les uns par
rapport aux autres : fond ±2 dp, sujet 0, titre ±3 dp. C'est la parallaxe
des cartes, en plus discret.

**Coût.** Chaque plan rendu une fois dans une image en mémoire ; trois
dessins d'image par frame.

**À décider.**
- Quel décor de fond ? Un lieu fixe pour toutes les pochettes, ou le lieu de
  la meilleure carte (ce qui annoncerait le contenu, voir la réserve de
  l'idée 5) ?
- Garder l'éventail de dos (on voit qu'il y a des cartes dedans) ou le
  remplacer par le sujet du jeu (on voit d'où vient la pochette) ?

**Effet attendu.** La plus ambitieuse de la liste, et la plus « LuxKeyb ».
À faire après les idées de lumière et de volume.

---

### 14. Une hiérarchie de lecture en six étages

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Textes imprimés en luxembourgeois, à faire relire : « Kaarte fir ze sammelen », « Gewonnen! » (partie gagnée), « Gescannt! » (carte en papier), « Seelen · garantéiert » et « Ganz seelen · garantéiert ». Titres en Fredoka Bold (OFL), réduite au latin : `assets/fonts/sachet_titre.ttf`.

**Ce qu'on voit.** Le sachet se lit de haut en bas, sans hésitation :
1. le **logo du jeu**, en grand, contour épais et remplissage vif ;
2. un **bandeau** qui dit ce que c'est (« cartes à jouer à collectionner ») ;
3. l'**illustration** ;
4. le **nom de l'édition**, en très grand titre (dégradé vert clair →
   jaune → orange, filet blanc intérieur, contour sombre, ombre portée) ;
5. le **type de paquet** (« Pack loisir »), en capitales grasses, espacées ;
6. un **bandeau bas** avec le nombre de cartes dans une pastille ronde.

**Aujourd'hui.** Trois étages : le titre en or sur le bandeau de tête,
l'éventail, et le nombre de cartes en texte en bas.

**Ce qu'on ferait.**
1. En haut, le nom du jeu : « Wuertduell » pour une carte en papier, le nom
   du jeu qui a fait gagner la pochette sinon (Kräizwuert, Wuertplaz…),
   le mot du jour pour la sienne. C'est le rôle actuel de `titre`.
2. Un bandeau fin en luxembourgeois : « Kaarte fir ze sammelen » (à faire
   relire ; voir la skill `textesPublics` pour les cinq langues de
   l'appli).
3. L'illustration (idée 13).
4. Le **nom de la pochette**, en grand, avec le traitement du titre de la
   vidéo transposé dans nos couleurs : dégradé or (`#FFE082` → `#FFB300`),
   filet blanc intérieur, contour sombre, petite ombre. Par exemple
   « Gewonnen ! » pour une partie gagnée, « Wuert vum Dag » pour le mot du
   jour, « Gescannt » pour une carte en papier (textes à valider).
5. Le type de pochette en petites capitales : le palier garanti, ou le
   nom de l'édition imprimée.
6. Le bandeau bas et la pastille du nombre (idée 16).

**Attention.** Pas plus de texte : chaque étage doit pouvoir se lire en un
coup d'œil par un enfant, et la consigne de déchirure reste sous le sachet.
Les tailles de texte suivent la largeur du sachet, comme aujourd'hui.

---

### 15. Un repère dans le coin pour le jeu d'origine

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Le pictogramme du jeu (son emoji) sur une pastille sombre.

**Ce qu'on voit.** Une petite pastille « 6+ » dans le coin en haut à droite,
sur la soudure.

**Aujourd'hui.** Rien dans les coins.

**Ce qu'on ferait.** À cet endroit, le **pictogramme du jeu** qui a fait
gagner la pochette (l'emoji de `JeuCarte`, ou un pictogramme dessiné), blanc sur un petit cartouche
sombre, pour qu'on reconnaisse la pochette sans lire. L'âge n'a pas de sens
dans l'appli ; il en aura un sur le sachet imprimé du Wuertduell (voir la
skill `conformite-jouet`).

**Attention.** La fente de suspension est au milieu de la soudure du haut :
le cartouche reste dans le coin, sans la toucher. Il s'envole avec la bande.

---

### 16. Le bandeau bas, ses coins et la pastille du nombre

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié.

**Ce qu'on voit.** En bas, un bandeau gris translucide bordé de deux filets
blancs, le nombre de cartes **dans un cercle**, puis le texte. Les deux coins
sont des triangles rouges, et celui de droite porte un emblème ton sur ton,
à peine visible. Les stries de la soudure traversent les triangles.

**Aujourd'hui.** « 3 CARTES » en texte blanc, sans bandeau.

**Ce qu'on ferait.**
- Un **bandeau** sombre translucide (même noir que le bandeau de tête, 55 %),
  bordé de deux filets blancs de 1 dp, juste au-dessus de la soudure du bas.
- La **pastille** : le chiffre dans un cercle cerclé de blanc, puis
  « Kaarten » (ou le pluriel de la langue de l'appli, `dechirer_cartes`).
  Le chiffre se lit sans lire le mot.
- Les **coins** : deux triangles de la couleur du sachet, un peu plus
  sombres, de part et d'autre du bandeau. Dans celui de droite, le **médaillon
  d'édition** ton sur ton (le même que sur les boîtes imprimées,
  `emballage.sceau` dans `scripts/emballage.py`), à 20 % d'opacité de plus
  que le fond.
- Les stries de la soudure du bas continuent sur les triangles.

**Accessibilité.** La pastille donne aussi le nombre de cartes à
`contentDescription`, comme le texte aujourd'hui.

---

## D. Garde-fous

### 17. Le reflet ne doit jamais cacher l'essentiel

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié.

**Ce qu'on voit.** De 0,75 à 1,25 s, « Pack loisir » et le titre de
l'édition disparaissent presque sous la lumière.

**Pour nous, c'est le défaut à éviter.** La pastille du nombre de cartes, le
nom de la pochette et la consigne doivent rester lisibles quel que soit
l'angle.

**Ce qu'on ferait.**
- Le voile (idée 2) est plafonné à 15 % sur les zones de texte : on le peint
  **avant** les textes, pas après, et seul le point chaud passe devant, à
  opacité réduite.
- Les textes gardent leur contour sombre (idée 14), qui les détache même sous
  la lumière.
- Mesurer le contraste du texte sous le voile au plus fort (règles de la
  skill `design-application`).

### 18. Animations réduites et performance

✅ Fait le 2026-12-22 dans `carnet/Dechirure.kt` et `carnet/FaceSachet.kt`, d'après la maquette validée par le propriétaire ; pas encore publié. Avec les animations réduites : ni capteur ni souffle, lampe fixe en haut à gauche. Les couches fixes sont rendues une fois et peintes comme motifs dans le contour (aucun `clipPath`).

**Animations réduites** (réglage du système ou de l'appli) : le sachet est
immobile, éclairé de face, sans perspective, sans scintillement des stries,
sans plis visibles. Le voile reste, centré et fixe, à opacité moitié. C'est
le comportement actuel de `respirer`, étendu aux nouveautés.

**Performance sur le A21s** (le téléphone d'entrée de gamme de référence) :
- **Jamais de `clipPath`** (22 ms par appel, mesuré le 2026-12-14) : tout est
  peint dans le contour, comme aujourd'hui.
- **Tout ce qui est fixe est rendu une fois** dans une image en mémoire :
  plis, grain, rayons, bandes du cadre, ombre floue, plans du théâtre de
  papier. À chaque image, on ne change que des opacités, des positions et des
  matrices de dégradés.
- **Pas d'allocation par image** : les `RadialGradient` et `Paint` sont
  créés une fois et déplacés avec `setLocalMatrix`.
- **Mémoire** : les images en mémoire sont rendues quand le sachet entre en
  scène et libérées dans `onDetachedFromWindow`, comme `dosEnBoite`.
  Budget proposé : 6 Mo au total.
- **Invalidation** : la zone du sachet seulement, comme `relancer()`, élargie
  de l'ombre (idée 8) et de la perspective (idée 7).
- Objectif : rester à 60 images par seconde au repos sur le A21s, et ne pas
  dépasser 8 ms de dessin par image sur le fil principal.

---

## E. Le son du sachet en main

*Noté le 2026-12-21, d'après un enregistrement du propriétaire : 2,97 s,
AAC stéréo à 48 kHz, enregistré au téléphone. On entend le sachet qu'on
tient et qu'on fait bouger dans la main, comme sur la vidéo ; on ne
l'ouvre pas.*

L'enregistrement a été **analysé, pas écouté** (comme les pistes son de
Kyara dans `IDEES-A-EXPLORER.md`, « Le son de l'ouverture ») : force image
par image, spectre, clics comptés un par un et spectrogramme jusqu'à 16 kHz.

**Le fichier n'est pas dans le dépôt**, qui est public : son nom est celui
du lieu où il a été enregistré, donné automatiquement par l'application
d'enregistrement du téléphone, et il garde sa date. Il reste chez le
propriétaire, avec les autres pièces hors dépôt. Ce qui compte pour l'appli,
ce sont les mesures ci-dessous.

### Ce qu'on entend, mesuré

**Trois choses, et pas une de plus :**

1. **Un chapelet de clics**, du début à 2,45 s, puis plus rien. C'est le
   froissement du film : il dure exactement le temps que la main bouge.
2. **Des passages plus aigus et plus serrés**, là où le film frotte au lieu
   de se plier.
3. **Quelques coups sourds**, graves, là où les doigts appuient sur le
   sachet.

| Mesure | Valeur |
|---|---|
| Durée active | 0 à 2,45 s ; ensuite seulement le fond de la pièce |
| Clics | 114 nettement au-dessus du fond (+12 dB), soit **environ 46 par seconde** |
| Régularité | 8 à 13 clics par quart de seconde, sans pause : un flot continu, pas des rafales |
| Écart entre deux clics | 15 ms en médiane, 6 ms au plus serré |
| Durée d'un clic | **2 ms** en médiane, 11 ms pour les plus longs |
| Hauteur des clics | du grave jusqu'à **15 kHz** (traits verticaux sur le spectrogramme) |
| Passages frottés | 0,10–0,20 s, 0,95–1,10 s et 2,10–2,40 s : plus de la moitié de l'énergie au-dessus de 4 kHz, centre vers 4 à 5 kHz |
| Coups sourds | à 0,43 s, **0,61 s** (le plus fort, +32 dB sur le fond grave), 1,32 s et 1,46–1,51 s |
| Forme d'un coup sourd | **doublé** : deux impulsions graves à 6 à 9 ms d'écart (trois à 1,49–1,51 s) |
| Crête du fichier | −2,8 dBFS, à 1,01 s, sur un clic d'un passage frotté |
| Force moyenne | −25 à −35 dB pendant le froissement ; −40 dB pour le fond de la pièce |

**Où est l'énergie** (de 0,9 à 2,4 s, sachet en mouvement) :

| Bande | Part | Au-dessus du fond de la pièce |
|---|---|---|
| 0–250 Hz | 14 % | +12 dB (les coups sourds) |
| 250 Hz–1 kHz | 22 % | — |
| 1–2 kHz | 31 % | **+30 dB** |
| 2–4 kHz | 15 % | +26 dB (2 à 8 kHz ensemble) |
| 4–8 kHz | 13 % | |
| 8–12 kHz | 4 % | +30 dB (8 à 16 kHz ensemble) |
| au-dessus de 12 kHz | 1 % | |

Le fond de la pièce est surtout grave (vers 300 Hz) : tout ce qui est
au-dessus de 1 kHz est bien le sachet. Le corps du froissement est donc
**entre 1 et 2 kHz**, avec une queue claire jusqu'à 15 kHz qui fait le
« plastique ».

**Ce que ça dit du son à fabriquer :**

- Un froissement, ce sont **des clics très brefs** (2 ms), pas un souffle :
  c'est leur nombre et leur irrégularité qui font le bruit.
- Il **suit le geste** : il commence et s'arrête avec la main, sans traîne.
- Le **frottement** est la même matière, plus serrée et plus aiguë.
- **Appuyer** sur le sachet fait un coup grave doublé, le seul moment où le
  sachet a du poids.

### Ce qui existe déjà

`Sensations` (46.1.0) associe à chaque geste un son et une vibration. Les
sons du sachet y sont de la matière **film** : du bruit filtré fabriqué par
l'appli (`Carillon.bruit`), jamais un enregistrement. Il y en a trois :

- `DECHIRURE` : un grain de 12 ms, centré de 2,6 à 3,8 kHz selon
  l'avancement, volume 0,05 à 0,07, à chaque cinquième de la déchirure ;
- `RABAT` : un souffle de 170 ms qui balaie de 1,5 à 4,2 kHz, volume 0,09 ;
- `ECLATS` : quatre grains de 18 ms tirés au hasard sur 280 ms.

Règles de `Sensations` à garder : rien ne dépasse 400 ms ; tout reste sous
les sons du système ; le son suit le réglage « Sons des cartes » et se tait
en silencieux et en vibreur (`Carillon.permis`) ; la vibration suit le
réglage « Vibration » du clavier.

**Ce qui manque** : le sachet est muet tant qu'on ne le déchire pas. On peut
le toucher, appuyer dessus ou le pencher sans qu'il réponde à l'oreille.

---

### 19. Le froissement sous le doigt

✅ Fait le 2026-12-22 dans `carnet/Carillon.kt`, `carnet/Sensations.kt` et `carnet/Dechirure.kt`, d'après la planche d'écoute, à la demande du propriétaire ; pas encore publié. Geste `FROISSEMENT` : une bouffée de 180 ms relancée tant que le doigt, posé sur le sachet, bouge sans déchirer. Mesuré sur l'appli : clics de 2,5 ms, le corps entre 1 et 2 kHz comme l'enregistrement. Sans vibration.

**Ce qu'on entend.** Un flot de clics brefs tant que la main bouge, qui
s'arrête net avec elle.

**Aujourd'hui.** Aucun son quand le doigt se pose ou glisse sur le sachet
ailleurs que sur les pointillés.

**Ce qu'on ferait.** Un nouveau geste `Sensations.Geste.FROISSEMENT`, et
dans `Carillon` un son fabriqué d'après les mesures :

- **Le clic** : une impulsion de bruit de 1 à 4 ms (quelques-unes jusqu'à
  10 ms), passée dans un filtre passe-bande **large** (q ≈ 0,5) dont le
  centre est tiré entre 1,2 et 5 kHz, la plupart vers 1,5 kHz. Attaque
  immédiate, chute exponentielle. Force tirée entre 0,4 et 1.
- **La bouffée** : un tampon de 120 à 200 ms qui contient un chapelet de
  clics, à des écarts tirés au hasard (loi exponentielle, plancher 6 ms).
  Le nombre de clics suit la **vitesse du doigt** : environ 8 par seconde
  pour un doigt lent, jusqu'à 46 par seconde (écart médian 15 ms) pour un
  doigt rapide, comme sur l'enregistrement.
- **Le frottement** : quand le doigt va vite, un clic sur trois est plus
  aigu (centre 4 à 5 kHz) et les écarts se resserrent : c'est la texture
  des passages frottés.
- **Une bouffée à la fois** : on n'en relance une que quand la précédente
  finit et que le doigt bouge encore. Le doigt s'arrête, le son s'arrête
  dans les 200 ms, sans traîne.
- **Volume** : 0,03 à 0,05, au niveau du grain de déchirure. Le froissement
  accompagne, il ne doit jamais couvrir le rabat (0,09) ni le carillon.
- **Vibration** : aucune pour les clics (des dizaines de secousses par
  seconde feraient du bruit, pas du relief) ; seulement le coup sourd de
  l'idée 20.
- Comme `eclats`, le hasard change à chaque bouffée : un froissement qui se
  répète à l'identique s'entend tout de suite.

**Quand.** Avant la déchirure, quand le doigt glisse sur le corps du sachet.
Sur les pointillés, c'est le grain de déchirure qui parle : les deux ne se
superposent pas.

**Coût.** Un tampon de quelques milliers d'échantillons fabriqué à chaque
bouffée (le filtre de `bruit` est déjà écrit), joué comme les autres sons de
`Sensations`.

**Animations réduites.** Le son ne dépend pas des animations : il suit
« Sons des cartes ».

---

### 20. Le coup sourd du doigt qui appuie

✅ Fait le 2026-12-22 dans `carnet/Carillon.kt`, `carnet/Sensations.kt` et `carnet/Dechirure.kt`, d'après la planche d'écoute, à la demande du propriétaire ; pas encore publié. Geste `PRESSION`, joué quand le doigt se pose sur le sachet, avec une vibration de 0,10. À écouter sur le A21s : le grave y passera mal, les clics portent le geste.

**Ce qu'on entend.** À 0,43, 0,61, 1,32 et 1,46–1,51 s, un coup grave, sous
250 Hz, **doublé** (deux impulsions à 6 à 9 ms d'écart), parfois suivi de
quelques clics. C'est le plus fort de l'enregistrement dans le grave.

**Aujourd'hui.** Le doigt qui se pose arrête seulement le flottement.

**Ce qu'on ferait.** Un geste `Sensations.Geste.PRESSION`, joué quand le
doigt se pose sur le sachet (pas sur les pointillés) :

- deux impulsions graves (une sinusoïde de 90 à 140 Hz qui s'éteint en 30 à
  40 ms, ou du bruit passe-bas sous 250 Hz), la seconde 6 à 9 ms après la
  première et un peu plus faible ;
- deux ou trois clics du froissement juste après (le film qui cède) ;
- une vibration très légère (environ 0,10, entre `RETOURNEMENT` et
  `DECHIRURE`) ;
- volume 0,05 à 0,07.

Il va avec le creux sous le doigt de l'idée 10 : on voit le film céder, on
l'entend, on le sent.

**Attention.** Les petits haut-parleurs de téléphone rendent mal le grave :
sur le A21s, le coup sourd risque de n'être qu'un petit « toc ». Les clics
qui le suivent portent alors l'information. À écouter sur l'appareil.

---

### 21. Un froissement quand on penche le téléphone

⏳ Pas fait, comme prévu : à décider après avoir entendu 19 et 20 sur le téléphone.

**Ce qu'on entend.** Sur l'enregistrement, le sachet froisse pendant toute
la manipulation, c'est-à-dire pendant qu'on l'incline.

**Ce qu'on ferait.** Quand la pochette suit l'inclinaison (idée 1), une
courte bouffée de froissement (2 à 5 clics) quand le téléphone pivote
**vite** : au-dessus d'un seuil de vitesse angulaire, jamais pour un
mouvement lent.

**Risques, et pourquoi c'est à décider.**
- Dans un bus ou en marchant, le téléphone bouge tout le temps : le sachet
  grésillerait sans arrêt. Il faut un seuil haut et un plafond (pas plus
  d'une bouffée par seconde).
- Un sachet qu'on ne touche pas ne fait pas de bruit dans la vraie vie : sur
  l'écran, le sachet ne bouge pas vraiment, c'est la lumière qui bouge.
  L'oreille risque de trouver ça faux.

Proposition : ne pas le faire tant que les idées 19 et 20 n'ont pas été
entendues sur le téléphone. S'il est fait, le couper par défaut au-dessus
d'une bouffée par seconde.

---

### 22. Le grain de déchirure, à comparer

✅ Fait le 2026-12-22 dans `carnet/Carillon.kt`, `carnet/Sensations.kt` et `carnet/Dechirure.kt`, d'après la planche d'écoute, à la demande du propriétaire ; pas encore publié. Le propriétaire a choisi la **déchirure continue** : geste `FILM_DECHIRE`, une bouffée de clics relancée tant que la fente avance, 25 à 40 clics par seconde, centre qui monte de 1,5 à 2,4 kHz. Le cran de `DECHIRURE` ne fait plus que vibrer, tous les cinquièmes. Les **éclats** sont devenus quatre clics de film au lieu de quatre notes pures (choix du propriétaire). Reste à faire : un enregistrement d'une vraie déchirure, pour la régler.

**Ce qu'on entend.** L'enregistrement ne contient **pas** de déchirure : on
ne peut donc pas en déduire le bon son de déchirure. Mais il dit ce qu'est
la matière du film : des clics de **2 ms**, larges, jusqu'à 15 kHz.

**Aujourd'hui.** Le grain de déchirure dure **12 ms**, dans une bande assez
étroite (2,6 à 3,8 kHz) : un son plus doux et plus « tonal » que le film
enregistré.

**Ce qu'on ferait.**
- Fabriquer une planche de trois fichiers à écouter côte à côte (avec
  `CarillonTest` et `-Pplanche`, comme pour les sons de l'idée 24 de
  `IDEES-A-EXPLORER.md`) : le grain actuel, un froissement de l'idée 19, et
  un grain de déchirure refait à 3 ms avec une bande plus large.
- **Ne rien changer sans les avoir fait écouter au propriétaire** : un grain
  de 12 ms est peut-être plus agréable qu'un vrai clic, à force d'être
  répété tous les cinquièmes.
- Demander au propriétaire un **deuxième enregistrement : la déchirure
  elle-même**, sachet près du téléphone, dans une pièce calme. C'est la
  seule mesure qui permettrait de régler ce grain.

---

### 23. Fabriquer le son, plutôt que lire l'enregistrement

✅ Fait le 2026-12-22 dans `carnet/Carillon.kt`, `carnet/Sensations.kt` et `carnet/Dechirure.kt`, d'après la planche d'écoute, à la demande du propriétaire ; pas encore publié. Tout est fabriqué, et tiré au hasard à chaque fois. La planche d'écoute a été faite hors dépôt.

**La question.** L'enregistrement appartient au propriétaire : on aurait le
droit de le mettre dans l'appli. Faut-il le faire ?

**Proposition : non, on le fabrique.**
- La règle de `Sensations` est que les sons sont fabriqués par l'appli, et
  les trois sons du sachet le sont déjà : un son lu à côté de sons fabriqués
  s'entendrait.
- L'enregistrement est **une seule prise de 3 s** : rejoué, ou coupé en
  morceaux, il se répète et l'oreille le reconnaît vite. Un froissement
  fabriqué change à chaque fois (idée 19).
- Il contient le fond de la pièce (−40 dB, grave) qu'il faudrait nettoyer.
- Il faudrait le livrer dans l'APK (quelques dizaines de Ko) et en garder
  la source ; un son fabriqué ne pèse rien.

L'enregistrement sert de **référence** : une fois le son de l'idée 19
fabriqué, on mesure de la même façon (clics par seconde, durée des clics,
répartition entre les bandes) et on compare aux tableaux ci-dessus.

**Comment vérifier.**
- Les fichiers de la planche (idée 22) écoutés par le propriétaire avant
  toute intégration.
- Sur le A21s, haut-parleur et écouteurs : le froissement doit se lire
  « plastique » et pas « grésillement de radio » ; le coup sourd doit
  rester audible ou être porté par ses clics.
- Téléphone en silencieux, en vibreur, et « Sons des cartes » coupé : rien
  ne doit sonner.

---

## Ordre de travail proposé

| Étape | Idées | Pourquoi d'abord | Taille |
|---|---|---|---|
| 1 | **1** reflet à l'inclinaison, **2** voile qui délave | Le cœur de la vidéo ; tout le reste s'appuie sur la position de la lumière | Petite |
| 2 | **6** bombé et pincé, **8** ombre portée | L'effet « objet » est immédiat | Petite |
| 3 | **4** stries qui scintillent, **3** plis et grain | Demandent la position de la lumière de l'étape 1 | Moyenne |
| 4 | **9** mouvement de main, **10** doigt qui enfonce | Finitions du geste | Petite |
| 5 | **16** bandeau bas et pastille, **15** coin, **14** hiérarchie | Refonte de la face, à valider en capture | Moyenne |
| 6 | **11** bords irisés, **12** rayons, **5** heure | Habillage | Petite à moyenne |
| 7 | **7** perspective | Demande peut-être de séparer le sachet dans une vue fille | Moyenne |
| 8 | **13** théâtre de papier | Le plus beau, le plus long ; demande des décisions | Grande |
| Son | **20** coup sourd, puis **19** froissement sous le doigt | Se branchent sur `Sensations` ; à écouter avant d'intégrer. **20** va avec **10**, **19** avec **1** | Petite à moyenne |
| Son, plus tard | **21** froissement à l'inclinaison, **22** grain de déchirure | Demandent d'avoir entendu **19** sur le téléphone | Petite |

Les idées **17** et **18** s'appliquent à chaque étape.

---

## Comment vérifier

- **Captures figées** : `Dechirure.figer` et `instantFige` existent pour les
  captures. Il faudra un moyen de figer aussi l'inclinaison (une posture
  donnée), pour capturer le sachet penché à gauche, de face et penché à
  droite, aux trois heures de l'idée 5. Les tests de capture du carnet
  (`CaptureFoireTest`, `CaptureNouveautesTest`) montrent comment faire.
- **En main** : sur le A21s et sur l'émulateur (skill `testerSurAppareil`),
  filmer le sachet en penchant le téléphone, et comparer à la vidéo de
  référence : le reflet doit traverser le sachet en suivant la main, le
  voile doit délaver sans rendre laiteux, la pastille du nombre doit rester
  lisible.
- **Fluidité** : images par seconde et temps de dessin au repos et pendant
  la déchirure (skill `mesurerQualite`), avant et après chaque étape.
- **Animations réduites** : vérifier que rien ne bouge et que tout se lit.

---

## Ce qu'on ne reprend pas

- **Tout ce qui est la marque filmée** : logo, personnages, nom de
  l'extension, jaune et bleu du logo, jaune fluo et rose des bords,
  typographies. On transpose les codes (logo en haut, titre d'édition en
  grand, pastille ronde, coins triangulaires), jamais l'habillage.
- **L'âge** « 6+ » dans l'appli : il n'a de sens que sur l'emballage
  imprimé, où il relève de la skill `conformite-jouet`.
- **L'enregistrement lui-même** dans l'appli : on fabrique le son à partir
  de ses mesures (section E, idée 23).
- **Le pouce dessiné** : on ne dessine pas de main ; c'est le doigt réel de
  l'utilisateur qui tient le sachet (idée 10).
