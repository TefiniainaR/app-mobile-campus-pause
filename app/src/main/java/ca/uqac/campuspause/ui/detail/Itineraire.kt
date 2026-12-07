package ca.uqac.campuspause.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import ca.uqac.campuspause.model.Lieu

/**
 * F6 : être guidé jusqu'au lieu.
 * On ne refait pas un GPS : on demande à Android d'ouvrir l'itinéraire À PIED dans l'application
 * de cartes du téléphone (Google Maps), ou dans le navigateur si elle n'est pas installée.
 * C'est un « Intent implicite » : on décrit ce qu'on veut faire (voir une adresse web),
 * et Android choisit l'application qui sait le faire.
 * Une fois au pavillon, les repères de la fiche guident jusqu'au bon endroit.
 */
fun ouvrirItineraire(context: Context, lieu: Lieu) {
    val adresse = "https://www.google.com/maps/dir/?api=1" +
        "&destination=${lieu.latitude},${lieu.longitude}" +
        "&travelmode=walking"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(adresse))
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // Aucune application ne sait ouvrir le lien (très rare) : on prévient l'utilisateur.
        Toast.makeText(context, "Aucune application de cartes n'est disponible", Toast.LENGTH_SHORT).show()
    }
}
