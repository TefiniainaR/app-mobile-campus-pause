package ca.uqac.campuspause.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Une ligne de la table « favoris » : l'identifiant d'un lieu mis en favori.
 * Les lieux sont maintenant partagés sur le serveur, mais les favoris restent personnels :
 * ils sont gardés ici, sur l'appareil.
 */
@Entity(tableName = "favoris")
data class FavoriEntity(
    @PrimaryKey val lieuId: Long
)
