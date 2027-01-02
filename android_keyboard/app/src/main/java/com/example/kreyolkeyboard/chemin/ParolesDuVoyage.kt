package com.example.kreyolkeyboard.chemin

import com.example.kreyolkeyboard.chemin.Paroles.Ligne
import com.example.kreyolkeyboard.chemin.Paroles.Question

/**
 * Ce qu'ont à dire les bateaux, la cascade, les maisons et les bêtes de la
 * planche. Mêmes règles que dans [Paroles], et le même test les relit.
 *
 * La bête endormie ou absente ne se tient pas : les lignes de nuit ou d'hiver
 * d'un animal d'été ne servent que si le calendrier change un jour.
 */
internal object ParolesDuVoyage {

    private val NEIGE = Ligne("de Schnéi", "neige|Schnee|snow|neve")
    private val SOLEIL = Ligne("d’Sonn", "soleil|Sonne|sun|sol")
    private val LUNE = Ligne("de Mound", "lune|Mond|moon|lua")
    private val GLACE = Ligne("d’Äis", "glace|Eis|ice|gelo")
    private val NUAGE = Ligne("d’Wollek", "nuage|Wolke|cloud|nuvem")
    private val VENT = Ligne("de Wand", "vent|Wind|wind|vento")

    val PENICHE = Paroles(
        image = "🚢",
        mot = Ligne("d’Schëff", "bateau|Schiff|ship|navio"),
        phrase = Ligne(
            "D’Touristen hunn am Hafen de Schëffer nogekuckt.",
            "Au port, les touristes ont regardé passer les bateaux.|Die Touristen haben im Hafen den Schiffen nachgeschaut.|The tourists watched the ships go by in the harbour.|Os turistas ficaram no porto a ver passar os navios."
        ),
        article = Question("… Schëff", null, "d’", "de", "den"),
        visite = Ligne(
            "Mäi Cousin ass Matrous op engem grousse Schëff.",
            "Mon cousin est matelot sur un grand bateau.|Mein Cousin ist Matrose auf einem großen Schiff.|My cousin is a sailor on a big ship.|O meu primo é marinheiro num grande navio."
        ),
        son = "Schëff",
        secours = Ligne(
            "Am Hafen hu mer dat charakteristescht Tute vun de Schëffer héieren.",
            "Au port, nous avons entendu la corne si reconnaissable des bateaux.|Im Hafen haben wir das charakteristische Tuten der Schiffe gehört.|In the harbour we heard the unmistakable hooting of the ships.|No porto ouvimos o apito característico dos navios."
        ),
        voisin = Ligne("den Hafen", "port|Hafen|port|porto"),
        trou = Question(
            "D’Schëff huet virum Hafen den … geworf.",
            "Le bateau a jeté l’ancre devant le port.|Das Schiff hat vor dem Hafen den Anker geworfen.|The ship dropped anchor outside the harbour.|O navio lançou a âncora à entrada do porto.",
            "Anker", "Ballon", "Hummer"
        ),
        savoir = Ligne(
            "D’Containere si mam Kran vum Schëff gehuewe ginn.",
            "Les conteneurs ont été soulevés du bateau avec la grue.|Die Container wurden mit dem Kran vom Schiff gehoben.|The containers were lifted off the ship by crane.|Os contentores foram retirados do navio com a grua."
        ),
        imprevu = Ligne("d’Wäsch", "lessive|Wäsche|laundry|roupa"),
        marque = Ligne("de Fändel", "drapeau|Fahne|flag|bandeira"),
        lettres = Ligne("SCHËFF", "bateau|Schiff|ship|navio"),
        nuit = Ligne("d’Luucht", "lumière|Licht|light|luz"),
        hiver = NEIGE,
        jour = Ligne("d’Méiw", "mouette|Möwe|seagull|gaivota"),
        reponse = Ligne("d’Well", "vague|Welle|wave|onda"),
        devinette = Question("⚓", "ancre|Anker|anchor|âncora", "den Anker", "den Aascht", "den Apel"),
        motRare = Ligne("de Matrous", "matelot|Matrose|sailor|marinheiro"),
        histoire = listOf(
            Ligne(
                "Den Equipage huet dat ganzt Schëff misse botzen.",
                "L’équipage a dû nettoyer tout le bateau.|Die Mannschaft musste das ganze Schiff putzen.|The crew had to clean the whole ship.|A tripulação teve de limpar o navio inteiro."
            ),
            Ligne(
                "D’Schëff huet getut, wéi et an den Hafen eragefuer ass.",
                "Le bateau a fait sonner sa corne en entrant au port.|Das Schiff tutete, als es in den Hafen einfuhr.|The ship hooted as it came into the harbour.|O navio apitou ao entrar no porto."
            ),
            Ligne(
                "Eng Stonn no der Landung sinn d’Passagéier vum Schëff erofkomm.",
                "Une heure après l’accostage, les passagers sont descendus du bateau.|Eine Stunde nach der Landung kamen die Passagiere vom Schiff herunter.|An hour after landing, the passengers came off the ship.|Uma hora depois da chegada, os passageiros desceram do navio."
            )
        ),
        leurres = "AI",
        merveille = Ligne(
            "Op eiser Croisière krute mer Walen an Delfinen ze gesinn.",
            "Pendant notre croisière, nous avons pu voir des baleines et des dauphins.|Auf unserer Kreuzfahrt bekamen wir Wale und Delfine zu sehen.|On our cruise we got to see whales and dolphins.|No nosso cruzeiro conseguimos ver baleias e golfinhos."
        )
    )

