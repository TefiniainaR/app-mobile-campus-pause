package ca.uqac.campuspause.model

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/*
 * Les règles métier de l'application : de simples fonctions, sans Android.
 * Comme la disponibilité d'un livre dans le cours (fiche C, 3.1), « ouvert » n'est pas
 * stocké : il est calculé à partir des horaires et de l'heure actuelle.
 */

/** F3 : le lieu est-il ouvert à ce moment précis ? */
fun estOuvert(lieu: Lieu, maintenant: LocalDateTime): Boolean {
    val weekend = maintenant.dayOfWeek == DayOfWeek.SATURDAY ||
        maintenant.dayOfWeek == DayOfWeek.SUNDAY

    val ouverture = if (weekend) lieu.ouvertureWeekend else lieu.ouvertureSemaine
    val fermeture = if (weekend) lieu.fermetureWeekend else lieu.fermetureSemaine
    if (ouverture == null || fermeture == null) return false // fermé ce jour-là

    val heure = maintenant.toLocalTime()
    return heure >= LocalTime.parse(ouverture) && heure < LocalTime.parse(fermeture)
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
