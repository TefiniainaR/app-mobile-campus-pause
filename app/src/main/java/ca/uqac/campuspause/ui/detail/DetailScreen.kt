package ca.uqac.campuspause.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.campuspause.data.LieuxDeDepart
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.Niveau
import ca.uqac.campuspause.ui.composants.BadgeOuverture
import ca.uqac.campuspause.ui.composants.Etiquette
import ca.uqac.campuspause.ui.composants.PhotoLieu
import ca.uqac.campuspause.ui.theme.CampusPauseTheme

@Composable
fun DetailRoute(
    onRetour: () -> Unit,
    onEtudierClick: (Long) -> Unit,
    vm: DetailViewModel = viewModel(factory = DetailViewModel.Factory)
) {
    val etat by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current // nécessaire pour lancer une autre application (F6)
    DetailScreen(
        etat = etat,
        onRetour = onRetour,
        onFavoriClick = vm::basculerFavori,
        onYAllerClick = { lieu -> ouvrirItineraire(context, lieu) },
        onPublierAvis = vm::publierAvis,
        onSignaler = vm::signaler,
        onEtudierClick = onEtudierClick
    )
}

/** F3 : la fiche d'un lieu. */
@Composable
fun DetailScreen(
    etat: DetailUiState,
    onRetour: () -> Unit,
    onFavoriClick: () -> Unit,
    onYAllerClick: (Lieu) -> Unit,
    onPublierAvis: (note: Int, commentaire: String) -> Boolean,
    onSignaler: (Niveau) -> Unit,
    onEtudierClick: (Long) -> Unit
) {
    // Pas de TopAppBar : l'en-tête vert (EnTeteFiche) contient le retour et le cœur.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EnTeteFiche(
            etat = etat,
            onRetour = onRetour,
            onFavoriClick = onFavoriClick
        )
        Box(modifier = Modifier.fillMaxSize()) {
            val lieu = etat.lieu
            when {
                etat.chargement -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                lieu == null -> Text("Lieu introuvable", Modifier.align(Alignment.Center))
                else -> ContenuFiche(
                    lieu = lieu,
                    etat = etat,
                    onYAllerClick = { onYAllerClick(lieu) },
                    onPublierAvis = onPublierAvis,
                    onSignaler = onSignaler,
                    onEtudierClick = { onEtudierClick(lieu.id) }
                )
            }
        }
    }
}

/**
 * Le bloc vert du haut : bouton retour, cœur (F4), nom du lieu, badge Ouvert/Fermé,
 * « Ouvert jusqu'à… » et le temps de marche.
 */
@Composable
fun EnTeteFiche(etat: DetailUiState, onRetour: () -> Unit, onFavoriClick: () -> Unit) {
    val lieu = etat.lieu
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Bouton retour : rond blanc transparent
                FilledIconButton(
                    onClick = onRetour,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Spacer(Modifier.weight(1f)) // pousse le cœur tout à droite
                if (lieu != null) {
                    // F4 : cœur plein = favori, cœur vide = pas favori.
                    FilledIconButton(
                        onClick = onFavoriClick,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = if (lieu.favori) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (lieu.favori) "Retirer des favoris" else "Ajouter aux favoris"
                        )
                    }
                }
            }
            if (lieu != null) {
                Text(
                    lieu.nom,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BadgeOuverture(ouvert = etat.ouvert)
                    Text(etat.texteOuverture, style = MaterialTheme.typography.bodyMedium)
                }
                // Le temps de marche, seulement si la position est connue.
                if (etat.minutesAPied != null) {
                    Text(
                        "${etat.minutesAPied} min à pied",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContenuFiche(
    lieu: Lieu,
    etat: DetailUiState,
    onYAllerClick: () -> Unit,
    onPublierAvis: (note: Int, commentaire: String) -> Boolean,
    onSignaler: (Niveau) -> Unit,
    onEtudierClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // F9 : la photo du lieu, s'il en a une (lieux proposés par les étudiants).
        val photo = lieu.photo
        if (photo != null) PhotoLieu(chemin = photo, description = "Photo de ${lieu.nom}")
        // FlowRow : si la place manque, l'étiquette passe entière à la ligne suivante.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            lieu.etiquettes.forEach { Etiquette(it) }
        }
        Tuile(titre = "OÙ", texte = "${lieu.pavillon}, ${lieu.etage}")
        Tuile(titre = "COMMENT LE TROUVER", texte = lieu.reperes)
        // F6 : ouvre l'itinéraire à pied dans l'application de cartes.
        Button(onClick = onYAllerClick, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.Place, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Y aller à pied")
        }
        // F10 : lancer une session d'étude dans ce lieu, seulement s'il est ouvert.
        OutlinedButton(
            onClick = onEtudierClick,
            enabled = etat.ouvert,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Étudier ici : lancer une session")
        }
        if (!etat.ouvert) {
            Text(
                "Ce lieu est fermé : la session d'étude sera possible à son ouverture.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // Les deux horaires côte à côte, sur fond vert pâle.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tuile(
                titre = "LUN. À VEN.",
                texte = "${lieu.ouvertureSemaine} – ${lieu.fermetureSemaine}",
                horaire = true,
                modifier = Modifier.weight(1f)
            )
            Tuile(
                titre = "SAM. ET DIM.",
                texte = if (lieu.ouvertureWeekend == null || lieu.fermetureWeekend == null) "Fermé"
                else "${lieu.ouvertureWeekend} – ${lieu.fermetureWeekend}",
                horaire = true,
                modifier = Modifier.weight(1f)
            )
        }
        // F8 : l'affluence du moment.
        SectionAffluence(texteAffluence = etat.texteAffluence, onSignaler = onSignaler)
        // F7 : les avis des étudiants.
        SectionAvis(avis = etat.avis, noteMoyenne = etat.noteMoyenne, onPublier = onPublierAvis)
    }
}

/**
 * Une tuile : un petit titre en majuscules et son texte.
 * Tuile blanche bordée pour les informations, vert pâle (horaire = true) pour les horaires.
 */
@Composable
fun Tuile(titre: String, texte: String, modifier: Modifier = Modifier, horaire: Boolean = false) {
    val couleurs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (horaire) couleurs.secondaryContainer else couleurs.surface,
        contentColor = if (horaire) couleurs.onSecondaryContainer else couleurs.onSurface,
        border = if (horaire) null else BorderStroke(1.dp, couleurs.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(titre, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Text(
                texte,
                style = if (horaire) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
                fontWeight = if (horaire) FontWeight.ExtraBold else FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    CampusPauseTheme {
        DetailScreen(
            etat = DetailUiState(
                lieu = LieuxDeDepart.lieux.first(),
                ouvert = true,
                texteOuverture = "Ouvert jusqu'à 21:00",
                minutesAPied = 3,
                chargement = false
            ),
            onRetour = {},
            onFavoriClick = {},
            onYAllerClick = {},
            onPublierAvis = { _, _ -> true },
            onSignaler = {},
            onEtudierClick = {}
        )
    }
}
