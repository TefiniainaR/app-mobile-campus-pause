package ca.uqac.campuspause.data

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

/**
 * F9 : enregistre les photos des lieux proposés dans le stockage PRIVÉ de l'application
 * (filesDir). Aucune permission n'est nécessaire, et les autres applications n'y ont pas accès.
 * Comme FournisseurPosition, elle garde le contexte de l'application, jamais une Activity.
 */
class StockagePhotos(context: Context) {

    private val dossier = File(context.applicationContext.filesDir, "photos")

    /** Écrit la photo en JPEG et renvoie le chemin du fichier, à garder dans Lieu.photo. */
    fun enregistrer(photo: Bitmap): String {
        dossier.mkdirs()
        val fichier = File(dossier, "lieu_${System.currentTimeMillis()}.jpg")
        FileOutputStream(fichier).use { sortie ->
            photo.compress(Bitmap.CompressFormat.JPEG, 85, sortie) // 85 % : bonne qualité, fichier léger
        }
        return fichier.absolutePath
    }
}
