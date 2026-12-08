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
    /**
     * SAF content:// URI of the actual ROM/game file, set only for games
     * added via folder scanning (stage 4). Null for manually-added entries
     * with no linked file yet. Needed by stage 6 to actually launch a game.
     */
    val contentUri: String? = null,
)

/** One file found while scanning a folder, not yet saved to the library. */
data class ScannedGameEntry(
    val title: String,
    val platform: Platform,
    val contentUri: String,
)

data class ImportResult(val added: Int, val skipped: Int)