    val BATEAU = Paroles(
        image = "⛵",
        mot = Ligne("d’Boot", "petit bateau|Boot|boat|barco"),
        phrase = Ligne(
            "Mir si bis op d’Insel gepaddelt.",
            "Nous avons pagayé jusqu’à l’île.|Wir sind bis zur Insel gepaddelt.|We paddled all the way to the island.|Remámos até à ilha."
        ),
        article = Question("… Boot", null, "d’", "de", "den"),
        visite = Ligne(
            "D’Frell huet un der Aangel gezappelt.",
            "La truite gigotait au bout de la ligne.|Die Forelle zappelte an der Angel.|The trout was wriggling on the line.|A truta debatia-se na cana."
        ),
        son = "Boot",
        secours = Ligne(
            "Wien huet d’Boot lassgebonnen?",
            "Qui a détaché le bateau ?|Wer hat das Boot losgebunden?|Who untied the boat?|Quem soltou o barco?"
        ),
        voisin = Ligne("de Fëscher", "pêcheur|Fischer|fisherman|pescador"),
        trou = Question(
            "Bei där Course däerf all Boot nëmmen ee … opzéien.",
            "Dans cette course, chaque bateau ne peut hisser qu’une voile.|Bei diesem Rennen darf jedes Boot nur ein Segel setzen.|In this race each boat may only hoist one sail.|Nesta corrida, cada barco só pode içar uma vela.",
            "Seegel", "Fënster", "Päerd"
        ),
        savoir = Ligne(
            "De Mound huet Afloss op d’Stréimung vum Mier.",
            "La lune a une influence sur les courants marins.|Der Mond hat Einfluss auf die Meeresströmung.|The moon influences the currents of the sea.|A lua influencia as correntes do mar."
        ),
        imprevu = Ligne("d’Fläsch", "bouteille|Flasche|bottle|garrafa"),
        marque = Ligne("de Rettungsrank", "bouée de sauvetage|Rettungsring|lifebuoy|boia de salvação"),
        lettres = Ligne("BOOT", "petit bateau|Boot|boat|barco"),
        nuit = LUNE, hiver = GLACE, jour = SOLEIL,
        reponse = Ligne("d’Seegel", "voile|Segel|sail|vela"),
        devinette = Question("🏝️", "île|Insel|island|ilha", "d’Insel", "d’Spann", "d’Musek"),
        motRare = Ligne("rudderen", "ramer|rudern|to row|remar"),
        histoire = listOf(
            Ligne(
                "Haut ass net genuch Wand fir ze seegelen.",
                "Aujourd’hui, il n’y a pas assez de vent pour faire de la voile.|Heute ist nicht genug Wind zum Segeln.|There isn’t enough wind for sailing today.|Hoje não há vento suficiente para velejar."
            ),
            Ligne(
                "D’Fëscher hunn d’Aangel ausgeworf.",
                "Les pêcheurs ont lancé leur ligne.|Die Fischer haben die Angel ausgeworfen.|The fishermen cast their line.|Os pescadores lançaram a linha."
            ),
            Ligne(
                "De Fëscher huet grouss gekuckt, wéi en deen décke Baarf un der Aangel hat.",
                "Le pêcheur a ouvert de grands yeux en voyant la grosse perche au bout de sa ligne.|Der Angler machte große Augen, als er den dicken Barsch an der Angel hatte.|The angler stared wide-eyed at the big perch on his line.|O pescador arregalou os olhos ao ver a grande perca na sua cana."
            )
        ),
        leurres = "AE",
        merveille = Ligne(
            "A mengem Dram koum en Ongeheier aus engem Weier gekroch.",
            "Dans mon rêve, un monstre sortait d’un étang.|In meinem Traum kroch ein Ungeheuer aus einem Weiher.|In my dream a monster came crawling out of a pond.|No meu sonho, um monstro saía de um lago."
        )
    )

