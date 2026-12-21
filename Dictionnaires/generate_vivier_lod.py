#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
🇱🇺 VIVIER LOD — les mots des jeux et le rang des cartes, tirés du seul LOD
==========================================================================

Produit `android_keyboard/app/src/main/assets/luxemburgish_vivier.json` :

- `mots` : les mots que les jeux peuvent faire chercher, du plus élémentaire
  au plus rare, chacun avec sa nature, son niveau et son nombre d'exemples ;
- `rangs` : le rang de chaque forme que le carnet peut porter, qui fait sa
  rareté (`Rarete.pourRang`) et les bandes du mot du jour.

    cd Dictionnaires
    python generate_vivier_lod.py --strict

**Pourquoi le LOD seul** (décision du propriétaire, 2026-12-21). Jusqu'à la
72, les jeux tiraient leurs mots du dictionnaire du clavier, bâti sur deux
corpus de presse et de forums (LuxAlign, LETZ), et le rang de fréquence de ce
dictionnaire faisait la rareté des cartes. Le LOD est le dictionnaire de
référence du ZLS : ses mots sont vérifiés, glosés en quatre langues,
illustrés par des phrases écrites pour eux, et publiés en CC0. Le clavier,
lui, garde ses corpus : prédire ce que les gens écrivent n'est pas la même
chose qu'enseigner des mots.

**Le rang sans fréquence.** Le LOD ne dit pas quels mots sont courants. Le
rang les ordonne donc sur ce que le LOD sait :

1. le **niveau** : d'abord les mots du manuel A1 de l'INLL (catégorie
   `GWS A1`), puis ceux de l'A2 (`GWS A2`), puis tous les autres ;
2. le **nombre d'exemples** : le ZLS écrit plus de phrases pour un mot qui
   sert souvent, à plusieurs sens et dans plusieurs tournures ; à niveau égal,
   le plus illustré passe devant ;
