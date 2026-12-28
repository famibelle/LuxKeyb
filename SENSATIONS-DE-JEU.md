# Du formulaire au jeu : les sensations de jeu

Ouvert le 21 décembre 2026, après la série « table de jeu » (68.0.0 à 70.4.0).
Le propriétaire trouve que les sept jeux restent « dans un aspect formulaire ».
Ce document rassemble le diagnostic, ce qu'on a relevé dans une vidéo de
référence (image par image, et la bande son mesurée) et ce qu'on en retient
pour LuxKeyb. La maquette animée de Wuertlück en est la première application.

Rappel des règles déjà fixées par le propriétaire (GAMIFICATION-CARNET.md § 10) :
la récompense sert le progrès en luxembourgeois, pas la décoration ; une
mauvaise réponse est **neutre ou silencieuse** ; on fête les grands moments
du joueur.

## 1. Pourquoi les jeux font encore formulaire

1. **Le cycle « choisir, puis Suivant »** : le geste d'un questionnaire.
   Wuertlück = une phrase, quatre boutons, « Question suivante » : un QCM.
2. **Le retour est un texte** sous le plateau ; le plateau ne réagit pas.
3. **On coche des boutons** au lieu de manipuler des pièces.
4. **Silence et immobilité** : aucun son, presque pas de vibration.
5. **Des blocs empilés** (en-tête, pilule, progression, carte, boutons) comme
   une page de réglages ; le plateau n'a qu'une part de l'écran.

## 2. La vidéo de référence (21 décembre 2026)

Enregistrement d'écran de 92 s fourni par le propriétaire : une partie
complète d'un jeu de mots cachés sur le web (grille 10 × 10, 10 mots, en
français), du premier mot à l'écran de fin. Analysée à 1 image/s, puis à
5–10 images/s autour des moments forts ; la bande son décomposée en notes
(FFT par fenêtres de 40 ms). On en retient les **mécaniques**, pas l'habillage :
LuxKeyb garde sa table de jeu, ses couleurs et ses propres sons.

### 2.1 Ce qu'on voit

