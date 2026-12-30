package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.LikeResult
import com.sasanya.mygame.domain.repository.PetRepository

class LikePetUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(petId: String): LikeResult = petRepository.likePet(petId)
}
