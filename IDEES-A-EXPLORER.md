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

## Tranché

- **Renommer l'application** : fait le 2026-11-25 par une autre session, sous
  la forme **« De Lëtzebuerger Clavier »**, livrée dans la 41.1.8.
  `Lëtzebuerger` est la forme attributive invariable, ce qui évite la question
  de la déclinaison que posait « Lëtzebuergesch » : pas de `-e` à accorder.
  L'ancien nom ne subsiste dans aucun des cinq `strings.xml`, chaînes
  d'activation comprises.
