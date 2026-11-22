package ca.uqac.campuspause.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Couleurs inspirées du logo de l'UQAC (vert olive #92A55A), du noir et du blanc.
// Le vert du logo est trop clair pour y écrire en blanc : pour les fonds avec du texte
// blanc (en-têtes, boutons), on utilise une version plus foncée du même vert.
val VertUqac = Color(0xFF5B6B2F)      // vert foncé : en-têtes, boutons, filtres choisis
val VertLogo = Color(0xFF92A55A)      // vert exact du logo : petits détails (point « Ouvert »)
val VertPale = Color(0xFFECF0DF)      // fond des pastilles et des tuiles
val VertTexte = Color(0xFF3A4520)     // texte posé sur le vert pâle

private val CouleursClaires = lightColorScheme(
    primary = VertUqac,
    onPrimary = Color.White,
    secondary = VertLogo,
    secondaryContainer = VertPale,
    onSecondaryContainer = VertTexte,
    background = Color(0xFFF7F7F2),     // blanc cassé : le fond des écrans
    onBackground = Color(0xFF1C1F1A),   // presque noir : le texte
    surface = Color.White,              // les cartes des lieux
    onSurface = Color(0xFF1C1F1A),
    surfaceVariant = Color(0xFFEEEEEA), // pastille « Fermé »
    onSurfaceVariant = Color(0xFF5E625A),
    outline = Color(0xFF9A9C94),        // point « Fermé »
    outlineVariant = Color(0xFFDADDCD)  // bordures fines
)

// Mode sombre : on garde le même vert pour l'en-tête (le logo blanc reste lisible)
// et on assombrit le reste.
private val CouleursSombres = darkColorScheme(
    primary = VertUqac,
    onPrimary = Color.White,
    secondary = VertLogo,
    secondaryContainer = Color(0xFF3A4520),
    onSecondaryContainer = Color(0xFFE2E8CF),
    background = Color(0xFF1A1C17),
    onBackground = Color(0xFFE4E5DD),
    surface = Color(0xFF23261F),
    onSurface = Color(0xFFE4E5DD),
    surfaceVariant = Color(0xFF3A3D35),
    onSurfaceVariant = Color(0xFFC5C8BC),
    outline = Color(0xFF8F9288),
    outlineVariant = Color(0xFF44473F)
)

@Composable
fun CampusPauseTheme(content: @Composable () -> Unit) {
    val couleurs = if (isSystemInDarkTheme()) CouleursSombres else CouleursClaires
    MaterialTheme(colorScheme = couleurs, content = content)
}
