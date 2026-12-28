package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/**
 * La carte du voyage sans bande au-dessus et sa fiche d'une seule rangée :
 * rien ne se chevauche ni ne se coupe, dans les cinq langues, pour chacune
 * des trente-six étapes, et la page des chiffres garde son entrée.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FicheCompacteTest {

    private lateinit var activite: SettingsActivity
    private lateinit var voyage: CheminFragment

    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    @Suppress("UNCHECKED_CAST")
    private fun <T> champ(nom: String): T =
        CheminFragment::class.java.getDeclaredField(nom).apply { isAccessible = true }.get(voyage) as T

    private fun ouvrir(faits: Int) {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear().apply {
            for (i in 1..faits) putInt("n_$i", 2)
        }.commit()
        activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val onglet = SettingsActivity.StatsFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, onglet, "stats").commitNow()
        avancer(1_000)
        voyage = onglet.childFragmentManager.fragments.filterIsInstance<CheminFragment>().single()
        // La page est la carte : rien d'autre dans l'onglet.
        assertEquals(1, (onglet.requireView() as ViewGroup).childCount)
    }

    private fun choisir(n: Int) {
        CheminFragment::class.java.getDeclaredMethod("choisir", Int::class.java)
            .apply { isAccessible = true }.invoke(voyage, n)
        avancer(200)
    }

    private fun capturer(nom: String) {
        if (System.getProperty("planche.carnet") == null) return
        val d = System.getProperty("planche")?.takeIf { it.isNotBlank() } ?: return
        val v = voyage.requireView()
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(d, "fiche").mkdirs()
        File(d, "fiche/$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun entier(t: TextView, ou: String) {
        val l = t.layout ?: return
        assertEquals("« ${t.text} » coupé, $ou", 0, (0 until l.lineCount).sumOf { l.getEllipsisCount(it) })
    }

    private fun verifier(langue: String) {
        RuntimeEnvironment.setQualifiers("+$langue")
        ouvrir(faits = 36)
        val d = activite.resources.displayMetrics.density
        assertTrue(champ<View>("etiquette").right <= champ<View>("colonneDroite").left)
        entier(champ("tvTitre"), langue)
        val hautes = mutableListOf<Int>()
        for (n in Chemin.NIVEAUX) {
            choisir(n.numero)
            val ou = "$langue, étape ${n.numero}"
            entier(champ("tvNomJeu"), ou)
            entier(champ("tvMeilleur"), ou)
            entier(champ("tvObjectif"), ou)
            assertEquals(ou, 1, champ<TextView>("bouton").lineCount)
            val h = champ<View>("fiche").height / d
            // 84 dp au plus court ; une ligne de plus pour un lieu au nom
            // long dont l'étape a un thème. Elle en prenait 160 avant.
            assertTrue("$ou : fiche de $h dp", h <= 100f)
            if (h > 86f) hautes += n.numero
        }
        println("hautes $langue $hautes")
        // Une de plus depuis la 81.1.0 : l'étape à thème de Wuertmix dit
        // aussi son niveau, et le luxembourgeois est la langue la plus longue.
        assertTrue("$langue : fiches hautes $hautes", hautes.size <= 5)
        choisir(12); capturer("${langue}_12")
        choisir(22); capturer("${langue}_22")
        choisir(26); capturer("${langue}_26")
    }

    @Test fun francais() = verifier("fr")
    @Test fun luxembourgeois() = verifier("lb")
    @Test fun allemand() = verifier("de")
    @Test fun portugais() = verifier("pt")
    @Test fun anglais() = verifier("en")

    @Test
    fun `une etape fermee dit comment l'ouvrir, sans bouton`() {
        ouvrir(faits = 1)
        capturer("fr_2")
        assertTrue(champ<View>("bouton").isShown)
        choisir(5)
        capturer("fr_fermee")
        assertFalse(champ<View>("bouton").isShown)
        entier(champ("tvObjectif"), "étape fermée")
    }

    @Test
    @Config(fontScale = 1.5f)
    fun `en grande police, le titre ne passe pas sous les etoiles`() {
        ouvrir(faits = 15)
        capturer("fr_grande_police")
        assertTrue(champ<View>("etiquette").right <= champ<View>("colonneDroite").left)
        assertTrue(champ<View>("bouton").right <= champ<View>("fiche").width)
    }

    @Test
    fun `le bouton ouvre la page des chiffres`() {
        ouvrir(faits = 1)
        champ<View>("btnChiffres").performClick()
        avancer(500)
        assertNotNull(activite.supportFragmentManager.findFragmentByTag("chiffres"))
    }
}
