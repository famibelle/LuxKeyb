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

1. **La date et le jeu d'obtention, écrits en clair.** *Faite le
   2026-12-12 sur la branche `claude/busy-darwin-5em3rc`, pas encore
   publiée : la phrase s'affiche sous la carte ouverte
   (`CarteCarnet.provenance`, `LecteurCartes`). Textes lb, de et pt à
   relire.* Kyara écrit au dos de
   la carte « Tu l'as depuis le 12 décembre 2026 ». Le carnet garde déjà les
   deux informations : `CarteMot.premiereFois` et `CarteMot.origine`
   (`carnet/CarnetModels.kt`). Elles se lisent aujourd'hui par le médaillon de
   provenance et la saison du décor (`Souvenir`), jamais par une phrase.
   Proposition : « Gagnée le 3 novembre dans Wuertplaz », sur la fiche de la
   carte plutôt que sur son recto, déjà chargé. Pas de stockage à ajouter.
   À décider : l'emplacement exact, et le libellé dans les cinq langues
   (skill `textesPublics`).

2. ✅ *Fait en 43.0.0* (`Booster`, la bande des cartes du paquet sous la scène). **Une bande de vignettes pendant l'ouverture de la pochette.** Chez Kyara,
   une bande de cinq cases se remplit en bas de l'écran à chaque carte
   retournée. `Booster.kt` n'a pas d'équivalent : on ne voit pas où on en est
   dans une grille de neuf mots, ni ce qu'on a déjà gagné. À vérifier avant
   de dessiner : la place sous la carte sur un petit écran (A21s) et en
   paysage sur tablette.

3. ✅ *Fait en 43.0.0* (`Booster`, ligne « 📚 » de la série que la carte fait avancer). **Annoncer la série avant la carte qui la fait avancer.** Chez Kyara, un
   écran « Série : Kaiju No. 8 » précède une carte Épique. Le carnet fête la
   série complète (`Series.kt`) mais pas son approche. Proposition : une
   ligne « Les nombres · 17/18 » sur la carte qui fait avancer une série,
   dans le même geste qu'`annoncer`, sans écran de plus. À décider : seulement
   pour les deux ou trois dernières cartes d'une série, ou toujours.

4. ✅ *Fait en 43.0.0* (`FicheDuMot`, `FicheComplete`, idées 15 à 31). **Une fiche de carte qui fait découvrir le mot.** C'est la meilleure idée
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

5. ✅ *Fait le 2026-12-12* (`ImpressionCarte.numeroEdition`, tag `43.5.0`) : « Wuertduell · n° 027/052 », le numéro de la carte dans sa boîte sur les 52 cartes à jouer de la boîte (les 2 cartes de règle ne sont pas numérotées). Le médaillon dit la boîte, donc deux « 027/052 » ne se confondent pas. La liste des cartes, le BAT et le dessous de la boîte disent les mêmes numéros ; le nom des fichiers des rectos garde le rang dans toute la collection. Planche : `05_numero_imprime.png`, le numéro reste sous la Force et le mot. À revoir sur un vrai BAT.
   **Le total sur le numéro imprimé : « n° 012/054 ».** Kyara imprime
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

7. ✅ *Fait le 2026-12-12* (`emballage.sceau`, champ `edition` de `PRODUITS`, tag `43.7.0`) : un fanion pour la boîte de départ, un « + » pour l'extension, « A1 » et « A2 » pour les niveaux, en blanc sur l'émail de la couleur de la boîte, dans un médaillon d'or à double filet qui le distingue des médaillons des paquets. Il est scellé au bout du bandeau de la face, aux deux bouts du dos de l'étui (la boîte se reconnaît couchée dans un sens ou dans l'autre), sur la lèvre du présentoir (qui cache le bas des étuis) et dans la légende du fronton. La forme double la couleur : le rouge du départ et le vert de l'extension se confondaient pour un daltonien. Pas de pochette en papier pour l'instant (les paquets de 6 ne sont pas décidés), et les visuels de la boutique du site ne sont pas refaits. À juger sur le BAT.
   **Un emblème unique par édition.** Chaque paquet Kyara se reconnaît à un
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

9. ◐ *Fait dans l'appli, pas sur papier* (voir la fin du point). **Un Adventskalenner.** Le calendrier de Kyara compte 31 cases ;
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

   *Fait dans l'appli le 2026-12-12* (`carnet/AdventsKalenner.kt`) : 24 mots
   vérifiés par `AdventsKalennerTest` (glosés en français, aucun écarté ;
   Engel, Krëppchen et Hellegowend remplacés par Schnéimännchen,
   Schlittschong et Kakao). Restent le décor des cases et le papier.

### Décidé : incliner la carte avec le doigt

*Retenu par le propriétaire le 2026-12-12, à mettre en place.*

**Ce que fait Kyara.** Sur la fiche d'un personnage, la carte pivote sous
le doigt, jusqu'à 10 à 15° environ, avec une perspective marquée : elle se
déforme en trapèze. Le halo de rareté glisse à l'opposé de l'inclinaison,
comme une ombre colorée, et le liseré s'éclaircit du côté de la lumière.
Quand on lâche, la carte revient à plat.

**Ce que fait le carnet aujourd'hui.** La carte ouverte suit l'inclinaison
du **téléphone** (`Inclinaison.kt`, `AMPLITUDE` = 20°, capteur de
pesanteur, contre-pivot). Le doigt ne fait que deux choses
(`CadreOrne.kt`, classe `Carton`) :
- il prend la lumière : tant que le pouce est posé, c'est lui qui dit où
  tombe le reflet ;
- l'appui enfonce la carte du côté pressé, puis elle remonte en dépassant
  légèrement son aplomb.

**C'est un changement de règle.** La KDoc de `Carton` (« Deux roulis, et
pourquoi ils ne peuvent pas n'en faire qu'un ») dit l'inverse : « Le doigt
n'a le droit d'écrire que dans le premier [roulis] : un pouce posé au bord
droit déplace un reflet, il ne fait pas pivoter la carte de quarante
degrés. » Le propriétaire revient sur ce choix : le doigt écrira aussi
dans l'orientation du carton. Cette KDoc sera réécrite avec le code.

**Le vrai problème : les gestes déjà pris.** Chez Kyara, la fiche ne fait
rien d'autre. Dans le carnet, glisser sur la carte ouverte sert déjà :
`VoileGlissable` retient tous les gestes dès l'appui, un glissé de côté
passe à la carte voisine, un glissé vers le haut ou le bas la repose. La
pochette de fin de partie passe aussi d'une carte à l'autre d'un glissé.
L'inclinaison au doigt doit cohabiter avec ces gestes, sans qu'on
change de carte en voulant l'incliner.

Proposition : **appuyer et maintenir, puis glisser**. L'appui enfonce déjà
la carte ; s'il dure environ un quart de seconde sans bouger, la carte est
« en main » et le glissé l'incline au lieu de la chasser. Un glissé franc,
sans pause, feuillette ou repose comme aujourd'hui. Les autres manières
envisagées sont moins bonnes :
- incliner dès qu'on glisse sur la carte et ne feuilleter que depuis ses
  bords, mais la carte occupe presque tout l'écran d'un téléphone ;
- départager à la vitesse (lent = incliner, rapide = feuilleter) : le
  résultat dépend de la main, et un enfant lent ne pourrait plus
  feuilleter.