    val CASCADE = Paroles(
        image = "💦",
        enigme = "🐸",
        mot = Ligne("de Waasserfall", "cascade|Wasserfall|waterfall|cascata"),
        phrase = Ligne(
            "Op eiser Rees hu mir e gewaltege Waasserfall gesinn.",
            "Pendant notre voyage, nous avons vu une immense cascade.|Auf unserer Reise haben wir einen gewaltigen Wasserfall gesehen.|On our trip we saw an enormous waterfall.|Na nossa viagem vimos uma cascata enorme."
        ),
        article = Question("… Waasserfall", null, "de", "den", "d’"),
        visite = Ligne(
            "Et huet zerguttst geplatscht, wéi den décke Steen an d’Waasser gefall ass.",
            "Ça a fait un énorme plouf quand la grosse pierre est tombée dans l’eau.|Es hat gewaltig geplatscht, als der dicke Stein ins Wasser fiel.|There was a mighty splash when the big stone fell into the water.|Foi um grande chape quando a pedra enorme caiu à água."
        ),
        son = "Waasserfall",
        secours = Ligne(
            "D’Gedauschs vum Waasserfall war esou haart, datt ee säin eegent Wuert bal net verstanen huet.",
            "La cascade faisait un tel bruit qu’on ne s’entendait presque plus parler.|Das Rauschen des Wasserfalls war so laut, dass man sein eigenes Wort kaum verstand.|The roar of the waterfall was so loud you could barely hear yourself speak.|O barulho da cascata era tanto que mal nos ouvíamos a falar."
        ),
        voisin = Ligne("de Steen", "pierre|Stein|stone|pedra"),
        trou = Question(
            "D’Kanner hunn d’Faarwe vum … bewonnert.",
            "Les enfants ont admiré les couleurs de l’arc-en-ciel.|Die Kinder haben die Farben des Regenbogens bewundert.|The children admired the colours of the rainbow.|As crianças admiraram as cores do arco-íris.",
            "Reebou", "Hummer", "Noper"
        ),
        savoir = Ligne(
            "D’Waasserdrëpsen hielegen de Steen ëmmer méi aus.",
            "Les gouttes d’eau creusent la pierre de plus en plus.|Die Wassertropfen höhlen den Stein immer mehr aus.|The drops of water hollow out the stone more and more.|As gotas de água vão escavando a pedra cada vez mais."
        ),
        imprevu = Ligne("de Schatz", "trésor|Schatz|treasure|tesouro"),
        marque = Ligne("de Fräsch", "grenouille|Frosch|frog|rã"),
        lettres = Ligne("FRÄSCH", "grenouille|Frosch|frog|rã"),
        nuit = LUNE,
        hiver = Ligne("den Äiszapp", "stalactite de glace|Eiszapfen|icicle|pingente de gelo"),
        jour = Ligne("de Reebou", "arc-en-ciel|Regenbogen|rainbow|arco-íris"),
        reponse = Ligne("den Niwwel", "brouillard|Nebel|fog|nevoeiro"),
        devinette = Question("💧", "goutte|Tropfen|drop|gota", "d’Drëps", "d’Dauf", "d’Schinn"),
        motRare = Ligne("platschen", "faire plouf|platschen|to splash|chapinhar"),
        histoire = listOf(
            Ligne(
                "An eisem Weier läichen ëmmer Fräschen.",
                "Des grenouilles viennent toujours pondre dans notre étang.|In unserem Weiher laichen immer Frösche.|Frogs always spawn in our pond.|No nosso lago há sempre rãs a desovar."
            ),
            Ligne(
                "D’Gequaaks vun de Fräsche war hënt immens haart.",
                "Cette nuit, les grenouilles coassaient drôlement fort.|Das Gequake der Frösche war heute Nacht unheimlich laut.|The croaking of the frogs was terribly loud last night.|Esta noite o coaxar das rãs foi mesmo alto."
            ),
            Ligne(
                "De Fräsch frësst Insekten.",
                "La grenouille mange des insectes.|Der Frosch frisst Insekten.|The frog eats insects.|A rã come insetos."
            )
        ),
        leurres = "EO",
        merveille = Ligne(
            "De Prënz ass vum Hexemeeschter an e Steen verwandelt ginn.",
            "Le prince a été changé en pierre par le sorcier.|Der Prinz wurde vom Hexenmeister in einen Stein verwandelt.|The prince was turned to stone by the wizard.|O príncipe foi transformado em pedra pelo feiticeiro."
        )
    )

    val MAISON = Paroles(
        image = "🏠",
        mot = Ligne("d’Haus", "maison|Haus|house|casa"),
        phrase = Ligne(
            "Dat Gehummers a Geklapps am Haus huet ee bis op de Späicher héieren.",
            "Les coups de marteau s’entendaient dans la maison jusqu’au grenier.|Das Gehämmer und Geklopfe im Haus hörte man bis auf den Speicher.|You could hear the hammering and banging in the house right up to the attic.|As marteladas ouviam-se na casa até ao sótão."
        ),
        article = Question("… Haus", null, "d’", "de", "den"),
        visite = Ligne(
            "D’Kaz sëtzt virun der Fënster ze miauen.",
            "Le chat est assis devant la fenêtre et miaule.|Die Katze sitzt vor dem Fenster und miaut.|The cat is sitting at the window, miaowing.|O gato está sentado à janela a miar."
        ),
        son = "Haus",
        secours = Ligne(
            "Dem Noper säi Kueder huet en Halsband mat enger Schell.",
            "Le matou du voisin a un collier avec une clochette.|Der Kater des Nachbarn hat ein Halsband mit einem Glöckchen.|The neighbour’s tomcat has a collar with a bell.|O gato do vizinho tem uma coleira com um guizo."
        ),
        voisin = Ligne("den Noper", "voisin|Nachbar|neighbour|vizinho"),
        trou = Question(
            "Dem Noper säin … huet eng Schank an eisem Gaart ausgebuddelt.",
            "Le chien du voisin a déterré un os dans notre jardin.|Der Hund des Nachbarn hat in unserem Garten einen Knochen ausgebuddelt.|The neighbour’s dog dug up a bone in our garden.|O cão do vizinho desenterrou um osso no nosso jardim.",
            "Hond", "Auto", "Daach"
        ),
        savoir = Ligne(
            "De Storch huet sech en Nascht um Kamäi gebaut.",
            "La cigogne a fait son nid sur la cheminée.|Der Storch hat sich auf dem Kamin ein Nest gebaut.|The stork has built a nest on the chimney.|A cegonha fez o ninho na chaminé."
        ),
        imprevu = Ligne("de Geescht", "fantôme|Gespenst|ghost|fantasma"),
        marque = Ligne("de Storch", "cigogne|Storch|stork|cegonha"),
        lettres = Ligne("HAUS", "maison|Haus|house|casa"),
        nuit = Ligne("d’Luucht", "lumière|Licht|light|luz"),
        hiver = Ligne("de Schnéimännchen", "bonhomme de neige|Schneemann|snowman|boneco de neve"),
        jour = SOLEIL,
        reponse = Ligne("de Kuch", "gâteau|Kuchen|cake|bolo"),
        devinette = Question("🔑", "clé|Schlüssel|key|chave", "de Schlëssel", "de Schnéi", "de Fësch"),
        motRare = Ligne("de Leeëndecker", "couvreur|Dachdecker|roofer|telhador"),
        histoire = listOf(
            Ligne(
                "Elo just ass eng Maus ënner de Schaf gehuscht.",
                "Une souris vient de filer sous l’armoire.|Gerade eben ist eine Maus unter den Schrank gehuscht.|A mouse has just scurried under the cupboard.|Um rato acabou de fugir para debaixo do armário."
            ),
            Ligne(
                "D’Kaz huet eng Maus gefaangen.",
                "Le chat a attrapé une souris.|Die Katze hat eine Maus gefangen.|The cat has caught a mouse.|O gato apanhou um rato."
            ),
            Ligne(
                "D’Maus ass der Kaz am leschten Ament entwëscht.",
                "La souris a échappé au chat au dernier moment.|Die Maus ist der Katze im letzten Moment entwischt.|The mouse got away from the cat at the last moment.|O rato escapou ao gato no último momento."
            )
        ),
        leurres = "EI",
        merveille = Ligne(
            "Munchmol dreemen ech, ech kéint fléien.",
            "Parfois, je rêve que je peux voler.|Manchmal träume ich, ich könnte fliegen.|Sometimes I dream I can fly.|Às vezes sonho que consigo voar."
        )
    )

