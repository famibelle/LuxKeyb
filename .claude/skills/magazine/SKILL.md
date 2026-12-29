---
name: magazine
description: Créer, modifier ou publier un numéro de Wuertschatz, le magazine mensuel gratuit pour apprendre le luxembourgeois (16 pages A4 en français, PDF et EPUB), dans ses quatre séries, enfants, adultes A1, A2 et B1. Du thème à la mise en ligne, avec les commandes qui préparent un numéro, cherchent les phrases du LOD et les cartes rares, fabriquent et contrôlent. À utiliser dès que Medhi parle de magazine, de Wuertschatz, d'un nouveau numéro, du numéro du mois, d'une page ou d'une rubrique du magazine, de la couverture, de la carte du numéro, de la page d'écoute, ou de la rubrique « Vos magazines » du site.
---

# Wuertschatz, le magazine

Quatre séries mensuelles, gratuites, de 16 pages A4 : `n01` (enfants), `a1-n01`, `a2-n01`, `b1-n01` (adultes). Un numéro est un dossier `magazine/<numéro>/` dont `construire.py` écrit toutes les pages. Le n° 1 de chaque série est le modèle : l'ouvrir et regarder son PDF avant d'écrire.

Cette skill l'emporte sur `MAGAZINE-CAHIER-DES-CHARGES.md`, écrit avant le premier numéro. Lire aussi `textesPublics` (ton, interdits, typographie) avant d'écrire, et `direction-artistique` avant de dessiner.

## 1. « Fais-moi un numéro » : la marche à suivre

Medhi veut des numéros faits vite. Ne poser qu'une question, et seulement si la réponse manque : **la série et le thème**. S'il n'a pas de thème, prendre celui que le numéro précédent annonce en page 16 (« Le mois prochain ») : `grep -o "Le mois prochain.\{0,80\}" magazine/*/index.html`. Pour le n° 3 des enfants : « Am Gaart ». Pour les n° 2 : « Am Restaurant » (A1), « Beim Dokter » (A2) ; le B1 n'a rien annoncé. S'il en veut un autre, le lui signaler : l'annonce est parue. Chaque numéro annonce à son tour le suivant.

1. **Préparer** : `python3 magazine/nouveau.py a1 "Le marché d'hiver"` (séries `enfants`, `a1`, `a2`, `b1`). Le dossier créé contient encore les textes de l'ancien numéro.
2. **Chercher la matière** avec `magazine/chercher.py` (§ 3), avant d'écrire une seule phrase luxembourgeoise.
3. **Écrire le chemin de fer** : 16 lignes, une par page. Garder les rubriques de la série (§ 2), changer le contenu, et varier au moins un jeu.
4. **Choisir la carte et son lieu** (§ 4).
5. **Réécrire `construire.py`** page par page, puis `python3 magazine/fabriquer.py a1-n02`. Le script refuse le numéro tant qu'une page ressemble à celle du numéro précédent.
6. **Regarder les quatre planches** dont il donne le chemin, en entier. Un contrôle réussi ne dit pas que la page est belle.
7. **Montrer** le PDF à Medhi, avec ce qui est à relire (traductions faites par nous, phrases hors LOD, faits non lus à la source).
8. **Publier seulement après son accord** (§ 7).

Pour une page nouvelle ou un changement de style, montrer une seule page en maquette avant de la décliner dans les autres séries.

## 2. Ce que contient un numéro

| Page | A1 | A2 | B1 |
|---|---|---|---|
| 1 | Couverture | Couverture | Couverture |
| 2 | Édito, sommaire, mentions légales | idem | idem |
| 3 à 5 | Premiers mots, une scène en six répliques | Une invitation, une scène | Feuilleton, pour ou contre, répondre |
| 6 | **La règle du numéro** | **La règle du numéro** | **La règle du numéro** |
| 7 à 13 | Verbes, compter, l'heure, **grande image** (9 et 10), lecture | Passé, comparer, météo, **jeu de l'oie** (9 et 10), lecture | Relier, demander, lecture, écoute, écrire |
| 14 | Jeux et solutions | Jeux et solutions | Mots croisés et solutions |
| 15 | **La carte du numéro et son lieu** | idem | idem |
| 16 | **Notre application**, le défi du mois | idem | idem |

Enfants : la carte est page 6, l'application page 16, et chaque double page est un jeu qu'on fait seul avec un crayon. La liste exacte est la variable `SOM` de chaque `construire.py`, à tenir à jour avec les titres.

