# Modèle économique : l'objectif de chiffre d'affaires de la saison 1

Note du 1er novembre 2026, mise à jour le 29 décembre 2026 (les quatre
piliers), tenue par la skill `business-modele`
(`.claude/skills/business-modele/`). À la racine, elle n'est publiée ni sur le
site ni dans l'APK. Les chiffres viennent de
`python3 .claude/skills/business-modele/scripts/modele.py --plan` : ce sont des
**estimations sans devis**, à refaire dès qu'un devis, une charge réelle ou un
tarif d'animation est connu.

---

## 1. La proposition

**Objectif de la saison 1, d'ici la Fierkelsmaart (avril 2027) : 5 000 € de
chiffre d'affaires.**

Pourquoi 5 000 € :

- Ce montant couvre **l'équilibre même dans le cas pessimiste** (4 935 €) : le
  lancement, le premier tirage et un an de charges sont payés.
- Dans le cas favorable, il atteint déjà **le palier de sécurité** (4 185 €) :
  une réserve paie le tirage suivant, et personne n'avance d'argent de sa poche.
- C'est à peu près ce que rapporte **le premier tirage vendu en entier**
  (500 boîtes × 9,90 € = 4 950 €). Ça se mesure facilement : on vend ce tirage.

Exemple de répartition, à ajuster :

| Recette | Volume | Chiffre d'affaires |
|---|---|---|
| Boîtes (départ et extension) à 9,90 € | 300 | 2 970 € |
| Animations payées par les communes | 10 à 200 € | 2 000 € |
| **Total** | | **4 970 €** |

Sur 10 à 15 stands et animations, cela fait **20 à 30 boîtes par événement**.
Le tarif de 200 € par animation est une **hypothèse** : il se fixe en demandant
aux communes ce qu'elles paient d'habitude.

### Décisions de prix du 2026-11-27 (propriétaire)

