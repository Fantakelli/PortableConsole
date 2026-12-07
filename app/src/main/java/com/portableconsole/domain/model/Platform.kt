package com.portableconsole.domain.model

/** Supported gaming platforms. Emulator mapping lives in the `emulator` package (stage 5). */
enum class Platform(val displayName: String, val shortName: String) {
    ANDROID("Android Games", "Android"),
    NES("Nintendo Entertainment System", "NES"),
    SNES("Super Nintendo", "SNES"),
    GB("Game Boy", "GB"),
    GBC("Game Boy Color", "GBC"),
    GBA("Game Boy Advance", "GBA"),
    NDS("Nintendo DS", "NDS"),
    N3DS("Nintendo 3DS", "3DS"),
    PS1("PlayStation 1", "PS1"),
    PS2("PlayStation 2", "PS2"),
    PSP("PSP", "PSP"),
    GENESIS("Sega Genesis", "Genesis"),
    DREAMCAST("Sega Dreamcast", "DC"),
    N64("Nintendo 64", "N64"),
    ARCADE("Arcade", "Arcade"),
    PC("PC Games", "PC"),
}
