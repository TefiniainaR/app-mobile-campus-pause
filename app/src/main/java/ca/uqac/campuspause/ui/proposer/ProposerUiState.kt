package ca.uqac.campuspause.ui.proposer

import ca.uqac.campuspause.model.Position

/** F9 : ce qu'affiche le formulaire « Proposer un lieu ». */
data class ProposerUiState(
    val nom: String = "",
    val pavillon: String = "",
    val etage: String = "",
    val reperes: String = "",
    val calme: Boolean = false,
    val prises: Boolean = false,
    val groupe: Boolean = false,
    val microOndes: Boolean = false,
    val ouverture: String = "08:00",
    val fermeture: String = "22:00",
    val ouvertWeekend: Boolean = false, // si oui : mêmes horaires le week-end
    val position: Position? = null,     // remplie automatiquement par le GPS
    val photo: String? = null,          // chemin de la photo, ou null
    val erreur: String? = null,         // message à afficher si le formulaire est incomplet
    val enregistre: Boolean = false     // passe à true quand le lieu est sauvegardé
)
