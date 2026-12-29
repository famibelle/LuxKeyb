---
name: business-modele
description: Modèle économique de LuxKeyb et de ses cartes — l'appli gratuite pour toujours et les quatre piliers qui financent le projet (cartes, animations, espaces publicitaires des magazines, financement de l'asbl), prix cibles des pochettes, boîtes et coffrets accessibles aux familles, équilibre dépenses/recettes (seuil de rentabilité), marge de sécurité de l'équipe, financement des tirages par précommande, coût pour compléter une collection, et réinvestissement des gains dans l'appli et les cartes. À utiliser quand on parle de prix, de tarif, de coût, de marge, de rentabilité, de budget, de réserve, de rémunération, de précommande, de subvention, de sponsor, de publicité dans le magazine, d'encadré ou d'annonceur, de librairie ou de revendeur, quand on se demande si un paquet, une boîte ou une collection est trop cher pour un parent, ou d'où vient l'argent pour développer l'appli et les cartes.
---

# Business modèle — LuxKeyb et ses cartes

## 0. Le but

**Un parent achète une pochette sans y réfléchir, l'équipe ne prend aucun
risque personnel, les recettes couvrent les dépenses, et tout ce qui reste
sert à développer l'appli et les cartes.**

Quatre contraintes, vérifiées ensemble :

1. **Accessibilité** : le prix tient dans ce qu'un parent paie pour un enfant,
   et une collection se complète sans dépenser des centaines d'euros.
2. **Équilibre** : dépenses ≤ recettes, frais de lancement compris.
3. **Marge de sécurité** : personne n'avance d'argent qu'il ne peut pas perdre,
   et une mauvaise saison ne met personne en difficulté.
4. **Réinvestissement** : le surplus va à l'appli et aux cartes.

Quand deux contraintes se heurtent, la skill le dit et propose **un**
arbitrage chiffré. Elle ne cache jamais le conflit.

---

## 0 bis. Les quatre piliers

**Décisions du propriétaire, notées le 2026-12-29.**

> **L'application restera toujours gratuite** : ni prix, ni achat intégré, ni
> publicité. L'argent vient d'ailleurs, de quatre piliers.

| Pilier | D'où vient l'argent | Compte dans le palier 1 quand… | Détail |
|---|---|---|---|
| **A. Les cartes** | boîtes, pochettes, coffret, lots école | elles sont payées ou précommandées | § 1 à 5 |
| **B. Les animations** | communes, bibliothèques, maisons relais | un bon de commande est signé | skill `animations-communes` |
| **C. Les espaces publicitaires des magazines** | annonceurs de *Wuertschatz* | un bon d'insertion est signé | § 7 bis |
| **D. Le financement de l'asbl** | subventions, mécénat, sponsors, dons | le montant est notifié par écrit | § 7, skills `subventions` et `recherche-financement` |

Ce que cela change :

- **L'appli ne rapporte rien et coûte du temps.** Son développement se paie
  avec le surplus des piliers A et B, et avec C et D. C'est le sens du
  réinvestissement (§ 9).
- **Le gratuit pour le lecteur ne bouge pas** : l'appli, les PDF à imprimer et
  le magazine restent gratuits pour les familles. Un annonceur ou un
  financeur paie à leur place.
- **Les piliers C et D ne paient pas une charge fixe tant qu'ils ne se
  répètent pas.** Une recette de cartes ou d'animation se renouvelle avec le
  stock et les événements ; une publicité ou une subvention peut ne pas être
  reconduite. Tant qu'une convention ne couvre pas l'année, elles paient le
  réinvestissement (§ 9), pas la réserve ni la rémunération (§ 6).
- **Les cartes et le magazine restent de bons jeux avant d'être des supports.**
  Les règles d'indépendance (`recherche-financement` § 5) valent pour C
  comme pour D.

Le calculateur résume les piliers en fin de `--plan` et chiffre le pilier C
avec `--pubs`.

---

## 1. La méthode : le prix d'abord, le coût ensuite

