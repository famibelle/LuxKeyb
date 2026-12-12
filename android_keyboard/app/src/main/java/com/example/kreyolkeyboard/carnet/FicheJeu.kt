package com.example.kreyolkeyboard.carnet

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.chassecroise.ChasseCroiseData
import com.example.kreyolkeyboard.cloze.ClozeData
import com.example.kreyolkeyboard.crossword.CrosswordData

/**
 * La fiche d'un jeu, ouverte depuis sa carte dans Spiller.
 *
 * Idées 10, 11 et 12 de `IDEES-A-EXPLORER.md`, reprises de l'écran « Ouvrir »
 * de Kyara, où chaque paquet montre ce qu'il contient avant qu'on l'ouvre.
 * Chez nous, le paquet, c'est le jeu, et la rareté d'une carte est la
 * fréquence de son mot, pas un tirage : les chiffres sont **fixes** et se
 * calculent sur les données du jeu. Rien à cacher, rien à expliquer.
 *
 * - quatre pavés : les mots à gagner, ceux déjà au carnet, les cartes d'une
 *   grille en moyenne, la carte la plus rare ;
 * - la part de chaque palier parmi les mots du jeu, en barres, chaque barre
 *   avec son symbole (jamais la couleur seule) ;
 * - une garantie, seulement si **toutes** les grilles la tiennent
 *   (`FicheJeuTest` le vérifie sur les actifs livrés).
 *
 * Seuls les jeux aux mots fixes ont une fiche : Kräizwuert, Wuertplaz,
 * Wuertlück, et Zuelwuert pour ses cent un nombres. Les autres tirent leurs
 * mots au hasard.
 *
 * Lit les grilles et les phrases : **hors du fil principal**.
 */
object FicheJeu {

    /** Les jeux qui ont une fiche. */
    val JEUX = setOf(JeuCarte.KRAIZWUERT, JeuCarte.WUERTPLAZ, JeuCarte.WUERTLUECK, JeuCarte.ZUELWUERT)

    data class Stats(
        val jeu: JeuCarte,
        /** Les mots que le jeu peut faire gagner, sous la forme de leur carte. */
        val mots: Set<String>,
        /** Combien sont déjà au carnet. */
        val possedes: Int,
        /** Les cartes d'une grille, en moyenne ; `null` pour un jeu sans grilles. */
        val parGrille: Float?,
        /** La part de chaque palier parmi [mots], de 0 à 1. */
        val parts: Map<Rarete, Float>,
        /** Le mot le plus rare du jeu (le rang le plus haut), et son palier. */
        val plusRare: Pair<String, Rarete>?,
        /** Le palier que **chaque** grille contient au moins une fois, au-dessus du commun ; sinon `null`. */
        val garantie: Rarete?
    )

    /**
     * Le palier le plus haut que chaque grille de [grilles] contient au
     * moins une fois, `null` si c'est le commun (ce n'est pas une promesse).
     */
    fun garantie(grilles: List<List<Rarete>>): Rarete? {
        if (grilles.isEmpty()) return null
        val minimum = grilles.minOf { g -> g.maxOfOrNull { it.ordinal } ?: 0 }
        return Rarete.values()[minimum].takeIf { it != Rarete.COMMUN }
    }

    /** Les chiffres du jeu [jeu]. */
    fun calculer(context: Context, jeu: JeuCarte): Stats {
        val possedees = Carnet.cartes(context)
        if (jeu == JeuCarte.ZUELWUERT) {
            val nombres = Series.NOMBRES
            val raretes = nombres.map { Rarete.pourNombre(it) }
            val valeurs = possedees.mapNotNullTo(HashSet()) { it.nombre }
            return Stats(
                jeu, nombres.mapTo(LinkedHashSet()) { it.toString() },
                possedes = nombres.count { it in valeurs },
                parGrille = null,
                parts = parts(raretes),
                plusRare = nombres.maxByOrNull { Rarete.pourNombre(it).ordinal }?.let { it.toString() to Rarete.pourNombre(it) },
                garantie = null
            )
        }
        val grilles: List<List<String>> = when (jeu) {
            JeuCarte.KRAIZWUERT -> CrosswordData.loadGrids(context).map { g -> g.words.map { it.canonical } }
            JeuCarte.WUERTPLAZ -> ChasseCroiseData.loadGrids(context).map { g -> g.words.map { it.canonical } }
            JeuCarte.WUERTLUECK -> ClozeData.loadQuestions(context).map { listOf(it.answer) }
            else -> emptyList()
        }
        val mots = grilles.flatMapTo(LinkedHashSet()) { it }
        val rangs: Map<String, Int?> = Carnet.rangsDe(context, mots)
        fun rarete(m: String) = Rarete.pourRang(rangs[m])
        val formes = possedees.mapTo(HashSet()) { it.forme }
        val avecGrilles = jeu != JeuCarte.WUERTLUECK
        return Stats(
            jeu, mots,
            possedes = mots.count { it in formes },
            parGrille = if (avecGrilles && grilles.isNotEmpty()) grilles.sumOf { it.distinct().size }.toFloat() / grilles.size else null,
            parts = parts(mots.map { rarete(it) }),
            // Parmi les mots au rang connu : un mot absent du dictionnaire des
            // fréquences compte comme très rare (voir [Rarete.pourRang]), mais
            // « Ënn » n'est pas la carte la plus rare de Wuertplaz.
            plusRare = (mots.filter { rangs[it] != null }.maxByOrNull { rangs[it]!! } ?: mots.firstOrNull())
                ?.let { it to rarete(it) },
            garantie = if (avecGrilles) garantie(grilles.map { g -> g.map { rarete(it) } }) else null
        )
    }

