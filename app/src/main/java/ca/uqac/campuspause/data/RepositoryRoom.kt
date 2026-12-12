package ca.uqac.campuspause.data

import ca.uqac.campuspause.data.local.AvisDao
import ca.uqac.campuspause.data.local.LieuDao
import ca.uqac.campuspause.data.local.SessionDao
import ca.uqac.campuspause.data.local.SignalementDao
import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.SessionEtude
import ca.uqac.campuspause.model.Signalement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Le Repository qui utilise Room : les données sont conservées dans SQLite,
 * même après la fermeture de l'application.
 */
class RepositoryRoom(
    private val dao: LieuDao,
    private val avisDao: AvisDao,
    private val signalementDao: SignalementDao,
    private val sessionDao: SessionDao
) : LieuxRepository {

    override val lieux: Flow<List<Lieu>> =
        dao.observerLieux().map { entites -> entites.map { it.versModele() } }

    override fun lieu(id: Long): Flow<Lieu?> =
        dao.observerLieu(id).map { entite -> entite?.versModele() }

    /** Au premier lancement, la base est vide : on la remplit avec les lieux relevés. */
    override suspend fun initialiser() {
        if (dao.compter() == 0) {
            dao.insererTous(LieuxDeDepart.lieux.map { it.versEntity() })
        }
    }

    override suspend fun changerFavori(id: Long, favori: Boolean) {
        dao.changerFavori(id, favori)
        // Room réémet alors la liste : la fiche ET la liste se mettent à jour toutes seules.
    }

    override suspend fun ajouterLieu(lieu: Lieu): Long {
        val id = dao.prochainId()
        dao.inserer(lieu.copy(id = id).versEntity())
        return id // Room réémet la liste : le nouveau lieu apparaît partout tout seul
    }

    override fun avis(lieuId: Long): Flow<List<Avis>> =
        avisDao.observerAvis(lieuId).map { entites -> entites.map { it.versModele() } }

    override suspend fun ajouterAvis(avis: Avis) {
        avisDao.ajouter(avis.versEntity())
    }

    override fun signalements(lieuId: Long): Flow<List<Signalement>> =
        signalementDao.observerSignalements(lieuId).map { entites -> entites.map { it.versModele() } }

    override suspend fun signaler(signalement: Signalement) {
        signalementDao.ajouter(signalement.versEntity())
    }

    override val sessions: Flow<List<SessionEtude>> =
        sessionDao.observerSessions().map { entites -> entites.map { it.versModele() } }

    override suspend fun ajouterSession(session: SessionEtude) {
        sessionDao.ajouter(session.versEntity())
    }
}
