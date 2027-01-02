# Maquettes de la carte « Mon voyage » (1er janvier 2027)

`index.html` s'ouvre dans un navigateur : un téléphone à faire défiler, avec la
lune et le soleil à toucher, puis chaque point en avant / après.

- `voyage.js` : `VueChemin.kt` et `VieDuChemin.kt` portés en canvas, en dp, pour
  411 dp de large. « avant » garde les défauts du code ; « apres » est la
  proposition. Les rivières y sont des fils (`nouvelles`, `tracer`, `fil`) : un
  nœud `{ pont: rang }` les fait passer d'équerre sous la route, et tout ce qui
  vit sur l'eau avance à la distance parcourue.
- `Voyage.controle('avec')` donne l'angle de chaque pont et le dégagement des
  jetons (`node -e "console.log(require('./voyage.js').controle('avec'))"`).
- `planche-actuelle.webp` : le vrai rendu de l'appli (Robolectric, hiver, jour).

**Dans l'appli depuis le 1er janvier 2027** (branche `claude/carte-voyage`).
Décidé par le propriétaire : les neuf ponts restent, celui de Huelmes compris,
tous d'équerre ; la nuit est la « Nuit claire » (0,45 / 0,56 / 0,68) ; après un
appui sur la lune ou le soleil, la carte revient à l'heure réelle au prochain
lever ou à la prochaine tombée du jour.

Où vit chaque chose : `Eaux.kt` (le tracé des rivières, les ponts, les
retenues), `VieDeLEau.kt` (ce qui bouge sur l'eau), `Ciel.kt` (le choix jour ou
nuit, la phase de la lune, la pastille), `VueChemin.empiler` (l'ordre des
couches). `voyage.js` a servi à les mettre au point : en cas d'écart, c'est
l'appli qui fait foi. `EauxDuCheminTest` garde les ponts d'équerre de 320 à
1280 dp.

## La ville haute (`stad.html`, `ville.js`)

Demandée par le propriétaire le 1er janvier 2027 pour la région Stad : le
palais, la place d'Armes, la cathédrale, le Bock et la Corniche (le tram,
essayé, a été retiré à sa demande ; celui de la Rout Bréck reste). Les six
étapes, la route et les ponts ne bougent pas ; seule l'Alzette se resserre au
pied du rocher (cours `ville` dans `voyage.js`). Validée par le
propriétaire le même jour et portée dans l'appli (`chemin/VilleHaute.kt`), qui
fait foi désormais. `VilleHauteTest` garde la route, les jalons, les noms et
l'Alzette à découvert de 320 à 1280 dp, et rend la région en images avec
`-Pplanche=<dossier>`.

**Redessinée le 2 janvier 2027** avec le propriétaire, directement dans
l'appli : `stad.html` et `ville.js` montrent l'ancienne ville. Ce qu'il a
demandé, à garder :

- un seul angle de vue pour le Bock, le pont et le rempart, qui se rejoignent
  au pied comme au sommet ; le rempart part en biais pour montrer son mur ;
- le pont porte une rue qui entre droit en ville, la Corniche s'en détache
  après lui, et il n'y a pas de sentier sur le Bock ;
- des arches sombres, avec le jour au fond du passage ;
- des maisons qui suivent des rues, en façades claires et peu de couleurs ;
- la matière des décors de cartes (grès, roche, ardoise), mais pas leur effet
  de carton découpé, qui trahirait le reste de la planche.
