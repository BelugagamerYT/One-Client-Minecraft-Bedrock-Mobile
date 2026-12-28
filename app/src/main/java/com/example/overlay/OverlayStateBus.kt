package com.example.overlay

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

object OverlayStateBus {
    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _isLauncherForeground = MutableStateFlow(true)
    val isLauncherForeground: StateFlow<Boolean> = _isLauncherForeground.asStateFlow()

    private val _isMenuOrEditorOpen = MutableStateFlow(false)
    val isMenuOrEditorOpen: StateFlow<Boolean> = _isMenuOrEditorOpen.asStateFlow()

    private val _isKeybindServiceEnabled = MutableStateFlow(false)
    val isKeybindServiceEnabled: StateFlow<Boolean> = _isKeybindServiceEnabled.asStateFlow()

    private val _sessionStartMs = MutableStateFlow(0L)
    val sessionStartMs: StateFlow<Long> = _sessionStartMs.asStateFlow()

    private val _rightShiftEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val rightShiftEvents: SharedFlow<Unit> = _rightShiftEvents.asSharedFlow()

    private val _escapeEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val escapeEvents: SharedFlow<Unit> = _escapeEvents.asSharedFlow()

    fun setRunning(running: Boolean) {
        _isRunning.value = running
        _sessionStartMs.value = if (running) System.currentTimeMillis() else 0L
        if (!running) _isMenuOrEditorOpen.value = false
    }

    fun setLauncherForeground(foreground: Boolean) {
        _isLauncherForeground.value = foreground
    }

    fun setMenuOrEditorOpen(open: Boolean) {
        _isMenuOrEditorOpen.value = open
    }

    fun setKeybindServiceEnabled(enabled: Boolean) {
        _isKeybindServiceEnabled.value = enabled
    }

    fun emitRightShiftPressed() {
        _rightShiftEvents.tryEmit(Unit)
    }

    fun emitEscapePressed() {
        _escapeEvents.tryEmit(Unit)
    }
}
