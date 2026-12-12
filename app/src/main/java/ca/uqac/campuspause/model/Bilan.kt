package ca.uqac.campuspause.model

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/*
 * F10 : le bilan de la semaine, le volet « persuasif » de l'application.
 * Il montre le temps étudié depuis lundi et le compare à un objectif, pour donner envie de revenir.
 */

/** Une session d'étude terminée : où, quand, et combien de minutes de travail. */
data class SessionEtude(
    val id: Long = 0,
    val lieuId: Long,
    val debutMillis: Long,
    val minutes: Int
)

/** L'objectif de la semaine : 5 heures d'étude. */
const val OBJECTIF_MINUTES_SEMAINE = 300

/** Le résumé de la semaine en cours. */
data class Bilan(
    val totalMinutes: Int = 0,
    val nombreSessions: Int = 0,
    val lieuPrefereId: Long? = null // le lieu où l'on a le plus étudié, ou null
) {
    /** Part de l'objectif atteinte, entre 0 et 1 (pour la barre de progression). */
    val progression: Float
        get() = (totalMinutes.toFloat() / OBJECTIF_MINUTES_SEMAINE).coerceAtMost(1f)
}

/** Une session de moins d'une minute de travail n'est pas enregistrée. */
fun sessionAEnregistrer(secondesTravaillees: Int): Boolean = secondesTravaillees >= 60

/**
 * Le bilan des sessions de la semaine en cours (depuis lundi 0 h).
 * [zone] est le fuseau horaire : on le passe en paramètre pour que les tests donnent toujours
 * le même résultat, quel que soit l'appareil.
 */
fun bilanSemaine(sessions: List<SessionEtude>, maintenant: LocalDateTime, zone: ZoneId): Bilan {
    val lundi = maintenant.toLocalDate()
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .atStartOfDay()
    val cetteSemaine = sessions.filter { session ->
        val debut = LocalDateTime.ofInstant(Instant.ofEpochMilli(session.debutMillis), zone)
        !debut.isBefore(lundi)
    }
    val parLieu = cetteSemaine.groupBy { it.lieuId }.mapValues { (_, liste) -> liste.sumOf { it.minutes } }
    return Bilan(
        totalMinutes = cetteSemaine.sumOf { it.minutes },
        nombreSessions = cetteSemaine.size,
        lieuPrefereId = parLieu.maxByOrNull { it.value }?.key
    )
}

/** Affiche des minutes en heures : 135 devient « 2 h 15 ». */
fun formaterDuree(minutes: Int): String =
    if (minutes < 60) "$minutes min" else "${minutes / 60} h ${"%02d".format(minutes % 60)}"
