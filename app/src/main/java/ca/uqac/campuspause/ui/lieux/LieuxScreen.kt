package ca.uqac.campuspause.ui.lieux

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import ca.uqac.campuspause.ui.theme.CampusPauseTheme

/** La « Route » : connaît le ViewModel, observe son état et le passe à l'écran (fiche C, 7.4). */
@Composable
fun LieuxRoute(vm: LieuxViewModel = viewModel(factory = LieuxViewModel.Factory)) {
    val etat by vm.uiState.collectAsStateWithLifecycle()
    LieuxScreen(etat = etat)
}

/** L'écran, sans état : il affiche seulement ce qu'il reçoit (facile à prévisualiser). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LieuxScreen(etat: LieuxUiState) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Où étudier ?") }) }
    ) { marges ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(marges)
        ) {
            when {
                etat.chargement -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                etat.lieux.isEmpty() -> Text("Aucun lieu", Modifier.align(Alignment.Center))
                else -> LazyVerticalGrid(
                    // Téléphone : 1 colonne. Tablette : 2 ou 3 colonnes, selon la largeur.
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = etat.lieux, key = { it.id }) { lieu ->
                        CarteLieu(lieu)
                    }
                }
            }
        }
    }
}

/** Un lieu dans la liste. */
@Composable
fun CarteLieu(lieu: Lieu) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(lieu.nom, style = MaterialTheme.typography.titleMedium)
            Text("${lieu.pavillon} · ${lieu.etage}", style = MaterialTheme.typography.bodyMedium)
            if (lieu.etiquettes.isNotEmpty()) {
                Text(
                    lieu.etiquettes.joinToString(" · "),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LieuxScreenPreview() {
    CampusPauseTheme {
        LieuxScreen(LieuxUiState(lieux = LieuxDeDepart.lieux, chargement = false))
    }
}
