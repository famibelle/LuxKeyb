package com.example.kreyolkeyboard.carnet

import android.os.SystemClock
import android.view.View
import com.example.kreyolkeyboard.KeyFeedback
import com.example.kreyolkeyboard.KeyboardPreferences

/**
 * L'habillage du carnet : un geste, un son, une vibration, décidés **ici** et
 * pas aux quatorze endroits qui les déclenchent.
 *
 * Avant la 46.1.0, le son vivait dans [Carillon] et la vibration dans
 * [KeyFeedback], appelés séparément : la découverte d'une carte avait les deux
 * d'accord à la milliseconde, la déchirure du sachet n'avait que la vibration,
 * et le reste du carnet n'avait rien. Un geste nouveau n'héritait de rien, il
 * fallait penser aux deux.
 *
 * Trois matières, et rien d'autre : le **film** (bruit filtré) pour ce qu'on
 * froisse, déchire ou fait glisser ; le **métal** (la clochette) pour ce qui se
 * découvre, rareté, palier, série ; l'**air** pour ce qui passe d'un état à
 * l'autre. Trois règles : rien ne dépasse 400 ms sauf la très rare et la
 * série, tout reste sous les sons du système, et aucun son ne sanctionne
 * jamais une erreur.
 *
 * Deux interrupteurs, et ils ne sont pas le même : la vibration suit le
 * réglage « Vibration » du clavier, puisqu'elle passe par
 * [KeyFeedback.onRevelation] ; le son suit « Sons des cartes »
 * ([KeyboardPreferences.sonsCartes]) et se tait de toute façon quand le
 * téléphone est en silencieux ou en vibreur ([Carillon.permis]). Quelqu'un
 * peut vouloir taper en silence et entendre quand même ce qu'il gagne.
 *
 * La découverte d'une carte n'est pas ici : sa cérémonie est une partition de
 * plusieurs secousses étalées dans le temps, écrite dans `Booster.vibrer`, et
 * son carillon reste appelé à côté. Ce qui est ici, c'est tout le reste.
 */
object Sensations {

    /**
     * Un geste du carnet. [vibration] est la force passée à
     * [KeyFeedback.onRevelation], de 0 (rien) à 1 ; les valeurs disent la
     * hiérarchie du geste, pas la puissance du moteur : un cran de déchirure
     * est un frôlement, une série complétée est un événement.
     */
    enum class Geste(val vibration: Float, val muet: Boolean = false, val cran: Int = 0) {
        /**
         * Un cran de déchirure, tous les cinquièmes : il se **sent**, il ne
         * s'entend plus. Le film qui se déchire a son propre son, continu,
         * qui suit le doigt ([FILM_DECHIRE], 2026-12-22).
         */
        DECHIRURE(0.12f, muet = true),

        /**
         * Le film qui se déchire sous le doigt : une bouffée de clics,
         * relancée par [Dechirure] tant que le doigt avance. Le paramètre est
         * l'avancement, de 0 à 1. Aucune vibration : le cran s'en charge.
         */
        FILM_DECHIRE(0f),

        /**
         * Le film qui se froisse sous le doigt qui bouge sans déchirer : une
         * bouffée de clics, relancée tant que le doigt bouge. Le paramètre est
         * la vitesse du doigt, de 0 à 1. Aucune vibration : des dizaines de
         * secousses par seconde feraient du bruit, pas du relief.
         */
        FROISSEMENT(0f),

        /** Le doigt qui se pose sur le sachet : un coup sourd, et le film qui cède. */
        PRESSION(0.10f),

        /** Le rabat du sachet qui se détache et s'envole. */
        RABAT(0.55f),

        /** Les éclats qui retombent, juste après le rabat. */
        ECLATS(0.15f),

        /**
         * La montée d'air pendant le retournement d'une carte qui se
         * découvre : le paramètre est la durée du retournement, en
         * millisecondes. Aucune vibration : la cérémonie de la découverte a
         * déjà la sienne, et deux moteurs qui parlent en même temps font du
         * bruit, pas du relief.
         */
        MONTEE(0f),

        /** Une carte qu'on retourne, partout où elle se retourne. */
        RETOURNEMENT(0.10f),

        /** Une carte qu'on fait passer dans la pochette ou dans le lecteur. */
        FEUILLETAGE(0.05f),

