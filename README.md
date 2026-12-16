# Campus Pause

Application Android qui aide les étudiants de l'UQAC à trouver un lieu d'étude adapté, maintenant :
calme, prises, travail en groupe, ouvert, proche.

Équipe : Tefiniaina RAJAONSON et Ken TO.
Cours 8INF865, Programmation de plateformes mobiles, automne 2026.

## Fonctionnalités (version 1.0)

Les 10 fonctionnalités de la proposition sont réalisées.

| N° | Fonctionnalité | Commits |
| --- | --- | --- |
| F1 | Voir les lieux sur une carte, avec ma position | 7, 9 |
| F2 | Filtrer les lieux (calme, prises, groupe, micro-ondes, ouvert maintenant, favoris), du plus proche au plus loin | 3, 7 |
| F3 | Fiche d'un lieu : ouvert ou fermé, « ouvert jusqu'à… », temps de marche, emplacement, repères, horaires, photo | 3, 11 |
| F4 | Favoris, conservés dans la base | 5 |
| F5 | « Où étudier maintenant ? » : les 3 meilleurs lieux selon l'heure, les filtres et la position | 14 |
| F6 | Être guidé : itinéraire à pied dans l'application de cartes, puis repères de la fiche | 12 |
| F7 | Noter et commenter un lieu (note de 1 à 5, commentaire facultatif) | 13 |
| F8 | Signaler et voir l'affluence (calme, animé, plein), valable 2 heures | 16 |
| F9 | Proposer un nouveau lieu : formulaire, position remplie automatiquement, photo | 17 |
| F10 | Session d'étude : minuteur 25 min / 5 min, rappels de pause, bilan de la semaine et objectif | 18 |

## Contexte mobile

- **Position** : tri par distance, temps de marche, carte, suggestions (F1, F2, F5).
- **Heure** : « ouvert » est calculé à partir des horaires et de l'heure de l'appareil, jamais stocké (F3, F5) ;
  le minuteur rythme le travail et les pauses (F10).
- **Appareil photo** : photo d'un lieu proposé (F9). **Vibration** au changement de phase (F10).
- **Écran** : la liste passe d'une colonne (téléphone) à plusieurs (tablette).

## Architecture (MVVM, comme dans le cours)

```
Compose (ui/*/…Screen.kt)        affiche l'état, transmet les actions
   ↓ actions        ↑ UiState (StateFlow)
ViewModel (ui/*/…ViewModel.kt)   prépare l'état de l'écran (combine)
   ↓                ↑ Flow
Repository (data/)               seul accès aux données
   ↓                ↑ Flow
Room (data/local/)               base SQLite « campus_pause.db » : lieux, avis, signalements, sessions
```

- `model/` : le modèle métier et les règles, sans Android (`Regles.kt`, `Suggestion.kt`, `Avis.kt`, `Affluence.kt`, `NouveauLieu.kt`, `Minuteur.kt`, `Bilan.kt`).
- `data/` : l'interface `LieuxRepository`, sa version Room, sa version en mémoire (tests), la position GPS, le stockage des photos, les lieux de départ.
- `data/local/` : les entités, les DAO et la base Room (version 5).
- `ui/lieux`, `ui/detail`, `ui/carte`, `ui/proposer`, `ui/session` : un dossier par écran (UiState, ViewModel, Screen).
- `navigation/` : les routes typées et le NavHost.
- `di/` : `AppContainer` crée une seule fois la base, le Repository et le fournisseur de position.

## Accessibilité

Contraste suffisant (vert foncé sous le texte blanc), « Ouvert » et « Fermé » toujours écrits, descriptions
TalkBack sur les boutons sans texte, titres marqués comme en-têtes, nombre de lieux annoncé quand il change.

## Lancer le projet

Ouvrir le dossier dans Android Studio, attendre la synchronisation Gradle, lancer sur un appareil Android 8.0 ou plus récent.

Tests : clic droit sur `app/src/test/java` > **Run 'Tests in …'** (42 tests unitaires).

## Limites connues et suite possible

- Les avis, l'affluence, les sessions et les lieux proposés restent sur l'appareil : pour les partager entre étudiants, il faudrait un serveur (par exemple Firebase).
- Le minuteur s'arrête si Android ferme l'application en arrière-plan ; un vrai rappel hors de l'application demanderait des notifications.
- Les positions GPS des lieux de départ sont provisoires.

## Modifier les lieux

Les lieux sont dans `data/LieuxDeDepart.kt` (positions GPS provisoires, à préciser).
La base n'est remplie qu'au premier lancement : après une modification, désinstaller l'application puis la relancer.

## Utilisation de l'IA

[À compléter par l'équipe selon les consignes du cours : préciser comment un assistant IA a été utilisé.]
