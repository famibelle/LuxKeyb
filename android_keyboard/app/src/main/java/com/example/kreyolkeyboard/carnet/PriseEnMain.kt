package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import kotlin.math.hypot

/**
 * Qui, du doigt ou de l'écran, prend le geste sur une carte inclinable.
 *
 * La règle vient du propriétaire (2026-12-12), après qu'il a changé de carte
 * en voulant la pencher : **un doigt qui part lentement prend la carte en
 * main et l'incline, un geste vif feuillette**. La vitesse se mesure depuis
 * le dernier instant où le doigt était encore au repos, pas depuis l'appui :
 * un doigt posé qui attend avant de partir n'en devient pas lent pour autant.
 *
 * Elle était écrite dans [VoileGlissable], c'est-à-dire dans le lecteur du
 * carnet et la révision, et nulle part ailleurs : les pochettes
 * ([Booster.ouvrir] : fin de partie, Adventskalenner, pochette papier, carte
 * de bienvenue, mot du jour) n'avaient qu'`ScenePochette`, qui prend tout
 * glissement horizontal, lent ou non. Relevé sur le A21s le 2026-12-14 en
 * 45.0.0, corrigé le jour même. Elle vit donc ici, une seule fois, pour les
 * deux : deux copies d'un même arbitrage, c'est une copie qui dérive.
 *
 * L'autre voie reste dans [Carton] : l'appui maintenu un quart de seconde
 * ([Carton.PRISE_EN_MAIN]). Celle-ci ne sert qu'au doigt qui glisse.
 */
internal class PriseEnMain(context: Context) {

    private val seuil = ViewConfiguration.get(context).scaledTouchSlop

    /**
     * Sur la carte, la vitesse au départ du doigt sous laquelle il l'incline
     * au lieu de la chasser. Un doigt qui explore la carte va à 100 ou
     * 250 dp/s ; un geste pour feuilleter part bien au-delà de 500.
     */
    private val vitesseFeuilleter = 500f * context.resources.displayMetrics.density

    private var x0 = 0f
    private var y0 = 0f

    /** Le dernier instant où le doigt était encore au repos, et son écart d'alors. */
    private var tRepos = 0L
    private var ecartRepos = 0f

    /** La carte inclinable sous le doigt posé, ou `null`. */
    var carte: Carton? = null
        private set

    /** Le doigt se pose : sous lui, une carte qui se laisse incliner ? */
    fun debut(e: MotionEvent, racine: View) {
        x0 = e.rawX
        y0 = e.rawY
        tRepos = e.eventTime
        ecartRepos = 0f
        carte = if (Pochette.animationsReduites(racine.context)) null
        else cartonSous(e.rawX, e.rawY, racine)
    }

    /** Le doigt bouge : tant qu'il traîne autour de son appui, il est au repos. */
    fun suivre(e: MotionEvent) {
        if (e.actionMasked != MotionEvent.ACTION_MOVE) return
        val ecart = hypot(e.rawX - x0, e.rawY - y0)
        if (ecart <= seuil / 3f) {
            tRepos = e.eventTime
            ecartRepos = ecart
        }
    }

    /**
     * Le doigt a quitté son point d'appui sur une carte inclinable, et
     * lentement : la carte, s'il y en a une, est à lui.
     */
    fun lent(e: MotionEvent): Carton? {
        val c = carte ?: return null
        val ecart = hypot(e.rawX - x0, e.rawY - y0)
        if (ecart <= seuil) return null
        val duree = (e.eventTime - tRepos).coerceAtLeast(1L)
        val vitesse = (ecart - ecartRepos) / duree * 1000f
        return if (vitesse < vitesseFeuilleter) c else null
    }

    /** Le doigt est parti : plus de carte sous lui. */
    fun fin() {
        carte = null
    }

    /** Le [Carton] inclinable, visible, sous le point d'écran ([x], [y]). */
    private fun cartonSous(x: Float, y: Float, v: View): Carton? {
        if (!v.isShown) return null
        if (v is Carton) {
            if (!v.sensibleAuDoigt) return null
            val o = IntArray(2)
            v.getLocationOnScreen(o)
            val dedans = x >= o[0] && x < o[0] + v.width && y >= o[1] && y < o[1] + v.height
            return if (dedans) v else null
        }
        if (v is ViewGroup) {
            for (i in v.childCount - 1 downTo 0) cartonSous(x, y, v.getChildAt(i))?.let { return it }
        }
        return null
    }
}
