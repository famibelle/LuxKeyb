#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
🇱🇺 TRADUCTIONS — glose française des mots luxembourgeois des jeux
==================================================================

Produit `android_keyboard/app/src/main/assets/luxemburgish_translations.json`,
la table qui permet aux quatre jeux d'afficher ce que veut dire le mot qu'ils
font chercher. Sans elle, Wuertsich et Wuertmix demandent de retrouver
« KËSCHT » sans jamais dire qu'il s'agit d'une caisse : on y exerce son
orthographe, jamais son vocabulaire.

    cd Dictionnaires
    python generate_translations.py --strict

Comme `generate_cloze.py`, ce script ne reconstruit rien : il **consomme** le
dictionnaire déjà livré dans les assets et n'y ajoute aucun mot. Il faut donc
l'exécuter APRÈS `LuxembourgishComplet.py`, sinon la table gloserait des formes
qui ne sont plus dans le dictionnaire et laisserait les nouvelles sans rien.

La source : le **Lëtzebuerger Online Dictionnaire (LOD)**, le dictionnaire
officiel du Zenter fir d'Lëtzebuerger Sprooch, publié en **CC0** sur
data.public.lu. C'est la seule licence du projet qui n'impose rien — les corpus
LuxAlign (CC BY-NC) et LETZ (CC BY) exigent, eux, une attribution. On crédite
quand même le ZLS, dans l'actif et à l'écran : c'est leur travail.

Trois choses non évidentes décident de la couverture et de la qualité :

1. **Le dictionnaire de l'app contient des formes fléchies, le LOD des lemmes.**
   Chercher « Haiser » dans la liste des lemmes ne donne rien. C'est l'index de
   recherche du LOD (`new_lod-search.xml`, ses `<spelling>`) qui fait le pont :
   il liste toutes les graphies par lesquelles on atteint un article, flexions
   comprises. Passer par lui fait bondir la couverture de 36 % à 55 % des
   formes, et de 72 % à 90 % des occurrences.

2. **Les sous-entrées idiomatiques sont écartées.** Un article du LOD range ses
   locutions dans des `<meaning>` porteurs d'un `<secondaryHeadword>` :
   l'article « A » (œil) glose ainsi « œil au beurre noir » et « ouvrir les yeux
   sur ». Les retenir ferait afficher « A = œil au beurre noir ». On ne garde
   que les acceptions du mot lui-même.

3. **Ce qui reste sans glose est surtout du nom propre**, et c'est très bien :
   « Esch », « Bettel », « RTL », « Jean-Claude » n'ont rien à traduire. Les
   jeux tirent donc leurs mots parmi les formes glosées — voir
   `TranslationDictionary.kt` côté Android — et un mot sans glose ne fait plus
   perdre une question.

