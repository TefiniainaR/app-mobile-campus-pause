package ca.uqac.campuspause.ui.lieux

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.uqac.campuspause.model.minutesAPied

/**
 * F5 : la fenêtre « Où étudier maintenant ? ».
 * Elle affiche au plus 3 lieux ouverts encore au moins 30 minutes, du plus proche au plus loin,
 * parmi ceux qui respectent les filtres choisis. Toucher un lieu ouvre sa fiche.
 */
@Composable
fun DialogueSuggestions(
    suggestions: List<LieuLigne>,
    onLieuClick: (Long) -> Unit,
    onFermer: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onFermer, // toucher à côté de la fenêtre la ferme aussi
        title = { Text("Où étudier maintenant ?") },
        text = {
            if (suggestions.isEmpty()) {
                Text(
                    "Aucun lieu ouvert encore au moins 30 minutes ne correspond à vos filtres. " +
                        "Essayez d'en retirer un."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    suggestions.forEachIndexed { rang, ligne ->
                        Card(
                            onClick = { onLieuClick(ligne.lieu.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(
                                    "${rang + 1}. ${ligne.lieu.nom}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                val distance = ligne.distanceMetres
                                Text(
                                    if (distance != null) "${minutesAPied(distance)} min à pied · ${ligne.lieu.pavillon}"
                                    else ligne.lieu.pavillon,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onFermer) { Text("Fermer") }
        }
    )
}
