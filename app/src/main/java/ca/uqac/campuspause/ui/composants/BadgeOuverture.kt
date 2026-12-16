package ca.uqac.campuspause.ui.composants

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * F3 : petite pastille « Ouvert » (vert pâle, point vert) ou « Fermé » (gris, point gris).
 * Le mot est écrit en toutes lettres : l'information ne repose pas seulement sur la couleur.
 */
@Composable
fun BadgeOuverture(ouvert: Boolean) {
    val couleurs = MaterialTheme.colorScheme
    Surface(
        color = if (ouvert) couleurs.secondaryContainer else couleurs.surfaceVariant,
        contentColor = if (ouvert) couleurs.onSecondaryContainer else couleurs.onSurfaceVariant,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Le petit point de couleur
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (ouvert) couleurs.secondary else couleurs.outline, CircleShape)
            )
            Text(
                text = if (ouvert) "Ouvert" else "Fermé",
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
