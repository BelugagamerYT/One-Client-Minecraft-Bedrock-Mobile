package com.example.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.R
import com.example.data.HudLayoutDefaults
import com.example.data.HudModuleKeys
import com.example.data.ModCatalog
import com.example.data.OverlayPreferences
import com.example.data.TelemetrySnapshot
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Builds individual draggable HUD module views for both normal click-through
 * gameplay rendering and interactive drag-and-snap HUD Editor mode.
 */
object OverlayHudBuilder {

    fun getActiveHudKeys(prefs: OverlayPreferences, telemetry: TelemetrySnapshot): List<String> {
        val enabled = prefs.enabledMods
        val keys = mutableListOf<String>()
        if (prefs.showNametagInOverlay) keys.add(HudModuleKeys.NAMETAG)
        if (enabled.contains(ModCatalog.MOD_KEYBIND_BADGE)) keys.add(HudModuleKeys.KEYBIND_BADGE)
        if (enabled.contains(ModCatalog.MOD_FPS)) keys.add(HudModuleKeys.FPS)
        if (enabled.contains(ModCatalog.MOD_PING)) keys.add(HudModuleKeys.PING)
        if (enabled.contains(ModCatalog.MOD_CPS)) keys.add(HudModuleKeys.CPS)
        if (enabled.contains(ModCatalog.MOD_SESSION_TIMER)) keys.add(HudModuleKeys.SESSION_TIMER)
        if (enabled.contains(ModCatalog.MOD_BATTERY)) keys.add(HudModuleKeys.BATTERY)
        if (enabled.contains(ModCatalog.MOD_MEMORY)) keys.add(HudModuleKeys.MEMORY)
        if (enabled.contains(ModCatalog.MOD_CLOCK)) keys.add(HudModuleKeys.CLOCK)
        if (enabled.contains(ModCatalog.MOD_COMPASS) && telemetry.hasCompassSensor) keys.add(HudModuleKeys.COMPASS)
        if (enabled.contains(ModCatalog.MOD_KEYSTROKES)) keys.add(HudModuleKeys.KEYSTROKES)
        if (enabled.contains(ModCatalog.MOD_ARMOR)) keys.add(HudModuleKeys.ARMOR)
        if (enabled.contains(ModCatalog.MOD_REACH)) keys.add(HudModuleKeys.REACH)
        if (enabled.contains(ModCatalog.MOD_COMBO)) keys.add(HudModuleKeys.COMBO)
        if (prefs.showBottomRightBrandText) keys.add(HudModuleKeys.BRAND_TEXT)
        return keys
    }

