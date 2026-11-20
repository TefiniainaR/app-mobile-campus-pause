package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Lieu

/**
 * Les lieux relevés sur le campus.
 * À REMPLACER par votre relevé : noms, pavillons, coordonnées GPS et horaires réels.
 * (Coordonnées : appui long sur le lieu dans Google Maps, elles s'affichent en haut.)
 */
object LieuxDeDepart {
    val lieux = listOf(
        Lieu(
            id = 1, nom = "Bibliothèque, zone silencieuse",
            pavillon = "Pavillon à compléter", etage = "2e étage",
            reperes = "À droite en sortant de l'escalier principal",
            latitude = 48.41985, longitude = -71.05290,
            calme = true, prises = true, groupe = false, microOndes = false,
            ouvertureSemaine = "08:00", fermetureSemaine = "22:00",
            ouvertureWeekend = "10:00", fermetureWeekend = "17:00"
        ),
        Lieu(
            id = 2, nom = "Bibliothèque, salles d'équipe",
            pavillon = "Pavillon à compléter", etage = "1er étage",
            reperes = "Au fond, derrière les postes informatiques",
            latitude = 48.41975, longitude = -71.05305,
            calme = false, prises = true, groupe = true, microOndes = false,
            ouvertureSemaine = "08:00", fermetureSemaine = "22:00"
        ),
        Lieu(
            id = 3, nom = "Cafetaria",
            pavillon = "Pavillon à compléter", etage = "Rez-de-chaussée",
            reperes = "Près de l'entrée principale",
            latitude = 48.41940, longitude = -71.05220,
            calme = false, prises = false, groupe = true, microOndes = true,
            ouvertureSemaine = "07:30", fermetureSemaine = "16:00"
        ),
        Lieu(
            id = 4, nom = "Aire commune avec prises",
            pavillon = "Pavillon à compléter", etage = "1er étage",
            reperes = "Tables hautes le long des fenêtres",
            latitude = 48.42010, longitude = -71.05180,
            calme = false, prises = true, groupe = true, microOndes = false,
            ouvertureSemaine = "07:00", fermetureSemaine = "23:00",
            ouvertureWeekend = "08:00", fermetureWeekend = "18:00"
        ),
        Lieu(
            id = 5, nom = "Salle de travail en silence",
            pavillon = "Pavillon à compléter", etage = "3e étage",
            reperes = "Porte vitrée en face de l'ascenseur",
            latitude = 48.42030, longitude = -71.05350,
            calme = true, prises = true, groupe = false, microOndes = false,
            ouvertureSemaine = "08:00", fermetureSemaine = "23:00"
        ),
        Lieu(
            id = 6, nom = "Salle informatique libre-service",
            pavillon = "Pavillon à compléter", etage = "Rez-de-chaussée",
            reperes = "Deuxième porte à gauche après l'accueil",
            latitude = 48.41920, longitude = -71.05380,
            calme = true, prises = true, groupe = false, microOndes = false,
            ouvertureSemaine = "08:00", fermetureSemaine = "21:00"
        )
    )
}
