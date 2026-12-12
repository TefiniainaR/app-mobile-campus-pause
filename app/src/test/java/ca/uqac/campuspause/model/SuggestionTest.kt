package ca.uqac.campuspause.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/** Tests de F5 « Où étudier maintenant ? » (commit 15). */
class SuggestionTest {

    // Tous ouverts de 8 h à 22 h en semaine (voir lieuDeTest dans ReglesTest.kt).
    private val a = lieuDeTest(id = 1)
    private val b = lieuDeTest(id = 2)
    private val c = lieuDeTest(id = 3)
    private val d = lieuDeTest(id = 4)

    private val mardiMidi = LocalDateTime.of(2026, 11, 17, 12, 0)

    // Distances inventées pour le test : d est le plus proche, a le plus loin.
    private val distances = mapOf(1L to 400f, 2L to 300f, 3L to 200f, 4L to 100f)
    private val distance: (Lieu) -> Float? = { lieu -> distances[lieu.id] }

    @Test
    fun duPlusProcheAuPlusLoinEtAuPlusTrois() {
        val resultat = suggerer(listOf(a, b, c, d), mardiMidi, distance)
        assertEquals(listOf(4L, 3L, 2L), resultat.map { it.id })
    }

    @Test
    fun unLieuFermeNEstJamaisPropose() {
        val samediMidi = LocalDateTime.of(2026, 11, 21, 12, 0) // lieuDeTest est fermé le week-end
        assertTrue(suggerer(listOf(a, b), samediMidi, distance).isEmpty())
    }

    @Test
    fun unLieuQuiFermeDansMoinsDe30MinutesNEstPasPropose() {
        val mardi21h45 = LocalDateTime.of(2026, 11, 17, 21, 45) // ferme à 22 h : 15 minutes
        assertTrue(suggerer(listOf(a), mardi21h45, distance).isEmpty())
    }

    @Test
    fun minutesAvantFermeture() {
        assertEquals(600L, minutesAvantFermeture(a, mardiMidi)) // de 12 h à 22 h
    }

    @Test
    fun sansPositionOnProposeQuandMeme() {
        val resultat = suggerer(listOf(a, b), mardiMidi, distance = { null })
        assertEquals(2, resultat.size)
    }
}
