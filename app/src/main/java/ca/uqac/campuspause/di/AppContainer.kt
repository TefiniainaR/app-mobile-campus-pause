package ca.uqac.campuspause.di

import android.content.Context
import ca.uqac.campuspause.data.FournisseurPosition
import ca.uqac.campuspause.data.LieuxRepository
import ca.uqac.campuspause.data.SessionEnCours
import ca.uqac.campuspause.data.StockagePhotos
import ca.uqac.campuspause.data.local.CampusDatabase
import ca.uqac.campuspause.data.partage.RepositoryPartage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Crée une seule fois le Repository, partagé par tous les ViewModels
 * (fiche D, module 11 : le dossier di/ fournit la même instance aux ViewModels).
 */
class AppContainer(context: Context) {
    private val database = CampusDatabase.getDatabase(context)

    // Les ViewModels ne changent pas : ils dépendent de l'interface LieuxRepository.
    // Version partagée : lieux, avis et affluence sur Firebase Firestore (visibles par tous),
    // favoris et sessions dans Room (personnels).
    // Pour revenir à la version 100 % locale : remettre RepositoryRoom(database.lieuDao(),
    // database.avisDao(), database.signalementDao(), database.sessionDao()).
    val lieuxRepository: LieuxRepository = RepositoryPartage(
        FirebaseFirestore.getInstance(),
        FirebaseAuth.getInstance(),
        database.favoriDao(),
        database.sessionDao()
    )

    val fournisseurPosition = FournisseurPosition(context)

    // F9 : enregistre les photos des lieux proposés.
    val stockagePhotos = StockagePhotos(context)

    // F10 : le minuteur de la session d'étude. Sa portée dure autant que l'application :
    // il continue quand on quitte l'écran de la session.
    val sessionEnCours = SessionEnCours(CoroutineScope(SupervisorJob() + Dispatchers.Default))
}
