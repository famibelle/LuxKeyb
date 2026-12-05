#!/usr/bin/env python3
"""Newsletter de décembre 2026 : les pages web et les e-mails, en quatre langues.

    python3 .claude/skills/newsletter-substack/newsletter_2026_12.py

Écrit docs/newsletter/2026-12{,-en,-de,-pt}.html et 2026-12{,-en,-de,-pt}-mail.html.
Le français est la référence ; les autres langues sont écrites par Claude, non
relues par un locuteur natif. Le style des pages vient de 2026-12.html tel que
publié, le squelette des e-mails (boutons Brevo et Gmail, script de copie) de
ceux de novembre.
"""
import html
import json
import re
from pathlib import Path

D = Path(__file__).resolve().parents[3] / 'docs' / 'newsletter'
SITE = 'https://famibelle.github.io/LuxKeyb/'
LANGS = ['fr', 'en', 'de', 'pt']
SONDAGE = 'https://famibelle.github.io/LuxKeyb/sondage-cartes{sx}.html?envie={e}&amp;source=newsletter-2026-12'
PLAY = 'https://play.google.com/store/apps/details?id=com.potomitan.luxkeyboard'
LB_PHRASE = 'ech si vun enger <strong>Bei</strong> gepickt ginn'
LB_ENFANTS = ('wat méchs du do?', 'iess dach net ëmmer dat selwecht, probéier emol eppes Neies!')
GUILLEMETS = {'fr': ('«&nbsp;', '&nbsp;»'), 'en': ('“', '”'), 'de': ('„', '“'), 'pt': ('«', '»')}

