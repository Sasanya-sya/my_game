package com.sasanya.mygame.domain.repository

import com.sasanya.mygame.domain.model.BoostResult
import com.sasanya.mygame.domain.model.ContestSnapshot
import com.sasanya.mygame.domain.model.ContestWinner
import com.sasanya.mygame.domain.model.LikeResult
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface PetRepository {
    fun observeFeed(): Flow<List<Pet>>
    fun observeMyPets(): Flow<List<Pet>>
    fun observeRanking(): Flow<List<Pet>>
    fun observeContest(): Flow<ContestSnapshot>
    fun observeProfile(): Flow<UserProfile>
    fun observePet(petId: String): Flow<Pet?>
    suspend fun likePet(petId: String): LikeResult
    suspend fun skipPet(petId: String)
    suspend fun createPet(name: String, species: String, bio: String): Pet
    suspend fun updatePet(petId: String, name: String, species: String, bio: String): Pet
    suspend fun addPhoto(petId: String, sourceUri: String): Pet
    suspend fun deletePhoto(petId: String, photoPath: String): Pet
    suspend fun updateProfile(displayName: String, regionCode: String): UserProfile
    suspend fun register(displayName: String, regionCode: String): UserProfile
    suspend fun boostPet(petId: String): BoostResult
    suspend fun finishContest(): ContestWinner
}
