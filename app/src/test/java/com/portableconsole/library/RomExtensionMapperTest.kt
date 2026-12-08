package com.portableconsole.library

import com.portableconsole.domain.model.Platform
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RomExtensionMapperTest {

    @Test
    fun `recognized unambiguous extensions map to the expected platform`() {
        assertEquals(Platform.NES, RomExtensionMapper.platformFor("Super Mario.nes"))
        assertEquals(Platform.SNES, RomExtensionMapper.platformFor("Chrono Trigger.sfc"))
        assertEquals(Platform.SNES, RomExtensionMapper.platformFor("Zelda.smc"))
        assertEquals(Platform.GBA, RomExtensionMapper.platformFor("Metroid.GBA")) // case-insensitive
        assertEquals(Platform.N3DS, RomExtensionMapper.platformFor("game.3ds"))
        assertEquals(Platform.PSP, RomExtensionMapper.platformFor("EBOOT.pbp"))
        assertEquals(Platform.DREAMCAST, RomExtensionMapper.platformFor("game.gdi"))
        assertEquals(Platform.ARCADE, RomExtensionMapper.platformFor("sf2.zip"))
    }

    @Test
    fun `ambiguous multi-platform extensions are deliberately not mapped`() {
        // These are real ROM formats, but shared across several platforms —
        // see the comment in RomExtensionMapper for why guessing is unsafe.
        assertNull(RomExtensionMapper.platformFor("game.iso"))
        assertNull(RomExtensionMapper.platformFor("game.bin"))
        assertNull(RomExtensionMapper.platformFor("game.cue"))
        assertNull(RomExtensionMapper.platformFor("game.chd"))
    }

    @Test
    fun `files with no extension or unknown extension return null`() {
        assertNull(RomExtensionMapper.platformFor("README"))
        assertNull(RomExtensionMapper.platformFor("notes.txt"))
    }
}
