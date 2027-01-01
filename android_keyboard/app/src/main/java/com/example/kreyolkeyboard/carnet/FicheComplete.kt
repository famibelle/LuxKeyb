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
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
 * 1. la carte, le mot et sa rareté ;
 * 2. son identité ([IdentiteMot], idée 26) : nature, pluriel, participe ou
 *    comparatif, prononciation, niveau, sens dans les autres langues,
 *    fréquence et nombre de fois où on l'a tapé ;
 * 3. tous ses sens ;
 * 4. sa conjugaison temps par temps, ou sa déclinaison (idée 28) ;
 * 5. toutes ses formes, celles déjà au carnet marquées ;
 * 6. toutes ses phrases d'exemple, avec leur traduction (douze au plus) ;
 * 7. les jeux où le retrouver, comptés grille par grille ([OuTrouver]) ;
 * 8. votre histoire avec la carte ;
 * 9. le dictionnaire officiel, et la source des sens et des phrases.
 *
 * La grille des formes reste sans étiquette : c'est l'onglet de conjugaison
 * qui dit laquelle est le prétérit ou le participe, d'après les tables du
 * LOD, sans rien deviner.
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

    /**
     * Écarte des barres du système une page posée par-dessus le carnet.
     *
     * L'appli est bord à bord (voir `BordABord`) : une page ajoutée à l'hôte
     * commence au tout premier point de l'écran, donc **sous la barre d'état**,
     * et la croix de fermeture se retrouve dans la zone où le doigt déroule les
     * notifications. Signalé en vidéo sur un Redmi le 2026-12-14 : la fiche d'un
     * mot ne se fermait plus du tout, chaque appui ouvrant le volet du système.
     *
     * L'écart se mesure par rapport à la place de l'hôte dans la fenêtre : s'il
     * est déjà sous la barre (avant Android 15, ou dans un dialogue qui s'en
     * écarte), il ne reste rien à retrancher.
     */
    fun ecarterDesBarres(page: View, hote: View) {
        val encarts = ViewCompat.getRootWindowInsets(hote) ?: return
        val barres = encarts.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        val ou = IntArray(2).also { hote.getLocationInWindow(it) }
        val racine = hote.rootView
        page.setPadding(
            maxOf(0, barres.left - ou[0]),
            maxOf(0, barres.top - ou[1]),
            maxOf(0, barres.right - (racine.width - ou[0] - hote.width)),
            maxOf(0, barres.bottom - (racine.height - ou[1] - hote.height))
        )
    }

    /**
     * Ce que la page affiche, lu hors du fil principal. Le Wierderbuch lit le
     * même (voir [lireMot]) : tout ce qui ne parle que du mot lui sert aussi.
     */
    internal class Donnees(
        /** La forme montrée : celle de la carte, ou le mot cherché. */
        val forme: String,
        /** Son rang dans le corpus, pour la fréquence ; null hors corpus. */
        val rang: Int?,
        /** Un nombre de Zuelwuert : pas de fréquence ni de « où le trouver ». */
        val estNombre: Boolean,
        /** L'article du LOD (« HAUS1 ») : son enregistrement se lit sur lod.lu. */
        val idLod: String?,
        val fiche: TranslationDictionary.Resultat,
        val exemples: List<TranslationDictionary.Exemple>,
        val gagnees: Set<String>,
        val ouRetrouver: List<OuTrouver.Compte>,
        val identite: IdentiteMot.Identite?,
        val foisTapee: Int,
        val serie: Avancement<ContenuCarte>?,
        /** Les synonymes puis les mots apparentés, et leur rareté. */
        val lies: List<Pair<String, Rarete>> = emptyList(),
        /** Les cartes du carnet, par forme : celles des mots liés qu'on a. */
        val cartes: Map<String, CarteMot> = emptyMap(),
        /** L'enregistrement de chaque phrase de l'actif, par rang : voir [TranslationDictionary.sonsExemples]. */
        val sons: List<String?> = emptyList()
    )

    /** Les pronoms des six personnes, tels que les tables du LOD les ordonnent. */
    private val PERSONNES = listOf("ech", "du", "hien / si / et", "mir", "dir", "si")
    private val PERSONNES_IMPERATIF = listOf("du", "dir")

    /** Les tranches de la fréquence : on dit « parmi les 1 000 », pas « 734ᵉ ». */
    private val TRANCHES = listOf(100, 500, 1_000, 2_000, 5_000, 10_000, 20_000)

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
        ecarterDesBarres(page, hote)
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
        // Les pastilles : la rareté, combien de fois la carte a été gagnée,
        // puis sa série une fois lue. Idée 25 de `IDEES-A-EXPLORER.md`, reprise
        // des pastilles de Kyara (« Isekai · Épique · Possédée ×1 »).
        val pastilles = Rangee(ctx, dp(6f)).apply {
            tag = PASTILLES
            setPadding(0, dp(6f), 0, 0)
        }
        pastilles.addView(pastille(ctx, c.rarete.symbole + "  " + ctx.getString(c.rarete.libelle), accent, plein = true))
        if (c.carte.rencontres > 0) pastilles.addView(pastille(ctx,
            ctx.resources.getQuantityString(R.plurals.fiche_pastille_gagnee, c.carte.rencontres, c.carte.rencontres), accent))
        titre.addView(pastilles)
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
                if (donnees != null) remplir(ctx, hote, colonne, c, donnees)
            }
        }.start()

        hote.addView(page, ViewGroup.LayoutParams(-1, -1))
        return page
    }

    /**
     * La barre d'un jeu : sa ligne (« 🧩 Kräizwuert : 7 grilles »), puis la
     * part du jeu qui contient le mot, en barre et en pourcentage, avec le
     * total (« sur 1 200 »). Une barre minuscule reste visible : une grille
     * sur mille se trouve quand même.
     */
    private fun barre(ctx: Context, c: OuTrouver.Compte, accent: Int): View {
        val d = ctx.resources.displayMetrics.density
        val locale = ctx.resources.configuration.locales[0]
        val part = if (c.total > 0) c.n.toFloat() / c.total else 0f
        val pourcent = java.text.NumberFormat.getPercentInstance(locale).apply {
            maximumFractionDigits = if (part < 0.1f) 1 else 0
        }.format(part)
        val bloc = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, (2 * d).toInt(), 0, (8 * d).toInt())
        }
        bloc.addView(TextView(ctx).apply {
            text = OuTrouver.ligne(ctx, c)
            textSize = 15f
            setTextColor(TEXTE)
        })
        val rang = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, (4 * d).toInt(), 0, 0)
        }
        val fond = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 5 * d; setColor(0xFFECE6D8.toInt())
            }
        }
        val vue = part.coerceIn(0.015f, 1f)
        fond.addView(View(ctx).apply {
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 5 * d; setColor(c.jeu.couleur)
            }
        }, LinearLayout.LayoutParams(0, -1, vue))
        fond.addView(View(ctx), LinearLayout.LayoutParams(0, -1, 1f - vue))
        rang.addView(fond, LinearLayout.LayoutParams(0, (10 * d).toInt(), 1f))
        rang.addView(TextView(ctx).apply {
            text = pourcent + " " + ctx.getString(R.string.fiche_barre_sur,
                java.text.NumberFormat.getIntegerInstance(locale).format(c.total))
            textSize = 12f
            setTextColor(DOUX)
            gravity = Gravity.END
            maxLines = 1
            setPadding((10 * d).toInt(), 0, 0, 0)
        }, LinearLayout.LayoutParams((112 * d).toInt(), -2))
        bloc.addView(rang)
        return bloc
    }

    /**
     * Les mots liés en cartes, par rangées de quatre : la vignette de ceux
     * qu'on a (un toucher ouvre leur fiche), une case cernée de tirets pour
     * les autres, avec le mot, son palier et « à trouver ».
     */
    private fun grilleLies(ctx: Context, hote: FrameLayout, lies: List<Pair<String, Rarete>>, donnees: Donnees): View {
        val d = ctx.resources.displayMetrics.density
        val gouttiere = (8 * d).toInt()
        val largeur = ctx.resources.displayMetrics.widthPixels - (40 * d).toInt()
        val cote = (largeur - gouttiere * (COLONNES_SERIE - 1)) / COLONNES_SERIE
        val colonne = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        lies.chunked(COLONNES_SERIE).forEachIndexed { i, rang ->
            val ligne = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            rang.forEachIndexed { k, (mot, rarete) ->
                val carte = donnees.cartes[mot]
                val vue = if (carte != null) {
                    val contenu = CarteCarnet.contenu(ctx, carte)
                    CarteCarnet.vignette(ctx, contenu, cote).apply {
                        isClickable = true
                        setOnClickListener { ouvrir(hote, contenu) }
                    }
                } else TextView(ctx).apply {
                    text = SpannableStringBuilder(mot).apply {
                        setSpan(android.text.style.StyleSpan(Typeface.BOLD), 0, length, 0)
                        setSpan(android.text.style.ForegroundColorSpan(ENCRE), 0, length, 0)
                        // Un mot long tient sur une ligne : « duerchgoen » se coupait.
                        if (mot.length > 8) setSpan(android.text.style.RelativeSizeSpan(8.5f / mot.length.coerceAtMost(14)), 0, length, 0)
                        append("\n")
                        val debut = length
                        append(rarete.symbole + " " + ctx.getString(rarete.libelle) + "\n" + ctx.getString(R.string.fiche_a_trouver))
                        setSpan(android.text.style.RelativeSizeSpan(0.72f), debut, length, 0)
                    }
                    textSize = 13f
                    gravity = Gravity.CENTER
                    setTextColor(rarete.couleur)
                    setPadding(dp(ctx, 4f), dp(ctx, 4f), dp(ctx, 4f), dp(ctx, 4f))
                    maxLines = 4
                    background = android.graphics.drawable.GradientDrawable().apply {
                        cornerRadius = 10 * d
                        setColor(0xFFF1EDE3.toInt())
                        setStroke((1.5f * d).toInt(), rarete.couleur, 6 * d, 4 * d)
                    }
                }
                // Une case de la taille d'une vignette, comme dans la vue Séries.
                ligne.addView(vue, LinearLayout.LayoutParams(cote, if (carte != null) LinearLayout.LayoutParams.WRAP_CONTENT else cote).apply {
                    if (k > 0) leftMargin = gouttiere
                })
            }
            colonne.addView(ligne, LinearLayout.LayoutParams(-1, -2).apply { if (i > 0) topMargin = gouttiere })
        }
        return colonne
    }

    private fun dp(ctx: Context, v: Float) = (v * ctx.resources.displayMetrics.density).toInt()

    /** L'adresse de l'enregistrement d'un article du LOD, au format AAC. */
    fun adresseSon(idLod: String) = "https://lod.lu/uploads/AAC/${idLod.lowercase()}.m4a"

    /**
     * L'adresse de l'enregistrement d'une phrase d'exemple du LOD : le
     * fichier porte l'identifiant de la phrase, rangé sous ses deux premiers
     * caractères. Voir `Dictionnaires/generate_sons_exemples.py`.
     */
    fun adresseSonExemple(id: String) = "https://lod.lu/uploads/examples/AAC/${id.take(2)}/$id.m4a"

    /** Le lecteur en cours : un seul son à la fois. */
    private var lecteur: android.media.MediaPlayer? = null

    /** Le numéro du dernier toucher sur un 🔊 : un téléchargement dépassé ne joue pas. */
    private var demande = 0

    /** Vrai si le téléphone a un réseau ; voir [com.example.kreyolkeyboard.stt.ReseauDictee]. */
    private fun enLigne(ctx: Context) = com.example.kreyolkeyboard.stt.ReseauDictee(ctx) {}.disponible()

    /**
     * L'aspect d'un 🔊 au repos : grisé hors connexion si son son n'est pas
     * encore sur le téléphone ([CacheSons]). Il reste touchable, pour dire
     * pourquoi il ne joue pas.
     */
    private fun alphaRepos(ctx: Context, adresse: String) =
        if (CacheSons.connu(ctx, adresse) || enLigne(ctx)) 1f else ALPHA_HORS_LIGNE

    private const val ALPHA_HORS_LIGNE = 0.35f

    /**
     * Lit [adresse] : depuis le téléphone si le son a déjà été écouté
     * ([CacheSons]), sinon après l'avoir téléchargé de lod.lu et gardé.
     * [bouton] pâlit le temps du chargement ; un nouveau toucher, ici ou sur
     * un autre 🔊, coupe le son en cours. Avec [surProgres], le bouton ne
     * pâlit pas : l'appelant y montre lui-même la part déjà chargée (de 0 à
     * 1, sur le fil principal), ou `null` si un autre son a pris la place.
     * Rien n'est appelé si le son est déjà là.
     */
    private fun jouer(
        ctx: Context,
        adresse: String,
        bouton: View,
        surEchec: () -> Unit = {},
        surProgres: ((Float?) -> Unit)? = null,
        surDebut: () -> Unit = {}
    ) {
        lecteur?.release()
        lecteur = null
        val numero = ++demande
        val local = CacheSons.present(ctx, adresse)
        if (local != null) {
            lire(ctx, local, bouton, surProgres == null, surEchec, surDebut)
            return
        }
        if (!enLigne(ctx)) {
            bouton.alpha = ALPHA_HORS_LIGNE
            erreurSon(ctx)
            surEchec()
            return
        }
        if (surProgres == null) bouton.alpha = 0.5f else surProgres(0f)
        val app = ctx.applicationContext
        val principal = Handler(Looper.getMainLooper())
        Thread {
            val f = CacheSons.telecharger(app, adresse) { part ->
                if (surProgres != null) principal.post { if (numero == demande) surProgres(part) }
            }
            principal.post {
                if (numero != demande) {
                    if (surProgres == null) bouton.alpha = 1f else surProgres(null)
                    return@post
                }
                if (f == null) {
                    bouton.alpha = alphaRepos(ctx, adresse)
                    erreurSon(ctx)
                    surEchec()
                } else {
                    lire(ctx, f, bouton, surProgres == null, surEchec, surDebut)
                }
            }
        }.start()
    }

    /**
     * Lit la phrase d'exemple [id] pour un jeu. [surDebut] n'est appelé que
     * quand le son commence vraiment : une écoute qui échoue ne coûte rien,
     * et passe par [surEchec]. [surProgres] suit le chargement (voir [jouer]).
     */
    internal fun jouerPhrase(
        ctx: Context, id: String, bouton: View, surEchec: () -> Unit = {},
        surProgres: ((Float?) -> Unit)? = null, surDebut: () -> Unit
    ) = jouer(ctx, adresseSonExemple(id), bouton, surEchec, surProgres, surDebut)

    /**
     * Lit le mot de l'article [idLod] ; [surDebut] quand le son commence
     * vraiment, [surEchec] s'il ne vient pas.
     */
    internal fun jouerMot(
        ctx: Context, idLod: String, bouton: View, surDebut: () -> Unit = {}, surEchec: () -> Unit = {}
    ) = jouer(ctx, adresseSon(idLod), bouton, surEchec, surDebut = surDebut)

    /** Vrai si le mot de l'article [idLod] se réécoute sans réseau. */
    internal fun motGarde(ctx: Context, idLod: String) = CacheSons.connu(ctx, adresseSon(idLod))

    /** Vrai si le mot de l'article [idLod] peut s'entendre : déjà gardé, ou un réseau. */
    internal fun motAudible(ctx: Context, idLod: String) =
        CacheSons.connu(ctx, adresseSon(idLod)) || enLigne(ctx)

    /** Vrai si la phrase [id] se réécoute sans réseau. */
    internal fun phraseGardee(ctx: Context, id: String) = CacheSons.connu(ctx, adresseSonExemple(id))

    /** Coupe le son en cours, et celui qui se télécharge encore. */
    internal fun couperLeSon() {
        demande++
        lecteur?.release()
        lecteur = null
    }

    internal fun erreurSon(ctx: Context) =
        android.widget.Toast.makeText(ctx, R.string.fiche_ecouter_erreur, android.widget.Toast.LENGTH_SHORT).show()

    /** Lit le fichier [f] du cache. [palir] : [bouton] pâlit le temps de la préparation. */
    private fun lire(
        ctx: Context, f: java.io.File, bouton: View, palir: Boolean, surEchec: () -> Unit, surDebut: () -> Unit
    ) {
        if (palir) bouton.alpha = 0.5f
        lecteur = runCatching {
            android.media.MediaPlayer().apply {
                setAudioAttributes(
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                        .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(f.path)
                setOnPreparedListener { it.start(); bouton.alpha = 1f; surDebut() }
                setOnCompletionListener { it.release(); if (lecteur === it) lecteur = null }
                setOnErrorListener { mp, _, _ ->
                    bouton.alpha = 1f
                    mp.release()
                    if (lecteur === mp) lecteur = null
                    // Un fichier illisible ne doit pas rester : il sera
                    // retéléchargé au prochain toucher.
                    f.delete()
                    erreurSon(ctx)
                    surEchec()
                    true
                }
                prepareAsync()
            }
        }.getOrNull()
        if (lecteur == null) {
            bouton.alpha = 1f
            surEchec()
        }
    }

    /** Le bouton « 🔊 Écouter », qui lit l'enregistrement de [idLod] sur lod.lu. */
    private fun ecouter(ctx: Context, idLod: String, accent: Int) = TextView(ctx).apply {
        val d = ctx.resources.displayMetrics.density
        text = "🔊  " + ctx.getString(R.string.fiche_ecouter)
        textSize = 15f
        setTypeface(null, Typeface.BOLD)
        setTextColor(accent)
        setPadding((16 * d).toInt(), (8 * d).toInt(), (18 * d).toInt(), (9 * d).toInt())
        background = GradientDrawable().apply {
            cornerRadius = 20 * d
            setColor(Color.WHITE)
            setStroke((1.5f * d).toInt(), accent)
        }
        contentDescription = ctx.getString(R.string.fiche_ecouter)
        alpha = alphaRepos(ctx, adresseSon(idLod))
        setOnClickListener { jouer(ctx, adresseSon(idLod), it) }
    }

    /** Le petit 🔊 au bout d'une phrase d'exemple, qui la lit sur lod.lu. */
    internal fun ecouterPhrase(ctx: Context, id: String, accent: Int) = TextView(ctx).apply {
        val d = ctx.resources.displayMetrics.density
        text = "🔊"
        textSize = 16f
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.WHITE)
            setStroke((1.5f * d).toInt(), accent)
        }
        contentDescription = ctx.getString(R.string.fiche_ecouter_phrase)
        alpha = alphaRepos(ctx, adresseSonExemple(id))
        setOnClickListener { jouer(ctx, adresseSonExemple(id), it) }
    }

    /** Le nombre de cases de la série montrées dans la fiche. */
    private const val CASES_SERIE = 12
    private const val COLONNES_SERIE = 4

    /**
     * Les cases de la série [a] autour de la carte [c] : [CASES_SERIE] au
     * plus, la carte comprise, posées en rangées de [COLONNES_SERIE]. Une
     * carte touchée ouvre sa propre fiche par-dessus ; une case vide dit où
     * trouver sa carte ([OuTrouver]).
     */
    private fun grilleSerie(ctx: Context, hote: FrameLayout, c: ContenuCarte, a: Avancement<ContenuCarte>): View {
        val d = ctx.resources.displayMetrics.density
        val gouttiere = (8 * d).toInt()
        val ici = a.emplacements.indexOfFirst { e -> e.cartes.any { it.carte.forme == c.carte.forme } }.coerceAtLeast(0)
        val debut = (ici - CASES_SERIE / 2).coerceIn(0, (a.total - CASES_SERIE).coerceAtLeast(0))
        val fenetre = a.emplacements.subList(debut, minOf(a.total, debut + CASES_SERIE))
        val colonne = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        // La page occupe tout l'écran, moins ses marges de 20 dp.
        val largeur = ctx.resources.displayMetrics.widthPixels - (40 * d).toInt()
        val cote = (largeur - gouttiere * (COLONNES_SERIE - 1)) / COLONNES_SERIE
        fenetre.chunked(COLONNES_SERIE).forEachIndexed { i, rang ->
            val ligne = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
            rang.forEachIndexed { k, e ->
                val premiere = e.cartes.firstOrNull()
                val vue = if (premiere != null) {
                    CarteCarnet.vignette(ctx, premiere, cote).apply {
                        isClickable = true
                        // La carte de la fiche est marquée d'un liseré.
                        if (premiere.carte.forme == c.carte.forme) {
                            foreground = android.graphics.drawable.GradientDrawable().apply {
                                cornerRadius = 10 * d
                                setStroke((3 * d).toInt(), c.rarete.couleur)
                            }
                        } else setOnClickListener { ouvrir(hote, premiere) }
                    }
                } else EmplacementVide(ctx, a.serie, e.cle).apply {
                    isClickable = true
                    setOnClickListener { direOuTrouver(ctx, a.serie, e.cle) }
                }
                ligne.addView(vue, LinearLayout.LayoutParams(cote, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    if (k > 0) leftMargin = gouttiere
                })
            }
            colonne.addView(ligne, LinearLayout.LayoutParams(-1, -2).apply { if (i > 0) topMargin = gouttiere })
        }
        return colonne
    }

    /** Où trouver la carte d'une case vide, lu hors du fil principal. */
    private fun direOuTrouver(ctx: Context, serie: Serie, cle: String) {
        val principal = Handler(Looper.getMainLooper())
        Thread {
            val texte = runCatching { OuTrouver.texte(ctx, serie, cle) }.getOrNull() ?: return@Thread
            principal.post {
                runCatching {
                    android.app.AlertDialog.Builder(ctx)
                        .setTitle(R.string.ou_trouver_titre)
                        .setMessage(texte)
                        .setPositiveButton(R.string.sa_ok, null)
                        .show()
                }
            }
        }.start()
    }

    /** L'étiquette de la rangée des pastilles, que [remplir] complète de la série. */
    private const val PASTILLES = "pastilles"

    /** Une pastille de l'en-tête : pleine à la couleur du palier, ou cernée. */
    private fun pastille(ctx: Context, texte: String, accent: Int, plein: Boolean = false) = TextView(ctx).apply {
        val d = ctx.resources.displayMetrics.density
        text = texte
        textSize = 13f
        maxLines = 1
        ellipsize = android.text.TextUtils.TruncateAt.END
        setTypeface(null, Typeface.BOLD)
        setTextColor(if (plein) android.graphics.Color.WHITE else accent)
        setPadding((10 * d).toInt(), (3 * d).toInt(), (10 * d).toInt(), (4 * d).toInt())
        background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = 14 * d
            if (plein) setColor(accent) else { setColor(0xFFFFFFFF.toInt()); setStroke((1.5f * d).toInt(), accent) }
        }
    }

    /**
     * Une rangée qui passe à la ligne, comme les pastilles d'une page web : la
     * colonne de l'en-tête est étroite sur un téléphone, et une pastille de
     * série tient rarement à côté des autres.
     */
    private class Rangee(context: Context, private val ecart: Int) : ViewGroup(context) {
        override fun onMeasure(wSpec: Int, hSpec: Int) {
            val largeur = MeasureSpec.getSize(wSpec) - paddingLeft - paddingRight
            var x = 0; var y = 0; var ligne = 0
            for (i in 0 until childCount) {
                val v = getChildAt(i)
                v.measure(MeasureSpec.makeMeasureSpec(largeur, MeasureSpec.AT_MOST), MeasureSpec.UNSPECIFIED)
                if (x > 0 && x + v.measuredWidth > largeur) { x = 0; y += ligne + ecart; ligne = 0 }
                x += v.measuredWidth + ecart
                ligne = maxOf(ligne, v.measuredHeight)
            }
            setMeasuredDimension(MeasureSpec.getSize(wSpec), y + ligne + paddingTop + paddingBottom)
        }

        override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
            val largeur = r - l - paddingLeft - paddingRight
            var x = 0; var y = 0; var ligne = 0
            for (i in 0 until childCount) {
                val v = getChildAt(i)
                if (x > 0 && x + v.measuredWidth > largeur) { x = 0; y += ligne + ecart; ligne = 0 }
                v.layout(paddingLeft + x, paddingTop + y, paddingLeft + x + v.measuredWidth, paddingTop + y + v.measuredHeight)
                x += v.measuredWidth + ecart
                ligne = maxOf(ligne, v.measuredHeight)
            }
        }
    }

    /**
     * La série la plus parlante de la carte : une page des essentiels ou d'un
     * niveau d'abord, puis les nombres, les enluminures, les paysages. Toute
     * carte remplit une case des paysages ; seule une page à thème dit
     * quelque chose du mot.
     */
    private fun serieDe(ctx: Context, c: ContenuCarte): Avancement<ContenuCarte>? {
        val contenus = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        val siennes = Series.toutes(ctx, contenus).filter { a ->
            a.emplacements.any { e -> e.cartes.any { it.carte.forme == c.carte.forme } }
        }
        val ordre = listOf(Serie.ESSENTIELS, Serie.NIVEAU_A1, Serie.NIVEAU_A2, Serie.NOMBRES, Serie.ENLUMINURES, Serie.PAYSAGES)
        return siennes.filter { it.serie in ordre }.minByOrNull { ordre.indexOf(it.serie) }
    }

    private fun lire(ctx: Context, c: ContenuCarte): Donnees =
        lireMot(ctx, c.carte.forme, c.rang, c.carte.nombre != null, carte = c)

    /**
     * Ce que la fiche sait de [forme], lu hors du fil principal. [carte] : la
     * carte du carnet qui l'a ouverte, pour sa série ; le Wierderbuch n'en a
     * pas. [fiche] : l'entrée déjà trouvée par la recherche, s'il y en a une.
     */
    internal fun lireMot(
        ctx: Context, forme: String, rang: Int?, estNombre: Boolean,
        carte: ContenuCarte? = null, fiche: TranslationDictionary.Resultat? = null
    ): Donnees {
        TranslationDictionary.charger(ctx)
        TranslationDictionary.chargerExemples(ctx)
        val entree = fiche ?: TranslationDictionary.fiche(ctx, forme)
        val idLod = TranslationDictionary.articleLod(ctx, entree.mot)
            ?: TranslationDictionary.articleLod(ctx, forme)
        val identite = idLod?.let { runCatching { IdentiteMot.lire(ctx, it) }.getOrNull() }
        val cartes = Carnet.cartes(ctx)
        return Donnees(
            forme = forme,
            rang = rang,
            estNombre = estNombre,
            idLod = idLod,
            fiche = entree,
            exemples = runCatching { TranslationDictionary.exemplesTraduits(ctx, entree) }.getOrDefault(emptyList()),
            gagnees = cartes.mapTo(HashSet()) { it.forme },
            ouRetrouver = if (estNombre) emptyList() else OuTrouver.comptesMot(ctx, forme),
            identite = identite,
            foisTapee = runCatching { PreuveDeFrappe.foisTapee(ctx, forme) }.getOrDefault(0),
            serie = carte?.let { c -> runCatching { serieDe(ctx, c) }.getOrNull() },
            lies = identite?.let { i ->
                val mots = (i.synonymes + i.apparentes).distinct().filter { it != forme }
                val rangs = Carnet.rangsDe(ctx, mots.toSet())
                mots.map { it to Rarete.pourRang(rangs[it]) }
            } ?: emptyList(),
            cartes = cartes.associateBy { it.forme },
            sons = runCatching { TranslationDictionary.sonsExemples(ctx, entree.mot) }.getOrDefault(emptyList())
        )
    }

    private fun remplir(ctx: Context, hote: FrameLayout, colonne: LinearLayout, c: ContenuCarte, donnees: Donnees) {
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val res = ctx.resources
        val accent = c.rarete.couleur
        val fiche = donnees.fiche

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

        // Les formes à marquer dans les tableaux : celles du mot qui sont au
        // carnet. Pas « ass » dans le passé composé de « goen » parce qu'on a
        // la carte « ass » : c'est l'auxiliaire, une autre carte.
        // La série de la carte rejoint les pastilles de l'en-tête.
        donnees.serie?.let { a ->
            colonne.findViewWithTag<ViewGroup>(PASTILLES)?.addView(
                // Sur deux lignes au besoin : le compte, en fin, ne doit pas tomber.
                pastille(ctx, a.titreComplet(ctx) + " · " + a.remplis + "/" + a.total, accent)
                    .apply { maxLines = 2; ellipsize = null }, 0
            )
        }

        val marquees = marquees(donnees)
        val style = Style(accent) { section(it) }

        // L'identité du mot, en tableau, puis 🔊 le mot prononcé.
        blocIdentite(ctx, colonne, donnees, style, marquees)
        val motPrononce = blocEcouter(ctx, colonne, donnees, style)

        // Tous les sens.
        val sens = fiche.glose.split(", ").filter { it.isNotBlank() }
        if (sens.isNotEmpty()) {
            section(ctx.getString(R.string.sa_en_francais))
            sens.forEach { puce(it) }
        }

        blocTables(ctx, colonne, donnees, style, marquees)
        blocFormes(ctx, colonne, donnees, style)
        blocExemples(ctx, colonne, donnees, style, motPrononce)

        // Où le retrouver : les grilles et les phrases qui le contiennent.
        if (donnees.ouRetrouver.isNotEmpty()) {
            section(ctx.getString(R.string.fiche_ou_retrouver))
            // Une barre par jeu, rapportée à tout le jeu : idée 27, la
            // « chance par booster » de Kyara, mais vraie, nos grilles étant
            // fixes. Les jeux au hasard ne sont pas chiffrés.
            donnees.ouRetrouver.forEach { colonne.addView(barre(ctx, it, accent), LinearLayout.LayoutParams(-1, -2)) }
            colonne.addView(TextView(ctx).apply {
                text = ctx.getString(R.string.fiche_ou_retrouver_hasard)
                textSize = 13f
                setTypeface(null, Typeface.ITALIC)
                setTextColor(DOUX)
                setPadding(0, dp(4f), 0, 0)
            })
        }

        // Les autres cartes de sa série : idée 17 de `IDEES-A-EXPLORER.md`,
        // reprise des « Autres persos » de Kyara. Les cartes qu'on a, et les
        // emplacements vides avec leur indice, comme dans la vue Séries. Une
        // fenêtre de douze cases autour de la carte : une page des paysages
        // en compte quatre-vingt-dix.
        donnees.serie?.takeIf { it.total > 1 }?.let { a ->
            section(ctx.getString(R.string.fiche_meme_serie))
            colonne.addView(grilleSerie(ctx, hote, c, a), LinearLayout.LayoutParams(-1, -2))
        }

        // Les synonymes et les mots apparentés, en cartes : idée 30, à la
        // place du « Même univers » de Kyara. Celles qu'on a en vignette, les
        // autres en case avec le mot et sa rareté : dans un carnet pour
        // apprendre, le mot vaut plus que le mystère.
        donnees.lies.takeIf { it.isNotEmpty() }?.let { lies ->
            section(ctx.getString(R.string.fiche_mots_lies))
            colonne.addView(grilleLies(ctx, hote, lies, donnees), LinearLayout.LayoutParams(-1, -2))
        }

        // Votre histoire avec la carte.
        section(ctx.getString(R.string.dos_histoire))
        FicheDuMot.lignesHistoire(ctx, c).forEach { puce(it) }

        // Ses révisions dans le temps : idée 29, le « pas de côté » de Kyara
        // devenu la courbe des niveaux. Lue sur le téléphone seulement, et
        // seulement depuis que le journal existe : une carte acquise sans
        // journal n'a plus rien à dessiner.
        val journal = HistoriqueRevision.lire(ctx, c.carte.forme)
        if (journal.isNotEmpty() || !c.carte.acquise) {
            section(ctx.getString(R.string.fiche_revisions))
            if (journal.isEmpty()) {
                colonne.addView(TextView(ctx).apply {
                    text = ctx.getString(R.string.fiche_revisions_vide)
                    textSize = 14f
                    setTextColor(DOUX)
                })
            } else {
                val aujourdHui = Widderhuelen.aujourdHui()
                val jourGagnee = Widderhuelen.aujourdHui(c.carte.premiereFois)
                colonne.addView(
                    CourbeRevision(ctx, HistoriqueRevision.points(journal, jourGagnee), journal, aujourdHui, accent).apply {
                        contentDescription = res.getQuantityString(R.plurals.fiche_revisions_nombre, journal.size, journal.size)
                    },
                    LinearLayout.LayoutParams(-1, -2)
                )
                colonne.addView(TextView(ctx).apply {
                    text = res.getQuantityString(R.plurals.fiche_revisions_nombre, journal.size, journal.size) +
                        "\n" + ctx.getString(R.string.fiche_revisions_legende)
                    textSize = 13f
                    setTextColor(DOUX)
                    setPadding(0, dp(6f), 0, 0)
                })
            }
        }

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
        // D'où vient l'image : le lieu du décor, et qui a dessiné la
        // silhouette. Idée 5 de `IDEES-CARTES.md`, le « Illus. » des jeux de
        // cartes, à côté de la source des sens et des phrases.
        colonne.addView(TextView(ctx).apply {
            text = CarteCarnet.creditDecor(ctx, c)
            textSize = 12f
            setTextColor(DOUX)
            setPadding(0, dp(6f), 0, 0)
        })
    }

    /**
     * L'allure d'une fiche : la couleur d'accent (la rareté de la carte, ou
     * le bleu du Wierderbuch) et la façon de poser un titre de section.
     */
    internal class Style(
        val accent: Int,
        /** Le fond d'une phrase d'exemple. */
        val fondExemple: Int = 0xFFF3EEE2.toInt(),
        /** Le texte d'une phrase d'exemple ; null : celui du carnet. */
        val texteExemple: ((TranslationDictionary.Exemple) -> CharSequence)? = null,
        /** Le tour d'un tableau, et le filet entre ses lignes. */
        val bordureTableau: Int = 0xFFE7DFCC.toInt(),
        val filetTableau: Int = 0xFFEFE9DA.toInt(),
        /** Le tour d'une forme ou d'un temps non choisi. */
        val bordurePuce: Int = 0xFFE0D8C6.toInt(),
        /** La nature dans le tableau d'identité : le Wierderbuch l'a déjà en pastille. */
        val natureDansIdentite: Boolean = true,
        val section: (String) -> Unit
    )

    /**
     * Les formes à marquer dans les tableaux : celles du mot qui sont au
     * carnet. Pas « ass » dans le passé composé de « goen » parce qu'on a
     * la carte « ass » : c'est l'auxiliaire, une autre carte.
     */
    internal fun marquees(donnees: Donnees): Set<String> =
        (listOf(donnees.forme, donnees.fiche.mot) + donnees.fiche.formes).filterTo(HashSet()) { it in donnees.gagnees }

    /** L'identité du mot, en tableau ; rien s'il n'y a rien à dire. */
    internal fun blocIdentite(ctx: Context, colonne: LinearLayout, donnees: Donnees, style: Style, marquees: Set<String>) {
        val (lignes, enLuxembourgeois) = lignesIdentite(ctx, donnees, style.natureDansIdentite)
        if (lignes.isEmpty()) return
        style.section(ctx.getString(R.string.fiche_identite))
        colonne.addView(
            tableau(ctx, lignes, style.accent, marquees, marquables = enLuxembourgeois, style = style),
            LinearLayout.LayoutParams(-1, -2)
        )
    }

    /**
     * 🔊 Le mot prononcé : idée 31. L'enregistrement est celui du
     * dictionnaire officiel, lu sur lod.lu au toucher seulement, puis gardé
     * sur le téléphone ([CacheSons]). Une ligne le dit sous le bouton. Rend
     * vrai si le bouton est posé.
     */
    internal fun blocEcouter(ctx: Context, colonne: LinearLayout, donnees: Donnees, style: Style, index: Int = -1): Boolean {
        val id = donnees.idLod
        if (id == null || donnees.identite?.prononciation == null) return false
        val d = ctx.resources.displayMetrics.density
        val bouton = ecouter(ctx, id, style.accent)
        val source = TextView(ctx).apply {
            text = ctx.getString(R.string.fiche_ecouter_source)
            textSize = 12f
            setTextColor(DOUX)
            setPadding(0, (4 * d).toInt(), 0, 0)
        }
        val ici = if (index < 0) colonne.childCount else index
        colonne.addView(bouton, ici, LinearLayout.LayoutParams(-2, -2).apply { topMargin = (12 * d).toInt() })
        colonne.addView(source, ici + 1)
        return true
    }

    /** La conjugaison, temps par temps, ou la déclinaison. */
    internal fun blocTables(ctx: Context, colonne: LinearLayout, donnees: Donnees, style: Style, marquees: Set<String>) {
        val accent = style.accent
        donnees.identite?.verbe?.takeIf { it.temps.isNotEmpty() }?.let { v ->
            style.section(ctx.getString(R.string.conj_titre))
            colonne.addView(conjugaison(ctx, v, accent, marquees, style), LinearLayout.LayoutParams(-1, -2))
        }
        donnees.identite?.adjectif?.takeIf { it.lignes.isNotEmpty() }?.let { a ->
            style.section(ctx.getString(R.string.decl_titre))
            val genres = mapOf(
                "m" to R.string.decl_m, "f" to R.string.decl_f,
                "ne" to R.string.decl_ne, "p" to R.string.id_pluriel
            )
            val entete = listOf("", ctx.getString(R.string.decl_nominatif), ctx.getString(R.string.decl_datif))
            colonne.addView(
                tableau(ctx, a.lignes.map { l ->
                    listOf(ctx.getString(genres.getValue(l.genre)), l.nominatif, l.datif)
                }, accent, marquees, entete, style = style),
                LinearLayout.LayoutParams(-1, -2)
            )
        }
    }

    /** Toutes les formes, en grille ; celles du carnet en couleur et en gras. */
    internal fun blocFormes(ctx: Context, colonne: LinearLayout, donnees: Donnees, style: Style) {
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val fiche = donnees.fiche
        val formes = (listOf(fiche.mot) + fiche.formes).distinct()
        if (formes.size <= 1) return
        style.section(ctx.getString(R.string.sa_autres_formes))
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
                    setStroke(dp(1f), if (gagnee) style.accent else style.bordurePuce)
                }
                layoutParams = GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f)
                ).apply { width = 0; setMargins(0, 0, dp(8f), dp(8f)) }
            })
        }
        colonne.addView(grille, LinearLayout.LayoutParams(-1, -2))
        // La légende ne dit vrai que si une forme est au carnet.
        if (formes.any { it in donnees.gagnees }) colonne.addView(TextView(ctx).apply {
            text = ctx.getString(R.string.dos_famille_legende)
            textSize = 12f
            setTextColor(DOUX)
        })
    }

    /** Toutes les phrases, avec leur traduction et leur 🔊. */
    internal fun blocExemples(ctx: Context, colonne: LinearLayout, donnees: Donnees, style: Style, motPrononce: Boolean) {
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val fiche = donnees.fiche
        val exemples = donnees.exemples.take(MAX_EXEMPLES)
        if (exemples.isEmpty()) return
        style.section(ctx.resources.getQuantityString(R.plurals.fiche_exemples, exemples.size))
        exemples.forEach { e ->
            val son = donnees.sons.getOrNull(e.rang)
            val bloc = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 0, if (son != null) dp(10f) else 0, 0)
                background = GradientDrawable().apply {
                    cornerRadius = 10f * d
                    setColor(style.fondExemple)
                }
            }
            bloc.addView(TextView(ctx).apply {
                text = style.texteExemple?.invoke(e) ?: SpannableStringBuilder(
                    FicheDuMot.souligner(TranslationDictionary.enGras(
                        e.phrase, e.phrase, e.vedettes, listOf(donnees.forme) + fiche.formes))
                ).apply {
                    e.traduction?.let { t ->
                        append("\n")
                        val debut = length
                        append(FicheDuMot.souligner(TranslationDictionary.glosEnGras(t, fiche.glose)))
                        setSpan(RelativeSizeSpan(0.9f), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                        setSpan(ForegroundColorSpan(DOUX), debut, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    }
                }
                textSize = 15f
                setTextColor(TEXTE)
                setLineSpacing(0f, 1.18f)
                setPadding(dp(12f), dp(10f), dp(12f), dp(10f))
            }, LinearLayout.LayoutParams(0, -2, 1f))
            // 🔊 La phrase lue par le dictionnaire officiel, au toucher
            // seulement : voir [ecouterPhrase].
            if (son != null) bloc.addView(ecouterPhrase(ctx, son, style.accent), LinearLayout.LayoutParams(dp(38f), dp(38f)))
            colonne.addView(bloc, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8f) })
        }
        // Sans le mot prononcé plus haut, c'est ici que se dit d'où vient le son.
        if (!motPrononce && exemples.any { donnees.sons.getOrNull(it.rang) != null }) {
            colonne.addView(TextView(ctx).apply {
                text = ctx.getString(R.string.fiche_ecouter_source)
                textSize = 12f
                setTextColor(DOUX)
            })
        }
    }

    /**
     * Où trouver le mot dans les jeux, une barre par jeu (idée 27). Le
     * Wierderbuch s'en sert pour un mot qui n'est pas encore au carnet.
     */
    internal fun blocOuTrouver(ctx: Context, colonne: LinearLayout, donnees: Donnees, style: Style, titre: String) {
        if (donnees.ouRetrouver.isEmpty()) return
        style.section(titre)
        donnees.ouRetrouver.forEach { colonne.addView(barre(ctx, it, style.accent), LinearLayout.LayoutParams(-1, -2)) }
        colonne.addView(TextView(ctx).apply {
            text = ctx.getString(R.string.fiche_ou_retrouver_hasard)
            textSize = 13f
            setTypeface(null, Typeface.ITALIC)
            setTextColor(DOUX)
            setPadding(0, (4 * ctx.resources.displayMetrics.density).toInt(), 0, 0)
        })
    }

    /**
     * Les synonymes et les mots apparentés, en pastilles à toucher : la
     * version du Wierderbuch de [grilleLies], où un mot ouvre sa fiche.
     */
    internal fun blocLiesEnPastilles(
        ctx: Context, colonne: LinearLayout, donnees: Donnees, style: Style, ouvrir: (String) -> Unit
    ) {
        if (donnees.lies.isEmpty()) return
        val d = ctx.resources.displayMetrics.density
        style.section(ctx.getString(R.string.fiche_mots_lies))
        val rangee = Rangee(ctx, (8 * d).toInt())
        donnees.lies.forEach { (mot, _) ->
            rangee.addView(pastille(ctx, mot, style.accent).apply {
                textSize = 15f
                setPadding((14 * d).toInt(), (7 * d).toInt(), (14 * d).toInt(), (8 * d).toInt())
                isClickable = true
                setOnClickListener { ouvrir(mot) }
            })
        }
        colonne.addView(rangee, LinearLayout.LayoutParams(-1, -2))
    }

    /**
     * Les lignes « libellé, valeur » du tableau d'identité, dans l'ordre de la
     * fiche, et les numéros de celles qui sont en luxembourgeois : seules
     * celles-là marquent une forme du carnet (« Haus » en allemand n'est pas
     * la carte « Haus »).
     */
    private fun lignesIdentite(ctx: Context, donnees: Donnees, avecNature: Boolean = true): Pair<List<List<String>>, Set<Int>> {
        val res = ctx.resources
        val id = donnees.identite
        val lignes = mutableListOf<List<String>>()
        val enLuxembourgeois = HashSet<Int>()
        fun ligne(libelle: Int, valeur: String?, luxembourgeois: Boolean = false) {
            if (valeur.isNullOrBlank()) return
            if (luxembourgeois) enLuxembourgeois += lignes.size
            lignes += listOf(ctx.getString(libelle), valeur)
        }
        if (avecNature) ligne(R.string.id_nature, TranslationDictionary.categorie(ctx, donnees.fiche.mot)?.let { ctx.getString(it) })
        if (id != null) {
            if (id.pluriel != null) ligne(R.string.id_pluriel, id.pluriel, luxembourgeois = true)
            else ligne(R.string.id_pluriel, when (id.nombre) {
                "sans_pluriel" -> ctx.getString(R.string.id_sans_pluriel)
                "sans_singulier" -> ctx.getString(R.string.id_sans_singulier)
                "surtout_pluriel" -> ctx.getString(R.string.id_surtout_pluriel)
                else -> null
            })
            id.verbe?.let {
                ligne(R.string.id_participe, it.participe, luxembourgeois = true)
                ligne(R.string.id_auxiliaire, it.auxiliaire)
            }
            id.adjectif?.let {
                ligne(R.string.id_comparatif, it.comparatif, luxembourgeois = true)
                ligne(R.string.id_superlatif, it.superlatif, luxembourgeois = true)
            }
            ligne(R.string.id_prononciation, id.prononciation?.let { "[$it]" })
            ligne(R.string.id_niveau, id.niveau?.let { ctx.getString(R.string.id_niveau_valeur, it) })
            // Les sens dans les langues autres que celle des gloses : celle-là
            // a sa propre section, juste dessous.
            val glosesEn = ctx.getString(R.string.langue_traductions)
            val libelles = mapOf(
                "fr" to R.string.id_langue_fr, "de" to R.string.id_langue_de,
                "en" to R.string.id_langue_en, "pt" to R.string.id_langue_pt
            )
            IdentiteMot.LANGUES.filter { it != glosesEn }.forEach { l ->
                ligne(libelles.getValue(l), id.traductions[l])
            }
        }
        if (!donnees.estNombre) {
            donnees.rang?.let { rang -> TRANCHES.firstOrNull { rang <= it } }?.let { tranche ->
                val nombre = java.text.NumberFormat.getIntegerInstance(res.configuration.locales[0]).format(tranche)
                ligne(R.string.id_frequence, ctx.getString(R.string.id_frequence_valeur, nombre))
            }
        }
        if (donnees.foisTapee > 0) {
            ligne(R.string.id_clavier, res.getQuantityString(R.plurals.id_clavier_valeur, donnees.foisTapee, donnees.foisTapee))
        }
        return lignes to enLuxembourgeois
    }

    /**
     * Un tableau sur fond blanc : la première colonne en libellé discret, les
     * suivantes en valeur. Une forme déjà au carnet est en gras et à la
     * couleur de la rareté, comme dans la grille des formes.
     */
    private fun tableau(
        ctx: Context, lignes: List<List<String>>, accent: Int, marquees: Set<String>,
        entete: List<String>? = null,
        /** Les numéros des lignes où marquer ; `null` : toutes. */
        marquables: Set<Int>? = null,
        /** Les couleurs des filets ; par défaut, celles du carnet. */
        style: Style? = null
    ): View {
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val boite = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = 12f * d
                setColor(Color.WHITE)
                setStroke(dp(1f), style?.bordureTableau ?: 0xFFE7DFCC.toInt())
            }
            setPadding(dp(14f), dp(4f), dp(14f), dp(4f))
        }
        val colonnes = (entete ?: lignes.firstOrNull())?.size ?: 2
        fun rangee(cellules: List<String>, enTete: Boolean, filet: Boolean, marquer: Boolean = true) {
            val r = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(9f), 0, dp(9f))
            }
            cellules.forEachIndexed { i, texte ->
                r.addView(TextView(ctx).apply {
                    text = if (enTete || i == 0 || !marquer) texte else marquer(texte, marquees, accent)
                    textSize = if (enTete || i == 0) 13f else 15f
                    setTextColor(if (enTete || i == 0) DOUX else ENCRE)
                    if (enTete) setTypeface(null, Typeface.BOLD)
                    setPadding(0, 0, dp(8f), 0)
                }, LinearLayout.LayoutParams(0, -2, if (i == 0 && colonnes == 2) 0.42f else if (i == 0) 0.3f else (if (colonnes == 2) 0.58f else 0.7f / (colonnes - 1))))
            }
            if (filet) boite.addView(View(ctx).apply { setBackgroundColor(style?.filetTableau ?: 0xFFEFE9DA.toInt()) }, LinearLayout.LayoutParams(-1, dp(1f)))
            boite.addView(r)
        }
        entete?.let { rangee(it, enTete = true, filet = false) }
        lignes.forEachIndexed { i, l ->
            rangee(l, enTete = false, filet = i > 0 || entete != null, marquer = marquables?.contains(i) ?: true)
        }
        return boite
    }

    /**
     * [cellule] avec, en gras et à la couleur de la rareté, ceux de ses mots
     * qui sont dans [marquees] : dans « ass gaangen / gaang », seulement
     * « gaangen » si c'est la carte qu'on a.
     */
    private fun marquer(cellule: String, marquees: Set<String>, accent: Int): CharSequence {
        if (marquees.isEmpty()) return cellule
        val texte = SpannableStringBuilder(cellule)
        Regex("[\\p{L}'-]+").findAll(cellule).filter { it.value in marquees }.forEach { m ->
            texte.setSpan(android.text.style.StyleSpan(Typeface.BOLD), m.range.first, m.range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            texte.setSpan(ForegroundColorSpan(accent), m.range.first, m.range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return texte
    }

    /**
     * L'onglet de conjugaison : une rangée de temps à toucher, et sous elle les
     * personnes du temps choisi. Le présent est ouvert d'office.
     */
    private fun conjugaison(ctx: Context, v: IdentiteMot.Verbe, accent: Int, marquees: Set<String>, style: Style? = null): View {
        val d = ctx.resources.displayMetrics.density
        fun dp(v: Float) = (v * d).toInt()
        val noms = mapOf(
            "pres" to R.string.conj_pres, "prt" to R.string.conj_prt, "pc" to R.string.conj_pc,
            "pqp" to R.string.conj_pqp, "cond" to R.string.conj_cond, "condp" to R.string.conj_condp,
            "imp" to R.string.conj_imp
        )
        val bloc = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val onglets = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        val contenu = FrameLayout(ctx)
        val puces = mutableListOf<TextView>()

        fun choisir(i: Int) {
            puces.forEachIndexed { j, p ->
                val actif = i == j
                p.setTextColor(if (actif) Color.WHITE else ENCRE)
                p.setTypeface(null, if (actif) Typeface.BOLD else Typeface.NORMAL)
                p.background = GradientDrawable().apply {
                    cornerRadius = 18f * d
                    setColor(if (actif) accent else Color.WHITE)
                    setStroke(dp(1f), if (actif) accent else style?.bordurePuce ?: 0xFFE0D8C6.toInt())
                }
            }
            val temps = v.temps[i]
            val pronoms = if (temps.cle == "imp") PERSONNES_IMPERATIF else PERSONNES
            val lignes = temps.formes.mapIndexedNotNull { k, f ->
                if (f.isBlank()) null else listOf(pronoms.getOrElse(k) { "" }, f)
            }
            contenu.removeAllViews()
            contenu.addView(tableau(ctx, lignes, accent, marquees, style = style), FrameLayout.LayoutParams(-1, -2))
        }

        v.temps.forEachIndexed { i, t ->
            val puce = TextView(ctx).apply {
                text = ctx.getString(noms.getValue(t.cle))
                textSize = 14f
                setPadding(dp(14f), dp(7f), dp(14f), dp(7f))
                isClickable = true
                setOnClickListener { choisir(i) }
            }
            puces += puce
            onglets.addView(puce, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = dp(8f) })
        }
        bloc.addView(HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            addView(onglets)
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10f) })
        bloc.addView(contenu, LinearLayout.LayoutParams(-1, -2))
        choisir(0)
        return bloc
    }
}
