package ca.uqac.campuspause.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Les requêtes sur la table « avis » (même principe que LieuDao). */
@Dao
interface AvisDao {

    /** Les avis d'un lieu, du plus récent au plus ancien ; le Flow réémet à chaque nouvel avis. */
    @Query("SELECT * FROM avis WHERE lieuId = :lieuId ORDER BY dateMillis DESC")
    fun observerAvis(lieuId: Long): Flow<List<AvisEntity>>

    @Insert
    suspend fun ajouter(avis: AvisEntity)
}
