# Donner au carnet de quoi jouer : séries, sceau, partage

Note du 10 octobre 2026, écrite **avant** toute ligne de code, comme
[`REVISION-CARNET.md`](REVISION-CARNET.md) et pour la même raison : à la racine,
elle ne déclenche pas le build APK que le filtre `android_keyboard/**` de
`build-apk.yml` lancerait.

---

## 1. Ce qui manque

Le carnet a déjà presque tout ce qu'un jeu de cartes possède :
- la pochette qui paie la partie ;
- quatre paliers de rareté lus sur le rang du mot (la fréquence du corpus jusqu'à la 72, le rang dans le LOD depuis la 73.0.0) ;
- un cadre qui s'orne avec le palier ;
- un dessin sur environ 4 % des cartes ;
- la boîte de Leitner en bois ;
- la montée de boîte quand le mot a été écrit au clavier.

Il lui manque trois choses, et ce sont les trois ressorts les plus forts d'une
collection :

1. **Rien ne se termine.** On accumule sans objectif. Une collection sans
   emplacement vide n'a pas de « encore trois ».
2. **Savoir un mot ne change pas la carte.** Une carte acquise ne se distingue que
   par un `✓` dans la ligne de série, en bas de la marge.
3. **Rien ne se montre.** La seule chose partageable de l'application est la
   carte de niveau de `LuxLevels`.

## 2. Ce que les actifs livrés permettent, mesuré

Avant de promettre une série, il faut savoir si elle peut se finir. Une série
impossible à compléter est pire que pas de série : le joueur croit qu'il lui
manque quelque chose alors que le jeu le lui refuse.

### Zuelwuert ne donnait que 18 nombres, pas 101

> **Levé le 11 octobre 2026.** Zuelwuert tire maintenant le nombre d'abord,
> puis pose l'opération autour : le nombre seul en Facile (les 101), une
> multiplication des tables quand il en est une et sinon une addition en Normal
> et en Difficile (les 72 composés). Les nombres qui manquent au carnet passent
> devant, six par manche au plus. La série compte 101 emplacements rangés par
> dizaines, et son identifiant est devenu `nombres_101` pour que ceux qui
> avaient fini les dix-huit aient leur fête. Ce qui suit décrit l'état d'avant.


L'idée de départ était une série « les nombres de 0 à 100 ». **Elle est
infaisable** :
- `ZuelenData.newRound` ne tire que des produits des tables de 2 à 10, soit 37
  valeurs distinctes ;
- le jeu tire d'abord les produits **composés** (de 21 à 99, hors dizaines
  rondes). Il y en a 18, et une manche n'en demande que 10. La seconde passe,
  celle des produits simples, ne s'exécute donc **jamais**, en Facile comme
  ailleurs.

Le carnet ne peut donc recevoir que ces 18 nombres :
`21 24 25 27 28 32 35 36 42 45 48 49 54 56 63 64 72 81`.

Ce sont exactement les 18 orthographes où la règle d'Eifel décide de quelque
chose. Selon que la dizaine garde ou fait tomber le n, la moitié est *Rare*
(`zwanzeg`, `drësseg`, `achtzeg`) et l'autre moitié *Très rare* (`véierzeg`,
`fofzeg`, `sechzeg`, `siwwenzeg`). C'est une série courte, entièrement composée
de cartes distinguées, et qui enseigne une seule règle. C'est un bon format.

Constat annexe, qui n'est pas l'objet de cette note : la KDoc de
`composesSeulement` dit que les produits simples « ont leur place en Facile ».
Le code ne les tire jamais. Il faut soit corriger la KDoc, soit faire de la
place à ces produits en Facile. Si la seconde option est retenue, la série
grandit d'autant.

### Les cartes illustrées : 232 dessins sur 236 sont atteignables

Les dessins sont attribués par lemme dans `luxemburgish_blasons.json` (309 lemmes
à la 73.6.0, 236 dessins distincts, certains partagés entre plusieurs mots :
`horloge` ← Auer, Zäit ; `piece` ← Cent, Euro, Su ; etc.). Un lemme est
**gagnable** si au moins une forme de sa famille peut sortir d'un jeu :
- grilles de Kräizwuert et de Wuertplaz ;
- réponses et leurres de Wuertlück (exemples du LOD depuis la 73.6.0) ;
- ou réserve de tirage de Wuertsich, Wuertmix et Wuertriet (le vivier du LOD,
  de 3 à 10 lettres à eux trois, glosé) ;
