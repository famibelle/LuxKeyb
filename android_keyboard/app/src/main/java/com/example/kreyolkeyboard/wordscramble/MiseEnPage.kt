package com.example.kreyolkeyboard.wordscramble

/**
 * La mise en page d'un mot de Wuertmix, ou d'une expression des essentiels
 * (« Gudde Moien », « Wéi vill kascht dat? »).
 *
 * Une expression ne se mélange pas comme un mot : ses espaces et sa
 * ponctuation sont donnés d'avance. Ses mots se suivent sur une rangée,
 * comme on les écrit, et un blanc bien plus large que l'écart entre deux
 * cases les sépare : on s'attend à un seul mot, il faut voir qu'il y en a
 * plusieurs. Quand la rangée serrerait trop les cases, on passe à la ligne
 * entre deux mots. Un mot n'est jamais coupé : ses cases rétrécissent s'il
 * est long (71.4.1).
 *
 * Sans `Context` ni vue, pour être testé sur la JVM.
 */
object MiseEnPage {

    /**
     * Les positions données d'avance : tout ce qui n'est pas une lettre, et la
     * première et la dernière lettre dès qu'il y en a quatre. En dessous, il
     * ne resterait rien à remettre dans l'ordre.
     */
    fun fixes(mot: String): Set<Int> {
        val lettres = mot.indices.filter { mot[it].isLetter() }
        val fixes = mot.indices.filterTo(HashSet()) { !mot[it].isLetter() }
        if (lettres.size >= 4) {
            fixes += lettres.first()
            fixes += lettres.last()
        }
        return fixes
    }

    /** Les caractères du mot qui ont une case : tous, sauf les espaces. */
    fun cases(mot: String): List<Int> = mot.indices.filter { mot[it] != ' ' }

    /** Le nombre de cases de chaque mot de l'expression. */
    fun longueurs(mot: String): List<Int> = mot.split(' ').filter { it.isNotEmpty() }.map { it.length }

    /** La largeur d'une tuile, en dp. */
    const val CASE = 52f

    /**
     * En dessous, une expression passe à la ligne plutôt que de se serrer :
     * la plus petite cible tactile admise (WCAG 2.5.8).
     */
    const val CASE_MIN = 24f

    /** Le blanc entre deux mots : au moins 20 dp, et six dixièmes d'une case. */
    private const val BLANC_MIN = 20f
    private const val BLANC_PART = 0.6f

    /** Le débord de la plaque d'un mot autour de ses cases (voir [GrilleDeTuiles]). */
    const val PLAQUE = 4f

    /**
     * Où vont les tuiles, en dp. [rangees] donne, rangée par rangée, le
     * nombre de cases de chaque mot.
     */
    data class Disposition(
        val rangees: List<List<Int>>, val case: Float, val ecart: Float, val blanc: Float,
        /** La réponse a plusieurs mots : chacun sur sa plaque. */
        val plaques: Boolean = false
    ) {
        /** La largeur d'une rangée, d'un bord à l'autre de ses cases. */
        fun largeur(rangee: List<Int>): Float =
            rangee.sum() * case + rangee.sumOf { it - 1 } * ecart + (rangee.size - 1) * blanc
    }

    /**
     * La réponse dans [largeur] dp : le moins de rangées possible sans
     * descendre sous [CASE_MIN], et les plus grandes cases à ce nombre.
     */
    fun disposer(longueurs: List<Int>, largeur: Float): Disposition {
        if (longueurs.isEmpty()) return Disposition(emptyList(), CASE, 6f, 0f)
        val utile = if (longueurs.size > 1) largeur - 2 * PLAQUE else largeur
        val toutes = decoupes(longueurs).map { mesurer(it, utile) }
        val assezGrandes = toutes.filter { it.case >= CASE_MIN }
        val rangees = assezGrandes.minOfOrNull { it.rangees.size }
        val choix = if (rangees == null) toutes else assezGrandes.filter { it.rangees.size == rangees }
        return choix.minWith(
            compareByDescending<Disposition> { it.case }
                .thenBy { it.rangees.size }
                // À cases égales, des rangées de longueurs voisines.
                .thenBy { d -> d.rangees.maxOf { d.largeur(it) } }
        )
    }

    /** Les lettres à poser : des tuiles de 52 dp, en rangées de longueurs voisines. */
    fun disposerMelange(lettres: Int, largeur: Float): Disposition {
        val ecart = 6f
        if (lettres <= 0) return Disposition(emptyList(), CASE, ecart, 0f)
        val parRangee = ((largeur + ecart) / (CASE + ecart)).toInt().coerceAtLeast(1)
        val n = (lettres + parRangee - 1) / parRangee
        return Disposition(List(n) { i -> listOf(lettres / n + if (i < lettres % n) 1 else 0) }, CASE, ecart, 0f)
    }

    /** Toutes les façons de couper l'expression en rangées, entre deux mots. */
    private fun decoupes(longueurs: List<Int>): List<List<List<Int>>> {
        if (longueurs.isEmpty()) return listOf(emptyList())
        return (1..longueurs.size).flatMap { n ->
            decoupes(longueurs.drop(n)).map { listOf(longueurs.take(n)) + it }
        }
    }

    /** Les plus grandes cases, jusqu'à 52 dp, qui font tenir ces [rangees]. */
    private fun mesurer(rangees: List<List<Int>>, largeur: Float): Disposition {
        val plus = rangees.maxOf { it.sum() }
        val ecart = if (plus <= 5) 6f else if (plus <= 7) 5f else 3f
        val case = rangees.minOf { r ->
            val reste = largeur - r.sumOf { it - 1 } * ecart
            val blancs = r.size - 1
            minOf((reste - blancs * BLANC_MIN) / r.sum(), reste / (r.sum() + blancs * BLANC_PART))
        }.coerceIn(1f, CASE)
        val blanc = if (rangees.any { it.size > 1 }) maxOf(BLANC_MIN, BLANC_PART * case) else 0f
        return Disposition(rangees, case, ecart, blanc, plaques = rangees.sumOf { it.size } > 1)
    }
}