T = {
 'fr': dict(
  sx='', locale='fr_FR', nav='Langue', hl='', mois='Décembre 2026', mois_mail='décembre 2026',
  titre_page='De Lëtzebuerger Clavier, décembre 2026',
  desc="Le clavier propose les mots qu'on dit vraiment, change de nom et d'icône, le Wierderbuch vous aide à apprendre, et les cartes en papier prennent forme : les nouveautés de décembre.",
  titre='Un clavier qui parle comme vous', h1a='Un clavier qui parle ', h1b='comme vous',
  og_alt="Le clavier qui propose « hues » après « du », la touche « Ë » de la nouvelle icône, et les quatre boîtes de cartes.",
  chapo="Ce mois-ci, le clavier a appris le luxembourgeois de tous les jours, il change de nom et d'icône, le Wierderbuch vous aide mieux à apprendre, et les cartes en papier prennent forme.",
  s1_v='Suggestions', s1_h="Il propose les mots qu'on dit vraiment",
  s1_p1="Le clavier a appris des 45&nbsp;000 phrases d'exemple du dictionnaire officiel, écrites par le Zenter fir d'Lëtzebuerger Sprooch. Après «&nbsp;du&nbsp;», il vous propose maintenant «&nbsp;hues&nbsp;» ou «&nbsp;muss&nbsp;» au lieu de mots français. Après «&nbsp;kanns du&nbsp;» ou «&nbsp;weess du&nbsp;», il a enfin quelque chose à proposer.",
  s1_alt="Le champ d'essai de l'aide, avec le clavier en dessous. 1. On tape « Du » puis une espace : la barre au-dessus des lettres propose « hues », « muss » et « jour ». 2. On touche « hues » : le texte devient « Du hues », et la barre propose déjà la suite, « eng » et « dech ».",
  s1_cap="Après «&nbsp;du&nbsp;», le clavier propose «&nbsp;hues&nbsp;» ou «&nbsp;muss&nbsp;».",
  s1_p2="Et il connaît 1&nbsp;300 mots de plus : les jeux et les cartes du carnet en profitent aussi.",
  s2_v='Nouveau nom', s2_h='Cherchez la touche «&nbsp;Ë&nbsp;»',
  s2_p="L'appli s'appelle désormais <strong>De Lëtzebuerger Clavier</strong>, et son icône est la touche «&nbsp;Ë&nbsp;», la lettre qui fait le luxembourgeois. Elle s'habille en clair ou en sombre selon votre téléphone. Rien d'autre ne change : vos mots, vos cartes et vos réglages restent tels quels.",
  s2_alt="Deux vignettes côte à côte. 1. Sur un fond clair, l'icône de l'application : un carré bleu ciel aux angles arrondis, et au centre une touche de clavier blanche en relief portant un E majuscule noir surmonté de deux points rouges, le Ë. 2. Sur un fond sombre, la même icône : le carré devient gris anthracite et la touche gris ardoise, la lettre reste blanche et les deux points restent rouges.",
  s2_cap='La nouvelle icône, en clair et en sombre.',
  s3_v='Wierderbuch', s3_h='Le dictionnaire vous aide à apprendre',
  s3_p1="Chaque mot porte maintenant sa nature. Tapez «&nbsp;Haus&nbsp;» : vous voyez tout de suite que c'est un nom neutre, et que «&nbsp;hausen&nbsp;» est un verbe.",
  s3_p2="Dans les phrases d'exemple, le mot ressort en gras, et sa traduction aussi. Les deux phrases se répondent d'un coup d'œil :",
  s3_tr="j'ai été piqué par une <strong>abeille</strong>",
  s3_alt="La fiche du mot « Haus » dans le dictionnaire de l'application : le mot en gros, l'étiquette « Nom neutre », le sens « maison », puis la phrase d'exemple « mir hunn nach vill Aarbecht ronderëm eist neit Haus » avec sa traduction en gris dessous, « il reste beaucoup de travaux à faire autour de notre maison », et une seconde phrase d'exemple. Un surligneur jaune éclaire d'abord le mot « Haus » dans la phrase luxembourgeoise, puis le mot « maison » dans la traduction.",
  s3_cap='Le mot et sa traduction ressortent ensemble.',
  ev_alt=["Le dos des cartes : bleu nuit gravé, cadre doré, et au centre la touche Ë entourée du nom Wuertduell", "Carte « Hond » (chien)", "Carte « spillen » (jouer)", "Carte très rare « Kanéngchen » (lapin), au cadre d'or"],
  ev_leg="Chaque mot gagné en jouant devient une carte, avec son sens, une phrase du dictionnaire officiel et un paysage du pays.",
  s4_v='Le carnet', s4_h='Une série A2, et des cartes qui se devinent de dos',
  s4_li=["<strong>Une série «&nbsp;Niveau A2&nbsp;»</strong> : les mots du deuxième niveau ont leur collection, rangés par thème. La série «&nbsp;Niveau A1&nbsp;» gagne quinze mots au passage.",
         "<strong>Le dos dit la valeur de la carte</strong> : étain pour une carte commune, argent pour une rare, or et halo lumineux pour une très rare. Vous savez ce que vous allez retourner avant de l'avoir retourné."],
  s5_v='Les cartes en papier', s5_h='Le jeu de cartes prend forme',
  s5_p1="En novembre, nous vous avons demandé si vos cartes devaient aussi prendre vie en version papier. Merci si vous avez répondu ! Pendant que nous lisons vos réponses, le projet avance :",
  s5_li=["Les 208 cartes des quatre boîtes sont prêtes pour l'imprimeur, avec la touche «&nbsp;Ë&nbsp;» au dos, comme l'icône de l'appli.",
         "Le mot ressort en gras dans sa phrase d'exemple, en luxembourgeois comme en français.",
         "Des phrases pensées pour les enfants, toujours tirées du dictionnaire officiel : {a} pour «&nbsp;maachen&nbsp;», ou {b} pour «&nbsp;probéieren&nbsp;».",
         "Le sens de chaque mot est repris du site du dictionnaire officiel, lod.lu."],
  s5_alt="Les quatre boîtes du Wuertduell, bleu nuit et or, avec la touche Ë en haut à gauche : boîte de départ, extension, Niveau A1 et Niveau A2.",
  s5_cap="Les quatre boîtes, telles qu'elles partiraient chez l'imprimeur.",
  s5_p2="Rien n'est encore décidé pour la date ni pour le prix : nous vous tiendrons au courant ici.",
  question='Pas encore répondu ? Ce jeu vous donnerait-il envie ?',
  rep=["Oui, j'aimerais l'avoir", 'Peut-être', 'Pas pour moi'],
  note='Un clic suffit. Les autres questions, dont celle sur le prix, sont facultatives.',
  s6_v='Agenda', s6_h='On se voit à la Fierkelsmaart',
  s6_p="Le dimanche 4 avril 2027, De Lëtzebuerger Clavier aura son stand à la Fierkelsmaart. Venez essayer le clavier et nous dire quels mots manquent encore. Le lieu et les horaires suivront dans une prochaine lettre.",
  y_h='Et pour le plaisir des yeux',
  y_p1="Les paysages des cartes sont maintenant en papier découpé, redessinés d'après photos : le pont Rouge, le château de Vianden au-dessus de la brume, la grande roue de la Schueberfouer… et dix-sept nouveaux lieux. Sur la carte ouverte, la brume glisse, la grande roue tourne, l'eau coule des chutes.",
  y_p2="Et sur les cartes gagnées en hiver, secouez le téléphone : la neige tombe des toits en paquets, puis se reforme doucement sous les flocons.",
  slogan="Vous le parlez. Maintenant, vous l'écrivez.", play='Mettre à jour sur Google Play',
  pied1='De Lëtzebuerger Clavier, gratuit sur Android, pour les 16 ans et plus. Version 42.1.1.',
  pied2="Une idée, un mot qui manque ? <a href=\"https://famibelle.github.io/LuxKeyb/feedbacks_form.html\"{s}>Écrivez-nous</a>. Essayez le clavier sans l'installer avec le <a href=\"https://famibelle.github.io/LuxKeyb/simulateur.html\"{s}>simulateur</a>.",
  toutes='Toutes les newsletters', en_ligne='Lire cette lettre en ligne',
 ),
 'en': dict(
  sx='-en', locale='en_GB', nav='Language', hl='&amp;hl=en', mois='December 2026', mois_mail='December 2026',
  titre_page='De Lëtzebuerger Clavier, December 2026',
  desc="The keyboard suggests the words people really say, gets a new name and icon, the Wierderbuch helps you learn, and the paper cards are taking shape: what's new in December.",
  titre='A keyboard that speaks like you', h1a='A keyboard that speaks ', h1b='like you',
  og_alt="The keyboard suggesting “hues” after “du”, the “Ë” key of the new icon, and the four card boxes.",
  chapo="This month, the keyboard has learned everyday Luxembourgish, it has a new name and icon, the Wierderbuch helps you learn better, and the paper cards are taking shape.",
  s1_v='Suggestions', s1_h='It suggests the words people really say',
  s1_p1="The keyboard has learned from the 45,000 example sentences of the official dictionary, written by the Zenter fir d'Lëtzebuerger Sprooch. After “du”, it now suggests “hues” or “muss” instead of French words. After “kanns du” or “weess du”, it finally has something to suggest.",
  s1_alt="The practice field of the help, with the keyboard below. 1. “Du” is typed followed by a space: the bar above the letters suggests “hues”, “muss” and “jour”. 2. Tapping “hues”: the text becomes “Du hues”, and the bar already suggests what comes next, “eng” and “dech”.",
  s1_cap="After “du”, the keyboard suggests “hues” or “muss”.",
  s1_p2="And it knows 1,300 more words: the games and the cards in your notebook benefit too.",
  s2_v='New name', s2_h='Look for the “Ë” key',
  s2_p="The app is now called <strong>De Lëtzebuerger Clavier</strong>, and its icon is the “Ë” key, the letter that makes Luxembourgish. It turns light or dark to match your phone. Nothing else changes: your words, your cards and your settings stay as they are.",
  s2_alt="Two thumbnails side by side. 1. On a light background, the app icon: a sky-blue square with rounded corners, and in the middle a raised white keyboard key bearing a black capital E topped with two red dots, the Ë. 2. On a dark background, the same icon: the square turns charcoal grey and the key slate grey, the letter stays white and the two dots stay red.",
  s2_cap='The new icon, light and dark.',
  s3_v='Wierderbuch', s3_h='The dictionary helps you learn',
  s3_p1="Every word now shows its part of speech. Type “Haus”: you see straight away that it is a neuter noun, and that “hausen” is a verb.",
  s3_p2="In the example sentences, the word stands out in bold, and so does its translation. The two sentences match at a glance:",
  s3_tr="I was stung by a <strong>bee</strong>",
  s3_alt="The entry for “Haus” in the app's dictionary: the word in large print, the label “Neuter noun”, the meaning “house”, then the example sentence “mir hunn nach vill Aarbecht ronderëm eist neit Haus” with its translation in grey below, and a second example sentence. A yellow highlighter first lights up “Haus” in the Luxembourgish sentence, then the matching word in the translation.",
  s3_cap='The word and its translation stand out together.',
  ev_alt=["The back of the cards: engraved midnight blue, a gold frame, and in the middle the Ë key surrounded by the name Wuertduell", "The “Hond” (dog) card", "The “spillen” (to play) card", "The very rare “Kanéngchen” (rabbit) card, with a gold frame"],
  ev_leg="Every word you win by playing becomes a card, with its meaning, a sentence from the official dictionary and a landscape of the country.",
  s4_v='The notebook', s4_h='A Level A2 series, and cards you can guess from the back',
  s4_li=["<strong>A “Level A2” series</strong>: the words of the second level have their own collection, sorted by theme. The “Level A1” series gains fifteen words along the way.",
         "<strong>The back tells you what the card is worth</strong>: pewter for a common card, silver for a rare one, gold and a glowing halo for a very rare one. You know what you are about to turn over before you turn it."],
  s5_v='The paper cards', s5_h='The card game is taking shape',
  s5_p1="In November, we asked whether your cards should come to life on paper too. Thank you if you answered! While we read your answers, the project is moving forward:",
  s5_li=["The 208 cards of the four boxes are ready for the printer, with the “Ë” key on the back, like the app's icon.",
         "The word stands out in bold in its example sentence, in Luxembourgish and in French.",
         "Sentences chosen with children in mind, still taken from the official dictionary: {a} for “maachen”, or {b} for “probéieren”.",
         "The meaning of each word is taken from the official dictionary's website, lod.lu."],
  s5_alt="The four Wuertduell boxes, midnight blue and gold, with the Ë key at the top left: starter box, expansion, Level A1 and Level A2.",
  s5_cap='The four boxes, as they would go to the printer.',
  s5_p2="Nothing has been decided yet about the date or the price: we will keep you posted here.",
  question='Not answered yet? Would this game appeal to you?',
  rep=["Yes, I'd like it", 'Maybe', 'Not for me'],
  note='One click is enough. The other questions, including the one on price, are optional.',
  s6_v='Diary', s6_h='See you at the Fierkelsmaart',
  s6_p="On Sunday 4 April 2027, De Lëtzebuerger Clavier will have its stand at the Fierkelsmaart. Come and try the keyboard and tell us which words are still missing. The place and opening times will follow in a coming letter.",
  y_h='And a treat for the eyes',
  y_p1="The landscapes on the cards are now in cut paper, redrawn from photos: the Red Bridge, Vianden castle above the mist, the big wheel of the Schueberfouer… and seventeen new places. On an open card, the mist drifts, the big wheel turns and water flows down the falls.",
  y_p2="And on cards won in winter, shake your phone: the snow falls from the roofs in clumps, then slowly builds up again under the flakes.",
  slogan='You speak it. Now you write it.', play='Update on Google Play',
  pied1='De Lëtzebuerger Clavier, free on Android, for ages 16 and up. Version 42.1.1.',
  pied2='An idea, a missing word? <a href="https://famibelle.github.io/LuxKeyb/feedbacks_form.html"{s}>Write to us</a>. Try the keyboard without installing it in the <a href="https://famibelle.github.io/LuxKeyb/simulateur.html"{s}>simulator</a>.',
  toutes='All newsletters', en_ligne='Read this letter online',
 ),
 'de': dict(
  sx='-de', locale='de_DE', nav='Sprache', hl='&amp;hl=de', mois='Dezember 2026', mois_mail='Dezember 2026',
  titre_page='De Lëtzebuerger Clavier, Dezember 2026',
  desc="Die Tastatur schlägt die Wörter vor, die man wirklich sagt, bekommt einen neuen Namen und ein neues Symbol, das Wierderbuch hilft beim Lernen, und die Papierkarten nehmen Gestalt an: die Neuheiten im Dezember.",
  titre='Eine Tastatur, die wie Sie spricht', h1a='Eine Tastatur, die ', h1b='wie Sie spricht',
  og_alt="Die Tastatur schlägt nach „du“ „hues“ vor, die Taste „Ë“ des neuen Symbols und die vier Kartenboxen.",
  chapo="Diesen Monat hat die Tastatur das Luxemburgisch des Alltags gelernt, sie hat einen neuen Namen und ein neues Symbol, das Wierderbuch hilft Ihnen besser beim Lernen, und die Papierkarten nehmen Gestalt an.",
  s1_v='Vorschläge', s1_h='Sie schlägt die Wörter vor, die man wirklich sagt',
  s1_p1="Die Tastatur hat aus den 45.000 Beispielsätzen des offiziellen Wörterbuchs gelernt, die das Zenter fir d'Lëtzebuerger Sprooch geschrieben hat. Nach „du“ schlägt sie jetzt „hues“ oder „muss“ vor statt französischer Wörter. Nach „kanns du“ oder „weess du“ hat sie endlich etwas vorzuschlagen.",
  s1_alt="Das Übungsfeld der Hilfe, darunter die Tastatur. 1. Man tippt „Du“ und ein Leerzeichen: Die Leiste über den Buchstaben schlägt „hues“, „muss“ und „jour“ vor. 2. Man tippt auf „hues“: Der Text lautet nun „Du hues“, und die Leiste schlägt schon die Fortsetzung vor, „eng“ und „dech“.",
  s1_cap="Nach „du“ schlägt die Tastatur „hues“ oder „muss“ vor.",
  s1_p2="Und sie kennt 1.300 Wörter mehr: Davon profitieren auch die Spiele und die Karten im Heft.",
  s2_v='Neuer Name', s2_h='Suchen Sie die Taste „Ë“',
  s2_p="Die App heißt jetzt <strong>De Lëtzebuerger Clavier</strong>, und ihr Symbol ist die Taste „Ë“, der Buchstabe, der das Luxemburgische ausmacht. Sie erscheint hell oder dunkel, je nach Ihrem Handy. Sonst ändert sich nichts: Ihre Wörter, Ihre Karten und Ihre Einstellungen bleiben, wie sie sind.",
  s2_alt="Zwei Vorschaubilder nebeneinander. 1. Auf hellem Grund das App-Symbol: ein himmelblaues Quadrat mit abgerundeten Ecken, in der Mitte eine erhabene weiße Taste mit einem schwarzen großen E und zwei roten Punkten darüber, das Ë. 2. Auf dunklem Grund dasselbe Symbol: Das Quadrat wird anthrazitgrau, die Taste schiefergrau, der Buchstabe bleibt weiß und die beiden Punkte rot.",
  s2_cap='Das neue Symbol, hell und dunkel.',
  s3_v='Wierderbuch', s3_h='Das Wörterbuch hilft beim Lernen',
  s3_p1="Jedes Wort zeigt jetzt seine Wortart. Tippen Sie „Haus“: Sie sehen sofort, dass es ein sächliches Substantiv ist und dass „hausen“ ein Verb ist.",
  s3_p2="In den Beispielsätzen ist das Wort fett gedruckt, und seine Übersetzung ebenfalls. Die beiden Sätze entsprechen sich auf einen Blick:",
  s3_tr="ich wurde von einer <strong>Biene</strong> gestochen",
  s3_alt="Der Eintrag „Haus“ im Wörterbuch der App: das Wort groß, das Etikett „Neutrum“, die Bedeutung, dann der Beispielsatz „mir hunn nach vill Aarbecht ronderëm eist neit Haus“ mit seiner Übersetzung grau darunter und ein zweiter Beispielsatz. Ein gelber Marker hebt zuerst „Haus“ im luxemburgischen Satz hervor, dann das entsprechende Wort in der Übersetzung.",
  s3_cap='Das Wort und seine Übersetzung stechen gemeinsam hervor.',
  ev_alt=["Die Rückseite der Karten: graviertes Nachtblau, ein goldener Rahmen und in der Mitte die Taste Ë, umgeben vom Namen Wuertduell", "Die Karte „Hond“ (Hund)", "Die Karte „spillen“ (spielen)", "Die sehr seltene Karte „Kanéngchen“ (Kaninchen) mit goldenem Rahmen"],
  ev_leg="Jedes Wort, das Sie beim Spielen gewinnen, wird zu einer Karte, mit seiner Bedeutung, einem Satz aus dem offiziellen Wörterbuch und einer Landschaft des Landes.",
  s4_v='Das Heft', s4_h='Eine Reihe A2 und Karten, die man von hinten errät',
  s4_li=["<strong>Eine Reihe „Niveau A2“</strong>: Die Wörter der zweiten Stufe haben ihre eigene Sammlung, nach Themen geordnet. Die Reihe „Niveau A1“ bekommt dabei fünfzehn Wörter dazu.",
         "<strong>Die Rückseite verrät den Wert der Karte</strong>: Zinn für eine häufige Karte, Silber für eine seltene, Gold und ein leuchtender Schein für eine sehr seltene. Sie wissen, was Sie umdrehen, bevor Sie es umgedreht haben."],
  s5_v='Die Papierkarten', s5_h='Das Kartenspiel nimmt Gestalt an',
  s5_p1="Im November haben wir Sie gefragt, ob Ihre Karten auch auf Papier lebendig werden sollen. Danke, wenn Sie geantwortet haben! Während wir Ihre Antworten lesen, geht das Projekt voran:",
  s5_li=["Die 208 Karten der vier Boxen sind bereit für die Druckerei, mit der Taste „Ë“ auf der Rückseite, wie das Symbol der App.",
         "Das Wort ist in seinem Beispielsatz fett gedruckt, auf Luxemburgisch wie auf Französisch.",
         "Sätze, die an Kinder denken, weiterhin aus dem offiziellen Wörterbuch: {a} für „maachen“ oder {b} für „probéieren“.",
         "Die Bedeutung jedes Wortes stammt von der Website des offiziellen Wörterbuchs, lod.lu."],
  s5_alt="Die vier Boxen des Wuertduell, nachtblau und gold, mit der Taste Ë oben links: Starterbox, Erweiterung, Niveau A1 und Niveau A2.",
  s5_cap='Die vier Boxen, so wie sie in die Druckerei gehen würden.',
  s5_p2="Über Termin und Preis ist noch nichts entschieden: Wir halten Sie hier auf dem Laufenden.",
  question='Noch nicht geantwortet? Hätten Sie Lust auf dieses Spiel?',
  rep=['Ja, das hätte ich gern', 'Vielleicht', 'Nichts für mich'],
  note='Ein Klick genügt. Die anderen Fragen, auch die zum Preis, sind freiwillig.',
  s6_v='Termine', s6_h='Wir sehen uns auf der Fierkelsmaart',
  s6_p="Am Sonntag, dem 4. April 2027, hat De Lëtzebuerger Clavier seinen Stand auf der Fierkelsmaart. Probieren Sie die Tastatur aus und sagen Sie uns, welche Wörter noch fehlen. Ort und Uhrzeiten folgen in einem der nächsten Newsletter.",
  y_h='Und etwas fürs Auge',
  y_p1="Die Landschaften der Karten sind jetzt aus Scherenschnittpapier, nach Fotos neu gezeichnet: die Rote Brücke, die Burg Vianden über dem Nebel, das Riesenrad der Schueberfouer … und siebzehn neue Orte. Auf der geöffneten Karte zieht der Nebel vorbei, das Riesenrad dreht sich, das Wasser stürzt die Fälle hinab.",
  y_p2="Und bei Karten, die Sie im Winter gewonnen haben, schütteln Sie das Handy: Der Schnee fällt in Brocken von den Dächern und baut sich unter den Flocken langsam wieder auf.",
  slogan='Sie sprechen es. Jetzt schreiben Sie es.', play='Bei Google Play aktualisieren',
  pied1='De Lëtzebuerger Clavier, kostenlos für Android, ab 16 Jahren. Version 42.1.1.',
  pied2='Eine Idee, ein fehlendes Wort? <a href="https://famibelle.github.io/LuxKeyb/feedbacks_form.html"{s}>Schreiben Sie uns</a>. Probieren Sie die Tastatur ohne Installation im <a href="https://famibelle.github.io/LuxKeyb/simulateur.html"{s}>Simulator</a> aus.',
  toutes='Alle Newsletter', en_ligne='Diesen Newsletter online lesen',
 ),
 'pt': dict(
  sx='-pt', locale='pt_PT', nav='Língua', hl='&amp;hl=pt', mois='Dezembro de 2026', mois_mail='dezembro de 2026',
  titre_page='De Lëtzebuerger Clavier, dezembro de 2026',
  desc="O teclado sugere as palavras que realmente se dizem, muda de nome e de ícone, o Wierderbuch ajuda a aprender, e as cartas em papel ganham forma: as novidades de dezembro.",
  titre='Um teclado que fala a sua língua', h1a='Um teclado que fala ', h1b='a sua língua',
  og_alt="O teclado a sugerir «hues» depois de «du», a tecla «Ë» do novo ícone e as quatro caixas de cartas.",
  chapo="Este mês, o teclado aprendeu o luxemburguês do dia a dia, mudou de nome e de ícone, o Wierderbuch ajuda-o a aprender melhor, e as cartas em papel ganham forma.",
  s1_v='Sugestões', s1_h='Sugere as palavras que realmente se dizem',
  s1_p1="O teclado aprendeu com as 45 000 frases de exemplo do dicionário oficial, escritas pelo Zenter fir d'Lëtzebuerger Sprooch. Depois de «du», sugere agora «hues» ou «muss» em vez de palavras francesas. Depois de «kanns du» ou «weess du», tem finalmente alguma coisa para sugerir.",
  s1_alt="O campo de treino da ajuda, com o teclado por baixo. 1. Escreve-se «Du» seguido de um espaço: a barra por cima das letras sugere «hues», «muss» e «jour». 2. Toca-se em «hues»: o texto passa a «Du hues», e a barra já sugere a continuação, «eng» e «dech».",
  s1_cap="Depois de «du», o teclado sugere «hues» ou «muss».",
  s1_p2="E conhece mais 1300 palavras: os jogos e as cartas do caderno também beneficiam.",
  s2_v='Novo nome', s2_h='Procure a tecla «Ë»',
  s2_p="A aplicação chama-se agora <strong>De Lëtzebuerger Clavier</strong>, e o seu ícone é a tecla «Ë», a letra que faz o luxemburguês. Fica clara ou escura conforme o seu telemóvel. Nada mais muda: as suas palavras, as suas cartas e as suas definições ficam como estão.",
  s2_alt="Duas miniaturas lado a lado. 1. Sobre fundo claro, o ícone da aplicação: um quadrado azul-celeste de cantos arredondados e, ao centro, uma tecla branca em relevo com um E maiúsculo preto encimado por dois pontos vermelhos, o Ë. 2. Sobre fundo escuro, o mesmo ícone: o quadrado passa a cinzento antracite e a tecla a cinzento ardósia, a letra continua branca e os dois pontos vermelhos.",
  s2_cap='O novo ícone, claro e escuro.',
  s3_v='Wierderbuch', s3_h='O dicionário ajuda-o a aprender',
  s3_p1="Cada palavra mostra agora a sua classe. Escreva «Haus»: vê logo que é um substantivo neutro, e que «hausen» é um verbo.",
  s3_p2="Nas frases de exemplo, a palavra aparece a negrito, e a sua tradução também. As duas frases correspondem-se num relance:",
  s3_tr="fui picado por uma <strong>abelha</strong>",
  s3_alt="A entrada «Haus» no dicionário da aplicação: a palavra em grande, a etiqueta «Substantivo neutro», o significado, depois a frase de exemplo «mir hunn nach vill Aarbecht ronderëm eist neit Haus» com a tradução a cinzento por baixo, e uma segunda frase de exemplo. Um marcador amarelo realça primeiro «Haus» na frase luxemburguesa, depois a palavra correspondente na tradução.",
  s3_cap='A palavra e a tradução destacam-se juntas.',
  ev_alt=["O verso das cartas: azul-noite gravado, moldura dourada e, ao centro, a tecla Ë rodeada pelo nome Wuertduell", "A carta «Hond» (cão)", "A carta «spillen» (brincar, jogar)", "A carta muito rara «Kanéngchen» (coelho), de moldura dourada"],
  ev_leg="Cada palavra ganha a jogar torna-se uma carta, com o seu significado, uma frase do dicionário oficial e uma paisagem do país.",
  s4_v='O caderno', s4_h='Uma série A2, e cartas que se adivinham pelo verso',
  s4_li=["<strong>Uma série «Nível A2»</strong>: as palavras do segundo nível têm a sua coleção, arrumadas por tema. A série «Nível A1» ganha quinze palavras pelo caminho.",
         "<strong>O verso diz o valor da carta</strong>: estanho para uma carta comum, prata para uma rara, ouro e um halo luminoso para uma muito rara. Sabe o que vai virar antes de a ter virado."],
  s5_v='As cartas em papel', s5_h='O jogo de cartas ganha forma',
  s5_p1="Em novembro, perguntámos-lhe se as suas cartas deviam ganhar vida também em papel. Obrigado, se respondeu! Enquanto lemos as respostas, o projeto avança:",
  s5_li=["As 208 cartas das quatro caixas estão prontas para a gráfica, com a tecla «Ë» no verso, como o ícone da aplicação.",
         "A palavra aparece a negrito na sua frase de exemplo, em luxemburguês e em francês.",
         "Frases pensadas para as crianças, sempre tiradas do dicionário oficial: {a} para «maachen», ou {b} para «probéieren».",
         "O significado de cada palavra vem do site do dicionário oficial, lod.lu."],
  s5_alt="As quatro caixas do Wuertduell, azul-noite e douradas, com a tecla Ë no canto superior esquerdo: caixa inicial, extensão, Nível A1 e Nível A2.",
  s5_cap='As quatro caixas, tal como iriam para a gráfica.',
  s5_p2="Ainda nada está decidido quanto à data nem ao preço: daremos notícias aqui.",
  question='Ainda não respondeu? Este jogo despertaria o seu interesse?',
  rep=['Sim, gostava de o ter', 'Talvez', 'Não é para mim'],
  note='Basta um clique. As outras perguntas, incluindo a do preço, são facultativas.',
  s6_v='Agenda', s6_h='Encontramo-nos na Fierkelsmaart',
  s6_p="No domingo, 4 de abril de 2027, De Lëtzebuerger Clavier terá o seu stand na Fierkelsmaart. Venha experimentar o teclado e dizer-nos que palavras ainda faltam. O local e o horário seguirão numa próxima newsletter.",
  y_h='E um regalo para os olhos',
  y_p1="As paisagens das cartas são agora em papel recortado, redesenhadas a partir de fotografias: a Ponte Vermelha, o castelo de Vianden acima da bruma, a roda-gigante da Schueberfouer… e dezassete novos lugares. Na carta aberta, a bruma desliza, a roda-gigante gira e a água corre pelas cascatas.",
  y_p2="E nas cartas ganhas no inverno, abane o telemóvel: a neve cai dos telhados aos montes e volta a formar-se devagar sob os flocos.",
  slogan='Fala-o. Agora, escreve-o.', play='Atualizar no Google Play',
  pied1='De Lëtzebuerger Clavier, gratuito para Android, a partir dos 16 anos. Versão 42.1.1.',
  pied2='Uma ideia, uma palavra que falta? <a href="https://famibelle.github.io/LuxKeyb/feedbacks_form.html"{s}>Escreva-nos</a>. Experimente o teclado sem o instalar no <a href="https://famibelle.github.io/LuxKeyb/simulateur.html"{s}>simulador</a>.',
  toutes='Todas as newsletters', en_ligne='Ler esta newsletter online',
 ),
}


