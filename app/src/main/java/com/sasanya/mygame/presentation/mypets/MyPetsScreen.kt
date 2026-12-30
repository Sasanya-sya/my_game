package com.sasanya.mygame.presentation.mypets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sasanya.mygame.domain.model.Pet

@Composable
fun MyPetsScreen(viewModel: MyPetsViewModel) {
    val pets by viewModel.pets.collectAsStateWithLifecycle()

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
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(pets, key = { it.id }) { pet ->
                MyPetCard(pet)
            }
        }
    }
}

@Composable
private fun MyPetCard(pet: Pet) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(pet.name, style = MaterialTheme.typography.titleLarge)
            Text("${pet.species} · рейтинг ${pet.rating}")
            Text(pet.bio)
            Text("Загружено фото: ${pet.photoCount} из 5")
        }
    }
}
