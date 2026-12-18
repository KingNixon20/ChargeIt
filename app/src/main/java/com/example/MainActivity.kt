package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MonolithDestination
import com.example.ui.MonolithViewModel
import com.example.ui.screens.AddPackSheet
import com.example.ui.screens.CalibrateSheet
import com.example.ui.screens.PacksVaultScreen
import com.example.ui.screens.SessionLogScreen
import com.example.ui.screens.SpotlightStageScreen
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.GunmetalStroke
import com.example.ui.theme.MonolithTheme
import com.example.ui.theme.MutedPewter
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SterlingPlatinum
import com.example.ui.theme.TitaniumSurface

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MonolithTheme {
                MonolithApp()
            }
        }
    }
}

private data class NavItem(
    val destination: MonolithDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItem(
        destination = MonolithDestination.STAGE,
        labelRes = R.string.nav_stage,
        selectedIcon = Icons.Rounded.BatteryChargingFull,
        unselectedIcon = Icons.Outlined.BatteryChargingFull,
        testTag = "nav_stage"
    ),
    NavItem(
        destination = MonolithDestination.PACKS,
        labelRes = R.string.nav_packs,
        selectedIcon = Icons.Rounded.ViewAgenda,
        unselectedIcon = Icons.Outlined.ViewAgenda,
        testTag = "nav_packs"
    ),
    NavItem(
        destination = MonolithDestination.LOG,
        labelRes = R.string.nav_log,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        testTag = "nav_log"
    )
)

@Composable
fun MonolithApp(viewModel: MonolithViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.destination != MonolithDestination.STAGE) {
        BackHandler {
            viewModel.navigateTo(MonolithDestination.STAGE)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useRail = maxWidth >= 840.dp

        if (useRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = CarbonBase,
                    contentColor = SterlingPlatinum,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    navItems.forEach { item ->
                        val selected = state.destination == item.destination
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.navigateTo(item.destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(item.labelRes),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SterlingPlatinum,
                                selectedTextColor = SterlingPlatinum,
                                unselectedIconColor = MutedPewter,
                                unselectedTextColor = MutedPewter,
                                indicatorColor = TitaniumSurface
                            ),
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                    MonolithScreenContent(state = state, viewModel = viewModel)
                }
            }
        } else {
            Scaffold(
                containerColor = ObsidianVoid,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Column(modifier = Modifier.background(CarbonBase)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.8.dp)
                                .background(GunmetalStroke)
                        )
                        NavigationBar(
                            containerColor = CarbonBase,
                            contentColor = SterlingPlatinum,
                            tonalElevation = 0.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { item ->
                                val selected = state.destination == item.destination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.navigateTo(item.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(item.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(item.labelRes),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = SterlingPlatinum,
                                        selectedTextColor = SterlingPlatinum,
                                        unselectedIconColor = MutedPewter,
                                        unselectedTextColor = MutedPewter,
                                        indicatorColor = TitaniumSurface
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    MonolithScreenContent(state = state, viewModel = viewModel)
                }
            }
        }

        val activeTelemetry = state.activePackTelemetry
        if (state.showCalibrateSheet && activeTelemetry != null) {
            CalibrateSheet(
                packName = activeTelemetry.pack.name,
                currentPercent = activeTelemetry.currentPercent,
                currentTargetPercent = activeTelemetry.pack.targetPercent,
                onDismiss = { viewModel.setCalibrateSheetVisible(false) },
                onSave = { pct, target -> viewModel.calibrateActivePack(pct, target) }
            )
        }

        if (state.showAddPackSheet) {
            AddPackSheet(
                onDismiss = { viewModel.setAddPackSheetVisible(false) },
                onCreate = { name, subtitle, watts, seconds, wh, initialPct ->
                    viewModel.addCustomPack(name, subtitle, watts, seconds, wh, initialPct)
                }
            )
        }
    }
}

@Composable
private fun MonolithScreenContent(
    state: com.example.ui.MonolithUiState,
    viewModel: MonolithViewModel
) {
    Crossfade(
        targetState = state.destination,
        animationSpec = tween(220),
        label = "screen_crossfade"
    ) { dest ->
        when (dest) {
            MonolithDestination.STAGE -> {
                val active = state.activePackTelemetry
                if (active != null) {
                    SpotlightStageScreen(
                        telemetry = active,
                        onToggleCharging = viewModel::toggleCharging,
                        onOpenCalibrate = { viewModel.setCalibrateSheetVisible(true) },
                        onReset = viewModel::resetActivePack
                    )
                }
            }
            MonolithDestination.PACKS -> {
                PacksVaultScreen(
                    telemetries = state.packTelemetries,
                    onSelectPack = { id -> viewModel.selectPack(id, openStage = true) },
                    onAddPackClick = { viewModel.setAddPackSheetVisible(true) },
                    onDeletePack = viewModel::deletePack
                )
            }
            MonolithDestination.LOG -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    SessionLogScreen(
                        sessions = state.sessions,
                        totalWhLogged = state.totalWhLogged,
                        totalSecondsLogged = state.totalSecondsLogged,
                        onClearLog = viewModel::clearSessionLog
                    )
                }
            }
        }
    }
}
