package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.SessionEtude
import ca.uqac.campuspause.model.Signalement
import kotlinx.coroutines.flow.Flow

/**
 * Le contrat d'accès aux lieux (fiche D, module 8).
 * Les ViewModels dépendent de cette interface, pas de l'implémentation :
 * on peut passer d'une version en mémoire à Room sans toucher aux écrans.
 */
interface LieuxRepository {
    /** Tous les lieux ; le Flow réémet à chaque changement. */
    val lieux: Flow<List<Lieu>>

    /** Un seul lieu, retrouvé par son identifiant (null s'il n'existe pas). */
    fun lieu(id: Long): Flow<Lieu?>

    /** Prépare les données au lancement (avec Room : remplir la base si elle est vide). */
    suspend fun initialiser()

    /** F4 : ajoute (favori = true) ou retire (favori = false) un lieu des favoris. */
    suspend fun changerFavori(id: Long, favori: Boolean)

    /**
     * F9 : ajoute un lieu proposé par un étudiant. Le Repository choisit son identifiant
     * (l'id du lieu reçu est ignoré) et le renvoie.
     */
    suspend fun ajouterLieu(lieu: Lieu): Long

    /** F7 : les avis d'un lieu, du plus récent au plus ancien. */
    fun avis(lieuId: Long): Flow<List<Avis>>

    /** F7 : enregistre un nouvel avis. */
    suspend fun ajouterAvis(avis: Avis)

    /** F8 : les signalements d'affluence d'un lieu. */
    fun signalements(lieuId: Long): Flow<List<Signalement>>

    /** F8 : enregistre un signalement d'affluence. */
    suspend fun signaler(signalement: Signalement)

    /** F10 : toutes les sessions d'étude terminées. */
    val sessions: Flow<List<SessionEtude>>

    /** F10 : enregistre une session d'étude terminée. */
    suspend fun ajouterSession(session: SessionEtude)
}
