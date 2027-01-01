package com.example.kreyolkeyboard.carnet

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.example.kreyolkeyboard.R
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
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
 * La révision à l'écoute : le mot s'entend au lieu de se lire, sans jamais
 * dépendre d'une connexion ni faire entendre un autre mot que celui de la
 * carte. Avec `-Pplanche=<dossier>`, photographie les trois états.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RevisionALEcouteTest {

    private val ctx: Context get() = RuntimeEnvironment.getApplication()
    private lateinit var activite: Activity
    private lateinit var hote: FrameLayout
    private val looper get() = shadowOf(Looper.getMainLooper())

    @Before
    fun preparer() {
        Carnet.vider(ctx)
        CacheSons.dossier(ctx).deleteRecursively()
        ctx.getSharedPreferences("revision", Context.MODE_PRIVATE).edit().clear().commit()
        activite = Robolectric.buildActivity(Activity::class.java).setup().get()
        hote = FrameLayout(activite)
        activite.setContentView(hote)
    }

    @After
    fun ranger() = FicheComplete.couperLeSon()

    private fun reseau(present: Boolean) {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        if (!present) shadowOf(cm).setDefaultNetworkActive(false)
        if (!present) shadowOf(cm).setActiveNetworkInfo(null)
    }

    private fun garder(idLod: String) {
        val dir = CacheSons.dossier(ctx).apply { mkdirs() }
        File(dir, CacheSons.nom(FicheComplete.adresseSon(idLod))).writeBytes(ByteArray(100))
    }

    private fun ouvrir(sons: Map<String, String>): VueWidderhuelen {
        Carnet.ajouter(ctx, "Hond", JeuCarte.WUERTPLAZ)
        val paquet = Carnet.cartes(ctx).map { CarteCarnet.contenu(ctx, it) }
        return VueWidderhuelen(hote, paquet, emptyList(), { _, _ -> false }, {}, sons = sons).also {
            it.ouvrir()
            looper.idleFor(Duration.ofMillis(600))
        }
    }

    private fun textes(v: View = hote): List<TextView> = when (v) {
        is TextView -> listOf(v)
        is ViewGroup -> (0 until v.childCount).flatMap { textes(v.getChildAt(it)) }
        else -> emptyList()
    }

    /** Les textes du dos : ceux que le joueur lit avant de retourner la carte. */
    private fun surLeDos(): List<TextView> {
        fun dos(v: View): DosRevision? = when (v) {
            is DosRevision -> v
            is ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { dos(v.getChildAt(it)) }
            else -> null
        }
        return textes(dos(hote)!!)
    }

    private fun interrupteur() = textes().firstOrNull { it.text == "🔊" && surLeDos().none { s -> s === it } }

    private fun photo(nom: String) {
        val dossier = System.getProperty("planche")?.takeIf { it.isNotBlank() } ?: return
        val v = activite.window.decorView
        v.measure(View.MeasureSpec.makeMeasureSpec(v.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(v.height, View.MeasureSpec.EXACTLY))
        v.layout(0, 0, v.measuredWidth, v.measuredHeight)
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "ecoute").mkdirs()
        File(dossier, "ecoute/$nom").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun leSonDitLeMotDeLaCarteEtPasUnAutre() {
        assertTrue(SonDuMot.estLeMot("Hond", "HOND1"))
        assertTrue(SonDuMot.estLeMot("dräi", "DRAI1"))
        assertFalse(SonDuMot.estLeMot("Hënn", "HOND1"))
        assertFalse(SonDuMot.estLeMot("mäi", "MAIGOTT1"))
        assertFalse(SonDuMot.estLeMot("…", "1"))
        assertEquals("HOND1", SonDuMot.article(ctx, "Hond"))
        assertNull(SonDuMot.article(ctx, "motquinexistepas"))
    }

    @Test
    fun parDefautLeMotEstEcrit() {
        garder("HOND1")
        ouvrir(mapOf("Hond" to "HOND1"))
        assertTrue(surLeDos().any { it.text.toString() == "Hond" })
        photo("1_ecrit.png")
    }

    @Test
    fun aLEcouteLeMotNEstPlusEcritEtLeChoixReste() {
        garder("HOND1")
        ouvrir(mapOf("Hond" to "HOND1"))
        interrupteur()!!.performClick()
        looper.idleFor(Duration.ofMillis(600))
        assertFalse(surLeDos().any { it.text.toString() == "Hond" })
        assertTrue(surLeDos().any { it.text == "🔊" })
        photo("2_ecoute.png")
        assertTrue(ctx.getSharedPreferences("revision", Context.MODE_PRIVATE).getBoolean("a_l_ecoute", false))

        textes().first { it.text == ctx.getString(R.string.revision_retourner) }.performClick()
        looper.idleFor(Duration.ofMillis(3_000))
        photo("3_retournee.png")
        assertTrue(textes().any { it.text == ctx.getString(R.string.revision_je_savais) })
    }

    @Test
    fun sansReseauNiSonGardeLeMotResteEcrit() {
        reseau(false)
        ctx.getSharedPreferences("revision", Context.MODE_PRIVATE).edit().putBoolean("a_l_ecoute", true).commit()
        ouvrir(mapOf("Hond" to "HOND1"))
        assertTrue(surLeDos().any { it.text.toString() == "Hond" })
    }

    @Test
    fun siLeSonNeVientPasLeMotSEcrit() {
        garder("HOND1")
        ctx.getSharedPreferences("revision", Context.MODE_PRIVATE).edit().putBoolean("a_l_ecoute", true).commit()
        ouvrir(mapOf("Hond" to "HOND1"))
        val enonce = surLeDos().first { it.text == "🔊" }
        // Le son a quitté le cache entre-temps, et le réseau est parti.
        CacheSons.dossier(ctx).deleteRecursively()
        reseau(false)
        enonce.performClick()
        looper.idleFor(Duration.ofMillis(300))
        assertEquals("Hond", enonce.text.toString())
    }

    @Test
    fun sansAucunSonPasDInterrupteur() {
        ouvrir(emptyMap())
        assertNull(interrupteur())
    }
}
