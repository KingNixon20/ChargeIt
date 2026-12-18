package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GunmetalStroke
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhiteSpecular
import com.example.ui.theme.SatinAluminum
import com.example.ui.theme.SilverSpecularEdge
import com.example.ui.theme.SlateCaption
import com.example.ui.theme.StatusChargingGlow
import com.example.ui.theme.SterlingPlatinum
import com.example.ui.theme.TitaniumSurface

/**
 * Dramatic theatrical overhead spotlight drawn behind the hero battery pack.
 * Softly modulates luminance while charging to convey live energy flow.
 */
@Composable
fun OverheadSpotlightBackdrop(
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "spotlight_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.80f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spotlight_breath"
    )
    val intensity = if (isCharging) pulse else 0.72f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val centerX = w * 0.5f

        // 1. Subtle overhead theatrical cone beam
        val beamPath = Path().apply {
            moveTo(centerX - w * 0.14f, 0f)
            lineTo(centerX + w * 0.14f, 0f)
            lineTo(centerX + w * 0.62f, h * 0.72f)
            lineTo(centerX - w * 0.62f, h * 0.72f)
            close()
        }
        drawPath(
            path = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    PureWhiteSpecular.copy(alpha = 0.16f * intensity),
                    StatusChargingGlow.copy(alpha = 0.08f * intensity),
                    Color.Transparent
                ),
                startY = 0f,
                endY = h * 0.68f
            )
        )

        // 2. Soft circular overhead source flare
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    PureWhiteSpecular.copy(alpha = 0.22f * intensity),
                    BrushedSilver.copy(alpha = 0.07f * intensity),
                    Color.Transparent
                ),
                center = Offset(centerX, h * 0.02f),
                radius = w * 0.58f
            ),
            radius = w * 0.58f,
            center = Offset(centerX, h * 0.02f)
        )

        // 3. Ambient halo behind the product body
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    StatusChargingGlow.copy(alpha = (if (isCharging) 0.16f else 0.09f) * intensity),
                    BrushedSilver.copy(alpha = 0.04f * intensity),
                    Color.Transparent
                ),
                center = Offset(centerX, h * 0.44f),
                radius = w * 0.52f
            ),
            radius = w * 0.52f,
            center = Offset(centerX, h * 0.44f)
        )
    }
}

/**
 * Brushed silver luxury charging gauge bar with tick markers, target marker needle,
 * and continuous specular sheen sweep when actively charging.
 */
@Composable
fun LuxurySilverProgressGauge(
    progressFraction: Float,
    targetPercent: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
        label = "gauge_fill"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "gauge_shimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val barHeight = 6.dp.toPx()
            val barTop = (size.height - barHeight) / 2f
            val cornerRadius = CornerRadius(barHeight / 2f, barHeight / 2f)

            // Recessed track
            drawRoundRect(
                color = TitaniumSurface,
                topLeft = Offset(0f, barTop),
                size = Size(size.width, barHeight),
                cornerRadius = cornerRadius
            )

            // Subtle gunmetal outer bezel
            drawRoundRect(
                color = GunmetalStroke,
                topLeft = Offset(0f, barTop),
                size = Size(size.width, barHeight),
                cornerRadius = cornerRadius,
                style = Stroke(width = 1.dp.toPx())
            )

            // Filled brushed platinum progress
            val fillWidth = (size.width * animatedProgress).coerceAtLeast(
                if (animatedProgress > 0f) barHeight else 0f
            )
            if (fillWidth > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            SatinAluminum,
                            BrushedSilver,
                            SterlingPlatinum,
                            PureWhiteSpecular
                        ),
                        startX = 0f,
                        endX = fillWidth.coerceAtLeast(1f)
                    ),
                    topLeft = Offset(0f, barTop),
                    size = Size(fillWidth, barHeight),
                    cornerRadius = cornerRadius
                )

                // Shimmer highlight sweep when actively charging
                if (isCharging && fillWidth > 16f) {
                    val sheenX = fillWidth * shimmerOffset
                    val sheenWidth = size.width * 0.28f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.62f),
                                Color.Transparent
                            ),
                            startX = sheenX - sheenWidth / 2f,
                            endX = sheenX + sheenWidth / 2f
                        ),
                        topLeft = Offset(0f, barTop),
                        size = Size(fillWidth, barHeight),
                        cornerRadius = cornerRadius
                    )
                }

                // Luminous leading-edge tip
                drawCircle(
                    color = PureWhiteSpecular.copy(alpha = if (isCharging) 0.95f else 0.7f),
                    radius = if (isCharging) 4.dp.toPx() else 2.5.dp.toPx(),
                    center = Offset(fillWidth, size.height / 2f)
                )
            }

            // Target ceiling needle marker when target < 100
            if (targetPercent in 10..99) {
                val targetX = size.width * (targetPercent / 100f)
                drawLine(
                    color = SilverSpecularEdge,
                    start = Offset(targetX, 0f),
                    end = Offset(targetX, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Fine precision scale ticks
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("0", "25", "50", "75", "100").forEach { mark ->
                Text(
                    text = mark,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = SlateCaption
                )
            }
        }
    }
}

