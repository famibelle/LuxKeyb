package com.example.kreyolkeyboard.recompense

import com.example.kreyolkeyboard.crossword.Fanfare
import kotlin.random.Random

/**
 * Le bonus surprise mérité : la première mécanique de récompense de
 * `GAMIFICATION-CARNET.md` §10.
 *
 * Après **chaque bonne réponse**, et seulement là, un tirage sur
 * [TIRAGES] cases peut donner un lot. Jamais après une erreur, jamais en
 * attendant, jamais sur un appui à vide. Les chances sont fixes et
 * affichées sur l'écran du jeu, en une ligne (`bonus_chances`) :
 *
 * - [Lot.BRILLANT], 1 sur 20 : la carte du mot trouvé prend la finition
 *   brillante ;
 * - [Lot.CARTE], 1 sur 20 : une carte en plus, l'un des autres mots
 *   proposés, comme celle du combo ;
 * - [Lot.DOUBLE], 1 sur 10 : la réponse compte double.
 *
 * Soit un bonus sur cinq bonnes réponses. **La rareté ne se tire pas** : elle
 * reste la fréquence du mot. Le hasard ne décide que du lot.
 *
 * Un brillant qui tombe sur une carte qui brille déjà, ou une carte en plus
 * sans mot à donner, se reporte sur [Lot.DOUBLE] : un lot gagné n'est
 * jamais perdu, et les chances affichées restent vraies au sens où le joueur
 * les lit (au moins aussi bien).
 */
object BonusSurprise {

    const val TIRAGES = 20

    /**
     * La pastille « Bonus surprise ! » : brun de baraque de foire et lettres
     * dorées, pour qu'on ne la confonde pas avec un cri, qui est sur blanc.
     */
    val STYLE = Fanfare.Style(
        titre = 0xFFFFD54F.toInt(),
        sousTitre = 0xFFFFFFFF.toInt(),
        fond = 0xFF4E342E.toInt(),
        bord = 0xFFFFD54F.toInt(),
        italique = false
    )

    enum class Lot(val cases: Int) {
        BRILLANT(1),
        CARTE(1),
        DOUBLE(2);

        /** « 1 sur 20 », « 1 sur 10 » : la chance telle qu'on l'affiche. */
        val surN: Int get() = TIRAGES / cases
    }

    /** Les cases gagnantes sur [TIRAGES] : 4, soit 1 sur 5. */
    val gagnantes: Int get() = Lot.values().sumOf { it.cases }

    /** Le lot d'une case de 0 à [TIRAGES] - 1, ou `null` : rien cette fois. */
    fun lot(case: Int): Lot? {
        var borne = 0
        for (l in Lot.values()) {
            borne += l.cases
            if (case < borne) return l
        }
        return null
    }

    /** Le tirage d'une bonne réponse. */
    fun tirer(hasard: Random = Random.Default): Lot? = lot(hasard.nextInt(TIRAGES))

    /**
     * Le tirage d'un jeu qui n'a pas de carte en plus à donner (Zuelwuert :
     * offrir un nombre qu'on n'a pas écrit n'apprendrait rien) : la case de
     * la carte y compte double, et les chances affichées le disent.
     */
    fun tirerSansCarte(hasard: Random = Random.Default): Lot? =
        tirer(hasard)?.let { if (it == Lot.CARTE) Lot.DOUBLE else it }

    /**
     * Le tirage d'un jeu sans points ni carte en plus (Wuertriet, un mot par
     * partie) : toutes les cases gagnantes y donnent le brillant, soit
     * [gagnantes] sur [TIRAGES].
     */
    fun tirerBrillantSeul(hasard: Random = Random.Default): Boolean = tirer(hasard) != null

    /**
     * Le tirage d'un jeu où seul le brillant a un sens à chaque mot
     * (Kräizwuert : ni points ni carte en plus) : 1 chance sur 20.
     */
    fun tirerBrillant(hasard: Random = Random.Default): Boolean = tirer(hasard) == Lot.BRILLANT

    /** Les cases des points doublés quand il n'y a pas de carte en plus : 3 sur [TIRAGES]. */
    val casesDoubleSansCarte: Int get() = Lot.DOUBLE.cases + Lot.CARTE.cases
}
