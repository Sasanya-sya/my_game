package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.repository.PetRepository

class DeletePetPhotoUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String, photoPath: String): Pet {
        return petRepository.deletePhoto(petId, photoPath)
    }
}