        /** Un casier qui s'ouvre en éventail. */
        EVENTAIL(0.08f),

        /** « Je savais » : deux notes qui montent. */
        REVISION_SU(0.30f),

        /**
         * « Pas su » : **rien**, ni son ni vibration (60.0.0). Se tromper en
         * révisant fait partie du travail ; la bonne réponse affichée suffit.
         */
        REVISION_MANQUE(0f, muet = true),

        /** Le bilan de fin de session. */
        FIN_SESSION(0.45f),

        /** La petite porte de l'Adventskalenner. */
        PORTE(0.35f),

        /** Une série complétée. */
        SERIE(0.85f),

        // --- Les jeux (46.2.0). Une partie dure dix minutes et une carte se
        // découvre en trois secondes : les gestes des jeux sont donc plus
        // discrets que ceux du carnet, et **une erreur ne sonne pas**.

        // L'échelle de la 60.0.0 : quatre crans, du plus fréquent au plus
        // rare. Un geste ne joue que **le cran le plus haut** de ce qu'il a
        // déclenché (voir [plusFort]) : un mot trouvé qui donne aussi un bonus
        // ne sonne qu'une fois, en grand moment.

        /** Cran 1, l'effleurement : une lettre posée, traversée ou tapée. */
        LETTRE(0.05f, cran = 1),

        /** Cran 2, la réussite : un mot trouvé, verrouillé ou validé. */
        MOT_TROUVE(0.30f, cran = 2),

        /**
         * Cran 3, le palier : le combo qui passe à ×2 ou à ×3, un joker
         * gagné, l'objectif du chemin atteint, une question rattrapée.
         */
        PALIER(0.45f, cran = 3),

        /**
         * Cran 4, le grand moment, celui de la pastille bordée d'or : un bonus
         * surprise, une carte en plus, un sans-faute, un record.
         */
        GRAND_MOMENT(0.75f, cran = 4),

        /**
         * Une étoile qui s'allume au bilan : une note par étoile, de plus en
         * plus haute. Le paramètre est son rang, de 0 à 2.
         */
        ETOILE(0.25f),

        /**
         * Un essai qui ne passe pas : **rien**, ni son ni vibration (60.0.0 ;
         * jusque-là, une double secousse). Le joueur apprend une langue ; se
         * tromper fait partie du travail, et la correction affichée à l'écran
         * lui dit tout ce qu'un signal d'échec pourrait lui dire.
         */
        ESSAI_RATE(0f, muet = true),

        /**
         * Une grille bouclée : trois secousses, et aucun son non plus, parce
         * que la pochette qui s'ouvre juste après a les siens. Deux fanfares
         * qui se chevauchent n'en font pas une plus belle.
         */
        GRILLE_FINIE(0.70f, muet = true),

        /**
         * Un indice pris (70.9.0) : une gamme qui glisse vers le haut et finit
         * en scintillement. Il ne récompense rien, il ouvre une piste : plus
         * léger qu'un mot trouvé.
         */
        INDICE(0.12f, cran = 1),

        /**
         * Une lettre bien placée qui s'arrête à la révélation de Wuertriet
         * (71.5.0) : une note de clochette, plus haute pour chaque lettre
         * juste de la rangée, de sorte qu'un mot presque trouvé s'entend
         * monter. Le paramètre est son rang parmi les justes, de 0 à 4.
         */
        LETTRE_JUSTE(0.05f, cran = 1),
    }

    /**
     * Le carillon d'une carte qui se découvre, sous le même réglage que le
     * reste : sa partition de vibrations, elle, reste dans `Booster.vibrer`,
     * parce qu'elle s'étale sur près d'une seconde et qu'un seul appel ne
     * saurait la dire.
     */
    fun decouverte(vue: View, rarete: Rarete) {
        val ctx = vue.context ?: return
        if (!KeyboardPreferences.sonsCartes(ctx)) return
        Carillon.jouerEchantillons(ctx) { Carillon.echantillons(rarete) }
    }