- **La collection complète, les quatre boîtes : 34,90 €** au lieu de
  4 × 9,90 € = 39,60 € (4,70 € d'économie, −12 %). Coût offset estimé 12 à
  18 € (4 × 3 à 4,50 €) : marge directe 16,90 à 22,90 €. La boîte seule reste
  l'entrée la moins chère. À ne pas confondre avec le coffret complet de
  248 cartes à 29 € (skill business-modele § 2), prévu plus tard.
- **Le présentoir de comptoir** (12 boîtes, 3 de chaque sorte) : **sur
  demande**, sans prix affiché tant que le tarif revendeur n'est pas fixé.
- Reporté dans `docs/precommande.html` et `docs/commander.md`. À aligner :
  skill business-modele § 2, `BOUTIQUE-CARTES.md` § 5, skill imprimeur § 7.

### Financement participatif (mis de côté le 2026-11-28)

Le propriétaire veut financer le tirage par une campagne sur une plateforme
de financement participatif, au nom de l'asbl une fois créée. Notes,
maquette validée et décisions à prendre : [`CAMPAGNE-FINANCEMENT.md`](CAMPAGNE-FINANCEMENT.md).

### Produits dérivés (pistes du 2026-11-28, rien de décidé)

Calendrier éphéméride, bloc « Wuert vum Dag », mug ardoise, poster à gratter
des 208 mots, carnet, enveloppe mensuelle de 30 cartes : chaque objet apporte
un mot nouveau chaque jour et renvoie vers l'appli ou les cartes. Notes,
séries écartées et décisions à prendre : [`MERCHANDISING.md`](MERCHANDISING.md).

### Les quatre piliers (décisions du propriétaire, 2026-12-29)

> **L'application restera toujours gratuite** : ni prix, ni achat intégré, ni
> publicité. L'argent vient de quatre piliers.

| Pilier | D'où vient l'argent | Compte dans le palier 1 quand… |
|---|---|---|
| **A. Les cartes** | boîtes, pochettes, coffret, lots école | elles sont payées ou précommandées |
| **B. Les animations** | communes, bibliothèques, maisons relais | un bon de commande est signé |
| **C. Les espaces publicitaires des magazines** | annonceurs de *Wuertschatz* (PDF, EPUB, exemplaires d'animation) | un bon d'insertion est signé |
| **D. Le financement de l'asbl** | subventions, mécénat, sponsors, dons | le montant est notifié par écrit |

- **A et B sont les deux seuls piliers de l'exemple de répartition ci-dessus**
  (2 970 € + 2 000 €). C et D s'y ajoutent quand ils sont signés ou notifiés ;
  ils ne sont pas dans le chiffre de 5 000 €.
- **L'asbl existe** (RCS F16068, 2026-12-14) : elle peut recevoir des
  subventions, du mécénat, des sponsors et des dons. Les dons ne sont déductibles
  des impôts du donateur que si l'organisme est agréé (skill
  `recherche-financement` § 2) : ne pas le promettre.
- **Un sponsor peut mettre son logo** sur la carte, sur la boîte ou ailleurs
  (propriétaire, décembre 2026). Chaque variante imprimée a un coût propre, qui
  n'est dans aucune hypothèse : à chiffrer avant de promettre
  (`recherche-financement` § 7).
- **Les espaces publicitaires du magazine** (pilier C) : *interprétation
  retenue*, les quatre séries mensuelles de *Wuertschatz*. Aucun format n'existe
  encore, aucune audience n'est mesurée et aucun tarif de comparaison n'a été
  trouvé : rien ne se vend avant un format, un chiffre honnête et une offre
  (`business-modele` § 7 bis, modèle
  `recherche-financement/modeles/offre-espace-magazine-fr.md`).
- Calculs : `python3 .claude/skills/business-modele/scripts/modele.py --pubs`.
  Avec trois séries ouvertes, 12 numéros par an et 2 encadrés par numéro
  (72 emplacements), la moitié vendue rapporte **900 € par an à 25 €**, **1 800 €
  à 50 €**, **3 600 € à 100 €** l'encadré. Ces trois prix sont des valeurs repères,
  **pas des tarifs**. Pour combler les 2 235 € que le tirage entier ne couvre pas
  au palier 2, il faudrait 45 encadrés à 50 € (62 % des emplacements) : **la
  publicité complète les animations, elle ne les remplace pas.**

## 2. Les trois paliers

| Palier | Ce qui est payé | Chiffre d'affaires | En boîtes à 9,90 € |
|---|---|---|---|
| **1. Équilibre** | lancement (685–1 185 €), tirage de 500 boîtes (1 500–2 250 €), un an de charges (500–1 500 €) | **2 685–4 935 €** | 271–498 (54–100 % du tirage) |
| **2. Sécurité** | + une réserve qui paie le prochain tirage | **4 185–7 185 €** | 423–726 (85–145 % du tirage) |
| **3. Au-delà** | rémunération, puis réinvestissement dans l'appli et les cartes | — | — |

Ce que ces chiffres montrent :

- **Les boîtes seules ne suffisent pas, dans le cas pessimiste.** Au palier 2,
  même tout le tirage vendu laisse 2 235 € à trouver. Ce sont les **animations
  payées** qui comblent cet écart : 11 animations à 200 €, ou 7 à 300 €.
- **Une animation à 200 € rapporte autant que 20 boîtes**, sans stock ni
  impression. C'est la recette la plus sûre de la saison.
- **Une boîte vendue en librairie rapporte 30 à 40 % de moins.** La saison 1
  compte sur la vente directe : stands, écoles, réservations en ligne.

## 3. L'ordre dans lequel l'argent arrive

Le tirage (1 500–2 250 €) se paie **avant** que les boîtes existent. L'ordre
est donc :

1. **Les animations d'abord.** On joue avec des cartes imprimées depuis
   `cartes-imprimables/` ou des prototypes. Il n'y a ni stock ni essais EN 71
   à faire, et la commune paie.
2. **Les réservations sans paiement**, en ligne depuis le 2026-11-01 sur la
   page Commander, et à chaque événement avec un QR code vers cette page.
   Elles mesurent la demande, avec un objectif de 350 boîtes.
3. **Les précommandes payées**, quand le statut est en place. Le tirage part
   quand les paiements reçus et les recettes d'animation couvrent l'avance
   (skill § 4).
4. **La vente des boîtes** aux stands suivants et en ligne.

**Préalable à toute recette, animation comprise : le statut.** Facturer une
commune ou vendre une boîte demande une autorisation d'établissement ou une
asbl (skill `asbl-administratif`). Vendre une boîte demande en plus les essais
de sécurité des jouets (EN 71) : étapes et points ouverts dans
[`CONFORMITE-JOUET.md`](CONFORMITE-JOUET.md). Le choix du paiement en ligne
(Stripe ou Shopify) : [`BOUTIQUE-SHOPIFY.md`](BOUTIQUE-SHOPIFY.md).

Démarcher les communes et préparer les animations : skill
`animations-communes`. Chercher des financements : skills
`recherche-financement` (toutes les sources, le suivi, les offres) et
`subventions` (dossiers publics). Seules les recettes sûres comptent dans le
palier 1 : ventes, animations sous bon de commande, subventions notifiées par
écrit, annonces sous bon d'insertion signé.

## 4. Ce qui reste à chiffrer

| Hypothèse | Valeur utilisée | Statut | Comment la remplacer |
|---|---|---|---|
| Coût offset d'une boîte | 3–4,50 € | estimé (skill imprimeur § 7) | devis de 2–3 imprimeurs de l'UE |
| Essais EN 71 | 300–800 € | hypothèse | devis d'un laboratoire |
| Charges d'un an (comptable, assurance, emplacements) | 500–1 500 € | hypothèse | devis du comptable et de l'assureur, tarifs des stands |
| Tarif d'une animation | 100–300 € | hypothèse | demander aux communes, aux bibliothèques, aux maisons relais |
| Nombre d'événements de la saison | 10–15 | hypothèse | calendrier des stands obtenus |
| Rémunération de l'équipe | non fixée | à décider | décision du propriétaire (skill § 6) |
| Formats publicitaires du magazine et séries ouvertes | 1–2 encadrés par numéro ; A1, A2, B1 ; enfants fermée | hypothèse, rien décidé | choix du propriétaire (skill § 7 bis) |
| Audience du magazine | non mesurée | **absente** | exemplaires remis en animation ; mesure sans cookie si le propriétaire l'accepte |
| Prix d'un encadré | 25–100 € par numéro | hypothèse, **aucun tarif relevé** | demander à cinq annonceurs, relever 2–3 petits titres locaux |
| Part des encadrés vendus | 10–50 % | hypothèse | taux réel après les premiers numéros |
| Coût d'une édition marquée d'un sponsor (carte, boîte) | non chiffré | à chiffrer | devis de l'imprimeur pour une variante |

Pour mettre à jour : changer les valeurs dans `SAISON`, `FRAIS_FIXES` et
`PRODUITS` en tête du script, le relancer avec `--plan`, puis recopier les
paliers ici avec la date.
