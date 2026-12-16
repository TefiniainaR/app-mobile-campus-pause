package ca.uqac.campuspause.data

import ca.uqac.campuspause.data.partage.avisDepuisDocument
import ca.uqac.campuspause.data.partage.fusionnerLieux
import ca.uqac.campuspause.data.partage.lieuDepuisDocument
import ca.uqac.campuspause.data.partage.signalementDepuisDocument
import ca.uqac.campuspause.data.partage.versDocument
import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Niveau
import ca.uqac.campuspause.model.Signalement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Tests des conversions vers et depuis les documents Firestore (version partagée). */
class DocumentsFirestoreTest {

    @Test
    fun unLieuFaitLAllerRetourSansSonFavori() {
        val lieu = LieuxDeDepart.lieux.first().copy(favori = true)
        val document = lieu.versDocument()
        assertFalse(document.containsKey("favori")) // le favori reste sur l'appareil
        assertEquals(lieu.copy(favori = false), lieuDepuisDocument(lieu.id.toString(), document))
    }

    @Test
    fun firestoreRendDesLongEtOnRelitQuandMeme() {
        // Firestore renvoie les entiers en Long : la note 4 revient sous la forme 4L.
        val document = mapOf<String, Any?>("lieuId" to 4L, "note" to 4L, "commentaire" to "Calme", "dateMillis" to 1_000L)
        assertEquals(Avis(id = 1_000, lieuId = 4, note = 4, commentaire = "Calme", dateMillis = 1_000), avisDepuisDocument(document))
    }

    @Test
    fun unSignalementFaitLAllerRetour() {
        val signalement = Signalement(id = 5_000, lieuId = 2, niveau = Niveau.ANIME, dateMillis = 5_000)
        assertEquals(signalement, signalementDepuisDocument(signalement.versDocument()))
    }

    @Test
    fun unDocumentIncompletEstIgnore() {
        assertNull(lieuDepuisDocument("7", mapOf("pavillon" to "P")))       // pas de nom
        assertNull(lieuDepuisDocument("abc", LieuxDeDepart.lieux.first().versDocument())) // id illisible
        assertNull(signalementDepuisDocument(mapOf("lieuId" to 1L, "niveau" to "BONDE", "dateMillis" to 1L)))
    }

    @Test
    fun lesLieuxDeBaseSontToujoursLaAvecLesSpotsDesEtudiants() {
        val spot = LieuxDeDepart.lieux.first().copy(id = 1_700_000_000_000, nom = "Salon étudiant")
        val copieServeur = LieuxDeDepart.lieux.first().copy(nom = "Ancienne copie") // même id qu'un lieu de base
        val tous = fusionnerLieux(LieuxDeDepart.lieux, listOf(spot, copieServeur), favoris = listOf(spot.id))
        assertEquals(6, tous.size)                      // 5 lieux de base + 1 spot, sans doublon
        assertTrue(tous.none { it.nom == "Ancienne copie" })
        assertTrue(tous.first { it.id == spot.id }.favori)
        // Sans réseau (aucun spot reçu), les 5 lieux de base sont quand même là.
        assertEquals(5, fusionnerLieux(LieuxDeDepart.lieux, emptyList(), emptyList()).size)
    }
}