# Rubrique 2 annoncée comme un logo (Medhi, 2026-12-05) : « L'appli a désormais son propre logo ».
T['fr'].update(
  s2_v='Nouveau logo', s2_h="L'appli a désormais son propre logo",
  s2_p="Son logo, c'est la touche «&nbsp;Ë&nbsp;», la lettre qui fait le luxembourgeois. Vous le reconnaîtrez sur votre écran d'accueil, dans la liste de vos applications et sur Google Play, en clair ou en sombre selon votre téléphone. Au passage, l'appli s'appelle désormais <strong>De Lëtzebuerger Clavier</strong>. Rien d'autre ne change : vos mots, vos cartes et vos réglages restent tels quels.",
  s2_cap='Le nouveau logo, en clair et en sombre.',
  chapo="Ce mois-ci, le clavier a appris le luxembourgeois de tous les jours, l'appli a désormais son propre logo, le Wierderbuch vous aide mieux à apprendre, et les cartes en papier prennent forme.",
  desc="Le clavier propose les mots qu'on dit vraiment, l'appli a désormais son propre logo, le Wierderbuch vous aide à apprendre, et les cartes en papier prennent forme : les nouveautés de décembre.")
T['en'].update(
  s2_v='New logo', s2_h='The app now has its own logo',
  s2_p="Its logo is the “Ë” key, the letter that makes Luxembourgish. You will recognise it on your home screen, in your list of apps and on Google Play, light or dark to match your phone. Along the way, the app is now called <strong>De Lëtzebuerger Clavier</strong>. Nothing else changes: your words, your cards and your settings stay as they are.",
  s2_cap='The new logo, light and dark.',
  chapo="This month, the keyboard has learned everyday Luxembourgish, the app now has its own logo, the Wierderbuch helps you learn better, and the paper cards are taking shape.",
  desc="The keyboard suggests the words people really say, the app now has its own logo, the Wierderbuch helps you learn, and the paper cards are taking shape: what's new in December.")
