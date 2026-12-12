package ca.uqac.campuspause.model

import java.time.LocalTime

/*
 * F9 : proposer un nouveau lieu.
 * Les règles de validation sont ici, sans Android, pour pouvoir les tester.
 */

/** Position utilisée quand celle de l'étudiant est inconnue : le centre du campus. */
val CENTRE_CAMPUS = Position(latitude = 48.4197, longitude = -71.0526)

/** Une heure valable s'écrit « HH:MM » sur 24 heures, par exemple « 08:30 » ou « 22:00 ». */
fun heureValide(texte: String): Boolean = Regex("^([01][0-9]|2[0-3]):[0-5][0-9]$").matches(texte)

/**
 * Vérifie le formulaire. Renvoie le message d'erreur à afficher, ou null si tout est bon.
 * Le nom est obligatoire ; les heures doivent être au bon format, et l'ouverture avant la fermeture.
 */
fun erreurNouveauLieu(nom: String, ouverture: String, fermeture: String): String? = when {
    nom.isBlank() -> "Donnez un nom au lieu."
    !heureValide(ouverture) || !heureValide(fermeture) -> "Écrivez les heures comme 08:00."
    LocalTime.parse(ouverture) >= LocalTime.parse(fermeture) -> "L'ouverture doit être avant la fermeture."
    else -> null
}
