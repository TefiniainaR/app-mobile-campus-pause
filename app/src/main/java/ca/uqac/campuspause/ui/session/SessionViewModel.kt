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
import ca.uqac.campuspause.data.EtatSession
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.data.SessionEnCours
import ca.uqac.campuspause.model.SessionEtude
import ca.uqac.campuspause.model.bilanSemaine
import ca.uqac.campuspause.model.formaterDuree
import ca.uqac.campuspause.model.peutDemarrerSession
import ca.uqac.campuspause.model.sessionAEnregistrer
import ca.uqac.campuspause.navigation.SessionEtudeRoute
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * F10 : le ViewModel de la session d'étude.
 * Le minuteur ne vit plus ici mais dans [SessionEnCours], partagé par toute l'application :
 * quitter l'écran ne l'arrête pas. Ce ViewModel ne fait que l'afficher et le piloter.
 */
class SessionViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LieuxRepository,
    private val session: SessionEnCours
) : ViewModel() {

    // Le lieu de la fiche d'où l'on vient. Si une session est déjà commencée ailleurs,
    // c'est elle qu'on affiche (une seule session à la fois).
    private val lieuIdDeLaFiche: Long = savedStateHandle.toRoute<SessionEtudeRoute>().lieuId

    // Trois sources combinées : les lieux (pour les noms), les sessions (pour le bilan) et la session en cours.
    val uiState: StateFlow<SessionUiState> =
        combine(repository.lieux, repository.sessions, session.etat) { lieux, sessions, etat ->
            val maintenant = LocalDateTime.now()
            val bilan = bilanSemaine(sessions, maintenant, ZoneId.systemDefault())
            val lieuId = etat.lieuId ?: lieuIdDeLaFiche
            val lieu = lieux.find { it.id == lieuId }
            versUiState(etat).copy(
                nomLieu = lieu?.nom ?: "",
                peutDemarrer = peutDemarrerSession(lieu, sessionCommencee = etat.lieuId != null, maintenant),
                bilan = bilan,
                nomLieuPrefere = lieux.find { it.id == bilan.lieuPrefereId }?.nom
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            // Dès le premier affichage, le vrai minuteur (et pas 25:00) si une session tourne déjà.
            initialValue = versUiState(session.etat.value)
        )

    private fun versUiState(etat: EtatSession) =
        SessionUiState(minuteur = etat.minuteur, enCours = etat.enCours, message = etat.message)

    fun demarrer() {
        if (!uiState.value.peutDemarrer) return // lieu fermé : on ne commence pas de session
        session.demarrer(lieuIdDeLaFiche, System.currentTimeMillis())
    }

    fun mettreEnPause() = session.mettreEnPause()

    /** Termine la session : l'enregistre si au moins une minute de travail, puis remet à zéro. */
    fun terminer() {
        val finie = session.terminer()
        val secondes = finie.minuteur.secondesTravaillees
        if (sessionAEnregistrer(secondes)) {
            val minutes = secondes / 60
            viewModelScope.launch {
                repository.ajouterSession(
                    SessionEtude(lieuId = finie.lieuId ?: lieuIdDeLaFiche, debutMillis = finie.debutMillis, minutes = minutes)
                )
            }
            session.afficher("Bravo : ${formaterDuree(minutes)} de travail enregistrées.")
        } else {
            session.afficher("Session trop courte : rien n'a été enregistré.")
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                SessionViewModel(
                    createSavedStateHandle(),
                    application.container.lieuxRepository,
                    application.container.sessionEnCours
                )
            }
        }
    }
}
