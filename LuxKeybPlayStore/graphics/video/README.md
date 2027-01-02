# Vidéo de présentation

`Letzebuergesch_Clavier_presentation_<langue>.mp4` : environ 50 s, 1920 × 1080,
30 i/s, sans son, en **fr, lb, de, en et pt**. Elle sert au champ « Vidéo
YouTube » de la fiche Play Store, une fois mise en ligne sur YouTube (non
répertoriée ou publique, pas conçue pour les enfants, sans restriction d'âge,
monétisation coupée, intégration autorisée).

## Sans le lion (2026-12-06)

Google Play a refusé la fiche pour usurpation d'identité : le lion couronné
reprenait les armoiries de l'État. Les deux vidéos portent donc la touche
« Ë », le nom « De Lëtzebuerger Clavier » et **une bande bleue unie** à la
place de la bande tricolore, comme tout `graphics/`. La bande se règle à un
seul endroit par vidéo : `BASE` dans `panneaux.py`, `fond()` dans `reel.py`.

Une première reprise, le même jour, avait rhabillé les anciennes vidéos image
par image, si bien que les écrans de l'application y gardaient l'ancien nom
dans leur barre de titre. Ce n'est plus le cas : toutes les captures ont été
refaites sous la 42.1.1, dans les cinq langues, et les dix vidéos remontées
à partir d'elles.

Refaite le 2026-12-06 sous la 42.1.1, sur l'émulateur `pixel9`. Il ne filme pas
en temps réel (environ 3 images par seconde au mieux) : la vidéo est donc
montée image par image à partir de captures pilotées par `adb`, avec un disque
bleu à chaque appui. La dictée est reconstituée à partir de la vraie capture
de dictée (`captures-emulateur-pixel9/20-clavier-dictee-luxasr.png`), les mots
révélés un par un : l'émulateur ne peut pas entendre de voix.

## Les séquences

Chaque séquence est un dossier de captures plus un `log.json` des appuis ; les
captures ne sont pas versionnées (une centaine de PNG pleine taille).

| Dossier | Ce qu'on y voit | Langue |
|---|---|---|
| `frappe` | « ech hunn op der schueb », la puce « Schueberfouer », le mot suivant | aucune (Messages) |
| `accents` | « Lëtzebuergesch » écrit, puis l'appui long sur « e » | aucune |
| `dictee` | la bulle de dictée révélée mot à mot | aucune |
| `wb_<langue>` | Wierderbuch : « gromperekich », la liste, la fiche | une par langue |
| `jeux_<langue>` | Wuertsich, deux essais à Wuertriet, Wuertmix | une par langue |
| `carnet_<langue>` | la grille des cartes, puis une carte ouverte | une par langue |

`sequences.py` les enregistre (il remplace `drive.py`, dont les coordonnées de
touches dataient de la disposition Luxembourg) :

```bash
python3 sequences.py frappe                  # les trois communes
python3 sequences.py accents
python3 dictee.py
for l in fr lb de en pt; do
  for s in wb jeux carnet; do python3 sequences.py $s --langue $l; done
done
```

Il lit la position des touches et des puces dans la fenêtre du clavier
(`uiautomator dump --windows`) au lieu de les coder en dur : un changement de
disposition ne le casse plus.

**Avant de capturer**, sur l'émulateur :

- notre clavier par défaut (`ime set`), correcteur système coupé ;
- `lux_onboarding_prefs.xml` avec `onboarding_completed`,
  `visite_application_faite`, `visite_carnet_faite` et
  `activation_success_card_shown` à `true`, sinon la visite guidée ou la
  pochette « Moien » s'ouvre au milieu d'une séquence ;
- le carnet de démonstration dans `shared_prefs/carnet_cartes.xml`
  (46 cartes, 12 à revoir, 7/7 jeux). **Écrire le fichier application
  arrêtée**, et vérifier sa taille après le `push` : un fichier source vide
  écrase le carnet sans rien dire.

## Le montage

1. `python3 scenes.py` écrit `scenes_<langue>.json` : un seul découpage, cinq
   jeux de textes. Les textes reprennent mot pour mot les légendes des
   captures du Play Store (`build_graphics.py`) et le slogan des pages du
   site, déjà relus.
2. `python3 panneaux.py <langue>` rend les fonds (Chrome) en
   `fond_<langue>_NN.png`.
3. `python3 compose.py <langue>` assemble le MP4 (PIL et ffmpeg).

## Reel vertical (Instagram)

