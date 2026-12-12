package ca.uqac.campuspause.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests des règles des avis, F7 (commit 15). */
class AvisTest {

    private fun avis(note: Int) = Avis(lieuId = 1, note = note, commentaire = "", dateMillis = 0)

    @Test
    fun sansAvisPasDeMoyenne() {
        assertEquals(null, noteMoyenne(emptyList()))
    }

    @Test
    fun moyenneDesNotes() {
        assertEquals(4.0, noteMoyenne(listOf(avis(5), avis(3), avis(4))))
    }

    @Test
    fun uneNoteDoitEtreEntre1Et5() {
        assertFalse(avisValide(0, "Super endroit"))
        assertFalse(avisValide(6, "Super endroit"))
        assertTrue(avisValide(5, ""))
    }

    @Test
    fun unCommentaireTropLongEstRefuse() {
        assertFalse(avisValide(4, "a".repeat(COMMENTAIRE_MAX + 1)))
    }
}
