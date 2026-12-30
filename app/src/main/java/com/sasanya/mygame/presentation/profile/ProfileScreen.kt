package com.sasanya.mygame.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ProfileScreen(viewModel: ProfileViewModel) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Профиль", style = MaterialTheme.typography.headlineSmall)
        if (profile == null) {
            Text("Загрузка...")
        } else {
            Text("Имя: ${profile!!.displayName}")
            Text("Регион: ${profile!!.regionCode}")
            Text("Монеты: ${profile!!.coins}")
            Text("Лимит питомцев: ${profile!!.petLimit}")
            Text("Лимит фото на питомца: ${profile!!.photoLimitPerPet}")
            Text(
                text = "Регистрация, регионы и донат появятся на следующих этапах.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