Fait avec ❤️ pour préserver le Luxembourgeois
"""

import argparse
import io
import json
import sys
import unicodedata
import xml.etree.ElementTree as ET
from collections import OrderedDict
from datetime import datetime
from pathlib import Path

from lod_source import ATTRIBUTION, gloses_choisies, telecharger_source
import zls_source
from zls_source import cle_de_comparaison

if sys.platform.startswith('win'):
    import codecs
    sys.stdout = codecs.getwriter('utf-8')(sys.stdout.buffer, 'strict')
    sys.stderr = codecs.getwriter('utf-8')(sys.stderr.buffer, 'strict')

RACINE_ASSETS = Path(__file__).resolve().parent.parent / \
    "android_keyboard/app/src/main/assets"
CHEMIN_DICT = RACINE_ASSETS / "luxemburgish_dict.json"
CHEMIN_TRAD = RACINE_ASSETS / "luxemburgish_translations.json"
CHEMIN_FAMILLES = RACINE_ASSETS / "luxemburgish_familles.json"
CHEMIN_EXEMPLES = RACINE_ASSETS / "luxemburgish_exemples.json"
CHEMIN_LOD_IDS = RACINE_ASSETS / "luxemburgish_lod_ids.json"
CHEMIN_CATEGORIES = RACINE_ASSETS / "luxemburgish_categories.json"
CHEMIN_FORMES = RACINE_ASSETS / "luxemburgish_lod_forms.json"

# Les autres langues de l'interface. Le français garde les actifs historiques
# (luxemburgish_translations.json, et les traductions d'exemples dans
# luxemburgish_exemples.json) ; chacune de celles-ci a son propre fichier, que
# l'application ne charge que si c'est la langue du téléphone. Le LOD glose
# ces trois langues pour 98 à 99,7 % de ses sens (l'anglais 95 %), le corpus
# du ZLS traduit ses phrases en allemand et en anglais, pas en portugais.
LANGUES_SUPPLEMENTAIRES = ("de", "en", "pt")


def chemin_traductions(langue):
    return RACINE_ASSETS / f"luxemburgish_translations_{langue}.json"
DOSSIER_BACKUPS = Path(__file__).resolve().parent / "backups"

# Nombre maximal d'acceptions gardées par mot. Une seule glose ampute
# « Schlass » (château / serrure) d'un sens que le joueur croira faux ; au-delà
# de trois, la ligne déborde de l'écran d'un téléphone.
MAX_GLOSES = 3

# Une glose plus longue que cela est une définition déguisée, pas une
# traduction : elle ne tiendra pas sur la ligne du mot à trouver.
LONGUEUR_MAX_GLOSE = 48

# Combien de phrases d'exemple la fiche d'un mot porte. Deux : une seule laisse
# croire que le mot ne s'emploie que là, et au-delà la fiche pousse ses deux
# boutons hors de l'écran — le même plafond que les flexions, pour la même
# raison.
MAX_EXEMPLES = 2

# Une phrase plus longue que cela est un paragraphe sur un téléphone. La
# médiane du LOD est à 53 caractères, le neuvième décile à 77 : on ne coupe
# donc que la queue (maximum observé : 149).
LONGUEUR_MAX_EXEMPLE = 110

# Une phrase trop courte n'illustre rien : « en décke Kapp » n'apprend pas à
# employer le mot.
LONGUEUR_MIN_EXEMPLE = 15

# Les marques que porte un `<attribute>` d'exemple, et pourquoi on les écarte
# toutes les trois :
#
#   EGS   3 040 — emploi figuré. Chacune de ces phrases, sans exception, porte
#                 un `<gloss>` qui l'explique : la montrer sans lui ferait
#                 illustrer « A » (œil) par une expression qui ne parle pas
#                 d'organe. C'est la règle du `secondaryHeadword` appliquée à
#                 l'exemple plutôt qu'à l'acception.
#   VULG      8 — registre obscène, jamais montré par l'application.
#   PEJ       1 — péjoratif, même raison.
#
# IRON (35) et FAM (29) restent : ce sont des phrases ordinaires, seulement
# marquées comme telles.
MARQUES_ECARTEES = {"EGS", "VULG", "PEJ"}

# La phrase que la carte montre, choisie à la main quand la règle de
# [lire_exemples] en promeut une qui ne parle pas à un enfant. La carte du
# carnet, et donc la carte imprimée, montre la première phrase ; la phrase
# choisie, qui doit exister telle quelle dans l'article, passe devant, et la
# règle garde la suivante. « maachen » (boîte Niveau A1) s'illustrait par
# « fir e Subsid ze kréien, muss de eng Demande maachen », promue parce que
# c'est la seule traduite du premier sens : elle reste en seconde phrase, avec
# sa traduction. Les quatre autres sont aussi des cartes des boîtes Niveau, que
# leur première phrase illustrait par une expression (« all Hänn voll ze
# doen »), la mort d'un chien, un président ou un médicament.
PHRASE_EN_TETE = {
    "MAACHEN1": "wat méchs du do?",
    "HAND1": "mäi Papp schreift mat der lénkser Hand",
    "LIEWEN2": "seng Famill lieft an engem klengen Duerf an de Bierger",
    "BEWEEGEN1": "d'Fra spiert, wann d'Kand sech am Bauch beweegt",
    "PROBEIEREN1": "iess dach net ëmmer dat selwecht, probéier emol eppes Neies!",
}


def lire_traductions(xml_articles, verbeux=True, langue="fr"):
    """id d'article → (lemme, nom propre ?, gloses dans [langue], le français par défaut).

    Deux tris qui changent ce que le joueur lira en premier :

    - les `<meaning>` porteurs d'un `<secondaryHeadword>` sont sautés — ce sont
      les locutions de l'article, pas le mot : l'article « A » (œil) glose
      ainsi « œil au beurre noir » ;
    - les acceptions restantes sont remises dans l'ordre de leur `<number>`,
      que le fichier ne respecte pas. Sans ce tri « gutt » se glose
      « meilleur, huppé, bon » au lieu de « bon, meilleur, huppé ».
    """
    par_article = {}
    for _, entree in ET.iterparse(io.BytesIO(xml_articles), events=("end",)):
        if entree.tag != "entry":
            continue
        identifiant = entree.get("id")
        lemme = (entree.findtext("lemma") or "").strip()
        nom_propre = (entree.findtext(".//partOfSpeech") or "") == "NP"

        acceptions = []
        for sens in entree.iter("meaning"):
            if sens.find("secondaryHeadword") is not None:
                continue
            try:
                rang = int(sens.findtext("number") or 0)
            except ValueError:
                rang = 0
            for cible in sens.findall("targetLanguage"):
                if cible.get("lang") != langue:
                    continue
                glose = (cible.findtext("translation") or "").strip()
                if glose and len(glose) <= LONGUEUR_MAX_GLOSE:
                    acceptions.append((rang, glose))

        gloses = []
        for _, glose in sorted(acceptions, key=lambda a: a[0]):
            if glose not in gloses:
                gloses.append(glose)
        gloses = gloses_choisies(identifiant, langue) or gloses
        if identifiant and gloses:
            par_article[identifiant] = (lemme, nom_propre, gloses)
        entree.clear()

    if verbeux:
        propres = sum(1 for _, propre, _ in par_article.values() if propre)
        print(f"   📖 {len(par_article)} articles glosés ({langue}) "
              f"(dont {propres} noms propres)")
    return par_article


# Les catégories du LOD que la carte sait nommer. Deux étiquettes parasites du
# fichier, « (bei Pronominaladverben) » et « (mat enger Prepositioun) », sont
# des précisions rédactionnelles et non des catégories.
CATEGORIES_CONNUES = {"SUBST", "VRB", "ADJ", "NP", "ADV", "NB", "PRON",
                      "PRONADV", "INTERJ", "PREP", "CONJ", "VRBPART", "PART",
                      "ART"}


def lire_categories(xml_articles, verbeux=True):
    """id d'article → catégorie, suivie du genre pour un nom commun.

    Chaque article du LOD porte une seule catégorie (33 913 sur 33 941, les
    28 autres n'en portent aucune) : elle vaut donc pour toutes ses formes.
    """
    categories = {}
    for _, entree in ET.iterparse(io.BytesIO(xml_articles), events=("end",)):
        if entree.tag != "entry":
            continue
        identifiant = entree.get("id")
        noeud = entree.find(".//partOfSpeech")
        code = (noeud.text or "").strip() if noeud is not None else ""
        if identifiant and code in CATEGORIES_CONNUES:
            genre = noeud.get("gen") if code == "SUBST" else None
            categories[identifiant] = f"{code} {genre}" if genre else code
        entree.clear()
    if verbeux:
        print(f"   🏷️ {len(categories)} articles catégorisés")
    return categories


def _phrase(texte):
    """Recompose la phrase d'un `<example>`, et dit où est son mot vedette.

    Rend `(phrase, vedettes)`, `vedettes` étant les couples `[début, fin]` du
    mot illustré dans la phrase recollée.

    Le LOD ne stocke pas de phrase : il stocke la suite de ses mots, le mot
    vedette étant balisé à part (`<inflectedHeadword>`) pour que le site le
    mette en gras. Recoller demande deux précautions, sinon la phrase se lit
    comme une transcription :

    - pas d'espace après une élision (« d' », « s' »), qui est un mot à elle
      seule dans le fichier — sans quoi « an d' Ae gekuckt » ;
    - pas d'espace avant une ponctuation isolée, le fichier écrivant tantôt
      « midd, » d'un bloc, tantôt « ! » à part.

    **Les positions sont embarquées parce que la famille ne suffit pas.** La
    fiche et la carte mettaient en gras les formes de la famille du mot, et
    8,5 % des 38 360 phrases n'en employaient aucune : l'article « Ae » est
    illustré par « mir ass eng Méck an d'A geflunn », et le LOD rattache cette
    graphie-là à un autre article. Le mot vedette, lui, est désigné par la
    source, sans la moindre heuristique. Même règle de recollage que
    `lod_source._recoller`, qui calcule les mêmes positions pour la mesure des
    exemples : les deux doivent rester d'accord.
    """
    morceaux, vedettes, longueur = [], [], 0
    for enfant in texte:
        if enfant.tag == "attribute":
            continue
        mot = (enfant.text or "").strip()
        if not mot:
            continue
        if morceaux and not morceaux[-1].endswith(("'", "\u2019")) \
                and mot[0] not in ",.!?;:)»…":
            morceaux.append(" ")
            longueur += 1
        if enfant.tag == "inflectedHeadword":
            vedettes.append([longueur, longueur + len(mot)])
        morceaux.append(mot)
        longueur += len(mot)
    return "".join(morceaux), vedettes


def comme_le_corpus(traduction):
    """Une correction écrite comme le corpus du ZLS : sans majuscule (sauf « I ») ni point."""
    debut = traduction[0] if traduction.startswith(("I ", "I’")) else traduction[0].lower()
    return (debut + traduction[1:]).removesuffix(".")


def lire_exemples(xml_articles, traduction_de=None, verbeux=True):
    """id d'article → [(phrase, traduction ou None, vedettes)], par acception.

    Le LOD porte 58 962 phrases d'exemple, écrites par le ZLS pour illustrer
    l'emploi de chaque mot : c'est ce qu'une glose ne donne jamais. « Haus =
    maison » ne dit pas qu'on dit « ech ginn heem », et un apprenant lit une
    phrase plus vite qu'une définition.

    Deux tris repris de [lire_traductions], pour que la phrase montrée illustre
    bien le sens affiché : les acceptions idiomatiques (`secondaryHeadword`)
    sont sautées, et les autres remises dans l'ordre de leur `<number>`, que le
    fichier ne respecte pas. Sans ce second tri la fiche de « gutt »
    illustrerait « huppé » pendant que sa glose annonce « bon ».

    La traduction vient de `traduction_de` (clé de comparaison → français),
    c'est-à-dire du corpus de traduction du ZLS : une phrase n'est traduite
    que si elle y figure telle quelle. **Jamais de traduction approchée** —
    une carte sans traduction vaut mieux qu'une traduction fausse, que
    l'apprenant mémoriserait.

    Une phrase traduite passe devant les autres, mais seulement si elle
    illustre le premier sens : aller chercher la seule phrase traduite de
    l'article dans un sens secondaire ferait illustrer « huppé » sous « bon »,
    le défaut que le tri par `<number>` corrige justement. Une phrase d'un
    autre sens affiché (les `MAX_GLOSES` premiers qui portent un français)
    garde sa traduction si elle est retenue à son rang. Mesuré sur les 3 246
    formes du carnet : 21 % de premiers exemples traduits en gardant l'ordre,
    23 % avec cette règle, 30 % en promouvant tous les sens affichés, ce qui a
    été rejeté pour la raison donnée plus bas.
    """
    # Les phrases écartées à la main des jeux ne s'affichent pas non plus sur la
    # fiche d'un mot (Medhi, 2 janvier 2027). Une seule liste, celle de Wuertlück.
    from generate_cloze import PHRASES_ECARTEES, TRADUCTIONS_CORRIGEES
    ecartees = {cle_de_comparaison(p) for p in PHRASES_ECARTEES}
    # Les corrections aussi, écrites comme le corpus : sans majuscule ni point.
    traduction_de = dict(traduction_de or {})
    for lb, fr in TRADUCTIONS_CORRIGEES["fr"].items():
        if cle_de_comparaison(lb) in traduction_de:
            traduction_de[cle_de_comparaison(lb)] = comme_le_corpus(fr)
    par_article = {}
    for _, entree in ET.iterparse(io.BytesIO(xml_articles), events=("end",)):
        if entree.tag != "entry":
            continue
        identifiant = entree.get("id")

        phrases = []
        rangs_gloses = []
        for sens in entree.iter("meaning"):
            if sens.find("secondaryHeadword") is not None:
                continue
            try:
                rang = int(sens.findtext("number") or 0)
            except ValueError:
                rang = 0
            if any(c.get("lang") == "fr" and
                   0 < len((c.findtext("translation") or "").strip()) <= LONGUEUR_MAX_GLOSE
                   for c in sens.findall("targetLanguage")):
                rangs_gloses.append(rang)
            for exemple in sens.iter("example"):
                texte = exemple.find("text")
                if texte is None:
                    continue
                marques = {(e.text or "").strip() for e in texte
                           if e.tag == "attribute"}
                if marques & MARQUES_ECARTEES:
                    continue
                phrase, vedettes = _phrase(texte)
                if cle_de_comparaison(phrase) in ecartees:
                    continue
                if LONGUEUR_MIN_EXEMPLE <= len(phrase) <= LONGUEUR_MAX_EXEMPLE:
                    phrases.append((rang, phrase, vedettes))

        affiches = set(sorted(rangs_gloses)[:MAX_GLOSES])
        premier_sens = min(affiches) if affiches else None
        candidates = []
        for rang, phrase, vedettes in sorted(phrases, key=lambda p: p[0]):
            if all(phrase != p for _, p, _, _ in candidates):
                traduction = traduction_de.get(cle_de_comparaison(phrase))
                candidates.append((rang, phrase, traduction, vedettes))
        # Seule une phrase traduite du PREMIER sens passe devant. Promouvoir
        # celles de tous les sens affichés a été essayé et rejeté : « Hond »
        # s'illustrait par « dee falschen Hond » (voyou), « Zuch » par une
        # partie d'échecs, « Waasser » par la rétention d'eau. La carte montre
        # la première phrase, elle doit illustrer le sens premier.
        # Tri stable : l'ordre des acceptions tient à l'intérieur de chaque groupe.
        candidates.sort(key=lambda c: 0 if c[2] and c[0] == premier_sens else 1)
        en_tete = PHRASE_EN_TETE.get(identifiant)
        if en_tete is not None:
            choisies = [c for c in candidates if c[1] == en_tete]
            if not choisies:
                raise ValueError(f"PHRASE_EN_TETE : « {en_tete} » absente de {identifiant}")
            candidates.remove(choisies[0])
            candidates.insert(0, choisies[0])
        retenues = [(phrase, traduction if rang in affiches else None, vedettes)
                    for rang, phrase, traduction, vedettes in candidates[:MAX_EXEMPLES]]
        if identifiant and retenues:
            par_article[identifiant] = retenues
        entree.clear()

    if verbeux:
        total = sum(len(v) for v in par_article.values())
        print(f"   💬 {total} phrases d'exemple sur {len(par_article)} articles")
    return par_article


def lire_graphies(xml_index, verbeux=True):
    """graphie → ids d'articles, pour toutes les formes d'un seul mot.

    Les graphies à plusieurs mots (« virun Ae féieren ») et celles à apostrophe
    (« d'A ») sont écartées : le dictionnaire de l'app ne contient que des
    formes simples, et les apparier ne ferait que du bruit.
    """
    par_graphie = {}
    for _, entree in ET.iterparse(io.BytesIO(xml_index), events=("end",)):
        if entree.tag != "entry":
            continue
        identifiant = entree.get("id")
        graphies = entree.find("spellings")
        if identifiant and graphies is not None:
            for graphie in graphies.findall("spelling"):
                forme = (graphie.text or "").strip()
                if forme and " " not in forme and "'" not in forme:
                    par_graphie.setdefault(forme, []).append(identifiant)
        entree.clear()

    if verbeux:
        print(f"   🔤 {len(par_graphie)} graphies simples indexées")
    return par_graphie


def articles_tries(forme, par_graphie, par_graphie_min, par_article):
    """Articles du LOD atteints par une forme, du plus pertinent au moins.

    Extrait de [gloser] pour que la glose d'une forme et la famille à laquelle
    on la rattache désignent le **même** article : sans cela, « Forschetten »
    pourrait être glosée par un article et regroupée sous un autre, et la fiche
    afficherait des formes qui n'ont rien à voir avec le sens montré.
    """
    identifiants = par_graphie.get(forme) or par_graphie_min.get(forme.lower())
    if not identifiants:
        return []

    def priorite(identifiant):
        lemme, nom_propre, _ = par_article.get(identifiant, ("", True, []))
        if lemme == forme:
            rang = 0
        elif lemme.lower() == forme.lower():
            rang = 1
        else:
            rang = 2
        return (rang, 1 if nom_propre else 0)

    return sorted(identifiants, key=priorite)


def gloser(forme, par_graphie, par_graphie_min, par_article):
    """Gloses d'une forme du dictionnaire, ou None.

    La graphie exacte d'abord, puis la même à la casse près : le dictionnaire
    élit une casse canonique par forme et le LOD lemmatise à la sienne, si bien
    que « Aacht » et « aacht » ne se rencontrent qu'après repli.

    Une graphie mène souvent à plusieurs articles, et l'ordre décide de ce que
    le joueur lit. Deux préférences, dans cet ordre :

    - **l'article dont c'est le lemme** passe devant celui où la forme n'est
      qu'une flexion. « rout » est à la fois l'adjectif ROUT (rouge) et une
      forme de ROUEN (se reposer) ; sans cette règle le jeu annonce « rout =
      se reposer » ;
    - **les noms propres passent en dernier**, sans être écartés. Les écarter
      priverait « Lëtzebuerg » de sa seule glose ; les laisser devant fait
      gloser « Schlass » par « Beaufort-Château » plutôt que par « château ».
    """
    identifiants = articles_tries(forme, par_graphie, par_graphie_min, par_article)
    if not identifiants:
        return None

    gloses = []
    for identifiant in identifiants:
        for glose in par_article.get(identifiant, ("", False, []))[2]:
            if glose not in gloses:
                gloses.append(glose)
            if len(gloses) >= MAX_GLOSES:
                return gloses
    return gloses or None


def est_nom_propre_lod(forme, par_graphie, par_graphie_min, par_article):
    """Vrai si **tous** les articles glosés qu'atteint la forme sont des noms propres.

    C'est le repérage des noms propres depuis le 2026-10-03, et il remplace la
    règle « toutes les acceptions commencent par une majuscule », qui ne tenait
    qu'en français : l'allemand capitalise tous ses noms (« Joer » → Jahr
    passait pour un nom propre, 9 905 formes sur 20 640), l'anglais ses jours,
    ses mois et « I ». Le drapeau `NP` du LOD, lui, ne dépend d'aucune langue.

    « Tous » et non « le premier » : « Stroossen » mène à la commune de
    Strassen, dont c'est le lemme, et à « Strooss » (rue), dont c'est le
    pluriel ; « Polen » à la Pologne et à « Pol » (pôle). Le premier article ne
    dirait que la commune et le pays.

    Mesuré sur le français, contre l'ancienne règle : 778 formes contre 923,
    758 en commun. Elle rend au jeu « Staat », « Internet », « Fransous »,
    « Amerikaner », que l'ancienne écartait à tort, et attrape en plus
    « Mëttelmier » ou « Kongo », qu'elle laissait passer.
    """
    identifiants = [i for i in articles_tries(forme, par_graphie, par_graphie_min, par_article)
                    if i in par_article]
    return bool(identifiants) and all(par_article[i][1] for i in identifiants)


def est_fragment_lod(forme, par_graphie, par_graphie_min, par_article):
    """Vrai si la forme n'atteint le LOD que comme morceau d'une locution.

    Le LOD indexe sous « vum » l'article « vum selwen », sous « dout »
    « dout maachen », sous « Gréngen » « Gréngen Zeisel » : la glose de la
    forme est alors celle de la locution, et elle est fausse pour le mot seul
    — « vum » se glosait « de soi-même », « dout » (mort) « tuer », « Gréngen »
    « tarin des aulnes ». 189 formes du dictionnaire sont dans ce cas.

    La glose reste dans la table : un mot croisé ailleurs l'affiche toujours,
    et c'est bien le sens de la locution. Les jeux, eux, ne tirent pas ces
    formes. Les noms propres sont exclus d'ici, ils ont leur propre liste.
    """
    identifiants = [i for i in articles_tries(forme, par_graphie, par_graphie_min, par_article)
                    if i in par_article]
    return (bool(identifiants)
            and all(" " in par_article[i][0] and par_article[i][0] != forme
                    for i in identifiants)
            and not all(par_article[i][1] for i in identifiants))


def _plier(texte):
    """Minuscules sans diacritiques. Miroir de `AccentTolerantMatcher.normalize`."""
    decompose = unicodedata.normalize("NFD", texte.lower())
    return "".join(c for c in decompose if unicodedata.category(c) != "Mn")


def _instructive(forme, glose):
    """Vrai si au moins une acception diffère du mot lui-même.

    Le luxembourgeois emprunte massivement au français : « Accident » se glose
    « accident », « Budget » « budget ». La glose est exacte et sans aucun
    secours. Les jeux ne tirent pas ces mots-là ; la table les garde, parce
    qu'une glose juste reste juste là où le mot arrive par un autre chemin.
    """
    return any(_plier(x.strip()) != _plier(forme) for x in glose.split(","))


def sauvegarder_precedent(chemin):
    if not chemin.exists():
        return
    DOSSIER_BACKUPS.mkdir(parents=True, exist_ok=True)
    horodatage = datetime.now().strftime("%Y%m%d_%H%M%S")
    copie = DOSSIER_BACKUPS / f"{chemin.stem}_{horodatage}{chemin.suffix}"
    copie.write_bytes(chemin.read_bytes())
    print(f"   💾 sauvegarde : {copie.name}")


def main():
    analyseur = argparse.ArgumentParser(
        description="Glose française des mots du dictionnaire luxembourgeois")
    analyseur.add_argument("--strict", action="store_true",
                           help="échouer si la couverture s'effondre")
    analyseur.add_argument("--hors-ligne", action="store_true",
                           help="n'utiliser que le cache local du LOD")
    analyseur.add_argument("--sortie", type=Path, default=CHEMIN_TRAD)
    arguments = analyseur.parse_args()

    print("🇱🇺 TRADUCTIONS LUXEMBOURGEOIS → FRANÇAIS")
    print("=" * 60)

    if not CHEMIN_DICT.exists():
        print(f"❌ {CHEMIN_DICT} introuvable — lancez d'abord LuxembourgishComplet.py")
        return 1
    dictionnaire = json.loads(CHEMIN_DICT.read_text(encoding="utf-8"))
    if not isinstance(dictionnaire, list):
        print("❌ le dictionnaire n'est pas un tableau de paires")
        return 1
    print(f"\n📚 Dictionnaire : {len(dictionnaire)} formes")

    print("\n🔎 Sources LOD")
    try:
        xml_articles = telecharger_source("art", arguments.hors_ligne)
        xml_index = telecharger_source("search", arguments.hors_ligne)
    except Exception as erreur:
        print(f"❌ LOD indisponible : {erreur}")
        return 1

    # Les traductions françaises des phrases d'exemple : celles du corpus de
    # traduction du ZLS, qui reprend une partie des exemples du LOD traduits
    # par des professionnels. Rien d'autre — ni LuxAlign, aligné
    # automatiquement sur de la presse, ni traduction machine. Une phrase
    # absente du corpus reste sans traduction.
    #
    # Seul le côté français sert, et seulement à l'affichage : le corpus reste
    # le jeu d'évaluation de la prédiction, rien n'en entre dans le modèle.
    print("\n🔎 Corpus de traduction du ZLS")
    traduction_de = {}
    # Le même segment dans les autres langues du corpus : les phrases
    # retenues pour la fiche sont choisies une fois, sur le français, et
    # chaque langue y cherche ensuite sa propre traduction.
    traductions_zls = {"de": {}, "en": {}}
    try:
        conflits = 0
        for segment in zls_source.segments(arguments.hors_ligne):
            francais = (segment.get("fr") or "").strip()
            if not francais or not segment.get("lb"):
                continue
            cle = cle_de_comparaison(segment["lb"])
            if cle in traduction_de and traduction_de[cle] != francais:
                conflits += 1
                continue
            traduction_de[cle] = francais
            for langue, table_zls in traductions_zls.items():
                autre = (segment.get(langue) or "").strip()
                if autre:
                    table_zls.setdefault(cle, autre)
        print(f"   🇫🇷 {len(traduction_de)} segments traduits "
              f"({conflits} doublons divergents, premier gardé)")
    except Exception as erreur:
        if arguments.strict:
            print(f"❌ --strict : corpus du ZLS indisponible : {erreur}")
            return 1
        print(f"   ⚠️ corpus du ZLS indisponible ({erreur}) — exemples sans traduction")

    par_article = lire_traductions(xml_articles)
    exemples_par_article = lire_exemples(xml_articles, traduction_de)
    par_graphie = lire_graphies(xml_index)
    par_graphie_min = {}
    for forme, identifiants in par_graphie.items():
        par_graphie_min.setdefault(forme.lower(), []).extend(identifiants)

    print("\n🔗 Appariement")
    table = OrderedDict()
    occurrences_glosees = 0
    occurrences_totales = 0
    article_de = {}
    for forme, frequence in dictionnaire:
        occurrences_totales += frequence
        gloses = gloser(forme, par_graphie, par_graphie_min, par_article)
        if gloses:
            table[forme] = ", ".join(gloses)
            occurrences_glosees += frequence
            tries = articles_tries(forme, par_graphie, par_graphie_min, par_article)
            if tries:
                article_de[forme] = tries[0]

    part_formes = 100 * len(table) / max(1, len(dictionnaire))
    part_occurrences = 100 * occurrences_glosees / max(1, occurrences_totales)
    print(f"   ✅ {len(table)} formes du corpus glosées "
          f"({part_formes:.1f} % des formes, {part_occurrences:.1f} % des occurrences)")

    # Les formes que le LOD apporte au clavier sans passer par le corpus
    # (`generate_lod_forms.py`) sont glosées elles aussi : sans quoi l'onglet
    # Wierderbuch chercherait dans 38 000 mots pendant que le clavier en
    # complète 123 000, et « Läffelen » n'y renverrait rien.
    #
    # Elles ne rejoignent PAS les réserves de jeu comptées plus bas : les trois
    # jeux tirent leurs mots de luxemburgish_dict.json, et le chiffre annoncé
    # ici doit rester celui qu'ils voient.
    formes_lod = []
    if CHEMIN_FORMES.exists():
        actif = json.loads(CHEMIN_FORMES.read_text(encoding="utf-8"))
        formes_lod = [f for f in actif.get("suggest", []) if f not in table]
    else:
        print("   ⚠️ luxemburgish_lod_forms.json absent — "
              "seules les formes du corpus seront glosées")

    glosees_lod = 0
    for forme in formes_lod:
        gloses = gloser(forme, par_graphie, par_graphie_min, par_article)
        if gloses:
            table[forme] = ", ".join(gloses)
            glosees_lod += 1
            tries = articles_tries(forme, par_graphie, par_graphie_min, par_article)
            if tries:
                article_de[forme] = tries[0]
    if formes_lod:
        print(f"   ✅ {glosees_lod} formes LOD glosées en plus "
              f"(sur {len(formes_lod)} apportées au clavier)")

    noms_propres = sorted(f for f in table
                          if est_nom_propre_lod(f, par_graphie, par_graphie_min, par_article))
    print(f"   🏛️ {len(noms_propres)} formes glosées sont des noms propres pour le LOD")
    fragments = sorted(f for f in table
                       if est_fragment_lod(f, par_graphie, par_graphie_min, par_article))
    print(f"   🧩 {len(fragments)} formes ne sont que des morceaux de locution")

    # Les jeux ne tirent que parmi les formes dont la glose apprend quelque
    # chose : si l'une de ces réserves se vide, le jeu correspondant se
    # retrouve sans mots et l'échec est silencieux à l'écran. On les compte
    # ici, où l'échec est bruyant — avec la même règle que
    # `TranslationDictionary.gloseInstructive`, sinon le chiffre annoncé ne
    # serait pas celui que le jeu voit.
    formes_dictionnaire = {forme for forme, _ in dictionnaire}
    ensemble_propres = set(noms_propres) | set(fragments)
    instructives = [f for f, glose in table.items()
                    if f in formes_dictionnaire and _instructive(f, glose)
                    and f not in ensemble_propres]
    glosees_dico = sum(1 for f in table if f in formes_dictionnaire)
    print(f"   💡 {len(instructives)} formes du dictionnaire dont la glose ne répète "
          f"pas le mot ({glosees_dico - len(instructives)} emprunts ou toponymes "
          f"écartés du tirage)")
    reserves = {
        "Wuertsich (3–8 lettres)": sum(1 for f in instructives if 3 <= len(f) <= 8),
        "Wuertmix (4–10 lettres)": sum(1 for f in instructives if 4 <= len(f) <= 10),
        "Wuertriet (5 lettres)": sum(1 for f in instructives
                                     if len(f) == 5 and f.isalpha()),
    }
    for libelle, compte in reserves.items():
        print(f"   🎮 {libelle} : {compte} mots")

    # Les familles : une entrée du Wierderbuch par article du LOD, et non par
    # forme. Sans elles, chercher « manger » remplit l'écran de « iessen »,
    # « iesse », « giess », « ësst » — quarante lignes pour neuf mots.
    #
    # Le représentant est le lemme de l'article quand il figure dans la famille,
    # sinon la forme la plus courte. Le lemme d'abord parce que c'est l'entrée
    # que le LOD lui-même affiche, et qu'un pluriel en tête de liste se lit
    # comme une faute.
    par_article_formes = OrderedDict()
    for forme, identifiant in article_de.items():
        par_article_formes.setdefault(identifiant, []).append(forme)

    familles = OrderedDict()
    representant_de_article = {}
    for identifiant, formes in par_article_formes.items():
        lemme = par_article.get(identifiant, ("", True, []))[0]
        if lemme in formes:
            representant = lemme
        else:
            minuscules = {f.lower(): f for f in formes}
            representant = minuscules.get(lemme.lower()) or \
                min(formes, key=lambda f: (len(f), f))
        # Retenu même pour un article à forme unique : c'est la clé sous
        # laquelle la fiche cherchera ses exemples, et le Wierderbuch affiche
        # alors cette forme-là sans qu'elle constitue une famille.
        representant_de_article[identifiant] = representant
        if len(formes) < 2:
            continue
        autres = sorted(f for f in formes if f != representant)
        familles[representant] = " ".join(autres)

    formes_groupees = sum(1 + v.count(" ") + 1 for v in familles.values()) if familles else 0
    print(f"   👪 {len(familles)} familles regroupant {formes_groupees} formes "
          f"(sur {len(table)} glosées)")

    # Les exemples sont indexés par la forme que la fiche affiche — le
    # représentant de la famille, ou la forme elle-même quand elle est seule —
    # et jamais par flexion : dupliquer les deux phrases de « Haus » sous
    # « Haiser », « Haus », « Haus' » triplerait l'actif pour un contenu
    # identique, alors que la recherche remonte déjà de la flexion au
    # représentant.
    #
    # Les traductions sont rangées à part, sous la même clé et dans le même
    # ordre que les phrases, et seulement pour les mots qui en ont au moins
    # une ; une chaîne vide marque une phrase sans traduction. Le tableau des
    # phrases garde ainsi exactement la forme que ses lecteurs attendent.
    exemples = OrderedDict()
    traductions_exemples = OrderedDict()
    vedettes_exemples = OrderedDict()
    for identifiant, representant in representant_de_article.items():
        paires = exemples_par_article.get(identifiant)
        if paires and representant not in exemples:
            exemples[representant] = [phrase for phrase, _, _ in paires]
            if any(traduction for _, traduction, _ in paires):
                traductions_exemples[representant] = [
                    traduction or "" for _, traduction, _ in paires]
            # Le mot illustré, tel que le LOD le balise. Aligné phrase par
            # phrase comme les traductions ; une phrase sans vedette garde un
            # tableau vide, pour que les rangs ne se décalent jamais.
            if any(vedettes for _, _, vedettes in paires):
                vedettes_exemples[representant] = [
                    vedettes for _, _, vedettes in paires]
    couverture = 100 * len(exemples) / max(1, len(representant_de_article))
    print(f"   💬 {len(exemples)} mots illustrés d'au moins une phrase "
          f"({couverture:.1f} % des articles atteints)")
    part_traduits = 100 * len(traductions_exemples) / max(1, len(exemples))
    print(f"   🇫🇷 {len(traductions_exemples)} mots dont un exemple est traduit "
          f"par le ZLS ({part_traduits:.1f} % des mots illustrés)")
    phrases_total = sum(len(p) for p in exemples.values())
    phrases_vedettes = sum(1 for mot, p in exemples.items()
                           for rang in range(len(p))
                           if vedettes_exemples.get(mot, [])[rang:rang + 1]
                           and vedettes_exemples[mot][rang])
    print(f"   🔎 {phrases_vedettes} phrases sur {phrases_total} désignent "
          f"leur mot illustré ({100 * phrases_vedettes / max(1, phrases_total):.1f} %)")

    # L'identifiant d'article du LOD, pour le bouton « Voir sur le
    # dictionnaire officiel ». Il faut l'embarquer parce que lod.lu ne peut
    # pas être atteint par une recherche : sa route /sich/<langue>/<mot> émet
    # sa recherche sur un bus d'événements au montage du composant, et sur une
    # ouverture à froid — ce que fait un lien venu d'ailleurs, à chaque fois —
    # personne n'écoute encore. La page tombe alors sur « proposez ce mot »,
    # y compris pour « Haus ». La route /artikel/<id>, elle, est rendue par
    # leur serveur et arrive directement sur l'article.
    #
    # Indexé par la forme que la fiche affiche, comme les exemples : c'est
    # `Resultat.mot` que le bouton passera. Le premier article gagne quand
    # deux se partagent un représentant — c'est celui qu'`articles_tries` a
    # classé en tête, donc celui dont la fiche montre la glose.
    articles = OrderedDict()
    for identifiant, representant in representant_de_article.items():
        if representant not in articles:
            articles[representant] = identifiant

    # La catégorie de chaque mot, pour la ligne de type des cartes du carnet.
    # Même clé et même règle que les identifiants : la catégorie est celle de
    # l'article dont la carte montre la glose.
    categories_article = lire_categories(xml_articles)
    categories = OrderedDict()
    for identifiant, representant in representant_de_article.items():
        if representant not in categories and identifiant in categories_article:
            categories[representant] = categories_article[identifiant]
    print(f"   🏷️ {len(categories)} mots affichés portent une catégorie")

    if arguments.strict:
        if len(vedettes_exemples) < 20000:
            print(f"❌ --strict : seulement {len(vedettes_exemples)} mots dont "
                  "les phrases désignent leur mot illustré, le gras de la "
                  "fiche et de la carte retomberait sur la famille")
            return 1
        if len(categories) < 20000:
            print(f"❌ --strict : seulement {len(categories)} mots catégorisés, "
                  "les cartes perdraient leur catégorie")
            return 1
        if len(familles) < 10000:
            print(f"❌ --strict : seulement {len(familles)} familles, "
                  "le regroupement du Wierderbuch serait inopérant")
            return 1
        if part_formes < 40:
            print(f"❌ --strict : couverture des formes tombée à {part_formes:.1f} %")
            return 1
        if len(exemples) < 10000:
            print(f"❌ --strict : seulement {len(exemples)} mots illustrés, "
                  "les fiches du Wierderbuch seraient sans exemple")
            return 1
        if len(traductions_exemples) < 2000:
            print(f"❌ --strict : seulement {len(traductions_exemples)} mots "
                  "dont un exemple est traduit, l'appariement avec le corpus "
                  "du ZLS ne fonctionne plus")
            return 1
        if len(articles) < 20000:
            print(f"❌ --strict : seulement {len(articles)} identifiants "
                  "d'article, le bouton lod.lu retomberait sur une recherche "
                  "qui ne donne rien")
            return 1
        if reserves["Wuertriet (5 lettres)"] < 300:
            print("❌ --strict : moins de 300 mots de 5 lettres glosés, "
                  "Wuertriet n'aurait plus de réserve")
            return 1

    contenu = {
        "version": datetime.now().strftime("%Y.%m.%d"),
        "generated": datetime.now().isoformat(timespec="seconds"),
        "source": "Lëtzebuerger Online Dictionnaire (LOD)",
        "licence": "CC0-1.0",
        "attribution": ATTRIBUTION,
        "count": len(table),
        "translations": table,
        # Les formes que les jeux ne tirent pas : voir est_nom_propre_lod. La
        # table garde leur glose, un mot croisé ailleurs reste traduit.
        "noms_propres": noms_propres,
        # Les formes que le LOD ne connaît que dans une locution : voir
        # est_fragment_lod. Même traitement que les noms propres.
        "fragments": fragments,
    }

    sauvegarder_precedent(arguments.sortie)
    arguments.sortie.parent.mkdir(parents=True, exist_ok=True)
    arguments.sortie.write_text(
        json.dumps(contenu, ensure_ascii=False, indent=None,
                   separators=(",", ":")),
        encoding="utf-8")
    taille = arguments.sortie.stat().st_size / 1024
    print(f"\n💾 {arguments.sortie.name} — {taille:.0f} Ko")

    # Actif séparé, comme luxemburgish_lod_forms.json : seul le champ de
    # recherche du Wierderbuch s'en sert. Le fondre dans les traductions
    # ferait analyser un mégaoctet de plus à l'ouverture de l'onglet des jeux,
    # qui n'en a aucun usage.
    contenu_familles = {
        "version": contenu["version"],
        "generated": contenu["generated"],
        "source": contenu["source"],
        "licence": contenu["licence"],
        "attribution": ATTRIBUTION,
        "count": len(familles),
        "familles": familles,
    }
    sauvegarder_precedent(CHEMIN_FAMILLES)
    CHEMIN_FAMILLES.write_text(
        json.dumps(contenu_familles, ensure_ascii=False, indent=None,
                   separators=(",", ":")),
        encoding="utf-8")
    taille = CHEMIN_FAMILLES.stat().st_size / 1024
    print(f"💾 {CHEMIN_FAMILLES.name} — {taille:.0f} Ko")

    # Troisième actif séparé, et pour la même raison que les familles : seule
    # la fiche d'un mot ouvre ce fichier, une fois qu'on a touché un résultat.
    # Le fondre dans les traductions ferait analyser ces phrases à l'ouverture
    # de l'onglet des jeux, du mot du jour et des mots à découvrir, qui n'en
    # montrent aucune.
    contenu_exemples = {
        "version": contenu["version"],
        "generated": contenu["generated"],
        "source": contenu["source"],
        "licence": contenu["licence"],
        "attribution": ATTRIBUTION + [zls_source.ATTRIBUTION],
        "count": len(exemples),
        "exemples": exemples,
        "traductions_source": "Méisproochegen Iwwersetzungskorpus fir "
                              "d'Lëtzebuergescht (ZLS), CC0-1.0",
        "traductions_count": len(traductions_exemples),
        "traductions": traductions_exemples,
        "vedettes_count": len(vedettes_exemples),
        "vedettes": vedettes_exemples,
    }
    sauvegarder_precedent(CHEMIN_EXEMPLES)
    CHEMIN_EXEMPLES.write_text(
        json.dumps(contenu_exemples, ensure_ascii=False, indent=None,
                   separators=(",", ":")),
        encoding="utf-8")
    taille = CHEMIN_EXEMPLES.stat().st_size / 1024
    print(f"💾 {CHEMIN_EXEMPLES.name} — {taille:.0f} Ko")

    # Les enregistrements des phrases, alignés sur celles qu'on vient
    # d'écrire : à refaire à chaque fois, sinon les 🔊 de la fiche liraient la
    # phrase d'un autre rang. Voir generate_sons_exemples.py.
    import generate_sons_exemples
    if generate_sons_exemples.main(["--hors-ligne"] if arguments.hors_ligne else []) != 0:
        print("⚠️  sons des exemples non régénérés")

    # Quatrième actif séparé : la fiche ne l'ouvre que si l'on touche « Voir
    # sur le dictionnaire officiel ». Il est aussi le seul dont le contenu
    # n'est pas du texte lisible, ce qui le rend inutile partout ailleurs.
    contenu_ids = {
        "version": contenu["version"],
        "generated": contenu["generated"],
        "source": contenu["source"],
        "licence": contenu["licence"],
        "attribution": ATTRIBUTION,
        "count": len(articles),
        "articles": articles,
    }
    sauvegarder_precedent(CHEMIN_LOD_IDS)
    CHEMIN_LOD_IDS.write_text(
        json.dumps(contenu_ids, ensure_ascii=False, indent=None,
                   separators=(",", ":")),
        encoding="utf-8")
    taille = CHEMIN_LOD_IDS.stat().st_size / 1024
    print(f"💾 {CHEMIN_LOD_IDS.name} — {taille:.0f} Ko")

    # Cinquième actif séparé : les cartes du carnet le lisent, la recherche et
    # les jeux jamais.
    contenu_categories = {
        "version": contenu["version"],
        "generated": contenu["generated"],
        "source": contenu["source"],
        "licence": contenu["licence"],
        "attribution": ATTRIBUTION,
        "count": len(categories),
        "categories": categories,
    }
    sauvegarder_precedent(CHEMIN_CATEGORIES)
    CHEMIN_CATEGORIES.write_text(
        json.dumps(contenu_categories, ensure_ascii=False, indent=None,
                   separators=(",", ":")),
        encoding="utf-8")
    taille = CHEMIN_CATEGORIES.stat().st_size / 1024
    print(f"💾 {CHEMIN_CATEGORIES.name} — {taille:.0f} Ko")

    # Les autres langues de l'interface : même appariement, même ordre, mêmes
    # formes, seules les gloses changent. Les familles, les phrases d'exemple,
    # les identifiants d'article et les catégories restent ceux du français :
    # ils ne dépendent pas de la langue de la glose.
    from generate_cloze import TRADUCTIONS_CORRIGEES
    for langue in LANGUES_SUPPLEMENTAIRES:
        print(f"\n🌍 Gloses en {langue}")
        par_article_l = lire_traductions(xml_articles, langue=langue)
        table_l = OrderedDict()
        for forme in [f for f, _ in dictionnaire] + formes_lod:
            gloses = gloser(forme, par_graphie, par_graphie_min, par_article_l)
            if gloses:
                table_l[forme] = ", ".join(gloses)
        propres_l = sorted(f for f in table_l if est_nom_propre_lod(
            f, par_graphie, par_graphie_min, par_article_l))
        fragments_l = sorted(f for f in table_l if est_fragment_lod(
            f, par_graphie, par_graphie_min, par_article_l))
        dico_l = sum(1 for f in table_l if f in formes_dictionnaire)
        print(f"   ✅ {len(table_l)} formes glosées, dont {dico_l} du dictionnaire "
              f"({100 * dico_l / max(1, len(dictionnaire)):.1f} %) ; "
              f"{len(propres_l)} noms propres")

        # Les traductions d'exemples : celles du ZLS dans cette langue, pour
        # exactement les phrases dont le français est affiché. Même règle
        # d'affichage que le français (voir lire_exemples), et rien d'autre :
        # le portugais, que le corpus ne traduit pas, n'en a aucune, et la
        # carte n'affiche alors pas de traduction plutôt qu'une traduction
        # dans une autre langue que celle de l'interface.
        table_zls = dict(traductions_zls.get(langue, {}))
        for lb, corrigee in TRADUCTIONS_CORRIGEES.get(langue, {}).items():
            if cle_de_comparaison(lb) in table_zls:
                table_zls[cle_de_comparaison(lb)] = comme_le_corpus(corrigee)
        exemples_l = OrderedDict()
        for mot, phrases in exemples.items():
            francaises = traductions_exemples.get(mot)
            if not francaises:
                continue
            alignees = [table_zls.get(cle_de_comparaison(phrase), "") if fr else ""
                        for phrase, fr in zip(phrases, francaises)]
            if any(alignees):
                exemples_l[mot] = alignees
        print(f"   💬 {len(exemples_l)} mots dont un exemple est traduit")

        if arguments.strict and dico_l < 15000:
            print(f"❌ --strict : seulement {dico_l} formes du dictionnaire glosées en {langue}")
            return 1
        if arguments.strict and langue in traductions_zls and len(exemples_l) < 2000:
            print(f"❌ --strict : seulement {len(exemples_l)} exemples traduits en {langue}")
            return 1

        contenu_l = {
            "version": contenu["version"],
            "generated": contenu["generated"],
            "source": contenu["source"],
            "licence": contenu["licence"],
            "attribution": ATTRIBUTION + ([zls_source.ATTRIBUTION] if exemples_l else []),
            "langue": langue,
            "count": len(table_l),
            "translations": table_l,
            "noms_propres": propres_l,
            "fragments": fragments_l,
            "exemples_traductions": exemples_l,
        }
        chemin = chemin_traductions(langue)
        sauvegarder_precedent(chemin)
        chemin.write_text(
            json.dumps(contenu_l, ensure_ascii=False, indent=None,
                       separators=(",", ":")),
            encoding="utf-8")
        print(f"💾 {chemin.name} — {chemin.stat().st_size / 1024:.0f} Ko")

    print("✅ Terminé")
    return 0


if __name__ == "__main__":
    sys.exit(main())
