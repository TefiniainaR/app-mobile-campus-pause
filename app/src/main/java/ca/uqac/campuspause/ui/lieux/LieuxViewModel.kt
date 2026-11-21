package ca.uqac.campuspause.ui.lieux

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.uqac.campuspause.CampusPauseApplication
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.model.Filtre
import ca.uqac.campuspause.model.estOuvert
import ca.uqac.campuspause.model.filtrer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * Prépare l'état de l'écran des lieux (fiche C, modules 6 et 7).
 * combine() fusionne les lieux du Repository et les filtres choisis :
 * si l'un des deux change, l'écran est recalculé (comme LivresViewModel, fiche D 4.1).
 */
class LieuxViewModel(private val repository: LieuxRepository) : ViewModel() {

    private val filtres = MutableStateFlow<Set<Filtre>>(emptySet())

    val uiState: StateFlow<LieuxUiState> =
        combine(repository.lieux, filtres) { lieux, filtresChoisis ->
            val maintenant = LocalDateTime.now()
            val lignes = filtrer(lieux, filtresChoisis, maintenant).map { lieu ->
                LieuLigne(lieu = lieu, ouvert = estOuvert(lieu, maintenant))
            }
            LieuxUiState(lignes = lignes, filtres = filtresChoisis, chargement = false)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LieuxUiState() // premier affichage : « chargement »
        )

    init {
        // Coroutine liée au ViewModel : remplit la base au premier lancement.
        viewModelScope.launch { repository.initialiser() }
    }

    /** Intention de l'écran : cocher ou décocher un filtre. */
    fun basculerFiltre(filtre: Filtre) {
        filtres.update { actuels ->
            if (filtre in actuels) actuels - filtre else actuels + filtre
        }
    }

    companion object {
        /** viewModel() seul ne sait pas passer le Repository : il faut une Factory (fiche C, 7.4). */
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                LieuxViewModel(application.container.lieuxRepository)
            }
        }
    }
}
