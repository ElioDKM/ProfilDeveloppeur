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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProfilDeveloppeurTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ProfileScreen(
                        profile = sampleProfile(),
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

// Écran principal : reçoit le profil en paramètre
@Composable
fun ProfileScreen(
    profile: DeveloperProfile,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        ProfileCard(
            name = profile.name,
            role = profile.role,
            description = profile.description,
            skills = profile.skills,
            isAvailable = profile.isAvailable,
            onContactClick = { /* Plus tard : ouvrir un écran de contact */ },
            onAvailabilityClick = { /* Plus tard : afficher les détails */ },
            // padding externe
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        )
    }
}

// La fiche
@Composable
fun ProfileCard(
    name: String,
    role: String,
    description: String,
    skills: List<String>,
    isAvailable: Boolean,
    onContactClick: () -> Unit,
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
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = description,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            SkillList(
                skills = skills,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            AvailabilityInfo(
                isAvailable = isAvailable,
                onClick = onAvailabilityClick,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            ContactButton(
                text = "Contacter",
                onClick = onContactClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ProfileHeader(name: String, role: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = name)
        Text(text = role)
    }
}

// compétences : réutilise SkillItem pour chaque compétence
@Composable
fun SkillList(skills: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = "Compétences :")
        skills.forEach { skill ->
            SkillItem(skill = skill, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
fun SkillItem(skill: String, modifier: Modifier = Modifier) {
    Text(text = "• $skill", modifier = modifier)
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

// Bouton d'action réutilisable
@Composable
fun ContactButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier) {
        Text(text = text)
    }
}

// les previews
@Preview(showBackground = true, name = "Profil Elio - Clair")
@Composable
fun ProfileElioLightPreview() {
    ProfilDeveloppeurTheme(darkTheme = false) {
        ProfileScreen(profile = sampleProfile())
    }
}

@Preview(showBackground = true, name = "Profil Elio - Sombre")
@Composable
fun ProfileElioDarkPreview() {
    ProfilDeveloppeurTheme(darkTheme = true) {
        ProfileScreen(profile = sampleProfile())
    }
}

@Preview(showBackground = true, name = "Profil Sarah - Non disponible")
@Composable
fun ProfileFullstackUnavailablePreview() {
    ProfilDeveloppeurTheme(darkTheme = false) {
        ProfileScreen(profile = sampleProfileFullstack())
    }
}