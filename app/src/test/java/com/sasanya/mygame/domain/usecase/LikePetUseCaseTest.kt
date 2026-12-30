package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.data.fake.FakePetRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LikePetUseCaseTest {

    @Test
    fun likeIncreasesRatingAndAwardsCoins() = runTest {
        val repository = FakePetRepository()
        val likePet = LikePetUseCase(repository)
        val observeFeed = ObserveFeedUseCase(repository)
        val observeProfile = ObserveProfileUseCase(repository)

        val petBefore = observeFeed().first().first()
        val coinsBefore = observeProfile().first().coins

        val result = likePet(petBefore.id)

        assertEquals(petBefore.rating + 1, result.pet.rating)
        assertEquals(1, result.voterCoinsAwarded)
        assertEquals(3, result.ownerCoinsAwarded)
        assertEquals(coinsBefore + 1, result.currentUserCoins)
        assertTrue(observeFeed().first().none { it.id == petBefore.id })
    }
}
