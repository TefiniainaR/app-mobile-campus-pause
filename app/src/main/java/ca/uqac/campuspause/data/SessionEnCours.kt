package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Minuteur
import ca.uqac.campuspause.model.messageRappel
import ca.uqac.campuspause.model.tic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** F10 : où en est la session d'étude commencée (une seule à la fois). */
data class EtatSession(
    val lieuId: Long? = null,           // null = aucune session commencée
    val debutMillis: Long = 0L,         // début de la session, pour le bilan
    val minuteur: Minuteur = Minuteur(),
    val enCours: Boolean = false,       // le minuteur tourne-t-il ?
    val message: String? = null         // rappel de pause, ou « session enregistrée »
)

/**
 * F10 : le minuteur de la session, partagé par toute l'application.
 *
 * Avant, le minuteur vivait dans SessionViewModel : en quittant l'écran, le ViewModel
 * était détruit et la session perdue. Maintenant il vit ici, créé une seule fois par
 * AppContainer (comme le Repository). On peut quitter l'écran et revenir : le minuteur
 * a continué. [scope] est une portée qui dure autant que l'application.
 */
class SessionEnCours(private val scope: CoroutineScope) {

    private val _etat = MutableStateFlow(EtatSession())
    val etat: StateFlow<EtatSession> = _etat.asStateFlow()

    private var tache: Job? = null  // la coroutine qui fait avancer le minuteur

    /** Lance (ou relance) le minuteur. Le lieu n'est retenu qu'au tout début de la session. */
    fun demarrer(lieuId: Long, maintenantMillis: Long) {
        if (_etat.value.enCours) return
        _etat.update { actuel ->
            val nouvelle = actuel.lieuId == null
            actuel.copy(
                lieuId = if (nouvelle) lieuId else actuel.lieuId,
                debutMillis = if (nouvelle) maintenantMillis else actuel.debutMillis,
                enCours = true,
                message = null
            )
        }
        tache = scope.launch {
            while (isActive) {
                delay(1_000)
                avancer()
            }
        }
    }

    /** Une seconde de plus. Si la phase change, on prépare le rappel. */
    fun avancer() {
        _etat.update { actuel ->
            val apres = actuel.minuteur.tic()
            val rappel = if (apres.changements != actuel.minuteur.changements) messageRappel(apres.phase) else actuel.message
            actuel.copy(minuteur = apres, message = rappel)
        }
    }

    /** Met le minuteur en pause sans perdre le temps déjà fait. */
    fun mettreEnPause() {
        tache?.cancel()
        tache = null
        _etat.update { it.copy(enCours = false) }
    }

    /** Arrête la session et remet tout à zéro. Renvoie la session finie, pour l'enregistrer. */
    fun terminer(): EtatSession {
        mettreEnPause()
        val finie = _etat.value
        _etat.value = EtatSession()
        return finie
    }

    /** Affiche un message sur l'écran de session (après « Terminer »). */
    fun afficher(message: String?) {
        _etat.update { it.copy(message = message) }
    }
}
