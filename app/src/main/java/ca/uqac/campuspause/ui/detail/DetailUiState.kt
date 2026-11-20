package ca.uqac.campuspause.ui.detail

import ca.uqac.campuspause.model.Lieu

/** Ce qu'affiche la fiche d'un lieu. */
data class DetailUiState(
    val lieu: Lieu? = null,
    val ouvert: Boolean = false,
    val chargement: Boolean = true
)
