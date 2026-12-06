package ca.uqac.campuspause.data

import ca.uqac.campuspause.model.Lieu

/**
 * Les vrais lieux d'étude du campus de l'UQAC (Chicoutimi), relevés par l'équipe.
 *
 * Horaires :
 *  - Pavillon principal (P) : site de l'UQAC, page « Heures d'ouverture »
 *    (lundi au vendredi 6 h 30 à 21 h, samedi et dimanche 7 h à 17 h).
 *    Le pavillon des humanités (H) n'y figure pas : on lui donne les mêmes horaires que le P.
 *  - Bibliothèque Paul-Émile-Boulet : lundi au jeudi 7 h 30 à 22 h 30, vendredi 7 h 30 à 18 h 30,
 *    samedi 9 h à 17 h, dimanche 12 h à 17 h. Le modèle n'a qu'un horaire de semaine et un de
 *    week-end : on garde celui du lundi au jeudi et celui du samedi (simplification assumée).
 *
 * POSITIONS PROVISOIRES : autour du pavillon principal, à remplacer par les vraies
 * (appui long sur le lieu dans Google Maps, les coordonnées s'affichent en haut).
 *
 * Attention : la base Room n'est remplie qu'au premier lancement. Après avoir changé ce fichier,
 * désinstaller puis réinstaller l'application pour voir les nouveaux lieux.
 */
object LieuxDeDepart {
    val lieux = listOf(
        Lieu(
            id = 1, nom = "Zone de travail",
            pavillon = "Pavillon des humanités (H)", etage = "Rez-de-chaussée",
            reperes = "À gauche en entrant dans le pavillon",
            latitude = 48.42030, longitude = -71.05360, // provisoire
            calme = false, prises = true, groupe = true, microOndes = false,
            ouvertureSemaine = "06:30", fermetureSemaine = "21:00",
            ouvertureWeekend = "07:00", fermetureWeekend = "17:00"
        ),
        Lieu(
            id = 2, nom = "Espace fauteuils verts",
            pavillon = "Pavillon principal (P)", etage = "Près de la cafétéria",
            reperes = "Les fauteuils verts, à côté de la cafétéria",
            latitude = 48.41955, longitude = -71.05230, // provisoire
            calme = false, prises = true, groupe = true, microOndes = true,
            ouvertureSemaine = "06:30", fermetureSemaine = "21:00",
            ouvertureWeekend = "07:00", fermetureWeekend = "17:00"
        ),
        Lieu(
            id = 3, nom = "Tables derrière les fauteuils verts",
            pavillon = "Pavillon principal (P)", etage = "Près de la cafétéria",
            reperes = "Juste derrière l'espace fauteuils verts",
            latitude = 48.41948, longitude = -71.05215, // provisoire
            calme = false, prises = true, groupe = true, microOndes = true,
            ouvertureSemaine = "06:30", fermetureSemaine = "21:00",
            ouvertureWeekend = "07:00", fermetureWeekend = "17:00"
        ),
        Lieu(
            id = 4, nom = "Bibliothèque, espace principal",
            pavillon = "Pavillon principal (P)", etage = "Niveau 2",
            reperes = "À l'entrée principale du pavillon P, monter un étage par l'escalier, puis à droite",
            latitude = 48.41980, longitude = -71.05290, // provisoire
            calme = true, prises = true, groupe = true, microOndes = false,
            ouvertureSemaine = "07:30", fermetureSemaine = "22:30",
            ouvertureWeekend = "09:00", fermetureWeekend = "17:00"
        ),
        Lieu(
            id = 5, nom = "Bibliothèque, zone de travail en silence",
            pavillon = "Pavillon principal (P)", etage = "Niveau 3",
            reperes = "Entrer dans la bibliothèque, avancer un peu, puis prendre l'escalier à droite",
            latitude = 48.41985, longitude = -71.05300, // provisoire
            calme = true, prises = true, groupe = false, microOndes = false,
            ouvertureSemaine = "07:30", fermetureSemaine = "22:30",
            ouvertureWeekend = "09:00", fermetureWeekend = "17:00"
        )
    )
}
