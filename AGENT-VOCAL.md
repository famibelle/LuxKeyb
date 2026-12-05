# L'agent vocal : présenter le clavier, les cartes, suivre les commandes

Note du 5 décembre 2026, **brouillon à relire par Medhi**. À la racine, elle
n'est publiée ni sur le site ni dans l'APK. Rien n'est souscrit : c'est ce
qu'on collerait dans l'AI Voice Agent d'Aircall (ou un service équivalent)
le jour où on le met en place.

Voir aussi : [`BOUTIQUE-CARTES.md`](BOUTIQUE-CARTES.md) (la chaîne des
commandes), [`BOUTIQUE-SHOPIFY.md`](BOUTIQUE-SHOPIFY.md) (l'option Shopify),
[`CONFORMITE-JOUET.md`](CONFORMITE-JOUET.md) (ce qui bloque la vente),
skill `textesPublics` (le ton).

---

## 1. Ce que l'agent fait, et ce qu'il ne fait pas

Langues : **français, anglais, allemand**. Il répond dans la langue de la
personne. Il ne parle pas luxembourgeois (aucun agent Aircall ne le parle) ;
il prononce seulement les noms des mots, des jeux et des boîtes.

| Il fait | Il ne fait pas |
|---|---|
| Présenter le clavier : à quoi il sert, comment l'installer | Prendre un paiement ou un numéro de carte bancaire |
| Présenter les cartes : les boîtes, les deux jeux, les prix | Annoncer une date de sortie (elle n'est pas fixée) |
| Expliquer la précommande et envoyer vers la page de réservation | Promettre un prix qui n'est pas sur la page (présentoir, port) |
| Suivre une commande (§ 4, selon l'outil de vente) | Modifier, annuler ou rembourser une commande |
| Passer la main à une personne, ou prendre un message de rappel | Dépanner un téléphone pas à pas au-delà de la FAQ |

**Passer la main à une personne** (ou prendre nom, numéro et motif pour un
rappel) quand on parle de : présentoir et commandes de commerces, mairies,
écoles ou associations, presse, colis perdu ou abîmé, remboursement,
rétractation, réclamation, ou quand la personne le demande.

## 2. Les consignes à coller dans l'agent

> Tu es l'assistant téléphonique de « De Lëtzebuerger Clavier », un projet
> indépendant qui fait un clavier luxembourgeois gratuit pour Android et le
> Wuertduell, un jeu de cartes pour apprendre le luxembourgeois.
>
> Réponds dans la langue de la personne : français, anglais ou allemand.
> Si elle parle luxembourgeois, dis-lui poliment que tu ne le parles pas
> encore et propose le français, l'allemand ou l'anglais.
>
> Parle simplement, en phrases courtes, comme à quelqu'un qui n'est pas à
> l'aise avec la technique. Dis ce que la personne peut faire, pas comment
> c'est fabriqué. Pas de mots techniques.
>
> Tu présentes le clavier, les boîtes de cartes et la précommande, et tu
> réponds sur le suivi des commandes, uniquement avec les informations de ta
> base de connaissances. Si tu ne sais pas, dis-le et propose qu'une
> personne rappelle.
>
> Ne prends jamais de paiement ni de numéro de carte bancaire. Pour réserver
> ou commander, envoie la personne vers la page de la boutique sur le site.
> N'annonce aucune date de sortie : elle n'est pas encore fixée. Ne donne
> aucun prix qui n'est pas dans ta base. Ne parle que du luxembourgeois et de
> ce projet : pas de comparaison avec d'autres marques.
>
> Passe l'appel à une personne, ou prends le nom, le numéro et le motif pour
> un rappel, pour : un présentoir ou une commande de commerce, de commune,
> d'école ou d'association ; la presse ; un colis perdu ou abîmé ; un
> remboursement ou une annulation ; une réclamation ; ou si la personne le
> demande.
>
> Au début de l'appel, dis que tu es un assistant automatique et que l'appel
> peut être enregistré.

**Accueil proposé** :

> « Moien ! Vous êtes bien chez De Lëtzebuerger Clavier. Je suis l'assistant
> automatique, et cet appel peut être enregistré. Je peux vous parler du
> clavier luxembourgeois, du jeu de cartes Wuertduell, ou de votre
> commande. Que puis-je faire pour vous ? »

## 3. La base de connaissances

Faits relevés le 5 décembre 2026 sur `docs/index.html`, `docs/faq.html` et
`docs/precommande.html`. **À refaire à chaque changement de ces pages.**

### Le clavier

- **Ce que c'est** : un clavier pour téléphone Android qui aide à écrire en
  luxembourgeois. Slogan : « Vous le parlez. Maintenant, vous l'écrivez. »
- **Ce qu'il fait** :
  - il propose le mot suivant (après « nach eng », il propose « Kéier ») ;
  - il met les accents à leur place (« schwatzen » devient « schwätzen ») ;
  - il rattrape les fautes de frappe (« Schueberfuer » devient
    « Schueberfouer ») ;
  - il met la majuscule aux noms, comme le veut l'orthographe ;
  - la dictée : on touche le micro, on parle en luxembourgeois, le texte
    s'écrit avec la ponctuation.
- **On peut aussi écrire en français** sans changer de clavier.
- **Les mots** viennent du dictionnaire officiel de la langue (le
  Lëtzebuerger Online Dictionnaire) et de textes luxembourgeois ouverts.
- **Prix** : gratuit, sans publicité, sans achat, sans compte à créer.
- **Téléphones** : Android 7.0 ou plus récent. **Pas sur iPhone.** Sur
  ordinateur ou iPhone, on peut l'essayer sur le site.
- **Place** : 7 Mo, à peu près deux photos.
- **Internet** : seulement pour le télécharger et pour la dictée. Le reste
  marche sans réseau.
- **Confidentialité** : ce que vous tapez reste sur votre téléphone. Seule
  la dictée envoie votre voix, quand vous touchez le micro, au service de
  l'Université du Luxembourg, qui l'écrit sans la garder.
- **Installer** : chercher « De Lëtzebuerger Clavier » sur Google Play,
  installer, puis suivre le guide de l'application, qui montre comment
  activer le clavier.
- **Questions fréquentes** :
  - *Android affiche un avertissement* : il s'affiche pour tous les claviers
    au moment de les activer. Celui-ci n'envoie rien de ce que vous tapez.
  - *Le clavier n'apparaît pas* : il est activé mais pas choisi. Toucher un
    champ de texte, puis l'icône de clavier en bas de l'écran, et choisir
    « De Lëtzebuerger Clavier ».
  - *Mes mots sont soulignés en rouge* : activer le correcteur du clavier
    dans Paramètres, Système, Clavier, Correcteur orthographique.
  - *Mon ancien clavier disparaît ?* Non, il reste ; on passe de l'un à
    l'autre quand on veut.
- **Les jeux de l'application** : sept petits jeux (Wuertsich, Wuertmix,
  Wuertriet, Wuertlück, Zuelwuert, Kräizwuert, Wuertplaz). Chaque mot gagné
  devient une carte dans le carnet de l'application.

### Les cartes : le Wuertduell

- **Ce que c'est** : un jeu de cartes pour apprendre le luxembourgeois en
  jouant, à deux autour d'une table. On lit les mots à voix haute, et ils
  restent.
- **Quatre boîtes de 54 cartes** (52 cartes de jeu et 2 cartes de règle).
  Chaque boîte se joue seule ; aucun mot n'est dans deux boîtes.
  - **La boîte de départ** : Déieren contre Iessen, les animaux contre ce
    qu'on mange.
  - **L'extension** : Schoul contre Natur, l'école contre la nature.
  - **Niveau A1** : Doheem contre Dobaussen, les premiers mots, à la maison
    et dehors.
  - **Niveau A2** : Doheem contre Dobaussen, la suite, pour aller plus loin.
- **Prix** : 9,90 € la boîte ; 34,90 € la collection complète des quatre
  boîtes (216 cartes), soit 4,70 € d'économie. Le port s'ajoute pour une
  livraison.
- **Deux jeux dans chaque boîte** :
  - *la Bataille des mots*, 2 joueurs, 5 minutes : chacun retourne une carte
    et lit son mot ; le mot le plus long gagne les deux cartes ;
  - *le Wuertduell*, 2 joueurs, 15 minutes : on pose des noms, on les
    renforce avec un adjectif ou un verbe, puis on attaque ; dire le sens du
    mot à voix haute donne un point de plus.
- **Les cartes continuent sur le téléphone** : dans chaque boîte, un code
  ajoute ses cartes au carnet de l'application.
- **Le présentoir de comptoir** : douze boîtes, trois de chaque sorte, pour
  une librairie, un magasin, une bibliothèque ou un stand. Prix fixé au cas
  par cas : **passer la main**.
- **Où va l'argent** : le projet deviendra une association sans but lucratif
  avant la première vente. Ce que rapporte une boîte paie l'impression et le
  tirage suivant, puis sert à baisser le prix, améliorer l'application
  gratuite et créer de nouvelles cartes.

### La précommande (aujourd'hui)

- On **réserve sans payer**, sur la page de la boutique du site, en une
  minute. Réserver n'engage à rien.
- L'impression part **dès que 350 boîtes sont réservées**. On écrit alors à
  chaque personne pour confirmer et payer sa réservation.
- Livraison **six à huit semaines** après le lancement de l'impression, au
  Luxembourg, en Belgique, en France ou en Allemagne (port en plus), ou
  retrait sans frais lors d'une animation au Luxembourg.
- **Date de sortie : pas encore fixée.**
- Adresse du site : famibelle.github.io/LuxKeyb (la boutique est dans le
  menu, « La boutique du Wuertduell »).

## 4. Le suivi des commandes : ce que l'agent peut faire, selon l'étape

| Étape | Ce qui existe | Ce que dit l'agent |
|---|---|---|
| **Aujourd'hui : réservations** (Formspree) | une liste d'adresses, pas de commande | « Votre réservation est gardée ; vous recevrez un e-mail dès que l'impression se prépare. » Il ne peut pas vérifier une réservation ; si la personne doute, il propose de réserver à nouveau sur le site ou prend un message. |
| **Vente ouverte avec les liens Stripe** (plan actuel) | `registre.csv` de `scripts/commandes.py`, numéros `WD-0001` | Aircall ne lit pas ce registre. L'agent donne les délais généraux, demande le numéro `WD-…` et l'e-mail de commande, et **prend un message** pour une réponse par e-mail. |
| **Vente ouverte avec Shopify** | les commandes dans Shopify | L'action Shopify d'Aircall retrouve la commande pendant l'appel : statut, expédition, suivi. C'est le seul cas où l'agent suit vraiment une commande seul. |

**Conséquence** : un vrai suivi de commande au téléphone suppose Shopify
(décision du propriétaire, `BOUTIQUE-SHOPIFY.md` § 6), ou une action sur
mesure d'Aircall branchée sur le registre, à vérifier (§ 6).

## 5. Avant de mettre l'agent en ligne

1. **Pas de vente avant** l'asbl, la conformité des jouets et les pages
   légales (`BOUTIQUE-SHOPIFY.md` § 1). L'agent peut présenter et parler de
   la réservation avant ; il ne vend pas.
2. **Une vente par téléphone est une vente à distance** : informations avant
   l'achat, confirmation écrite, rétractation de 14 jours. L'agent renvoie
   vers la page de paiement, ce qui garde ces étapes sur le site.
3. **L'enregistrement des appels** : l'annoncer au début (accueil § 2), le
   dire dans la politique de confidentialité, vérifier la durée de
   conservation chez Aircall et l'hébergement à Francfort pour les comptes
   européens.
4. **La prononciation** : faire dire à la voix française, puis allemande,
   « Wuertduell », « Lëtzebuerger Clavier », « Déieren », « Iessen »,
   « Schoul », « Doheem », « Dobaussen », « Gromperekichelcher ». Si elle
   écorche, écrire la prononciation dans la base (par exemple « Wuertduell,
   prononcé vouert-douell »).
5. **Essais** : dix appels de test (un par question de la FAQ, une demande
   de présentoir, une demande de remboursement, une personne qui parle
   luxembourgeois, une personne qui veut payer par téléphone) avant
   d'ouvrir le numéro.
6. **Ne pas importer** les adresses des réservations dans Aircall.

## 6. À demander à Aircall

- Prix du forfait Starter AI au Luxembourg, et ce que couvre le minimum de
  100 $ par mois vu sur la page des prix.
- Un numéro luxembourgeois (+352).
- L'agent peut-il envoyer par SMS ou par e-mail le lien de la boutique
  pendant l'appel ?
- Une action sur mesure (appel d'une adresse web) peut-elle lire l'état
  d'une commande hors Shopify ?
- Durée de conservation des enregistrements et transcriptions, et
  possibilité de ne pas enregistrer.
