#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
🇱🇺 IDENTITÉ — la carte d'identité et les tables de flexion des mots
====================================================================

Produit `android_keyboard/app/src/main/assets/luxemburgish_identite.json`,
que lit la fiche du mot en page entière du carnet (`FicheComplete.kt`) :
le tableau d'identité (prononciation, pluriel, niveau, sens dans les autres
langues) et l'onglet Conjugaison, Déclinaison ou Pluriel.

    cd Dictionnaires
    python generate_identite.py --strict

À lancer **après** `generate_translations.py` : la table est rangée par
identifiant d'article du LOD, et ce sont les identifiants que ce script-là a
retenus (`luxemburgish_lod_ids.json`) qui disent quels articles l'appli sait
retrouver à partir d'un mot. Un article qu'aucune forme du dictionnaire ne
mène n'a pas de carte possible : il n'entre pas dans l'actif.

**Rien ne part du téléphone.** Ces données existent sur l'API de lod.lu, mais
l'interroger à chaque fiche ouverte dirait au LOD le mot qu'on regarde, et la
fiche ne marcherait plus sans réseau. Tout vient des deux fichiers ouverts du
ZLS (CC0), lus une fois ici :

- `new_lod-art.xml` (les articles) : prononciation (`<ipa>`), pluriel
  (`<inflection type="plural">`) ou mention « kee Pluriel », niveau du manuel
  « Schwätzt Dir Lëtzebuergesch? » (catégories `GWS A1` / `GWS A2`), et la
  première traduction du premier sens en fr, de, en et pt ;
- `new_lod-tab.xml` (les tables de flexion) : pour un verbe, participe passé,
  auxiliaire et six temps ; pour un adjectif, comparatif, superlatif et la
  déclinaison au positif.

Format compact : les traductions sont « fr|de|en|pt » ; un temps est une
chaîne de six formes séparées par « | » (vides quand le verbe n'a pas la
personne : « et reent » n'a qu'une troisième personne), où « ~ » tient la
place du participe et « ^ » celle de l'infinitif (voir `compacter`) ; une
ligne de déclinaison est « nominatif|datif » (l'accusatif est identique au
nominatif dans 3 048 adjectifs sur 3 051 ; le génitif ne se dit plus).

