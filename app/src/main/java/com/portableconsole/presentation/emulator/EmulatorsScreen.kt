package com.portableconsole.presentation.emulator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.portableconsole.core.theme.NeonCyan
import com.portableconsole.core.theme.SurfaceHigh
import com.portableconsole.core.theme.TextPrimary
import com.portableconsole.core.theme.TextSecondary
import com.portableconsole.domain.model.EmulatorProfile
import com.portableconsole.emulator.InstalledAppLister

@Composable
fun EmulatorsScreen(
    viewModel: EmulatorsViewModel,
    onBack: () -> Unit,
    onAddProfile: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pickerForRow by remember { mutableStateOf<PlatformEmulatorRow?>(null) }
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Emulator Profiles", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onAddProfile) {
                Icon(Icons.Filled.Add, contentDescription = "Add emulator profile", tint = TextPrimary)
            }
        }

        if (state.profiles.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(
                    "No emulator profiles yet. Tap + to add one — pick it straight from your installed apps, " +
                        "or enter details manually for one you'll install later.",
                    color = TextSecondary,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)) {
                items(state.rows, key = { it.platform }) { row ->
                    PlatformRow(row, onClick = { if (row.compatibleProfiles.isNotEmpty()) pickerForRow = row })
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    pickerForRow?.let { row ->
        EmulatorPickerDialog(
            row = row,
            installed = { pkg -> InstalledAppLister.isInstalled(context, pkg) },
            onDismiss = { pickerForRow = null },
            onSelect = { profile -> viewModel.setDefault(row.platform, profile); pickerForRow = null },
        )
    }
}

@Composable
private fun PlatformRow(row: PlatformEmulatorRow, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).clickable(onClick = onClick)
            .background(SurfaceHigh).padding(16.dp),
    ) {
        Text(row.platform.displayName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        val subtitle = when {
            row.compatibleProfiles.isEmpty() -> "No compatible emulator profile added yet"
            row.defaultProfile != null -> "Default: ${row.defaultProfile.displayName}"
            else -> "${row.compatibleProfiles.size} compatible profile(s) — tap to choose a default"
        }
        Text(subtitle, color = TextSecondary, fontSize = 13.sp)
    }
}

@Composable
private fun EmulatorPickerDialog(
    row: PlatformEmulatorRow,
    installed: (String) -> Boolean,
    onDismiss: () -> Unit,
    onSelect: (EmulatorProfile) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Default emulator for ${row.platform.displayName}") },
        text = {
            Column {
                row.compatibleProfiles.forEach { profile ->
                    val isInstalled = installed(profile.packageId)
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(profile) }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(profile.displayName, color = TextPrimary)
                            Text(profile.packageId, color = TextSecondary, fontSize = 11.sp)
                        }
                        Text(
                            if (isInstalled) "Installed" else "Not installed",
                            color = if (isInstalled) NeonCyan else TextSecondary,
                            fontSize = 11.sp,
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}
