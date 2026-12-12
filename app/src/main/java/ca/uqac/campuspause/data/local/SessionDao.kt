package ca.uqac.campuspause.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Les requêtes sur la table « sessions » (F10). */
@Dao
interface SessionDao {

    /** Toutes les sessions, de la plus récente à la plus ancienne (le bilan fait le tri par semaine). */
    @Query("SELECT * FROM sessions ORDER BY debutMillis DESC")
    fun observerSessions(): Flow<List<SessionEntity>>

    @Insert
    suspend fun ajouter(session: SessionEntity)
}