    private fun parts(raretes: List<Rarete>): Map<Rarete, Float> {
        val n = raretes.size.coerceAtLeast(1)
        return Rarete.values().associateWith { r -> raretes.count { it == r }.toFloat() / n }
    }

    /** Ouvre la fiche du jeu [jeu] ; [resume] est sa devise, celle de sa carte. */
    fun montrer(context: Context, jeu: JeuCarte, resume: String) {
        val d = context.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val colonne = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22f), dp(18f), dp(22f), dp(8f))
        }
        colonne.addView(TextView(context).apply {
            text = jeu.emoji + "  " + jeu.libelle(context)
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            setTextColor(jeu.encre)
        })
        colonne.addView(TextView(context).apply {
            text = resume
            textSize = 14f
            setTypeface(null, Typeface.ITALIC)
            setTextColor(0xFF666666.toInt())
            setPadding(0, dp(4f), 0, dp(12f))
        })
        val attente = ProgressBar(context).apply { isIndeterminate = true }
        colonne.addView(attente, LinearLayout.LayoutParams(dp(36f), dp(36f)).apply { gravity = Gravity.CENTER_HORIZONTAL })
        val dialogue = AlertDialog.Builder(context)
            .setView(ScrollView(context).apply { addView(colonne) })
            .setPositiveButton(R.string.sa_ok, null)
            .show()
        val principal = Handler(Looper.getMainLooper())
        Thread {
            val stats = runCatching { calculer(context, jeu) }.getOrNull()
            principal.post {
                if (!dialogue.isShowing) return@post
                colonne.removeView(attente)
                if (stats != null) remplir(context, colonne, stats)
            }
        }.start()
    }

    /** Les pavés, les barres et la garantie, sous l'en-tête de la fiche. */
    internal fun remplir(context: Context, colonne: LinearLayout, s: Stats) {
        val d = context.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val locale = context.resources.configuration.locales[0]
        val entier = java.text.NumberFormat.getIntegerInstance(locale)
        val decimal = java.text.NumberFormat.getNumberInstance(locale).apply { maximumFractionDigits = 1 }

        // Les pavés : un grand chiffre à la couleur du jeu, une légende grise.
        val paves = listOfNotNull(
            entier.format(s.mots.size) to context.getString(R.string.jeu_fiche_mots),
            entier.format(s.possedes) to context.getString(R.string.jeu_fiche_possedes),
            s.parGrille?.let { decimal.format(it) to context.getString(R.string.jeu_fiche_par_grille) },
            s.plusRare?.let { (mot, r) -> (r.symbole + " " + mot) to context.getString(R.string.jeu_fiche_plus_rare) }
        )
        paves.chunked(2).forEach { paire ->
            val ligne = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
            paire.forEachIndexed { i, (chiffre, legende) ->
                ligne.addView(LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(dp(12f), dp(10f), dp(12f), dp(10f))
                    background = GradientDrawable().apply {
                        cornerRadius = 12 * d
                        setColor(0xFFF7F4EE.toInt())
                    }
                    addView(TextView(context).apply {
                        text = chiffre
                        textSize = if (chiffre.length > 9) 16f else 22f
                        maxLines = 1
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(s.jeu.encre)
                    })
                    addView(TextView(context).apply {
                        text = legende
                        textSize = 12f
                        setTextColor(0xFF777777.toInt())
                    })
                }, LinearLayout.LayoutParams(0, -2, 1f).apply { if (i > 0) leftMargin = dp(10f) })
            }
            if (paire.size == 1) ligne.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f).apply { leftMargin = dp(10f) })
            colonne.addView(ligne, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10f) })
        }

        // La garantie, seulement quand toutes les grilles la tiennent.
        s.garantie?.let { r ->
            colonne.addView(TextView(context).apply {
                text = "✔  " + context.getString(R.string.jeu_fiche_garantie, r.symbole + " " + context.getString(r.libelle))
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(0xFF2E7D32.toInt())
                setPadding(0, dp(2f), 0, dp(10f))
            })
        }

        // La part de chaque palier, en barres.
        colonne.addView(TextView(context).apply {
            text = context.getString(R.string.jeu_fiche_repartition).uppercase()
            textSize = 12f
            letterSpacing = 0.08f
            setTypeface(null, Typeface.BOLD)
            setTextColor(s.jeu.encre)
            setPadding(0, dp(8f), 0, dp(6f))
        })
        val pourcent = java.text.NumberFormat.getPercentInstance(locale)
        Rarete.values().reversed().forEach { r ->
            val part = s.parts[r] ?: 0f
            val ligne = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(3f), 0, dp(3f))
            }
            ligne.addView(TextView(context).apply {
                text = r.symbole + " " + context.getString(r.libelle)
                textSize = 13f
                maxLines = 1
                setTextColor(0xFF333333.toInt())
            }, LinearLayout.LayoutParams(dp(104f), -2))
            val fond = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                background = GradientDrawable().apply { cornerRadius = 5 * d; setColor(0xFFECE6D8.toInt()) }
            }
            val vue = part.coerceIn(if (part > 0f) 0.015f else 0f, 1f)
            fond.addView(View(context).apply {
                background = GradientDrawable().apply { cornerRadius = 5 * d; setColor(r.couleur) }
            }, LinearLayout.LayoutParams(0, -1, vue))
            fond.addView(View(context), LinearLayout.LayoutParams(0, -1, 1f - vue))
            ligne.addView(fond, LinearLayout.LayoutParams(0, dp(12f), 1f))
            ligne.addView(TextView(context).apply {
                text = pourcent.format(part)
                textSize = 13f
                gravity = Gravity.END
                setTextColor(0xFF555555.toInt())
            }, LinearLayout.LayoutParams(dp(48f), -2))
            colonne.addView(ligne)
        }
    }
}
