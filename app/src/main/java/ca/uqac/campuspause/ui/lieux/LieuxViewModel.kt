package ca.uqac.campuspause.ui.lieux

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.uqac.campuspause.CampusPauseApplication
import ca.uqac.campuspause.data.LieuxRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Prépare l'état de l'écran des lieux (fiche C, modules 6 et 7).
 * Il observe le Repository et transforme la liste en LieuxUiState.
 */
class LieuxViewModel(repository: LieuxRepository) : ViewModel() {

    val uiState: StateFlow<LieuxUiState> = repository.lieux
        .map { lieux -> LieuxUiState(lieux = lieux, chargement = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LieuxUiState() // premier affichage : « chargement »
        )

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
