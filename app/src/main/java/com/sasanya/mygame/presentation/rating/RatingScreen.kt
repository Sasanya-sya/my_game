package com.sasanya.mygame.presentation.rating

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sasanya.mygame.domain.model.ContestRules
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.RatingRules
import com.sasanya.mygame.domain.model.Regions
import com.sasanya.mygame.presentation.components.PetPhoto

@Composable
fun RatingScreen(viewModel: RatingViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Рейтинг", style = MaterialTheme.typography.headlineSmall)
        Text("Регион: ${state.regionTitle}  ·  Монеты: ${state.coins}")
        Text(
            text = "Лайк даёт питомцу +${RatingRules.LIKE_RATING} к рейтингу. " +
                "Свой рейтинг можно поднять за ${RatingRules.BOOST_COST} монет: +${RatingRules.BOOST_RATING}.",
            style = MaterialTheme.typography.bodyMedium,
        )
        state.message?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.primary)
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Выборы региона", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (state.leaderName != null) {
                        "Сейчас лидирует ${state.leaderName}, рейтинг ${state.leaderRating}"
                    } else {
                        "Пока нет лидера"
                    },
                )
                state.daysLeft?.let { days ->
                    Text("До конца выборов: $days дн.")
                }
                Text("Победитель своего питомца получает ${ContestRules.WINNER_COINS} монет.")
                Button(
                    onClick = viewModel::finishContest,
                    enabled = state.leaderName != null,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Подвести итоги")
                }
                state.winners.take(3).forEach { winner ->
                    Text("Прошлый победитель: ${winner.petName} · ${winner.rating}")
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.ranking.isEmpty()) {
                item {
                    Text("В этом регионе пока нет анкет.")
                }
            }
            itemsIndexed(state.ranking, key = { _, pet -> pet.id }) { index, pet ->
                RankingRow(
                    place = index + 1,
                    pet = pet,
                    canBoost = state.canBoost,
                    onBoost = { viewModel.boost(pet.id) },
                )
            }
            if (state.ownPetsOutsideRegion.isNotEmpty()) {
                item {
                    Text(
                        text = "Ваши питомцы в другом регионе",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                itemsIndexed(
                    state.ownPetsOutsideRegion,
                    key = { _, pet -> "own-${pet.id}" },
                ) { _, pet ->
                    RankingRow(
                        place = null,
                        pet = pet,
                        canBoost = state.canBoost,
                        onBoost = { viewModel.boost(pet.id) },
                        regionTitle = Regions.find(pet.regionCode).title,
                    )
                }
            }
        }
    }
}

@Composable
private fun RankingRow(
    place: Int?,
    pet: Pet,
    canBoost: Boolean,
    onBoost: () -> Unit,
    regionTitle: String? = null,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            if (place != null) {
                Text("$place", style = MaterialTheme.typography.headlineSmall)
            }
            PetPhoto(
                photoPath = pet.photoPaths.firstOrNull(),
                petName = pet.name,
                modifier = Modifier
                    .height(64.dp)
                    .fillMaxWidth(0.22f)
                    .clip(RoundedCornerShape(12.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(pet.name, style = MaterialTheme.typography.titleMedium)
                Text("${pet.species} · рейтинг ${pet.rating}")
                if (pet.isOwnedByCurrentUser) {
                    Text("Ваш питомец")
                }
                regionTitle?.let { title ->
                    Text("Регион: $title")
                }
                if (pet.isOwnedByCurrentUser) {
                    Button(
                        onClick = onBoost,
                        enabled = canBoost,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (canBoost) {
                                "Поднять за ${RatingRules.BOOST_COST} монет"
                            } else {
                                "Нужно ${RatingRules.BOOST_COST} монет"
                            },
                        )
                    }
                }
            }
        }
    }
}