| Moment | Ce qui se passe à l'écran | Durée |
|---|---|---|
| Plateau au repos | Chaque lettre est une petite tuile carrée arrondie, cernée d'un filet clair, lettre grasse ; la grille est posée sur une carte blanche. | — |
| Sélection en cours | Une **gélule** orange pâle (coins entièrement ronds) s'étire sous le doigt d'une case à l'autre, au lieu de colorer les cases une à une. | le temps du geste |
| Mot trouvé | La gélule vire au **vert menthe vif** un court instant… | ≈ 0,2 s |
| | …puis les cases du mot prennent **une couleur pastel propre à ce mot** (jaune, rose, vert anis, lilas, orange, menthe, bleu ciel…), lettres dans la teinte foncée de la même famille. À la fin, la grille est un patchwork coloré : on voit son travail. | définitif |
| | Une **étiquette rouge** portant le mot surgit au-dessus de lui et **monte en s'effaçant**. | ≈ 0,8 s |
| | Dans la liste, la puce du mot prend la **même couleur** que dans la grille et se **barre**. | définitif |
| En-tête | Compteur « 9/10 » (le chiffre trouvé en vert gras), chronomètre, « Nouveau puzzle », ampoule d'indice avec le nombre restant (3 → 0). | — |
| Indice | Un rond orange plein se pose sur la **première lettre** d'un mot non trouvé ; la puce du mot s'éclaire en jaune dans la liste ; l'ampoule décompte. | jusqu'au mot trouvé |
| Erreur (sélection fausse) | Rien : la gélule disparaît. Pas de rouge, pas de son. (La précision finale de 63 % prouve qu'il y en a eu.) | — |
| Fin de partie | Le dernier mot trouvé, le fond s'assombrit et une **fenêtre** monte, sous une **pluie de confettis** multicolores (rectangles, ronds) qui tombent en tournoyant. | confettis ≈ 3 s |
| | Un **trophée** dans un carré jaune pâle, « Puzzle terminé ! » en rouge, « Bravo ! ». | — |
| | Deux **badges** : « Série de 1 jours ! » (flamme, orange) et « Nouveau record ! » (éclair, vert). | — |
| | Quatre **tuiles de statistiques**, chacune avec son icône de couleur : Temps (horloge bleue), Indices utilisés (ampoule orange), Précision (étincelle verte), Score (trophée violet). | — |
| | Trois actions : « Voir la relecture » (rejouer la partie en accéléré), « Partager », « Nouveau puzzle ». | — |

### 2.2 Ce qu'on entend (mesuré)

Deux sons seulement, tous deux **tonals, en do majeur**, timbre de cloche douce
(harmoniques à l'octave et à la double octave) :

| Son | Quand | Notes mesurées | Durée |
|---|---|---|---|
| **Mot trouvé** | à chacun des 10 mots, toujours **identique** | arpège montant très rapide **do5 → fa5 → sol5 → do6** (≈ 0,3 s), puis l'accord do–sol–do qui **sonne et s'éteint** | ≈ 1,6 à 2 s, déclin régulier de ≈ –15 dB à –40 dB |
| **Indice** | à l'usage de l'ampoule | **glissando** do5 → ré5 → mi5 → fa5 → sol5 en ≈ 0,25 s, qui finit en **scintillement aigu** si6 / ré7 | ≈ 0,8 s |

Et **aucun son** pour : le toucher, la sélection en cours, l'erreur, l'ouverture
de la fenêtre de fin (le dernier « mot trouvé » sert de fanfare). Un silence
complet entre les sons (fond numérique à zéro) : pas de musique d'ambiance.

### 2.3 Ce qu'on en retient pour LuxKeyb

| Idée de la vidéo | Ce qu'on en fait chez nous | Jeux |
|---|---|---|
| Le mot trouvé prend **sa** couleur, et la garde | Le plateau se colore à mesure : on voit son travail. Chez nous la teinte peut venir de la **catégorie** du mot (nature, temps, famille…), ce qui apprend quelque chose en plus. | Wuertsich, Kräizwuert, Wuertplaz |
| La gélule de sélection | Remplacer la coloration case par case de Wuertsich par une gélule qui s'étire sous le doigt. | Wuertsich |
| L'étiquette qui monte | Une bulle « **mot · traduction** » qui monte et s'efface : la récompense **est** la leçon. | tous |
| Même liste, même couleur, barrée | La liste de mots se lit comme un tableau de chasse. | Wuertsich, Kräizwuert |
| Un son bref en majeur, timbre cloche | Notre carillon de bonne réponse ; **il monte d'un demi-ton à chaque combo** (la vidéo garde toujours le même : on fait mieux). | tous |
| Un son distinct pour l'indice / le joker | Un glissando court qui finit en scintillement. | jokers |
| L'erreur silencieuse | Confirme la règle du propriétaire : aucun son d'erreur, aucune couleur rouge. | tous |
| Indice = la première lettre | Déjà proche de nos jokers ; garder l'idée « on montre où commencer ». | Wuertsich, Kräizwuert, Wuertriet |
| Fenêtre de fin, confettis, tuiles de stats | Fin de manche : étoiles, puis tuiles **Précision · Score · Mots nouveaux · Série**, badges « Nouveau record » et « Série de n jours ». | tous |
| « Voir la relecture » | Chez nous : **« Relire les phrases »**, la manche repasse avec les mots en place et leur traduction. Révision gratuite. | Wuertlück, Zuelwuert |
| Chronomètre | **Non par défaut** : la pression du temps nuit à l'apprentissage. Au plus, un temps affiché à la fin, sans compte à rebours. | — |
| « Partager » | Déjà la carte du carnet ; possible plus tard pour le bilan d'une manche. | — |

Ce qu'on **ne reprend pas** : leur mise en page de page web (titre, publicité,
pied de page), leur rouge de titre, leurs icônes. LuxKeyb a sa table de jeu.

## 3. Le plan, par ordre d'effet

1. **Plus de bouton « Suivant »** : après une bonne réponse, le plateau
   réagit (< 1 s) et la question suivante arrive seule. Le bouton ne reste
   que s'il y a une explication à lire.
2. **Des pièces, pas des boutons** : glisser ou toucher une tuile, qui vole
   à sa place.
3. **Chaque toucher a une réponse** : la tuile s'enfonce, vibration courte,
   score qui défile, gerbe, carillon de combo qui monte ; erreur neutre.
4. **Une manche avec une forme** : chemin des niveaux → manche courte avec
   objectif → fin avec étoiles, stats et mots versés au carnet.
5. **Le plateau en plein écran** : onglets masqués, en-tête fin, pièces sous
   le pouce.

À trancher plus tard avec le propriétaire (identité) : une police « jeu »
pour les grandes lettres, un compagnon qui réagit aux grands moments.

## 4. La maquette animée de Wuertlück

Première application des points 1 à 4, avec les idées de la vidéo (bulle
« mot · traduction », carillon en do majeur, scintillement du joker, fin avec
confettis et tuiles de statistiques, « Relire les phrases »). Cinq vraies
phrases du corpus (LuxAlign, LETZ) avec leurs traductions de l'appli.
Prototype jouable dans le navigateur, avec une démonstration commentée.
Les fichiers de travail sont hors du dépôt ; la maquette est publiée comme
page privée du propriétaire.

## 5. Ce qui est dans l'appli (Wuertlück, 70.5.0 à 70.7.0)

La maquette est passée dans l'appli en trois versions, sans rien retirer des
mécaniques déjà là (combo, bonus surprise, joker, chemin, encore un coup,
pochette, étoiles).

- **70.5.0, la table** : quatre tuiles de bois (`table/TableDeJeu.tuileBois`)
  qu'on glisse ou qu'on touche (`table/Glisser.kt`) jusqu'au trou creusé dans
  la phrase (`table/Trou.kt`, un `ReplacementSpan` de la largeur du plus long
  mot, pour que la ligne ne bouge pas). Une tuile qui n'entre pas s'éteint,
  sans son, et l'on réessaie : un mot trouvé après un essai complète la
  phrase sans point, carte ni combo. Plus de bouton « Suivant » pendant la
  manche : la phrase suivante arrive seule (1,5 s, plus si une pastille ou
  une annonce est à lire), un toucher sur la table l'appelle plus tôt. Des
  perles (`table/Perles.kt`) remplacent la barre de progression.
- **70.6.0, la récompense** (`table/Gerbe.kt`) : une gerbe de paillettes
  jaillit du trou, les points gagnés s'envolent jusqu'au compteur du combo,
  la bulle « mot · traduction » sort du mot. Le carillon du mot trouvé monte
  d'un demi-ton par bonne réponse d'affilée, jusqu'à la quinte
  (`Carillon.motTrouve(transposition)`). Le joker scintille et ses tuiles
  tombent en miettes. Rien de tout cela en animations réduites.
- **70.7.0, la fin de manche** : le bilan commun (`carnet/BilanPartie.kt`)
  reçoit, pour Wuertlück seulement, trois cases de chiffres (précision des
  tuiles posées, points du combo, meilleure série), la pastille « Nouveau
  record », une pluie de confettis quand au moins une étoile s'allume, et
  « Relire les phrases », qui rouvre les phrases complétées avec le sens du
  mot. **Pas de « série de jours »** : la maquette en montrait une, elle est
  écartée (`GAMIFICATION-CARNET.md`, rien ne sanctionne l'absence).

- **78.0.0, la pause** (`table/PauseTraduction.kt`, `table/PileDePhrases.kt`) :
  la phrase suivante n'arrive plus en 1,5 s. La phrase entière et sa
  traduction officielle restent l'une sous l'autre, de 7 à 15 s selon leur
  longueur (4 s + 0,3 s par mot), et le bouton « Phrase suivante » se vide
  avec le temps. Toucher la phrase arrête le décompte pour de bon ; un mot
  souligné dit son sens et s'éclaire dans les deux phrases, seulement si ce
  sens se lit dans la traduction. La carte lue rejoint une pile, que
  « Relire les phrases » rouvre avec les traductions. Avec un lecteur
  d'écran, seul le bouton fait avancer.

## 6. Wuertsich, le jeu de la vidéo (70.8.0 à 70.10.0)

Wuertsich est un jeu de mots cachés, comme la vidéo : il en reprend le plus.

- **70.8.0, le surligneur** (`wordsearch/Gelule.kt`) : le tracé est une
  gélule orange pâle, translucide, qui s'étire sous le doigt ; un mot trouvé
  la fait virer au vert menthe un instant, puis ses lettres prennent la
  couleur du mot (`CouleursDesMots`, huit paires pastel et encre, 5,34:1 au
  moins), reprise dans la liste où le mot se barre. Un mot déjà trouvé ne se
  compte plus deux fois.
- **70.9.0, l'étiquette et l'indice** : le bandeau gris laisse place à
  l'étiquette « MOT · sens » qui surgit au-dessus du mot et monte en
  s'effaçant (`Gerbe.etiquette`) ; les points filent de sous le mot au score.
  Le carillon monte d'un demi-ton par mot de la grille. Deux indices par
  grille entourent d'orange la première lettre d'un mot (`Gelule.reperes`),
  avec leur son (`Carillon.indice`, la gamme glissée de la vidéo resserrée
  dans les 400 ms des sons de jeu) ; le mot indiqué rapporte la moitié de ses
  points, pas moins de carte.
- **70.10.0, le bilan** : après la pochette, le bilan commun avec les points
  de la grille, des confettis et trois cases (précision des tracés, indices
  pris, mots trouvés). Pas de chronomètre ni de série de jours.

## 7. Les cinq autres jeux (71.1.0 à 71.5.0)

Une version par jeu, avec les pièces de Wuertlück et de Wuertsich. Partout :
l'erreur est neutre (ni rouge, ni croix, ni son : `Geste.ESSAI_RATE` est
muet), le carillon du mot trouvé monte d'un demi-ton par réussite d'affilée,
et le bilan commun reçoit ses cases de chiffres, la pastille « Nouveau
record » et des confettis dès qu'une étoile s'allume.

- **71.1.0, Zuelwuert** : les quatre orthographes sont des tuiles de bois
  qu'on glisse ou qu'on touche jusqu'à la fente creusée sous le compteur.
  Une tuile qui n'entre pas se dandine et s'éteint ; le nombre trouvé, le jeu
  dit ce qui clochait dans l'essai, puis la décomposition. Gerbe, points qui
  s'envolent au combo, perles, question suivante qui vient seule (plus
  longtemps quand le compteur roule ou que la règle d'Eifel se joue ; un
  bouton avec TalkBack). Bilan : précision, points, meilleure série, et
  « Relire les nombres ».
