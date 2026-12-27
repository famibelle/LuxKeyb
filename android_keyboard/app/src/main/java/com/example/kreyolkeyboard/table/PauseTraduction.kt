package com.example.kreyolkeyboard.table

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.Gravity
import com.example.kreyolkeyboard.TranslationDictionary

/**
 * La pause de Wuertlück (77.1.0) : après la bonne réponse, la phrase entière
 * et sa traduction restent à l'écran, le temps de les lire toutes les deux.
 *
 * Ici, ce qui se décide sans écran : combien de temps attendre, et quels mots
 * de la phrase on peut toucher. L'affichage est dans `ClozeFragment`.
 */
object PauseTraduction {

    /** Le fond de la traduction : le bleu ciel du drapeau, très pâle (encre dessus : 14,8:1). */
    const val FOND = "#DFF2FB"

    /** Le mot traduit, dans la traduction : vert foncé, 6,8:1 sur [FOND]. */
    const val VERT = "#1B5E20"

    /** Le mot qu'on vient de toucher, dans les deux phrases. */
    const val SURLIGNE = "#FFE3B8"

    const val DUREE_MIN = 7_000L
    const val DUREE_MAX = 15_000L

    /** Une annonce de carte ou de bonus se lit en plus de la phrase. */
    const val POUR_UNE_ANNONCE = 1_500L

    private const val BASE = 4_000L
    private const val PAR_MOT = 300L

    /** Un mot plus court est presque toujours un mot-outil, dont le sens dépend de la phrase. */
    private const val LETTRES_MIN = 4

    /** Le temps de lire [phrase] et sa [traduction], entre [DUREE_MIN] et [DUREE_MAX]. */
    fun duree(phrase: String, traduction: String?, annonce: Boolean = false): Long {
        val mots = TranslationDictionary.decouperEnMots(phrase).size +
            TranslationDictionary.decouperEnMots(traduction.orEmpty()).size
        return (BASE + mots * PAR_MOT).coerceIn(DUREE_MIN, DUREE_MAX) +
            if (annonce) POUR_UNE_ANNONCE else 0L
    }

    /** Un mot de la phrase qu'on peut toucher : sa place, son sens, et ce qui le traduit. */
    data class MotTouchable(
        val texte: String,
        val place: IntRange,
        val sens: String,
        val dansLaTraduction: List<IntRange>
    )

    /**
     * Les mots de [phrase] à souligner, hors de la réponse ([reponse], sa place).
     *
     * Seulement ceux dont le sens se lit tel quel dans la [traduction] : hors
     * contexte, le dictionnaire donne à « de » « agence de voyage ». Un mot
     * qui ne se retrouve pas ne se souligne pas, plutôt que de tromper.
     */
    fun motsTouchables(
        phrase: String,
        reponse: IntRange,
        traduction: String,
        glose: (String) -> String?
    ): List<MotTouchable> = Regex("\\p{L}+").findAll(phrase)
        .filter { it.value.length >= LETTRES_MIN && (it.range.last < reponse.first || it.range.first > reponse.last) }
        .mapNotNull { m ->
            val sens = glose(m.value) ?: return@mapNotNull null
            val places = TranslationDictionary.placesDeLaGlose(traduction, sens)
            if (places.isEmpty()) null else MotTouchable(m.value, m.range, sens, places)
        }.toList()

    /**
     * Le fond du bouton « Phrase suivante » : une pilule de [couleur] que le
     * temps qui reste remplit d'une teinte plus foncée. Régler son `level`
     * (0 à 10 000) déplace le bord ; le texte blanc se lit sur les deux.
     */
    fun fondDuBouton(ctx: Context, couleur: Int): Drawable {
        fun pilule(c: Int) = GradientDrawable().apply {
            cornerRadius = TableDeJeu.dp(ctx, 24f).toFloat()
            setColor(c)
        }
        return LayerDrawable(arrayOf(
            pilule(couleur),
            ClipDrawable(pilule(TableDeJeu.ombre(couleur)), Gravity.START, ClipDrawable.HORIZONTAL)
        ))
    }

    /** Le fond bleu pâle de la traduction, sous la phrase. */
    fun fondDeLaTraduction(ctx: Context): Drawable = GradientDrawable().apply {
        cornerRadius = TableDeJeu.dp(ctx, 12f).toFloat()
        setColor(Color.parseColor(FOND))
    }
}
