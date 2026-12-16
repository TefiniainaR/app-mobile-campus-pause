# Campus Pause

Application Android qui aide les étudiants de l'UQAC à trouver un lieu d'étude adapté, maintenant :
calme, prises, travail en groupe, ouvert, proche.

Les 5 lieux emblématiques du campus sont connus de tous. Les étudiants peuvent ensuite faire découvrir
leurs propres spots, laisser des avis et signaler l'affluence : tout cela est **partagé entre tous les
utilisateurs** grâce à Firebase, sans compte à créer.

Équipe : Tefiniaina RAJAONSON et Ken TO.

Cours 8INF865, Programmation de plateformes mobiles, automne 2026.

## Fonctionnalités (version 1.0)

Les 10 fonctionnalités de la proposition sont réalisées.

| N° | Fonctionnalité | Commits |
| --- | --- | --- |
| F1 | Voir les lieux sur une carte, avec ma position | 7, 9 |
| F2 | Filtrer les lieux (calme, prises, groupe, micro-ondes, ouvert maintenant, favoris), du plus proche au plus loin | 3, 7 |
| F3 | Fiche d'un lieu : ouvert ou fermé, « ouvert jusqu'à… », temps de marche, emplacement, repères, horaires, photo | 3, 11 |
| F4 | Favoris, personnels, conservés sur l'appareil | 5 |
| F5 | « Où étudier maintenant ? » : les 3 meilleurs lieux selon l'heure, les filtres et la position | 14 |
| F6 | Être guidé : itinéraire à pied dans l'application de cartes, puis repères de la fiche | 12 |
| F7 | Noter et commenter un lieu (note de 1 à 5, commentaire facultatif), **visible par tous** | 13, partage |
| F8 | Signaler et voir l'affluence (calme, animé, plein), valable 2 heures, **visible par tous en direct** | 16, partage |
| F9 | Proposer un nouveau lieu : formulaire, position remplie automatiquement, photo ; **le spot est visible par tous** | 17, partage |
| F10 | Session d'étude : minuteur 25 min / 5 min, rappels de pause, bilan de la semaine et objectif. Le minuteur continue quand on quitte l'écran (bandeau « Session en cours » dans la liste) ; impossible de commencer dans un lieu fermé | 18, 20 |

## Ce qui est partagé, ce qui reste personnel

| Donnée | Où | Visible par |
| --- | --- | --- |
| Les 5 lieux de base de l'UQAC | Dans l'application (`data/LieuxDeDepart.kt`) | Tout le monde, même sans réseau |
| Spots proposés par les étudiants | Firebase Firestore, collection `lieux` | Tout le monde |
| Avis | Firestore, collection `avis` | Tout le monde |
| Affluence | Firestore, collection `signalements` | Tout le monde, en temps réel |
| Favoris | Room, table `favoris` | Moi seul |
| Sessions d'étude et bilan | Room, table `sessions` | Moi seul |

Pas de compte : chaque appareil se connecte de façon anonyme et invisible (Firebase Authentication),
seulement pour que le serveur accepte ses ajouts. Sans réseau, l'application affiche les dernières
données reçues ; ce qu'on ajoute part dès que le réseau revient.

## Contexte mobile

- **Position** : tri par distance, temps de marche, carte, suggestions, position d'un spot proposé (F1, F2, F5, F9).
- **Heure** : « ouvert » est calculé à partir des horaires et de l'heure de l'appareil, jamais stocké (F3, F5) ;
  le minuteur rythme le travail et les pauses (F10).
- **Réseau** : avis, affluence et spots arrivent en direct des autres étudiants (F7, F8, F9).
- **Appareil photo** : photo d'un lieu proposé (F9). **Vibration** au changement de phase (F10).
- **Écran** : la liste passe d'une colonne (téléphone) à plusieurs (tablette).

## Architecture (MVVM, comme dans le cours)

