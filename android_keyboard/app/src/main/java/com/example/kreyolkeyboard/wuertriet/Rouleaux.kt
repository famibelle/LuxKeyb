package com.example.kreyolkeyboard.wuertriet

/**
 * Les rouleaux de Wuertriet : quand un essai est validé, chaque case fait
 * défiler des lettres comme le rouleau d'une machine de foire, et s'arrête
 * sur la lettre que le joueur a tapée, de gauche à droite, avant de prendre
 * sa couleur.
 *
 * C'est du **décor** (`GAMIFICATION-CARNET.md` §10) : chaque rouleau s'arrête
 * sur une lettre que le joueur connaît déjà, puisqu'il vient de l'écrire, et
 * sa couleur est calculée avant que rien ne tourne. Deux règles tiennent la
 * bande honnête :
 * - **elle est fixe** : les lettres qui précèdent l'arrêt sont celles qui la
 *   précèdent dans l'alphabet, dans l'ordre, comme sur un vrai rouleau, et
 *   pas un tirage ;
 * - **elle ne montre jamais la lettre cherchée** à cette place, sauf si c'est
 *   celle de l'arrêt. Sinon le rouleau passerait sur la bonne lettre avant de
 *   s'arrêter sur une mauvaise : c'est le quasi-gain des machines à sous, et
 *   ce serait aussi souffler la réponse.
 *
 * Tout ce qui décide est ici, sans vue, pour être testé ; ce qui se voit est
 * dans [RouleauView].
 */
object Rouleaux {

    /**
     * L'alphabet des rouleaux : les lettres accentuées du luxembourgeois
     * juste après leur lettre de base, comme dans un dictionnaire.
     */
    const val ALPHABET = "aäbcdeéëfghijklmnoöpqrstuüvwxyz"

    /** Lettres que défile le premier rouleau avant de s'arrêter. */
    const val LONGUEUR_BASE = 7

    /** Chaque rouleau suivant défile ce nombre de lettres en plus. */
    const val LONGUEUR_PAR_CASE = 3

    /** Durée du premier rouleau ; les suivants s'arrêtent [ECART] plus tard. */
    const val DUREE_BASE = 420L
    const val ECART = 170L

    /**
     * La bande du rouleau de rang [rang] : [longueur] lettres qui finissent sur
     * [arret]. Ni [arret] ni [cible] n'y paraissent avant la dernière lettre.
     */
    fun bande(arret: Char, cible: Char, rang: Int): List<Char> {
        val a = arret.lowercaseChar()
        val c = cible.lowercaseChar()
        val longueur = LONGUEUR_BASE + rang * LONGUEUR_PAR_CASE
        val depart = ALPHABET.indexOf(a).let { if (it < 0) 0 else it }
        val avant = ArrayList<Char>(longueur)
        var i = depart
        // On remonte l'alphabet en boucle depuis la lettre d'arrêt, en sautant
        // les deux lettres interdites. L'alphabet en compte 31 : il y en a
        // toujours assez pour une bande de moins de vingt.
        while (avant.size < longueur - 1) {
            i = (i - 1 + ALPHABET.length) % ALPHABET.length
            val l = ALPHABET[i]
            if (l != a && l != c) avant += l
        }
        return avant.reversed() + a
    }

    /** La durée du rouleau de rang [rang] : de gauche à droite, chacun s'arrête après l'autre. */
    fun duree(rang: Int): Long = DUREE_BASE + rang * ECART

    /** Le temps que met la rangée entière à s'arrêter. */
    fun dureeRangee(cases: Int): Long = if (cases <= 0) 0L else duree(cases - 1)
}