Partir du coût et ajouter une marge donnait les prix trop hauts notés dans le
dépôt jusqu'au 2026-11-01 : **4 € la pochette de 6**, **12–15 € la boîte**,
et l'exemple de la page Commander, **« 29 €, livraison comprise »**. C'est le
prix d'un cadeau, pas celui d'un achat de parent.

La méthode est l'inverse : **fixer le prix qu'une famille accepte, puis
chercher la production et le canal qui le tiennent.** Si rien ne le tient,
le produit ne se fait pas encore, ou il se fait autrement (§ 5, § 7). On ne
remonte pas le prix.

### Les prix de comparaison

Un parent compare la boîte à ce qu'il connaît. Prix relevés en ligne le
2026-11-01, sur des pages marchandes souvent sans date : **à reconfirmer en
magasin au Luxembourg** avant de fixer un prix.

| Jeu | Prix relevé | Par carte | Source |
|---|---|---|---|
| ASS Altenburger Rommé, 2 × 55 cartes | 8,70 € les deux (4,99 € en promotion, juillet 2026) | ~0,05–0,08 € | mydealz.de |
| Piatnik, 2 × 55 cartes | dès 9,05 € les deux | ~0,08 € | guenstiger.de |
| Grimaud Expert, 54 cartes | 6,90 € | ~0,13 € | ludum.fr |
| Ducale neuf, 54 cartes (revente) | 6–7 € | ~0,12 € | eBay, Vinted |
| Ducale Basic biseauté, 54 cartes | 12,51 € | ~0,23 € | touslesprix.com |
| Bicycle Standard (importé) | ~15 € | ~0,28 € | desertcart.nl |
| Ducale Origine (premium), 54 cartes | 23,14 € | ~0,43 € | natureetdecouvertes.com |
| Dobble | ~10 € | — | touslesprix.com |
| Uno | 10 € (catalogue 2021) | — | savoirsplus.fr |
| Sept familles | 12,90 € (catalogue 2021) | — | savoirsplus.fr |
| **Défis Nature** (Bioviva), boîte à thème | **~9,20–10,15 €** (13–15 € chez certains revendeurs, port compris) | **~0,27 €** (36 cartes) | achatmoinscher.com, greenweez.com |
| Défis Nature, le grand jeu | ~36 €, port compris | ~0,47 € (72 + 5 collector) | achatmoinscher.com, auchan.fr |

Non relevés, de mémoire : pochette d'autocollants Panini autour de 1 €,
booster de cartes à collectionner du commerce autour de 5–6 €.

Ce qu'on en tire :

- **Un jeu standard de 54 cartes coûte 4–7 €** en marque classique. Il est
  imprimé par centaines de milliers : ce n'est pas un repère de coût pour nos
  tirages de quelques centaines, mais c'est celui du parent.
- **Un jeu de cartes pour enfants coûte autour de 10 €** (Uno, Dobble). La
  boîte à 9,90 € se place là : deux fois un jeu standard, le prix d'un jeu
  illustré. Descendre à 5–7 € demanderait des tirages bien plus grands.
- **Défis Nature est le concurrent le plus proche** : un jeu de cartes
  éducatif pour enfants, vendu par thème (animaux, dinosaures, arbres…), en
  grande surface comme en boutique nature. Il se vend **en boîtes à thème au
  contenu fixe, sans pochettes au hasard**, et la collection se fait en
  achetant des thèmes. C'est le modèle de nos boîtes (Déieren et Iessen,
  Schoul et Natur, Niveau A1, Niveau A2).
- **Le bon prix de la boîte de 54** se lit entre trois bornes :
  - **plancher 7,50 €**, sous lequel la librairie fait perdre de l'argent
    (coût offset 4,50 € au pire, commission 40 %) ;
  - **repère 10 €**, le prix d'un Défis Nature, d'un Uno ou d'un Dobble ;
  - **plafond ~15 €**, où nos cartes coûteraient autant à la carte qu'un
    Défis Nature (54 × 0,27 €), sans avantage à montrer.

  **Le prix retenu est 9,90 €** (propriétaire, 2026-11-01), juste sous le
  seuil des 10 €. En offset, la marge est de 5,40 à 6,90 € en
  vente directe et 1,44 à 3,93 € en librairie. L'argument pour un parent :
  *le prix d'un Défis Nature, avec la moitié de cartes en plus* (0,19 € la
  carte contre 0,27 €). À 12 €, chaque boîte rapporterait 1,30 à 2 € de plus,
  mais cet argument disparaîtrait.
