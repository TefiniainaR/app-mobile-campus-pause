package ca.uqac.campuspause.data.partage

import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.Lieu
import ca.uqac.campuspause.model.Niveau
import ca.uqac.campuspause.model.Signalement

/*
 * Conversions entre nos modèles et les documents Firestore.
 * Un document Firestore est une simple Map « nom du champ » vers valeur.
 * Ces fonctions ne dépendent pas de Firebase : on peut les tester comme les règles du modèle.
 *
 * Attention : Firestore rend les nombres entiers en Long et les décimaux en Double.
 * On passe donc par Number pour relire (as? Number)?.toInt() / toLong() / toDouble().
 */

// ---------- Lieux ----------

/** Le favori n'est PAS envoyé : il reste personnel, sur l'appareil (table « favoris »). */
fun Lieu.versDocument(): Map<String, Any?> = mapOf(
    "nom" to nom,
    "pavillon" to pavillon,
    "etage" to etage,
    "reperes" to reperes,
    "latitude" to latitude,
    "longitude" to longitude,
    "calme" to calme,
    "prises" to prises,
    "groupe" to groupe,
    "microOndes" to microOndes,
    "ouvertureSemaine" to ouvertureSemaine,
    "fermetureSemaine" to fermetureSemaine,
    "ouvertureWeekend" to ouvertureWeekend,
    "fermetureWeekend" to fermetureWeekend,
    "photo" to photo // chemin sur l'appareil qui a pris la photo : ailleurs, la photo ne s'affiche pas
)

/** Relit un lieu. Renvoie null si le document est incomplet (on l'ignore plutôt que de planter). */
fun lieuDepuisDocument(id: String, d: Map<String, Any?>): Lieu? {
    val idLieu = id.toLongOrNull() ?: return null
    return Lieu(
        id = idLieu,
        nom = d["nom"] as? String ?: return null,
        pavillon = d["pavillon"] as? String ?: "",
        etage = d["etage"] as? String ?: "",
        reperes = d["reperes"] as? String ?: "",
        latitude = (d["latitude"] as? Number)?.toDouble() ?: return null,
        longitude = (d["longitude"] as? Number)?.toDouble() ?: return null,
        calme = d["calme"] as? Boolean ?: false,
        prises = d["prises"] as? Boolean ?: false,
        groupe = d["groupe"] as? Boolean ?: false,
        microOndes = d["microOndes"] as? Boolean ?: false,
        ouvertureSemaine = d["ouvertureSemaine"] as? String ?: return null,
        fermetureSemaine = d["fermetureSemaine"] as? String ?: return null,
        ouvertureWeekend = d["ouvertureWeekend"] as? String,
        fermetureWeekend = d["fermetureWeekend"] as? String,
        photo = d["photo"] as? String
    )
}

// ---------- Avis (F7) ----------

fun Avis.versDocument(): Map<String, Any?> = mapOf(
    "lieuId" to lieuId,
    "note" to note,
    "commentaire" to commentaire,
    "dateMillis" to dateMillis
)

fun avisDepuisDocument(d: Map<String, Any?>): Avis? {
    val date = (d["dateMillis"] as? Number)?.toLong() ?: return null
    return Avis(
        id = date, // un identifiant pour l'affichage ; la date suffit
        lieuId = (d["lieuId"] as? Number)?.toLong() ?: return null,
        note = (d["note"] as? Number)?.toInt() ?: return null,
        commentaire = d["commentaire"] as? String ?: "",
        dateMillis = date
    )
}

// ---------- Affluence (F8) ----------

fun Signalement.versDocument(): Map<String, Any?> = mapOf(
    "lieuId" to lieuId,
    "niveau" to niveau.name, // "CALME", "ANIME" ou "PLEIN"
    "dateMillis" to dateMillis
)

fun signalementDepuisDocument(d: Map<String, Any?>): Signalement? {
    val date = (d["dateMillis"] as? Number)?.toLong() ?: return null
    val niveau = Niveau.entries.find { it.name == d["niveau"] } ?: return null
    return Signalement(
        id = date,
        lieuId = (d["lieuId"] as? Number)?.toLong() ?: return null,
        niveau = niveau,
        dateMillis = date
    )
}

// ---------- Fusion des lieux ----------

/**
 * La liste complète des lieux : les lieux de base de l'UQAC (dans l'application, toujours là,
 * même sans réseau) + les spots proposés par les étudiants (sur le serveur).
 * Un document du serveur qui porterait l'identifiant d'un lieu de base est ignoré :
 * c'est la version de l'application qui compte. Le favori vient de la table locale.
 */
fun fusionnerLieux(base: List<Lieu>, proposes: List<Lieu>, favoris: List<Long>): List<Lieu> {
    val idsDeBase = base.map { it.id }.toSet()
    return (base + proposes.filter { it.id !in idsDeBase })
        .map { it.copy(favori = it.id in favoris) }
        .sortedBy { it.nom }
}
