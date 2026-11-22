package ca.uqac.campuspause.model

import android.location.Location
import kotlin.math.roundToInt

/** Distance à vol d'oiseau, en mètres, calculée par une fonction fournie par Android. */
fun distanceMetres(depart: Position, lieu: Lieu): Float {
    val resultat = FloatArray(1)
    Location.distanceBetween(depart.latitude, depart.longitude, lieu.latitude, lieu.longitude, resultat)
    return resultat[0]
}

/** Temps de marche estimé (environ 80 mètres par minute), au moins 1 minute. */
fun minutesAPied(metres: Float): Int = maxOf(1, (metres / 80f).roundToInt())
