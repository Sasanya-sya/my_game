package com.sasanya.mygame.presentation.rating

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.model.ContestWinner
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.RatingRules
import com.sasanya.mygame.domain.model.Regions
import com.sasanya.mygame.domain.usecase.BoostPetUseCase
import com.sasanya.mygame.domain.usecase.FinishContestUseCase
import com.sasanya.mygame.domain.usecase.ObserveContestUseCase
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
    val leaderName: String? = null,
    val leaderRating: Int? = null,
    val daysLeft: Int? = null,
    val winners: List<ContestWinner> = emptyList(),
    val message: String? = null,
) {
    val canBoost: Boolean
        get() = coins >= RatingRules.BOOST_COST
}

class RatingViewModel(
    observeRankingUseCase: ObserveRankingUseCase,
    observeMyPetsUseCase: ObserveMyPetsUseCase,
    observeProfileUseCase: ObserveProfileUseCase,
    observeContestUseCase: ObserveContestUseCase,
    private val boostPetUseCase: BoostPetUseCase,
    private val finishContestUseCase: FinishContestUseCase,
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RatingUiState> = combine(
        observeRankingUseCase(),
        observeMyPetsUseCase(),
        observeProfileUseCase(),
        observeContestUseCase(),
        message,
    ) { ranking, myPets, profile, contest, currentMessage ->
        val endsAt = contest.contest?.endsAtEpochMs
        val daysLeft = endsAt?.let { end ->
            val remaining = end - System.currentTimeMillis()
            ((remaining + DAY_MS - 1) / DAY_MS).toInt().coerceAtLeast(0)
        }
        RatingUiState(
            regionTitle = Regions.find(profile.regionCode).title,
            coins = profile.coins,
            ranking = ranking,
            ownPetsOutsideRegion = myPets.filter { it.regionCode != profile.regionCode },
            leaderName = contest.leader?.name,
            leaderRating = contest.leader?.rating,
            daysLeft = daysLeft,
            winners = contest.winners,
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

    fun finishContest() {
        viewModelScope.launch {
            runCatching { finishContestUseCase() }
                .onSuccess { winner ->
                    val reward = if (winner.coinsAwarded > 0) {
                        " Вам +${winner.coinsAwarded} монет."
                    } else {
                        ""
                    }
                    message.value = "Победитель: ${winner.petName}, рейтинг ${winner.rating}.$reward"
                }
                .onFailure { error ->
                    message.value = error.message ?: "Не удалось подвести итоги"
                }
        }
    }

    companion object {
        private const val DAY_MS = 24L * 60 * 60 * 1000

        fun factory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RatingViewModel(
                        observeRankingUseCase = container.observeRankingUseCase,
                        observeMyPetsUseCase = container.observeMyPetsUseCase,
                        observeProfileUseCase = container.observeProfileUseCase,
                        observeContestUseCase = container.observeContestUseCase,
                        boostPetUseCase = container.boostPetUseCase,
                        finishContestUseCase = container.finishContestUseCase,
                    ) as T
                }
            }
        }
    }
}
