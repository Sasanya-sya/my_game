package com.sasanya.mygame.presentation.petedit

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sasanya.mygame.presentation.components.PetPhoto

@Composable
fun PetEditorScreen(
    viewModel: PetEditorViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.addPhoto(uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Text(
                text = if (state.canEditPhotos) "Анкета питомца" else "Новый питомец",
                style = MaterialTheme.typography.headlineSmall,
            )
        }

        OutlinedTextField(
            value = state.name,
            onValueChange = viewModel::onNameChange,
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.species,
            onValueChange = viewModel::onSpeciesChange,
            label = { Text("Вид") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.bio,
            onValueChange = viewModel::onBioChange,
            label = { Text("Описание") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )

        Button(
            onClick = viewModel::save,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.canEditPhotos) "Сохранить анкету" else "Создать питомца")
        }

        if (state.canEditPhotos) {
            Text("Фото: ${state.pet?.photoCount ?: 0} из 5", style = MaterialTheme.typography.titleMedium)
            val photos = state.pet?.photoPaths.orEmpty()
            if (photos.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(photos, key = { it }) { path ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            PetPhoto(
                                photoPath = path,
                                petName = state.name,
                                modifier = Modifier
                                    .height(120.dp)
                                    .fillParentMaxWidth(0.42f)
                                    .clip(RoundedCornerShape(16.dp)),
                            )
                            OutlinedButton(onClick = { viewModel.deletePhoto(path) }) {
                                Text("Удалить")
                            }
                        }
                    }
                }
            }
            Button(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                enabled = (state.pet?.photoCount ?: 0) < 5,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if ((state.pet?.photoCount ?: 0) < 5) "Добавить фото" else "Лимит 5 фото")
            }
        } else {
            Text(
                text = "Сначала сохраните анкету, затем можно загрузить до 5 фото.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        state.message?.let { message ->
            Text(text = message, color = MaterialTheme.colorScheme.primary)
        }
    }
}
