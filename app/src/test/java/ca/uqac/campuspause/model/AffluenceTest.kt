package ca.uqac.campuspause.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Tests de F8, l'affluence (commit 16). */
class AffluenceTest {

    private val minute = 60_000L
    private val maintenant = 1_000 * minute // un moment fixe, pour que le test donne toujours le même résultat

    private fun signalement(niveau: Niveau, ilYAMinutes: Long) =
        Signalement(lieuId = 1, niveau = niveau, dateMillis = maintenant - ilYAMinutes * minute)

    @Test
    fun leSignalementLePlusRecentGagne() {
        val liste = listOf(signalement(Niveau.CALME, 50), signalement(Niveau.PLEIN, 10))
        assertEquals(Niveau.PLEIN, affluenceRecente(liste, maintenant)?.niveau)
    }

    @Test
    fun unSignalementDePlusDe2HeuresEstIgnore() {
        val liste = listOf(signalement(Niveau.ANIME, 121))
        assertEquals(null, affluenceRecente(liste, maintenant))
    }

    @Test
    fun texteAvecLeTempsEcoule() {
        assertEquals("Animé · signalé il y a 12 min", texteAffluence(signalement(Niveau.ANIME, 12), maintenant))
        assertEquals("Pas de signalement récent", texteAffluence(null, maintenant))
    }
}
