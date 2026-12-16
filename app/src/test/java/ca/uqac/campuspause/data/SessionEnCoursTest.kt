package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Phase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests du minuteur partagé (F10) : il garde la session quand on quitte l'écran. */
class SessionEnCoursTest {

    private fun nouvelle(): Pair<SessionEnCours, CoroutineScope> {
        val scope = CoroutineScope(Dispatchers.Default)
        return SessionEnCours(scope) to scope
    }

    @Test
    fun laSessionRetientLeLieuDuDebut() {
        val (session, scope) = nouvelle()
        session.demarrer(lieuId = 4, maintenantMillis = 1_000)
        session.mettreEnPause()
        // On reprend depuis la fiche d'un autre lieu : c'est toujours la même session.
        session.demarrer(lieuId = 1, maintenantMillis = 9_000)
        session.mettreEnPause()
        assertEquals(4L, session.etat.value.lieuId)
        assertEquals(1_000L, session.etat.value.debutMillis)
        scope.cancel()
    }

    @Test
    fun leTempsEstGardeEntreDeuxVisites() {
        val (session, scope) = nouvelle()
        session.demarrer(lieuId = 4, maintenantMillis = 0)
        session.mettreEnPause()
        repeat(90) { session.avancer() } // comme si 90 secondes passaient
        assertEquals(90, session.etat.value.minuteur.secondesTravaillees)
        assertFalse(session.etat.value.enCours)
        scope.cancel()
    }

    @Test
    fun lePassageEnPauseDonneUnRappel() {
        val (session, scope) = nouvelle()
        repeat(25 * 60) { session.avancer() }
        assertEquals(Phase.PAUSE, session.etat.value.minuteur.phase)
        assertTrue(session.etat.value.message!!.startsWith("Pause"))
        scope.cancel()
    }

    @Test
    fun terminerRendLaSessionEtRemetAZero() {
        val (session, scope) = nouvelle()
        session.demarrer(lieuId = 4, maintenantMillis = 0)
        session.mettreEnPause()
        repeat(120) { session.avancer() }
        val finie = session.terminer()
        assertEquals(120, finie.minuteur.secondesTravaillees)
        assertEquals(4L, finie.lieuId)
        assertNull(session.etat.value.lieuId)
        assertEquals(0, session.etat.value.minuteur.secondesTravaillees)
        scope.cancel()
    }
}
