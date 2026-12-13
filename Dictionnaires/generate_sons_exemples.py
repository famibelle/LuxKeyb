#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
🇱🇺 SONS DES EXEMPLES — l'enregistrement de chaque phrase d'exemple
===================================================================

Produit `android_keyboard/app/src/main/assets/luxemburgish_exemples_sons.tsv`,
que lit la fiche du mot en page entière du carnet (`FicheComplete.kt`) pour
mettre un bouton 🔊 au bout de chaque phrase (idée 31 de
`IDEES-A-EXPLORER.md`).

    cd Dictionnaires
    python generate_sons_exemples.py --strict

À lancer **après** `generate_translations.py`, qui l'appelle d'ailleurs à la
fin : la table est alignée, mot par mot et rang par rang, sur les phrases de
`luxemburgish_exemples.json`.

**Les sons ne sont pas dans l'appli.** Le ZLS publie sur data.public.lu les
enregistrements des phrases d'exemple en deux jeux : la voix féminine sous
CC0, la voix masculine sous CC BY-NC 4.0 (vérifié le 2026-12-13). Les deux
jeux partagent un même index, `iwwersiicht.csv` : l'identifiant de chaque
phrase, son article, son texte et sa voix. L'identifiant est aussi le nom du
fichier que lod.lu sert pour cette phrase
(`lod.lu/uploads/examples/AAC/<2 premiers>/<id>.m4a`). L'appli ne range que
les identifiants, et lit le son sur lod.lu au toucher seulement, comme le
mot prononcé : rien n'est demandé au LOD tant qu'on ne touche pas 🔊.

Une phrase se retrouve par son texte, espaces et apostrophes ramenés à une
forme commune : le LOD stocke les mots un par un, et `generate_translations`
les recolle avec la même règle que le site. Sur les 38 361 phrases de
l'actif, 37 154 (97 %) ont leur enregistrement (2026-12-13).

Format : une ligne par mot illustré, « mot<TAB>id|id||id », un identifiant
par phrase, vide quand la phrase n'a pas d'enregistrement. Un mot dont
aucune phrase n'a de son n'a pas de ligne.

Fait avec ❤️ pour préserver le Luxembourgeois
"""

import argparse
import csv
import io
import json
import re
import sys
import urllib.request
from pathlib import Path

if sys.platform.startswith('win'):
    import codecs
    sys.stdout = codecs.getwriter('utf-8')(sys.stdout.buffer, 'strict')

ICI = Path(__file__).resolve().parent
RACINE_ASSETS = ICI.parent / "android_keyboard/app/src/main/assets"
CHEMIN_EXEMPLES = RACINE_ASSETS / "luxemburgish_exemples.json"
CHEMIN_SONS = RACINE_ASSETS / "luxemburgish_exemples_sons.tsv"
CACHE = ICI / "luxemburgish_data" / "lod" / "iwwersiicht.csv"

# Le jeu de la voix féminine (CC0) : son index couvre aussi la voix masculine.
SLUG = ("audioopname-vun-den-lod-beispillssatz-fraestemm-"
        "audio-recordings-of-the-lods-example-sentences-female-voice")
API = f"https://data.public.lu/api/1/datasets/{SLUG}/"

# Sous ce taux de phrases sonorisées, l'index a changé de forme.
TAUX_MIN = 0.85


def normaliser(texte):
    return re.sub(r"\s+", " ", texte.replace("’", "'")).strip()


def index_csv(hors_ligne):
    """Le contenu de `iwwersiicht.csv`, la ressource la plus récente."""
    if not hors_ligne:
        try:
            with urllib.request.urlopen(API, timeout=60) as r:
                jeu = json.load(r)
            ressource = next(x for x in jeu["resources"]
                             if x["title"].lower() == "iwwersiicht.csv")
            with urllib.request.urlopen(ressource["url"], timeout=120) as r:
                donnees = r.read()
            CACHE.parent.mkdir(parents=True, exist_ok=True)
            CACHE.write_bytes(donnees)
            print(f"   ⬇️  {ressource['url']}")
        except Exception as erreur:
            if not CACHE.exists():
                raise
            print(f"   ⚠️  data.public.lu indisponible ({erreur}) : cache local")
    return CACHE.read_text(encoding="utf-8-sig")


def lire_index(texte):
    """Texte normalisé → identifiant. La voix féminine passe devant."""
    par_texte, voix = {}, {}
    for ligne in csv.DictReader(io.StringIO(texte), delimiter="\t"):
        cle = normaliser(ligne["text"])
        if cle not in par_texte or ligne["voice"] == "Fraestëmm":
            par_texte[cle] = ligne["example_id"]
            voix[cle] = ligne["voice"]
    return par_texte, voix


def main(argv=None):
    analyseur = argparse.ArgumentParser(description="Enregistrements des phrases d'exemple")
    analyseur.add_argument("--strict", action="store_true",
                           help="échouer si trop peu de phrases ont un son")
    analyseur.add_argument("--hors-ligne", action="store_true",
                           help="n'utiliser que le cache local de l'index")
    arguments = analyseur.parse_args(argv)

    print("🔊 SONS DES PHRASES D'EXEMPLE")
    if not CHEMIN_EXEMPLES.exists():
        print(f"❌ {CHEMIN_EXEMPLES.name} introuvable : lancez d'abord generate_translations.py")
        return 1
    par_texte, voix = lire_index(index_csv(arguments.hors_ligne))
    exemples = json.loads(CHEMIN_EXEMPLES.read_text(encoding="utf-8"))["exemples"]

    lignes, total, trouvees, feminines = [], 0, 0, 0
    for mot in sorted(exemples):
        ids = []
        for phrase in exemples[mot]:
            total += 1
            cle = normaliser(phrase)
            ident = par_texte.get(cle, "")
            if ident:
                trouvees += 1
                feminines += voix[cle] == "Fraestëmm"
            ids.append(ident)
        if any(ids):
            lignes.append(f"{mot}\t{'|'.join(ids)}")

    taux = trouvees / total if total else 0
    print(f"   {trouvees} phrases sur {total} ont leur enregistrement ({taux:.0%}), "
          f"dont {feminines} en voix féminine ; {len(lignes)} mots")
    if arguments.strict and taux < TAUX_MIN:
        print("❌ trop peu de phrases sonorisées : l'index a-t-il changé de forme ?")
        return 1
    CHEMIN_SONS.write_text("\n".join(lignes) + "\n", encoding="utf-8")
    print(f"💾 {CHEMIN_SONS.name} — {CHEMIN_SONS.stat().st_size // 1024} Ko")
    return 0


if __name__ == "__main__":
    sys.exit(main())