Fait avec ❤️ pour préserver le Luxembourgeois
"""

import argparse
import io
import json
import sys
import xml.etree.ElementTree as ET
from datetime import datetime
from pathlib import Path

from lod_source import ATTRIBUTION, gloses_choisies, telecharger_source

if sys.platform.startswith('win'):
    import codecs
    sys.stdout = codecs.getwriter('utf-8')(sys.stdout.buffer, 'strict')
    sys.stderr = codecs.getwriter('utf-8')(sys.stderr.buffer, 'strict')

RACINE_ASSETS = Path(__file__).resolve().parent.parent / \
    "android_keyboard/app/src/main/assets"
CHEMIN_DICT = RACINE_ASSETS / "luxemburgish_dict.json"
CHEMIN_FAMILLES = RACINE_ASSETS / "luxemburgish_familles.json"
CHEMIN_LOD_IDS = RACINE_ASSETS / "luxemburgish_lod_ids.json"
CHEMIN_SORTIE = RACINE_ASSETS / "luxemburgish_identite.json"

LANGUES = ("fr", "de", "en", "pt")

# « kee Pluriel » et ses deux cousins, en codes que l'appli traduit.
MENTIONS_NOMBRE = {
    "kee Pluriel": "sans_pluriel",
    "kee Singulier": "sans_singulier",
    "meeschtens Pluriel": "surtout_pluriel",
}

# Les temps retenus, dans l'ordre de l'onglet. Le LOD range sous
# `conditional/presentPerfect` le conditionnel périphrastique (« ech géif
# goen ») et sous `conditional/pastPerfect` le conditionnel passé (« ech wier
# gaangen ») : les noms des balises ne sont pas ceux de la grammaire.
TEMPS = (
    ("pres", "indicative/present"),
    ("prt", "indicative/pastSimple"),
    ("pc", "indicative/presentPerfect"),
    ("pqp", "indicative/pastPerfect"),
    ("cond", "conditional/presentSimple"),
    ("condg", "conditional/presentPerfect"),
    ("condp", "conditional/pastPerfect"),
)
PERSONNES = ("p1", "p2", "p3", "p4", "p5", "p6")

# Seuils sous lesquels l'actif est jugé cassé (--strict).
MIN_ARTICLES = 10_000
MIN_VERBES = 2_000
MIN_ADJECTIFS = 1_000
# Les synonymes et mots apparentés gardés par article : une rangée de cartes.
MAX_LIES = 8


def texte(noeud, chemin):
    trouve = noeud.find(chemin)
    return (trouve.text or "").strip() if trouve is not None else ""


def compacter(forme, participe, infinitif):
    """« ass gaangen / gaang » → « ass ~ », « géif / géing goen » → « géif / géing ^ ».

    Les temps composés répètent le participe (ou l'infinitif) à chaque
    personne : les remplacer par un signe que l'appli redéveloppe fait
    gagner 600 Ko sans rien perdre. Ni « ~ » ni « ^ » n'apparaissent dans
    une forme du LOD.
    """
    if participe and forme.endswith(" " + participe):
        return forme[: -len(participe)] + "~"
    if infinitif and forme.endswith(" " + infinitif):
        return forme[: -len(infinitif)] + "^"
    return forme


def parcourir(noeud):
    """Les descendants de [noeud] dans l'ordre du fichier, sans les locutions."""
    for enfant in noeud:
        if enfant.tag == "meaning" and enfant.find("secondaryHeadword") is not None:
            continue
        yield enfant
        yield from parcourir(enfant)


def articles_eligibles():
    """Les identifiants d'article auxquels une forme du dictionnaire mène."""
    ids = json.loads(CHEMIN_LOD_IDS.read_text(encoding="utf-8"))["articles"]
    dictionnaire = {forme for forme, _ in
                    json.loads(CHEMIN_DICT.read_text(encoding="utf-8"))}
    familles = json.loads(CHEMIN_FAMILLES.read_text(encoding="utf-8"))["familles"]
    representant = {}
    for rep, formes in familles.items():
        for forme in formes.split():
            representant.setdefault(forme, rep)
    eligibles = set()
    for forme in dictionnaire:
        for candidat in (representant.get(forme), forme):
            if candidat and candidat in ids:
                eligibles.add(ids[candidat])
    return eligibles, dictionnaire


def mots_lies(textes, lemme, dictionnaire):
    """Les mots d'une liste qui peuvent devenir des cartes : un seul mot,
    connu du dictionnaire, autre que le lemme, sans doublon, huit au plus."""
    vus, gardes = {lemme}, []
    for t in textes:
        t = (t or "").strip()
        if not t or t in vus or " " in t or "/" in t or t not in dictionnaire:
            continue
        vus.add(t)
        gardes.append(t)
    return gardes[:MAX_LIES]


def lire_articles(xml_articles, eligibles, dictionnaire):
    """id → prononciation, nombre, niveau et traductions de l'article."""
    fiches = {}
    for _, entree in ET.iterparse(io.BytesIO(xml_articles), events=("end",)):
        if entree.tag != "entry":
            continue
        identifiant = entree.get("id")
        if identifiant not in eligibles:
            entree.clear()
            continue
        fiche = {}
        ipa = texte(entree, "ipa")
        if ipa:
            fiche["i"] = ipa

        niveaux = sorted(c.text.strip()[4:] for c in entree.findall("categories/category")
                         if (c.text or "").strip() in ("GWS A1", "GWS A2"))
        if niveaux:
            fiche["n"] = niveaux[0]

        # Le pluriel et la mention de nombre sont rangés tantôt au niveau du
        # mot (`microStructure`, « Kaz »), tantôt dans le sens (« Haus ») : on
        # prend le premier rencontré, sans entrer dans les locutions (un
        # `meaning` porteur d'un secondaryHeadword), qui ne disent pas le
        # pluriel du mot lui-même.
        flexion, mention = None, ""
        for noeud in parcourir(entree):
            if flexion is None and noeud.tag == "inflection" and noeud.get("type") == "plural":
                flexion = noeud
            if not mention and noeud.tag == "declensionInfo":
                mention = (noeud.text or "").strip()
        if flexion is not None:
            formes = [f.text.strip() for f in flexion.findall("form") if f.text]
            if formes:
                fiche["pl"] = formes[0]
        if "pl" not in fiche and mention in MENTIONS_NOMBRE:
            fiche["nb"] = MENTIONS_NOMBRE[mention]

        # La première traduction du premier sens du mot, langue par langue.
        for sens in parcourir(entree):
            if sens.tag != "meaning":
                continue
            traductions = {}
            for cible in sens.findall("targetLanguage"):
                langue = cible.get("lang")
                mot = texte(cible, "translation")
                if langue in LANGUES and mot:
                    traductions[langue] = mot
            for langue in traductions:
                choisies = gloses_choisies(identifiant, langue)
                if choisies:
                    traductions[langue] = ", ".join(choisies)
            if traductions:
                fiche["t"] = "|".join(traductions.get(l, "") for l in LANGUES)
                break
        # Les synonymes, puis les mots apparentés (« voir aussi » : variante,
        # féminin, dérivé). Seuls ceux qui peuvent devenir des cartes : la
        # fiche les montre en cartes (idée 30 de IDEES-A-EXPLORER.md).
        lemme = texte(entree, "lemma")
        # Ceux des sens du mot seulement : `allSynonyms` mêle ceux des
        # locutions (« héchstens » pour une tournure de « goen »).
        synonymes = [n.text for n in parcourir(entree) if n.tag == "synonym"]
        sy = mots_lies(synonymes, lemme, dictionnaire)
        if sy:
            fiche["sy"] = "|".join(sy)
        apparentes = [l.text for boite in entree.findall("infobox")
                      if boite.get("label") == "seeAlso" for l in boite.iter("internalLink")]
        va = [m for m in mots_lies(apparentes, lemme, dictionnaire) if m not in sy]
        if va:
            fiche["va"] = "|".join(va)
        if fiche:
            fiches[identifiant] = fiche
        entree.clear()
    return fiches


def lire_tables(xml_tables, eligibles):
    """id → table de conjugaison ou de déclinaison."""
    verbes, adjectifs = {}, {}
    for _, noeud in ET.iterparse(io.BytesIO(xml_tables), events=("end",)):
        if noeud.tag not in ("verbConjugation", "adjDeclension"):
            continue
        identifiant = noeud.get("id")
        if identifiant not in eligibles:
            noeud.clear()
            continue
        if noeud.tag == "verbConjugation":
            participe = texte(noeud, "pastParticiple")
            infinitif = texte(noeud, "infinitive")
            table = {"inf": infinitif, "pp": participe,
                     "aux": texte(noeud, "auxiliaryVerb")}
            for cle, chemin in TEMPS:
                temps = noeud.find(chemin)
                if temps is None:
                    continue
                formes = [compacter(texte(temps, p), participe, infinitif)
                          for p in PERSONNES]
                if any(formes):
                    table[cle] = "|".join(formes)
            imperatif = noeud.find("imperative/present")
            if imperatif is not None:
                formes = [texte(imperatif, "p2"), texte(imperatif, "p5")]
                if any(formes):
                    table["imp"] = "|".join(formes)
            if "pres" in table:
                verbes[identifiant] = {k: v for k, v in table.items() if v}
        else:
            table = {}
            for cle, chemin in (("c", "basicForms/comparative"),
                                ("s", "basicForms/superlative")):
                valeur = texte(noeud, chemin)
                if valeur:
                    table[cle] = valeur
            positif = noeud.find("declension/positive")
            if positif is not None:
                for cle, chemin in (("m", "singular/masculine"),
                                    ("f", "singular/feminine"),
                                    ("ne", "singular/neutral"),
                                    ("p", "plural/masculineFeminineNeutral")):
                    genre = positif.find(chemin)
                    if genre is not None:
                        table[cle] = texte(genre, "nominative") + "|" + texte(genre, "dative")
            if table:
                adjectifs[identifiant] = table
        noeud.clear()
    return verbes, adjectifs


def main():
    analyseur = argparse.ArgumentParser(
        description="Identité et tables de flexion des mots, pour la fiche du carnet")
    analyseur.add_argument("--strict", action="store_true",
                           help="échouer si l'actif s'effondre")
    analyseur.add_argument("--hors-ligne", action="store_true",
                           help="n'utiliser que le cache local du LOD")
    arguments = analyseur.parse_args()

    print("🇱🇺 IDENTITÉ DES MOTS (fiche du carnet)")
    print("=" * 60)
    for chemin in (CHEMIN_DICT, CHEMIN_FAMILLES, CHEMIN_LOD_IDS):
        if not chemin.exists():
            print(f"❌ {chemin.name} introuvable — lancez d'abord generate_translations.py")
            return 1
    eligibles, dictionnaire = articles_eligibles()
    print(f"\n📚 {len(eligibles)} articles du LOD menés par une forme du dictionnaire")

    print("\n🔎 Sources LOD")
    try:
        xml_articles = telecharger_source("art", arguments.hors_ligne)
        xml_tables = telecharger_source("tab", arguments.hors_ligne)
    except Exception as erreur:
        print(f"❌ LOD indisponible : {erreur}")
        return 1

    fiches = lire_articles(xml_articles, eligibles, dictionnaire)
    verbes, adjectifs = lire_tables(xml_tables, eligibles)
    for identifiant, table in verbes.items():
        fiches.setdefault(identifiant, {})["v"] = table
    for identifiant, table in adjectifs.items():
        fiches.setdefault(identifiant, {})["a"] = table

    print(f"   🪪 {len(fiches)} articles")
    print(f"   🔊 {sum('i' in f for f in fiches.values())} prononciations")
    print(f"   👥 {sum('pl' in f for f in fiches.values())} pluriels, "
          f"{sum('nb' in f for f in fiches.values())} mentions de nombre")
    print(f"   🎓 {sum('n' in f for f in fiches.values())} mots du manuel A1/A2")
    print(f"   🔗 {sum('sy' in f for f in fiches.values())} articles avec synonymes, "
          f"{sum('va' in f for f in fiches.values())} avec mots apparentés")
    print(f"   🏃 {len(verbes)} verbes conjugués, 🎨 {len(adjectifs)} adjectifs déclinés")

    if arguments.strict and (len(fiches) < MIN_ARTICLES or len(verbes) < MIN_VERBES
                             or len(adjectifs) < MIN_ADJECTIFS):
        print("❌ actif trop maigre : le LOD a-t-il changé de format ?")
        return 1

    contenu = {
        "version": 1,
        "generated": datetime.now().strftime("%Y-%m-%d"),
        "source": "LOD — new_lod-art.xml et new_lod-tab.xml (data.public.lu)",
        "licence": "CC0 1.0",
        "attribution": ATTRIBUTION,
        "count": len(fiches),
        "articles": dict(sorted(fiches.items())),
    }
    CHEMIN_SORTIE.write_text(
        json.dumps(contenu, ensure_ascii=False, indent=None, separators=(",", ":")),
        encoding="utf-8")
    taille = CHEMIN_SORTIE.stat().st_size / 1024
    print(f"\n💾 {CHEMIN_SORTIE.name} — {taille:.0f} Ko")
    return 0


if __name__ == "__main__":
    sys.exit(main())