T['de'].update(
  s2_v='Neues Logo', s2_h='Die App hat jetzt ihr eigenes Logo',
  s2_p="Ihr Logo ist die Taste „Ë“, der Buchstabe, der das Luxemburgische ausmacht. Sie erkennen es auf Ihrem Startbildschirm, in der Liste Ihrer Apps und bei Google Play, hell oder dunkel, je nach Ihrem Handy. Nebenbei heißt die App jetzt <strong>De Lëtzebuerger Clavier</strong>. Sonst ändert sich nichts: Ihre Wörter, Ihre Karten und Ihre Einstellungen bleiben, wie sie sind.",
  s2_cap='Das neue Logo, hell und dunkel.',
  chapo="Diesen Monat hat die Tastatur das Luxemburgisch des Alltags gelernt, die App hat jetzt ihr eigenes Logo, das Wierderbuch hilft Ihnen besser beim Lernen, und die Papierkarten nehmen Gestalt an.",
  desc="Die Tastatur schlägt die Wörter vor, die man wirklich sagt, die App hat jetzt ihr eigenes Logo, das Wierderbuch hilft beim Lernen, und die Papierkarten nehmen Gestalt an: die Neuheiten im Dezember.")
T['pt'].update(
  s2_v='Novo logótipo', s2_h='A aplicação tem agora o seu próprio logótipo',
  s2_p="O seu logótipo é a tecla «Ë», a letra que faz o luxemburguês. Vai reconhecê-lo no ecrã inicial, na lista de aplicações e no Google Play, claro ou escuro conforme o seu telemóvel. Pelo caminho, a aplicação passa a chamar-se <strong>De Lëtzebuerger Clavier</strong>. Nada mais muda: as suas palavras, as suas cartas e as suas definições ficam como estão.",
  s2_cap='O novo logótipo, claro e escuro.',
  chapo="Este mês, o teclado aprendeu o luxemburguês do dia a dia, a aplicação tem agora o seu próprio logótipo, o Wierderbuch ajuda-o a aprender melhor, e as cartas em papel ganham forma.",
  desc="O teclado sugere as palavras que realmente se dizem, a aplicação tem agora o seu próprio logótipo, o Wierderbuch ajuda a aprender, e as cartas em papel ganham forma: as novidades de dezembro.")