    val BUSE = Paroles(
        image = "🦅",
        mot = Ligne("de Bussar", "buse|Bussard|buzzard|águia-d’asa-redonda"),
        phrase = Ligne(
            "D’Aadler profitéiere vun der Thermik fir ze seegelen.",
            "Les aigles profitent des courants chauds pour planer.|Die Adler nutzen die Thermik zum Segeln.|Eagles use warm air currents to glide.|As águias aproveitam o ar quente para planar."
        ),
        article = Question("… Bussar", null, "de", "den", "d’"),
        visite = Ligne(
            "Hanner der Heck sëtzt en Hues.",
            "Il y a un lièvre derrière la haie.|Hinter der Hecke sitzt ein Hase.|There is a hare behind the hedge.|Está uma lebre atrás da sebe."
        ),
        son = "Bussar",
        secours = Ligne(
            "Wéi laang bréien d’Bussaren?",
            "Combien de temps couvent les buses ?|Wie lange brüten die Bussarde?|How long do buzzards sit on their eggs?|Quanto tempo chocam as águias-d’asa-redonda?"
        ),
        voisin = Ligne("den Aadler", "aigle|Adler|eagle|águia"),
        trou = Question(
            "De … huet hënt en Hong geholl.",
            "Cette nuit, le renard a emporté une poule.|Der Fuchs hat heute Nacht ein Huhn geholt.|The fox took a hen last night.|Esta noite a raposa levou uma galinha.",
            "Fuuss", "Kuch", "Bus"
        ),
        savoir = Ligne(
            "D’Aadlere gehéieren zu de Gräifvullen.",
            "Les aigles font partie des rapaces.|Die Adler gehören zu den Greifvögeln.|Eagles are birds of prey.|As águias são aves de rapina."
        ),
        imprevu = Ligne("de Fliger", "avion|Flugzeug|plane|avião"),
        marque = Ligne("d’Fieder", "plume|Feder|feather|pena"),
        lettres = Ligne("AADLER", "aigle|Adler|eagle|águia"),
        nuit = LUNE, hiver = NEIGE, jour = NUAGE, reponse = VENT,
        devinette = Question("🐇", "lièvre, lapin|Hase|hare, rabbit|lebre, coelho", "den Hues", "den Helm", "den Hierscht"),
        motRare = Ligne("de Gräifvull", "rapace|Greifvogel|bird of prey|ave de rapina"),
        histoire = listOf(
            Ligne(
                "Mäi Brudder huet déi eenzel Deeler vum Draach zesummegeklieft.",
                "Mon frère a collé les morceaux du cerf-volant.|Mein Bruder hat die einzelnen Teile des Drachens zusammengeklebt.|My brother glued the pieces of the kite together.|O meu irmão colou as peças do papagaio de papel."
            ),
            Ligne(
                "Haut si gënschteg Wiederkonditiounen, fir mam Draach ze fléien.",
                "Aujourd’hui, le temps est idéal pour faire du cerf-volant.|Heute sind günstige Wetterbedingungen, um Drachen steigen zu lassen.|Today is good weather for flying a kite.|Hoje está bom tempo para lançar o papagaio de papel."
            ),
            Ligne(
                "De Papp geet mat de Kanner op d’Wiss mam Draach fléien.",
                "Le papa emmène les enfants au pré faire du cerf-volant.|Der Vater geht mit den Kindern auf die Wiese Drachen steigen lassen.|The father is taking the children to the meadow to fly the kite.|O pai vai com as crianças ao prado lançar o papagaio de papel."
            )
        ),
        leurres = "IO",
        merveille = Ligne(
            "An der Mythologie ass den Draach eng Haaptfigur.",
            "Dans la mythologie, le dragon est un personnage central.|In der Mythologie ist der Drache eine Hauptfigur.|In mythology, the dragon is a central figure.|Na mitologia, o dragão é uma figura central."
        )
    )

