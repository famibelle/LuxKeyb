// Écrit en WAV les sons de l'application, rendus par son propre code
// (`carnet/Carillon.kt`), pour la bande-son des vidéos. Voir `exporter.sh`.
package com.example.kreyolkeyboard.carnet

import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

private fun ecrire(d: File, nom: String, pcm: ShortArray) {
    val b = ByteBuffer.allocate(44 + pcm.size * 2).order(ByteOrder.LITTLE_ENDIAN)
    b.put("RIFF".toByteArray()).putInt(36 + pcm.size * 2).put("WAVEfmt ".toByteArray())
    b.putInt(16).putShort(1).putShort(1).putInt(44_100).putInt(88_200).putShort(2).putShort(16)
    b.put("data".toByteArray()).putInt(pcm.size * 2)
    pcm.forEach { b.putShort(it) }
    File(d, "$nom.wav").writeBytes(b.array())
}

/**
 * Le do du dessus, qui conclut do, mi, sol. L'application n'a que trois
 * étoiles, donc pas cette note : c'est la même clochette, un peu plus longue.
 * `synthetiser` et `Note` sont privés, d'où la réflexion.
 */
private fun doAigu(): ShortArray {
    val m = Carillon::class.java.declaredMethods.first { it.name == "synthetiser" }.apply { isAccessible = true }
    val note = Class.forName("com.example.kreyolkeyboard.carnet.Carillon\$Note").declaredConstructors
        .first { it.parameterTypes.size == 4 }.apply { isAccessible = true }.newInstance(2093.0f, 0, 1f, null)
    return m.invoke(Carillon, listOf(note), 700, 0.13f, 5f) as ShortArray
}

fun main(args: Array<String>) {
    val d = File(args[0])
    val c = Carillon
    ecrire(d, "tic", c.tic())
    ecrire(d, "mot_trouve", c.motTrouve())
    ecrire(d, "palier", c.palier())
    ecrire(d, "grand_moment", c.grandMoment())
    ecrire(d, "fin_session", c.finSession())
    ecrire(d, "souffle", c.souffle())
    ecrire(d, "eventail", c.eventail())
    ecrire(d, "retournement", c.retournement())
    ecrire(d, "montee", c.montee(700))
    ecrire(d, "rabat", c.rabat())
    ecrire(d, "eclats", c.eclats(3L))
    ecrire(d, "coup_sourd", c.coupSourd(5L))
    ecrire(d, "carillon", c.echantillons(Rarete.TRES_RARE))
    for (i in 0..2) ecrire(d, "etoile_$i", c.etoile(i))
    ecrire(d, "etoile_3", doAigu())
    for (i in 0..3) ecrire(d, "froissement_$i", c.froissement(listOf(0.5f, 0.9f, 1f, 0.6f)[i], 40L + i))
    for (i in 0..6) ecrire(d, "dechirure_$i", c.dechirure(i / 6f, 20L + i))
}
