package ca.uqac.campuspause.data

import ca.uqac.campuspause.data.local.LieuEntity
import ca.uqac.campuspause.model.Lieu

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
    favori = favori
)

fun Lieu.versEntity(): LieuEntity = LieuEntity(
    id = id, nom = nom, pavillon = pavillon, etage = etage, reperes = reperes,
    latitude = latitude, longitude = longitude,
    calme = calme, prises = prises, groupe = groupe, microOndes = microOndes,
    ouvertureSemaine = ouvertureSemaine, fermetureSemaine = fermetureSemaine,
    ouvertureWeekend = ouvertureWeekend, fermetureWeekend = fermetureWeekend,
    favori = favori
)
