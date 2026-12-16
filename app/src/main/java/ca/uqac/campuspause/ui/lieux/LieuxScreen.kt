package ca.uqac.campuspause.ui.lieux

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.campuspause.R
import ca.uqac.campuspause.data.LieuxDeDepart
import ca.uqac.campuspause.model.Filtre
import ca.uqac.campuspause.model.minutesAPied
import ca.uqac.campuspause.ui.composants.BadgeOuverture
import ca.uqac.campuspause.ui.composants.Etiquette
import ca.uqac.campuspause.ui.theme.CampusPauseTheme

/** La « Route » : connaît le ViewModel, observe son état et le passe à l'écran (fiche C, 7.4). */
@Composable
fun LieuxRoute(
    onLieuClick: (Long) -> Unit,
    onCarteClick: () -> Unit,
    onProposerClick: () -> Unit,
    onSessionClick: (Long) -> Unit,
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
        onCarteClick = onCarteClick,
        onProposerClick = onProposerClick,
        onSessionClick = onSessionClick
    )
}

/**
 * L'écran, sans état : il reçoit des valeurs et des callbacks (état vers le bas,
 * événements vers le haut). Il ne connaît ni le Repository ni la navigation.
 */
@Composable
fun LieuxScreen(
    etat: LieuxUiState,
    onFiltreClick: (Filtre) -> Unit,
    onLieuClick: (Long) -> Unit,
    onCarteClick: () -> Unit,
    onProposerClick: () -> Unit,
    onSessionClick: (Long) -> Unit
) {
    // F5 : la fenêtre des suggestions est-elle ouverte ? (état d'interface, gardé ici)
    var afficherSuggestions by rememberSaveable { mutableStateOf(false) }

    if (afficherSuggestions) {
        DialogueSuggestions(
            suggestions = etat.suggestions,
            onLieuClick = { id ->
                afficherSuggestions = false
                onLieuClick(id)
            },
            onFermer = { afficherSuggestions = false }
        )
    }

    // Une Box superpose : la liste en dessous, le bouton « Proposer un lieu » par-dessus (F9).
    Box(modifier = Modifier.fillMaxSize()) {
        // Pas de TopAppBar ici : on dessine notre propre en-tête vert (voir EnTeteListe).
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            EnTeteListe(
                etat = etat,
                onCarteClick = onCarteClick,
                onSuggestionClick = { afficherSuggestions = true }
            )
            BarreFiltres(filtresChoisis = etat.filtres, onFiltreClick = onFiltreClick)
            // F10 : une session est commencée ? Un bandeau pour y revenir.
            val session = etat.session
            if (session != null) {
                BandeauSession(session = session, onClick = { onSessionClick(session.lieuId) })
            }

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
                        modifier = Modifier.navigationBarsPadding(), // ne pas passer sous la barre du bas
                        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 120.dp), // place pour le bouton
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = etat.lignes, key = { it.lieu.id }) { ligne ->
                            CarteLieu(ligne = ligne, onClick = { onLieuClick(ligne.lieu.id) })
                        }
                    }
                }
            }
        }

        // F9 : grand bouton vert foncé (couleur principale de l'app), bien visible et facile à toucher.
        ExtendedFloatingActionButton(
            onClick = onProposerClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            icon = { Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(28.dp)) },
            text = {
                Text(
                    "Proposer un lieu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp)
                .height(64.dp)
        )
    }
}

/** L'en-tête vert aux coins arrondis en bas : logo UQAC, titre, nombre de lieux, bouton carte. */
@Composable
fun EnTeteListe(etat: LieuxUiState, onCarteClick: () -> Unit, onSuggestionClick: () -> Unit) {
    val nombre = etat.lignes.size
    val positionConnue = etat.lignes.any { it.distanceMetres != null }
    val sousTitre = buildString {
        append(if (nombre <= 1) "$nombre lieu" else "$nombre lieux")
        if (positionConnue) append(" · du plus proche au plus loin")
    }

    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding() // ne pas passer sous l'heure et la batterie
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.logo_uqac),
                    contentDescription = "UQAC",
                    modifier = Modifier.height(24.dp)
                )
                Text(
                    "  |  CAMPUS PAUSE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                // Bouton rond blanc qui ouvre la carte (F1)
                FilledIconButton(
                    onClick = onCarteClick,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Filled.Place, contentDescription = "Voir la carte")
                }
            }
            Text(
                "Où étudier ?",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                // TalkBack annonce « titre » : on peut sauter d'un titre à l'autre.
                modifier = Modifier.semantics { heading() }
            )
            Text(
                sousTitre,
                style = MaterialTheme.typography.bodyMedium,
                // Quand on touche un filtre, TalkBack lit le nouveau nombre de lieux tout seul.
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            // F5 : un seul bouton pour la meilleure suggestion du moment.
            Button(
                onClick = onSuggestionClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Où étudier maintenant ?", fontWeight = FontWeight.Bold)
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Filtre.entries.forEach { filtre ->
            val choisi = filtre in filtresChoisis
            FilterChip(
                selected = choisi,
                onClick = { onFiltreClick(filtre) },
                label = { Text(filtre.libelle) },
                shape = RoundedCornerShape(50),
                // Une coche apparaît devant un filtre choisi.
                leadingIcon = if (choisi) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

/** Un lieu dans la liste ; toute la carte est cliquable. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CarteLieu(ligne: LieuLigne, onClick: () -> Unit) {
    val lieu = ligne.lieu
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // À gauche : nom, pavillon, pastilles. weight(1f) = prend toute la place restante.
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        lieu.nom,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (lieu.favori) {
                        Icon(
                            Icons.Filled.Favorite,
                            contentDescription = "Favori",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(16.dp)
                        )
                    }
                }
                Text(
                    "${lieu.pavillon} · ${lieu.etage}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // FlowRow : si la place manque, l'étiquette passe entière à la ligne suivante.
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BadgeOuverture(ouvert = ligne.ouvert)
                    lieu.etiquettes.forEach { Etiquette(it) }
                }
            }
            // À droite : le temps de marche dans un rond vert pâle (seulement si la position est connue).
            if (ligne.distanceMetres != null) {
                PastilleMinutes(minutes = minutesAPied(ligne.distanceMetres))
            }
        }
    }
}

/** F10 : « Session en cours · Bibliothèque · 18:42 », touchable pour revenir au minuteur. */
@Composable
fun BandeauSession(session: ResumeSession, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (session.enPause) "Session en pause" else "Session en cours",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(session.nomLieu, style = MaterialTheme.typography.bodyMedium)
            }
            Text(session.temps, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("Reprendre", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/** Le rond « 2 min » à droite de la carte d'un lieu. */
@Composable
fun PastilleMinutes(minutes: Int) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(56.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("$minutes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text("min", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LieuxScreenPreview() {
    val lignes = LieuxDeDepart.lieux.map { LieuLigne(lieu = it, ouvert = it.id % 2 == 0L, distanceMetres = it.id * 150f) }
    CampusPauseTheme {
        LieuxScreen(
            etat = LieuxUiState(lignes = lignes, filtres = setOf(Filtre.CALME), chargement = false),
            onFiltreClick = {},
            onLieuClick = {},
            onCarteClick = {},
            onProposerClick = {},
            onSessionClick = {}
        )
    }
}
