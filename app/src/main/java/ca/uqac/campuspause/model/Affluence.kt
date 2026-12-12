package ca.uqac.campuspause.model

/*
 * F8 (bonus) : signaler et voir l'affluence du moment.
 * Un étudiant sur place touche « Calme », « Animé » ou « Plein ».
 * Un signalement ne vaut que pendant 2 heures : après, il n'est plus affiché.
 */

/** Les trois niveaux d'affluence, avec le mot affiché. */
enum class Niveau(val libelle: String) {
    CALME("Calme"),
    ANIME("Animé"),
    PLEIN("Plein")
}

/** Un signalement d'affluence sur un lieu, à un moment donné (en millisecondes). */
data class Signalement(
    val id: Long = 0,
    val lieuId: Long,
    val niveau: Niveau,
    val dateMillis: Long
)

/** Durée pendant laquelle un signalement reste valable. */
const val VALIDITE_MINUTES = 120L

/** Le signalement le plus récent de moins de 2 heures, ou null s'il n'y en a pas. */
fun affluenceRecente(signalements: List<Signalement>, maintenantMillis: Long): Signalement? =
    signalements
        .filter { maintenantMillis - it.dateMillis <= VALIDITE_MINUTES * 60_000 }
        .maxByOrNull { it.dateMillis }

/** La phrase affichée dans la fiche, par exemple « Animé · signalé il y a 12 min ». */
fun texteAffluence(signalement: Signalement?, maintenantMillis: Long): String {
    if (signalement == null) return "Pas de signalement récent"
    val minutes = (maintenantMillis - signalement.dateMillis) / 60_000
    val quand = if (minutes < 1) "à l'instant" else "il y a $minutes min"
    return "${signalement.niveau.libelle} · signalé $quand"
}