# Le changement de nom mis en avant (Medhi, 2026-12-05).
T['fr'].update(
  s2_v='Nouveau logo, nouveau nom', s2_h="L'appli a désormais son propre logo, et change de nom",
  s2_p="Son logo, c'est la touche «&nbsp;Ë&nbsp;», la lettre qui fait le luxembourgeois, en clair ou en sombre selon votre téléphone.</p>\n      <p>Et l'appli change de nom : elle s'appelle désormais <strong>De Lëtzebuerger Clavier</strong>. C'est ce nom que vous verrez sous le logo, sur votre écran d'accueil, dans la liste des claviers de votre téléphone et sur Google Play. Rien d'autre ne change : vos mots, vos cartes et vos réglages restent tels quels.",
  chapo="Ce mois-ci, le clavier a appris le luxembourgeois de tous les jours, l'appli a désormais son propre logo et change de nom, le Wierderbuch vous aide mieux à apprendre, et les cartes en papier prennent forme.",
  desc="Le clavier propose les mots qu'on dit vraiment, l'appli a son propre logo et un nouveau nom, le Wierderbuch vous aide à apprendre, et les cartes en papier prennent forme : les nouveautés de décembre.")
T['en'].update(
  s2_v='New logo, new name', s2_h='The app now has its own logo, and a new name',
  s2_p="Its logo is the “Ë” key, the letter that makes Luxembourgish, light or dark to match your phone.</p>\n      <p>And the app has a new name: it is now called <strong>De Lëtzebuerger Clavier</strong>. That is the name you will see under the logo, on your home screen, in your phone's list of keyboards and on Google Play. Nothing else changes: your words, your cards and your settings stay as they are.",
  chapo="This month, the keyboard has learned everyday Luxembourgish, the app now has its own logo and a new name, the Wierderbuch helps you learn better, and the paper cards are taking shape.",
  desc="The keyboard suggests the words people really say, the app has its own logo and a new name, the Wierderbuch helps you learn, and the paper cards are taking shape: what's new in December.")
