package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.UserProfile
import com.sasanya.mygame.domain.repository.PetRepository

class UpdateProfileUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(displayName: String, regionCode: String): UserProfile {
        return petRepository.updateProfile(displayName.trim(), regionCode)
    }
}
