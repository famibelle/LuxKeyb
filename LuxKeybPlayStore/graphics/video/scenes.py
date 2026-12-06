"""Écrit `scenes_<langue>.json`, le storyboard de la vidéo de présentation.

Un seul découpage pour les cinq langues : seules changent les trois lignes de
texte de chaque panneau. Les textes reprennent mot pour mot les légendes des
captures du Play Store (`build_graphics.py`), déjà relues, et le slogan des
pages du site ; les guillemets suivent la langue (« » en français et en
portugais, “ ” en anglais, „ “ en allemand et en luxembourgeois).

Les dossiers de captures « frappe », « accents » et « dictee » ne montrent que
le clavier dans Messages : ils servent aux cinq langues. Les trois autres
montrent l'application, donc un dossier par langue.
"""
import json, pathlib, sys

V = pathlib.Path(__file__).parent
LANGUES = ("fr", "lb", "de", "en", "pt")

TEXTES = {
 "fr": {
  "slogan": "Vous le parlez.<br>Maintenant, vous l'écrivez.",
  "nom": "Le clavier luxembourgeois",
  "fin": "Lëtzebuergesch, sur votre téléphone.",
  "play": "Gratuit sur Google Play",
  "frappe": ("Suggestions", "Il vous souffle les mots",
             "Tapez « Schueb », il propose « Schueberfouer ». "
             "Après un espace, il devine le mot suivant."),
  "accents": ("Accents", "é ä ë ö ü ont leur propre touche",
              "Les autres accents (è, à, ê, ô) restent sous un appui long."),
  "dictee": ("Dictée", "Parlez, il écrit en luxembourgeois",
             "Touchez le micro et parlez : votre phrase s'écrit, avec la ponctuation."),
  "wb": ("Wierderbuch", "Un dictionnaire dans le clavier",
         "Un mot vous échappe ? Il le traduit dans les deux sens, même sans réseau."),
  "jeux": ("Jeux", "Sept jeux pour élargir son vocabulaire",
           "Tous les jeux versent leurs mots dans le même carnet, "
           "révisable à intervalle régulier."),
  "carnet": ("Carnet", "Chaque mot appris devient une carte",
             "Sens, phrase d'exemple et traduction officielle, "
             "sur une carte à collectionner."),
 },
 "lb": {
  "slogan": "Dir schwätzt et.<br>Elo schreift Dir et och.",
  "nom": "Déi lëtzebuergesch Tastatur",
  "fin": "Lëtzebuergesch, op Ärem Telefon.",
  "play": "Gratis op Google Play",
  "frappe": ("Virschléi", "Si seet Iech d'Wierder vir",
             "Tippt „Schueb“, si proposéiert „Schueberfouer“. "
             "No engem Espace proposéiert si dat nächst Wuert."),
  "accents": ("Akzenter", "é ä ë ö ü hunn hir eegen Tast",
              "Déi aner Akzenter (è, à, ê, ô) sinn ënner engem laangen Drock."),
  "dictee": ("Diktat", "Schwätzt, si schreift op Lëtzebuergesch",
             "Dréckt op de Mikro a schwätzt: Äre Saz schreift sech, mat der Punktuatioun."),
  "wb": ("Wierderbuch", "En Dictionnaire an der Tastatur",
         "E Wuert fält Iech net an? Si iwwersetzt et an déi zwou Richtungen, "
         "och ouni Netz."),
  "jeux": ("Spiller", "Siwe Spiller fir méi Wierder ze kennen",
           "All Spiller fëllen deeselwechte Carnet, deen Dir regelméisseg "
           "widderhuele kënnt."),
  "carnet": ("Carnet", "All geléiert Wuert gëtt eng Kaart",
             "Bedeitung, Beispillsaz an offiziell Iwwersetzung, "
             "op enger Kaart zum Sammelen."),
 },
 "de": {
  "slogan": "Sie sprechen es.<br>Jetzt schreiben Sie es auch.",
  "nom": "Die luxemburgische Tastatur",
  "fin": "Lëtzebuergesch, auf Ihrem Telefon.",
  "play": "Kostenlos bei Google Play",
  "frappe": ("Vorschläge", "Sie sagt Ihnen die Wörter vor",
             "Tippen Sie „Schueb“, sie schlägt „Schueberfouer“ vor. "
             "Nach einem Leerzeichen schlägt sie das nächste Wort vor."),
  "accents": ("Akzente", "é ä ë ö ü haben eine eigene Taste",
              "Die übrigen Akzente (è, à, ê, ô) liegen unter langem Drücken."),
  "dictee": ("Diktat", "Sprechen Sie, sie schreibt Luxemburgisch",
             "Mikro antippen und sprechen: Ihr Satz schreibt sich, mit Satzzeichen."),
  "wb": ("Wierderbuch", "Ein Wörterbuch in der Tastatur",
         "Ein Wort fällt Ihnen nicht ein? Sie übersetzt es in beide Richtungen, "
         "auch ohne Netz."),
  "jeux": ("Spiele", "Sieben Spiele für mehr Wortschatz",
           "Alle Spiele füllen dieselbe Sammlung, die Sie regelmäßig "
           "wiederholen können."),
  "carnet": ("Sammlung", "Jedes gelernte Wort wird zur Karte",
             "Bedeutung, Beispielsatz und offizielle Übersetzung, "
             "auf einer Sammelkarte."),
 },
 "en": {
  "slogan": "You speak it.<br>Now you write it.",
  "nom": "The Luxembourgish keyboard",
  "fin": "Lëtzebuergesch, on your phone.",
  "play": "Free on Google Play",
  "frappe": ("Suggestions", "It suggests the words",
             "Type “Schueb”, it suggests “Schueberfouer”. "
             "After a space, it guesses the next word."),
  "accents": ("Accents", "é ä ë ö ü have their own key",
              "The other accents (è, à, ê, ô) are a long press away."),
  "dictee": ("Dictation", "Speak, it writes in Luxembourgish",
             "Tap the mic and speak: your sentence writes itself, punctuation included."),
  "wb": ("Wierderbuch", "A dictionary inside the keyboard",
         "A word escapes you? It translates both ways, even offline."),
  "jeux": ("Games", "Seven games to grow your vocabulary",
           "Every game adds its words to the same collection, "
           "ready for regular review."),
  "carnet": ("Collection", "Every word you learn becomes a card",
             "Meaning, example sentence and official translation, "
             "on a card to collect."),
 },
 "pt": {
  "slogan": "Fala-o.<br>Agora, escreve-o.",
  "nom": "O teclado luxemburguês",
  "fin": "Lëtzebuergesch, no seu telemóvel.",
  "play": "Grátis no Google Play",
  "frappe": ("Sugestões", "Ele sopra-lhe as palavras",
             "Escreva «Schueb», ele sugere «Schueberfouer». "
             "Depois de um espaço, sugere a palavra seguinte."),
  "accents": ("Acentos", "é ä ë ö ü têm a sua própria tecla",
              "Os outros acentos (è, à, ê, ô) ficam a um toque longo."),
  "dictee": ("Ditado", "Fale, ele escreve em luxemburguês",
             "Toque no microfone e fale: a sua frase escreve-se, com a pontuação."),
  "wb": ("Wierderbuch", "Um dicionário dentro do teclado",
         "Uma palavra foge-lhe? Ele traduz nos dois sentidos, mesmo sem rede."),
  "jeux": ("Jogos", "Sete jogos para alargar o vocabulário",
           "Todos os jogos juntam as palavras na mesma coleção, "
           "para rever regularmente."),
  "carnet": ("Coleção", "Cada palavra aprendida torna-se uma carta",
             "Significado, frase de exemplo e tradução oficial, "
             "numa carta para colecionar."),
 },
}

