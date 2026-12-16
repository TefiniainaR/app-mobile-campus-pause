package ca.uqac.campuspause.ui.composants

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Une petite étiquette entourée d'un trait fin : « Calme », « Prises »… */
@Composable
fun Etiquette(texte: String) {
    Surface(
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(
            text = texte,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false, // jamais « Pris » + « e » à la ligne : le mot reste entier
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