    fun buildHudModuleView(
        context: Context,
        key: String,
        prefs: OverlayPreferences,
        telemetry: TelemetrySnapshot,
        sessionStartMs: Long,
        editorMode: Boolean,
        selected: Boolean,
    ): View {
        val scale = prefs.hudScale.coerceIn(0.75f, 1.45f)
        val accentBright = prefs.accent.brightHex
        val accentSolid = prefs.accent.primaryHex

        val inner: View = when (key) {
            HudModuleKeys.NAMETAG -> {
                val prefix = if (prefs.nametagRank.badgeText.isNotEmpty()) prefs.nametagRank.badgeText else "TAG"
                buildChip(context, prefix, prefs.customNametag, prefs.nametagRank.badgeHex, prefs.nametagColor.hex, scale)
            }
            HudModuleKeys.BRAND_TEXT -> buildBrandWordmark(context, prefs, scale)
            HudModuleKeys.FPS -> {
                val value = if (telemetry.fps > 0) "${telemetry.fps}" else "--"
                buildChip(context, "FPS", value, accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            }
            HudModuleKeys.PING -> buildChip(context, "PING", "24ms", accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            HudModuleKeys.CPS -> buildChip(context, "CPS", "0 | 0", accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            HudModuleKeys.SESSION_TIMER -> {
                val elapsedSec = ((System.currentTimeMillis() - sessionStartMs) / 1000L).coerceAtLeast(0L)
                val formatted = String.format(Locale.US, "%02d:%02d", elapsedSec / 60L, elapsedSec % 60L)
                buildChip(context, "TIME", formatted, accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            }
            HudModuleKeys.BATTERY -> {
                val bolt = if (telemetry.isCharging) "⚡" else ""
                val temp = String.format(Locale.US, "%.1f°", telemetry.batteryTempC)
                buildChip(context, "BAT", "${telemetry.batteryPercent}%$bolt $temp", accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            }
            HudModuleKeys.MEMORY -> {
                val gb = telemetry.usedRamMb / 1024f
                buildChip(context, "RAM", String.format(Locale.US, "%.1fG", gb), accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            }
            HudModuleKeys.CLOCK -> {
                val pattern = if (prefs.use24HourClock) "HH:mm" else "h:mm a"
                val timeStr = SimpleDateFormat(pattern, Locale.getDefault()).format(Date())
                buildChip(context, "CLK", timeStr, accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            }
            HudModuleKeys.COMPASS -> buildChip(
                context, "DIR", "${telemetry.cardinal} ${telemetry.headingDegrees}°", accentBright, OverlayUiBuilder.TEXT_WHITE, scale
            )
            HudModuleKeys.KEYBIND_BADGE -> buildChip(
                context, prefs.pillLabel.label, prefs.activeProfile.label.substringBefore(" "), accentBright, OverlayUiBuilder.TEXT_WHITE, scale
            )
            HudModuleKeys.KEYSTROKES -> buildKeystrokesWidget(context, accentBright, scale)
            HudModuleKeys.ARMOR -> buildArmorWidget(context, accentBright, scale)
            HudModuleKeys.REACH -> buildChip(context, "REACH", "3.00b", accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            HudModuleKeys.COMBO -> buildChip(context, "COMBO", "0", accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
            else -> buildChip(context, "MOD", key, accentBright, OverlayUiBuilder.TEXT_WHITE, scale)
        }

        if (!editorMode) {
            return inner
        }

        // Wrap with clear draggable highlight frame when HUD Editor mode is active
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = OverlayUiBuilder.dp(context, 9f).toFloat()
                setColor(if (selected) Color.argb(58, 59, 130, 246) else Color.argb(26, 255, 255, 255))
                setStroke(
                    OverlayUiBuilder.dp(context, if (selected) 2f else 1.2f),
                    if (selected) accentBright else Color.argb(145, 148, 179, 224),
                    OverlayUiBuilder.dp(context, 5f).toFloat(),
                    OverlayUiBuilder.dp(context, 3f).toFloat(),
                )
            }
            val p = OverlayUiBuilder.dp(context, 3f)
            setPadding(p, p, p, p)
            contentDescription = "Draggable ${HudLayoutDefaults.displayName(key)} HUD module"
            addView(inner)
            if (selected) {
                addView(TextView(context).apply {
                    text = HudLayoutDefaults.displayName(key).uppercase()
                    setTextColor(OverlayUiBuilder.TEXT_WHITE)
                    setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 7.5f)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    background = OverlayUiBuilder.roundedBox(accentSolid, radiusPx = OverlayUiBuilder.dp(context, 4f).toFloat())
                    setPadding(
                        OverlayUiBuilder.dp(context, 4f),
                        OverlayUiBuilder.dp(context, 1f),
                        OverlayUiBuilder.dp(context, 4f),
                        OverlayUiBuilder.dp(context, 1f),
                    )
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    topMargin = OverlayUiBuilder.dp(context, 2f)
                })
            }
        }
    }

    private fun buildChip(
        context: Context,
        label: String,
        value: String,
        labelColor: Int,
        valueColor: Int,
        scale: Float,
    ): View {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = OverlayUiBuilder.roundedBox(
                fillColor = 0xC20B0F1A.toInt(),
                strokeColor = 0x66344C78,
                strokeWidthPx = OverlayUiBuilder.dp(context, 0.9f),
                radiusPx = OverlayUiBuilder.dp(context, 7f * scale).toFloat(),
            )
            setPadding(
                OverlayUiBuilder.dp(context, 8f * scale),
                OverlayUiBuilder.dp(context, 4f * scale),
                OverlayUiBuilder.dp(context, 8f * scale),
                OverlayUiBuilder.dp(context, 4f * scale),
            )
        }
        row.addView(TextView(context).apply {
            text = label
            setTextColor(labelColor)
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 9f * scale)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        })
        row.addView(TextView(context).apply {
            text = " $value"
            setTextColor(valueColor)
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f * scale)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        })
        return row
    }

    private fun buildKeystrokesWidget(context: Context, accentBright: Int, scale: Float): View {
        fun keyCap(label: String, widthDp: Float, heightDp: Float = 24f): TextView = TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            setTextColor(OverlayUiBuilder.TEXT_WHITE)
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 8.5f * scale)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            background = OverlayUiBuilder.roundedBox(
                fillColor = 0xB80B0F1A.toInt(),
                strokeColor = 0x66405988,
                strokeWidthPx = OverlayUiBuilder.dp(context, 0.8f),
                radiusPx = OverlayUiBuilder.dp(context, 5f).toFloat(),
            )
            layoutParams = LinearLayout.LayoutParams(
                OverlayUiBuilder.dp(context, widthDp * scale),
                OverlayUiBuilder.dp(context, heightDp * scale),
            ).apply {
                val m = OverlayUiBuilder.dp(context, 1.5f)
                setMargins(m, m, m, m)
            }
        }

        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val rowW = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                addView(keyCap("W", 26f))
            }
            val rowASD = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                addView(keyCap("A", 26f))
                addView(keyCap("S", 26f))
                addView(keyCap("D", 26f))
            }
            val rowMouse = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                addView(keyCap("LMB", 40f, 18f))
                addView(keyCap("RMB", 40f, 18f))
            }
            val spaceBar = TextView(context).apply {
                text = "———"
                gravity = Gravity.CENTER
                setTextColor(accentBright)
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 8f * scale)
                background = OverlayUiBuilder.roundedBox(
                    fillColor = 0xB80B0F1A.toInt(),
                    strokeColor = 0x66405988,
                    strokeWidthPx = OverlayUiBuilder.dp(context, 0.8f),
                    radiusPx = OverlayUiBuilder.dp(context, 5f).toFloat(),
                )
                layoutParams = LinearLayout.LayoutParams(
                    OverlayUiBuilder.dp(context, 83f * scale),
                    OverlayUiBuilder.dp(context, 14f * scale),
                ).apply { topMargin = OverlayUiBuilder.dp(context, 1.5f) }
            }
            addView(rowW)
            addView(rowASD)
            addView(rowMouse)
            addView(spaceBar)
        }
    }

    private fun buildArmorWidget(context: Context, accentBright: Int, scale: Float): View {
        val slots = listOf("H", "C", "L", "B")
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = OverlayUiBuilder.roundedBox(
                fillColor = 0xB80B0F1A.toInt(),
                strokeColor = 0x66344C78,
                strokeWidthPx = OverlayUiBuilder.dp(context, 0.9f),
                radiusPx = OverlayUiBuilder.dp(context, 7f * scale).toFloat(),
            )
            setPadding(
                OverlayUiBuilder.dp(context, 6f * scale),
                OverlayUiBuilder.dp(context, 4f * scale),
                OverlayUiBuilder.dp(context, 6f * scale),
                OverlayUiBuilder.dp(context, 4f * scale),
            )
            slots.forEach { slot ->
                addView(TextView(context).apply {
                    text = "$slot  100%"
                    setTextColor(OverlayUiBuilder.TEXT_WHITE)
                    setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 8.5f * scale)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    setPadding(0, OverlayUiBuilder.dp(context, 1f), 0, OverlayUiBuilder.dp(context, 1f))
                })
            }
            addView(TextView(context).apply {
                text = "ARMOR"
                setTextColor(accentBright)
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 7f * scale)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            })
        }
    }

    private fun buildBrandWordmark(context: Context, prefs: OverlayPreferences, scale: Float): View {
        val accentBright = prefs.accent.brightHex
        val alphaVal = prefs.pillOpacity.coerceIn(0.45f, 0.96f)
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            alpha = alphaVal
            setPadding(
                OverlayUiBuilder.dp(context, 6f),
                OverlayUiBuilder.dp(context, 3f),
                OverlayUiBuilder.dp(context, 6f),
                OverlayUiBuilder.dp(context, 3f),
            )
            addView(
                ImageView(context).apply {
                    setImageResource(R.drawable.ic_oneclient_mark)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = "OneClient official logo mark"
                },
                LinearLayout.LayoutParams(
                    OverlayUiBuilder.dp(context, 28f * scale),
                    OverlayUiBuilder.dp(context, 28f * scale),
                ).apply { marginEnd = OverlayUiBuilder.dp(context, 8f * scale) },
            )
            addView(TextView(context).apply {
                text = "ONECLIENT"
                setTextColor(Color.argb(242, 243, 246, 250))
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 20f * scale)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.14f
                setShadowLayer(12f, 0f, 3f, accentBright)
            })
        }
    }

    fun buildHudEditorToolbar(
        context: Context,
        prefs: OverlayPreferences,
        selectedKey: String?,
        onToggleSnap: () -> Unit,
        onResetSelected: () -> Unit,
        onResetAll: () -> Unit,
        onDone: () -> Unit,
    ): View {
        val accent = prefs.accent.primaryHex
        val accentBright = prefs.accent.brightHex

        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = OverlayUiBuilder.roundedBox(
                fillColor = 0xF2101522.toInt(),
                strokeColor = accentBright,
                strokeWidthPx = OverlayUiBuilder.dp(context, 1.2f),
                radiusPx = OverlayUiBuilder.dp(context, 14f).toFloat(),
            )
            elevation = OverlayUiBuilder.dp(context, 16f).toFloat()
            setPadding(
                OverlayUiBuilder.dp(context, 12f),
                OverlayUiBuilder.dp(context, 8f),
                OverlayUiBuilder.dp(context, 10f),
                OverlayUiBuilder.dp(context, 8f),
            )

            addView(TextView(context).apply {
                text = if (selectedKey != null) "HUD EDITOR • ${HudLayoutDefaults.displayName(selectedKey)}" else "HUD EDITOR • Drag any module"
                setTextColor(OverlayUiBuilder.TEXT_WHITE)
                setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 10.5f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                marginEnd = OverlayUiBuilder.dp(context, 10f)
            })

            fun toolbarBtn(label: String, filled: Boolean, activeTint: Int, onClick: () -> Unit): TextView =
                TextView(context).apply {
                    text = label
                    gravity = Gravity.CENTER
                    setTextColor(if (filled) OverlayUiBuilder.TEXT_WHITE else activeTint)
                    setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 9.5f)
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    background = OverlayUiBuilder.roundedBox(
                        fillColor = if (filled) activeTint else 0xFF192236.toInt(),
                        strokeColor = if (filled) Color.TRANSPARENT else OverlayUiBuilder.BORDER_SUBTLE,
                        strokeWidthPx = if (filled) 0 else OverlayUiBuilder.dp(context, 0.9f),
                        radiusPx = OverlayUiBuilder.dp(context, 8f).toFloat(),
                    )
                    setPadding(
                        OverlayUiBuilder.dp(context, 10f),
                        OverlayUiBuilder.dp(context, 7f),
                        OverlayUiBuilder.dp(context, 10f),
                        OverlayUiBuilder.dp(context, 7f),
                    )
                    setOnClickListener { onClick() }
                }

            addView(
                toolbarBtn(
                    label = if (prefs.hudEditorSnap) "SNAP: ON" else "SNAP: OFF",
                    filled = false,
                    activeTint = if (prefs.hudEditorSnap) accentBright else OverlayUiBuilder.TEXT_MUTED,
                    onClick = onToggleSnap,
                ),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = OverlayUiBuilder.dp(context, 6f)
                },
            )
            if (selectedKey != null) {
                addView(
                    toolbarBtn("RESET", false, OverlayUiBuilder.TEXT_SLATE, onResetSelected),
                    LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        marginEnd = OverlayUiBuilder.dp(context, 6f)
                    },
                )
            }
            addView(
                toolbarBtn("RESET ALL", false, OverlayUiBuilder.TEXT_SLATE, onResetAll),
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    marginEnd = OverlayUiBuilder.dp(context, 8f)
                },
            )
            addView(toolbarBtn("DONE", true, accent, onDone))
        }
    }
}
