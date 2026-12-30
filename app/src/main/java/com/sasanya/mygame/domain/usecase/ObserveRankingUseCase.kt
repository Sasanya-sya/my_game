package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow

class ObserveRankingUseCase(
    private val petRepository: PetRepository,
) {
    operator fun invoke(): Flow<List<Pet>> = petRepository.observeRanking()
}