    /**
     * Les échantillons du geste. [parametre] n'a de sens que pour
     * [Geste.FILM_DECHIRE] (l'avancement, de 0 à 1), [Geste.FROISSEMENT] (la
     * vitesse du doigt, de 0 à 1) et [Geste.MONTEE] (la durée du
     * retournement, en millisecondes) ; ailleurs il est ignoré.
     *
     * Public pour les tests, qui écoutent sans haut-parleur.
     */
    fun son(geste: Geste, parametre: Float = 0f): ShortArray? = when (geste) {
        Geste.FILM_DECHIRE -> Carillon.dechirure(parametre)
        Geste.FROISSEMENT -> Carillon.froissement(parametre)
        Geste.PRESSION -> Carillon.coupSourd()
        Geste.RABAT -> Carillon.rabat()
        Geste.ECLATS -> Carillon.eclats()
        Geste.MONTEE -> Carillon.montee(parametre.toInt())
        Geste.RETOURNEMENT -> Carillon.retournement()
        Geste.FEUILLETAGE -> Carillon.souffle()
        Geste.EVENTAIL -> Carillon.eventail()
        Geste.REVISION_SU -> Carillon.reussite()
        Geste.FIN_SESSION -> Carillon.finSession()
        Geste.PORTE -> Carillon.porte()
        Geste.SERIE -> Carillon.serie()
        Geste.LETTRE -> Carillon.tic()
        Geste.MOT_TROUVE -> Carillon.motTrouve(parametre.toInt())
        Geste.PALIER -> Carillon.palier()
        Geste.GRAND_MOMENT -> Carillon.grandMoment()
        Geste.ETOILE -> Carillon.etoile(parametre.toInt())
        Geste.INDICE -> Carillon.indice()
        Geste.LETTRE_JUSTE -> Carillon.noteJuste(parametre.toInt())
        // Les deux gestes muets : voir leur déclaration.
        Geste.DECHIRURE, Geste.ESSAI_RATE, Geste.REVISION_MANQUE, Geste.GRILLE_FINIE -> null
    }

    /**
     * Joue [geste] sur [vue] : le son et la vibration ensemble, chacun sous son
     * propre réglage. Ne bloque pas ; la synthèse se fait sur un autre fil.
     *
     * [delai] décale les deux, pour un geste qui en suit un autre (les éclats
     * après le rabat). La vue doit être attachée au moment où le délai
     * s'écoule, sinon rien ne part : une pochette fermée entre-temps ne doit
     * pas vibrer dans le vide.
     */
    fun jouer(vue: View, geste: Geste, parametre: Float = 0f, delai: Long = 0L) {
        if (delai > 0L) {
            vue.postDelayed({ if (vue.isAttachedToWindow) jouer(vue, geste, parametre) }, delai)
            return
        }
        if (geste.cran >= Geste.PALIER.cran && rafale(SystemClock.uptimeMillis())) return
        journal?.add(geste)
        if (geste.vibration > 0f && vue.isAttachedToWindow) {
            KeyFeedback.onRevelation(vue, geste.vibration)
        }
        if (geste.muet) return
        val ctx = vue.context ?: return
        if (!KeyboardPreferences.sonsCartes(ctx)) return
        Carillon.jouerEchantillons(ctx) { son(geste, parametre) ?: ShortArray(0) }
    }

    /** Le plus haut des deux crans : ce qu'un seul geste du joueur fait entendre. */
    fun plusFort(a: Geste, b: Geste): Geste = if (b.cran > a.cran) b else a

    /** L'écart sous lequel un second palier ou grand moment se tait. */
    const val ECART_RAFALE = 500L

    private var dernierFort = Long.MIN_VALUE / 2

    /**
     * Un palier ou un grand moment qui suit l'autre de moins de
     * [ECART_RAFALE] se tait : à Wuertsich, des mots trouvés très vite ne
     * doivent pas faire une sirène. Rend `true` s'il faut se taire, et retient
     * [maintenant] sinon.
     */
    internal fun rafale(maintenant: Long): Boolean {
        if (maintenant - dernierFort < ECART_RAFALE) return true
        dernierFort = maintenant
        return false
    }

    /**
     * Pour les tests : quand il n'est pas nul, chaque geste joué s'y inscrit,
     * qu'il ait un son et une vibration ou non. Les tests vérifient ainsi
     * qu'une réponse ne joue que son cran le plus haut, et qu'une erreur ne
     * joue rien qui s'entende ou se sente.
     */
    internal var journal: MutableList<Geste>? = null

    /** Pour les tests : oublie le dernier palier joué. */
    internal fun oublierRafale() { dernierFort = Long.MIN_VALUE / 2 }
}