- ou une carte du jeu imprimé, ou un essentiel.

`generate_blasons.py` retire le meuble d'un lemme qui n'est dans aucun de ces
cas : il ne pourrait orner aucune carte (`BlasonsAssetTest`).

| | Lemmes | Dessins |
|---|---:|---:|
| Illustrés | 309 | 236 |
| Gagnables | **303** | **232** |
| Jamais atteignables | 6 | 4 |

Les quatre dessins perdus, et pourquoi :

| Lemme | Dessin | Cause |
|---|---|---|
| `Engel` | ange | `MotsEcartes`, religion : jamais proposé |
| `Kierch` | église | `MotsEcartes`, religion : jamais proposé |
| `Paräis` | tour Eiffel | glosé « Paris » : nom propre, hors des tirages |
| `Europa` | Europe | nom propre, hors des tirages depuis que Wuertlück a quitté la presse |

`Ae` (l'œil) et `Su` (la pièce) perdent aussi leur meuble, mais leur dessin
reste porté par `A` et par `Cent` et `Euro`.

Quatre lemmes ne se gagnent que sous une forme fléchie (`Pizza` par `Pizzaen`,
`Restaurant` par `Restaurante`, `Su` par `Suen`, `Tunnel` par `Tunnellen`).
C'est sans conséquence : `Armorial.pour` reçoit le lemme, la carte fléchie porte
donc le dessin.

La répartition des 116 lemmes gagnables est saine pour une série :
- 65 communs, 24 peu communs, 17 rares et 10 très rares ;
- 111 d'entre eux sortent d'au moins deux jeux, et seuls 5 d'un seul.

Le script de mesure n'est pas versionné. Il sera réécrit dans
`generate_blasons.py` (section 6), là où cette vérification doit vivre.

## 3. Les séries

Trois séries, toutes **finies, connues d'avance et prouvées complétables** :

| Série | Emplacements | Ce que montre un emplacement vide |
|---|---:|---|
| Les nombres | 18 | le nombre en chiffres, « 56 », jamais en lettres |
| Les enluminures | 107 | la silhouette du dessin, en creux, sans le mot |
| Les sept jeux | 7 | l'emoji et la couleur du jeu |

Quatre règles :

- **Une série compte des dessins, pas des mots.** Gagner `Handy` remplit
  l'emplacement « téléphone ». `Smartphone` et `Telefon` y ajoutent un compteur,
  pas un emplacement. Sans cette règle, la série paraîtrait avoir trois trous
  pour un seul dessin.
- **L'emplacement vide est un indice, jamais la réponse.** « 56 » en chiffres est
  précisément la question que Zuelwuert pose. Une silhouette de vélo dit ce
  qu'il faut chercher, pas comment ça s'écrit.
- **La liste des emplacements est un actif, pas un calcul à l'exécution.**
  `generate_blasons.py` marque les dessins atteignables et refuse de sortir
  si un dessin déclaré ne l'est pas. Un test d'actif rejoue la vérification. Le
  générateur des grilles peut faire disparaître un mot du vivier sans rien
  casser de visible, et la série deviendrait infinissable en silence. C'est la
  même discipline que `CrosswordAssetTest`.
- **La série des nombres est en dur dans le Kotlin**, puisque Zuelwuert ne lit
  aucun actif. Un test vérifie qu'elle coïncide avec ce que `newRound` peut
  tirer. Si quelqu'un ouvre les produits simples en Facile, le test échoue et
  rappelle d'agrandir la série.

**Où.** Dans le carnet, une rangée « Séries » au-dessus de la grille ou du
casier : trois pastilles « 12 / 18 », « 9 / 107 », « 5 / 7 ». Un toucher ouvre la
page de la série, en emplacements, dans le style d'album déjà utilisé sur
tablette (`6c84e330`). Une carte gagnée dans un emplacement s'ouvre comme
partout ailleurs, par `LecteurCartes`.

**Au bout.** Une série complète est célébrée une seule fois, dans la pochette
qui l'a complétée, après la dernière carte : « Série complète : les nombres ».
Elle ne donne aucune récompense matérielle. Ce qui a de la valeur, c'est
d'avoir rempli la page.

## 4. Le sceau : la maîtrise se voit sur la carte

La rareté reste lue sur le rang du mot (le LOD depuis la 73.0.0), sans exception. La maîtrise devient un
**second axe**, porté par la carte elle-même et non par la ligne de série :
- **Boîtes 0 à 5** : rien ne change ;
- **Acquise** (boîte 6) : un **sceau de cire rouge** posé sur l'angle bas droit
  de l'illustration, « GELÉIERT » en arc au-dessus d'une coche, sans
  traduction ; sur la vignette, la cire et la coche seules. Dessiné d'après la
  maquette du propriétaire du 10 octobre 2026, qui remplace le premier sceau à
  la couleur du carnet. Le sceau est le même à tous les paliers,
  pour que les deux échelles ne se mélangent pas. Une commune acquise et une
  très rare acquise portent le même sceau sur des cadres différents.

Le sceau ne coûte aucun stockage : `CarteMot.acquise` existe déjà. Il donne enfin
à la boîte de Leitner un résultat qui se collectionne : une page de carnet qui se
couvre de sceaux.

### La plume (accordée par le propriétaire le 10 octobre 2026)

Une seconde marque, une **plume**, distingue la carte qui est montée parce
que le mot a été écrit dans un vrai message (`PreuveDeFrappe`). Aucune application
de cartes ne peut proposer ça. Elle est stockée dans `filesDir`, à côté de
`carnet_vu.json`, et jamais dans les préférences. Les deux questions qu'elle
posait sont tranchées plus bas.

Livrée le 10 octobre 2026. D'abord un second cachet de cire, bleu, en miroir
du sceau ; deux cachets sur l'illustration surchargeaient la carte, et le
propriétaire l'a remplacé le jour même par une **petite plume gravée dans le
métal du cadre**, au centre de la marge basse, sur l'axe de la carte. Posée
d'abord devant le numéro de série, elle touchait l'arrondi du coin. Une mention d'inventaire, pas un
ornement. La liste des formes vit dans `files/carnet_plumes.json` et ne fait que grandir.
Une limite à connaître : la preuve n'est lue qu'au lancement d'une révision et
sur les seules cartes dues ce jour-là (c'est ainsi que `PreuveDeFrappe`
fonctionne depuis la 22.0.0). Un mot écrit au clavier ne reçoit donc sa plume
qu'à sa prochaine échéance.

Les deux questions :

- **Le stockage.** La plume devrait être mémorisée, alors que `PreuveDeFrappe`
  a été conçu pour que le carnet ne reçoive *que* l'échéance. La règle de
  confidentialité n'est plus en jeu depuis la 26.0.2 : `carnet_cartes` n'est plus
  sauvegardé dans le nuage, et `BackupRulesTest` le garantit. Mais un indicateur
  « ce mot a été tapé » dans les préférences change la nature du fichier. Une
  solution qui respecte la conception d'origine : mémoriser la plume dans
  `filesDir`, à côté de `carnet_vu.json`, qui est déjà le domaine des données de
  frappe.
- **L'annonce.** C'est la question n° 3 restée ouverte dans
  `REVISION-CARNET.md` : dire à l'écran que l'application sait ce qui a été
  tapé. L'onglet de statistiques le fait déjà.

## 5. Partager une carte

Un bouton « Partager » sur la carte ouverte, et non sur les vignettes.

- **L'image** est la carte complète (`CarteCarnet.complete`) dessinée dans une
  bitmap 1080 × 1350, le format portrait de `buildLevelCardBitmap`, sur le fond
  du carnet et avec le nom de l'application en pied.
- **La tuyauterie existe déjà** : `shareLevelCard` écrit la PNG dans
  `cacheDir/images`, la sert par `FileProvider` (`file_paths.xml` couvre ce
  dossier) et passe l'URI en `ClipData`. Le commentaire sur Android 14 explique
  pourquoi ce dernier point n'est pas optionnel. On extrait cette fonction plutôt
  que d'en écrire une seconde.
- **Le texte** : le mot, son sens, et le lien court `https://luxkeyb.lu/carte`,
  dans la langue de l'interface. Le mot sert aussi d'objet à l'e-mail et de nom
  à l'image.
- **Le lien court** est la page `docs/carte.html`, qui renvoie vers Google Play
  en portant le suivi : `utm_source=card_share`, `utm_medium=carte`,
  `utm_campaign=partage`. Le suivi se change donc sans publier l'application,
  mais la page doit rester en ligne : les cartes déjà envoyées y mènent.
- **Rien n'est collecté.** C'est l'utilisateur qui déclenche l'envoi, et la carte
  ne porte que des données de dictionnaire. Le LOD et le corpus ZLS sont en CC0 :
  la phrase et sa traduction peuvent figurer sur l'image.
- **Une carte encore en révision se partage aussi.** Attendre le sceau ferait
  perdre le moment où le joueur en a envie : celui de l'ouverture de la
  pochette.

C'est la proposition qui demande le moins de code pour le plus d'effet hors de
l'application : une carte très rare envoyée sur WhatsApp fait la publicité de
l'application auprès du public visé.

## 6. Plan, fichier par fichier

**Premier lot : séries, sceau, partage.**

| Fichier | Ce qu'il reçoit |
|---|---|
| `Dictionnaires/generate_blasons.py` | La vérification de la section 2, une clé `serie` par dessin atteignable, et un refus de sortir si un dessin déclaré est inatteignable. Les quatre dessins perdus restent dessinés, mais hors série. |
| `carnet/Series.kt` (nouveau) | Les trois séries et leur avancement, calculé depuis `Carnet.cartes`. **Sans `Context`** dans la partie calcul, pour être testable sur la JVM comme `Widderhuelen.kt`. |
| `carnet/CarnetFragment.kt` | La rangée de pastilles, la page d'album d'une série. |
| `carnet/Booster.kt` | La ligne « Série complète » après la dernière carte, une seule fois. Un ensemble `series_celebrees` dans les préférences du carnet, qui ne contient que des identifiants de séries. |
| `carnet/CadreOrne.kt` | Le sceau sur l'agrafe. |
| `carnet/LecteurCartes.kt` | Le bouton Partager. |
| `SettingsActivity.kt` | `shareLevelCard` extrait en une fonction commune. |

Tests :

- `SeriesAssetTest` : chaque dessin de la série des enluminures est gagnable
  selon les règles de vivier des sept jeux, sur les actifs livrés.
- `SeriesTest` : un dessin partagé compte une fois, la célébration ne se
  déclenche qu'une fois, la série des nombres coïncide avec ce que
  `ZuelenData.newRound` peut produire (en rejouant un grand nombre de manches à
  graine fixe).

**La plume** (section 4) entre dans le même lot : `carnet/PreuveDeFrappe.kt`
mémorise les formes promues par le clavier dans un fichier de `filesDir`, et
`CadreOrne.kt` la dessine à côté du sceau.

## 7. Ce qu'on ne fait pas

- ~~**Pas de série « de 0 à 100 »**~~ : faite le 11 octobre 2026 (section 2).
- **Pas de série par champ sémantique** (les huit teintes du blason). Ces séries
  sont ouvertes, avec des centaines de mots chacune, et le classement
  automatique est approximatif de l'aveu même de `generate_blasons.py`. Un
  emplacement mal rangé serait une faute visible.
- ~~**Pas de finition brillante tirée au hasard.**~~ Levé le 20 décembre 2026
  pour le bonus surprise mérité (section 10). La **rareté** d'une carte, elle,
  ne s'invente toujours pas : elle reste le rang du mot dans le LOD (note de classe
  de `Carnet`). Le hasard ne touche qu'aux bonus.