`Letzebuergesch_Clavier_reel_<langue>.mp4` : environ 25 s, 1080 × 1920 (9:16),
30 i/s, dans les cinq langues, avec une piste audio muette (la musique
s'ajoute dans Instagram). Accroche de 0,1 s, entière dès la première image :
elle sert de vignette, c'est là qu'on la voit, pas dans la lecture. On y
trouve le message et, dessous, le clavier qui propose « Schueberfouer ». Puis
suggestions, dictée, Wierderbuch, jeux, carnet, puis l'appel à télécharger :
badge Google Play, puis une barre de recherche qui tape « De Lëtzebuerger
Clavier ». Pas de « lien dans la bio » : la vidéo est publiée depuis un compte
personnel, elle doit se suffire à elle-même.

`python3 badges.py` rend les badges depuis `docs/assets/google-play-badge-*.svg`
(Chromium) ; le luxembourgeois reprend le badge français, Google n'en publie
pas en luxembourgeois.

Depuis le 2026-10-20, la scène de dictée du Reel est le motif retenu pour
toutes les créations, dessiné par `ÉcranDictée` dans `reel.py` (grand micro
rouge à halos qui pulse légèrement, phrase du LOD qui s'écrit mot à mot dans
sa bulle, 3,6 s).

`python3 reel.py <langue>` le refait. Depuis le 2026-12-06 il ne découpe plus
l'écran du téléphone dans la vidéo longue : il prend directement les captures
des dossiers ci-dessus, pleine résolution. Rien n'est placé sous y = 1640, où
Instagram pose la légende et les boutons.

## Vidéo de promotion

`Letzebuergesch_Clavier_promo_fr.mp4` et `_en.mp4` : 63 s, 1080 × 1920, 30 i/s.
Scénario validé le 2026-12-28, mot de la fin choisi par Medhi : sous « Le
luxembourgeois », « Écrivez-le. Parlez-le. Jouez avec. » Refaite le 2027-01-02
sous la 85.1.0 : Ouerwuert, la jauge qui éclate, la ville haute au bout du
voyage et les quatre séries de magazines. Tous les titres sont en deux
couleurs, noir puis bleu (`noires` : le nombre de lignes noires) ; ils sont
dans `TEXTES`, par langue. `python3 promo.py en` refait la version anglaise en
une minute environ ; `python3 promo.py en 12.5 31` écrit des images fixes de
contrôle.

Le site a une copie de la version française, à refaire après chaque rendu :
`docs/assets/video-promotion-letzebuergesch-clavier-fr.mp4` et son aperçu
`docs/assets/supports-video-promotion-1.jpg`.

**Sons de l'application, sans musique** : celles et ceux qui publient ajoutent
la leur. Les WAV de `sons/` sont rendus par le code de l'appli
(`carnet/Carillon.kt`) ; `sons/exporter.sh` les régénère si elle change.

Tous les écrans sont rendus par le code de l'application, sans téléphone ni
émulateur. Pour les refaire dans une langue, depuis `android_keyboard/` :

```bash
./gradlew :app:testDebugUnitTest --tests '*CapturePromo*' -Pplanche=<dossier> -PplancheCarnet -PplancheLangue=en
```

puis, d'ici :

```bash
python3 importer.py <dossier> en
python3 promo_voyage/rendre.py <dossier>/voyage en
python3 promo.py en
```

`importer.py` recadre et range les captures :

- `promo_wierderbuch/<langue>/` et `promo_wuertmix/<langue>/` ;
- `promo_ecrans/` : le clavier, le même dans toutes les langues
  (`clavier_NN.webp`, une image par geste, et `clavier.txt`, la place de chaque
  geste ; un mot est touché dès que le clavier le propose), et les films à
  30 i/s `fuedem`, `ouerwuert`, `sachet` et `jauge`, un par langue.

`promo.py` n'ajoute que le doigt bleu (avec sa traînée sur le clavier) et le
motif de la dictée. Deux choses ne sont pas de l'application : la conversation
au-dessus du clavier et les coupes dans la cérémonie de la carte très rare.

`promo_wuertduell/` : deux cartes de `cartes-imprimables/boite/rectos_52.pdf` et
le dos, sans leur fond perdu, en français comme les cartes imprimées.
`promo_table/` les pose sur une table en trois dimensions, avec la boîte de
départ de la boutique ; `rendre.js` (mode d'emploi en tête) refait
`promo_ecrans/table_<langue>.mp4`.

`promo_voyage/rendre.py` refait `promo_ecrans/voyage_<langue>.mp4` à partir de
la carte entière du voyage, capturée dans `<dossier>/voyage`. Le voyageur, ses
bulles et le tracé sur le côté ne sont pas de l'application : ils disent que la
carte est une image des progrès en luxembourgeois.

Les magazines viennent de `docs/magazine/`. Leurs consignes n'existent qu'en
français : la vidéo anglaise le dit.
