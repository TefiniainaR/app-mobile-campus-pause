package ca.uqac.campuspause.ui.lieux

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.campuspause.data.LieuxDeDepart
import ca.uqac.campuspause.model.Filtre
import ca.uqac.campuspause.model.minutesAPied
import ca.uqac.campuspause.ui.composants.BadgeOuverture
import ca.uqac.campuspause.ui.theme.CampusPauseTheme

/** La « Route » : connaît le ViewModel, observe son état et le passe à l'écran (fiche C, 7.4). */
@Composable
fun LieuxRoute(
    onLieuClick: (Long) -> Unit,
    onCarteClick: () -> Unit,
    vm: LieuxViewModel = viewModel(factory = LieuxViewModel.Factory)
) {
    val etat by vm.uiState.collectAsStateWithLifecycle()

    // Fenêtre Android « Autoriser la localisation ? ». La réponse arrive dans ce callback.
    val demandePermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { reponses ->
        if (reponses.values.any { it }) vm.actualiserPosition()
        // Si l'utilisateur refuse, l'application fonctionne quand même (lieux triés par nom).
    }

    // Effet lancé une fois, à l'affichage de l'écran (fiche B : LaunchedEffect, pas dans le corps).
    LaunchedEffect(Unit) {
        if (vm.positionAutorisee()) {
            vm.actualiserPosition()
        } else {
            demandePermission.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    LieuxScreen(
        etat = etat,
        onFiltreClick = vm::basculerFiltre,
        onLieuClick = onLieuClick,
        onCarteClick = onCarteClick
    )
}

/**
 * L'écran, sans état : il reçoit des valeurs et des callbacks (état vers le bas,
 * événements vers le haut). Il ne connaît ni le Repository ni la navigation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LieuxScreen(
    etat: LieuxUiState,
    onFiltreClick: (Filtre) -> Unit,
    onLieuClick: (Long) -> Unit,
    onCarteClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Où étudier ?") },
                actions = {
                    IconButton(onClick = onCarteClick) {
                        Icon(Icons.Filled.Place, contentDescription = "Voir la carte")
                    }
                }
            )
        }
    ) { marges ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(marges)
        ) {
            BarreFiltres(filtresChoisis = etat.filtres, onFiltreClick = onFiltreClick)

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    etat.chargement -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    etat.lignes.isEmpty() -> Text(
                        "Aucun lieu ne correspond à ces filtres",
                        Modifier.align(Alignment.Center)
                    )
                    else -> LazyVerticalGrid(
                        // Téléphone : 1 colonne. Tablette : 2 ou 3 colonnes, selon la largeur.
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = etat.lignes, key = { it.lieu.id }) { ligne ->
                            CarteLieu(ligne = ligne, onClick = { onLieuClick(ligne.lieu.id) })
                        }
                    }
                }
            }
        }
    }
}

/** F2 : une rangée de filtres qui défile horizontalement. */
@Composable
fun BarreFiltres(filtresChoisis: Set<Filtre>, onFiltreClick: (Filtre) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Filtre.entries.forEach { filtre ->
            FilterChip(
                selected = filtre in filtresChoisis,
                onClick = { onFiltreClick(filtre) },
                label = { Text(filtre.libelle) }
            )
        }
    }
}

/** Un lieu dans la liste ; toute la carte est cliquable. */
@Composable
fun CarteLieu(ligne: LieuLigne, onClick: () -> Unit) {
    val lieu = ligne.lieu
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(lieu.nom, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (lieu.favori) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = "Favori",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text("${lieu.pavillon} · ${lieu.etage}", style = MaterialTheme.typography.bodyMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BadgeOuverture(ouvert = ligne.ouvert)
                if (ligne.distanceMetres != null) {
                    Text("${minutesAPied(ligne.distanceMetres)} min à pied", style = MaterialTheme.typography.bodyMedium)
                }
            }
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
    val lignes = LieuxDeDepart.lieux.map { LieuLigne(lieu = it, ouvert = it.id % 2 == 0L) }
    CampusPauseTheme {
        LieuxScreen(
            etat = LieuxUiState(lignes = lignes, filtres = setOf(Filtre.CALME), chargement = false),
            onFiltreClick = {},
            onLieuClick = {},
            onCarteClick = {}
        )
    }
}
