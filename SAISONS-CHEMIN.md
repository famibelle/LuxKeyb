# Les quatre saisons sur la carte du voyage

Note écrite le 2026-12-28, avant toute ligne de code, à la demande du
propriétaire : « fais en sorte que la planche suive les quatre saisons ».
Elle dit ce qui change, comment, dans quel ordre, et ce qui reste à trancher.

Elle vit à la racine, comme `SWIPE-ESPACE.md` et `ACCESSIBILITE.md` :
`build-apk.yml` filtre sur `android_keyboard/`, donc une correction de virgule
ici ne déclenche pas une construction d'APK.

## 1. Ce qui est déjà là, et qu'il ne faut pas refaire

- **La nuit** (`chemin/Nuit.kt`, 77.2.0) est le modèle à suivre : une table du
  soleil par mois, une horloge remplaçable (`Nuit.maintenant`), un rendez-vous
  de bascule pendant qu'on regarde, et des planches de relecture. La saison se
  règle de la même façon, avec la même horloge.
- **Le carnet sait déjà les saisons** : `carnet/Souvenir.kt` porte l'énumération
  `Saison` (WANTER, FREIJOER, SUMMER, HIERSCHT) et sa règle de calcul par mois
  (12-1-2, 3-4-5, 6-7-8, le reste). **On la réutilise, on n'en écrit pas une
  seconde.** Le carnet, lui, prend la saison de la *date de capture* d'une
  carte ; la planche prendra celle d'aujourd'hui. C'est le même type, deux
  sources différentes.
- **`carnet/Habillage.kt` a déjà peint les quatre saisons** sur les paysages des
  cartes : neiges à part en hiver, bruit de rouille en automne, végétation
  seule au printemps. Ses pièges sont les nôtres.

## 2. La leçon des cartes : une saison ne se pose pas au filtre

La nuit est un `ColorMatrixColorFilter` unique sur les pinceaux du paysage, et
c'est juste : la nuit assombrit *tout*, sans choisir.

**Une saison, non.** La skill `vegetation-automne` garde la trace de l'erreur :
une rouille passée sur toute la végétation donnait une « tenue de camouflage »,
et il a fallu repeindre feuille par feuille. En automne, un arbre vire, celui
d'à côté pas encore, et le résineux ne vire jamais ; une matrice de couleur
unique les traite tous pareil et le résultat ne ressemble à rien.

**Donc : la saison change les palettes, la nuit reste le filtre.** Les deux se
composent sans se gêner, dans cet ordre : la palette donne la couleur du jour,
le filtre de la nuit l'éteint. Rien à changer dans `Nuit`.

## 3. Ce qui change, saison par saison

### 3.1 Le feuillage, qui porte tout

`VueChemin.feuillagesParRegion` tient six régions × trois teintes, et c'est la
seule chose que lisent `touffe()`, `rangDeVigne()` et `sousBois()`. Une saison
est donc, d'abord, **quatre jeux de dix-huit couleurs**.

- **Fréijoer** : verts jeunes et jaunes, un houppier sur douze en fleur (blanc
  cassé ou rose pâle). Le sous-bois reste clair, la lumière passe encore.
- **Summer** : ce que l'on a aujourd'hui. C'est la référence, on n'y touche pas.
- **Hierscht** : or, cuivre, rouille, **mélangés à du vert qui résiste**, tirés
  au sort par houppier avec la graine déjà en place (`alea(i, 100 + k)`), et
  pas dans les mêmes proportions partout : les hêtraies du Mëllerdall virent
  fort, l'Éislek garde ses sombres.
- **Wanter** : charpentes nues, gris-brun, plus un vert profond pour les
  résineux. Le sous-bois devient la couleur du sol gelé, pas une ombre verte.

### 3.2 Le sol

`papiers` (six fonds de région) suit : vert tendre au printemps, le papier
actuel l'été, ocre en automne, et un gris très clair en hiver, qui n'est pas
encore de la neige (voir 3.4).

### 3.3 La vigne de la Musel

