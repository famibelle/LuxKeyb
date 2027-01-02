package com.example.kreyolkeyboard.chemin

/**
 * Ce qu'une chose de la planche a à dire, pour chacune de ses [Rencontres].
 *
 * Tout est ici, en un seul endroit à relire. Le sens s'écrit en quatre langues
 * séparées par une barre, français, allemand, anglais, portugais, comme dans
 * `luxemburgish_identite.json`, d'où viennent ceux des mots. En luxembourgeois
 * il n'y en a pas : il répéterait le texte.
 *
 * **Les phrases viennent du LOD** (`luxemburgish_exemples.json`), et aucune ne
 * nomme une carte cachée : `RencontresTest` vérifie les deux.
 */
internal class Paroles(
    val image: String,
    val mot: Ligne,
    val phrase: Ligne,
    val article: Question,
    val visite: Ligne,
    /** Le mot à écouter, et ce qu'on lit à sa place quand le téléphone est hors connexion. */
    val son: String,
    val secours: Ligne,
    val voisin: Ligne,
    val trou: Question,
    val savoir: Ligne,
    val imprevu: Ligne,
    val marque: Ligne,
    val lettres: Ligne,
    val nuit: Ligne,
    val hiver: Ligne,
    val jour: Ligne,
    val reponse: Ligne,
    val devinette: Question,
    val motRare: Ligne,
    val histoire: List<Ligne>,
    /** Les lettres de trop, quand on épelle sans aide. */
    val leurres: String,
    val merveille: Ligne,
    /** L'image de ce qu'on épelle sans aide, quand ce n'est pas la chose elle-même. */
    val enigme: String = image
) {
    /** Du luxembourgeois, et son sens. */
    class Ligne(val lb: String, val sens: String) {
        /** Le sens dans [langue], ou rien en luxembourgeois. */
        fun en(langue: String): String? = when (langue) {
            "lb" -> null
            "fr" -> sens.split('|')[0]
            "de" -> sens.split('|')[1]
            "pt" -> sens.split('|')[3]
            else -> sens.split('|')[2]
        }
    }

    /** La première réponse est la bonne ; elles sont mêlées à l'affichage. */
    class Question(lb: String, sens: String?, vararg val choix: String) {
        val enonce = Ligne(lb, sens ?: "|||")
    }

    /** Toutes les phrases, pour les vérifier. */
    val phrases: List<Ligne> get() = listOf(phrase, visite, secours, savoir, merveille) + histoire

    companion object {
        fun de(o: Rencontres.Objet): Paroles = when (o) {
            Rencontres.Objet.TRAM -> TRAM
            Rencontres.Objet.EAU -> EAU
            Rencontres.Objet.ARBRE -> ARBRE
            Rencontres.Objet.TUERM -> TUERM
            Rencontres.Objet.HEICHUEWEN -> HEICHUEWEN
            Rencontres.Objet.PENICHE -> ParolesDuVoyage.PENICHE
            Rencontres.Objet.BATEAU -> ParolesDuVoyage.BATEAU
            Rencontres.Objet.CASCADE -> ParolesDuVoyage.CASCADE
            Rencontres.Objet.MAISON -> ParolesDuVoyage.MAISON
            Rencontres.Objet.BUSE -> ParolesDuVoyage.BUSE
            Rencontres.Objet.MARTIN -> ParolesDuVoyage.MARTIN
            Rencontres.Objet.DEMOISELLE -> ParolesDuVoyage.DEMOISELLE
            Rencontres.Objet.PAPILLON -> ParolesDuVoyage.PAPILLON
            Rencontres.Objet.HIRONDELLE -> ParolesDuVoyage.HIRONDELLE
            Rencontres.Objet.LUCIOLE -> ParolesDuVoyage.LUCIOLE
        }

        private val NUIT = Ligne("d’Nuecht", "nuit|Nacht|night|noite")
        private val NEIGE = Ligne("de Schnéi", "neige|Schnee|snow|neve")
        private val SOLEIL = Ligne("d’Sonn", "soleil|Sonne|sun|sol")
        private val CLOCHE = Ligne("d’Klack", "cloche|Glocke|bell|sino")

        private val ATTENDRE = Ligne(
            "Wéi laang dauert et, bis den nächsten Tram kënnt?",
            "Dans combien de temps arrive le prochain tram ?|Wie lange dauert es, bis die nächste Straßenbahn kommt?|How long until the next tram comes?|Quanto tempo falta para chegar o próximo elétrico?"
        )
        private val SAUTER = Ligne(
            "De Mann konnt nach am leschte Moment op den Tram opsprangen.",
            "L’homme a pu sauter dans le tram au dernier moment.|Der Mann konnte im letzten Moment noch auf die Straßenbahn aufspringen.|The man managed to jump onto the tram at the last moment.|O homem ainda conseguiu saltar para o elétrico no último momento."
        )
        private val RAILS = Ligne(
            "Fuer ëmmer de Schinne vum Tram no, da kënns de matzen an den Zentrum!",
            "Suis toujours les rails du tram, et tu arrives en plein centre !|Immer den Straßenbahnschienen nach, dann kommst du mitten im Zentrum an!|Just follow the tram rails and you’ll come out right in the centre!|Segue sempre os carris do elétrico e chegas mesmo ao centro!"
        )

        private val TRAM = Paroles(
            image = "🚋",
            mot = Ligne("den Tram", "tram|Straßenbahn|tram|elétrico"),
            phrase = RAILS,
            article = Question("… Tram", null, "den", "de", "d’"),
            visite = SAUTER,
            son = "Tram",
            secours = Ligne(
                "Am Tram gëtt et méi Stéiplazen ewéi Sëtzplazen.",
                "Dans le tram, il y a plus de places debout que de places assises.|In der Straßenbahn gibt es mehr Stehplätze als Sitzplätze.|On the tram there are more standing places than seats.|No elétrico há mais lugares em pé do que sentados."
            ),
            voisin = Ligne("d’Schinn", "rail|Schiene|rail|carril"),
            trou = Question("Wéi laang dauert et, bis den nächsten … kënnt?", ATTENDRE.sens, "Tram", "Bam", "Fësch"),
            // La seule phrase qui ne soit pas du LOD : un fait, que lui ne dit pas.
            savoir = Ligne(
                "Zanter 2020 ass den Tram gratis.",
                "Depuis 2020, le tram est gratuit.|Seit 2020 ist die Straßenbahn kostenlos.|The tram has been free since 2020.|Desde 2020, o elétrico é gratuito."
            ),
            imprevu = Ligne("d’Kaz", "chat|Katze|cat|gato"),
            marque = Ligne("de Fändel", "drapeau|Fahne|flag|bandeira"),
            lettres = Ligne("TRAM", "tram|Straßenbahn|tram|elétrico"),
            nuit = NUIT, hiver = NEIGE, jour = SOLEIL,
            reponse = CLOCHE,
            devinette = Question("🛤️", "rail|Schiene|rail|carril", "d’Schinn", "d’Gare", "d’Strooss"),
            motRare = Ligne("scharjeekelen", "se traîner|dahinzockeln|to trundle along|arrastar-se"),
            histoire = listOf(ATTENDRE, SAUTER, RAILS),
            leurres = "ES",
            merveille = Ligne(
                "Ech ka mech nach erënneren, datt den Tram den Eecher Bierg erop an d’Stad scharjeekelt ass.",
                "Je me souviens encore du tram qui se traînait dans la côte d’Eich pour monter en ville.|Ich kann mich noch erinnern, wie die Straßenbahn den Eicher Berg hinauf in die Stadt zockelte.|I can still remember the tram trundling up the Eich hill into town.|Ainda me lembro do elétrico a arrastar-se pela subida de Eich até à cidade."
            )
        )

        private val EAU = Paroles(
            image = "💧",
            enigme = "🐟",
            mot = Ligne("d’Waasser", "eau|Wasser|water|água"),
            phrase = Ligne(
                "D’Waasser ass esou kloer, datt ee bis op de Buedem gesäit.",
                "L’eau est tellement claire que l’on voit le fond.|Das Wasser ist so klar, dass man bis auf den Grund sieht.|The water is so clear that you can see the bottom.|A água é tão clara que se vê o fundo."
            ),
            article = Question("… Waasser", null, "d’", "de", "den"),
            visite = Ligne(
                "E Reeër huet mengem Monni seng schéinste Fësch aus dem Weier geholl.",
                "Un héron s’est emparé des plus beaux poissons de l’étang de mon oncle.|Ein Reiher hat meinem Onkel die schönsten Fische aus dem Teich geholt.|A heron took the finest fish from my uncle’s pond.|Uma garça levou os peixes mais bonitos do lago do meu tio."
            ),
            son = "Waasser",
            secours = Ligne(
                "An dëser Baach si vill Frellen.",
                "Il y a beaucoup de truites dans ce ruisseau.|In diesem Bach gibt es viele Forellen.|There are a lot of trout in this stream.|Há muitas trutas neste ribeiro."
            ),
            voisin = Ligne("de Floss", "fleuve|Fluss|river|rio"),
            trou = Question(
                "D’Frell fänks de am beschte mat der ….",
                "Le mieux, c’est de pêcher la truite à la mouche.|Die Forelle fängt man am besten mit der Fliege.|The best way to catch trout is with a fly.|A melhor forma de pescar truta é com mosca.",
                "Méck", "Kaz", "Klack"
            ),
            savoir = Ligne(
                "D’Fësch ootmen duerch hir Kimen.",
                "Les poissons respirent par leurs branchies.|Fische atmen durch ihre Kiemen.|Fish breathe through their gills.|Os peixes respiram pelas guelras."
            ),
            imprevu = Ligne("de Stiwwel", "botte|Stiefel|boot|bota"),
            marque = Ligne("d’Int", "canard|Ente|duck|pato"),
            lettres = Ligne("FRELL", "truite|Forelle|trout|truta"),
            nuit = Ligne("de Mound", "lune|Mond|moon|lua"),
            hiver = Ligne("d’Äis", "glace|Eis|ice|gelo"),
            jour = SOLEIL,
            reponse = Ligne("de Reen", "pluie|Regen|rain|chuva"),
            devinette = Question("🐟", "poisson|Fisch|fish|peixe", "de Fësch", "de Fuuss", "de Bam"),
            motRare = Ligne("de Kauzekapp", "têtard|Kaulquappe|tadpole|girino"),
            histoire = listOf(
                Ligne(
                    "D’Fëscher si scho ganz fréi mat hire Booter erausgefuer.",
                    "Les pêcheurs sont partis au petit matin à bord de leurs bateaux.|Die Fischer sind schon ganz früh mit ihren Booten hinausgefahren.|The fishermen set out in their boats very early.|Os pescadores saíram muito cedo nos seus barcos."
                ),
                Ligne(
                    "E gudde Fëscher huet Gedold a säi Stëppchen ëmmer am A.",
                    "Un bon pêcheur a de la patience et garde toujours un œil sur son flotteur.|Ein guter Angler hat Geduld und behält seine Pose immer im Auge.|A good angler is patient and always keeps an eye on the float.|Um bom pescador tem paciência e nunca perde a boia de vista."
                ),
                Ligne(
                    "Kuck, wat huet deen en décke Fësch un der Aangel!",
                    "Regarde le gros poisson qu’il a au bout de sa ligne !|Schau mal, was der für einen dicken Fisch an der Angel hat!|Look what a big fish that one has on the line!|Olha que grande peixe ele tem na cana!"
                )
            ),
            leurres = "AO",
            merveille = Ligne(
                "De Biber schaaft duerch d’Baue vun Dämm e Liewensraum fir vill aner Planzen- an Déierenaarten.",
                "En construisant des barrages, le castor crée un milieu de vie pour beaucoup d’autres plantes et animaux.|Der Biber schafft durch den Bau von Dämmen Lebensraum für viele andere Pflanzen- und Tierarten.|By building dams, the beaver creates a habitat for many other plants and animals.|Ao construir diques, o castor cria um habitat para muitas outras plantas e animais."
            )
        )

        private val ARBRE = Paroles(
            image = "🌳",
            enigme = "🦊",
            mot = Ligne("de Bam", "arbre|Baum|tree|árvore"),
            phrase = Ligne(
                "Dëse Bam ass méi ewéi honnert Joer al.",
                "Cet arbre a plus de cent ans.|Dieser Baum ist mehr als hundert Jahre alt.|This tree is more than a hundred years old.|Esta árvore tem mais de cem anos."
            ),
            article = Question("… Bam", null, "de", "den", "d’"),
            visite = Ligne(
                "D’Kaweechelche spréngt vun Aascht zu Aascht bis op d’Spëtzt vum Bam erop.",
                "L’écureuil saute de branche en branche jusqu’à la cime de l’arbre.|Das Eichhörnchen springt von Ast zu Ast bis hinauf in die Baumspitze.|The squirrel leaps from branch to branch right up to the top of the tree.|O esquilo salta de ramo em ramo até ao cimo da árvore."
            ),
            son = "Bam",
            secours = Ligne(
                "D’Kaweechelchen huet e buschege Schwanz.",
                "L’écureuil a une queue touffue.|Das Eichhörnchen hat einen buschigen Schwanz.|The squirrel has a bushy tail.|O esquilo tem uma cauda farfalhuda."
            ),
            voisin = Ligne("d’Blat", "feuille|Blatt|leaf|folha"),
            trou = Question(
                "Den Apel fält net wäit vum ….",
                "La pomme ne tombe jamais loin de l’arbre.|Der Apfel fällt nicht weit vom Stamm.|The apple doesn’t fall far from the tree.|A maçã não cai longe da árvore.",
                "Bam", "Haus", "Tram"
            ),
            savoir = Ligne(
                "De Guckuck leet seng Eeër a friem Näschter.",
                "Le coucou pond ses œufs dans le nid des autres.|Der Kuckuck legt seine Eier in fremde Nester.|The cuckoo lays its eggs in other birds’ nests.|O cuco põe os ovos em ninhos alheios."
            ),
            imprevu = Ligne("de Fuuss", "renard|Fuchs|fox|raposa"),
            marque = Ligne("den Nascht", "nid|Nest|nest|ninho"),
            lettres = Ligne("FUUSS", "renard|Fuchs|fox|raposa"),
            nuit = Ligne("d’Eil", "hibou|Eule|owl|mocho"),
            hiver = NEIGE,
            jour = Ligne("de Schiet", "ombre|Schatten|shadow|sombra"),
            reponse = Ligne("de Wand", "vent|Wind|wind|vento"),
            devinette = Question("🍂", "feuille|Blatt|leaf|folha", "d’Blat", "de Blëtz", "d’Brout"),
            motRare = Ligne("d’Kaweechelchen", "écureuil|Eichhörnchen|squirrel|esquilo"),
            histoire = listOf(
                Ligne(
                    "Am Hierscht sammelen d’Kaweechelcher äifereg Nëss an Eechelen.",
                    "En automne, les écureuils ramassent avec ardeur des noix et des glands.|Im Herbst sammeln die Eichhörnchen eifrig Nüsse und Eicheln.|In autumn, squirrels busily gather nuts and acorns.|No outono, os esquilos apanham nozes e bolotas com afinco."
                ),
                Ligne(
                    "D’Kaweechelchen huet eng Eechel fonnt.",
                    "L’écureuil a trouvé un gland.|Das Eichhörnchen hat eine Eichel gefunden.|The squirrel has found an acorn.|O esquilo encontrou uma bolota."
                ),
                Ligne(
                    "D’Kaweechelchen huet säin Nascht an engem huele Bam.",
                    "L’écureuil a son nid dans un arbre creux.|Das Eichhörnchen hat sein Nest in einem hohlen Baum.|The squirrel has its nest in a hollow tree.|O esquilo tem o ninho numa árvore oca."
                )
            ),
            leurres = "EI",
            merveille = Ligne(
                "Vill Vullen iwwerwanteren am Süden.",
                "Beaucoup d’oiseaux passent l’hiver dans le Sud.|Viele Vögel überwintern im Süden.|Many birds spend the winter in the south.|Muitas aves passam o inverno no sul."
            )
        )

        /**
         * La cathédrale, dont on ne nomme que le clocher : `MotsEcartes` tient
         * les mots de la religion hors de ce que l'application propose d'elle-même.
         */
        private val TUERM = Paroles(
            image = "🔔",
            mot = Ligne("den Tuerm", "tour|Turm|tower|torre"),
            phrase = Ligne(
                "Vum Tuerm aus huet een eng wonnerschéin Aussiicht iwwer d’Stad.",
                "De la tour, on a une vue magnifique sur la ville.|Vom Turm aus hat man eine wunderschöne Aussicht über die Stadt.|From the tower you have a wonderful view over the city.|Da torre tem-se uma vista maravilhosa sobre a cidade."
            ),
            article = Question("… Tuerm", null, "den", "de", "d’"),
            visite = Ligne(
                "A ville Stied ass et verbueden, d’Dauwen ze fidderen.",
                "Dans beaucoup de villes, il est interdit de nourrir les pigeons.|In vielen Städten ist es verboten, die Tauben zu füttern.|In many cities, feeding the pigeons is forbidden.|Em muitas cidades é proibido dar comida aos pombos."
            ),
            son = "Tuerm",
            secours = Ligne(
                "Den héijen Tuerm vun der Spuerkeess gesäit ee scho vu Wäitem.",
                "La haute tour de la Spuerkeess se voit de loin.|Den hohen Turm der Spuerkeess sieht man schon von Weitem.|You can see the tall tower of the Spuerkeess from afar.|A torre alta da Spuerkeess vê-se de longe."
            ),
            voisin = Ligne("d’Auer", "horloge|Uhr|clock|relógio"),
            trou = Question(
                "Scho vu Wäitem héiert een d’Gebimmels vun de ….",
                "On entend de loin le tintement des cloches.|Schon von Weitem hört man das Gebimmel der Glocken.|You can hear the ringing of the bells from afar.|Ouve-se ao longe o tocar dos sinos.",
                "Klacken", "Kazen", "Schinnen"
            ),
            savoir = Ligne(
                "Meng Auer geet op d’Sekonn.",
                "Ma montre est exacte à la seconde.|Meine Uhr geht auf die Sekunde genau.|My watch is accurate to the second.|O meu relógio está certo ao segundo."
            ),
            imprevu = Ligne("de Ballon", "ballon|Ballon|balloon|balão"),
            marque = Ligne("de Stär", "étoile|Stern|star|estrela"),
            lettres = Ligne("KLACK", "cloche|Glocke|bell|sino"),
            nuit = Ligne("d’Luucht", "lumière|Licht|light|luz"),
            hiver = NEIGE, jour = SOLEIL,
            reponse = Ligne("d’Musek", "musique|Musik|music|música"),
            devinette = Question("🕊️", "pigeon|Taube|pigeon|pombo", "d’Dauf", "d’Int", "d’Kaz"),
            motRare = Ligne("d’Gebimmels", "tintement|Gebimmel|ringing|tilintar"),
            histoire = listOf(
                Ligne(
                    "Ech géif gären eng Kéier mam Ballon iwwer d’Stad fléien.",
                    "J’aimerais bien survoler la ville en ballon, un jour.|Ich würde gern einmal mit dem Ballon über die Stadt fliegen.|I’d love to fly over the city in a balloon one day.|Gostava de um dia sobrevoar a cidade de balão."
                ),
                Ligne(
                    "Um Gebuertsdag hunn d’Kanner Ballonen opgeblosen.",
                    "Pour l’anniversaire, les enfants ont gonflé des ballons.|Am Geburtstag haben die Kinder Luftballons aufgeblasen.|On the birthday, the children blew up balloons.|No dia de anos, as crianças encheram balões."
                ),
                Ligne(
                    "Et ass eng kloer Nuecht, d’Stäre fénkelen um Himmel.",
                    "La nuit est claire, les étoiles scintillent dans le ciel.|Es ist eine klare Nacht, die Sterne funkeln am Himmel.|It is a clear night, the stars are twinkling in the sky.|Está uma noite clara, as estrelas cintilam no céu."
                )
            ),
            leurres = "EO",
            merveille = Ligne(
                "Mir ginn all Joer um Virowend vum Nationalfeierdag d’Freedefeier kucken.",
                "Chaque année, la veille de la fête nationale, nous allons voir le feu d’artifice.|Jedes Jahr schauen wir uns am Vorabend des Nationalfeiertags das Feuerwerk an.|Every year we go and watch the fireworks on the eve of the national holiday.|Todos os anos vamos ver o fogo de artifício na véspera do feriado nacional."
            )
        )

        private val HEICHUEWEN = Paroles(
            image = "🏭",
            enigme = "🔥",
            mot = Ligne("den Héichuewen", "haut-fourneau|Hochofen|blast furnace|alto-forno"),
            phrase = Ligne(
                "Mäi Papp huet 40 Joer laang op der Schmelz geschafft.",
                "Mon père a travaillé quarante ans à l’usine sidérurgique.|Mein Vater hat 40 Jahre lang im Stahlwerk gearbeitet.|My father worked at the steelworks for 40 years.|O meu pai trabalhou 40 anos na siderurgia."
            ),
            article = Question("… Héichuewen", null, "den", "de", "d’"),
            visite = Ligne(
                "Ier ech als Aarbechter op d’Gemeng koum, hunn ech op der Schmelz geschafft.",
                "Avant d’être ouvrier à la commune, je travaillais à l’usine sidérurgique.|Bevor ich als Arbeiter zur Gemeinde kam, habe ich im Stahlwerk gearbeitet.|Before I became a council worker, I worked at the steelworks.|Antes de ser operário na câmara, trabalhei na siderurgia."
            ),
            son = "Héichuewen",
            secours = Ligne(
                "Am Stolwierk gëtt nach ëmmer op Schichte geschafft.",
                "À l’aciérie, on travaille toujours en équipes.|Im Stahlwerk wird immer noch in Schichten gearbeitet.|They still work shifts at the steelworks.|Na aciaria ainda se trabalha por turnos."
            ),
            voisin = Ligne("den Damp", "fumée|Rauch|smoke|fumo"),
            trou = Question(
                "Et kënnt décke schwaarzen … aus dem Schaarschtech.",
                "Une épaisse fumée noire sort de la cheminée.|Aus dem Schornstein kommt dicker schwarzer Rauch.|Thick black smoke is coming out of the chimney.|Sai um fumo negro e espesso da chaminé.",
                "Damp", "Fësch", "Schnéi"
            ),
            savoir = Ligne(
                "Fréier gouf am Süde vum Land Äerz ofgebaut.",
                "Autrefois, on extrayait du minerai dans le sud du pays.|Früher wurde im Süden des Landes Erz abgebaut.|Ore used to be mined in the south of the country.|Antigamente extraía-se minério no sul do país."
            ),
            imprevu = Ligne("d’Häerz", "cœur|Herz|heart|coração"),
            marque = Ligne("d’Blumm", "fleur|Blume|flower|flor"),
            lettres = Ligne("FEIER", "feu|Feuer|fire|fogo"),
            nuit = Ligne("d’Hëtzt", "chaleur|Hitze|heat|calor"),
            hiver = NEIGE, jour = SOLEIL,
            reponse = Ligne("de Blëtz", "foudre|Blitz|lightning|relâmpago"),
            devinette = Question("🔨", "marteau|Hammer|hammer|martelo", "den Hummer", "den Helm", "den Hierscht"),
            motRare = Ligne("de Quonk", "étincelle|Funke|spark|faísca"),
            histoire = listOf(
                Ligne(
                    "De Schmadd huet Zaangen an Himmer an alle Gréissten.",
                    "Le forgeron a des pinces et des marteaux de toutes les tailles.|Der Schmied hat Zangen und Hämmer in allen Größen.|The blacksmith has tongs and hammers of every size.|O ferreiro tem tenazes e martelos de todos os tamanhos."
                ),
                Ligne(
                    "De Schmadd leet d’Eisen op den Amboss, fir et ze verschaffen.",
                    "Le forgeron pose le fer sur l’enclume pour le travailler.|Der Schmied legt das Eisen auf den Amboss, um es zu bearbeiten.|The blacksmith lays the iron on the anvil to work it.|O ferreiro põe o ferro na bigorna para o trabalhar."
                ),
                Ligne(
                    "Wann de Schmadd mam Hummer op dat gliddegt Eisen heet, fléien d’Quonken.",
                    "Quand le forgeron frappe le fer rouge avec son marteau, les étincelles volent.|Wenn der Schmied mit dem Hammer auf das glühende Eisen schlägt, fliegen die Funken.|When the blacksmith strikes the red-hot iron with his hammer, the sparks fly.|Quando o ferreiro bate com o martelo no ferro em brasa, saltam faíscas."
                )
            ),
            leurres = "AO",
            merveille = Ligne(
                "Fréier sinn d’Zich mat Damp gefuer.",
                "Autrefois, les trains roulaient à la vapeur.|Früher fuhren die Züge mit Dampf.|Trains used to run on steam.|Antigamente os comboios andavam a vapor."
            )
        )
    }
}
