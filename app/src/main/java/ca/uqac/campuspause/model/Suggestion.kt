package ca.uqac.campuspause.model

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime

/*
 * F5 : « Où étudier maintenant ? ».
 * Un seul bouton propose les meilleurs lieux pour MAINTENANT, en combinant :
 *  - l'heure : le lieu doit être ouvert, et encore au moins 30 minutes ;
 *  - les préférences : on part des lieux qui respectent déjà les filtres choisis ;
 *  - la position : on garde les plus proches.
 */

/** Il ne sert à rien de proposer un lieu qui ferme dans 10 minutes. */
const val MINUTES_MINIMUM = 30L

/** Nombre de minutes avant la fermeture du lieu, ou null s'il est fermé en ce moment. */
fun minutesAvantFermeture(lieu: Lieu, maintenant: LocalDateTime): Long? {
    if (!estOuvert(lieu, maintenant)) return null
    val weekend = maintenant.dayOfWeek == DayOfWeek.SATURDAY ||
        maintenant.dayOfWeek == DayOfWeek.SUNDAY
    val fermeture = (if (weekend) lieu.fermetureWeekend else lieu.fermetureSemaine) ?: return null
    return Duration.between(maintenant.toLocalTime(), LocalTime.parse(fermeture)).toMinutes()
}

/**
 * Choisit au plus [combien] lieux : ouverts encore au moins 30 minutes, du plus proche au plus loin.
 * [distance] donne la distance d'un lieu en mètres (null si la position est inconnue) :
 * on la reçoit en paramètre pour pouvoir tester cette règle sans téléphone.
 */
fun suggerer(
    lieux: List<Lieu>,
    maintenant: LocalDateTime,
    distance: (Lieu) -> Float?,
    combien: Int = 3
): List<Lieu> =
    lieux
        .filter { lieu ->
            val minutes = minutesAvantFermeture(lieu, maintenant)
            minutes != null && minutes >= MINUTES_MINIMUM
        }
        .sortedBy { lieu -> distance(lieu) ?: Float.MAX_VALUE } // position inconnue : à la fin
        .take(combien)
