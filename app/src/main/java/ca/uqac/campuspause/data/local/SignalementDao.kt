package ca.uqac.campuspause.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Les requêtes sur la table « signalements » (F8). */
@Dao
interface SignalementDao {

    @Query("SELECT * FROM signalements WHERE lieuId = :lieuId ORDER BY dateMillis DESC")
    fun observerSignalements(lieuId: Long): Flow<List<SignalementEntity>>

    @Insert
    suspend fun ajouter(signalement: SignalementEntity)
}
