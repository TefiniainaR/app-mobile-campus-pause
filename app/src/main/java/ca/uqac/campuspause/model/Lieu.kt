package ca.uqac.campuspause.model

/**
 * Le modèle métier : un lieu d'étude du campus.
 * C'est une simple data class : aucune notion d'écran ni de base de données ici.
 */
data class Lieu(
    val id: Long,
    val nom: String,
    val pavillon: String,
    val etage: String,
    val reperes: String,                  // comment trouver le lieu
    val latitude: Double,
    val longitude: Double,
    val calme: Boolean,
    val prises: Boolean,
    val groupe: Boolean,                  // on peut y travailler à plusieurs
    val microOndes: Boolean,
    val ouvertureSemaine: String,         // ex. "08:00" (du lundi au vendredi)
    val fermetureSemaine: String,         // ex. "22:00"
    val ouvertureWeekend: String? = null, // null = fermé le week-end
    val fermetureWeekend: String? = null,
    val favori: Boolean = false,
    val photo: String? = null             // F9 : chemin de la photo sur l'appareil, ou null
) {
    /** Les caractéristiques du lieu, en texte, pour l'affichage. */
    val etiquettes: List<String>
        get() = buildList {
            if (calme) add("Calme")
            if (prises) add("Prises")
            if (groupe) add("Groupe")
            if (microOndes) add("Micro-ondes")
        }
}
