package ca.uqac.campuspause.ui.lieux

import ca.uqac.campuspause.model.Lieu

/** La « photographie » de ce qu'affiche l'écran des lieux (fiche C, module 5). */
data class LieuxUiState(
    val lieux: List<Lieu> = emptyList(),
    val chargement: Boolean = true
)
