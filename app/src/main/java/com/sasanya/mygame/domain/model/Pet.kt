package com.sasanya.mygame.domain.model

data class Pet(
    val id: String,
    val ownerId: String,
    val name: String,
    val species: String,
    val bio: String,
    val photoPaths: List<String>,
    val rating: Int,
    val isOwnedByCurrentUser: Boolean,
    val regionCode: String = "RU",
) {
    val photoCount: Int get() = photoPaths.size
}
