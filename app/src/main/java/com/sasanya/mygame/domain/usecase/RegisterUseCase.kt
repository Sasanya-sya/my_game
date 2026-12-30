package com.sasanya.mygame.domain.usecase

import com.sasanya.mygame.domain.model.Regions
import com.sasanya.mygame.domain.model.UserProfile
import com.sasanya.mygame.domain.repository.PetRepository

class RegisterUseCase(
    private val petRepository: PetRepository,
) {
    suspend operator fun invoke(displayName: String, regionCode: String): UserProfile {
        val name = displayName.trim()
        require(name.isNotBlank()) { "Введите имя" }
        require(Regions.all.any { it.code == regionCode }) { "Выберите регион" }
        return petRepository.register(name, regionCode)
    }
}
