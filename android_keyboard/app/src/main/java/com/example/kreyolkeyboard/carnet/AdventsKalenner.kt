package com.example.kreyolkeyboard.carnet

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.example.kreyolkeyboard.R
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.applicatifDansLaLangue
import java.util.Calendar
import kotlin.random.Random

/**
 * L'Adventskalenner du carnet : une case par jour du 1er au 24 décembre, et
 * derrière chaque case un mot de l'hiver.
 *
 * Repris du calendrier de l'Avent de Kyara, sans ce qui y pousse à revenir
 * chaque jour : une case oubliée **attend** jusqu'à l'Épiphanie (6 janvier),
 * et on peut en ouvrir plusieurs d'un coup. Rien ne se perd, rien ne se
 * compte en jours de suite : le carnet ne fait que grandir.
 *
 * Les 24 mots sont fixes (ce sont ceux de la saison, pas un tirage) ; seule la
 * place des cases dans la grille change d'une année à l'autre, pour que
 * chercher le numéro du jour reste un petit jeu. Les cases ouvertes sont
 * notées par année, sur le téléphone seulement.
 */
object AdventsKalenner {

    /**
     * Le mot de chaque jour, du 1er au 24 décembre : tous glosés en français
     * dans le LOD. Aucun ne doit être dans [com.example.kreyolkeyboard.MotsEcartes] :
     * les fêtes civiles (Kleeschen, Chrëschtdag) restent, les mots religieux
     * (Engel, Krëppchen, Hellegowend) ont été remplacés par des mots d'hiver.
     */
    val MOTS = listOf(
        "Dezember", "Wanter", "Schnéi", "Schnéiflack", "Käerz", "Kleeschen",
        "Stär", "Schal", "Händschen", "Schlitt", "Äis", "Schockela",
        "Kichelchen", "Chrëschtmaart", "Kamäin", "Klack", "Lidd", "Schnéimännchen",
        "Chrëschtbeemchen", "Schlittschong", "Wonsch", "Kaddo", "Kakao", "Chrëschtdag"
    )

    private const val PREFS = "carnet_avent"
    private const val ROUGE = 0xFFB71C1C.toInt()
    private const val OR = 0xFFFFD54F.toInt()
    private const val NUIT = 0xFF0F2A1F.toInt()

    /** L'horloge, remplaçable par les tests. */
    internal var maintenant: () -> Calendar = { Calendar.getInstance() }

    private val Calendar.mois get() = get(Calendar.MONTH)
    private val Calendar.jour get() = get(Calendar.DAY_OF_MONTH)

    /** Du 1er décembre au 6 janvier. */
    fun actif(c: Calendar = maintenant()): Boolean =
        c.mois == Calendar.DECEMBER || (c.mois == Calendar.JANUARY && c.jour <= 6)

    /** L'année du calendrier : celle de son mois de décembre. */
    private fun annee(c: Calendar) = c.get(Calendar.YEAR) - if (c.mois == Calendar.JANUARY) 1 else 0

    /** Le dernier jour qu'on peut ouvrir aujourd'hui (0 hors saison). */
    fun dernierOuvrable(c: Calendar = maintenant()): Int = when {
        !actif(c) -> 0
        c.mois == Calendar.JANUARY -> 24
        else -> c.jour.coerceAtMost(24)
    }

    fun ouvertes(context: Context, c: Calendar = maintenant()): Set<Int> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet("ouvertes_${annee(c)}", emptySet())!!
            .mapNotNull { it.toIntOrNull() }.toSet()

