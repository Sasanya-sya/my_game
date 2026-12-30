package com.sasanya.mygame.domain.model

data class UserProfile(
    val id: String,
    val displayName: String,
    val regionCode: String,
    val coins: Int,
    val petLimit: Int = 2,
    val photoLimitPerPet: Int = 5,
    val registered: Boolean = true,
)
