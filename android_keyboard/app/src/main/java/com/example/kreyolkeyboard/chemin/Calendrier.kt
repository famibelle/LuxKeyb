package com.example.kreyolkeyboard.chemin

import com.example.kreyolkeyboard.carnet.Saison
import java.util.Calendar

/**
 * Le calendrier de la carte : quel animal vole aujourd'hui.
 *
 * Chaque espèce a sa saison, et elle est connue : c'est ce qui sépare une
 * carte vivante d'un décor. L'hirondelle part en octobre et revient en avril,
 * le machaon et la demoiselle ne volent qu'à la belle saison, les grues ne
 * traversent qu'à l'automne. La buse et le martin-pêcheur, eux, sont là toute
 * l'année, et c'est pour cela que l'hiver n'est jamais vide.
 *
 * **L'horloge est celle de [Nuit], et il n'y en a qu'une** : une planche de
 * relecture qui pose l'heure pose du même coup la saison, et deux horloges
 * finiraient par se contredire. La saison, elle, reprend l'énumération du
 * carnet ([Saison]) plutôt que d'en écrire une seconde : le carnet la tire de
 * la date de capture d'une carte, la carte du voyage de la date du jour, mais
 * c'est le même découpage.
 */
internal object Calendrier {

    /** Les animaux de la carte, et leur saison. */
    enum class Animal {
        /** La buse variable (*Bussar*) : sédentaire, visible toute l'année. */
        BUSE,

        /** Le martin-pêcheur (*Äisvull*) : sédentaire lui aussi. */
        AISVULL,

        /** L'hirondelle (*Schmuewel*) : d'avril au début d'octobre. */
        SCHMUEWEL,

        /** Le machaon (*Päiperlek*) : de mai à septembre. */
        PAIPERLEK,

        /** La demoiselle (*Waasserjoffer*) : de mai à septembre. */
        JOFFER,

        /**
         * Le ver luisant (*Gehaansfénkelchen*) : de mai à septembre.
         *
         * Sa vraie saison tient en deux mois, juin et juillet, et son nom
         * luxembourgeois le dit (la Saint-Jean). Elle est étendue ici de mai à
         * septembre par décision du propriétaire (2026-12-28) : c'est lui qui
         * fait la nuit de la carte, et dix mois de nuit sans lui étaient une
         * perte sèche. C'est le seul endroit de ce fichier où l'on s'écarte de
         * ce qui se passe dehors, et c'est assumé.
         */
        VER_LUISANT,

        /**
         * La grue cendrée (*Kranech*) : du 10 octobre au 25 novembre.
         *
         * Elle ne vit pas ici, elle ne fait que passer, et c'est exactement ce
         * qu'on lui demande : traverser la carte en formation, une fois de
         * temps en temps, et s'en aller. C'est le signe d'automne le plus
         * reconnu du pays.
         */
        KRANECH
    }

    private fun aujourdHui(): Calendar = Nuit.maintenant()

    /** Le mois, de 1 à 12. */
    fun mois(): Int = aujourdHui().get(Calendar.MONTH) + 1

    /** Le jour du mois, de 1 à 31. */
    fun jour(): Int = aujourdHui().get(Calendar.DAY_OF_MONTH)

    /** La saison du jour, au découpage du carnet. */
    fun saison(): Saison = when (mois()) {
        12, 1, 2 -> Saison.WANTER
        in 3..5 -> Saison.FREIJOER
        in 6..8 -> Saison.SUMMER
        else -> Saison.HIERSCHT
    }

    /** Cet animal vole-t-il aujourd'hui ? */
    fun vole(animal: Animal): Boolean {
        val m = mois()
        val j = jour()
        return when (animal) {
            Animal.BUSE, Animal.AISVULL -> true
            Animal.SCHMUEWEL -> m in 4..9 || (m == 10 && j <= 10)
            Animal.PAIPERLEK, Animal.JOFFER, Animal.VER_LUISANT -> m in 5..9
            Animal.KRANECH -> (m == 10 && j >= 10) || (m == 11 && j <= 25)
        }
    }
}
