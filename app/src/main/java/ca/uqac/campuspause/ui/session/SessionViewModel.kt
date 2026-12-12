package ca.uqac.campuspause.ui.session

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import ca.uqac.campuspause.CampusPauseApplication
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.model.Minuteur
import ca.uqac.campuspause.model.SessionEtude
import ca.uqac.campuspause.model.bilanSemaine
import ca.uqac.campuspause.model.formaterDuree
import ca.uqac.campuspause.model.messageRappel
import ca.uqac.campuspause.model.sessionAEnregistrer
import ca.uqac.campuspause.model.tic
import ca.uqac.campuspause.navigation.SessionEtudeRoute
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * F10 : le ViewModel de la session d'étude.
 * Le minuteur vit ici, pas dans l'écran : il continue si l'on tourne l'appareil.
 */
class SessionViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LieuxRepository
) : ViewModel() {

    private val lieuId: Long = savedStateHandle.toRoute<SessionEtudeRoute>().lieuId

    private val minuteur = MutableStateFlow(Minuteur())
    private val enCours = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    private var tache: Job? = null      // la coroutine qui fait avancer le minuteur
    private var debutMillis: Long = 0L  // début de la session, pour le bilan

    // Cinq sources combinées : les lieux (pour les noms), les sessions (pour le bilan),
    // le minuteur, l'état en cours et le message.
    val uiState: StateFlow<SessionUiState> =
        combine(repository.lieux, repository.sessions, minuteur, enCours, message) { lieux, sessions, m, marche, msg ->
            val bilan = bilanSemaine(sessions, LocalDateTime.now(), ZoneId.systemDefault())
            SessionUiState(
                nomLieu = lieux.find { it.id == lieuId }?.nom ?: "",
                minuteur = m,
                enCours = marche,
                bilan = bilan,
                nomLieuPrefere = lieux.find { it.id == bilan.lieuPrefereId }?.nom,
                message = msg
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SessionUiState()
        )

    /** Lance (ou relance) le minuteur : une seconde de moins chaque seconde. */
    fun demarrer() {
        if (enCours.value) return
        if (minuteur.value.secondesTravaillees == 0) debutMillis = System.currentTimeMillis()
        enCours.value = true
        message.value = null
        tache = viewModelScope.launch {
            while (isActive) {
                delay(1_000)
                val avant = minuteur.value
                val apres = avant.tic()
                minuteur.value = apres
                // Rappel : la phase vient de changer (travail vers pause, ou l'inverse).
                if (apres.changements != avant.changements) message.value = messageRappel(apres.phase)
            }
        }
    }

    /** Met le minuteur en pause sans perdre le temps déjà fait. */
    fun mettreEnPause() {
        tache?.cancel()
        enCours.value = false
    }

    /** Termine la session : l'enregistre si au moins une minute de travail, puis remet à zéro. */
    fun terminer() {
        mettreEnPause()
        val secondes = minuteur.value.secondesTravaillees
        if (sessionAEnregistrer(secondes)) {
            val minutes = secondes / 60
            viewModelScope.launch {
                repository.ajouterSession(
                    SessionEtude(lieuId = lieuId, debutMillis = debutMillis, minutes = minutes)
                )
            }
            message.value = "Bravo : ${formaterDuree(minutes)} de travail enregistrées."
        } else {
            message.value = "Session trop courte : rien n'a été enregistré."
        }
        minuteur.update { Minuteur() }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                SessionViewModel(createSavedStateHandle(), application.container.lieuxRepository)
            }
        }
    }
}
