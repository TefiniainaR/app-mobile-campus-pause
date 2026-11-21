package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Lieu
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
}
