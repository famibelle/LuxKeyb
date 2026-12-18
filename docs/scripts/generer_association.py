#!/usr/bin/env python3
"""Génère la page « L'association » en quatre langues.

    python docs/scripts/generer_association.py

Le français est la source (table FR ci-dessous) ; association-en.html,
association-de.html et association-pt.html sont produites avec la même
structure. Ne jamais modifier les quatre fichiers HTML à la main : changer les
textes ici, puis relancer.

Après l'AG qui modifie l'objet, remplacer la section « objet » par le nouvel
article 4, seulement une fois la modification déposée au RCS.
"""
from pathlib import Path

DOCS = Path(__file__).resolve().parent.parent
BASE = "https://famibelle.github.io/LuxKeyb/"
NB = "&nbsp;"

FICHIER = {"fr": "association.html", "en": "association-en.html",
           "de": "association-de.html", "pt": "association-pt.html"}
ACCUEIL = {"fr": "index.html", "en": "en.html", "de": "de.html", "pt": "pt.html"}
BOUTIQUE = {"fr": "precommande.html", "en": "precommande-en.html",
            "de": "precommande-de.html", "pt": "precommande-pt.html"}

T = {
    "fr": {
        "titre": "L'association · de Lëtzebuerger Clavier",
        "description": "De Lëtzebuerger Clavier est porté par LuxKeyb asbl, association sans but lucratif inscrite au RCS Luxembourg sous le numéro F16068 : sa mission, ses activités, comment la soutenir.",
        "accueil": "🏠 Accueil",
        "surtitre": "LuxKeyb asbl",
        "h1": "L'association",
        "chapo": "De Lëtzebuerger Clavier est porté par LuxKeyb asbl, une association sans but lucratif de droit luxembourgeois.",
        "qui_t": "Qui nous sommes",
        "qui": [
            f"LuxKeyb asbl est inscrite au Registre de commerce et des sociétés sous le numéro F16068 depuis le 14{NB}décembre 2026. Son siège est à Rambrouch. Elle est dirigée par deux administrateurs bénévoles.",
            f"Personne ne touche de part des bénéfices{NB}: tout ce que l'association reçoit reste dans le projet.",
        ],
        "objet_t": "Notre mission",
        "objet": f"LuxKeyb asbl promeut la langue et la culture luxembourgeoises, leur apprentissage et leur usage, comme outils d'inclusion, de diversité et de cohésion sociale. Pour cela, elle{NB}:",
        "objet_liste": [
            f"développe et diffuse des outils numériques gratuits et accessibles, comme ce clavier{NB};",
            f"propose des jeux, des animations et des ateliers, dans les communes, les bibliothèques et les structures d'accueil{NB};",
            f"mène des actions de médiation culturelle et favorise l'accès de tous à la culture luxembourgeoise{NB};",
            f"mène des actions de sensibilisation et de vivre-ensemble par la langue, notamment pour les personnes nouvellement arrivées{NB};",
            f"intervient auprès des entreprises et des organisations, dans le cadre de leurs politiques de diversité et d'inclusion{NB};",
            f"organise des rencontres, des conférences et des concours{NB};",
            "travaille avec les acteurs publics et privés qui partagent ce but.",
        ],
        "ouverture": "Parler luxembourgeois aide à trouver sa place au Luxembourg. L'association s'adresse à toutes celles et tous ceux qui vivent ou travaillent ici, quelles que soient leur langue maternelle, leur origine et leur niveau, du débutant à la personne qui veut retrouver une langue oubliée. Ses activités sont ouvertes à tous, sans discrimination.",
        "di_t": "Diversité et inclusion",
        "di": [
            f"L'association respecte l'égalité de traitement entre toutes les personnes. Elle ne fait aucune distinction fondée sur l'origine, la nationalité, la langue, le sexe, l'identité de genre, l'orientation sexuelle, l'âge, le handicap, l'état de santé, la religion ou les convictions. Elle est neutre sur le plan politique, philosophique et religieux.",
            f"Elle veille à rendre ses activités accessibles au plus grand nombre, notamment aux personnes en situation de handicap et à celles qui disposent de faibles ressources, par exemple en adaptant la participation aux frais. Le clavier, lui, est gratuit pour tous.",
            f"Elle travaille avec les communes et les institutions qui agissent pour le vivre-ensemble, et avec les entreprises et les organisations qui veulent faire de la langue un outil d'inclusion dans le cadre de leur politique de diversité.",
        ],
        "faire_t": "Ce que nous faisons",
        "faire": [
            ("Le clavier", "accueil", f"gratuit, il propose les mots luxembourgeois pendant que vous écrivez, met les accents à leur place et vous laisse dicter{NB};"),
            ("Le Wuertduell", "boutique", f"un jeu de cartes pour apprendre les mots en jouant, à deux ou en famille{NB};"),
            ("Des animations", None, "des ateliers et des stands dans les communes, les bibliothèques et les fêtes locales."),
        ],
        "soutenir_t": "Nous rejoindre ou nous soutenir",
        "soutenir": [
            "Les adhésions ouvriront bientôt. Vous pourrez alors devenir membre adhérent et soutenir l'action de l'association.",
            "Communes, institutions, entreprises et associations pourront bientôt nous proposer une animation, un partenariat ou un soutien.",
        ],
        "financer": "Pour financer son action, l'association peut vendre des jeux de cartes et des supports pédagogiques, et facturer des animations et des ateliers. Elle peut aussi recevoir des subventions et l'appui de mécènes et de partenaires, en particulier au titre de la culture, de la diversité et de l'inclusion. L'application reste gratuite, et toutes les recettes vont au projet.",
        "statuts_t": "Les statuts",
        "statuts": "Les statuts de l'association sont déposés au Registre de commerce et des sociétés. Ils sont consultables sur le site de Luxembourg Business Registers (<a href=\"https://www.lbr.lu\">lbr.lu</a>), sous le numéro F16068.",
        "pied": "LuxKeyb asbl · association sans but lucratif · RCS Luxembourg F16068 · siège à Rambrouch",
        "confidentialite": "Confidentialité",
        "theme": "Changer de thème",
        "langue": "Langue",
    },
    "en": {
        "titre": "The association · De Lëtzebuerger Clavier",
        "description": "De Lëtzebuerger Clavier is run by LuxKeyb asbl, a non-profit association registered with the Luxembourg Trade and Companies Register under number F16068: its mission, its activities, how to support it.",
        "accueil": "🏠 Home",
        "surtitre": "LuxKeyb asbl",
        "h1": "The association",
        "chapo": "De Lëtzebuerger Clavier is run by LuxKeyb asbl, a non-profit association under Luxembourg law.",
        "qui_t": "Who we are",
        "qui": [
            "LuxKeyb asbl has been registered with the Luxembourg Trade and Companies Register (RCS) under number F16068 since 14 December 2026. Its registered office is in Rambrouch. It is run by two volunteer board members.",
            "Nobody receives a share of the profits: everything the association receives stays in the project.",
        ],
        "objet_t": "Our mission",
        "objet": "LuxKeyb asbl promotes the Luxembourgish language and culture, their learning and their use, as tools for inclusion, diversity and social cohesion. To this end, it:",
        "objet_liste": [
            "develops and distributes free, accessible digital tools, such as this keyboard;",
            "offers games, activities and workshops in municipalities, libraries and community centres;",
            "carries out cultural mediation and helps everyone access Luxembourgish culture;",
            "runs awareness and living-together activities through the language, in particular for newcomers;",
            "works with companies and organisations as part of their diversity and inclusion policies;",
            "organises meetings, talks and competitions;",
            "works with public and private partners who share this goal.",
        ],
        "ouverture": "Speaking Luxembourgish helps people find their place in Luxembourg. The association is for everyone who lives or works here, whatever their mother tongue, background or level, from complete beginners to people who want to rediscover a language they have forgotten. Its activities are open to all, without discrimination.",
        "di_t": "Diversity and inclusion",
        "di": [
            "The association treats everyone equally. It makes no distinction based on origin, nationality, language, sex, gender identity, sexual orientation, age, disability, health, religion or beliefs. It is politically, philosophically and religiously neutral.",
            "It makes sure its activities are accessible to as many people as possible, in particular people with disabilities and people on low incomes, for example by adapting participation fees. The keyboard itself is free for everyone.",
            "It works with municipalities and institutions that promote living together, and with companies and organisations that want to make language a tool for inclusion as part of their diversity policy.",
        ],
        "faire_t": "What we do",
        "faire": [
            ("The keyboard", "accueil", "free, it suggests Luxembourgish words as you type, puts the accents in the right place and lets you dictate;"),
            ("Wuertduell", "boutique", "a card game to learn words while playing, for two or with the family;"),
            ("Activities", None, "workshops and stands in municipalities, libraries and local festivals."),
        ],
        "soutenir_t": "Join or support us",
        "soutenir": [
            "Membership will open soon. You will then be able to become a supporting member and back the association's work.",
            "Municipalities, institutions, companies and associations will soon be able to propose an activity, a partnership or support.",
        ],
        "financer": "To fund its work, the association may sell card games and learning materials, and charge for activities and workshops. It may also receive grants and the support of patrons and partners, in particular for culture, diversity and inclusion. The app remains free, and all income goes to the project.",
        "statuts_t": "The articles of association",
        "statuts": "The association's articles are filed with the Trade and Companies Register. They can be consulted on the Luxembourg Business Registers website (<a href=\"https://www.lbr.lu\">lbr.lu</a>) under number F16068.",
        "pied": "LuxKeyb asbl · non-profit association · RCS Luxembourg F16068 · registered office in Rambrouch",
        "confidentialite": "Privacy",
        "theme": "Change theme",
        "langue": "Language",
    },
    "de": {
        "titre": "Der Verein · De Lëtzebuerger Clavier",
        "description": "De Lëtzebuerger Clavier wird von LuxKeyb asbl getragen, einem gemeinnützigen Verein, eingetragen im Handels- und Gesellschaftsregister Luxemburg unter der Nummer F16068: Mission, Tätigkeiten, Unterstützung.",
        "accueil": "🏠 Startseite",
        "surtitre": "LuxKeyb asbl",
        "h1": "Der Verein",
        "chapo": "De Lëtzebuerger Clavier wird von LuxKeyb asbl getragen, einem gemeinnützigen Verein nach luxemburgischem Recht.",
        "qui_t": "Wer wir sind",
        "qui": [
            "LuxKeyb asbl ist seit dem 14. Dezember 2026 im Handels- und Gesellschaftsregister (RCS) unter der Nummer F16068 eingetragen. Der Sitz ist in Rambrouch. Der Verein wird von zwei ehrenamtlichen Vorstandsmitgliedern geleitet.",
            "Niemand erhält einen Anteil am Gewinn: Alles, was der Verein erhält, bleibt im Projekt.",
        ],
        "objet_t": "Unsere Mission",
        "objet": "LuxKeyb asbl fördert die luxemburgische Sprache und Kultur, ihr Erlernen und ihren Gebrauch, als Werkzeuge für Inklusion, Vielfalt und gesellschaftlichen Zusammenhalt. Dazu:",
        "objet_liste": [
            "entwickelt und verbreitet der Verein kostenlose, barrierearme digitale Werkzeuge wie diese Tastatur;",
            "bietet er Spiele, Aktionen und Workshops in Gemeinden, Bibliotheken und Betreuungseinrichtungen an;",
            "betreibt er Kulturvermittlung und erleichtert allen den Zugang zur luxemburgischen Kultur;",
            "führt er Sensibilisierungs- und Begegnungsaktionen rund um die Sprache durch, insbesondere für Neuankömmlinge;",
            "arbeitet er mit Unternehmen und Organisationen im Rahmen ihrer Diversitäts- und Inklusionspolitik;",
            "organisiert er Treffen, Vorträge und Wettbewerbe;",
            "arbeitet er mit öffentlichen und privaten Partnern zusammen, die dieses Ziel teilen.",
        ],
        "ouverture": "Luxemburgisch zu sprechen hilft, in Luxemburg seinen Platz zu finden. Der Verein richtet sich an alle, die hier leben oder arbeiten, unabhängig von Muttersprache, Herkunft und Niveau, vom Anfänger bis zu denen, die eine vergessene Sprache wiederfinden möchten. Seine Aktivitäten stehen allen offen, ohne Diskriminierung.",
        "di_t": "Vielfalt und Inklusion",
        "di": [
            "Der Verein behandelt alle Menschen gleich. Er unterscheidet nicht nach Herkunft, Staatsangehörigkeit, Sprache, Geschlecht, Geschlechtsidentität, sexueller Orientierung, Alter, Behinderung, Gesundheitszustand, Religion oder Weltanschauung. Er ist politisch, weltanschaulich und religiös neutral.",
            "Er achtet darauf, dass seine Aktivitäten möglichst vielen Menschen offenstehen, insbesondere Menschen mit Behinderung und Menschen mit geringem Einkommen, zum Beispiel durch angepasste Teilnahmebeiträge. Die Tastatur selbst ist für alle kostenlos.",
            "Er arbeitet mit Gemeinden und Institutionen zusammen, die sich für das Zusammenleben einsetzen, sowie mit Unternehmen und Organisationen, die die Sprache im Rahmen ihrer Diversitätspolitik zu einem Werkzeug der Inklusion machen wollen.",
        ],
        "faire_t": "Was wir tun",
        "faire": [
            ("Die Tastatur", "accueil", "kostenlos, schlägt sie beim Schreiben luxemburgische Wörter vor, setzt die Akzente richtig und lässt Sie diktieren;"),
            ("Wuertduell", "boutique", "ein Kartenspiel, um beim Spielen Wörter zu lernen, zu zweit oder mit der Familie;"),
            ("Aktionen", None, "Workshops und Stände in Gemeinden, Bibliotheken und auf lokalen Festen."),
        ],
        "soutenir_t": "Mitmachen oder unterstützen",
        "soutenir": [
            "Die Mitgliedschaft wird bald möglich sein. Sie können dann förderndes Mitglied werden und die Arbeit des Vereins unterstützen.",
            "Gemeinden, Institutionen, Unternehmen und Vereine können uns bald eine Aktion, eine Partnerschaft oder eine Unterstützung vorschlagen.",
        ],
        "financer": "Zur Finanzierung kann der Verein Kartenspiele und Lernmaterial verkaufen sowie Aktionen und Workshops in Rechnung stellen. Er kann außerdem Zuschüsse und die Unterstützung von Förderern und Partnern erhalten, insbesondere für Kultur, Vielfalt und Inklusion. Die App bleibt kostenlos, und alle Einnahmen fließen in das Projekt.",
        "statuts_t": "Die Satzung",
        "statuts": "Die Satzung des Vereins ist beim Handels- und Gesellschaftsregister hinterlegt. Sie kann auf der Website von Luxembourg Business Registers (<a href=\"https://www.lbr.lu\">lbr.lu</a>) unter der Nummer F16068 eingesehen werden.",
        "pied": "LuxKeyb asbl · gemeinnütziger Verein · RCS Luxembourg F16068 · Sitz in Rambrouch",
        "confidentialite": "Datenschutz",
        "theme": "Design wechseln",
        "langue": "Sprache",
    },
    "pt": {
        "titre": "A associação · De Lëtzebuerger Clavier",
        "description": "De Lëtzebuerger Clavier é mantido pela LuxKeyb asbl, uma associação sem fins lucrativos registada no Registo Comercial do Luxemburgo com o número F16068: a sua missão, as suas atividades, como apoiá-la.",
        "accueil": "🏠 Início",
        "surtitre": "LuxKeyb asbl",
        "h1": "A associação",
        "chapo": "De Lëtzebuerger Clavier é mantido pela LuxKeyb asbl, uma associação sem fins lucrativos de direito luxemburguês.",
        "qui_t": "Quem somos",
        "qui": [
            "A LuxKeyb asbl está registada no Registo Comercial e das Sociedades (RCS) com o número F16068 desde 14 de dezembro de 2026. A sede é em Rambrouch. É dirigida por dois administradores voluntários.",
            "Ninguém recebe uma parte dos lucros: tudo o que a associação recebe fica no projeto.",
        ],
        "objet_t": "A nossa missão",
        "objet": "A LuxKeyb asbl promove a língua e a cultura luxemburguesas, a sua aprendizagem e o seu uso, como ferramentas de inclusão, diversidade e coesão social. Para isso:",
        "objet_liste": [
            "desenvolve e divulga ferramentas digitais gratuitas e acessíveis, como este teclado;",
            "propõe jogos, animações e oficinas nos municípios, nas bibliotecas e nas estruturas de acolhimento;",
            "realiza ações de mediação cultural e facilita o acesso de todos à cultura luxemburguesa;",
            "realiza ações de sensibilização e de convivência através da língua, em especial para quem acabou de chegar;",
            "intervém junto de empresas e organizações, no âmbito das suas políticas de diversidade e inclusão;",
            "organiza encontros, conferências e concursos;",
            "trabalha com parceiros públicos e privados que partilham este objetivo.",
        ],
        "ouverture": "Falar luxemburguês ajuda a encontrar o seu lugar no Luxemburgo. A associação dirige-se a todas as pessoas que vivem ou trabalham aqui, seja qual for a sua língua materna, a sua origem e o seu nível, do principiante a quem quer reencontrar uma língua esquecida. As suas atividades estão abertas a todos, sem discriminação.",
        "di_t": "Diversidade e inclusão",
        "di": [
            "A associação trata todas as pessoas por igual. Não faz qualquer distinção com base na origem, na nacionalidade, na língua, no sexo, na identidade de género, na orientação sexual, na idade, na deficiência, no estado de saúde, na religião ou nas convicções. É neutra do ponto de vista político, filosófico e religioso.",
            "Procura tornar as suas atividades acessíveis ao maior número de pessoas, em especial às pessoas com deficiência e às que têm poucos recursos, por exemplo adaptando a participação nos custos. O teclado, esse, é gratuito para todos.",
            "Trabalha com os municípios e as instituições que promovem a convivência, e com as empresas e organizações que querem fazer da língua uma ferramenta de inclusão no âmbito da sua política de diversidade.",
        ],
        "faire_t": "O que fazemos",
        "faire": [
            ("O teclado", "accueil", "gratuito, propõe as palavras luxemburguesas enquanto escreve, põe os acentos no sítio certo e deixa-o ditar;"),
            ("O Wuertduell", "boutique", "um jogo de cartas para aprender palavras a jogar, a dois ou em família;"),
            ("Animações", None, "oficinas e bancas nos municípios, nas bibliotecas e nas festas locais."),
        ],
        "soutenir_t": "Juntar-se a nós ou apoiar-nos",
        "soutenir": [
            "As adesões abrirão em breve. Poderá então tornar-se membro aderente e apoiar a ação da associação.",
            "Municípios, instituições, empresas e associações poderão em breve propor-nos uma animação, uma parceria ou um apoio.",
        ],
        "financer": "Para financiar a sua ação, a associação pode vender jogos de cartas e materiais pedagógicos, e faturar animações e oficinas. Pode também receber subsídios e o apoio de mecenas e parceiros, em especial no âmbito da cultura, da diversidade e da inclusão. A aplicação continua gratuita, e todas as receitas vão para o projeto.",
        "statuts_t": "Os estatutos",
        "statuts": "Os estatutos da associação estão depositados no Registo Comercial e das Sociedades. Podem ser consultados no site da Luxembourg Business Registers (<a href=\"https://www.lbr.lu\">lbr.lu</a>), com o número F16068.",
        "pied": "LuxKeyb asbl · associação sem fins lucrativos · RCS Luxembourg F16068 · sede em Rambrouch",
        "confidentialite": "Privacidade",
        "theme": "Mudar de tema",
        "langue": "Idioma",
    },
}


