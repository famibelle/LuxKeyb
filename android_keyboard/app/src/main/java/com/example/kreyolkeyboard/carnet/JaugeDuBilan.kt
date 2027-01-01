package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.graphics.ColorUtils
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.recompense.JaugeRare
import com.example.kreyolkeyboard.recompense.PetitTube
import com.example.kreyolkeyboard.table.Gerbe

/**
 * La jauge des cartes rares au bilan : ce que la partie vient d'y verser. Une
 * goutte par point, partie de l'étoile qui l'a gagné ou de la pastille du
 * niveau, le tube qui monte, et ce qui manque encore qui diminue.
 *
 * Tout est décidé avant que rien ne bouge ([JaugeRare.Gain]). Animations
 * coupées, ou dialogue fermé en route, le compte est le même : la ligne se
 * pose d'un coup sur son dernier état.
 */
class JaugeDuBilan(
    context: Context,
    private val gain: JaugeRare.Gain,
    niveau: String?,
    principale: Int,
    sombre: Boolean,
    anime: Boolean
) : LinearLayout(context) {

    private val d = resources.displayMetrics.density
    private val maintenant = JaugeRare.etat(context)
    private val etapes = gain.etapes(maintenant)
    private val tube = PetitTube(context)
    private val compte: TextView
    private val pastille: TextView
    private val reste: TextView
    private var jouee = false

    init {
        tag = TAG
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding((12 * d).toInt(), (8 * d).toInt(), (12 * d).toInt(), (8 * d).toInt())
        background = GradientDrawable().apply {
            cornerRadius = 12 * d
            setColor(ColorUtils.setAlphaComponent(principale, 0x14))
        }
        // Le tube saute sans être rogné par sa ligne.
        clipChildren = false
        clipToPadding = false
        isClickable = true
        isFocusable = true
        setOnClickListener { JaugeRare.expliquer(context) }

        // La couleur de la carte à venir, en version qui porte du texte : rare 4,99:1
        // en clair et 5,52:1 en sombre, très rare 8,46:1 et 4,72:1.
        val encre = ColorUtils.blendARGB(
            etapes.first().palier.couleur, if (sombre) Color.WHITE else Color.BLACK, if (sombre) .7f else .25f
        )
        addView(tube.apply {
            graduation = 1
            isClickable = false
            isFocusable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }, LayoutParams((48 * d).toInt(), (75 * d).toInt()).apply { marginEnd = (12 * d).toInt() })

        val colonne = LinearLayout(context).apply { orientation = VERTICAL }
        val plafond = gain.sources.isEmpty() && gain.retenus
        compte = TextView(context).apply {
            textSize = if (plafond) 14f else 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
        }
        pastille = TextView(context).apply {
            text = niveau
            maxLines = 1
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(encre)
            setPadding((9 * d).toInt(), (1 * d).toInt(), (9 * d).toInt(), (2 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 12 * d
                setStroke((1.5f * d).toInt(), encre)
            }
        }
        colonne.addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(compte)
            if (niveau != null && JaugeRare.DU_NIVEAU in gain.sources) addView(
                pastille, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply { marginStart = (8 * d).toInt() }
            )
            // Une partie sans étoile n'a rien versé : la ligne dit seulement où l'on en est.
            if (gain.sources.isEmpty() && !plafond) visibility = GONE
        })
        reste = TextView(context).apply {
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(principale)
        }
        colonne.addView(reste)
        addView(colonne, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f))

        poserLaFin()
        contentDescription = listOf(compte.text, reste.text).filter { it.isNotEmpty() }.joinToString(". ")
        if (anime && gain.sources.isNotEmpty()) {
            compte.visibility = INVISIBLE
            pastille.alpha = 0f
            tube.poser(etapes.first())
            reste.text = JaugeRare.texteNu(context, etapes.first())
        }
    }

    /** Le dernier état : le gain entier, la jauge comme elle est vraiment. */
    private fun poserLaFin() {
        compte.visibility = VISIBLE
        compte.text = when {
            gain.sources.isNotEmpty() -> points(gain.sources.size)
            gain.retenus -> context.getString(R.string.jauge_du_jour, maintenant.duJour, JaugeRare.PLAFOND_DU_JOUR)
            else -> ""
        }
        pastille.alpha = 1f
        tube.poser(maintenant)
        reste.text = listOfNotNull(
            // La carte est sortie de la pochette : c'est cette partie qui l'a gagnée.
            context.getString(R.string.jauge_pleine).takeIf { maintenant.donnees > gain.avant.donnees },
            context.getString(R.string.jauge_reprend_demain).takeIf { gain.retenus },
            JaugeRare.texteNu(context, maintenant)
        ).joinToString("\n")
    }

    private fun points(n: Int) = resources.getQuantityString(R.plurals.jauge_gain, n, n)

    /** Verse les points un par un. [etoiles] sont celles du bilan, dans l'ordre. */
    fun jouer(hote: ViewGroup, etoiles: List<View>) {
        if (jouee || gain.sources.isEmpty()) return
        jouee = true
        verser(0, hote, etoiles)
    }

    private fun verser(i: Int, hote: ViewGroup, etoiles: List<View>) {
        if (!isAttachedToWindow) return
        if (i >= gain.sources.size) {
            poserLaFin()
            return
        }
        val source = gain.sources[i]
        val depart = if (source == JaugeRare.DU_NIVEAU) {
            pastille.animate().alpha(1f).setDuration(220).start()
            pastille.takeIf { it.parent != null }
        } else {
            etoiles.getOrNull(source)?.also { Gerbe.sauter(it) }
        }
        val suite = {
            if (isAttachedToWindow) {
                compte.text = points(i + 1)
                if (compte.visibility != VISIBLE) compte.visibility = VISIBLE
                val e = etapes[i + 1]
                reste.text = if (e.prete) context.getString(R.string.jauge_pleine) else JaugeRare.texteNu(context, e)
                // Pleine, elle se laisse regarder avant de repartir.
                tube.verser(e) { postDelayed({ verser(i + 1, hote, etoiles) }, if (e.prete) 900L else 120L) }
            }
        }
        if (depart == null) { suite(); return }
        postDelayed({
            if (isAttachedToWindow) {
                val ou = IntArray(2).also { depart.getLocationInWindow(it) }
                val boite = RectF(
                    ou[0].toFloat(), ou[1].toFloat(),
                    (ou[0] + depart.width).toFloat(), (ou[1] + depart.height).toFloat()
                )
                // La goutte prend la couleur de la carte qu'elle remplit.
                Gerbe.goutte(hote, boite, tube, etapes[i + 1].palier.couleur, suite)
            }
        }, if (source == JaugeRare.DU_NIVEAU) 400L else 0L)
    }

    companion object {
        const val TAG = "jauge_du_bilan"
    }
}
