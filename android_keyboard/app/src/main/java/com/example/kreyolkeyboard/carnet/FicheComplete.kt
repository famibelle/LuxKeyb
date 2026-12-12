package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary

/**
 * La fiche du mot en page entière : idée 15 de `IDEES-A-EXPLORER.md`,
 * reprise du lien « Voir la fiche du perso » de Kyara.
 *
 * Le dos de la carte ([FicheDuMot]) a la taille d'une carte et doit couper :
 * trois phrases au plus, les formes en une ligne. La page dit tout ce que
 * l'appli sait du mot, dans l'ordre où on le cherche :
 *
 * 1. la carte, le mot, sa nature et sa rareté ;
 * 2. tous ses sens ;
 * 3. toutes ses formes, celles déjà au carnet marquées ;
 * 4. toutes ses phrases d'exemple, avec leur traduction (douze au plus) ;
 * 5. les jeux où le retrouver, comptés grille par grille ([OuTrouver]) ;
 * 6. votre histoire avec la carte ;
 * 7. le dictionnaire officiel, et la source des sens et des phrases.
 *
 * Les formes du LOD n'ont pas d'étiquette grammaticale dans les données de
 * l'appli : elles se montrent en grille, sans « pluriel » ni « participe »
 * qu'on aurait dû deviner.
 *
 * Lit les grilles et les phrases des jeux : la page s'ouvre tout de suite, et
 * se remplit dès que tout est lu, **hors du fil principal**.
 */
object FicheComplete {

    private const val PAPIER = 0xFFFBF6EA.toInt()
    private const val ENCRE = 0xFF1C1C1C.toInt()
    private const val TEXTE = 0xFF333333.toInt()
    private const val DOUX = 0xFF6D6D6D.toInt()
    private const val MAX_EXEMPLES = 12

    /**
     * L'étiquette des pages posées par-dessus le carnet (cette fiche,
     * l'[AdventsKalenner]) : Retour ferme la plus haute avant la carte.
     */
    const val SURCOUCHE = "surcouche"

    /** Ce que la page affiche, lu hors du fil principal. */
    private class Donnees(
        val fiche: TranslationDictionary.Resultat,
        val exemples: List<TranslationDictionary.Exemple>,
        val gagnees: Set<String>,
        val ouRetrouver: List<String>
    )

