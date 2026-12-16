package ca.uqac.campuspause.ui.session

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.campuspause.model.OBJECTIF_MINUTES_SEMAINE
import ca.uqac.campuspause.model.Phase
import ca.uqac.campuspause.model.formaterDuree
import ca.uqac.campuspause.model.formaterMinuteur

/**
 * F10 : la Route branche le ViewModel, la vibration et l'écran allumé.
 * Quitter cet écran n'arrête pas le minuteur : on le retrouve par le bandeau de la liste
 * ou par « Étudier ici ».
 */
@Composable
fun SessionRoute(
    onRetour: () -> Unit,
    vm: SessionViewModel = viewModel(factory = SessionViewModel.Factory)
) {
    val etat by vm.uiState.collectAsStateWithLifecycle()

    // Rappel de pause : une vibration à chaque changement de phase (aucune permission nécessaire).
    val vibration = LocalHapticFeedback.current
    // On retient le dernier changement déjà vu : en revenant sur l'écran, on ne vibre pas pour un ancien.
    var dejaVu by remember { mutableIntStateOf(etat.minuteur.changements) }
    LaunchedEffect(etat.minuteur.changements) {
        if (etat.minuteur.changements > dejaVu) vibration.performHapticFeedback(HapticFeedbackType.LongPress)
        dejaVu = etat.minuteur.changements
    }

    // Tant que le minuteur tourne, l'écran ne s'éteint pas. À la sortie, on remet comme avant.
    val vue = LocalView.current
    DisposableEffect(etat.enCours) {
        vue.keepScreenOn = etat.enCours
        onDispose { vue.keepScreenOn = false }
    }

    SessionScreen(
        etat = etat,
        onDemarrer = vm::demarrer,
        onPause = vm::mettreEnPause,
        onTerminer = vm::terminer,
        onRetour = onRetour
    )
}

/** F10 : l'écran de la session, sans état propre. */
@Composable
fun SessionScreen(
    etat: SessionUiState,
    onDemarrer: () -> Unit,
    onPause: () -> Unit,
    onTerminer: () -> Unit,
    onRetour: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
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
                Column {
                    Text(
                        "Session d'étude",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(etat.nomLieu, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Le minuteur
            val enTravail = etat.minuteur.phase == Phase.TRAVAIL
            Text(
                etat.minuteur.phase.libelle.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (enTravail) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
            Text(
                formaterMinuteur(etat.minuteur.secondesRestantes),
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "Travail fait : ${formaterDuree(etat.minuteur.secondesTravaillees / 60)}",
                style = MaterialTheme.typography.bodyMedium
            )

            // Le rappel de pause (et le message de fin), relu par TalkBack quand il change.
            val message = etat.message
            if (message != null) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (etat.enCours) {
                    OutlinedButton(onClick = onPause) { Text("Pause") }
                } else {
                    Button(onClick = onDemarrer, enabled = etat.peutDemarrer) {
                        Text(if (etat.minuteur.secondesTravaillees == 0) "Démarrer" else "Reprendre")
                    }
                }
                OutlinedButton(
                    onClick = onTerminer,
                    enabled = etat.minuteur.secondesTravaillees > 0
                ) { Text("Terminer") }
            }
            if (!etat.peutDemarrer) {
                Text(
                    "Ce lieu est fermé pour l'instant : choisissez un lieu ouvert pour étudier.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Text(
                "Touchez « Terminer » pour enregistrer la session dans votre bilan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            CarteBilan(etat)
        }
    }
}

/** Le bilan de la semaine : temps, nombre de sessions, objectif et lieu préféré. */
@Composable
private fun CarteBilan(etat: SessionUiState) {
    val bilan = etat.bilan
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "CETTE SEMAINE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                "${formaterDuree(bilan.totalMinutes)} en ${bilan.nombreSessions} session(s)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            LinearProgressIndicator(
                progress = { bilan.progression },
                modifier = Modifier.fillMaxWidth()
            )
            val reste = OBJECTIF_MINUTES_SEMAINE - bilan.totalMinutes
            Text(
                if (reste <= 0) "Objectif de ${formaterDuree(OBJECTIF_MINUTES_SEMAINE)} atteint, bravo !"
                else "Encore ${formaterDuree(reste)} pour atteindre l'objectif de ${formaterDuree(OBJECTIF_MINUTES_SEMAINE)}.",
                style = MaterialTheme.typography.bodyMedium
            )
            val prefere = etat.nomLieuPrefere
            if (prefere != null) {
                Text("Votre lieu préféré : $prefere", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
