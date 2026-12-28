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
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.BedrockHelper
import com.example.data.DeviceTelemetryMonitor
import com.example.data.DisplayModeHelper
import com.example.data.HudLayoutDefaults
import com.example.data.LauncherPreferencesRepository
import com.example.data.ModCatalog
import com.example.data.ModCategory
import com.example.data.OverlayPreferences
import com.example.data.TelemetrySnapshot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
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
    private var searchQuery = ""
    private var configuringModId: String? = null

    private var isMenuOpen = false
    private var isHudEditorOpen = false
    private var selectedHudKey: String? = null
    private var menuAcceptsInputFocus = false
    private var sessionStartMs = 0L
    private var isInitialized = false

    private var pillView: View? = null
    private var pillParams: WindowManager.LayoutParams? = null

    private var menuView: View? = null
    private var menuParams: WindowManager.LayoutParams? = null

    private var gridGuideView: HudGridGuideView? = null
    private var gridGuideParams: WindowManager.LayoutParams? = null

    private var editorToolbarView: View? = null
    private var editorToolbarParams: WindowManager.LayoutParams? = null

    private val hudViews = LinkedHashMap<String, View>()
    private val hudParamsMap = LinkedHashMap<String, WindowManager.LayoutParams>()

    private var watermarkView: View? = null
    private var watermarkParams: WindowManager.LayoutParams? = null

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
            if (!isHudEditorOpen) {
                refreshHudModules()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_CLOSE_OVERLAY_UI -> {
                if (isHudEditorOpen) setHudEditorOpen(false)
                if (isMenuOpen) setMenuOpen(false)
                return START_STICKY
            }
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundSafely()
        OverlayStateBus.setRunning(true)

        if (!isInitialized) {
            isInitialized = true
            attachBaseLayers()
            telemetryMonitor.start()
            serviceScope.launch {
                repository.preferencesFlow.collectLatest { prefs ->
                    currentPrefs = prefs
                    syncPillView()
                    if (isMenuOpen) rebuildMenuView()
                    refreshHudModules()
                    if (isHudEditorOpen) rebuildEditorToolbar()
                    refreshWatermarkLayer()
                    refreshCrosshairLayer()
                    applyHighRefreshHint()
                    applyVisibilityForForeground()
                }
            }
            serviceScope.launch {
                OverlayStateBus.isLauncherForeground.collectLatest { inLauncher ->
                    if (inLauncher) {
                        if (isHudEditorOpen) setHudEditorOpen(false)
                        if (isMenuOpen) setMenuOpen(false)
                    }
                    applyVisibilityForForeground()
                }
            }
        }

        when (intent?.action) {
            ACTION_TOGGLE_MENU -> {
                if (isHudEditorOpen) {
                    setHudEditorOpen(false)
                } else {
                    setMenuOpen(!isMenuOpen)
                }
            }
            ACTION_OPEN_HUD_EDITOR -> {
                setMenuOpen(false)
                setHudEditorOpen(true)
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
        removeViewSafe(gridGuideView)
        removeViewSafe(editorToolbarView)
        removeViewSafe(watermarkView)
        removeViewSafe(crosshairView)
        clearAllHudModules()
        pillView = null
        menuView = null
        gridGuideView = null
        editorToolbarView = null
        watermarkView = null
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
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val toggleMenuIntent = PendingIntent.getService(
            this, 2,
            Intent(this, OverlayService::class.java).apply { action = ACTION_TOGGLE_MENU },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val hudEditorIntent = PendingIntent.getService(
            this, 3,
            Intent(this, OverlayService::class.java).apply { action = ACTION_OPEN_HUD_EDITOR },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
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
            .addAction(0, "OneConfig", toggleMenuIntent)
            .addAction(0, getString(R.string.overlay_notif_hud_editor), hudEditorIntent)
            .addAction(0, getString(R.string.overlay_notif_stop), stopIntent)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun attachBaseLayers() {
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

        syncPillView()
        refreshHudModules()
        refreshWatermarkLayer()
        refreshCrosshairLayer()
        applyHighRefreshHint()
        applyVisibilityForForeground()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun syncPillView() {
        val old = pillView
        if (!currentPrefs.showFloatingPill) {
            removeViewSafe(old)
            pillView = null
            return
        }
        val params = pillParams ?: WindowManager.LayoutParams(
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
        }.also { pillParams = it }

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
                    if (!dragging && (abs(dx) > touchSlop || abs(dy) > touchSlop)) dragging = true
                    if (dragging) {
                        val metrics = resources.displayMetrics
                        params.x = (initialX + dx).coerceIn(0, (metrics.widthPixels - v.width).coerceAtLeast(0))
                        params.y = (initialY + dy).coerceIn(0, (metrics.heightPixels - v.height).coerceAtLeast(0))
                        updateViewSafe(v, params)
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!dragging) {
                        setMenuOpen(!isMenuOpen)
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

        params.x = currentPrefs.pillX
        params.y = currentPrefs.pillY
        removeViewSafe(old)
        pillView = newPill
        addViewSafe(newPill, params)
    }

    private fun snapPillToEdge(view: View, params: WindowManager.LayoutParams) {
        val metrics = resources.displayMetrics
        val margin = OverlayUiBuilder.dp(this, 8f)
        val targetX = if (params.x + view.width / 2 < metrics.widthPixels / 2) margin
        else (metrics.widthPixels - view.width - margin).coerceAtLeast(margin)
        ValueAnimator.ofInt(params.x, targetX).apply {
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
        serviceScope.launch { repository.setPillPosition(x, y) }
    }

    private fun setMenuOpen(open: Boolean) {
        isMenuOpen = open
        if (!open) {
            menuAcceptsInputFocus = false
            configuringModId = null
        }
        OverlayStateBus.setMenuOrEditorOpen(isMenuOpen || isHudEditorOpen)
        syncPillView()
        if (isMenuOpen && !OverlayStateBus.isLauncherForeground.value) {
            rebuildMenuView()
        } else {
            removeViewSafe(menuView)
            menuView = null
        }
    }

    private fun setHudEditorOpen(open: Boolean) {
        isHudEditorOpen = open
        if (!open) selectedHudKey = null
        OverlayStateBus.setMenuOrEditorOpen(isMenuOpen || isHudEditorOpen)

        if (open && !OverlayStateBus.isLauncherForeground.value) {
            attachGridGuide()
            refreshHudModules()
            rebuildEditorToolbar()
        } else {
            removeViewSafe(gridGuideView)
            gridGuideView = null
            removeViewSafe(editorToolbarView)
            editorToolbarView = null
            refreshHudModules()
        }
        applyVisibilityForForeground()
    }

    private fun attachGridGuide() {
        removeViewSafe(gridGuideView)
        val guide = HudGridGuideView(this).apply {
            accentColor = currentPrefs.accent.brightHex
            showGrid = currentPrefs.hudEditorSnap
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )
        gridGuideView = guide
        gridGuideParams = params
        addViewSafe(guide, params)
    }

    private fun rebuildEditorToolbar() {
        if (!isHudEditorOpen) return
        val old = editorToolbarView
        val toolbar = OverlayHudBuilder.buildHudEditorToolbar(
            context = this,
            prefs = currentPrefs,
            selectedKey = selectedHudKey,
            onToggleSnap = {
                serviceScope.launch { repository.setHudEditorSnap(!currentPrefs.hudEditorSnap) }
            },
            onResetSelected = {
                val key = selectedHudKey ?: return@buildHudEditorToolbar
                serviceScope.launch { repository.resetHudModulePosition(key) }
            },
            onResetAll = {
                serviceScope.launch { repository.resetAllHudPositions() }
            },
            onDone = { setHudEditorOpen(false) },
        )
        val params = editorToolbarParams ?: WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = OverlayUiBuilder.dp(this@OverlayService, 18f)
        }.also { editorToolbarParams = it }

        removeViewSafe(old)
        editorToolbarView = toolbar
        addViewSafe(toolbar, params)
        gridGuideView?.showGrid = currentPrefs.hudEditorSnap
        gridGuideView?.accentColor = currentPrefs.accent.brightHex
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun refreshHudModules() {
        val activeKeys = OverlayHudBuilder.getActiveHudKeys(currentPrefs, currentTelemetry)
        val metrics = resources.displayMetrics
        val screenW = metrics.widthPixels.coerceAtLeast(1)
        val screenH = metrics.heightPixels.coerceAtLeast(1)

        // Remove stale views
        val staleKeys = hudViews.keys.filter { it !in activeKeys }
        staleKeys.forEach { key ->
            removeViewSafe(hudViews.remove(key))
            hudParamsMap.remove(key)
        }

        val hideInLauncher = OverlayStateBus.isLauncherForeground.value
        val flags = if (isHudEditorOpen) {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        } else {
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
        }

        activeKeys.forEach { key ->
            val pos = currentPrefs.hudModulePositions[key] ?: HudLayoutDefaults.defaults[key] ?: return@forEach
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType,
                flags,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = (pos.x * screenW).toInt().coerceIn(0, screenW - 24)
                y = (pos.y * screenH).toInt().coerceIn(0, screenH - 24)
            }

            val view = OverlayHudBuilder.buildHudModuleView(
                context = this,
                key = key,
                prefs = currentPrefs,
                telemetry = currentTelemetry,
                sessionStartMs = sessionStartMs,
                editorMode = isHudEditorOpen,
                selected = isHudEditorOpen && key == selectedHudKey,
            ).apply {
                visibility = if (hideInLauncher) View.GONE else View.VISIBLE
            }

            if (isHudEditorOpen) {
                val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
                var startX = 0
                var startY = 0
                var rawStartX = 0f
                var rawStartY = 0f
                var moved = false
                view.setOnTouchListener { v, event ->
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            startX = params.x
                            startY = params.y
                            rawStartX = event.rawX
                            rawStartY = event.rawY
                            moved = false
                            if (selectedHudKey != key) {
                                selectedHudKey = key
                                rebuildEditorToolbar()
                            }
                            true
                        }
                        MotionEvent.ACTION_MOVE -> {
                            val dx = (event.rawX - rawStartX).toInt()
                            val dy = (event.rawY - rawStartY).toInt()
                            if (!moved && (abs(dx) > touchSlop || abs(dy) > touchSlop)) moved = true
                            if (moved) {
                                val maxX = (screenW - v.width).coerceAtLeast(0)
                                val maxY = (screenH - v.height).coerceAtLeast(0)
                                var nx = (startX + dx).coerceIn(0, maxX)
                                var ny = (startY + dy).coerceIn(0, maxY)
                                var snappedX = false
                                var snappedY = false
                                if (currentPrefs.hudEditorSnap) {
                                    val snapPx = OverlayUiBuilder.dp(this@OverlayService, 14f)
                                    val centerXTarget = (screenW - v.width) / 2
                                    val centerYTarget = (screenH - v.height) / 2
                                    if (abs(nx - centerXTarget) <= snapPx) {
                                        nx = centerXTarget
                                        snappedX = true
                                    }
                                    if (abs(ny - centerYTarget) <= snapPx) {
                                        ny = centerYTarget
                                        snappedY = true
                                    }
                                }
                                gridGuideView?.snapCenterX = snappedX
                                gridGuideView?.snapCenterY = snappedY
                                params.x = nx
                                params.y = ny
                                updateViewSafe(v, params)
                            }
                            true
                        }
                        MotionEvent.ACTION_UP -> {
                            gridGuideView?.snapCenterX = false
                            gridGuideView?.snapCenterY = false
                            if (moved) {
                                val normX = (params.x.toFloat() / screenW.toFloat()).coerceIn(0f, 0.96f)
                                val normY = (params.y.toFloat() / screenH.toFloat()).coerceIn(0f, 0.95f)
                                serviceScope.launch { repository.setHudModulePosition(key, normX, normY) }
                            } else {
                                refreshHudModules()
                            }
                            true
                        }
                        else -> false
                    }
                }
            }

            val oldView = hudViews.put(key, view)
            hudParamsMap[key] = params
            removeViewSafe(oldView)
            addViewSafe(view, params)
        }
    }

    private fun clearAllHudModules() {
        hudViews.values.forEach { removeViewSafe(it) }
        hudViews.clear()
        hudParamsMap.clear()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun rebuildMenuView() {
        val focusFlag = if (menuAcceptsInputFocus) 0 else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        val existingParams = menuParams ?: WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            focusFlag or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            val metrics = resources.displayMetrics
            x = ((metrics.widthPixels - OverlayUiBuilder.dp(this@OverlayService, 650f)) / 2).coerceAtLeast(16)
            y = OverlayUiBuilder.dp(this@OverlayService, 24f)
        }.also { menuParams = it }
        existingParams.flags = focusFlag or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN

        val refs = OverlayUiBuilder.buildModMenuPanel(
            context = this,
            prefs = currentPrefs,
            activeTab = activeConfigTab,
            selectedCategory = selectedCategory,
            searchQuery = searchQuery,
            configuringModId = configuringModId,
            maxRefreshRateHz = DisplayModeHelper.getMaxRefreshRateHz(this),
            onSelectConfigTab = { tab ->
                activeConfigTab = tab
                configuringModId = null
                rebuildMenuView()
            },
            onSelectCategory = { cat ->
                selectedCategory = cat
                rebuildMenuView()
            },
            onSearchChanged = { q ->
                searchQuery = q
                rebuildMenuView()
            },
            onSearchFocusRequested = {
                if (!menuAcceptsInputFocus) {
                    menuAcceptsInputFocus = true
                    existingParams.flags = WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    menuView?.let { updateViewSafe(it, existingParams) }
                }
            },
            onOpenModConfig = { modId ->
                configuringModId = modId
                rebuildMenuView()
            },
            onToggleMod = { id, enabled -> serviceScope.launch { repository.setModEnabled(id, enabled) } },
            onSelectProfile = { profile -> serviceScope.launch { repository.applyProfile(profile) } },
            onOpacityChanged = { opacity -> serviceScope.launch { repository.setPillOpacity(opacity) } },
            onHudScaleChanged = { scale -> serviceScope.launch { repository.setHudScale(scale) } },
            onCrosshairStyleChanged = { style -> serviceScope.launch { repository.setCrosshairStyle(style) } },
            onCrosshairSizeChanged = { size -> serviceScope.launch { repository.setCrosshairSize(size) } },
            onToggleNametagOverlay = { enabled -> serviceScope.launch { repository.setShowNametagInOverlay(enabled) } },
            onToggleWatermarkOverlay = { enabled -> serviceScope.launch { repository.setShowWatermarkInOverlay(enabled) } },
            onToggleBottomRightBrandText = { enabled -> serviceScope.launch { repository.setShowBottomRightBrandText(enabled) } },
            onToggleFloatingPill = { enabled -> serviceScope.launch { repository.setShowFloatingPill(enabled) } },
            onToggle24HourClock = { enabled -> serviceScope.launch { repository.setUse24HourClock(enabled) } },
            onToggleSnapToEdge = { enabled -> serviceScope.launch { repository.setSnapToEdge(enabled) } },
            onToggleLockPosition = { enabled -> serviceScope.launch { repository.setLockPosition(enabled) } },
            onSelectAccent = { accent -> serviceScope.launch { repository.setAccent(accent) } },
            onSelectThemeStyle = { style -> serviceScope.launch { repository.setThemeStyle(style) } },
            onSelectFpsMode = { mode -> serviceScope.launch { repository.setFpsTargetMode(mode) } },
            onCopyVsyncSnippet = {
                DisplayModeHelper.copyVsyncSnippet(this)
                Toast.makeText(this, "Copied gfx_vsync:0 & gfx_max_framerate:0", Toast.LENGTH_SHORT).show()
            },
            onOpenHudEditor = {
                setMenuOpen(false)
                setHudEditorOpen(true)
            },
            onResetAllHudPositions = {
                serviceScope.launch { repository.resetAllHudPositions() }
                Toast.makeText(this, "HUD positions reset", Toast.LENGTH_SHORT).show()
            },
            onLaunchMinecraft = {
                setMenuOpen(false)
                BedrockHelper.launchBedrock(this, currentPrefs.launchMode)
            },
            onCloseMenu = { setMenuOpen(false) },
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
                    existingParams.x = (startX + (event.rawX - touchX).toInt()).coerceIn(0, (metrics.widthPixels - refs.root.width).coerceAtLeast(0))
                    existingParams.y = (startY + (event.rawY - touchY).toInt()).coerceIn(0, (metrics.heightPixels - refs.root.height).coerceAtLeast(0))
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
            y = OverlayUiBuilder.dp(this@OverlayService, 14f)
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

    private fun applyHighRefreshHint() {
        val enabled = currentPrefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER)
        val pParams = pillParams
        val pView = pillView
        if (pParams != null && pView != null) {
            DisplayModeHelper.applyPreferredRefreshRate(pParams, this, enabled, currentPrefs.fpsTargetMode)
            updateViewSafe(pView, pParams)
        }
        hudViews.forEach { (key, view) ->
            val hp = hudParamsMap[key] ?: return@forEach
            DisplayModeHelper.applyPreferredRefreshRate(hp, this, enabled, currentPrefs.fpsTargetMode)
            updateViewSafe(view, hp)
        }
    }

    private fun applyVisibilityForForeground() {
        val hideInLauncher = OverlayStateBus.isLauncherForeground.value
        val vis = if (hideInLauncher) View.GONE else View.VISIBLE
        pillView?.visibility = if (hideInLauncher || !currentPrefs.showFloatingPill) View.GONE else View.VISIBLE
        watermarkView?.visibility = if (hideInLauncher || !currentPrefs.showWatermarkInOverlay) View.GONE else View.VISIBLE
        hudViews.values.forEach { it.visibility = vis }
        crosshairView?.visibility = if (hideInLauncher || !currentPrefs.enabledMods.contains(ModCatalog.MOD_CROSSHAIR)) View.GONE else View.VISIBLE
        gridGuideView?.visibility = if (hideInLauncher || !isHudEditorOpen) View.GONE else View.VISIBLE
        editorToolbarView?.visibility = if (hideInLauncher || !isHudEditorOpen) View.GONE else View.VISIBLE
        menuView?.visibility = if (hideInLauncher || !isMenuOpen) View.GONE else View.VISIBLE
    }

    private fun refreshCrosshairLayer() {
        val view = crosshairView ?: return
        val enabled = currentPrefs.enabledMods.contains(ModCatalog.MOD_CROSSHAIR)
        view.style = currentPrefs.crosshairStyle
        view.sizeDp = currentPrefs.crosshairSizeDp
        view.accentColor = currentPrefs.accent.brightHex
        view.visibility = if (enabled && !OverlayStateBus.isLauncherForeground.value) View.VISIBLE else View.GONE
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
        const val ACTION_TOGGLE_MENU = "com.example.overlay.ACTION_TOGGLE_MENU"
        const val ACTION_OPEN_HUD_EDITOR = "com.example.overlay.ACTION_OPEN_HUD_EDITOR"
        const val ACTION_CLOSE_OVERLAY_UI = "com.example.overlay.ACTION_CLOSE_OVERLAY_UI"

        fun start(context: Context) {
            sendAction(context, null)
        }

        fun toggleMenu(context: Context) {
            sendAction(context, ACTION_TOGGLE_MENU)
        }

        fun openHudEditor(context: Context) {
            sendAction(context, ACTION_OPEN_HUD_EDITOR)
        }

        fun closeOverlayUi(context: Context) {
            sendAction(context, ACTION_CLOSE_OVERLAY_UI)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, OverlayService::class.java))
        }

        private fun sendAction(context: Context, action: String?) {
            val intent = Intent(context, OverlayService::class.java).apply {
                if (action != null) this.action = action
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }
}
