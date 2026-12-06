package com.charan.officetracker.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Shared motion tokens so every screen animates the same way. */
object Motion {
    const val SHORT = 180
    const val MEDIUM = 320
    val Standard: Easing = FastOutSlowInEasing
    fun <T> tween(duration: Int = MEDIUM): TweenSpec<T> = androidx.compose.animation.core.tween(duration, easing = Standard)
}

/** Fades and slides content up when it first appears; [index] staggers items in a list. */
@Composable
fun AnimatedEntrance(index: Int = 0, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(8) * 45).toLong())
        progress.animateTo(1f, Motion.tween(420))
    }
    val offset = with(LocalDensity.current) { 18.dp.toPx() }
    Box(modifier.graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * offset
    }) { content() }
}

/** Number that counts to its new value. */
@Composable
fun AnimatedNumber(value: Int, style: TextStyle, color: Color = Color.Unspecified, fontWeight: FontWeight? = null) {
    val animated by animateIntAsState(value, Motion.tween(600), label = "number")
    Text("$animated", style = style, color = color, fontWeight = fontWeight)
}

/** Content that cross-slides when [targetState] changes; [forward] picks the slide direction. */
@Composable
fun <T> SlideSwitch(
    targetState: T,
    forward: (old: T, new: T) -> Boolean,
    modifier: Modifier = Modifier,
    contentKey: (T) -> Any? = { it },
    content: @Composable (T) -> Unit,
) {
    AnimatedContent(
        targetState = targetState,
        modifier = modifier,
        contentKey = contentKey,
        transitionSpec = {
            val dir = if (forward(initialState, targetState)) 1 else -1
            (slideInHorizontally(Motion.tween()) { it / 4 * dir } + fadeIn(Motion.tween())) togetherWith
                (slideOutHorizontally(Motion.tween()) { -it / 4 * dir } + fadeOut(Motion.tween(Motion.SHORT))) using
                SizeTransform(clip = false)
        },
        label = "slideSwitch",
    ) { content(it) }
}

/** Fixed-size stat tile so every tile in every grid is exactly the same size. */
@Composable
fun MetricTile(
    label: String,
    value: String,
    icon: ImageVector?,
    color: Color,
    onColor: Color,
    modifier: Modifier = Modifier,
) {
    val container by animateColorAsState(color.copy(alpha = 0.10f), Motion.tween(), label = "tile")
    Surface(modifier.height(TileHeight), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Row(Modifier.background(container).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Box(Modifier.size(38.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = onColor, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                AnimatedContent(value, transitionSpec = {
                    (slideInVertically(Motion.tween()) { it / 2 } + fadeIn(Motion.tween())) togetherWith
                        (slideOutVertically(Motion.tween()) { -it / 2 } + fadeOut(Motion.tween(Motion.SHORT)))
                }, label = "tileValue") { v ->
                    Text(v, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
                Text(
                    label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

val TileHeight = 92.dp

/** Lays [tiles] out two per row; every tile gets the same width and [TileHeight]. */
@Composable
fun TileGrid(tiles: List<@Composable (Modifier) -> Unit>, columns: Int = 2) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tiles.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { tile -> tile(Modifier.weight(1f)) }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}
