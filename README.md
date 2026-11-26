# Profil développeur – Amélioration UI

## Description

Cette application Android présente le profil d'un développeur sous forme d'un écran Compose complet et défilant.
On y trouve un en-tête avec avatar et badge de disponibilité, une courte description, les compétences, une zone de contact, la liste des projets et deux boutons d'action.
Toutes les données sont locales (écrites en Kotlin dans des `data class`) et les clics sont exposés via des callbacks vides.
L'interface utilise un thème Material 3 personnalisé, avec un rendu clair et un rendu sombre.

## Composants Compose utilisés

| Composant                           | Utilisation                                                                                 |
|-------------------------------------|---------------------------------------------------------------------------------------------|
| `Text`                              | Nom, rôle, description, titres de section, informations des projets                         |
| `Button`                            | Boutons « Contacter » et « Portfolio » (`ActionButton`)                                     |
| `Icon`                              | Icônes des champs contact, du titre « Contact » et des boutons                              |
| `Image`                             | Avatar du profil (`ProfileAvatar`)                                                          |
| `Card`                              | Zone contact (`ContactSection`) et cartes projet (`ProjectCard`)                            |
| `OutlinedTextField` (lecture seule) | Email, localisation et disponibilité (`ContactInfoField`)                                   |
| `Surface`                           | Carte de présentation, avatar rond, badge, compétences (`SkillChip`), zone de disponibilité |

## Layouts utilisés

| Layout    | Utilisation                                                                                                            |
|-----------|------------------------------------------------------------------------------------------------------------------------|
| `Column`  | Organisation verticale du contenu des cartes                                                                           |
| `Row`     | Avatar + nom/rôle dans l'en-tête, icône + titre « Contact », les deux boutons d'action côte à côte (avec `weight(1f)`) |
| `Box`     | Badge « Dispo » superposé en bas à droite de l'avatar (`Modifier.align(Alignment.BottomEnd)`)                          |
| `Spacer`  | Espaces entre l'avatar et le texte, entre l'icône et le texte des boutons, entre les sections                          |
| `Surface` | Zones visuelles qui utilisent les couleurs et les formes du thème                                                      |

## Listes avec LazyColumn et LazyRow

- **`LazyColumn`** : tout l'écran (`ProfileScreen`) est une seule `LazyColumn`. Elle contient des éléments uniques avec `item { }` (carte de présentation, contact, titre « Projets », boutons) et la liste des projets avec `items(profile.projects, key = { it.id })`. Chaque projet est affiché avec le composable réutilisable `ProjectCard`. Le `key` donne une identité stable à chaque élément.
- **`LazyRow`** : les compétences sont affichées horizontalement avec `items(skills)`, chaque compétence étant un `SkillChip`. La ligne défile si les compétences dépassent la largeur de l'écran.
- Une `LazyRow` peut être placée dans un `item` de la `LazyColumn` sans conflit.
- Ajouter un projet ou une compétence dans `sampleProfile()` suffit : l'interface s'adapte sans modification.

## Choix du thème

- Le thème `ProfilDeveloppeurTheme` (fichier `Theme.kt`) définit une **palette bleue** claire et une palette sombre (`lightColorScheme` / `darkColorScheme`), choisies avec `isSystemInDarkTheme()`.
- La couleur dynamique (Material You) a été retirée pour que l'identité visuelle de l'application reste la même sur tous les téléphones.
- Des **formes** personnalisées (`Shapes` : arrondis de 8 à 28 dp) et une **typographie** personnalisée (`Typography` : titres en gras, textes de corps lisibles) sont fournies à `MaterialTheme`.
- Aucune couleur n'est écrite en dur dans les écrans : tout passe par `MaterialTheme.colorScheme`, `MaterialTheme.typography` et `MaterialTheme.shapes`. Le même code s'affiche donc correctement en clair et en sombre.
- Les previews `Profil Elio - Clair` et `Profil Elio - Sombre` permettent de vérifier le contraste dans les deux modes.

## Capture d'écran

![Capture de l'application](img.png)

## Quelles notions du chapitre Compose UI avez-vous réutilisées dans cette application ?

J'ai réutilisé les composants fondamentaux (`Text`, `Button`, `Icon`, `Image`, `Card`, `OutlinedTextField` en lecture seule), les layouts (`Column`, `Row`, `Box`, `Spacer`, `Surface`), les listes modernes (`LazyColumn` pour l'écran et les projets, `LazyRow` pour les compétences) avec des composables réutilisables pour chaque élément (`ProjectCard`, `SkillChip`, `ContactInfoField`, `ActionButton`), et Material Design 3 avec un thème personnalisé (couleurs, typographie, formes) en mode clair et sombre.
J'ai aussi conservé les bonnes pratiques du premier devoir : données passées en paramètres, `modifier: Modifier = Modifier`, padding externe/interne, callbacks remontés jusqu'à `MainActivity`, previews multiples et accessibilité (`contentDescription`, `Role.Button`).

## Lien du dépôt

https://github.com/ElioDKM/ProfilDeveloppeur/tree/CC2