    val MARTIN = Paroles(
        image = "🐦",
        mot = Ligne("den Äisvull", "martin-pêcheur|Eisvogel|kingfisher|guarda-rios"),
        phrase = Ligne(
            "Am Fréijoer héiert ee mueres d’Vullen nees päifen.",
            "Au printemps, on entend de nouveau les oiseaux siffler le matin.|Im Frühling hört man morgens die Vögel wieder pfeifen.|In spring you can hear the birds singing again in the morning.|Na primavera voltam a ouvir-se os pássaros de manhã."
        ),
        article = Question("… Äisvull", null, "den", "de", "d’"),
        visite = Ligne(
            "Dat Gewässer ass voller Fësch.",
            "Il y a plein de poissons dans cette eau.|Dieses Gewässer ist voller Fische.|This water is full of fish.|Esta água está cheia de peixes."
        ),
        son = "Äisvull",
        secours = Ligne(
            "Wéi laang bréien d’Äisvullen?",
            "Combien de temps couvent les martins-pêcheurs ?|Wie lange brüten die Eisvögel?|How long do kingfishers sit on their eggs?|Quanto tempo chocam os guarda-rios?"
        ),
        voisin = Ligne("de Vull", "oiseau|Vogel|bird|pássaro"),
        trou = Question(
            "De Vull huet sech e … gebrach.",
            "L’oiseau s’est cassé une aile.|Der Vogel hat sich einen Flügel gebrochen.|The bird has broken a wing.|O pássaro partiu uma asa.",
            "Flillek", "Ticket", "Kuch"
        ),
        savoir = Ligne(
            "Den Untert erkennt een u senge faarwege Fiederen.",
            "On reconnaît le canard mâle à ses plumes colorées.|Den Erpel erkennt man an seinen bunten Federn.|You can tell a drake by his colourful feathers.|Reconhece-se o pato macho pelas penas coloridas."
        ),
        imprevu = Ligne("d’Seefeblos", "bulle de savon|Seifenblase|soap bubble|bola de sabão"),
        marque = Ligne("den Aascht", "branche|Ast|branch|ramo"),
        lettres = Ligne("VULL", "oiseau|Vogel|bird|pássaro"),
        nuit = LUNE, hiver = GLACE, jour = SOLEIL,
        reponse = Ligne("d’Musek", "musique|Musik|music|música"),
        devinette = Question("🥚", "œuf|Ei|egg|ovo", "d’Ee", "d’Eil", "d’Int"),
        motRare = Ligne("den Ornitholog", "ornithologue|Ornithologe|ornithologist|ornitólogo"),
        histoire = listOf(
            Ligne(
                "Den Ornitholog huet d’Vullen an hirem Nascht beobacht.",
                "L’ornithologue a observé les oiseaux dans leur nid.|Der Ornithologe hat die Vögel in ihrem Nest beobachtet.|The ornithologist watched the birds in their nest.|O ornitólogo observou os pássaros no ninho."
            ),
            Ligne(
                "Ech kann d’Vullen um Fluch ënnerscheeden.",
                "Je sais distinguer les oiseaux à leur vol.|Ich kann die Vögel am Flug unterscheiden.|I can tell birds apart by the way they fly.|Sei distinguir os pássaros pelo voo."
            ),
            Ligne(
                "Den Héngerdéif breet seng Flilleken aus a flitt fort.",
                "Le milan déploie ses ailes et s’envole.|Der Milan breitet seine Flügel aus und fliegt davon.|The kite spreads its wings and flies away.|O milhafre abre as asas e vai-se embora."
            )
        ),
        leurres = "IA",
        merveille = Ligne(
            "Wousst du, datt de Kolibri bis zu achtzegmol an der Sekonn ka mat de Flilleke schloen?",
            "Savais-tu que le colibri peut battre des ailes jusqu’à quatre-vingts fois par seconde ?|Wusstest du, dass der Kolibri bis zu achtzigmal in der Sekunde mit den Flügeln schlagen kann?|Did you know that a hummingbird can beat its wings up to eighty times a second?|Sabias que o beija-flor pode bater as asas até oitenta vezes por segundo?"
        )
    )

