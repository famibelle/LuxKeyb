#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Alimente docs/nouveautes.html depuis android_keyboard/CHANGELOG.md.

La page créole équivalente compare la version du Play Store à celle de GitHub,
pour lister ce qui est déjà livré mais pas encore validé par Google. Ici cette
comparaison n'a pas d'objet : le Lëtzebuergesch Clavier n'est pas publié sur le
Play Store, et sa seule voie de distribution est GitHub Releases. La page
raconte donc simplement ce qui est arrivé dans les dernières versions, et le
CHANGELOG en est la source de vérité — écrire ces textes à la main dans le HTML
les aurait condamnés à diverger du journal des versions dès la release suivante.

    python docs/scripts/generate_nouveautes.py

Écrit docs/stats/nouveautes.json (les dernières versions, pour nouveautes.html)
et docs/stats/historique.json (toutes les versions luxembourgeoises, pour
historique.html, qui les pagine).

Écrit aussi docs/stats/nouveautes-{en,de,pt}.json pour les traductions de la
page, en fusionnant les textes tenus à la main dans docs/stats/traductions/.
Le CHANGELOG reste en français : une version qui n'y est pas encore traduite
est publiée en français, marquée « langue »: "fr", et la page le signale.
"""

import copy
import html
import json
import re
import sys
from datetime import date
from pathlib import Path

RACINE = Path(__file__).resolve().parents[2]
CHANGELOG = RACINE / "android_keyboard" / "CHANGELOG.md"
SORTIE = RACINE / "docs" / "stats" / "nouveautes.json"
SORTIE_HISTORIQUE = RACINE / "docs" / "stats" / "historique.json"
# Illustrations tenues à la main, par version : le CHANGELOG ne porte pas
# d'images (il est aussi lu tel quel sur GitHub), donc la capture d'une
# nouveauté vit à côté et se fusionne ici. Absent ou incomplet, on s'en passe.
MEDIAS = RACINE / "docs" / "stats" / "nouveautes-medias.json"

VERSIONS_AFFICHEES = 6

# Les langues de la page d'accueil (en.html, de.html, pt.html), chacune avec sa page
# nouveautes-xx.html et son fichier de textes tenu à la main.
LANGUES = ("en", "de", "pt")
TRADUCTIONS = RACINE / "docs" / "stats" / "traductions"

# Versions du journal qui n'ont jamais été publiées sur GitHub et n'ont donc
# rien à faire sur la page : la 31.0.0 était le test ouvert de la dictée sur le
# Play Store, et son entrée garde l'historique technique de la branche (modèle
# embarqué, certificats, chronomètre de diagnostic). Ce qu'elle apportait aux
# utilisateurs est repris dans la 32.1.0.
VERSIONS_NON_PUBLIEES = {"31.0.0"}

DEPOT = "https://github.com/famibelle/LuxKeyb"

# Chaque version renvoie à sa release GitHub (les notes, l'APK et l'AAB), sauf
# celles qui n'en ont pas : versions regroupées dans la suivante avant le tag,
# ou dont le build de release n'a jamais abouti. Relevé le 2026-12-21 sur
# l'API des releases ; une version nouvelle n'est annoncée ici qu'une fois sa
# release construite, elle a donc toujours la sienne.
VERSIONS_SANS_RELEASE = {
    "84.0.0", "83.1.0", "78.3.0", "66.0.0", "61.0.0", "50.0.0", "49.0.1", "49.0.0", "48.0.0", "47.0.0",
    "44.0.1", "44.0.0", "43.0.0", "42.2.1", "42.2.0", "41.0.0", "39.2.0",
    "39.1.0", "39.0.0", "37.7.4", "37.7.3", "37.7.2", "30.2.0", "26.3.0",
    "22.7.0", "22.6.1", "22.5.3", "22.5.0", "10.9.3",
}

# Le journal continue sous la 10.9.2 luxembourgeoise avec l'histoire de la base
# commune, côté créole. Cet en-tête la sépare ; rien en dessous n'est lu.
FIN_DU_JOURNAL_LUXEMBOURGEOIS = "base amont"

# Le site ne parle pas de la filiation créole du code. Les versions de
# synchronisation la mentionnent ; la phrase qui la nomme est retirée (le point
# entier si c'est son titre), le reste de la version reste.
FILIATION = re.compile(r'cr[ée]ole|kr[ée]y[oò]l|guadeloup|karuk', re.I)
FIN_DE_PHRASE = re.compile(r'(?<=[.!?…])\s+(?=[A-ZÀ-Ý«*`])')


def sans_filiation(texte):
    return " ".join(p for p in FIN_DE_PHRASE.split(texte)
                    if not FILIATION.search(p)).strip()

EN_TETE_VERSION = re.compile(r'^## \[([0-9]+\.[0-9]+\.[0-9]+)\](?: — .*?)? - (\d{4}-\d{2}-\d{2})\s*$')
EN_TETE_SECTION = re.compile(r'^### (.+)$')
PUCE = re.compile(r'^- (.*)$')
EMOJI_INITIAL = re.compile(
    r'^([\U0001F000-\U0001FAFF←-⇿☀-➿️‍]+)\s*'
)


def en_html(markdown):
    """Convertit le sous-ensemble de Markdown employé par le CHANGELOG.

    L'échappement passe en premier : le texte vient d'un fichier du dépôt, mais
    il contient des chevrons et des esperluettes qui casseraient le rendu.
    """
    texte = html.escape(markdown, quote=False)
    texte = re.sub(r'`([^`]+)`', r'<code>\1</code>', texte)
    texte = re.sub(r'\*\*([^*]+)\*\*', r'<strong>\1</strong>', texte)
    texte = re.sub(r'(?<![\w*])\*([^*\n]+)\*(?![\w*])', r'<em>\1</em>', texte)
    texte = re.sub(r'\[([^\]]+)\]\((https?://[^)]+)\)',
                   r'<a href="\2" target="_blank" rel="noopener">\1</a>', texte)
    return texte


def separer_puce(brut):
    """Sépare « **Titre.** suite » en titre et corps.

    Le CHANGELOG ouvre presque toutes ses puces par un segment en gras qui
    résume le point ; c'est lui qui sert de titre à la carte. Une puce sans
    gras initial n'a pas de titre, et son texte est rendu tel quel.

    Le gras n'est pas toujours une phrase entière : « **L'appui long copie le
    mot**, sans passer par la fiche » laisse un corps qui commence par une
    virgule, et la carte affichait « , sans passer par la fiche ». La
    ponctuation de liaison est donc retirée et la phrase remise sur ses pieds —
    seulement quand elle commence par une lettre, pour ne pas capitaliser un
    guillemet ou un nom de code.
    """
    m = re.match(r'^\*\*(.+?)\*\*[  ]*(.*)$', brut, re.S)
    if not m:
        return None, en_html(brut.strip())
    titre = m.group(1).strip().rstrip(':').rstrip('.')
    corps = m.group(2).strip().lstrip(',;:').strip()
    if corps[:1].isalpha():
        corps = corps[0].upper() + corps[1:]
    return en_html(titre), en_html(corps)


def lire_versions(lignes):
    versions = []
    courante = section = None

    def clore_puce(acc):
        if not acc or not section:
            return
        brut = " ".join(acc).strip()
        m = re.match(r'^(\*\*.+?\*\*)(.*)$', brut, re.S)
        if m and FILIATION.search(m.group(1)):
            return
        brut = (m.group(1) + " " + sans_filiation(m.group(2))) if m else sans_filiation(brut)
        titre, texte = separer_puce(brut)
        if titre or texte:
            section["points"].append({"titre": titre, "texte": texte})

    acc = []
    intro = []
    for ligne in lignes:
        if ligne.startswith("## [") and FIN_DU_JOURNAL_LUXEMBOURGEOIS in ligne:
            break
        m = EN_TETE_VERSION.match(ligne)
        if not m and ligne.startswith("## ["):
            # En-tête hors numérotation (« Non publié, abandonné ») : son
            # contenu n'appartient pas à la version qui précède.
            clore_puce(acc); acc = []
            if courante:
                courante["intro"] = en_html(sans_filiation(" ".join(intro)))
            intro = []
            courante = section = None
            continue
        if m:
            clore_puce(acc); acc = []
            if courante:
                courante["intro"] = en_html(sans_filiation(" ".join(intro)))
            intro = []
            courante = {"version": m.group(1), "date": m.group(2),
                        "intro": "", "sections": []}
            section = None
            versions.append(courante)
            continue
        if courante is None:
            continue

        m = EN_TETE_SECTION.match(ligne)
        if m:
            clore_puce(acc); acc = []
            titre = m.group(1).strip()
            emoji = ""
            me = EMOJI_INITIAL.match(titre)
            if me:
                emoji = me.group(1)
                titre = titre[me.end():].strip()
            section = {"emoji": emoji, "titre": en_html(titre),
                       "points": [], "texte": [], "tableau": None}
            courante["sections"].append(section)
            continue

        m = PUCE.match(ligne)
        if m:
            clore_puce(acc)
            acc = [m.group(1)]
            continue

        # Continuation d'une puce : le CHANGELOG enroule ses paragraphes.
        if acc and ligne.startswith(("  ", "\t")) and ligne.strip():
            acc.append(ligne.strip())
            continue

        clore_puce(acc); acc = []
        nu = ligne.strip()
        if not nu:
            continue

        # Un tableau Markdown : le CHANGELOG s'en sert pour les avant/après
        # chiffrés, qui sont précisément ce qu'un lecteur vient voir.
        if nu.startswith("|") and section is not None:
            cellules = [c.strip() for c in nu.strip("|").split("|")]
            if all(set(c) <= set("-: ") for c in cellules):
                continue  # ligne de séparation
            if section["tableau"] is None:
                section["tableau"] = {"entetes": [en_html(c) for c in cellules],
                                      "lignes": []}
            else:
                section["tableau"]["lignes"].append([en_html(c) for c in cellules])
            continue

        if nu.startswith(("```", ">", "|")):
            continue

        # Paragraphe libre : avant le premier ### il appartient à l'intro de la
        # version, après il appartient à la section ouverte.
        if section is None:
            intro.append(nu)
        else:
            section["texte"].append(nu)

    clore_puce(acc)
    if courante:
        courante["intro"] = en_html(sans_filiation(" ".join(intro)))
    return versions


def traduire_version(v, t, glossaire):
    """La version v avec les textes de t, ou None si t n'en a plus la forme.

    La correspondance se fait par position : mêmes sections, même nombre de
    points, mêmes illustrations. Si le CHANGELOG a gagné ou perdu un point
    depuis la traduction, mieux vaut la version française entière qu'un
    mélange où un texte se retrouve sous le titre d'un autre.
    """
    sections = t.get("sections", [])
    if len(sections) != len(v["sections"]):
        return None
    if len(t.get("images", [])) != len(v.get("images", [])):
        return None
    sortie = copy.deepcopy(v)
    sortie["intro"] = t.get("intro", "")
    for s, ts in zip(sortie["sections"], sections):
        titre = ts.get("titre") or glossaire.get(s["titre"])
        points = ts.get("points", [])
        if not titre or len(points) != len(s["points"]):
            return None
        if s["texte"] and not ts.get("texte"):
            return None
        s["titre"] = titre
        s["texte"] = ts.get("texte", "")
        s["points"] = [{"titre": p.get("titre"), "texte": p.get("texte", "")}
                       for p in points]
        if s["tableau"] and ts.get("tableau"):
            s["tableau"] = ts["tableau"]
    for vue, tv in zip(sortie.get("images", []), t.get("images", [])):
        vue["alt"] = tv.get("alt", vue["alt"])
        vue["legende"] = tv.get("legende", vue["legende"])
        if "son" in vue:
            vue["son_legende"] = tv.get("son_legende", vue["son_legende"])
    if sortie.get("images"):
        sortie["image_alt"] = sortie["images"][0]["alt"]
        sortie["image_legende"] = sortie["images"][0]["legende"]
    return sortie


def ecrire_traductions(resultat):
    for langue in LANGUES:
        source = TRADUCTIONS / f"nouveautes-{langue}.json"
        textes = json.loads(source.read_text("utf-8")) if source.exists() else {}
        glossaire = textes.get("_sections", {})
        versions, en_francais = [], []
        for v in resultat["versions"]:
            t = textes.get(v["version"])
            traduite = traduire_version(v, t, glossaire) if t else None
            if traduite is None:
                traduite = dict(copy.deepcopy(v), langue="fr")
                en_francais.append(v["version"])
            versions.append(traduite)
        sortie = SORTIE.with_name(f"nouveautes-{langue}.json")
        sortie.write_text(json.dumps(dict(resultat, versions=versions),
                                     ensure_ascii=False, indent=1), "utf-8")
        reste = (f", en français faute de traduction : {', '.join(en_francais)}"
                 if en_francais else "")
        print(f"Écrit {sortie}{reste}", file=sys.stderr)


def main():
    if not CHANGELOG.exists():
        sys.exit(f"CHANGELOG introuvable : {CHANGELOG}")

    versions = lire_versions(CHANGELOG.read_text("utf-8").splitlines())

    medias = {}
    if MEDIAS.exists():
        brut = json.loads(MEDIAS.read_text("utf-8"))
        medias = {k: v for k, v in brut.items() if not k.startswith("_")}
    for v in versions:
        m = medias.get(v["version"])
        if not m:
            continue
        # Une version peut porter plusieurs illustrations : « images » est une
        # liste, « image » la forme courte d'une seule. Les deux se ramènent à
        # la liste, et la première reste recopiée dans les anciens champs pour
        # que la page rende encore si son script n'a pas suivi.
        vues = m.get("images") or ([m] if m.get("image") else [])
        vues = [
            {
                "image": x["image"],
                "alt": x.get("alt", ""),
                "legende": x.get("legende", ""),
                # Un extrait sonore sous l'image (le 🔊 des phrases, 44.1.0).
                **({"son": x["son"], "son_legende": x.get("son_legende", "")}
                   if x.get("son") else {}),
            }
            for x in vues if x.get("image")
        ]
        if not vues:
            continue
        v["images"] = vues
        v["image"] = vues[0]["image"]
        v["image_alt"] = vues[0]["alt"]
        v["image_legende"] = vues[0]["legende"]

    for v in versions:
        for s in v["sections"]:
            s["texte"] = en_html(sans_filiation(" ".join(s["texte"])))
        # Une section sans puce, sans texte et sans tableau n'a rien à afficher.
        v["sections"] = [s for s in v["sections"]
                         if s["points"] or s["texte"] or s["tableau"]]
    toutes = [v for v in versions
              if v["sections"] and v["version"] not in VERSIONS_NON_PUBLIEES]
    for v in toutes:
        if v["version"] not in VERSIONS_SANS_RELEASE:
            v["release"] = f"{DEPOT}/releases/tag/v{v['version']}"
    versions = toutes[:VERSIONS_AFFICHEES]
    if not versions:
        sys.exit("Aucune version exploitable dans le CHANGELOG.")

    resultat = {
        "genere_le": date.today().isoformat(),
        "derniere_version": versions[0]["version"],
        "derniere_date": versions[0]["date"],
        "depot": DEPOT,
        "versions": versions,
    }
    SORTIE.parent.mkdir(parents=True, exist_ok=True)
    SORTIE.write_text(json.dumps(resultat, ensure_ascii=False, indent=1), "utf-8")

    points = sum(len(s["points"]) for v in versions for s in v["sections"])
    print(f"Écrit {SORTIE} — {len(versions)} versions, {points} points",
          file=sys.stderr)

    ecrire_traductions(resultat)

    historique = dict(resultat, versions=toutes,
                      premiere_version=toutes[-1]["version"],
                      premiere_date=toutes[-1]["date"])
    SORTIE_HISTORIQUE.write_text(
        json.dumps(historique, ensure_ascii=False, separators=(",", ":")), "utf-8")
    print(f"Écrit {SORTIE_HISTORIQUE} — {len(toutes)} versions, "
          f"de la {toutes[-1]['version']} à la {toutes[0]['version']}",
          file=sys.stderr)


if __name__ == "__main__":
    main()
