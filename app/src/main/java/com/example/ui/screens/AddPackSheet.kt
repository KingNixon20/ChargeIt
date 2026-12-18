package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPackSheet(
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        subtitle: String,
        inputWatts: Int,
        secondsPerPercent: Long,
        capacityWh: Int,
        initialPercent: Int
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var wattsText by remember { mutableStateOf("65") }
    var secondsText by remember { mutableStateOf("120") }
    var capacityText by remember { mutableStateOf("500") }
    var initialText by remember { mutableStateOf("20") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SterlingPlatinum,
        unfocusedBorderColor = GunmetalStroke,
        focusedTextColor = PureWhiteSpecular,
        unfocusedTextColor = SterlingPlatinum,
        focusedLabelColor = BrushedSilver,
        unfocusedLabelColor = MutedPewter,
        cursorColor = PureWhiteSpecular
    )

    val canSave = name.isNotBlank() &&
        (wattsText.toIntOrNull() ?: 0) > 0 &&
        (secondsText.toLongOrNull() ?: 0L) >= 5L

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "MONOLITH VAULT",
                style = MaterialTheme.typography.labelMedium,
                color = MutedPewter
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.label_new_pack_title),
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhiteSpecular
            )

            Spacer(modifier = Modifier.height(18.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.label_pack_name)) },
                placeholder = { Text("e.g. Anker 757", color = MutedPewter) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_pack_name_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text(stringResource(R.string.label_pack_subtitle)) },
                placeholder = { Text("e.g. Portable Power Station", color = MutedPewter) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = wattsText,
                    onValueChange = { wattsText = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.label_pack_watts)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = secondsText,
                    onValueChange = { secondsText = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.label_pack_seconds)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = capacityText,
                    onValueChange = { capacityText = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.label_pack_capacity)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = initialText,
                    onValueChange = { initialText = it.filter(Char::isDigit) },
                    label = { Text("Start %") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
            }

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
                ) {
                    Text(stringResource(R.string.action_cancel), style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = {
                        onCreate(
                            name,
                            subtitle,
                            wattsText.toIntOrNull() ?: 50,
                            secondsText.toLongOrNull() ?: 180L,
                            capacityText.toIntOrNull() ?: 288,
                            (initialText.toIntOrNull() ?: 0).coerceIn(0, 100)
                        )
                    },
                    enabled = canSave,
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SterlingPlatinum,
                        contentColor = ObsidianVoid,
                        disabledContainerColor = GunmetalStroke,
                        disabledContentColor = MutedPewter
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_new_pack_button")
                ) {
                    Text(stringResource(R.string.action_save), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
