package com.sasanya.mygame.presentation.petedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sasanya.mygame.di.AppContainer
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.usecase.AddPetPhotoUseCase
import com.sasanya.mygame.domain.usecase.CreatePetUseCase
import com.sasanya.mygame.domain.usecase.DeletePetPhotoUseCase
import com.sasanya.mygame.domain.usecase.ObservePetUseCase
import com.sasanya.mygame.domain.usecase.UpdatePetUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PetEditorUiState(
    val pet: Pet? = null,
    val name: String = "",
    val species: String = "",
    val bio: String = "",
    val message: String? = null,
    val isSaving: Boolean = false,
    val canEditPhotos: Boolean = false,
)

@OptIn(ExperimentalCoroutinesApi::class)
class PetEditorViewModel(
    petId: String?,
    private val observePetUseCase: ObservePetUseCase,
    private val createPetUseCase: CreatePetUseCase,
    private val updatePetUseCase: UpdatePetUseCase,
    private val addPetPhotoUseCase: AddPetPhotoUseCase,
    private val deletePetPhotoUseCase: DeletePetPhotoUseCase,
) : ViewModel() {

    private val currentPetId = MutableStateFlow(petId)
    private val name = MutableStateFlow("")
    private val species = MutableStateFlow("")
    private val bio = MutableStateFlow("")
    private val message = MutableStateFlow<String?>(null)
    private val isSaving = MutableStateFlow(false)
    private var fieldsInitialized = petId == null

    private val petFlow = currentPetId.flatMapLatest { id ->
        if (id == null) flowOf(null) else observePetUseCase(id)
    }

    val uiState: StateFlow<PetEditorUiState> = combine(
        petFlow,
        name,
        species,
        bio,
        combine(message, isSaving, currentPetId) { msg, saving, id ->
            Triple(msg, saving, id)
        },
    ) { pet, currentName, currentSpecies, currentBio, status ->
        if (pet != null && !fieldsInitialized) {
            name.value = pet.name
            species.value = pet.species
            bio.value = pet.bio
            fieldsInitialized = true
        }
        PetEditorUiState(
            pet = pet,
            name = currentName,
            species = currentSpecies,
            bio = currentBio,
            message = status.first,
            isSaving = status.second,
            canEditPhotos = status.third != null,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PetEditorUiState(),
    )

    fun onNameChange(value: String) {
        name.value = value
    }

    fun onSpeciesChange(value: String) {
        species.value = value
    }

    fun onBioChange(value: String) {
        bio.value = value
    }

    fun save() {
        viewModelScope.launch {
            isSaving.value = true
            runCatching {
                val existingId = currentPetId.value
                if (existingId == null) {
                    val created = createPetUseCase(name.value, species.value, bio.value)
                    currentPetId.value = created.id
                    fieldsInitialized = true
                    message.value = "Питомец создан. Теперь можно добавить фото."
                } else {
                    updatePetUseCase(existingId, name.value, species.value, bio.value)
                    message.value = "Анкета сохранена"
                }
            }.onFailure { error ->
                message.value = error.message ?: "Не удалось сохранить"
            }
            isSaving.value = false
        }
    }

    fun addPhoto(uri: String) {
        val id = currentPetId.value ?: return
        viewModelScope.launch {
            runCatching { addPetPhotoUseCase(id, uri) }
                .onSuccess { message.value = "Фото добавлено" }
                .onFailure { error -> message.value = error.message ?: "Не удалось добавить фото" }
        }
    }

    fun deletePhoto(photoPath: String) {
        val id = currentPetId.value ?: return
        viewModelScope.launch {
            runCatching { deletePetPhotoUseCase(id, photoPath) }
                .onSuccess { message.value = "Фото удалено" }
                .onFailure { error -> message.value = error.message ?: "Не удалось удалить фото" }
        }
    }

    companion object {
        fun factory(container: AppContainer, petId: String?): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PetEditorViewModel(
                        petId = petId,
                        observePetUseCase = container.observePetUseCase,
                        createPetUseCase = container.createPetUseCase,
                        updatePetUseCase = container.updatePetUseCase,
                        addPetPhotoUseCase = container.addPetPhotoUseCase,
                        deletePetPhotoUseCase = container.deletePetPhotoUseCase,
                    ) as T
                }
            }
        }
    }
}