- **Pas de monnaie, pas d'échange de doublons, pas de fabrication.** C'est
  beaucoup de mécanique pour un clavier, et l'utilisatrice de référence n'en
  tirerait rien.
- **Pas de classement entre joueurs.** Rien ne quitte l'appareil.
- **Pas de série de jours consécutifs, pas de rappel insistant**, pour les
  raisons de la section 8 de `REVISION-CARNET.md`.
- **Pas de carte gagnée en tapant un mot au clavier.** La règle est inchangée :
  le clavier fait avancer le calendrier, il ne remplit pas le carnet.
- ~~**Pas de mécanique de casino**~~ : renversé le 20 décembre 2026. C'est
  la mécanique de récompense qui compte, pas le décor : voir la section 10.

## 8. Ce qui reste à trancher par le propriétaire

1. ~~**La plume**~~ : accordée le 10 octobre 2026, stockée dans `filesDir`
   (section 4).
2. ~~**Zuelwuert en Facile**~~ : tranché le 11 octobre 2026, Facile ouvre les
   101 nombres (section 2).
3. ~~**Les noms des séries**~~ à l'écran, en luxembourgeois comme les jeux ou dans la
   langue de l'interface. Ma proposition est la langue de l'interface, parce
   qu'une série se lit comme une consigne.
   Tranché le 11 octobre 2026 : la langue de l'interface, ce que le code
   faisait déjà (`serie_nombres` est traduite dans les cinq langues).

