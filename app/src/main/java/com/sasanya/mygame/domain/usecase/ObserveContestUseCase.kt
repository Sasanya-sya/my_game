package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.ContestSnapshot
import com.sasanya.mygame.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow

class ObserveContestUseCase(
    private val petRepository: PetRepository,
) {
    operator fun invoke(): Flow<ContestSnapshot> = petRepository.observeContest()
}
