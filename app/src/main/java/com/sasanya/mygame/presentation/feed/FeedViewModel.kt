package com.sasanya.mygame.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.RatingRules
import com.sasanya.mygame.domain.model.Regions
import com.sasanya.mygame.domain.usecase.LikePetUseCase
import com.sasanya.mygame.domain.usecase.ObserveFeedUseCase
import com.sasanya.mygame.domain.usecase.ObserveProfileUseCase
import com.sasanya.mygame.domain.usecase.SkipPetUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FeedUiState(
    val pets: List<Pet> = emptyList(),
    val coins: Int = 0,
    val regionTitle: String = "Россия",
    val lastRewardMessage: String? = null,
)

class FeedViewModel(
    observeFeedUseCase: ObserveFeedUseCase,
    observeProfileUseCase: ObserveProfileUseCase,
    private val likePetUseCase: LikePetUseCase,
    private val skipPetUseCase: SkipPetUseCase,
) : ViewModel() {

    private val rewardMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FeedUiState> = combine(
        observeFeedUseCase(),
        observeProfileUseCase(),
        rewardMessage,
    ) { pets, profile, message ->
        FeedUiState(
            pets = pets,
            coins = profile.coins,
            regionTitle = Regions.find(profile.regionCode).title,
            lastRewardMessage = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FeedUiState(),
    )

    fun likeCurrentPet() {
        val petId = uiState.value.pets.firstOrNull()?.id ?: return
        viewModelScope.launch {
            val result = likePetUseCase(petId)
            rewardMessage.value =
                "Лайк! Рейтинг +${RatingRules.LIKE_RATING}. " +
                    "Вам +${result.voterCoinsAwarded} монета, владельцу +${result.ownerCoinsAwarded}. " +
                    "Баланс: ${result.currentUserCoins}"
        }
    }

    fun skipCurrentPet() {
        val petId = uiState.value.pets.firstOrNull()?.id ?: return
        viewModelScope.launch {
            skipPetUseCase(petId)
            rewardMessage.value = null
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return FeedViewModel(
                        observeFeedUseCase = container.observeFeedUseCase,
                        observeProfileUseCase = container.observeProfileUseCase,
                        likePetUseCase = container.likePetUseCase,
                        skipPetUseCase = container.skipPetUseCase,
                    ) as T
                }
            }
        }
    }
}
