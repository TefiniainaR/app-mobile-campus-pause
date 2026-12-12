package ca.uqac.campuspause.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.uqac.campuspause.model.Niveau

/**
 * F8 (bonus) : l'affluence du moment, et trois boutons pour la signaler en un seul toucher.
 * Le texte (« Animé · signalé il y a 12 min ») est préparé par le ViewModel.
 */
@Composable
fun SectionAffluence(texteAffluence: String, onSignaler: (Niveau) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "AFFLUENCE",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Text(texteAffluence, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Text("Vous y êtes ? Dites aux autres comment c'est :", style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Niveau.entries : la liste des trois niveaux (Calme, Animé, Plein).
            Niveau.entries.forEach { niveau ->
                OutlinedButton(onClick = { onSignaler(niveau) }) {
                    Text(niveau.libelle)
                }
            }
        }
    }
}
