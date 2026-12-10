package com.portableconsole.domain.model

/**
 * Describes one emulator app the user can launch games with.
 *
 * packageId must be either picked from the device's actually-installed apps
 * (guaranteed correct — see InstalledAppRepository) or typed in manually by
 * the user for an app they plan to install later. PortableConsole never
 * hardcodes a guessed package ID for a third-party emulator.
 */
data class EmulatorProfile(
    val id: Long,
    val displayName: String,
    val packageId: String,
    val supportedPlatforms: List<Platform>,
    val launchMethod: LaunchMethod = LaunchMethod.VIEW_INTENT,
)

/**
 * How stage 6 will hand the game file to this emulator. Only two well-known,
 * officially-supported Android mechanisms are modeled: opening the file with
 * ACTION_VIEW (most emulators that register a file association), or sending
 * it with ACTION_SEND (apps that accept a shared file instead). No reflection,
 * no undocumented private intents, and no attempt to bypass an app that
 * supports neither.
 */
enum class LaunchMethod(val label: String) {
    VIEW_INTENT("Open with (ACTION_VIEW)"),
    SEND_INTENT("Share to (ACTION_SEND)"),
}

/** One row of "this installed app" — used to populate the add-profile picker. */
data class InstalledApp(val label: String, val packageId: String)
