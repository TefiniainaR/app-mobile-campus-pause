package ca.uqac.campuspause.di

import android.content.Context
import ca.uqac.campuspause.data.FournisseurPosition
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.data.RepositoryRoom
import ca.uqac.campuspause.data.SessionEnCours
import ca.uqac.campuspause.data.StockagePhotos
import ca.uqac.campuspause.data.local.CampusDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Crée une seule fois le Repository, partagé par tous les ViewModels
 * (fiche D, module 11 : le dossier di/ fournit la même instance aux ViewModels).
 */
class AppContainer(context: Context) {
    private val database = CampusDatabase.getDatabase(context)

    // Avant : RepositoryMemoire(). Les ViewModels ne changent pas : ils dépendent de l'interface.
    val lieuxRepository: LieuxRepository = RepositoryRoom(
        database.lieuDao(),
        database.avisDao(),
        database.signalementDao(),
        database.sessionDao()
    )

    val fournisseurPosition = FournisseurPosition(context)

    // F9 : enregistre les photos des lieux proposés.
    val stockagePhotos = StockagePhotos(context)

    // F10 : le minuteur de la session d'étude. Sa portée dure autant que l'application :
    // il continue quand on quitte l'écran de la session.
    val sessionEnCours = SessionEnCours(CoroutineScope(SupervisorJob() + Dispatchers.Default))
}
