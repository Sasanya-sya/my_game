package com.sasanya.mygame.presentation.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.usecase.RegisterUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val name: String = "",
    val regionCode: String = "RU",
    val message: String? = null,
    val saving: Boolean = false,
)

class RegistrationViewModel(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, message = null) }
    }

    fun onRegionChange(value: String) {
        _uiState.update { it.copy(regionCode = value, message = null) }
    }

    fun register() {
        val current = _uiState.value
        if (current.saving) return
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, message = null) }
            runCatching { registerUseCase(current.name, current.regionCode) }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            saving = false,
                            message = error.message ?: "Не удалось зарегистрироваться",
                        )
                    }
                }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RegistrationViewModel(container.registerUseCase) as T
                }
            }
        }
    }
}
