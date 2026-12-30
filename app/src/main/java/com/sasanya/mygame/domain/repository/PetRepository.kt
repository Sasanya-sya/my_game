package com.sasanya.mygame.domain.repository

import com.sasanya.mygame.domain.model.LikeResult
import com.sasanya.mygame.domain.model.Pet
import com.sasanya.mygame.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface PetRepository {
    fun observeFeed(): Flow<List<Pet>>
    fun observeMyPets(): Flow<List<Pet>>
    fun observeProfile(): Flow<UserProfile>
    suspend fun likePet(petId: String): LikeResult
    suspend fun skipPet(petId: String)
}
