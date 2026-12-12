package ca.uqac.campuspause.model

import ca.uqac.campuspause.data.RepositoryMemoire
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests de F9, proposer un nouveau lieu (commit 18). */
class NouveauLieuTest {

    @Test
    fun formatDesHeures() {
        assertTrue(heureValide("08:30"))
        assertTrue(heureValide("23:59"))
        assertFalse(heureValide("8h30"))
        assertFalse(heureValide("24:00"))
    }

    @Test
    fun unNomEstObligatoire() {
        assertNotNull(erreurNouveauLieu("  ", "08:00", "22:00"))
    }

    @Test
    fun lOuvertureDoitEtreAvantLaFermeture() {
        assertNotNull(erreurNouveauLieu("Salle 2", "22:00", "08:00"))
    }

    @Test
    fun unFormulaireCompletEstAccepte() {
        assertNull(erreurNouveauLieu("Salle 2", "08:00", "22:00"))
    }

    @Test
    fun leRepositoryDonneUnNouvelIdentifiant() = runBlocking {
        val repository = RepositoryMemoire()
        val avant = repository.lieux.first().size
        val id = repository.ajouterLieu(lieuDeTest(id = 0))

        assertEquals(avant + 1, repository.lieux.first().size)
        assertEquals(avant + 1L, id) // les lieux de départ vont de 1 à 5 : le nouveau prend 6
    }
}
