package com.sasanya.mygame.di

import com.sasanya.mygame.data.fake.FakePetRepository
import com.sasanya.mygame.domain.repository.PetRepository
import com.sasanya.mygame.domain.usecase.LikePetUseCase
import com.sasanya.mygame.domain.usecase.ObserveFeedUseCase
import com.sasanya.mygame.domain.usecase.ObserveMyPetsUseCase
import com.sasanya.mygame.domain.usecase.ObserveProfileUseCase
import com.sasanya.mygame.domain.usecase.SkipPetUseCase

class AppContainer {
    private val petRepository: PetRepository = FakePetRepository()

    val observeFeedUseCase = ObserveFeedUseCase(petRepository)
    val observeMyPetsUseCase = ObserveMyPetsUseCase(petRepository)
    val observeProfileUseCase = ObserveProfileUseCase(petRepository)
    val likePetUseCase = LikePetUseCase(petRepository)
    val skipPetUseCase = SkipPetUseCase(petRepository)
}
