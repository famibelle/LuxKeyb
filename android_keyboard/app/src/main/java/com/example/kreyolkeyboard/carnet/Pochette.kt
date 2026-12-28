package com.example.kreyolkeyboard.carnet

import com.example.kreyolkeyboard.R
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.kreyolkeyboard.TranslationDictionary
import com.example.kreyolkeyboard.applicatifDansLaLangue

/**
 * Le branchement d'un jeu sur le carnet, écrit une fois pour les sept.
 *
 * Chaque jeu n'a que deux choses à faire : verser au carnet ce qu'il fait
 * gagner ([Carnet.ajouter]), et appeler [ouvrir] quand sa partie se termine.
 * Tout ce qu'il y a autour — charger le dictionnaire hors du fil principal,
 * laisser à la carte de félicitations le temps d'exister, trouver la vue hôte,
 * ouvrir le carnet depuis le bilan — est identique partout, et n'avait aucune
 * raison d'être recopié sept fois.
 *
 * Deux précautions de fil, héritées de Wuertplaz où elles ont été trouvées :
 * l'assemblage des cartes demande les phrases d'exemple du LOD (2,6 Mo) et les
 * rangs de fréquence (1,27 Mo), donc il est fait en fond ; et l'ouverture
 * attend un délai plancher depuis la fin de la partie, sans quoi, sur un
 * appareil rapide, la pochette recouvrirait aussitôt le message de fin.
 */
object Pochette {

    /**
     * Délai minimum entre la fin d'une partie et l'ouverture de la pochette :
     * le temps de lire le message de fin et de voir tomber les confettis. Ce
     * n'est pas une attente ajoutée mais un plancher — l'assemblage des cartes
     * prend souvent plus que cela.
     */
    const val DELAI = 1500L

    /**
     * Ouvre la pochette des [formes] gagnées pendant la partie qui vient de
     * finir.
     *
     * [encoreValide] est réinterrogé juste avant l'ouverture : entre la fin de
     * la partie et le bout du délai, le joueur a pu relancer une manche ou
     * changer d'onglet, et une pochette qui s'ouvrirait alors appartiendrait à
     * une partie qui n'existe plus.
     *
     * [surVue] reçoit la vue de la pochette, ou `null` si rien ne s'est
     * ouvert : l'appelant la garde pour pouvoir la retirer lui-même, par
     * exemple quand il relance une partie.
     *
     * [surFin] est appelé **dans tous les cas** une fois la pochette refermée,
     * et tout de suite s'il n'y avait rien à ouvrir. C'est là que va le bilan
     * de fin de manche : trois des sept jeux le donnent dans un `AlertDialog`,
     * qui est une fenêtre à part et recouvrirait la pochette. Les faire se
     * suivre vaut mieux que de les faire se disputer l'écran.
     */
    fun ouvrir(
        fragment: Fragment,
        jeu: JeuCarte,
        formes: List<String>,
        neuves: Set<String>,
        delai: Long = DELAI,
        encoreValide: () -> Boolean = { true },
        surVue: (View?) -> Unit = {},
        /** Voir [Booster.ouvrir] : seulement pour les jeux sans bilan à eux. */
        surRejouer: (() -> Unit)? = null,
        surFin: () -> Unit = {}
    ) {
        val ctx = fragment.context?.applicatifDansLaLangue() ?: return
        // Rien de gagné : le jeu reprend la main tout de suite, sans délai —
        // attendre une pochette qui n'ouvrira pas ne ferait que retarder son
        // bilan.
        if (formes.isEmpty()) {
            surFin()
            return
        }
        val anime = !animationsReduites(ctx)
        val depuis = System.currentTimeMillis()
        val principal = Handler(Looper.getMainLooper())
        // Un même mot gagné deux fois dans la manche ne fait qu'une carte, et
        // c'est l'ordre du gain qui range le paquet.
        val distinctes = formes.distinct()

        Thread {
            TranslationDictionary.charger(ctx)
            TranslationDictionary.chargerExemples(ctx)
            Carnet.preparer(ctx)
            val connues = Carnet.cartes(ctx).associateBy { it.forme }
            val contenus = distinctes.mapNotNull { connues[it] }
                .map { CarteCarnet.contenu(ctx, it) }
            // La carte de plus, sur un mot que la partie n'a pas montré : la
            // pochette ne contenait que des mots déjà vus, et toute sa
            // cérémonie était dépensée sur un contenu connu d'avance (voir
            // [Surprise]). Seuls les sept jeux en donnent une : l'Avent, la
            // carte en papier et le mot du jour sont déjà des surprises.
            val tiree = if (jeu in JeuCarte.JEUX && contenus.isNotEmpty())
                runCatching { Surprise.ajouter(ctx, distinctes) }.getOrNull() else null
            val carteEnPlus = tiree?.carte
            val surprise = carteEnPlus?.let { CarteCarnet.contenu(ctx, it) }
            val inedites = if (carteEnPlus == null) neuves else neuves + carteEnPlus.forme
            val toutes = { f: String -> connues[f] ?: carteEnPlus?.takeIf { it.forme == f } }
            // Avant [Series.aFeter], qui ne change rien aux avancements mais
            // marque les séries fêtées.
            val avancees = runCatching { Series.avanceesPar(ctx, inedites.mapNotNull(toutes)) }
                .getOrDefault(emptyMap())
            val completees = Series.aFeter(ctx, inedites.mapNotNull(toutes))
            val etape = if (inedites.any { toutes(it) != null })
                Etapes.aFeter(ctx, Carnet.taille(ctx)) else null
            val reste = delai - (System.currentTimeMillis() - depuis)
            principal.postDelayed({
                if (!fragment.isAdded || !encoreValide()) return@postDelayed
                val hote = fragment.activity
                    ?.findViewById<ViewGroup>(android.R.id.content)
                if (contenus.isEmpty() || hote == null) {
                    surFin()
                    return@postDelayed
                }
                val cartes = {
                    surVue(
                        Booster.ouvrir(
                            hote, jeu, contenus, neuves, anime,
                            surprise = surprise,
                            palierGagne = tiree?.palier,
                            seriesCompletees = completees,
                            seriesAvancees = avancees,
                            etape = etape,
                            surRejouer = surRejouer?.let { r -> { if (fragment.isAdded) r() } },
                            surCarnet = { montrerLeCarnet(fragment) },
                            surFin = {
                                surVue(null)
                                surFin()
                            }
                        )
                    )
                }
                // La pochette arrive scellée, comme celle d'une carte en
                // papier : on la déchire avant de voir ce qu'elle contient.
                // Le geste était réservé au scan d'une carte imprimée ; le
                // propriétaire l'a demandé pour chaque partie gagnée
                // (2026-12-13). La récompense se prend, elle ne se reçoit pas.
                surVue(
                    Dechirure.poser(
                        // Le sachet compte les cartes gagnées, jamais la
                        // surprise : « 6 Kaarten » pour cinq mots trouvés se
                        // lit avant même la déchirure. Son palier, lui, la
                        // comprend : la lueur de la déchirure promet sans
                        // compter.
                        hote, contenus.size, anime,
                        (contenus + listOfNotNull(surprise))
                            .maxByOrNull { it.rarete.ordinal }?.rarete ?: Rarete.COMMUN,
                        // Le sachet porte le nom du jeu de la partie gagnée,
                        // et son pictogramme dans le coin (maquette du
                        // 2026-12-22).
                        titre = if (jeu in JeuCarte.JEUX) jeu.nom else Dechirure.TITRE,
                        jeu = jeu,
                        nom = Dechirure.NOM_PARTIE
                    ) {
                        if (fragment.isAdded && encoreValide()) cartes() else surFin()
                    }
                )
            }, reste.coerceAtLeast(0L))
        }.start()
    }

