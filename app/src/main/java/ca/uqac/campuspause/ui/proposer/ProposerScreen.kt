package ca.uqac.campuspause.ui.proposer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.campuspause.ui.composants.PhotoLieu

/** F9 : la Route branche le ViewModel, l'appareil photo et la navigation. */
@Composable
fun ProposerRoute(
    onRetour: () -> Unit,
    vm: ProposerViewModel = viewModel(factory = ProposerViewModel.Factory)
) {
    val etat by vm.uiState.collectAsStateWithLifecycle()

    // Ouvre l'application Appareil photo ; la photo revient ici en petite image (Bitmap).
    // TakePicturePreview ne demande aucune permission : c'est l'appli photo qui prend la photo.
    val prendrePhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { photo ->
        if (photo != null) vm.photoPrise(photo) // null si l'utilisateur a annulé
    }

    // Une fois le lieu enregistré, on revient à la liste.
    LaunchedEffect(etat.enregistre) {
        if (etat.enregistre) onRetour()
    }

    ProposerScreen(
        etat = etat,
        onModifier = vm::modifier,
        onPhotoClick = { prendrePhoto.launch(null) },
        onEnregistrer = vm::enregistrer,
        onRetour = onRetour
    )
}

/** F9 : le formulaire, sans état propre : tout vient de etat, tout part par les callbacks. */
@Composable
fun ProposerScreen(
    etat: ProposerUiState,
    onModifier: ((ProposerUiState) -> ProposerUiState) -> Unit,
    onPhotoClick: () -> Unit,
    onEnregistrer: () -> Unit,
    onRetour: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // En-tête vert, comme les autres écrans.
        Surface(
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledIconButton(
                    onClick = onRetour,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color.White.copy(alpha = 0.2f),
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                }
                Text(
                    "Proposer un lieu",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.semantics { heading() }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = etat.nom,
                onValueChange = { texte -> onModifier { it.copy(nom = texte) } },
                label = { Text("Nom du lieu *") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = etat.pavillon,
                onValueChange = { texte -> onModifier { it.copy(pavillon = texte) } },
                label = { Text("Pavillon") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = etat.etage,
                onValueChange = { texte -> onModifier { it.copy(etage = texte) } },
                label = { Text("Étage") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = etat.reperes,
                onValueChange = { texte -> onModifier { it.copy(reperes = texte) } },
                label = { Text("Comment le trouver") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Caractéristiques", style = MaterialTheme.typography.titleSmall)
            CaseACocher("Calme", etat.calme) { coche -> onModifier { it.copy(calme = coche) } }
            CaseACocher("Prises", etat.prises) { coche -> onModifier { it.copy(prises = coche) } }
            CaseACocher("Travail en groupe", etat.groupe) { coche -> onModifier { it.copy(groupe = coche) } }
            CaseACocher("Micro-ondes", etat.microOndes) { coche -> onModifier { it.copy(microOndes = coche) } }

            Text("Horaires (du lundi au vendredi)", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = etat.ouverture,
                    onValueChange = { texte -> onModifier { it.copy(ouverture = texte) } },
                    label = { Text("Ouverture") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = etat.fermeture,
                    onValueChange = { texte -> onModifier { it.copy(fermeture = texte) } },
                    label = { Text("Fermeture") },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ouvert aussi le week-end", modifier = Modifier.weight(1f))
                Switch(
                    checked = etat.ouvertWeekend,
                    onCheckedChange = { coche -> onModifier { it.copy(ouvertWeekend = coche) } }
                )
            }

            // La position est remplie toute seule.
            val position = etat.position
            Text(
                if (position != null) "Position : votre position actuelle a été enregistrée."
                else "Position : inconnue pour l'instant ; le lieu sera placé au centre du campus.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // La photo, facultative.
            val photo = etat.photo
            if (photo != null) PhotoLieu(chemin = photo, description = "Photo du lieu proposé")
            OutlinedButton(onClick = onPhotoClick, modifier = Modifier.fillMaxWidth()) {
                Text(if (photo == null) "Prendre une photo" else "Reprendre la photo")
            }

            val erreur = etat.erreur
            if (erreur != null) {
                Text(erreur, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }

            Button(onClick = onEnregistrer, modifier = Modifier.fillMaxWidth()) {
                Text("Enregistrer le lieu")
            }
        }
    }
}

/**
 * Une case à cocher avec son texte. Toute la ligne est cliquable (toggleable),
 * et TalkBack la lit comme une seule case à cocher.
 */
@Composable
private fun CaseACocher(texte: String, coche: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = coche, role = Role.Checkbox, onValueChange = onChange)
    ) {
        Checkbox(checked = coche, onCheckedChange = null) // null : c'est la ligne qui réagit
        Spacer(Modifier.width(8.dp))
        Text(texte)
    }
}
