#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
🇱🇺 WUERTLÜCK — génération du jeu de phrases à trous
====================================================

Produit `android_keyboard/app/src/main/assets/luxemburgish_cloze.json`, l'actif
du quatrième jeu de l'application : une phrase luxembourgeoise dont un mot a
été retiré, et quatre propositions dont une seule est la bonne.

    cd Dictionnaires
    python generate_cloze.py --strict

Depuis la 73.6.0, tout vient du Lëtzebuerger Online Dictionnaire (LOD) : les
phrases sont ses exemples, écrits par les lexicographes du Zenter fir
d'Lëtzebuerger Sprooch, et les mots sont ceux du vivier des jeux
(`luxemburgish_vivier.json`, que `generate_vivier_lod.py` écrit avant). Avant,
les phrases venaient de la presse (LuxAlign) et de LETZ, sous licence Creative
Commons, et les leurres du modèle n-grammes du clavier.

Quatre choix qui décident de la qualité du jeu :

0. **Chaque phrase a sa traduction officielle** (78.0.0). Le jeu marque une
   pause après la bonne réponse et montre la phrase entière dans la langue du
   joueur. Seuls restent donc les exemples que le Zenter fir d'Lëtzebuerger
   Sprooch a traduits (corpus du ZLS, CC0, en français, allemand et anglais).
   Aucune traduction machine.

1. **Le mot manquant est écrit comme son lemme** : « Haus » et pas « Haiser »,
   « weisen » et pas « gewisen ». La réponse est alors le mot de la carte
   gagnée, et les leurres, d'autres lemmes, sont de la même forme grammaticale
   qu'elle. C'est le mot que l'article illustre (`<inflectedHeadword>`), ou un
   autre nom ou verbe de la phrase, à condition que son sens se lise tel quel
   dans la traduction française : on est sûr alors de l'acception employée.
   Sans ce second cas, il ne resterait que 76 phrases faciles.

2. **Les leurres sont des mots du vivier de même nature, et pour un nom du
   même genre.** Sur « eng ___ », un nom masculin se trahirait par l'article.
   Ils sont pris dans le voisinage du rang de la réponse, pour que la bonne
   case ne soit pas « le seul mot courant » ou « le seul mot rare ». Un
   synonyme de la réponse, ou un mot de même traduction française, n'est
   jamais un leurre : il serait juste lui aussi.

3. **La règle de l'n (Äifeler Regel) est respectée.** Devant une consonne
   autre que n, d, t, z ou h, le luxembourgeois écrit « Kiche » et pas
   « Kichen ». Le LOD l'applique dans ses exemples ; un leurre qui garderait
   son n à cet endroit se désignerait faux à l'œil.

4. **La difficulté tient au mot manquant ET à la phrase.** « Facile » : un mot
   des manuels A1 ou A2 dans une phrase de mots courants ; « Normal » : un mot
   commun (rang LOD < 3 000), ou un mot élémentaire dans une phrase plus
   riche ; « Difficile » : un mot jusqu'au rang 9 000, ou une phrase qui porte
   un mot rare. Sans le second critère, les niveaux à thème du chemin
   (la famille, la météo…) n'auraient rien en Normal ni en Difficile : leurs
   mots sont presque tous élémentaires.

Attribution : le LOD et le corpus du ZLS sont sous licence CC0 1.0 ; l'actif cite sa source, et le
jeu l'affiche sous chaque phrase.

