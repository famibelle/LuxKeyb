package com.example.kreyolkeyboard

import android.content.Context
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/**
 * Le premier jour d'un mot neuf, l'accueil montre sa pochette scellée.
 *
 * L'accueil se dessine avant que le tirage soit lu, en arrière-plan : il
 * voyait encore la pochette d'hier, ouverte, et montrait le nouveau mot en
 * clair (corrigé en 72.0.1). La surprise était gâchée une fois sur deux : le
 * lendemain de chaque ouverture.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class PochetteMotDuJourTest {

    private fun textes(v: View): List<String> = when (v) {
        is TextView -> listOf(v.text.toString())
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    @Test
    fun unMotNeufArriveDansSaPochette() {
        val ctx = RuntimeEnvironment.getApplication()
        // Hier : un mot tiré, et sa pochette déjà déchirée.
        ctx.getSharedPreferences("lux_mot_du_jour", Context.MODE_PRIVATE).edit()
            .putString("date", "2020-01-01")
            .putString("mot", "Haus")
            .putBoolean("ouverte", true)
            .commit()

        // Un clavier déjà installé et choisi : l'accueil montre « Aujourd'hui ».
        ctx.getSharedPreferences("lux_onboarding_prefs", Context.MODE_PRIVATE).edit()
            .putBoolean("onboarding_completed", true).commit()
        val info = android.view.inputmethod.InputMethodInfo(
            ctx.packageName, "com.example.kreyolkeyboard.KreyolInputMethodServiceRefactored", "LuxKeyb", null
        )
        val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
        shadowOf(imm).setEnabledInputMethodInfoList(listOf(info))
        android.provider.Settings.Secure.putString(ctx.contentResolver,
            android.provider.Settings.Secure.DEFAULT_INPUT_METHOD, "${ctx.packageName}/.KreyolInputMethodServiceRefactored")

        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val attendu = activite.getString(R.string.sa_un_mot_vous_attend)
        val decor = activite.window.decorView
        val looper = shadowOf(Looper.getMainLooper())
        // Le tirage se lit sur un fil à part, puis revient sur le fil principal.
        val fin = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < fin && attendu !in textes(decor)) {
            Thread.sleep(50)
            looper.idle()
        }
        val lusAccueil = textes(decor)
        // Puis la page des chiffres, qui montrait le mot en clair. Elle
        // s'ouvre depuis le bouton posé sur la carte de « Mäi Lëtzebuergesch », dont le
        // voyage occupe désormais toute la page (76.1.0).
        SettingsActivity::class.java.getDeclaredMethod("allerAOnglet", Int::class.javaPrimitiveType)
            .apply { isAccessible = true }.invoke(activite, 3)
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, SettingsActivity.ChiffresFragment(), "chiffres").commitNow()
        repeat(40) { Thread.sleep(50); looper.idle() }
        val lusStats = textes(decor)
        System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { dossier ->
            // Le bloc du mot du jour est plus bas : on y fait défiler l'onglet.
            fun vues(v: View): List<View> = listOf(v) + ((v as? ViewGroup)?.let { g -> (0 until g.childCount).flatMap { vues(g.getChildAt(it)) } } ?: emptyList())
            val repere = vues(decor).filterIsInstance<TextView>()
                .first { it.text.toString() == activite.getString(R.string.mai_vos_mots) }
            var parent = repere.parent
            var y = repere.top
            while (parent != null && parent !is android.widget.ScrollView && parent !is androidx.core.widget.NestedScrollView) {
                y += (parent as View).top
                parent = parent.parent
            }
            (parent as? View)?.scrollTo(0, (y - 900).coerceAtLeast(0))
            looper.idle()
            val v = decor
            val b = android.graphics.Bitmap.createBitmap(v.width, v.height, android.graphics.Bitmap.Config.ARGB_8888)
            v.draw(android.graphics.Canvas(b))
            java.io.File(dossier, "motdujour/stats_scelle.png").apply { parentFile!!.mkdirs() }
                .outputStream().use { b.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
        // Le repère de l'onglet construit : « Mots les plus utilisés » a
        // rejoint les listes derrière leur chevron en 74.6.0 ; « Vos mots »
        // est le titre qui les annonce.
        assertTrue("l'onglet de progression est construit : $lusStats",
            activite.getString(R.string.mai_vos_mots) in lusStats)
        val lus = lusAccueil + lusStats
        assertTrue("la pochette du mot neuf est scellée : $lus", attendu in lus)
        assertFalse("le mot neuf ne se montre pas avant d'être ouvert",
            activite.getString(R.string.sa_voir_dans_le_wierderbuch) in lus)
        // Nulle part en clair, ni sur l'accueil ni dans « Mäi Lëtzebuergesch ».
        val tire = ctx.getSharedPreferences("lux_mot_du_jour", Context.MODE_PRIVATE).getString("mot", null)!!
        assertFalse("« $tire » est tiré, sa pochette est scellée", tire == "Haus")
        assertFalse("« $tire » ne s'écrit nulle part avant l'ouverture : $lus",
            lus.any { it.equals(tire, ignoreCase = true) })
    }
}