**Revu le 2026-12-12.** À l'usage, le propriétaire changeait de carte en
voulant l'incliner : un glissé posé sans pause ne se pense pas comme un
« feuilleter ». La vitesse départage désormais **sur la carte** : un doigt
qui part lentement (sous 500 dp/s, mesurés depuis le moment où il quitte
son point d'appui) prend la carte en main et l'incline, un geste vif la
chasse ou la repose. Hors de la carte, tout glissé feuillette comme avant,
et l'appui maintenu un quart de seconde met toujours la carte en main
(`VoileGlissable.lentSurLaCarte`, `Carton.prendreEnMain`).

**Règles proposées :**
- tant que le doigt tient la carte, c'est lui qui dicte l'orientation, et
  le capteur se tait ; au lâcher, la carte revient vers l'orientation du
  téléphone avec le même léger dépassement que l'appui ;
- la carte pivote du côté du doigt : le bord qu'on appuie s'éloigne, comme
  un carton qu'on presse à un coin ;
- même plafond qu'aujourd'hui (`AMPLITUDE`, 20°) : au-delà, les filets
  d'or scintillent et le bord fuyant devient illisible ;
- le reflet et la tranche suivent, sans rien à inventer : ils lisent déjà
  l'orientation du carton ;
- seulement sur une carte seule à l'écran (le lecteur du carnet et de la
  boîte, la pochette), jamais dans la grille, comme l'inclinaison
  actuelle (`sensibleAuDoigt`) ;
- rien quand le téléphone demande des animations réduites ;
- la visite guidée des cartes le dit dans une bulle (skill
  `guideUtilisateur`).

**À décider avant le code :**
1. Le geste : appui maintenu puis glissé (proposé), ou un autre.
2. La durée de l'appui avant la prise en main (proposé : 250 ms).
3. Le halo qui glisse à l'opposé, comme chez Kyara, en même temps ou
   plus tard. Il donne l'effet de carte soulevée, et ne coûte qu'un calque
   déplacé. Le carnet n'a de halo de rareté que dans la pochette
   (`HaloRarete`), pas derrière la carte ouverte du lecteur.

**À mesurer :** la fluidité sur le Galaxy A21s (skill `mesurerQualite`).
`rotationX` et `rotationY` coûtent peu, mais le reflet se redessine à
chaque mouvement du doigt.

**La pesanteur modérée, et le flottement sur cinq mouvements.** ✅ *Fait le
2026-12-14, à la demande du propriétaire.* Les deux sources d'inclinaison ne
partagent plus leur débattement : la pesanteur, qui est subie, descend à
**six degrés** (`AMPLITUDE_PESANTEUR`), le doigt, qui est voulu, garde ses
vingt (`AMPLITUDE`). Et le flottement au repos, qui jouait sur le tangage, le
roulis et la hauteur, joue maintenant sur **les trois axes plus les deux
rotations** : la carte monte et descend de 3 dp, dérive de 2,5 dp et pivote de
0,7° dans le plan de l'écran, en plus de tanguer de 1,5° et de rouler de 2,5°,
chacun sur sa propre période (4,6 / 6,7 / 8,9 / 7,3 / 5,6 s), si bien
qu'aucun cycle ne se laisse voir. Le halo du lecteur suit la carte qui dérive
et qui pivote, sans quoi il restait planté derrière elle. **À juger en main
sur le A21s** : les six degrés, et le pivot dans le plan, le seul des cinq qui
fasse pencher le texte.

**Le balancement au repos.** ✅ *Fait le 2026-12-12*
(`Inclinaison.balancer`), à la demande du propriétaire : quand personne ne
la touche, la carte ouverte flotte, 2,5° de gauche à droite, 1,5° d'avant
en arrière et 3 dp de hauteur, sur des périodes de 5,6, 7,3 et 4,6 s. Il se
tait sous le doigt et pendant le retournement, puis reprend en 1,2 s. Le
reflet, la tranche et la profondeur du décor suivent ; rien en animations
réduites. L'amplitude au doigt reste à 20° (décidé le même jour, alors que
Kyara s'arrête vers 12 à 13°).

**Reste à faire : la pochette et l'Adventskalenner.** *Relevé le 2026-12-14
sur le A21s en 45.0.0, à la suite d'un « impossible de la faire s'incliner
avec le doigt ».* Le geste marche, mais seulement à deux endroits sur cinq.

Ce qui marche : le lecteur du carnet (`LecteurCartes`) et la révision
(`VueWidderhuelen`), les deux seuls à allumer `Carton.sensibleAuDoigt`.
Mesuré carte ouverte, doigt posé à gauche puis glissé : 337 000 pixels
changent dès la prise en main, la carte pivote, le reflet et la tranche
suivent.

Ce qui ne marche pas, faute de cet interrupteur : tout ce qui passe par
`Booster.ouvrir`, c'est-à-dire la pochette de fin de partie, les cases de
l'Adventskalenner, la carte de bienvenue du premier mot et celle du carnet.
La carte y suit le téléphone qu'on penche, jamais le doigt. La liste des
règles ci-dessus prévoyait pourtant « la pochette » : c'est un oubli, pas un
choix.

Deux comportements voisins ne sont pas des défauts et expliquent la moitié
des essais ratés : la face d'information d'une carte retournée est gelée
exprès, et un glissé direct, sans la pause d'un quart de seconde ni la
lenteur de `lentSurLaCarte`, feuillette au lieu d'incliner.

Le correctif n'est pas qu'un drapeau à lever. `ScenePochette` compte un
appui comme « carte suivante » jusqu'à `DUREE_APPUI` = 400 ms, alors que
`PRISE_EN_MAIN` vaut 250 ms : tenir la carte 300 ms l'inclinerait puis la
ferait défiler au relâchement. Il faut que `tape()` ignore un geste où la
carte a été prise en main. Le reste cohabite déjà : la scène intercepte le
glissé horizontal avant ses enfants, et `prendreEnMain` appelle
`requestDisallowInterceptTouchEvent`, donc une fois la carte en main la
pochette ne la chasse plus.

**✅ Fait le 2026-12-14.** Les cinq pochettes inclinent : `Booster.ouvrir`
allume `Carton.sensibleAuDoigt` une fois la carte posée (carte déjà vue comme
cérémonie finie), et le capteur suit désormais le carton et non l'enveloppe
qui le centre, sans quoi la pesanteur aurait continué d'écrire pendant que le
doigt écrivait aussi. L'arbitrage « doigt lent contre geste vif », qui vivait
dans `VoileGlissable`, est devenu `PriseEnMain`, partagé par le lecteur et par
`ScenePochette` : la scène interroge la carte avant de déclarer son
glissement, les deux se décidant au même seuil. Vérifié sur l'émulateur, case
de l'Avent et lecteur du carnet : glissé lent, la carte penche ; glissé vif,
elle feuillette.

Restent deux écarts entre la pochette et le lecteur, à juger : la carte de la
pochette ne flotte pas au repos (`Inclinaison.balancer`), et aucune ligne n'y
dit « Gardez le doigt dessus pour l'incliner », comme sous la carte du
lecteur.

### L'écran « Ouvrir » : choisir un paquet en sachant ce qu'il contient

*Noté le 2026-12-12, d'après une capture de la liste des paquets.*

Avant d'ouvrir, Kyara montre chaque paquet (Shōnen, Isekai, Seinen…) dans
un cadre : son visuel, son nom et sa devise (« Un autre monde »), quatre
pavés (un grand chiffre en couleur, une légende en gris : « 5 cartes par
booster », « Rare ou mieux, garantie », « 246 avant Mythique sûre », « 6
avant le doré »), puis « Chance par booster » en barres colorées par rareté
(Rare 94,1 %, Épique 17,6 %, Légendaire 2 %, Mythique 0,33 %), et deux
boutons, « Voir les 475 persos » et « Ouvrir ».

