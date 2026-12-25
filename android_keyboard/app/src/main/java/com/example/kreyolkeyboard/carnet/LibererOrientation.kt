package com.example.kreyolkeyboard.carnet

import android.content.pm.ActivityInfo
import android.view.View

/**
 * Le contraire de [FigerOrientation.tantQue] : l'écran **a le droit** de
 * tourner tant que cette vue est là.
 *
 * Sur téléphone, l'application se tient en portrait (décision du
 * propriétaire, 2026-10-13) parce qu'à l'italienne l'en-tête, les onglets et
 * le bandeau d'un jeu ne laissaient plus de place à une carte. Le magazine
 * est le cas inverse : on tourne son téléphone pour voir une double page,
 * comme on tourne un journal. Le lecteur lève donc le verrou le temps qu'il
 * est ouvert, et le rend en se refermant.
 *
 * Il compte dans le même registre que les cartes tenues, si bien que
 * [FigerOrientation.differer] est vrai pendant ce temps : l'activité ne se
 * recrée pas sous le lecteur, qui se remet lui-même à la nouvelle taille.
 */
internal object LibererOrientation {

    fun tantQue(vue: View) = FigerOrientation.pendant(vue, ActivityInfo.SCREEN_ORIENTATION_USER)
}