- **La pochette à 2 € revient à 0,33 € la carte**, trois fois un jeu standard.
  C'est la norme des pochettes à collectionner, où l'on paie la surprise. C'est
  aussi pour ça que la boîte doit rester le moyen le moins cher d'avoir
  les cartes (§ 5).

---

## 2. La gamme et les prix cibles

**Prix validés par le propriétaire le 2026-11-01**, reportés dans la skill
imprimeur (§ 7 et § 9), `BOUTIQUE-CARTES.md` § 5 et `docs/commander.md`. Un
changement de prix se reporte dans les quatre à la fois, jamais dans l'un
sans les autres.

| Produit | Prix public | Ancien prix (avant le 2026-11-01) | Pour qui |
|---|---|---|---|
| Appli, carnet, jeux | **gratuit** | gratuit | tout le monde |
| PDF à imprimer soi-même (`cartes-imprimables/`) | **gratuit** | gratuit | familles, classes ; usage personnel et scolaire (`LICENSE-VISUELS.md`) |
| Pochette de 6 cartes | **2 €** | 4 €, 3 pour 10 € | l'argent de poche, la surprise, l'échange |
| Boîte de 54 (départ, Schoul et Natur, Niveau A1, Niveau A2) | **9,90 €** (§ 1) | 12–15 € (offset), ~29 € livrée (à la demande) | jouer tout de suite, à deux |
| Les quatre boîtes ensemble (collection) | **34,90 €** (propriétaire, 2026-11-27) au lieu de 4 × 9,90 € = 39,60 € | — | ceux qui veulent toute la gamme de boîtes |
| Coffret complet (248 cartes, prévu plus tard) | **29 €** | 35–45 € | écoles, collectionneurs, ceux qui veulent tout |
| Lot école | **prix public − 30 %** (la commission qu'une librairie aurait prise) : 20 pochettes pour 28 € | 20 pochettes pour 60 € | les classes |
| Édition luxe (dorure, étui rigide) | **libre** | — | adultes, cadeaux, boutiques souvenirs (§ 7) |
| Animation (environ 2 h, préparation comprise) | **200 €**, tarif de départ à confirmer (skill `animations-communes` § 2) | — | communes, bibliothèques, maisons relais |
| Cycle de 4 animations | **800–1 000 €** | — | communes du Gemengepakt |

**Le gratuit fait partie du modèle** : aucune famille n'est exclue du jeu.
Ce qui se vend, c'est le vrai carton, la boîte prête à jouer et la carte code
qui verse les cartes dans le carnet.

**Un seul prix public par produit**, le même au stand, en librairie et en
ligne, port à part. Les prix cibles ont été choisis pour rester positifs dans
tous les canaux en offset (§ 3).

---

## 3. Ce que ces prix exigent

Résultat de `scripts/modele.py` du 2026-11-01, hypothèses de la skill
imprimeur § 4 et § 7 (estimations, **aucun devis**). Les frais fixes de
lancement (685–1 185 €, essais EN 71 compris) sont imputés **en entier** à
chaque produit : c'est le pire cas.

| Produit | Coût offset | Marge directe | Marge librairie | Avance du tirage | Équilibre |
|---|---|---|---|---|---|
| Pochette à 2 € | 0,60–0,80 € | 1,20–1,40 € | 0,40–0,80 € | 600–800 € (1 000) | 642–992 vendues |
| Boîte à 9,90 € | 3–4,50 € | 5,40–6,90 € | 1,44–3,93 € | 1 500–2 250 € (500) | 221–347 vendues |
| Coffret à 29 € | 8–15 € | 14–21 € | 2,40–12,30 € | 2 400–4 500 € (300) | 106–196 vendus |

Ce qu'il faut en retenir :

- **L'offset est la condition des prix familiaux.** À la demande, la pochette
  à 2 € perd de l'argent en librairie, la boîte à 9,90 € n'en gagne nulle part
  et le coffret à 29 € en perd partout. L'impression à la demande reste pour
  les prototypes et pour mesurer la demande.
- **Les planchers testés** : la pochette à 1,50 € perd en librairie et ne
  s'équilibre qu'au-delà du tirage entier ; la boîte à 8 € ne gagne rien en
  librairie. **2 € et 9,90 € sont proches des plus bas tenables** avec ces coûts.
  Ils baisseront avec un vrai devis ou un tirage plus grand : relancer le
  calcul.
- **La librairie prend 30–40 %.** C'est le canal le plus mince : il se
  garde pour la visibilité, pas pour la marge.
- **Le port pèse autant que le produit.** Une pochette ne se vend pas seule
  en ligne. En ligne, on vend la boîte et le coffret, port à part. Pour les
  pochettes, ce sont le stand, les écoles et les librairies.
- **La TVA** : en franchise, rien à reverser. Si l'activité en sort (seuil à
  vérifier sur guichet.lu), le prix TTC reste le même et 17 % de TVA sont à
  reverser : une boîte à 9,90 € ne rapporte plus que 8,46 €, pour un coût
  offset de 3 à 4,50 €. Elle reste bénéficiaire.

