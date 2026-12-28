#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
🇱🇺 WUERTPLAZ — génération des grilles de chassé-croisé
======================================================

Produit `android_keyboard/app/src/main/assets/luxemburgish_chassecroise.json`,
l'actif du septième jeu : une grille vide, la liste des mots à y caser, et
aucune définition. Le joueur déduit des longueurs et des croisements.

    cd Dictionnaires
    python generate_chassecroise.py --strict

Comme `generate_crossword.py`, dont il réutilise le moteur de placement, ce
script ne reconstruit rien : il **consomme** les actifs déjà livrés — le
vivier du LOD pour les mots (73.3.0), la table des traductions pour les
gloses. Il tourne hors ligne, après `generate_translations.py`,
`generate_vivier_lod.py` et `generate_crossword.py`.

Ce que ce jeu fait et qu'aucun des six autres ne fait
-----------------------------------------------------

C'est le **seul jeu jouable sans connaître un mot de luxembourgeois**. Les six
autres supposent une compréhension préalable, ne serait-ce que pour lire la
définition : Kräizwuert demande de produire l'orthographe à partir du sens,
Wuertlück et Wuertriet font choisir, Wuertsich et Wuertmix montrent le mot mais
il faut savoir ce qu'on cherche. Ici les mots sont donnés et la déduction est
géométrique, donc un débutant complet entre par cette porte.

Quatre choix qui décident de la qualité des grilles :

1. **La solution doit être unique**, et c'est l'invariant propre à ce jeu.
   Si deux mots de même longueur peuvent s'échanger sans contredire un
   croisement, la grille a deux solutions et le joueur qui trouve la seconde
   se voit refuser une réponse juste. `solution_unique()` énumère les
   affectations possibles et rejette la grille au deuxième succès. Mesuré sur
   la livraison de Kräizwuert : 285 grilles sur 300 passaient déjà, donc la
   contrainte n'est pas chère — mais elle n'est pas gratuite, et surtout elle
   ne se voit pas à l'œil sur un JSON valide.

2. **La difficulté porte sur la géométrie, le vocabulaire suit le niveau.**
   Les mots étant affichés, leur rareté ne rend pas la grille plus dure : ce
   qui la rend dure, c'est le nombre de mots de même longueur (une longueur
   unique désigne son emplacement toute seule) et la taille de la grille.
   Mais ce sont les mots que le joueur apprend et gagne : depuis la 79.0.0
   chaque niveau suit la répartition de Kräizwuert (`PARTS`), pour que
   « Facile » donne vraiment des mots de débutant. Jusque-là, 78 % des mots de
   chaque niveau étaient hors des manuels A1 et A2.

3. **La glose est la récompense, pas l'indice.** Elle n'est pas affichée avant
   le placement, seulement quand le mot est verrouillé — donc deux filtres de
   `generate_crossword.py` tombent : une acception qui répète le mot
   (« Budget » → budget) n'est plus un cadeau mais une confirmation honnête, et
   la glose n'a plus besoin d'« apprendre quelque chose ». Reste l'exigence
   d'avoir une glose : 40 % du vivier n'en a aucune (noms propres, `Bettel`,
   `RTL`, `Esch`), et un mot muet romprait la promesse pour toute la grille.

4. **Les accents restent dans la grille**, comme dans Kräizwuert, et le vivier
   reste borné à l'alphabet du pavé. Ici le joueur ne les écrit pas, mais il
   les lit dans la liste et les reconnaît dans la grille : « GRÉNG » sans son
   accent enseignerait la faute que ces jeux existent pour corriger.

Attribution : les mots, leur rang et les gloses viennent tous du Lëtzebuerger
Online Dictionnaire (ZLS, CC0) depuis la 73.3.0. Voir CORPUS.md. Le jeu
affiche ces crédits ; ne pas les retirer.