T['de'].update(
  s2_v='Neues Logo, neuer Name', s2_h='Die App hat jetzt ihr eigenes Logo und einen neuen Namen',
  s2_p="Ihr Logo ist die Taste „Ë“, der Buchstabe, der das Luxemburgische ausmacht, hell oder dunkel, je nach Ihrem Handy.</p>\n      <p>Und die App hat einen neuen Namen: Sie heißt jetzt <strong>De Lëtzebuerger Clavier</strong>. Diesen Namen sehen Sie unter dem Logo, auf Ihrem Startbildschirm, in der Liste der Tastaturen Ihres Handys und bei Google Play. Sonst ändert sich nichts: Ihre Wörter, Ihre Karten und Ihre Einstellungen bleiben, wie sie sind.",
  chapo="Diesen Monat hat die Tastatur das Luxemburgisch des Alltags gelernt, die App hat jetzt ihr eigenes Logo und einen neuen Namen, das Wierderbuch hilft Ihnen besser beim Lernen, und die Papierkarten nehmen Gestalt an.",
  desc="Die Tastatur schlägt die Wörter vor, die man wirklich sagt, die App hat ihr eigenes Logo und einen neuen Namen, das Wierderbuch hilft beim Lernen, und die Papierkarten nehmen Gestalt an: die Neuheiten im Dezember.")
T['pt'].update(
  s2_v='Novo logótipo, novo nome', s2_h='A aplicação tem agora o seu próprio logótipo, e muda de nome',
  s2_p="O seu logótipo é a tecla «Ë», a letra que faz o luxemburguês, claro ou escuro conforme o seu telemóvel.</p>\n      <p>E a aplicação muda de nome: passa a chamar-se <strong>De Lëtzebuerger Clavier</strong>. É esse o nome que vai ver por baixo do logótipo, no ecrã inicial, na lista de teclados do seu telemóvel e no Google Play. Nada mais muda: as suas palavras, as suas cartas e as suas definições ficam como estão.",
  chapo="Este mês, o teclado aprendeu o luxemburguês do dia a dia, a aplicação tem agora o seu próprio logótipo e muda de nome, o Wierderbuch ajuda-o a aprender melhor, e as cartas em papel ganham forma.",
  desc="O teclado sugere as palavras que realmente se dizem, a aplicação tem o seu próprio logótipo e um novo nome, o Wierderbuch ajuda a aprender, e as cartas em papel ganham forma: as novidades de dezembro.")


# Partage par e-mail depuis la page (Medhi, 2026-12-05) : la lettre copiée en entier,
# et un objet qui commence par le nom de l'appli.
APPLI = 'De Lëtzebuerger Clavier'
PARTAGE = {
  'fr': dict(sep=' : ', bouton='✉️ Partager par e-mail', lire='Lire la lettre en ligne :',
    ok="La lettre est copiée. Votre messagerie s'ouvre : collez-la dans le message (Ctrl+V, ou appui long puis Coller).",
    ko="Copie impossible dans ce navigateur. Votre messagerie s'ouvre avec le lien de la lettre."),
  'en': dict(sep=': ', bouton='✉️ Share by email', lire='Read the letter online:',
    ok='The letter is copied. Your email app is opening: paste it into the message (Ctrl+V, or long press then Paste).',
    ko='Copying is not possible in this browser. Your email app is opening with the link to the letter.'),
  'de': dict(sep=': ', bouton='✉️ Per E-Mail teilen', lire='Den Newsletter online lesen:',
    ok='Der Newsletter ist kopiert. Ihr E-Mail-Programm öffnet sich: Fügen Sie ihn in die Nachricht ein (Strg+V oder lange drücken, dann Einfügen).',
    ko='Kopieren ist in diesem Browser nicht möglich. Ihr E-Mail-Programm öffnet sich mit dem Link zum Newsletter.'),
  'pt': dict(sep=': ', bouton='✉️ Partilhar por e-mail', lire='Ler a newsletter online:',
    ok='A newsletter foi copiada. O seu e-mail vai abrir: cole-a na mensagem (Ctrl+V, ou toque longo e depois Colar).',
    ko='Não é possível copiar neste navegador. O seu e-mail vai abrir com a ligação para a newsletter.'),
}
for _l in T:
    T[_l]['objet'] = APPLI + PARTAGE[_l]['sep'] + T[_l]['titre']

CSS_PARTAGE = """.partage{display:grid; gap:8px; justify-items:start}
button.bouton{cursor:pointer; font:700 16px/1 var(--display); border:2px solid var(--encre)}
.partage-haut button.bouton{font-size:14px; padding:10px 14px}
.partage p{font:500 14px/1.45 var(--display); color:var(--doux); max-width:52ch}
"""


def partage(l, ou):
    t, P = T[l], PARTAGE[l]
    return (f'<div class="partage partage-{ou}"><button type="button" class="bouton second partager">{P["bouton"]}</button>'
            f'<p class="partage-retour" role="status"></p></div>')


def script_partage(l):
    t, P = T[l], PARTAGE[l]
    j = lambda x: json.dumps(x, ensure_ascii=False)
    return f"""<script>
/* Partager par e-mail : la version mail de la lettre est copiée en entier, mise en
   page comprise, puis la messagerie s'ouvre avec l'objet rempli ; on y colle la lettre.
   La copie part du clic (ClipboardItem reçoit des promesses), sinon le navigateur la refuse. */
(function () {{
  var OBJET = {j(t['objet'])}, LIEN = {j(SITE + 'newsletter/2026-12' + t['sx'] + '.html')};
  var LIRE = {j(P['lire'])}, OK = {j(P['ok'])}, KO = {j(P['ko'])};
  var MAIL = '2026-12{t['sx']}-mail.html';
  function ouvrir() {{
    location.href = 'mailto:?subject=' + encodeURIComponent(OBJET) + '&body=' + encodeURIComponent(LIRE + '\\n' + LIEN);
  }}
  document.querySelectorAll('.partager').forEach(function (b) {{
    b.addEventListener('click', function () {{
      var retour = b.parentNode.querySelector('.partage-retour');
      var lettre = fetch(MAIL).then(function (r) {{ if (!r.ok) throw new Error(r.status); return r.text(); }})
        .then(function (t) {{
          var l = new DOMParser().parseFromString(t, 'text/html').getElementById('lettre');
          if (!l) throw new Error('lettre');
          return {{ html: '<meta charset="utf-8">' + l.outerHTML, texte: l.textContent.replace(/\\s+\\n/g, '\\n') }};
        }});
      try {{
        navigator.clipboard.write([new ClipboardItem({{
          'text/html': lettre.then(function (x) {{ return new Blob([x.html], {{ type: 'text/html' }}); }}),
          'text/plain': lettre.then(function (x) {{ return new Blob([x.texte], {{ type: 'text/plain' }}); }})
        }})]).then(function () {{ retour.textContent = OK; ouvrir(); }}, function () {{ retour.textContent = KO; ouvrir(); }});
      }} catch (e) {{ retour.textContent = KO; ouvrir(); }}
    }});
  }});
}})();
</script>"""


def a(s):
    """Un texte pour un attribut."""
    return html.escape(s, quote=True).replace('&#x27;', "'")


def li_cartes(t):
    o, f = GUILLEMETS[next(l for l in LANGS if T[l] is t)]
    return [x.format(a=o + LB_ENFANTS[0] + f, b=o + LB_ENFANTS[1] + f) for x in t['s5_li']]


def sondage(t, e):
    return SONDAGE.format(sx=t['sx'], e=e)


def nav(l):
    liens = ''.join(f'<a href="2026-12{T[x]["sx"]}.html" lang="{x}"' + (' aria-current="page"' if x == l else '')
                    + f'>{x.upper()}</a>' for x in LANGS)
    return f'<nav class="langues-nl" aria-label="{T[l]["nav"]}">{liens}</nav>'


