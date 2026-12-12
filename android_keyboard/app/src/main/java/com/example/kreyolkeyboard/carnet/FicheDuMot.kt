package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary

/**
 * Le dos de la carte ouverte : la fiche du mot. Idées 10 à 16 de
 * `IDEES-A-EXPLORER.md`, reprises de la fiche « wiki » des cartes de Kyara,
 * qui dit tout de la carte qu'on tient.
 *
 * Le recto dit le mot, un sens et une phrase ; le dos dit le reste, ce que la
 * carte n'a pas la place de porter :
 *
 * - tous les **sens**, quand le recto n'en montre que le premier ;
 * - jusqu'à trois **phrases**, avec leur traduction ;
 * - les **autres formes** du mot, celles déjà gagnées en gras : la famille se
 *   lit comme une petite série à compléter ;
 * - **votre histoire** avec le mot : combien de fois les jeux l'ont donné, où
 *   il en est dans la révision, quand il revient ;
 * - une phrase pour sa **rareté**, sans chiffre : le rang de fréquence ne dit
 *   rien à personne, « on le lit rarement » si ;
 * - le lien vers le **dictionnaire officiel**, comme la fiche du Wierderbuch.
 *
 * Même taille que la carte, qu'elle remplace le temps d'un retournement : ce
 * n'est pas une fenêtre de plus, c'est l'autre face du même objet.
 */
object FicheDuMot {

    private const val ENCRE = 0xFF1C1C1C.toInt()
    private const val TEXTE = 0xFF333333.toInt()
    private const val DOUX = 0xFF6D6D6D.toInt()

    /** La rareté en une phrase, sans le rang qui l'a décidée. */
    internal fun phraseRarete(context: Context, r: Rarete): String = context.getString(
        when (r) {
            Rarete.COMMUN -> R.string.dos_rarete_0
            Rarete.PEU_COMMUN -> R.string.dos_rarete_1
            Rarete.RARE -> R.string.dos_rarete_2
            Rarete.TRES_RARE -> R.string.dos_rarete_3
        }
    )

