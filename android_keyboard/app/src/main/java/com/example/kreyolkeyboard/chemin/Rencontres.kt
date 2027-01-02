package com.example.kreyolkeyboard.chemin

import android.content.Context
import com.example.kreyolkeyboard.carnet.Widderhuelen
import kotlin.random.Random

/**
 * Ce qu'une chose de la planche réserve à l'appui long : vingt rencontres,
 * l'une après l'autre, puis un tirage sans fin (demande du propriétaire,
 * 2027-01-02). Le tram est le premier à en avoir.
 *
 * « Cette planche doit être pleine de surprises » : trois règles en découlent.
 *
 * - **Aucune annonce**, ni dans l'aide, ni dans une note de version, et aucun
 *   compteur à l'écran : rien ne dit qu'il y en a vingt.
 * - **Les surprises changent de place** d'un téléphone à l'autre : une par
 *   groupe de cinq, à un rang tiré une fois pour toutes ([ordre]).
 * - **[PAR_JOUR] nouvelles au plus par jour** : au-delà, l'objet rejoue
 *   une scène déjà vue. Sans cela tout serait épuisé en une minute.
 *
 * **Une carte tombe parfois** ([carte]) : une chance sur [UNE_CARTE_SUR], sur
 * les seules rencontres qui comptent dans la journée, et une par jour au plus,
 * tous objets confondus. Insister ne rapporte donc rien. Son mot est du monde
 * de l'objet ([Objet.mots]) et manque encore au carnet.
 */
internal object Rencontres {

    /**
     * Les vingt scènes, par groupes de cinq : on fait connaissance, on entre
     * dans son monde, il se passe des choses, on devient un habitué.
     */
    enum class Scene(val groupe: Int, val surprise: Boolean = false) {
        MOT(0), PHRASE(0), ARTICLE(0), VISITE(0, true), ECOUTE(0),
        VOISIN(1), TROU(1), SAVOIR(1), IMPREVU(1, true), MARQUE(1),
        LETTRES(2), MOMENT(2), REPONSE(2), DEVINETTE(2, true), MOT_RARE(2),
        CONDUITE(3), HISTOIRE(3), SANS_AIDE(3), MERVEILLE(3, true), SOUVENIR(3)
    }

    /**
     * Une chose qui a ses rencontres. [mots] sont ceux de ses cartes à gagner,
     * [souvenir] celui de la vingtième : la chose elle-même, à la date du jour.
     * `RencontresTest` vérifie qu'aucune carte ne serait muette.
     */
    enum class Objet(val id: String, val souvenir: String, val mots: List<String>) {
        TRAM(
            "tram", "Tram", listOf(
                "Schinn", "Gare", "Zuch", "Bus", "Ticket", "Chauffer", "Quai",
                "Streck", "Arrêt", "Passagéier", "Statioun", "Haltestell", "Rees"
            )
        ),
        EAU(
            "eau", "Waasser", listOf(
                "Fësch", "Floss", "Baach", "Frell", "Reeër", "Int", "Ufer", "Aangel", "Fëscher", "Weier", "Reen", "Mound"
            )
        ),
        ARBRE(
            "arbre", "Bam", listOf(
                "Bësch", "Blat", "Aascht", "Nascht", "Vull", "Eil", "Wuerzel", "Champignon", "Hierscht", "Schiet", "Wand"
            )
        ),
        TUERM(
            "tuerm", "Tuerm", listOf(
                "Klack", "Uergel", "Dauf", "Stär", "Musek", "Luucht", "Ballon", "Freedefeier"
            )
        ),
        HEICHUEWEN(
            "heichuewen", "Schmelz", listOf(
                "Damp", "Feier", "Äerz", "Aarbechter", "Hummer", "Helm", "Minett", "Hëtzt", "Schmadd", "Lokomotiv", "Fonken"
            )
        ),
        PENICHE(
            "peniche", "Schëff", listOf(
                "Anker", "Hafen", "Kapitän", "Kompass", "Passagéier", "Kran", "Mier", "Fändel", "Këscht", "Container"
            )
        ),
        BATEAU(
            "bateau", "Boot", listOf(
                "Insel", "Fläsch", "Wand", "Fëscher", "Aangel", "Rudder", "Mier", "Mound", "Ufer"
            )
        ),
        CASCADE(
            "cascade", "Steen", listOf(
                "Drëps", "Schatz", "Niwwel", "Moos", "Quell", "Prënz", "Dall", "Weier"
            )
        ),
        MAISON(
            "maison", "Haus", listOf(
                "Daach", "Fënster", "Dier", "Kaz", "Maus", "Schaarschtech", "Kuch", "Noper", "Schlëssel", "Bett", "Gaart", "Kichen", "Geescht"
            )
        ),
        BUSE(
            "buse", "Aadler", listOf(
                "Himmel", "Wollek", "Heck", "Fliger", "Draach", "Fieder", "Wand", "Feld", "Bierg"
            )
        ),
        MARTIN(
            "martin", "Vull", listOf(
                "Fësch", "Nascht", "Baach", "Reen", "Fieder", "Aascht"
            )
        ),
        DEMOISELLE(
            "demoiselle", "Weier", listOf(
                "Joffer", "Spann", "Netz", "Helikopter", "Fee", "Prinzessin", "Summer", "Märchen"
            )
        ),
        PAPILLON(
            "papillon", "Päiperlek", listOf(
                "Raup", "Blumm", "Rous", "Kléi", "Wiss", "Gaart", "Hunneg", "Summer", "Faarf", "Kabes"
            )
        ),
        HIRONDELLE(
            "hirondelle", "Himmel", listOf(
                "Wollek", "Reen", "Prabbeli", "Daach", "Auto", "Fliger", "Rees", "Koffer", "Süden", "Welt", "Nascht"
            )
        ),
        LUCIOLE(
            "luciole", "Nuecht", listOf(
                "Stär", "Fliedermaus", "Kéiseker", "Luucht", "Mound", "Schof", "Schlof", "Dram", "Gaart", "Bett"
            )
        )
    }

