# Céder une carte : de la main à la main, par un code QR

Note du 10 octobre 2026, écrite avant le code, comme
[`GAMIFICATION-CARNET.md`](GAMIFICATION-CARNET.md) et pour la même raison : à la
racine, elle ne déclenche pas le build APK.

---

## 1. Ce que veut le propriétaire

Une carte doit pouvoir **se céder** : elle quitte le carnet du donneur et
arrive dans celui d'un autre téléphone, comme une carte physique qui passe
d'une main à l'autre. Le partage en image (`PartageCarte`) montre une carte ;
la cession la **donne**.

## 2. Pourquoi de la main à la main, et pas par un lien

Une carte du carnet est une ligne de données, et une donnée se copie. Céder,
c'est garantir qu'elle ne se retrouve pas en double.

- **À distance (WhatsApp, lien)**, il faut un tiers qui garde la carte pendant
  le trajet et refuse un second retrait : sans lui, le même lien ouvert sur
  trois téléphones fait trois cartes. Ce tiers est un serveur, donc un
  hébergement, une politique de confidentialité réécrite (« rien ne quitte le
  téléphone »), une fiche de sécurité des données refaite et des questions
  RGPD. Écarté.
- **De la main à la main**, les deux téléphones sont côte à côte. Pas de
  serveur, rien sur Internet. Retenu par le propriétaire le 10 octobre 2026.

## 3. Le protocole : un seul code, comme chez un commerçant

**Version 3, après la 42.1.1 (décision du propriétaire, 11 décembre 2026).**

1. Le **donneur** ouvre la carte, touche « Céder » et confirme. La carte
   **quitte son carnet à cet instant**, et son téléphone affiche le **code de
   remise** : la carte et un jeton tiré au hasard.
2. Le **receveur** touche « Recevoir », qui ouvre directement l'appareil
   photo, et scanne ce code. La carte entre dans son carnet.

```
LUXKEYB:C:3:<jeton>:<nombre>:<forme>      remise
```

- `<jeton>` : 16 caractères hexadécimaux tirés au hasard par le **donneur**.
  Un téléphone qui a déjà reçu une remise ne la reçoit pas une seconde fois
  (préférences `carnet_cession`, clé `recus`, 200 derniers jetons).
- `<forme>` vient en dernier parce qu'elle peut contenir « : », et `<nombre>`
  porte la valeur d'un numéral de Zuelwuert, sans quoi la carte arriverait sans
  sa rareté.