# ------------------------------------------------------------------ page web
def web(l, style):
    t = T[l]
    sx = t['sx']
    img = f'{SITE}newsletter/2026-12/partage{sx}.png'
    ul = lambda xs, i='        ': '\n'.join(f'{i}<li>{x}</li>' for x in xs)
    ev = '\n'.join(f'        <img src="2026-12/carte_{n}.webp" alt="{a(al)}" width="360" height="503">'
                   for n, al in zip(['dos', '0', '1', '2'], t['ev_alt']))
    return f'''<!doctype html>
<html lang="{l}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<title>{t["titre_page"]}</title>
<meta name="description" content="{a(t["desc"])}">
<link rel="icon" type="image/x-icon" href="../favicon.ico">
<meta property="og:type" content="article">
<meta property="og:site_name" content="De Lëtzebuerger Clavier">
<meta property="og:locale" content="{t["locale"]}">
<meta property="og:title" content="{a(t["titre"])}">
<meta property="og:description" content="{a(t["desc"])}">
<meta property="og:url" content="{SITE}newsletter/2026-12{sx}.html">
<meta property="og:image" content="{img}">
<meta property="og:image:width" content="1200">
<meta property="og:image:height" content="630">
<meta property="og:image:alt" content="{a(t["og_alt"])}">
<meta name="twitter:card" content="summary_large_image">
<meta name="twitter:title" content="{a(t["titre"])}">
<meta name="twitter:description" content="{a(t["desc"])}">
<meta name="twitter:image" content="{img}">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Bricolage+Grotesque:opsz,wght@12..96,500;12..96,700;12..96,800&family=Literata:ital,opsz,wght@0,7..72,400;0,7..72,600;1,7..72,400&display=swap">
{style}
</head>
<body>
<article class="lettre">
  <div class="drapeau" aria-hidden="true"><span></span><span></span><span></span></div>
  <div class="corps">

    <header>
      <div class="tete"><span>De Lëtzebuerger Clavier</span><span>{t["mois"]}</span></div>
      {nav(l)}
      <h1>{t["h1a"]}<em>{t["h1b"]}</em></h1>
      <p class="chapo">{t["chapo"]}</p>
      {partage(l, 'haut')}
    </header>

    <section>
      <span class="version">{t["s1_v"]}</span>
      <h2>{t["s1_h"]}</h2>
      <p>{t["s1_p1"]}</p>
      <figure>
        <img class="haute" src="../Screenshots/lux_suggestions_du.gif" alt="{a(t["s1_alt"])}" width="420" height="694" loading="lazy">
        <figcaption>{t["s1_cap"]}</figcaption>
      </figure>
      <p>{t["s1_p2"]}</p>
    </section>

    <hr>

    <section>
      <span class="version">{t["s2_v"]}</span>
      <h2>{t["s2_h"]}</h2>
      <p>{t["s2_p"]}</p>
      <figure>
        <img class="ecran" src="../Screenshots/lux_icone_touche.png" alt="{a(t["s2_alt"])}" width="632" height="392" loading="lazy">
        <figcaption>{t["s2_cap"]}</figcaption>
      </figure>
    </section>

    <hr>

    <section>
      <span class="version">{t["s3_v"]}</span>
      <h2>{t["s3_h"]}</h2>
      <p>{t["s3_p1"]}</p>
      <p>{t["s3_p2"]}</p>
      <div class="citation">
        <p lang="lb">{LB_PHRASE}</p>
        <p>{t["s3_tr"]}</p>
      </div>
      <figure>
        <img class="ecran" src="../Screenshots/lux_glose_gras_fiche.gif" alt="{a(t["s3_alt"])}" width="600" height="436" loading="lazy">
        <figcaption>{t["s3_cap"]}</figcaption>
      </figure>
    </section>

    <hr>

    <div>
      <div class="eventail">
{ev}
      </div>
      <p class="legende-eventail">{t["ev_leg"]}</p>
    </div>

    <section>
      <span class="version">{t["s4_v"]}</span>
      <h2>{t["s4_h"]}</h2>
      <ul>
{ul(t["s4_li"])}
      </ul>
    </section>

    <hr>

    <section>
      <span class="version">{t["s5_v"]}</span>
      <h2>{t["s5_h"]}</h2>
      <p>{t["s5_p1"]}</p>
      <ul>
{ul(li_cartes(t))}
      </ul>
      <figure>
        <img class="large" src="2026-12/boites.webp" alt="{a(t["s5_alt"])}" width="1000" height="414" loading="lazy">
        <figcaption>{t["s5_cap"]}</figcaption>
      </figure>
      <p>{t["s5_p2"]}</p>
      <div class="sondage">
        <p class="question">{t["question"]}</p>
        <div class="reponses">
          <a class="bouton" href="{sondage(t, 'oui')}">{t["rep"][0]}</a>
          <a class="bouton second" href="{sondage(t, 'peut-etre')}">{t["rep"][1]}</a>
          <a class="bouton second" href="{sondage(t, 'non')}">{t["rep"][2]}</a>
        </div>
        <p class="note-sondage">{t["note"]}</p>
      </div>
    </section>

    <hr>

    <section>
      <span class="version">{t["s6_v"]}</span>
      <h2>{t["s6_h"]}</h2>
      <p>{t["s6_p"]}</p>
    </section>

    <div class="bref">
      <h2>{t["y_h"]}</h2>
      <p>{t["y_p1"]}</p>
      <p>{t["y_p2"]}</p>
    </div>

    <div class="appel">
      <p class="slogan">{t["slogan"]}</p>
      <a class="bouton" href="{PLAY}{t["hl"]}">{t["play"]}</a>
    </div>

    {partage(l, 'bas')}

    <hr>

    <footer>
      <p>{t["pied1"]}</p>
      <p>{t["pied2"].format(s='')}</p>
      <p><a href="./">{t["toutes"]}</a></p>
    </footer>
  </div>
</article>
{script_partage(l)}
</body>
</html>
'''


# ------------------------------------------------------------------ e-mail
TXT = "font-family:Georgia, 'Times New Roman', serif; font-size:17px; line-height:27px; color:#17212b;"
SANS = 'font-family:Arial, Helvetica, sans-serif;'
CAP = f'padding-top:6px; {SANS} font-size:13px; line-height:19px; color:#56636f;'
FILET = '<tr><td style="padding:32px 32px 0;"><div style="border-top:1px solid #dbe3ea; font-size:0; line-height:0;">&nbsp;</div></td></tr>'
LIEN = 'style="color:#006f9a;"'


def m_titre(v, h, top=26):
    return f'''<tr><td style="padding:{top}px 32px 0;">
  <div style="{SANS} font-size:11px; letter-spacing:1.2px; text-transform:uppercase; font-weight:bold; color:#006f9a;">{v}</div>
  <div style="padding-top:8px; {SANS} font-size:23px; line-height:28px; font-weight:bold; color:#17212b;">{h}</div>
</td></tr>'''


def m_p(p, top=10):
    return f'<tr><td style="padding:{top}px 32px 0;"><p style="margin:0; {TXT}">{p}</p></td></tr>'


def m_ps(texte, top=10):
    """Plusieurs paragraphes séparés comme dans la page web."""
    return '\n'.join(m_p(x, top) for x in texte.split('</p>\n      <p>'))


def m_ul(items, top=10):
    lis = '\n'.join(f'    <li style="margin:0 0 6px;">{x}</li>' for x in items)
    return f'<tr><td style="padding:{top}px 32px 0; {TXT}">\n  <ul style="margin:0; padding-left:20px;">\n{lis}\n  </ul>\n</td></tr>'


def m_img(src, w, alt, cap, cadre=True):
    bord = 'border:1px solid #dbe3ea; border-radius:10px;' if cadre else 'border:0;'
    return f'''<tr><td align="center" style="padding:16px 32px 0;">
  <img src="{src}" width="{w}" alt="{a(alt)}" style="display:block; width:100%; max-width:{w}px; height:auto; {bord}">
  <div style="{CAP}">{cap}</div>
</td></tr>'''


def m_bouton(href, txt, plein=True):
    if plein:
        return f'<td style="background:#ed2939; border-radius:8px;"><a href="{href}" style="display:inline-block; padding:14px 18px; {SANS} font-size:16px; font-weight:bold; color:#ffffff; text-decoration:none;">{txt}</a></td>'
    return f'<td style="border:2px solid #17212b; border-radius:8px; background:#ffffff;"><a href="{href}" style="display:inline-block; padding:12px 16px; {SANS} font-size:16px; font-weight:bold; color:#17212b; text-decoration:none;">{txt}</a></td>'


