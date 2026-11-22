package ca.uqac.campuspause.ui.carte

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.uqac.campuspause.CampusPauseApplication
import ca.uqac.campuspause.data.FournisseurPosition
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.model.Position
import ca.uqac.campuspause.model.estOuvert
import ca.uqac.campuspause.ui.lieux.LieuLigne
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDateTime

/** Prépare l'état de la carte (F1). Il observe le même Repository que la liste. */
class CarteViewModel(
    repository: LieuxRepository,
    fournisseurPosition: FournisseurPosition
) : ViewModel() {

    private val position = MutableStateFlow<Position?>(null)

    val uiState: StateFlow<CarteUiState> =
        combine(repository.lieux, position) { lieux, maPosition ->
            val maintenant = LocalDateTime.now()
            CarteUiState(
                lignes = lieux.map { LieuLigne(lieu = it, ouvert = estOuvert(it, maintenant)) },
                position = maPosition
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CarteUiState()
        )

    init {
        // La permission a déjà été demandée sur l'écran des lieux.
        fournisseurPosition.demanderPosition { nouvellePosition ->
            position.value = nouvellePosition
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                CarteViewModel(
                    application.container.lieuxRepository,
                    application.container.fournisseurPosition
                )
            }
        }
    }
}
