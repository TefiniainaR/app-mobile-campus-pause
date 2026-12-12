# Campus Pause

Application Android qui aide les étudiants de l'UQAC à trouver un lieu d'étude adapté, maintenant :
calme, prises, travail en groupe, ouvert, proche.

Équipe : Tefiniaina RAJAONSON et Ken TO.
Cours 8INF865, Programmation de plateformes mobiles, automne 2026.

## Fonctionnalités (version 1.0)

| N° | Fonctionnalité | Niveau | Commits |
| --- | --- | --- | --- |
| F1 | Voir les lieux sur une carte, avec ma position | essentielle | 7, 9 |
| F2 | Filtrer les lieux (calme, prises, groupe, micro-ondes, ouvert maintenant, favoris), du plus proche au plus loin | essentielle | 3, 7 |
| F3 | Fiche d'un lieu : ouvert ou fermé, « ouvert jusqu'à… », temps de marche, emplacement, repères, horaires | essentielle | 3, 11 |
| F4 | Favoris, conservés dans la base | essentielle | 5 |
| F5 | « Où étudier maintenant ? » : les 3 meilleurs lieux selon l'heure, les filtres et la position | importante | 14 |
| F6 | Être guidé : itinéraire à pied dans l'application de cartes, puis repères de la fiche | importante | 12 |
| F7 | Noter et commenter un lieu (note de 1 à 5, commentaire facultatif) | importante | 13 |
| F8 | Signaler et voir l'affluence (calme, animé, plein), valable 2 heures | bonus | 16 |

Non réalisées (suite possible) : F9 proposer un nouveau lieu, F10 session d'étude et bilan.

## Contexte mobile

- **Position** : tri par distance, temps de marche, carte, suggestions (F1, F2, F5).
- **Heure** : « ouvert » est calculé à partir des horaires et de l'heure de l'appareil, jamais stocké (F3, F5).
- **Écran** : la liste passe d'une colonne (téléphone) à plusieurs (tablette).

## Architecture (MVVM, comme dans le cours)

```
Compose (ui/*/…Screen.kt)        affiche l'état, transmet les actions
   ↓ actions        ↑ UiState (StateFlow)
ViewModel (ui/*/…ViewModel.kt)   prépare l'état de l'écran (combine)
   ↓                ↑ Flow
Repository (data/)               seul accès aux données
   ↓                ↑ Flow
Room (data/local/)               base SQLite « campus_pause.db » : lieux, avis, signalements
```

- `model/` : le modèle métier et les règles, sans Android (`Regles.kt`, `Suggestion.kt`, `Avis.kt`, `Affluence.kt`).
- `data/` : l'interface `LieuxRepository`, sa version Room, sa version en mémoire (tests), la position GPS, les lieux de départ.
- `data/local/` : les entités, les DAO et la base Room (version 3).
- `ui/lieux`, `ui/detail`, `ui/carte` : un dossier par écran (UiState, ViewModel, Screen).
- `navigation/` : les routes typées et le NavHost.
- `di/` : `AppContainer` crée une seule fois la base, le Repository et le fournisseur de position.

## Accessibilité

Contraste suffisant (vert foncé sous le texte blanc), « Ouvert » et « Fermé » toujours écrits, descriptions
TalkBack sur les boutons sans texte, titres marqués comme en-têtes, nombre de lieux annoncé quand il change.

## Lancer le projet

Ouvrir le dossier dans Android Studio, attendre la synchronisation Gradle, lancer sur un appareil Android 8.0 ou plus récent.

Tests : clic droit sur `app/src/test/java` > **Run 'Tests in …'** (29 tests unitaires).

## Modifier les lieux

Les lieux sont dans `data/LieuxDeDepart.kt` (positions GPS provisoires, à préciser).
La base n'est remplie qu'au premier lancement : après une modification, désinstaller l'application puis la relancer.

## Utilisation de l'IA

[À compléter par l'équipe selon les consignes du cours : préciser comment un assistant IA a été utilisé.]
