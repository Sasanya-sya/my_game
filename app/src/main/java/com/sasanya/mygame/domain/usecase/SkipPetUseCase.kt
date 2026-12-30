package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.repository.PetRepository

class SkipPetUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String) = petRepository.skipPet(petId)
}