    val DEMOISELLE = Paroles(
        image = "🌿",
        enigme = "🕷️",
        mot = Ligne("d’Waasserjoffer", "libellule|Libelle|dragonfly|libélula"),
        phrase = Ligne(
            "Am Summer gesäit ee bei eisem Weier vill Waasserjofferen.",
            "En été, on voit beaucoup de libellules près de notre étang.|Im Sommer sieht man an unserem Weiher viele Libellen.|In summer you see lots of dragonflies at our pond.|No verão veem-se muitas libélulas junto ao nosso lago."
        ),
        article = Question("… Waasserjoffer", null, "d’", "de", "den"),
        visite = Ligne(
            "D’Spann huet schonn e puer Mécken an hirem Netz gefaangen.",
            "L’araignée a déjà attrapé quelques mouches dans sa toile.|Die Spinne hat schon ein paar Mücken in ihrem Netz gefangen.|The spider has already caught a few flies in its web.|A aranha já apanhou umas moscas na teia."
        ),
        son = "Waasserjoffer",
        secours = Ligne(
            "Beim Weier gesäit ee vill Libellen.",
            "Près de l’étang, on voit beaucoup de libellules.|Am Weiher sieht man viele Libellen.|You see lots of dragonflies by the pond.|Junto ao lago veem-se muitas libélulas."
        ),
        voisin = Ligne("de Weier", "étang|Weiher|pond|lago"),
        trou = Question(
            "Beim Weier quaken d’….",
            "Près de l’étang, les grenouilles coassent.|Am Weiher quaken die Frösche.|The frogs are croaking by the pond.|Junto ao lago coaxam as rãs.",
            "Fräschen", "Kazen", "Klacken"
        ),
        savoir = Ligne(
            "Krabbeldéiere fënnt een dacks ënner Steng a Blieder.",
            "On trouve souvent des petites bêtes sous les pierres et les feuilles.|Krabbeltiere findet man oft unter Steinen und Blättern.|Creepy-crawlies are often found under stones and leaves.|Encontram-se muitas vezes bichinhos debaixo de pedras e folhas."
        ),
        imprevu = Ligne("den Helikopter", "hélicoptère|Hubschrauber|helicopter|helicóptero"),
        marque = Ligne("d’Séirous", "nénuphar|Seerose|water lily|nenúfar"),
        lettres = Ligne("SPANN", "araignée|Spinne|spider|aranha"),
        nuit = LUNE, hiver = GLACE, jour = SOLEIL, reponse = VENT,
        devinette = Question("🐸", "grenouille|Frosch|frog|rã", "de Fräsch", "de Fändel", "de Fësch"),
        motRare = Ligne("d’Libell", "libellule|Libelle|dragonfly|libélula"),
        histoire = listOf(
            Ligne(
                "Am Märchen huet eng béis Fee d’Prinzessin verhext.",
                "Dans le conte, une méchante fée a ensorcelé la princesse.|Im Märchen hat eine böse Fee die Prinzessin verhext.|In the fairy tale a wicked fairy put a spell on the princess.|No conto, uma fada má enfeitiçou a princesa."
            ),
            Ligne(
                "An der Geschicht gëtt de Prënz vun enger béiser Fee verzaubert.",
                "Dans l’histoire, le prince est envoûté par une méchante fée.|In der Geschichte wird der Prinz von einer bösen Fee verzaubert.|In the story the prince is bewitched by a wicked fairy.|Na história, o príncipe é encantado por uma fada má."
            ),
            Ligne(
                "An deem Märche gëtt déi verwonsche Prinzessin duerch de Kuss vun engem Prënz erléist.",
                "Dans ce conte, la princesse ensorcelée est délivrée par le baiser d’un prince.|In diesem Märchen wird die verwunschene Prinzessin durch den Kuss eines Prinzen erlöst.|In this fairy tale the enchanted princess is freed by a prince’s kiss.|Neste conto, a princesa enfeitiçada é libertada pelo beijo de um príncipe."
            )
        ),
        leurres = "EO",
        merveille = Ligne(
            "Eng Fee huet him am Dram dräi Wënsch erfëllt.",
            "En rêve, une fée a exaucé trois de ses vœux.|Eine Fee hat ihm im Traum drei Wünsche erfüllt.|In a dream, a fairy granted him three wishes.|Em sonhos, uma fada concedeu-lhe três desejos."
        )
    )

    val PAPILLON = Paroles(
        image = "🦋",
        enigme = "🐛",
        mot = Ligne("de Päiperlek", "papillon|Schmetterling|butterfly|borboleta"),
        phrase = Ligne(
            "Am Summer hu mer de Gaart voller Päiperleken.",
            "En été, notre jardin est plein de papillons.|Im Sommer haben wir den Garten voller Schmetterlinge.|In summer our garden is full of butterflies.|No verão temos o jardim cheio de borboletas."
        ),
        article = Question("… Päiperlek", null, "de", "den", "d’"),
        visite = Ligne(
            "Aus de Raupe gi Päiperleken.",
            "Les chenilles deviennent des papillons.|Aus den Raupen werden Schmetterlinge.|Caterpillars turn into butterflies.|As lagartas transformam-se em borboletas."
        ),
        son = "Päiperlek",
        secours = Ligne(
            "De Päiperlek huet laang Füler.",
            "Le papillon a de longues antennes.|Der Schmetterling hat lange Fühler.|The butterfly has long feelers.|A borboleta tem antenas compridas."
        ),
        voisin = Ligne("d’Blumm", "fleur|Blume|flower|flor"),
        trou = Question(
            "Am Bongert summen d’….",
            "Dans le verger, les abeilles bourdonnent.|Im Obstgarten summen die Bienen.|The bees are buzzing in the orchard.|No pomar zumbem as abelhas.",
            "Beien", "Schinnen", "Steng"
        ),
        savoir = Ligne(
            "Mat hirem laange Rüssel kommen d’Päiperleke gutt un den Nektar vum Wisekléi.",
            "Avec leur longue trompe, les papillons atteignent facilement le nectar du trèfle des prés.|Mit ihrem langen Rüssel kommen die Schmetterlinge gut an den Nektar des Wiesenklees.|With their long proboscis, butterflies easily reach the nectar of red clover.|Com a sua longa tromba, as borboletas chegam bem ao néctar do trevo."
        ),
        imprevu = Ligne("d’Bei", "abeille|Biene|bee|abelha"),
        marque = Ligne("d’Rous", "rose|Rose|rose|rosa"),
        lettres = Ligne("RAUP", "chenille|Raupe|caterpillar|lagarta"),
        nuit = LUNE, hiver = NEIGE, jour = SOLEIL,
        reponse = Ligne("d’Wiss", "pré|Wiese|meadow|prado"),
        devinette = Question("🍀", "trèfle|Klee|clover|trevo", "de Kléi", "de Kuch", "de Kapp"),
        motRare = Ligne("summen", "bourdonner|summen|to buzz|zumbir"),
        histoire = listOf(
            Ligne(
                "D’Raupen hunn de Kabes bis op d’Strénk gefriess.",
                "Les chenilles ont mangé le chou jusqu’au trognon.|Die Raupen haben den Kohl bis auf die Strünke gefressen.|The caterpillars ate the cabbage down to the stalks.|As lagartas comeram a couve até ao talo."
            ),
            Ligne(
                "D’Raupe waren esou gefréisseg, datt no e puer Deeg keen Heet méi am Gaart stoung.",
                "Les chenilles étaient si voraces qu’au bout de quelques jours il ne restait plus un chou au jardin.|Die Raupen waren so gefräßig, dass nach ein paar Tagen kein Kohlkopf mehr im Garten stand.|The caterpillars were so greedy that after a few days not one cabbage was left in the garden.|As lagartas eram tão gulosas que, ao fim de uns dias, já não havia uma couve na horta."
            ),
            Ligne(
                "De Raup verpoppt sech, fir kënnen e Päiperlek ze ginn.",
                "La chenille se change en chrysalide pour devenir papillon.|Die Raupe verpuppt sich, um ein Schmetterling werden zu können.|The caterpillar pupates so that it can become a butterfly.|A lagarta fecha-se no casulo para se tornar borboleta."
            )
        ),
        leurres = "EI",
        merveille = Ligne(
            "Eng Welt ouni Villercher, Beien a Bommelen ass net liewenswäert.",
            "Un monde sans oiseaux, sans abeilles et sans bourdons ne vaut pas la peine d’être vécu.|Eine Welt ohne Vögelchen, Bienen und Hummeln ist nicht lebenswert.|A world without birds, bees and bumblebees is not worth living in.|Um mundo sem passarinhos, abelhas e abelhões não vale a pena."
        )
    )

