package com.sasanya.mygame.presentation.mypets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.usecase.ObserveMyPetsUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class MyPetsViewModel(
    observeMyPetsUseCase: ObserveMyPetsUseCase,
) : ViewModel() {

    val pets: StateFlow<List<Pet>> = observeMyPetsUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MyPetsViewModel(container.observeMyPetsUseCase) as T
                }
            }
        }
    }
}
