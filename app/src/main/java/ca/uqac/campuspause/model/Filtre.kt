package ca.uqac.campuspause.model

/** Les filtres proposés en haut de la liste (F2). */
enum class Filtre(val libelle: String) {
    FAVORIS("Mes favoris"),
    OUVERT_MAINTENANT("Ouvert maintenant"),
    CALME("Calme"),
    PRISES("Prises"),
    GROUPE("Groupe"),
    MICRO_ONDES("Micro-ondes")
}
