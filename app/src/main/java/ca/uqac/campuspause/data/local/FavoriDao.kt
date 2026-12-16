package ca.uqac.campuspause.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/** Les requêtes sur la table « favoris » (F4, version partagée). */
@Dao
interface FavoriDao {

    /** Les identifiants des lieux mis en favori ; le Flow réémet à chaque changement. */
    @Query("SELECT lieuId FROM favoris")
    fun observerIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun ajouter(favori: FavoriEntity)

    @Query("DELETE FROM favoris WHERE lieuId = :lieuId")
    suspend fun retirer(lieuId: Long)
}
