---
name: imprimeur
description: Préparer l'impression physique des cartes du carnet LuxKeyb (qualité carte à jouer) — choix du jeu de cartes, spécifications techniques, fichiers prêts à imprimer, estimation de budget et choix d'imprimeur. À utiliser quand on parle d'imprimer les cartes, d'un jeu physique, d'un devis, d'un BAT ou du stand (Fierkelsmaart).
---

# Imprimeur — cartes LuxKeyb sur papier

## 1. Quelles cartes existent

Dans l'application, chaque mot tapé peut devenir une carte : le dictionnaire
(`android_keyboard/app/src/main/assets/luxemburgish_dict.json`) en compte
près de 38 000. On n'imprime donc jamais « tout » : on imprime un **ensemble
fini**, en priorité les séries du carnet
(`android_keyboard/app/src/main/java/com/example/kreyolkeyboard/carnet/Series.kt`) :

| Série | Source | Cartes |
|---|---|---|
| Nombres 0–100 | `Series.kt` (NOMBRES), orthographe via `zuelen/ZuelenSpeller` | 101 |
| Enluminures | `assets/luxemburgish_series.json` → `enluminures` | 104 |
| Jeux | `JeuCarte` dans `carnet/CarnetModels.kt` | 7 |
| Paysages | `carnet/Paysages.kt` (9 lieux × 4 heures) | 36 |

Total séries : **248 cartes**. Recompter à chaque fois depuis les sources
(les chiffres ci-dessus datent d'octobre 2026) :

```bash
python3 -c "import json;print(len(json.load(open('android_keyboard/app/src/main/assets/luxemburgish_series.json'))['enluminures']))"
```

Alternative courte : un jeu de 54 cartes (sélection d'enluminures, paysages,
nombres) — beaucoup moins cher, idéal pour un stand.

La rareté d'une carte vient du rang de fréquence (`Rarete.pourRang`,
`Rarete.pourNombre` dans `CarnetModels.kt`) : la reprendre telle quelle sur
le papier (cadre, couleur) pour rester fidèle à l'application.

## 2. Spécifications « qualité carte à jouer »

- Format poker 63 × 88 mm (ou bridge 57 × 89 mm), coins arrondis rayon 3 mm.
- Fond perdu 3 mm de chaque côté → fichier 69 × 94 mm.
- Zone de sécurité : texte et QR à au moins 3 mm du bord de coupe.
- 300 dpi minimum → **815 × 1110 px** par face avec fond perdu (poker).
- Carton 300–330 g/m² à âme noire ou bleue (opacité), pelliculage toilé (linen).
- Couleurs : fournir en RVB sauf demande CMJN de l'imprimeur ; prévoir que
  les couleurs vives de l'écran ternissent en CMJN → toujours un BAT physique.
- Polices : celles du carnet (`carnet/PolicesCarnet.kt`, `assets/fonts`) —
  vérifier leur licence d'impression ; les vectoriser/incorporer dans le PDF.
- QR codes (échange de cartes) : au moins 15 × 15 mm, tester le scan sur
  l'épreuve imprimée.
- Dos commun à toutes les cartes (identique pour le jeu), recto propre à chaque carte.

**Exigence : qualité professionnelle, non négociable.** Ne jamais proposer
l'option la moins chère d'un imprimeur.

- Carton carte à jouer ~310 g/m² à âme noire ou bleue (pas un simple papier
  350 g) : MakePlayingCards « M31 » ou « S33 », jamais le carton standard.
- Pelliculage toilé (linen) obligatoire.
- Découpe à l'emporte-pièce, bords nets et réguliers, coins arrondis 3 mm.
- Quadrichromie offset ou numérique haut de gamme, noirs profonds.
- Fichiers convertis en CMJN avec le profil ICC de l'imprimeur ; export
  vectoriel quand c'est possible (le code dessine les cartes), sinon ≥ 300 dpi.
- BAT physique obligatoire avant toute série.
- Option premium : dorure à chaud ou vernis sélectif sur rares et très rares
  (beau et difficile à contrefaire).