Fait avec ❤️ pour préserver le Luxembourgeois
"""

import io
import json
import os
import random
import re
import sys
import unicodedata
import xml.etree.ElementTree as ET
from collections import Counter, defaultdict
from datetime import datetime
from pathlib import Path

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from lod_source import ATTRIBUTION, _recoller, telecharger_source
from generate_vivier_lod import mots_ecartes, plier
import zls_source
from zls_source import cle_de_comparaison
from generate_sons_exemples import sonoriser_cloze

if sys.platform.startswith('win'):
    import codecs
    sys.stdout = codecs.getwriter('utf-8')(sys.stdout.buffer, 'strict')
    sys.stderr = codecs.getwriter('utf-8')(sys.stderr.buffer, 'strict')

RACINE_ASSETS = Path(__file__).resolve().parent.parent / \
    "android_keyboard" / "app" / "src" / "main" / "assets"
CHEMIN_VIVIER = RACINE_ASSETS / "luxemburgish_vivier.json"
CHEMIN_TRADUCTIONS = RACINE_ASSETS / "luxemburgish_translations.json"
CHEMIN_CLOZE = RACINE_ASSETS / "luxemburgish_cloze.json"
DOSSIER_BACKUPS = Path(__file__).resolve().parent / "backups"

# Graine fixe : relancer sur le même LOD ne réécrit rien.
GRAINE = 20261221

MARQUEUR = "___"
NB_PROPOSITIONS = 4

# Ce que le jeu affiche sous chaque phrase (« Exemple du LOD »).
SOURCE = "LOD"

# Les natures qui font une question : le nom, le verbe, l'adjectif. Un adverbe
# ou une préposition (« mat », « och ») a presque toujours plusieurs
# remplaçants justes.
NATURES = {"n", "v", "a"}

NATURES_LOD = {"SUBST": "n", "VRB": "v", "ADJ": "a"}

# Les auxiliaires et les modaux : « Eis Nopere ___ an der Vakanz » admet
# « sinn » comme « mussen ». Ni réponse ni leurre.
VERBES_OUTILS = {"sinn", "hunn", "ginn", "wäerten", "mussen", "kënnen", "däerfen",
                 "wëllen", "sollen", "mögen", "loossen", "kréien", "goen", "maachen"}

# Un nom de 3 lettres se devine encore (« Bus », « Mo ») ; un verbe ou un
# adjectif de moins de 4 lettres est un mot-outil déguisé.
LONGUEUR_MIN = {"n": 3, "v": 4, "a": 4}

# Longueur de phrase, en mots. En deçà de 5 le contexte ne suffit pas à
# désigner une réponse ; au-delà de 16 la phrase ne tient plus à l'écran d'un
# téléphone sans que le joueur perde le fil.
MOTS_MIN, MOTS_MAX = 5, 16

# Les chiffres, guillemets et parenthèses : un exemple qui en porte cite une
# date, un titre ou une incise, et se lit mal hors de l'article.
CARACTERES_INTERDITS = set('0123456789()[]{}«»“”„"/\\|<>=+*#@_;%§€$')

# Exemples que le jeu ne montre pas : grossier, péjoratif, vieilli, et figuré
# (« EGS ») — une image se devine mal dans une phrase isolée.
MARQUES_ECARTEES = {"VULG", "PEJ", "VEREELZT", "EGS"}

# Phrases que le LOD ne marque pas, mais que le jeu ne montre pas non plus : il
# est ouvert aux enfants (Medhi, 1er janvier 2027). Ouerwuert lit les mêmes.
PHRASES_ECARTEES = (
    # Sexe.
    "Mäin neie Lover ass e richtegen Hengscht.",
    "Well seng Fra net schwanger gëtt, léisst de Mann elo säi Sperma ënnersichen.",
    "Bréngs de deng nei Gaus mat op de Gebuertsdag?",
    "Ech froe mech, wat dat jonkt Dickelchen un deem ale Kärel do fënnt?",
    "Däi Slip markéiert ënner där enker Box.",
    "Eisem Stéier säi Sperma gëtt dacks an der kënschtlecher Besamung agesat.",
    "Ech erwächen all Muere mat engem Stänner.",
    "D'Mier ass vum Hengscht gedeckt ginn.",
    "Si zwee haten eng intim Relatioun.",
    "D'Sécherheetsbeamten hunn de Flitzer vum Terrain begleet.",
    "Ech hunn um Bal eng flott Gaus kenne geléiert.",
    # Grossier ou insultant.
    "Du Intebinnes hues schonn nees d'Salz mam Zocker verwiesselt!",
    "An där Famill ass ee méi versoff(en) ewéi deen aneren.",
    "Elo ass d'Sau einfach heemgaang, ouni seng Rechnung ze bezuelen!",
    "Ech si mam Vëlo op d'Schnëss gaangen.",
    "Eisem Noper seng Kanner si richteg Schwäin!",
    "Dee Sänger huet eng versoffe Stëmm.",
    "Et kann een deen Intebinnes wierklech näischt ustellen!",
    "Déi al Vulleschäich am Guichet war alt erëm granzeg!",
    # Intime, violent, ou qui prend parti.
    "Déi liewensmidd Persoun konnt am leschten Ament vun hirem fatalen Akt ofgehale ginn.",
    "Engem leschte Bilan no hu fënnef Leit d'Explosioun net iwwerlieft.",
    "Mäi Grousspapp krut e kënschtlechen Ausgang gemaach.",
    "Bei enger Attack op e Geldtransporter si Leit ëmkomm.",
    "Wéi kann eng Partei nëmmen esou réckstänneg Iddie vertrieden?",
    # Alcool et tabac.
    "Mäi Bopi drénkt all Owend eng Drëpp.",
    "Ech géif nawell e klengen Gin als Aperitif drénken.",
    "Nom Iesse maachen ech ëmmer eng Zigarett un.",
    # Religion.
    "De Bibeltext ass an der Priedegt ausgeluecht ginn.",
    "Als Anglikanerin gehéiert eis Nopesch dem Chrëschtentum un.",
    # Daté.
    "De CovidCheck gëtt an der Entrée vum Restaurant gemaach.",
)

# Traductions fausses ou mal écrites dans le corpus du ZLS, langue par langue. Après
# en avoir corrigé une, refaire ses liens dans `ouerwuert_liens_<langue>.tsv`.
TRADUCTIONS_CORRIGEES = {
    "fr": {
        "Dëse Weekend gëtt de Buedem an der Kiche geschruppt!":
            "Ce weekend, on va frotter le sol de la cuisine\u00a0!",
        "De grousse Brudder huet op seng kleng Geschwëster opgepasst.":
            "Le frère aîné a gardé ses petits frères et sœurs.",
        "Well Päischtméindeg fräi ass, profitéiere vill Leit vum verlängerte Weekend fir fortzefueren.":
            "Comme le lundi de Pentecôte est férié, beaucoup de gens profitent du week-end prolongé pour partir.",
        "Ech wousst net, datt seng Elteren net méi géife liewen.":
            "Je ne savais pas que ses parents n'étaient plus en vie.",
        "Fir méi attraktiv eriwwerzekommen, hunn ech e puer Informatiounen a mengem Profil gefaked.":
            "Pour me mettre plus en valeur, j'ai bidonné quelques informations sur mon profil.",
        "De Bäcker huet mech de Moie mat engem frëndleche Bonjour begréisst.":
            "Ce matin, le boulanger m'a salué d'un aimable bonjour.",
        "Ech weess net, wat eis Butsch huet, mee se gëtt keng Mëllech méi.":
            "Je ne sais pas ce qu’a notre chèvre, mais elle ne donne plus de lait.",
        "Vum nächste Mount u kréien d'Employéë méi an der Pai.":
            "À partir du mois prochain, les salaires des employés vont augmenter.",
        "D'Äppelter bléien am Mee an hir Friichte si gewéinlech am September zeideg.":
            "Les pommiers fleurissent en mai et leurs fruits mûrissent généralement en septembre.",
        "An der Klinick souzen d'Leit um Couloir ze waarden, fir un d'Rei ze kommen.":
            "À l’hôpital, les gens attendaient leur tour assis dans le couloir.",
        "Als Student hat ech e Korrespondent an England.":
            "En tant qu'étudiant, j'avais un correspondant en Angleterre.",
        "Déi schéi Fra blouf éiweg meng heemlech Léift.":
            "Cette belle femme est restée à jamais mon amour secret.",
        "Dee Schlauch kascht dräi Euro de lafende Meter.":
            "Ce tuyau-là coûte trois euros par mètre linéaire.",
        "Och am Alter konnt meng Groussmamm d'Käerz nach maachen.":
            "Même âgée, ma grand-mère arrivait encore à faire la chandelle.",
        "D'Patientin huet e Schwier am Ausgang vum Mo.":
            "La patiente a un ulcère à la sortie de l’estomac.",
        "Laanscht de Feldwee stinn e puer Wakelter.":
            "Quelques genévriers bordent le chemin de terre.",
        "Am Fréijoer héiers de d'Mouke beim Weier tonken.":
            "Au printemps, tu entends les crapauds coasser près de l’étang.",
    },
    "de": {
        "Firwat hues de grad elo dee Bauer ausgespillt?":
            "Warum hast du ausgerechnet jetzt diesen Buben ausgespielt?",
        "Säin äiskale Bléck mécht de Leit Angscht.":
            "Sein eiskalter Blick macht den Leuten Angst.",
        "De Bauer hält eng Dose Sai an ee Béier.":
            "Der Bauer hält ein Dutzend Säue und einen Eber.",
        "Hien huet seng Schong an engem Joer ausgelaatscht.":
            "Er hat seine Schuhe innerhalb eines Jahres durchgelaufen.",
        "Hien ass dee Sujet ganz kompetent ugaangen.":
            "Er ist dieses Thema sehr kompetent angegangen.",
        "Den Dësch steet am Fong vum Sall.":
            "Der Tisch steht ganz hinten im Raum.",
        "Dëst Joer ass de Karschnatz aussergewéinlech gutt ausgefall.":
            "Dieses Jahr ist die Ernte außergewöhnlich gut ausgefallen.",
        "Als Drëpp hunn ech léiwer Quetsch wéi Wakelter.":
            "Ich trinke lieber Zwetschgen- als Wacholderschnaps.",
        "Den Ënnerscheed tëschent deenen zwee Ausdréck ass zimmlech subtil.":
            "Der Unterschied zwischen den beiden Ausdrücken ist ziemlich subtil.",
        "Si gouf op d'Absurditéit vun hirer Argumentatioun higewisen.":
            "Sie wurde auf die Absurdität ihrer Argumentation hingewiesen.",
        "D'lescht Joer war fir de Riesling e grousse Cru.":
            "Letztes Jahr war ein großer Jahrgang für den Riesling.",
        "Dës Moossnam soll de Gemenge grouss Erspuernesser bréngen.":
            "Diese Maßnahme soll den Gemeinden große Ersparnisse bringen.",
        "De Wiewer verschafft de Fluess zu Léngent.":
            "Der Weber verarbeitet den Flachs zu Leinen.",
        "Um Flouer steet de Fluess voll an der Bléi.":
            "Auf der Flur steht der Flachs in voller Blüte.",
        "Fir eis Chrëschtdekoratioun ware mer Mëspel sichen.":
            "Für unsere Weihnachtsdeko haben wir Misteln gesucht.",
        "Hatt huet vun Eekel seng Nues gerompelt.":
            "Vor Ekel rümpfte sie die Nase.",
        "D'Piisch gëtt am Ganzen oder als Filet zerwéiert.":
            "Der Barsch wird im Ganzen oder als Filet serviert.",
        "Mir feieren dëst Joer Silvester mat eise Frënn.":
            "Dieses Jahr feiern wir Silvester mit unseren Freunden.",
    },
    "en": {
        "Firwat hues de grad elo dee Bauer ausgespillt?":
            "Why did you play that jack just now?",
        "Den Zänndokter huet mer eng Bréck agesat.":
            "The dentist fitted me with a bridge.",
        "De Bauer hält eng Dose Sai an ee Béier.":
            "The farmer has a dozen sows and one boar.",
        "Kuerz viru Chrëschtdag sinn déi éischt Schnéiflacke gefall.":
            "The first snowflakes fell shortly before Christmas.",
        "Op eisem Stand um Chrëschtmaart ass vill verkaaft ginn.":
            "We sold a lot at our stall at the Christmas market.",
        "All eis Deegwuere ginn op der Hand gemaach.":
            "All our pasta is handmade.",
        "Mir hunn en Haus mat engem verwëllefte Keller.":
            "We’ve got a house with a vaulted cellar.",
        "Eng gebeemte Porrett kann een net méi iessen.":
            "You can’t eat a bolted leek anymore.",
        "Dat klengt Meedchen hat e rosae Rack un.":
            "The little girl was wearing a pink dress.",
        "Seng Mamm baakt all Samschdeg e Kuch.":
            "His mum bakes a cake every Saturday.",
        "Et ass en Zant vun der See ofgebrach.":
            "A tooth broke off the saw.",
        "Och samschdes mécht eise Metzler um aacht Auer op.":
            "Our butcher opens at eight even on Saturdays.",
        "Den Dësch steet am Fong vum Sall.":
            "The table is at the back of the hall.",
        "Fir meng Hochzäit dinn ech e schluetwäisst Hiem un.":
            "I’m wearing a snow-white shirt for my wedding.",
        "Et huet de ganze Karschnatz iwwer net gereent.":
            "It didn’t rain at all during the entire harvest season.",
        "Hien huet sech dacks net méi ënner Kontroll.":
            "He often can’t control himself any more.",
        "Ech hunn de Kuch mat enger Äerdbier dekoréiert.":
            "I decorated the cake with a strawberry.",
        "Un dengem Paltong hänkt nach de Präis!":
            "The price tag is still hanging on your jacket!",
        "Den Terrain vun der aler Schmelz muss sanéiert ginn.":
            "The site of the old steelworks has to be cleaned up.",
        "Ech krut vill Steng an de Wee gehäit.":
            "A lot of obstacles were put in my way.",
        "Hien ass um hënneschte Wupp vu senger Klass.":
            "He’s at the bottom of his class.",
        "Ech maachen ëmmer dräi Läffelen Zocker a mäi Kaffi.":
            "I always put three spoonfuls of sugar in my coffee.",
        "Mir hunn déi krank Fiichte missen haen.":
            "We had to chop down the diseased spruce trees.",
        "Et feelt eng Aachtchen an dengem Kaartespill.":
            "You’re missing an eight from your pack of cards.",
        "Endlech gëtt et eng Applikatioun vum Lëtzebuerger Online Dictionnaire!":
            "Finally there’s an app for the Luxembourg Online Dictionary!",
        "D'Bomi deet hire gëllene Bracelet nëmme sonndes un.":
            "Grandma wears her gold bracelet only on Sundays.",
        "Ech schreiwen deen Datum direkt a mäi Calepin.":
            "I’ll note that date straight into my notebook.",
        "Vill Leit wënschen sech eng Landwirtschaft mat manner Chimie.":
            "Many people want farming with fewer chemicals.",
        "Ufangs Dezember sti beim Pâtissier Dosende vu Kleesercher.":
            "At the beginning of December there are dozens of chocolate Santas at the pâtisserie.",
        "Dës Moossnam soll de Gemenge grouss Erspuernesser bréngen.":
            "This measure should bring substantial savings to the communes.",
        "D'Firma stécht an enger akuter ekonomescher Kris.":
            "The company is in the midst of an acute economic crisis.",
        "De Bauer kritt de Mëtteg seng Fruucht gedresch.":
            "The farmer will have his crops threshed at noon.",
        "Zu Déifferdeng gouf d'Minett mam Funiculaire op d'Schmelz bruecht.":
            "In Differdange, iron ore was brought to the steelworks by cableway.",
        "Den Hürdelaf ass eng Disziplin an der Liichtathleetik.":
            "Hurdling is an athletics discipline.",
        "D'Noperen hunn eis eng Fläsch Wäin als Kaddo matbruecht.":
            "The neighbours brought us a bottle of wine as a present.",
        "De Knéi vum Siphon muss ersat ginn.":
            "The bend in the siphon needs replacing.",
        "D'Frell fänks de am beschte mat der Méck.":
            "Trout are best caught using a fly.",
        "Fir eis Chrëschtdekoratioun ware mer Mëspel sichen.":
            "We went out to look for mistletoe for our Christmas decorations.",
        "D'Restauranten um Mëttelmier bidden dacks gebroden Tranchë Schwäertfësch un.":
            "Restaurants on the Mediterranean often serve fried slices of swordfish.",
        "Ech hat nach ëmmer e Faibel fir schnell Autoen.":
            "I’ve always had a soft spot for fast cars.",
        "Duerch dës Moossnam wäerte mer vill Sue spueren.":
            "This move will help us save a lot of money.",
        "Am Fréijoer héiers de d'Mouke beim Weier tonken.":
            "In spring, you can hear the toads croaking by the pond.",
    },
}

# Bornes de rang LOD (celui du vivier), les mêmes que Kräizwuert et Wuertmix.
RANG_COMMUN = 3000
RANG_MAX = 9000
# Une phrase « facile » ne porte aucun mot au-delà de ce rang. 3 000 jusqu'à la
# 77.0.0 ; les phrases traduites sont moins nombreuses, et leur sens s'affiche.
RANG_PHRASE_FACILE = 5000
# Et pas plus de mots : une longue phrase se lit moins vite qu'elle ne se comprend.
MOTS_FACILE_MAX = 12
# Au-delà, la phrase rend la question difficile quel que soit le mot manquant.
RANG_PHRASE_NORMALE = 9000

DIFFICULTE_FACILE, DIFFICULTE_NORMALE, DIFFICULTE_DIFFICILE = 1, 2, 3

# Écart de longueur toléré entre un leurre et la réponse : trop large, la
# longueur trahit.
ECART_LONGUEUR = 3

# Voisinage de rang dans lequel on pioche les leurres, parmi les mots de même
# nature (et de même genre pour un nom).
FENETRE_RANG = 150

# Combien de questions au plus partagent la même réponse.
MAX_PAR_REPONSE = 3

# Les langues de la traduction montrée. Le corpus du ZLS n'a pas de portugais :
# l'application montre alors le français.
LANGUES = ("fr", "de", "en")

# Dans ces thèmes, un sens voisin est une faute (le corpus rend une fois
# « Päischtméindeg » par « lundi de Pâques ») : la traduction doit porter le
# sens exact du mot, même quand il est la vedette de l'article.
THEMES_EXACTS = {"jours", "mois", "calendrier", "fetes", "nombres", "couleurs"}

# Les listes de thèmes que lit le chemin des niveaux, et combien de questions
# chaque thème reçoit au moins à chaque difficulté (le chemin en demande 6).
LISTES_DE_THEMES = ("luxemburgish_essentiels.json", "luxemburgish_niveau_a1.json",
                    "luxemburgish_niveau_a2.json")
MIN_PAR_THEME = 8

# Cible de livraison : plus de quarante parties de 10 questions sans revoir la
# même phrase.
CIBLE_TOTAL = 1600
REPARTITION = {
    DIFFICULTE_FACILE: 0.35,
    DIFFICULTE_NORMALE: 0.40,
    DIFFICULTE_DIFFICILE: 0.25,
}

# Devant ces initiales, l'n final reste (Äifeler Regel) ; ailleurs il tombe.
GARDENT_LE_N = set("aäâeéëêiîoôuûüyndtzh")

_MOT = re.compile(r"[^\W\d_]+")
_MOTS_GLOSE = re.compile(r"[^\W\d_]{4,}")
# Les mots vides d'une glose française : deux traductions qui ne partagent
# que « faire » ou « avec » ne sont pas synonymes.
VIDES_FR = {"faire", "avec", "dans", "pour", "être", "avoir", "sans", "sous",
            "quelque", "chose", "quelqu", "personne", "très", "plus", "être"}


def charger_vivier():
    """Les mots du jeu, leur rang et le rang de toutes les formes connues."""
    vivier = json.loads(CHEMIN_VIVIER.read_text(encoding="utf-8"))
    rangs = dict(vivier["rangs"])
    mots = {}
    for forme, nature, niveau, _ in vivier["mots"]:
        mots[forme] = {"nature": nature, "niveau": niveau,
                       "rang": rangs.get(forme, 10 ** 6)}
    return mots, rangs


def charger_gloses():
    """Les mots porteurs de la glose française de chaque forme."""
    table = json.loads(CHEMIN_TRADUCTIONS.read_text(encoding="utf-8"))["translations"]
    return {
        forme: {m.lower() for m in _MOTS_GLOSE.findall(glose)} - VIDES_FR
        for forme, glose in table.items()
    }


def charger_acceptions():
    """La glose française brute de chaque forme, pour la chercher dans une traduction."""
    return json.loads(CHEMIN_TRADUCTIONS.read_text(encoding="utf-8"))["translations"]


def charger_phrases_traduites(hors_ligne):
    """Les traductions du ZLS par phrase luxembourgeoise, les trois langues ou rien."""
    table = {}
    for segment in zls_source.segments(hors_ligne):
        traductions = {l: (segment.get(l) or "").strip() for l in LANGUES}
        if segment.get("lb") and all(traductions.values()):
            table.setdefault(cle_de_comparaison(segment["lb"]), traductions)
    return table


def _jetons(texte):
    """Les mots de [texte] pliés, casse et accents ignorés."""
    plat = unicodedata.normalize("NFD", texte.lower().replace("œ", "oe").replace("æ", "ae"))
    return _MOT.findall("".join(c for c in plat if not unicodedata.combining(c)))


def sens_dans_la_traduction(glose, traduction):
    """Vrai si une seule acception de [glose] se lit entière dans [traduction].

    Même règle que `TranslationDictionary.placesDeLaGlose`, qui pose le gras à
    l'écran : pluriel accepté, et deux acceptions trouvées valent un doute.
    """
    def meme(a, b):
        return a == b or (len(b) >= 4 and a == b + "s") or (len(a) >= 4 and b == a + "s")

    phrase, trouvees = _jetons(traduction), 0
    for acception in glose.split(","):
        cible = _jetons(re.sub(r"\([^)]*\)", " ", acception))
        if cible and any(all(meme(phrase[i + j], c) for j, c in enumerate(cible))
                         for i in range(len(phrase) - len(cible) + 1)):
            trouvees += 1
    return trouvees == 1


def lire_lod(xml, mots, traduites):
    """Les articles du vivier : genre, synonymes, règle de l'n et exemples traduits.

    Un exemple est rendu avec sa vedette, puis une fois par autre mot du vivier
    qu'il porte ; `vedette` dit lequel des deux cas c'est.
    """
    genres, synonymes, avec_regle_n = {}, defaultdict(set), set()
    exemples, phrases, douteuses = [], {}, set()
    for _, entree in ET.iterparse(io.BytesIO(xml), events=("end",)):
        if entree.tag != "entry":
            continue
        for sens in entree.iter("meaning"):
            locution = sens.find("secondaryHeadword") is not None
            for ex in sens.iter("example"):
                texte = ex.find("text")
                if texte is None:
                    continue
                phrase, _ = _recoller(texte)
                cle = cle_de_comparaison(phrase)
                if cle not in traduites:
                    continue
                marques = {(a.text or "").strip() for a in ex.iter("attribute")}
                if locution or marques & MARQUES_ECARTEES:
                    douteuses.add(cle)
                else:
                    phrases.setdefault(cle, phrase)
        lemme_el = entree.find("lemma")
        lemme = (lemme_el.text or "").strip() if lemme_el is not None else ""
        nature = entree.find("microStructure/partOfSpeech")
        # Un même lemme peut avoir deux articles : « Wecker », le réveil, et
        # Wecker, la localité. Seul celui de la nature du vivier compte.
        if lemme in mots and nature is not None and \
                NATURES_LOD.get((nature.text or "").strip()) == mots[lemme]["nature"]:
            if lemme_el.get("nRuleForm"):
                avec_regle_n.add(lemme)
            if nature is not None and nature.get("gen"):
                genres.setdefault(lemme, nature.get("gen"))
            for s in entree.iter("synonym"):
                if (s.text or "").strip():
                    synonymes[lemme].add(s.text.strip())
            # Une locution (« näischt an der Bier hunn ») a son propre sens,
            # marqué d'un `secondaryHeadword` : elle se sait ou ne se sait
            # pas, la phrase n'aide pas à la deviner.
            exemples_libres = [ex for sens in entree.iter("meaning")
                               if sens.find("secondaryHeadword") is None
                               for ex in sens.iter("example")]
            for ex in exemples_libres:
                texte = ex.find("text")
                if texte is None:
                    continue
                marques = {(a.text or "").strip() for a in ex.iter("attribute")}
                if marques & MARQUES_ECARTEES:
                    continue
                phrase, vedettes = _recoller(texte)
                if cle_de_comparaison(phrase) in traduites:
                    exemples.append((lemme, phrase, vedettes, True))
        entree.clear()
    # Une phrase figurée ou grossière dans un article l'est dans tous.
    exemples = [e for e in exemples if cle_de_comparaison(e[1]) not in douteuses]
    deja = {(lemme, cle_de_comparaison(phrase)) for lemme, phrase, _, _ in exemples}
    for cle, phrase in phrases.items():
        if cle in douteuses:
            continue
        places = defaultdict(list)
        for m in _MOT.finditer(phrase):
            places[m.group()].append((m.start(), m.end()))
        for mot, ou in places.items():
            if mot in mots and mots[mot]["nature"] in {"n", "v"} and (mot, cle) not in deja:
                exemples.append((mot, phrase, ou, False))
    return genres, synonymes, avec_regle_n, exemples


def afficher(phrase):
    """La phrase telle que le jeu la montre : majuscule et point final."""
    # L'espace d'avant « ! » et « ? » ne doit pas laisser le signe seul à la ligne.
    phrase = re.sub(r"[ \u202f\u00a0]+([!?:;»])", "\u00a0\\1", phrase.strip())
    phrase = phrase[0].upper() + phrase[1:]
    if phrase[-1] not in ".!?…":
        phrase += "."
    return phrase


def difficulte(info, rang_phrase, nb_mots):
    elementaire = info["niveau"] <= 1
    if elementaire and rang_phrase < RANG_PHRASE_FACILE and nb_mots <= MOTS_FACILE_MAX:
        return DIFFICULTE_FACILE
    if (elementaire or info["rang"] < RANG_COMMUN) and rang_phrase < RANG_PHRASE_NORMALE:
        return DIFFICULTE_NORMALE
    return DIFFICULTE_DIFFICILE


def construire_questions(exemples, mots, rangs, genres, ecartes, traduites, acceptions, exacts):
    """Une question candidate par exemple éligible, sans leurres encore."""
    print("\n✂️  DÉCOUPAGE DES PHRASES À TROUS")
    print("-" * 45)
    questions, rejets = [], Counter()
    ecartees = {cle_de_comparaison(p) for p in PHRASES_ECARTEES}
    corrigees = {}
    for langue, table in TRADUCTIONS_CORRIGEES.items():
        for p, t in table.items():
            corrigees.setdefault(cle_de_comparaison(p), {})[langue] = t
    for lemme, phrase, vedettes, vedette in exemples:
        info = mots[lemme]
        if info["nature"] not in NATURES or len(lemme) < LONGUEUR_MIN[info["nature"]] \
                or lemme in VERBES_OUTILS:
            rejets["nature ou longueur du mot"] += 1
            continue
        if info["niveau"] > 1 and info["rang"] >= RANG_MAX:
            rejets["mot trop rare"] += 1
            continue
        if info["nature"] == "n" and lemme not in genres:
            rejets["nom sans genre"] += 1
            continue
        if len(vedettes) != 1:
            rejets["mot en plusieurs morceaux ou absent"] += 1
            continue
        debut, fin = vedettes[0]
        if phrase[debut:fin] != lemme:
            rejets["forme fléchie"] += 1
            continue
        if debut == 0:
            # La majuscule de début de phrase dirait la nature du mot.
            rejets["mot en tête de phrase"] += 1
            continue
        if not phrase[:1].isalpha() or ".." in phrase or "…" in phrase:
            # « … an ech, seet de Bouf » : un fragment, pas une phrase.
            rejets["phrase tronquée"] += 1
            continue
        if any(c in CARACTERES_INTERDITS for c in phrase):
            rejets["chiffres ou incises"] += 1
            continue
        cle = cle_de_comparaison(phrase)
        if cle in ecartees:
            rejets["phrase écartée à la main"] += 1
            continue
        traductions = {**traduites[cle], **corrigees.get(cle, {})}
        clair = sens_dans_la_traduction(acceptions.get(lemme, ""), traductions["fr"])
        if (not vedette or lemme.lower() in exacts) and not clair:
            rejets["sens absent de la traduction"] += 1
            continue
        tokens = _MOT.findall(phrase)
        # « d' » et « s » élidés ne comptent pas pour un mot.
        if not (MOTS_MIN <= sum(len(t) >= 2 for t in tokens) <= MOTS_MAX):
            rejets["longueur de phrase"] += 1
            continue
        if any(plier(t) in ecartes for t in tokens):
            rejets["mot écarté dans la phrase"] += 1
            continue
        autres = _MOT.findall(phrase[:debut] + " " + phrase[fin:])
        # Le rang d'une forme inconnue du vivier (« huet », « eiser ») est
        # celui de sa forme en minuscule, sinon celui d'un mot courant : les
        # formes fléchies absentes sont surtout des mots-outils.
        rang_phrase = max(
            (rangs.get(t, rangs.get(t.lower(), rangs.get(t.capitalize(), 0))) for t in autres),
            default=0)
        apres = phrase[fin:].lstrip()
        questions.append({
            "lemme": lemme,
            "vedette": vedette,
            "clair": clair,
            "traductions": traductions,
            "phrase": phrase,
            "debut": debut,
            "fin": fin,
            "mots_phrase": {t.lower() for t in tokens},
            "initiale_suivante": apres[:1].lower() if apres[:1].isalpha() else "",
            "l": difficulte(info, rang_phrase, sum(len(t) >= 2 for t in tokens)),
        })
    print(f"   ✅ {len(questions)} questions candidates")
    for motif, nombre in rejets.most_common():
        print(f"   ↩️  {nombre:>6} exemples écartés — {motif}")
    return questions


def indexer_leurres(mots, genres):
    """Par (nature, genre), les mots du vivier triés par rang."""
    groupes = defaultdict(list)
    for forme, info in mots.items():
        if info["nature"] not in NATURES or not forme.isalpha():
            continue
        if len(forme) < LONGUEUR_MIN[info["nature"]] or forme in VERBES_OUTILS:
            continue
        if info["niveau"] > 1 and info["rang"] >= RANG_MAX:
            continue
        genre = genres.get(forme) if info["nature"] == "n" else ""
        if info["nature"] == "n" and not genre:
            continue
        groupes[(info["nature"], genre)].append(forme)
    for liste in groupes.values():
        liste.sort(key=lambda f: (mots[f]["rang"], f))
    return {cle: (liste, {f: i for i, f in enumerate(liste)}) for cle, liste in groupes.items()}


def choisir_leurres(q, mots, genres, synonymes, avec_regle_n, gloses, index, rng):
    reponse = q["lemme"]
    info = mots[reponse]
    cle = (info["nature"], genres.get(reponse) if info["nature"] == "n" else "")
    liste, position = index.get(cle, ([], {}))
    if reponse not in position:
        return None
    i = position[reponse]
    voisins = liste[max(0, i - FENETRE_RANG):i + FENETRE_RANG + 1]
    rng.shuffle(voisins)
    n_tombe = q["initiale_suivante"] and q["initiale_suivante"] not in GARDENT_LE_N
    glose = gloses.get(reponse, set())
    leurres = []
    for mot in voisins:
        if mot == reponse or mot.lower() in q["mots_phrase"]:
            continue
        if abs(len(mot) - len(reponse)) > ECART_LONGUEUR:
            continue
        court = min(len(mot), len(reponse), 4)
        if mot[:court].lower() == reponse[:court].lower():
            continue
        if mot in synonymes[reponse] or reponse in synonymes[mot]:
            continue
        if glose & gloses.get(mot, set()):
            continue
        if n_tombe and mot in avec_regle_n:
            continue
        if any(mot[:4].lower() == l[:4].lower() for l in leurres):
            continue
        leurres.append(mot)
        if len(leurres) == NB_PROPOSITIONS - 1:
            return leurres
    return None


def themes_du_chemin():
    """Par thème (sans son numéro de page), ses mots en minuscules.

    Les niveaux à thème du chemin (`ThemesDuChemin.kt`) demandent dans une
    manche des phrases de leur difficulté dont la réponse est un mot du thème.
    """
    themes = defaultdict(set)
    for nom in LISTES_DE_THEMES:
        for theme in json.loads((RACINE_ASSETS / nom).read_text(encoding="utf-8"))["themes"]:
            themes[re.sub(r"_\d+$", "", theme["id"])] |= {m.lower() for m in theme["mots"]}
    return themes


def selectionner(questions, rng):
    """Difficultés réparties, trois questions au plus par réponse.

    Une première passe sert les thèmes du chemin : chaque thème reçoit d'abord
    jusqu'à MIN_PAR_THEME questions à chaque difficulté, puis le tirage
    général complète les quotas.
    """
    print("\n⚖️  SÉLECTION DE LA LIVRAISON")
    print("-" * 45)
    rng.shuffle(questions)
    # Les faciles d'abord, qui sont les plus rares ; puis les phrases dont la
    # traduction porte le sens du mot (l'écran l'y souligne) ; puis les
    # vedettes, pour qui le LOD a écrit la phrase.
    questions.sort(key=lambda q: (q["l"], not q["clair"], not q["vedette"]))
    quotas = {n: round(CIBLE_TOTAL * p) for n, p in REPARTITION.items()}
    par_reponse, comptes, phrases, retenues = Counter(), Counter(), set(), []

    def tenter(q, avec_quota=True):
        if avec_quota and comptes[q["l"]] >= quotas[q["l"]]:
            return False
        if len(retenues) >= CIBLE_TOTAL or par_reponse[q["a"]] >= MAX_PAR_REPONSE:
            return False
        # Une phrase ne sert qu'une fois, quel que soit le mot qu'elle cache.
        if q["cle"] in phrases:
            return False
        par_reponse[q["a"]] += 1
        phrases.add(q["cle"])
        comptes[q["l"]] += 1
        retenues.append(q)
        return True

    for mots_du_theme in themes_du_chemin().values():
        for niveau in quotas:
            pris = 0
            for q in questions:
                if pris >= MIN_PAR_THEME:
                    break
                if q["l"] == niveau and q["a"].lower() in mots_du_theme and tenter(q, avec_quota=False):
                    pris += 1
    restantes = [q for q in questions if not tenter(q)]
    for q in restantes:
        tenter(q, avec_quota=False)
    retenues.sort(key=lambda q: (q["l"], q["a"], q["s"]))
    libelles = {1: "facile", 2: "normal", 3: "difficile"}
    for n in sorted(quotas):
        print(f"   📗 {libelles[n]:<9} {comptes[n]:>5} / {quotas[n]}")
    print(f"   🔗 sens lisible dans la traduction : {sum(q['clair'] for q in retenues)} / {len(retenues)}")
    return retenues


def valider(questions, mots):
    print("\n🔎 VALIDATION")
    print("-" * 45)
    erreurs = []
    for i, q in enumerate(questions):
        if q["s"].count(MARQUEUR) != 1:
            erreurs.append(f"#{i} : {MARQUEUR} absent ou répété")
        if len(set(q["d"]) | {q["a"]}) != NB_PROPOSITIONS:
            erreurs.append(f"#{i} : propositions en doublon")
        if any(not q["t"].get(l) for l in LANGUES):
            erreurs.append(f"#{i} : traduction manquante")
        for mot in [q["a"]] + q["d"]:
            if mot not in mots:
                erreurs.append(f"#{i} : « {mot} » hors du vivier")
    if erreurs:
        for e in erreurs[:20]:
            print(f"   ❌ {e}")
        return False
    print(f"   ✅ {len(questions)} questions valides")
    return True


def sauvegarder(questions):
    if CHEMIN_CLOZE.exists():
        DOSSIER_BACKUPS.mkdir(exist_ok=True)
        horodatage = datetime.now().strftime("%Y%m%d_%H%M%S")
        (DOSSIER_BACKUPS / f"luxemburgish_cloze_{horodatage}.json").write_bytes(CHEMIN_CLOZE.read_bytes())
    charge = {
        "version": 3,
        "generated": datetime.now().strftime("%Y-%m-%d"),
        # Recopiée dans l'actif pour que l'attribution voyage avec les phrases.
        "sources": ATTRIBUTION + [zls_source.ATTRIBUTION],
        "items": [{c: q[c] for c in ("s", "a", "d", "l", "src", "t")} for q in questions],
    }
    texte = json.dumps(charge, ensure_ascii=False, separators=(",", ":"))
    # Une question par ligne : un diff se lit.
    texte = texte.replace("},{", "},\n{")
    CHEMIN_CLOZE.write_text(texte + "\n", encoding="utf-8")
    print(f"   ✅ {CHEMIN_CLOZE.name} — {len(questions)} questions, "
          f"{CHEMIN_CLOZE.stat().st_size / 1024:.0f} Ko")


def main():
    strict = "--strict" in sys.argv
    print("🇱🇺 WUERTLÜCK — PHRASES À TROUS DU LOD 🇱🇺")
    print("=" * 70)
    rng = random.Random(GRAINE)

    mots, rangs = charger_vivier()
    gloses = charger_gloses()
    ecartes = mots_ecartes()
    xml = telecharger_source("art", hors_ligne="--hors-ligne" in sys.argv)
    if xml is None:
        print("❌ LOD introuvable")
        return 1
    traduites = charger_phrases_traduites("--hors-ligne" in sys.argv)
    print(f"   🌍 {len(traduites)} phrases traduites par le ZLS")
    genres, synonymes, avec_regle_n, exemples = lire_lod(xml, mots, traduites)
    print(f"   📖 {len(exemples)} mots à cacher dans des exemples traduits")

    exacts = set().union(*(m for t, m in themes_du_chemin().items() if t in THEMES_EXACTS))
    candidates = construire_questions(
        exemples, mots, rangs, genres, ecartes, traduites, charger_acceptions(), exacts)
    index = indexer_leurres(mots, genres)
    questions, sans_leurres = [], 0
    for q in candidates:
        leurres = choisir_leurres(q, mots, genres, synonymes, avec_regle_n, gloses, index, rng)
        if leurres is None:
            sans_leurres += 1
            continue
        phrase = q["phrase"]
        questions.append({
            "s": afficher(phrase[:q["debut"]] + MARQUEUR + phrase[q["fin"]:]),
            "a": q["lemme"],
            "d": leurres,
            "l": q["l"],
            "src": SOURCE,
            "t": {l: afficher(q["traductions"][l]) for l in LANGUES},
            "cle": cle_de_comparaison(phrase),
            "vedette": q["vedette"],
            "clair": q["clair"],
        })
    print(f"   ↩️  {sans_leurres:>6} questions sans trois leurres sûrs")

    livraison = selectionner(questions, rng)
    if not valider(livraison, mots):
        print("\n❌ Validation échouée, rien n'est écrit.")
        return 1
    if strict and len(livraison) < CIBLE_TOTAL * 0.9:
        print(f"\n❌ Mode strict : {len(livraison)} questions seulement, attendu ~{CIBLE_TOTAL}.")
        return 1
    sauvegarder(livraison)
    # Le 🔊 du jeu : l'enregistrement du LOD de chaque phrase.
    if sonoriser_cloze("--hors-ligne" in sys.argv) and strict:
        return 1
    print("\n🎉 TERMINÉ")
    return 0


if __name__ == "__main__":
    sys.exit(main())
