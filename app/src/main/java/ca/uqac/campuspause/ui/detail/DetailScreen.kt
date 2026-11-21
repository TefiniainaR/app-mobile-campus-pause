package ca.uqac.campuspause.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.campuspause.data.LieuxDeDepart
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.ui.composants.BadgeOuverture
import ca.uqac.campuspause.ui.theme.CampusPauseTheme

@Composable
fun DetailRoute(
    onRetour: () -> Unit,
    vm: DetailViewModel = viewModel(factory = DetailViewModel.Factory)
) {
    val etat by vm.uiState.collectAsStateWithLifecycle()
    DetailScreen(etat = etat, onRetour = onRetour, onFavoriClick = vm::basculerFavori)
}

/** F3 : la fiche d'un lieu. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(etat: DetailUiState, onRetour: () -> Unit, onFavoriClick: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(etat.lieu?.nom ?: "") },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    // F4 : cœur plein = favori, cœur vide = pas favori.
                    val favori = etat.lieu?.favori == true
                    IconButton(onClick = onFavoriClick) {
                        Icon(
                            imageVector = if (favori) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (favori) "Retirer des favoris" else "Ajouter aux favoris",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        }
    ) { marges ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(marges)
        ) {
            val lieu = etat.lieu
            when {
                etat.chargement -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                lieu == null -> Text("Lieu introuvable", Modifier.align(Alignment.Center))
                else -> ContenuFiche(lieu = lieu, ouvert = etat.ouvert)
            }
        }
    }
}

@Composable
fun ContenuFiche(lieu: Lieu, ouvert: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(lieu.nom, style = MaterialTheme.typography.headlineSmall)
        BadgeOuverture(ouvert = ouvert)
        if (lieu.etiquettes.isNotEmpty()) {
            Text(
                lieu.etiquettes.joinToString(" · "),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        HorizontalDivider()
        Information(titre = "Où", texte = "${lieu.pavillon}, ${lieu.etage}")
        Information(titre = "Comment le trouver", texte = lieu.reperes)
        HorizontalDivider()
        Information(
            titre = "Du lundi au vendredi",
            texte = "${lieu.ouvertureSemaine} à ${lieu.fermetureSemaine}"
        )
        Information(
            titre = "Samedi et dimanche",
            texte = if (lieu.ouvertureWeekend == null || lieu.fermetureWeekend == null) "Fermé"
            else "${lieu.ouvertureWeekend} à ${lieu.fermetureWeekend}"
        )
    }
}

/** Un petit titre et son texte, réutilisé plusieurs fois dans la fiche. */
@Composable
fun Information(titre: String, texte: String) {
    Column {
        Text(titre, style = MaterialTheme.typography.titleSmall)
        Text(texte, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    CampusPauseTheme {
        DetailScreen(
            etat = DetailUiState(lieu = LieuxDeDepart.lieux.first(), ouvert = true, chargement = false),
            onRetour = {},
            onFavoriClick = {}
        )
    }
}
