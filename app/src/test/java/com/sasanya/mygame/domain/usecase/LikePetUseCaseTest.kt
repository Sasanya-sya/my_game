package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.data.fake.FakePetRepository
import com.sasanya.mygame.domain.usecase.BoostPetUseCase
import com.sasanya.mygame.domain.usecase.FinishContestUseCase
import com.sasanya.mygame.domain.usecase.ObserveContestUseCase
import com.sasanya.mygame.domain.usecase.ObserveMyPetsUseCase
import com.sasanya.mygame.domain.usecase.ObserveRankingUseCase
import com.sasanya.mygame.domain.usecase.RegisterUseCase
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

class PetPhotoLimitTest {

    @Test
    fun cannotAddMoreThanFivePhotos() = runTest {
        val repository = FakePetRepository()
        val addPhoto = AddPetPhotoUseCase(repository)
        val petId = "pet-mine-1"

        repeat(5) { index ->
            addPhoto(petId, "photo-$index")
        }

        val error = runCatching { addPhoto(petId, "photo-6") }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
        assertEquals(5, repository.observePet(petId).first()?.photoCount)
    }
}

class ProfileRegionTest {

    @Test
    fun feedShowsOnlySelectedRegion() = runTest {
        val repository = FakePetRepository()
        val observeFeed = ObserveFeedUseCase(repository)

        assertTrue(observeFeed().first().all { it.regionCode == "RU" })
        assertTrue(observeFeed().first().any { it.name == "Мурка" })

        repository.updateProfile("Алекс", "US")

        val usFeed = observeFeed().first()
        assertEquals(listOf("Milo"), usFeed.map { it.name })
    }
}

class RegistrationTest {

    @Test
    fun registerCreatesProfileAndOwnedPets() = runTest {
        val repository = FakePetRepository(startRegistered = false)
        val register = RegisterUseCase(repository)
        val observeProfile = ObserveProfileUseCase(repository)
        val observeMyPets = ObserveMyPetsUseCase(repository)
        val observeFeed = ObserveFeedUseCase(repository)

        assertTrue(observeMyPets().first().isEmpty())
        assertTrue(!observeProfile().first().registered)

        val profile = register("Мария", "US")

        assertEquals("Мария", profile.displayName)
        assertEquals("US", profile.regionCode)
        assertTrue(profile.registered)
        assertEquals(2, observeMyPets().first().size)
        assertEquals(listOf("Milo"), observeFeed().first().map { it.name })
    }
}

class RatingBoostTest {

    @Test
    fun boostSpendsCoinsAndRaisesOwnPetRating() = runTest {
        val repository = FakePetRepository()
        val boostPet = BoostPetUseCase(repository)
        val observeProfile = ObserveProfileUseCase(repository)
        val observeRanking = ObserveRankingUseCase(repository)

        val coinsBefore = observeProfile().first().coins
        val petBefore = repository.observePet("pet-mine-1").first()!!
        val result = boostPet(petBefore.id)

        assertEquals(petBefore.rating + 2, result.pet.rating)
        assertEquals(coinsBefore - 5, result.currentUserCoins)
        assertEquals(coinsBefore - 5, observeProfile().first().coins)
    }

    @Test
    fun rankingIsSortedByRatingInsideRegion() = runTest {
        val repository = FakePetRepository()
        val ranking = ObserveRankingUseCase(repository)().first()

        assertTrue(ranking.isNotEmpty())
        assertTrue(ranking.zipWithNext().all { (left, right) -> left.rating >= right.rating })
        assertTrue(ranking.all { it.regionCode == "RU" })
        assertEquals("Мурка", ranking.first().name)
    }
}

class ContestTest {

    @Test
    fun finishContestRecordsRegionalLeader() = runTest {
        val repository = FakePetRepository()
        val finishContest = FinishContestUseCase(repository)
        val observeContest = ObserveContestUseCase(repository)

        val before = observeContest().first()
        assertEquals("Мурка", before.leader?.name)
        assertTrue(before.winners.isEmpty())

        val winner = finishContest()
        val after = observeContest().first()

        assertEquals("Мурка", winner.petName)
        assertEquals(0, winner.coinsAwarded)
        assertEquals("Мурка", after.winners.first().petName)
        assertEquals("Мурка", after.leader?.name)
    }
}