- Sélection de l'imprimeur **sur pièce** : 2–3 prototypes chez deux
  imprimeurs différents, comparés en main (rigidité, glisse, couleurs, coupe).
- Coût de cette qualité : +20 à 40 % par rapport à l'entrée de gamme.

## 3. Produire les fichiers

Les cartes ne sont pas des images dans le dépôt : elles sont dessinées par le
code (`CarteCarnet.kt`, `CadreOrne.kt`, `Paysages.kt`, `Blason.kt`).
Deux voies :

1. **Export depuis l'app — la voie retenue** (`carnet/ImpressionCarte.kt`,
   2026-10-26) : appui long sur « Partager » dans le lecteur de cartes, puis
   « Cette carte » ou « La carte Fierkelsmaart ». L'appli dessine le recto
   avec son propre code (`CarteCarnet.complete(…, impression = true)` : écus
   COÛT et TYPE, pouvoir des cartes spéciales, sans médaillon, saison, sceau
   ni plume ; depuis le 2026-10-29, le paysage en cartons du théâtre de
   papier, figés, par `CarteOrnee.enTheatre()` : coulisses des rares, nuage
   des très rares, voir la skill `direction-artistique`), à 600 dpi,
   69 × 94 mm fond perdu compris (1630 × 2220 px), et
   l'envoie par le partage Android. La carte de l'appli (300 × 440) est plus
   étroite que le poker : posée sur 84 mm de haut (à 86, la ligne du bas
   touchait la limite de sécurité), le reste est le métal du palier.
   **Pour la boîte entière** (2026-10-29) : `python3 scripts/rectos_boite.py
   carnet` (le carnet des 52 cartes B1, à poser dans
   `shared_prefs/carnet_cartes.xml` d'un build debug sur l'émulateur), puis
   `scripts/exporter_rectos.sh 52` (lecteur ouvert sur la première carte, tri
   « Récentes »), puis `scripts/rectos_boite.py assembler` (img2pdf requis).
   Il écrit le 600 dpi dans `impression/boite/` (privé) et la version 300 dpi
   publique dans `cartes-imprimables/boite/` (`rectos_52.pdf`, `liste.csv`),
   comme Medhi l'a choisi.
2. **Redessin** (script Python/HTML + Playwright, `NODE_PATH=$(npm root -g)`) :
   reproduire la mise en page à partir des JSON d'assets. Écarté pour les
   rectos après le premier BAT de la Fierkelsmaart, jugé « moins beau que
   sur le téléphone » par le propriétaire : il reste bon pour la planche de
   BAT (traits de coupe, spécifications, signature) autour du PNG exporté, et
   pour le verso commun.

Sortie attendue, **jamais dans le dépôt public** (dossier `impression/`
ignoré par `.gitignore`, ou dépôt privé) :
`impression/<jeu>/recto/NNN_<mot>.png`, `impression/<jeu>/dos.png`, plus un
`planche.pdf` (une carte par page, fond perdu inclus) et un `liste.csv`
(numéro, mot, série, rareté) pour vérifier l'ensemble avant envoi.

Contrôles avant envoi : nombre de fichiers = nombre de cartes prévu,
orthographe luxembourgeoise relue, aucun texte dans la marge de 3 mm, QR scannés.

## 4. Budget indicatif (hors TVA 17 % et livraison)

Ordres de grandeur, à confirmer par devis :

| Quantité | Imprimeur | Jeu de 54 | Coffret 248 cartes |
|---|---|---|---|
| 1–3 prototypes | Impression à la demande (MakePlayingCards, Printerstudio) | 12–20 € | 50–80 € |
| ~100 | Idem, tarif dégressif | 6–10 € | 25–40 € |
| 500+ | Offset européen (Ludo Fact, Delano, Spielkartenfabrik Altenburg, Cartamundi) | 1,5–5 € | 8–15 € |

À ajouter : livraison vers le Luxembourg (30–150 €), BAT physique (30–80 €),
finitions spéciales (dorure, boîte rigide) en sus.

## 5. Calendrier

