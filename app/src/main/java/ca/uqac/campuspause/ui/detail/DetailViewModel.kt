package ca.uqac.campuspause.ui.detail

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
import ca.uqac.campuspause.model.estOuvert
import ca.uqac.campuspause.navigation.DetailLieu
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * Prépare la fiche d'un lieu (F3).
 * La navigation ne transmet que l'identifiant du lieu (fiche D, 2.3) :
 * le ViewModel le lit dans SavedStateHandle, puis relit le lieu dans le Repository.
 */
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LieuxRepository
) : ViewModel() {

    private val lieuId: Long = savedStateHandle.toRoute<DetailLieu>().lieuId

    val uiState: StateFlow<DetailUiState> = repository.lieu(lieuId)
        .map { lieu ->
            DetailUiState(
                lieu = lieu,
                ouvert = lieu != null && estOuvert(lieu, LocalDateTime.now()),
                chargement = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )

    /** Intention de l'écran (F4) : ajouter ou retirer ce lieu des favoris. */
    fun basculerFavori() {
        val lieu = uiState.value.lieu ?: return
        viewModelScope.launch {
            repository.changerFavori(lieu.id, !lieu.favori)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                DetailViewModel(createSavedStateHandle(), application.container.lieuxRepository)
            }
        }
    }
}
