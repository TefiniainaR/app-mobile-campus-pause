package ca.uqac.campuspause.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Une ligne de la table « lieux » dans SQLite (fiche D, module 10).
 * Elle ressemble au modèle Lieu, mais c'est un autre rôle : ici, la structure de la table.
 */
@Entity(tableName = "lieux")
data class LieuEntity(
    @PrimaryKey val id: Long,
    val nom: String,
    val pavillon: String,
    val etage: String,
    val reperes: String,
    val latitude: Double,
    val longitude: Double,
    val calme: Boolean,
    val prises: Boolean,
    val groupe: Boolean,
    val microOndes: Boolean,
    val ouvertureSemaine: String,
    val fermetureSemaine: String,
    val ouvertureWeekend: String?,
    val fermetureWeekend: String?,
    val favori: Boolean,
    val photo: String? = null // F9 (version 4 de la base)
)
