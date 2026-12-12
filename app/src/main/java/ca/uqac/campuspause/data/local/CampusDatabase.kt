package ca.uqac.campuspause.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** La base SQLite de l'application, gérée par Room. Une seule instance pour toute l'application. */
/*
 * Version 2 (commit 13) : ajout de la table « avis ».
 * Version 3 (commit 16) : ajout de la table « signalements » (affluence).
 * Version 4 (commit 18) : nouvelle colonne « photo » dans la table « lieux ».
 * Version 5 (commit 19) : ajout de la table « sessions » (sessions d'étude).
 * Quand on change la structure de la base, on augmente le numéro de version.
 * fallbackToDestructiveMigration : si la base de l'appareil est plus ancienne, Room l'efface
 * et la recrée (les favoris sont perdus une fois). Pour un projet de cours, c'est acceptable ;
 * une vraie application écrirait une « Migration » pour garder les données.
 */
@Database(
    entities = [LieuEntity::class, AvisEntity::class, SignalementEntity::class, SessionEntity::class],
    version = 5,
    exportSchema = false
)
abstract class CampusDatabase : RoomDatabase() {

    abstract fun lieuDao(): LieuDao
    abstract fun avisDao(): AvisDao
    abstract fun signalementDao(): SignalementDao
    abstract fun sessionDao(): SessionDao

    companion object {
        @Volatile
        private var instance: CampusDatabase? = null

        fun getDatabase(context: Context): CampusDatabase {
            // Si la base existe déjà, on la réutilise ; sinon on la crée une fois.
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context, CampusDatabase::class.java, "campus_pause.db")
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
