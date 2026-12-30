package com.sasanya.mygame.domain.model

data class Region(
    val code: String,
    val title: String,
    val languageCode: String,
)

object Regions {
    val all = listOf(
        Region(code = "RU", title = "Россия", languageCode = "ru"),
        Region(code = "US", title = "United States", languageCode = "en"),
        Region(code = "DE", title = "Deutschland", languageCode = "de"),
    )

    fun find(code: String): Region = all.firstOrNull { it.code == code } ?: all.first()
}
