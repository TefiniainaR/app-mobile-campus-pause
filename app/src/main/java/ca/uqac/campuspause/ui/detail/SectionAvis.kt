package ca.uqac.campuspause.ui.detail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ca.uqac.campuspause.model.Avis
import ca.uqac.campuspause.model.COMMENTAIRE_MAX
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * F7 : la section « Avis » de la fiche : la moyenne, le formulaire, puis la liste des avis.
 * Le formulaire garde son état (note choisie, texte tapé) dans le composable avec
 * rememberSaveable : c'est un état d'interface, il ne concerne pas le reste de l'application.
 */
@Composable
fun SectionAvis(
    avis: List<Avis>,
    noteMoyenne: Double?,
    onPublier: (note: Int, commentaire: String) -> Boolean
) {
    var note by rememberSaveable { mutableIntStateOf(0) }
    var commentaire by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "AVIS",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )

        Text(
            if (noteMoyenne == null) "Pas encore d'avis : soyez le premier !"
            else "Moyenne : %.1f sur 5 (%d avis)".format(Locale.FRENCH, noteMoyenne, avis.size),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )

        // Les 5 étoiles : toucher la 3e donne la note 3.
        Row(verticalAlignment = Alignment.CenterVertically) {
            for (valeur in 1..5) {
                IconButton(
                    onClick = { note = valeur },
                    // TalkBack dit « sélectionné » sur l'étoile qui correspond à la note choisie.
                    modifier = Modifier.semantics { selected = valeur == note }
                ) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = "Note $valeur sur 5",
                        tint = if (valeur <= note) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }

        OutlinedTextField(
            value = commentaire,
            onValueChange = { if (it.length <= COMMENTAIRE_MAX) commentaire = it },
            label = { Text("Commentaire (facultatif)") },
            supportingText = { Text("${commentaire.length} / $COMMENTAIRE_MAX") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                // Si l'avis est accepté, on vide le formulaire.
                if (onPublier(note, commentaire)) {
                    note = 0
                    commentaire = ""
                }
            },
            enabled = note > 0, // impossible de publier sans note
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Publier mon avis")
        }

        avis.forEach { CarteAvis(it) }
    }
}

/** Un avis : les étoiles, la date et le commentaire. */
@Composable
fun CarteAvis(avis: Avis) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        // mergeDescendants : TalkBack lit l'avis d'un seul coup (note, date, commentaire).
        Column(
            Modifier
                .padding(16.dp)
                .semantics(mergeDescendants = true) {},
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics { contentDescription = "Note ${avis.note} sur 5" }
            ) {
                for (valeur in 1..5) {
                    Icon(
                        Icons.Filled.Star,
                        contentDescription = null,
                        tint = if (valeur <= avis.note) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    "  ${formaterDate(avis.dateMillis)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (avis.commentaire.isNotEmpty()) {
                Text(avis.commentaire, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Transforme une date en millisecondes en texte, par exemple « 4 déc. 2026 ». */
private fun formaterDate(dateMillis: Long): String =
    Instant.ofEpochMilli(dateMillis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH))