Prototype à la demande : 1–2 semaines. Offset : 3–6 semaines de production
après validation du BAT. Pour un événement (ex. Fierkelsmaart, avril 2027),
commander le prototype ~3 mois avant et lancer la série ~2 mois avant.

## 6. Protéger les cartes contre la copie

Le dépôt est public : le code qui dessine les cartes et les données sont
lisibles par tous. On ne peut pas empêcher la copie, seulement la rendre
illégale à la vente, sans valeur, et reconnaissable.

1. **Juridique (le plus efficace)**
   - Licence des visuels : `LICENSE-VISUELS.md` (en place). Code MIT,
     cartes et visuels tous droits réservés **sauf usage scolaire et
     éducatif gratuit**. Toute vente ou édition demande un accord écrit.
     Les dictionnaires gardent leurs licences (`NOTICE.md`).
   - Sur chaque carte imprimée et sur la boîte : « © Lëtzebuergesch Clavier
     — usage scolaire autorisé, vente interdite ».
   - Marque « Lëtzebuergesch Clavier » + logo déposés au BOIP (Benelux),
     ~250–300 € pour 10 ans : c'est ce qui permet d'agir contre un jeu vendu.
2. **Ce qui est public, ce qui ne l'est pas** (propriétaire, 2026-10-26)
   - **Public**, dans `cartes-imprimables/` (README, licence des visuels) :
     planche de la boîte, dos commun, scripts de dessin (`carte_appli.py`,
     `verso_luxe.py`). La copie scolaire est voulue ; chaque dos porte
     « © Lëtzebuergesch Clavier · Usage scolaire libre · vente interdite ».
   - **Jamais public** : la clé privée et les codes signés (un code publié
     donne ses cartes à tous), et la Fierkelsmaart tant que l'organisateur
     n'a pas donné son accord écrit (BAT et `generer_bat.py`, `bat_luxe.py`).
     Ils vivent dans `impression/` (ignoré) et dans l'archive que garde le
     propriétaire ; à rapporter dans une nouvelle session.
   - Ce qui distingue la boîte officielle d'une copie : la **carte code**
     (cartes ajoutées au carnet), le carton à âme noire, le toilé, la dorure.
     Vérifier `git status` avant tout commit : rien de `impression/`.
3. **Authenticité : la carte code** (en place depuis le 2026-10-26, voir
   `CESSION-CARTES.md` § 8)
   - Pas un QR par carte (15 mm au moins, trop de place prise au dessin, et
     le dos doit rester identique) : **une carte code** par boîte (sur une des
     2 cartes de règle), par paquet, ou au stand. Un scan verse ses cartes
     dans le carnet, provenance « carte en papier ».
   - Codes signés par `scripts/codes_cartes.py` (`@B1 -n 500 -o
     impression/codes/B1`) avec `impression/cle_cartes/privee.pem` (hors
     dépôt ; le propriétaire en garde une copie hors du conteneur). Chaque
     code a sa série : **impression à données variables** (un QR différent
     par boîte), simple en numérique, à demander au devis en offset.
   - La photo de la carte a été écartée : ML Kit envoie des statistiques à
     Google, et un moteur hors ligne pèse plusieurs mégaoctets.
   - Finitions difficiles à reproduire : dorure, vernis sélectif, âme bleue.
4. **Politique décidée** : copie scolaire et éducative tolérée, usage
   commercial interdit. Ne pas proposer de mesure qui gênerait les classes.

## 7. Vente en paquets (décisions d'octobre 2026)

À revoir avec les vrais devis ; refaire les calculs plutôt que recopier.

### La gamme (révisée le 2026-10-23, après la règle du jeu)

