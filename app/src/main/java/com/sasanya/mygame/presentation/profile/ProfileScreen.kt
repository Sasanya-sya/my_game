package com.sasanya.mygame.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sasanya.mygame.domain.model.Regions

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(viewModel: ProfileViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val region = Regions.find(state.regionCode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Профиль", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Регион и язык", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Regions.all.forEach { item ->
                FilterChip(
                    selected = item.code == state.regionCode,
                    onClick = { viewModel.onRegionChange(item.code) },
                    label = { Text(item.title) },
                )
            }
        }
        Text("Язык интерфейса региона: ${region.languageCode}")
        Button(onClick = viewModel::save, modifier = Modifier.fillMaxWidth()) {
            Text("Сохранить")
        }
        state.message?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.primary)
        }
        state.profile?.let { profile ->
            Text("Монеты: ${profile.coins}")
            Text("Лимит питомцев: ${profile.petLimit}")
            Text("Лимит фото на питомца: ${profile.photoLimitPerPet}")
        }
    }
}
