package ca.uqac.campuspause.ui.carte

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.uqac.campuspause.R
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

// Centre du campus de l'UQAC à Chicoutimi (à ajuster si besoin).
private val CENTRE_CAMPUS = GeoPoint(48.4197, -71.0526)

@Composable
fun CarteRoute(
    onLieuClick: (Long) -> Unit,
    onRetour: () -> Unit,
    vm: CarteViewModel = viewModel(factory = CarteViewModel.Factory)
) {
    val etat by vm.uiState.collectAsStateWithLifecycle()
    CarteScreen(etat = etat, onLieuClick = onLieuClick, onRetour = onRetour)
}

/** F1 : les lieux d'étude sur une carte OpenStreetMap. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarteScreen(etat: CarteUiState, onLieuClick: (Long) -> Unit, onRetour: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carte des lieux") },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { marges ->
        CarteOsm(
            etat = etat,
            onLieuClick = onLieuClick,
            modifier = Modifier
                .fillMaxSize()
                .padding(marges)
        )
    }
}

/**
 * La carte osmdroid est une « vue Android classique » (pas un composable) :
 * AndroidView permet de l'afficher dans Compose.
 */
@Composable
fun CarteOsm(etat: CarteUiState, onLieuClick: (Long) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // remember : la carte est créée une seule fois, pas à chaque recomposition.
    val carte = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true) // zoom avec deux doigts
            controller.setZoom(17.0)
            controller.setCenter(CENTRE_CAMPUS)
        }
    }
    // Quand l'écran disparaît, on libère la carte.
    DisposableEffect(Unit) {
        onDispose { carte.onDetach() }
    }

    AndroidView(
        factory = { carte },
        modifier = modifier,
        update = { map ->
            // Appelé à chaque nouvel état : on redessine les marqueurs.
            map.overlays.clear()

            etat.lignes.forEach { ligne ->
                val marqueur = Marker(map)
                marqueur.position = GeoPoint(ligne.lieu.latitude, ligne.lieu.longitude)
                marqueur.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                marqueur.title = ligne.lieu.nom
                // Vert = ouvert, rouge = fermé.
                marqueur.icon = ContextCompat.getDrawable(
                    map.context,
                    if (ligne.ouvert) R.drawable.ic_marqueur_ouvert else R.drawable.ic_marqueur_ferme
                )
                marqueur.setOnMarkerClickListener { _, _ ->
                    onLieuClick(ligne.lieu.id)
                    true
                }
                map.overlays.add(marqueur)
            }

            val maPosition = etat.position
            if (maPosition != null) {
                val moi = Marker(map)
                moi.position = GeoPoint(maPosition.latitude, maPosition.longitude)
                moi.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                moi.icon = ContextCompat.getDrawable(map.context, R.drawable.ic_ma_position)
                moi.title = "Vous êtes ici"
                map.overlays.add(moi)
            }

            map.invalidate() // demande à la carte de se redessiner
        }
    )
}
