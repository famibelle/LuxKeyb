# Les cartes du sachet : idées pour nos cartes

*Noté le 2026-12-21, d'après les scans du propriétaire des trois cartes
sorties du sachet filmé pour `IDEES-POCHETTE.md` : un sachet de trois
cartes, deux communes et une rare, d'un jeu de cartes à collectionner du
commerce.*

Ce fichier relève ce que ces cartes font et que les nôtres ne font pas
encore. Rien n'est codé : ce sont des idées à reprendre une par une, avec
pour chacune ce qu'on voit, ce qui existe, ce qu'on ferait, les données
qu'il faut et ce qui reste à décider. Il complète `IDEES-POCHETTE.md` (le
sachet) et la section « Ce qu'on peut reprendre de Kyara » de
`IDEES-A-EXPLORER.md`.

Les scans ne sont pas dans le dépôt : ce sont les cartes d'une marque, qu'on
étudie sans les reproduire.

Le sachet était offert en couverture d'un magazine pour enfants : voir
`IDEES-MAGAZINE.md`.

**Règles qui ne bougent pas** (skill `designer-cartes`) :
- on reprend les **codes du genre**, jamais l'habillage d'une marque : ni
  logo, ni personnage, ni nom, ni typographie, ni mise en page recopiée ;
- quatre paliers de rareté, une seule carte pour l'appli et le papier,
  unités de carte 300 × 440 ;
- la rareté, c'est le désir, pas la puissance : rien ici ne rend une carte
  plus forte ;
- les mots, sens et formes viennent du LOD (CC0) ; **jamais** une phrase du
  corpus RTL (CC BY-NC) sur une carte.

**Maquette** (2026-12-22) : `maquettes/sachet-et-cartes.html`, à ouvrir dans
un navigateur. Le sachet et trois cartes (Hond, Hënn, lafen), chaque idée
allumée ou éteinte à part, « Aujourd'hui » face à « Avec les idées ». Elle se
reconstruit avec `python3 maquettes/construire.py`.

---

## Sommaire

