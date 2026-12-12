package ca.uqac.campuspause.data

import ca.uqac.campuspause.data.local.AvisEntity
import ca.uqac.campuspause.data.local.LieuEntity
import ca.uqac.campuspause.data.local.SessionEntity
import ca.uqac.campuspause.data.local.SignalementEntity
import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.Niveau
import ca.uqac.campuspause.model.SessionEtude
import ca.uqac.campuspause.model.Signalement

/*
 * Passage entre le modèle métier (Lieu) et la ligne de table (LieuEntity).
 * C'est le Repository qui fait ce « mapping » (fiche D, 3.2) : le reste de
 * l'application ne voit jamais LieuEntity.
 */

fun LieuEntity.versModele(): Lieu = Lieu(
    id = id, nom = nom, pavillon = pavillon, etage = etage, reperes = reperes,
    latitude = latitude, longitude = longitude,
    calme = calme, prises = prises, groupe = groupe, microOndes = microOndes,
    ouvertureSemaine = ouvertureSemaine, fermetureSemaine = fermetureSemaine,
    ouvertureWeekend = ouvertureWeekend, fermetureWeekend = fermetureWeekend,
    favori = favori, photo = photo
)

fun Lieu.versEntity(): LieuEntity = LieuEntity(
    id = id, nom = nom, pavillon = pavillon, etage = etage, reperes = reperes,
    latitude = latitude, longitude = longitude,
    calme = calme, prises = prises, groupe = groupe, microOndes = microOndes,
    ouvertureSemaine = ouvertureSemaine, fermetureSemaine = fermetureSemaine,
    ouvertureWeekend = ouvertureWeekend, fermetureWeekend = fermetureWeekend,
    favori = favori, photo = photo
)

// F7 : même principe pour les avis.
fun AvisEntity.versModele(): Avis = Avis(
    id = id, lieuId = lieuId, note = note, commentaire = commentaire, dateMillis = dateMillis
)

fun Avis.versEntity(): AvisEntity = AvisEntity(
    id = id, lieuId = lieuId, note = note, commentaire = commentaire, dateMillis = dateMillis
)

// F8 : le niveau est stocké en texte dans la table, et redevient un Niveau dans le modèle.
fun SignalementEntity.versModele(): Signalement = Signalement(
    id = id, lieuId = lieuId, niveau = Niveau.valueOf(niveau), dateMillis = dateMillis
)

fun Signalement.versEntity(): SignalementEntity = SignalementEntity(
    id = id, lieuId = lieuId, niveau = niveau.name, dateMillis = dateMillis
)

// F10 : les sessions d'étude.
fun SessionEntity.versModele(): SessionEtude = SessionEtude(
    id = id, lieuId = lieuId, debutMillis = debutMillis, minutes = minutes
)

fun SessionEtude.versEntity(): SessionEntity = SessionEntity(
    id = id, lieuId = lieuId, debutMillis = debutMillis, minutes = minutes
)