    /** Une rencontre : sa scène, et si elle compte dans la journée. */
    data class Rencontre(val scene: Scene, val compte: Boolean)

    const val PAR_JOUR = 3
    const val UNE_CARTE_SUR = 8

    /** Après la vingtième, la scène rare : une fois sur quarante. */
    private const val UNE_RARE_SUR = 40

    private const val PREFS = "chemin"
    private const val JOUR_DE_CARTE = "rencontres_jour_de_carte"

    private fun Objet.graine() = "${id}_graine"
    private fun Objet.vues() = "${id}_vues"
    private fun Objet.jour() = "${id}_jour"
    private fun Objet.duJour() = "${id}_du_jour"
    private fun Objet.derniere() = "${id}_derniere"
    private fun Objet.reste() = "${id}_reste"

    private fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Combien de rencontres ont eu lieu, de 0 à 20. */
    fun vues(ctx: Context, o: Objet): Int = prefs(ctx).getInt(o.vues(), 0).coerceIn(0, Scene.values().size)

    /** L'objet a-t-il reçu sa marque ? Il la garde pour de bon : la planche se souvient. */
    fun marque(ctx: Context, o: Objet): Boolean =
        vues(ctx, o).let { n -> n > 0 && Scene.MARQUE in ordre(prefs(ctx).getLong(o.graine(), 0L)).take(n) }

    /** Où la marque a été reçue, en parts de la carte : elle y reste. */
    fun placeDeLaMarque(ctx: Context, o: Objet): Pair<Float, Float>? =
        prefs(ctx).getString("${o.id}_place", null)?.split(';')?.mapNotNull { it.toFloatOrNull() }
            ?.takeIf { it.size == 2 }?.let { it[0] to it[1] }

    fun marquer(ctx: Context, o: Objet, x: Float, y: Float) {
        prefs(ctx).edit().putString("${o.id}_place", "$x;$y").apply()
    }

    /** Les vingt scènes dans l'ordre de ce téléphone : la première et la dernière ne bougent pas. */
    fun ordre(graine: Long): List<Scene> {
        val hasard = Random(graine)
        return (0..3).flatMap { g ->
            val (surprises, suite) = Scene.values().filter { it.groupe == g }.partition { it.surprise }
            val liste = suite.toMutableList()
            for (s in surprises) liste.add(
                if (g == 3) hasard.nextInt(0, liste.size) else hasard.nextInt(1, liste.size + 1), s
            )
            liste
        }
    }

    fun suivante(
        ctx: Context, o: Objet, jour: Int = Widderhuelen.aujourdHui(), hasard: Random = Random.Default
    ): Rencontre {
        val p = prefs(ctx)
        val graine = if (p.contains(o.graine())) p.getLong(o.graine(), 0L) else hasard.nextLong()
        val duJour = if (p.getInt(o.jour(), -1) == jour) p.getInt(o.duJour(), 0) else 0
        val n = vues(ctx, o)
        val ordre = ordre(graine)
        val derniere = p.getString(o.derniere(), null)
        val compte = duJour < PAR_JOUR
        var reste = p.getString(o.reste(), null).orEmpty().split(',').filter { it.isNotEmpty() }
        val scene = when {
            n < ordre.size && compte -> ordre[n]
            n == ordre.size && hasard.nextInt(UNE_RARE_SUR) == 0 -> Scene.MERVEILLE
            else -> {
                // Un sac qu'on vide avant de le remplir : rien ne revient avant le reste.
                // Le souvenir ne se reçoit qu'une fois, et la merveille reste rare.
                val vues = ordre.take(n).filter { it != Scene.SOUVENIR && it != Scene.MERVEILLE }
                reste = reste.filter { nom -> vues.any { it.name == nom } }
                if (reste.isEmpty()) reste = vues.map { it.name }.shuffled(hasard)
                val nom = reste.firstOrNull { it != derniere } ?: reste.first()
                reste = reste - nom
                Scene.valueOf(nom)
            }
        }
        p.edit()
            .putLong(o.graine(), graine)
            .putInt(o.vues(), if (n < ordre.size && compte) n + 1 else n)
            .putInt(o.jour(), jour).putInt(o.duJour(), duJour + 1)
            .putString(o.derniere(), scene.name).putString(o.reste(), reste.joinToString(","))
            .apply()
        return Rencontre(scene, compte)
    }

    /** Le mot gagné à cette rencontre, ou rien. [possede] dit si le carnet l'a déjà. */
    fun carte(
        ctx: Context, o: Objet, r: Rencontre, jour: Int = Widderhuelen.aujourdHui(),
        hasard: Random = Random.Default, possede: (String) -> Boolean
    ): String? {
        if (r.scene == Scene.SOUVENIR) return o.souvenir
        if (!r.compte || prefs(ctx).getInt(JOUR_DE_CARTE, -1) == jour) return null
        if (hasard.nextInt(UNE_CARTE_SUR) != 0) return null
        val mot = o.mots.filterNot(possede).randomOrNull(hasard) ?: return null
        prefs(ctx).edit().putInt(JOUR_DE_CARTE, jour).apply()
        return mot
    }
}
