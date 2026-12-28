package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BedrockHelper
import com.example.data.BedrockStatus
import com.example.data.CrosshairStyle
import com.example.data.DeviceTelemetryMonitor
import com.example.data.DisplayModeHelper
import com.example.data.FpsTargetMode
import com.example.data.LaunchMode
import com.example.data.LaunchTarget
import com.example.data.LauncherPreferencesRepository
import com.example.data.LauncherTab
import com.example.data.ModCategory
import com.example.data.ModProfile
import com.example.data.NametagColor
import com.example.data.NametagRank
import com.example.data.OneClientAccent
import com.example.data.OverlayPreferences
import com.example.data.PillLabelStyle
import com.example.data.PolyThemeStyle
import com.example.data.TelemetrySnapshot
import com.example.overlay.OverlayService
import com.example.overlay.OverlayStateBus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val selectedTab: LauncherTab = LauncherTab.HOME,
    val selectedModCategory: ModCategory = ModCategory.ALL,
    val modSearchQuery: String = "",
    val prefs: OverlayPreferences = OverlayPreferences(),
    val bedrockStatus: BedrockStatus = BedrockStatus(),
    val canDrawOverlays: Boolean = false,
    val hasNotificationPermission: Boolean = true,
    val isOverlayServiceRunning: Boolean = false,
    val isInAppPreviewEnabled: Boolean = false,
    val isInAppMenuOpen: Boolean = false,
    val isHudEditorOpen: Boolean = false,
    val isRightShiftServiceEnabled: Boolean = false,
    val telemetry: TelemetrySnapshot = TelemetrySnapshot(),
    val activeLaunchAnimation: LaunchTarget? = null,
    val showWelcomeTour: Boolean = false,
    val supportedRefreshRatesHz: List<Int> = listOf(60),
    val maxRefreshRateHz: Int = 60,
)

sealed interface LauncherEvent {
    data class ShowMessage(val message: String) : LauncherEvent
    data object RequestOverlayPermission : LauncherEvent
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = LauncherPreferencesRepository(application.applicationContext)
    private val selectedTab = MutableStateFlow(LauncherTab.HOME)
    private val selectedModCategory = MutableStateFlow(ModCategory.ALL)
    private val modSearchQuery = MutableStateFlow("")
    private val bedrockStatus = MutableStateFlow(BedrockHelper.inspectBedrock(application))
    private val canDrawOverlays = MutableStateFlow(BedrockHelper.canDrawOverlays(application))
    private val hasNotifPerm = MutableStateFlow(BedrockHelper.hasNotificationPermission(application))
    private val inAppPreviewEnabled = MutableStateFlow(false)
    private val inAppMenuOpen = MutableStateFlow(false)
    private val hudEditorOpen = MutableStateFlow(false)
    private val rightShiftServiceEnabled = MutableStateFlow(BedrockHelper.isRightShiftServiceEnabled(application))
    private val telemetry = MutableStateFlow(TelemetrySnapshot())
    private val activeLaunchAnimation = MutableStateFlow<LaunchTarget?>(null)
    private val showWelcomeTour = MutableStateFlow(false)
    private var didCheckInitialTour = false

    private val _events = MutableSharedFlow<LauncherEvent>()
    val events: SharedFlow<LauncherEvent> = _events.asSharedFlow()

    private val telemetryMonitor = DeviceTelemetryMonitor(application) { snapshot ->
        telemetry.value = snapshot
    }

    init {
        viewModelScope.launch {
            repository.preferencesFlow.collect { prefs ->
                if (!didCheckInitialTour) {
                    didCheckInitialTour = true
                    if (!prefs.hasCompletedTour) {
                        showWelcomeTour.value = true
                    }
                }
            }
        }
    }

    private val supportedRates = DisplayModeHelper.getSupportedRefreshRatesHz(application)
    private val maxRateHz = supportedRates.maxOrNull() ?: 60