- Une remise de la version 2 (`LUXKEYB:C:2:…`) a la même forme et se lit
  encore. Une demande de la version 2 (`LUXKEYB:D:2:…`) et les codes de la
  version 1 sont reconnus et refusés avec « l'autre téléphone a une ancienne
  version ». Un téléphone resté en version 2 ne lit pas une remise de la
  version 3 (« ce n'est pas une carte ») : il faut le mettre à jour.

### Pourquoi un seul code

La version 2 (35.1.0 à 42.1.1) demandait **deux** codes : le receveur
affichait une demande, le donneur la scannait, puis affichait à son tour la
remise, que le receveur scannait. C'était le seul moyen, sans serveur, qu'une
carte n'aille qu'à **un** téléphone. Une testeuse a trouvé l'échange laborieux
(décembre 2026) : les deux téléphones affichent chacun un code au même moment,
le receveur ne sait pas que sa demande a été lue, chacun doit retourner son
téléphone. Le propriétaire a choisi le geste que tout le monde connaît, un
téléphone montre, l'autre scanne, et accepté son prix au début de
l'application.

### Ce que le protocole garantit, et ce qu'il ne garantit pas

- **Le donneur perd la carte**, qu'elle soit scannée ou non : elle quitte son
  carnet avant que le code s'affiche.
- **Un même téléphone ne reçoit qu'une fois** la même remise.
- **Plusieurs téléphones qui visent le même code reçoivent chacun la carte.**
  C'est accepté, comme pour les cartes en papier (§ 8). La version 2 montre
  comment l'empêcher si cela devient un problème (en classe, par exemple).
- **Une remise jamais scannée est une carte perdue.** Pour que cela n'arrive
  pas par simple fermeture d'écran, la remise est écrite sur le disque *avant*
  que la carte quitte le carnet, et elle reste remontrable par un bandeau en
  haut du carnet (« attend d'être scannée ») tant que le donneur n'a pas touché
  « C'est fait, elle est arrivée », ou pendant trente jours (`VIE_REMISE_S`).
- **Le receveur ne refuse que ce que l'appli ne propose jamais** : un mot
  écarté par `MotsEcartes`, ou un numéral dont l'écriture ne correspond pas à
  sa valeur. Il n'exige pas que le mot soit traduit : un téléphone réglé en
  anglais ne glose pas 3 351 mots qu'un téléphone en français fait gagner, et
  refuser serait perdre la carte en route.
- **Une remise peut toujours être fabriquée** par qui lit cette note : rien ne
  la signe. L'enjeu, un mot de plus dans un carnet, ne vaut pas un serveur.

## 4. Ce qui voyage avec la carte

- **Le mot**, et la valeur du numéral pour Zuelwuert.
- **Rien de l'histoire du donneur** : ni le sceau, ni la plume, ni la boîte de
  révision, ni le compteur de rencontres. Apprendre un mot et l'avoir écrit
  appartiennent à celui qui l'a fait. Le receveur part de zéro sur ce mot.
- **Une provenance « Cadeau »** (🎁), qui s'ajoute aux sept jeux sans compter
  dans la série des sept jeux, comme la carte de bienvenue. Aucun nom : rien ne
  dit qui a donné la carte.

Si le receveur a **déjà** la carte, elle devient un doublon : son compteur de
rencontres monte et la provenance « Cadeau » s'ajoute. Le donneur la perd
quand même : c'est un cadeau.

## 5. Ce qui change dans le carnet

- **Le carnet ne fait plus que grandir.** C'était un invariant écrit ; il tombe
  par décision du propriétaire. Céder une carte de série rouvre la case chez le
  donneur, et c'est ce qui donne sa valeur à l'échange.
- **Le numéro de série devient stocké.** Il était dérivé de la position dans la
  liste ; retirer une carte aurait renuméroté toutes les suivantes. Il est
  écrit dans le blob (`k`), et les cartes déjà là reçoivent à la lecture le
  numéro qu'elles affichaient. Une carte reçue prend le numéro suivant du
  carnet du receveur : c'est son ordre d'entrée chez lui.
- **La plume d'une carte cédée est effacée** de `carnet_plumes.json` : si le mot
  revient un jour, il devra la regagner.

## 6. Lire et dessiner les codes

- **Dessiner** : `com.google.zxing:core`, l'encodeur seul, en pur Java.
- **Lire** : `com.journeyapps:zxing-android-embedded`, qui décode sur
  l'appareil. **L'appareil photo n'est demandé qu'au moment du scan**, jamais à
  l'installation. Le scanner de Google (ML Kit) éviterait cette autorisation,
  mais il contacte les serveurs de Google pour ses modèles et ses statistiques
  d'usage, ce que la politique de confidentialité exclut.
- **Pour tester sur l'émulateur**, qui n'a pas de vraie caméra, un build de
  debug lit le contenu à scanner dans `files/scan_debug.txt` s'il existe, au
  lieu d'ouvrir la caméra. Jamais en release (`BuildConfig.DEBUG`).

## 7. Ce qu'il reste à faire hors code

- **La politique de confidentialité** doit mentionner l'appareil photo :
  utilisé uniquement pour lire le code d'une carte, aucune image conservée ni
  envoyée.
- **La fiche Play Store** : l'autorisation caméra apparaît dans la liste des
  autorisations.

## 8. Les cartes en papier : un code signé

Le jeu de cartes imprimé (`docs/regle-du-jeu.md`) verse ses cartes dans le
carnet par une **carte code** : un QR imprimé sur une carte de règle de la
boîte, sur une carte de chaque paquet, remis au stand pour la
Fierkelsmaart, ou envoyé par e-mail pour une boîte commandée en ligne
([`BOUTIQUE-CARTES.md`](BOUTIQUE-CARTES.md) § 7). « Recevoir » ouvre
directement le scanner, qui lit les deux sortes de codes (un menu « D'un autre
téléphone » / « Le code d'une carte en papier » a existé jusqu'en décembre 2026 :
il menait au même scanner).

```
LUXKEYB:P:1:<série>:<cartes>:<signature>
```

- **Série** : douze chiffres hexadécimaux tirés au hasard à l'impression ; un
  code ne sert qu'une fois sur un téléphone (préférences `carnet_papier`, hors
  sauvegarde).
- **Cartes** : `@B1` (un ensemble de `assets/cartes_imprimees.json`, écrit par
  `scripts/candidats_cartes.py`), `Kaz` (un mot) ou `eent#1` (un numéral). Un
  ensemble imprimé ne change plus : une nouvelle boîte prend un nouvel
  identifiant, et une appli trop ancienne demande sa mise à jour.
- **Signature** : ECDSA P-256 sur SHA-256, en base64 URL, faite par
  `scripts/codes_cartes.py` avec la clé privée
  `impression/cle_cartes/privee.pem` (**hors dépôt**, à garder hors de ce
  conteneur). L'appli n'embarque que la clé publique (`carnet/CartesPapier.kt`).
- **Provenance** : `JeuCarte.PAPIER`, médaillon « CARTE EN PAPIER ».
- **Aucun code signé dans le dépôt**, qui est public : un code de la boîte ou
  de la Fierkelsmaart y serait offert à tous, pour toujours. Les tests n'en
  gardent qu'un, pour deux cartes qui se gagnent au clavier. (La première clé
  a été remplacée le jour même pour cette raison.)

**Ce que le code garantit** : personne ne fabrique un code sans la clé, ni ne
change les cartes d'un code existant. **Ce qu'il ne garantit pas** : hors
ligne, un téléphone ignore qu'un autre a déjà scanné le même code ; une photo
du code sert plusieurs fois. C'est accepté (usage scolaire toléré). Le code
protège surtout les cartes qui ne se gagnent pas en jouant, comme la
Fierkelsmaart.

**Pourquoi pas la photo de la carte** (propriétaire, 2026-10-26) : lire le mot
sur une photo demandait ML Kit, qui envoie des statistiques à Google, ou un
moteur hors ligne de plusieurs mégaoctets.

**Si la clé privée est perdue**, les codes déjà imprimés restent valables,
mais on ne peut plus en signer : il faut une nouvelle paire de clés, dont la
clé publique remplace l'ancienne dans l'appli (les anciens codes cessent alors
de marcher, sauf à garder les deux clés).
