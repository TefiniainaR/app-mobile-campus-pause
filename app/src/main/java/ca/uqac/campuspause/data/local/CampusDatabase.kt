package ca.uqac.campuspause.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** La base SQLite de l'application, gérée par Room. Une seule instance pour toute l'application. */
@Database(entities = [LieuEntity::class], version = 1, exportSchema = false)
abstract class CampusDatabase : RoomDatabase() {

    abstract fun lieuDao(): LieuDao

    companion object {
        @Volatile
        private var instance: CampusDatabase? = null

        fun getDatabase(context: Context): CampusDatabase {
            // Si la base existe déjà, on la réutilise ; sinon on la crée une fois.
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context, CampusDatabase::class.java, "campus_pause.db")
                    .build()
                    .also { instance = it }
            }
        }
    }
}
