package com.nutritrack.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nutritrack.app.ui.theme.LocalNeumorphicColors
import kotlin.math.roundToInt

@Composable
fun RingGauge(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 146.dp,
    ringColor: Color = LocalNeumorphicColors.current.accent
) {
    val neu = LocalNeumorphicColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550),
        label = "ringProgress"
    )

    Box(
        modifier = modifier
            .size(size)
            .neumorphicRaised(
                cornerRadius = size / 2,
                elevation = 8.dp,
                lightShadow = neu.lightShadow,
                darkShadow = neu.darkShadow,
                surfaceColor = neu.surfaceElevated,
                borderColor = neu.borderHighlight
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            val stroke = 11.dp.toPx()
            drawArc(
                color = neu.surfaceInset,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Box(
            modifier = Modifier
                .size(size * 0.60f)
                .clip(CircleShape)
                .background(neu.surface)
                .border(0.75.dp, neu.borderHighlight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(centerTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = neu.primaryText)
                Text(centerSubtitle, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
            }
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    consumed: Float,
    target: Float,
    unit: String,
    color: Color = LocalNeumorphicColors.current.accent
) {
    val neu = LocalNeumorphicColors.current
    val targetPct = if (target > 0f) (consumed / target).coerceIn(0f, 1f) else 0f
    val pct by animateFloatAsState(targetValue = targetPct, animationSpec = tween(400), label = "macroBar")
    val remaining = (target - consumed).coerceAtLeast(0f)

    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = neu.primaryText)
            Text(
                "${consumed.roundToInt()} / ${target.roundToInt()} $unit (${remaining.roundToInt()} left)",
                style = MaterialTheme.typography.labelMedium,
                color = neu.secondaryText
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(neu.surfaceInset)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

data class ChartPoint(val label: String, val value: Float)

@Composable
fun InteractiveBarChart(
    points: List<ChartPoint>,
    unit: String,
    modifier: Modifier = Modifier.fillMaxWidth().height(175.dp),
    barColor: Color = LocalNeumorphicColors.current.accentSecondary,
    emptyMessage: String = "Log data to see your chart here."
) {
    if (points.isEmpty()) {
        EmptyChartCard(emptyMessage)
        return
    }
    val neu = LocalNeumorphicColors.current
    var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex) }
    val selected = points.getOrNull(selectedIdx)
    val selectedColor = neu.accent

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        selected?.let {
            Text(
                "${it.label}: ${it.value.roundToInt()} $unit",
                style = MaterialTheme.typography.labelLarge,
                color = selectedColor,
                fontWeight = FontWeight.SemiBold
            )
        }
        Canvas(
            modifier = modifier.pointerInput(points) {
                detectTapGestures { offset ->
                    val slotW = size.width / points.size.coerceAtLeast(1)
                    val idx = (offset.x / slotW).toInt().coerceIn(0, points.lastIndex)
                    selectedIdx = idx
                }
            }
        ) {
            val maxVal = (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
            val slotW = size.width / points.size
            val barW = (slotW * 0.54f).coerceAtMost(40.dp.toPx())
            points.forEachIndexed { idx, pt ->
                val x = idx * slotW + (slotW - barW) / 2f
                // Recessed track
                drawRoundRect(
                    color = neu.surfaceInset,
                    topLeft = Offset(x, 0f),
                    size = Size(barW, size.height),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                val h = (size.height * 0.92f) * (pt.value / maxVal)
                val y = size.height - h
                drawRoundRect(
                    color = if (idx == selectedIdx) selectedColor else barColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, h.coerceAtLeast(4f)),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
            if (points.size > 2) {
                Text(points[points.size / 2].label, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
            }
            Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
        }
    }
}

@Composable
fun InteractiveLineChart(
    points: List<ChartPoint>,
    unit: String,
    modifier: Modifier = Modifier.fillMaxWidth().height(175.dp),
    lineColor: Color = LocalNeumorphicColors.current.accentSecondary,
    emptyMessage: String = "Add at least 2 entries to view trend."
) {
    if (points.size < 2) {
        EmptyChartCard(emptyMessage)
        return
    }
    val neu = LocalNeumorphicColors.current
    var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex) }
    val selected = points.getOrNull(selectedIdx)
    val activeColor = neu.accent

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        selected?.let {
            Text(
                "${it.label}: ${"%.1f".format(it.value)} $unit",
                style = MaterialTheme.typography.labelLarge,
                color = lineColor,
                fontWeight = FontWeight.SemiBold
            )
        }
        Canvas(
            modifier = modifier.pointerInput(points) {
                detectTapGestures { offset ->
                    val step = size.width / (points.size - 1).coerceAtLeast(1)
                    selectedIdx = (offset.x / step).roundToInt().coerceIn(0, points.lastIndex)
                }
            }
        ) {
            val minVal = points.minOf { it.value } - 1f
            val maxVal = points.maxOf { it.value } + 1f
            val range = (maxVal - minVal).coerceAtLeast(1f)
            val coords = points.mapIndexed { i, pt ->
                val x = size.width * i / (points.size - 1).coerceAtLeast(1)
                val y = size.height * (1f - (pt.value - minVal) / range)
                Offset(x, y)
            }

            val fillPath = Path().apply {
                moveTo(coords.first().x, size.height)
                coords.forEach { lineTo(it.x, it.y) }
                lineTo(coords.last().x, size.height)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.28f), Color.Transparent))
            )

            coords.zipWithNext().forEach { (a, b) ->
                drawLine(color = lineColor, start = a, end = b, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }
            coords.forEachIndexed { idx, pt ->
                val isSelected = idx == selectedIdx
                drawCircle(
                    color = if (isSelected) activeColor else lineColor,
                    radius = if (isSelected) 6.dp.toPx() else 4.dp.toPx(),
                    center = pt
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
            Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
        }
    }
}

@Composable
fun EmptyChartCard(message: String) {
    val neu = LocalNeumorphicColors.current
    NeumorphicInsetBox(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = neu.secondaryText)
        }
    }
}