    fun ouvrir(hote: FrameLayout, c: ContenuCarte): View {
        val ctx = hote.context
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val accent = c.rarete.couleur

        val page = FrameLayout(ctx).apply {
            setBackgroundColor(PAPIER)
            isClickable = true
            elevation = dp(16f).toFloat()
            tag = SURCOUCHE
        }
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(8f), dp(20f), dp(32f))
        }
        // La barre du haut garde la croix hors du texte qui défile dessous.
        val barre = dp(52f)
        page.addView(ScrollView(ctx).apply { addView(colonne) }, FrameLayout.LayoutParams(-1, -1).apply { topMargin = barre })
        page.addView(FrameLayout(ctx).apply {
            setBackgroundColor(PAPIER)
            elevation = dp(2f).toFloat()
            addView(TextView(ctx).apply {
                text = "✕"
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(ENCRE)
                setPadding(dp(18f), 0, dp(18f), 0)
                contentDescription = ctx.getString(R.string.fermer)
                setOnClickListener { hote.removeView(page) }
            }, FrameLayout.LayoutParams(-2, -1, Gravity.END))
        }, FrameLayout.LayoutParams(-1, barre, Gravity.TOP))

        // L'en-tête : la carte, puis le mot, sa nature et sa rareté.
        val entete = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val cote = dp(116f)
        entete.addView(CarteCarnet.vignette(ctx, c, cote), LinearLayout.LayoutParams(cote, cote))
        val titre = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16f), 0, 0, 0)
        }
        titre.addView(TextView(ctx).apply {
            text = c.carte.forme
            textSize = 28f
            setTypeface(Typeface.SERIF, Typeface.BOLD)
            setTextColor(ENCRE)
        })
        titre.addView(TextView(ctx).apply {
            text = c.rarete.symbole + "  " + ctx.getString(c.rarete.libelle)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(accent)
            setPadding(0, dp(2f), 0, 0)
        })
        entete.addView(titre, LinearLayout.LayoutParams(0, -2, 1f))
        colonne.addView(entete)
        colonne.addView(TextView(ctx).apply {
            text = FicheDuMot.phraseRarete(ctx, c.rarete)
            textSize = 14f
            setTypeface(null, Typeface.ITALIC)
            setTextColor(DOUX)
            setPadding(0, dp(12f), 0, 0)
        })

        val attente = ProgressBar(ctx).apply { isIndeterminate = true }
        colonne.addView(attente, LinearLayout.LayoutParams(dp(36f), dp(36f)).apply {
            gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(32f)
        })

        val principal = Handler(Looper.getMainLooper())
        Thread {
            val donnees = runCatching { lire(ctx, c) }.getOrNull()
            principal.post {
                if (page.parent == null) return@post
                colonne.removeView(attente)
                if (donnees != null) remplir(ctx, colonne, c, donnees, titre)
            }
        }.start()

        hote.addView(page, ViewGroup.LayoutParams(-1, -1))
        return page
    }

    private fun lire(ctx: Context, c: ContenuCarte): Donnees {
        TranslationDictionary.charger(ctx)
        TranslationDictionary.chargerExemples(ctx)
        val fiche = TranslationDictionary.fiche(ctx, c.carte.forme)
        return Donnees(
            fiche = fiche,
            exemples = runCatching { TranslationDictionary.exemplesTraduits(ctx, fiche) }.getOrDefault(emptyList()),
            gagnees = Carnet.cartes(ctx).mapTo(HashSet()) { it.forme },
            ouRetrouver = if (c.carte.nombre != null) emptyList() else OuTrouver.lignesMot(ctx, c.carte.forme)
        )
    }

    private fun remplir(ctx: Context, colonne: LinearLayout, c: ContenuCarte, donnees: Donnees, titre: LinearLayout) {
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val res = ctx.resources
        val accent = c.rarete.couleur
        val fiche = donnees.fiche

        FicheDuMot.pastilleNature(ctx, fiche.mot)?.let { titre.addView(it) }

        fun section(texte: String) = colonne.addView(TextView(ctx).apply {
            text = texte.uppercase()
            textSize = 12f
            letterSpacing = 0.08f
            setTypeface(null, Typeface.BOLD)
            setTextColor(accent)
            setPadding(0, dp(24f), 0, dp(8f))
        })
        fun puce(texte: CharSequence) = colonne.addView(TextView(ctx).apply {
            text = SpannableStringBuilder("•  ").append(texte)
            textSize = 15f
            setTextColor(TEXTE)
            setLineSpacing(0f, 1.12f)
            setPadding(0, 0, 0, dp(4f))
        })

        // Tous les sens.
        val sens = fiche.glose.split(", ").filter { it.isNotBlank() }
        if (sens.isNotEmpty()) {
            section(ctx.getString(R.string.sa_en_francais))
            sens.forEach { puce(it) }
        }

        // Toutes les formes, en grille ; celles du carnet en couleur et en gras.
        val formes = (listOf(fiche.mot) + fiche.formes).distinct()
        if (formes.size > 1) {
            section(ctx.getString(R.string.sa_autres_formes))
            val grille = GridLayout(ctx).apply { columnCount = 2 }
            formes.forEach { f ->
                val gagnee = f in donnees.gagnees
                grille.addView(TextView(ctx).apply {
                    text = f
                    textSize = 15f
                    setTypeface(null, if (gagnee) Typeface.BOLD else Typeface.NORMAL)
                    setTextColor(if (gagnee) ENCRE else 0xFF8A8A8A.toInt())
                    setPadding(dp(10f), dp(7f), dp(10f), dp(7f))
                    background = GradientDrawable().apply {
                        cornerRadius = 8f * d
                        setColor(if (gagnee) Color.WHITE else 0x00000000)
                        setStroke(dp(1f), if (gagnee) accent else 0xFFE0D8C6.toInt())
                    }
                    layoutParams = GridLayout.LayoutParams(
                        GridLayout.spec(GridLayout.UNDEFINED),
                        GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    ).apply { width = 0; setMargins(0, 0, dp(8f), dp(8f)) }
                })
            }
            colonne.addView(grille, LinearLayout.LayoutParams(-1, -2))
            colonne.addView(TextView(ctx).apply {
                text = ctx.getString(R.string.dos_famille_legende)
                textSize = 12f
                setTextColor(DOUX)
            })
        }

        // Toutes les phrases, avec leur traduction.
        val exemples = donnees.exemples.take(MAX_EXEMPLES)
        if (exemples.isNotEmpty()) {
            section(res.getQuantityString(R.plurals.fiche_exemples, exemples.size))
            exemples.forEach { e ->
                colonne.addView(TextView(ctx).apply {
                    text = SpannableStringBuilder(
                        TranslationDictionary.enGras(e.phrase, listOf(c.carte.forme) + fiche.formes)
                    ).apply {
                        e.traduction?.let { t ->
                            append("\n")
                            val debut = length
                            append(t)
                            setSpan(RelativeSizeSpan(0.9f), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            setSpan(ForegroundColorSpan(DOUX), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        }
                    }
                    textSize = 15f
                    setTextColor(TEXTE)
                    setLineSpacing(0f, 1.18f)
                    setPadding(dp(12f), dp(10f), dp(12f), dp(10f))
                    background = GradientDrawable().apply {
                        cornerRadius = 10f * d
                        setColor(0xFFF3EEE2.toInt())
                    }
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8f) }
                })
            }
        }

        // Où le retrouver : les grilles et les phrases qui le contiennent.
        if (donnees.ouRetrouver.isNotEmpty()) {
            section(ctx.getString(R.string.fiche_ou_retrouver))
            donnees.ouRetrouver.forEach { puce(it) }
        }

        // Votre histoire avec la carte.
        section(ctx.getString(R.string.dos_histoire))
        FicheDuMot.lignesHistoire(ctx, c).forEach { puce(it) }

        // Le dictionnaire officiel, et d'où viennent les sens et les phrases.
        colonne.addView(TextView(ctx).apply {
            text = ctx.getString(R.string.sa_voir_sur_le_dictionnaire_officiel)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF2C7A8C.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(14f), dp(12f), dp(14f), dp(12f))
            background = GradientDrawable().apply {
                cornerRadius = 24f * d
                setColor(Color.WHITE)
                setStroke(dp(1.2f), 0xFFB9D6DD.toInt())
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(28f) }
            isClickable = true
            setOnClickListener { FicheDuMot.ouvrirLod(ctx, fiche.mot) }
        })
        colonne.addView(TextView(ctx).apply {
            text = ctx.getString(R.string.sa_traductions_et_exemples_issus_du)
            textSize = 12f
            setTextColor(DOUX)
            setPadding(0, dp(14f), 0, 0)
        })
    }
}