    private fun noterOuverte(context: Context, jour: Int, c: Calendar) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cle = "ouvertes_${annee(c)}"
        val deja = p.getStringSet(cle, emptySet())!!
        p.edit().putStringSet(cle, deja + jour.toString()).apply()
    }

    /** Vrai si les 24 cases d'un calendrier, n'importe quelle année, ont été ouvertes. */
    fun uneAnneeComplete(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).all
            .any { (cle, v) -> cle.startsWith("ouvertes_") && (v as? Set<*>)?.size == 24 }

    /** Les cases qu'on peut ouvrir et qui ne le sont pas encore. */
    fun aOuvrir(context: Context, c: Calendar = maintenant()): Int {
        val o = ouvertes(context, c)
        return (1..dernierOuvrable(c)).count { it !in o }
    }

    /** Le bandeau du carnet, ou `null` hors saison. */
    fun bandeau(context: Context): String? {
        val c = maintenant()
        if (!actif(c)) return null
        val n = aOuvrir(context, c)
        return if (n > 0) context.resources.getQuantityString(R.plurals.avent_bandeau, n, n)
        else context.getString(R.string.avent_bandeau_tout, ouvertes(context, c).size)
    }

    /**
     * Ouvre le calendrier par-dessus [hote]. [surCarte] montre la carte d'une
     * case déjà ouverte ; [surNouvelle] est appelé quand une case vient de
     * verser sa carte au carnet (pour le recharger).
     */
    fun montrer(
        hote: FrameLayout,
        animations: Boolean,
        surCarte: (ContenuCarte) -> Unit,
        surNouvelle: (String) -> Unit
    ): View {
        val ctx = hote.context
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val c = maintenant()
        val principal = Handler(Looper.getMainLooper())

        val voile = FrameLayout(ctx).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(NUIT, 0xFF1E4D36.toInt())
            )
            isClickable = true
            tag = FicheComplete.SURCOUCHE
        }
        val colonne = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16f), dp(20f), dp(16f), dp(24f))
        }
        // Sans cela, la croix se range sous la barre d'état : voir
        // [FicheComplete.ecarterDesBarres].
        FicheComplete.ecarterDesBarres(voile, hote)
        voile.addView(ScrollView(ctx).apply {
            isFillViewport = true
            addView(colonne)
        }, FrameLayout.LayoutParams(-1, -1))
        voile.addView(TextView(ctx).apply {
            text = "✕"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(dp(16f), dp(10f), dp(16f), dp(10f))
            contentDescription = ctx.getString(R.string.fermer)
            setOnClickListener { hote.removeView(voile) }
        }, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END))

        colonne.addView(TextView(ctx).apply {
            text = "🎄 Adventskalenner"
            textSize = 26f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setTextColor(OR)
            gravity = Gravity.CENTER
        })
        val sousTitre = TextView(ctx).apply {
            textSize = 14f
            setTextColor(0xE6FFFFFF.toInt())
            gravity = Gravity.CENTER
            setPadding(dp(8f), dp(6f), dp(8f), dp(16f))
            text = ctx.getString(R.string.avent_explication)
        }
        colonne.addView(sousTitre)

        val grille = GridLayout(ctx).apply { columnCount = 4 }
        colonne.addView(grille, LinearLayout.LayoutParams(-2, -2))
        val largeur = hote.width.takeIf { it > 0 } ?: ctx.resources.displayMetrics.widthPixels
        val cote = ((largeur - dp(32f)) / 4 - dp(8f)).coerceAtMost(dp(110f))

        // La place de chaque jour dans la grille : la même toute la saison.
        val ordre = (1..24).shuffled(Random(annee(c)))
        val contenus = HashMap<String, ContenuCarte>()
        var enCours = false
        lateinit var remplir: () -> Unit

        fun porte(jour: Int, ouvrable: Boolean) = TextView(ctx).apply {
            text = jour.toString()
            gravity = Gravity.CENTER
            textSize = if (ouvrable) 30f else 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            setTextColor(if (ouvrable) OR else 0xB3FFD54F.toInt())
            background = GradientDrawable().apply {
                cornerRadius = dp(10f).toFloat()
                setColor(if (ouvrable) ROUGE else 0xFF5D1A1A.toInt())
                setStroke(dp(if (ouvrable) 2.5f else 1f), if (ouvrable) OR else 0x66FFD54F)
            }
            if (ouvrable) elevation = dp(6f).toFloat()
        }

        fun ouvrir(jour: Int) {
            if (enCours) return
            enCours = true
            // Le coup de bois de la petite porte. Une fois par case, et
            // seulement en décembre : ce son ne s'use pas.
            Sensations.jouer(hote, Sensations.Geste.PORTE)
            val forme = MOTS[jour - 1]
            val ctxA = ctx.applicatifDansLaLangue()
            Thread {
                val neuve = Carnet.ajouter(ctxA, forme, JeuCarte.AVENT)
                noterOuverte(ctxA, jour, c)
                TranslationDictionary.charger(ctxA)
                TranslationDictionary.chargerExemples(ctxA)
                Carnet.preparer(ctxA)
                val carte = Carnet.cartes(ctxA).firstOrNull { it.forme == forme }
                val contenu = carte?.let { CarteCarnet.contenu(ctxA, it) }
                val avancees = if (neuve && carte != null)
                    runCatching { Series.avanceesPar(ctxA, listOf(carte)) }.getOrDefault(emptyMap())
                else emptyMap()
                val completees = if (neuve && carte != null) Series.aFeter(ctxA, listOf(carte)) else emptyList()
                principal.post {
                    enCours = false
                    contenu?.let { contenus[forme] = it }
                    remplir()
                    surNouvelle(forme)
                    if (contenu == null || voile.parent == null) return@post
                    Booster.ouvrir(
                        hote, JeuCarte.AVENT, listOf(contenu),
                        if (neuve) setOf(forme) else emptySet(), animations,
                        seriesCompletees = completees,
                        seriesAvancees = avancees,
                        surCarnet = { hote.removeView(voile) },
                        surFin = {}
                    )
                }
            }.start()
        }

        remplir = {
            grille.removeAllViews()
            val ouv = ouvertes(ctx, c)
            val dernier = dernierOuvrable(c)
            ordre.forEach { jour ->
                val case = FrameLayout(ctx).apply {
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = cote; height = cote
                        setMargins(dp(4f), dp(4f), dp(4f), dp(4f))
                    }
                }
                val forme = MOTS[jour - 1]
                val contenu = contenus[forme]
                when {
                    jour in ouv && contenu != null -> {
                        case.addView(CarteCarnet.vignette(ctx, contenu, cote), FrameLayout.LayoutParams(cote, cote))
                        case.addView(TextView(ctx).apply {
                            text = jour.toString()
                            textSize = 11f
                            setTypeface(null, Typeface.BOLD)
                            setTextColor(NUIT)
                            gravity = Gravity.CENTER
                            background = GradientDrawable().apply {
                                shape = GradientDrawable.OVAL
                                setColor(OR)
                            }
                        }, FrameLayout.LayoutParams(dp(20f), dp(20f), Gravity.TOP or Gravity.START))
                        case.contentDescription = "$jour · $forme"
                        case.setOnClickListener { surCarte(contenu) }
                    }
                    jour in ouv -> case.addView(porte(jour, false).apply { text = "…" }, FrameLayout.LayoutParams(-1, -1))
                    jour <= dernier -> {
                        val p = porte(jour, true)
                        case.addView(p, FrameLayout.LayoutParams(-1, -1))
                        if (animations) p.animate().scaleX(1.05f).scaleY(1.05f).setDuration(700).withEndAction {
                            p.animate().scaleX(1f).scaleY(1f).setDuration(700).start()
                        }.start()
                        case.contentDescription = jour.toString()
                        case.setOnClickListener { ouvrir(jour) }
                    }
                    else -> {
                        case.addView(porte(jour, false), FrameLayout.LayoutParams(-1, -1))
                        case.setOnClickListener {
                            Toast.makeText(ctx, ctx.getString(R.string.avent_pas_encore, jour), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                grille.addView(case)
            }
        }
        remplir()

        // Les vignettes des cases déjà ouvertes demandent le dictionnaire : en fond.
        val ctxA = ctx.applicatifDansLaLangue()
        Thread {
            val ouv = ouvertes(ctxA, c)
            if (ouv.isEmpty()) return@Thread
            TranslationDictionary.charger(ctxA)
            TranslationDictionary.chargerExemples(ctxA)
            Carnet.preparer(ctxA)
            val formes = ouv.map { MOTS[it - 1] }.toSet()
            val trouves = Carnet.cartes(ctxA).filter { it.forme in formes }
                .associate { it.forme to CarteCarnet.contenu(ctxA, it) }
            principal.post {
                contenus.putAll(trouves)
                remplir()
            }
        }.start()

        hote.addView(voile, ViewGroup.LayoutParams(-1, -1))
        return voile
    }
}
