package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.BoostResult
import com.sasanya.mygame.domain.repository.PetRepository

class BoostPetUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String): BoostResult = petRepository.boostPet(petId)
}