# Le découpage, commun aux cinq langues. Le dossier porte la langue quand la
# séquence montre l'application ; `speciaux` est indexé modulo le nombre
# d'images, donc « -1 » désigne la dernière, quel que soit son rang.
PLANS = [
 ("frappe",  "frappe",  [0, 1180, 1080, 2424], 900, 0.17, {"0": 0.9, "-1": 2.0}),
 ("accents", "accents", [0, 1180, 1080, 2424], 900, 0.22, {"0": 0.6, "-1": 2.0}),
 ("dictee",  "dictee",  [0, 1180, 1080, 2424], 900, 0.24, {"0": 0.8, "-1": 2.2}),
 ("wb",      None,      [0, 0, 1080, 2424],    940, 0.20, {"0": 0.9, "1": 0.5, "-1": 2.6}),
 ("jeux",    None,      [0, 0, 1080, 2424],    940, 0.42, {"0": 1.0, "1": 1.0, "-1": 2.2}),
 ("carnet",  None,      [0, 0, 1080, 2424],    940, 0.90,
  {"0": 1.0, "2": 0.3, "3": 0.3, "4": 1.4, "-1": 2.6}),
]


def scenes(langue):
    t = TEXTES[langue]
    out = [{"type": "titre", "titre": t["slogan"], "sous": t["nom"], "duree": 3.6}]
    for cle, fixe, crop, hauteur, defaut, speciaux in PLANS:
        kicker, titre, sous = t[cle]
        out.append({"type": "ecran", "kicker": kicker, "titre": titre, "sous": sous,
                    "largeur_texte": 950 if fixe is None else 800,
                    "dossier": fixe or f"{cle}_{langue}",
                    "crop": crop, "hauteur": hauteur,
                    "beats": "auto", "defaut": defaut, "speciaux": speciaux})
    out.append({"type": "titre", "titre": t["fin"], "sous": t["play"], "duree": 4.0})
    return out


if __name__ == "__main__":
    for l in (sys.argv[1:] or LANGUES):
        p = V / f"scenes_{l}.json"
        p.write_text(json.dumps(scenes(l), ensure_ascii=False, indent=1), encoding="utf-8")
        print(p.name)
