package ca.uqac.campuspause.model

/**
 * F7 : un avis laissé sur un lieu (une note de 1 à 5 et un commentaire facultatif).
 * dateMillis : le moment où l'avis a été écrit, en millisecondes (System.currentTimeMillis()).
 */
data class Avis(
    val id: Long = 0,
    val lieuId: Long,
    val note: Int,
    val commentaire: String,
    val dateMillis: Long
)

/** Longueur maximale d'un commentaire. */
const val COMMENTAIRE_MAX = 280

/** Un avis est valable si la note est entre 1 et 5 et le commentaire pas trop long. */
fun avisValide(note: Int, commentaire: String): Boolean =
    note in 1..5 && commentaire.trim().length <= COMMENTAIRE_MAX

/** La moyenne des notes, ou null s'il n'y a encore aucun avis. */
fun noteMoyenne(avis: List<Avis>): Double? =
    if (avis.isEmpty()) null else avis.map { it.note }.average()
