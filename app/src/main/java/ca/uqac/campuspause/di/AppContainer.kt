package ca.uqac.campuspause.di

import android.content.Context
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.data.RepositoryMemoire

/**
 * Crée une seule fois le Repository, partagé par tous les ViewModels
 * (fiche D, module 11 : le dossier di/ fournit la même instance aux ViewModels).
 */
class AppContainer(context: Context) {
    val lieuxRepository: LieuxRepository = RepositoryMemoire()
}
