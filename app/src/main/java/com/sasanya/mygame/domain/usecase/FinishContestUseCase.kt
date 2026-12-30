package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.ContestWinner
import com.sasanya.mygame.domain.repository.PetRepository

class FinishContestUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(): ContestWinner = petRepository.finishContest()
}
