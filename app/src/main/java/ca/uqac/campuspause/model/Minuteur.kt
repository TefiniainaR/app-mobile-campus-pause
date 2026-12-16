package ca.uqac.campuspause.model

import java.time.LocalDateTime

/*
 * F10 : la session d'étude, avec la méthode « Pomodoro » :
 * 25 minutes de travail, puis 5 minutes de pause, et on recommence.
 * Le minuteur est une simple machine à états : à chaque seconde, tic() donne l'état suivant.
 * Aucune horloge ni Android ici : on peut tester des heures de session en quelques millisecondes.
 */

/** Les deux phases d'une session, avec leur durée en secondes. */
enum class Phase(val libelle: String, val dureeSecondes: Int) {
    TRAVAIL("Travail", 25 * 60),
    PAUSE("Pause", 5 * 60)
}

/** L'état du minuteur à un instant donné. */
data class Minuteur(
    val phase: Phase = Phase.TRAVAIL,
    val secondesRestantes: Int = Phase.TRAVAIL.dureeSecondes,
    val secondesTravaillees: Int = 0, // seules les phases de travail comptent dans le bilan
    val changements: Int = 0          // augmente à chaque passage travail ↔ pause (sert au rappel)
)

/** Une seconde passe. À la fin d'une phase, on passe à l'autre. */
fun Minuteur.tic(): Minuteur {
    val travaillees = if (phase == Phase.TRAVAIL) secondesTravaillees + 1 else secondesTravaillees
    val restantes = secondesRestantes - 1
    if (restantes > 0) return copy(secondesRestantes = restantes, secondesTravaillees = travaillees)

    val suivante = if (phase == Phase.TRAVAIL) Phase.PAUSE else Phase.TRAVAIL
    return Minuteur(
        phase = suivante,
        secondesRestantes = suivante.dureeSecondes,
        secondesTravaillees = travaillees,
        changements = changements + 1
    )
}

/** Affiche des secondes comme sur un minuteur : 1499 devient « 24:59 ». */
fun formaterMinuteur(secondes: Int): String = "%02d:%02d".format(secondes / 60, secondes % 60)

/** Le message de rappel affiché au début de chaque phase. */
fun messageRappel(phase: Phase): String = when (phase) {
    Phase.TRAVAIL -> "C'est reparti : 25 minutes de concentration."
    Phase.PAUSE -> "Pause ! Levez-vous, buvez de l'eau, reposez vos yeux."
}

/**
 * F10 : peut-on démarrer le minuteur ? Pas dans un lieu fermé.
 * Une session déjà commencée peut toujours reprendre (le lieu a pu fermer pendant la pause).
 */
fun peutDemarrerSession(lieu: Lieu?, sessionCommencee: Boolean, maintenant: LocalDateTime): Boolean =
    sessionCommencee || (lieu != null && estOuvert(lieu, maintenant))
