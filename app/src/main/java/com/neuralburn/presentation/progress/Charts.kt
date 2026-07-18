package com.neuralburn.presentation.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.neuralburn.core.ui.theme.NbColors
import com.neuralburn.core.ui.theme.NbTheme
import com.neuralburn.domain.model.CategoryStat
import com.neuralburn.domain.model.DailyAccuracy
import com.neuralburn.domain.model.HeatmapDay
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.min

/**
 * Self-contained dark-themed charts (no external charting dependency). The
 * weekly bar chart is intentionally isolated so it can be swapped for a Vico
 * `CartesianChartHost` without touching the rest of the screen.
 */

@Composable
fun WeeklyAccuracyChart(
    data: List<DailyAccuracy>,
    modifier: Modifier = Modifier,
) {
    val accent = NbTheme.colors.accent
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
        ) {
            if (data.isEmpty()) return@Canvas
            val gap = 14.dp.toPx()
            val barWidth = ((size.width - gap * (data.size - 1)) / data.size).coerceAtLeast(1f)
            val radius = 6.dp.toPx()
            data.forEachIndexed { i, day ->
                val x = i * (barWidth + gap)
                val fraction = (day.accuracyPercent / 100f).coerceIn(0f, 1f)
                // Track
                drawRoundedColumn(x, 0f, barWidth, size.height, radius, track.copy(alpha = 0.5f))
                // Value
                val h = size.height * fraction
                if (h > 0f) {
                    val barColor = if (day.sessions == 0) track else accent
                    drawRoundedColumn(x, size.height - h, barWidth, h, radius, barColor)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            data.forEach { day ->
                Text(
                    text = day.date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall,
                    color = NbTheme.colors.textMuted,
                )
            }
        }
    }
}

private fun DrawScope.drawRoundedColumn(
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    radius: Float,
    color: Color,
) {
    drawRoundRect(
        color = color,
        topLeft = Offset(x, y),
        size = Size(width, height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
    )
}

/** Category breakdown donut, sized by session counts. */
@Composable
fun CategoryDonut(
    stats: List<CategoryStat>,
    modifier: Modifier = Modifier,
) {
    val palette = listOf(
        NbColors.Cyan, NbColors.AcidYellow, NbColors.Magenta,
        NbColors.Correct, NbColors.Warning, NbColors.CyanDim,
    )
    val total = stats.sumOf { it.sessions }.coerceAtLeast(1)

    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
            Canvas(modifier = Modifier.size(140.dp)) {
                val stroke = 26.dp.toPx()
                val diameter = min(size.width, size.height) - stroke
                val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                var startAngle = -90f
                if (stats.all { it.sessions == 0 }) {
                    drawArc(
                        color = NbColors.SurfaceHigh,
                        startAngle = 0f, sweepAngle = 360f, useCenter = false,
                        topLeft = topLeft, size = Size(diameter, diameter),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                    )
                } else {
                    stats.forEachIndexed { i, stat ->
                        val sweep = stat.sessions.toFloat() / total * 360f
                        if (sweep > 0f) {
                            drawArc(
                                color = palette[i % palette.size],
                                startAngle = startAngle, sweepAngle = sweep, useCenter = false,
                                topLeft = topLeft, size = Size(diameter, diameter),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke),
                            )
                            startAngle += sweep
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$total", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                Text("rounds", style = MaterialTheme.typography.labelSmall, color = NbTheme.colors.textMuted)
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            stats.forEachIndexed { i, stat ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().height(26.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(palette[i % palette.size], CircleShape),
                    )
                    Text(
                        stat.category.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = NbTheme.colors.textSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "${stat.accuracyPercent.toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = NbTheme.colors.textMuted,
                    )
                }
            }
        }
    }
}

/** GitHub-style activity heatmap (most recent weeks). */
@Composable
fun ActivityHeatmap(
    days: List<HeatmapDay>,
    modifier: Modifier = Modifier,
) {
    val base = MaterialTheme.colorScheme.surfaceVariant
    val accent = NbTheme.colors.accent
    val maxSessions = (days.maxOfOrNull { it.sessions } ?: 0).coerceAtLeast(1)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp),
    ) {
        if (days.isEmpty()) return@Canvas
        val rows = 7
        val cols = (days.size + rows - 1) / rows
        val gap = 4.dp.toPx()
        val cell = min(
            (size.width - gap * (cols - 1)) / cols,
            (size.height - gap * (rows - 1)) / rows,
        ).coerceAtLeast(2f)
        val radius = 2.dp.toPx()

        days.forEachIndexed { i, day ->
            val col = i / rows
            val row = i % rows
            val x = col * (cell + gap)
            val y = row * (cell + gap)
            val intensity = day.sessions.toFloat() / maxSessions
            val color = if (day.sessions == 0) base.copy(alpha = 0.4f) else lerp(base, accent, intensity.coerceIn(0.2f, 1f))
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(cell, cell),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
            )
        }
    }
}
