package com.sasanya.mygame.presentation.registration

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
fun RegistrationScreen(viewModel: RegistrationViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val region = Regions.find(state.regionCode)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Регистрация", style = MaterialTheme.typography.headlineSmall)
        Text("Укажите имя и регион. Регион задаёт язык и ленту питомцев.")
        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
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
        Button(
            onClick = viewModel::register,
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Начать")
        }
        state.message?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }
    }
}