---

## 4. Financer le tirage sans risque : la précommande

L'offset demande d'avancer 600 à 4 500 € par produit. L'impression à la demande
évite cette avance mais coûte deux à trois fois plus. Pour concilier les deux,
**c'est la précommande qui paie le tirage** :

1. La page Commander prend des précommandes au **prix cible**, avec un délai
   annoncé. Les réservations sans paiement en sont la première étape : elles mesurent
   la demande.
2. Le tirage part quand les précommandes, plus la trésorerie hors réserve,
   couvrent **l'avance du tirage et les frais fixes du produit**. Le seuil de
   lancement s'écrit à l'avance.
3. Si le seuil n'est pas atteint à la date dite, **tout le monde est
   remboursé**. Personne n'a avancé d'argent.
4. Les écoles et les communes commandent par lots : un lot école commandé à
   l'avance compte comme une précommande.

À faire confirmer avant d'ouvrir (Code de la consommation, `BOUTIQUE-CARTES.md`
§ 8) : le délai de livraison annoncé, le remboursement si le tirage n'a pas
lieu, et la rétractation de 14 jours. Une plateforme de financement
participatif en mode « tout ou rien » fait la même chose, contre une
commission à vérifier.

**Décidé le 2026-11-01** : la boutique passe à la précommande
(`BOUTIQUE-CARTES.md` § 1 et § 9). La page Commander prend d'abord des
**réservations sans paiement**, avec un objectif de 350 boîtes, puis des
précommandes payées une fois l'asbl en place. Une réservation mesure la
demande, mais elle n'est pas une recette (§ 6).

---

## 5. Les pochettes : la surprise, pas le chemin pour compléter

Le prix d'une pochette ne suffit pas : ce qui coûte aux parents, c'est de
**compléter**. Simulation `scripts/modele.py --collection`, pochettes à 2 €,
composition 3 communes, 2 peu communes, 1 rare ou mieux (imprimeur § 7) :

| Édition | Seul | 2 enfants qui échangent | 4 qui échangent |
|---|---|---|---|
| Les 248 cartes | ~257 pochettes, **~514 €** | ~178, ~356 € par enfant | ~132, ~263 € par enfant |
| Une édition de 54 cartes | ~40 pochettes, ~80 € | ~30, ~60 € par enfant | ~23, ~46 € par enfant |

Ce sont des montants médians. Pour un enfant sur dix, il faut compter un tiers à
moitié de plus. Même à 2 €,
**compléter les 248 cartes par pochettes n'est pas acceptable**.

Règles :

- **Le chemin pour tout avoir, c'est la boîte ou le coffret**, jamais les
  pochettes. La pochette le dit : « Toutes les cartes : le coffret ».
- **Des éditions de pochettes courtes**, d'environ 54 cartes, plutôt qu'une
  seule collection de 248. Cela change le plan de la skill imprimeur § 7, où
  les pochettes puisent dans les 248 cartes : à valider par le propriétaire.
