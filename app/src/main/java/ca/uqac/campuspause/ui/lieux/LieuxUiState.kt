package ca.uqac.campuspause.ui.lieux

import ca.uqac.campuspause.model.Filtre
import ca.uqac.campuspause.model.Lieu

/** Un lieu prêt à être affiché, avec ce qui est calculé (comme LivreLigne dans le cours). */
data class LieuLigne(
    val lieu: Lieu,
    val ouvert: Boolean,
    val distanceMetres: Float? = null // null tant que la position est inconnue
)

/** La « photographie » de ce qu'affiche l'écran des lieux (fiche C, module 5). */
data class LieuxUiState(
    val lignes: List<LieuLigne> = emptyList(),
    val filtres: Set<Filtre> = emptySet(),
    val suggestions: List<LieuLigne> = emptyList(), // F5 : au plus 3 lieux pour maintenant
    val chargement: Boolean = true
)
