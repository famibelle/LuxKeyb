# Le magazine du Wuertduell : cahier des charges

*Écrit le 2026-12-21, pour servir de point de départ à une autre session
qui créera le magazine. Il rassemble toutes les idées notées dans cette
session (`IDEES-MAGAZINE.md`, `IDEES-CARTES.md`, `IDEES-POCHETTE.md`) et
tout ce que le dépôt fixe déjà (ton, langues, couleurs, licences, outils,
asbl). Rien n'est encore fabriqué.*

**Depuis le 2026-12-23, le magazine existe : quatre séries sont parues. Pour
créer un numéro, suivre la skill `magazine` (`.claude/skills/magazine/`), qui
l'emporte sur ce document partout où ils diffèrent.**

Ce document est long à dessein : la session qui le reçoit ne connaît rien de
ce qui a été dit ici. Elle doit pouvoir créer le magazine **sans redemander
ce qui est écrit**, et ne demander au propriétaire **que les décisions de la
section 2**.

---

## Sommaire

0. [Le prompt à donner à la nouvelle session](#0-le-prompt-à-donner-à-la-nouvelle-session)
1. [D'où vient l'idée](#1-doù-vient-lidée)
2. [Les décisions à prendre avant de commencer](#2-les-décisions-à-prendre-avant-de-commencer)
3. [Le public et le ton](#3-le-public-et-le-ton)
4. [Les langues](#4-les-langues)
5. [Le nom](#5-le-nom)
6. [Le format et l'objet](#6-le-format-et-lobjet)
7. [L'identité visuelle](#7-lidentité-visuelle)
8. [Les rubriques, une par une](#8-les-rubriques-une-par-une)
9. [Le chemin de fer du numéro 1](#9-le-chemin-de-fer-du-numéro-1)
10. [Les contenus : sources, licences, interdits](#10-les-contenus--sources-licences-interdits)
11. [La fabrication](#11-la-fabrication)
12. [Le juridique](#12-le-juridique)
13. [La diffusion et l'économie](#13-la-diffusion-et-léconomie)
14. [Le calendrier](#14-le-calendrier)
15. [Les contrôles avant de rendre](#15-les-contrôles-avant-de-rendre)
16. [Ce qu'il ne faut pas faire](#16-ce-quil-ne-faut-pas-faire)
17. [Annexes : où trouver quoi dans le dépôt](#17-annexes--où-trouver-quoi-dans-le-dépôt)

---

## 0. Le prompt à donner à la nouvelle session

À copier tel quel au début de la nouvelle session :

> Lis `MAGAZINE-CAHIER-DES-CHARGES.md` en entier, puis `IDEES-MAGAZINE.md`.
> Tu vas créer le numéro 1 du magazine du Wuertduell décrit dans ce cahier
> des charges.
>
> 1. Commence par me poser **les décisions de la section 2** que je n'ai pas
>    encore tranchées, en une seule fois, avec ta recommandation pour
>    chacune. Ne pose aucune autre question.
> 2. Puis lis les skills que le cahier des charges cite pour chaque partie
>    (`textesPublics`, `design-application`, `direction-artistique`,
>    `designer-cartes`, `supports-communication`, `animations-communes`,
>    `asbl-administratif`, `imprimeur`, `business-modele`,
>    `conformite-jouet`, `newsletter-substack`) avant d'écrire la partie
>    qu'elles couvrent.
> 3. Fabrique le numéro selon le chemin de fer de la section 9 et la chaîne
>    de la section 11. Montre-moi les textes en entier avant de les mettre
>    en page (règle « montrer avant d'appliquer »).
> 4. Avant de rendre, passe tous les contrôles de la section 15 et
>    envoie-moi le PDF.
>
> Ne publie rien sur le site, ne pousse rien sur `main`, n'imprime rien et
> n'envoie rien à personne sans que je le demande.

---

## 1. D'où vient l'idée

Le 2026-12-21, le propriétaire a apporté trois choses, dans cet ordre :

1. **Une vidéo** d'un sachet de cartes du commerce, tenu au pouce et incliné
   sous une lampe. Elle a donné les idées du sachet (`IDEES-POCHETTE.md`).
2. **Les scans des trois cartes** de ce sachet (deux communes, une rare).
   Ils ont donné les idées de cartes (`IDEES-CARTES.md`).
3. **Le scan du magazine pour enfants** qui offrait ce sachet en couverture
   (deux sachets de trois cartes, « En cadeau ! Tes 6 cartes »). Il a donné
   les idées de jeux, de supports et de diffusion (`IDEES-MAGAZINE.md`).

Puis il a demandé ce cahier des charges pour **créer un magazine à nous**.

**Ce que le magazine du commerce fait bien**, et qu'on veut retrouver :
- **chaque double page est un jeu** qu'un enfant fait seul, avec un crayon ;
- les jeux **apprennent à regarder** : observer, se souvenir, comparer ;
- il y a **un cadeau** (des cartes) qui donne envie d'aller plus loin ;
- **les lecteurs sont publiés** : leurs dessins, avec prénom et âge ;
- **les solutions sont à la fin**, et le **prochain numéro est annoncé**
  avec sa date et son cadeau : on attend le suivant ;
- des **fiches** régulières, toujours au même format, qu'on collectionne ;
- **une page pour dessiner pas à pas**, un **coloriage**, un **poster**.

**Ce que le nôtre ajoute** : chaque jeu **apprend du luxembourgeois**. Le
vocabulaire de base (nombres, couleurs, animaux, positions, verbes
d'action) se pratique en jouant, et tout renvoie au **Wuertduell**, le jeu
de cartes de LuxKeyb, et à ses cartes.

**Le scan du magazine du commerce n'est pas dans le dépôt** (pages d'un
éditeur, personnages d'une marque). On en reprend les **formes**, jamais
les personnages, les textes, les noms de rubriques ni la mise en page.

---

## 2. Les décisions à prendre avant de commencer

La nouvelle session pose **ces questions-là, et seulement elles**, au
propriétaire, en une fois, avec sa recommandation. Les réponses s'écrivent
ensuite dans ce fichier, au bout de chaque ligne, avec la date.

| # | Décision | Options | Recommandation |
|---|---|---|---|
| D1 | **À qui il s'adresse, et quelle place pour l'appli** | (a) aux enfants de 6 à 12 ans ; (b) aux familles : des pages pour les enfants et des pages pour les parents ; (c) aux adultes qui apprennent. Et pour l'appli : (1) seulement dans les pages des parents ; (2) aussi dans les pages des enfants (le carnet, les jeux) | **(b)** ; pour l'appli, **(1) au n° 1**, voir le point juste en dessous |
| D2 | **Papier ou PDF** | (a) un PDF gratuit à télécharger et à imprimer chez soi ; (b) un magazine imprimé ; (c) les deux, le PDF d'abord | **(c)** : le n° 1 en PDF A4 gratuit, imprimé en petit nombre pour les animations ; un vrai tirage plus tard, s'il plaît |
| D3 | **Le nombre de pages du n° 1** | 12, 16, 20 ou 24 (toujours un multiple de 4) | **16** : assez pour toutes les rubriques de base, assez court pour finir vite et juger |
| D4 | **La périodicité** | mensuel, trimestriel, aux saisons, « quand il est prêt » | **4 par an, aux saisons**, calé sur les animations (§ 14) |
| D5 | **Gratuit ou payant** | gratuit ; prix libre ; prix fixe | **gratuit** au début (PDF et exemplaires d'animation) |
| D6 | **Le cadeau** | aucun ; une pochette découverte de 3 cartes ; une carte code pour l'appli | **aucun au n° 1** (les cartes ne sont pas encore imprimées ni testées EN 71) ; la pochette découverte quand elle existe |
| D7 | **Le nom** | voir § 5 | à choisir parmi les propositions du § 5, ou un autre |
| D8 | **Les langues** | voir § 4 | **luxembourgeois avec l'aide en français**, puis l'aide en allemand, anglais et portugais générée |
| D9 | **Le courrier des lecteurs dès le n° 1** | oui ; non | **non au n° 1** (il n'y a pas encore de lecteurs) ; l'appel à dessins oui, avec le formulaire d'autorisation |
| D10 | **Le thème du n° 1** | voir § 9 | **« D'Déieren »**, le paquet animaux de la boîte de départ |
| D11 | **Un personnage guide** | aucun ; une mascotte à créer | **aucun au n° 1** : les cartes sont les héros ; une mascotte est un autre projet (dessin, droits, cohérence) |

**Le point délicat de D1 : l'appli et les enfants.**

- **Dans les faits, l'appli est tout public** (propriétaire, 2026-12-21).
  Des enfants, des écoles, des maisons relais et des communes s'en servent,
  et ses jeux et son carnet leur plaisent.
- **Sur le Play Store, elle est déclarée « 16 ans et plus »**, par souci de
  simplicité : c'est la déclaration qui évite les obligations des applis pour
  enfants (skill `textesPublics` § 2, décision du 2026-12-20). En
  conséquence, la fiche Play et les textes publics de l'appli ne s'adressent
  pas aux enfants, et les captures de la fiche montrent d'abord le clavier.
- **Le risque** : Google peut juger qu'une appli plaît aux enfants malgré sa
  déclaration, en regardant comment elle est présentée. Un magazine pour
  enfants qui montre l'appli à des enfants (« ouvre ton carnet », « joue à
  Wuertsich ») est exactement ce genre d'indice. Si Google requalifiait
  l'appli, il faudrait suivre la politique « Familles » du Play Store
  (déclaration, contenus, publicité, données), ce que la déclaration « 16 ans
  et plus » cherchait justement à éviter.

D'où la recommandation **prudente pour le n° 1** :
- les pages pour les enfants parlent **du Wuertduell, des cartes et des
  mots** ;
- **l'appli apparaît dans les pages pour les parents** (« Fir déi Grouss »),
  présentée aux adultes, avec le discours des supports (le clavier d'abord),
  et elle peut y dire franchement que toute la famille s'en sert ;
- aucune page ne dit à un enfant d'installer quoi que ce soit.

Si le propriétaire choisit l'option **(2)** (montrer l'appli aux enfants),
c'est possible : la nouvelle session le note ici avec la date, et prévient
que la déclaration du Play Store et la fiche sont à revoir en même temps
(skill `textesPublics`), pour que le magazine et la fiche disent la même
chose.

---

## 3. Le public et le ton

### 3.1 Qui lit quoi

| Lecteur | Âge | Ce qu'il fait avec le magazine |
|---|---|---|
| **L'enfant qui lit seul** | 8–12 ans | Fait les jeux, lit les fiches, dessine, envoie un dessin |
| **L'enfant accompagné** | 6–8 ans | Colorie, cherche, répond aux questions avec un adulte qui lit |
| **Le parent** | adulte | Lit les pages « Pour les grands », aide aux jeux, découvre le clavier |
| **L'animateur ou l'enseignant** | adulte | Se sert des pages comme fiches d'activité en atelier (skill `animations-communes`) |

Les enfants qui le liront parlent souvent **une autre langue à la maison**
(français, portugais, allemand, anglais…) et apprennent le luxembourgeois à
l'école ou en maison relais. D'autres le parlent sans savoir l'écrire.

### 3.2 Le ton

- **On joue d'abord, on apprend en passant.** Jamais une page de leçon.
- **Phrases courtes**, au présent, en tutoyant l'enfant (« Trouve… »,
  « Colorie… »). Le vouvoiement pour les pages des parents, comme sur les
  supports.
- **Jamais de sanction** : pas de « faux ! », pas de score humiliant. Une
  solution se donne gentiment (« Tu l'avais ? Bravo ! »). Même règle que
  l'appli (`carnet/Sensations.kt` : « aucun son ne sanctionne jamais une
  erreur »).
- **Personne n'est classé** : un quiz « quel animal es-tu ? » dit des choses
  gentilles à tout le monde, aucun résultat n'est « mieux ».
- **Le bénéfice, pas la technique** (skill `textesPublics`) : aucun mot de
  fabrication (corpus, LOD, n-grammes, IME…). On dit « le dictionnaire
  officiel du luxembourgeois » au plus, dans les crédits.
- **Typographie française** (skill `textesPublics` § 3) : **jamais de tiret
  cadratin** ni de demi-cadratin à sa place ; espace insécable dans « » et
  avant ? ! : ; ; guillemets „ “ en luxembourgeois et en allemand.

### 3.3 Le slogan et la marque

- Le slogan de LuxKeyb, « Vous le parlez. Maintenant, vous l'écrivez. », est
  celui **du clavier** : il va dans les pages des parents, pas sur la
  couverture d'un magazine d'enfants.
- Le nom du projet sur le site s'écrit **« de Lëtzebuerger Clavier »**, avec
  l'article (règle détaillée dans `textesPublics` § 2).
- **Le jeu de cartes s'appelle le Wuertduell.** Les jeux de cartes de la règle
  sont la **Bataille des mots** et le **Wuertduell** (`docs/regle-du-jeu.html`).
- L'éditeur est **LuxKeyb asbl** (§ 12).

---

## 4. Les langues

### 4.1 Le principe

**Le magazine est en luxembourgeois, avec une aide dans la langue du
lecteur.** C'est le principe de l'appli : le mot en luxembourgeois, son sens
en français (il n'existe pas de dictionnaire luxembourgeois-luxembourgeois).

Concrètement, sur chaque page :
- **les titres, les consignes courtes et tous les mots à apprendre** sont en
  luxembourgeois ;
- **une ligne d'aide** en plus petit, d'une autre couleur, donne la consigne
  en français (« Kuck gutt ! » puis, dessous, « Regarde bien ! ») ;
- **les mots du jeu** ont leur sens en français à côté, ou dans un petit
  lexique de la page ;
- **les pages des parents** sont en français.

### 4.2 Les versions

- **La version de référence : luxembourgeois + aide en français.**
- **Puis** l'aide en **allemand, anglais et portugais**, générées comme les
  supports (skill `supports-communication` § 4 : une table de fragments
  exacts, un script qui refuse d'écrire si un texte français survit). Le
  luxembourgeois ne change pas d'une version à l'autre.
- **Chaque texte lb, de et pt est écrit par Claude** et doit être **signalé
  comme à relire** (skill `textesPublics` § 4) ; pour le luxembourgeois,
  proposer la relecture par la professeure de luxembourgeois. Tant qu'il
  n'est pas relu, le PDF porte la mention « À faire valider » en page des
  crédits, comme les supports.
- **Orthographe** : celle du dictionnaire officiel (LOD), y compris la règle
  du **n** final (Eifeler Regel). Chaque mot du magazine se vérifie dans les
  données du dépôt (§ 10), jamais de mémoire.

---

## 5. Le nom

À trancher par le propriétaire (D7). Propositions, **toutes à faire
vérifier par un locuteur** et à chercher avant de les retenir (aucun autre
titre de presse du même nom au Luxembourg, pas de marque déposée) :

| Nom | Sens | Pour | Contre |
|---|---|---|---|
| **Wuertduell Magazin** | « le magazine du Wuertduell » | clair, relie au jeu | long, un peu froid |
| **Moien !** | « Bonjour ! », le premier mot qu'on apprend | chaleureux, court, tout le monde le connaît | très courant, déjà utilisé par d'autres |
| **Kaartekëscht** | « la boîte à cartes » | collection, jeu | difficile à prononcer pour un débutant |
| **Wuertschatz** | « vocabulaire », et littéralement « trésor de mots » | joli double sens, le « trésor » du Wuertduell | à vérifier en luxembourgeois |
| **Mäi Wuertduell** | « mon Wuertduell » | suit « Mäi Lëtzebuergesch » et « Mäi Carnet » de l'appli | moins un titre qu'un libellé |

Recommandation : **un titre court en luxembourgeois** et le sous-titre
« De Magazin vum Wuertduell » (à faire relire).

---

## 6. Le format et l'objet

### 6.1 Le PDF du n° 1 (recommandé, D2)

- **A4 portrait**, 210 × 297 mm, **16 pages** (D3), imprimable chez soi en
  recto verso sur une imprimante ordinaire.
- **Deux fichiers** :
  1. **la version écran et maison** : sans fond perdu, marges de 10 mm au
     moins (les imprimantes de bureau ne vont pas au bord) ;
  2. **la version imprimeur** : fond perdu de **3 mm**, traits de coupe,
     même contenu (pour un vrai tirage plus tard ; skill `imprimeur`).
- **Une version éco encre**, comme pour les supports : fond blanc, pas
  d'aplat, la couleur seulement dans les titres et les traits. Utile pour
  les écoles et les maisons relais qui impriment beaucoup.
- **Ordre des pages pour une brochure** : un multiple de 4 pages, pour
  qu'un imprimeur, ou l'impression « livret » d'un ordinateur, plie et agrafe
  au milieu (piqûre à cheval).
- **Pages détachables** : le poster et le théâtre de papier sont **au milieu**
  (pages 8 et 9 sur 16), là où on ouvre l'agrafe sans abîmer le reste.

### 6.2 Plus tard, un vrai tirage

À chiffrer avec les skills `imprimeur` et `business-modele` le jour où le
n° 1 a plu :
- format magazine (environ 210 × 280 mm) ou A4, 16 à 24 pages ;
- couverture en papier plus épais, pelliculée ;
- intérieur en papier non couché, qui prend le crayon et le feutre
  (les jeux se font au crayon) ;
- piqûre à cheval ;
- tirage court (200 à 500 exemplaires) pour les animations.

### 6.3 Le magazine sur écran

Une page du site (`docs/magazine.html`, plus tard, quand le propriétaire le
demande) présente chaque numéro : la couverture, le sommaire, les PDF dans
chaque langue. Pas de version web page par page au début.

---

## 7. L'identité visuelle

**À lire avant de dessiner une page** : `docs/charte-graphique.html` (la
marque, les couleurs, la coupe franche, la typographie, le logo,
l'écriture), puis les skills `design-application` (§ 2 et § 3),
`direction-artistique` (le théâtre de papier) et `designer-cartes` (la
lecture d'une carte).

### 7.1 Les couleurs

| Couleur | Hex | Usage dans le magazine |
|---|---|---|
| **Rouge drapeau** | `#ED2939` | titres de rubrique, pastilles, accents ; jamais du texte courant blanc dessus |
| **Bleu ciel** | `#00A1DE` | filets, puces, fonds clairs ; **jamais de texte bleu ciel sur clair** ; texte sombre dessus |
| **Bleu nuit** | `#003876` | fonds qui portent du texte blanc, titres sur fond clair |
| **Encre** | `#1A1A1A` | texte courant |
| **Blanc** | `#FFFFFF` | fond des pages de jeu (pour écrire au crayon) |

- **La coupe franche** : le rouge et le bleu ne se fondent jamais en
  dégradé. S'ils se touchent, un filet blanc les sépare, comme sur le
  drapeau.
- **Une couleur d'aide** pour les lignes en français (et en de, en, pt) :
  un gris bleuté lisible (contraste vérifié, voir § 15), toujours la même.
- Les **couleurs de rareté** et des **métaux** des cartes (étain, bronze,
  argent, or) viennent des cartes elles-mêmes : on ne les réinvente pas.
- Contraste mesuré avec `.claude/skills/design-application/contraste.py`.

### 7.2 La typographie

- **Titres : Fredoka 700**, la police des titres du site et des supports
  (`docs/assets/fredoka-embed.css`). Elle est ronde, lisible et enfantine
  sans être bébé.
- **Texte courant** : une police simple, sans empattement, très lisible pour
  un enfant (le « a » et le « g » à une seule boucle aident les jeunes
  lecteurs). À choisir parmi les polices libres déjà dans le dépôt ou sous
  licence OFL, embarquée dans le PDF.
- **Tailles minimales** : 12 pt pour le texte des enfants, 14 à 16 pt pour
  les consignes des 6–8 ans, 9 pt pour l'aide et les crédits, jamais moins.
- **Le tampon « 100 % gratuit »** existe (`docs/assets/tampon-gratuit.css`,
  police Stardos Stencil) : sur la couverture si le magazine est gratuit,
  un seul par face visible.

### 7.3 Les images

- **Les cartes du Wuertduell** : rendues par le code de l'appli (les rectos
  de la boîte, `cartes-imprimables/boite/rectos_52.pdf`, une carte par page
  à 300 dpi), ou les captures `docs/assets/cartes/*.webp`. Règles de la skill
  `supports-communication` § 3 : **une carte n'affiche jamais de date** ; les
  images du site portent le filigrane « LuxKeyb ». Pour l'imprimé, vérifier
  avec la skill `imprimeur` quelle version utiliser.
- **Les décors** : les lieux du Luxembourg du théâtre de papier (Rout Bréck,
  Veianen, Esch-Sauer, Musel, Neimënster, Gëlle Fra, Schueberfouer,
  Mëllerdall, Stad, Breedewee…), en gouache vive sur carton (skill
  `direction-artistique` ; maquettes et rendus dans
  `.claude/skills/direction-artistique/maquette/gouache/`, `node rendre.js`).
- **Les animaux et objets** : les silhouettes **CC0 ou domaine public** déjà
  choisies pour les cartes (`scripts/meubles_sources.json`,
  `carnet/MeublesDomaine.kt`) ; une silhouette nouvelle passe par la même
  règle (CC0 vérifié sur la page d'origine, jamais CC BY, jamais un logo ni
  un personnage).
- **Les dessins au trait** (coloriage, dessin pas à pas, théâtre à
  découper) **n'existent pas encore** : c'est le gros travail graphique du
  n° 1 (§ 11.4).
- **Le logo** : l'icône de l'appli en carré arrondi
  (`docs/assets/logo/luxkeyb-icone.svg`), **jamais dans une pastille ronde**.
  Il va dans l'ours et les pages des parents ; sur la couverture seulement si
  D1 est à l'option (2).
- **Aucune image d'une marque**, aucun personnage du magazine observé.

### 7.4 La grille

- Marges extérieures de 12 mm (version maison), gouttière de 15 mm au pli.
- **Un bandeau de rubrique** en haut de chaque page : le nom de la rubrique
  en luxembourgeois, dans une étiquette rouge ou bleu nuit, toujours à la
  même place, comme les en-têtes du magazine observé.
- **Le numéro de page** dans un petit écusson (rappel des écus des cartes),
  en bas, côté extérieur.
- **Les cases à remplir** (lettres, réponses) font au moins 9 × 9 mm : une
  main d'enfant doit pouvoir y écrire.

---

## 8. Les rubriques, une par une

Chaque rubrique est décrite avec : **ce que c'est**, **ce que l'enfant
apprend**, **le contenu**, **la mise en page**, **les données**, **comment
la fabriquer**, **la solution**. Les numéros entre parenthèses renvoient aux
idées de `IDEES-MAGAZINE.md` (M), `IDEES-CARTES.md` (C) et
`IDEES-POCHETTE.md` (P).

Les noms de rubriques en luxembourgeois sont des **brouillons à faire
relire**.

---

### 8.1 La couverture

**Ce que c'est.** La page qui donne envie d'ouvrir.

**Le contenu.**
- le **titre** du magazine (§ 5) et le sous-titre ;
- le **numéro**, la **saison** et l'année (« Nr. 1 · Fréijoer 2027 ») ;
- **une grande image** : une carte du Wuertduell en grand, posée dans son
  décor de théâtre de papier, qui sort un peu du cadre ;
- **trois accroches** de rubriques, courtes, en luxembourgeois avec l'aide :
  « Kuck gutt ! », « De verstoppte Message », « Zeechen en Hond » ;
- si gratuit : le **tampon « 100 % gratuit »** (§ 7.2) ;
- si un cadeau existe (D6) : un encart « Cadeau : 3 Kaarten » avec la photo
  de la pochette.

**Ce qu'il n'y a pas.** Ni le slogan du clavier (il parle aux adultes), ni,
si D1 est à l'option (1), le logo de l'appli ou une capture d'écran.

---

### 8.2 « Moien ! » : l'édito et le sommaire

**Ce que c'est.** Trois ou quatre phrases d'accueil, puis le sommaire.

**Le contenu.**
- **L'édito** : « Moien ! » et quelques lignes simples en luxembourgeois
  (avec l'aide) qui présentent le thème du numéro.
- **Le sommaire** : chaque rubrique avec son numéro de page, et un petit
  pictogramme par sorte d'activité (crayon pour écrire, œil pour observer,
  ciseaux pour découper, pinceau pour colorier).
- **Le mot du numéro** : un seul mot en grand, celui du thème, avec son sens.

---

### 8.3 Le dossier du thème

**Ce que c'est.** Une double page qui pose le vocabulaire du numéro.

**Ce que l'enfant apprend.** 15 à 25 mots d'un même thème, avec leur article
(de, d', den, dat), leur pluriel et un exemple.

**Le contenu (n° 1, « D'Déieren »).** Une grande scène de théâtre de papier
peuplée des animaux du paquet Déieren de la boîte (§ 9.2), chacun avec son
étiquette : « den Hond », « d'Kaz », « d'Päerd »… Une flèche, une étiquette,
comme un imagier.

**Mise en page.** Imagier sur une double page : la scène en haut, les
étiquettes autour ; en bas, une ligne « Wéi seet een… ? » avec trois
questions simples.

**Données.** La liste du paquet (`cartes-imprimables/boite/liste.csv`) ;
articles, genres et pluriels dans `luxemburgish_identite.json` (tiré du LOD)
et les fiches du dictionnaire ; une phrase d'exemple du LOD par mot si elle
est simple.

**Fabrication.** Les silhouettes CC0 des cartes, posées sur un décor ; les
étiquettes générées depuis les données, jamais tapées à la main (§ 11.3).

---

### 8.4 « Kuck gutt ! » : observer, puis se souvenir (M1)

**Ce que c'est.** Une scène à regarder **une minute**, puis, page suivante,
**huit questions** de mémoire, chacune à trois choix. C'est le jeu le plus
riche du magazine observé, et le plus utile pour la langue.

**Ce que l'enfant apprend.** Les **nombres** (combien ?), les **couleurs**,
les **prépositions** (ënner, op, nieft, an, hannert, virun), les **verbes**
(wat mécht… ?), et à **lire une question** en luxembourgeois.

**Le contenu.**
- **La scène** (page de droite) : un lieu du Luxembourg en théâtre de papier,
  à une saison, peuplé de **8 à 12 silhouettes** d'animaux et d'objets du
  thème, à des places choisies pour les questions : un animal **sous** un
  arbre, deux animaux **côte à côte**, un objet **dans** un autre, un animal
  qui apparaît **deux fois**, un objet d'une couleur franche.
- **La consigne** : « Kuck dëst Bild eng Minutt gutt un. Dann dréi d'Säit. »
  (aide : « Regarde cette image une minute. Puis tourne la page. »).
- **Les questions** (page suivante, la scène n'y est plus) :
  1. « Wéi vill Hënn gesäis du ? » (1, 2 ou 3) ;
  2. « Wat ass ënnert dem Bam ? » (trois vignettes) ;
  3. « Wéi eng Faarf huet de Vëlo ? » (trois pastilles de couleur, avec le
     nom de la couleur) ;
  4. « Wien ass nieft der Kaz ? » ;
  5. « Wat ass an der Këscht ? » ;
  6. « Wien feelt ? » (trois vignettes, l'une n'était pas dans la scène) ;
  7. « Wien ass zweemol do ? » ;
  8. « Wat mécht d'Päerd ? » (trois verbes illustrés : leeft, schléift,
     iesst).
- **Chaque question a sa case à cocher** sous chaque choix.

**Mise en page.** La scène **sur une page de droite**, les questions **au
verso**, pour qu'on ne voie pas les deux à la fois : c'est ce qui fait le
jeu.

**Données.** Silhouettes CC0 ; nombres et couleurs en luxembourgeois (les
nombres du jeu Zuelwuert, `zuelen/` ; les couleurs du thème A1
« Couleurs, formes et matières » de `Dictionnaires/niveaux/classement_a1.md`).

**Fabrication.** La scène est **générée** par un script qui place les
silhouettes et **écrit les questions à partir des positions qu'il a
choisies** (§ 11.3). Ainsi la réponse est toujours juste.

**Solution.** En page des solutions : les huit bonnes réponses, avec la
scène en petit et les éléments entourés.

---

### 8.5 « De verstoppte Message » : la phrase cachée (M2)

**Ce que c'est.** Une image découpée en grille de 4 × 4 cases, une lettre
par case. En dessous, des **fragments** de l'image, chacun au-dessus d'une
case vide. On retrouve d'où vient chaque fragment, on recopie la lettre :
les lettres forment une **phrase cachée**.

**Ce que l'enfant apprend.** À observer, puis à **lire une phrase** qui
apparaît lettre par lettre (on devine la fin avant d'avoir fini).

**Le contenu.**
- **L'image** : un décor de carte (un lieu) avec quelques silhouettes.
- **Les 16 cases** : lettres A à P (ou les lettres utiles), en blanc dans un
  coin de chaque case.
- **La phrase** : 15 à 30 lettres, en luxembourgeois, simple, liée au thème :
  par exemple un proverbe du dictionnaire ou une phrase d'exemple du LOD
  (CC0). Jamais une phrase du corpus RTL.
- **Les fragments** : un par lettre de la phrase, dans l'ordre, groupés par
  mot (un espace entre les mots).

**Mise en page.** Une page : l'image en grille en haut, les fragments et
leurs cases en bas, comme dans le magazine observé.

**Fabrication.** Script : il découpe l'image, **écarte les cases sans détail
franc** (ciel vide), choisit des fragments reconnaissables et vérifie que la
phrase n'utilise que les lettres des cases. Si une lettre manque, il change
de phrase ou de répartition.

**Solution.** La phrase et sa traduction.

---

### 8.6 « Wéi een Déier bass du ? » : le quiz en arbre (M3)

**Ce que c'est.** Une double page : un arbre de questions oui/non (« Jo » /
« Neen »), reliées par des flèches de deux couleurs, qui mène à **six
portraits** d'animaux.

**Ce que l'enfant apprend.** À lire des questions simples, « Jo » et
« Neen », et des verbes du quotidien (spillen, schlofen, lafen, iessen).

**Le contenu.**
- **Départ** en haut à gauche.
- **10 à 14 questions**, chacune d'une ligne, sur ce que l'enfant **aime
  faire** (jamais sur ses défauts) : « Spills du gär dobaussen ? », « Schléifs
  du gär laang ? », « Bass du gär mat Frënn ? », « Hues du gär Waasser ? ».
- **Six portraits**, un par animal du thème (Hond, Kaz, Päerd, Fësch, Beie,
  Delfin…) : la carte en petit, deux lignes gentilles qui disent pourquoi.

**Mise en page.** Double page, flèches vertes pour « Jo » et orange pour
« Neen » (ou rouge et bleu ciel, couleurs du drapeau, à condition que la
différence reste lisible pour un daltonien : doubler la couleur par le mot
écrit sur la flèche).

**Contrôle.** Chaque chemin mène à un portrait ; chaque portrait est
atteignable ; aucun chemin de plus de 6 questions. À vérifier par un petit
script qui parcourt l'arbre.

**Plus tard, dans l'appli** : le même quiz pourrait choisir la carte
d'accueil (M3). Hors du champ du magazine.

---

### 8.7 « Zeechen en Hond » : dessiner pas à pas (M4)

**Ce que c'est.** Une double page qui apprend à dessiner un animal du thème
en **6 à 9 étapes**. À chaque étape, les traits déjà faits sont **en noir**
et **les nouveaux en couleur**, avec une ou deux lignes de consigne.

**Ce que l'enfant apprend.** Les **parties du corps** (de Kapp, d'Oueren,
d'Aen, d'Nues, de Schwanz, d'Been, de Bauch) et les **formes** (e Krees, en
Ovall, eng Linn, e Bou), qu'il nomme en les dessinant.

**Le contenu.**
1. « Mol en Ovall fir de Bauch. » ;
2. « Mol e Krees fir de Kapp. » ;
3. … jusqu'à l'animal fini ;
4. un **conseil** : d'abord au crayon, puis repasser au feutre et gommer ;
5. **« Fäerdeg ! »** : l'animal fini, en couleur, et une case vide pour
   dessiner le sien.

**Fabrication.** Le dessin au trait est à **créer** (§ 11.4) : un tracé
vectoriel décomposé en étapes, chaque étape étant un calque. Il doit
rester **simple** (un enfant de 7 ans doit y arriver) et **ressembler à la
silhouette de la carte**, pour qu'on la reconnaisse.

---

### 8.8 Le coloriage et le théâtre de papier à découper (M5)

**Ce que c'est.** Au milieu du magazine (pages détachables), un **décor de
théâtre de papier** à colorier, découper et plier : les trois plans d'un
lieu (le lointain, le milieu, le devant) et l'animal acteur. Une fois
monté, l'enfant a **en volume** la carte qu'il connaît.

**Ce que l'enfant apprend.** Le nom du lieu (Veianen, Musel…), le mot de la
carte, écrit en **lettres creuses** à colorier sur le bandeau du devant.

**Le contenu.**
- une page : les trois plans au trait, numérotés, avec des **languettes de
  pliage** (traits pointillés) et des zones à découper (traits pleins) ;
- un pas à pas de montage en 4 dessins : colorier, découper, plier en
  accordéon, poser l'animal devant ;
- un rappel en une ligne : « Wou ass dat ? » et le nom du lieu.

**Contraintes.**
- **Peu de pièces, aux formes simples** : des ciseaux d'enfant, pas un
  cutter ;
- imprimable sur du **papier épais** (180 à 250 g) : le dire aux animateurs ;
- une **version coloriage simple** sur la même page pour ceux qui ne
  découpent pas.

**Fabrication.** Les plans existent dans le code des cartes
(`carnet/Paysages.kt`, et la maquette gouache) mais en couleur et en
matière : il faut une **sortie au trait**, vectorielle, simplifiée (§ 11.4).
Choisir le lieu avec la skill `direction-artistique`.

---

### 8.9 La fiche du mot : « D'Kaart vum Numm » (M8, C1, C2, C3)

**Ce que c'est.** Une page par numéro, toujours au même format, qu'on
collectionne : la **grande carte** d'un mot et sa **fiche d'identité**.

**Le contenu.**
- la **carte** en grand, rendue par l'appli ;
- **Nr.** (numéro de la carte dans la boîte), **le mot**, son **article**,
  sa **nature** (« Nomm, männlech »), son **pluriel** ;
- **sa Force** (le nombre de lettres) et ce qu'elle fait au Wuertduell ;
- **sa famille** : les autres formes du mot (pluriel, mots de la même
  famille) avec leurs vignettes, comme la case « Évolutions » des fiches du
  magazine observé (C1) ;
- **une phrase d'exemple** du LOD ;
- **« Wousst Dir ? »** : trois lignes de curiosité (une expression, une
  origine, un lien avec le Luxembourg), écrites par l'équipe et relues
  (C3) ;
- **« Opgepasst ! »** : le piège du mot, s'il y en a un sûr (« Hond, net
  Hund ») (C4).

**Données.** `cartes-imprimables/boite/liste.csv`, `luxemburgish_identite.json`,
`luxemburgish_exemples.json` (seulement les exemples LOD).

**Choix du mot.** La carte la plus rare du thème (n° 1 : **Beie**, très rare
de la boîte), pour donner envie.

---

### 8.10 Le Wuertduell : apprendre à jouer, puis « Zesumme stäerker » (M7)

**Ce que c'est.** Une double page sur le jeu de cartes.

**Le contenu, n° 1 : apprendre à jouer.**
- **« Liest eng Kaart »** : une carte légendée (la Force, le dessin, le mot,
  la nature, le sens, le coût, le type), d'après la section « Lire une
  carte » de `docs/regle-du-jeu.html` ;
- **la Bataille des mots** en 3 étapes illustrées (le jeu le plus simple :
  le mot le plus long gagne) ;
- **la règle d'or** en grand : « pour jouer une carte, on lit son mot à voix
  haute » ;
- un renvoi vers la règle complète (adresse du site, QR code dans les pages
  des parents).

**Le contenu, numéros suivants : « Zesumme stäerker ».** Une combinaison par
numéro, avec de **vraies cartes** et des **flèches** :
- un adjectif sous un nom (« grouss » sous « Hond » : +2 pour toujours) ;
- un verbe au bon moment (+3 pour ce tour) ;
- un nombre dit en luxembourgeois (+1 pièce) ;
- un paquet thématique pour débuter.
Toujours d'après la règle publiée, jamais une règle inventée.

**Plus tard** : présenter une nouvelle carte, une extension, une carte
spéciale (comme la Fierkelsmaart, une fois l'accord de l'organisateur
obtenu).

---

### 8.11 « Wou ass dat ? » : un lieu du Luxembourg

**Ce que c'est.** Une demi-page sur un des lieux des décors de cartes : ce
qu'on y voit, où c'est sur une petite carte du pays, un mot ou deux qui y
sont liés.

**Ce que l'enfant apprend.** Le pays, ses lieux, et que les décors des
cartes sont **de vrais endroits**.

**Le contenu.** Le décor en couleur, un point sur une carte simple du
Luxembourg, trois lignes (« De Pont Rouge ass rout. Ënnendrënner fléisst… »),
une question (« Waars du schonn do ? »).

**Attention.** Les faits sur les lieux se vérifient sur des sources
officielles (sites des communes, `luxembourg.public.lu`), jamais de mémoire.

---

### 8.12 Les jeux de lettres : mots mêlés et mots croisés

**Ce que c'est.** Une page de jeux de lettres classiques, avec les mots du
thème. Ils existent déjà dans l'appli (Wuertsich pour les mots mêlés,
Kräizwuert pour les mots croisés).

**Le contenu.**
- **Mots mêlés** (« Wuertsich ») : une grille de 10 × 10 avec 8 à 10 mots du
  thème, la liste des mots avec leurs vignettes ;
- **Mots croisés** (« Kräizwuert ») : une petite grille de 6 à 8 mots, les
  définitions **en images** (la silhouette) et en français pour les plus
  grands.

**Données et licence.** **Uniquement des mots du LOD** (les cartes du thème,
les listes A1 et A2 de `Dictionnaires/niveaux/`). Les grilles de l'appli
(`luxemburgish_crossword.json`) sont construites à partir du dictionnaire de
fréquences : ne **pas** les reprendre telles quelles pour un document qui
pourrait être vendu (skill `business-modele` § 8). Écrire un petit
générateur qui reprend la méthode de `Dictionnaires/generate_crossword.py`
sur la liste du thème.

**Solution.** Les grilles remplies, en petit, en page des solutions.

---

### 8.13 Le poster (M9)

**Ce que c'est.** Une double page détachable au centre (si le numéro a 20
pages ou plus ; au n° 1 de 16 pages, le théâtre à découper prend le centre,
et le poster attend).

**Le contenu, au choix.**
- **Les quatre paliers** d'une même carte : étain, bronze, argent, or ;
- **les quatre heures** d'un même lieu : matin, après-midi, soir, nuit ;
- **toutes les cartes du thème** en grille, à cocher quand on les a.

---

### 8.14 « Meng Wuert » : le courrier des lecteurs (M11)

**Ce que c'est.** À partir du n° 2 : une page des **dessins des enfants**,
chacun avec **le prénom et l'âge** seulement, et une petite légende gentille
(« Merci, Léa ! »).

**Au n° 1** : seulement **l'appel à dessins** (un encadré) : « Mol däi
Liblingswuert ! » (aide : « Dessine ton mot luxembourgeois préféré ! »),
comment l'envoyer, et la phrase qui renvoie au formulaire d'autorisation.

**Ce qu'il faut avant, obligatoire** (§ 12.3) :
- un **formulaire d'autorisation** à faire signer par le représentant légal ;
- **jamais de photo d'enfant**, seulement le dessin ;
- **prénom et âge**, jamais le nom de famille, l'école ni la commune ;
- les originaux et les formulaires **hors du dépôt** (`administratif/`).

**Plus tard, le concours** : une fois par an, le dessin gagnant devient le
sujet d'une **carte spéciale**, avec « Illus. Prénom, 9 ans » sur la carte
(C5). Il faut alors une **cession de droits écrite** (voir
`LICENSE-VISUELS.md`).

---

### 8.15 « Fir déi Grouss » : les pages des parents

**Ce que c'est.** Une page (ou une demi-page) **pour les adultes**, en
français (et dans les autres langues des versions).

**Le contenu.**
- **ce que l'enfant apprend** dans ce numéro (la liste des mots, les
  structures : nombres, couleurs, prépositions) et comment jouer avec lui ;
- **le Wuertduell** : où trouver la règle, les cartes à imprimer gratuitement
  (`cartes-imprimables/`), la boîte (réservation ou précommande, selon l'état
  de la boutique au moment du numéro) ;
- **l'appli** : une ligne et un QR code, avec le discours des supports
  (« Vous le parlez. Maintenant, vous l'écrivez. », la suggestion et la
  dictée), et le fait que toute la famille s'en sert (jeux, carnet de
  cartes), dans la limite choisie en D1 ;
- **les ressources** : cours, dictionnaire officiel (lod.lu), animations de
  LuxKeyb dans les communes ;
- **la confidentialité en une ligne**, comme sur les supports.

**Attention.** Chaque fait sur l'appli se **vérifie dans le code** avant
d'être écrit (skill `textesPublics` § 2), surtout la confidentialité (ce
qu'on tape reste sur le téléphone ; seule la dictée envoie la voix au
service de l'Université du Luxembourg).

---

### 8.16 Les solutions

**Ce que c'est.** La dernière page de jeux : toutes les solutions, en petit,
dans l'ordre des pages, comme dans le magazine observé.

**Règle.** Chaque solution est **produite par le même script que le jeu**
(§ 11.3), jamais recopiée à la main.

---

### 8.17 « Am nächsten Heft » : le prochain numéro

**Ce que c'est.** Un encadré en dernière page : la **saison** du prochain
numéro, son **thème**, une image, et son cadeau s'il y en a un.

**Pourquoi.** C'est ce qui fait attendre le suivant (magazine observé :
« En kiosque le 8 janvier »).

**Attention.** Ne promettre une date que si le propriétaire l'a fixée ; sinon
la saison seulement (« Am Summer »).

---

### 8.18 L'ours : les mentions et les crédits

**Ce que c'est.** Un petit bloc en dernière page (§ 12.1 pour le détail) :
l'éditeur, le directeur de publication, les crédits des textes, des dessins
et des données, la licence, le dépôt légal, « À faire valider » pour les
langues non relues.

---

## 9. Le chemin de fer du numéro 1

### 9.1 Le plan des 16 pages

| Page | Rubrique | Section |
|---|---|---|
| 1 | Couverture | 8.1 |
| 2 | « Moien ! » : édito, sommaire, mot du numéro | 8.2 |
| 3 | Le dossier « D'Déieren » (1/2) : la scène imagier | 8.3 |
| 4 | Le dossier « D'Déieren » (2/2) : étiquettes, articles, « Wéi seet een… ? » | 8.3 |
| 5 | « Kuck gutt ! » : la scène (page de droite) | 8.4 |
| 6 | « Kuck gutt ! » : les huit questions (au verso de la scène) | 8.4 |
| 7 | « De verstoppte Message » | 8.5 |
| 8 | Théâtre de papier à découper (1/2), page détachable | 8.8 |
| 9 | Théâtre de papier à découper (2/2) et montage, page détachable | 8.8 |
| 10 | « Wéi een Déier bass du ? » (1/2) | 8.6 |
| 11 | « Wéi een Déier bass du ? » (2/2) : les six portraits | 8.6 |
| 12 | « D'Kaart vum Numm » : Beie | 8.9 |
| 13 | « Zeechen en Hond » (dessin pas à pas) | 8.7 |
| 14 | Le Wuertduell : « Liest eng Kaart » et la Bataille des mots ; « Wou ass dat ? » en bas | 8.10, 8.11 |
| 15 | Mots mêlés et mots croisés ; appel à dessins « Mol däi Liblingswuert ! » | 8.12, 8.14 |
| 16 | Solutions ; « Fir déi Grouss » ; « Am nächsten Heft » ; l'ours | 8.16, 8.15, 8.17, 8.18 |

**Contraintes de placement à respecter :**
- la scène de « Kuck gutt ! » est sur une **page impaire** (droite), les
  questions sur la **page paire suivante** (son verso) : 5 et 6 ;
- le théâtre à découper est **au centre** (8 et 9) : on ouvre l'agrafe, on
  l'enlève sans abîmer le reste ;
- le quiz en arbre est sur **une double page** qui se voit d'un seul coup
  d'œil (10 et 11) ;
- les solutions sont **à la fin** (16), loin des jeux.

Si la page 16 est trop chargée, passer à **20 pages** (D3) : la 16 donne
« Fir déi Grouss » à une page à part, et le poster entre au centre.

### 9.2 Le thème du n° 1 : « D'Déieren »

Le paquet **Déieren** de la boîte de départ (cartes 001 à 026,
`cartes-imprimables/boite/liste.csv`) :

| Nature | Mots (sens) |
|---|---|
| **Noms** | Kaz (chat), Beie (abeille, très rare), Hond (chien), Léiw (lion), Ameis (fourmi), Fësch (poisson), Päerd (cheval), Delfin (dauphin), Kallef (veau), Elefant (éléphant), Harespel (guêpe), Krokodil (crocodile), Schmuewel (hirondelle), Kanéngchen (lapin) |
| **Verbes** | iessen (manger), lafen (courir), spillen (jouer), danzen (danser), sprangen (sauter) |
| **Adjectifs** | léif (gentil), kleng (petit), séier (rapide), witzeg (drôle) |
| **Nombres** | eent (1), zwee (2), dräi (3) |

**Pourquoi ce thème.** Ce sont **les cartes que les enfants ont déjà en
main** en animation (la boîte de départ, la Bataille des mots) : le magazine
et le jeu se répondent. Les animaux se dessinent, se colorient, se comptent
et se placent, ce qui nourrit toutes les rubriques.

**Ce qu'on y ajoute** pour « Kuck gutt ! » et le dossier : quelques mots
simples du thème A1 « Nature et animaux », des couleurs (« Couleurs, formes et
matières ») et des prépositions, **vérifiés dans le dictionnaire**.

### 9.3 Les thèmes des numéros suivants (propositions)

| Numéro | Saison | Thème | D'où viennent les mots |
|---|---|---|---|
| 2 | Été 2027 (fête nationale) | « Iessen » (la nourriture) | paquet Iessen de la boîte |
| 3 | Automne 2027 (Journée européenne des langues) | « D'Schoul » | extension, paquet Schoul |
| 4 | Hiver 2027 (Noël, Adventskalenner) | « Wanter a Chrëschtdag » | listes A1 « Météo et saisons », mots du calendrier |
| 5 | Printemps 2028 | « D'Natur » | extension, paquet Natur |
| 6 | Été 2028 | « Doheem » | boîte Niveau A1, paquet Doheem |

---

## 10. Les contenus : sources, licences, interdits

### 10.1 Ce qu'on a le droit de prendre

| Quoi | Source dans le dépôt | Licence | Sur le magazine |
|---|---|---|---|
| **Mots, sens, genres, pluriels, formes** | LOD via `luxemburgish_identite.json`, les fiches du dictionnaire | **CC0** (ZLS) | oui, crédité « Lëtzebuerger Online Dictionnaire (LOD), Zenter fir d'Lëtzebuerger Sprooch » |
| **Phrases d'exemple du LOD** | `luxemburgish_exemples.json` (seulement celles du LOD) | **CC0** | oui |
| **Listes de vocabulaire A1, A2** | `Dictionnaires/niveaux/` | tirées du LOD | oui |
| **Les cartes du Wuertduell** | `cartes-imprimables/`, rendus de l'appli | visuels du projet (`LICENSE-VISUELS.md`) | oui, c'est notre propre jeu |
| **Les décors** | code des cartes, maquette gouache | visuels du projet | oui |
| **Les silhouettes** | `scripts/meubles_sources.json` | **CC0 ou domaine public**, vérifié | oui ; créditer l'auteur par politesse (C5) |
| **Polices** | Fredoka (OFL), Stardos Stencil (OFL), Roboto (Apache 2.0) | libres | oui, embarquées |

### 10.2 Ce qu'on n'a pas le droit de prendre

- **Aucune phrase du corpus RTL** (`luxemburgish_cloze.json` et tout ce qui
  vient des corpus RTL) : licence **CC BY-NC**, et le magazine pourrait un
  jour être vendu ou servir à une activité facturée. On s'en tient au LOD
  même pour un numéro gratuit, pour ne jamais avoir à le refaire.
- **Ni les raretés ni les grilles dérivées du dictionnaire de fréquences**
  (`luxemburgish_dict.json`) dans un document qui pourrait être vendu
  (skill `business-modele` § 8).
- **Rien du magazine observé** ni d'aucune marque : personnages, textes,
  logos, noms de rubriques, mise en page.
- **Aucune image trouvée sur Internet** sans licence CC0 vérifiée sur sa page
  d'origine.
- **Aucune mention du créole**, du kréyòl, de la Guadeloupe ni de Karukera
  (skill `textesPublics` § 2).
- **Aucun nom de personne réelle** sans son accord (sauf l'équipe dans
  l'ours, si elle le veut).

### 10.3 Les faits

- Chaque mot, chaque sens, chaque pluriel se **vérifie dans les données du
  dépôt** par un script, jamais de mémoire.
- Chaque fait sur un lieu se vérifie sur une **source officielle**.
- Chaque règle du Wuertduell se recopie de `docs/regle-du-jeu.html`, jamais
  de mémoire.
- Chaque fait sur l'appli se vérifie dans le code (skill `textesPublics`).

---

## 11. La fabrication

### 11.1 Où ranger les fichiers

Proposition (à confirmer avec le propriétaire, qui choisit aussi s'il veut
le magazine sur le site) :

```
magazine/
  README.md              ce qu'est le dossier, comment refaire un numéro
  commun/                styles communs (CSS), gabarits de rubriques, polices
  n01/
    contenu.json         tous les textes du numéro, par langue, et les choix
                         (mots, lieu, phrase cachée…) : la seule source
    index.html           le numéro, page par page, produit par le script
    sortie/              les PDF (maison, imprimeur, éco ; une par langue)
scripts/magazine/
  construire.py          lit contenu.json, génère les jeux, écrit index.html
  jeux/                  un module par jeu : kuck_gutt.py, message.py,
                         quiz.py, mots_meles.py, mots_croises.py
  verifier.py            les contrôles de la section 15
```

**Hors du dépôt** (dossiers ignorés par git, skill `asbl-administratif` § 8) :
les dessins reçus des enfants, les formulaires d'autorisation, toute donnée
personnelle.

### 11.2 La chaîne

Comme les supports (skill `supports-communication` § 4) :

1. **Les textes** s'écrivent dans `contenu.json`, en français d'abord pour
   l'aide, en luxembourgeois pour le reste. **Montrés en entier au
   propriétaire avant la mise en page.**
2. **Les jeux sont générés** par les scripts, avec une **graine fixe** :
   relancer donne exactement le même numéro.
3. **La page HTML** est produite par `construire.py` : une `section` par page
   A4, CSS d'impression (`@page { size: A4; margin: 0 }`), les polices
   embarquées.
4. **Le PDF** se fait avec Chromium sans interface, comme les supports :
   ```bash
   chromium --headless=new --disable-gpu --no-sandbox --no-pdf-header-footer \
     --virtual-time-budget=8000 --print-to-pdf=magazine/n01/sortie/n01-lb-fr.pdf \
     file://$PWD/magazine/n01/index.html
   ```
   (Dans un conteneur cloud, Chromium est à `/opt/pw-browsers/chromium` ou
   via Playwright.)
5. **Les versions** : maison (marges, sans fond perdu), imprimeur (fond
   perdu 3 mm, traits de coupe), éco encre ; puis l'aide en de, en, pt par
   une table de traduction, comme `docs/scripts/traduire_supports.py`.
6. **Les contrôles** de la section 15.

**Pièges connus de l'impression par Chromium** (skills `designer-cartes` et
`imprimeur`) : pas de transparence avant un dégradé (mélanger les couleurs
d'avance) ; un texte avec contour sort en Type 3 (le vectoriser) ; une
capture d'écran de la page n'est pas fiable pour la hauteur, vérifier sur le
PDF.

### 11.3 Les jeux générés : ce que chaque script garantit

| Jeu | Ce que le script fait | Ce qu'il vérifie |
|---|---|---|
| **Kuck gutt !** | place 8 à 12 silhouettes sur un décor, note leurs positions, écrit les 8 questions à partir de ces positions | chaque bonne réponse est unique ; les mauvais choix sont plausibles et faux ; l'élément « qui manque » n'est pas dans la scène ; celui « deux fois » y est deux fois exactement |
| **Message caché** | découpe l'image, choisit les fragments | toutes les lettres de la phrase sont dans les cases ; chaque fragment est reconnaissable (assez de détail) ; aucun fragment n'est ambigu (deux cases trop semblables) |
| **Quiz en arbre** | dessine l'arbre depuis une description en JSON | chaque chemin finit sur un portrait ; chaque portrait est atteint ; chemins de 6 questions au plus ; aucune flèche ne se croise de façon illisible |
| **Mots mêlés** | place les mots du thème dans une grille 10 × 10 | chaque mot n'apparaît qu'une fois ; pas de mot grossier formé par hasard (liste d'exclusion) ; lettres avec accents (ë, é) gardées |
| **Mots croisés** | croise 6 à 8 mots du thème | grille connexe ; chaque définition a sa vignette |

**Les solutions** sont produites par les mêmes scripts.

### 11.4 Les dessins à créer

C'est le gros du travail graphique du n° 1. À faire avec la skill
`direction-artistique` :

1. **Le décor de « Kuck gutt ! »** et du dossier : un lieu en théâtre de
   papier, en couleur, assez dégagé pour y poser 12 silhouettes lisibles.
2. **Le théâtre à découper** : les trois plans d'un lieu au trait, simplifiés,
   avec les traits de coupe et de pliage.
3. **Le chien au trait en 6 à 9 étapes** (« Zeechen en Hond »).
4. **Les vignettes** des réponses (silhouettes en petit, pastilles de
   couleur).
5. **Les pictogrammes du sommaire** (crayon, œil, ciseaux, pinceau) :
   pictogrammes CC0 (Pinhead, Temaki, Openclipart) ou dessinés simplement.

Règles du dessin des cartes à garder (skill `designer-cartes` § 2.6) : un
sujet lisible en silhouette ; un profil regarde à droite ; contraste
figure-fond franc.

---

## 12. Le juridique

À vérifier avec la skill `asbl-administratif` avant toute diffusion.

### 12.1 L'éditeur et les mentions

- **Éditeur : LuxKeyb asbl**, association sans but lucratif, RCS Luxembourg
  **F16068**, siège dans la commune de Rambrouch. L'adresse complète du siège
  est le domicile d'un administrateur : elle ne va pas dans le dépôt.
- **Directeur ou directrice de la publication** : à désigner par l'asbl.
- **Mentions légales d'une publication au Luxembourg** : à vérifier (loi sur
  la liberté d'expression dans les médias, et ce qu'elle exige d'une
  publication imprimée).
- **Dépôt légal** à la Bibliothèque nationale du Luxembourg et **ISSN** pour
  une publication périodique : à vérifier auprès de la BnL avant le premier
  tirage.
- **Crédits** : les données du LOD (ZLS, CC0), les silhouettes et leurs
  auteurs, les polices, les dessins, l'équipe.
- **Licence du magazine** : celle des visuels du projet
  (`LICENSE-VISUELS.md`) : usage scolaire et éducatif libre, **vente
  interdite** sans accord écrit. À écrire dans l'ours.

### 12.2 Les données personnelles

Règles de la skill `asbl-administratif` § 7 :
- **aucune photo d'enfant** sans autorisation écrite des parents ; par
  défaut, aucune photo d'enfant dans le magazine ;
- le magazine **ne collecte rien** : pas de formulaire en ligne pour les
  enfants ;
- tenir une page simple qui dit ce que l'asbl garde, pourquoi et combien de
  temps (autorité de contrôle : la CNPD).

### 12.3 Les dessins des enfants

- **Formulaire d'autorisation** signé par le représentant légal, à rédiger
  avec la skill `asbl-administratif` : autorisation de publier le dessin
  avec le prénom et l'âge, dans le magazine et sur le site, pour une durée
  donnée, avec le droit de retrait.
- **Pour un concours** dont le dessin devient une carte : **cession de droits
  écrite** en plus (impression et vente possibles de la carte).
- **Stockage** : originaux et formulaires dans `administratif/`, jamais dans
  le dépôt ; un dessin publié ne porte ni nom de famille, ni école, ni
  commune.

### 12.4 Si des cartes sont jointes (D6)

Une pochette de cartes donnée à des enfants avec le magazine est un **jouet** :
essais EN 71, marquage CE, mentions du fabricant, avertissements (skill
`conformite-jouet`). **Pas de cartes jointes tant que ce n'est pas fait.**

### 12.5 La publicité

**Décision du propriétaire, 2026-12-29** : le magazine peut vendre des espaces
publicitaires, qui financent le projet (`MODELE-ECONOMIQUE.md`, skill
`business-modele` § 7 bis). **L'appli reste sans publicité et gratuite.**

**Tant qu'aucun bon d'insertion n'est signé, rien ne change dans les
numéros** : pas de page de publicité, et les 16 pages restent pleines. Les
numéros parus (n° 1 de décembre 2026 compris) n'en ont pas, et ne sont pas
refaits.

Règles proposées, **à valider par le propriétaire avant toute vente** :
publicité signalée comme telle ; série enfants fermée tant que rien n'est
décidé, et jamais d'exhortation à acheter adressée à un enfant ; alcool, tabac,
jeux d'argent, crédit, partis politiques, contenus pour adultes et armes
refusés ; aucune influence sur le contenu ; aucune donnée transmise ; droit de
refuser ou de retirer. Le détail est dans `business-modele` § 7 bis.

Un partenaire (commune, bibliothèque, ministère) ne figure qu'avec son
**accord écrit**, et son logo seulement s'il le fournit et l'autorise. Un
partenaire n'est pas un annonceur : il ne paie pas d'insertion.

---

## 13. La diffusion et l'économie

### 13.1 Où le magazine circule

- **En animation** (skill `animations-communes`) : chaque enfant repart avec
  un exemplaire ; les pages servent d'activités en atelier (le théâtre à
  découper pendant 20 minutes calmes, « Kuck gutt ! » en jeu collectif).
- **Dans les bibliothèques, maisons relais, écoles** : en PDF à imprimer, ou
  quelques exemplaires imprimés laissés sur place.
- **Sur le site** (quand le propriétaire le demande) : une page qui présente
  chaque numéro et ses PDF.
- **Dans la newsletter** (skill `newsletter-substack`) : un lien vers le
  numéro, et éventuellement un « coin des enfants » avec un jeu et sa
  solution dans l'édition suivante (M12) ; la skill demande de ne mettre que
  « les vrais plus » : à proposer au propriétaire, pas à imposer.

### 13.2 L'argent

- **Gratuit pour le lecteur** (D5). Les exemplaires imprimés pour les animations
  sont un coût de l'animation, à compter dans son budget (skill `business-modele`).
- **Les espaces publicitaires** sont le revenu direct du magazine, depuis la
  décision du 2026-12-29 (§ 12.5) : *le lecteur ne paie rien, l'annonceur paie*.
  Aucun format, aucune audience mesurée, aucun tarif pour l'instant.
- **Pas de vente du magazine** tant que le propriétaire ne l'a pas décidé (TVA,
  facturation : skill `asbl-administratif`).
- **Subventions** : un magazine d'apprentissage du luxembourgeois pour les
  familles entre dans les sources de la skill `subventions` (vivre-ensemble,
  culture, langue). Un numéro réussi est une pièce forte d'un dossier.

### 13.3 Le cadeau, plus tard (M10)

**La pochette découverte du Wuertduell** : 3 cartes dans un sachet scellé,
**pas vendue**, offerte avec le magazine ou en animation. Elle porte un code
à scanner : on l'ouvre en vrai, puis on la déchire une deuxième fois dans
l'appli (la pochette au scan existe, `carnet/Dechirure.kt`). Le code à
scanner relie l'enfant à l'appli : à décider avec D1. À chiffrer (skills `imprimeur` et
`business-modele`) et à rendre conforme (§ 12.4) avant d'exister.

---

## 14. Le calendrier

Calé sur les saisons et sur le calendrier des animations (skill
`animations-communes` § 9).

| Quand | Quoi |
|---|---|
| Janvier 2027 | Décisions de la section 2 ; textes du n° 1 écrits et montrés |
| Février 2027 | Dessins (§ 11.4), mise en page, relecture du luxembourgeois |
| Mars 2027 | **N° 1 (printemps)**, pour Emaischen (29 mars 2027) et les animations de printemps |
| Juin 2027 | N° 2 (été), pour la fête nationale (22–23 juin 2027) |
| Septembre 2027 | N° 3 (automne), pour la Journée européenne des langues (26 septembre 2027) |
| Décembre 2027 | N° 4 (hiver), pour les marchés de Noël et l'Adventskalenner |

Les dates sont des propositions : le propriétaire les fixe.

---

## 15. Les contrôles avant de rendre

**Le contenu**
- [ ] Chaque mot luxembourgeois existe dans les données du dépôt, avec la
      bonne orthographe, le bon article, le bon pluriel (script).
- [ ] Aucune phrase du corpus RTL ; aucune donnée du dictionnaire de
      fréquences (script qui compare aux sources).
- [ ] Chaque jeu a sa solution, produite par son script, et la solution est
      juste (script).
- [ ] La règle du Wuertduell est conforme à `docs/regle-du-jeu.html`.
- [ ] La place de l'appli respecte l'option choisie en D1 (à l'option (1) :
      aucun texte ne s'adresse à un enfant pour lui faire installer ou
      ouvrir l'appli).
- [ ] Textes lb, de, pt signalés « À faire valider » tant que non relus.

**Le texte**
- [ ] Aucun tiret cadratin ni demi-cadratin (`grep` sur le HTML).
- [ ] Espaces insécables en français (dans « », avant ? ! : ;).
- [ ] Aucun jargon de fabrication.
- [ ] Les textes ont été montrés en entier au propriétaire avant la mise en
      page.

**L'objet**
- [ ] Le PDF a exactement le nombre de pages prévu, multiple de 4
      (`pdfinfo`).
- [ ] Toutes les polices sont embarquées (`pdffonts`), aucune en Type 3.
- [ ] Contraste du texte et de l'aide mesuré (`contraste.py`).
- [ ] Cases à remplir de 9 mm au moins ; texte des enfants de 12 pt au
      moins.
- [ ] Scène de « Kuck gutt ! » au recto, questions au verso ; théâtre au
      centre.
- [ ] Rien d'important dans les 10 mm du bord (version maison) ; fond perdu
      de 3 mm (version imprimeur).
- [ ] Vérification à l'œil de chaque page (`pdftoppm -r 60`), en version
      maison, éco et au moins une autre langue.
- [ ] Une page imprimée en vrai, si possible, pour juger les cases et les
      tailles.

**Le juridique**
- [ ] L'ours complet (§ 12.1), les crédits, la licence.
- [ ] Aucune photo d'enfant, aucune donnée personnelle.
- [ ] Rien d'une marque ni du magazine observé.
- [ ] `git status` : rien de `administratif/` ni de `prospection/`.

---

## 16. Ce qu'il ne faut pas faire

- **Ne rien publier** sur le site, ne rien pousser sur `main`, ne rien
  imprimer, ne rien envoyer à une commune ou à un imprimeur sans que le
  propriétaire le demande.
- **Ne pas reprendre** les personnages, textes, mises en page ou noms de
  rubriques du magazine observé, ni de personne d'autre.
- **Ne pas inventer** de mot, de règle du jeu, de fait sur un lieu ou sur
  l'appli.
- **Ne pas montrer l'appli aux enfants au-delà de l'option choisie en D1**,
  et jamais sans que la fiche du Play Store soit revue en même temps.
- **Ne pas joindre de cartes** avant la conformité jouet.
- **Ne pas lancer le courrier des lecteurs** avant le formulaire
  d'autorisation.
- **Ne pas ajouter de mascotte** sans décision (D11).
- **Ne pas faire une page de leçon** : chaque page est un jeu ou une
  activité.
- **Ne pas surcharger** : une page, une activité, une consigne.

---

## 17. Annexes : où trouver quoi dans le dépôt

### 17.1 Les notes de cette session

| Fichier | Ce qu'il contient |
|---|---|
| `IDEES-MAGAZINE.md` | le magazine observé page par page, et les 12 idées (jeux, cartes, diffusion) |
| `IDEES-CARTES.md` | les 13 idées tirées des trois cartes du sachet (fiche du mot, mot de base et formes, « Wousst Dir ? », « Opgepasst », crédit du décor…) |
| `IDEES-POCHETTE.md` | les idées du sachet (reflet, volume, son) ; utile pour la pochette découverte |
| `IDEES-A-EXPLORER.md` | la liste générale des idées du projet, qui renvoie aux trois fichiers |

### 17.2 Les skills à lire

| Skill | Pour |
|---|---|
| `textesPublics` | ton, interdits, typographie, cinq langues, « montrer avant d'appliquer » |
| `design-application` | couleurs du drapeau, contraste (`contraste.py`), typographie |
| `direction-artistique` | le théâtre de papier, la gouache, les lieux, les maquettes |
| `designer-cartes` | lire une carte, dessin des sujets, lisibilité (`controle_lisibilite.py`) |
| `supports-communication` | chaîne HTML vers PDF, versions éco, traductions générées, tampon, logo |
| `animations-communes` | ateliers par âge, calendrier, usage du magazine en animation |
| `asbl-administratif` | éditeur, mentions, données personnelles, rangement hors dépôt |
| `imprimeur` | tirage, papier, fond perdu, budget |
| `business-modele` | coûts, gratuité, licences qui interdisent des recettes |
| `conformite-jouet` | si des cartes sont jointes |
| `newsletter-substack` | relais du magazine dans la newsletter |
| `subventions` | financer le magazine |

### 17.3 Les données et les visuels

| Quoi | Où |
|---|---|
| Les cartes de la boîte (mots, paquets, natures, Force, coût, rareté, sens) | `cartes-imprimables/boite/liste.csv` ; extension et niveaux : `cartes-imprimables/extension/`, `niveau_a1/`, `niveau_a2/` |
| Les rectos des cartes à 300 dpi | `cartes-imprimables/*/rectos_52.pdf` ; le dos : `cartes-imprimables/verso/` |
| Identité des mots (articles, pluriels, flexions) | `android_keyboard/app/src/main/assets/luxemburgish_identite.json` |
| Phrases d'exemple | `android_keyboard/app/src/main/assets/luxemburgish_exemples.json` (LOD seulement) |
| Vocabulaire par thème A1 et A2 | `Dictionnaires/niveaux/classement_a1.md`, `classement_a2.md` |
| Composition des paquets | `Dictionnaires/cartes/selection.md`, `niveaux.md` |
| Méthode des mots croisés | `Dictionnaires/generate_crossword.py` (méthode seulement, pas ses données) |
| Règle du jeu | `docs/regle-du-jeu.html` ; ses figures : `docs/assets/regle/` (`scripts/illustrations_regle.py`) |
| Charte graphique | `docs/charte-graphique.html` |
| Captures des cartes | `docs/assets/cartes/*.webp` ; éventail : `docs/assets/cartes-eventail.png` |
| Logo | `docs/assets/logo/luxkeyb-icone.svg` |
| Polices des titres et tampon | `docs/assets/fredoka-embed.css`, `docs/assets/tampon-gratuit.css` |
| Lieux des décors | `android_keyboard/app/src/main/java/com/example/kreyolkeyboard/carnet/Paysages.kt` (`enum class Lieu`) ; maquette gouache dans `.claude/skills/direction-artistique/maquette/gouache/` |
| Silhouettes et leurs sources | `scripts/meubles_sources.json`, `scripts/meubles_domaine.py` |
| Supports imprimés existants (modèles de fabrication) | `docs/tract.html`, `docs/affiche.html`, `docs/triptyque.html`, `docs/scripts/traduire_supports.py` |
| Licences | `LICENSE-VISUELS.md`, `NOTICE.md` |
