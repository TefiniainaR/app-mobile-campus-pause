package ca.uqac.campuspause.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Une ligne de la table « signalements » (F8).
 * Le niveau est enregistré comme un texte (« CALME », « ANIME », « PLEIN ») :
 * SQLite ne connaît pas les enum de Kotlin, la conversion se fait dans Conversions.kt.
 */
@Entity(tableName = "signalements")
data class SignalementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lieuId: Long,
    val niveau: String,
    val dateMillis: Long
)