FORM = {
 "fr": {
  "bientot": "Bientôt disponible",
  "inactif": "Ce formulaire n'est pas encore actif : rien de ce que vous y tapez n'est envoyé ni enregistré.",
  "adh_t": "Devenir membre adhérent",
  "adh_d": "Pour soutenir l'association et suivre ses activités.",
  "partner_t": "Proposer une animation, un partenariat ou un soutien",
  "partner_d": "Pour les communes, les institutions, les entreprises et les associations.",
  "prenom": "Prénom",
  "nom": "Nom",
  "email": "Adresse e-mail",
  "commune": "Commune de résidence (facultatif)",
  "langue_pref": "Langue préférée pour vous écrire",
  "langues": [
   "Lëtzebuergesch",
   "Français",
   "Deutsch",
   "English",
   "Português"
  ],
  "accord": "J'accepte que l'association conserve ces informations pour gérer mon adhésion.",
  "orga": "Organisation",
  "type": "Type d'organisation",
  "types": [
   "Commune",
   "Institution publique",
   "Entreprise",
   "Association",
   "Autre"
  ],
  "contact": "Nom de la personne à contacter",
  "demande": "Votre demande",
  "demandes": [
   "Une animation ou un atelier",
   "Un partenariat",
   "Un soutien financier ou du mécénat",
   "Autre"
  ],
  "message": "Message",
  "envoyer_adh": "Adhérer (bientôt)",
  "envoyer_partner": "Envoyer (bientôt)"
 },
 "en": {
  "bientot": "Coming soon",
  "inactif": "This form is not active yet: nothing you type here is sent or stored.",
  "adh_t": "Become a supporting member",
  "adh_d": "To support the association and follow its activities.",
  "partner_t": "Propose an activity, a partnership or support",
  "partner_d": "For municipalities, institutions, companies and associations.",
  "prenom": "First name",
  "nom": "Last name",
  "email": "Email address",
  "commune": "Municipality of residence (optional)",
  "langue_pref": "Preferred language for our messages",
  "langues": [
   "Lëtzebuergesch",
   "Français",
   "Deutsch",
   "English",
   "Português"
  ],
  "accord": "I agree that the association keeps this information to manage my membership.",
  "orga": "Organisation",
  "type": "Type of organisation",
  "types": [
   "Municipality",
   "Public institution",
   "Company",
   "Association",
   "Other"
  ],
  "contact": "Contact person",
  "demande": "Your request",
  "demandes": [
   "An activity or workshop",
   "A partnership",
   "Financial support or sponsorship",
   "Other"
  ],
  "message": "Message",
  "envoyer_adh": "Join (coming soon)",
  "envoyer_partner": "Send (coming soon)"
 },
 "de": {
  "bientot": "Bald verfügbar",
  "inactif": "Dieses Formular ist noch nicht aktiv: Nichts, was Sie hier eingeben, wird gesendet oder gespeichert.",
  "adh_t": "Förderndes Mitglied werden",
  "adh_d": "Um den Verein zu unterstützen und seine Aktivitäten zu verfolgen.",
  "partner_t": "Eine Aktion, eine Partnerschaft oder Unterstützung vorschlagen",
  "partner_d": "Für Gemeinden, Institutionen, Unternehmen und Vereine.",
  "prenom": "Vorname",
  "nom": "Nachname",
  "email": "E-Mail-Adresse",
  "commune": "Wohngemeinde (freiwillig)",
  "langue_pref": "Bevorzugte Sprache für unsere Nachrichten",
  "langues": [
   "Lëtzebuergesch",
   "Français",
   "Deutsch",
   "English",
   "Português"
  ],
  "accord": "Ich bin einverstanden, dass der Verein diese Angaben zur Verwaltung meiner Mitgliedschaft speichert.",
  "orga": "Organisation",
  "type": "Art der Organisation",
  "types": [
   "Gemeinde",
   "Öffentliche Einrichtung",
   "Unternehmen",
   "Verein",
   "Andere"
  ],
  "contact": "Ansprechperson",
  "demande": "Ihr Anliegen",
  "demandes": [
   "Eine Aktion oder ein Workshop",
   "Eine Partnerschaft",
   "Finanzielle Unterstützung oder Sponsoring",
   "Anderes"
  ],
  "message": "Nachricht",
  "envoyer_adh": "Beitreten (bald)",
  "envoyer_partner": "Senden (bald)"
 },
 "pt": {
  "bientot": "Em breve",
  "inactif": "Este formulário ainda não está ativo: nada do que escrever aqui é enviado nem guardado.",
  "adh_t": "Tornar-se membro aderente",
  "adh_d": "Para apoiar a associação e acompanhar as suas atividades.",
  "partner_t": "Propor uma animação, uma parceria ou um apoio",
  "partner_d": "Para municípios, instituições, empresas e associações.",
  "prenom": "Nome próprio",
  "nom": "Apelido",
  "email": "Endereço de e-mail",
  "commune": "Município de residência (facultativo)",
  "langue_pref": "Língua preferida para as nossas mensagens",
  "langues": [
   "Lëtzebuergesch",
   "Français",
   "Deutsch",
   "English",
   "Português"
  ],
  "accord": "Aceito que a associação guarde estas informações para gerir a minha adesão.",
  "orga": "Organização",
  "type": "Tipo de organização",
  "types": [
   "Município",
   "Instituição pública",
   "Empresa",
   "Associação",
   "Outro"
  ],
  "contact": "Pessoa de contacto",
  "demande": "O seu pedido",
  "demandes": [
   "Uma animação ou oficina",
   "Uma parceria",
   "Um apoio financeiro ou mecenato",
   "Outro"
  ],
  "message": "Mensagem",
  "envoyer_adh": "Aderir (em breve)",
  "envoyer_partner": "Enviar (em breve)"
 }
}


