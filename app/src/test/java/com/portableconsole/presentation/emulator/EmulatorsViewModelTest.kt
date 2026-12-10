package com.portableconsole.presentation.emulator

import com.portableconsole.domain.model.LaunchMethod
import com.portableconsole.domain.model.Platform
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EmulatorsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { kotlinx.coroutines.Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { kotlinx.coroutines.Dispatchers.resetMain() }

    @Test
    fun `a new profile appears as compatible only for the platforms it declares`() = runTest {
        val repo = InMemoryEmulatorRepository()
        val vm = EmulatorsViewModel(repo)

        vm.addProfile("RetroArch", "com.retroarch", listOf(Platform.NES, Platform.SNES), LaunchMethod.VIEW_INTENT)
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.first { it.profiles.isNotEmpty() }
        val nesRow = state.rows.first { it.platform == Platform.NES }
        val psRow = state.rows.first { it.platform == Platform.PS1 }
        assertEquals(1, nesRow.compatibleProfiles.size)
        assertTrue(psRow.compatibleProfiles.isEmpty())
    }

    @Test
    fun `setDefault is reflected per-platform and does not affect other platforms`() = runTest {
        val repo = InMemoryEmulatorRepository()
        val vm = EmulatorsViewModel(repo)
        vm.addProfile("RetroArch", "com.retroarch", listOf(Platform.NES, Platform.SNES), LaunchMethod.VIEW_INTENT)
        dispatcher.scheduler.advanceUntilIdle()
        val profile = vm.uiState.first { it.profiles.isNotEmpty() }.profiles.first()

        vm.setDefault(Platform.NES, profile)
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals(profile, state.rows.first { it.platform == Platform.NES }.defaultProfile)
        assertNull(state.rows.first { it.platform == Platform.SNES }.defaultProfile)
    }

    @Test
    fun `deleteProfile removes it from compatible lists and clears it as a default`() = runTest {
        val repo = InMemoryEmulatorRepository()
        val vm = EmulatorsViewModel(repo)
        vm.addProfile("RetroArch", "com.retroarch", listOf(Platform.NES), LaunchMethod.VIEW_INTENT)
        dispatcher.scheduler.advanceUntilIdle()
        val profile = vm.uiState.first { it.profiles.isNotEmpty() }.profiles.first()
        vm.setDefault(Platform.NES, profile)
        dispatcher.scheduler.advanceUntilIdle()

        vm.deleteProfile(profile)
        dispatcher.scheduler.advanceUntilIdle()

        val state = vm.uiState.first { it.profiles.isEmpty() && it.rows.first { row -> row.platform == Platform.NES }.defaultProfile == null && it.rows.first { row -> row.platform == Platform.NES }.compatibleProfiles.isEmpty() }
        assertTrue(state.profiles.isEmpty())
        assertNull(state.rows.first { it.platform == Platform.NES }.defaultProfile)
    }

    @Test
    fun `addProfile with no platforms selected is rejected`() = runTest {
        val repo = InMemoryEmulatorRepository()
        val vm = EmulatorsViewModel(repo)

        vm.addProfile("Broken Profile", "com.example", emptyList(), LaunchMethod.VIEW_INTENT)
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(vm.uiState.first().profiles.isEmpty())
    }
}
