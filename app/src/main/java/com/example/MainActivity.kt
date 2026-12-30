package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BedrockHelper
import com.example.data.DisplayModeHelper
import com.example.data.LaunchTarget
import com.example.data.LauncherTab
import com.example.data.ModCatalog
import com.example.data.NativeModUpdater
import com.example.overlay.OverlayStateBus
import com.example.ui.LauncherEvent
import com.example.ui.LauncherUiState
import com.example.ui.LauncherViewModel
import com.example.ui.components.InAppHudEditorOverlay
import com.example.ui.components.InAppOneConfigModal
import com.example.ui.components.LaunchAnimationOverlay
import com.example.ui.components.MinecraftNametag
import com.example.ui.components.OneClientLogoMark
import com.example.ui.components.WelcomeTourOverlay
import com.example.ui.screens.ClustersScreen
import com.example.ui.screens.LaunchScreen
import com.example.ui.screens.ModsScreen
import com.example.ui.screens.OverlayScreen
import com.example.ui.screens.OneLauncherHomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WindowsLaunchDock
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.OneClientTheme
import com.example.ui.theme.VoidBlack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        applyImmersiveFullscreen()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LaunchedEffect(
                state.prefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER),
                state.prefs.fpsTargetMode,
            ) {
                val lp = window.attributes
                DisplayModeHelper.applyPreferredRefreshRate(
                    params = lp,
                    context = this@MainActivity,
                    enabled = state.prefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER),
                    targetMode = state.prefs.fpsTargetMode,
                )
                window.attributes = lp
            }
            OneClientTheme(
                accent = state.prefs.accent,
                themeStyle = state.prefs.themeStyle,
            ) {
                OneClientLauncherApp(
                    state = state,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveFullscreen()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            if (event.keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
                val state = viewModel.uiState.value
                if (state.isHudEditorOpen) {
                    viewModel.setHudEditorOpen(false)
                } else {
                    viewModel.setInAppMenuOpen(!state.isInAppMenuOpen)
                }
                return true
            }
            if (event.keyCode == KeyEvent.KEYCODE_ESCAPE) {
                val state = viewModel.uiState.value
                if (state.isHudEditorOpen) {
                    viewModel.setHudEditorOpen(false)
                    return true
                }
                if (state.isInAppMenuOpen) {
                    viewModel.setInAppMenuOpen(false)
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun applyImmersiveFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun OneClientLauncherApp(
    state: LauncherUiState,
    viewModel: LauncherViewModel,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    var compactFrame by remember { mutableStateOf(false) }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatus()
        if (BedrockHelper.canDrawOverlays(context)) {
            viewModel.toggleSystemOverlay()
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshSystemStatus()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    OverlayStateBus.setLauncherForeground(true)
                    viewModel.refreshSystemStatus()
                    viewModel.startTelemetry()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    OverlayStateBus.setLauncherForeground(false)
                    viewModel.stopTelemetry()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            OverlayStateBus.setLauncherForeground(false)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            NativeModUpdater.downloadLatest(context.applicationContext)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                LauncherEvent.RequestOverlayPermission -> {
                    snackbarHostState.showSnackbar("Allow Display Over Other Apps for R-SHIFT overlay")
                    overlayPermissionLauncher.launch(BedrockHelper.createOverlayPermissionIntent(context))
                }
            }
        }
    }

    LaunchedEffect(state.isInAppMenuOpen, state.isHudEditorOpen) {
        OverlayStateBus.setMenuOrEditorOpen(state.isInAppMenuOpen || state.isHudEditorOpen)
    }

    LaunchedEffect(Unit) {
        OverlayStateBus.rightShiftEvents.collect {
            val current = viewModel.uiState.value
            if (current.isHudEditorOpen) viewModel.setHudEditorOpen(false)
            else viewModel.setInAppMenuOpen(!current.isInAppMenuOpen)
        }
    }

    LaunchedEffect(Unit) {
        OverlayStateBus.escapeEvents.collect {
            val current = viewModel.uiState.value
            if (current.isHudEditorOpen) viewModel.setHudEditorOpen(false)
            else if (current.isInAppMenuOpen) viewModel.setInAppMenuOpen(false)
        }
    }

    BackHandler(
        enabled = state.showWelcomeTour ||
            state.activeLaunchAnimation != null ||
            state.isHudEditorOpen ||
            state.isInAppMenuOpen ||
            state.selectedTab != LauncherTab.HOME
    ) {
        when {
            state.showWelcomeTour -> viewModel.completeWelcomeTour()
            state.activeLaunchAnimation != null -> viewModel.cancelLaunchSequence()
            state.isHudEditorOpen -> viewModel.setHudEditorOpen(false)
            state.isInAppMenuOpen -> viewModel.setInAppMenuOpen(false)
            else -> viewModel.selectTab(LauncherTab.HOME)
        }
    }

    val triggerLaunch: (LaunchTarget) -> Unit = { target ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            state.prefs.autoStartOverlayOnLaunch &&
            state.canDrawOverlays &&
            !state.hasNotificationPermission
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.startLaunchSequence(target)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        MidnightBg,
                        VoidBlack,
                    ),
                    radius = 1250f,
                )
            )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (state.selectedTab != LauncherTab.HOME) {
                        WindowsLaunchDock(
                            state = state,
                            onLaunchNormalGame = { triggerLaunch(LaunchTarget.NORMAL) },
                            onLaunchSingleplayer = { triggerLaunch(LaunchTarget.SINGLEPLAYER) },
                            onLaunchMultiplayer = { triggerLaunch(LaunchTarget.MULTIPLAYER) },
                        )
                    }
                },
            ) { innerPadding ->
                val outerPad = if (compactFrame) 12.dp else 0.dp
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(outerPad),
                    shape = RoundedCornerShape(if (compactFrame) 14.dp else 0.dp),
                    color = Color.Transparent,
                    border = if (compactFrame) BorderStroke(1.dp, NavyOutline) else null,
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (state.selectedTab != LauncherTab.HOME) {
                            // Authentic Windows Desktop Launcher Title Bar
                            WindowsTitleBar(
                                state = state,
                                onNametagClick = { viewModel.selectTab(LauncherTab.HUD) },
                                onMinimize = {
                                    viewModel.setInAppPreviewEnabled(!state.isInAppPreviewEnabled)
                                },
                                onToggleMaximize = { compactFrame = !compactFrame },
                                onClose = {
                                    if (state.isInAppMenuOpen) viewModel.setInAppMenuOpen(false)
                                    else viewModel.selectTab(LauncherTab.HOME)
                                },
                            )
                        }

                        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (state.selectedTab != LauncherTab.HOME) {
                                // Exact OneLauncher Desktop Left Sidebar
                                WindowsLeftSidebar(
                                    state = state,
                                    selectedTab = state.selectedTab,
                                    onSelectTab = viewModel::selectTab,
                                    onOpenHud = { viewModel.selectTab(LauncherTab.HUD) },
                                    onOpenRShift = {
                                        viewModel.setInAppMenuOpen(true)
                                    },
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                when (state.selectedTab) {
                                    LauncherTab.HOME -> OneLauncherHomeScreen(
                                        bedrockVersion = state.bedrockStatus.versionName,
                                        installed = state.bedrockStatus.isInstalled,
                                        onPlay = { triggerLaunch(LaunchTarget.NORMAL) },
                                        onOpenVersions = { viewModel.selectTab(LauncherTab.CLUSTERS) },
                                        onOpenMods = { viewModel.selectTab(LauncherTab.BROWSER) },
                                        onOpenSettings = { viewModel.selectTab(LauncherTab.SETTINGS) },
                                        onOpenSocial = { viewModel.selectTab(LauncherTab.CLUSTERS) },
                                        onOpenNotifications = { viewModel.selectTab(LauncherTab.SETTINGS) },
                                    )
                                    LauncherTab.CLUSTERS -> ClustersScreen(
                                        state = state,
                                        onActivateCluster = viewModel::applyProfile,
                                        onLaunchCluster = viewModel::launchCluster,
                                        onOpenBrowser = { viewModel.selectTab(LauncherTab.BROWSER) },
                                        onJoinServer = { server ->
                                            viewModel.joinOfficialServer(server.name, server.host, server.port)
                                        },
                                    )
                                    LauncherTab.BROWSER -> ModsScreen(
                                        state = state,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectModCategory,
                                        onToggleMod = viewModel::toggleMod,
                                        onSelectProfile = viewModel::applyProfile,
                                        onCrosshairStyleChange = viewModel::setCrosshairStyle,
                                        onCrosshairSizeChange = viewModel::setCrosshairSize,
                                    )
                                    LauncherTab.HUD -> OverlayScreen(
                                        state = state,
                                        onToggleSystemOverlay = viewModel::toggleSystemOverlay,
                                        onRequestPermission = {
                                            overlayPermissionLauncher.launch(
                                                BedrockHelper.createOverlayPermissionIntent(context)
                                            )
                                        },
                                        onToggleInAppPreview = viewModel::setInAppPreviewEnabled,
                                        onOpenInAppMenu = {
                                            viewModel.setInAppMenuOpen(true)
                                        },
                                        onOpenHudEditor = {
                                            viewModel.setHudEditorOpen(true)
                                        },
                                        onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                                        onShowFloatingPillChange = viewModel::setShowFloatingPill,
                                        onPillLabelChange = viewModel::setPillLabel,
                                        onPillOpacityChange = viewModel::setPillOpacity,
                                        onPillScaleChange = viewModel::setPillScale,
                                        onSnapToEdgeChange = viewModel::setSnapToEdge,
                                        onLockPositionChange = viewModel::setLockPosition,
                                        onAutoStartChange = viewModel::setAutoStartOverlay,
                                        onResetPosition = viewModel::resetPillPosition,
                                        onNametagChange = viewModel::setCustomNametag,
                                        onNametagRankChange = viewModel::setNametagRank,
                                        onNametagColorChange = viewModel::setNametagColor,
                                        onShowNametagInOverlayChange = viewModel::setShowNametagInOverlay,
                                        onShowWatermarkChange = viewModel::setShowWatermarkInOverlay,
                                        onShowBottomRightBrandTextChange = viewModel::setShowBottomRightBrandText,
                                        onToggleFpsUncapper = { enabled ->
                                            viewModel.toggleMod(ModCatalog.MOD_FPS_UNCAPPER, enabled)
                                        },
                                        onFpsTargetModeChange = viewModel::setFpsTargetMode,
                                        onCopyVsyncSnippet = viewModel::copyVsyncSnippet,
                                    )
                                    LauncherTab.SETTINGS -> SettingsScreen(
                                        state = state,
                                        onAccentChange = viewModel::setAccent,
                                        onThemeStyleChange = viewModel::setThemeStyle,
                                        onReducedMotionChange = viewModel::setReducedMotion,
                                        onLaunchModeChange = viewModel::setLaunchMode,
                                        onClockFormatChange = viewModel::setUse24HourClock,
                                        onRefreshStatus = viewModel::refreshSystemStatus,
                                        onRequestNotificationPermission = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                        },
                                        onOpenPlayStore = viewModel::openPlayStore,
                                        onReplayTour = viewModel::replayWelcomeTour,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // OneConfig modal matching official Polyfrost layout (opens strictly via Right Shift or button)
        InAppOneConfigModal(
            visible = state.isInAppMenuOpen && state.activeLaunchAnimation == null && !state.isHudEditorOpen,
            prefs = state.prefs,
            maxRefreshRateHz = state.maxRefreshRateHz,
            onClose = { viewModel.setInAppMenuOpen(false) },
            onOpenHudEditor = { viewModel.setHudEditorOpen(true) },
            onToggleMod = viewModel::toggleMod,
            onSelectProfile = viewModel::applyProfile,
            onOpacityChange = viewModel::setPillOpacity,
            onHudScaleChange = viewModel::setHudScale,
            onCrosshairStyleChange = viewModel::setCrosshairStyle,
            onCrosshairSizeChange = viewModel::setCrosshairSize,
            onShowNametagChange = viewModel::setShowNametagInOverlay,
            onShowWatermarkChange = viewModel::setShowWatermarkInOverlay,
            onShowBottomRightBrandTextChange = viewModel::setShowBottomRightBrandText,
            onShowFloatingPillChange = viewModel::setShowFloatingPill,
            onUse24HourClockChange = viewModel::setUse24HourClock,
            onSnapToEdgeChange = viewModel::setSnapToEdge,
            onLockPositionChange = viewModel::setLockPosition,
            onAccentChange = viewModel::setAccent,
            onThemeStyleChange = viewModel::setThemeStyle,
            onFpsModeChange = viewModel::setFpsTargetMode,
            onCopyVsyncSnippet = viewModel::copyVsyncSnippet,
            onResetAllHudPositions = viewModel::resetAllHudPositions,
            onLaunchBedrock = { triggerLaunch(LaunchTarget.NORMAL) },
        )

        // Full-screen interactive HUD Module Editor (drag & snap individual modules)
        if (state.isHudEditorOpen && state.activeLaunchAnimation == null) {
            InAppHudEditorOverlay(
                prefs = state.prefs,
                telemetry = state.telemetry,
                onMoveModule = viewModel::setHudModulePosition,
                onToggleSnap = viewModel::setHudEditorSnap,
                onResetSelected = viewModel::resetHudModulePosition,
                onResetAll = viewModel::resetAllHudPositions,
                onDone = { viewModel.setHudEditorOpen(false) },
            )
        }

        // Full-screen Windows Launcher Singleplayer / Multiplayer Launch Animation
        LaunchAnimationOverlay(
            target = state.activeLaunchAnimation,
            prefs = state.prefs,
            onCancel = viewModel::cancelLaunchSequence,
            onFinished = viewModel::completeLaunchSequence,
        )

        // First-launch guided tour explaining OneClient is a real Bedrock companion client
        WelcomeTourOverlay(
            visible = state.showWelcomeTour && state.activeLaunchAnimation == null,
            reducedMotion = state.prefs.reducedMotion,
            onStepNavigate = viewModel::selectTab,
            onFinish = viewModel::completeWelcomeTour,
        )
    }
}

@Composable
private fun WindowsTitleBar(
    state: LauncherUiState,
    onNametagClick: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xF5070C17),
        border = BorderStroke(0.8.dp, NavyOutline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OneClientLogoMark(size = 24.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "OneClient",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = IceWhite,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "/ ${state.selectedTab.label}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            ) {
                Text(
                    text = state.prefs.themeStyle.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 8.5.sp,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Live Custom Nametag badge inside Windows Title Bar
            MinecraftNametag(
                name = state.prefs.customNametag,
                rank = state.prefs.nametagRank,
                color = state.prefs.nametagColor,
                compact = true,
                modifier = Modifier
                    .clickable(onClick = onNametagClick)
                    .testTag("titlebar_nametag_chip"),
            )

            Spacer(modifier = Modifier.width(4.dp))

            // Desktop window chrome controls (Minimize pill / Maximize frame / Close menu)
            WindowControlButton(
                icon = Icons.Rounded.Remove,
                contentDescription = "Toggle R-SHIFT pill",
                onClick = onMinimize,
            )
            WindowControlButton(
                icon = Icons.Rounded.CropSquare,
                contentDescription = "Toggle window frame",
                onClick = onToggleMaximize,
            )
            WindowControlButton(
                icon = Icons.Rounded.Close,
                contentDescription = "Close active menu",
                isClose = true,
                onClick = onClose,
            )
        }
    }
}

@Composable
private fun WindowControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isClose: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (isClose) CoralError.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun WindowsLeftSidebar(
    state: LauncherUiState,
    selectedTab: LauncherTab,
    onSelectTab: (LauncherTab) -> Unit,
    onOpenHud: () -> Unit,
    onOpenRShift: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(138.dp)
            .fillMaxHeight(),
        color = Color(0xEB0A1120),
        border = BorderStroke(0.8.dp, NavyOutline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "ONELAUNCHER",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
            LauncherTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        )
                        .border(
                            width = 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            else Color.Transparent,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 10.dp)
                        .testTag("sidebar_tab_${tab.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = tabIcon(tab, selected),
                        contentDescription = tab.label,
                        tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) IceWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))

            // Quick R-SHIFT OneConfig trigger button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenRShift)
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(EmeraldActive)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "R-SHIFT GUI",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 9.5.sp,
                )
            }

            // Account / Profile chip docked at bottom (OneLauncher style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0E1728))
                    .border(1.dp, NavyOutline, RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenHud)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.prefs.customNametag,
                        style = MaterialTheme.typography.labelMedium,
                        color = IceWhite,
                        maxLines = 1,
                    )
                    Text(
                        text = state.prefs.activeProfile.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

private fun tabIcon(tab: LauncherTab, selected: Boolean) = when (tab) {
    LauncherTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
    LauncherTab.CLUSTERS -> if (selected) Icons.Rounded.ViewAgenda else Icons.Outlined.ViewAgenda
    LauncherTab.BROWSER -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
    LauncherTab.HUD -> if (selected) Icons.Rounded.Layers else Icons.Outlined.Layers
    LauncherTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
}