## 9. Les étapes de la collection (11 octobre 2026)

La pochette fête aussi la 10ᵉ carte, puis la 25ᵉ, 50ᵉ, 100ᵉ, 250ᵉ, 500ᵉ, 1 000ᵉ
et 2 000ᵉ : une ligne « 🎉 Votre carnet compte maintenant 50 cartes ! » en tête
du bilan, et le feu d'artifice d'une très rare, comme pour une série complétée.
Chaque palier ne se fête qu'une fois ; un carnet qui en a déjà dépassé
plusieurs à la mise à jour n'est fêté que pour le plus haut. La marque est un
nombre dans `carnet_series`, hors sauvegarde (`Etapes` dans `Series.kt`).

## 10. La mécanique de récompense du casino, au service du mot (20 décembre 2026)

Décision du propriétaire, le 20 décembre 2026 : « quand je dis Casino c'est la
mécanique de récompense du joueur et non pas la décoration qui est
importante ». Elle remplace la première version de cette section, rédigée le
même jour, qui permettait le décor et refusait le mécanisme. L'idée de départ
reste la sienne : plus les gens restent dans l'appli, plus leur
luxembourgeois progresse.

Précision du 21 décembre 2026 : la mécanique, ce sont **les effets**. Chaque
geste du joueur reçoit une réponse du téléphone (un son, une image, une
animation, une vibration), d'autant plus forte que le moment est grand. Le
décor de foire ne compte pas : le chenillard d'ampoules de la pochette et le
rouleau à ampoules de Wuertlück sont partis en 60.0.0. Les pastilles
bordées d'or restent : elles annoncent une récompense, elles ne décorent pas.
Une mauvaise réponse reste neutre et silencieuse.