    /** La pastille de la nature du mot (nom, verbe…), ou `null`. */
    internal fun pastilleNature(context: Context, mot: String): TextView? {
        val nature = TranslationDictionary.categorie(context, mot) ?: return null
        val d = context.resources.displayMetrics.density
        return TextView(context).apply {
            text = context.getString(nature)
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF37474F.toInt())
            setPadding((10 * d).toInt(), (3 * d).toInt(), (10 * d).toInt(), (3 * d).toInt())
            background = GradientDrawable().apply {
                cornerRadius = 12f * d
                setColor(0xFFECEFF1.toInt())
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (4 * d).toInt() }
        }
    }

    /** L'histoire de la carte : les rencontres, la révision, la provenance. */
    internal fun lignesHistoire(context: Context, c: ContenuCarte): List<String> {
        val res = context.resources
        val lignes = mutableListOf<String>()
        val vues = c.carte.rencontres.coerceAtLeast(1)
        lignes += res.getQuantityString(R.plurals.dos_rencontres, vues, vues)
        val boite = c.carte.boite
        if (boite >= Widderhuelen.BOITE_ACQUISE) {
            lignes += context.getString(R.string.dos_acquise)
        } else {
            lignes += context.getString(R.string.dos_niveau, boite, Widderhuelen.BOITE_ACQUISE)
            if (c.carte.jourEcheance != Widderhuelen.JAMAIS_PLANIFIEE) {
                val dans = c.carte.jourEcheance - Widderhuelen.aujourdHui()
                lignes += when {
                    dans <= 0 -> context.getString(R.string.dos_prochaine_aujourdhui)
                    dans == 1 -> context.getString(R.string.dos_prochaine_demain)
                    else -> res.getQuantityString(R.plurals.dos_prochaine_dans, dans, dans)
                }
            }
        }
        CarteCarnet.provenance(context, c.carte)?.let { lignes += it }
        return lignes
    }

    /**
     * [surFicheComplete] : ouvre la fiche en page entière ([FicheComplete]) ;
     * `null` pour ne pas proposer le bouton.
     */
    fun vue(
        context: Context, c: ContenuCarte, largeur: Int, hauteur: Int,
        surFicheComplete: (() -> Unit)? = null,
        surToucher: () -> Unit
    ): View {
        val d = context.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val res = context.resources
        val fiche = TranslationDictionary.fiche(context, c.carte.forme)
        val accent = c.rarete.couleur

        val colonne = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(18f), dp(20f), dp(14f))
        }

        fun section(titre: String) = colonne.addView(TextView(context).apply {
            text = titre
            textSize = 11.5f
            letterSpacing = 0.08f
            setTypeface(null, Typeface.BOLD)
            setTextColor(accent)
            setPadding(0, dp(16f), 0, dp(6f))
        })

        // Le mot et son palier.
        colonne.addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = c.carte.forme
                textSize = 26f
                setTypeface(Typeface.SERIF, Typeface.BOLD)
                setTextColor(ENCRE)
            })
            addView(TextView(context).apply {
                text = c.rarete.symbole
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(accent)
                }
                layoutParams = LinearLayout.LayoutParams(dp(34f), dp(34f))
                contentDescription = context.getString(c.rarete.libelle)
            })
        })
        pastilleNature(context, fiche.mot)?.let { colonne.addView(it) }
        colonne.addView(TextView(context).apply {
            text = phraseRarete(context, c.rarete)
            textSize = 14f
            setTypeface(null, Typeface.ITALIC)
            setTextColor(DOUX)
            setPadding(0, dp(8f), 0, 0)
        })

        // Tous les sens.
        val sens = fiche.glose.split(", ").filter { it.isNotBlank() }
        if (sens.isNotEmpty()) {
            section(context.getString(R.string.sa_en_francais))
            sens.forEach { s ->
                colonne.addView(TextView(context).apply {
                    text = "•  $s"
                    textSize = 15f
                    setTextColor(TEXTE)
                    setLineSpacing(0f, 1.1f)
                    setPadding(0, 0, 0, dp(3f))
                })
            }
        }

        // Les phrases, avec leur traduction.
        val exemples = runCatching { TranslationDictionary.exemplesTraduits(context, fiche) }
            .getOrDefault(emptyList()).take(3)
        if (exemples.isNotEmpty()) {
            section(res.getQuantityString(R.plurals.fiche_exemples, exemples.size).uppercase())
            exemples.forEachIndexed { i, e ->
                colonne.addView(TextView(context).apply {
                    text = SpannableStringBuilder(
                        TranslationDictionary.enGras(e.phrase, listOf(c.carte.forme) + fiche.formes)
                    ).apply {
                        e.traduction?.let { t ->
                            append("\n")
                            val debut = length
                            append(t)
                            setSpan(RelativeSizeSpan(0.88f), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            setSpan(ForegroundColorSpan(DOUX), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        }
                    }
                    textSize = 14f
                    setTextColor(TEXTE)
                    setLineSpacing(0f, 1.18f)
                    setPadding(dp(10f), dp(8f), dp(10f), dp(8f))
                    background = GradientDrawable().apply {
                        cornerRadius = 10f * d
                        setColor(0xFFF3EEE2.toInt())
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply { if (i < exemples.size - 1) bottomMargin = dp(8f) }
                })
            }
        }

        // Les autres formes, les gagnées en gras.
        val formes = (listOf(fiche.mot) + fiche.formes).distinct()
        if (formes.size > 1) {
            val gagnees = Carnet.cartes(context).mapTo(HashSet()) { it.forme }
            section(context.getString(R.string.sa_autres_formes))
            colonne.addView(TextView(context).apply {
                text = SpannableStringBuilder().apply {
                    formes.forEachIndexed { i, f ->
                        // Le point reste au bout de la ligne, jamais en tête de la suivante.
                        if (i > 0) append("\u00A0·  ")
                        val debut = length
                        append(f)
                        if (f in gagnees) {
                            setSpan(StyleSpan(Typeface.BOLD), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            setSpan(ForegroundColorSpan(ENCRE), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        } else {
                            setSpan(ForegroundColorSpan(0xFF9E9E9E.toInt()), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        }
                    }
                }
                textSize = 15f
                setLineSpacing(0f, 1.2f)
            })
            colonne.addView(TextView(context).apply {
                text = context.getString(R.string.dos_famille_legende)
                textSize = 12f
                setTextColor(DOUX)
                setPadding(0, dp(4f), 0, 0)
            })
        }

        // L'histoire de la carte : les rencontres et la révision.
        section(context.getString(R.string.dos_histoire))
        lignesHistoire(context, c).forEach { l ->
            colonne.addView(TextView(context).apply {
                text = "•  $l"
                textSize = 14f
                setTextColor(TEXTE)
                setPadding(0, 0, 0, dp(3f))
            })
        }

        // La fiche entière : tous les exemples, toutes les formes, où retrouver le mot.
        if (surFicheComplete != null) colonne.addView(TextView(context).apply {
            text = context.getString(R.string.fiche_voir_tout)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
            background = GradientDrawable().apply {
                cornerRadius = 22f * d
                setColor(accent)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(18f) }
            isClickable = true
            setOnClickListener { surFicheComplete() }
        })
        // Le dictionnaire officiel, comme la fiche du Wierderbuch.
        colonne.addView(TextView(context).apply {
            text = context.getString(R.string.sa_voir_sur_le_dictionnaire_officiel)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF2C7A8C.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(14f), dp(10f), dp(14f), dp(10f))
            background = GradientDrawable().apply {
                cornerRadius = 22f * d
                setColor(Color.WHITE)
                setStroke(dp(1.2f), 0xFFB9D6DD.toInt())
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(if (surFicheComplete != null) 10f else 18f) }
            isClickable = true
            setOnClickListener { ouvrirLod(context, fiche.mot) }
        })
        colonne.addView(TextView(context).apply {
            text = "↻  " + context.getString(R.string.dos_revenir)
            textSize = 12f
            setTextColor(DOUX)
            gravity = Gravity.CENTER
            setPadding(0, dp(12f), 0, 0)
        })

        val defile = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            addView(colonne)
            setOnTouchListener(Toucher(context, surToucher))
        }
        return FrameLayout(context).apply {
            layoutParams = FrameLayout.LayoutParams(largeur, hauteur, Gravity.CENTER)
            background = GradientDrawable().apply {
                cornerRadius = 16f * d
                setColor(0xFFFBF6EA.toInt())
                setStroke(dp(3f), accent)
            }
            clipToOutline = true
            elevation = 6f * d
            setPadding(dp(3f), dp(3f), dp(3f), dp(3f))
            addView(defile, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
            ))
        }
    }

    /** La page du mot sur lod.lu, ou sa recherche : voir le Wierderbuch. */
    internal fun ouvrirLod(context: Context, mot: String) {
        val article = TranslationDictionary.articleLod(context, mot)
        val url = if (article != null) "https://lod.lu/artikel/" + Uri.encode(article)
        else "https://lod.lu/sich/lb/" + Uri.encode(mot)
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Toast.makeText(context, R.string.sa_impossible_ouvrir_lod_lu, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Un appui bref et immobile : le seul geste qui retourne la carte. Un
     * doigt qui glisse (défilement, inclinaison, feuilletage) n'est pas un
     * appui. Ne consomme rien, pour laisser le geste à qui le veut.
     */
    class Toucher(context: Context, private val surAppui: () -> Unit) : View.OnTouchListener {
        private val ecart = android.view.ViewConfiguration.get(context).scaledTouchSlop
        private var x = 0f
        private var y = 0f
        private var t = 0L
        private var bouge = false

        override fun onTouch(v: View, e: android.view.MotionEvent): Boolean {
            when (e.actionMasked) {
                android.view.MotionEvent.ACTION_DOWN -> {
                    x = e.rawX; y = e.rawY; t = e.eventTime; bouge = false
                }
                android.view.MotionEvent.ACTION_MOVE ->
                    if (kotlin.math.abs(e.rawX - x) > ecart || kotlin.math.abs(e.rawY - y) > ecart) bouge = true
                android.view.MotionEvent.ACTION_UP ->
                    // Sous le quart de seconde qui met la carte en main ([Carton]).
                    if (!bouge && e.eventTime - t < 220) surAppui()
            }
            return false
        }
    }
}
