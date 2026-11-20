package ca.uqac.campuspause

import android.app.Application
import ca.uqac.campuspause.di.AppContainer

/** Créée au lancement de l'application, avant tout écran. Elle garde le conteneur. */
class CampusPauseApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