    val HIRONDELLE = Paroles(
        image = "🐦",
        enigme = "🌧️",
        mot = Ligne("d’Schmuewel", "hirondelle|Schwalbe|swallow|andorinha"),
        phrase = Ligne(
            "Wann d’Schmuewelen déif fléien, da gëtt et gewéinlech Reen.",
            "Quand les hirondelles volent bas, il va généralement pleuvoir.|Wenn die Schwalben tief fliegen, gibt es gewöhnlich Regen.|When swallows fly low, it usually means rain.|Quando as andorinhas voam baixo, costuma vir chuva."
        ),
        article = Question("… Schmuewel", null, "d’", "de", "den"),
        visite = Ligne(
            "D’Vullen hu mer schonn erëm den Daach vum Auto vollgeschass.",
            "Les oiseaux ont encore couvert de fientes le toit de ma voiture.|Die Vögel haben mir schon wieder das Autodach vollgemacht.|The birds have made a mess all over my car roof again.|Os pássaros voltaram a sujar-me o tejadilho do carro todo."
        ),
        son = "Schmuewel",
        secours = Ligne(
            "Wéi laang bréien d’Roudelzeg Schmuewelen?",
            "Combien de temps couvent les hirondelles rousselines ?|Wie lange brüten die Rötelschwalben?|How long do red-rumped swallows sit on their eggs?|Quanto tempo chocam as andorinhas-dáuricas?"
        ),
        voisin = Ligne("den Daach", "toit|Dach|roof|telhado"),
        trou = Question(
            "Huel däi … mat, et reent riichteran!",
            "Prends ton parapluie, il pleut à verse !|Nimm deinen Regenschirm mit, es regnet in Strömen!|Take your umbrella, it’s pouring!|Leva o guarda-chuva, está a chover a cântaros!",
            "Prabbeli", "Bett", "Fësch"
        ),
        savoir = Ligne(
            "Bei klorem Himmel gesäit een am Fréijoer Zuchvullen, déi vum Süden an den Norde fléien.",
            "Au printemps, par temps clair, on voit des oiseaux migrateurs voler du sud vers le nord.|Bei klarem Himmel sieht man im Frühling Zugvögel, die vom Süden in den Norden fliegen.|In spring, when the sky is clear, you can see migratory birds flying from south to north.|Na primavera, com céu limpo, veem-se aves migratórias a voar do sul para o norte."
        ),
        imprevu = Ligne("de Prabbeli", "parapluie|Regenschirm|umbrella|guarda-chuva"),
        marque = Ligne("den Drot", "fil|Draht|wire|fio"),
        lettres = Ligne("REEN", "pluie|Regen|rain|chuva"),
        nuit = LUNE, hiver = NEIGE, jour = NUAGE,
        reponse = Ligne("de Reen", "pluie|Regen|rain|chuva"),
        devinette = Question("✈️", "avion|Flugzeug|plane|avião", "de Fliger", "de Fändel", "de Fuuss"),
        motRare = Ligne("den Zuchvull", "oiseau migrateur|Zugvogel|migratory bird|ave migratória"),
        histoire = listOf(
            Ligne(
                "D’Passagéier mussen hir Wallissen op d’mannst eng Stonn virum Fluch anchecken.",
                "Les passagers doivent enregistrer leurs valises au moins une heure avant le vol.|Die Passagiere müssen ihre Koffer mindestens eine Stunde vor dem Flug einchecken.|Passengers must check in their luggage at least an hour before the flight.|Os passageiros têm de despachar as malas pelo menos uma hora antes do voo."
            ),
            Ligne(
                "Am Fliger sëtzen ech am léifsten iwwer dem Flillek.",
                "En avion, je préfère être assis au-dessus de l’aile.|Im Flugzeug sitze ich am liebsten über dem Flügel.|On a plane I like sitting over the wing best.|No avião, prefiro ir sentado por cima da asa."
            ),
            Ligne(
                "De Fliger ass pénktlech gelant.",
                "L’avion a atterri à l’heure.|Das Flugzeug ist pünktlich gelandet.|The plane landed on time.|O avião aterrou à hora certa."
            )
        ),
        leurres = "AO",
        merveille = Ligne(
            "Et ass mäin Dram, eng Kéier eng Weltrees ze maachen!",
            "Mon rêve, c’est de faire un jour le tour du monde !|Es ist mein Traum, einmal eine Weltreise zu machen!|It’s my dream to travel round the world one day!|O meu sonho é um dia dar a volta ao mundo!"
        )
    )

