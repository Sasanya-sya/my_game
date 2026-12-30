package com.sasanya.mygame.domain.model

data class Pet(
    val id: String,
    val ownerId: String,
    val name: String,
    val species: String,
    val bio: String,
    val photoCount: Int,
    val rating: Int,
    val isOwnedByCurrentUser: Boolean,
)