### Les mécaniques retenues

1. **Le bonus surprise mérité.** Après une bonne réponse, une chance de
   gagner un bonus : une carte en plus, une finition brillante. C'est la
   récompense variable des machines à sous, déclenchée par un mot réussi,
   jamais par l'attente ni par un appui sur un bouton.
2. **Le combo dans la partie.** Les bonnes réponses d'affilée font monter un
   multiplicateur et une jauge, avec une grosse récompense au bout. Une
   erreur remet le combo à zéro, sans autre pénalité.
3. **Le jackpot de maîtrise.** Le plus gros lot (lumières, son, carte rare)
   tombe quand un mot passe « acquis » dans les révisions
   (`REVISION-CARNET.md`). La récompense la plus forte va à ce qui fait le
   plus progresser.
4. **Encore un coup.** En fin de partie, une question manquée se rejoue si
   le joueur répond juste à un mot de son carnet. Le quasi-gain qui
   l'accompagnait (un rouleau arrêté « juste à côté » du brillant, et un
   bouton « Relancer ») est retiré en 60.0.0 avec le rouleau : sans lui, il
   ne restait qu'une phrase, et c'était le levier le plus proche du jeu
   d'argent.

### La jauge des cartes rares (81.0.0)

Demandée par le propriétaire le 28 décembre 2026 : un joueur assidu qui ne joue
qu'en Facile doit pouvoir gagner des cartes rares et très rares. Ce qui se
récompense, c'est de revenir et de maîtriser ses mots, pas d'être déjà fort.