`rangDeVigne()` est le seul couvert qui raconte une année entière : fil de
palissage nu en hiver, ceps verts au printemps, feuillage dense en été, or en
automne. C'est trois lignes de couleur et un nombre de ceps, et c'est la région
où la saison se verra le mieux.

### 3.4 La neige, en hiver, et seulement là où elle tombe

Une calotte blanche sur le dessus de chaque houppier, le sol d'un blanc cassé,
le sentier pâli, un liseré de glace au bord de l'eau. Trois points de vigilance :

- **Le contraste** : la planche en blanc, c'est l'écran le plus clair de
  l'application. Les jetons sont sombres et les étiquettes en papier à encre
  sombre, donc ça tient, mais il faut le mesurer, pas le supposer.
- **Les cachettes** ne doivent devenir ni plus faciles ni plus difficiles à
  voir : leur éclat doré se lit mal sur du blanc, il faudra lui donner un
  cerne. C'est la seule chose de cette note qui touche au jeu caché.
- **La neige ne tombe pas partout pareil** : l'Éislek et le Minett blanchissent
  avant la Musel. Un degré de neige par région, pas un interrupteur global.

### 3.5 Ce que la secousse fait tomber

**Écrit le 2026-12-28** (`chemin/Secousse.kt`), d'après la maquette
`maquettes/secousse-saisons.html` : une animation par saison, et non plus la
même volée de feuilles teintée autrement.

- **Fréijoer** : un arbre sur sept environ est en fleur ; ceux-là lâchent leurs
  pétales, puis des fleurs s'ouvrent une à une au bord du sentier.
- **Summer** : un coup de vent traverse les cimes, des machaons en sortent parmi
  les aigrettes. La nuit, la lumière des vers luisants remonte le sentier : ils
  s'allument sans bouger.
- **Hierscht** : les feuilles tombent de la couleur de leur arbre et font un
  tapis, que la secousse suivante soulève.
- **Wanter** : la neige glisse des cimes par paquets et revient en dix secondes.
  Elle tombe aussi en mars ou en novembre, s'il en reste sur les arbres.

Les règles à garder : tout ce qui tombe vient d'un arbre visible
(`VueChemin.houppiers`), rien ne se pose sur un jalon, un nom ou l'eau, jamais
plus de 150 choses à la fois, et la carte elle-même ne se redessine pas à chaque
trame (la neige revient en six paliers, sur la seule couche de la forêt).

**Reprise le 2027-01-01**, avec la ville haute et le vent : les arbres de la
vallée répondent comme les autres, aucune fleur ne pousse sur un toit ni sur le
rocher, et ce qui vole part du côté où l'on penche le téléphone, comme la buse.
Les toits et les huit tilleuls de la Plëss gardent leur neige : la faire tomber
obligerait à repeindre cent maisons. **Reste à mesurer** : la fluidité sur le
A21s, l'hiver surtout.

### 3.6 Les bêtes, qui ont un calendrier vrai

C'est la partie la plus juste et la moins coûteuse : chaque espèce a sa
saison, et elle est connue.

| Bête | Quand elle vole |
|---|---|
| Buse (*Bussar*) | toute l'année |
| Martin-pêcheur (*Äisvull*) | toute l'année |
| Hirondelle (*Schmuewel*) | d'avril à début octobre, elle migre |
| Machaon (*Päiperlek*) | de mai à septembre |
| Demoiselle (*Waasserjoffer*) | de mai à septembre |
| Ver luisant (*Gehaansfénkelchen*) | juin et juillet, pour de vrai |

Deux décisions à prendre là-dessus :

- **Le ver luisant** : sa vraie saison est courte, et c'est lui qui fait la
  nuit. Dix mois de nuit sans lui, c'est une perte sèche. Ou bien on l'étend de
  mai à septembre (petit mensonge, joli résultat), ou bien l'hiver trouve une
  autre lumière : givre qui scintille, fenêtres plus nombreuses, lanternes plus
  chaudes. **À trancher par le propriétaire.**
- **L'automne pourrait gagner un passage de grues** en formation, qui traverse
  la carte une fois par ouverture. C'est le signe d'automne le plus reconnu du
  pays. À vérifier avant de l'écrire ailleurs qu'ici : nom luxembourgeois
  attesté au LOD, et rien dans un texte public sans cette vérification.