- **Les chances sont imprimées** sur la pochette (déjà prévu, imprimeur § 7).
- **L'échange réduit le coût d'un quart à la moitié** : la cession par QR de
  l'appli (`CESSION-CARTES.md`) et le coin « Je cherche / Je donne » du stand
  font partie du modèle, pas seulement du jeu.
- **La rareté ne donne jamais de force** (déjà la règle) : un enfant qui ne
  peut pas acheter de pochettes joue à égalité avec une boîte.

---

## 6. Équilibre et marge de sécurité de l'équipe

Le calcul se fait par produit, puis pour l'ensemble :

```
Frais fixes        = lancement (marque, prototypes, maquettes, EN 71…)
                     + charges récurrentes (comptable, assurance, domaine…)
Marge unitaire     = prix × (1 − commission du canal) − frais de paiement − coût
Équilibre offset   = (frais fixes + avance du tirage) ÷ prix
Équilibre à la demande = frais fixes ÷ marge unitaire
```

`scripts/modele.py` le fait pour chaque produit et chaque canal. Mettre ses
hypothèses à jour (source et statut de chaque valeur) plutôt que recalculer à
la main.

**La marge de sécurité**, trois niveaux à fixer par le propriétaire et à écrire
ici :

1. **Plafond de risque personnel** : le montant maximum qu'un membre de
   l'équipe accepte d'avancer de sa poche. La valeur par défaut est **0 €**. Les
   tirages se financent par précommande (§ 4) ou par la trésorerie du projet.