    val uiState: StateFlow<LauncherUiState> = combine(
        combine(
            selectedTab,
            selectedModCategory,
            modSearchQuery,
            repository.preferencesFlow,
            bedrockStatus,
            canDrawOverlays,
        ) { a -> a },
        combine(
            hasNotifPerm,
            OverlayStateBus.isRunning,
            inAppPreviewEnabled,
            inAppMenuOpen,
            hudEditorOpen,
            rightShiftServiceEnabled,
            telemetry,
            activeLaunchAnimation,
            showWelcomeTour,
        ) { b -> b },
    ) { first, second ->
        LauncherUiState(
            selectedTab = first[0] as LauncherTab,
            selectedModCategory = first[1] as ModCategory,
            modSearchQuery = first[2] as String,
            prefs = first[3] as OverlayPreferences,
            bedrockStatus = first[4] as BedrockStatus,
            canDrawOverlays = first[5] as Boolean,
            hasNotificationPermission = second[0] as Boolean,
            isOverlayServiceRunning = second[1] as Boolean,
            isInAppPreviewEnabled = second[2] as Boolean,
            isInAppMenuOpen = second[3] as Boolean,
            isHudEditorOpen = second[4] as Boolean,
            isRightShiftServiceEnabled = second[5] as Boolean,
            telemetry = second[6] as TelemetrySnapshot,
            activeLaunchAnimation = second[7] as LaunchTarget?,
            showWelcomeTour = second[8] as Boolean,
            supportedRefreshRatesHz = supportedRates,
            maxRefreshRateHz = maxRateHz,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(
            bedrockStatus = bedrockStatus.value,
            canDrawOverlays = canDrawOverlays.value,
            hasNotificationPermission = hasNotifPerm.value,
            isRightShiftServiceEnabled = rightShiftServiceEnabled.value,
            supportedRefreshRatesHz = supportedRates,
            maxRefreshRateHz = maxRateHz,
        ),
    )

    fun startTelemetry() {
        telemetryMonitor.start()
    }

    fun stopTelemetry() {
        telemetryMonitor.stop()
    }

    fun refreshSystemStatus() {
        val ctx = getApplication<Application>()
        bedrockStatus.value = BedrockHelper.inspectBedrock(ctx)
        canDrawOverlays.value = BedrockHelper.canDrawOverlays(ctx)
        hasNotifPerm.value = BedrockHelper.hasNotificationPermission(ctx)
        rightShiftServiceEnabled.value = BedrockHelper.isRightShiftServiceEnabled(ctx)
    }

    fun selectTab(tab: LauncherTab) {
        selectedTab.value = tab
    }

    fun selectModCategory(category: ModCategory) {
        selectedModCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        modSearchQuery.value = query
    }

    fun setInAppPreviewEnabled(enabled: Boolean) {
        inAppPreviewEnabled.value = enabled
        if (!enabled) inAppMenuOpen.value = false
    }

    fun setInAppMenuOpen(open: Boolean) {
        inAppMenuOpen.value = open
        if (open) hudEditorOpen.value = false
    }

    fun setHudEditorOpen(open: Boolean) {
        hudEditorOpen.value = open
        if (open) inAppMenuOpen.value = false
    }

    fun setShowFloatingPill(show: Boolean) {
        viewModelScope.launch { repository.setShowFloatingPill(show) }
    }

    fun setHudModulePosition(moduleKey: String, x: Float, y: Float) {
        viewModelScope.launch { repository.setHudModulePosition(moduleKey, x, y) }
    }

    fun resetHudModulePosition(moduleKey: String) {
        viewModelScope.launch { repository.resetHudModulePosition(moduleKey) }
    }

    fun resetAllHudPositions() {
        viewModelScope.launch {
            repository.resetAllHudPositions()
            _events.emit(LauncherEvent.ShowMessage("All HUD module positions reset"))
        }
    }

    fun setHudEditorSnap(enabled: Boolean) {
        viewModelScope.launch { repository.setHudEditorSnap(enabled) }
    }

    fun setHudScale(scale: Float) {
        viewModelScope.launch { repository.setHudScale(scale) }
    }

    fun openAccessibilitySettings() {
        runCatching {
            getApplication<Application>().startActivity(BedrockHelper.createAccessibilitySettingsIntent())
        }
    }

    fun toggleMod(modId: String, enabled: Boolean) {
        com.example.data.OneConfigNative.setModEnabled(modId, enabled)
        viewModelScope.launch { repository.setModEnabled(modId, enabled) }
    }

    fun applyProfile(profile: ModProfile) {
        com.example.data.OneConfigNative.applyProfile(profile)
        viewModelScope.launch {
            repository.applyProfile(profile)
            _events.emit(LauncherEvent.ShowMessage("${profile.label} profile applied"))
        }
    }

    fun setCrosshairStyle(style: CrosshairStyle) {
        viewModelScope.launch { repository.setCrosshairStyle(style) }
    }

    fun setCrosshairSize(sizeDp: Float) {
        viewModelScope.launch { repository.setCrosshairSize(sizeDp) }
    }

    fun setPillLabel(label: PillLabelStyle) {
        viewModelScope.launch { repository.setPillLabel(label) }
    }

    fun setPillOpacity(opacity: Float) {
        viewModelScope.launch { repository.setPillOpacity(opacity) }
    }

    fun setPillScale(scale: Float) {
        viewModelScope.launch { repository.setPillScale(scale) }
    }

    fun setSnapToEdge(enabled: Boolean) {
        viewModelScope.launch { repository.setSnapToEdge(enabled) }
    }

    fun setLockPosition(enabled: Boolean) {
        viewModelScope.launch { repository.setLockPosition(enabled) }
    }

    fun setAutoStartOverlay(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoStartOverlay(enabled) }
    }