Chez nous, le paquet, c'est le jeu, et la rareté d'une carte est la
fréquence de son mot, pas un tirage. Les chiffres d'un jeu sont donc fixes
et se calculent sur ses données : rien à cacher, rien à expliquer.

10. ✅ *Fait le 2026-12-12* (`carnet/FicheJeu.kt`, lien « ⓘ Fiche du jeu » sur les cartes de Kräizwuert, Wuertplaz, Wuertlück et Zuelwuert dans Spiller, tag `43.10.0`) : mots à gagner, déjà au carnet, cartes par grille en moyenne, la plus rare. Pas encore : « Voir les 1 925 mots », qui demande une vue du carnet par jeu.
    **La fiche d'un jeu, dans Spiller.** Chaque jeu dans un cadre, comme un
    paquet : son emblème et sa couleur (`JeuCarte`), son nom, une devise, et
    quatre pavés sur le modèle de Kyara : à peu près combien de cartes
    rapporte une partie ; combien de mots ce jeu fait gagner (« 412 mots ») ;
    combien on en a déjà (« vous en avez 37 ») ; sa carte la plus rare. Le
    bouton « Voir les 475 persos » devient « Voir les 412 mots de
    Wuertplaz », qui ouvre le carnet sur ce jeu, emplacements vides
    compris (`EmplacementVide`). Les comptes existent déjà : `OuTrouver`
    compte les mots de chaque jeu dans `CrosswordData`, `ChasseCroiseData` et
    `ClozeData`.
11. ✅ *Fait le 2026-12-12* (tag `43.11.0`) : Wuertplaz 35 / 31 / 20 / 14 %, symbole et couleur par barre ; Zuelwuert sur `Rarete.pourNombre`.
    **Les chances en barres, par rareté.** Pour chaque jeu, la part des
    communes, peu communes, rares et très rares parmi les mots qu'il fait
    gagner, calculée sur les rangs de fréquence (`Carnet.rarete`). Chaque
    barre a son symbole (● ◆ ★ ✦), sa couleur et son pourcentage : jamais la
    couleur seule (skill `designer-cartes`, § 2.3). C'est honnête, et ça dit
    à un joueur quel jeu choisir pour chercher une très rare. Les cartes de
    Zuelwuert se lisent sur leur valeur (`Rarete.pourNombre`) : leurs barres
    se calculent à part.
12. ✅ *Mécanisme fait le 2026-12-12* (`FicheJeu.garantie`, `FicheJeuTest`, tag `43.12.0`), **mais aucun jeu ne tient de promesse aujourd'hui** : Kräizwuert et Wuertplaz ont chacun des grilles qui ne contiennent que des mots communs. La ligne ne s'affiche donc pas ; le test casse le jour où une régénération en fait naître une.
    **Une promesse vraie, si les données la tiennent.** L'équivalent de
    « Rare ou mieux, garantie » : « chaque grille de Kräizwuert contient au
    moins une carte peu commune », par exemple. Elle ne s'affiche que si un
    test la vérifie sur **toutes** les grilles ou phrases du jeu, et le test
    casse le jour où une régénération du dictionnaire la rend fausse.
13. ✅ *Fait le 2026-12-12* (`CarnetFragment.majPresqueAcquises`, tag `43.13.0`) : « 🏅 4 cartes à une révision d'être acquises › » sous le thème du jour, si au moins une carte est dans le dernier casier ; le toucher ouvre l'Étagère. « Acquise » plutôt que « sceau », le mot déjà affiché ailleurs.
    **« Avant le doré » existe déjà : le dire plus haut.** La jauge de niveau
    du mot (`Ornement.dessinerBoite`) et le sceau d'un mot acquis
    (`Widderhuelen.BOITE_ACQUISE`) jouent ce rôle. Une ligne du carnet
    pourrait l'annoncer : « 4 cartes à un pas du sceau ». C'est une invitation
    à réviser, sans compte à rebours ni date limite.

Les pavés et les barres valent comme modèle graphique pour d'autres écrans
du carnet : un chiffre en couleur et sa légende se lisent d'un coup d'œil,
et la barre dit une proportion mieux qu'un pourcentage seul.