Fait avec ❤️ pour préserver le Luxembourgeois
"""

import json
import os
import random
import sys
from collections import Counter, defaultdict
from datetime import datetime
from pathlib import Path

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from LuxembourgishComplet import _classe_de_casse
import generate_crossword
from generate_crossword import (
    ALPHABET,
    ESSAIS_PAR_GRILLE,
    LONGUEUR_MAX,
    LONGUEUR_MAX_ACCEPTION,
    LONGUEUR_MIN,
    LONGUEUR_MIN_MAJUSCULE,
    LONGUEUR_MIN_MINUSCULE,
    MOTS_MIN_LIVRABLE,
    ACCEPTIONS_MAX,
    _cases,
    _construire_une_grille,
    _densite,
    _dun_seul_tenant,
    _suites,
    charger_actifs,
    charger_vivier_lod,
    sans_noms_propres,
    est_nom_propre_lod,
    contient,
    garantir_mots,
    imprimer_repartition,
    mots_du_magazine,
    sans_tranches,
    tranche,
)

if sys.platform.startswith('win'):
    import codecs
    sys.stdout = codecs.getwriter('utf-8')(sys.stdout.buffer, 'strict')
    sys.stderr = codecs.getwriter('utf-8')(sys.stderr.buffer, 'strict')

RACINE_ASSETS = Path(__file__).resolve().parent.parent / \
    "android_keyboard/app/src/main/assets"
CHEMIN_GRILLES = RACINE_ASSETS / "luxemburgish_chassecroise.json"
DOSSIER_BACKUPS = Path(__file__).resolve().parent / "backups"

# Graine fixe, pour la même raison que dans les autres générateurs : deux
# exécutions sur les mêmes actifs doivent produire le même fichier.
GRAINE = 20260907

# La tranche « rare » de Wuertplaz va plus loin que celle de Kräizwuert (9 000),
# d'une tranche de très rares : la nuit de l'album des paysages ne s'atteint
# que par eux, et Wuertplaz est le jeu qui la remplit (`garantir_cases`).
RANG_MAX = 10500

# Les trois niveaux, gradués sur la géométrie, avec leur répartition de mots.
#
# `collisions` est la part visée de mots qui partagent leur longueur avec un
# autre mot de la même grille. C'est *la* mesure de difficulté d'un
# chassé-croisé : un mot dont la longueur est unique se pose sans réfléchir, et
# une grille dont toutes les longueurs sont uniques se remplit sans déduction.
# La valeur n'est pas une borne mais une cible — parmi les grilles candidates
# qui passent l'unicité, on garde la plus proche. Une borne dure aurait fait
# échouer des niveaux entiers sans rien apporter.
NIVEAUX = {
    1: {"nom": "Facile", "taille": 9, "mots": 7, "collisions": 0.25,
        "tranches": {"A1": 6, "A2": 1}},
    2: {"nom": "Normal", "taille": 10, "mots": 10, "collisions": 0.55,
        "tranches": {"A1": 2, "A2": 5, "courant": 3}},
    3: {"nom": "Difficile", "taille": 11, "mots": 13, "collisions": 0.85,
        "tranches": {"A1": 1, "A2": 3, "courant": 5, "rare": 4}},
}

GRILLES_PAR_NIVEAU = 100

# Plus haut que le plafond de Kräizwuert (4) : le vivier étant six fois plus
# grand à tous les niveaux, la répétition n'est plus le risque. Reste utile
# comme garde-fou contre les mots aux lettres commodes.
MAX_GRILLES_PAR_MOT = 3

# Chaque case de l'album des paysages (un lieu à une heure) doit être atteinte
# par au moins ce nombre de mots des grilles, dans chaque langue : c'est le
# plancher de `SeriesPaysagesAssetTest`. Le tirage des grilles ne le garantit
# pas de lui-même. Depuis que les phrases d'exemple du LOD sont au corpus
# (2026-11-20), les mots du quotidien sont moins rares, et la case du soir du
# Haff Réimech n'avait plus que deux mots dans les grilles portugaises ; une
# autre graine ne faisait que déplacer le manque vers d'autres langues.
# `garantir_cases` répare donc après coup, grille par grille.
PLANCHER_CASES = 3
# 40 jusqu'à la 78 ; avec 30 % de rares au seul niveau Difficile (79.0.0), le
# tirage laisse plus de cases à compléter.
REPARATIONS_MAX = 150
ESSAIS_PAR_REPARATION = 600

# Nombre de solutions au-delà duquel on cesse de chercher : deux suffisent à
# rejeter la grille, et énumérer les suivantes ne dirait rien de plus.
SOLUTIONS_MAX = 2


def recompense_de(mot, glose):
    """La glose montrée quand le mot est verrouillé, ou None s'il n'y en a pas.

    Deux différences avec `definition_de()` de `generate_crossword.py`, et elles
    tiennent toutes deux à ce que la glose arrive **après** le placement :

    - Une acception qui répète le mot est gardée. « Budget » → budget ne livre
      rien puisque le mot est déjà posé ; c'est une confirmation, et le
      luxembourgeois empruntant beaucoup au français, la refuser coûterait
      1 445 formes pour rien.
    - Rien n'exige que la glose « apprenne quelque chose » : ce filtre existe
      pour les jeux qui font *chercher* le mot, pas pour celui qui le donne.

    Ce qui reste : les acceptions qui ne sont que des noms propres s'en vont
    s'il subsiste un sens commun (voir [sans_noms_propres]) — « Café : café »
    plutôt que « Café : café, Eschweiler-Halte » — et les locutions trop
    longues débordent de l'écran d'un téléphone, donc on les laisse tomber s'il
    reste autre chose.
    """
    retenues = [a.strip() for a in glose.split(",") if a.strip()]
    if not retenues:
        return None
    retenues = sans_noms_propres(retenues)
    courtes = [a for a in retenues if len(a) <= LONGUEUR_MAX_ACCEPTION]
    if courtes:
        retenues = courtes
    return ", ".join(retenues[:ACCEPTIONS_MAX])


def construire_vivier(dico, table):
    """Les mots casables, en un seul vivier.

    Mêmes exigences que Kräizwuert — un mot du vivier du LOD ([dico] : forme →
    (rang, niveau)), écrit dans l'alphabet du pavé, ni acronyme ni mot
    grammatical, et pas un nom propre — moins l'exigence que la glose ne
    contienne pas le mot, plus une borne de rang unique.

    Le refus des noms propres passe par [est_nom_propre_lod], partagé avec
    Kräizwuert : c'est le même défaut des deux côtés, et la livraison du
    2026-09-07 casait ici 115 communes, pays et prénoms. Un chassé-croisé de
    noms de localités n'apprend rien — le mot est donné, et la récompense
    « Beetebuerg : Bettembourg » ne fait que retraduire une carte.
    """
    print("\n🔤 CONSTRUCTION DU VIVIER")
    print("-" * 45)

    rejets = Counter()
    vivier = []

    for mot, (rang, niv) in dico.items():
        if rang > RANG_MAX:
            rejets["trop rare"] += 1
            continue
        if not (LONGUEUR_MIN <= len(mot) <= LONGUEUR_MAX):
            rejets["longueur"] += 1
            continue

        classe = _classe_de_casse(mot)
        if classe == "ACRONYME":
            rejets["acronyme"] += 1
            continue
        if classe == "MAJUSCULE":
            if len(mot) < LONGUEUR_MIN_MAJUSCULE:
                rejets["longueur"] += 1
                continue
        elif len(mot) < LONGUEUR_MIN_MINUSCULE:
            rejets["mot grammatical"] += 1
            continue

        majuscule = mot.upper()
        if any(c not in ALPHABET for c in majuscule):
            rejets["hors alphabet"] += 1
            continue

        cle = mot if mot in table else mot.lower()
        glose = table.get(cle)
        if not glose:
            rejets["sans glose"] += 1
            continue

        if est_nom_propre_lod(cle):
            rejets["nom propre"] += 1
            continue

        recompense = recompense_de(mot, glose)
        if recompense is None:
            rejets["glose vide"] += 1
            continue

        vivier.append({
            "m": majuscule,
            "f": mot,
            "g": recompense,
            "t": tranche(rang, niv, RANG_MAX + 1),
        })

    for motif, nombre in rejets.most_common():
        print(f"   ↩️  {nombre:>6} formes écartées — {motif}")
    print(f"   ✅ {len(vivier)} mots casables (rang ≤ {RANG_MAX})")

    longueurs = Counter(len(e["m"]) for e in vivier)
    detail = " · ".join(f"{n}:{longueurs[n]}" for n in sorted(longueurs))
    print(f"   📏 par longueur — {detail}")
    return vivier


def solution_unique(grille):
    """La grille se résout-elle d'une seule façon ?

    L'invariant de ce fichier. Un chassé-croisé ne donne pas de définitions :
    la seule chose qui désigne l'emplacement d'un mot est sa longueur et les
    lettres que ses croisements lui imposent. Si deux mots peuvent s'échanger
    en respectant tout cela, la grille a deux solutions — et comme le jeu ne
    peut en connaître qu'une, il refuse une réponse juste, ce qu'aucun joueur
    ne pardonne.

    L'énumération est un simple retour en arrière sur une bijection mots ↔
    emplacements. Elle tient parce qu'une grille compte au plus treize mots et
    que l'ordre d'essai attaque d'abord les emplacements les plus contraints :
    ceux dont peu de mots partagent la longueur, puis les plus croisés.
    """
    mots = grille["mots"]
    n = len(mots)
    lettres = [m["m"] for m in mots]
    cases = [_cases(m["m"], m["r"], m["c"], m["d"] == "H") for m in mots]

    # Pour chaque emplacement, les croisements : (rang dans ce mot, autre
    # emplacement, rang dans l'autre mot).
    occupants = defaultdict(list)
    for i, suite in enumerate(cases):
        for rang, case in enumerate(suite):
            occupants[case].append((i, rang))
    croisements = defaultdict(list)
    for occupation in occupants.values():
        if len(occupation) == 2:
            (a, i), (b, j) = occupation
            croisements[a].append((i, b, j))
            croisements[b].append((j, a, i))

    par_longueur = Counter(len(mot) for mot in lettres)
    ordre = sorted(
        range(n),
        key=lambda i: (par_longueur[len(lettres[i])], -len(croisements[i]))
    )

    affecte = [None] * n
    pris = [False] * n
    total = 0

    def poser(rang):
        nonlocal total
        if total >= SOLUTIONS_MAX:
            return
        if rang == n:
            total += 1
            return
        emplacement = ordre[rang]
        attendue = len(lettres[emplacement])
        for candidat, texte in enumerate(lettres):
            if pris[candidat] or len(texte) != attendue:
                continue
            if any(
                affecte[autre] is not None and lettres[affecte[autre]][j] != texte[i]
                for i, autre, j in croisements[emplacement]
            ):
                continue
            affecte[emplacement] = candidat
            pris[candidat] = True
            poser(rang + 1)
            affecte[emplacement] = None
            pris[candidat] = False
            if total >= SOLUTIONS_MAX:
                return

    poser(0)
    return total == 1


def taux_de_collision(grille):
    """Part des mots qui partagent leur longueur avec un autre de la grille.

    Zéro veut dire que chaque longueur désigne son emplacement toute seule et
    que la grille se remplit sans déduction ; un veut dire qu'aucun mot ne se
    place sans regarder ses croisements.
    """
    mots = grille["mots"]
    if not mots:
        return 0.0
    longueurs = Counter(len(m["m"]) for m in mots)
    partages = sum(1 for m in mots if longueurs[len(m["m"])] > 1)
    return partages / len(mots)


def construire_grilles(vivier, rng):
    """Construit la livraison, niveau par niveau.

    Pour chaque grille : plusieurs candidates, on écarte celles à solutions
    multiples, et parmi les survivantes on garde celle dont le taux de
    collision approche le mieux la cible du niveau. À taux égal, la plus dense
    l'emporte — une grille très croisée se déduit mieux qu'une étoile.
    """
    print("\n🧩 CONSTRUCTION DES GRILLES")
    print("-" * 45)

    grilles = []
    for niveau, base in NIVEAUX.items():
        reglage = dict(base, niveau=niveau)
        du_niveau = [e for e in vivier if e["t"] in base["tranches"]]
        usages = Counter()
        produites = 0
        rejets_unicite = 0
        collisions = []

        for _ in range(GRILLES_PAR_NIVEAU):
            meilleure = None
            meilleur_score = None
            # Les usages ne bougent qu'une fois la grille choisie.
            disponibles = _disponibles(du_niveau, usages)
            for _ in range(ESSAIS_PAR_GRILLE):
                candidate = _construire_une_grille(
                    disponibles, usages, rng, reglage)
                if candidate is None:
                    continue
                if not solution_unique(candidate):
                    rejets_unicite += 1
                    continue
                ecart = abs(taux_de_collision(candidate) - reglage["collisions"])
                score = (-ecart, _densite(candidate))
                if meilleur_score is None or score > meilleur_score:
                    meilleure, meilleur_score = candidate, score
            if meilleure is None:
                continue
            for mot in meilleure["mots"]:
                usages[mot["m"]] += 1
            grilles.append(meilleure)
            collisions.append(taux_de_collision(meilleure))
            produites += 1

        moyenne_mots = 0
        moyenne_collision = 0
        if produites:
            recentes = grilles[-produites:]
            moyenne_mots = sum(len(g["mots"]) for g in recentes) / produites
            moyenne_collision = sum(collisions) / produites
        print(f"   ✅ {reglage['nom']:<10} {produites:>4} grilles, "
              f"{moyenne_mots:.1f} mots, collisions {moyenne_collision:.0%} "
              f"(cible {reglage['collisions']:.0%}), "
              f"{len(usages)} formes employées, "
              f"{rejets_unicite} candidates non uniques écartées")

    return grilles


def champs_prevus(vivier):
    """Le champ que `generate_blasons.py` donnera à un mot, ou None pour lire
    les blasons livrés.

    Le blason d'un mot (son champ, donc le lieu de sa carte) n'est calculé que
    pour les mots de Kräizwuert, de Wuertplaz et de Wuertlück **en français**,
    sur la glose que la grille affiche. Une grille française neuve apporte des
    mots que l'actif ne classe pas encore : on les classe ici comme le fera
    `generate_blasons.py`, la main d'abord, puis le lexique — sur la glose de
    Kräizwuert ou de Wuertlück si le mot y est déjà, sinon sur sa récompense
    de Wuertplaz. Les autres langues lisent les blasons livrés : il faut donc
    générer le français, puis les blasons, puis les trois autres.
    """
    if generate_crossword.LANGUE != "fr":
        return None
    import generate_blasons as gb
    idx = gb.index_lexique()
    actifs = generate_crossword.RACINE_ASSETS
    familles = json.loads((actifs / "luxemburgish_familles.json").read_text(encoding="utf-8"))["familles"]
    rep = {}
    for tete, formes in familles.items():
        rep[tete] = tete
        for f in str(formes).split():
            rep.setdefault(f, tete)

    def tete_de(mot):
        return rep.get(mot) or rep.get(mot.lower()) or mot

    # Les emplacements déjà là, dans l'ordre de `charger_corpus` : Kräizwuert,
    # puis Wuertlück pour ce qui reste.
    gloses = {}
    for g in json.loads((actifs / "luxemburgish_crossword.json").read_text(encoding="utf-8"))["grilles"]:
        for m in g["mots"]:
            t = tete_de(m["f"])
            if t not in gloses or (m.get("g") and not gloses[t]):
                gloses[t] = m.get("g", "")
    traductions = json.loads((actifs / "luxemburgish_translations.json").read_text(encoding="utf-8"))["translations"]
    recompenses = {e["f"]: e["g"] for e in vivier}
    deja_wuertluck = {}
    for item in json.loads((actifs / "luxemburgish_cloze.json").read_text(encoding="utf-8"))["items"]:
        for mot in [item["a"]] + item.get("d", []):
            t = tete_de(mot)
            deja_wuertluck.setdefault(t, traductions.get(mot) or traductions.get(t) or "")
    livres = json.loads((actifs / "luxemburgish_blasons.json").read_text(encoding="utf-8"))["blasons"]
    memo = {}

    def champ(tete, forme):
        # L'appli cherche le blason sous la forme même quand la famille ne la
        # connaît pas (« Déif »), `generate_blasons.py` le range sous la forme
        # en minuscule (« déif ») : ces cartes-là n'ont pas de champ.
        if tete_de(forme) != tete:
            return (livres.get(tete) or {}).get("c")
        if tete not in memo:
            if tete in gb.MAIN:
                memo[tete] = gb.MAIN[tete]
            else:
                if tete in gloses:
                    glose = gloses[tete]
                elif forme in recompenses:
                    glose = recompenses[forme]
                else:
                    glose = deja_wuertluck.get(tete, "")
                memo[tete] = gb.champ_de(glose, idx) if glose else None
        return memo[tete]

    return champ


def traduits_partout():
    """Les formes glosées dans les quatre langues.

    Les blasons ne se calculent que sur les grilles françaises : une case que le
    français remplit d'un mot sans glose portugaise reste vide en portugais.
    """
    tables = []
    for suffixe in ("", "_de", "_en", "_pt"):
        chemin = generate_crossword.RACINE_ASSETS / f"luxemburgish_translations{suffixe}.json"
        tables.append(json.loads(chemin.read_text(encoding="utf-8"))["translations"])
    return set.intersection(*(set(t) for t in tables))


def equilibrer(vivier, cases, case_de, comptent):
    """Le vivier où chaque case de l'album pèse le même poids chez les rares.

    Une grille Difficile ne prend que quatre rares (79.0.0). Tirés au hasard,
    ils iraient surtout aux lieux de la ville, qui ont dix fois plus de mots,
    et laisseraient des dizaines de cases vides. Chaque mot rare est donc
    recopié en raison inverse du nombre de mots de sa case. Les autres
    tranches ne changent pas.
    """
    par_case = defaultdict(list)
    for e in vivier:
        if e["t"] == "rare" and comptent(e["f"]) and case_de(e["f"]) in cases:
            par_case[case_de(e["f"])].append(e)
    if not par_case:
        return vivier
    cible = max(len(l) for l in par_case.values())
    copies = []
    for liste in par_case.values():
        copies += liste * (cible // len(liste) - 1)
    return vivier + copies


def _ecart(grille):
    """La distance de la grille au taux de collision visé par son niveau."""
    return abs(taux_de_collision(grille) - NIVEAUX[grille["l"]]["collisions"])


def garantir_cases(grilles, vivier, rng, cases, case_de, comptent, promis=()):
    """Remplace des grilles jusqu'à ce que chaque case de l'album tienne son plancher.

    Rend (grilles, vrai si toutes les cases le tiennent). Une case se calcule
    comme dans l'application : `scripts/sel_des_lieux.tirage_des_cases`.

    Pour une case en manque, on reconstruit une grille tirée au sort, au même
    niveau, à partir d'un mot de cette case. Le remplacement n'est gardé
    que si : sa solution est unique ; il apporte à la case un mot qu'aucune
    grille ne donnait ; aucune case ne repasse sous le plancher ; et son taux de
    collision n'est pas plus loin de la cible que la pire grille de son niveau,
    pour que la réparation ne dégrade pas la difficulté. Une grille qui porte
    un mot [promis] par le magazine n'est jamais remplacée. Seuls les mots que
    [comptent] accepte remplissent une case.
    """
    def compter(liste):
        vus, n = set(), Counter()
        for g in liste:
            for m in g["mots"]:
                if m["f"] not in vus and comptent(m["f"]):
                    vus.add(m["f"])
                    n[case_de(m["f"])] += 1
        return n

    print("\n🗺️  CASES DE L'ALBUM DES PAYSAGES")
    print("-" * 45)
    pire_ecart = {}
    for g in grilles:
        pire_ecart[g["l"]] = max(pire_ecart.get(g["l"], 0), _ecart(g))

    for _ in range(REPARATIONS_MAX):
        n = compter(grilles)
        manques = sorted((n[c], c) for c in cases if n[c] < PLANCHER_CASES)
        if not manques:
            print(f"   ✅ {len(cases)} cases, la plus mince à "
                  f"{min(n[c] for c in cases)} mots")
            return grilles, True
        compte, case = manques[0]
        formes = {m["f"] for g in grilles for m in g["mots"]}
        cibles = [e for e in vivier
                  if case_de(e["f"]) == case and comptent(e["f"])
                  and e["f"] not in formes]
        if not cibles:
            print(f"   ❌ case {case[0]}:{case[1]} : {compte} mots, "
                  "et aucun autre mot du vivier n'y mène")
            return grilles, False
        # La grille neuve part d'un mot de la case (79.0.0). Jusque-là il était
        # seulement favorisé au tirage, ce qui échouait quand deux ou trois
        # mots seulement mènent à la case.
        remplacee = None
        for _ in range(ESSAIS_PAR_REPARATION):
            entree = rng.choice(cibles)
            i = rng.choice([i for i, g in enumerate(grilles)
                            if entree["t"] in NIVEAUX[g["l"]]["tranches"]
                            and not contient(g, promis)])
            niveau = grilles[i]["l"]
            usages = Counter(m["m"] for j, g in enumerate(grilles)
                             if j != i and g["l"] == niveau for m in g["mots"])
            candidate = _construire_une_grille(
                _disponibles(vivier, usages), usages, rng,
                dict(NIVEAUX[niveau], niveau=niveau), entree)
            if candidate is None:
                continue
            if _ecart(candidate) > pire_ecart[niveau]:
                continue
            if not solution_unique(candidate):
                continue
            essai = grilles[:i] + [candidate] + grilles[i + 1:]
            n2 = compter(essai)
            if any(n2[c] < PLANCHER_CASES and n2[c] < n[c] for c in cases):
                continue
            grilles, remplacee = essai, i
            break
        if remplacee is None:
            print(f"   ❌ case {case[0]}:{case[1]} : {compte} mots, "
                  f"aucune grille de remplacement en {ESSAIS_PAR_REPARATION} essais")
            return grilles, False
        print(f"   🔧 case {case[0]}:{case[1]} : {compte} → "
              f"{compter(grilles)[case]} mots (grille {remplacee} remplacée)")

    print(f"   ❌ plancher non atteint après {REPARATIONS_MAX} remplacements")
    return grilles, False


def _disponibles(vivier, usages):
    """Le vivier amputé des mots déjà trop vus.

    `_construire_une_grille()` applique son propre plafond, celui de
    Kräizwuert ; on lui passe donc une liste déjà filtrée par le nôtre, qui est
    plus serré parce que le vivier est six fois plus grand.
    """
    return [e for e in vivier if usages[e["m"]] < MAX_GRILLES_PAR_MOT]


def valider(grilles):
    """Contrôles qui doivent tenir avant d'écrire quoi que ce soit.

    Ceux de `generate_crossword.valider()`, moins celui sur la définition qui
    ne s'applique plus, plus l'unicité de la solution.
    """
    print("\n🔎 VALIDATION")
    print("-" * 45)

    erreurs = []
    for index, grille in enumerate(grilles):
        mots = grille["mots"]
        if len(mots) < MOTS_MIN_LIVRABLE:
            erreurs.append(f"#{index} : {len(mots)} mots seulement")

        cases = {}
        conflit = False
        for mot in mots:
            if len(mot["m"]) < LONGUEUR_MIN:
                erreurs.append(f"#{index} : « {mot['m']} » trop court")
            if any(c not in ALPHABET for c in mot["m"]):
                erreurs.append(f"#{index} : « {mot['m']} » hors alphabet")
            if not mot["g"].strip():
                erreurs.append(f"#{index} : « {mot['m']} » sans récompense")
            if mot["m"] != mot["f"].upper():
                erreurs.append(
                    f"#{index} : « {mot['m']} » ne majuscule pas « {mot['f']} »")
            for (r, c), lettre in zip(
                    _cases(mot["m"], mot["r"], mot["c"], mot["d"] == "H"), mot["m"]):
                if not (0 <= r < grille["h"] and 0 <= c < grille["w"]):
                    erreurs.append(f"#{index} : « {mot['m']} » déborde de la grille")
                    conflit = True
                    break
                if cases.setdefault((r, c), lettre) != lettre:
                    erreurs.append(f"#{index} : croisement contradictoire en ({r},{c})")
                    conflit = True

        if len(set(m["m"] for m in mots)) != len(mots):
            erreurs.append(f"#{index} : un mot est posé deux fois")

        # L'invariant hérité : rien ne se lit dans la grille qui ne soit un mot
        # posé. Il compte double ici — le joueur qui lit une suite non voulue
        # la cherche dans sa liste et ne l'y trouve pas.
        if not conflit:
            posees = Counter(m["m"] for m in mots)
            lues = Counter(_suites(grille))
            if posees != lues:
                intruses = [s for s in lues if s not in posees]
                erreurs.append(
                    f"#{index} : suites de lettres non voulues {intruses[:4]}")

        if mots and not _dun_seul_tenant(mots):
            erreurs.append(f"#{index} : la grille est en plusieurs morceaux")

        # L'invariant propre à ce jeu.
        if not conflit and not solution_unique(grille):
            erreurs.append(f"#{index} : la grille admet plusieurs solutions")

    if erreurs:
        for erreur in erreurs[:20]:
            print(f"   ❌ {erreur}")
        print(f"   ❌ {len(erreurs)} erreurs au total")
        return False

    total_mots = sum(len(g["mots"]) for g in grilles)
    formes = len({m["m"] for g in grilles for m in g["mots"]})
    moyenne = sum(taux_de_collision(g) for g in grilles) / len(grilles)
    print(f"   ✅ {len(grilles)} grilles valides, {total_mots} mots posés, "
          f"{formes} formes distinctes")
    print(f"   ✅ solution unique vérifiée sur les {len(grilles)} grilles, "
          f"collisions moyennes {moyenne:.0%}")
    return True


def sauvegarder(grilles, attribution_lod):
    """Écrit l'actif, après copie horodatée de la version précédente."""
    print("\n💾 ÉCRITURE DE L'ACTIF")
    print("-" * 45)

    if CHEMIN_GRILLES.exists():
        DOSSIER_BACKUPS.mkdir(exist_ok=True)
        horodatage = datetime.now().strftime("%Y%m%d_%H%M%S")
        copie = DOSSIER_BACKUPS / f"luxemburgish_chassecroise_{horodatage}.json"
        copie.write_bytes(CHEMIN_GRILLES.read_bytes())
        print(f"   🗄️  sauvegarde : {copie.name}")

    charge = {
        "version": 1,
        "generated": datetime.now().strftime("%Y-%m-%d"),
        # Les crédits voyagent dans l'actif, comme pour les autres jeux : les
        # mots, leur rang et les gloses sont ceux du LOD (73.3.0).
        "attribution": list(attribution_lod),
        "grilles": sans_tranches(grilles),
    }
    with open(CHEMIN_GRILLES, "w", encoding="utf-8") as f:
        json.dump(charge, f, ensure_ascii=False, separators=(",", ":"))

    taille = CHEMIN_GRILLES.stat().st_size
    print(f"   ✅ {CHEMIN_GRILLES.name} — {len(grilles)} grilles, "
          f"{taille / 1024:.0f} Ko")


