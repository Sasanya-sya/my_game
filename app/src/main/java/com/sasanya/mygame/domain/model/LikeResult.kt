package com.sasanya.mygame.domain.model

data class LikeResult(
    val pet: Pet,
    val voterCoinsAwarded: Int,
    val ownerCoinsAwarded: Int,
    val currentUserCoins: Int,
)