- **Les points** : 1 par étoile en Facile, 1 par étoile plus 1 en Normal, 2 par
  étoile en Difficile ; pour une grille finie de Wuertsich, jeu sans étoiles,
  1, 2 ou 3 selon le niveau (depuis la 81.1.0) ; 2 par mot acquis dans la Boîte de Leitner.
- **Ce qu'elle donne** : tous les 12 points, la carte surprise de la pochette est
  rare ; une fois sur quatre, très rare. Le palier est dû et connu d'avance, il ne
  se tire donc toujours pas : le hasard ne choisit que le mot.
- **15 points par jour au plus**, et la jauge ne redescend jamais. Aucun compte de
  jours de suite.
- **Le mot** se rattache d'abord à ceux de la partie, puis à une série commencée,
  puis à ceux du carnet ; sinon c'est l'un des 300 plus courants du palier.

- **Elle se voit** (81.2.0, demandé par le propriétaire) : un petit tube de verre
  debout dans l'en-tête de chaque jeu et au bilan, socle argent et ★ pour une
  rare, socle or et ✦ pour une très rare. Quand la carte due arrive en fin de
  pochette, le grand tube se remplit, tremble (« Ça va éclater… »), son sommet
  éclate et la carte en sort : moins de cinq secondes, qu'un toucher passe. Le
  joueur voit que ses parties l'ont gagnée, et non la chance. Pas de
  clignotement ; animations coupées, la scène est une image fixe.

- **Elle avance pendant la partie** (demandé par le propriétaire le 1er janvier 2027,
  d'abord dans Zuelwuert, puis dans les neuf jeux) : **chaque mot trouvé** envoie une
  goutte dans le tube. Dans la première version, seules les étoiles assurées en
  envoyaient une, trois par manche au plus : sur son téléphone, le propriétaire ne l'a
  jamais vue.
  La goutte dit « ce mot compte » ; le niveau **promis**, en clair sous un trait
  pointillé, ne monte que si la partie rapporte un point de plus. Il ne montre jamais
  plus que ce qui sera versé, plafond du jour déjà retiré. Au plafond, rien n'est promis
  et rien ne bouge. Le vrai niveau ne monte qu'à la fin, quand la dernière goutte est
  tombée, et un tube plein le reste jusqu'à la pochette.

  | Jeux | Ce qui est promis en route |
  |---|---|
  | Wuertlück, Zuelwuert, Wuertmix, Ouerwuert | les points des étoiles déjà assurées |
  | Kräizwuert, Wuertplaz, Fuedem | la part de la première étoile, la seule qu'une grille finie donne toujours ; le reste vient avec le dernier mot |
  | Wuertsich | la part des points de la grille |
  | Wuertriet | rien : un seul mot, une seule goutte, à la fin |

  Un mot retrouvé après un essai ne compte pas pour les étoiles dans Wuertlück,
  Zuelwuert et Ouerwuert : il n'envoie pas de goutte.
- **Le bilan dit d'où viennent les points** : une goutte par point, de chaque étoile puis
  de la pastille du niveau (« Normal » ajoute 1), pendant que « Encore N points »
  diminue. Au plafond : « Points du jour : 15 sur 15. La jauge reprend demain. »

Code : `recompense/JaugeRare.kt`, `recompense/JaugeEnJeu.kt`, `recompense/PetitTube.kt`, `carnet/SceneJauge.kt`,
`carnet/JaugeDuBilan.kt`, `Surprise.choisirDuPalier` ; `JaugeRareTest`,
`JaugeVisibleTest`, `JaugeZuelwuertTest`, `JaugeDansLesJeuxTest`.

### Trois niveaux dans tous les jeux (81.1.0)

Demandé par le propriétaire le 28 décembre 2026 : la barre « Facile, Normal,
Difficile » de Wuertlück dans tous les jeux. Wuertsich, Wuertmix et Wuertriet ne
l'avaient pas.

| Mots | A1 | A2 | courants | rares |
|---|---|---|---|---|
| Facile | 80 % | 20 % | 0 | 0 |
| Normal | 20 % | 50 % | 30 % | 0 |
| Difficile | 10 % | 20 % | 40 % | 30 % |

- Les essentiels qui manquent au carnet passent toujours devant, mais seulement à
  une place de leur tranche : ils ne rendent pas « Difficile » plus facile.
- Wuertsich : 4 mots en 6 × 6, 5 en 8 × 8, 7 en 9 × 9. Wuertriet garde cinq
  lettres et six essais ; sa série court d'un niveau à l'autre.
- Le record de Wuertmix, gagné sans niveau, est passé en Normal
  (`Etoiles.reprendre`), et ses étapes de « Mon voyage » suivent leur palier.

Code : `carnet/Repartition.kt`, `table/BarreDeNiveaux.kt` ; `NiveauxDesJeuxTest`.

### Les garde-fous

- **Un second essai se gagne par un mot.** « Encore un coup » se mérite en
  répondant juste à un mot du carnet, jamais en touchant un levier à vide.
- **La rareté d'une carte ne se tire pas.** Elle reste le rang du mot dans le LOD.
  Le hasard ne décide que des bonus (carte en plus, finition, multiplicateur).
- **Pas d'argent.** Ni mise, ni jeton, ni pièce, ni monnaie, ni achat
  (section 7). Rien ne s'achète et rien ne se perd.
- **Les chances sont affichées** pour chaque bonus tiré au hasard, en une
  ligne sur l'écran du jeu.
- **Pas d'imagerie de jeu d'argent** : ni cerises, ni 7, ni BAR, ni bandit
  manchot. Le style reste celui de la Schueberfouer en carton peint (skill
  `direction-artistique`). Le questionnaire de classement par âge du Play
  Store demande s'il y a du jeu d'argent simulé : la réponse doit pouvoir
  rester non.
- **Rien ne sanctionne l'absence** : pas de série de jours, pas de rappel
  insistant, pas de minuteur, pas d'offre qui expire (section 7).
- **« Passer »** est offert dès le premier instant ; en animations réduites,
  on montre directement l'état final ; les sons suivent `Sensations`, et
  une erreur n'a ni son ni vibration.

### Une réponse du téléphone à chaque geste (60.0.0)

Quatre crans, dans `carnet/Sensations.kt`. Un geste ne fait entendre que le
cran le plus haut de ce qu'il a déclenché (un mot trouvé qui donne un bonus
sonne une fois, en grand moment), et un palier ou un grand moment qui suit
l'autre de moins d'une demi-seconde se tait.

