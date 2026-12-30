package com.sasanya.mygame.presentation.rating

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.RatingRules
import com.sasanya.mygame.domain.model.Regions
import com.sasanya.mygame.domain.usecase.BoostPetUseCase
import com.sasanya.mygame.domain.usecase.ObserveMyPetsUseCase
import com.sasanya.mygame.domain.usecase.ObserveProfileUseCase
import com.sasanya.mygame.domain.usecase.ObserveRankingUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RatingUiState(
    val regionTitle: String = "Россия",
    val coins: Int = 0,
    val ranking: List<Pet> = emptyList(),
    val ownPetsOutsideRegion: List<Pet> = emptyList(),
    val message: String? = null,
) {
    val canBoost: Boolean
        get() = coins >= RatingRules.BOOST_COST
}

class RatingViewModel(
    observeRankingUseCase: ObserveRankingUseCase,
    observeMyPetsUseCase: ObserveMyPetsUseCase,
    observeProfileUseCase: ObserveProfileUseCase,
    private val boostPetUseCase: BoostPetUseCase,
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RatingUiState> = combine(
        observeRankingUseCase(),
        observeMyPetsUseCase(),
        observeProfileUseCase(),
        message,
    ) { ranking, myPets, profile, currentMessage ->
        RatingUiState(
            regionTitle = Regions.find(profile.regionCode).title,
            coins = profile.coins,
            ranking = ranking,
            ownPetsOutsideRegion = myPets.filter { it.regionCode != profile.regionCode },
            message = currentMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RatingUiState(),
    )

    fun boost(petId: String) {
        viewModelScope.launch {
            runCatching { boostPetUseCase(petId) }
                .onSuccess { result ->
                    message.value =
                        "${result.pet.name}: рейтинг +${result.ratingAdded}. Баланс: ${result.currentUserCoins}"
                }
                .onFailure { error ->
                    message.value = error.message ?: "Не удалось поднять рейтинг"
                }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RatingViewModel(
                        observeRankingUseCase = container.observeRankingUseCase,
                        observeMyPetsUseCase = container.observeMyPetsUseCase,
                        observeProfileUseCase = container.observeProfileUseCase,
                        boostPetUseCase = container.boostPetUseCase,
                    ) as T
                }
            }
        }
    }
}
