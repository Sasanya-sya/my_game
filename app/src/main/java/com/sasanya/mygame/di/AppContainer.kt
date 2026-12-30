package com.sasanya.mygame.di

import android.content.Context
import com.sasanya.mygame.data.local.LocalPetRepository
import com.sasanya.mygame.domain.repository.PetRepository
import com.sasanya.mygame.domain.usecase.AddPetPhotoUseCase
import com.sasanya.mygame.domain.usecase.BoostPetUseCase
import com.sasanya.mygame.domain.usecase.CreatePetUseCase
import com.sasanya.mygame.domain.usecase.DeletePetPhotoUseCase
import com.sasanya.mygame.domain.usecase.FinishContestUseCase
import com.sasanya.mygame.domain.usecase.LikePetUseCase
import com.sasanya.mygame.domain.usecase.ObserveFeedUseCase
import com.sasanya.mygame.domain.usecase.ObserveContestUseCase
import com.sasanya.mygame.domain.usecase.ObserveMyPetsUseCase
import com.sasanya.mygame.domain.usecase.ObservePetUseCase
import com.sasanya.mygame.domain.usecase.ObserveRankingUseCase
import com.sasanya.mygame.domain.usecase.ObserveProfileUseCase
import com.sasanya.mygame.domain.usecase.RegisterUseCase
import com.sasanya.mygame.domain.usecase.SkipPetUseCase
import com.sasanya.mygame.domain.usecase.UpdatePetUseCase
import com.sasanya.mygame.domain.usecase.UpdateProfileUseCase

class AppContainer(context: Context) {
    private val petRepository: PetRepository = LocalPetRepository(context.applicationContext)

    val observeFeedUseCase = ObserveFeedUseCase(petRepository)
    val observeMyPetsUseCase = ObserveMyPetsUseCase(petRepository)
    val observeProfileUseCase = ObserveProfileUseCase(petRepository)
    val observePetUseCase = ObservePetUseCase(petRepository)
    val observeRankingUseCase = ObserveRankingUseCase(petRepository)
    val boostPetUseCase = BoostPetUseCase(petRepository)
    val observeContestUseCase = ObserveContestUseCase(petRepository)
    val finishContestUseCase = FinishContestUseCase(petRepository)
    val likePetUseCase = LikePetUseCase(petRepository)
    val skipPetUseCase = SkipPetUseCase(petRepository)
    val createPetUseCase = CreatePetUseCase(petRepository)
    val updatePetUseCase = UpdatePetUseCase(petRepository)
    val addPetPhotoUseCase = AddPetPhotoUseCase(petRepository)
    val deletePetPhotoUseCase = DeletePetPhotoUseCase(petRepository)
    val updateProfileUseCase = UpdateProfileUseCase(petRepository)
    val registerUseCase = RegisterUseCase(petRepository)
}
