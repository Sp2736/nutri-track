package com.nutritrack.app.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nutritrack.app.ui.theme.LocalNeumorphicColors
import com.nutritrack.app.ui.theme.NutriRadii
import kotlin.math.roundToInt

fun Modifier.neumorphicRaised(
    cornerRadius: Dp = NutriRadii.Standard,
    elevation: Dp = 6.dp,
    lightShadow: Color,
    darkShadow: Color,
    surfaceColor: Color,
    borderColor: Color
): Modifier = this
    .drawBehind {
        val radiusPx = cornerRadius.toPx()
        val offsetPx = elevation.toPx()
        val blurPx = (elevation * 1.8f).toPx().coerceAtLeast(1f)
        drawIntoCanvas { canvas ->
            val lightPaint = Paint().apply {
                asFrameworkPaint().apply {
                    isAntiAlias = true
                    color = lightShadow.toArgb()
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }
            }
            val darkPaint = Paint().apply {
                asFrameworkPaint().apply {
                    isAntiAlias = true
                    color = darkShadow.toArgb()
                    maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                }
            }
            canvas.drawRoundRect(
                left = -offsetPx * 0.55f,
                top = -offsetPx * 0.55f,
                right = size.width - offsetPx * 0.25f,
                bottom = size.height - offsetPx * 0.25f,
                radiusX = radiusPx,
                radiusY = radiusPx,
                paint = lightPaint
            )
            canvas.drawRoundRect(
                left = offsetPx * 0.45f,
                top = offsetPx * 0.45f,
                right = size.width + offsetPx * 0.55f,
                bottom = size.height + offsetPx * 0.55f,
                radiusX = radiusPx,
                radiusY = radiusPx,
                paint = darkPaint
            )
        }
    }
    .clip(RoundedCornerShape(cornerRadius))
    .background(surfaceColor)
    .border(0.75.dp, borderColor, RoundedCornerShape(cornerRadius))

@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = NutriRadii.Standard,
    elevation: Dp = 6.dp,
    lightweight: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val neu = LocalNeumorphicColors.current
    val styled = if (lightweight) {
        modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(neu.surfaceElevated)
            .border(0.75.dp, neu.borderHighlight, RoundedCornerShape(cornerRadius))
    } else {
        modifier.neumorphicRaised(
            cornerRadius = cornerRadius,
            elevation = elevation,
            lightShadow = neu.lightShadow,
            darkShadow = neu.darkShadow,
            surfaceColor = neu.surfaceElevated,
            borderColor = neu.borderHighlight
        )
    }
    val clickableMod = if (onClick != null) styled.clickable(role = Role.Button, onClick = onClick) else styled
    Column(modifier = clickableMod.padding(contentPadding), content = content)
}

@Composable
fun NeumorphicInsetBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = NutriRadii.Small,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val neu = LocalNeumorphicColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(neu.surfaceInset)
            .border(1.dp, neu.darkShadow.copy(alpha = 0.35f), RoundedCornerShape(cornerRadius))
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun NeumorphicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accent: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val neu = LocalNeumorphicColors.current
    val bg = when {
        !enabled -> neu.surfaceInset
        accent -> neu.accent
        else -> neu.surfaceElevated
    }
    val fg = when {
        !enabled -> neu.secondaryText
        accent -> MaterialTheme.colorScheme.onPrimary
        else -> neu.primaryText
    }
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(NutriRadii.Button),
        color = bg,
        contentColor = fg,
        modifier = modifier
            .heightIn(min = 48.dp)
            .then(
                if (enabled && !accent) {
                    Modifier.neumorphicRaised(
                        cornerRadius = NutriRadii.Button,
                        elevation = 4.dp,
                        lightShadow = neu.lightShadow,
                        darkShadow = neu.darkShadow,
                        surfaceColor = neu.surfaceElevated,
                        borderColor = neu.borderHighlight
                    )
                } else Modifier
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun NeumorphicIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalNeumorphicColors.current.primaryText,
    badgeCount: Int = 0
) {
    val neu = LocalNeumorphicColors.current
    Box(
        modifier = modifier
            .size(48.dp)
            .neumorphicRaised(
                cornerRadius = 24.dp,
                elevation = 4.dp,
                lightShadow = neu.lightShadow,
                darkShadow = neu.darkShadow,
                surfaceColor = neu.surfaceElevated,
                borderColor = neu.borderHighlight
            )
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(9.dp)
                    .clip(CircleShape)
                    .background(neu.accent)
            )
        }
    }
}

@Composable
fun NeumorphicChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    val neu = LocalNeumorphicColors.current
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(NutriRadii.Small),
        color = if (selected) neu.accent.copy(alpha = if (neu.isDark) 0.22f else 0.16f) else neu.surfaceElevated,
        contentColor = if (selected) neu.accent else neu.secondaryText,
        modifier = modifier
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(NutriRadii.Small))
            .border(
                width = if (selected) 1.25.dp else 0.75.dp,
                color = if (selected) neu.accent else neu.borderHighlight,
                shape = RoundedCornerShape(NutriRadii.Small)
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        Box(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun NeumorphicSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    valueText: String,
    modifier: Modifier = Modifier,
    steps: Int = 0
) {
    val neu = LocalNeumorphicColors.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = neu.primaryText)
            Text(valueText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = neu.accent)
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = neu.accent,
                activeTrackColor = neu.accent,
                inactiveTrackColor = neu.surfaceInset
            )
        )
    }
}

@Composable
fun NeumorphicStepper(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val neu = LocalNeumorphicColors.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = neu.primaryText)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NeumorphicIconButton(Icons.Filled.Remove, "Decrease", onClick = onDecrement, modifier = Modifier.size(40.dp))
            Text(valueText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
            NeumorphicIconButton(Icons.Filled.Add, "Increase", onClick = onIncrement, modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val neu = LocalNeumorphicColors.current
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
        if (actionText != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionText, color = neu.accent, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun WaterFillGauge(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp
) {
    val neu = LocalNeumorphicColors.current
    val animProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(550),
        label = "waterFill"
    )
    Box(
        modifier = modifier
            .size(size)
            .neumorphicRaised(
                cornerRadius = size / 2,
                elevation = 7.dp,
                lightShadow = neu.lightShadow,
                darkShadow = neu.darkShadow,
                surfaceColor = neu.surfaceElevated,
                borderColor = neu.borderHighlight
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val circlePath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(0f, 0f, this@Canvas.size.width, this@Canvas.size.height))
            }
            drawCircle(color = neu.surfaceInset)
            clipPath(circlePath) {
                val fillHeight = this.size.height * animProgress
                drawRect(
                    color = neu.accentSecondary.copy(alpha = 0.85f),
                    topLeft = Offset(0f, this.size.height - fillHeight),
                    size = androidx.compose.ui.geometry.Size(this.size.width, fillHeight)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(centerTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = neu.primaryText)
            Text(centerSubtitle, style = MaterialTheme.typography.labelSmall, color = neu.secondaryText)
        }
    }
}
