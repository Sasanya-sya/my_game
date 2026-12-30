package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.repository.PetRepository

class UpdatePetUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String, name: String, species: String, bio: String): Pet {
        return petRepository.updatePet(petId, name.trim(), species.trim(), bio.trim())
    }
}