- **71.2.0, Kräizwuert** : chaque mot trouvé garde sa couleur pastel dans la
  grille (`CouleursDesMots` sans le rose, qui est celui du mot choisi), et sa
  définition se barre dans la même couleur. Gerbe et étiquette « mot ·
  définition ». Une lettre fausse est grise. Deux indices par grille écrivent
  la prochaine bonne lettre du mot choisi (`CrosswordSession.indice`). Bilan :
  précision des mots, indices pris, mots trouvés.
- **71.3.0, Wuertplaz** : un mot se glisse du doigt jusqu'à sa place
  (`Glisser.brancherLibre`, le glisser à cibles multiples : c'est l'appelant
  qui vise), l'emplacement visé s'appuie, un mot lâché sur une case qui n'en
  veut pas se dandine et revient. Toucher puis viser fait voler la tuile.
  Couleur par mot gagné (sans la menthe, qui est celle des emplacements
  possibles), gerbe, étiquette « mot · sens ». Bilan : reprises, meilleure
  série, mots.
- **71.4.0, Wuertmix** : plus de bouton « Valider », le mot se vérifie à sa
  dernière lettre. Faux, il se secoue et se vide ; juste, ses tuiles passent
  au vert, la gerbe jaillit, les points volent au combo, la bulle du sens
  montre le mot. Le suivant vient seul ; des perles, dorées après un essai ou
  un indice. Bilan : précision, points, meilleure série.
- **71.5.0, Wuertriet** : à l'arrêt des rouleaux, chaque lettre bien placée
  joue une note de la gamme pentatonique de do (`Geste.LETTRE_JUSTE`,
  `Carillon.noteJuste`) : un mot presque trouvé s'entend monter, sans jamais
  une dissonance. Gerbe et étiquette sur le mot trouvé. Un indice par partie
  donne la première lettre. Les refus (longueur, mot inconnu) passent au gris.
  Bilan : essais, série, indice pris, et le mot avec son sens.

Les sept jeux partagent désormais la table, la récompense et la fin. Ce qui
reste du plan de § 3 : le point 5, le plateau en plein écran, et les deux
questions d'identité à trancher avec le propriétaire.
