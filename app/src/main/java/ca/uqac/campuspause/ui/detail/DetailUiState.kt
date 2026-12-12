package ca.uqac.campuspause.ui.detail

import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Lieu

/** Ce qu'affiche la fiche d'un lieu. */
data class DetailUiState(
    val lieu: Lieu? = null,
    val ouvert: Boolean = false,
    val texteOuverture: String = "",   // « Ouvert jusqu'à 22:30 », « Ouvre à 07:30 »…
    val minutesAPied: Int? = null,     // null tant que la position est inconnue
    val avis: List<Avis> = emptyList(), // F7 : du plus récent au plus ancien
    val noteMoyenne: Double? = null,    // null s'il n'y a aucun avis
    val texteAffluence: String = "",    // F8 : « Animé · signalé il y a 12 min »
    val chargement: Boolean = true
)