Les cartes sont d'abord un **jeu** : la règle est publiée sur
`docs/regle-du-jeu.md` (Bataille des mots dès 6 ans, Wuertduell dès 8 ans,
rien d'autre que les cartes). Le produit principal est donc ce qui permet de
jouer tout de suite, et les paquets de 6 deviennent le complément.

**Combien de cartes pour une partie** (simulation de 4 000 parties,
`scripts/simulation_wuertduell.py`, vrais mots du dictionnaire, joueurs automatiques
gloutons) :

| Paquet par joueur | Tours (médiane, 90 %) | Cartes utilisées par joueur | Pioche épuisée |
|---|---|---|---|
| 20 | 7, 9 | 17 | 4 % |
| 25 | 7, 9 | 17 | 0 % |
| 26 | 7, 9 | 17 | 0 % |
| 30 | 7, 9 | 17 | 0 % |

Une partie consomme ~17 cartes par joueur (5 trésor + 5 main + ~7 pioches),
soit ~34 à deux. La règle fixe **26 cartes par joueur** : jamais de pioche
vide, de la marge pour des enfants qui jouent plus lentement que des
automates, et les deux paquets font **les 52 cartes d'un jeu classique**
(propriétaire, 2026-10-26 ; 25 auparavant). Composition d'un paquet de 26
(`scripts/candidats_cartes.py`) : 14 noms, 5 verbes, 4 adjectifs, 3 nombres.

| Produit | Contenu | Rôle | Prix public (2026-11-01) |
|---|---|---|---|
| **Boîte de départ** (produit principal) | 54 cartes : 52 à jouer (2 paquets de 26 prêts à jouer) + 2 cartes de règle à la place des jokers | Jouer à deux dès l'ouverture ; sert aussi à la Bataille des mots | 9,90 € |
| Extension Schoul et Natur | 54 cartes comme la boîte : 2 paquets de 26 (Schoul, Natur) + 2 cartes de règle, ensemble `@E1` | Se joue seule ou avec la boîte ; composer son paquet | comme la boîte |
| Boîtes Niveau A1 et Niveau A2 | 54 cartes chacune, comme la boîte : Doheem (à la maison) contre Dobaussen (dehors), ensembles `@NA1` (n° 105–156) et `@NA2` (n° 157–208), `scripts/boites_niveaux.py` (2026-11-01) | Apprendre le vocabulaire d'un niveau en jouant ; se joue seule ou avec les autres boîtes | comme la boîte |
| Paquet de 6 (complément) | 3 C / 2 PC / 1 R ou mieux, voir plus bas | Faire évoluer son paquet, collectionner, échanger | 2 € |
| Coffret complet | toutes les cartes | Écoles, collectionneurs | 29 € |

**Pourquoi 54** : c'est le format d'un jeu de cartes standard, 52 cartes et
2 jokers ; le jeu garde ce principe, 52 cartes à jouer et 2 cartes de règle
(une par jeu, avec un QR vers `docs/regle-du-jeu.md`). Étui, découpe
et tarifs existent chez tous les imprimeurs (voir la ligne « Jeu de 54 » de la
section 4) : c'est le format le moins cher à produire en qualité.

Les prix publics ont été fixés le 2026-11-01 par le propriétaire, à partir de
ce qu'un parent paie (repères : Défis Nature, Uno, Dobble). Le calcul et ses
hypothèses sont dans la skill `business-modele` et son script
`scripts/modele.py` : un changement de prix se fait là, puis se reporte ici.

**Économie indicative de la boîte** (à refaire avec les devis) :

- Coût en offset européen, 500 boîtes, qualité exigée (section 2) :
  ~3–4,5 € la boîte avec étui (fourchette 1,5–5 € de la section 4, +20–40 %
  pour la qualité). En impression à la demande (~100) : 6–10 €, trop cher pour
  vendre à 9,90 € → réservé aux prototypes.
- Mise de départ : ~1 500–2 250 € de tirage + ~385 € de frais fixes
  (marque, prototypes, maquette).
- À 9,90 € : seuil de rentabilité ~190–270 boîtes (hors essais EN 71) ;
  400 vendues → bénéfice ~+1 300–2 100 €. En librairie (commission
  30–40 %), la boîte rapporte ~5,90–6,90 € : ne pas descendre sous 7,50 €,
  où la librairie fait perdre de l'argent.

**Les mots viennent du LOD** (2026-10-23) : `scripts/candidats_cartes.py`
compose la boîte (Déieren contre Iessen, noms jumelés par longueur : 50 % de
victoires de chaque côté en simulation) et l'extension (Schoul contre Natur,
54 cartes faites comme la boîte, 2026-10-28 : même courbe de Force, 48–52 %
contre ses paquets comme contre ceux de la boîte, aucun mot en commun),
dans `Dictionnaires/cartes/` : `selection.md` à relire, `selection.csv` pour
les fichiers, `candidats.csv` pour remplacer un mot. Verbes et adjectifs
choisis à la main (listes du script), sens et phrases pris au LOD. La famille
du jeu est le **genre** du nom (pastille), pas le paysage : la plupart de ces
mots n'ont pas de champ au carnet et tomberaient tous dans « Stad ».

