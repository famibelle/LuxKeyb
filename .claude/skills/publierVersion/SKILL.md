---
name: publierVersion
description: Publier une version du Lëtzebuergesch Clavier (LuxKeyb) de bout en bout, c'est-à-dire les tests, l'entrée du CHANGELOG, le versionCode, les commits, le tag, le suivi du build GitHub, les notes de release, la page Nouveautés traduite et le rappel de l'AAB pour la Play Console. À utiliser dès que Medhi dit « commit, tag et pousse », « publie une version », « fais un patch », « sors la X.Y.Z », « release », ou demande de corriger les notes d'une release ou de mettre à jour la page Nouveautés.
---

# Publier une version

On ne committe et on ne pousse **que quand Medhi le demande**. « Commit et pousse » ne veut pas dire « tag » : la version se fait quand il dit « publie », « tag » ou « patch ».

## 1. Avant de toucher à git

- **Être sur `main`.** Une autre session travaille parfois dans le même dossier et change de branche : `git branch --show-current` juste avant chaque commit et avant le tag, pas seulement en début de session.
- **Fichiers qui ne sont pas à nous.** Une autre session laisse souvent `SuggestionEngine.kt` modifié et `BancEfficaciteTest.kt` non suivi. Ne jamais les ajouter : `git add` fichier par fichier, jamais `git add -A` ni `git commit -a`. Vérifier `git diff --cached --stat` avant de committer.
- **`CLAUDE.md` est local**, ignoré par git : ne jamais le forcer dans un commit.
- **Tests** : depuis `android_keyboard/`, `./gradlew testDebugUnitTest`. Ajouter `--rerun` si un asset a été régénéré : les tests d'assets lisent `src/main/assets/` par `File`, Gradle ne le voit pas et rejoue un ancien résultat vert (c'est ce qui a fait échouer deux fois le tag 37.2.0 en CI).
- JDK 17 : `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` si le shell est resté sur le 11.

## 2. La version

**Numéro** (règle de Medhi, 20 décembre 2026, à partir de la 47.0.0) :

- **X, le majeur** : +1 pour chaque jeu modifié ou ajouté. Une pièce commune à plusieurs jeux (le bilan de fin de partie, la pochette) compte une seule fois.
- **Y, le mineur** : +1 pour chaque fonction ajoutée ensuite dans ce même jeu ; il repart à 0 quand X monte.
- **Z, le patch** : une correction.
- Exemple : Wuertsich reçoit le tube néon, 47.0.0 ; la traduction dans sa liste, 47.1.0 ; une correction du néon, 47.1.1 ; Wuertmix ensuite, 48.0.0.
- Une version par jeu ou par fonction, publiée au fur et à mesure (voir « Pas de tag à pousser »).
- Hors des jeux (clavier, dictionnaire, carnet), sans autre consigne : mineur pour une fonction nouvelle, patch pour une correction.

**`android_keyboard/CHANGELOG.md`**, une entrée en tête, juste sous l'avertissement sur la base commune :

```markdown
## [37.7.6] - 2026-10-21

### ✨ Améliorations

- **Ce que l'utilisateur gagne, en gras** : la suite en une phrase.

### 🐛 Corrections

- **Ce qui marche maintenant** : ce qui n'allait pas, dit simplement.
```

- Écrit pour l'utilisatrice de référence (la maman de Medhi) : **ce qu'elle voit ou gagne**, jamais le nom d'une classe, d'un fichier ou d'un algorithme. Pas de corpus, n-grammes, LOD, Bloom, IME.
- Pas de tiret cadratin ; espaces insécables dans les guillemets français et avant « ? », « ! », « : ».
- Sections habituelles : `✨ Améliorations` ou `✨ Nouveautés`, `🐛 Corrections`, `⚡ Rapidité`, `🔒 Confidentialité`. Sur la page Nouveautés, le gras de tête de chaque puce devient le titre de sa carte : toujours commencer une puce par `**…**`.
- La page traduit un titre de section soit par la traduction de la version (`titre`), soit par le glossaire `_sections` des fichiers de traduction. Les traductions écrites jusqu'ici donnent toujours `titre` : faire pareil.
- Le CHANGELOG est la source de la release GitHub **et** de la page Nouveautés : ce qu'on y écrit est public deux fois.

