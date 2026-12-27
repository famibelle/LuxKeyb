package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.text.style.UnderlineSpan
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
 * Le dos de la carte ouverte. Idées 10 à 16 de `IDEES-A-EXPLORER.md`,
 * reprises de la fiche « wiki » des cartes de Kyara, puis idée 33 : le dos
 * ne garde que ce qui se lit d'un coup d'œil (le mot, sa nature, sa rareté
 * en une phrase sans chiffre, son premier sens, une phrase et sa traduction,
 * d'où vient la carte et où en est sa révision), et mène à la fiche entière
 * ([FicheComplete]) pour le reste : tous les sens, les autres phrases, les
 * autres formes, le dictionnaire officiel.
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

    /**
     * La phrase d'exemple du dos. Celle du recto si elle est traduite ; sinon
     * la première de [duMot] qui l'est, parce que le dos est là pour faire
     * comprendre ; sinon celle du recto, seule. `null` pour un nombre, dont le
     * recto porte une décomposition et non une phrase.
     */
    internal fun phraseDuDos(
        c: ContenuCarte, duMot: List<TranslationDictionary.Exemple>
    ): TranslationDictionary.Exemple? {
        if (c.carte.nombre != null) return null
        val duRecto = c.exemple?.let {
            TranslationDictionary.Exemple(it, c.traductionExemple, c.vedettesExemple)
        }
        if (duRecto?.traduction != null) return duRecto
        return duMot.firstOrNull { it.traduction != null } ?: duRecto
    }

    /**
     * [texte] avec un trait sous ce qu'il a déjà en gras : le mot de la carte,
     * dans la phrase ([TranslationDictionary.enGras]) comme dans sa traduction
     * ([TranslationDictionary.glosEnGras]).
     */
    internal fun souligner(texte: CharSequence): CharSequence {
        val rendu = SpannableString(texte)
        rendu.getSpans(0, rendu.length, StyleSpan::class.java).forEach {
            rendu.setSpan(
                UnderlineSpan(), rendu.getSpanStart(it), rendu.getSpanEnd(it),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
        return rendu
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
     * Le dos, qui tient dans la carte sans défiler (idée 33 de
     * `IDEES-A-EXPLORER.md`, 2026-12-13, d'après le dos des cartes de Kyara) :
     * ce qui se lit d'un coup d'œil, et rien d'autre. Les autres exemples, les
     * autres formes, l'histoire détaillée et le dictionnaire officiel sont dans la
     * fiche entière ([FicheComplete]) : sur le dos, la liste des formes était
     * coupée par le bas de la carte.
     *
     * - en haut, le palier en pastille et le numéro de la carte, comme au pied
     *   du recto ;
     * - le mot en grand, sa nature, sa rareté en une phrase, son premier sens ;
     * - une phrase d'exemple et sa traduction dans la langue de l'appli, le mot
     *   souligné dans les deux (propriétaire, 2026-12-27) ;
     * - deux cases côte à côte : d'où vient la carte, et où elle en est de sa
     *   révision (une jauge d'un cran par niveau) ;
     * - en bas, « Voir toute la fiche ».
     *
     * Le défilement reste possible, pour un très petit écran, une police
     * agrandie ou une phrase très longue.
     *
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
        val papier = 0xFFF3EEE2.toInt()

        val colonne = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), dp(16f), dp(20f), 0)
        }

        fun titre(texte: String, haut: Float = 14f) = TextView(context).apply {
            text = texte
            textSize = 11f
            letterSpacing = 0.08f
            setTypeface(null, Typeface.BOLD)
            setTextColor(accent)
            setPadding(0, dp(haut), 0, dp(4f))
        }

        // Le palier et le numéro de la carte.
        colonne.addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(context).apply {
                text = c.rarete.symbole + "  " + context.getString(c.rarete.libelle)
                textSize = 12.5f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(dp(10f), dp(3f), dp(12f), dp(3f))
                background = GradientDrawable().apply {
                    cornerRadius = 12f * d
                    setColor(accent)
                }
            })
            addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
            addView(TextView(context).apply {
                text = context.getString(R.string.carte_serie, CarteCarnet.numero(context, c.carte))
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(DOUX)
            })
        })

        // Le mot, sa nature et sa rareté en une phrase.
        colonne.addView(TextView(context).apply {
            text = c.carte.forme
            textSize = 30f
            setTypeface(Typeface.SERIF, Typeface.BOLD)
            setTextColor(ENCRE)
            setPadding(0, dp(10f), 0, 0)
        })
        pastilleNature(context, fiche.mot)?.let { colonne.addView(it) }
        colonne.addView(TextView(context).apply {
            text = phraseRarete(context, c.rarete)
            textSize = 14f
            setTypeface(null, Typeface.ITALIC)
            setTextColor(DOUX)
            setPadding(0, dp(8f), 0, 0)
        })

        // Le premier sens, en grand : les autres sont dans la fiche entière.
        val sens = fiche.glose.split(", ").firstOrNull { it.isNotBlank() } ?: c.glose.takeIf { it.isNotBlank() }
        if (sens != null) {
            colonne.addView(titre(context.getString(R.string.sa_en_francais), haut = 12f))
            colonne.addView(TextView(context).apply {
                text = sens
                textSize = 18f
                setTextColor(TEXTE)
                maxLines = 2
                ellipsize = android.text.TextUtils.TruncateAt.END
            })
        }

        // La phrase du mot, puis sa traduction quand le ZLS en a publié une.
        phraseDuDos(c, TranslationDictionary.exemplesTraduits(context, fiche))?.let { e ->
            colonne.addView(TextView(context).apply {
                text = souligner(TranslationDictionary.enGras(
                    context.getString(R.string.citation, e.phrase), e.phrase, e.vedettes,
                    c.autresFormes + c.carte.forme))
                textSize = 14f
                setTypeface(null, Typeface.ITALIC)
                setTextColor(TEXTE)
                setPadding(0, dp(8f), 0, 0)
            })
            e.traduction?.let { t ->
                colonne.addView(TextView(context).apply {
                    text = souligner(TranslationDictionary.glosEnGras(t, c.glose))
                    textSize = 13f
                    setTextColor(DOUX)
                    setPadding(0, dp(2f), 0, 0)
                })
            }
        }

        // Deux cases : d'où vient la carte, où en est sa révision.
        fun case(nom: String) = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10f), dp(2f), dp(10f), dp(10f))
            background = GradientDrawable().apply {
                cornerRadius = 10f * d
                setColor(papier)
            }
            addView(titre(nom, haut = 8f))
        }
        fun ligne(texte: String, taille: Float, couleur: Int) = TextView(context).apply {
            text = texte
            textSize = taille
            setTextColor(couleur)
            setLineSpacing(0f, 1.1f)
        }
        val carteCase = case(context.getString(R.string.dos_case_carte)).apply {
            CarteCarnet.provenance(context, c.carte)?.let { addView(ligne(it, 13f, TEXTE)) }
            val vues = c.carte.rencontres.coerceAtLeast(1)
            addView(ligne(res.getQuantityString(R.plurals.dos_rencontres, vues, vues), 12f, DOUX).apply {
                setPadding(0, dp(4f), 0, 0)
            })
        }
        val boite = c.carte.boite.coerceIn(0, Widderhuelen.BOITE_ACQUISE)
        val revisionCase = case(context.getString(R.string.dos_case_revision)).apply {
            // La jauge : un cran par niveau, pleins jusqu'au niveau atteint.
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                for (i in 0 until Widderhuelen.BOITE_ACQUISE) {
                    addView(View(context).apply {
                        background = GradientDrawable().apply {
                            cornerRadius = 3f * d
                            setColor(if (i < boite) accent else 0xFFDDD5C3.toInt())
                        }
                    }, LinearLayout.LayoutParams(0, dp(8f), 1f).apply {
                        if (i > 0) marginStart = dp(3f)
                    })
                }
                contentDescription = context.getString(R.string.dos_niveau, boite, Widderhuelen.BOITE_ACQUISE)
                setPadding(0, dp(2f), 0, dp(6f))
            })
            if (boite >= Widderhuelen.BOITE_ACQUISE) {
                addView(ligne(context.getString(R.string.dos_case_acquise), 13f, TEXTE))
            } else {
                addView(ligne(context.getString(R.string.dos_case_niveau, boite, Widderhuelen.BOITE_ACQUISE), 13f, TEXTE))
                if (c.carte.jourEcheance != Widderhuelen.JAMAIS_PLANIFIEE) {
                    val dans = c.carte.jourEcheance - Widderhuelen.aujourdHui()
                    addView(ligne(when {
                        dans <= 0 -> context.getString(R.string.dos_prochaine_aujourdhui)
                        dans == 1 -> context.getString(R.string.dos_prochaine_demain)
                        else -> res.getQuantityString(R.plurals.dos_prochaine_dans, dans, dans)
                    }, 12f, DOUX).apply { setPadding(0, dp(4f), 0, 0) })
                }
            }
        }
        colonne.addView(LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(carteCase, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
            addView(revisionCase, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                marginStart = dp(8f)
            })
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = dp(14f) })

        // Le bas de la carte, hors du défilement : avec une longue phrase sur
        // un petit écran, c'est le milieu qui défile, jamais le bouton.
        val pied = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20f), 0, dp(20f), dp(12f))
            setOnClickListener { surToucher() }
        }

        // La fiche entière : tous les sens, les exemples, les formes, le dictionnaire.
        if (surFicheComplete != null) pied.addView(TextView(context).apply {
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
            ).apply { topMargin = dp(12f) }
            isClickable = true
            setOnClickListener { surFicheComplete() }
        })
        pied.addView(TextView(context).apply {
            text = "↻  " + context.getString(R.string.dos_revenir)
            textSize = 12f
            setTextColor(DOUX)
            gravity = Gravity.CENTER
            setPadding(0, dp(10f), 0, 0)
        })

        val defile = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            // La colonne remplit la place : un appui dans le vide retourne aussi.
            isFillViewport = true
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
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(defile, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
                addView(pied, LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            }, FrameLayout.LayoutParams(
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