```
Compose (ui/*/…Screen.kt)          affiche l'état, transmet les actions
   ↓ actions        ↑ UiState (StateFlow)
ViewModel (ui/*/…ViewModel.kt)     prépare l'état de l'écran (combine)
   ↓                ↑ Flow
Repository (data/)                 seul accès aux données : RepositoryPartage
   ↓                ↑ Flow
Firebase Firestore (serveur)       spots, avis, signalements : partagés
Room (data/local/)                 base SQLite « campus_pause.db » : favoris, sessions : personnels
```

Grâce à l'interface `LieuxRepository`, le passage au partage n'a changé ni les écrans ni les ViewModels :
seulement une nouvelle version du Repository et une ligne dans `AppContainer`.

- `model/` : le modèle métier et les règles, sans Android (`Regles.kt`, `Suggestion.kt`, `Avis.kt`, `Affluence.kt`, `NouveauLieu.kt`, `Minuteur.kt`, `Bilan.kt`).
- `data/` : l'interface `LieuxRepository`, sa version Room (100 % locale), sa version en mémoire (tests), la position GPS, le stockage des photos, le minuteur partagé de la session (`SessionEnCours`), les lieux de base.
- `data/partage/` : `RepositoryPartage` (Firestore + Room) et les conversions vers les documents Firestore.
- `data/local/` : les entités, les DAO et la base Room (version 6, avec la table `favoris`).
- `ui/lieux`, `ui/detail`, `ui/carte`, `ui/proposer`, `ui/session` : un dossier par écran (UiState, ViewModel, Screen).
- `navigation/` : les routes typées et le NavHost.
- `di/` : `AppContainer` crée une seule fois la base, le Repository, la position, le stockage des photos et le minuteur.
- `firestore.rules` : les règles de sécurité du serveur.

## Sécurité du serveur

Les règles (`firestore.rules`) permettent à tout le monde de **lire**, mais seulement à l'application
(connexion anonyme) d'**ajouter**, avec des valeurs vérifiées : nom de lieu de 1 à 80 caractères, note de 1 à 5,
commentaire de 280 caractères au plus, niveau d'affluence valide. Personne ne peut modifier ou supprimer ce
qu'un autre a écrit.

## Accessibilité

Contraste suffisant (vert foncé sous le texte blanc), « Ouvert » et « Fermé » toujours écrits, descriptions
TalkBack sur les boutons sans texte, titres marqués comme en-têtes, nombre de lieux annoncé quand il change.

## Lancer le projet

1. Ouvrir le dossier dans Android Studio.
2. Firebase : le fichier `app/google-services.json` relie l'application au projet Firebase. Pour utiliser
   un autre projet Firebase : créer le projet dans la console, ajouter une application Android
   `ca.uqac.campuspause`, télécharger son `google-services.json` dans `app/`, activer Firestore (base `(default)`)
   et y publier `firestore.rules`, puis activer la connexion **Anonyme** dans Authentication.
3. Attendre la synchronisation Gradle, lancer sur un appareil Android 8.0 ou plus récent, connecté à Internet.

Tests : clic droit sur `app/src/test/java` > **Run 'Tests in …'** (52 tests unitaires).

## Limites connues et suite possible

- Les photos des spots proposés restent sur l'appareil qui les a prises : les autres voient le spot, sans photo (il faudrait Firebase Storage).
- Pas de modération : un faux spot ou un avis déplacé reste visible. Pistes : faire valider un spot par plusieurs étudiants, permettre de signaler un avis.
- Le minuteur continue quand on quitte l'écran de session, mais s'arrête si Android ferme complètement l'application ; un vrai rappel hors de l'application demanderait un service et des notifications.
- Les positions GPS des lieux de base sont provisoires.

## Modifier les lieux de base

Les 5 lieux de base sont dans `data/LieuxDeDepart.kt` (positions GPS provisoires, à préciser).
Ils font partie de l'application : une modification apparaît à la prochaine installation.

## Utilisation de l'IA

On a principalement utiliser l'IA pour organiser le travail à 2 (roadmap, utilisation de Git), pour approfondir des notions/s'exercer pour comprendre, et finalement avoir des squelettes de code pour être guidé dans notre travail. L'IA a été un très bon moyen de comprendre tout ce qu'on faisait au fur et à mesure. 
