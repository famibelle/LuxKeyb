package com.example.kreyolkeyboard.chemin

import androidx.annotation.StringRes
import com.example.kreyolkeyboard.R

/** Ce qu'une chose de la planche a à dire, pour chacune de ses [Rencontres]. */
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
    val lettres: String,
    val nuit: Ligne,
    val hiver: Ligne,
    val jour: Ligne,
    val reponse: Ligne,
    val devinette: Question,
    val motRare: Ligne,
    val histoire: List<Ligne>,
    /** Les lettres de trop, quand on épelle sans aide. */
    val leurres: String,
    val merveille: Ligne
) {
    /** Du luxembourgeois, et son sens dans la langue de l'application. */
    class Ligne(val lb: String, @StringRes val sens: Int)

    /** La première réponse est la bonne ; elles sont mêlées à l'affichage. */
    class Question(val lb: String, @StringRes val sens: Int?, vararg val choix: String)

    companion object {
        /**
         * Les phrases viennent toutes du LOD (`luxemburgish_exemples.json`),
         * sauf celle de [savoir]. `RencontresTest` le vérifie.
         */
        fun de(o: Rencontres.Objet): Paroles = when (o) {
            Rencontres.Objet.TRAM -> TRAM
        }

        private val ATTENDRE = Ligne("Wéi laang dauert et, bis den nächsten Tram kënnt?", R.string.rencontre_phrase_attendre)
        private val SAUTER = Ligne("De Mann konnt nach am leschte Moment op den Tram opsprangen.", R.string.rencontre_phrase_sauter)
        private val RAILS = Ligne("Fuer ëmmer de Schinne vum Tram no, da kënns de matzen an den Zentrum!", R.string.rencontre_phrase_rails)

        private val TRAM = Paroles(
            image = "🚋",
            mot = Ligne("den Tram", R.string.rencontre_tram),
            phrase = RAILS,
            article = Question("… Tram", null, "den", "de", "d’"),
            visite = SAUTER,
            son = "Tram",
            secours = Ligne("Am Tram gëtt et méi Stéiplazen ewéi Sëtzplazen.", R.string.rencontre_phrase_debout),
            voisin = Ligne("d’Schinn", R.string.rencontre_rail),
            trou = Question(
                "Wéi laang dauert et, bis den nächsten … kënnt?", R.string.rencontre_phrase_attendre, "Tram", "Bam", "Fësch"
            ),
            savoir = Ligne("Zanter 2020 ass den Tram gratis.", R.string.rencontre_gratuit),
            imprevu = Ligne("d’Kaz", R.string.rencontre_chat),
            marque = Ligne("de Fändel", R.string.rencontre_drapeau),
            lettres = "TRAM",
            nuit = Ligne("d’Nuecht", R.string.rencontre_nuit),
            hiver = Ligne("de Schnéi", R.string.rencontre_neige),
            jour = Ligne("d’Sonn", R.string.rencontre_soleil),
            reponse = Ligne("d’Klack", R.string.rencontre_cloche),
            devinette = Question("🛤️", R.string.rencontre_rail, "d’Schinn", "d’Gare", "d’Strooss"),
            motRare = Ligne("scharjeekelen", R.string.rencontre_scharjeekelen),
            histoire = listOf(ATTENDRE, SAUTER, RAILS),
            leurres = "ES",
            merveille = Ligne(
                "Ech ka mech nach erënneren, datt den Tram den Eecher Bierg erop an d’Stad scharjeekelt ass.",
                R.string.rencontre_phrase_eich
            )
        )
    }
}
