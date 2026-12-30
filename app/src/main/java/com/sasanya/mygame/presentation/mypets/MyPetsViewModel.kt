package com.sasanya.mygame.presentation.mypets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.UserProfile
import com.sasanya.mygame.domain.usecase.ObserveMyPetsUseCase
import com.sasanya.mygame.domain.usecase.ObserveProfileUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class MyPetsUiState(
    val pets: List<Pet> = emptyList(),
    val profile: UserProfile? = null,
) {
    val canAddPet: Boolean
        get() = profile != null && pets.size < profile.petLimit
}

class MyPetsViewModel(
    observeMyPetsUseCase: ObserveMyPetsUseCase,
    observeProfileUseCase: ObserveProfileUseCase,
) : ViewModel() {

    val uiState: StateFlow<MyPetsUiState> = combine(
        observeMyPetsUseCase(),
        observeProfileUseCase(),
    ) { pets, profile ->
        MyPetsUiState(pets = pets, profile = profile)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MyPetsUiState(),
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MyPetsViewModel(
                        observeMyPetsUseCase = container.observeMyPetsUseCase,
                        observeProfileUseCase = container.observeProfileUseCase,
                    ) as T
                }
            }
        }
    }
}
