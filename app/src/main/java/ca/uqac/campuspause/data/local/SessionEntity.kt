package ca.uqac.campuspause.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Une ligne de la table « sessions » (F10) : une session d'étude terminée. */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lieuId: Long,
    val debutMillis: Long,
    val minutes: Int
)