- [Les trois cartes](#les-trois-cartes)
- [Ce qui existe déjà sur nos cartes](#ce-qui-existe-déjà-sur-nos-cartes)
- [A. Ce que la carte dit du mot](#a-ce-que-la-carte-dit-du-mot) : idées 1 à 5
- [B. Ce que la carte dit de la collection](#b-ce-que-la-carte-dit-de-la-collection) : idées 6 à 8
- [C. La matière de la carte](#c-la-matière-de-la-carte) : idées 9 à 12
- [D. La carte imprimée](#d-la-carte-imprimée) : idée 13
- [Ordre de travail proposé](#ordre-de-travail-proposé)
- [Ce qu'on ne reprend pas](#ce-quon-ne-reprend-pas)

---

## Les trois cartes

| | Carte 1 | Carte 2 | Carte 3 |
|---|---|---|---|
| Stade | « Base » | « Base » | « Niveau 1 », avec « Évolution de : … » et un médaillon |
| Rareté | commune (●) | commune (●) | **rare (★)** |
| Couleur du type | blanc et gris (incolore) | bleu canard sombre | rouge orangé en dégradé |
| Fond du panneau | blanc, grain de papier léger | **marbré**, comme une encre diluée | **pailleté** : un grain métallique fin sur tout le corps de la carte |
| Illustration | peinture numérique, ciel et nuages | **broderie** : tout le dessin est fait de points de fil | peinture, lucioles et pétales en suspension |
| Numéro | 081/103 | 055/103 | 019/103 |

**Ce que les trois ont en commun**, de haut en bas :

1. **Un bord argenté** tout autour, le même sur les trois.
2. **Le bandeau du haut** : un onglet argenté au bout biseauté qui dit le
   stade (« Base », « Niveau 1 »), le nom en très gras, et à droite les
   points de vie en gros chiffres avec une pastille ronde du type.
3. Sur la rare seulement, **sous le nom**, une ligne « Évolution de : … » et,
   dans le coin, un **médaillon rond** qui montre la créature d'avant en
   petit.
4. **L'illustration**, dans une fenêtre au bord argenté biseauté.
5. **Un bandeau d'identité** argenté, qui mord sur le bas de la fenêtre,
   aux deux bouts coupés en biais : numéro, catégorie, taille, poids, en
   petits caractères.
6. **Les capacités**, chacune sur une ligne : le coût en pastilles à gauche,
   le nom en gras au milieu, la valeur en gros chiffres à droite, puis une
   ou deux lignes d'explication.
7. **Une ligne de trois cases** : faiblesse (×2), résistance (−30), coût de
   retraite, séparées par une barre en biais.
8. **Le pied de carte** : à gauche, le nom de l'illustrateur ou de
   l'illustratrice (« Illus. … »), une lettre de règlement, le code de
   l'édition avec la langue (« FR »), le numéro **sur le total** de l'édition
   et le symbole de rareté ; à droite, **trois lignes d'ambiance** sur la
   créature, en petit, alignées à droite.
9. Une ligne de mentions légales, centrée, tout en bas.

**Ce qui distingue la rare** : le stade et la filiation (« Niveau 1 »,
« Évolution de »), le grain pailleté sur tout le corps, le symbole ★. Le
cadre est le même argent que celui des communes. La rareté se voit dans la
**matière du fond**, pas dans un cadre plus riche.

**Le sachet** contenait deux communes et une rare : « 3 cartes
supplémentaires », au moins une rare garantie. C'est un point de comparaison
pour la composition de nos pochettes (voir « Le tirage uniforme ne marche
pas » dans `IDEES-A-EXPLORER.md`), pas une règle à reprendre.

---

## Ce qui existe déjà sur nos cartes

Relevé le 2026-12-21 dans `carnet/CarteCarnet.kt`, `carnet/CadreOrne.kt` et
les rendus de `docs/assets/cartes/` :

- **la gemme de la Force** en haut à gauche (le nombre de lettres), qui joue
  le rôle des gros chiffres du haut ;
- **l'illustration** : un paysage en théâtre de papier (27 lieux, avec
  `Lieu.nom`) et le sujet du mot en silhouette ;
- **la plaque du nom** en travers du milieu, dont la matière monte avec la
  rareté (bois à or) ;
- **la pastille de nature** (« Nom masculin ») ;
- **le panneau de texte**, blanc uni : la glose, la phrase d'exemple du LOD,
  la traduction, et « Même famille : … » ;
- **deux écus** en bas : « Vues » et « Niveau » dans l'appli, « Coût » et
  « Type » sur la carte imprimée ;
- **le médaillon de provenance** (« Gagné à Wuertplaz ») ;
- **le pied de carte** : « n° 005 » à gauche ; à droite, le palier en toutes
  lettres, le rang de fréquence (« 9769e ») et les étoiles ;
- **le cadre**, qui s'enrichit avec la rareté : étain, bronze à rivets,
  argent à volutes, or ;
- **les reflets** : un balayage qui suit l'inclinaison
  (`Ornement.dessinerReflet`) et un éclat plus vif qui ne s'allume que sur
  les pièces de métal quand la bande passe dessus. Un éclat sur toutes les
  pièces à la fois a été jugé « trop de reflets » (propriétaire,
  2026-10-19) ;
- **les particules d'ambiance** dans le paysage (`Ambiance` : feuilles,
  pétales, aigrettes, confettis), l'équivalent des lucioles de la rare.

Les mots que la carte montre sont **ceux que le joueur a rencontrés**, et la
glose vient du **représentant** de leur famille (« gefrote » montré, fiche de
« froen ») : la relation entre une forme et son mot de base est donc déjà
connue du carnet.

---

## A. Ce que la carte dit du mot

### 1. Le mot de base et ses formes, comme des stades

✅ Fait le 2026-12-24 dans `carnet/CarteCarnet.kt` (`stade`, `ContenuCarte.base`), `carnet/CadreOrne.kt` (`Ornement.dessinerOngletStade`, `dessinerMedaillonBase`, `CarteOrnee.avecStade`) et `carnet/LecteurCartes.kt`, d'après la maquette ; pas encore publié. L'onglet dit « MOT » ou « FORME » dans la langue de l'interface (« WUERT » et « FORM » en luxembourgeois), comme les écus. « Forme de : Hond » est dans le bas de la plaque, le nom remonté de 5 unités. Le médaillon est en haut à droite, à la place de la volute, qu'il recouvre (rayon 27, comme la gemme) ; sa vignette est rendue au carré pour que le dessin y tienne entier. Toucher le médaillon ouvre la carte du mot de base dans un second lecteur, et Retour ramène à la forme. Rien de tout cela sur la carte imprimée, comme proposé. Les familles du dictionnaire ne rangent que les formes fléchies (Hond → Hënn, froen → gefrot) : pas de chaînes à plusieurs stades. Pas fait : « 2 Formen / 5 » dans la fiche du mot de base. **Depuis le 2026-12-28**, l'onglet ne dit plus que « FORME » : « MOT » redisait la pastille de nature et mordait sur la gemme (propriétaire). Il se peint avant le métal, donc sous la sertissure.

**Ce qu'on voit.** La rare porte « Niveau 1 » dans un onglet, « Évolution
de : … » sous son nom, et dans le coin un médaillon qui montre en petit la
créature dont elle vient. Les communes portent « Base ». On comprend sans
lire la règle qu'il y a une chaîne, et qu'il existe une autre carte à
trouver.

**Aujourd'hui.** La famille est une ligne de texte en bas du panneau (« Même
famille : Hënn »). Elle cède sa place quand la traduction s'affiche. Rien ne
dit si la carte est le mot de base ou une de ses formes.

**Ce qu'on ferait.**
- **Un onglet de stade** dans le haut de la carte, en métal du palier :
  « Wuert » (le mot de base, le représentant de la famille) ou « Form »
  (une forme fléchie : pluriel, participe, forme conjuguée). Le texte exact
  est à choisir avec la skill `textesPublics`.
- Pour une forme, **une ligne « Form vun : froen »** sous la plaque du nom,
  ou à sa place dans le panneau.
- **Un médaillon rond** dans l'angle, qui montre en petit la vignette de la
  carte du mot de base : son paysage et sa silhouette.
  - Si le joueur **a** la carte du mot de base, le médaillon est en
    couleur, et le toucher ouvre cette carte.
  - S'il **ne l'a pas**, le médaillon est en creux : la silhouette en gris,
    sans couleur. C'est une invitation à la chercher, comme les cases vides
    du carnet.
- Dans l'autre sens, la carte du mot de base pourrait dire combien de ses
  formes on a trouvées (« 2 Formen / 5 »), dans la fiche plutôt que sur la
  carte.

**Données.** Le représentant de chaque famille existe déjà (c'est lui qui
donne la glose). Reste à vérifier ce que disent les familles du dictionnaire
(skill `regenererDictionnaire`) : formes fléchies d'un même article (Hond →
Hënn), ou aussi des dérivés et des composés (Hond → Hondshaus). La première
sorte suffit pour « Form vun » ; la seconde ouvrirait de vraies chaînes à
plusieurs stades, mais demande des données qu'on n'a peut-être pas.

**À décider.**
- Place du médaillon : l'angle en haut à gauche porte déjà la gemme de la
  Force. Le mettre en haut à droite, à la place de la volute ?
- Sur la carte imprimée, le médaillon de base sert-il au jeu ? Proposition :
  non, il ne raconte que la collection, et l'impression enlève déjà ce qui
  raconte le carnet.

**Effet attendu.** C'est l'idée la plus forte des trois cartes : elle donne
envie de compléter une famille, et elle apprend la grammaire sans le dire.

---

### 2. Le bandeau d'identité du mot

**Ce qu'on voit.** Sous l'illustration, un bandeau argenté fin aux bouts
coupés en biais, qui mord sur le bas de la fenêtre : numéro, catégorie,
taille, poids. C'est la fiche d'identité de la créature, en une ligne de
petits caractères qu'on lit si on veut.

**Aujourd'hui.** Ces renseignements sont dans la fiche du mot
(`FicheComplete`, `IdentiteMot`), pas sur la carte. La plaque du nom occupe
déjà la place, en travers du milieu.

**Ce qu'on ferait.** Une ligne d'identité, en petit, **sous la plaque du
nom** (ou sur son liseré bas), sur le modèle :

« Nr. 059 · Déieren · 4 Buschtawen · 1 Silb · Méi : Hënn »

- le numéro de collection ;
- le champ du mot (les neuf champs existent : Schoul, Natur…) ;
- le nombre de lettres (qui est aussi la Force) ;
- le nombre de syllabes ;
- le pluriel pour un nom, le participe pour un verbe (données d'`IdentiteMot`,
  tirées du LOD).

**Données.** Tout existe sauf les **syllabes**, qu'aucun fichier ne calcule
aujourd'hui : à calculer, ou à laisser.

**Attention.**
- Lisibilité : une ligne de 6 à 7 unités de carte, qui doit passer le
  contrôle de la skill `designer-cartes` (`controle_lisibilite.py`). Si elle
  ne tient pas sur la vignette du carnet, elle n'apparaît que sur la carte
  ouverte.
- Le panneau ne doit pas descendre : une information, une place.

---

### 3. Trois lignes d'ambiance : « Wousst Dir ? »

**Ce qu'on voit.** En bas à droite, trois lignes en petit sur la créature,
une anecdote qui fait sourire. On les lit après tout le reste, et elles
donnent sa personnalité à la carte.

**Aujourd'hui.** Le panneau a la glose et la phrase d'exemple du LOD : rien
qui raconte le mot.

**Ce qu'on ferait.** Sur une partie des cartes, trois lignes au plus qui
racontent le mot :
- une expression où il apparaît (« Do läit den Hond begruewen », à
  vérifier) ;
- une curiosité (le mot vient du français, de l'allemand, du néerlandais ; il
  a deux pluriels ; il change de genre d'une région à l'autre) ;
- un lien avec le Luxembourg (un lieu, une fête, une habitude).

**Données, et c'est le point difficile.**
- **Jamais une phrase du corpus RTL** (CC BY-NC).
- Ce que le LOD offre en libre (CC0) est à vérifier : expressions, notes
  d'usage, étymologie.
- À défaut, des textes **écrits par l'équipe**, relus par une personne
  luxembourgophone, pour un petit nombre de cartes : les rares et les très
  rares d'abord. La rareté y gagne un surcroît de désir, pas de puissance.

**À décider.** En quelle langue : en luxembourgeois (c'est la langue qu'on
apprend), avec la traduction dans la fiche ?

---

### 4. « Opgepasst » : le piège du mot

**Ce qu'on voit.** La ligne « Faiblesse ×2 » dit, en une case, ce qui fait
mal à la créature.

**Ce qu'on ferait.** Ne pas reprendre la règle, mais l'idée d'une **case qui
dit le piège du mot**, pour qui apprend :
- le faux ami allemand ou français (« Hond », pas « Hund ») ;
- la faute la plus fréquente (le **n** final qu'on oublie ou qu'on ajoute :
  la règle de l'Eifel, que `SuggestionEngine` connaît déjà) ;
- un mot qui se prononce pareil et s'écrit autrement.

Elle prendrait la forme d'une petite ligne en bas du panneau, avec un
pictogramme discret : « Opgepasst : net Hund ».

**Données.** Le clavier connaît déjà les fautes fréquentes (les fautes du
corpus de la skill `regenererDictionnaire`) et la règle du **n** ; les faux
amis seraient à constituer.

**Attention.** Seulement quand le piège est réel et sûr : une case vide vaut
mieux qu'un piège inventé. Jamais sur la carte imprimée, qui sert à jouer.

---

### 5. Le crédit du décor

✅ Fait le 2026-12-24, dans la fiche complète (choix du propriétaire) : la carte n'a pas bougé. La dernière ligne de la fiche dit « Décor : Kallektuffquell · Silhouette : Jody Taylor, PhyloPic », sous la source des traductions (`CarteCarnet.creditDecor`). Le lieu est celui que la fenêtre montre ; l'auteur et la banque d'images viennent de `MeublesDomaine.AUTEURS`, que `scripts/meubles_domaine.py` écrit maintenant à côté des tracés. Pas d'auteur pour les chiffres d'un nombre, le porcelet, les huit meubles dessinés dans l'appli ni le tracé d'un mot sans meuble : ils sont de l'appli. Pas encore publié.

**Ce qu'on voit.** « Illus. … » en bas à gauche : chaque carte nomme qui l'a
dessinée. Les trois cartes ont trois illustrateurs et trois styles, et le
nom donne de la valeur au dessin.

**Aujourd'hui.** La carte ne dit ni le lieu du paysage (il a pourtant un nom,
`Lieu.nom` : « Veianen », « Gëlle Fra »…), ni d'où vient la silhouette du
sujet.

**Ce qu'on ferait.** Une ligne en petit, au pied de la carte ou dans la
fiche : « Décor : Veianen · Silhouette : [auteur], PhyloPic ».
- **Le lieu** apprend le pays : l'enfant découvre que la carte se passe à
  Vianden.
- **L'auteur de la silhouette** : la licence CC0 ne l'exige pas, mais
  `scripts/meubles_sources.json` connaît déjà la page et l'auteur de chaque
  silhouette. Les nommer, c'est la même politesse que « Illus. ».

**À décider.** Sur la carte ou seulement dans la fiche ? Le pied de carte est
déjà chargé (numéro, palier, rang, étoiles) ; la fiche a de la place.

---

## B. Ce que la carte dit de la collection

### 6. Le numéro sur le total, et le symbole de rareté à côté

✅ Fait le 2026-12-24. La carte imprimée l'avait déjà (« Wuertduell · n° 008/052 »). Dans l'appli, le total est celui du carnet (choix du propriétaire) : « n° 005/213 », au pied de la carte et au dos (`CarteCarnet.numero`). Il grandit avec le carnet, puisque l'appli n'a pas d'édition fermée ; une carte qui n'est pas au carnet garde son numéro seul. Le poinçon de saison suit maintenant la fin du numéro (`Ornement.poinconApres`) au lieu de rester à x = 64, où « 005/213 » le touchait. Les étoiles restent à droite. Pas encore publié.

**Ce qu'on voit.** « 019/103 ★ » : on sait où on en est dans l'édition, et
la rareté est collée au numéro.

**Aujourd'hui.** « n° 005 » seul, et la rareté à l'autre bout du pied de
carte (palier, rang, étoiles).

**Ce qu'on ferait.**
- Écrire le numéro **sur le total** de la série : « 003/052 » pour la boîte
  du Wuertduell, le total du carnet ou de la série dans l'appli. On voit
  tout de suite combien il en reste à trouver.
- Garder les étoiles : la règle du jeu imprimé les explique déjà (« de ★☆☆☆☆
  à ★★★★★ »).

**À décider.** Quel total dans l'appli, où les cartes s'ajoutent à mesure que
les séries s'ouvrent : celui de la série du mot, ou celui du carnet ?

---

### 7. Le code d'édition et la langue de la carte

**Ce qu'on voit.** « DLR FR » : le code de l'édition et la langue de la carte,
dans un petit cartouche. La même carte existe dans plusieurs langues.

**Ce qu'on ferait.** Sur la carte imprimée, un petit cartouche « WD1 · FR » :
- le code de l'édition (la boîte, l'extension ; il existe déjà un médaillon
  d'édition sur les boîtes, `emballage.sceau`) ;
- la langue **de la glose** : nos cartes donnent le sens en français, et
  l'appli existe en cinq langues. Une édition allemande, anglaise ou
  portugaise aura les mêmes mots et une autre glose. Le cartouche évite de
  mélanger deux paquets à la même table.

**Quand.** Seulement le jour où une deuxième langue de glose est imprimée.
D'ici là, c'est une ligne à prévoir dans le gabarit (skill `imprimeur`),
pas un ajout à faire.

---

### 8. Une rareté qui se voit à la matière, pas seulement au cadre

**Ce qu'on voit.** La rare a **le même bord argenté** que les communes. Ce
qui la distingue, c'est le grain pailleté de tout son corps et son stade.

**Aujourd'hui.** Chez nous, c'est le cadre qui monte (étain, bronze, argent,
or), et les communes sont volontairement nues. Ce choix est bon et il est
écrit dans `CarteCarnet.kt` : on ne le remet pas en cause.

**Ce qu'on retient.** La matière du **fond** peut porter une partie de la
rareté **en plus** du cadre : c'est l'idée 9. Noté ici pour qu'on ne la
prenne pas pour un remplacement du cadre.

---

## C. La matière de la carte

### 9. Un fond pailleté pour les rares, qui scintille à l'inclinaison

**Ce qu'on voit.** Sur la rare, tout le corps de la carte (fond du panneau et
bandeaux) a un grain métallique très fin, comme des paillettes. Sous la
lampe, il blanchit par plaques. Les communes sont mates.

**Aujourd'hui.** Le panneau est blanc uni à tous les paliers ; seuls le cadre
et ses pièces brillent.

**Ce qu'on ferait.**
- Sur le panneau des **rares et très rares**, un grain de paillettes très
  fin : des milliers de points d'un ou deux pixels, rendus **une seule fois**
  dans une image en mémoire.
- Chaque paillette a une orientation tirée au hasard (graine fixe par
  carte). Elle ne s'allume que quand **le balayage de la carte**
  (`refletBalaye`) passe sur elle **et** que son orientation répond à
  l'inclinaison.
- **Contrainte du propriétaire** (2026-10-19) : « trop de reflets » quand
  tout scintillait. Donc les paillettes suivent **le même balayage**, au
  même endroit : une bande de paillettes allumées qui court sur le panneau,
  jamais tout le panneau à la fois.
- Le texte reste lisible : les paillettes sont peintes **sous** le texte, à
  faible opacité, et la zone de la glose est plus calme.

**Coût.** Une image en mémoire par carte ouverte (pas dans la grille du
carnet) ; à chaque image, un dessin d'image avec un masque en dégradé, comme
les plis du sachet (`IDEES-POCHETTE.md`, idée 3).

**À décider.** Rares et très rares, ou très rares seulement ? Le métal du
cadre dit déjà le palier ; les paillettes seraient un surcroît à garder
rare.

---

### 10. Un fond de panneau en vraie matière

**Ce qu'on voit.** Aucun panneau n'est blanc pur : grain de papier sur la
première, encre marbrée sur la deuxième, paillettes sur la troisième.

**Aujourd'hui.** Le panneau est un aplat blanc cassé.

**Ce qu'on ferait.** Un **grain de papier** très léger sur le panneau de
toutes les cartes, cohérent avec le théâtre de papier du décor (skill
`direction-artistique`) : des fibres claires, 3 à 5 % d'opacité, rendues une
fois. Le panneau devient une feuille, et non plus un rectangle d'écran.

**Attention.** Contraste de la glose et de la phrase d'exemple : le grain
reste sous le seuil qui gêne la lecture (règles de la skill
`design-application`). Sur la carte imprimée, le grain doit survivre à la
trame d'impression : à vérifier sur le BAT.

---

### 11. Une illustration brodée : une variante de matière à collectionner

**Ce qu'on voit.** La deuxième carte est entièrement **brodée** : la
créature, l'herbe, les arbres et les fleurs sont faits de points de fil
serrés, avec le relief et les reflets du fil. Dans une même édition, les
styles changent d'une carte à l'autre, et c'est un plaisir de collection.

**Aujourd'hui.** Toutes nos cartes ont le même langage, voulu : le paysage en
papier découpé (skill `direction-artistique`). L'enluminure est déjà une
« propriété collectionnable de plus, indépendante de la rareté »
(`CarteCarnet.kt`).

**Ce qu'on ferait.** Une **variante brodée** du paysage, rare et
indépendante du palier, comme l'enluminure :
- les mêmes plans du théâtre de papier, mais rendus en **points de fil** :
  des hachures courtes et serrées qui suivent la forme de chaque pièce, un
  fil plus clair sur le dessus et un plus sombre sur le dessous ;
- le fil prend la lumière à l'inclinaison (le balayage existant) ;
- un nom de variante dans la fiche, et un compteur dans le carnet.

**Pourquoi c'est luxembourgeois.** La broderie et le point de croix ont leur
place dans les traditions textiles de la région ; une série brodée pour Noël
ou pour une fête aurait un sens. À documenter avant d'en faire un argument.

**À décider.** Avec la skill `direction-artistique` : est-ce que la broderie
casse l'unité de la série, ou est-ce qu'elle reste lisible comme « le même
décor, autrement fait » ? Une maquette de deux lieux d'abord.

**Coût.** Lourd : un rendu par lieu, mis en mémoire. À ne faire qu'après
avoir vérifié la fluidité sur le A21s.

---

### 12. La couleur de la nature, pour trier sa main

**Ce qu'on voit.** Chaque carte prend la couleur de son type : blanc pour
l'incolore, bleu sombre, rouge. Une main de cartes se trie d'un coup d'œil.

**Aujourd'hui.** La teinte appartient **au mot** (360 teintes de face) et le
métal au palier : c'est une décision écrite dans `CarteCarnet.kt`, qu'on ne
remet pas en cause. Or au Wuertduell, **chaque nature fait une chose
différente** : le nom se pose, le verbe donne +3, l'adjectif +2, le nombre
une pièce.

**Ce qu'on ferait.** Ne pas teindre la carte, mais donner à la **pastille de
nature** (« Nom masculin ») une couleur par nature, toujours doublée du
pictogramme du type (`PictoType`) pour un daltonien :
- nom, verbe, adjectif, nombre : quatre couleurs bien séparées ;
- la carte garde sa teinte de mot et son métal de palier.

**À décider.** Avec la skill `designer-cartes` : une couleur de plus sur la
carte, est-ce une information ou du bruit ? Le test : une main de cinq cartes
imprimées, en éventail, triée en moins de deux secondes par un enfant.

---

## D. La carte imprimée

### 13. L'effet écrit comme une capacité

**Ce qu'on voit.** Chaque capacité tient sur une ligne : le coût en pastilles
à gauche, le nom en gras, la valeur en gros chiffres à droite, puis une ou
deux lignes d'explication. On sait ce que fait la carte sans ouvrir la
règle.

**Aujourd'hui.** La carte imprimée dit le **coût** et le **type** dans ses deux
écus. Ce que fait le type (verbe +3, adjectif +2, nombre +1 pièce) est dans
la règle, pas sur la carte. Seule la carte spéciale porte son pouvoir écrit.

**Ce qu'on ferait.** Sur les cartes imprimées **qui ne sont pas des noms**,
une ligne d'effet dans le bas du panneau, au même format pour toutes :
- verbe : pictogramme · « Fir een Nomm, dësen Tour » · **+3** ;
- adjectif : pictogramme · « Ënnert een Nomm, fir ëmmer » · **+2** ;
- nombre : pictogramme · « Sot en op Lëtzebuergesch » · **+1 pièce**.

Les textes luxembourgeois ci-dessus sont des brouillons, à écrire et faire
relire. La valeur est en gros chiffres à droite : c'est elle qu'on cherche en
jouant.

**Attention.**
- Budget de complexité (skill `designer-cartes`) : une ligne, pas deux. Si la
  glose ou la phrase doit céder, c'est la phrase.
- Textes à écrire avec la skill `textesPublics`, et en accord avec la règle
  (`docs/regle-du-jeu.html`), dont ils deviennent le résumé.

---

## Ordre de travail proposé

| Étape | Idées | Pourquoi | Taille |
|---|---|---|---|
| 1 | **1** mot de base et formes | La plus forte : donne envie de compléter, apprend la grammaire ; les données existent en partie | Moyenne |
| 2 | **6** numéro sur le total, **5** crédit du décor | Petits ajouts au pied de carte ou à la fiche | Petite |
| 3 | **2** bandeau d'identité | Les données sont dans `IdentiteMot`, sauf les syllabes | Petite à moyenne |
| 4 | **13** effet écrit, **12** couleur de nature | Pour le jeu imprimé ; à juger avec la règle | Petite |
| 5 | **10** grain de papier, **9** paillettes | Matière ; à juger en main sur le A21s | Moyenne |
| 6 | **4** piège du mot, **3** lignes d'ambiance | Demandent des données à constituer ou des textes à écrire | Moyenne à grande |
| 7 | **11** variante brodée | Demande une décision de direction artistique | Grande |
| Plus tard | **7** code d'édition et langue | Le jour d'une deuxième langue imprimée | Petite |

L'idée **8** n'est pas un travail : c'est la règle qui encadre l'idée 9.

---

## Ce qu'on ne reprend pas

- **Tout ce qui appartient à la marque** : créatures, noms, logo, mise en
  page, typographies, mentions. On étudie les cartes, on ne les reproduit
  pas, et les scans restent hors du dépôt.
- **Points de vie, dégâts, faiblesse, résistance, retraite comme règles** :
  le Wuertduell a sa Force (le nombre de lettres) et quatre sortes de cartes,
  et c'est assez pour des enfants (budget de complexité). On garde seulement
  l'idée d'une case qui dit le piège du mot (idée 4), hors du jeu.
- **La couleur de toute la carte selon le type** : elle effacerait la teinte
  du mot (idée 12 pour l'alternative).
- **Les bandeaux à bouts biseautés et la barre en biais** : c'est un langage
  graphique dynamique, en diagonales ; le nôtre est l'ornement symétrique
  (plaque, volutes, écus). Mélanger les deux ferait une carte sans style.
- **Un cadre identique à tous les paliers** : chez nous le cadre dit le
  palier, et c'est voulu (idée 8).
