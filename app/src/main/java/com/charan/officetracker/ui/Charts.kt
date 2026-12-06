@file:OptIn(ExperimentalLayoutApi::class)

package com.charan.officetracker.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

data class ChartSegment(val value: Float, val color: Color, val label: String = "")

data class BarGroup(
    val label: String,
    val segments: List<ChartSegment>,
    val target: Int? = null,
    val highlighted: Boolean = false,
) {
    val total: Float get() = segments.sumOf { it.value.toDouble() }.toFloat()
}

/** Plays a 0→1 draw-in animation whenever [key] changes. */
@Composable
private fun rememberDrawProgress(key: Any): Float {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(key) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 700))
    }
    return progress.value
}

@Composable
fun DonutChart(
    segments: List<ChartSegment>,
    modifier: Modifier = Modifier,
    thickness: Dp = 22.dp,
    center: @Composable () -> Unit = {},
) {
    val total = segments.sumOf { it.value.toDouble() }.toFloat()
    val progress = rememberDrawProgress(segments)
    val track = MaterialTheme.colorScheme.surfaceVariant
    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = thickness.toPx()
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, 0f, 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke))
            if (total <= 0f) return@Canvas
            val visible = segments.filter { it.value > 0f }
            val gap = if (visible.size > 1) 3f else 0f
            var start = -90f
            visible.forEach { s ->
                val sweep = 360f * s.value / total * progress
                drawArc(
                    s.color, start + gap / 2, (sweep - gap).coerceAtLeast(0.1f),
                    useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke, cap = StrokeCap.Butt),
                )
                start += sweep
            }
        }
        center()
    }
}

/** Stacked vertical bars with an optional dashed target marker per bar. */
@Composable
fun StackedBarChart(
    bars: List<BarGroup>,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 170.dp,
    targetColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val maxValue = maxOf(1f, bars.maxOfOrNull { maxOf(it.total, (it.target ?: 0).toFloat()) } ?: 1f)
    val progress = rememberDrawProgress(bars)
    val grid = MaterialTheme.colorScheme.outlineVariant
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(chartHeight)) {
            // Light horizontal guides at 0, 50% and 100% of the max.
            listOf(0f, 0.5f, 1f).forEach { f ->
                val y = size.height - size.height * f
                drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            }
            val slot = size.width / bars.size
            val barWidth = slot * 0.55f
            val radius = CornerRadius(5.dp.toPx())
            bars.forEachIndexed { i, bar ->
                val left = i * slot + (slot - barWidth) / 2
                var bottom = size.height
                bar.segments.filter { it.value > 0f }.forEach { s ->
                    val h = size.height * s.value / maxValue * progress
                    drawRoundRect(s.color, Offset(left, bottom - h), Size(barWidth, h), radius)
                    bottom -= h
                }
                bar.target?.let { t ->
                    val y = size.height - size.height * t / maxValue
                    drawLine(
                        targetColor, Offset(left - 4.dp.toPx(), y), Offset(left + barWidth + 4.dp.toPx(), y),
                        strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth()) {
            bars.forEach { bar ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        bar.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (bar.highlighted) FontWeight.Bold else FontWeight.Normal,
                        color = if (bar.highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        bar.total.toInt().toString() + (bar.target?.let { "/$it" } ?: ""),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/** Simple horizontal bars, e.g. office days per weekday. */
@Composable
fun HorizontalBars(items: List<Pair<String, Int>>, color: Color, modifier: Modifier = Modifier) {
    val max = maxOf(1, items.maxOfOrNull { it.second } ?: 1)
    val progress = rememberDrawProgress(items)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (label, value) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, Modifier.width(44.dp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(
                    Modifier.weight(1f).height(16.dp).clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        Modifier.fillMaxHeight().fillMaxWidth(value.toFloat() / max * progress)
                            .clip(RoundedCornerShape(8.dp)).background(color)
                    )
                }
                Text("$value", Modifier.width(36.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
            }
        }
    }
}

@Composable
fun ChartLegend(items: List<Pair<Color, String>>, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { (color, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(color))
                Spacer(Modifier.width(6.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
