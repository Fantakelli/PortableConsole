package com.portableconsole.presentation.library

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portableconsole.core.theme.NeonCyan
import com.portableconsole.core.theme.TextPrimary
import com.portableconsole.core.theme.TextSecondary
import com.portableconsole.domain.model.Platform

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGameScreen(
    onBack: () -> Unit,
    onSave: (title: String, platform: Platform, developer: String, description: String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var developer by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf(Platform.ANDROID) }
    var platformMenuOpen by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.statusBarsPadding()) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Text("Add Game", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            isError = title.isBlank(),
            shape = RoundedCornerShape(12.dp),
        )

        Spacer(Modifier.height(12.dp))

        Text("Platform", color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, bottom = 4.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, TextSecondary, RoundedCornerShape(12.dp))
                    .clickable { platformMenuOpen = true }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(platform.displayName, color = TextPrimary)
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Choose platform", tint = TextSecondary)
            }
            DropdownMenu(expanded = platformMenuOpen, onDismissRequest = { platformMenuOpen = false }) {
                Platform.entries.forEach { p ->
                    DropdownMenuItem(text = { Text(p.displayName) }, onClick = { platform = p; platformMenuOpen = false })
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = developer,
            onValueChange = { developer = it },
            label = { Text("Developer (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description (optional)") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp),
            shape = RoundedCornerShape(12.dp),
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = { onSave(title, platform, developer, description) },
            enabled = title.isNotBlank(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Save", fontWeight = FontWeight.Bold)
        }
    }
}