**`android_keyboard/app/build.gradle`** : `versionName "X.Y.Z"` et `versionCode` = X × 10000 + Y × 100 + Z (37.7.6 → `370706`). Les deux, toujours.

## 3. Commits et tag

1. **Le commit de la fonction**, s'il n'est pas déjà fait : `feat(zone): …`, `fix(zone): …`, `docs(zone): …`, message en français, corps qui dit le pourquoi et comment ça a été vérifié (« Vérifié sur le A21s »).
2. **Le commit de version**, qui ne touche que `CHANGELOG.md` et `build.gradle` : `chore(release): version X.Y.Z`.
3. **Pousser `main`** : `git push origin main`. C'est tout : le workflow voit qu'aucun tag `vX.Y.Z` n'existe pour la version en tête du CHANGELOG, et la release le crée elle-même sur le commit poussé (job `release-info`, depuis le 20 décembre 2026).

Chaque message se termine par les lignes d'attribution que donne la session (`Co-Authored-By`, `Claude-Session`).

### Pas de tag à pousser

La session de Claude ne peut pas pousser de tag : le proxy refuse `git push` d'un tag (403) comme la création par l'API. C'est pourquoi le workflow crée le tag lui-même. Un tag poussé à la main depuis l'ordinateur de Medhi marche toujours, comme avant.

Chaque run lit le CHANGELOG **de son propre commit** (plus `main`) : on peut pousser plusieurs versions coup sur coup sans attendre la fin du build de la précédente. Seule la version la plus haute devient « latest », celle que sert le bouton de téléchargement du site, même si les builds finissent dans le désordre.

Les notes d'une release reprennent **toutes les sections du CHANGELOG plus récentes que la dernière release**, chacune sous son titre. Si le build d'une version échoue, elle n'a jamais sa release : la suivante porte ses notes (vécu de 47.0.0 à 50.0.0, quand le LOD du 18 décembre 2026 a désaligné les actifs, voir la skill regenererDictionnaire).

Conséquence à garder en tête : **tout push sur `main` dont le CHANGELOG annonce une version sans tag publie cette version**. Ne pas pousser une entrée de CHANGELOG avant que la version soit prête.

### D'où viennent les données du build

Rien à faire : `Dictionnaires/preparer_sources.sh` choisit, dans cet ordre.

