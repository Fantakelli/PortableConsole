package com.portableconsole.domain.model

data class Game(
    val id: Long,
    val title: String,
    val platform: Platform,
    val developer: String? = null,
    val description: String = "",
    val coverUri: String? = null,
    val lastPlayedAt: Long? = null,
    val launchCount: Int = 0,
    val isFavorite: Boolean = false,
)
