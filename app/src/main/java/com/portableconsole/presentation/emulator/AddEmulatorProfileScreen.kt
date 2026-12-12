package com.portableconsole.presentation.emulator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.portableconsole.core.theme.NeonCyan
import com.portableconsole.core.theme.SurfaceHigh
import com.portableconsole.core.theme.TextPrimary
import com.portableconsole.core.theme.TextSecondary
import com.portableconsole.domain.model.InstalledApp
import com.portableconsole.domain.model.LaunchMethod
import com.portableconsole.domain.model.Platform
import com.portableconsole.emulator.InstalledAppLister

private enum class SourceMode { PICK_INSTALLED, MANUAL }

/**
 * Layout note (fixed after a real bug report): everything below the
 * header/tabs lives in ONE Column with a single verticalScroll, sized by
 * weight(1f) so it's actually bounded and can overflow-scroll. Earlier this
 * screen had a separate LazyColumn for the installed-app list plus a second,
 * independently-scrolling Column for platforms/launch method/save button —
 * that second Column had no height constraint, so on the "Enter manually"
 * tab (no LazyColumn to absorb space) its content could overflow the screen
 * with no way to reach it. Nesting a LazyColumn inside an outer
 * verticalScroll Column isn't safe either (conflicting same-direction
 * scrollables), which is why the installed-app list below is a plain
 * Column + forEach instead — fine at this list size (a phone's installed
 * app count), not meant for a huge dataset.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEmulatorProfileScreen(
    onBack: () -> Unit,
    onSave: (displayName: String, packageId: String, platforms: List<Platform>, launchMethod: LaunchMethod) -> Unit,
) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(SourceMode.PICK_INSTALLED) }
    var displayName by remember { mutableStateOf("") }
    var packageId by remember { mutableStateOf("") }
    var selectedPlatforms by remember { mutableStateOf(setOf<Platform>()) }
    var launchMethod by remember { mutableStateOf(LaunchMethod.VIEW_INTENT) }
    var installedApps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var appSearch by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        installedApps = InstalledAppLister.listLaunchableApps(context)
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Add Emulator Profile", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        TabRow(selectedTabIndex = mode.ordinal) {
            Tab(selected = mode == SourceMode.PICK_INSTALLED, onClick = { mode = SourceMode.PICK_INSTALLED }, text = { Text("Pick installed app") })
            Tab(selected = mode == SourceMode.MANUAL, onClick = { mode = SourceMode.MANUAL }, text = { Text("Enter manually") })
        }

        // Single scrollable region for everything below the tabs, in both modes.
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            when (mode) {
                SourceMode.PICK_INSTALLED -> {
                    OutlinedTextField(
                        value = appSearch,
                        onValueChange = { appSearch = it },
                        label = { Text("Search installed apps") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    )
                    val filtered = installedApps.filter { it.label.contains(appSearch, ignoreCase = true) }
                    if (filtered.isEmpty()) {
                        Text(
                            "No installed apps match that search.",
                            color = TextSecondary,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                    filtered.forEach { app ->
                        val isSelected = app.packageId == packageId
                        Row(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { displayName = app.label; packageId = app.packageId }
                                .background(if (isSelected) SurfaceHigh else androidx.compose.ui.graphics.Color.Transparent)
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(app.label, color = TextPrimary)
                                Text(app.packageId, color = TextSecondary, fontSize = 11.sp)
                            }
                            if (isSelected) Text("Selected", color = NeonCyan, fontSize = 12.sp)
                        }
                    }
                }
                SourceMode.MANUAL -> {
                    Column(Modifier.padding(vertical = 12.dp)) {
                        OutlinedTextField(
                            value = displayName, onValueChange = { displayName = it },
                            label = { Text("Display name") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = packageId, onValueChange = { packageId = it },
                            label = { Text("Package ID (e.g. com.example.emulator)") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            supportingText = { Text("Must match exactly — check the app's Play Store URL or its details page.") },
                        )
                    }
                }
            }

            Text("Supported platforms", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Platform.entries.forEach { platform ->
                    val selected = platform in selectedPlatforms
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        Modifier.clip(shape)
                            .background(if (selected) NeonCyan.copy(alpha = 0.2f) else SurfaceHigh)
                            .clickable {
                                selectedPlatforms = if (selected) selectedPlatforms - platform else selectedPlatforms + platform
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(platform.shortName, color = if (selected) NeonCyan else TextSecondary, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Launch method", color = TextSecondary, fontSize = 13.sp)
            LaunchMethod.entries.forEach { method ->
                Row(
                    Modifier.fillMaxWidth().clickable { launchMethod = method }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = launchMethod == method, onClick = { launchMethod = method })
                    Text(method.label, color = TextPrimary)
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onSave(displayName, packageId, selectedPlatforms.toList(), launchMethod) },
                enabled = displayName.isNotBlank() && packageId.isNotBlank() && selectedPlatforms.isNotEmpty(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = androidx.compose.ui.graphics.Color.Black),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(24.dp))
        }
    }
}