**Les boîtes de niveau** (2026-11-01, `scripts/boites_niveaux.py`) prennent
leurs mots dans les séries « Niveau A1 » et « Niveau A2 » de l'appli
(`Dictionnaires/generate_niveaux.py`) et les rangent Doheem ou Dobaussen par
leur sens. Aucun mot de B1 ou E1. Le médaillon dit « Doheem A1 » : même
emblème d'un niveau à l'autre (maison, panneau), le nom dit la boîte.
**Ne plus relancer `candidats_cartes.py` pour B1 et E1** : depuis les dessins
du domaine public (2026-10-31), il choisit d'autres mots (Café, Kéis, Mëllech
remplacés) et décalerait toute la numérotation. Il garde les ensembles qu'il
n'écrit pas (NA1, NA2). La carte imprime le sens de l'appli en entier : relire
chaque glose (« Stull » donnait « chaise, selles », « lénks » « gauche, gay »).

**Conséquences pour les cartes :**

- La boîte demande des **verbes et des adjectifs**, que les 248 cartes de
  l'appli n'ont presque pas (enluminures = noms). Les choisir dans le
  dictionnaire, sens tirés du LOD (CC0), jamais de phrase RTL.
- Pour l'équilibre du jeu, le **coût (symboles de rareté) suit la longueur du
  mot** : 1–4 lettres ●, 5–7 ◆◆, 8–10 ★★★, 11 et plus ✦✦✦✦. Le tableau des
  raretés ci-dessous est à refaire selon cette règle avant tout fichier.
- Les deux paquets de la boîte ont une **composition fixe** (pas de hasard) ;
  le hasard et les très rares restent dans les paquets de 6.
- Gabarit papier : écu gauche = coût en gros, écu droit = pictogramme du
  type (fait le 2026-10-27, symboles Montessori, `carnet/PictoType.kt`) à la
  place de VUES et NIVEAU, qui n'ont pas de sens hors de l'appli. Numéro de
  collection en bas à gauche, « Wuertduell · n° 012/052 », le numéro dans la
  boîte sur le total de la boîte (`ImpressionCarte.numeroEdition`, 2026-12-12) :
  une fois une édition imprimée, ne plus réordonner `cartes_imprimees.json`.

**Raretés imprimées** : fixées à la main pour le papier (pas dérivées de
`luxemburgish_dict.json`, qui est en partie CC BY-NC → interdit à la vente).
Rare = beau (paysage de nuit, enluminure), pas « mot peu fréquent ».

| Rareté | Cartes |
|---|---|
| Commune | 140 |
| Peu commune | 70 |
| Rare | 30 |
| Très rare | 7 (les 7 cartes Jeux) |
| Ultra rare | 1 (la carte Fierkelsmaart) |

**La carte Fierkelsmaart** existe dans l'appli depuis le 2026-10-23
(`carnet/CarteFierkelsmaart.kt`, dessin `Porcelet` dans `CadreOrne.kt`) : un
porcelet devant un médaillon vert couronné de laurier, ruban doré « 2027 ».
Le mot a été ajouté au dictionnaire à la main (`MOTS_HORS_CORPUS`). Sa phrase
(« Fierkelsmaart 2027: mir sinn dobäi! ») est écrite pour la carte : elle peut
s'imprimer. Le dessin **s'inspire** du logo de l'organisateur sans le copier ;
avant de vendre une carte qui porte le nom de l'événement, demander l'accord
écrit de l'organisateur. Sur papier : à décider entre un tirage très rare
(ex. 1 paquet sur 50 à 100) et une carte offerte au stand, ou les deux.

