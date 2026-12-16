package ca.uqac.campuspause.data.partage

import ca.uqac.campuspause.data.LieuxDeDepart
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.data.local.FavoriDao
import ca.uqac.campuspause.data.local.FavoriEntity
import ca.uqac.campuspause.data.local.SessionDao
import ca.uqac.campuspause.data.versEntity
import ca.uqac.campuspause.data.versModele
import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.SessionEtude
import ca.uqac.campuspause.model.Signalement
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await

/**
 * Le Repository « partagé » : les spots proposés par les étudiants, les avis et l'affluence
 * sont sur un serveur (Firebase Firestore), donc visibles par tous les utilisateurs.
 * Les 5 lieux de base de l'UQAC restent dans l'application : tout le monde les a, toujours,
 * même sans réseau.
 * Les favoris et les sessions d'étude restent personnels, dans Room, sur l'appareil.
 *
 * Les écrans et les ViewModels ne changent pas : ils dépendent de l'interface LieuxRepository.
 * Il suffit de choisir ce Repository dans AppContainer.
 *
 * Pas de compte : chaque appareil se connecte de façon anonyme et invisible (Firebase Auth),
 * juste pour que les règles du serveur refusent les écritures venues d'ailleurs.
 */
class RepositoryPartage(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val favoriDao: FavoriDao,
    private val sessionDao: SessionDao
) : LieuxRepository {

    private val collectionLieux = firestore.collection("lieux")
    private val collectionAvis = firestore.collection("avis")
    private val collectionSignalements = firestore.collection("signalements")

    /**
     * Transforme une requête Firestore en Flow : à chaque changement sur le serveur
     * (un autre étudiant ajoute un avis…), Firestore nous prévient et le Flow réémet.
     * awaitClose : quand plus personne n'écoute, on arrête l'écoute.
     */
    private fun <T> Query.observer(convertir: (DocumentSnapshot) -> T?): Flow<List<T>> = callbackFlow {
        val ecoute = addSnapshotListener { resultat, _ ->
            // En cas d'erreur (pas de réseau…), resultat est null : on garde ce qu'on a déjà.
            if (resultat != null) trySend(resultat.documents.mapNotNull(convertir))
        }
        awaitClose { ecoute.remove() }
    }.onStart { emit(emptyList()) } // sans attendre le serveur : l'écran s'affiche tout de suite

    // Les lieux de base + les spots du serveur, avec « favori » selon la table locale.
    override val lieux: Flow<List<Lieu>> =
        combine(
            collectionLieux.observer { doc -> doc.data?.let { lieuDepuisDocument(doc.id, it) } },
            favoriDao.observerIds()
        ) { proposes, favoris ->
            fusionnerLieux(LieuxDeDepart.lieux, proposes, favoris)
        }

    override fun lieu(id: Long): Flow<Lieu?> = lieux.map { liste -> liste.find { it.id == id } }

    /**
     * Au lancement : connexion anonyme (invisible), nécessaire pour avoir le droit d'écrire.
     * Les lieux de base n'ont pas besoin d'être envoyés au serveur : ils sont dans l'application.
     */
    override suspend fun initialiser() {
        try {
            if (auth.currentUser == null) auth.signInAnonymously().await()
        } catch (e: Exception) {
            // Pas de réseau, ou connexion anonyme pas activée dans la console : on réessaiera
            // au prochain lancement. La lecture marche quand même.
        }
    }

    // ---------- Personnel : reste sur l'appareil ----------

    override suspend fun changerFavori(id: Long, favori: Boolean) {
        if (favori) favoriDao.ajouter(FavoriEntity(id)) else favoriDao.retirer(id)
    }

    override val sessions: Flow<List<SessionEtude>> =
        sessionDao.observerSessions().map { entites -> entites.map { it.versModele() } }

    override suspend fun ajouterSession(session: SessionEtude) {
        sessionDao.ajouter(session.versEntity())
    }

    // ---------- Partagé : sur le serveur ----------

    /**
     * On n'attend pas la réponse du serveur (pas de await) : Firestore affiche tout de suite
     * le changement sur l'appareil, puis l'envoie dès qu'il y a du réseau.
     */
    override suspend fun ajouterLieu(lieu: Lieu): Long {
        val id = System.currentTimeMillis() // identifiant unique, sans demander au serveur
        collectionLieux.document(id.toString()).set(lieu.copy(id = id).versDocument())
        return id
    }

    // Pas de orderBy côté serveur (il faudrait créer un index) : on trie ici.
    override fun avis(lieuId: Long): Flow<List<Avis>> =
        collectionAvis.whereEqualTo("lieuId", lieuId)
            .observer { doc -> doc.data?.let { avisDepuisDocument(it) } }
            .map { liste -> liste.sortedByDescending { it.dateMillis } }

    override suspend fun ajouterAvis(avis: Avis) {
        collectionAvis.add(avis.versDocument())
    }

    override fun signalements(lieuId: Long): Flow<List<Signalement>> =
        collectionSignalements.whereEqualTo("lieuId", lieuId)
            .observer { doc -> doc.data?.let { signalementDepuisDocument(it) } }

    override suspend fun signaler(signalement: Signalement) {
        collectionSignalements.add(signalement.versDocument())
    }
}
