package com.sasanya.mygame.data.local

import android.content.Context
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

class LocalPetRepository(
    context: Context,
) : PetRepository {

    private val currentUserId = "user-me"
    private val store = LocalPetStore(context)
    private val photoStorage = PetPhotoStorage(context)
    private val mutex = Mutex()

    private val profile: MutableStateFlow<UserProfile>
    private val pets: MutableStateFlow<List<Pet>>
    private val likedIds: MutableStateFlow<Set<String>>
    private val skippedIds: MutableStateFlow<Set<String>>
    private val contests: MutableStateFlow<List<RegionalContest>>
    private val contestWinners: MutableStateFlow<List<ContestWinner>>

    init {
        val saved = store.load()
        if (saved != null) {
            profile = MutableStateFlow(saved.profile)
            pets = MutableStateFlow(mergeMissingDemoPets(saved.pets))
            likedIds = MutableStateFlow(saved.likedIds)
            skippedIds = MutableStateFlow(saved.skippedIds)
            contests = MutableStateFlow(saved.contests)
            contestWinners = MutableStateFlow(saved.contestWinners)
        } else {
            profile = MutableStateFlow(
                UserProfile(
                    id = currentUserId,
                    displayName = "",
                    regionCode = "RU",
                    coins = 20,
                    registered = false,
                ),
            )
            pets = MutableStateFlow(emptyList())
            likedIds = MutableStateFlow(emptySet())
            skippedIds = MutableStateFlow(emptySet())
            contests = MutableStateFlow(emptyList())
            contestWinners = MutableStateFlow(emptyList())
        }
        ensureContest()
        persist()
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

    override suspend fun likePet(petId: String): LikeResult = mutex.withLock {
        val pet = pets.value.first { it.id == petId }
        require(!pet.isOwnedByCurrentUser) { "Cannot like your own pet" }
        require(petId !in likedIds.value) { "Pet already liked" }

        val updatedPet = pet.copy(rating = pet.rating + RatingRules.LIKE_RATING)
        pets.value = pets.value.map { if (it.id == petId) updatedPet else it }
        likedIds.value = likedIds.value + petId
        profile.value = profile.value.copy(coins = profile.value.coins + RatingRules.VOTER_COINS)
        persist()

        LikeResult(
            pet = updatedPet,
            voterCoinsAwarded = RatingRules.VOTER_COINS,
            ownerCoinsAwarded = RatingRules.OWNER_COINS,
            currentUserCoins = profile.value.coins,
        )
    }

    override suspend fun skipPet(petId: String) = mutex.withLock {
        skippedIds.value = skippedIds.value + petId
        persist()
        pets.value = pets.value.toList()
    }

    override suspend fun createPet(name: String, species: String, bio: String): Pet = mutex.withLock {
        require(name.isNotBlank()) { "Введите имя питомца" }
        require(species.isNotBlank()) { "Введите вид питомца" }
        val ownedCount = pets.value.count { it.isOwnedByCurrentUser }
        require(ownedCount < profile.value.petLimit) {
            "На бесплатном плане можно добавить только ${profile.value.petLimit} питомца"
        }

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
        pets.value = pets.value + pet
        persist()
        pet
    }

    override suspend fun updatePet(
        petId: String,
        name: String,
        species: String,
        bio: String,
    ): Pet = mutex.withLock {
        require(name.isNotBlank()) { "Введите имя питомца" }
        require(species.isNotBlank()) { "Введите вид питомца" }
        val pet = ownedPet(petId)
        val updated = pet.copy(name = name, species = species, bio = bio)
        replacePet(updated)
        persist()
        updated
    }

    override suspend fun addPhoto(petId: String, sourceUri: String): Pet = mutex.withLock {
        val pet = ownedPet(petId)
        require(pet.photoPaths.size < profile.value.photoLimitPerPet) {
            "На бесплатном плане можно загрузить только ${profile.value.photoLimitPerPet} фото"
        }
        val storedPath = photoStorage.copyFromUri(petId, sourceUri)
        val updated = pet.copy(photoPaths = pet.photoPaths + storedPath)
        replacePet(updated)
        persist()
        updated
    }

    override suspend fun deletePhoto(petId: String, photoPath: String): Pet = mutex.withLock {
        val pet = ownedPet(petId)
        photoStorage.delete(photoPath)
        val updated = pet.copy(photoPaths = pet.photoPaths.filterNot { it == photoPath })
        replacePet(updated)
        persist()
        updated
    }

    private fun ownedPet(petId: String): Pet {
        val pet = pets.value.first { it.id == petId }
        require(pet.isOwnedByCurrentUser) { "Можно изменять только своих питомцев" }
        return pet
    }

    private fun replacePet(updated: Pet) {
        pets.value = pets.value.map { if (it.id == updated.id) updated else it }
    }

    override suspend fun updateProfile(displayName: String, regionCode: String): UserProfile = mutex.withLock {
        require(profile.value.registered) { "Сначала завершите регистрацию" }
        require(displayName.isNotBlank()) { "Введите имя" }
        profile.value = profile.value.copy(
            displayName = displayName,
            regionCode = regionCode,
        )
        ensureContest()
        persist()
        profile.value
    }

    override suspend fun register(displayName: String, regionCode: String): UserProfile = mutex.withLock {
        require(!profile.value.registered) { "Регистрация уже завершена" }
        require(displayName.isNotBlank()) { "Введите имя" }
        profile.value = profile.value.copy(
            displayName = displayName,
            regionCode = regionCode,
            registered = true,
        )
        if (pets.value.none { it.isOwnedByCurrentUser }) {
            pets.value = seedPets().map { pet ->
                if (pet.isOwnedByCurrentUser) pet.copy(regionCode = regionCode) else pet
            }
        }
        ensureContest()
        persist()
        profile.value
    }

    override suspend fun boostPet(petId: String): BoostResult = mutex.withLock {
        val pet = ownedPet(petId)
        require(profile.value.coins >= RatingRules.BOOST_COST) {
            "Недостаточно монет: нужно ${RatingRules.BOOST_COST}"
        }
        val updated = pet.copy(rating = pet.rating + RatingRules.BOOST_RATING)
        replacePet(updated)
        profile.value = profile.value.copy(coins = profile.value.coins - RatingRules.BOOST_COST)
        persist()
        BoostResult(
            pet = updated,
            coinsSpent = RatingRules.BOOST_COST,
            ratingAdded = RatingRules.BOOST_RATING,
            currentUserCoins = profile.value.coins,
        )
    }

    override suspend fun finishContest(): ContestWinner = mutex.withLock {
        require(profile.value.registered) { "Сначала завершите регистрацию" }
        ensureContest()
        val winner = closeContest(System.currentTimeMillis())
        persist()
        winner
    }

    private fun persist() {
        store.save(
            LocalGameState(
                profile = profile.value,
                pets = pets.value,
                likedIds = likedIds.value,
                skippedIds = skippedIds.value,
                contests = contests.value,
                contestWinners = contestWinners.value,
            ),
        )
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
        val leader = rankingOf(pets.value, region).firstOrNull()
            ?: error("В регионе пока нет питомцев для итогов")
        val coinsAwarded = if (leader.isOwnedByCurrentUser) ContestRules.WINNER_COINS else 0
        if (coinsAwarded > 0) {
            profile.value = profile.value.copy(coins = profile.value.coins + coinsAwarded)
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
            photoPaths = emptyList(),
            rating = 18,
            isOwnedByCurrentUser = false,
        ),
        Pet(
            id = "pet-feed-2",
            ownerId = "user-3",
            name = "Кеша",
            species = "Попугай",
            bio = "Повторяет слова и любит внимание.",
            photoPaths = emptyList(),
            rating = 11,
            isOwnedByCurrentUser = false,
        ),
        Pet(
            id = "pet-feed-3",
            ownerId = "user-4",
            name = "Пушок",
            species = "Кролик",
            bio = "Тихий сосед, который обожает морковку.",
            photoPaths = emptyList(),
            rating = 9,
            isOwnedByCurrentUser = false,
            regionCode = "RU",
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

    private fun mergeMissingDemoPets(existing: List<Pet>): List<Pet> {
        val knownIds = existing.map { it.id }.toSet()
        val missing = seedPets().filter { it.id !in knownIds && !it.isOwnedByCurrentUser }
        return existing + missing
    }
}