| Cran | Quand | Son | Vibration | Image |
|---|---|---|---|---|
| 1. Effleurement | lettre, case | tic | très légère | — |
| 2. Réussite | bonne réponse, mot trouvé | deux notes à la quarte | moyenne | le mot en vert |
| 3. Palier | combo ×2 ou ×3, joker gagné, objectif du chemin, question rattrapée | trois notes en accord (sol, si, ré) | nette | pastille |
| 4. Grand moment | bonus surprise, carte en plus, sans-faute, record | étincelle et accord de do | forte | pastille bordée d'or |
| Bilan | chaque étoile qui s'allume | do, mi, sol | légère | l'étoile |
| Erreur | mauvaise réponse, « pas su » | rien | rien | la correction à l'écran |

Le son suit le réglage « sons des cartes » et le téléphone en silencieux ; la
vibration suit le retour tactile. En animations réduites, l'image ne bouge
pas, mais le son et la vibration restent. Une version par jeu :

| Version | Jeu | Palier | Grand moment |
|---|---|---|---|
| 60.0.0 | Wuertlück, bilan partagé | combo, joker, objectif, question rattrapée | bonus, jauge pleine, sans-faute, record |
| 61.0.0 | Zuelwuert | combo, joker | bonus, sans-faute ; chaque roue claque en s'arrêtant |
| 62.0.0 | Wuertmix | combo, objectif | bonus, partie sans faute |
| 63.0.0 | Wuertriet | mot trouvé en trois étoiles | brillant ; la réussite sonne au mot trouvé, plus à chaque roue |
| 64.0.0 | Wuertsich | — | bonus ; la grille finie garde ses secousses |
| 65.0.0 | Kräizwuert | cri d'encouragement | brillant, grille finie ; chaque pas de la récapitulation est un effleurement |
| 66.0.0 | Wuertplaz | coup double | brillant, grille finie |
| 67.0.0 | Chemin | niveau franchi (pastille « Niveau 2 réussi ! ») | région ouverte (pastille dorée « Nouvelle région ! ») |

