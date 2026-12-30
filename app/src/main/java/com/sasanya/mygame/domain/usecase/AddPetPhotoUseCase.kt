package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.repository.PetRepository

class AddPetPhotoUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String, sourceUri: String): Pet {
        return petRepository.addPhoto(petId, sourceUri)
    }
}