- **La règle du numéro** : une seule règle, avec un moyen de la retenir. Exemple validé par Medhi : page 6 du A1, les lettres groupées en voyelles et consonnes, puis réunies dans la formule UNITED ZOHA. Montrer le groupe **et** la formule : l'un explique l'autre.
- **Tout exercice a sa solution**, page 14 ou au bas de la page.
- **Adultes : vouvoiement. Enfants : tutoiement.**

## 3. Le luxembourgeois : prendre les phrases du LOD

C'est l'idée de Medhi, et la meilleure protection contre les fautes : une phrase du dictionnaire officiel est sûre.

```bash
python3 magazine/chercher.py phrases Schnéi Wanter   # phrases du LOD, avec leur traduction officielle quand elle existe
python3 magazine/chercher.py sons BUS1               # phrases d'un article du LOD et adresse de leur voix
```

- **Obligatoire pour tout, dans toutes les séries** (décision de Medhi du 25 décembre 2026), au mot près : bulles, lecture, exercices, défi de l'application. Le garde-fou à la fin de `a1-hs2027/construire.py` arrête la fabrication sinon : le reprendre dans chaque nouveau numéro. On n'ajoute que la majuscule et le point ; `ph()`, `mot()` et `bout()` arrêtent la fabrication sinon.
- **Une histoire se compose avec des phrases du LOD** : chercher large, puis bâtir la scène autour de ce qui existe. On ne change ni un nom ni un mot. Les n° 1 parus gardent leurs phrases inventées, listées dans `A-RELIRE.md`.
- **Jamais** une phrase du corpus RTL (`luxemburgish_cloze.json`), dont la licence interdit cet usage.
- Pas d'espace avant « ? » et « ! » en luxembourgeois. `article()` choisit `de` ou `den` ; la règle du *n* vaut aussi pour les verbes.
- Seule la voix féminine du LOD est sous CC0. Les sons d'un numéro vont dans `sons/<id>.m4a`, et `construire.py` écrit `ecoute.html`. Son sous-titre porte le thème du numéro, à changer à la main.

## 3 bis. « À ne pas manquer », le mois commune par commune

1. `python3 magazine/evenements.py AAAA-MM`, trois à cinq semaines avant le mois : plus tôt, beaucoup de communes n'ont rien publié. Il relève visitluxembourg.com et sitraka.lu (15 s) et range chaque date dans l'une des 100 communes.
2. Écrire `magazine/evenements/choix-AAAA-MM.json`, `{commune: [[jour, texte court]]}` : fêtes de village, marchés, spectacles, marches. Une à quatre dates par commune, en trois ou quatre mots : la case est petite. Le jour 0 sert à ce qui dure tout le mois, nommé sous la grille. Une fête commune à tout le pays (Buergbrennen) se passe en `groupe` : comptée dans sa case, ses communes sous la grille. Écarter les cours hebdomadaires, les salons d'affaires, ce qui est reporté ; chez les enfants, ce qui n'est pas pour eux.
3. `manquer.page()` fait la page, et s'arrête si une date n'est pas dans le relevé. Garder les deux encadrés : une phrase du LOD sur la fête du mois, et « Votre commune manque ? » avec la date du relevé et les deux sources (sitraka.lu est sous CC BY : la citer est obligatoire).
4. Refaire le relevé juste avant la mise en ligne, puis `--garder` pour n'enregistrer que ce qui est imprimé.

Medhi l'a validée le 27 décembre 2026 pour **tous les numéros mensuels** : en A1, A2 et B1 elle prend la place d'une page d'exercices (toujours 16 pages) ; chez les enfants, une version plus simple, avec les seules sorties pour eux. La ligne se met au sommaire.

Ne jamais compléter une commune de mémoire. L'agenda le plus complet serait l'API d'echo.lu, qui demande une clé.

## 4. La carte du numéro et son lieu

Une carte **rare ou très rare**, qu'on peut vraiment gagner en jouant, dans un **lieu différent** pour chaque série du mois, et différent des numéros précédents.

