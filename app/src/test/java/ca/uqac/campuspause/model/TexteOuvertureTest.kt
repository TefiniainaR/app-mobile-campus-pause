package ca.uqac.campuspause.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

/** Tests de la phrase « Ouvert jusqu'à… » affichée dans la fiche (commit 11). */
class TexteOuvertureTest {

    // Ouvert de 8 h à 22 h en semaine, fermé le week-end (voir lieuDeTest dans ReglesTest.kt).
    private val lieu = lieuDeTest(id = 1)

    @Test
    fun avantLOuvertureOnAnnonceLHeureDOuverture() {
        val mardi7h = LocalDateTime.of(2026, 11, 17, 7, 0)
        assertEquals("Ouvre à 08:00", texteOuverture(lieu, mardi7h))
    }

    @Test
    fun pendantLesHorairesOnAnnonceLaFermeture() {
        val mardiMidi = LocalDateTime.of(2026, 11, 17, 12, 0)
        assertEquals("Ouvert jusqu'à 22:00", texteOuverture(lieu, mardiMidi))
    }

    @Test
    fun apresLaFermeture() {
        val mardi23h = LocalDateTime.of(2026, 11, 17, 23, 0)
        assertEquals("Fermé pour aujourd'hui", texteOuverture(lieu, mardi23h))
    }

    @Test
    fun leWeekendSansHoraires() {
        val samediMidi = LocalDateTime.of(2026, 11, 21, 12, 0)
        assertEquals("Fermé aujourd'hui", texteOuverture(lieu, samediMidi))
    }
}
