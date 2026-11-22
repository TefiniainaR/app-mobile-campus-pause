# Campus Pause

Application Android qui aide les étudiants de l'UQAC à trouver un lieu d'étude adapté :
calme, prises, travail en groupe, ouvert maintenant, proche.

Équipe : Tefiniaina RAJAONSON et Ken TO.
Cours 8INF865, Programmation de plateformes mobiles, automne 2026.

## Version alpha

| N° | Fonctionnalité | État |
| --- | --- | --- |
| F1 | Voir les lieux sur une carte, avec ma position | Fait |
| F2 | Filtrer les lieux (calme, prises, groupe, micro-ondes, ouvert maintenant, favoris), triés du plus proche au plus loin | Fait |
| F3 | Fiche d'un lieu : ouvert ou fermé, emplacement, repères, horaires | Fait |
| F4 | Ajouter ou retirer un lieu des favoris (conservé dans la base) | Fait |

## Architecture (MVVM, comme dans le cours)

```
Compose (ui/*/…Screen.kt)        affiche l'état, transmet les actions
   ↓ actions        ↑ UiState (StateFlow)
ViewModel (ui/*/…ViewModel.kt)   prépare l'état de l'écran
   ↓                ↑ Flow
Repository (data/)               accès aux données, source de vérité
   ↓                ↑
Room (data/local/)               base SQLite « campus_pause.db »
```

- `model/` : le modèle métier (Lieu, Filtre) et les règles (`Regles.kt` : ouvert ou fermé, filtres).
- `data/` : l'interface `LieuxRepository`, son implémentation Room, la version en mémoire (tests), la position GPS.
- `data/local/` : l'entité, le DAO et la base Room.
- `ui/lieux`, `ui/detail`, `ui/carte` : un dossier par écran, avec UiState, ViewModel et Screen.
- `navigation/` : les routes typées et le NavHost.
- `di/` : `AppContainer` crée une seule fois la base et le Repository, partagés par les ViewModels.

## Lancer le projet

Ouvrir le dossier dans Android Studio, attendre la synchronisation Gradle, lancer sur un téléphone Android 8.0 ou plus récent.
Tests : clic droit sur `app/src/test/java` > **Run 'Tests in ...'**.

## Modifier les lieux

Les lieux sont dans `data/LieuxDeDepart.kt`. La base n'est remplie qu'au premier lancement :
après une modification, désinstaller l'application du téléphone puis la relancer.