1. `python3 magazine/chercher.py cartes` : les noms rares présents dans une grille. La ligne se colle telle quelle dans `construire.py`, qui la revérifie. Écarter les mots tristes, vulgaires ou obscurs.
2. `bash magazine/cartes.sh /dossier Mot:WUERTPLAZ,Autre:KRAIZWUERT` : dessine la carte avec le code de l'application et dit sa rareté et son lieu. Plusieurs minutes : le lancer en arrière-plan, avec plusieurs candidats d'un coup. L'image va dans `cartes/<mot>.webp`, en 600 × 880.
3. La page consacre la moitié de sa place au lieu : paysage en grand, `carte_lue()` et `legende()` pour lire la carte, l'histoire en deux ou trois petits paragraphes, `reperes_lieu()` pour trois dates ou chiffres, « À voir sur place », une phrase à retenir, `flashcode()`.
4. **Chaque fait a sa source** dans `magazine/LIEUX.md`, source officielle de préférence (luxembourg.public.lu, gouvernement.lu, unesco.org, la commune, le musée). Une source seulement lue dans un résultat de recherche se marque *(extrait)*. Si deux sources se contredisent, ne pas imprimer le chiffre.
5. Écrire « un vrai lieu du Luxembourg », pas « emblématique ». Chez les enfants, pas d'épisode de guerre ni de prison.

**Le Flashcode** ajoute la carte au carnet de l'application. Son jeton vient du numéro et du mot : **ne jamais le changer après parution**. Aucun code signé (`LUXKEYB:P:1:`) ni carte réservée (Fierkelsmaart, boîtes) dans un magazine.

## 5. Le dessin

C'est un magazine, pas une planche de cartes : on reprend l'univers des cartes (papier découpé, paysages, couleurs, tranche de kraft), jamais leur cadre autour d'une page.

- **Couverture** (`couverture()`) : un grand sujet en papier découpé, posé dans un paysage des cartes, trois accroches au plus. C'est la page la plus soignée. L'intérieur reprend sa palette (`PALETTES`) et ses feuilles de papier (`ouverture()`).
- **Objets et bêtes** : `decoupe()`, silhouettes du domaine public. **Jamais d'yeux** sur les animaux. Rien ne flotte : une ombre au sol, une taille cohérente.
- **Personnages** (`personnages.py`, `pp()`) : Léa, Tom, le vendeur, la dame. Des bras assez longs, jamais de bonshommes bâtons. Garder leurs traits d'un numéro à l'autre, et le petit collier du vendeur, qui doit rester discret.
- **Bulles** : toujours `bulle()` (ou `pan()` pour une case), jamais une simple boîte de texte. La bulle est près de la personne qui parle, et sa pointe s'arrête à côté de sa bouche sans toucher le visage. On lit les répliques de haut en bas.
- **Paysages** : `magazine/decors/`. S'il en manque un, `DecorsMagazineTest.kt` explique comment le tirer de l'application.
- **Lisible imprimé** : jamais sous 7,5 pt, contraste d'au moins 4,5:1, et aucune information portée par la couleur seule (une photocopie doit suffire).
- Pas de tiret long ou demi-long : la fabrication s'arrête s'il y en a un.

## 6. La page de l'application et les mentions

- `promo()` : le même modèle à chaque numéro, avec un défi tiré du thème. Le nombre de touches **se mesure**, il ne s'invente pas :

  ```bash
  node magazine/clavier.js "Phrase du défi!" "Début déjà" "lettres" /tmp/clavier.png
  ```

  La commande donne le nombre de touches et photographie le clavier, à convertir en `appli/clavier.webp`. Le texte affiché dans le téléphone doit être celui de l'écran photographié.
- Dire que la dictée envoie la voix à l'Université du Luxembourg, et que le reste ne quitte pas le téléphone. L'application se nomme « De Lëtzebuerger Clavier », pour Android.
- `mentions()` est commun aux quatre séries : LuxKeyb asbl, RCS F16068, siège à Rambrouch. **Jamais l'adresse complète du siège.** Citer les sources et les licences du numéro.

## 7. Fabriquer, contrôler, publier

```bash
pip install segno opencv-python-headless pillow      # une fois par machine
python3 magazine/fabriquer.py a1-n02                 # fabrique et contrôle ; plusieurs numéros à la fois possibles
python3 magazine/fabriquer.py --site a1-n02          # la même chose, puis copie dans docs/magazine/ si tout passe
```

Le script contrôle les débordements, l'EPUB, la lecture des codes, le Flashcode d'un numéro déjà paru et les pages changées par rapport au site. Pour quatre numéros, compter une bonne minute. Le titre et la description de l'EPUB viennent de `numero.json`.

