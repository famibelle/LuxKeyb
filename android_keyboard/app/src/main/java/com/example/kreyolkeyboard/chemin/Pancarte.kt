package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.kreyolkeyboard.Matiere

/**
 * Le petit papier qui s'ouvre près de ce qu'on tient sous le doigt : un mot
 * ou une phrase en luxembourgeois, son sens dessous, et parfois de quoi
 * répondre. Une erreur ne dit rien : la réponse pâlit, et l'on essaie encore.
 */
internal class Pancarte(context: Context, nuit: Boolean) : LinearLayout(context) {

    private val d = resources.displayMetrics.density
    private val encre = if (nuit) Nuit.encre else Matiere.couleur(Matiere.ENCRE)
    private val attenuee = if (nuit) Nuit.encreAttenuee else Matiere.couleur(Matiere.ENCRE_ATTENUEE)
    private val touche = if (nuit) Nuit.fond else Color.parseColor("#EFE7D6")
    private val vert = Color.parseColor("#00695C")

    private val titre = texte(20f, encre, true)
    private val sens = texte(15f, attenuee, false)
    private val rangee = LinearLayout(context).apply {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    private val poses = ArrayList<TextView>()

    /** Une question attend sa réponse : le papier reste ouvert plus longtemps. */
    var attend = false
        private set

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        background = Matiere.pilule(context, Matiere.PAPIER, 16f).also {
            if (nuit) (it as? android.graphics.drawable.GradientDrawable)?.setColor(Nuit.papier)
        }
        elevation = 8f * d
        setPadding(dp(16f), dp(10f), dp(16f), dp(12f))
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        // Le papier prend les doigts qui tombent sur lui : ils ne sont pas pour la carte.
        isClickable = true
        // À leur largeur, pas à celle du papier : sinon une phrase se plierait à celle de ses boutons.
        addView(titre, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        addView(sens, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        addView(rangee, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(8f)
        })
        dire("", null)
    }

    private fun dp(v: Float) = (v * d).toInt()

    private fun texte(taille: Float, couleur: Int, gras: Boolean) = TextView(context).apply {
        textSize = taille
        setTextColor(couleur)
        gravity = Gravity.CENTER
        if (gras) setTypeface(null, Typeface.BOLD)
    }

    /** [mot] en grand, [traduction] dessous, sauf en luxembourgeois où elle le répéterait. */
    fun dire(mot: CharSequence, traduction: CharSequence?) {
        titre.text = mot
        titre.textSize = if (mot.length > 24) 17f else 21f
        sens.text = traduction ?: ""
        sens.visibility = if (traduction.isNullOrEmpty()) View.GONE else View.VISIBLE
        rangee.removeAllViews()
        poses.clear()
        rangee.visibility = View.GONE
        attend = false
    }

    private fun bouton(libelle: String, suite: (TextView) -> Unit) = texte(18f, encre, true).apply {
        text = libelle
        background = Matiere.pilule(context, Matiere.PAPIER, 14f).also {
            (it as? android.graphics.drawable.GradientDrawable)?.setColor(touche)
        }
        minWidth = dp(48f)
        minHeight = dp(48f)
        setPadding(dp(12f), 0, dp(12f), 0)
        isClickable = true
        isFocusable = true
        setOnClickListener { suite(this) }
        // Cinq par ligne : un mot long ne déborde pas d'un petit téléphone.
        if (poses.size % 5 == 0) rangee.addView(
            LinearLayout(context).apply { gravity = Gravity.CENTER },
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
        )
        poses += this
        (rangee.getChildAt(rangee.childCount - 1) as LinearLayout).addView(
            this, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(3f); marginEnd = dp(3f); topMargin = dp(3f); bottomMargin = dp(3f)
            }
        )
        rangee.visibility = View.VISIBLE
    }

    /** Un bouton qui n'est pas une question : réécouter, lire la suite. */
    fun agir(libelle: String, description: String, suite: (View) -> Unit) {
        bouton(libelle) { suite(it) }.contentDescription = description
    }

    /** Plusieurs réponses, dont [juste]. */
    fun proposer(choix: List<String>, juste: String, reussi: () -> Unit) {
        attend = true
        for (c in choix) bouton(c) { b ->
            if (!attend) return@bouton
            if (c == juste) {
                attend = false
                valider(b)
                reussi()
            } else ecarter(b)
        }
    }

    /** Les lettres de [mot] à toucher dans l'ordre ; [lettres] peut en compter de trop. */
    fun epeler(mot: String, lettres: List<Char>, pose: () -> Unit, reussi: () -> Unit) {
        attend = true
        var rang = 0
        fun montrer() {
            titre.text = mot.indices.joinToString(" ") { if (it < rang) mot[it].toString() else "_" }
        }
        montrer()
        for (l in lettres) bouton(l.toString()) { b ->
            if (!attend || !b.isEnabled || l != mot[rang]) return@bouton
            rang++
            montrer()
            ecarter(b)
            if (rang < mot.length) pose() else {
                attend = false
                titre.text = mot
                titre.setTextColor(vert)
                reussi()
            }
        }
    }

    private fun valider(b: TextView) {
        (b.background as? android.graphics.drawable.GradientDrawable)?.setColor(vert)
        b.setTextColor(Color.WHITE)
    }

    private fun ecarter(b: TextView) {
        b.isEnabled = false
        b.alpha = .35f
    }

    /** Pour les tests : les boutons, dans l'ordre. */
    internal val boutons: List<TextView> get() = poses
    internal val mot: String get() = titre.text.toString()
}
