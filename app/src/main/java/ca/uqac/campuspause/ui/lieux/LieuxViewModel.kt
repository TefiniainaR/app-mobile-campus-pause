package ca.uqac.campuspause.ui.lieux

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.uqac.campuspause.CampusPauseApplication
import ca.uqac.campuspause.data.FournisseurPosition
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.data.SessionEnCours
import ca.uqac.campuspause.model.Filtre
import ca.uqac.campuspause.model.Position
import ca.uqac.campuspause.model.distanceMetres
import ca.uqac.campuspause.model.estOuvert
import ca.uqac.campuspause.model.filtrer
import ca.uqac.campuspause.model.formaterMinuteur
import ca.uqac.campuspause.model.suggerer
import java.time.LocalDateTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Prépare l'état de l'écran des lieux (fiche C, modules 6 et 7).
 * combine() fusionne quatre sources : les lieux du Repository, les filtres choisis,
 * la position et la session d'étude en cours (F10). Si l'une change, l'écran est recalculé (comme LivresViewModel, fiche D 4.1).
 */
class LieuxViewModel(
    private val repository: LieuxRepository,
    private val fournisseurPosition: FournisseurPosition,
    private val session: SessionEnCours
) : ViewModel() {

    private val filtres = MutableStateFlow<Set<Filtre>>(emptySet())
    private val position = MutableStateFlow<Position?>(null)

    val uiState: StateFlow<LieuxUiState> =
        combine(repository.lieux, filtres, position, session.etat) { lieux, filtresChoisis, maPosition, etatSession ->
            val maintenant = LocalDateTime.now()
            val lieuxFiltres = filtrer(lieux, filtresChoisis, maintenant)
            val lignes = lieuxFiltres
                .map { lieu ->
                    LieuLigne(
                        lieu = lieu,
                        ouvert = estOuvert(lieu, maintenant),
                        distanceMetres = maPosition?.let { distanceMetres(it, lieu) }
                    )
                }
                .sortedBy { it.distanceMetres ?: 0f } // du plus proche au plus loin
            // F5 : parmi les lieux filtrés, les meilleurs pour maintenant.
            val choisis = suggerer(lieuxFiltres, maintenant, distance = { lieu ->
                maPosition?.let { distanceMetres(it, lieu) }
            })
            val suggestions = choisis.mapNotNull { lieu -> lignes.find { it.lieu.id == lieu.id } }
            LieuxUiState(
                lignes = lignes,
                filtres = filtresChoisis,
                suggestions = suggestions,
                chargement = false,
                session = etatSession.lieuId?.let { id ->
                    ResumeSession(
                        lieuId = id,
                        nomLieu = lieux.find { it.id == id }?.nom ?: "",
                        temps = formaterMinuteur(etatSession.minuteur.secondesRestantes),
                        enPause = !etatSession.enCours
                    )
                }
            )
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

    fun positionAutorisee(): Boolean = fournisseurPosition.estAutorise()

    /** Demande la position ; à son arrivée, combine() recalcule les distances et le tri. */
    fun actualiserPosition() {
        fournisseurPosition.demanderPosition { nouvellePosition ->
            position.value = nouvellePosition
        }
    }

    companion object {
        /** viewModel() seul ne sait pas passer le Repository : il faut une Factory (fiche C, 7.4). */
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                LieuxViewModel(
                    application.container.lieuxRepository,
                    application.container.fournisseurPosition,
                    application.container.sessionEnCours
                )
            }
        }
    }
}
