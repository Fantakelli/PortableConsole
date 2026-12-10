package com.portableconsole.presentation.emulator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.portableconsole.domain.model.EmulatorProfile
import com.portableconsole.domain.model.LaunchMethod
import com.portableconsole.domain.model.Platform
import com.portableconsole.domain.repository.EmulatorRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlatformEmulatorRow(
    val platform: Platform,
    val defaultProfile: EmulatorProfile?,
    val compatibleProfiles: List<EmulatorProfile>,
)

data class EmulatorsUiState(
    val profiles: List<EmulatorProfile> = emptyList(),
    val rows: List<PlatformEmulatorRow> = emptyList(),
)

class EmulatorsViewModel(private val repository: EmulatorRepository) : ViewModel() {

    val uiState: StateFlow<EmulatorsUiState> = combine(
        repository.observeProfiles(), repository.observeDefaults(),
    ) { profiles, defaults ->
        val rows = Platform.entries.map { platform ->
            val compatible = profiles.filter { platform in it.supportedPlatforms }
            val defaultId = defaults[platform]
            PlatformEmulatorRow(
                platform = platform,
                defaultProfile = compatible.firstOrNull { it.id == defaultId },
                compatibleProfiles = compatible,
            )
        }
        EmulatorsUiState(profiles = profiles, rows = rows)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EmulatorsUiState())

    fun setDefault(platform: Platform, profile: EmulatorProfile) {
        viewModelScope.launch { repository.setDefault(platform, profile.id) }
    }

    fun addProfile(displayName: String, packageId: String, platforms: List<Platform>, launchMethod: LaunchMethod) {
        if (displayName.isBlank() || packageId.isBlank() || platforms.isEmpty()) return
        viewModelScope.launch { repository.addProfile(displayName.trim(), packageId.trim(), platforms, launchMethod) }
    }

    fun deleteProfile(profile: EmulatorProfile) {
        viewModelScope.launch { repository.deleteProfile(profile) }
    }

    companion object {
        fun factory(repository: EmulatorRepository) = viewModelFactory {
            initializer { EmulatorsViewModel(repository) }
        }
    }
}