2. **Réserve** : N mois de charges récurrentes plus le coût d'un retirage de
   secours (colis perdus, défaut d'impression). Valeur usuelle : 3 à 6 mois.
   La réserve ne se réinvestit pas.
3. **Rémunération** : un montant défini à l'avance, compté comme une charge
   fixe dès qu'il est décidé. Tant qu'il n'est pas tenu, le réinvestissement
   est nul.

### L'objectif de chiffre d'affaires, en paliers

Le chiffre d'affaires visé pour une saison se fixe en trois paliers
(`scripts/modele.py --plan`) :

1. **Équilibre** : le lancement, le tirage et un an de charges sont payés.
2. **Sécurité** : le palier 1, plus une réserve qui paie le prochain tirage.
3. **Au-delà** : la rémunération, puis le réinvestissement.

L'objectif retenu doit couvrir **le palier 1 dans le cas pessimiste**. Le
calcul compte aussi les **animations payées** par les communes, les
bibliothèques et les maisons relais. Elles rapportent sans stock ni
impression, et une seule à 200 € vaut 20 boîtes. La saison 1 est dans
`MODELE-ECONOMIQUE.md` : 5 000 € d'ici avril 2027.

**Seules les recettes sûres comptent dans le palier 1** : les ventes
encaissées ou précommandées, les animations sous bon de commande signé
(skill `animations-communes` § 4), les subventions notifiées par écrit
(skill `subventions` § 0), et les espaces publicitaires du magazine sous
bon d'insertion signé (§ 7 bis). Une subvention demandée, une animation promise
oralement, une réservation sans paiement, un annonceur « intéressé » ou un
montant de `--pubs` ne sont pas des recettes.

L'ordre du surplus : réserve, puis rémunération, puis réinvestissement. Si une
mauvaise période entame la réserve, le développement s'arrête avant la
rémunération. Le modèle ne repose jamais sur du travail gratuit présenté comme
une hypothèse : si l'équilibre en dépend, la skill le signale comme un
problème.

---

## 7. Qui paie un peu plus, pour que les enfants paient moins

Les prix bas des pochettes et des boîtes se tiennent mieux si d'autres
recettes portent une part des frais fixes :

- **L'édition luxe**, avec dorure, étui rigide et variantes numérotées
  (imprimeur § 2 et § 7), pour les adultes, les cadeaux et les boutiques
  souvenirs. La qualité de base (carton carte à jouer, toilé) ne baisse pas.
  Seuls les ornements passent dans l'édition luxe.
- **Les adultes qui apprennent le luxembourgeois** (résidents, frontaliers,
  candidats à la nationalité) : le coffret et les boîtes Niveau A1 et A2 leur
  parlent, à un prix qui n'a pas besoin d'être celui de l'argent de poche.
- **Les subventions et le mécénat** : les sources publiques et la façon
  d'écrire un dossier sont dans la skill `subventions` ; les fondations, les
  entreprises, le financement participatif et le suivi de toutes les pistes
  sont dans la skill `recherche-financement`. Une
  subvention baisse le prix du lot école, offre des jeux aux bibliothèques
  ou finance un tirage. Elle ne paie pas la rémunération de façon durable.
- **Les commandes groupées** des écoles et des communes, à l'avance (§ 4).
- **Les sponsors** : acceptés par le propriétaire (2026-11-02), sans publicité
  dans l'appli. Leur logo peut figurer sur les cartes, sur la boîte ou
  ailleurs, là où ils le souhaitent (accord du propriétaire, décembre 2026),
  dans les limites de `recherche-financement` § 5. Qui solliciter, quelles
  contreparties : `recherche-financement` § 7. Un sponsor n'est une recette
  qu'une fois la convention signée et le montant notifié (§ 6).
- **Ce que l'asbl peut recevoir** (pilier D) : LuxKeyb asbl existe depuis le
  2026-12-14 (`asbl-administratif` § 0). Elle peut recevoir des subventions, du
  mécénat, des sponsors et des dons, mais **pas distribuer de bénéfice**.
  Détail des sources : `subventions` et `recherche-financement`. Les dons
  de particuliers ne sont déductibles de leurs impôts que si l'organisme est
  agréé (`recherche-financement` § 2) : aucun agrément n'est mentionné pour l'asbl dans le dépôt.
- **Les animations payées** par les communes, les bibliothèques et les maisons
  relais : jouer avec les cartes, montrer l'appli. C'est la recette la plus
  sûre du début, car elle ne demande ni tirage ni stock. Qui solliciter,
  quoi proposer et à quel tarif : skill `animations-communes`.
- **Les espaces publicitaires du magazine** (pilier C) : § 7 bis.

---

## 7 bis. Les espaces publicitaires du magazine (pilier C)

**La décision** (propriétaire, notée le 2026-12-29) : le financement passe
aussi par la monétisation d'espaces publicitaires dans les magazines. *Le
lecteur ne paie rien, l'annonceur paie.* **Interprétation retenue** :
« les magazines » sont les quatre séries mensuelles de *Wuertschatz*
(enfants, A1, A2, B1 ; skill `magazine`), dont LuxKeyb asbl est l'éditeur. Si
le propriétaire pensait acheter de la publicité dans des magazines d'autres
éditeurs, ce n'est pas le même pilier : il le dit, et la skill le réécrit.
L'appli reste sans publicité (§ 0 bis).

**Où on en est, au 2026-12-29** :

| Fait | Conséquence |
|---|---|
| Les numéros ont 16 pages A4, toutes remplies, et le cahier des charges disait « pas de publicité » (§ 12.5, depuis mis à jour) | aucun emplacement n'existe : il faut en dessiner un |
| Aucune mesure d'audience : la politique de confidentialité promet « aucune analytics » pour l'appli, et aucun compteur n'a été relevé sur le site | un annonceur ne verra aucun chiffre de lecteurs tant qu'on n'en compte pas |
| Aucune grille de comparaison : pas de tarif de petit magazine gratuit trouvé. Les titres luxembourgeois relevés en ligne (L'essentiel : 5 420 € la pleine page en 2023, non vérifié) ne sont pas comparables | le prix d'un encadré n'est qu'une hypothèse (`--pubs`) |
| Le magazine est gratuit et sans vente (cahier des charges § 13.2) | la pub est le seul revenu direct du magazine |

**Rien ne se vend avant** : un format, un chiffre d'audience honnête, une
offre d'une page. L'ordre de travail :

1. **Choisir les formats et les séries** (décision du propriétaire).
   Proposition : un *bandeau* (1/8 de page) ou un *encadré* (1/4 de page) dans
   une page existante, plutôt qu'une page entière qui prendrait la place d'un
   jeu ; les séries adultes A1, A2 et B1 ouvertes, la série enfants fermée tant
   que le propriétaire n'a pas décidé. Les numéros restent à 16 pages.
2. **Compter l'audience sans trahir la politique de confidentialité** :
   exemplaires imprimés remis en animation, mesure sans cookie ni identifiant
   si le propriétaire l'accepte. Décision à prendre, rien n'est installé.
3. **Rédiger l'offre** : `recherche-financement/modeles/offre-espace-magazine-fr.md`.
4. **Demander à cinq annonceurs possibles** ce qu'ils paieraient (écoles de
   langues, librairies, éditeurs, associations culturelles, entreprises de la
   commune du siège), et relever la grille de deux ou trois petits titres
   locaux gratuits.
5. **Un bon d'insertion signé** : alors seulement, dessiner le format dans le
   magazine (skill `magazine`) et compter la recette (§ 6).

**Les règles à valider** (propositions, rien n'est appliqué) :

1. **La publicité se voit comme telle** : mention « Publicité » ou « Avec le
   soutien de », jamais présentée comme un article ou un conseil du magazine.
   (La publicité déguisée en contenu éditorial figure parmi les pratiques
   interdites de la directive européenne sur les pratiques commerciales
   déloyales, annexe I, point 11 : à confirmer.)
2. **Les enfants** : la série enfants reste fermée à la publicité tant que le
   propriétaire n'a pas décidé. Dans tout cas, aucune annonce ne dit à un
   enfant d'acheter ou de faire acheter (même directive, annexe I, point 28,
   reprise dans le Code de la consommation ; article luxembourgeois non
   relevé : à faire confirmer). Les exemplaires imprimés pour les animations
   portent les annonces de leur numéro.
3. **Catégories refusées par défaut** : alcool, tabac et cigarette
   électronique, jeux d'argent et paris, crédit à la consommation, partis
   politiques, contenus pour adultes, armes. Le propriétaire complète la
   liste, et peut refuser toute annonce contraire à la mission de l'asbl.
4. **Aucune influence sur le contenu** : mots, phrases du LOD, cartes du
   numéro, solutions. Pas de mot, de lieu ou de carte « sponsorisé ».
5. **Aucune donnée** : le magazine ne collecte rien (cahier des charges § 12.2).
   Un annonceur ne reçoit ni adresse, ni liste, ni statistique individuelle ;
   un QR code d'annonceur mène à son site, sans traceur de notre côté.
6. **Ni dans l'appli, ni sur le site** : la publicité n'existe que dans le PDF
   et l'EPUB du numéro, et dans leurs images à feuilleter.
7. **Droit de refuser ou de retirer** une annonce, avec remboursement : à
   écrire dans le bon d'insertion.

**À vérifier avant la première vente** :

- **Les licences.** Un magazine qui vend de la publicité est un usage
  commercial. Le LOD (CC0) et sitraka.lu (CC BY, à citer) le permettent. À
  vérifier : qu'aucun élément du numéro ne vienne de données sous CC BY-NC
  (`NOTICE.md`, `luxemburgish_dict.json`), par exemple les raretés de « la
  carte du numéro », et la licence des pages de visitluxembourg.com, non
  relevée.
- **Le statut.** Vendre de la publicité est une activité commerciale : elle
  doit rester **accessoire** à l'objet de l'asbl (`asbl-administratif` § 1),
  se facture, et la TVA se traite avec le comptable (franchise, `asbl-administratif`
  § 4).
- **Les enfants et la publicité** : une relecture juridique avant d'ouvrir la
  série enfants, ou toute annonce dans un numéro lu par des enfants.
- **Les textes publics** (flyer, dossier de presse, fiche Play) disent « sans
  publicité » **de l'appli**, et c'est exact. Ils doivent rester limités à
  l'appli : dès qu'une annonce paraît dans un numéro, jamais « le projet est
  sans publicité » (skill `textesPublics`).

**Le prix ne se fixe pas ici.** `scripts/modele.py --pubs` donne des ordres de
grandeur avec des valeurs repères de 25 à 100 € l'encadré, **qui ne sont pas des
tarifs**. Résultat du 2026-12-29 : avec trois séries ouvertes, douze numéros
par an et deux encadrés par numéro (72 emplacements), la moitié vendue à
50 € rapporte 1 800 € par an. Pour combler à elle seule les 2 235 € que le
tirage entier ne couvre pas au palier 2, il faudrait 45 encadrés à 50 €. **La
publicité complète donc les animations (pilier B), elle ne les remplace pas**,
tant que l'audience n'est pas mesurée.

---

## 8. Ce que les licences interdisent comme recettes

- **L'appli reste gratuite, pour toujours** (§ 0 bis), et la licence le
  confirme : elle embarque des dictionnaires sous **CC BY-NC** (`NOTICE.md`).
  Une appli payante, des achats intégrés ou de la publicité demanderaient
  l'accord des ayants droit (contact : <ai@rtl.lu>) ou le remplacement de ces
  données. Le propriétaire a écarté ces trois pistes : l'argent vient des
  quatre piliers.
- **Les cartes vendues ne prennent que du contenu LOD (CC0)** : mots, sens,
  phrases et traductions du ZLS. Ni les phrases RTL de Wuertlück, ni les raretés
  dérivées de `luxemburgish_dict.json` (imprimeur § 7).
- Les visuels sont au projet (`LICENSE-VISUELS.md`) : leur vente est libre
  pour le projet et interdite aux autres.

---

## 9. Réinvestissement

Une fois la réserve pleine et la rémunération tenue, le surplus va, dans
l'ordre :

1. **Baisser les prix** quand un tirage plus grand ou un meilleur devis le
   permet. Le premier bénéficiaire du surplus, ce sont les familles.
2. **Développer l'appli** : corrections, accessibilité, performance du clavier,
   carnet et jeux.
3. **De nouvelles cartes** : boîtes, éditions de pochettes, dessins (skills
   `designer-cartes` et `direction-artistique`), prototypes.
4. **La conformité** : essais EN 71, comptable, assurance, juriste.

Chaque dépense de développement dit ce qu'elle doit améliorer et comment on le
mesure (ventes, usage, retours).

---

## 10. Ce que cette skill ne fait pas

- Elle ne donne pas de conseil fiscal ni juridique. Le statut, la TVA, les
  factures et l'assurance sont dans la skill `asbl-administratif`. La
  sécurité des jouets et les précommandes se font confirmer par guichet.lu,
  l'AED, la House of Entrepreneurship ou un comptable (`BOUTIQUE-CARTES.md`
  § 8).
