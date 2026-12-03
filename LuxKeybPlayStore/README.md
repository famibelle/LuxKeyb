# LuxKeybPlayStore

Tout ce qui part vers la Play Console pour **de Lëtzebuerger Clavier**
(`com.potomitan.luxkeyboard`), plus le flyer imprimable. Rien ici n'entre dans
l'APK : ce dossier ne déclenche aucun build.

L'organisation est reprise du dossier Play Store créole de KreyolKeyb, depuis
retiré de ce dépôt. Ses contenus — presse guadeloupéenne, auteurs du corpus
kréyòl, bannières, captures — n'ont servi que de gabarit et **rien n'a été
repris tel quel** : tout est refait à partir des sources de ce dépôt-ci.

```
texts/
  fr-FR/ lb/ de-DE/       les textes à coller dans la Play Console, un
  en-US/ pt-PT/           dossier par langue de l'interface, un fichier
                          par champ (disposition fastlane supply)
  fichePlayStore.md       le reste du formulaire, et pourquoi ces textes
  aso_pack_10.14.0.md     titre, canaux, liens UTM, avis
graphics/
  build_graphics.py       fabrique tout ce qui suit
  feature-graphic/
    icone-et-presentation/  l'icône et l'image de présentation (+ sa source
                            HTML), communes à toutes les langues
    captures/<langue>/      les 8 captures de la Console, une langue par
                            dossier (fr-FR lb de-DE en-US pt-PT), nommées
                            d'après leur emplacement et ce qu'elles montrent
    hors-console/<langue>/  un visuel par jeu, deux du carnet et un de la voix,
                            pour le site et les réseaux, jamais envoyés à la Console
    captures-tablette/<langue>/  six captures 1920x1080 en paysage, à envoyer
                            à la fois dans « tablette 7 pouces » et « 10 pouces »
  captures-emulateur-pixel9/
    <langue>/             les écrans de l'application dans cette langue ;
                          les captures de clavier, communes, sont à la racine
  captures-emulateur-tablette/
    <langue>/             les six écrans tablette (émulateur Pixel Tablet,
                          2560x1600, paysage), clavier compris
  flyer-triptyque/        flyer A4 3 volets (HTML autonome + PDF)
```

## Refabriquer les images

```bash
cd graphics
python3 build_graphics.py              # les 8 fichiers, puis leur vérification
python3 build_graphics.py shots        # les captures seules, dans les 5 langues
python3 build_graphics.py tablette     # les captures tablette, dans les 5 langues
python3 build_graphics.py check        # vérifie sans rien refabriquer
```

Demande `google-chrome` et ImageMagick (`convert`). Les sources sont
`Logos/icone-touche-e-512.png` (la touche « Ë », voir `scripts/make_app_icon.js`) et les captures réelles de `graphics/captures-emulateur-pixel9/`.

Le flyer n'est pas géré par ce script : c'est un HTML autonome qui s'édite à la
main, images comprises (embarquées en base64). Pour le PDF :

```bash
cd graphics/flyer-triptyque
google-chrome --headless --disable-gpu --no-sandbox --no-pdf-header-footer \
  --print-to-pdf=Letzebuergesch_Clavier_flyer.pdf flyer_luxkeyb_source.html
```

## Deux pièges rencontrés en fabriquant tout ça

- **Chrome headless peint 87 px de moins que le `--window-size` demandé** (la
  hauteur de la barre de fenêtre) et laisse le bas de la page vide. D'où le
  rendu volontairement trop haut, puis recadré, dans `build_graphics.py`.
- **`@page{ size:297mm 210mm landscape }` est invalide** — c'est soit des
  dimensions, soit un mot-clé de format suivi de l'orientation, pas les deux.
  Chrome l'ignore silencieusement et sort du Letter portrait. Le flyer créole
  porte encore cette faute ; celui-ci déclare `size:297mm 210mm`.

## État

L'application est **en test fermé**, le palier des douze testeurs est atteint
depuis le 2026-09-09 (quatorze jours consécutifs acquis le 23), et la sortie
publique est programmée au 2026-09-28, cinq jours de marge ajoutés au-delà du
minimum Google (`docs/stats/testeurs.json`). Les textes sont prêts à coller, les images
prêtes à envoyer. Ce qui reste à faire est listé en fin de
`texts/fichePlayStore.md` (avant le passage en production) et de
`texts/aso_pack_10.14.0.md` (après) ; le point encore ouvert dans le premier
est l'e-mail à RTL.lu sur la redistribution des phrases de Wuertlück.

Une réserve connue : les textes luxembourgeois, allemands et portugais
doivent être relus par un locuteur natif avant publication.

Les captures sources (`graphics/captures-emulateur-pixel9/`, noms explicites) ont
été reprises le 2026-09-28 sur l'émulateur `pixel9` (1080 × 2424) sous la
29.2.0 : elles sont natives, rien n'est agrandi. Après un changement
d'interface, les recapturer au même endroit puis relancer
`python3 build_graphics.py shots`.
