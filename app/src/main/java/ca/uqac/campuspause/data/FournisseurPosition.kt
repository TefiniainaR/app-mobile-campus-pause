package ca.uqac.campuspause.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import ca.uqac.campuspause.model.Position
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Source de données « position GPS », fournie par les services Google Play.
 * Elle garde le contexte de l'APPLICATION (jamais une Activity : fuite de mémoire).
 */
class FournisseurPosition(context: Context) {

    private val appContext = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(appContext)

    /** L'utilisateur a-t-il accepté la localisation (précise ou approximative) ? */
    fun estAutorise(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** Demande la position actuelle une fois ; quandTrouvee est appelée quand elle arrive. */
    @SuppressLint("MissingPermission") // la permission est vérifiée juste en dessous
    fun demanderPosition(quandTrouvee: (Position) -> Unit) {
        if (!estAutorise()) return
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    quandTrouvee(Position(location.latitude, location.longitude))
                }
            }
    }
}
