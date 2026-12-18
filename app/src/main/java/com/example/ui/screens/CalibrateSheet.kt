package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GunmetalStroke
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhiteSpecular
import com.example.ui.theme.SterlingPlatinum
import com.example.ui.theme.TitaniumSurface
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalibrateSheet(
    packName: String,
    currentPercent: Int,
    currentTargetPercent: Int,
    onDismiss: () -> Unit,
    onSave: (newPercent: Int, newTargetPercent: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var percentValue by remember(currentPercent) { mutableFloatStateOf(currentPercent.toFloat()) }
    var targetValue by remember(currentTargetPercent) { mutableFloatStateOf(currentTargetPercent.toFloat()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = GraphiteElevated,
        contentColor = SterlingPlatinum,
        scrimColor = ObsidianVoid.copy(alpha = 0.72f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = packName,
                style = MaterialTheme.typography.labelMedium,
                color = MutedPewter
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.label_calibrate_title),
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhiteSpecular
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.label_calibrate_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedPewter
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Current Level Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_current_level),
                    style = MaterialTheme.typography.titleSmall,
                    color = BrushedSilver
                )
                Text(
                    text = "${percentValue.roundToInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhiteSpecular
                )
            }
            Slider(
                value = percentValue,
                onValueChange = { percentValue = it },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = PureWhiteSpecular,
                    activeTrackColor = SterlingPlatinum,
                    inactiveTrackColor = TitaniumSurface
                ),
                modifier = Modifier.testTag("calibrate_current_slider")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick presets for fast calibration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0, 25, 50, 75, 100).forEach { preset ->
                    Surface(
                        onClick = { percentValue = preset.toFloat() },
                        shape = RoundedCornerShape(10.dp),
                        color = if (percentValue.roundToInt() == preset) SterlingPlatinum else TitaniumSurface,
                        border = BorderStroke(
                            1.dp,
                            if (percentValue.roundToInt() == preset) PureWhiteSpecular else GunmetalStroke
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        androidx.compose.foundation.layout.Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$preset%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (percentValue.roundToInt() == preset) ObsidianVoid else BrushedSilver,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Target Ceiling Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_target_level),
                    style = MaterialTheme.typography.titleSmall,
                    color = BrushedSilver
                )
                Text(
                    text = "${targetValue.roundToInt()}%",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhiteSpecular
                )
            }
            Slider(
                value = targetValue,
                onValueChange = { targetValue = it },
                valueRange = 20f..100f,
                steps = 15,
                colors = SliderDefaults.colors(
                    thumbColor = PureWhiteSpecular,
                    activeTrackColor = BrushedSilver,
                    inactiveTrackColor = TitaniumSurface
                ),
                modifier = Modifier.testTag("calibrate_target_slider")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, ChromeBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrushedSilver),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("calibrate_cancel_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = {
                        onSave(percentValue.roundToInt(), targetValue.roundToInt())
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SterlingPlatinum,
                        contentColor = ObsidianVoid
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("calibrate_save_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