/**
 * Razor-thin micro-progress bar displaying fractional progress within the current 1% step.
 */
@Composable
fun MicroStepProgressBar(
    stepFraction: Float,
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    val animatedStep by animateFloatAsState(
        targetValue = stepFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 220, easing = LinearEasing),
        label = "micro_step"
    )
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        drawRect(
            color = GunmetalStroke.copy(alpha = 0.75f),
            size = size
        )
        if (animatedStep > 0f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = if (isCharging) {
                        listOf(SatinAluminum.copy(alpha = 0.55f), PureWhiteSpecular)
                    } else {
                        listOf(MutedPewter.copy(alpha = 0.5f), BrushedSilver.copy(alpha = 0.75f))
                    },
                    startX = 0f,
                    endX = (size.width * animatedStep).coerceAtLeast(1f)
                ),
                size = Size(size.width * animatedStep, size.height)
            )
        }
    }
}

/**
 * Primary luxury capsule button: brushed platinum when idle, obsidian with animated chrome rim when charging.
 */
@Composable
fun PrimaryLuxuryActionButton(
    label: String,
    icon: ImageVector,
    isActiveCharging: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "primary_charge_button"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "btn_pulse")
    val borderGlow by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_glow"
    )

    val shape = RoundedCornerShape(30.dp)
    val backgroundBrush = if (isActiveCharging) {
        Brush.horizontalGradient(
            colors = listOf(GraphiteElevated, TitaniumSurface, GraphiteElevated)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                PureWhiteSpecular,
                SterlingPlatinum,
                BrushedSilver,
                SterlingPlatinum
            )
        )
    }

    val borderBrush = if (isActiveCharging) {
        Brush.horizontalGradient(
            colors = listOf(
                ChromeBorder.copy(alpha = borderGlow * 0.8f),
                PureWhiteSpecular.copy(alpha = borderGlow),
                ChromeBorder.copy(alpha = borderGlow * 0.8f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.9f),
                BrushedSilver.copy(alpha = 0.45f)
            )
        )
    }

    val contentColor = if (isActiveCharging) SterlingPlatinum else ObsidianVoid

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .background(brush = backgroundBrush, shape = shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isActiveCharging) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(borderGlow)
                        .background(PureWhiteSpecular, CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact luxury status chip with optional pulsing indicator dot.
 */
@Composable
fun LuxuryStatusChip(
    label: String,
    isPulsing: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "status_dot")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(100.dp),
        color = GraphiteElevated.copy(alpha = 0.78f),
        border = BorderStroke(
            width = 1.dp,
            color = if (isPulsing) SilverSpecularEdge.copy(alpha = 0.55f) else GunmetalStroke
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .alpha(if (isPulsing) dotAlpha else 0.55f)
                    .background(
                        color = if (isPulsing) PureWhiteSpecular else MutedPewter,
                        shape = CircleShape
                    )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPulsing) SterlingPlatinum else BrushedSilver,
                maxLines = 1
            )
        }
    }
}

/**
 * Hairline horizontal metallic divider fading gracefully at both ends.
 */
@Composable
fun FadingSilverHairline(
    modifier: Modifier = Modifier,
    height: Dp = 1.dp,
    peakAlpha: Float = 0.45f
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        BrushedSilver.copy(alpha = peakAlpha),
                        Color.Transparent
                    )
                )
            )
    )
}

/**
 * Minimalist telemetry column used across Stage and Log summary strips.
 */
@Composable
fun TelemetryStatColumn(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subValue: String? = null,
    highlightValue: Boolean = false
) {
    Column(
        modifier = modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MutedPewter,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.2.sp
            ),
            color = if (highlightValue) PureWhiteSpecular else SterlingPlatinum,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!subValue.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = SlateCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
