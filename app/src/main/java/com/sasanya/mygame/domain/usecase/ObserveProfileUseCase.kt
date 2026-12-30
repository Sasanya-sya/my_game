package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.UserProfile
import com.sasanya.mygame.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow

class ObserveProfileUseCase(
    private val petRepository: PetRepository,
) {
    operator fun invoke(): Flow<UserProfile> = petRepository.observeProfile()
}
