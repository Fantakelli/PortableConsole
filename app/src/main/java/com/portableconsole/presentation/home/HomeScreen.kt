package com.portableconsole.presentation.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.portableconsole.core.theme.*
import com.portableconsole.domain.model.Game

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenGame: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenEmulators: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // The game currently under focus drives the hero banner and background tint.
    var focusedGame by remember { mutableStateOf<Game?>(null) }
    val hero = focusedGame ?: state.hero
    val tint by animateColorAsState(accentFor(hero?.title), tween(500), label = "tint")

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(tint.copy(alpha = 0.40f), Background, Background))
        )
    ) {
        LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
            item { TopBar(onOpenLibrary, onOpenEmulators, onOpenSettings) }
            item { Hero(hero, onPlay = { hero?.let { onOpenGame(it.id) } }) }
            item { GameRow("Continue Playing", state.continuePlaying, { focusedGame = it }, { onOpenGame(it.id) }) }
            item { GameRow("Recently Played", state.recentlyPlayed, { focusedGame = it }, { onOpenGame(it.id) }) }
            item { GameRow("Favorites", state.favorites, { focusedGame = it }, { onOpenGame(it.id) }) }
            item { GameRow("My Games", state.myGames.take(10), { focusedGame = it }, { onOpenGame(it.id) }) }
            item { PlatformsRow(state.platforms) }
        }
    }
}

@Composable
private fun TopBar(onOpenLibrary: () -> Unit, onOpenEmulators: () -> Unit, onOpenSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 32.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("PORTABLE CONSOLE", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 3.sp)
        Spacer(Modifier.weight(1f))
        // Controller status indicator is wired up in stage 7.
        IconButton(onClick = onOpenLibrary) {
            Icon(Icons.Filled.GridView, contentDescription = "Library", tint = TextPrimary)
        }
        IconButton(onClick = onOpenEmulators) {
            Icon(Icons.Filled.SettingsApplications, contentDescription = "Emulator Profiles", tint = TextPrimary)
        }
        IconButton(onClick = onOpenSettings) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = TextPrimary)
        }
    }
}

@Composable
private fun Hero(game: Game?, onPlay: () -> Unit) {
    if (game == null) return
    Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 8.dp)) {
        Text(
            "${game.platform.displayName}" + (game.developer?.let { "  •  $it" } ?: ""),
            color = TextSecondary, fontSize = 13.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(game.title, color = TextPrimary, fontSize = 36.sp, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(6.dp))
        Text(game.description, color = TextSecondary, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 520.dp))
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onPlay,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Background),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Play", fontWeight = FontWeight.Bold)
        }
    }
}