Les étoiles gagnées sur le chemin sonnent au retour, une note chacune ; une
partie qui n'améliore pas le niveau ne fait rien. `ReponsesDuTelephoneTest`
rejoue chaque jeu et vérifie la suite des crans.

### Où en est chaque jeu (21 décembre 2026, versions 52 à 58)

| Jeu | Ce qu'il a reçu | Pourquoi pas le reste |
|---|---|---|
| Wuertlück | combo et jauge, bonus surprise (brillant, carte en plus, points doublés), encore un coup, étoiles et bouquet final, joker (mot de 9 lettres ou plus) ; les quatre crans de réponse depuis 60.0.0 | le quasi-gain, retiré en 60.0.0 |
| Révisions | jackpot de maîtrise quand un mot passe « acquis » | — |
| Zuelwuert | combo, bonus surprise sans carte en plus, étoiles et record par difficulté, joker gagné par une série de 3 | offrir un nombre non écrit n'apprendrait rien : la case de la carte compte double |
| Wuertmix | combo (seul « Passer » le casse), bonus sans carte en plus, étoiles et record | — |
| Wuertriet | étoiles selon les essais, série de mots trouvés d'une partie à l'autre, brillant 1 sur 5 | un seul mot par partie : ni combo ni points ; la série ne retombe que sur un mot manqué, jamais avec le temps |
| Wuertsich | bonus surprise (brillant ou points doublés) | aucune erreur possible : ni combo ni étoiles |
| Kräizwuert | étoiles selon les mots remplis de travers, record par difficulté, brillant 1 sur 20 | ses cris d'encouragement tenaient déjà lieu de combo |
| Wuertplaz | record par difficulté sur ses étoiles existantes, brillant 1 sur 20 | le « coup double » tenait déjà lieu de combo |

Une grille dont la solution a été affichée ne donne ni étoiles ni brillant.

### Le chemin des niveaux (59.0.0)

« Mon voyage » s'ouvre par une bannière du hub, sous celle du carnet. Six
mondes, une région chacun (Guttland, Mëllerdall, Éislek, Musel, Minett,
Stad), de six niveaux : 36 niveaux. Un niveau est une partie d'un jeu qui
donne des étoiles (Wuertlück, Kräizwuert, Zuelwuert, Wuertplaz, Wuertmix), à
une difficulté fixée ; le jeu s'ouvre à cette difficulté. La difficulté monte
de monde en monde, et le niveau le plus dur de chaque monde est suivi d'un
niveau facile « pour souffler ».

- **Une étoile ouvre le niveau suivant.** Le chemin ne ferme que son propre
  ordre : hors du chemin, tous les jeux et toutes les difficultés restent
  ouverts.
- **Les étoiles d'un niveau sont celles du jeu**, notées par `Etoiles.noter`
  avec la clé du niveau, pendant que le niveau est lancé. Le meilleur
  résultat est gardé ; rejouer un niveau, c'est revoir ses mots.
- **Rien ne se perd** : pas de vies, pas de minuteur, pas de niveau réglé
  pour qu'on échoue de peu.
- Wuertriet (un seul mot par partie) et Wuertsich (sans étoiles)
  n'y sont pas.
- **Les objectifs à thème (59.1.0)** : les niveaux de Wuertlück et de
  Wuertmix demandent 3 mots d'un thème des essentiels ou des manuels A1/A2
  (Famille, Loisirs, Météo, Manger et boire…). Le jeu fait passer cinq mots
  du thème devant ; l'objectif atteint vaut au moins une étoile, et c'est lui
  qui gagne le niveau. Le premier niveau n'a pas de thème.
  Kräizwuert et Wuertplaz n'en ont pas, mesuré : sur 300 grilles par jeu,
  presque aucune n'a trois mots d'un même thème. `CheminThemesAssetTest`
  vérifie que chaque niveau à thème a assez de mots à sa difficulté.

### Comment juger une mécanique

On regarde ce qu'elle récompense : un mot réussi, un mot revu ou un mot
acquis, c'est bon ; du temps passé ou un appui à vide, c'est refusé. La
mesure du succès reste le nombre de mots passés « acquis » par semaine, et
pas le nombre de minutes passées dans l'appli.

