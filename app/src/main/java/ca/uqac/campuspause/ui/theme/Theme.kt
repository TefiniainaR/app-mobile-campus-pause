package ca.uqac.campuspause.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


private val CouleursClaires = lightColorScheme(
    primary = Color(0xFFB4392A),           // corail foncé
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD3),
    onPrimaryContainer = Color(0xFF3E0500),
    tertiaryContainer = Color(0xFFC9F2EA), // menthe clair
    onTertiaryContainer = Color(0xFF00201C),
    background = Color(0xFFFFFBF7),
    surface = Color(0xFFFFFBF7)
)

private val CouleursSombres = darkColorScheme(
    primary = Color(0xFFFFB4A6),
    onPrimary = Color(0xFF650C02),
    tertiaryContainer = Color(0xFF00504A),
    onTertiaryContainer = Color(0xFFC9F2EA)
)

@Composable
fun CampusPauseTheme(content: @Composable () -> Unit) {
    val couleurs = if (isSystemInDarkTheme()) CouleursSombres else CouleursClaires
    MaterialTheme(colorScheme = couleurs, content = content)
}
