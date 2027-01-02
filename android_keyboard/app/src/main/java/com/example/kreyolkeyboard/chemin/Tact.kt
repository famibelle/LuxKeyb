package com.example.kreyolkeyboard.chemin

import android.view.View
import com.example.kreyolkeyboard.KeyFeedback

/**
 * Ce que la planche fait sentir sous le doigt (demande du propriétaire,
 * 2027-01-02) : à chaque chose son rythme, pour qu'on les distingue les yeux
 * fermés.
 *
 * Le moteur du Galaxy A21s ne sait pas varier sa force, seulement la durée de
 * ses coups ([KeyFeedback.onRevelation]) : **c'est donc le nombre et l'écart
 * des coups qui portent le sens**, la force ne fait que nuancer. Rien ne vibre
 * sans un geste, et le réglage de vibration de l'application décide.
 */
internal object Tact {

    /** Chaque coup : son instant en millisecondes, et sa force de 0 à 1. */
    enum class Motif(vararg val coups: Pair<Long, Float>) {
        ETIQUETTE(0L to .45f),
        EAU(0L to 0f),
        /** Il sort de l'eau, il y retombe : les deux instants du dessin ([Touchers]). */
        POISSON(0L to 0f, 250L to .12f, 1100L to .3f),
        FORET(0L to .12f, 90L to .06f, 190L to 0f),
        MAISON(0L to .05f),
        CLOCHES(0L to .6f, 800L to .6f, 1600L to .6f),
        TRAM(0L to .15f, 120L to .15f),
        CORNE(0L to 1f),
        FOURNEAU(0L to .8f, 170L to 0f, 260L to 0f, 390L to 0f, 560L to 0f),
        CASCADE(0L to 0f, 90L to .12f, 190L to .3f, 300L to .12f, 400L to 0f),
        SECOUSSE(0L to .5f),
        DEMI_TOUR(0L to .1f),
        /** Un battement d'ailes : quatre coups à peine, très serrés. */
        AILES(0L to .06f, 70L to 0f, 140L to .06f, 210L to 0f),
        /** Une lueur qui monte et retombe. */
        LUEUR(0L to 0f, 260L to .1f, 620L to 0f)
    }

    /** Pour les tests : chaque motif joué s'y inscrit. */
    internal var journal: MutableList<Motif>? = null

    fun jouer(vue: View, motif: Motif) {
        journal?.add(motif)
        for ((quand, force) in motif.coups) {
            if (quand == 0L) KeyFeedback.onRevelation(vue, force)
            else vue.postDelayed({ if (vue.isAttachedToWindow) KeyFeedback.onRevelation(vue, force) }, quand)
        }
    }
}