## 4. Comment on bascule : en fondu, pas d'un coup

Le 1er mars, la forêt ne verdit pas dans la nuit. `Saison` donne la saison et
**l'avancement dans l'année**, et les palettes s'interpolent entre les deux
saisons voisines, comme `Nuit.duJour()` interpole déjà entre deux mois de la
table du soleil. Conséquence : la carte change sans que personne ne la voie
changer, ce qui est exactement ce qu'on veut, et une capture d'écran de
novembre ne ressemble pas à une capture d'octobre.

Un `Saison.maintenant` remplaçable, comme pour la nuit, sans quoi aucune
planche n'est reproductible.

## 5. L'ordre de marche

1. **Les palettes** (feuillage, sol, vigne) et le fondu. C'est 80 % de l'effet
   pour 20 % du travail, et rien d'autre ne bouge dans le dessin.
2. **La neige**, avec ses mesures de contraste et le cerne des cachettes.
3. **Le calendrier des bêtes**, une fois la décision du ver luisant prise.
4. **Les petites choses** : fleurs du printemps, flocons et pétales de la
   secousse, glace au bord de l'eau.

Chaque étape se juge sur des planches : quatre saisons × jour et nuit × six
régions, soit quarante-huit images, qu'il faut regarder soi-même avant de les
montrer. C'est le vrai coût de ce travail, pas le code.

## 6. Ce qu'il ne faut pas oublier

- **Les captures publiées se datent toutes seules.** La page Nouveautés, le
  guide et les newsletters montreront la saison du jour où on a capturé. Ce
  n'est pas un défaut, mais il faudra refaire les planches du guide une fois
  par an si on veut qu'elles collent.
- **`NuitDuCheminTest` fixe déjà une date** (le 15 décembre) : ses planches
  deviendront hivernales le jour où la saison existe. Il faudra l'écrire
  explicitement dans le test, sinon on croira à une régression.
- **Rien de tout cela ne doit nommer les six cachettes**, ni dans une capture,
  ni dans une entrée de CHANGELOG.
- **Le coût au dessin reste nul** tant qu'on ne fait que changer des couleurs.
  La neige ajoute une forme par houppier, soit trente-six par niveau : à
  mesurer sur le A21s avant de la garder.

## 7. Le doigt sur la planche

**Décidé par le propriétaire le 2027-01-02** : « cette planche de voyage doit
être pleine de surprises ».

- **Toucher amuse, appuyer longtemps apprend.** Le toucher bref éveille la
  chose touchée (`Touchers`) ; l'appui long ouvre une pancarte (`Tenue`,
  `Pancarte`) et déroule vingt rencontres (`Rencontres`, `Paroles`).
- **Trois nouvelles par jour et par objet**, puis on revoit. Les quatre
  surprises changent de rang d'un téléphone à l'autre.
- **Une carte tombe au hasard**, une fois sur huit, une par jour au plus. La
  vingtième rencontre donne toujours la carte de l'objet.
- **Rien ne l'annonce** : ni l'aide, ni le CHANGELOG, ni un compteur.
- **À chaque chose son rythme de vibration** (`Tact`) : le moteur de l'A21s ne
  varie pas sa force, seulement la durée.
- Les phrases viennent du LOD, et aucune ne nomme une carte cachée.
- **Quinze choses, vingt rencontres chacune** : le tram, l'eau, les arbres, le
  clocher, le haut fourneau, la péniche, le bateau, la cascade, les maisons, la
  buse, le martin-pêcheur, la demoiselle, le machaon, l'hirondelle et le ver
  luisant. Une bête se tient quand on la voit : la saison et l'heure décident.
- **Ce qui bouge s'arrête sous le doigt**, le suit s'il glisse, et reprend sa
  route ensuite. Un bateau ne quitte jamais son eau.
- **Une marque reste** de chaque chose (`placeLibre`) : jamais sur la route, un
  jalon, un nom ou les rails. Celles des bateaux se peignent avec eux, sous les
  ponts.
