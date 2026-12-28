package com.example.kreyolkeyboard.chemin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.PointF
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.ScrollView
import android.widget.TextView
import com.example.kreyolkeyboard.SettingsActivity
import com.example.kreyolkeyboard.VisiteGuidee
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowChoreographer
import java.io.File
import java.time.Duration
import java.util.Calendar

/**
 * La bande « Tout le voyage » : ses cinq gestes, son repos, et ce qu'elle ne
 * doit pas toucher. Captures avec `-Pplanche=<dossier> -PplancheCarnet`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w411dp-h891dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MiniCarteTest {

    private lateinit var fragment: CheminFragment
    private lateinit var racine: View
    private var controleur: org.robolectric.android.controller.ActivityController<SettingsActivity>? = null
    private val ctx: Context get() = RuntimeEnvironment.getApplication()

    @Suppress("UNCHECKED_CAST")
    private fun <T> champ(nom: String, objet: Any = fragment): T =
        objet.javaClass.getDeclaredField(nom).apply { isAccessible = true }.get(objet) as T

    private val mini get() = champ<MiniCarte>("mini")
    private val carte get() = champ<VueChemin>("vue")
    private val defilement get() = champ<ScrollView>("defilement")
    private fun avancer(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun aLHeure(mois: Int, heure: Int) {
        Nuit.maintenant = {
            Calendar.getInstance().apply { set(2027, mois - 1, 15, heure, 0, 0); set(Calendar.MILLISECOND, 0) }
        }
        Saisons.rafraichir()
    }

    /** Ouvre l'écran, [faits] niveaux gagnés, et attend le repos. */
    private fun ouvrir(faits: Int = 15, gain: String? = null) {
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true)
            .putBoolean(VisiteGuidee.VISITE_APPLICATION, true).commit()
        ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).edit().clear().apply {
            for (i in 1..faits) putInt("n_$i", 2)
            if (gain != null) putString("gain", gain)
        }.commit()
        controleur = Robolectric.buildActivity(SettingsActivity::class.java).setup()
        val activite = controleur!!.get()
        fragment = CheminFragment()
        activite.supportFragmentManager.beginTransaction()
            .add(android.R.id.content, fragment, "chemin").commitNow()
        racine = fragment.requireView()
        if (gain == null) avancer(3_000)
    }

    @After
    fun rendreLHeure() {
        controleur?.pause()?.stop()?.destroy()
        controleur = null
        ShadowChoreographer.reset()
        Nuit.maintenant = { Calendar.getInstance() }
        Saisons.rafraichir()
    }

    private fun toucher(action: Int, x: Float, y: Float) {
        val t = SystemClock.uptimeMillis()
        val e = MotionEvent.obtain(t, t, action, x, y, 0)
        racine.dispatchTouchEvent(e)
        e.recycle()
        avancer(20)
    }

    private fun taper(x: Float, y: Float) {
        toucher(MotionEvent.ACTION_DOWN, x, y)
        toucher(MotionEvent.ACTION_UP, x, y)
        avancer(900)
    }

    private val bord get() = racine.width - 14f * racine.resources.displayMetrics.density
    private fun yDuNiveau(n: Int) = mini.y + mini.versBande(carte.centreY(n - 1))
    /** Le niveau au milieu de ce que la fiche laisse voir. */
    private fun ecartAuNiveau(n: Int): Float {
        val libre = champ<View>("fiche").top
        return kotlin.math.abs(defilement.scrollY - defilement.paddingTop + libre / 2f - carte.centreY(n - 1))
    }

    private fun capturer(nom: String) {
        if (System.getProperty("planche.carnet") == null) return
        val d = System.getProperty("planche")?.takeIf { it.isNotBlank() } ?: return
        val b = Bitmap.createBitmap(racine.width, racine.height, Bitmap.Config.ARGB_8888)
        racine.draw(Canvas(b))
        File(d, "mini").mkdirs()
        File(d, "mini/$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `au repos elle est pliee, entre les etoiles et la fiche`() {
        aLHeure(6, 10)
        ouvrir()
        assertTrue(mini.isShown)
        assertEquals(0f, mini.ouverture, 0f)
        assertEquals(15f, mini.fait, 0f)
        assertTrue(mini.top >= champ<View>("colonneDroite").bottom)
        assertTrue(mini.bottom <= champ<View>("fiche").top)
        capturer("jour_repos")
    }

    @Test
    fun `defiler la deplie, puis elle se replie`() {
        aLHeure(6, 10)
        ouvrir()
        defilement.scrollTo(0, 3000)
        avancer(400)
        assertEquals(1f, mini.ouverture, 0f)
        capturer("jour_depliee")
        avancer(2_500)
        assertEquals(0f, mini.ouverture, 0f)
    }

    @Test
    fun `toucher y emmene, toucher le point ramene`() {
        ouvrir()
        val depart = defilement.scrollY
        taper(bord, yDuNiveau(30))
        assertTrue(ecartAuNiveau(30) < 8f)
        taper(bord, yDuNiveau(16))
        assertEquals(depart, defilement.scrollY)
    }

    @Test
    fun `glisser parcourt le pays et nomme la region`() {
        ouvrir()
        val nom = champ<TextView>("tvRegion")
        toucher(MotionEvent.ACTION_DOWN, bord, yDuNiveau(33))
        toucher(MotionEvent.ACTION_MOVE, bord, yDuNiveau(21))
        assertEquals("Musel", nom.text.toString())
        assertTrue(nom.isShown)
        assertTrue(ecartAuNiveau(21) < 8f)
        capturer("glisser")
        for (monde in Chemin.Monde.values()) for (rang in listOf(1, Chemin.PAR_MONDE)) {
            toucher(MotionEvent.ACTION_MOVE, bord, yDuNiveau(monde.ordinal * Chemin.PAR_MONDE + rang))
            assertEquals(monde.nom, nom.text.toString())
        }
        toucher(MotionEvent.ACTION_UP, bord, yDuNiveau(36))
        assertFalse(nom.isShown)
    }

    @Test
    fun `gagner une etape fait avancer le rouge`() {
        // Sans cela, le banc de rendu joue toute l'animation en une image.
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        ouvrir(faits = 16, gain = "16:0:2")
        repeat(30) { avancer(16) }
        assertTrue("${mini.fait}", mini.fait > 15f && mini.fait < 16f)
        repeat(90) { avancer(16) }
        assertEquals(16f, mini.fait, 0f)
    }

    @Test
    fun `animations coupees, tout est immediat`() {
        android.provider.Settings.Global.putFloat(
            ctx.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 0f
        )
        ouvrir()
        toucher(MotionEvent.ACTION_DOWN, bord, yDuNiveau(30))
        assertEquals(1f, mini.ouverture, 0f)
        toucher(MotionEvent.ACTION_UP, bord, yDuNiveau(30))
        assertTrue(ecartAuNiveau(30) < 8f)
    }

    /** Au repos, rien de ce qui se touche sur la carte ne passe sous la bande. */
    @Test
    fun `au repos elle laisse la carte se toucher`() {
        ouvrir()
        val vie = champ<VieDuChemin>("vie")
        racine.draw(Canvas(Bitmap.createBitmap(racine.width, racine.height, Bitmap.Config.ARGB_8888)))
        val posees = HashMap(champ<HashMap<String, PointF>>("posees", vie))
        assertEquals(Trouvailles.CACHETTES.size, posees.size)
        for ((id, p) in posees) {
            var ramassee: String? = null
            vie.surTrouvaille = { ramassee = it.id }
            defilement.scrollTo(0, (p.y + defilement.paddingTop - racine.height * 0.4f).toInt())
            avancer(3_000)
            taper(p.x, p.y + defilement.paddingTop - defilement.scrollY)
            assertEquals(id, ramassee)
        }
    }

    @Test
    fun `elle ne change pas la progression`() {
        ouvrir()
        val avant = ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).all.toString()
        taper(bord, yDuNiveau(36)); taper(bord, yDuNiveau(1)); taper(bord, yDuNiveau(16))
        assertEquals(avant, ctx.getSharedPreferences("chemin", Context.MODE_PRIVATE).all.toString())
    }

    @Test
    fun `TalkBack la lit et change de region`() {
        ouvrir()
        assertEquals("Tout le voyage. Étape 16 · Éislek", mini.contentDescription.toString())
        assertTrue(mini.createAccessibilityNodeInfo().actionList.any { it.label == "Revenir à l'étape en cours" })
        assertTrue(mini.performAccessibilityAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD, null))
        avancer(50)
        assertTrue(mini.contentDescription.toString().contains("Musel"))
        assertTrue(mini.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null))
        avancer(900)
        assertTrue(mini.contentDescription.toString().contains("Éislek"))
    }

    @Test
    fun nuit() {
        aLHeure(6, 1)
        ouvrir()
        capturer("nuit_repos")
        defilement.scrollTo(0, 3000); avancer(400)
        capturer("nuit_depliee")
    }

    @Test
    fun hiver() {
        aLHeure(1, 11)
        ouvrir()
        defilement.scrollTo(0, 3000); avancer(400)
        capturer("hiver_depliee")
    }

    @Test
    @Config(qualifiers = "fr-w800dp-h1280dp-mdpi")
    fun tablette() {
        ouvrir()
        assertTrue(mini.isShown)
        defilement.scrollTo(0, 1500); avancer(400)
        capturer("tablette")
    }

    @Test
    @Config(qualifiers = "fr-w640dp-h320dp-land-xhdpi")
    fun `telephone couche, pas de bande`() {
        ouvrir()
        assertFalse(mini.isShown)
    }
}