Écartés sur ce même écran : « Gratuit · 9 restants » (un quota de paquets
pousse à revenir chaque jour), « 246 avant Mythique sûre » (un compteur de
garantie, voir ci-dessous ; une très rare n'est pas chez nous un tirage
malchanceux, c'est un mot rare), la monnaie (300 ◆) et le minuteur.

À faire ensemble si on le fait : **10** et **11**, une seule fiche par jeu.

### Après l'ouverture : la carte, son dos et sa fiche

*Noté le 2026-12-12, d'après une vidéo de l'ouverture d'un paquet Isekai,
du bilan, du dos d'une carte et de la fiche d'un personnage.*

Déjà fait dans le carnet : la bande des cartes du paquet, « Tout révéler »
(« Passer »), le badge « Nouveau », le dos qui s'allume avant une rare, le
bilan en mosaïque et « Rejouer », le dos de carte avec la date d'obtention,
le verrou, le rang du mot.

14. ✅ *Fait le 2026-12-12* (`LecteurCartes.aide`, tag `43.14.0`) : la phrase s'affiche aux trois premières ouvertures du lecteur et s'efface au premier retournement ; rien en animations réduites. Textes lb, de et pt à relire.
    **Une phrase d'aide sous la carte ouverte.** Kyara écrit sous la carte
    « Bouge la souris ou le doigt pour l'incliner · touche la carte pour la
    retourner ». L'inclinaison au doigt (`CadreOrne`, « La carte en main ») et
    le dos de carte (`FicheDuMot`) existent, mais rien ne les annonce. Une
    ligne sous la carte du lecteur (`LecteurCartes`), montrée les premières
    fois seulement : « Inclinez la carte du doigt · touchez-la pour la
    retourner ». Le moins cher et le plus utile de la série.
15. ✅ **« Voir la fiche du mot » : une page entière.** Le dos de Kyara mène à
    une page qui défile (tableau des informations, « Apparitions »). Notre
    dos a la taille d'une carte et doit couper. Une page complète donnerait
    les formes du mot en tableau (pluriel, diminutif, conjugaison), tous les
    exemples, la famille, la série et le lien vers lod.lu.
    *Fait le 2026-12-12* (`carnet/FicheComplete.kt`), sans la série : la
    carte, tous les sens, toutes les formes en grille (sans étiquette
    grammaticale, que les données n'ont pas), douze phrases au plus, où
    retrouver le mot (idée 16 pour une carte possédée), l'histoire et la
    source. Bouton « Voir toute la fiche » au dos de la carte ; Retour la
    ferme.
16. ✅ *Fait avec l'idée 27* (`FicheComplete.barre`). **« Où retrouver ce mot » pour une carte qu'on a.** Kyara donne pour
    chaque carte sa chance dans chaque paquet (« Isekai 1,1 % », « Coffret
    0,31 % »…). Chez nous : « Wuertplaz : 3 grilles · Kräizwuert : 1 grille ·
    Wuertlück : 2 phrases ». `OuTrouver` sait déjà le compter pour les cases
    vides ; pour une carte possédée, cela sert à la revoir et à faire monter
    sa jauge jusqu'au sceau.
17. ✅ *Fait le 2026-12-12* (`FicheComplete.grilleSerie`, tag `43.17.0`) : douze cases de la série autour de la carte, en rangées de quatre ; une carte touchée ouvre sa fiche, une case vide dit où la trouver. Pas encore de lien vers la vue Séries : le lecteur de cartes ne connaît pas le carnet.
    **Les autres cartes de la même série.** En bas de sa fiche, Kyara montre
    « Autres persos de Grimgar » en cases « ??? · Rare · à trouver ». Chez
    nous : la série de la carte, ses cartes possédées et ses emplacements
    vides avec leur rareté ; un toucher mène à la vue Séries.
18. ✅ *Fait le 2026-12-12* (`Booster.bilan`, tag `43.18.0`) : « 3 nouvelles cartes » en grand au-dessus de la mosaïque, et « ✨ Nouvelle » en haut de chaque vignette neuve à la place de l'étincelle dans un coin. À trancher sur la capture : l'en-tête dit déjà « 9 cartes · 3 nouvelles ».
    **Le sous-titre du bilan.** Kyara écrit « 5 nouvelles cartes » sous le
    nom du paquet et pose « Nouveau » au-dessus de chaque carte ; notre
    bilan met un ✨ dans un coin. À essayer sur une capture avant de trancher.

Écartés : « Joueurs qui l'ont : 93 603 » (il faut un serveur), le marché,
la cote, « Mettre en vente », « Ordre d'achat », la médiane en ◆, la pastille
des paquets en attente, la lettre de rareté (C, U, R) dans un coin.

### La pochette scellée et sa déchirure

*Noté le 2026-12-12, d'après trois vidéos de l'ouverture des paquets
Shōnen Mix et Isekai.*

La déchirure existe depuis le 2026-12-12 pour le scan d'une carte en papier
(`carnet/Dechirure.kt`). Kyara montre comment la rendre plus vivante :

19. ✅ *Fait le 2026-12-12* (`Dechirure`, lueur, tag `43.19.0`) : elle part du bout de la déchirure, file au bord en 1,3 s, se repose 0,5 s ; se tait sous le doigt et en animations réduites.
    **Un point lumineux qui court sur les pointillés.** Une lueur blanche
    parcourt la ligne de déchirure en boucle : elle montre où glisser sans
    rien à lire. Quelques lignes dans `Dechirure`, coupées avec les
    animations réduites.
20. ✅ *Fait le 2026-12-12* (`Dechirure.respirer`, tag `43.20.0`) : 4 dp de flottement sur 3,2 s, 1,2° de penche sur 4,6 s, le reflet qui glisse sur 5,4 s ; immobile sous le doigt, dès la déchirure et en animations réduites.
    **La pochette qui respire.** Au repos, le paquet flotte et penche
    doucement, et son reflet métallisé bouge : un objet qu'on tient, pas
    une image.
21. ✅ *Fait le 2026-12-12* (`Dechirure.lumiere`, `creerEclats`, tag `43.21.0`) : la lumière blanche de l'intérieur le long de la partie ouverte, un point vif au bout du doigt, 48 éclats triangulaires (couleurs de la pochette, blanc, or) qui jaillissent et retombent en 0,55 s.
    **Une déchirure qui brille sous le doigt.** Une ligne de lumière suit le
    doigt sur le bord déchiré, et quelques éclats de papier volent quand la
    bande part. Vu de près (vidéo en haute définition, image par image) : la
    déchirure avance de gauche à droite en environ une seconde ; la partie
    déjà ouverte laisse passer une lumière blanche, comme si elle venait de
    l'intérieur, et la bande reste en place tant que la ligne n'est pas
    finie. Elle disparaît d'un coup : des dizaines d'éclats triangulaires,
    aux couleurs de la pochette et blancs, jaillissent vers le haut puis
    retombent en une demi-seconde. Le bord en dents de scie reste sur la
    pochette.
22. ✅ *Fait le 2026-12-12* (`Dechirure.colonne`, `dosSortant`, tag `43.22.0`) : la colonne de lumière à la couleur du meilleur palier de la pochette (blanche pour une pochette de communes), le dos de la première carte qui monte bordé de la même lueur, puis la pochette qui glisse et s'efface, en 1,1 s ; `Booster` prend le relais. Une seule carte sort, pas la pile.
    **Les cartes qui sortent de la pochette.** La pile dépasse de la pochette
    ouverte, la première carte monte, déjà entourée de la lueur de sa rareté,
    puis la pochette tombe et s'efface. Chez nous, la pochette disparaît et
    `Booster` s'ouvre à sa place : faire sortir les cartes relierait les deux
    moments. Le plus lourd de la série. Vu de près : dès que la bande part,
    une colonne de lumière bleue monte de l'ouverture (bleu, la couleur de
    la rare, le palier garanti du paquet). La lumière annonce donc la
    meilleure carte avant qu'on la voie, comme `HaloRarete` le fait sur le
    dos. Chez nous, elle prendrait la couleur du palier le plus haut de la
    pochette. Puis le dos de la première carte sort, bordé de la même
    lueur, la pochette glisse vers le bas en s'effaçant, et les cartes se
    posent en pile ; il s'écoule environ 1,5 s entre la fin de la
    déchirure et la pile posée.
23. **Un emballage par édition.** Chaque paquet Kyara a sa couleur, son
    emblème dans un médaillon, son nom, sa devise (« Un autre monde ») et une
    pastille « 5 cartes ». Pour le Wuertduell, la boîte et chaque extension
    (Schoul, Natur…) auraient leur pochette au scan ; voir aussi l'idée 7.

Écartés : les ouvertures ×5 et ×10, « Gratuit · 10 restants » et « Mythique
garantie dans 247 boosters au plus ».

*Revenu le 2026-12-13 :* la déchirure devant chaque pochette de jeu était
écartée ici (« après une partie, le retournement est la récompense ») ; le
propriétaire l'a demandée pour les sept jeux le lendemain, et c'est ce qui
est publié. La récompense se prend, elle ne se reçoit pas.

À faire d'abord si on le fait : **14** et **19**, qui tiennent chacune en
quelques lignes.

*Suite le 2026-12-20 :* une vidéo du propriétaire (un sachet du commerce
incliné sous une lampe) a donné dix-huit idées de plus pour le sachet : le
reflet qui suit l'inclinaison, le voile qui délave l'image, le sachet bombé,
l'ombre portée, les plis du film, la face en couches… Elles sont détaillées
dans `IDEES-POCHETTE.md`. Le 2026-12-21, un enregistrement du sachet qu'on
manipule y a ajouté cinq idées de son (section E) : le froissement sous le
doigt, le coup sourd quand on appuie, et la comparaison avec le grain de
déchirure. Les trois cartes du sachet ont donné treize idées pour nos cartes
(le mot de base et ses formes comme des stades, le bandeau d'identité, le
fond pailleté des rares, une variante brodée…) : `IDEES-CARTES.md`. Le
magazine pour enfants qui offrait ce sachet a donné douze idées de jeux, de
supports et de diffusion (observer puis répondre, la phrase cachée, le
théâtre de papier à découper, la pochette découverte offerte, les dessins
d'enfants…) : `IDEES-MAGAZINE.md`. Le cahier des charges pour créer notre
propre magazine, à donner à une autre session : `MAGAZINE-CAHIER-DES-CHARGES.md`.

*Le 2026-12-22 :* une maquette réunit les idées du sachet et des cartes,
chacune à allumer ou éteindre : `maquettes/sachet-et-cartes.html`.

### Le son de l'ouverture

*Noté le 2026-12-12, d'après les pistes son des vidéos (analysées, pas
écoutées : instant, force, notes et durée de chaque son, rapprochés des
images).*

Les vidéos de la pochette scellée (Shōnen Mix, Isekai) sont muettes (la
version en haute définition de la déchirure Isekai aussi : sa piste son ne
contient que du silence), et
le seul son d'une des vidéos de déchirure est une notification du
téléphone : aucun son de déchirure à reprendre. L'ouverture d'un paquet et
la longue vidéo du matin donnent en revanche un dessin sonore très net :

| Moment | Ce qu'on entend | Durée | Force |
|---|---|---|---|
| Carte qu'on fait passer | un souffle doux (bruit vers 2 kHz) | 0,15 s | environ 12 dB sous les révélations |
| Commune révélée | une seule note (do 5) | 0,1 à 0,2 s | la plus faible |
| Peu commune | deux notes à la quinte (ré 5 + la 5) | 0,3 s | un peu plus fort |
| Rare | une étincelle aiguë, puis une quinte plus haute (sol 5 + ré 6) qui résonne | près de 1 s | +9 dB |
| Épique | une étincelle, puis un accord majeur (mi 5 + sol# 5 + si 5) qui résonne | 1,2 s | le plus fort, +12 dB |

Plus la carte est rare, plus le son est haut, long et fort, et l'étincelle
annonce la carte avant qu'on la voie : l'oreille sait ce qui arrive.

24. ✅ *Fait le 2026-12-12* (`Carillon.jouer(context, rarete)`, `jouerSouffle`, tag `43.24.0`) : un souffle de 0,15 s quand une carte passe, une note pour une commune, deux pour une peu commune, une étincelle de trois notes puis une quinte pour une rare, le carillon pour une très rare ; crêtes de 0,05 à 0,22, toujours croissantes, muet en silencieux et en vibreur. Les cinq fichiers à écouter : `24_0_souffle.wav` à `24_4_tres_rare.wav` (`CarillonTest`, avec `-Pplanche`).
    **Un son par palier dans la pochette.** Aujourd'hui, `Carillon` ne sonne
    que pour une très rare. Une échelle sur le même principe :
    - un souffle doux quand on fait passer une carte ;
    - rien, ou un petit tintement, pour une commune ;
    - deux notes pour une peu commune ;
    - une étincelle puis une quinte qui résonne pour une rare ;
    - le carillon actuel pour une très rare.

    Mêmes règles que le carillon : sons fabriqués par l'appli
    (`AudioTrack`), rien en silencieux ni en vibreur (`Carillon.permis`),
    volume discret (le carillon culmine à 0,22). Kyara n'utilise que des
    intervalles simples (une note, une quinte, un accord majeur) : on en
    reprend le principe, jamais ses enregistrements. Avant de l'intégrer,
    un fichier son par palier à faire écouter au propriétaire, comme
    `05_carillon.wav`.

### La fiche du mot nourrie par le LOD

*Noté le 2026-12-12, d'après une capture de la fiche complète d'un
personnage de Kyara et trois articles lus sur l'API publique de lod.lu
(`https://lod.lu/api/lb/entry/<ID>` : HAUS1, GENSCHTEG1, GOEN1).*

**La fiche de Kyara** : des pastilles en en-tête (univers, « Épique »,
« Possédée ×1 ») et le numéro (#1052/6736) ; une ligne « Épique · possédée
×1 · 0,17 % / booster » ; un tableau clé/valeur (nom japonais, univers, rang
des favoris, favoris, genre, âge, comédien de doublage) ; « Chance par
booster » sur dix paquets ; « Carte obtenue le… » ; trois onglets :
Apparitions (tableau Média / Titre), Marché (cote en courbe sur 30 jours),
Même univers (cases « ??? · Épique · à trouver »).

**Ce que le LOD donne pour un article** (vérifié sur les trois) :
- la nature et le genre (`partOfSpeechLabel` : « SUBST+N », nom neutre) ;
- la prononciation en alphabet phonétique (`ipa` : « hæːʊs ») et un
  enregistrement du mot (`audioFiles`, OGG et AAC), plus un enregistrement
  par phrase d'exemple (15 sur 15 pour « Haus », 4 sur 4 pour « gënschteg ») ;
- pour un nom, le pluriel (`inflection.forms` : « Haiser ») ou
  `declensionInfo` « kee Pluriel » ;
- pour un verbe, `tables.verbConjugation` : participe passé (« gaangen »),
  auxiliaire (« sinn »), présent, passé simple, passé composé,
  plus-que-parfait, conditionnel et impératif ;
- pour un adjectif, `tables.adjDeclension` : comparatif et superlatif
  (« méi gënschteg », « am gënschtegsten ») et la déclinaison par genre et
  par cas ;
- les traductions fr, de, en et pt, sens par sens (`targetLanguages`) ;
- le niveau (`categories` : « Schwätzt Dir Lëtzebuergesch? – Niveau A1 /
  A2 ») quand le mot y figure ;
- les synonymes (`allSynonyms`) et les mots apparentés
  (`infoboxes.seeAlso` : « goen » renvoie à « agoen ») ;
- les voisins alphabétiques (`previousEntries`, `nextEntries`) et une vidéo
  par sens (`meaningVideo`), dont le contenu n'a pas été vérifié.

Le LOD ne donne **aucune statistique d'usage** (ni fréquence, ni
popularité). Ce qui en tient lieu vient de nos données : le rang de
fréquence (le « 9217ᵉ » de la carte) et ce que le téléphone sait de
l'utilisateur (rencontres, révisions, mots tapés au clavier, que
Mäi Lëtzebuergesch compte déjà).

25. ✅ *Fait le 2026-12-12* (`FicheComplete`, tag `43.25.0`) : la série la plus parlante (page à thème d'abord, puis nombres, enluminures, paysages) avec son compte, la rareté en pastille pleine, « Gagnée 2 fois ».
    **Les pastilles de l'en-tête.** « Les essentiels · Famille » (la série,
    à la place de l'univers), « ✦ Très rare », « Rencontrée ×3 ». Le numéro
    est déjà au pied de la carte (« n° 003 »).
26. ✅ *Fait le 2026-12-12* (`IdentiteMot.kt`, actif
    `luxemburgish_identite.json` produit par
    `Dictionnaires/generate_identite.py` depuis les fichiers ouverts du LOD,
    sans appel réseau) : nature, pluriel ou « pas de pluriel », participe
    et auxiliaire, comparatif et superlatif, prononciation, niveau A1/A2,
    sens en trois autres langues, fréquence en tranche, « Au clavier ».
    Pas encore : le bouton 🔊 (idée 31) ni « Obtenue le », qui reste dans
    « Votre histoire ».
    **Le tableau d'identité du mot**, l'équivalent de « Nom japonais /
    Univers / Genre ». Pour « Haus » :

    | | |
    |---|---|
    | Nature | Nom neutre |
    | Pluriel | Haiser |
    | Prononciation | [hæːʊs]  🔊 |
    | Niveau | A2, « Schwätzt Dir Lëtzebuergesch? » |
    | En allemand | Haus |
    | En anglais | house |
    | En portugais | casa |
    | Fréquence | parmi les 1 000 mots les plus lus |
    | Au clavier | tapé 12 fois |
    | Obtenue le | 12 décembre 2026, dans Wuertplaz |

    Le pluriel devient participe passé et auxiliaire pour un verbe,
    comparatif et superlatif pour un adjectif. La fréquence en tranche
    (« parmi les 1 000 », « les 10 000 ») et non en rang exact, que la fiche
    a déjà écarté : il ne dit rien à personne. « Au clavier » est notre
    « favoris », et ne quitte pas le téléphone. Les traductions montrent les
    langues autres que celle de l'interface ; en luxembourgeois, le sens
    reste en français, comme partout dans l'appli.
27. ✅ *Fait le 2026-12-12* (`FicheComplete.barre`, `OuTrouver.comptesMot`, tag `43.27.0`) : une barre à la couleur du jeu, « 2,5 % sur 285 », et une ligne pour les jeux au hasard.
    **« Chance par booster » devient « Où le retrouver », en barres.** Les
    comptes de `OuTrouver.lignesMot`, rapportés au total du jeu
    (« Wuertplaz : 1 grille sur 120 », « Wuertlück : 2 phrases sur 1 500 »),
    une barre et un pourcentage par jeu. Les jeux qui tirent leurs mots au
    hasard ne sont pas chiffrés : une ligne dit qu'ils peuvent aussi le
    donner.
28. ✅ *Fait le 2026-12-12* : pour un verbe, une rangée de temps à
    toucher (présent, prétérit, passé composé, plus-que-parfait,
    conditionnel, conditionnel passé, impératif) et les six personnes ;
    pour un adjectif, genre par cas (nominatif et accusatif, datif). Pour
    un nom, le pluriel reste une ligne du tableau d'identité : un onglet
    pour une seule forme aurait été vide. Seule la forme possédée est en
    gras dans une forme composée (« ass **gaangen** »).
    **Un onglet « Conjugaison », « Déclinaison » ou « Pluriel »**, à la place
    des « Apparitions » : le vrai trésor de ces données. Pour un verbe, un
    tableau personne par temps (« ech ginn, du gees, hien/si/et geet… »,
    passé composé « si gaangen ») ; pour un adjectif, genre par cas. Les
    formes déjà au carnet en gras, comme aujourd'hui ; chaque forme a enfin
    son étiquette, ce qui manque à la grille de `FicheComplete`.
29. ✅ *Fait le 2026-12-12* (`HistoriqueRevision`, `CourbeRevision`, tag `43.29.0`) : chaque révision est notée sur le téléphone (jour, niveau avant, niveau après, 60 au plus par carte, oubliées quand la carte est cédée) ; la fiche du mot montre « Ses révisions dans le temps », une courbe en marches de 0 à « acquise », un point vert par réussite, un rouge quand la carte repart du début, le dernier niveau tenu en pointillé jusqu'à aujourd'hui. Le journal commence avec cette version : une carte déjà montée part du niveau qu'elle avait. Une carte qui n'a pas encore de journal dit « La courbe commencera à la prochaine révision de cette carte. »
    **Pas de cote : la révision dans le temps.** Une courbe des six niveaux
    de révision, avec les dates où la carte a monté. L'appli ne garde
    aujourd'hui que le niveau et la prochaine date (`Widderhuelen`) : la
    courbe demande de noter chaque révision, sur le téléphone seulement.
    Sinon, garder la jauge actuelle.
30. ✅ *Fait le 2026-12-12* (`generate_identite.py` champs `sy` et `va`, `FicheComplete.grilleLies`, tag `43.30.0`) : synonymes des sens du mot (pas ceux des locutions), puis « voir aussi » du LOD, huit au plus chacun, seulement des mots qui peuvent devenir des cartes ; 3 019 articles ont des synonymes, 1 209 des mots apparentés. Vignette pour ceux qu'on a, case avec le mot, son palier et « à trouver » pour les autres.
    **Les synonymes et les mots apparentés en cartes**, à la place de « Même
    univers » : celles qu'on a en vignette, les autres en case vide avec
    leur rareté (« ★ Rare · à trouver »). **Le mot s'affiche** dans la case
    vide, plutôt que « ??? » : dans un carnet pour apprendre, le mot vaut
    plus que le mystère. La série de la carte (idée 17) peut s'y ajouter.
31. ✅ *Fait pour le mot le 2026-12-12* (`FicheComplete.ecouter`, tag `43.31.0`) : « 🔊 Écouter » sous le tableau d'identité lit `lod.lu/uploads/AAC/<id>.m4a` au toucher seulement, avec une ligne qui le dit ; rien n'est rangé dans l'appli. **Licences vérifiées sur data.public.lu** : les phrases d'exemple lues par la voix féminine sont en CC0, celles de la voix masculine en CC BY-NC 4.0, et les enregistrements des mots ne sont dans aucun jeu de données ouvert. D'où la lecture en ligne, comme le lien vers le dictionnaire, plutôt qu'un son livré. *Phrases d'exemple faites le 2026-12-13* : chaque exemple de « Voir toute la fiche » a son 🔊, qui lit `lod.lu/uploads/examples/AAC/<2>/<id>.m4a` au toucher. Les identifiants viennent de l'index `iwwersiicht.csv` du jeu de données (data.public.lu), relevé par `Dictionnaires/generate_sons_exemples.py` à la régénération et rangé dans `luxemburgish_exemples_sons.tsv` (97 % des phrases, voix féminine préférée). Seul l'index est livré, jamais un son.
    **Le bouton 🔊** : le mot prononcé, et chaque phrase d'exemple lue. Ce qui
    manque le plus à une fiche de mot, et que Kyara n'a pas.

**Contraintes à trancher :**
- **Hors ligne.** Le carnet marche sans réseau : extraire ces données une
  fois, à la régénération du dictionnaire (skill `regenererDictionnaire`),
  et les ranger dans l'appli. Pas d'appel à lod.lu à chaque fiche ouverte :
  il dirait au LOD le mot qu'on regarde, sans qu'on l'ait demandé. À
  mesurer : le poids des tables de conjugaison et de déclinaison, qu'on
  peut limiter aux mots qui peuvent devenir des cartes.
- **Les enregistrements** se chargent seulement au toucher de 🔊, avec une
  ligne qui le dit : une demande explicite, comme « Voir sur le dictionnaire
  officiel ». Vérifier avant que les fichiers son sont couverts par la
  licence CC0 des données ouvertes du LOD, et pas seulement les textes.
- **La source** reste citée au bas de la fiche (LOD, Zenter fir
  d'Lëtzebuerger Sprooch), comme aujourd'hui.

Écartés : le marché, « Mettre en vente », la cote, le nombre de favoris et
de joueurs, qui demandent un serveur.

Ordre proposé : **26** et **28** d'abord (peu d'écran, des données
vérifiées, le plus utile pour apprendre), puis **31**, puis **27** et
**30**, enfin **29** si on décide de garder l'historique des révisions.

### Le retournement et le dos de la carte

*Noté le 2026-12-12, d'après une vidéo de 3,7 s : une carte commune
retournée sur son dos puis remise de face.*

**Ce que fait Kyara.** Un toucher retourne la carte d'un seul demi-tour.
Mesuré image par image (60 images par seconde) : la face part et passe
de profil en **70 ms environ**, très vite, puis le dos arrive et ralentit
longtemps, **350 ms** avant d'être à plat. Le geste est donc asymétrique :
un coup sec, puis une glissade. Pendant le demi-tour, la perspective est
bien plus marquée qu'au repos : la carte devient un trapèze franc, le bord
proche nettement plus haut que le bord éloigné. Le dos garde exactement la
forme et le liseré de la face : c'est le même objet, vu de l'autre côté.
Sur ce dos, six choses seulement, en grand : le palier et le numéro
(« Commune », « #6054/6736 ») en haut, le nom, le nom d'origine, l'univers,
deux cases de chiffres côte à côte (« Joueurs qui l'ont », « Tu l'as
depuis 12 décembre 2026 »), et en bas « Voir la fiche du perso ».

**Ce que fait le carnet aujourd'hui.** `LecteurCartes.retourner` fait deux
quarts de tour symétriques de 150 ms (accélération puis décélération), avec
la caméra reculée à 9 000 dp (`Inclinaison.CAMERA`), donc presque sans
perspective. Le dos (`FicheDuMot`) est une fiche crème qui commence par le
mot, sa nature et la phrase sur sa fréquence, puis le sens, les exemples
et les autres formes ; sur la capture `10_dos.png`, la liste des formes est
coupée par le bas de la carte.

32. ✅ *Fait le 2026-12-13* (`LecteurCartes.retourner`, `angleDemiTour`, `DemiTourTest`) : un seul demi-tour, 80 ms jusqu'au profil en accélérant, puis 330 ms de glissade qui ralentit ; la caméra passe de 9 000 à 3 000 dp au profil et revient à plat. Le halo suit la face ou la fiche, pour ne pas revenir en bloc derrière la fiche encore de profil. Comparaison avant / après : `docs/scripts/gif_demi_tour.py`, d'après le test `gifDemiTour`. Reste à juger sur le Galaxy A21s.
    **Un retournement en coup sec, puis une glissade.** Un seul demi-tour
    au lieu de deux quarts égaux : environ 80 ms jusqu'au profil
    (accélération), puis 300 à 350 ms de décélération jusqu'à plat. Rapprocher
    la caméra **pendant le demi-tour seulement** (par exemple de 9 000 à
    3 000 dp, puis la rendre une fois la carte à plat), pour que la carte se
    lise comme un objet qui tourne et non comme une image qui rétrécit.
    À vérifier : que l'inclinaison et le balancement restent figés pendant
    le geste (`Inclinaison.figer`, déjà appelé), et la fluidité sur le
    Galaxy A21s, puisque la fiche du dos est une vue entière et non une
    couche.
33. ✅ *Fait le 2026-12-13* (`FicheDuMot.vue`, version 44.1.0) : en haut le palier en pastille et le numéro de la carte (celui du pied du recto, `n° 003`, et non celui de la boîte imprimée) ; le mot, sa nature, la phrase de rareté, le premier sens ; deux cases « Votre carte » (provenance, rencontres) et « Révision » (jauge d'un cran par niveau, niveau, prochaine révision) ; en bas « Voir toute la fiche ». Les exemples, les autres formes et le lien vers le dictionnaire officiel ne sont plus que dans la fiche entière. Textes lb, de et pt à relire.
    **Un dos qui tient sans défiler.** Garder au dos ce qui se lit d'un coup
    d'œil, et laisser le reste à « Voir toute la fiche » (`FicheComplete`,
    qui existe) :
    - en haut, le palier à gauche et le numéro de la carte dans la
      collection à droite, comme sur la carte imprimée (`n° 012/054`,
      `ImpressionCarte.numero`) ;
    - le mot en grand, sa nature, et le premier sens ;
    - deux cases côte à côte, à la place de « Joueurs qui l'ont » (qui
      demande un serveur) : « Gagnée le 12 décembre 2026 » et la jauge
      vers le sceau (« 3 révisions sur 5 »), ou le nombre de fois où le
      mot a été vu ;
    - en bas, « Voir toute la fiche ».
    Les exemples et les autres formes ne seraient plus coupés par le bas :
    ils iraient dans la fiche complète, qui les montre déjà. À trancher sur
    une capture avant et après : le dos actuel apprend plus, mais il ne
    tient pas dans la carte. Textes à montrer avant de les écrire (skill
    `textesPublics`).

Déjà en place, à ne pas refaire : la phrase d'aide sous la carte (idée 14),
la date d'obtention sous la carte (« Gagnée le … dans Wuertplaz »), le
bouton vers la fiche complète (idée 15).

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

## La pochette surprise, et le mot du jour qui ne donne rien

*Noté le 2026-12-14, d'une idée du propriétaire : creuser le mot du jour en y
mettant « une forme de pochette surprise avec des mots aléatoirement ».*

**Une partie est faite, sur le mot du jour** (2026-12-14, pas encore
publiée) : il est tiré dans les bandes (§ 1), il attend dans une pochette
scellée sur l'accueil, et la déchirer donne sa carte au carnet, provenance
`JeuCarte.MOT_DU_JOUR`. Reste la pochette de la semaine à plusieurs mots
décrite ici, et la question du § 2 pour elle.

### Ce qui existe déjà, et qu'il ne faut pas refaire

- **Le geste.** `Booster.ouvrir` ouvre un paquet : les cartes se retournent
  une à une, un glissé passe à la suivante, dans les deux sens, et
  « Passer » est toujours offert.
- **La case du jour.** `AdventsKalenner` est déjà une pochette surprise
  quotidienne, du 1er décembre au 6 janvier, avec la bonne doctrine : une
  case oubliée attend, on peut en ouvrir plusieurs d'un coup, aucun jour de
  suite n'est compté. Ses 24 mots sont fixes, pas tirés.
- **Le mot du jour.** `SettingsActivity.getWordOfTheDay` tire sur la date
  comme graine, parmi les clés de `luxemburgish_dict_with_usage.json`,
  filtrées par `TranslationDictionary.estProposable` (`tirerMotTraduisible`).
  Il s'affiche sur l'accueil et dans Mäi Lëtzebuergesch, et n'offre qu'un lien
  vers le Wierderbuch : **c'est le seul rituel quotidien qui ne donne rien**,
  et c'est là qu'est la place libre.

### 1. Le tirage uniforme ne marche pas (mesuré le 2026-12-14)

La rareté d'une carte est le rang de fréquence de son mot
(`Rarete.pourRang`, seuils 3 000 / 6 500 / 9 000). Sur les 42 097 formes
livrées, **33 097 sont au-delà du rang 9 000, soit 79 %** : un tirage
vraiment uniforme sort quatre « très rares » sur cinq, c'est-à-dire des
formes que personne n'écrit. Pour un mot par jour, c'est une curiosité ;
pour une pochette de cinq, c'est un paquet de rebut, et le palier perd son
sens comme il l'avait perdu dans Zuelwuert.

Réserve utilisable par palier, comptée sur les actifs livrés (glose présente
et différente du mot une fois la casse et les accents pliés, la règle de
`gloseInstructive`) :

| palier | formes | dont glose utile |
|---|---|---|
| commun (rang < 3 000) | 3 000 | 2 373 |
| peu commun (< 6 500) | 3 500 | 2 482 |
| rare (< 9 000) | 2 500 | 1 719 |
| très rare | 33 097 | 16 124 |

Donc tirer **par paliers**, pas dans le tas. Les 6 574 formes glosées sous le
rang 9 000 suffisent à alimenter des années de pochettes sans répétition : le
hasard reste l'attrait, il est seulement cadré.

Deux conséquences techniques relevées en lisant le code :

- **la graine suffit comme mémoire.** Le mot du jour tire sur la date ; une
  pochette de la semaine tirerait sur le numéro de semaine et **n'aurait rien
  à stocker** sinon « ouverte ou non », ce que l'Avent fait déjà
  (`carnet_avent`).
- **montrer un mot qui n'est pas au carnet coûte une ligne de plus.**
  `CarteCarnet.contenu` lit `Carnet.rarete` et `Carnet.rang`, qui ne
  connaissent que les formes du carnet : une carte non versée sortirait sans
  rang et « très rare » par défaut. `Carnet.rangsDe` existe pour ce cas, il
  sert déjà à `FicheJeu`.

**« Mots à Découvrir » tire encore dans le tas.** *Relevé le 2026-12-14 en
corrigeant le mot du jour.* La liste des cinq mots de Mäi Lëtzebuergesch
(`loadVocabularyStats`) prend les clés du fichier d'usage employées deux fois
au plus et proposables, mais sans aucune notion de rang : elle souffre donc
exactement du défaut que le mot du jour vient de perdre, et sort surtout des
formes au-delà du rang 9 000. Les bandes de `MotDuJour.choisir` la
corrigeraient telle quelle, en lui passant `formesEnTete` au lieu des clés.
Rien n'a été touché : c'est un autre écran, et le propriétaire ne l'a pas
demandé.

### 2. Carte ou pas carte : la question à trancher

Le carnet se gagne : une grille révélée ne verse rien, un mot passé dans
Wuertmix non plus. L'Avent est la seule exception, et elle tient parce
qu'elle est bornée : 24 cartes une fois l'an, sur des mots choisis.

Une pochette de cinq cartes par jour verserait environ 1 800 cartes par an
sans qu'on joue. Or derrière le carnet il y a la révision : six casiers,
1/3/7/16/35/90 jours, file plafonnée à 12. Un robinet pareil la sature
définitivement, et l'accueil annoncerait « 12 cartes à revoir » tous les
matins. C'est le mur que l'étalement des anciens carnets a été écrit pour
éviter.

Trois réponses possibles :

a. **Elle ne verse rien** : les mots s'ouvrent, se lisent, s'envoient au
   Wierderbuch. Le carnet garde son sens, mais la pochette n'est qu'une
   vitrine.
b. **Elle verse une carte sur les trois**, celle que le joueur choisit.
   Borné, mais c'est un cadeau arbitraire de plus.
c. **Elle ne verse rien tout de suite, et le mot devient une carte s'il est
   écrit au clavier.** `PreuveDeFrappe` fait déjà exactement cette lecture,
   et cela rendrait au clavier une place qu'il n'a pas dans la collection,
   puisque toutes les cartes viennent aujourd'hui des jeux.

Proposition : **c**, et **a** si c se révèle trop long à expliquer à l'écran.

### 3. La forme, si on le fait

Une pochette **par semaine**, pas par jour, qui attend sans s'éteindre comme
une case d'Avent. Trois mots tirés par paliers. Le geste de `Booster`, aux
couleurs de la saison. Sa porte dans le carnet, à côté du calendrier,
puisque c'est la même mécanique, et une ligne sur l'accueil tant qu'elle
n'est pas ouverte. Le mot du jour reste tel quel : le rendez-vous quotidien,
gratuit, sans geste.

Écarté d'avance, et déjà écarté sur l'écran « Ouvrir » de Kyara : le quota
(« Gratuit · 9 restants »), le minuteur, la monnaie, les jours de suite. Et
jamais de rareté tirée au sort : chez nous, c'est la fréquence du mot.

Textes à montrer avant d'être écrits, dans les cinq langues (skill
`textesPublics`).

---

## Une vue globale de la carte du voyage

✅ *Fait le 2026-12-28, en 78.5.0* (`chemin/MiniCarte.kt`, `MiniCarteTest`),
sous le nom « Tout le voyage ». *Noté le même jour. Idée de Medhi.*

Elle vient de la maquette de la scène du voyage pour la vidéo de promotion :
sur le côté, une bande montre **la route entière**, du premier niveau au
drapeau de la Gëlle Fra, et se remplit à mesure qu'on avance. Dans « Mon
voyage », on ne voit que quelques étapes à la fois, jamais tout le parcours.

Ce qui est établi :

- La carte est douze fois plus haute que large (1233 × 14 670 px en xxhdpi).
  La réduire en entier donne un ruban illisible : il faut un dessin à part,
  comme la bande de la vidéo, qui ne garde que le tracé.
- `VueChemin` donne déjà la géométrie : `centreX`, `centreY`, `xDuChemin`,
  `bornesDeLaRegion`.

Ce qui a été retenu : un trait fin au bord droit, qui se déplie quand la carte
défile ou qu'on le touche et se replie tout seul. Il montre les six régions et
l'endroit qu'on regarde ; toucher y emmène, glisser parcourt le pays, le point
rouge ramène à l'étape en cours.

---

## Les travaux en attente

*Relevé le 2026-12-14, après la 45.2.0.* Ce ne sont pas des sujets à
instruire comme le reste du fichier : ce sont des travaux commencés, décidés
ou promis, qui attendent. Chacun quitte la liste quand il est fait.

### Chez le propriétaire

- **Envoyer l'AAB sur la Play Console** : `LetzebuergeschClavier-Release-v45.2.0.aab`,
  sur la release GitHub. Les 45.0.1 et 45.1.0 n'ont jamais été publiées, la
  dernière les couvre.
- **Faire relire le luxembourgeois** par la professeure, **« Dageswuert »** en
  tête : le nom de la pochette du mot du jour est formé de `Dages-` (la forme
  de liaison qu'on lit dans `Dagesuerdnung`) et de `Wuert`, tous deux attestés
  par le LOD, mais le composé ne l'est pas. Les textes de, en et pt de
  l'application et de la page Nouveautés sont également écrits par Claude.

### À juger en main sur le A21s

- **Le sachet (45.2.0)** : la force du second éclat spéculaire, et les
  pointillés blancs qui tombent sur le double filet de pli de la soudure,
  clair sur clair. Sur un écran plus petit et plus contrasté, il faudra
  peut-être les assombrir d'un cran ou décaler le filet de deux points.
- **Le flottement et la pesanteur (45.1.0)** : la carte au repos sur cinq
  mouvements, et l'inclinaison gravitationnelle ramenée à 6°. Vus en GIF
  seulement.

### Dans le code

- **La pochette de la semaine** (§ 2 et § 3 du plan ci-dessus) : elle attend
  l'arbitrage entre a (elle ne verse rien), b (une carte sur trois) et c (le
  mot devient une carte s'il est écrit au clavier, ce que `PreuveDeFrappe`
  sait déjà lire). Le reste du plan est fait : le tirage par bandes et la
  pochette du jour sont publiés.

**Fait le 2026-12-14, rayé d'ici** : les deux écarts entre la pochette et le
carnet (la carte ouverte y flotte au repos, et la ligne « Gardez le doigt
dessus pour l'incliner » y est, comptée une seule fois pour les deux écrans) ;
« Mots à Découvrir », qui tirait encore dans le tas et tire maintenant dans
les mêmes bandes que le mot du jour ; et la sortie de la fiche du Wierderbuch
(45.2.1). **Pas de sachet pour l'Adventskalenner** : tranché par le
propriétaire le 2026-12-14, la petite porte est déjà le geste d'ouverture et
un sachet par dessus ferait deux emballages l'un dans l'autre.

---

## Tranché

- **Renommer l'application** : fait le 2026-11-25 par une autre session, sous
  la forme **« De Lëtzebuerger Clavier »**, livrée dans la 41.1.8.
  `Lëtzebuerger` est la forme attributive invariable, ce qui évite la question
  de la déclinaison que posait « Lëtzebuergesch » : pas de `-e` à accorder.
  L'ancien nom ne subsiste dans aucun des cinq `strings.xml`, chaînes
  d'activation comprises.
