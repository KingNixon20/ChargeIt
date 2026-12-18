package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ChargeStatus
import com.example.domain.ChargingTelemetry
import com.example.ui.components.FadingSilverHairline
import com.example.ui.components.LuxurySilverProgressGauge
import com.example.ui.components.LuxuryStatusChip
import com.example.ui.components.MicroStepProgressBar
import com.example.ui.components.OverheadSpotlightBackdrop
import com.example.ui.components.PrimaryLuxuryActionButton
import com.example.ui.components.TelemetryStatColumn
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GunmetalStroke
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhiteSpecular
import com.example.ui.theme.SatinAluminum
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.SterlingPlatinum

@DrawableRes
fun resolvePackDrawable(imageKey: String): Int = when (imageKey) {
    "ebl_300" -> R.drawable.img_ebl_300_hero_1797626413911
    else -> R.drawable.img_pack_generic_1797626396386
}

@Composable
fun SpotlightStageScreen(
    telemetry: ChargingTelemetry,
    onToggleCharging: () -> Unit,
    onOpenCalibrate: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCharging = telemetry.status == ChargeStatus.CHARGING
    val statusLabel = when (telemetry.status) {
        ChargeStatus.READY -> stringResource(R.string.label_status_ready)
        ChargeStatus.CHARGING -> stringResource(R.string.label_status_charging)
        ChargeStatus.PAUSED -> stringResource(R.string.label_status_paused)
        ChargeStatus.COMPLETE -> stringResource(R.string.label_status_complete)
    }
    val actionLabel = when (telemetry.status) {
        ChargeStatus.CHARGING -> stringResource(R.string.action_pause_charging)
        ChargeStatus.PAUSED -> stringResource(R.string.action_resume_charging)
        ChargeStatus.COMPLETE -> stringResource(R.string.action_start_charging)
        ChargeStatus.READY -> stringResource(R.string.action_start_charging)
    }
    val actionIcon = when (telemetry.status) {
        ChargeStatus.CHARGING -> Icons.Rounded.Pause
        ChargeStatus.COMPLETE -> Icons.Rounded.Check
        else -> Icons.Rounded.Bolt
    }

    val metallicTitleBrush = Brush.verticalGradient(
        colors = listOf(PureWhiteSpecular, SterlingPlatinum, BrushedSilver, SatinAluminum)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        // Dramatic overhead spotlight pouring onto the battery unit
        OverheadSpotlightBackdrop(isCharging = isCharging)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp
            val heroSize = (minOf(maxWidth, 380.dp) * (if (isWide) 0.72f else 0.78f))
                .coerceIn(210.dp, 310.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Minimalist luxury top header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                        .padding(top = 12.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MONOLITH",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.sp,
                            letterSpacing = 4.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = BrushedSilver.copy(alpha = 0.85f)
                    )
                    LuxuryStatusChip(
                        label = "$statusLabel · ${telemetry.wattsDisplay}",
                        isPulsing = isCharging,
                        modifier = Modifier.testTag("stage_status_chip")
                    )
                }

                // Hero product photograph centered front & top-center under spotlight
                Box(
                    modifier = Modifier
                        .size(heroSize)
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = resolvePackDrawable(telemetry.pack.imageKey)),
                        contentDescription = stringResource(
                            R.string.cd_battery_pack_image,
                            telemetry.pack.name
                        ),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                // Soft radial fade so the product seamlessly dissolves into pure black
                                drawRect(
                                    brush = Brush.radialGradient(
                                        0.0f to Color.White,
                                        0.68f to Color.White,
                                        0.92f to Color.White.copy(alpha = 0.25f),
                                        1.0f to Color.Transparent
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                            .testTag("hero_pack_image")
                    )
                }

                FadingSilverHairline(
                    modifier = Modifier
                        .widthIn(max = 260.dp)
                        .padding(bottom = 14.dp),
                    peakAlpha = if (isCharging) 0.72f else 0.35f
                )

                // Model name directly beneath the spotlighted product
                Text(
                    text = telemetry.pack.name,
                    style = TextStyle(
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        letterSpacing = 7.sp,
                        brush = metallicTitleBrush
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("hero_pack_name")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${telemetry.wattsDisplay} INPUT  ·  ${telemetry.rateDisplay}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedPewter,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Animated hero percentage readout (tappable to calibrate)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenCalibrate)
                        .padding(horizontal = 20.dp, vertical = 4.dp)
                        .testTag("hero_percent_display"),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center
                ) {
                    AnimatedContent(
                        targetState = telemetry.currentPercent,
                        transitionSpec = {
                            (slideInVertically(tween(380)) { height -> height / 2 } +
                                fadeIn(tween(380)))
                                .togetherWith(
                                    slideOutVertically(tween(300)) { height -> -height / 2 } +
                                        fadeOut(tween(260))
                                )
                        },
                        label = "percentage_roll"
                    ) { pct ->
                        Text(
                            text = "$pct",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 72.sp,
                                lineHeight = 72.sp,
                                fontWeight = FontWeight.Light,
                                letterSpacing = (-2.5).sp,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isCharging) PureWhiteSpecular else SterlingPlatinum
                        )
                    }
                    Text(
                        text = "%",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = BrushedSilver.copy(alpha = 0.78f),
                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main luxury progress gauge + micro 1% live bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                ) {
                    LuxurySilverProgressGauge(
                        progressFraction = telemetry.progressFraction,
                        targetPercent = telemetry.pack.targetPercent,
                        isCharging = isCharging
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (telemetry.isTargetReached) {
                                stringResource(R.string.action_fully_charged)
                            } else {
                                "+1% IN ${telemetry.nextPercentCountdown}"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isCharging) SterlingPlatinum else MutedPewter
                        )
                        Text(
                            text = "TARGET ${telemetry.pack.targetPercent}%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MutedPewter
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    MicroStepProgressBar(
                        stepFraction = telemetry.stepFraction,
                        isCharging = isCharging
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Primary start/pause charging action button + subtle flanking controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = GraphiteElevated,
                        border = BorderStroke(1.dp, GunmetalStroke)
                    ) {
                        IconButton(
                            onClick = onOpenCalibrate,
                            modifier = Modifier.testTag("calibrate_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = stringResource(R.string.cd_calibrate_button),
                                tint = BrushedSilver,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    PrimaryLuxuryActionButton(
                        label = actionLabel,
                        icon = actionIcon,
                        isActiveCharging = isCharging,
                        onClick = onToggleCharging,
                        modifier = Modifier.weight(1f),
                        testTag = "primary_charge_button"
                    )

                    Surface(
                        shape = CircleShape,
                        color = GraphiteElevated,
                        border = BorderStroke(1.dp, GunmetalStroke)
                    ) {
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.testTag("reset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cd_reset_button),
                                tint = BrushedSilver,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Minimalist hairline telemetry readout strip
                FadingSilverHairline(
                    modifier = Modifier.widthIn(max = 420.dp),
                    peakAlpha = 0.25f
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TelemetryStatColumn(
                        label = stringResource(R.string.label_input_power),
                        value = telemetry.wattsDisplay,
                        subValue = "${telemetry.pack.capacityWh} WH",
                        modifier = Modifier.weight(1f),
                        highlightValue = isCharging
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(GunmetalStroke)
                    )
                    TelemetryStatColumn(
                        label = stringResource(R.string.label_next_percent),
                        value = if (telemetry.isTargetReached) "--:--" else telemetry.nextPercentCountdown,
                        subValue = telemetry.rateDisplay,
                        modifier = Modifier.weight(1f),
                        highlightValue = isCharging
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(GunmetalStroke)
                    )
                    TelemetryStatColumn(
                        label = stringResource(R.string.label_eta),
                        value = telemetry.etaDurationDisplay,
                        subValue = if (telemetry.isTargetReached) null else "AT ${telemetry.etaClockTimeDisplay}",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
