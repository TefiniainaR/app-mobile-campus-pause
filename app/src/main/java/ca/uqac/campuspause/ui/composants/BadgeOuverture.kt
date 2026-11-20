package ca.uqac.campuspause.ui.composants

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * F3 : petite pastille « Ouvert » (menthe) ou « Fermé » (rouge clair).
 * Le mot est écrit en toutes lettres : l'information ne repose pas seulement sur la couleur.
 */
@Composable
fun BadgeOuverture(ouvert: Boolean) {
    val couleurs = MaterialTheme.colorScheme
    Surface(
        color = if (ouvert) couleurs.tertiaryContainer else couleurs.errorContainer,
        contentColor = if (ouvert) couleurs.onTertiaryContainer else couleurs.onErrorContainer,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = if (ouvert) "Ouvert" else "Fermé",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
