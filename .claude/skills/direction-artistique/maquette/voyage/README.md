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

Rien n'est encore dans l'appli. Décidé par le propriétaire le 1er janvier 2027 :
les neuf ponts restent (la route se prolonge au-dessus de la Gëlle Fra pour le
dernier). À trancher : la clarté de la nuit et le retour à l'heure réelle.
