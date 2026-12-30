package com.sasanya.mygame.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Style
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Feed("feed", "Лента", Icons.Outlined.Style),
    MyPets("my_pets", "Мои питомцы", Icons.Outlined.Pets),
    Profile("profile", "Профиль", Icons.Outlined.Person),
}