1. **Le cache du jour** : les sources (LOD, ZLS, Hugging Face) sont téléchargées une fois par jour, heure de Luxembourg. Les builds suivants ne touchent plus au réseau.
2. **Les sites**, au premier build de la journée.
3. **Le dernier cache**, si un site est en panne : avertissement « Sources du AAAA-MM-JJ » en tête du run, tout est régénéré quand même.
4. **Les données du dépôt**, sans aucun cache (GitHub efface ceux qui n'ont pas servi depuis 7 jours) : avertissement « Données du dépôt », rien n'est régénéré et le banc de frappes est sauté.

Signaler à Medhi les avertissements 3 et 4, puisque la version n'a pas de données fraîches. Pour reprendre le jour même une source corrigée, supprimer le cache `sources-…` du jour (Actions, Caches) avant de relancer. Ne plus inscrire de version à la main dans le workflow. Une erreur de nos scripts, elle, fait toujours échouer le build.

### Suivre le build

Lancer en arrière-plan et être prévenu à la fin (le run met une quinzaine de minutes) :

```bash
sleep 15; r=$(gh api "repos/famibelle/LuxKeyb/actions/runs?head_sha=$(git rev-parse HEAD)" -q '.workflow_runs[] | select(.name | test("Build")) | .id' | head -1); echo "run=$r"
until s=$(gh run view $r --json status,conclusion -q '.status+" "+.conclusion'); [[ $s == completed* ]]; do sleep 60; done
echo "$s"; gh release view vX.Y.Z --json assets -q '.assets[].name'
```

Une release réussie porte `LetzebuergeschClavier-Release-vX.Y.Z.aab` et `.apk`, les mêmes en Debug, et `LetzebuergeschClavier-latest.apk`. En cas d'échec : `gh run view <id> --log-failed | tail -50`, et le dire à Medhi avec la sortie.

Rappel : un commit qui ne touche que `docs/` ne lance aucun build (le workflow filtre sur `android_keyboard/`, `Dictionnaires/` et `.github/`).

## 4. Corriger les notes d'une release

Le `gh` installé n'a pas de `release edit`. Passer par l'API :

```bash
id=$(gh api repos/famibelle/LuxKeyb/releases/tags/vX.Y.Z -q .id)
gh api -X PATCH repos/famibelle/LuxKeyb/releases/$id -f body="$(cat notes.md)"
```

Utile quand Medhi veut que la dernière version résume plusieurs patchs, notamment ceux restés sans release.

## 5. La page Nouveautés

Elle se fait **après** la release, par un commit `docs(nouveautes): …` poussé **directement sur `main`**, sans branche ni PR.

1. **Image** (facultative mais attendue pour une nouveauté visible) dans `docs/stats/nouveautes-medias.json`, clé = la version :
   ```json
   "37.7.5": {"images": [{"image": "Screenshots/lux_xxx.gif", "alt": "…", "legende": "…"}]}
   ```
   - `alt` décrit **chaque écran**, numéroté, pour qui ne voit pas l'image ; `legende` est une phrase.
   - Chemins relatifs à `docs/`. Les GIF vivent dans `docs/Screenshots/`.
   - **Toute carte visible sur une image fixe porte le filigrane « LuxKeyb »** (`filigrane()` de `docs/scripts/filigrane_cartes.py`). **Pas de filigrane sur les GIF animés** (Medhi, 2026-12-13).
2. **Traductions** dans `docs/stats/traductions/nouveautes-{en,de,pt}.json`, une clé par version : `intro`, `sections` (même nombre de sections et de points, dans le même ordre que le français), et le texte des `images` (`alt`, `legende`). Une version absente ou de forme différente s'affiche en français, avec un avertissement : ce n'est pas une erreur, mais ce n'est pas fini.
3. `python docs/scripts/generate_nouveautes.py` : il écrit `docs/stats/nouveautes*.json` et `historique.json`.
   **Chaque version porte le lien vers sa release GitHub** (`…/releases/tag/vX.Y.Z`, demande de Medhi du 2026-12-21) : le générateur l'ajoute de lui-même, la page l'affiche sous la version (« 📦 La release vX.Y.Z sur GitHub », traduit dans chaque `nouveautes-xx.html`). Ne publier la page qu'après le build vert de la release, pour que le lien ne mène jamais à une page vide ; une version qui n'aura jamais de release va dans `VERSIONS_SANS_RELEASE` du générateur.
4. Vérifier le rendu en local avec Chrome sans interface, en français et dans une langue traduite.
5. Les traductions lb, de et pt sont écrites par Claude : le dire à Medhi.

## 6. Après

- **Rappeler à Medhi d'envoyer l'AAB** (`LetzebuergeschClavier-Release-vX.Y.Z.aab`, sur la release GitHub) sur la Play Console. Claude n'y a pas accès.
  La note du Store, les canaux et l'envoi automatique : skill `publierPlayStore`.
  Elle n'est pas le CHANGELOG et se reprend d'une version à l'autre par défaut.
- Mettre à jour `CLAUDE.md` (local) si le fonctionnement a changé, et la mémoire si une décision de Medhi a été prise en route.

## Liste de contrôle

- [ ] Sur `main`, juste avant le commit et le tag.
- [ ] Ni `SuggestionEngine.kt` ni `BancEfficaciteTest.kt` dans `git diff --cached --stat` (s'ils appartiennent à une autre session).
- [ ] Tests verts (`--rerun` si un asset a bougé).
- [ ] CHANGELOG en mots de tous les jours ; `versionName` et `versionCode` à jour.
- [ ] Run suivi jusqu'au bout, release vérifiée (tag créé par le workflow).
- [ ] Page Nouveautés : image, `alt`, traductions en/de/pt, lien vers la release GitHub, cartes filigranées sur les images fixes, GIF sans filigrane.
- [ ] Rappel de l'AAB.