Les phrases d'exemple **du LOD** s'impriment (`luxemburgish_exemples.json`,
CC0, avec leur traduction officielle du ZLS) : ce sont celles des cartes de
l'appli. Ne jamais imprimer celles de `luxemburgish_cloze.json` (Wuertlück,
corpus RTL, CC BY-NC), ni choisir les mots par le rang de fréquence de
`luxemburgish_dict.json` (dérivé du même corpus).
Crédit sur l'emballage : « Mots : LOD / ZLS (CC0) ».

**Paquet de 6 (complément de la boîte)** : 6 cartes = 3 communes, 2 peu communes, 1 rare ou mieux
(très rare ~1 paquet sur 6). La première idée (4/1/1) était trop dure.

**Compléter la collection (simulation, sans échange)** :

| Composition | Paquets (médiane) | 90 % des joueurs |
|---|---|---|
| 4 C / 1 PC / 1 R | ~330 | ~455 |
| 3 C / 2 PC / 1 R (retenu) | ~250 | ~345 |
| 6 C / 3 PC / 1 R (10 cartes) | ~165 | ~235 |

Le goulot est les peu communes puis rares/très rares. Compenser par :
l'échange (QR de l'application, coin « Je cherche / Je donne » au stand) et
un **coffret complet** de 248 cartes à 29 € (écoles, impatients). Le coût
pour compléter par paquets est chiffré dans la skill `business-modele` § 5.

**Prix et volume** :

- 2 € le paquet ; lot école 20 paquets pour 28 € (prix public − 30 %).
- **À 2 €, le tirage se fait en offset** (≥ 1 000 paquets, ~0,60–0,80 € le
  paquet). En impression à la demande qualité (~1,25–1,40 € le paquet,
  1,50–1,70 € avec dorure), 500 paquets à 2 € ne couvrent pas les frais
  fixes, et la librairie fait perdre de l'argent.
- Frais fixes ~385 € (marque BOIP ~275, prototype ~60, maquette pochette ~50),
  hors emplacement de stand et essais EN 71.
- Tirage offset de 1 000 : avance ~600–800 € ; seuil de rentabilité
  ~490–590 paquets ; ~800 vendus (80 %) → bénéfice ~+400–600 €.
- Librairies : 30–40 % de commission → le paquet rapporte ~1,20–1,40 €,
  plancher ~1,35 €.
- TVA : franchise probable sous ~50 000 €/an au Luxembourg — à vérifier.
  Statut (indépendant, asbl) à valider par la Chambre de commerce ou un comptable.

**Emballage** : pochette scellée ou kraft étiquetée ; mentions fabricant et
adresse, © et licence (voir section 6), crédit LOD/ZLS. Pas d'avertissement
« moins de 3 ans » (propriétaire, 2026-11-01 : pas de petits éléments), sauf
si le laboratoire le demande. **Rien de provisoire dans un fichier
d'impression** (même date) : une mention inconnue (éditeur, EAN, lot, CE,
pays) ne s'imprime pas, le BAT la signale. L'EAN va sous l'étui, barres
raccourcies.

