package com.example.overlay

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.BedrockHelper
import com.example.data.DeviceTelemetryMonitor
import com.example.data.DisplayModeHelper
import com.example.data.LauncherPreferencesRepository
import com.example.data.ModCatalog
import com.example.data.ModCategory
import com.example.data.OverlayPreferences
import com.example.data.TelemetrySnapshot
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class OverlayService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var repository: LauncherPreferencesRepository
    private lateinit var telemetryMonitor: DeviceTelemetryMonitor

    private var currentPrefs = OverlayPreferences()
    private var currentTelemetry = TelemetrySnapshot()
    private var selectedCategory = ModCategory.ALL
    private var activeConfigTab = OverlayConfigTab.MODS
    private var isMenuOpen = false
    private var sessionStartMs = 0L

    private var pillView: View? = null
    private var pillParams: WindowManager.LayoutParams? = null

    private var menuView: View? = null
    private var menuParams: WindowManager.LayoutParams? = null

    private var hudContainer: LinearLayout? = null
    private var hudParams: WindowManager.LayoutParams? = null

    private var watermarkView: View? = null
    private var watermarkParams: WindowManager.LayoutParams? = null

    private var bottomRightBrandView: View? = null
    private var bottomRightBrandParams: WindowManager.LayoutParams? = null

    private var crosshairView: CrosshairOverlayView? = null
    private var crosshairParams: WindowManager.LayoutParams? = null

    private val overlayType: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        repository = LauncherPreferencesRepository(applicationContext)
        sessionStartMs = System.currentTimeMillis()
        telemetryMonitor = DeviceTelemetryMonitor(applicationContext) { snapshot ->
            currentTelemetry = snapshot
            refreshHudLayer()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundSafely()
        OverlayStateBus.setRunning(true)

        if (pillView == null) {
            attachBaseLayers()
            telemetryMonitor.start()
            serviceScope.launch {
                repository.preferencesFlow.collectLatest { prefs ->
                    currentPrefs = prefs
                    syncPillView()
                    if (isMenuOpen) {
                        rebuildMenuView()
                    }
                    refreshHudLayer()
                    refreshWatermarkLayer()
                    refreshBottomRightBrandLayer()
                    refreshCrosshairLayer()
                    applyHighRefreshHint()
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        OverlayStateBus.setRunning(false)
        telemetryMonitor.stop()
        serviceScope.cancel()
        removeViewSafe(pillView)
        removeViewSafe(menuView)
        removeViewSafe(hudContainer)
        removeViewSafe(watermarkView)
        removeViewSafe(bottomRightBrandView)
        removeViewSafe(crosshairView)
        pillView = null
        menuView = null
        hudContainer = null
        watermarkView = null
        bottomRightBrandView = null
        crosshairView = null
    }

    private fun startForegroundSafely() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = getString(R.string.overlay_channel_desc)
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, OverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.overlay_notif_title))
            .setContentText(getString(R.string.overlay_notif_text))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.overlay_notif_stop), stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun attachBaseLayers() {
        // 1. Click-through HUD strip
        hudContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        hudParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = OverlayUiBuilder.dp(this@OverlayService, 12f)
            y = OverlayUiBuilder.dp(this@OverlayService, 40f)
        }
        addViewSafe(hudContainer, hudParams)

        // 2. Center click-through Crosshair
        crosshairView = CrosshairOverlayView(this)
        crosshairParams = WindowManager.LayoutParams(
            OverlayUiBuilder.dp(this, 64f),
            OverlayUiBuilder.dp(this, 64f),
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.CENTER
        }
        addViewSafe(crosshairView, crosshairParams)

        // 3. Draggable R-SHIFT pill trigger
        pillParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = currentPrefs.pillX
            y = currentPrefs.pillY
        }
        syncPillView()
        refreshHudLayer()
        refreshWatermarkLayer()
        refreshBottomRightBrandLayer()
        refreshCrosshairLayer()
        applyHighRefreshHint()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun syncPillView() {
        val old = pillView
        val params = pillParams ?: return
        val newPill = OverlayUiBuilder.buildRShiftPill(
            context = this,
            prefs = currentPrefs,
            isMenuOpen = isMenuOpen,
            activeCount = currentPrefs.enabledMods.size,
        )

        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var initialX = 0
        var initialY = 0
        var touchStartX = 0f
        var touchStartY = 0f
        var dragging = false

        newPill.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchStartX = event.rawX
                    touchStartY = event.rawY
                    dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (currentPrefs.lockPosition) return@setOnTouchListener true
                    val dx = (event.rawX - touchStartX).toInt()
                    val dy = (event.rawY - touchStartY).toInt()
                    if (!dragging && (abs(dx) > touchSlop || abs(dy) > touchSlop)) {
                        dragging = true
                    }
                    if (dragging) {
                        val metrics = resources.displayMetrics
                        val maxX = (metrics.widthPixels - v.width).coerceAtLeast(0)
                        val maxY = (metrics.heightPixels - v.height).coerceAtLeast(0)
                        params.x = (initialX + dx).coerceIn(0, maxX)
                        params.y = (initialY + dy).coerceIn(0, maxY)
                        updateViewSafe(v, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragging) {
                        toggleModMenu()
                    } else if (currentPrefs.snapToEdge) {
                        snapPillToEdge(v, params)
                    } else {
                        savePillPosition(params.x, params.y)
                    }
                    true
                }
                else -> false
            }
        }

        // Sync coordinates only if not currently dragging
        params.x = currentPrefs.pillX
        params.y = currentPrefs.pillY
        removeViewSafe(old)
        pillView = newPill
        addViewSafe(newPill, params)
    }

    private fun snapPillToEdge(view: View, params: WindowManager.LayoutParams) {
        val metrics = resources.displayMetrics
        val margin = OverlayUiBuilder.dp(this, 8f)
        val midX = metrics.widthPixels / 2
        val targetX = if (params.x + view.width / 2 < midX) {
            margin
        } else {
            (metrics.widthPixels - view.width - margin).coerceAtLeast(margin)
        }
        val startX = params.x
        ValueAnimator.ofInt(startX, targetX).apply {
            duration = 180L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                params.x = anim.animatedValue as Int
                updateViewSafe(view, params)
            }
            start()
        }
        savePillPosition(targetX, params.y)
    }

    private fun savePillPosition(x: Int, y: Int) {
        serviceScope.launch {
            repository.setPillPosition(x, y)
        }
    }

    private fun toggleModMenu() {
        isMenuOpen = !isMenuOpen
        syncPillView()
        if (isMenuOpen) {
            rebuildMenuView()
        } else {
            removeViewSafe(menuView)
            menuView = null
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun rebuildMenuView() {
        val existingParams = menuParams ?: WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            val metrics = resources.displayMetrics
            x = ((metrics.widthPixels - OverlayUiBuilder.dp(this@OverlayService, 468f)) / 2)
                .coerceAtLeast(16)
            y = OverlayUiBuilder.dp(this@OverlayService, 44f)
        }.also { menuParams = it }

        val refs = OverlayUiBuilder.buildModMenuPanel(
            context = this,
            prefs = currentPrefs,
            activeTab = activeConfigTab,
            selectedCategory = selectedCategory,
            maxRefreshRateHz = DisplayModeHelper.getMaxRefreshRateHz(this),
            onSelectConfigTab = { tab ->
                activeConfigTab = tab
                rebuildMenuView()
            },
            onSelectCategory = { cat ->
                selectedCategory = cat
                rebuildMenuView()
            },
            onToggleMod = { id, enabled ->
                serviceScope.launch { repository.setModEnabled(id, enabled) }
            },
            onSelectProfile = { profile ->
                serviceScope.launch { repository.applyProfile(profile) }
            },
            onOpacityChanged = { opacity ->
                serviceScope.launch { repository.setPillOpacity(opacity) }
            },
            onCrosshairStyleChanged = { style ->
                serviceScope.launch { repository.setCrosshairStyle(style) }
            },
            onToggleNametagOverlay = { enabled ->
                serviceScope.launch { repository.setShowNametagInOverlay(enabled) }
            },
            onToggleWatermarkOverlay = { enabled ->
                serviceScope.launch { repository.setShowWatermarkInOverlay(enabled) }
            },
            onToggleBottomRightBrandText = { enabled ->
                serviceScope.launch { repository.setShowBottomRightBrandText(enabled) }
            },
            onToggleSnapToEdge = { enabled ->
                serviceScope.launch { repository.setSnapToEdge(enabled) }
            },
            onToggleLockPosition = { enabled ->
                serviceScope.launch { repository.setLockPosition(enabled) }
            },
            onSelectFpsMode = { mode ->
                serviceScope.launch { repository.setFpsTargetMode(mode) }
            },
            onCopyVsyncSnippet = {
                DisplayModeHelper.copyVsyncSnippet(this)
                Toast.makeText(this, "Copied gfx_vsync:0 & gfx_max_framerate:0", Toast.LENGTH_SHORT).show()
            },
            onLaunchMinecraft = {
                isMenuOpen = false
                removeViewSafe(menuView)
                menuView = null
                syncPillView()
                BedrockHelper.launchBedrock(this, currentPrefs.launchMode)
            },
            onCloseMenu = {
                isMenuOpen = false
                removeViewSafe(menuView)
                menuView = null
                syncPillView()
            },
            onStopService = { stopSelf() },
        )

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        refs.dragHandle.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = existingParams.x
                    startY = existingParams.y
                    touchX = event.rawX
                    touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val metrics = resources.displayMetrics
                    val maxX = (metrics.widthPixels - refs.root.width).coerceAtLeast(0)
                    val maxY = (metrics.heightPixels - refs.root.height).coerceAtLeast(0)
                    existingParams.x = (startX + (event.rawX - touchX).toInt()).coerceIn(0, maxX)
                    existingParams.y = (startY + (event.rawY - touchY).toInt()).coerceIn(0, maxY)
                    updateViewSafe(refs.root, existingParams)
                    true
                }
                else -> false
            }
        }

        removeViewSafe(menuView)
        menuView = refs.root
        addViewSafe(refs.root, existingParams)
    }

    private fun refreshHudLayer() {
        val container = hudContainer ?: return
        val enabled = currentPrefs.enabledMods
        val accentHex = currentPrefs.accent.brightHex
        container.removeAllViews()

        fun addBadge(label: String, value: String) {
            val badge = OverlayUiBuilder.buildHudBadge(this, label, value, accentHex)
            container.addView(
                badge,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply { marginEnd = OverlayUiBuilder.dp(this@OverlayService, 6f) }
            )
        }

        if (currentPrefs.showNametagInOverlay) {
            val tagPrefix = if (currentPrefs.nametagRank.badgeText.isNotEmpty()) {
                "${currentPrefs.nametagRank.badgeText} "
            } else ""
            addBadge(tagPrefix.ifEmpty { "TAG" }, currentPrefs.customNametag)
        }
        if (enabled.contains(ModCatalog.MOD_KEYBIND_BADGE)) {
            addBadge(currentPrefs.pillLabel.label, currentPrefs.activeProfile.label.substringBefore(" "))
        }
        if (enabled.contains(ModCatalog.MOD_FPS)) {
            val fpsText = if (currentTelemetry.fps > 0) "${currentTelemetry.fps}" else "--"
            addBadge("FPS", fpsText)
        }
        if (enabled.contains(ModCatalog.MOD_SESSION_TIMER)) {
            val elapsedSec = ((System.currentTimeMillis() - sessionStartMs) / 1000L).coerceAtLeast(0L)
            val mins = elapsedSec / 60L
            val secs = elapsedSec % 60L
            addBadge("TIME", String.format(Locale.US, "%02d:%02d", mins, secs))
        }
        if (enabled.contains(ModCatalog.MOD_BATTERY)) {
            val temp = String.format(Locale.US, "%.1f°", currentTelemetry.batteryTempC)
            val bolt = if (currentTelemetry.isCharging) "⚡" else ""
            addBadge("BAT", "${currentTelemetry.batteryPercent}%$bolt $temp")
        }
        if (enabled.contains(ModCatalog.MOD_MEMORY)) {
            val gb = currentTelemetry.usedRamMb / 1024f
            addBadge("RAM", String.format(Locale.US, "%.1fG", gb))
        }
        if (enabled.contains(ModCatalog.MOD_CLOCK)) {
            val pattern = if (currentPrefs.use24HourClock) "HH:mm" else "h:mm a"
            addBadge("CLK", SimpleDateFormat(pattern, Locale.getDefault()).format(Date()))
        }
        if (enabled.contains(ModCatalog.MOD_COMPASS) && currentTelemetry.hasCompassSensor) {
            addBadge("DIR", "${currentTelemetry.cardinal} ${currentTelemetry.headingDegrees}°")
        }

        container.visibility = if (container.childCount > 0) View.VISIBLE else View.GONE
    }

    private fun refreshWatermarkLayer() {
        val old = watermarkView
        if (!currentPrefs.showWatermarkInOverlay) {
            removeViewSafe(old)
            watermarkView = null
            return
        }
        val params = watermarkParams ?: WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = OverlayUiBuilder.dp(this@OverlayService, 12f)
            y = OverlayUiBuilder.dp(this@OverlayService, 40f)
        }.also { watermarkParams = it }

        val badge = OverlayUiBuilder.buildWatermarkBadge(
            context = this,
            prefs = currentPrefs,
            maxHz = DisplayModeHelper.getMaxRefreshRateHz(this),
        )
        removeViewSafe(old)
        watermarkView = badge
        addViewSafe(badge, params)
    }

    private fun refreshBottomRightBrandLayer() {
        val old = bottomRightBrandView
        if (!currentPrefs.showBottomRightBrandText) {
            removeViewSafe(old)
            bottomRightBrandView = null
            return
        }
        val params = bottomRightBrandParams ?: WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            x = OverlayUiBuilder.dp(this@OverlayService, 18f)
            y = OverlayUiBuilder.dp(this@OverlayService, 14f)
        }.also { bottomRightBrandParams = it }

        val brandText = OverlayUiBuilder.buildBottomRightBrandText(this, currentPrefs)
        removeViewSafe(old)
        bottomRightBrandView = brandText
        addViewSafe(brandText, params)
    }

    private fun applyHighRefreshHint() {
        val enabled = currentPrefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER)
        val pParams = pillParams
        val pView = pillView
        if (pParams != null && pView != null) {
            DisplayModeHelper.applyPreferredRefreshRate(pParams, this, enabled, currentPrefs.fpsTargetMode)
            updateViewSafe(pView, pParams)
        }
        val hParams = hudParams
        val hView = hudContainer
        if (hParams != null && hView != null) {
            DisplayModeHelper.applyPreferredRefreshRate(hParams, this, enabled, currentPrefs.fpsTargetMode)
            updateViewSafe(hView, hParams)
        }
    }

    private fun refreshCrosshairLayer() {
        val view = crosshairView ?: return
        val enabled = currentPrefs.enabledMods.contains(ModCatalog.MOD_CROSSHAIR)
        view.style = currentPrefs.crosshairStyle
        view.sizeDp = currentPrefs.crosshairSizeDp
        view.accentColor = currentPrefs.accent.brightHex
        view.visibility = if (enabled) View.VISIBLE else View.GONE
    }

    private fun addViewSafe(view: View?, params: WindowManager.LayoutParams?) {
        if (view == null || params == null) return
        runCatching { windowManager.addView(view, params) }
    }

    private fun updateViewSafe(view: View?, params: WindowManager.LayoutParams?) {
        if (view == null || params == null) return
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun removeViewSafe(view: View?) {
        if (view == null) return
        runCatching { windowManager.removeView(view) }
    }

    companion object {
        const val CHANNEL_ID = "oneclient_overlay_channel"
        const val NOTIFICATION_ID = 4201
        const val ACTION_STOP = "com.example.overlay.ACTION_STOP"

        fun start(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, OverlayService::class.java)
            context.stopService(intent)
        }
    }
}
