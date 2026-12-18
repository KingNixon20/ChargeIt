package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ChargeStatus
import com.example.domain.ChargingTelemetry
import com.example.ui.components.LuxurySilverProgressGauge
import com.example.ui.components.LuxuryStatusChip
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.DestructiveMuted
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GunmetalStroke
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhiteSpecular
import com.example.ui.theme.SterlingPlatinum

@Composable
fun PacksVaultScreen(
    telemetries: List<ChargingTelemetry>,
    onSelectPack: (String) -> Unit,
    onAddPackClick: () -> Unit,
    onDeletePack: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "MONOLITH",
                style = MaterialTheme.typography.labelSmall,
                color = MutedPewter
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.label_packs_title),
                style = MaterialTheme.typography.headlineLarge,
                color = PureWhiteSpecular
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.label_packs_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MutedPewter
            )

            Spacer(modifier = Modifier.height(22.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(
                    items = telemetries,
                    key = { it.pack.id }
                ) { telemetry ->
                    PackVaultCard(
                        telemetry = telemetry,
                        onClick = { onSelectPack(telemetry.pack.id) },
                        onDelete = { onDeletePack(telemetry.pack.id) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddPackClick,
            containerColor = SterlingPlatinum,
            contentColor = ObsidianVoid,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 20.dp)
                .testTag("add_pack_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_pack_button)
            )
        }
    }
}

@Composable
private fun PackVaultCard(
    telemetry: ChargingTelemetry,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isSelected = telemetry.pack.isSelected
    val isCharging = telemetry.status == ChargeStatus.CHARGING
    val statusText = when (telemetry.status) {
        ChargeStatus.CHARGING -> stringResource(R.string.label_status_charging)
        ChargeStatus.PAUSED -> stringResource(R.string.label_status_paused)
        ChargeStatus.COMPLETE -> stringResource(R.string.label_status_complete)
        ChargeStatus.READY -> stringResource(R.string.label_status_ready)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("pack_card_${telemetry.pack.id}"),
        shape = RoundedCornerShape(20.dp),
        color = GraphiteElevated,
        border = BorderStroke(
            width = if (isSelected) 1.2.dp else 1.dp,
            color = if (isSelected) ChromeBorder else GunmetalStroke
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianVoid),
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
                            .padding(4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = telemetry.pack.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhiteSpecular,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isSelected) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrushedSilver
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${telemetry.wattsDisplay} · ${telemetry.rateDisplay} · ${telemetry.pack.capacityWh} WH",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedPewter,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LuxuryStatusChip(
                        label = statusText,
                        isPulsing = isCharging
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${telemetry.currentPercent}%",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        color = if (isCharging) PureWhiteSpecular else SterlingPlatinum
                    )
                    if (!telemetry.pack.isBuiltIn) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_pack_${telemetry.pack.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(
                                    R.string.cd_delete_pack,
                                    telemetry.pack.name
                                ),
                                tint = DestructiveMuted,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LuxurySilverProgressGauge(
                progressFraction = telemetry.progressFraction,
                targetPercent = telemetry.pack.targetPercent,
                isCharging = isCharging
            )
        }
    }
}
