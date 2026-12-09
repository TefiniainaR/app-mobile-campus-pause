package ca.uqac.campuspause.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Une ligne de la table « avis ». Chaque avis est relié à un lieu par lieuId.
 * autoGenerate = true : c'est Room qui choisit l'identifiant (1, 2, 3…) à l'insertion.
 */
@Entity(tableName = "avis")
data class AvisEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lieuId: Long,
    val note: Int,
    val commentaire: String,
    val dateMillis: Long
)
