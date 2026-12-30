package com.sasanya.mygame.data.fake

import com.sasanya.mygame.domain.model.BoostResult
import com.sasanya.mygame.domain.model.ContestRules
import com.sasanya.mygame.domain.model.ContestSnapshot
import com.sasanya.mygame.domain.model.ContestWinner
import com.sasanya.mygame.domain.model.LikeResult
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.RatingRules
import com.sasanya.mygame.domain.model.RegionalContest
import com.sasanya.mygame.domain.model.UserProfile
import com.sasanya.mygame.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * In-memory repository for unit tests.
 * The running app uses LocalPetRepository with files on the phone.
 */
class FakePetRepository(
    startRegistered: Boolean = true,
) : PetRepository {

    private val currentUserId = "user-me"

    private val profile = MutableStateFlow(
        UserProfile(
            id = currentUserId,
            displayName = if (startRegistered) "Алекс" else "",
            regionCode = "RU",
            coins = 20,
            registered = startRegistered,
        ),
    )

    private val pets = MutableStateFlow(if (startRegistered) seedPets() else emptyList())
    private val skippedIds = MutableStateFlow(emptySet<String>())
    private val likedIds = MutableStateFlow(emptySet<String>())
    private val contests = MutableStateFlow(emptyList<RegionalContest>())
    private val contestWinners = MutableStateFlow(emptyList<ContestWinner>())

    init {
        ensureContest()
    }

    override fun observeFeed(): Flow<List<Pet>> {
        return combine(pets, profile, likedIds, skippedIds) { allPets, currentProfile, liked, skipped ->
            allPets.filter { pet ->
                !pet.isOwnedByCurrentUser &&
                    pet.regionCode == currentProfile.regionCode &&
                    pet.id !in skipped &&
                    pet.id !in liked
            }
        }
    }

    override fun observeMyPets(): Flow<List<Pet>> {
        return pets.map { allPets -> allPets.filter { it.isOwnedByCurrentUser } }
    }

    override fun observeRanking(): Flow<List<Pet>> {
        return combine(pets, profile) { allPets, currentProfile ->
            rankingOf(allPets, currentProfile.regionCode)
        }
    }

    override fun observeContest(): Flow<ContestSnapshot> {
        return combine(contests, contestWinners, pets, profile) { allContests, winners, allPets, currentProfile ->
            ContestSnapshot(
                contest = allContests.firstOrNull { it.regionCode == currentProfile.regionCode },
                leader = rankingOf(allPets, currentProfile.regionCode).firstOrNull(),
                winners = winners.filter { it.regionCode == currentProfile.regionCode },
            )
        }
    }

    override fun observeProfile(): Flow<UserProfile> = profile

    override fun observePet(petId: String): Flow<Pet?> {
        return pets.map { allPets -> allPets.firstOrNull { it.id == petId } }
    }

    override suspend fun likePet(petId: String): LikeResult {
        val pet = pets.value.first { it.id == petId }
        require(!pet.isOwnedByCurrentUser) { "Cannot like your own pet" }
        require(petId !in likedIds.value) { "Pet already liked" }

        val updatedPet = pet.copy(rating = pet.rating + RatingRules.LIKE_RATING)
        pets.update { list -> list.map { if (it.id == petId) updatedPet else it } }
        likedIds.update { it + petId }
        profile.update { it.copy(coins = it.coins + RatingRules.VOTER_COINS) }

        return LikeResult(
            pet = updatedPet,
            voterCoinsAwarded = RatingRules.VOTER_COINS,
            ownerCoinsAwarded = RatingRules.OWNER_COINS,
            currentUserCoins = profile.value.coins,
        )
    }

    override suspend fun skipPet(petId: String) {
        skippedIds.update { it + petId }
        pets.update { it.toList() }
    }

    override suspend fun createPet(name: String, species: String, bio: String): Pet {
        val ownedCount = pets.value.count { it.isOwnedByCurrentUser }
        require(ownedCount < profile.value.petLimit)
        val pet = Pet(
            id = "pet-${UUID.randomUUID()}",
            ownerId = currentUserId,
            name = name,
            species = species,
            bio = bio,
            photoPaths = emptyList(),
            rating = 0,
            isOwnedByCurrentUser = true,
            regionCode = profile.value.regionCode,
        )
        pets.update { it + pet }
        return pet
    }

    override suspend fun updatePet(petId: String, name: String, species: String, bio: String): Pet {
        val pet = pets.value.first { it.id == petId }
        val updated = pet.copy(name = name, species = species, bio = bio)
        pets.update { list -> list.map { if (it.id == petId) updated else it } }
        return updated
    }

    override suspend fun addPhoto(petId: String, sourceUri: String): Pet {
        val pet = pets.value.first { it.id == petId }
        require(pet.photoPaths.size < profile.value.photoLimitPerPet)
        val updated = pet.copy(photoPaths = pet.photoPaths + sourceUri)
        pets.update { list -> list.map { if (it.id == petId) updated else it } }
        return updated
    }

    override suspend fun updateProfile(displayName: String, regionCode: String): UserProfile {
        require(profile.value.registered)
        require(displayName.isNotBlank())
        profile.update { it.copy(displayName = displayName, regionCode = regionCode) }
        ensureContest()
        return profile.value
    }

    override suspend fun register(displayName: String, regionCode: String): UserProfile {
        require(!profile.value.registered)
        require(displayName.isNotBlank())
        profile.update {
            it.copy(
                displayName = displayName,
                regionCode = regionCode,
                registered = true,
            )
        }
        if (pets.value.none { it.isOwnedByCurrentUser }) {
            pets.value = seedPets().map { pet ->
                if (pet.isOwnedByCurrentUser) pet.copy(regionCode = regionCode) else pet
            }
        }
        ensureContest()
        return profile.value
    }

    override suspend fun boostPet(petId: String): BoostResult {
        val pet = pets.value.first { it.id == petId }
        require(pet.isOwnedByCurrentUser)
        require(profile.value.coins >= RatingRules.BOOST_COST)
        val updated = pet.copy(rating = pet.rating + RatingRules.BOOST_RATING)
        pets.update { list -> list.map { if (it.id == petId) updated else it } }
        profile.update { it.copy(coins = it.coins - RatingRules.BOOST_COST) }
        return BoostResult(
            pet = updated,
            coinsSpent = RatingRules.BOOST_COST,
            ratingAdded = RatingRules.BOOST_RATING,
            currentUserCoins = profile.value.coins,
        )
    }

    override suspend fun finishContest(): ContestWinner {
        require(profile.value.registered)
        ensureContest()
        return closeContest(System.currentTimeMillis())
    }

    private fun rankingOf(allPets: List<Pet>, regionCode: String): List<Pet> {
        return allPets.filter { it.regionCode == regionCode }
            .sortedWith(compareByDescending<Pet> { it.rating }.thenBy { it.name })
    }

    private fun ensureContest(now: Long = System.currentTimeMillis()) {
        if (!profile.value.registered) return
        val region = profile.value.regionCode
        val current = contests.value.firstOrNull { it.regionCode == region }
        if (current == null) {
            contests.value = contests.value + newContest(region, now)
        } else if (now >= current.endsAtEpochMs) {
            closeContest(now)
        }
    }

    private fun closeContest(now: Long): ContestWinner {
        val region = profile.value.regionCode
        val leader = rankingOf(pets.value, region).first()
        val coinsAwarded = if (leader.isOwnedByCurrentUser) ContestRules.WINNER_COINS else 0
        if (coinsAwarded > 0) {
            profile.update { it.copy(coins = it.coins + coinsAwarded) }
        }
        val winner = ContestWinner(
            regionCode = region,
            petId = leader.id,
            petName = leader.name,
            rating = leader.rating,
            finishedAtEpochMs = now,
            coinsAwarded = coinsAwarded,
        )
        contestWinners.value = listOf(winner) + contestWinners.value
        contests.value = contests.value.filterNot { it.regionCode == region } + newContest(region, now)
        return winner
    }

    private fun newContest(regionCode: String, now: Long): RegionalContest {
        return RegionalContest(
            regionCode = regionCode,
            startedAtEpochMs = now,
            endsAtEpochMs = now + ContestRules.DURATION_MS,
        )
    }

    override suspend fun deletePhoto(petId: String, photoPath: String): Pet {
        val pet = pets.value.first { it.id == petId }
        val updated = pet.copy(photoPaths = pet.photoPaths.filterNot { it == photoPath })
        pets.update { list -> list.map { if (it.id == petId) updated else it } }
        return updated
    }

    private fun seedPets(): List<Pet> = listOf(
        Pet(
            id = "pet-mine-1",
            ownerId = currentUserId,
            name = "Барсик",
            species = "Кот",
            bio = "Любит сидеть на клавиатуре и смотреть в окно.",
            photoPaths = emptyList(),
            rating = 4,
            isOwnedByCurrentUser = true,
        ),
        Pet(
            id = "pet-mine-2",
            ownerId = currentUserId,
            name = "Рекс",
            species = "Собака",
            bio = "Всегда готов к прогулке и играм с мячом.",
            photoPaths = emptyList(),
            rating = 2,
            isOwnedByCurrentUser = true,
        ),
        Pet(
            id = "pet-feed-1",
            ownerId = "user-2",
            name = "Мурка",
            species = "Кошка",
            bio = "Спокойная, пушистая и очень фотогеничная.",
            photoPaths = listOf("demo://murka"),
            rating = 18,
            isOwnedByCurrentUser = false,
        ),
        Pet(
            id = "pet-feed-2",
            ownerId = "user-3",
            name = "Кеша",
            species = "Попугай",
            bio = "Повторяет слова и любит внимание.",
            photoPaths = listOf("demo://kesha"),
            rating = 11,
            isOwnedByCurrentUser = false,
        ),
        Pet(
            id = "pet-feed-3",
            ownerId = "user-4",
            name = "Пушок",
            species = "Кролик",
            bio = "Тихий сосед, который обожает морковку.",
            photoPaths = listOf("demo://pushok"),
            rating = 9,
            isOwnedByCurrentUser = false,
        ),
        Pet(
            id = "pet-feed-us-1",
            ownerId = "user-5",
            name = "Milo",
            species = "Dog",
            bio = "Loves parks and long walks.",
            photoPaths = emptyList(),
            rating = 14,
            isOwnedByCurrentUser = false,
            regionCode = "US",
        ),
        Pet(
            id = "pet-feed-de-1",
            ownerId = "user-6",
            name = "Luna",
            species = "Katze",
            bio = "Mag Fenster und Nachmittagssonne.",
            photoPaths = emptyList(),
            rating = 7,
            isOwnedByCurrentUser = false,
            regionCode = "DE",
        ),
    )
}