def main():
    global CHEMIN_GRILLES
    strict = "--strict" in sys.argv
    # Même langue que Kräizwuert : la récompense est la glose de cette langue,
    # et les noms propres sont ceux du LOD dans cette langue. Les grilles
    # dépendent donc de la langue, puisque leur vivier en dépend.
    langue = generate_crossword.langue_demandee()
    generate_crossword.regler_langue(langue)
    if langue != "fr":
        CHEMIN_GRILLES = RACINE_ASSETS / f"luxemburgish_chassecroise_{langue}.json"
    print(f"Langue des récompenses : {langue}")

    print("🇱🇺 WUERTPLAZ — GÉNÉRATION DES GRILLES DE CHASSÉ-CROISÉ 🇱🇺")
    print("=" * 70)
    print(f"Date: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
    print("=" * 70)

    rng = random.Random(GRAINE)

    try:
        _, table, attribution = charger_actifs()
        dico = charger_vivier_lod()
    except Exception as e:
        print(f"\n❌ Actifs illisibles : {e}")
        print("   Lancez d'abord `python generate_translations.py --strict` "
              "puis `python generate_vivier_lod.py --strict`.")
        return 1

    vivier = construire_vivier(dico, table)
    if len(vivier) < 1000:
        print("\n❌ Vivier trop maigre pour construire des grilles.")
        return 1

    sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "scripts"))
    import sel_des_lieux
    cases, case_de = sel_des_lieux.tirage_des_cases(champ_de_tete=champs_prevus(vivier))
    partout = traduits_partout() if langue == "fr" else None

    def comptent(mot):
        return partout is None or mot in partout or mot.lower() in partout

    grilles = construire_grilles(equilibrer(vivier, set(cases), case_de, comptent), rng)
    if not grilles:
        print("\n❌ Aucune grille produite, rien n'est écrit.")
        return 1

    promis = mots_du_magazine("chassecroise")
    pire = {n: max(_ecart(g) for g in grilles if g["l"] == n) for n in NIVEAUX}
    grilles, promesses = garantir_mots(
        grilles, vivier, promis, rng, NIVEAUX, MAX_GRILLES_PAR_MOT,
        lambda g: _ecart(g) <= pire[g["l"]] and solution_unique(g))
    if strict and not promesses:
        print("\n❌ Mode strict : un mot annoncé par le magazine n'est dans aucune grille.")
        return 1

    grilles, cases_tenues = garantir_cases(grilles, vivier, rng, cases, case_de, comptent, promis)
    if strict and not cases_tenues:
        print("\n❌ Mode strict : une case de l'album des paysages reste "
              "sous son plancher, rien n'est écrit.")
        return 1

    imprimer_repartition(grilles)
    if not valider(grilles):
        print("\n❌ Validation échouée, rien n'est écrit.")
        return 1

    attendu = GRILLES_PAR_NIVEAU * len(NIVEAUX)
    if strict and len(grilles) < attendu * 0.9:
        print(f"\n❌ Mode strict : {len(grilles)} grilles seulement, "
              f"attendu ~{attendu}.")
        return 1

    sauvegarder(grilles, attribution)
    print("\n🎉 TERMINÉ")
    return 0


if __name__ == "__main__":
    sys.exit(main())
