package com.sasanya.mygame.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.model.UserProfile
import com.sasanya.mygame.domain.usecase.ObserveProfileUseCase
import com.sasanya.mygame.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfile? = null,
    val name: String = "",
    val regionCode: String = "RU",
    val message: String? = null,
)

class ProfileViewModel(
    observeProfileUseCase: ObserveProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
) : ViewModel() {

    private val name = MutableStateFlow("")
    private val regionCode = MutableStateFlow("RU")
    private val message = MutableStateFlow<String?>(null)
    private var initialized = false

    val uiState: StateFlow<ProfileUiState> = combine(
        observeProfileUseCase(),
        name,
        regionCode,
        message,
    ) { profile, currentName, currentRegion, currentMessage ->
        if (!initialized) {
            name.value = profile.displayName
            regionCode.value = profile.regionCode
            initialized = true
        }
        ProfileUiState(
            profile = profile,
            name = if (initialized) currentName else profile.displayName,
            regionCode = if (initialized) currentRegion else profile.regionCode,
            message = currentMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState(),
    )

    fun onNameChange(value: String) {
        name.value = value
    }

    fun onRegionChange(value: String) {
        regionCode.value = value
    }

    fun save() {
        viewModelScope.launch {
            runCatching { updateProfileUseCase(name.value, regionCode.value) }
                .onSuccess { message.value = "Профиль сохранён. Лента показывает выбранный регион." }
                .onFailure { error -> message.value = error.message ?: "Не удалось сохранить" }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProfileViewModel(
                        observeProfileUseCase = container.observeProfileUseCase,
                        updateProfileUseCase = container.updateProfileUseCase,
                    ) as T
                }
            }
        }
    }
}