def formulaires(lang):
    f = FORM[lang]
    deux_points = "&nbsp;:" if lang == "fr" else ":"
    def champ(id_, label, type_="text", auto=""):
        a = f' autocomplete="{auto}"' if auto else ""
        return f'      <label for="{id_}">{label}</label>\n      <input id="{id_}" name="{id_}" type="{type_}"{a}>'
    def choix(id_, label, options):
        opts = "".join(f"<option>{o}</option>" for o in options)
        return f'      <label for="{id_}">{label}</label>\n      <select id="{id_}" name="{id_}"><option value=""></option>{opts}</select>'
    adh = "\n".join([
        '  <form class="form-asbl" aria-describedby="form-inactif-1" onsubmit="return false">',
        f'    <h3>{f["adh_t"]} <span class="badge-bientot">{f["bientot"]}</span></h3>',
        f'    <p class="muted">{f["adh_d"]}</p>',
        f'    <p id="form-inactif-1" class="form-note">{f["inactif"]}</p>',
        '    <fieldset disabled>',
        champ("adh-prenom", f["prenom"], auto="given-name"),
        champ("adh-nom", f["nom"], auto="family-name"),
        champ("adh-email", f["email"], "email", "email"),
        champ("adh-commune", f["commune"], auto="address-level2"),
        choix("adh-langue", f["langue_pref"], f["langues"]),
        f'      <label class="case"><input type="checkbox" name="adh-accord"> {f["accord"]}</label>',
        f'      <button type="submit">{f["envoyer_adh"]}</button>',
        '    </fieldset>',
        '  </form>',
    ])
    part = "\n".join([
        '  <form class="form-asbl" aria-describedby="form-inactif-2" onsubmit="return false">',
        f'    <h3>{f["partner_t"]} <span class="badge-bientot">{f["bientot"]}</span></h3>',
        f'    <p class="muted">{f["partner_d"]}</p>',
        f'    <p id="form-inactif-2" class="form-note">{f["inactif"]}</p>',
        '    <fieldset disabled>',
        champ("part-orga", f["orga"], auto="organization"),
        choix("part-type", f["type"], f["types"]),
        champ("part-contact", f["contact"], auto="name"),
        champ("part-email", f["email"], "email", "email"),
        choix("part-demande", f["demande"], f["demandes"]),
        f'      <label for="part-message">{f["message"]}</label>\n      <textarea id="part-message" name="part-message" rows="4"></textarea>',
        f'      <button type="submit">{f["envoyer_partner"]}</button>',
        '    </fieldset>',
        '  </form>',
    ])
    return adh + "\n" + part


