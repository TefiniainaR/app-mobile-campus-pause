package ca.uqac.campuspause.model

import ca.uqac.campuspause.data.LieuxDeDepart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneOffset

/** Tests de F10, la session d'étude et le bilan de la semaine (commit 19). */
class SessionTest {

    /** Fait passer [secondes] secondes sur le minuteur. */
    private fun Minuteur.avancer(secondes: Int): Minuteur {
        var m = this
        repeat(secondes) { m = m.tic() }
        return m
    }

    @Test
    fun uneSecondeEnMoins() {
        val m = Minuteur().tic()
        assertEquals(Phase.TRAVAIL.dureeSecondes - 1, m.secondesRestantes)
        assertEquals(1, m.secondesTravaillees)
    }

    @Test
    fun apres25MinutesCestLaPause() {
        val m = Minuteur().avancer(25 * 60)
        assertEquals(Phase.PAUSE, m.phase)
        assertEquals(1, m.changements)
    }

    @Test
    fun laPauseNeComptePasCommeDuTravail() {
        val m = Minuteur().avancer(25 * 60 + 3 * 60) // 25 min de travail, puis 3 min de pause
        assertEquals(25 * 60, m.secondesTravaillees)
    }

    @Test
    fun apresLaPauseOnRetravaille() {
        val m = Minuteur().avancer(30 * 60)
        assertEquals(Phase.TRAVAIL, m.phase)
        assertEquals(2, m.changements)
    }

    @Test
    fun affichageDuMinuteur() {
        assertEquals("24:59", formaterMinuteur(1499))
        assertEquals("2 h 15", formaterDuree(135))
        assertEquals("45 min", formaterDuree(45))
    }

    @Test
    fun uneSessionDeMoinsDUneMinuteNEstPasEnregistree() {
        assertFalse(sessionAEnregistrer(59))
        assertTrue(sessionAEnregistrer(60))
    }

    @Test
    fun leBilanNeCompteQueLaSemaineEnCours() {
        val jeudi = LocalDateTime.of(2026, 12, 10, 15, 0) // semaine du lundi 7 décembre
        fun millis(date: LocalDateTime) = date.toInstant(ZoneOffset.UTC).toEpochMilli()
        val sessions = listOf(
            SessionEtude(lieuId = 4, debutMillis = millis(LocalDateTime.of(2026, 12, 7, 9, 0)), minutes = 50),
            SessionEtude(lieuId = 4, debutMillis = millis(LocalDateTime.of(2026, 12, 9, 14, 0)), minutes = 25),
            SessionEtude(lieuId = 1, debutMillis = millis(LocalDateTime.of(2026, 12, 10, 10, 0)), minutes = 30),
            SessionEtude(lieuId = 1, debutMillis = millis(LocalDateTime.of(2026, 12, 6, 20, 0)), minutes = 90) // dimanche d'avant
        )
        val bilan = bilanSemaine(sessions, jeudi, ZoneOffset.UTC)

        assertEquals(105, bilan.totalMinutes)  // 50 + 25 + 30, sans le dimanche d'avant
        assertEquals(3, bilan.nombreSessions)
        assertEquals(4L, bilan.lieuPrefereId)  // 75 minutes au lieu 4 contre 30 au lieu 1
    }

    @Test
    fun laProgressionNeDepassePas100Pourcent() {
        assertEquals(1f, Bilan(totalMinutes = 600).progression)
        assertEquals(0.5f, Bilan(totalMinutes = 150).progression)
    }

    @Test
    fun onNeCommencePasDeSessionDansUnLieuFerme() {
        val zone = LieuxDeDepart.lieux.first { it.nom == "Zone de travail" } // 06:30 à 21:00 en semaine
        val lundi14h = LocalDateTime.of(2026, 12, 14, 14, 0)
        val lundi23h = LocalDateTime.of(2026, 12, 14, 23, 0)
        assertTrue(peutDemarrerSession(zone, sessionCommencee = false, lundi14h))
        assertFalse(peutDemarrerSession(zone, sessionCommencee = false, lundi23h))
        // Une session déjà commencée peut reprendre, même si le lieu vient de fermer.
        assertTrue(peutDemarrerSession(zone, sessionCommencee = true, lundi23h))
    }
}