def pastilles(l):
    cases = []
    for x in LANGS:
        st = ('background:#17212b; border:1px solid #17212b; color:#ffffff;' if x == l
              else 'background:#ffffff; border:1px solid #dbe3ea; color:#56636f;')
        cases.append(f'<td style="padding:0 6px 0 0;"><a href="{SITE}newsletter/2026-12{T[x]["sx"]}.html" lang="{x}" style="display:inline-block; {st} border-radius:99px; padding:6px 10px; {SANS} font-size:12px; line-height:12px; font-weight:bold; letter-spacing:1px; text-decoration:none;">{x.upper()}</a></td>')
    return '<tr><td style="padding:12px 32px 0;">\n  <table role="presentation" cellpadding="0" cellspacing="0" border="0"><tr>' + ''.join(cases) + '</tr></table>\n</td></tr>'


def mail(l):
    t = T[l]
    sx = t['sx']
    I = f'{SITE}newsletter/2026-12/mail/'
    nov = (D / f'2026-11{sx}-mail.html').read_text()
    debut = nov[:nov.index('<tr><td style="padding:30px 32px 0;')]
    fin = nov[nov.index('<!--desinscription-->') + len('<!--desinscription-->'):]
    debut = debut.replace('2026-11', '2026-12')
    debut = re.sub(r'<title>[^<]*</title>', f'<title>{html.escape(t["objet"])}</title>', debut)
    titre_nov = re.search(r"'<title>' \+ (\"[^\"]*\") \+ '</title>", fin).group(1)
    fin = fin.replace(titre_nov, json.dumps(t['objet'], ensure_ascii=False))
    corps = f'''<tr><td style="padding:30px 32px 0; {SANS} font-size:11px; letter-spacing:1.5px; text-transform:uppercase; color:#56636f;">
  De Lëtzebuerger Clavier · {t["mois"]}
</td></tr>

{pastilles(l)}

<tr><td style="padding:14px 32px 0; {SANS} font-size:34px; line-height:38px; font-weight:bold; color:#17212b;">
  {t["h1a"]}<span style="color:#ed2939;">{t["h1b"]}</span>
</td></tr>

<tr><td style="padding:14px 32px 0; font-family:Georgia, 'Times New Roman', serif; font-size:18px; line-height:28px; color:#56636f;">
  {t["chapo"]}
</td></tr>

<!-- Suggestions -->
{m_titre(t["s1_v"], t["s1_h"], 34)}
{m_p(t["s1_p1"])}
{m_img(SITE + "Screenshots/lux_suggestions_du.gif", 300, t["s1_alt"], t["s1_cap"])}
{m_p(t["s1_p2"], 14)}

{FILET}

<!-- Nouveau nom -->
{m_titre(t["s2_v"], t["s2_h"])}
{m_ps(t["s2_p"])}
{m_img(SITE + "Screenshots/lux_icone_touche.png", 420, t["s2_alt"], t["s2_cap"], False)}

{FILET}

<!-- Wierderbuch -->
{m_titre(t["s3_v"], t["s3_h"])}
{m_p(t["s3_p1"])}
{m_p(t["s3_p2"])}
<tr><td style="padding:12px 32px 0;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="background:#eef4f8;"><tr><td style="padding:14px 18px; font-family:Georgia, 'Times New Roman', serif; font-size:18px; line-height:28px; font-style:italic; color:#17212b;">
    <span lang="lb">{LB_PHRASE}</span><br>{t["s3_tr"]}
  </td></tr></table>
</td></tr>
{m_img(SITE + "Screenshots/lux_glose_gras_fiche.gif", 536, t["s3_alt"], t["s3_cap"])}

{FILET}

<!-- Éventail et carnet -->
<tr><td align="center" style="padding:20px 20px 0;">
  <img src="{I}cartes.jpg" width="560" alt="{a(' · '.join(t["ev_alt"]))}" style="display:block; width:100%; max-width:560px; height:auto; border:0;">
</td></tr>
<tr><td align="center" style="padding:8px 44px 0; {SANS} font-size:15px; line-height:22px; color:#56636f;">
  {t["ev_leg"]}
</td></tr>
{m_titre(t["s4_v"], t["s4_h"], 26)}
{m_ul(t["s4_li"])}

{FILET}

<!-- Les cartes en papier -->
{m_titre(t["s5_v"], t["s5_h"])}
{m_p(t["s5_p1"])}
{m_ul(li_cartes(t))}
{m_img(I + "boites.jpg", 536, t["s5_alt"], t["s5_cap"], False)}
{m_p(t["s5_p2"], 14)}
<tr><td style="padding:20px 32px 0;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="background:#eef4f8;">
    <tr><td style="padding:20px 22px 6px; {SANS} font-size:20px; line-height:26px; font-weight:bold; color:#17212b;">{t["question"]}</td></tr>
    <tr><td style="padding:8px 22px 0;"><table role="presentation" cellpadding="0" cellspacing="0" border="0"><tr>{m_bouton(sondage(t, "oui"), t["rep"][0])}</tr></table></td></tr>
    <tr><td style="padding:10px 22px 0;"><table role="presentation" cellpadding="0" cellspacing="0" border="0"><tr>{m_bouton(sondage(t, "peut-etre"), t["rep"][1], False)}<td width="10" style="width:10px;">&nbsp;</td>{m_bouton(sondage(t, "non"), t["rep"][2], False)}</tr></table></td></tr>
    <tr><td style="padding:14px 22px 20px; font-family:Georgia, 'Times New Roman', serif; font-size:15px; line-height:23px; color:#56636f;">{t["note"]}</td></tr>
  </table>
</td></tr>

{FILET}

<!-- Agenda -->
{m_titre(t["s6_v"], t["s6_h"])}
{m_p(t["s6_p"])}

<!-- Pour le plaisir des yeux -->
<tr><td style="padding:32px 32px 0;">
  <table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="background:#eef4f8;">
    <tr><td style="padding:20px 22px;">
      <div style="{SANS} font-size:19px; line-height:24px; font-weight:bold; color:#17212b;">{t["y_h"]}</div>
      <p style="margin:10px 0 0; {TXT}">{t["y_p1"]}</p>
      <p style="margin:10px 0 0; {TXT}">{t["y_p2"]}</p>
    </td></tr>
  </table>
</td></tr>

<!-- Appel -->
<tr><td style="padding:32px 32px 0; {SANS} font-size:20px; line-height:26px; font-weight:bold; color:#17212b;">
  {t["slogan"]}
</td></tr>
<tr><td style="padding:14px 32px 0;">
  <table role="presentation" cellpadding="0" cellspacing="0" border="0"><tr>
    {m_bouton(PLAY + t["hl"], t["play"])}
  </tr></table>
</td></tr>

{FILET}

<tr><td style="padding:18px 32px 32px; {SANS} font-size:13px; line-height:20px; color:#56636f;">
  {t["pied1"]}<br>
  {t["pied2"].format(s=" " + LIEN)}<br>
  <a href="{SITE}newsletter/2026-12{sx}.html" {LIEN}>{t["en_ligne"]}</a> · <a href="{SITE}newsletter/" {LIEN}>{t["toutes"]}</a><!--desinscription-->'''
    return debut + corps + fin


if __name__ == '__main__':
    fr = (D / '2026-12.html').read_text()
    style = fr[fr.index('<style>'):fr.index('</style>') + 8]
    if '.partage{' not in style:
        style = style.replace('</style>', CSS_PARTAGE + '</style>')
    if '.langues-nl' not in style:
        raise SystemExit('le style de 2026-12.html a perdu le sélecteur de langue')
    for l in LANGS:
        (D / f'2026-12{T[l]["sx"]}.html').write_text(web(l, style))
        (D / f'2026-12{T[l]["sx"]}-mail.html').write_text(mail(l))
        print('écrit', l)
