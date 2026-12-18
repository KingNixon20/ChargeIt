package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChargingSessionEntity
import com.example.domain.formatDurationCompact
import com.example.domain.formatEnergyWh
import com.example.domain.formatSessionTimestamp
import com.example.ui.components.TelemetryStatColumn
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.GraphiteElevated
import com.example.ui.theme.GunmetalStroke
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PureWhiteSpecular
import com.example.ui.theme.SlateCaption
import com.example.ui.theme.SterlingPlatinum

@Composable
fun SessionLogScreen(
    sessions: List<ChargingSessionEntity>,
    totalWhLogged: Double,
    totalSecondsLogged: Long,
    onClearLog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .widthIn(max = 680.dp)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MONOLITH",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedPewter
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.label_log_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhiteSpecular
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.label_log_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedPewter
                )
            }
            if (sessions.isNotEmpty()) {
                IconButton(
                    onClick = onClearLog,
                    modifier = Modifier.testTag("clear_log_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.cd_clear_log),
                        tint = BrushedSilver
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Summary telemetry bar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = GraphiteElevated,
            border = BorderStroke(1.dp, GunmetalStroke),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryStatColumn(
                    label = "RUNS",
                    value = sessions.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(GunmetalStroke)
                )
                TelemetryStatColumn(
                    label = "DELIVERED",
                    value = formatEnergyWh(totalWhLogged),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(34.dp)
                        .background(GunmetalStroke)
                )
                TelemetryStatColumn(
                    label = "DURATION",
                    value = formatDurationCompact(totalSecondsLogged),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = SlateCaption,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.label_empty_log_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = BrushedSilver,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.label_empty_log_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedPewter,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items(
                    items = sessions,
                    key = { it.id }
                ) { session ->
                    SessionLogCard(session = session)
                }
            }
        }
    }
}

@Composable
private fun SessionLogCard(session: ChargingSessionEntity) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = GraphiteElevated,
        border = BorderStroke(1.dp, GunmetalStroke),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = SterlingPlatinum,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.packName,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhiteSpecular
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${formatSessionTimestamp(session.endedAtEpochMs)} · ${session.inputWatts}W",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedPewter
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${session.startPercent}% → ${session.endPercent}%",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = SterlingPlatinum
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${formatDurationCompact(session.durationSeconds)} · ${formatEnergyWh(session.energyWhDelivered)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = BrushedSilver.copy(alpha = 0.72f)
                )
            }
        }
    }
}
