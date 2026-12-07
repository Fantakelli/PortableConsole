package com.portableconsole.presentation.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.portableconsole.core.theme.*
import com.portableconsole.domain.model.Game

private val CardShape = RoundedCornerShape(16.dp)

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        color = TextPrimary,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 32.dp, top = 24.dp, bottom = 12.dp),
    )
}

/** Horizontal shelf of covers. D-Pad left/right moves focus between cards natively. */
@Composable
fun GameRow(
    title: String,
    games: List<Game>,
    onGameFocused: (Game) -> Unit,
    onGameClick: (Game) -> Unit,
) {
    if (games.isEmpty()) return
    SectionTitle(title)
    LazyRow(
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items(games, key = { it.id }) { game ->
            GameCard(game, onFocused = { onGameFocused(game) }, onClick = { onGameClick(game) })
        }
    }
}

@Composable
fun GameCard(game: Game, onFocused: () -> Unit, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.08f else 1f, label = "cardScale")
    val accent = accentFor(game.title)

    Box(
        modifier = Modifier
            .width(140.dp)
            .aspectRatio(3f / 4f)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CardShape)
            .then(if (focused) Modifier.border(3.dp, NeonCyan, CardShape) else Modifier)
            .onFocusChanged { focused = it.isFocused; if (it.isFocused) onFocused() }
            .clickable(onClick = onClick)
            .background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.9f), Surface)))
    ) {
        if (game.isFavorite) {
            Icon(
                Icons.Filled.Star, contentDescription = "Favorite", tint = Color(0xFFFFD54F),
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(18.dp),
            )
        }
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.55f)).padding(10.dp)
        ) {
            Text(game.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(game.platform.shortName, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
fun PlatformsRow(platforms: List<PlatformSummary>) {
    if (platforms.isEmpty()) return
    SectionTitle("Gaming Platforms")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 32.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(platforms, key = { it.platform }) { PlatformChip(it) }
    }
}

@Composable
private fun PlatformChip(item: PlatformSummary) {
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .then(if (focused) Modifier.border(2.dp, NeonMagenta, shape) else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable { /* platform screen: stage 5 */ }
            .background(SurfaceHigh)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Text(item.platform.shortName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("${item.gameCount} games", color = TextSecondary, fontSize = 12.sp)
    }
}
