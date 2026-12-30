package com.sasanya.mygame.domain.model

data class RegionalContest(
    val regionCode: String,
    val startedAtEpochMs: Long,
    val endsAtEpochMs: Long,
)

data class ContestWinner(
    val regionCode: String,
    val petId: String,
    val petName: String,
    val rating: Int,
    val finishedAtEpochMs: Long,
    val coinsAwarded: Int,
)

data class ContestSnapshot(
    val contest: RegionalContest?,
    val leader: Pet?,
    val winners: List<ContestWinner>,
)

object ContestRules {
    const val DURATION_MS = 7L * 24 * 60 * 60 * 1000
    const val WINNER_COINS = 10
}
