package com.sasanya.mygame.domain.model

data class BoostResult(
    val pet: Pet,
    val coinsSpent: Int,
    val ratingAdded: Int,
    val currentUserCoins: Int,
)
