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
import ca.uqac.campuspause.data.FournisseurPosition
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Position
import ca.uqac.campuspause.model.avisValide
import ca.uqac.campuspause.model.distanceMetres
import ca.uqac.campuspause.model.estOuvert
import ca.uqac.campuspause.model.minutesAPied
import ca.uqac.campuspause.model.noteMoyenne
import ca.uqac.campuspause.model.texteOuverture
import ca.uqac.campuspause.navigation.DetailLieu
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    private val repository: LieuxRepository,
    fournisseurPosition: FournisseurPosition
) : ViewModel() {

    private val lieuId: Long = savedStateHandle.toRoute<DetailLieu>().lieuId
    private val position = MutableStateFlow<Position?>(null)

    // Comme dans la liste : combine() recalcule la fiche quand le lieu, la position
    // OU les avis changent (trois sources).
    val uiState: StateFlow<DetailUiState> =
        combine(repository.lieu(lieuId), position, repository.avis(lieuId)) { lieu, maPosition, avis ->
            val maintenant = LocalDateTime.now()
            DetailUiState(
                lieu = lieu,
                ouvert = lieu != null && estOuvert(lieu, maintenant),
                texteOuverture = if (lieu != null) texteOuverture(lieu, maintenant) else "",
                minutesAPied = if (lieu != null && maPosition != null)
                    minutesAPied(distanceMetres(maPosition, lieu)) else null,
                avis = avis,
                noteMoyenne = noteMoyenne(avis),
                chargement = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )

    init {
        // La permission a déjà été demandée sur l'écran des lieux : sans elle, rien ne se passe.
        fournisseurPosition.demanderPosition { nouvellePosition ->
            position.value = nouvellePosition
        }
    }

    /** Intention de l'écran (F4) : ajouter ou retirer ce lieu des favoris. */
    fun basculerFavori() {
        val lieu = uiState.value.lieu ?: return
        viewModelScope.launch {
            repository.changerFavori(lieu.id, !lieu.favori)
        }
    }

    /**
     * F7 : intention de l'écran « publier un avis ».
     * Renvoie false si l'avis n'est pas valable (pas de note, commentaire trop long) :
     * l'écran peut alors garder le formulaire tel quel.
     */
    fun publierAvis(note: Int, commentaire: String): Boolean {
        if (!avisValide(note, commentaire)) return false
        viewModelScope.launch {
            repository.ajouterAvis(
                Avis(
                    lieuId = lieuId,
                    note = note,
                    commentaire = commentaire.trim(),
                    dateMillis = System.currentTimeMillis()
                )
            )
        }
        return true
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                DetailViewModel(
                    createSavedStateHandle(),
                    application.container.lieuxRepository,
                    application.container.fournisseurPosition
                )
            }
        }
    }
}
