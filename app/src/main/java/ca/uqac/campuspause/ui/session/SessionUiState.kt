package ca.uqac.campuspause.ui.session

import ca.uqac.campuspause.model.Bilan
import ca.uqac.campuspause.model.Minuteur

/** F10 : ce qu'affiche l'écran de la session d'étude. */
data class SessionUiState(
    val nomLieu: String = "",
    val minuteur: Minuteur = Minuteur(),
    val enCours: Boolean = false,          // le minuteur tourne-t-il ?
    val bilan: Bilan = Bilan(),            // la semaine en cours
    val nomLieuPrefere: String? = null,    // le lieu où l'on a le plus étudié cette semaine
    val message: String? = null,           // rappel de pause, ou « session enregistrée »
    val peutDemarrer: Boolean = true       // false si le lieu est fermé et rien n'est commencé
)
