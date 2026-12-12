# Idées à explorer

Sujets ouverts, mis de côté volontairement : ni abandonnés, ni engagés. Chaque
entrée garde ce qui a déjà été établi, pour qu'on reprenne sans refaire le
travail, et dit clairement ce qui reste à décider.

Ce fichier est à la racine, comme `ACCESSIBILITE.md`, `SWIPE-ESPACE.md` et
`VITESSE-FRAPPE.md` : `build-apk.yml` filtre sur `android_keyboard/`,
`Dictionnaires/` et `.github/`, donc une note modifiée ici ne déclenche pas un
build d'APK complet.

Quand un sujet est tranché, il quitte ce fichier : il devient du code, une
skill, ou une ligne de `CLAUDE.md`.

---

## Un serveur MCP Google Play en lecture seule

*Mis de côté le 2026-11-25.*

`google-play-mcp` (AgiMaulana, PyPI, MIT) expose la Play Console à un
assistant. Les outils de lecture (`list_tracks`, `get_track_info`,
`list_artifacts`, `get_testers`, Vitals) répondraient à la question qui bloque
l'automatisation : ce que dit réellement la fiche en ligne aujourd'hui.

Idée retenue à instruire : **deux comptes de service**, un en lecture seule
pour le MCP, un avec les droits de publication réservé au secret GitHub du
workflow. Et épingler une version du paquet plutôt que de laisser `uvx`
prendre la dernière, pour qu'un paquet qui se met à jour seul ne détienne pas
de droits sur la fiche.

Reste à faire avant de trancher : lire le code du paquet. L'état de
l'automatisation elle-même est tenu dans la section « État » de la skill
`publierPlayStore`, pas ici.

---

## Ce qu'on peut reprendre de Kyara

*Noté le 2026-12-12.*

Kyara (kyara.games) est un jeu web de collection de cartes de personnages
d'anime, projet de fans non officiel. Le site refuse les connexions depuis un
serveur : tout ce qui suit vient de captures, de PDF et de deux vidéos
envoyés par le propriétaire (accueil, ouverture d'un paquet, calendrier de
l'Avent, fiche et carte d'un personnage).

Kyara met en scène l'ouverture d'un paquet comme le carnet, et l'entoure
d'une économie de gacha. Le carnet fait déjà, et souvent mieux, ce qu'il y a
de bon dans cette mise en scène :

| Kyara | Carnet |
|---|---|
| Le dos s'allume avant une carte rare | `HaloRarete` dans `carnet/Booster.kt` |
| Écran « ÉPIQUE » avant la révélation | `annoncer(rarete)` dans `Booster.kt` |
| « Tout révéler », « Passer » | « Passer » offert dès la première carte |
| Carte inclinable sous le doigt | `carnet/Inclinaison.kt` |
| Silhouettes « ??? à trouver » | `carnet/EmplacementVide.kt` |
| Rareté en lettre dans une pastille (C, R, E) | Jauge de cinq étoiles, qui se comprend sans l'avoir apprise |