STYLE = """<style>
.form-asbl{background:var(--card);border:1px solid var(--line);border-radius:14px;padding:18px 20px;margin:18px 0;}
.form-asbl h3{margin:0 0 4px;font-size:1.05rem;}
.form-asbl fieldset{border:0;margin:0;padding:0;display:grid;gap:6px;}
.form-asbl label{font-weight:600;font-size:.95rem;margin-top:6px;}
.form-asbl label.case{font-weight:400;display:flex;gap:8px;align-items:flex-start;}
.form-asbl input,.form-asbl select,.form-asbl textarea{font:inherit;width:100%;box-sizing:border-box;padding:9px 11px;border:1px solid var(--line);border-radius:8px;background:var(--paper);color:var(--ink);}
.form-asbl label.case input{width:auto;margin-top:4px;}
.form-asbl button{font:inherit;font-weight:600;margin-top:12px;padding:10px 16px;border-radius:999px;border:0;background:var(--sea);color:var(--paper);justify-self:start;}
.form-asbl fieldset:disabled{opacity:.6;}
.form-asbl fieldset:disabled *{cursor:not-allowed;}
.form-note{font-size:.9rem;color:var(--ink-soft);margin:6px 0 4px;}
.badge-bientot{display:inline-block;font-size:.75rem;font-weight:600;padding:2px 9px;border-radius:999px;background:var(--sun-soft);color:var(--ink);vertical-align:middle;margin-left:6px;}
</style>"""


