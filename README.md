# Profil développeur interactif

## 1. Description de l'application

Cette application Android présente le profil d'un développeur sous la forme d'un petit portfolio interactif réalisé avec Jetpack Compose.

L'utilisateur peut maintenant :

- **rechercher un projet** par son titre, une technologie utilisée ou un mot de sa description ;
- **ajouter ou retirer un projet des favoris** grâce à un bouton cœur sur chaque carte ;
- **afficher uniquement les projets favoris** ou revenir à tous les projets ;
- **voir le nombre de projets affichés**, qui se met à jour avec la recherche et le filtre ;
- **afficher ou masquer les informations de contact** (email, localisation, disponibilité).

Les données restent locales (écrites en Kotlin). L'état principal de l'écran est géré par un `ViewModel` qui l'expose avec un `StateFlow`.

## 2. États gérés par l'application

L'état principal de l'écran est regroupé dans la classe `ProfileUiState` :

- **`profile`** : les informations fixes du développeur (nom, rôle, description, contact, compétences et liste complète des projets) ;
- **`projects`** : la liste des projets actuellement affichés, après recherche et filtre ;
- **`searchQuery`** : le texte saisi dans le champ de recherche ;
- **`showOnlyFavorites`** : indique si le filtre « favoris uniquement » est activé ;
- **`favoriteProjectIds`** : les identifiants des projets marqués comme favoris.

Le nombre de projets affichés n'est pas un état séparé : il est calculé directement à partir de `projects.size`.

## 3. État local

**Quel état avez-vous conservé directement dans un composable et pourquoi ?**

- L'état **`isExpanded`** est conservé dans le composable `ContactSection`. Il indique si les informations de contact sont affichées ou masquées.
- Il est géré avec `rememberSaveable { mutableStateOf(false) }`.
- Il reste local parce que c'est un simple **détail d'affichage** qui ne concerne que cette zone. Aucune autre partie de l'écran n'en a besoin, et il ne fait pas partie des données principales de l'application (projets, recherche, favoris). Le placer dans le `ViewModel` alourdirait l'état principal sans rien apporter.
- J'ai choisi `rememberSaveable` plutôt que `remember` pour que la zone reste ouverte après une recréation de l'écran, par exemple une rotation.

## 4. State Hoisting

**Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?**

- `ProfileScreen` ne contient aucun `remember`, `mutableStateOf` ni `StateFlow` pour l'état principal.
- Il reçoit toutes les **valeurs** à afficher en paramètres : `profile`, `projects`, `searchQuery`, `showOnlyFavorites` et `favoriteProjectIds`.
- Il reçoit toutes les **actions** sous forme de callbacks : `onSearchQueryChange`, `onFavoriteClick`, `onToggleFavoriteFilter`, etc.
- Il ne décide pas comment l'état est stocké ni modifié : il **affiche** les valeurs reçues et **signale** les événements au parent.
- Grâce à cela, il peut être affiché dans les previews avec des valeurs fixes, sans `ViewModel`.
- Les composants enfants suivent le même principe. Par exemple, `ProjectCard` reçoit `isFavorite` et `onFavoriteClick`, sans connaître la liste complète des favoris.

## 5. ViewModel

**Quel est le rôle de votre ViewModel dans cette application ?**

- `ProfileViewModel` **possède l'état principal** de l'écran profil.
- Il contient les données locales du profil et la logique de filtrage (fonction privée `filterProjects()`), qui combine la recherche et le filtre favoris.
- Il expose les **actions utilisateur** sous forme de fonctions :
    - `onSearchQueryChange(newValue)` : met à jour la recherche ;
    - `onFavoriteClick(projectId)` : ajoute ou retire un projet des favoris ;
    - `onToggleFavoriteFilter()` : active ou désactive le filtre « favoris uniquement ».
- Après chaque action, il produit un **nouvel état** avec `update { currentState -> currentState.copy(...) }` et recalcule la liste affichée.
- Il ne dépend d'aucun composant Compose de l'interface.
- Il conserve aussi son état lorsque l'écran est recréé, par exemple lors d'une rotation.

## 6. StateFlow

**Comment l'interface est-elle informée lorsqu'un état change ?**

- Dans le `ViewModel`, l'état est stocké dans un `MutableStateFlow` **privé** (`_uiState`) : seul le `ViewModel` peut le modifier.
- L'interface observe une version **publique en lecture seule** (`uiState`), obtenue avec `asStateFlow()`.
- Dans `ProfileContainer`, `viewModel.uiState.collectAsState()` transforme ce `StateFlow` en état observé par Compose.
- Quand l'utilisateur fait une action, l'écran appelle un callback, puis le `ViewModel` publie un nouvel état dans le `StateFlow`.
- `collectAsState()` reçoit automatiquement cette nouvelle valeur, et Compose **recompose** les parties de l'écran concernées (liste, compteur, cœurs, bouton de filtre).
- En résumé : le `ViewModel` publie un état, Compose l'observe, et l'interface se met à jour quand l'état change.

## 7. Organisation du code

Le circuit des données est le suivant :

- **Les données descendent** : du `ViewModel` vers le container, puis vers l'écran et les cartes.
- **Les événements remontent** : des cartes vers l'écran, puis vers le `ViewModel` via les callbacks.

Rôle des principaux éléments :

- **`ProfileUiState`** : `data class` qui représente l'état complet de l'écran ;
- **`ProfileViewModel`** : possède l'état (`StateFlow`), contient la logique de filtrage et les actions utilisateur ;
- **`ProfileContainer`** : récupère le `ViewModel` avec `viewModel()`, collecte le `StateFlow` et transmet les valeurs et les fonctions du `ViewModel` à l'écran ;
- **`ProfileScreen`** : écran principal stateless, une `LazyColumn` qui affiche le profil, la recherche, le filtre, le compteur et la liste des projets ;
- **`ProjectCard`** : carte réutilisable d'un projet, avec un bouton cœur pour les favoris ;
- **`ContactSection`** : zone contact repliable, qui contient l'état local `isExpanded` ;
- **`ProfileCard`, `ProfileHeader`, `SkillList`, `SkillChip`, `ContactInfoField`, `ProfileActions`** : composants d'affichage réutilisables repris du devoir précédent ;
- **`MainActivity`** : affiche simplement `ProfileContainer` dans le thème de l'application.

Previews :

- **Preview 1** : recherche vide, tous les projets affichés, aucun favori (thème clair) ;
- **Preview 2** : recherche « kotlin » active, filtre favoris activé, plusieurs favoris (thème sombre) ;
- **Preview 3** : autre profil, recherche sans résultat.

Les previews utilisent directement l'écran stateless `ProfileScreen` et ne dépendent pas du `ViewModel`.

## 8. Capture d'écran

![Capture de l'application](img_1.png)

## 9. Lien du dépôt

https://github.com/ElioDKM/ProfilDeveloppeur/tree/CC3