    fun setUse24HourClock(enabled: Boolean) {
        viewModelScope.launch { repository.setUse24HourClock(enabled) }
    }

    fun setAccent(accent: OneClientAccent) {
        viewModelScope.launch { repository.setAccent(accent) }
    }

    fun setThemeStyle(style: PolyThemeStyle) {
        viewModelScope.launch { repository.setThemeStyle(style) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotion(enabled) }
    }

    fun completeWelcomeTour() {
        showWelcomeTour.value = false
        viewModelScope.launch { repository.setTourCompleted(true) }
    }

    fun replayWelcomeTour() {
        inAppMenuOpen.value = false
        selectedTab.value = LauncherTab.HOME
        showWelcomeTour.value = true
    }

    fun launchCluster(profile: ModProfile) {
        com.example.data.OneConfigNative.applyProfile(profile)
        viewModelScope.launch {
            repository.applyProfile(profile)
            startLaunchSequence(LaunchTarget.NORMAL)
        }
    }

    fun setLaunchMode(mode: LaunchMode) {
        viewModelScope.launch { repository.setLaunchMode(mode) }
    }

    fun setCustomNametag(name: String) {
        viewModelScope.launch { repository.setCustomNametag(name) }
    }

    fun setNametagRank(rank: NametagRank) {
        viewModelScope.launch { repository.setNametagRank(rank) }
    }

    fun setNametagColor(color: NametagColor) {
        viewModelScope.launch { repository.setNametagColor(color) }
    }

    fun setShowNametagInOverlay(enabled: Boolean) {
        viewModelScope.launch { repository.setShowNametagInOverlay(enabled) }
    }

    fun setShowWatermarkInOverlay(enabled: Boolean) {
        viewModelScope.launch { repository.setShowWatermarkInOverlay(enabled) }
    }

    fun setShowBottomRightBrandText(enabled: Boolean) {
        viewModelScope.launch { repository.setShowBottomRightBrandText(enabled) }
    }

    fun setFpsTargetMode(mode: FpsTargetMode) {
        viewModelScope.launch {
            repository.setFpsTargetMode(mode)
            _events.emit(LauncherEvent.ShowMessage("Overlay refresh hint set to ${mode.label}"))
        }
    }