**Il ne contrôle pas** : le sens et l'orthographe des phrases inventées, les faits, la beauté des pages, les solutions des jeux. Les refaire soi-même, en particulier chaque exercice contre sa solution.

**Mettre un nouveau numéro en ligne**, après l'accord de Medhi :

1. `fabriquer.py --site`, qui copie aussi la couverture si elle a changé, puis appelle `feuilleter.py` (les seize pages en images dans `docs/magazine/pages/<numéro>/NN.webp` (A4 à 250 ppp, 3 à 5 Mo par numéro) et `partager.py` (la liste `NUMEROS` de `docs/feuilleter.html`, et la page de partage `docs/feuilleter/<numéro>.html`, voir plus bas). Rien à écrire à la main dans ces pages, mais récrire d'abord la clé `site` de `numero.json` : `nouveau.py` y laisse les textes du numéro précédent. L'option `--tel` ajoute `docs/magazine/tel/` (les blocs refaits à la largeur d'un téléphone, voir `telephone.js`), que le site ne lit pas encore. À la main, `carte-<mot>.webp`, et pour le B1 `ecoute.html` renommé `ecoute-b1-nNN.html` avec ses `sons/`.
2. `docs/magazine.html`, par `python3 magazine/publier.py <numéro>` : « Feuilleter » est le bouton principal, « Imprimer le PDF » et « Télécharger l'EPUB » viennent après. La fiche du numéro (section `#enfants`, `#a1`, `#a2` ou `#b1`), « Les cartes du numéro », et un lien vers le numéro précédent, qui reste en ligne à la même adresse.
3. L'accueil : modifier **seulement** `docs/index.html`, dont la rubrique montre quatre couvertures, la dernière parue de chaque série (enfants, A1, A2, B1), puis lancer `python3 docs/scripts/generer_accueils.py`, qui écrit `en.html`, `de.html` et `pt.html` avec la mention « FR ». Ne pas toucher ces trois pages à la main : le script les écrase. Un libellé nouveau s'ajoute d'abord à ses tables. Puis la date dans `docs/sitemap.xml`.
4. Ouvrir ces pages dans Chromium, large et en 390 px : ni débordement, ni image cassée, ni lien mort. Vérifier `python3 magazine/partager.py --verifier`. Dans `feuilleter/<numéro>.html`, essayer les deux boutons, le glissé du doigt, l'agrandissement et le retour.
5. Pousser la branche, puis `main` si Medhi a dit oui, et attendre que le déploiement GitHub soit réussi. Si `main` a avancé, le fusionner dans la branche d'abord, sans jamais forcer.

Corriger un numéro déjà paru : mêmes commandes, mêmes adresses. `fabriquer.py` doit annoncer comme différentes les seules pages voulues.

**La page à feuilleter**, `docs/feuilleter.html`, est faite pour quelqu'un de peu à l'aise avec un téléphone : un lien, et la couverture s'affiche. La garder simple : deux boutons qui disent où ils mènent, un toucher pour agrandir, un bouton pour revenir. Ni menu, ni compte, ni réglage, ni bouton de partage. En paysage à partir de 900 px, deux pages côte à côte.

**L'aperçu d'un lien partagé** (WhatsApp, iMessage, Facebook) : ce qui suit un « # » n'est jamais envoyé au serveur, donc chaque numéro a sa petite page, `docs/feuilleter/a1-n03.html`, avec son titre, son résumé (`site.resume`, sinon `description`) et sa couverture en JPEG (moins de 600 Ko). Elle envoie aussitôt au lecteur, qui remet cette adresse dans la barre du navigateur.

- Partager `feuilleter/a1-n03.html`, ou `feuilleter/a1-n03.html#5` pour la page 5. Les anciens liens, `feuilleter.html#a1-n03` et `feuilleter.html#a1-n03-5`, marchent toujours, sans le bon aperçu. Ces liens s'envoient : ne jamais changer ces formes, ni effacer une page.
- `python3 magazine/partager.py` écrit ces pages, `--verifier` échoue si elles ne sont plus à jour. À relancer après toute retouche de `numero.json` ou d'une couverture ; `fabriquer.py --site` et `publier.py` le font.
- Dans `docs/feuilleter.html`, toute adresse d'image ou de lien part de `BASE` : la barre du navigateur est dans `feuilleter/`, un chemin relatif y casserait.

## 8. Ce que Medhi a déjà tranché

| Il a demandé | Donc |
|---|---|
| Des pages qui ne ressemblent pas à des cartes | L'univers des cartes, dans une mise en page de magazine |
| Pas d'yeux sur les animaux | Silhouettes pleines |
| Des personnages moins « bâtons », aux bras plus longs | Garder ceux de `personnages.py` |
| Des bulles clairement attribuées aux personnages | Bulle blanche au trait noir, pointe vers la bouche |
| Un collier discret | Ne pas le grossir |
| Trois lieux différents, avec des cartes rares | Un lieu par série, chaque mois |
| Raconter l'histoire du lieu | La moitié de la page de la carte |
| Un Flashcode pour recevoir la carte | Un par numéro, jamais modifié |
| Un magazine mensuel, dans toutes les séries | « Mensuel » sur la couverture |
| Le mois sur chaque magazine | « N° 2 · Janvier 2027 · Mensuel · Gratuit » en haut de la couverture ; hors-série : « Hors-série · Janvier 2027 · Gratuit ». Les n° 1 sont de décembre 2026 |
| Uniquement des phrases issues de lod.lu | Aucune phrase luxembourgeoise inventée, au mot près |
| Les voyelles et consonnes avec UNITED ZOHA | Expliquer, puis donner la formule |
| Chaque mois, le calendrier des événements de chaque commune, rubrique « À ne pas manquer » | En **vue calendaire** : la grille du mois, pas une liste par commune. Une page par numéro mensuel, par `manquer.page('AAAA-MM', …)` : voir ci-dessous |
| Un petit article sur la Fierkelsmaart de Rambrouch en avril | Texte prêt dans `magazine/AVRIL-2027.md`, à placer dans les quatre numéros d'avril 2027 |
| « Tu peux aller jusqu'au numéro de juin » (27 décembre 2026) | Numéros de février à juin 2027, les quatre séries : écrire et mettre en ligne sans redemander. Après juin, demander de nouveau |
| Feuilleter le magazine en ligne (27 décembre 2026) | « Feuilleter » en premier sur chaque fiche, sans téléchargement |
| Uniquement des phrases du LOD | Dans les quatre séries, enfants compris, au mot près |
| Plus de cartes à découper chez les adultes (27/12/2026), sur le modèle de Klavyé Kréyòl | `jeux.py` : `grande()` pour l'A1 (une scène par numéro, douze mots à trouver, réponses au dos), `oie()` pour l'A2 (24 cases, les six défis reprennent les messages de la page 3) |
| Financer le projet par des espaces publicitaires dans les magazines (29/12/2026) | **Rien ne change dans un numéro tant qu'un bon d'insertion n'est pas signé** : aucune page de publicité, les 16 pages restent pleines. Formats, séries ouvertes et règles : `business-modele` § 7 bis et `MAGAZINE-CAHIER-DES-CHARGES.md` § 12.5. Ne jamais prendre la place d'un jeu pour une annonce sans le dire à Medhi |

Une nouvelle décision de Medhi s'ajoute à ce tableau, le jour même.

## 9. Où est quoi

| Fichier de `magazine/` | Rôle |
|---|---|
| `commun.py` | Carte du numéro, Flashcode, légendes, mentions légales |
| `adultes.py` | Données du LOD, grille, styles des adultes, mots croisés, `promo()`, `ecrire()` |
| `manger.py`, `fete.py` | Aliments, vaisselle, neige et feux d'artifice en papier découpé |
| `une.py`, `personnages.py`, `orfevrerie.py` | Couverture et papier découpé, personnages, ornements |
| `jeux.py` | Pages 9 et 10 des adultes : grande image et jeu de l'oie |
| `nouveau.py`, `chercher.py`, `fabriquer.py` | Préparer, trouver la matière, fabriquer et contrôler |
| `cartes.sh`, `clavier.js` | Dessiner une carte, mesurer le défi de l'application |
| `pdf.js`, `epub.js`, `pages.js` | Appelés par `fabriquer.py` |
| `feuilleter.py` | Les pages en images que lit `docs/feuilleter.html` |
| `partager.py` | La liste des numéros du lecteur, et une page par numéro pour l'aperçu des liens partagés |
| `telephone.js` | La même page refaite à la largeur d'un téléphone, bloc par bloc |
| `A-RELIRE.md`, `LIEUX.md` | Phrases à relire, sources des lieux |