Neuf idées compatibles avec les règles déjà posées (pas de monnaie, pas de
série de jours, rien qui quitte l'appareil), de la moins chère à la plus
lourde.

### Dans l'appli

1. **La date et le jeu d'obtention, écrits en clair.** Kyara écrit au dos de
   la carte « Tu l'as depuis le 12 décembre 2026 ». Le carnet garde déjà les
   deux informations : `CarteMot.premiereFois` et `CarteMot.origine`
   (`carnet/CarnetModels.kt`). Elles se lisent aujourd'hui par le médaillon de
   provenance et la saison du décor (`Souvenir`), jamais par une phrase.
   Proposition : « Gagnée le 3 novembre dans Wuertplaz », sur la fiche de la
   carte plutôt que sur son recto, déjà chargé. Pas de stockage à ajouter.
   À décider : l'emplacement exact, et le libellé dans les cinq langues
   (skill `textesPublics`).

2. **Une bande de vignettes pendant l'ouverture de la pochette.** Chez Kyara,
   une bande de cinq cases se remplit en bas de l'écran à chaque carte
   retournée. `Booster.kt` n'a pas d'équivalent : on ne voit pas où on en est
   dans une grille de neuf mots, ni ce qu'on a déjà gagné. À vérifier avant
   de dessiner : la place sous la carte sur un petit écran (A21s) et en
   paysage sur tablette.

3. **Annoncer la série avant la carte qui la fait avancer.** Chez Kyara, un
   écran « Série : Kaiju No. 8 » précède une carte Épique. Le carnet fête la
   série complète (`Series.kt`) mais pas son approche. Proposition : une
   ligne « Les nombres · 17/18 » sur la carte qui fait avancer une série,
   dans le même geste qu'`annoncer`, sans écran de plus. À décider : seulement
   pour les deux ou trois dernières cartes d'une série, ou toujours.

4. **Une fiche de carte qui fait découvrir le mot.** C'est la meilleure idée
   de Kyara : obtenir la carte ouvre une fiche (identité, apparitions dans
   les œuvres, autres personnages du même univers en silhouettes). Pour un
   mot :
   - l'article, le pluriel, les traductions dans les quatre langues ;
   - les phrases d'exemple (`TranslationDictionary.exemplesTraduits`), à la
     place des « apparitions » ;
   - la famille du mot, ou sa série, en silhouettes « à trouver » avec leur
     palier, selon la règle « l'emplacement vide est un indice, jamais la
     réponse » (`GAMIFICATION-CARNET.md`) ;
   - à la place de leur courbe de prix, l'histoire de la carte dans les boîtes
     de Leitner.

   À décider : faut-il dire pourquoi une carte est rare ? Kyara affiche
   « 0,17 % / booster ». La fiche du Wierderbuch a retiré exprès le nombre
   d'occurrences (KDoc de `ouvrirFiche` dans `SettingsActivity.kt`). Une
   phrase sans chiffre (« Très rare : un des mots les moins fréquents ») ne
   reviendrait pas sur ce choix.

### Sur papier (Wuertduell)

5. **Le total sur le numéro imprimé : « n° 012/054 ».** Kyara imprime
   « #1052/6736 », et les cartes du commerce font de même. Aujourd'hui
   `ImpressionCarte.numero` donne « Wuertduell · n° 012 », sans total. Le
   total serait celui de l'édition (boîte ou extension), pas de toute la
   collection, qui grandit. Vérifier ensuite sur la planche de contrôle
   (`controle_lisibilite.py`) que le numéro ne prend pas le pas sur la Force
   ni sur le mot. À faire avant le prochain BAT si c'est retenu.

6. **Des éditions courtes par thème, avec leur liste visible.** Chaque paquet
   Kyara puise dans un seul univers, et un bouton montre tous ses personnages
   avant l'ouverture. Cela rejoint les éditions d'environ 54 cartes proposées
   dans la skill `business-modele` (§ 5), encore à valider, et qui changent le
   plan de la skill `imprimeur` (§ 7). La liste serait imprimée, ou atteinte
   par un QR vers la série dans le carnet.

7. **Un emblème unique par édition.** Chaque paquet Kyara se reconnaît à un
   seul grand signe (un kanji). Les étuis ont déjà une couleur par produit
   (`scripts/emballage.py`) : un seul pictogramme en grand sur la pochette et
   au fronton du présentoir suffirait à reconnaître l'édition de loin.

8. **Une garantie par boîte de paquets, si les paquets de 6 se font.** Kyara
   garantit une Mythique en 250 paquets au plus, un compteur par joueur
   impossible sur papier. L'équivalent honnête : « chaque boîte de
   24 paquets contient au moins 4 très rares ». Cela demande un tirage
   assemblé, donc l'offset déjà prévu pour les paquets. Point de
   comparaison : ce plafond de 250 est du même ordre que la médiane de
   ~250 pochettes pour compléter les 248 cartes (~500 €), montant jugé « pas
   acceptable » dans `business-modele`. La garantie rassure, elle ne remplace
   pas la boîte ou le coffret comme chemin pour tout avoir.

### Pour Noël 2027

9. **Un Adventskalenner.** Le calendrier de Kyara compte 31 cases ;
   chacune ne s'ouvre que le jour même, une case manquée est barrée pour de
   bon, et il faut un compte pour ouvrir. C'est une série de jours déguisée,
   exclue par `REVISION-CARNET.md` (§ 8). Ce qui se garde :
   - **dans l'appli**, 24 mots de saison (Schnéi, Stär, Kleeschen le 6,
     Wantermaart, Chrëschtdag le 24…), une case par jour qui s'ouvre à partir
     de son jour et **reste ouvrable** ensuite, sans compte ni notification ;
     une petite série de 24 emplacements, fêtée comme les autres ;
   - **sur papier**, un calendrier de 24 cartes pour les familles, les écoles
     et les maisons relais (un mot par jour en classe) ;
   - le décor des cases : un objet suspendu propre au Luxembourg (étoile de
     paille, boule de sapin), comme leurs amulettes japonaises, dans la ligne
     de la skill `direction-artistique` ;
   - quatre états lisibles sans texte (ouverte, du jour, à venir, et passée
     mais encore ouvrable), sans état « perdue ».

   Les 24 mots passent par `MotsEcartes`, qui garde les fêtes civiles
   (Chrëschtdag, Kleeschen) et écarte les mots religieux (Engel, Kierch).
   Calendrier : la liste des mots et le décor en septembre 2027 ; pour le
   papier, le devis et les essais EN 71 (skill `conformite-jouet`) avant.

### Ce qu'on ne reprend pas

La monnaie (chakra, ◆) et le marché aux enchères ; les ouvertures ×5 et ×10 ;
les compteurs de garantie par joueur ; les cases perdues et la connexion
obligatoire ; le fil des tirages des autres joueurs, le compteur « joueurs
qui l'ont » et le classement, qui demandent un serveur. Ni le geste de
déchirer la pochette avant chaque ouverture : `Booster.kt` dit que « le
retournement est la récompense, il n'a pas à se mériter une deuxième fois ».
Il pourrait au plus servir au scan d'une vraie pochette du Wuertduell, où il
reproduit le geste réel. Enfin, les personnages de Kyara appartiennent à
leurs ayants droit ; les silhouettes du carnet restent dans le domaine public
(CC0).

Les trois priorités, si on n'en garde que trois : **1** (la date et le jeu
d'obtention), **4** (la fiche du mot) et **6** (les éditions courtes).

---

## Tranché

- **Renommer l'application** : fait le 2026-11-25 par une autre session, sous
  la forme **« De Lëtzebuerger Clavier »**, livrée dans la 41.1.8.
  `Lëtzebuerger` est la forme attributive invariable, ce qui évite la question
  de la déclinaison que posait « Lëtzebuergesch » : pas de `-e` à accorder.
  L'ancien nom ne subsiste dans aucun des cinq `strings.xml`, chaînes
  d'activation comprises.
