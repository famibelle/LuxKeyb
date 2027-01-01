package com.example.kreyolkeyboard.recompense

import android.graphics.RectF
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.carnet.Pochette
import com.example.kreyolkeyboard.table.Gerbe

/**
 * La jauge des cartes rares pendant une partie, la même dans tous les jeux :
 * chaque mot trouvé envoie une goutte dans le petit tube de l'[enTete].
 *
 * La goutte dit « ce mot compte ». Le niveau **promis**, lui, ne monte que
 * quand la partie rapporte un point de plus : il ne montre jamais plus que ce
 * qui sera versé. Au plafond du jour, rien n'est promis et rien ne bouge.
 *
 * L'ordre, au dernier mot : [avancer], puis [finir]. Le vrai niveau attend
 * alors que la goutte soit tombée.
 */
class JaugeEnJeu(private val fragment: Fragment, enTete: ViewGroup) {

    private val tube = (0 until enTete.childCount).map { enTete.getChildAt(it) }.filterIsInstance<PetitTube>().first()
    private var promis = 0
    private var partie = 0
    /** Les gouttes parties, ou sur le point de partir. */
    private var enVol = 0
    private var finie = false

    init {
        tube.graduation = 3
        // Le tube saute sans être rogné par l'en-tête.
        enTete.clipChildren = false
        enTete.clipToPadding = false
    }

    /** Une partie commence, ou la partie ne comptera pas : rien n'est promis. */
    fun nouvelle() {
        partie++
        promis = 0
        enVol = 0
        finie = false
        tube.relacher()
        tube.promettre(0, anime = false)
    }

    /** Après une rotation : ce que la partie promettait déjà, sans bouger. */
    fun reprendre(points: Int) {
        promis = plafonner(points)
        tube.promettre(promis, anime = false)
    }

    /**
     * Un mot trouvé : une goutte part de [depart] (boîte en coordonnées de
     * fenêtre) après [delai] ms, et la partie promet désormais [points].
     */
    fun avancer(points: Int, delai: Long = 0L, depart: () -> RectF?) {
        val ctx = fragment.context ?: return
        if (finie || JaugeRare.etat(ctx).journeePleine) return
        val monte = plafonner(points) > promis
        promis = maxOf(promis, plafonner(points))
        val cible = promis
        if (Pochette.animationsReduites(ctx)) {
            tube.promettre(cible, anime = false)
            return
        }
        val laPartie = partie
        enVol++
        fun arrivee() {
            if (laPartie != partie) return
            enVol--
            when {
                !fragment.isAdded -> Unit
                // La partie est comptée : la dernière goutte fait monter le vrai niveau.
                finie -> tube.recevoir(verser = enVol == 0)
                monte -> tube.promettre(cible, anime = true)
                else -> tube.recevoir()
            }
        }
        tube.postDelayed({
            val hote = fragment.activity?.findViewById<ViewGroup>(android.R.id.content)
            val boite = if (laPartie == partie && fragment.isAdded) depart() else null
            if (hote == null || boite == null) arrivee()
            else Gerbe.goutte(hote, boite, tube, tube.couleur) { arrivee() }
        }, delai)
    }

    /**
     * La partie est finie : [noter] verse ses points, et [sources] dit d'où
     * vient chacun. Rend ce que le bilan montrera.
     */
    fun finir(sources: List<Int>, noter: () -> Unit): JaugeRare.Gain? {
        val ctx = fragment.context ?: run { noter(); return null }
        finie = true
        val gain = JaugeRare.gain(JaugeRare.etat(ctx), sources)
        tube.retenir(attendre = enVol > 0)
        noter()
        return gain
    }

    /** La pochette est refermée, le bilan s'ouvre : le tube dit où en est la jauge. */
    fun relacher() {
        partie++
        promis = 0
        enVol = 0
        tube.relacher()
        tube.promettre(0, anime = false)
    }

    private fun plafonner(points: Int): Int =
        fragment.context?.let { JaugeRare.plafonner(JaugeRare.etat(it), points) } ?: 0

    companion object {
        /** L'écart entre les gouttes de deux mots trouvés d'un coup. */
        const val ECART = 400L

        /** La boîte d'une [vue] dans la fenêtre. */
        fun boite(vue: View): RectF? = Gerbe.boite(listOf(vue))
    }
}
