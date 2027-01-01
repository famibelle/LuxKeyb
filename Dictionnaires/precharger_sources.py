#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Télécharge d'avance toutes les sources du dictionnaire, ou dit laquelle manque.

    python precharger_sources.py [--essais N]

Avec SOURCES_HORS_LIGNE=1, ne télécharge rien et vérifie que le cache est complet.

Lancé par `preparer_sources.sh`, première étape du build : si data.public.lu ou
Hugging Face est en panne, la version se construit avec le dernier cache, ou à
défaut avec les données déjà suivies dans le dépôt, au lieu d'échouer (demande du propriétaire, 2027-01-01 : quatre versions avaient buté
sur une panne de data.public.lu). Tout se décide ici, **avant** de régénérer :
les actifs dérivent les uns des autres, et un téléchargement qui échouerait à
mi-chemin mêlerait des fichiers neufs et anciens.

Ce qui est téléchargé reste en cache, et les générateurs le relisent.

Code de sortie : 0, toutes les sources sont là ; 75, une source ne répond pas
ou ne rend pas ce qu'on attend d'elle. Tout autre code est une erreur de
programme, et doit arrêter le build : elle n'a rien d'une panne.
"""

import argparse
import sys
import time

SOURCE_INDISPONIBLE = 75
ESSAIS = 3
PAUSE = 20  # secondes entre deux essais

# Une faute dans nos scripts ne doit pas passer pour une panne : elle ferait
# livrer des données anciennes sans que personne ne la voie.
ERREURS_DE_PROGRAMME = (ImportError, NameError, TypeError, AttributeError)


def sources():
    """Les sources, chacune avec ce qui la télécharge, dans l'ordre d'essai."""
    from datasets import load_dataset

    import generate_sons_exemples
    import lod_source
    import zls_source
    from LuxembourgishComplet import CORPUS_SOURCES

    for cle, source in lod_source.SOURCES_LOD.items():
        yield source["libelle"], lambda cle=cle: lod_source.telecharger_source(cle, verbeux=False)
    yield "Corpus de traduction du ZLS", zls_source.segments
    yield ("Index des enregistrements du LOD",
           lambda: generate_sons_exemples.index_csv(hors_ligne=False))
    for source in CORPUS_SOURCES:
        for config in source.get("configs", ()):
            yield (f"{source['dataset']} ({config})",
                   lambda d=source["dataset"], c=config: load_dataset(d, c))
    # Le banc de frappes, plus loin dans le build, mesure sur ce jeu.
    yield "fredxlpy/ParaLux (default)", lambda: load_dataset("fredxlpy/ParaLux", "default")


def precharger(liste, essais=ESSAIS, pause=PAUSE):
    """Le nom et l'erreur de la première source qui manque, ou `None`."""
    for nom, telecharger in liste:
        for essai in range(1, essais + 1):
            try:
                telecharger()
                print(f"✅ {nom}", flush=True)
                break
            except ERREURS_DE_PROGRAMME:
                raise
            except Exception as erreur:  # noqa: BLE001 : réseau, archive abîmée, page de maintenance
                print(f"⚠️  {nom}, essai {essai}/{essais} : {erreur!r}", flush=True)
                if essai == essais:
                    return nom, erreur
                time.sleep(pause)
    return None


def main():
    options = argparse.ArgumentParser()
    options.add_argument("--essais", type=int, default=ESSAIS)
    manque = precharger(sources(), essais=options.parse_args().essais)
    if manque is None:
        print("Toutes les sources sont là.")
        return 0
    print(f"❌ {manque[0]} est indisponible.")
    return SOURCE_INDISPONIBLE


if __name__ == "__main__":
    sys.exit(main())