    fun copyVsyncSnippet() {
        DisplayModeHelper.copyVsyncSnippet(getApplication())
        viewModelScope.launch {
            _events.emit(LauncherEvent.ShowMessage("Copied gfx_vsync:0 & gfx_max_framerate:0"))
        }
    }

    fun setSelectedServer(name: String, host: String, port: Int) {
        viewModelScope.launch { repository.setSelectedServer(name, host, port) }
    }

    fun joinOfficialServer(name: String, host: String, port: Int) {
        viewModelScope.launch {
            repository.setSelectedServer(name, host, port)
            startLaunchSequence(LaunchTarget.MULTIPLAYER)
        }
    }

    fun resetPillPosition() {
        viewModelScope.launch {
            repository.resetPillPosition()
            _events.emit(LauncherEvent.ShowMessage("R-SHIFT pill position reset"))
        }
    }

    fun toggleSystemOverlay() {
        val ctx = getApplication<Application>()
        refreshSystemStatus()
        if (OverlayStateBus.isRunning.value) {
            OverlayService.stop(ctx)
            viewModelScope.launch { _events.emit(LauncherEvent.ShowMessage("Floating R-SHIFT overlay stopped")) }
            return
        }
        if (!BedrockHelper.canDrawOverlays(ctx)) {
            viewModelScope.launch { _events.emit(LauncherEvent.RequestOverlayPermission) }
            return
        }
        OverlayService.start(ctx)
        viewModelScope.launch { _events.emit(LauncherEvent.ShowMessage("R-SHIFT overlay active over screen")) }
    }

    fun startLaunchSequence(target: LaunchTarget) {
        inAppMenuOpen.value = false
        activeLaunchAnimation.value = target
    }

    fun cancelLaunchSequence() {
        activeLaunchAnimation.value = null
    }

    fun completeLaunchSequence(target: LaunchTarget) {
        activeLaunchAnimation.value = null
        val ctx = getApplication<Application>()
        val state = uiState.value
        refreshSystemStatus()

        if (state.prefs.autoStartOverlayOnLaunch &&
            BedrockHelper.canDrawOverlays(ctx) &&
            !OverlayStateBus.isRunning.value
        ) {
            OverlayService.start(ctx)
        }

        if (!bedrockStatus.value.isInstalled) {
            viewModelScope.launch {
                val modeLabel = if (target == LaunchTarget.MULTIPLAYER) "multiplayer server" else "Singleplayer"
                _events.emit(LauncherEvent.ShowMessage("Bedrock not installed — opening Play Store ($modeLabel ready)"))
            }
            BedrockHelper.openPlayStore(ctx)
            return
        }

        val launched = if (target == LaunchTarget.MULTIPLAYER) {
            BedrockHelper.launchMultiplayerServer(
                context = ctx,
                name = state.prefs.selectedServerName,
                host = state.prefs.selectedServerHost,
                port = state.prefs.selectedServerPort,
            )
        } else {
            BedrockHelper.launchBedrock(ctx, state.prefs.launchMode)
        }

        viewModelScope.launch {
            if (launched) {
                repository.recordLaunchTimestamp()
                val label = when (target) {
                    LaunchTarget.MULTIPLAYER -> "Joining ${state.prefs.selectedServerName}…"
                    LaunchTarget.SINGLEPLAYER -> "Launching Singleplayer…"
                    LaunchTarget.NORMAL -> "Launching Minecraft Bedrock…"
                }
                _events.emit(LauncherEvent.ShowMessage(label))
            } else {
                _events.emit(LauncherEvent.ShowMessage("Could not launch Minecraft Bedrock"))
            }
        }
    }

    fun launchMinecraft() {
        startLaunchSequence(LaunchTarget.NORMAL)
    }

    fun openPlayStore() {
        BedrockHelper.openPlayStore(getApplication())
    }

    override fun onCleared() {
        super.onCleared()
        telemetryMonitor.stop()
    }
}