- Elle ne publie aucun prix (site, Stripe, appli, pochette) sans décision
  écrite du propriétaire.
- Elle ne présente jamais une estimation comme un devis. Chaque chiffre porte
  sa source et son statut.

---

## 11. Comment l'utiliser

1. Mettre à jour les hypothèses en tête de `scripts/modele.py` si un devis ou
   un prix réel est connu (statut `devis` ou `confirmé`).
2. Lancer `python3 .claude/skills/business-modele/scripts/modele.py` (ajouter
   `--collection` pour les pochettes, `--plan` pour l'objectif de chiffre
   d'affaires de la saison et les quatre piliers, `--pubs` pour les espaces
   publicitaires du magazine, `--prix pochette=1.5 boite=8` pour tester un
   prix).
3. Vérifier les quatre contraintes du § 0 dans l'ordre. **Commencer par le
   prix** (§ 1) : c'est la production qui s'adapte.
4. Si une contrainte échoue, proposer **un** arbitrage chiffré : changer de
   mode d'impression, de canal, de taille d'édition, financer par
   précommande, ou ne pas faire le produit maintenant.
5. Écrire la décision dans `MODELE-ECONOMIQUE.md`, à la racine. Si la note
   n'existe pas, la créer. Elle ne déclenche ni le build APK ni le site. Y
   mettre la date, les hypothèses et la sortie du script. Signaler ensuite
   les notes à aligner : skill imprimeur § 7, `BOUTIQUE-CARTES.md` § 5,
   `docs/commander.md`.

Format de réponse : le prix retenu, la marge par canal, l'avance et le seuil
de lancement, le coût pour compléter si c'est une pochette, la réserve, puis
les hypothèses encore non vérifiées.
