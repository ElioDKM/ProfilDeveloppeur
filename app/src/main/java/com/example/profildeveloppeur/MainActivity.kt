package com.example.profildeveloppeur

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.profildeveloppeur.ui.theme.ProfilDeveloppeurTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.material.icons.filled.Search
import kotlinx.coroutines.flow.update
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfilDeveloppeurTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProfileContainer(
                        onContactClick = { /* Plus tard : ouvrir un écran de contact */ },
                        onPortfolioClick = { /* Plus tard : ouvrir le portfolio */ },
                        onAvailabilityClick = { /* Plus tard : afficher les détails */ },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// DONNÉES LOCALES

data class ProjectUi(
    val id: Int,
    val title: String,
    val description: String,
    val technologies: String
)

// Toutes les informations du profil
data class DeveloperProfile(
    val name: String,
    val role: String,
    val description: String,
    val email: String,
    val location: String,
    val isAvailable: Boolean,
    val skills: List<String>,
    val projects: List<ProjectUi>
)

// profil 1
fun sampleProfile(): DeveloperProfile {
    return DeveloperProfile(
        name = "Elio Dikoume",
        role = "Développeur fullstack junior",
        description = "Étudiant passionné par le développement, je découvre Jetpack Compose.",
        email = "elio.dikoume@email.com",
        location = "Paris, France",
        isAvailable = true,
        skills = listOf("Kotlin", "Jetpack Compose", "Git", "JavaScript", "SQL"),
        projects = listOf(
            ProjectUi(
                id = 1,
                title = "Product Explorer",
                description = "Application Android de catalogue produits.",
                technologies = "Kotlin · Jetpack Compose · Material 3"
            ),
            ProjectUi(
                id = 2,
                title = "Profil développeur",
                description = "Fiche de présentation développeur en Compose.",
                technologies = "Kotlin · Jetpack Compose"
            ),
            ProjectUi(
                id = 3,
                title = "Site portfolio",
                description = "Site personnel présentant mes projets.",
                technologies = "HTML · CSS · JavaScript"
            )
        )
    )
}

// profil 2
fun sampleProfileFullstack(): DeveloperProfile {
    return DeveloperProfile(
        name = "Sarah Dupont",
        role = "Développeuse full-stack",
        description = "5 ans d'expérience sur des applications web et mobiles.",
        email = "sarah.dupont@email.com",
        location = "Lyon, France",
        isAvailable = false,
        skills = listOf("React", "Node.js", "PostgreSQL", "Docker"),
        projects = listOf(
            ProjectUi(
                id = 1,
                title = "Plateforme e-commerce",
                description = "Boutique en ligne avec paiement et back-office.",
                technologies = "React · Node.js · PostgreSQL"
            ),
            ProjectUi(
                id = 2,
                title = "API de réservation",
                description = "API REST pour la gestion de rendez-vous.",
                technologies = "Node.js · Docker"
            )
        )
    )
}

// ÉTAT UI DE L'ÉCRAN
data class ProfileUiState(
    val profile: DeveloperProfile,
    val projects: List<ProjectUi> = emptyList(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: List<Int> = emptyList()
)

// VIEWMODEL
class ProfileViewModel : ViewModel() {
    private val profile: DeveloperProfile = sampleProfile()
    private val _uiState = MutableStateFlow(
        ProfileUiState(
            profile = profile,
            projects = profile.projects
        )
    )
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private fun filterProjects(
        searchQuery: String,
        showOnlyFavorites: Boolean,
        favoriteProjectIds: List<Int>
    ): List<ProjectUi> {
        return profile.projects.filter { project ->
            val matchesSearch =
                project.title.contains(searchQuery, ignoreCase = true) ||
                        project.technologies.contains(searchQuery, ignoreCase = true) ||
                        project.description.contains(searchQuery, ignoreCase = true)

            val matchesFavorite =
                !showOnlyFavorites || favoriteProjectIds.contains(project.id)

            matchesSearch && matchesFavorite
        }
    }
    fun onSearchQueryChange(newValue: String) {
        _uiState.update { currentState ->
            currentState.copy(
                searchQuery = newValue,
                projects = filterProjects(
                    searchQuery = newValue,
                    showOnlyFavorites = currentState.showOnlyFavorites,
                    favoriteProjectIds = currentState.favoriteProjectIds
                )
            )
        }
    }
    fun onFavoriteClick(projectId: Int) {
        _uiState.update { currentState ->
            val newFavoriteIds =
                if (currentState.favoriteProjectIds.contains(projectId)) {
                    currentState.favoriteProjectIds - projectId
                } else {
                    currentState.favoriteProjectIds + projectId
                }
            currentState.copy(
                favoriteProjectIds = newFavoriteIds,
                projects = filterProjects(
                    searchQuery = currentState.searchQuery,
                    showOnlyFavorites = currentState.showOnlyFavorites,
                    favoriteProjectIds = newFavoriteIds
                )
            )
        }
    }
    fun onToggleFavoriteFilter() {
        _uiState.update { currentState ->
            val newShowOnlyFavorites = !currentState.showOnlyFavorites
            currentState.copy(
                showOnlyFavorites = newShowOnlyFavorites,
                projects = filterProjects(
                    searchQuery = currentState.searchQuery,
                    showOnlyFavorites = newShowOnlyFavorites,
                    favoriteProjectIds = currentState.favoriteProjectIds
                )
            )
        }
    }
}

// CONTAINER
@Composable
fun ProfileContainer(
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    onAvailabilityClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    ProfileScreen(
        profile = uiState.profile,
        projects = uiState.projects,
        searchQuery = uiState.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        favoriteProjectIds = uiState.favoriteProjectIds,
        onFavoriteClick = viewModel::onFavoriteClick,
        showOnlyFavorites = uiState.showOnlyFavorites,
        onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
        onContactClick = onContactClick,
        onPortfolioClick = onPortfolioClick,
        onAvailabilityClick = onAvailabilityClick,
        modifier = modifier
    )
}

// Écran principal : une seule LazyColumn qui fait défiler toutes les sections
@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    projects: List<ProjectUi>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    favoriteProjectIds: List<Int>,
    onFavoriteClick: (Int) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleFavoriteFilter: () -> Unit,
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    onAvailabilityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        // padding externe : éloigne tout le contenu des bords de l'écran
        contentPadding = PaddingValues(24.dp),
        // espace régulier entre chaque section
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            ProfileCard(
                name = profile.name,
                role = profile.role,
                description = profile.description,
                skills = profile.skills,
                isAvailable = profile.isAvailable,
                onAvailabilityClick = onAvailabilityClick,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            ContactSection(
                email = profile.email,
                location = profile.location,
                isAvailable = profile.isAvailable
            )
        }

        item {
            Text(
                text = "Projets",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                label = { Text(text = "Rechercher un projet") },
                placeholder = { Text(text = "Titre, techno, description...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(onClick = onToggleFavoriteFilter) {
                Icon(
                    imageVector = if (showOnlyFavorites) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = null,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showOnlyFavorites) {
                        "Afficher tous les projets"
                    } else {
                        "Favoris uniquement"
                    }
                )
            }
        }

        item {
            Text(
                text = projectCountLabel(projects.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (projects.isEmpty()) {
            item {
                Text(
                    text = if (showOnlyFavorites && searchQuery.isEmpty()) {
                        "Aucun projet en favori pour le moment."
                    } else {
                        "Aucun projet ne correspond à votre recherche."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        items(
            items = projects,
            key = { project -> project.id }
        ) { project ->
            ProjectCard(
                project = project,
                isFavorite = favoriteProjectIds.contains(project.id),
                onFavoriteClick = {
                    onFavoriteClick(project.id)
                }
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            ProfileActions(
                onContactClick = onContactClick,
                onPortfolioClick = onPortfolioClick
            )
        }
    }
}

fun projectCountLabel(count: Int): String {
    return when (count) {
        0 -> "Aucun projet affiché"
        1 -> "1 projet affiché"
        else -> "$count projets affichés"
    }
}

// Carte de présentation : en-tête, description, compétences, disponibilité
@Composable
fun ProfileCard(
    name: String,
    role: String,
    description: String,
    skills: List<String>,
    isAvailable: Boolean,
    onAvailabilityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.large
    ) {
        // padding interne
        Column(modifier = Modifier.padding(16.dp)) {
            ProfileHeader(
                name = name,
                role = role,
                isAvailable = isAvailable,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            SkillList(
                skills = skills,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            AvailabilityInfo(
                isAvailable = isAvailable,
                onClick = onAvailabilityClick
            )
        }
    }
}
@Composable
fun ProfileHeader(
    name: String,
    role: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatar(name = name, isAvailable = isAvailable)

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = role,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

// avatar rond + badge superposé en bas à droite
@Composable
fun ProfileAvatar(
    name: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.size(88.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "Photo de profil de $name"
            )
        }

        // seulement si le profil est disponible
        if (isAvailable) {
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(
                    text = "Dispo",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

// Compétences : titre + liste horizontale
@Composable
fun SkillList(
    skills: List<String>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Compétences",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(skills) { skill ->
                SkillChip(skill = skill)
            }
        }
    }
}

@Composable
fun SkillChip(
    skill: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ) {
        Text(
            text = skill,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

// Zone cliquable
@Composable
fun AvailabilityInfo(
    isAvailable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = if (isAvailable) "Disponible pour un stage" else "Non disponible"
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Voir la disponibilité : $label" }
    ) {
        Text(text = label, modifier = Modifier.padding(12.dp))
    }
}

// Champ d'information en lecture seule, réutilisable (email, ville, disponibilité...)
@Composable
fun ContactInfoField(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(text = label) },
        leadingIcon = {
            Icon(imageVector = icon, contentDescription = null)
        },
        modifier = modifier.fillMaxWidth()
    )
}

// Zone contact regroupée dans une Card
@Composable
fun ContactSection(
    email: String,
    location: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Contact",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            TextButton(onClick = { isExpanded = !isExpanded }) {
                Text(
                    text = if (isExpanded) {
                        "Masquer les informations de contact"
                    } else {
                        "Afficher les informations de contact"
                    }
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = null
                )
            }

            if (isExpanded) {
                ContactInfoField(
                    label = "Email",
                    value = email,
                    icon = Icons.Default.Email
                )
                ContactInfoField(
                    label = "Localisation",
                    value = location,
                    icon = Icons.Default.LocationOn,
                    modifier = Modifier.padding(top = 8.dp)
                )
                ContactInfoField(
                    label = "Disponibilité",
                    value = if (isAvailable) "Disponible pour un stage" else "Non disponible",
                    icon = Icons.Default.DateRange,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

// Carte réutilisable d'un projet, avec un bouton cœur pour les favoris
@Composable
fun ProjectCard(
    project: ProjectUi,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = project.description,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = project.technologies,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    imageVector = if (isFavorite) {
                        Icons.Default.Favorite
                    } else {
                        Icons.Default.FavoriteBorder
                    },
                    contentDescription = if (isFavorite) {
                        "Retirer ${project.title} des favoris"
                    } else {
                        "Ajouter ${project.title} aux favoris"
                    },
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// Bouton d'action réutilisable : icône + texte, le clic est remonté au parent
@Composable
fun ActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text)
    }
}

@Composable
fun ProfileActions(
    onContactClick: () -> Unit,
    onPortfolioClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionButton(
            text = "Contacter",
            icon = Icons.Default.Email,
            onClick = onContactClick,
            modifier = Modifier.weight(1f)
        )
        ActionButton(
            text = "Portfolio",
            icon = Icons.Default.Language,
            onClick = onPortfolioClick,
            modifier = Modifier.weight(1f)
        )
    }
}

// PREVIEWS

// Preview 1 : recherche vide, tous les projets affichés, aucun favori
@Preview(showBackground = true, name = "1 - Tous les projets (clair)")
@Composable
fun ProfileScreenDefaultPreview() {
    val profile = sampleProfile()
    ProfilDeveloppeurTheme(darkTheme = false) {
        ProfileScreen(
            profile = profile,
            projects = profile.projects,
            searchQuery = "",
            onSearchQueryChange = {},
            favoriteProjectIds = emptyList(),
            onFavoriteClick = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            onContactClick = {},
            onPortfolioClick = {},
            onAvailabilityClick = {}
        )
    }
}

// Preview 2 : recherche active, filtre favoris activé, plusieurs favoris
@Preview(showBackground = true, name = "2 - Recherche + favoris (sombre)")
@Composable
fun ProfileScreenFilteredPreview() {
    val profile = sampleProfile()
    val favoriteIds = listOf(1, 2)
    ProfilDeveloppeurTheme(darkTheme = true) {
        ProfileScreen(
            profile = profile,
            projects = profile.projects.filter { project ->
                project.technologies.contains("kotlin", ignoreCase = true) &&
                        favoriteIds.contains(project.id)
            },
            searchQuery = "kotlin",
            onSearchQueryChange = {},
            favoriteProjectIds = favoriteIds,
            onFavoriteClick = {},
            showOnlyFavorites = true,
            onToggleFavoriteFilter = {},
            onContactClick = {},
            onPortfolioClick = {},
            onAvailabilityClick = {}
        )
    }
}

// Preview 3 : un autre profil, aucun résultat pour la recherche
@Preview(showBackground = true, name = "3 - Autre profil, aucun résultat")
@Composable
fun ProfileScreenEmptyResultPreview() {
    val profile = sampleProfileFullstack()
    ProfilDeveloppeurTheme(darkTheme = false) {
        ProfileScreen(
            profile = profile,
            projects = emptyList(),
            searchQuery = "swift",
            onSearchQueryChange = {},
            favoriteProjectIds = listOf(1),
            onFavoriteClick = {},
            showOnlyFavorites = false,
            onToggleFavoriteFilter = {},
            onContactClick = {},
            onPortfolioClick = {},
            onAvailabilityClick = {}
        )
    }
}