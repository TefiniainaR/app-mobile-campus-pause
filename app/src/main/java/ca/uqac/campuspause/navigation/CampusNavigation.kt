package ca.uqac.campuspause.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ca.uqac.campuspause.ui.carte.CarteRoute
import ca.uqac.campuspause.ui.detail.DetailRoute
import ca.uqac.campuspause.ui.lieux.LieuxRoute
import ca.uqac.campuspause.ui.proposer.ProposerRoute
import ca.uqac.campuspause.ui.session.SessionRoute
import kotlinx.serialization.Serializable

// Les destinations, sous forme de routes typées (fiche D, 2.1).
@Serializable
data object ListeLieux                       // sans argument

@Serializable
data object CarteLieux

@Serializable
data class DetailLieu(val lieuId: Long)      // avec argument : l'identifiant seulement

@Serializable
data object ProposerLieu                     // F9

@Serializable
data class SessionEtudeRoute(val lieuId: Long) // F10 : la session se passe dans un lieu précis

/** Déclare les écrans et le passage de l'un à l'autre. */
@Composable
fun CampusNavigation() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = ListeLieux) {
        composable<ListeLieux> {
            LieuxRoute(
                onLieuClick = { id -> nav.navigate(DetailLieu(id)) },
                onCarteClick = { nav.navigate(CarteLieux) },
                onProposerClick = { nav.navigate(ProposerLieu) },
                onSessionClick = { id -> nav.navigate(SessionEtudeRoute(id)) }
            )
        }
        composable<CarteLieux> {
            CarteRoute(
                onLieuClick = { id -> nav.navigate(DetailLieu(id)) },
                onRetour = { nav.popBackStack() }
            )
        }
        composable<DetailLieu> {
            DetailRoute(
                onRetour = { nav.popBackStack() },
                onEtudierClick = { id -> nav.navigate(SessionEtudeRoute(id)) }
            )
        }
        composable<ProposerLieu> {
            ProposerRoute(onRetour = { nav.popBackStack() })
        }
        composable<SessionEtudeRoute> {
            SessionRoute(onRetour = { nav.popBackStack() })
        }
    }
}