**Étuis et présentoir** (2026-11-01) : `scripts/emballage.py` dessine l'étui à
rabats droits de chaque boîte (intérieur 64,5 × 89,5 × 19 mm, à caler sur le
gabarit de l'imprimeur), même habit que le dos des cartes, une couleur par
produit (rouge B1, vert E1, bleu NA1, violet NA2), trois vraies cartes en
éventail ; `scripts/presentoir.py` le présentoir de comptoir (12 étuis en
4 colonnes, fronton 274 × 190 mm, hauteur 290 mm). Sorties et fiche technique
dans `impression/emballage/` (`LISEZMOI.md` : matières, montage, mentions à
compléter : éditeur, EAN GS1 Belgium & Luxembourg, lot, CE). Relancer les deux scripts
après un nouvel export de rectos.

Repris des paquets de cartes du commerce (Panini Adrenalyn XL, examinés le
2026-10-27), à demander au devis :

- **Les chances imprimées sur la pochette** : « 6 cartes : 3 communes,
  2 peu communes, 1 rare ou mieux · très rare : environ 1 paquet sur 6 ».
  Honnête pour des enfants, rassurant pour les parents.
- **Pochette opaque et scellée** (métallisée ou kraft épais thermoscellé) : on
  ne doit pas repérer une rare à la lumière ni rouvrir sans trace.
- **« 6 Kaarten » dans un coin du recto**, l'année de l'édition, et au dos le
  fabricant et son adresse, FSC si le carton l'est, le logo de tri, un
  **code-barres EAN** (indispensable en librairie, adhésion GS1 Belgium & Luxembourg),
  les mentions en lb, fr, de, en, pt.
- **Variantes numérotées** d'une même carte (métal ou dorure différents,
  « 07/50 ») : la rareté par la beauté, jamais par la Force. Demande
  l'impression à données variables, déjà nécessaire pour les codes.
- **Carte code** : le QR signé, avec dessous « Scanne avec Lëtzebuergesch
  Clavier » et l'adresse du site. Pas de date d'expiration (les codes ne se
  révoquent pas, et elle pousse à l'achat) ; pas de code court à taper
  (sans serveur, il se devinerait).
- À ne pas reprendre : les cartes plus fortes parce que plus rares, un dos
  qui change d'une carte à l'autre.

**Calendrier Fierkelsmaart (avril 2027)** : marque et statut en novembre,
fichiers et prototypes décembre–janvier, BAT et série en février.

### Jeux de démonstration et supports de stand (2026-11-01)

Pour les animations et les stands (skill `animations-communes`), avant que
les boîtes existent :

- **Combien** : 10 jeux de 52 cartes pour un atelier de 16 enfants, un jeu
  pour deux plus deux de réserve. Les cartes passent dans des mains
  d'enfants : prévoir d'en remplacer environ un sur cinq par saison
  (hypothèse).
- **Deux voies, au choix du propriétaire** :
  1. **Des prototypes en impression à la demande**, avec la qualité du § 2 :
     12–20 € le jeu (§ 4), soit environ 120–200 € pour 10. Ils montrent le
     vrai produit, ce qui compte devant un parent, et servent aussi de BAT.
  2. **Les PDF de `cartes-imprimables/` imprimés sur carton** chez un
     imprimeur de proximité : moins cher, mais sans la qualité du § 2. Ils
     portent la mention « usage scolaire » et ne se présentent pas comme
     le jeu officiel.

  Recommandation : la voie 1 pour les stands et les ateliers, la voie 2
  pour les jeux laissés aux écoles.
- **Un jeu laissé à une bibliothèque ou à une école** après un cycle se
  compte dans le budget de l'animation ou du dossier de subvention (skill
  `subventions` § 4). Il n'est pas offert sans être compté.
- **Le coût des jeux de démonstration** entre dans les frais de lancement de
  `scripts/modele.py`, dans la skill `business-modele` (`FRAIS_FIXES`), dès
  que la voie est choisie.

**Supports de stand** :

- le flyer triptyque existant
  (`LuxKeybPlayStore/graphics/flyer-triptyque/`, PDF et source HTML) ;
- **une affiche A3, à créer** selon `docs/charte-graphique.html`, avec deux
  QR codes : la réservation
  (`https://famibelle.github.io/LuxKeyb/commander.html`) et l'installation
  de l'appli. Tester le scan sur l'épreuve imprimée, comme au § 2 ;
- un kakemono plus tard, si les stands se multiplient.

### Éditions marquées d'un sponsor (décembre 2026)

Le propriétaire accepte qu'un sponsor mette son logo sur la carte, sur la boîte
ou là où il le souhaite (`recherche-financement` § 5 et § 7). Pour
l'imprimeur, c'est **une variante** :

- **fichiers et BAT propres**, donc un minimum d'impression propre : le coût
  d'une variante n'est dans aucun chiffre de ce fichier ni de
  `business-modele`. **À demander en devis avant de promettre quoi que ce
  soit** (le bandeau de l'étui d'abord, les cartes ensuite) ;
