package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.SessionEtude
import ca.uqac.campuspause.model.Signalement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Repository en mémoire (fiche D, section 1.5) : les lieux sont gardés dans un MutableStateFlow.
 * Simple pour commencer ; les données disparaissent à l'arrêt de l'application.
 * L'application utilise maintenant RepositoryRoom ; cette version reste utile pour les tests.
 */
class RepositoryMemoire : LieuxRepository {
    private val _lieux = MutableStateFlow(LieuxDeDepart.lieux)
    override val lieux: Flow<List<Lieu>> = _lieux.asStateFlow()

    override fun lieu(id: Long): Flow<Lieu?> =
        _lieux.map { liste -> liste.find { it.id == id } }

    override suspend fun initialiser() {
        // Rien à faire : les lieux sont déjà en mémoire.
    }

    override suspend fun changerFavori(id: Long, favori: Boolean) {
        // Nouvelle liste où seul le lieu concerné est copié avec la nouvelle valeur.
        _lieux.update { liste ->
            liste.map { lieu -> if (lieu.id == id) lieu.copy(favori = favori) else lieu }
        }
    }

    override suspend fun ajouterLieu(lieu: Lieu): Long {
        val id = (_lieux.value.maxOfOrNull { it.id } ?: 0) + 1
        _lieux.update { liste -> liste + lieu.copy(id = id) }
        return id
    }

    // F7 : les avis en mémoire. Room numérote les avis ; ici, on le fait nous-mêmes.
    private val _avis = MutableStateFlow<List<Avis>>(emptyList())

    override fun avis(lieuId: Long): Flow<List<Avis>> =
        _avis.map { liste -> liste.filter { it.lieuId == lieuId }.sortedByDescending { it.dateMillis } }

    override suspend fun ajouterAvis(avis: Avis) {
        _avis.update { liste -> liste + avis.copy(id = liste.size + 1L) }
    }

    // F8 : les signalements en mémoire, même principe que les avis.
    private val _signalements = MutableStateFlow<List<Signalement>>(emptyList())

    override fun signalements(lieuId: Long): Flow<List<Signalement>> =
        _signalements.map { liste -> liste.filter { it.lieuId == lieuId } }

    override suspend fun signaler(signalement: Signalement) {
        _signalements.update { liste -> liste + signalement.copy(id = liste.size + 1L) }
    }

    // F10 : les sessions en mémoire.
    private val _sessions = MutableStateFlow<List<SessionEtude>>(emptyList())
    override val sessions: Flow<List<SessionEtude>> = _sessions.asStateFlow()

    override suspend fun ajouterSession(session: SessionEtude) {
        _sessions.update { liste -> liste + session.copy(id = liste.size + 1L) }
    }
}
