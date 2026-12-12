package ca.uqac.campuspause.ui.composants

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/**
 * F9 : affiche la photo d'un lieu à partir de son chemin sur l'appareil.
 * remember(chemin) : le fichier n'est lu qu'une fois, pas à chaque recomposition.
 */
@Composable
fun PhotoLieu(chemin: String, description: String, modifier: Modifier = Modifier) {
    val image = remember(chemin) { BitmapFactory.decodeFile(chemin)?.asImageBitmap() }
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = description,
            contentScale = ContentScale.Crop, // remplit le cadre en coupant les bords si besoin
            modifier = modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(18.dp))
        )
    }
}
