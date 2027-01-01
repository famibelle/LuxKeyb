package com.example.kreyolkeyboard.carnet

import android.content.Context
import com.example.kreyolkeyboard.TranslationDictionary
import java.text.Normalizer

/**
 * L'enregistrement qui dit exactement le mot d'une carte, pour l'entendre en
 * révision ([VueWidderhuelen]).
 *
 * Le LOD enregistre le mot vedette de chaque article, pas ses formes : la
 * carte « Hënn » mène à l'article HOND1, dont le son dit « Hond ». À l'écoute
 * seule, ce serait demander un autre mot que celui de la carte. Ces cartes-là
 * gardent donc leur question écrite.
 */
object SonDuMot {

    private val ACCENTS = Regex("\\p{M}+")
    private val HORS_LETTRES = Regex("[^A-Z]")

    private fun lettres(s: String) =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(ACCENTS, "").uppercase()
            .replace(HORS_LETTRES, "")

    /**
     * Vrai si l'article [idLod] a [forme] pour mot vedette. L'identifiant est
     * le mot en capitales sans accent, suivi d'un numéro : « dräi », DRAI1.
     */
    fun estLeMot(forme: String, idLod: String): Boolean =
        lettres(forme).let { it.isNotEmpty() && it == lettres(idLod) }

    /** L'article dont le son dit [forme], ou `null`. Lit un actif : hors du fil principal. */
    fun article(ctx: Context, forme: String): String? =
        TranslationDictionary.articleLod(ctx, forme)?.takeIf { estLeMot(forme, it) }
}
