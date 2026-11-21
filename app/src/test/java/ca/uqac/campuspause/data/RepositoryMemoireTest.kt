package ca.uqac.campuspause.data

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests du Repository en mémoire : pas besoin de Room ni de téléphone. */
class RepositoryMemoireTest {

    @Test
    fun contientLesLieuxDeDepart() = runBlocking {
        val repository = RepositoryMemoire()
        assertEquals(LieuxDeDepart.lieux.size, repository.lieux.first().size)
    }

    @Test
    fun changerFavoriModifieSeulementLeLieuConcerne() = runBlocking {
        val repository = RepositoryMemoire()

        repository.changerFavori(id = 1, favori = true)

        val lieux = repository.lieux.first()
        assertTrue(lieux.first { it.id == 1L }.favori)
        assertFalse(lieux.first { it.id == 2L }.favori)
    }

    @Test
    fun retirerUnFavori() = runBlocking {
        val repository = RepositoryMemoire()
        repository.changerFavori(id = 1, favori = true)
        repository.changerFavori(id = 1, favori = false)

        assertFalse(repository.lieu(1).first()!!.favori)
    }
}
