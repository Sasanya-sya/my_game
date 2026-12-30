package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow

class ObservePetUseCase(
    private val petRepository: PetRepository,
) {
    operator fun invoke(petId: String): Flow<Pet?> = petRepository.observePet(petId)
}
