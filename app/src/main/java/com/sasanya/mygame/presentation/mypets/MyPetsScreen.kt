package com.sasanya.mygame.presentation.mypets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.presentation.components.PetPhoto

@Composable
fun MyPetsScreen(
    viewModel: MyPetsViewModel,
    onAddPet: () -> Unit,
    onOpenPet: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Мои питомцы", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Бесплатный план: 2 питомца и до 5 фото на каждого.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Button(
            onClick = onAddPet,
            enabled = state.canAddPet,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (state.canAddPet) "Добавить питомца" else "Лимит питомцев достигнут")
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(state.pets, key = { it.id }) { pet ->
                MyPetCard(pet = pet, onClick = { onOpenPet(pet.id) })
            }
        }
    }
}

@Composable
private fun MyPetCard(
    pet: Pet,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PetPhoto(
                photoPath = pet.photoPaths.firstOrNull(),
                petName = pet.name,
                modifier = Modifier
                    .height(88.dp)
                    .fillMaxWidth(0.32f)
                    .clip(RoundedCornerShape(16.dp)),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(pet.name, style = MaterialTheme.typography.titleLarge)
                Text("${pet.species} · рейтинг ${pet.rating}")
                Text(pet.bio, maxLines = 2)
                Text("Загружено фото: ${pet.photoCount} из 5")
            }
        }
    }
}
