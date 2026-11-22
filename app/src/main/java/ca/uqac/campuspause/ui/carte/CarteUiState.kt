package ca.uqac.campuspause.ui.carte

import ca.uqac.campuspause.model.Position
import ca.uqac.campuspause.ui.lieux.LieuLigne

/** Ce qu'affiche la carte : les lieux (avec ouvert ou fermé) et la position de l'étudiant. */
data class CarteUiState(
    val lignes: List<LieuLigne> = emptyList(),
    val position: Position? = null
)
