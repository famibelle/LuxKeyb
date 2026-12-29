package com.example.kreyolkeyboard

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.text.Spanned
import android.text.style.ClickableSpan
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.example.kreyolkeyboard.carnet.Carnet
import com.example.kreyolkeyboard.cloze.ClozeDifficulty
import com.example.kreyolkeyboard.cloze.ClozeQuestion
import com.example.kreyolkeyboard.table.PauseTraduction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
 * La pause de Wuertlück (78.0.0) : la phrase entière et sa traduction après
 * la bonne réponse, le décompte, le temps qu'on arrête en touchant un mot, et
 * la pile des phrases lues.
 *
 * Avec `-Pplanche=<dossier> -PplancheCarnet`, il garde les images.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "fr-w360dp-h800dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PauseTraductionTest {

    private val classe = SettingsActivity.ClozeFragment::class.java
    private val looper = shadowOf(Looper.getMainLooper())
    private val dossier: File? = System.getProperty("planche")?.takeIf { it.isNotBlank() }?.let { File(it) }

    private class Rien : kotlin.random.Random() {
        override fun nextBits(bitCount: Int) = 0
        override fun nextInt(until: Int): Int = until - 1
    }

    private val mammendag = ClozeQuestion(
        "Zu Lëtzebuerg gëtt de ___ traditionell den zweete Sonndeg am Juni gefeiert.", "Mammendag",
        listOf("Abrëll", "Infirmier", "Mammendag", "Hamburger"), ClozeDifficulty.FACILE, "LOD",
        mapOf(
            "fr" to "Au Luxembourg, on célèbre la fête des Mères le deuxième dimanche de juin.",
            "de" to "In Luxemburg wird Muttertag traditionell am zweiten Sonntag im Juni gefeiert.",
            "en" to "Mother’s Day is traditionally celebrated on the second Sunday in June in Luxembourg."
        )
    )
    private val relaxen = ClozeQuestion(
        "An der Vakanz kann een esou richteg ___.", "relaxen",
        listOf("apaken", "zeréckginn", "relaxen", "tanken"), ClozeDifficulty.FACILE, "LOD",
        mapOf("fr" to "En vacances, on peut vraiment se détendre.")
    )

    private fun <T> champ(f: SettingsActivity.ClozeFragment, nom: String): T {
        @Suppress("UNCHECKED_CAST")
        return classe.getDeclaredField(nom).apply { isAccessible = true }.get(f) as T
    }

    private fun memoire(f: SettingsActivity.ClozeFragment) =
        classe.getDeclaredMethod("getMemoire").apply { isAccessible = true }.invoke(f) as SettingsActivity.ClozeFragment.Partie

    /** Une manche des deux phrases données, dans la langue [langue]. */
    private fun ouvrir(vararg manche: ClozeQuestion): SettingsActivity.ClozeFragment {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.getSharedPreferences(VisiteGuidee.PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(VisiteGuidee.VISITE_CARNET, true).commit()
        Carnet.vider(ctx)
        KeyboardPreferences.setSonsCartes(ctx, false)
        val activite = Robolectric.buildActivity(SettingsActivity::class.java).setup().get()
        val f = SettingsActivity.ClozeFragment()
        f.hasard = Rien()
        activite.supportFragmentManager.beginTransaction().add(android.R.id.content, f, "wuertlueck").commitNow()
        looper.idleFor(Duration.ofMillis(1_500))
        memoire(f).round = manche.toList()
        classe.getDeclaredMethod("renderQuestion").apply { isAccessible = true }.invoke(f)
        looper.idleFor(Duration.ofMillis(100))
        return f
    }

    private fun repondre(f: SettingsActivity.ClozeFragment) {
        val m = memoire(f)
        val q = m.round[m.questionIndex]
        classe.getDeclaredMethod("onOptionChosen", Int::class.javaPrimitiveType).apply { isAccessible = true }
            .invoke(f, q.options.indexOf(q.answer))
        looper.idleFor(Duration.ofMillis(900))
    }

    private fun capturer(f: SettingsActivity.ClozeFragment, nom: String) {
        if (dossier == null || System.getProperty("planche.carnet") == null) return
        val v = f.requireActivity().window.decorView
        val b = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        v.draw(Canvas(b))
        File(dossier, "pause").mkdirs()
        File(dossier, "pause/$nom.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun laDureeSuitLaLongueurEntreSeptEtQuinzeSecondes() {
        assertEquals(PauseTraduction.DUREE_MIN, PauseTraduction.duree("Moien alleguer", "Bonjour à tous"))
        val moyenne = PauseTraduction.duree(mammendag.completed, mammendag.traductions["fr"])
        assertTrue("$moyenne", moyenne in 11_000L..12_500L)
        val longue = "mot ".repeat(40)
        assertEquals(PauseTraduction.DUREE_MAX, PauseTraduction.duree(longue, longue))
        assertEquals(moyenne + PauseTraduction.POUR_UNE_ANNONCE, PauseTraduction.duree(mammendag.completed, mammendag.traductions["fr"], true))
    }

    @Test
    fun seulsLesMotsSursSeTouchent() {
        val gloses = mapOf("Sonndeg" to "dimanche", "Juni" to "juin", "gëtt" to "donner, offrir", "de" to "tu, agence de voyage", "Mammendag" to "fête des Mères")
        val debut = mammendag.before.length
        val mots = PauseTraduction.motsTouchables(
            mammendag.completed, debut until debut + "Mammendag".length, mammendag.traductions.getValue("fr")
        ) { gloses[it] }
        assertEquals(listOf("Sonndeg", "Juni"), mots.map { it.texte })
        mots.forEach { assertEquals(it.texte, mammendag.completed.substring(it.place.first, it.place.last + 1)) }
    }

    @Test
    fun laLangueDeLaTraductionRetombeSurLeFrancais() {
        assertEquals("de", mammendag.langueDeTraduction("de"))
        assertEquals("fr", mammendag.langueDeTraduction("pt"))
        assertNull(mammendag.copy(traductions = emptyMap()).langueDeTraduction("fr"))
    }

    @Test
    fun laPauseMontreLaPhrasePuisPasseSeule() {
        val f = ouvrir(mammendag, relaxen)
        capturer(f, "0_question")
        repondre(f)
        val texte = champ<TextView>(f, "tvTraduction")
        assertTrue(texte.isShown)
        assertEquals(mammendag.traductions["fr"], texte.text.toString())
        assertEquals("les tuiles laissent la place", View.GONE, champ<View>(f, "grilleTuiles").visibility)
        assertTrue(champ<TextView>(f, "tvPile").text.startsWith("1 phrase lue"))
        capturer(f, "1_pause")
        // L'ancienne avance était d'une seconde et demie : la phrase est toujours là.
        looper.idleFor(Duration.ofMillis(6_000))
        assertEquals(0, memoire(f).questionIndex)
        assertTrue(champ<TextView>(f, "tvDecompte").text.toString().contains(Regex("[4-7]")))
        looper.idleFor(Duration.ofMillis(7_000))
        assertEquals("sans rien faire, la suite vient seule", 1, memoire(f).questionIndex)
        assertEquals(View.GONE, champ<View>(f, "panneauTraduction").visibility)
        assertEquals(View.VISIBLE, champ<View>(f, "grilleTuiles").visibility)
        assertEquals(1f, champ<View>(f, "carteDePhrase").scaleX, 0.01f)
        assertEquals(0f, champ<View>(f, "carteDePhrase").translationY, 0.5f)
        capturer(f, "2_question_suivante")
        repondre(f)
        capturer(f, "3_derniere")
    }

    /** Le trou déborde de sa ligne : sur la première ou la dernière, la vue le rognait. */
    @Test
    fun leTrouNEstJamaisRogne() {
        val schockela = ClozeQuestion(
            "Dee Klenge kënnt ëmmer bei mech schmieren, fir e Stéck ___ ze kréien.", "Schockela",
            listOf("Kamillentéi", "Schockela", "Buedem", "Aarbechter"), ClozeDifficulty.FACILE, "LOD"
        )
        val enTete = schockela.copy(sentence = "___ ass gutt.")
        for (question in listOf(schockela, enTete)) {
            val f = ouvrir(question)
            val tv = champ<TextView>(f, "tvSentence")
            val ligne = tv.layout.getLineForOffset(question.before.length)
            if (question === schockela) assertEquals("le trou est en dernière ligne", tv.lineCount - 1, ligne)
            val boite = com.example.kreyolkeyboard.table.Trou.boite(tv, question.before.length)!!
            val haut = IntArray(2).also { tv.getLocationInWindow(it) }[1]
            assertTrue("rogné en haut", boite.top >= haut)
            assertTrue("rogné en bas : ${boite.bottom} > ${haut + tv.height}", boite.bottom <= haut + tv.height)
            capturer(f, "trou_${question.before.length}")
        }
    }

    @Test
    fun toucherUnMotArreteLeTempsEtLeBoutonFaitAvancer() {
        val f = ouvrir(mammendag, relaxen)
        repondre(f)
        val phrase = champ<TextView>(f, "tvSentence")
        val spans = (phrase.text as Spanned).getSpans(0, phrase.text.length, ClickableSpan::class.java)
        assertTrue("au moins « Sonndeg » et « Juni »", spans.size >= 2)
        val s = phrase.text as Spanned
        val sonndeg = spans.first { s.subSequence(s.getSpanStart(it), s.getSpanEnd(it)).toString() == "Sonndeg" }
        sonndeg.onClick(phrase)
        assertEquals("Sonndeg · dimanche", champ<TextView>(f, "tvGlose").text.toString())
        capturer(f, "4_mot_touche")
        looper.idleFor(Duration.ofSeconds(60))
        assertEquals("le temps est arrêté", 0, memoire(f).questionIndex)
        champ<Button>(f, "btnNext").performClick()
        looper.idleFor(Duration.ofMillis(1_500))
        assertEquals(1, memoire(f).questionIndex)
        assertFalse(memoire(f).tempsArrete)
    }

    @Test
    fun derriereUneAutreApplicationLaPhraseAttend() {
        val f = ouvrir(mammendag, relaxen)
        repondre(f)
        f.onPause()
        looper.idleFor(Duration.ofSeconds(60))
        assertEquals(0, memoire(f).questionIndex)
        f.onResume()
        looper.idleFor(Duration.ofSeconds(14))
        assertEquals(1, memoire(f).questionIndex)
    }

    @Test
    @Config(qualifiers = "pt-w360dp-h800dp-xhdpi")
    fun enPortugaisLaPhraseSeMontreEnFrancais() {
        val f = ouvrir(mammendag, relaxen)
        repondre(f)
        assertEquals(mammendag.traductions["fr"], champ<TextView>(f, "tvTraduction").text.toString())
        assertEquals("Em francês", champ<TextView>(f, "tvLangueTraduction").text.toString())
        assertEquals(View.GONE, champ<View>(f, "tvAideMots").visibility)
    }

    @Test
    @Config(qualifiers = "de-w320dp-h568dp-xhdpi")
    fun surUnPetitEcranLaPhraseResteVisible() {
        val f = ouvrir(mammendag, relaxen)
        repondre(f)
        capturer(f, "5_petit_ecran_de")
        val vue = f.requireView()
        // Un défilement animé n'avance que lorsque la vue se dessine.
        val decor = f.requireActivity().window.decorView
        decor.draw(Canvas(Bitmap.createBitmap(decor.width, decor.height, Bitmap.Config.ARGB_8888)))
        assertTrue("l'écran a défilé vers le bouton", vue.scrollY > 0)
        val haut = champ<View>(f, "tapis").top + champ<View>(f, "carteDePhrase").top
        assertTrue("la phrase commence dans l'écran", haut >= vue.scrollY)
        val traduction = android.graphics.Rect()
        assertTrue(champ<View>(f, "tvTraduction").getGlobalVisibleRect(traduction))
        assertEquals("la traduction se lit en entier", champ<View>(f, "tvTraduction").height, traduction.height())
    }

    @Test
    fun enPoliceDoubleeRienNeSeRogne() {
        RuntimeEnvironment.setFontScale(2f)
        val f = ouvrir(mammendag, relaxen)
        repondre(f)
        capturer(f, "6_police_200")
        for (nom in listOf("tvSentence", "tvTraduction", "tvGlose", "tvPile", "tvDecompte", "btnNext")) {
            val t = champ<TextView>(f, nom)
            assertTrue("$nom : texte plus haut que sa vue", t.layout.height <= t.height)
            for (l in 0 until t.layout.lineCount) assertEquals("$nom coupé", 0, t.layout.getEllipsisCount(l))
        }
    }
}
