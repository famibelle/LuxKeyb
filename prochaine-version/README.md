# La prochaine version, prête à assembler

Une version regroupera les nouveautés en cours dans plusieurs branches. Ce
dossier garde leurs textes, leurs traductions et leurs images jusqu'à ce
moment, **hors du CHANGELOG** : sur `main`, une entrée de CHANGELOG sans tag
publie la version aussitôt.

## Ce qu'elle contient (relevé du 1er janvier 2027)

| Fiche | Branche | Textes fr, en, de, pt | Image |
|---|---|---|---|
| `20-feu-artifice` | `claude/keen-carson-m43hfq` | oui | animée |
| `30-partage-carte` | `main` (PR #42) | oui | animée |
| `40-aide-icone` | `claude/modest-babbage-y8b863` | oui | sans |

La secousse par saison (84.4.0) et le bouton « Passer » d'Ouerwuert (84.5.0) n'y
sont pas : ils sont entrés dans `main` avec leur propre version. Le partage d'une
carte y était déjà : ces versions le livrent sans l'annoncer, la fiche `30`
l'annoncera. Les deux branches restantes se fusionnent sans conflit.

À savoir :

- Une branche qui porte déjà une entrée de CHANGELOG à un nouveau numéro publie
  cette version dès sa fusion dans `main`. Passer par une branche commune.
- `claude/modele-economique-piliers` n'a que des documents internes, rien à annoncer.
- `claude/epic-edison-9f21eq`, `claude/eloquent-mendel-fl4fzi` et
  `claude/dreamy-clarke-2pb4ik` n'apportent plus rien par rapport à `main`.

## En cours dans d'autres sessions (1er janvier 2027, 23 h 05)

| Nouveauté | Où | Publication prévue par sa session |
|---|---|---|
| Feux d'artifice, Nouvel An compris | « Passages dans l'eau de la vidéo », pas encore poussé | oui, ce soir |
| Le voyage : Ouerwuert y entre, Kräizwuert arrive plus tard | `claude/epic-mayer-buf33t`, poussé ; un petit commit peut suivre (Zuelwuert au niveau 3) | non, dans la version groupée |
| Plus d'ancien lion (échéance Google du 5 janvier) | `claude/modest-babbage-y8b863` | oui, à 3 h le 2 janvier |
| Wuertmix : les expressions de plusieurs mots se lisent d'un coup d'œil | `claude/gallant-bell-k3gr0k`, démarre à 3 h le 2 janvier | non |

- La fiche `20` ne parle que de la Fête nationale. La session des feux écrit ses
  propres textes, Nouvel An compris, et sa propre animation : les prendre à la
  place, ou supprimer la fiche si la version sort à part.
- De même, supprimer la fiche `40` si la correction du lion sort à 3 h.
- Écrire les fiches du voyage et de Wuertmix une fois leur code poussé.
- Proposé, sans réponse : au bilan, la fenêtre s'élargit pendant les confettis
  puis se resserre d'un coup (« Publication de la version 83.0.0 »).

### Textes du voyage : brouillon, à valider par Medhi avant d'en faire la fiche `50`

Section améliorations, écrits par la session du voyage. Traductions après accord.

- **Un voyage plus doux pour commencer** : Kräizwuert, où l'on écrit les mots de
  mémoire, n'arrive plus qu'au niveau 23 du voyage. Le niveau 2 est maintenant une
  partie de Wuertplaz, qui se joue sans connaître un mot de luxembourgeois.
- **Ouerwuert entre dans le voyage** : dès le niveau 7, des phrases à écouter et à
  remettre dans l'ordre. Sans connexion, la traduction remplace le son.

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

`visuels/` contient de quoi refaire les animations du partage et du feu d'artifice.
