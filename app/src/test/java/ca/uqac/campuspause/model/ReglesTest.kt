package ca.uqac.campuspause.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/**
 * Tests des règles métier (fiche D, module 12 : on commence par les règles,
 * elles se testent sans téléphone ni écran).
 */
class ReglesTest {

    // Ouvert de 8 h à 22 h en semaine, fermé le week-end.
    private val bibliotheque = lieuDeTest(id = 1, calme = true, prises = true)

    // Ouvert de 10 h à 17 h le week-end.
    private val aireCommune = lieuDeTest(id = 2, groupe = true, ouvertureWeekend = "10:00", fermetureWeekend = "17:00")

    private val mardiMidi = LocalDateTime.of(2026, 11, 17, 12, 0)    // le 17 novembre 2026 est un mardi
    private val samediMidi = LocalDateTime.of(2026, 11, 21, 12, 0)

    @Test
    fun ouvertPendantLesHoraires() {
        assertTrue(estOuvert(bibliotheque, mardiMidi))
    }

    @Test
    fun ouvertDesLHeureDOuverture() {
        assertTrue(estOuvert(bibliotheque, LocalDateTime.of(2026, 11, 17, 8, 0)))
    }

    @Test
    fun fermeALHeureDeFermeture() {
        assertFalse(estOuvert(bibliotheque, LocalDateTime.of(2026, 11, 17, 22, 0)))
    }

    @Test
    fun fermeLeWeekendSansHoraires() {
        assertFalse(estOuvert(bibliotheque, samediMidi))
    }

    @Test
    fun ouvertLeWeekendAvecHoraires() {
        assertTrue(estOuvert(aireCommune, samediMidi))
    }

    @Test
    fun sansFiltreToutEstGarde() {
        val resultat = filtrer(listOf(bibliotheque, aireCommune), emptySet(), mardiMidi)
        assertEquals(2, resultat.size)
    }

    @Test
    fun plusieursFiltresDoiventTousEtreRespectes() {
        val resultat = filtrer(listOf(bibliotheque, aireCommune), setOf(Filtre.CALME, Filtre.PRISES), mardiMidi)
        assertEquals(listOf(1L), resultat.map { it.id })
    }

    @Test
    fun ouvertMaintenantRetireLesLieuxFermes() {
        val resultat = filtrer(listOf(bibliotheque, aireCommune), setOf(Filtre.OUVERT_MAINTENANT), samediMidi)
        assertEquals(listOf(2L), resultat.map { it.id })
    }

    @Test
    fun filtreFavoris() {
        val favori = bibliotheque.copy(favori = true)
        val resultat = filtrer(listOf(favori, aireCommune), setOf(Filtre.FAVORIS), mardiMidi)
        assertEquals(listOf(1L), resultat.map { it.id })
    }
}

/** Crée un lieu de test : on ne précise que ce qui compte pour le test. */
fun lieuDeTest(
    id: Long,
    calme: Boolean = false,
    prises: Boolean = false,
    groupe: Boolean = false,
    ouvertureWeekend: String? = null,
    fermetureWeekend: String? = null
) = Lieu(
    id = id, nom = "Lieu $id", pavillon = "P", etage = "1", reperes = "",
    latitude = 48.42, longitude = -71.05,
    calme = calme, prises = prises, groupe = groupe, microOndes = false,
    ouvertureSemaine = "08:00", fermetureSemaine = "22:00",
    ouvertureWeekend = ouvertureWeekend, fermetureWeekend = fermetureWeekend
)
