package com.sasanya.mygame.data.fake

import com.sasanya.mygame.domain.model.LikeResult
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.UserProfile
import com.sasanya.mygame.domain.repository.PetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Temporary in-memory source. Later this will be replaced by a remote backend.
 * Likes, coins and photo limits must eventually be enforced on the server.
 */
class FakePetRepository : PetRepository {

    private val currentUserId = "user-me"

    private val profile = MutableStateFlow(
        UserProfile(
            id = currentUserId,
            displayName = "Алекс",
            regionCode = "RU",
            coins = 20,
        ),
    )

    private val pets = MutableStateFlow(seedPets())
    private val skippedIds = MutableStateFlow(emptySet<String>())
    private val likedIds = MutableStateFlow(emptySet<String>())

    override fun observeFeed(): Flow<List<Pet>> {
        return pets.map { allPets ->
            allPets.filter { pet ->
                !pet.isOwnedByCurrentUser &&
                    pet.id !in skippedIds.value &&
                    pet.id !in likedIds.value
            }
        }
    }

    override fun observeMyPets(): Flow<List<Pet>> {
        return pets.map { allPets -> allPets.filter { it.isOwnedByCurrentUser } }
    }

    override fun observeProfile(): Flow<UserProfile> = profile

    override suspend fun likePet(petId: String): LikeResult {
        val pet = pets.value.first { it.id == petId }
        require(!pet.isOwnedByCurrentUser) { "Cannot like your own pet" }
        require(petId !in likedIds.value) { "Pet already liked" }

        val updatedPet = pet.copy(rating = pet.rating + 1)
        pets.update { list -> list.map { if (it.id == petId) updatedPet else it } }
        likedIds.update { it + petId }

        val voterReward = 1
        val ownerReward = 3
        profile.update { it.copy(coins = it.coins + voterReward) }

        return LikeResult(
            pet = updatedPet,
            voterCoinsAwarded = voterReward,
            ownerCoinsAwarded = ownerReward,
            currentUserCoins = profile.value.coins,
        )
    }

    override suspend fun skipPet(petId: String) {
        skippedIds.update { it + petId }
        pets.update { it.toList() }
    }

    private fun seedPets(): List<Pet> = listOf(
        Pet(
            id = "pet-mine-1",
            ownerId = currentUserId,
            name = "Барсик",
            species = "Кот",
            bio = "Любит сидеть на клавиатуре и смотреть в окно.",
            photoCount = 2,
            rating = 4,
            isOwnedByCurrentUser = true,
        ),
        Pet(
            id = "pet-mine-2",
            ownerId = currentUserId,
            name = "Рекс",
            species = "Собака",
            bio = "Всегда готов к прогулке и играм с мячом.",
            photoCount = 1,
            rating = 2,
            isOwnedByCurrentUser = true,
        ),
        Pet(
            id = "pet-feed-1",
            ownerId = "user-2",
            name = "Мурка",
            species = "Кошка",
            bio = "Спокойная, пушистая и очень фотогеничная.",
            photoCount = 5,
            rating = 18,
            isOwnedByCurrentUser = false,
        ),
        Pet(
            id = "pet-feed-2",
            ownerId = "user-3",
            name = "Кеша",
            species = "Попугай",
            bio = "Повторяет слова и любит внимание.",
            photoCount = 3,
            rating = 11,
            isOwnedByCurrentUser = false,
        ),
        Pet(
            id = "pet-feed-3",
            ownerId = "user-4",
            name = "Пушок",
            species = "Кролик",
            bio = "Тихий сосед, который обожает морковку.",
            photoCount = 4,
            rating = 9,
            isOwnedByCurrentUser = false,
        ),
    )
}
