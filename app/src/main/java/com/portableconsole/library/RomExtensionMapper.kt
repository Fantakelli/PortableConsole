package com.portableconsole.library

import com.portableconsole.domain.model.Platform

/**
 * Maps a ROM file extension to a Platform, for folder scanning (stage 4).
 *
 * Deliberately conservative: extensions shared across many platforms (.iso,
 * .bin, .cue, .chd, .cso) are NOT mapped here, even though they're common,
 * because guessing wrong would silently misfile a game under the wrong
 * platform — and there's no metadata-editing screen yet (that's stage 9) to
 * fix it afterwards. Those files are skipped during a scan rather than
 * mis-imported; the user can still add them with "Add Game" manually.
 *
 * Android games are intentionally out of scope here: they come from
 * installed packages (PackageManager), not files in a folder.
 */
object RomExtensionMapper {

    private val extensionToPlatform: Map<String, Platform> = mapOf(
        "nes" to Platform.NES,
        "smc" to Platform.SNES,
        "sfc" to Platform.SNES,
        "gb" to Platform.GB,
        "gbc" to Platform.GBC,
        "gba" to Platform.GBA,
        "nds" to Platform.NDS,
        "3ds" to Platform.N3DS,
        "cia" to Platform.N3DS,
        "n64" to Platform.N64,
        "z64" to Platform.N64,
        "v64" to Platform.N64,
        "gen" to Platform.GENESIS,
        "md" to Platform.GENESIS,
        "smd" to Platform.GENESIS,
        "gdi" to Platform.DREAMCAST,
        "pbp" to Platform.PSP,
        "zip" to Platform.ARCADE, // MAME/FBNeo convention; may over-match if pointed at the wrong folder
    )

    fun platformFor(fileName: String): Platform? {
        val ext = fileName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        if (ext.isEmpty() || ext == fileName.lowercase()) return null // no extension
        return extensionToPlatform[ext]
    }

    /** Extensions this mapper recognizes, for UI hints ("supported file types"). */
    fun supportedExtensions(): Set<String> = extensionToPlatform.keys
}
