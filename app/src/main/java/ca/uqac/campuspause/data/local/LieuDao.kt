package ca.uqac.campuspause.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Les requêtes sur la table « lieux » (fiche D, 3.2).
 * Lectures observées : Flow, sans suspend (Room réémet à chaque changement de la table).
 * Écritures : suspend (appelées depuis une coroutine, sans bloquer l'écran).
 */
@Dao
interface LieuDao {

    @Query("SELECT * FROM lieux ORDER BY nom")
    fun observerLieux(): Flow<List<LieuEntity>>

    @Query("SELECT * FROM lieux WHERE id = :id")
    fun observerLieu(id: Long): Flow<LieuEntity?>

    @Query("SELECT COUNT(*) FROM lieux")
    suspend fun compter(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insererTous(lieux: List<LieuEntity>)

    /** F9 : le prochain identifiant libre (le plus grand + 1). */
    @Query("SELECT IFNULL(MAX(id), 0) + 1 FROM lieux")
    suspend fun prochainId(): Long

    /** F9 : ajoute un lieu proposé par un étudiant. */
    @Insert
    suspend fun inserer(lieu: LieuEntity)

    /** F4 : ajoute ou retire un lieu des favoris. */
    @Query("UPDATE lieux SET favori = :favori WHERE id = :id")
    suspend fun changerFavori(id: Long, favori: Boolean)
}