    val LUCIOLE = Paroles(
        image = "✨",
        enigme = "⭐",
        mot = Ligne("de Gehaansfénkelchen", "ver luisant|Glühwürmchen|glow-worm|pirilampo"),
        phrase = Ligne(
            "Am Summer fléien owes Gehaansfénkelcher duerch de Gaart hanner eisem Haus.",
            "L’été, le soir, des lucioles volent dans le jardin derrière notre maison.|Im Sommer fliegen abends Glühwürmchen durch den Garten hinter unserem Haus.|On summer evenings fireflies fly through the garden behind our house.|No verão, à noite, voam pirilampos pelo jardim atrás da nossa casa."
        ),
        article = Question("… Gehaansfénkelchen", null, "de", "den", "d’"),
        visite = Ligne(
            "De Kéiseker huet eng spatz Schnuff.",
            "Le hérisson a un museau pointu.|Der Igel hat eine spitze Schnauze.|The hedgehog has a pointed snout.|O ouriço tem um focinho pontiagudo."
        ),
        son = "Gehaansfénkelchen",
        secours = Ligne(
            "De 24. Juni ass Gehaansdag.",
            "Le 24 juin, c’est la Saint-Jean.|Der 24. Juni ist Johannistag.|The 24th of June is Midsummer Day.|O dia 24 de junho é dia de São João."
        ),
        voisin = Ligne("d’Nuecht", "nuit|Nacht|night|noite"),
        trou = Question(
            "D’Fliedermais orientéieren sech mat ….",
            "Les chauves-souris s’orientent grâce aux ultrasons.|Fledermäuse orientieren sich mit Ultraschall.|Bats find their way using ultrasound.|Os morcegos orientam-se por ultrassons.",
            "Ultraschall", "Schockela", "Musek"
        ),
        savoir = Ligne(
            "Déi gréisst Gefor fir de Kéiseker ass zu Lëtzebuerg net den Dachs oder den Uhu, mee den Autosverkéier.",
            "Au Luxembourg, le plus grand danger pour le hérisson n’est ni le blaireau ni le grand-duc, mais les voitures.|Die größte Gefahr für den Igel ist in Luxemburg nicht der Dachs oder der Uhu, sondern der Autoverkehr.|In Luxembourg the biggest danger for hedgehogs is not the badger or the eagle owl, but cars.|No Luxemburgo, o maior perigo para o ouriço não é o texugo nem o bufo-real, mas os carros."
        ),
        imprevu = Ligne("d’Fliedermaus", "chauve-souris|Fledermaus|bat|morcego"),
        marque = Ligne("d’Luucht", "lampe|Lampe|lamp|candeeiro"),
        lettres = Ligne("STÄR", "étoile|Stern|star|estrela"),
        nuit = Ligne("de Stär", "étoile|Stern|star|estrela"),
        hiver = NEIGE, jour = SOLEIL,
        reponse = Ligne("d’Liicht", "lumière|Licht|light|luz"),
        devinette = Question("🌙", "lune|Mond|moon|lua", "de Mound", "de Monni", "de Mantel"),
        motRare = Ligne("glënneren", "étinceler|funkeln|to twinkle|cintilar"),
        histoire = listOf(
            Ligne(
                "D’Stäre glënneren um Himmel.",
                "Les étoiles scintillent dans le ciel.|Die Sterne funkeln am Himmel.|The stars are twinkling in the sky.|As estrelas cintilam no céu."
            ),
            Ligne(
                "Deslescht owes ass eng Fliedermaus ronderëm eis Scheier geflunn.",
                "L’autre soir, une chauve-souris a volé autour de notre grange.|Neulich abends ist eine Fledermaus um unsere Scheune geflogen.|The other evening a bat flew round our barn.|Uma noite destas, um morcego voou à volta do nosso celeiro."
            ),
            Ligne(
                "D’Matten ëmschwäermen d’Lanter.",
                "Les papillons de nuit tournent autour de la lanterne.|Die Motten umschwärmen die Laterne.|The moths are swarming round the lantern.|As traças andam à volta da lanterna."
            )
        ),
        leurres = "EO",
        merveille = Ligne(
            "Schlof gutt an dreem schéin!",
            "Dors bien et fais de beaux rêves !|Schlaf gut und träum schön!|Sleep well and sweet dreams!|Dorme bem e tem bons sonhos!"
        )
    )
}