def page(lang):
    t = T[lang]
    liens = {"accueil": ACCUEIL[lang], "boutique": BOUTIQUE[lang]}
    alternates = "\n".join(
        f'<link rel="alternate" hreflang="{l}" href="{BASE}{FICHIER[l]}">' for l in FICHIER
    ) + f'\n<link rel="alternate" hreflang="x-default" href="{BASE}{FICHIER["fr"]}">'
    langues = " ".join(
        f'<strong aria-current="page">{l.upper()}</strong>' if l == lang
        else f'<a href="{FICHIER[l]}" hreflang="{l}" lang="{l}">{l.upper()}</a>'
        for l in FICHIER
    )
    p = lambda x: f"  <p>{x}</p>"
    ul = lambda items: "  <ul>\n" + "\n".join(f"    <li>{i}</li>" for i in items) + "\n  </ul>"
    faire = []
    for nom, cle, texte in t["faire"]:
        tete = f'<a href="{liens[cle]}"><b>{nom}</b></a>' if cle else f"<b>{nom}</b>"
        faire.append(f"{tete}{NB if lang == 'fr' else ''}: {texte}" if lang == "fr" else f"{tete}: {texte}")
    corps = "\n".join([
        '<section id="qui">', f"  <h2>{t['qui_t']}</h2>", *map(p, t["qui"]), "</section>", "",
        '<section id="mission">', f"  <h2>{t['objet_t']}</h2>", p(t["objet"]), ul(t["objet_liste"]), "</section>", "",
        '<section id="inclusion">', f"  <h2>{t['di_t']}</h2>", p(t["ouverture"]), *map(p, t["di"]), "</section>", "",
        '<section id="activites">', f"  <h2>{t['faire_t']}</h2>", ul(faire), "</section>", "",
        '<section id="soutenir">', f"  <h2>{t['soutenir_t']}</h2>", *map(p, t["soutenir"]), formulaires(lang), p(t["financer"]), "</section>", "",
        '<section id="statuts">', f"  <h2>{t['statuts_t']}</h2>", p(t["statuts"]), "</section>",
    ])
    return f"""<!DOCTYPE html>
<html lang="{lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{t['titre']}</title>
<meta name="description" content="{t['description']}">
<meta property="og:title" content="{t['titre']}">
<meta property="og:description" content="{t['description']}">
<meta property="og:type" content="website">
{alternates}
<link rel="icon" type="image/x-icon" href="favicon.ico">
<link rel="stylesheet" href="assets/theme.css">
<link rel="stylesheet" href="assets/dossier.css">
<script>(function(){{var t=localStorage.getItem('kreyol-theme');if(t)document.documentElement.setAttribute('data-theme',t);}})();</script>
<script defer src="assets/theme.js"></script>
{STYLE}
</head>
<body>
<div class="wrap">

<nav class="site">
  <a href="{ACCUEIL[lang]}">{t['accueil']}</a> ·
  <span aria-label="{t['langue']}">{langues}</span> ·
  <button type="button" class="theme-toggle" aria-label="{t['theme']}">🌙</button>
</nav>

<header class="page">
  <p class="eyebrow">{t['surtitre']}</p>
  <h1>{t['h1']}</h1>
  <p class="lead">{t['chapo']}</p>
</header>

{corps}

<footer class="page">
  {t['pied']}<br>
  <a href="{ACCUEIL[lang]}">{t['accueil'][2:]}</a> ·
  <a href="privacy/privacy-policy.html"{' hreflang="fr"' if lang != 'fr' else ''}>{t['confidentialite']}</a>
</footer>

</div>
</body>
</html>
"""


if __name__ == "__main__":
    for lang, nom in FICHIER.items():
        html = page(lang)
        assert "—" not in html, f"tiret cadratin dans {nom}"
        (DOCS / nom).write_text(html, encoding="utf-8")
        print(f"{nom} : {len(html):,} octets")
