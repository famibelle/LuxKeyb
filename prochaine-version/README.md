# La prochaine version, prête à assembler

Une version regroupera les nouveautés en cours dans plusieurs branches. Ce
dossier garde leurs textes, leurs traductions et leurs images jusqu'à ce
moment, **hors du CHANGELOG** : sur `main`, une entrée de CHANGELOG sans tag
publie la version aussitôt.

## Ce qu'elle contient

La 85.0.0, publiée le 2 janvier 2027, a livré toutes les fiches d'avant. Elles
restent dans l'historique git, commit 88b47cd.

| Fiche | Branche | Textes fr, en, de, pt | Image |
|---|---|---|---|
| `10-wuertmix-expressions` | `claude/gallant-bell-k3gr0k` (61fd2d90) | oui, français à valider par Medhi | fixe, avant/après |

À savoir :

- Une branche qui porte déjà une entrée de CHANGELOG à un nouveau numéro publie
  cette version dès sa fusion dans `main`. Passer par une branche commune.
- `claude/modele-economique-piliers` n'a que des documents internes, rien à annoncer.
- `claude/epic-edison-9f21eq`, `claude/eloquent-mendel-fl4fzi` et
  `claude/dreamy-clarke-2pb4ik` n'apportent plus rien par rapport à `main`.

## En attente

- `claude/gallant-bell-k3gr0k` (61fd2d90) n'est pas encore dans `main`. À essayer
  sur un vrai téléphone : des cases de 25 dp environ, et une grande police.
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

1. Sur une branche partie de `main`, fusionner les branches du tableau.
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
