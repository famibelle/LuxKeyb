package com.example.kreyolkeyboard

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import com.example.kreyolkeyboard.carnet.BilanPartie
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.zuelen.Compteur
import com.example.kreyolkeyboard.zuelen.CompteurView
import com.example.kreyolkeyboard.zuelen.ZuelenQuestion
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File
import java.time.Duration

/**
 * Le bilan de fin de partie commun, rendu par le vrai code : celui d'une
 * manche de Zuelwuert jouée jusqu'au bout, et celui de Wuertmix avec trois
 * mots du dictionnaire. Ne tourne qu'avec `-Pplanche=<dossier> -PplancheCarnet`.
 *
 * Robolectric déroule une animation d'un seul bond : l'instant où le compteur
 * roule et où les mots tombent est posé à la main.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CaptureBilanTest {

    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private fun actif() = dossier != null && System.getProperty("planche.carnet") != null

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    /** La fenêtre du dialogue, posée sur un fond assombri de téléphone. */
    private fun capturer(dialogue: AlertDialog, nom: String) {
        val v = dialogue.window!!.decorView
        val d = v.resources.displayMetrics.density
        val largeur = (328 * d).toInt()
        v.measure(
            View.MeasureSpec.makeMeasureSpec(largeur, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec((700 * d).toInt(), View.MeasureSpec.AT_MOST)
        )
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        val marge = (16 * d).toInt()
        val b = Bitmap.createBitmap(largeur + 2 * marge, v.measuredHeight + 2 * marge, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        c.drawColor(Color.parseColor("#757575"))
        c.translate(marge.toFloat(), marge.toFloat())
        v.draw(c)
        File(dossier, "bilan").mkdirs()
        File(dossier, "bilan/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun trouver(v: View, garder: (View) -> Boolean): List<View> =
        if (v is ViewGroup) (0 until v.childCount).flatMap { trouver(v.getChildAt(it), garder) } + listOfNotNull(v.takeIf(garder))
        else listOfNotNull(v.takeIf(garder))

    /** Le compteur à [temps] ms, et les mots tels qu'ils sont à cet instant. */
    private fun figer(dialogue: AlertDialog, score: Int, temps: Long) {
        val decor = dialogue.window!!.decorView
        val d = decor.resources.displayMetrics.density
        trouver(decor) { it is CompteurView }.forEach { c ->
            CompteurView::class.java.getDeclaredField("temps").apply { isAccessible = true }
                .setFloat(c, temps.toFloat())
            c.invalidate()
        }
        val lignes = trouver(decor) { it.contentDescription != null && it is android.widget.LinearLayout }
        lignes.forEachIndexed { rang, ligne ->
            val depart = BilanPartie.departDuMot(score, rang)
            val f = ((temps - depart).toFloat() / BilanPartie.CHUTE).coerceIn(0f, 1f)
            ligne.animate().cancel()
            ligne.alpha = f
            ligne.translationY = -24 * d * (1f - f)
        }
    }

    @Test
    fun bilans() {
        assumeTrue(actif())
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()

        // Une manche de Zuelwuert jouée jusqu'au bout, une faute comprise.
        val fragment = SettingsActivity.ZuelenFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "zuelwuert").commitNow()
        avancer(1_500)
        val classe = SettingsActivity.ZuelenFragment::class.java
        fun methode(nom: String, vararg types: Class<*>) =
            classe.getDeclaredMethod(nom, *types).apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        fun manche() = methode("getRound").invoke(fragment) as List<ZuelenQuestion>
        fun index() = methode("getQuestionIndex").invoke(fragment) as Int
        val repondre = methode("onOptionChosen", Int::class.javaPrimitiveType!!)
        val suivante = methode("goToNextQuestion")
        while (true) {
            val q = manche()[index()]
            val juste = q.options.indexOfFirst { it.juste }
            repondre.invoke(fragment, if (index() == 2) (juste + 1) % q.options.size else juste)
            avancer(2_500)
            if (index() + 1 >= manche().size) break
            suivante.invoke(fragment)
            avancer(1_500)
        }
        methode("montrerLeBilan").invoke(fragment)
        val zuelen = ShadowDialog.getLatestDialog() as AlertDialog
        val score = manche().size - 1
        figer(zuelen, score, Compteur.arret(0) - 250)
        capturer(zuelen, "1_zuelwuert_roule.png")
        figer(zuelen, score, Compteur.duree(score) + 2 * BilanPartie.PAS + 160)
        capturer(zuelen, "2_zuelwuert_tombent.png")
        avancer(5_000)
        figer(zuelen, score, 60_000)
        capturer(zuelen, "3_zuelwuert_fini.png")
        zuelen.dismiss()

        // Wuertmix : des mots du dictionnaire, avec leur traduction.
        val mots = listOf("Kaffi", "Stär", "Bréif").map { BilanPartie.Mot(it, TranslationDictionary.traduire(activite, it)) }
        val wuertmix = BilanPartie.montrer(
            activite, activite.getString(R.string.sa_partie_terminee),
            activite.getString(R.string.sa_score_final_mots_reussis, 240, 3, 5),
            3, 5, mots
        ) {}
        avancer(5_000)
        figer(wuertmix, 3, 60_000)
        capturer(wuertmix, "4_wuertmix_fini.png")
        assertTrue(File(dossier, "bilan").listFiles()!!.size == 4)
    }
}
