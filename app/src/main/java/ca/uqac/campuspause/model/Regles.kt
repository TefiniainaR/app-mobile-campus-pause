package ca.uqac.campuspause.model

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/*
 * Les règles métier de l'application : de simples fonctions, sans Android.
 * Comme la disponibilité d'un livre dans le cours (fiche C, 3.1), « ouvert » n'est pas
 * stocké : il est calculé à partir des horaires et de l'heure actuelle.
 */

/** Les horaires du jour : ceux du week-end le samedi et le dimanche, sinon ceux de la semaine. */
private fun horairesDuJour(lieu: Lieu, maintenant: LocalDateTime): Pair<String?, String?> {
    val weekend = maintenant.dayOfWeek == DayOfWeek.SATURDAY ||
        maintenant.dayOfWeek == DayOfWeek.SUNDAY
    return if (weekend) lieu.ouvertureWeekend to lieu.fermetureWeekend
    else lieu.ouvertureSemaine to lieu.fermetureSemaine
}

/** F3 : le lieu est-il ouvert à ce moment précis ? */
fun estOuvert(lieu: Lieu, maintenant: LocalDateTime): Boolean {
    val (ouverture, fermeture) = horairesDuJour(lieu, maintenant)
    if (ouverture == null || fermeture == null) return false // fermé ce jour-là

    val heure = maintenant.toLocalTime()
    return heure >= LocalTime.parse(ouverture) && heure < LocalTime.parse(fermeture)
}

/**
 * F3 : la phrase affichée dans la fiche, à côté de la pastille Ouvert / Fermé.
 * Exemples : « Ouvert jusqu'à 22:30 », « Ouvre à 07:30 », « Fermé aujourd'hui ».
 */
fun texteOuverture(lieu: Lieu, maintenant: LocalDateTime): String {
    val (ouverture, fermeture) = horairesDuJour(lieu, maintenant)
    if (ouverture == null || fermeture == null) return "Fermé aujourd'hui"

    val heure = maintenant.toLocalTime()
    return when {
        heure < LocalTime.parse(ouverture) -> "Ouvre à $ouverture"
        heure < LocalTime.parse(fermeture) -> "Ouvert jusqu'à $fermeture"
        else -> "Fermé pour aujourd'hui"
    }
}

/** Le lieu respecte-t-il ce filtre ? */
fun respecteFiltre(lieu: Lieu, filtre: Filtre, maintenant: LocalDateTime): Boolean =
    when (filtre) {
        Filtre.FAVORIS -> lieu.favori
        Filtre.OUVERT_MAINTENANT -> estOuvert(lieu, maintenant)
        Filtre.CALME -> lieu.calme
        Filtre.PRISES -> lieu.prises
        Filtre.GROUPE -> lieu.groupe
        Filtre.MICRO_ONDES -> lieu.microOndes
    }

/** F2 : garde les lieux qui respectent TOUS les filtres choisis. */
fun filtrer(lieux: List<Lieu>, filtres: Set<Filtre>, maintenant: LocalDateTime): List<Lieu> =
    lieux.filter { lieu ->
        filtres.all { filtre -> respecteFiltre(lieu, filtre, maintenant) }
    }
