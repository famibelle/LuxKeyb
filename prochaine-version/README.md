# La prochaine version, prête à assembler

Une version regroupera les nouveautés en cours dans plusieurs branches. Ce
dossier garde leurs textes, leurs traductions et leurs images jusqu'à ce
moment, **hors du CHANGELOG** : sur `main`, une entrée de CHANGELOG sans tag
publie la version aussitôt.

## Ce qu'elle contient (relevé du 1er janvier 2027)

| Fiche | Branche | Textes fr, en, de, pt | Image |
|---|---|---|---|
| `10-jauge-gouttes` | `claude/upbeat-cray-4va064` | oui, à relire par Medhi | animée |
| `30-partage-carte` | `main` (PR #42) | oui | animée |
| `40-aide-icone` | `claude/modest-babbage-y8b863` | oui | sans |
| `50-voyage` | `main` (b819245b) | oui, français validé par Medhi | animée |
| `55-ouerwuert-glisser` | `main` (PR #44) | oui, français validé par Medhi | animée |
| `56-ouerwuert-mots-relies` | `main` (PR #45) | oui, à relire par Medhi | animée |
| `60-phrases` | `main` (589316fe, 18a7f4f8) | oui, français validé par Medhi | sans |

La secousse par saison (84.4.0), le bouton « Passer » d'Ouerwuert (84.5.0) et les
feux d'artifice (84.6.0) n'y sont pas : ils sont entrés dans `main` avec leur propre version. Le partage d'une
carte y était déjà : ces versions le livrent sans l'annoncer, la fiche `30`
l'annoncera.

Restent à fusionner : `claude/upbeat-cray-4va064`, `claude/modest-babbage-y8b863` et
`claude/kind-johnson-v8bj12` (sans fiche encore). La session du voyage les a essayées
ensemble dans la nuit du 1er au 2 janvier 2027 : aucun conflit, suite verte avec les
retouches ci-dessous. `kind-johnson` a avancé depuis (6c4b10e5) : essai à refaire.
La goutte de la jauge avance l'horloge d'un test d'Ouerwuert : appliquer
`apres-fusion.patch` une fois les branches réunies.

Numéro proposé : **85.0.0**. Une pièce commune à tous les jeux monte le premier
nombre d'un cran, une seule fois, quel que soit le nombre de jeux touchés.

À savoir :

- Une branche qui porte déjà une entrée de CHANGELOG à un nouveau numéro publie
  cette version dès sa fusion dans `main`. Passer par une branche commune.
- `claude/modele-economique-piliers` n'a que des documents internes, rien à annoncer.
- `claude/epic-edison-9f21eq`, `claude/eloquent-mendel-fl4fzi` et
  `claude/dreamy-clarke-2pb4ik` n'apportent plus rien par rapport à `main`.

## En cours dans d'autres sessions (1er janvier 2027, 23 h 25)

| Nouveauté | Où | Publication prévue par sa session |
|---|---|---|
| Plus d'ancien lion (échéance Google du 5 janvier) | `claude/modest-babbage-y8b863` | oui, à 3 h le 2 janvier |
| Wuertmix : les expressions de plusieurs mots se lisent d'un coup d'œil | `claude/gallant-bell-k3gr0k`, démarre à 3 h le 2 janvier | non |
| Wuertmix : glisser les lettres, écouter le mot pour la moitié des points | `claude/kind-johnson-v8bj12` | inconnue |

- `kind-johnson` réunie à `main`, deux retouches :
  - `carnet/FicheComplete.kt`, `jouerMot` : écrire `surDebut = surDebut`, sinon l'appli ne
    compile pas (`main` a ajouté `surProgres` juste avant) ;
  - `GlisserLettreWuertmixTest.leMotGlisseSeVerifieSeul` : remplacer
    `assertTrue(memoire.trouve)` par
    `assertEquals(com.example.kreyolkeyboard.table.Perles.Etat.JUSTE, memoire.perles[0])`
    (horloge du simulateur, selon la session du voyage).
- `gallant-bell` et `kind-johnson` touchent les mêmes cases de Wuertmix : conflit probable.
- Supprimer la fiche `40` si la correction du lion sort à 3 h.
- Écrire la fiche de Wuertmix une fois son code poussé.
- Proposé, sans réponse : au bilan, la fenêtre s'élargit pendant les confettis
  puis se resserre d'un coup (« Publication de la version 83.0.0 »).

## Ajouter une nouveauté

Copier une fiche de `nouveautes/`, la numéroter selon sa place, écrire les
textes en français, anglais, allemand et portugais, et poser l'image dans
`docs/Screenshots/`. `section` vaut `nouveautes`, `ameliorations`,
`corrections` ou `confidentialite`. Le texte français suit un deux-points : il
commence par une minuscule. Puis :

```bash
python prochaine-version/assembler.py verifier
```

## Le jour de la version

1. Sur une branche partie de `main`, fusionner les branches du tableau, puis
   `git apply prochaine-version/apres-fusion.patch`.
2. Lancer toute la suite : `./gradlew testDebugUnitTest --rerun`.
3. `python prochaine-version/assembler.py version X.Y.Z` écrit le CHANGELOG et
   `build.gradle`. Une entrée du même numéro venue d'une branche est remplacée.
4. Relire, faire valider par Medhi, puis pousser sur `main` : la version se publie.
5. Une fois la release en ligne :
   `python prochaine-version/assembler.py page X.Y.Z`, puis un commit `docs(nouveautes)`.
6. Supprimer les fiches publiées. Le reste suit la skill `publierVersion`
   (suivi du build, AAB pour la Play Console).

`visuels/` contient de quoi refaire toutes les animations : partage, voyage,
glisser et mots reliés d'Ouerwuert, jauge.
