package ca.uqac.campuspause.ui.proposer

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.uqac.campuspause.CampusPauseApplication
import ca.uqac.campuspause.data.FournisseurPosition
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.data.StockagePhotos
import ca.uqac.campuspause.model.CENTRE_CAMPUS
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.erreurNouveauLieu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * F9 : le ViewModel du formulaire « Proposer un lieu ».
 * L'état du formulaire est gardé ici (et pas dans l'écran) parce qu'il est validé
 * puis enregistré : c'est de la logique, pas seulement de l'affichage.
 */
class ProposerViewModel(
    private val repository: LieuxRepository,
    private val stockagePhotos: StockagePhotos,
    fournisseurPosition: FournisseurPosition
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProposerUiState())
    val uiState: StateFlow<ProposerUiState> = _uiState.asStateFlow()

    init {
        // La position est remplie automatiquement, sans rien taper (critère de la proposition).
        fournisseurPosition.demanderPosition { position ->
            _uiState.update { it.copy(position = position) }
        }
    }

    /**
     * Une seule fonction pour tous les champs : l'écran dit comment changer l'état,
     * par exemple modifier { it.copy(nom = "Salle 2") }. On efface l'erreur à chaque saisie.
     */
    fun modifier(changement: (ProposerUiState) -> ProposerUiState) {
        _uiState.update { etat -> changement(etat).copy(erreur = null) }
    }

    /** La photo vient d'être prise : on l'écrit dans un fichier, hors du fil principal. */
    fun photoPrise(photo: Bitmap) {
        viewModelScope.launch {
            val chemin = withContext(Dispatchers.IO) { stockagePhotos.enregistrer(photo) }
            _uiState.update { it.copy(photo = chemin) }
        }
    }

    /** Vérifie le formulaire, puis enregistre le lieu dans la base. */
    fun enregistrer() {
        val etat = _uiState.value
        val erreur = erreurNouveauLieu(etat.nom, etat.ouverture, etat.fermeture)
        if (erreur != null) {
            _uiState.update { it.copy(erreur = erreur) }
            return
        }
        val position = etat.position ?: CENTRE_CAMPUS
        val lieu = Lieu(
            id = 0, // le Repository choisit le vrai identifiant
            nom = etat.nom.trim(),
            pavillon = etat.pavillon.trim().ifEmpty { "Pavillon à préciser" },
            etage = etat.etage.trim().ifEmpty { "Étage à préciser" },
            reperes = etat.reperes.trim().ifEmpty { "Pas encore de repères" },
            latitude = position.latitude,
            longitude = position.longitude,
            calme = etat.calme,
            prises = etat.prises,
            groupe = etat.groupe,
            microOndes = etat.microOndes,
            ouvertureSemaine = etat.ouverture,
            fermetureSemaine = etat.fermeture,
            ouvertureWeekend = if (etat.ouvertWeekend) etat.ouverture else null,
            fermetureWeekend = if (etat.ouvertWeekend) etat.fermeture else null,
            photo = etat.photo
        )
        viewModelScope.launch {
            repository.ajouterLieu(lieu)
            _uiState.update { it.copy(enregistre = true) } // l'écran revient alors à la liste
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as CampusPauseApplication
                ProposerViewModel(
                    application.container.lieuxRepository,
                    application.container.stockagePhotos,
                    application.container.fournisseurPosition
                )
            }
        }
    }
}
