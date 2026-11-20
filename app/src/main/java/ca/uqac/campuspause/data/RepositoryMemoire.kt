package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Lieu
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Repository en mémoire  : les lieux sont gardés dans un MutableStateFlow.
 */
class RepositoryMemoire : LieuxRepository {
    private val _lieux = MutableStateFlow(LieuxDeDepart.lieux)
    override val lieux: Flow<List<Lieu>> = _lieux.asStateFlow()
}
