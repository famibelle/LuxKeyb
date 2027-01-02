#!/usr/bin/env python3
"""Les mots reliés d'Ouerwuert : quel mot de la traduction répond à quel mot luxembourgeois.

Le dictionnaire ne suffit pas à le déduire (il relie environ 61 % des mots, et
« verschafft » n'y mène pas à « transforme ») : les liens sont écrits phrase
par phrase dans `ouerwuert_liens_<langue>.tsv`, puis relus.

Une ligne du tableau : le son de la phrase sur lod.lu, la phrase, sa
traduction, et ses liens. « 156.1 » relie les mots 1, 5 et 6 de la phrase au
mot 1 de la traduction ; on compte à partir de 0, puis a, b, c… après 9. Un
mot absent des liens n'a pas d'équivalent direct.

    python3 generate_ouerwuert_liens.py            # contrôle, puis écrit l'actif
    python3 generate_ouerwuert_liens.py --montrer  # les liens en clair, à relire

Le script s'arrête si une phrase ou sa traduction a changé dans
`luxemburgish_cloze.json` : ses liens sont alors à refaire.
"""
import json
import re
import sys
from pathlib import Path

ICI = Path(__file__).resolve().parent
ACTIFS = ICI.parent / "android_keyboard/app/src/main/assets"
LANGUES = ["fr", "de", "en"]
RANGS = "0123456789abcdefghijklmnopqrstuvwxyz"
# Le même découpage que dans l'application (LiensDeMots) : l'apostrophe sépare
# deux mots en français (« l'armoire »), elle est dans le mot ailleurs (« can't »).
JETON_FR = re.compile(r"[^\W\d_]+['’]|[^\W_]+(?:-[^\W_]+)*")
JETON = re.compile(r"[^\W_]+(?:[-'’][^\W_]+)*")


def phrases_du_jeu():
    items = json.loads((ACTIFS / "luxemburgish_cloze.json").read_text("utf-8"))["items"]
    return {q["son"]: (q["s"].replace("___", q["a"]).strip().rstrip(".!?"), q["t"]) for q in items if q.get("son")}


def lire(langue, jeu):
    liens = {}
    for n, ligne in enumerate((ICI / f"ouerwuert_liens_{langue}.tsv").read_text("utf-8").split("\n"), 1):
        if not ligne or ligne.startswith("#"):
            continue
        son, phrase, traduction, code = ligne.split("\t")
        ou = f"{langue}, ligne {n} : {phrase}"
        if son not in jeu:
            print(f"Sans objet, plus dans le jeu : {ou}")
            continue
        assert jeu[son][0].split() == phrase.split(), f"La phrase a changé : {ou}"
        assert jeu[son][1].get(langue) == traduction, f"La traduction a changé : {ou}"
        assert son not in liens, f"En double : {ou}"
        mots, traduits = phrase.split(), (JETON_FR if langue == "fr" else JETON).findall(traduction)
        vus = [set(), set()]
        for groupe in code.split():
            for cote, (rangs, total) in enumerate(zip(groupe.split("."), (len(mots), len(traduits)))):
                for r in map(RANGS.index, rangs):
                    assert r < total and r not in vus[cote], f"Lien {groupe} impossible : {ou}"
                    vus[cote].add(r)
        liens[son] = (mots, traduits, code)
    return liens


def main():
    jeu = phrases_du_jeu()
    sortie = {}
    for langue in LANGUES:
        liens = lire(langue, jeu)
        sortie[langue] = {son: code for son, (_, _, code) in sorted(liens.items())}
        if "--montrer" in sys.argv:
            for mots, traduits, code in liens.values():
                print(" ; ".join(
                    " ".join(mots[RANGS.index(r)] for r in g.split(".")[0]) + " = " +
                    " ".join(traduits[RANGS.index(r)] for r in g.split(".")[1]) for g in code.split()))
        print(f"{langue} : {len(liens)} phrases reliées", file=sys.stderr)
    if "--montrer" not in sys.argv:
        (ACTIFS / "luxemburgish_ouerwuert_liens.json").write_text(
            json.dumps({"version": 1, "liens": sortie}, ensure_ascii=False, separators=(",", ":")), "utf-8")


if __name__ == "__main__":
    main()