    /** Ouvre le carnet par-dessus le jeu en cours. */
    fun montrerLeCarnet(fragment: Fragment) {
        if (!fragment.isAdded) return
        CarnetFragment().show(fragment.parentFragmentManager, "carnet")
    }

    /**
     * L'entrée du carnet posée dans un jeu : une pastille qui porte le total.
     *
     * Elle est **visible même quand rien n'a encore été gagné**, pour qu'un
     * joueur qui revient retrouve sa collection sans avoir à finir une partie
     * d'abord. C'était la bonne idée de Wuertplaz ; elle vaut pour les sept.
     */
    fun bouton(
        fragment: Fragment,
        couleur: Int,
        petit: Boolean = false
    ): TextView {
        val ctx = fragment.requireContext()
        // Une partie dure dix minutes, la pochette s'ouvre en trois secondes :
        // c'est ici que se charge ce dont la carte de plus aura besoin.
        Surprise.prechauffer(ctx)
        val d = ctx.resources.displayMetrics.density
        return TextView(ctx).apply {
            textSize = if (petit) 12f else 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            val h = ((if (petit) 8f else 10f) * d).toInt()
            val v = ((if (petit) 5f else 6f) * d).toInt()
            setPadding(h, v, h, v)
            background = GradientDrawable().apply {
                cornerRadius = 20f * d
                setColor(couleur)
            }
            isClickable = true
            setOnClickListener { montrerLeCarnet(fragment) }
            setTag(R.id.puce_courte, petit)
            rafraichir(this, ctx)
        }
    }

    /**
     * Remet le total à jour sur une pastille créée par [bouton]. La petite, dans
     * l'en-tête d'un jeu, ne garde que le 📔 et le nombre (81.2.0) : le mot
     * prenait la place du nom du jeu. Il reste dit au lecteur d'écran.
     */
    fun rafraichir(bouton: TextView, context: Context) {
        val total = Carnet.taille(context)
        val entier = if (total == 0) context.getString(R.string.carnet_bouton) else context.getString(R.string.carnet_bouton_total, total)
        val court = bouton.getTag(R.id.puce_courte) == true
        bouton.text = if (!court) entier else if (total == 0) "📔" else "📔 $total"
        bouton.contentDescription = if (court) entier.removePrefix("📔").trim() else null
    }

    /**
     * Le joueur a-t-il coupé les animations du système ?
     *
     * Le retournement des cartes est la récompense de la pochette, mais il
     * n'est pas la pochette : sans animations, les cartes arrivent face
     * visible, et rien n'est perdu de ce qu'elles apprennent.
     */
    fun animationsReduites(context: Context): Boolean = try {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) == 0f
    } catch (e: Exception) {
        false
    }
}
