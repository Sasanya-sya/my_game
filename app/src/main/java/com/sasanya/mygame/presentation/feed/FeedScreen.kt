package com.sasanya.mygame.presentation.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.presentation.components.PetPhoto

@Composable
fun FeedScreen(viewModel: FeedViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentPet = state.pets.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Монеты: ${state.coins}  ·  Регион: ${state.regionTitle}",
            style = MaterialTheme.typography.titleMedium,
        )
        state.lastRewardMessage?.let { message ->
            Text(text = message, color = MaterialTheme.colorScheme.primary)
        }

        if (currentPet == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Анкеты закончились. Загляните позже.")
            }
        } else {
            PetCard(pet = currentPet, modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FilledTonalButton(
                    onClick = viewModel::skipCurrentPet,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Пропустить")
                }
                Button(
                    onClick = viewModel::likeCurrentPet,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Лайк")
                }
            }
        }
    }
}

@Composable
private fun PetCard(
    pet: Pet,
    modifier: Modifier = Modifier,
) {
    val photos = pet.photoPaths.ifEmpty { listOf("") }
    val pagerState = rememberPagerState(pageCount = { photos.size })

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    PetPhoto(
                        photoPath = photos[page].ifBlank { null },
                        petName = pet.name,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = "${pagerState.currentPage + 1}/${photos.size}",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(text = pet.name, style = MaterialTheme.typography.headlineSmall)
                Text(text = pet.species, style = MaterialTheme.typography.titleMedium)
                Text(text = pet.bio, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Рейтинг: ${pet.rating}  ·  Фото: ${pet.photoCount}/5",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
