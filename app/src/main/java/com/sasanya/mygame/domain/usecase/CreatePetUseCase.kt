package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.repository.PetRepository

class CreatePetUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(name: String, species: String, bio: String): Pet {
        return petRepository.createPet(name.trim(), species.trim(), bio.trim())
    }
}