3. le **nombre de sens**, puis la **longueur** (le plus court d'abord), puis
   l'ordre alphabétique, pour que deux exécutions donnent le même fichier.

Les seuils de rareté restent ceux du carnet (3 000, 6 500, 9 000) : sont
communs les mots des deux manuels et les huit cents mots les plus illustrés.

**Les formes fléchies.** Une carte gagnée avant la 73 peut porter une forme
fléchie (« Haiser »). L'index de recherche du LOD la rattache à son article ;
elle prend le rang de cet article. Une forme que le LOD ne connaît pas n'a
pas de rang, et reste très rare, comme avant.

**Ce qui entre dans `mots`.** Un nom, un verbe, un adjectif ou un adverbe,
écrit d'un seul tenant en lettres (3 à 14), qui a une traduction française et
au moins une phrase d'exemple hors locution, et qui n'est pas écarté par
`MotsEcartes.kt`. Les sous-entrées idiomatiques (`secondaryHeadword`) ne
comptent ni comme sens ni comme exemples. Les jeux appliquent ensuite leurs
propres filtres (longueur, glose instructive dans la langue).
"""

import argparse
import io
import json
import os
import re
import sys
import unicodedata
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path

from lod_source import ATTRIBUTION, telecharger_source

RACINE = Path(__file__).resolve().parent.parent
ACTIFS = RACINE / "android_keyboard/app/src/main/assets"
KOTLIN = RACINE / "android_keyboard/app/src/main/java/com/example/kreyolkeyboard"
SORTIE = ACTIFS / "luxemburgish_vivier.json"

NATURES = {"SUBST": "n", "VRB": "v", "ADJ": "a", "ADV": "d"}
# Les marques d'un exemple qui ne l'illustrent pas : locution (EGS),
# registre obscène ou péjoratif. Mêmes marques que generate_translations.py.
MARQUES_ECARTEES = {"EGS", "VULG", "PEJ"}
LONGUEUR = (3, 14)
# En deçà, une source a manqué : on ne livre pas.
MINIMUM_MOTS = 12_000
MINIMUM_A1 = 600


def plier(texte):
    """`AccentTolerantMatcher.normalize`."""
    return ''.join(c for c in unicodedata.normalize('NFD', texte.lower())
                   if unicodedata.category(c) != 'Mn')


def mots_ecartes():
    """Les listes de `MotsEcartes.FORMES`, lues dans le Kotlin (comme generate_series.py)."""
    source = (KOTLIN / "MotsEcartes.kt").read_text(encoding="utf-8")
    formes = set()
    for nom in ('RELIGION', 'PARTIS', 'REGISTRE', 'GROSSIERETES'):
        bloc = re.search(r'private val %s = listOf\((.*?)\n    \)' % nom, source, re.S)
        if not bloc:
            sys.exit(f'MotsEcartes.kt : liste {nom} introuvable')
        formes |= {plier(m) for m in re.findall(r'"([^"]+)"', bloc.group(1))}
    return formes


def lire_articles(xml):
    """Un dict par article : id, lemme, nature, niveau, sens, exemples, glose fr."""
    articles = []
    for _, entree in ET.iterparse(io.BytesIO(xml), events=("end",)):
        if entree.tag != "entry":
            continue
        lemme = (entree.findtext("lemma") or "").strip()
        nature = entree.find("microStructure/partOfSpeech")
        nature = (nature.text or "").strip() if nature is not None else ""
        sens = exemples = 0
        francais = False
        for sens_el in entree.iter("meaning"):
            if sens_el.find("secondaryHeadword") is not None:
                continue
            sens += 1
            for langue in sens_el.findall("targetLanguage"):
                if langue.get("lang") == "fr" and (langue.findtext("translation") or "").strip():
                    francais = True
            for ex in sens_el.iter("example"):
                marques = {(a.text or "").strip() for a in ex.iter("attribute")}
                if not marques & MARQUES_ECARTEES:
                    exemples += 1
        categories = [(c.text or "").strip() for c in entree.iter("category")]
        niveau = 0 if "GWS A1" in categories else 1 if "GWS A2" in categories else 2
        articles.append({
            "id": entree.get("id"), "lemme": lemme, "nature": nature, "niveau": niveau,
            "sens": sens, "exemples": exemples, "francais": francais,
        })
        entree.clear()
    return articles


def cle_de_rang(a):
    return (a["niveau"], -a["exemples"], -a["sens"], len(a["lemme"]), a["lemme"], a["id"])


def admissible(a, ecartes):
    lemme = a["lemme"]
    return (a["nature"] in NATURES and a["francais"] and a["exemples"] >= 1
            and lemme.isalpha() and LONGUEUR[0] <= len(lemme) <= LONGUEUR[1]
            and plier(lemme) not in ecartes)


def main():
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[1])
    parser.add_argument("--strict", action="store_true",
                        help="échoue si une source manque ou si le vivier est trop petit")
    parser.add_argument("--hors-ligne", action="store_true")
    args = parser.parse_args()

    hors_ligne = args.hors_ligne
    xml = telecharger_source("art", hors_ligne=hors_ligne)
    if xml is None:
        sys.exit("LOD introuvable")
    articles = sorted(lire_articles(xml), key=cle_de_rang)
    rang_article = {a["id"]: i for i, a in enumerate(articles)}

    ecartes = mots_ecartes()
    mots, vus = [], set()
    for a in articles:
        if admissible(a, ecartes) and a["lemme"] not in vus:
            vus.add(a["lemme"])
            mots.append([a["lemme"], NATURES[a["nature"]], a["niveau"], a["exemples"]])

    # Le rang de chaque forme : celui de son article. Les lemmes d'abord ;
    # puis les graphies que l'index de recherche du LOD rattache à un article
    # (« Haiser » → Haus), pour les cartes gagnées avant la 73 qui portent
    # une forme fléchie. Seules celles que le carnet a pu donner, c'est-à-dire
    # présentes dans l'ancien vivier, sont gardées : toutes les graphies du
    # LOD doubleraient l'actif pour des formes qu'aucune carte ne porte.
    rangs = {}
    for a in articles:
        if a["lemme"]:
            rangs.setdefault(a["lemme"], rang_article[a["id"]])
    anciennes = {f for f, _ in json.loads((ACTIFS / "luxemburgish_dict.json").read_text(encoding="utf-8"))}
    index = telecharger_source("search", hors_ligne=hors_ligne)
    if index is None:
        sys.exit("Index de recherche du LOD introuvable")
    for _, entree in ET.iterparse(io.BytesIO(index), events=("end",)):
        if entree.tag != "entry":
            continue
        r = rang_article.get(entree.get("id"))
        graphies = entree.find("spellings")
        if r is not None and graphies is not None:
            for g in graphies.findall("spelling"):
                forme = (g.text or "").strip()
                if forme in anciennes and (forme not in rangs or r < rangs[forme]):
                    rangs[forme] = r
        entree.clear()
    paires = sorted(rangs.items(), key=lambda p: (p[1], p[0]))

    a1 = sum(1 for m in mots if m[2] == 0)
    a2 = sum(1 for m in mots if m[2] == 1)
    print(f"📚 {len(articles)} articles, {len(mots)} mots de jeu (A1 {a1}, A2 {a2}), {len(paires)} formes rangées")
    if args.strict and (len(mots) < MINIMUM_MOTS or a1 < MINIMUM_A1):
        sys.exit(f"Vivier trop petit : {len(mots)} mots, {a1} en A1")

    sortie = {
        "version": datetime.now().strftime("%Y.%m.%d"),
        "generated": datetime.now().strftime("%Y-%m-%dT%H:%M:%S"),
        "source": "Lëtzebuerger Online Dictionnaire (LOD) — articles",
        "licence": "CC0-1.0",
        "attribution": ATTRIBUTION,
        "description": "Les mots des jeux, du plus élémentaire au plus rare (niveau A1, A2, puis "
                       "nombre d'exemples), et le rang de chaque forme du carnet.",
        "colonnes_mots": ["forme", "nature (n, v, a, d)", "niveau (0 A1, 1 A2, 2 autre)", "exemples"],
        "count": len(mots),
        "mots": mots,
        "rangs": [[f, r] for f, r in paires],
    }
    texte = json.dumps(sortie, ensure_ascii=False, separators=(",", ":"))
    # Une entrée par ligne : un diff se lit, et le Kotlin balaye sans arbre JSON.
    texte = texte.replace("],[", "],\n[")
    SORTIE.write_text(texte + "\n", encoding="utf-8")
    print(f"✅ {SORTIE.name} : {SORTIE.stat().st_size // 1024} Ko")


if __name__ == "__main__":
    main()