- le plus sûr est une **édition offerte** (écoles, bibliothèques), payée par le
  sponsor, plutôt qu'un dos différent dans le tirage de vente ;
- logo **vectoriel** fourni par le sponsor, avec son autorisation écrite ;
  **aucun marquage provisoire** dans un fichier d'impression ;
- mêmes encres et mêmes certificats que le reste du tirage
  (`conformite-jouet`) ; un nouveau fichier ne dispense pas des essais.

## 8. Contexte : porteur du projet basé au Luxembourg

- **Choisir un imprimeur dans l'UE** (Cartamundi à Turnhout en Belgique,
  Ludo Fact et Altenburg en Allemagne, Delano en Pologne) : pas de douane.
  MakePlayingCards/Printerstudio expédient de Hong Kong → TVA d'import 17 %
  + frais de dédouanement du transporteur à la livraison ; acceptable pour
  un prototype, à éviter pour la série. Cartamundi : ~3 h de route,
  visite/BAT sur place possible.
- **Statut, TVA, factures, assurance** : skill `asbl-administratif` (asbl
  recommandée, franchise de TVA, autorisation d'établissement à vérifier).
- **Marque** : le BOIP couvre le Benelux, donc le Luxembourg.
- **Stands et animations** : skill `animations-communes` (qui solliciter,
  emplacement, matériel, autorisations de vente).
- **Débouchés locaux** : librairies (Ernster, Librairie Alinéa…), écoles via
  enseignants de luxembourgeois, Institut national des langues (INLL),
  boutiques souvenirs.
- Ces informations administratives sont générales : faire confirmer par
  guichet.lu ou la Chambre de commerce, ne jamais les présenter comme
  certaines.

## 9. Vente en ligne (décisions du 2026-10-28)

Tout est dans `BOUTIQUE-CARTES.md` ; l'essentiel :

- **Impression à la demande, envoi direct** par l'imprimeur chez le client,
  paiement par **Stripe Payment Links**, livraison **LU, BE, FR, DE**.
- **Imprimeur de l'UE obligatoire** pour l'envoi direct : depuis Hong Kong
  (MakePlayingCards), le client paie à la livraison TVA, 3 € de douane par
  article (depuis le 1er juillet 2026) et frais de dédouanement. À défaut,
  impression à la demande **par lots** livrés au Luxembourg, puis POST.
- **Prix** : 9,90 € la boîte et l'extension (§ 7, 2026-11-01). À l'unité,
  la boîte livrée coûte ~18–30 € : ce prix suppose l'offset, jamais
  l'impression à la demande (skill `business-modele` § 3 et § 4).
- **Carte code par e-mail** (`scripts/commandes.py`, réserve
  `impression/codes/B1-boutique`) : la carte de règle d'une boîte imprimée à
  la demande ne porte **aucun** code signé.
- En ligne : la boîte et l'extension *Schoul* et *Natur* (54 cartes chacune,
  codes `@B1` et `@E1`), un lien Stripe par produit avec l'autre en article
  optionnel ; plus tard le coffret. **Pas les paquets de
  6** (hasard et pochette scellée impossibles à la demande).
- Avant d'ouvrir : statut, TVA de l'envoi depuis un autre pays (AED),
  conditions de vente, mentions légales, **marquage CE et EN 71** (jouet dès
  6 ans, âge à confirmer), notice des données de la boutique. Certificats
  EN 71-3 à demander dans chaque devis : `CONFORMITE-JOUET.md` § 3 et § 9
  (skill `conformite-jouet`).

## 10. Comment répondre

- Toujours demander ou supposer explicitement : quel ensemble de cartes,
  combien d'exemplaires, boîte ou non.
- Donner les prix comme fourchettes, jamais comme devis.
- Proposer d'abord un prototype avant toute série.
- Rappeler la section 6 dès qu'on produit des fichiers d'impression.
- Rappeler l'exigence de qualité (section 2) et les décisions de vente
  (section 7) ; les présenter comme des estimations, pas des devis.
- Répondre en français par défaut.
