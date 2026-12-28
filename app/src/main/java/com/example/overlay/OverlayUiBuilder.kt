package com.example.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView
import com.example.R
import com.example.data.CrosshairStyle
import com.example.data.FpsTargetMode
import com.example.data.ModCatalog
import com.example.data.ModCategory
import com.example.data.ModProfile
import com.example.data.OneConfigNative
import com.example.data.OverlayPreferences

enum class OverlayConfigTab(val label: String) {
    GENERAL("General"),
    HUD("HUD"),
    MODS("Mods"),
    PROFILES("Profiles"),
    FPS("FPS"),
}

/**
 * Pure programmatic view builder for the OneClient floating R-SHIFT trigger pill,
 * two-pane OneConfig mod menu floating over Minecraft Bedrock, watermark badge,
 * and click-through HUD badges.
 */
object OverlayUiBuilder {

    const val BG_VOID = 0xF2090E1A.toInt()
    const val BG_SIDEBAR = 0xF5070C17.toInt()
    const val BG_CARD = 0xF0101829.toInt()
    const val BG_ELEVATED = 0xFF152036.toInt()
    const val BORDER_SUBTLE = 0xFF23385E.toInt()
    const val TEXT_WHITE = 0xFFEAF2FF.toInt()
    const val TEXT_SLATE = 0xFF9FB2D1.toInt()
    const val TEXT_MUTED = 0xFF647B9E.toInt()
    const val GREEN_ACTIVE = 0xFF22C55E.toInt()
    const val RED_STOP = 0xFFEF4444.toInt()

    fun dp(context: Context, value: Float): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value,
            context.resources.displayMetrics
        ).toInt()

    fun roundedBox(
        fillColor: Int,
        strokeColor: Int = Color.TRANSPARENT,
        strokeWidthPx: Int = 0,
        radiusPx: Float = 24f,
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = radiusPx
        setColor(fillColor)
        if (strokeWidthPx > 0) setStroke(strokeWidthPx, strokeColor)
    }

    fun buildRShiftPill(
        context: Context,
        prefs: OverlayPreferences,
        isMenuOpen: Boolean,
        activeCount: Int,
    ): View {
        val accent = prefs.accent.brightHex
        val accentSolid = prefs.accent.primaryHex
        val scale = prefs.pillScale.coerceIn(0.8f, 1.35f)

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(
                fillColor = if (isMenuOpen) accentSolid else 0xE60B1426.toInt(),
                strokeColor = if (isMenuOpen) TEXT_WHITE else accent,
                strokeWidthPx = dp(context, 1.5f * scale),
                radiusPx = dp(context, 24f * scale).toFloat(),
            )
            setPadding(dp(context, 12f * scale), dp(context, 8f * scale), dp(context, 12f * scale), dp(context, 8f * scale))
            elevation = dp(context, 10f).toFloat()
            alpha = prefs.pillOpacity.coerceIn(0.35f, 1f)
            contentDescription = "Draggable R-SHIFT mod menu trigger"
        }

        val logoView = ImageView(context).apply {
            setImageResource(R.drawable.ic_oneclient_mark)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        val logoSize = dp(context, 20f * scale)
        container.addView(logoView, LinearLayout.LayoutParams(logoSize, logoSize).apply { marginEnd = dp(context, 7f * scale) })

        val dot = View(context).apply {
            background = roundedBox(
                fillColor = if (isMenuOpen) TEXT_WHITE else GREEN_ACTIVE,
                radiusPx = dp(context, 8f * scale).toFloat(),
            )
        }
        val dotSize = dp(context, 6f * scale)
        container.addView(dot, LinearLayout.LayoutParams(dotSize, dotSize).apply { marginEnd = dp(context, 6f * scale) })

        container.addView(TextView(context).apply {
            text = prefs.pillLabel.label
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f * scale)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            letterSpacing = 0.08f
        })

        if (activeCount > 0 && !isMenuOpen) {
            container.addView(TextView(context).apply {
                text = activeCount.toString()
                setTextColor(accent)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f * scale)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                background = roundedBox(fillColor = 0xFF152440.toInt(), radiusPx = dp(context, 10f * scale).toFloat())
                setPadding(dp(context, 5f * scale), dp(context, 1f * scale), dp(context, 5f * scale), dp(context, 1f * scale))
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(context, 6f * scale)
            })
        }

        return container
    }

    fun buildWatermarkBadge(
        context: Context,
        prefs: OverlayPreferences,
        maxHz: Int,
    ): View {
        val accentBright = prefs.accent.brightHex
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(
                fillColor = 0xC4090E1A.toInt(),
                strokeColor = 0x803B82F6.toInt(),
                strokeWidthPx = dp(context, 1f),
                radiusPx = dp(context, 10f).toFloat(),
            )
            setPadding(dp(context, 9f), dp(context, 5f), dp(context, 9f), dp(context, 5f))
            alpha = prefs.pillOpacity.coerceIn(0.45f, 0.96f)
        }
        val logo = ImageView(context).apply {
            setImageResource(R.drawable.ic_oneclient_mark)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        container.addView(logo, LinearLayout.LayoutParams(dp(context, 18f), dp(context, 18f)).apply {
            marginEnd = dp(context, 6f)
        })
        container.addView(TextView(context).apply {
            text = "ONECLIENT"
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        })
        if (prefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER)) {
            container.addView(TextView(context).apply {
                text = "${maxHz}HZ"
                setTextColor(accentBright)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                background = roundedBox(fillColor = 0xFF142A4F.toInt(), radiusPx = dp(context, 5f).toFloat())
                setPadding(dp(context, 4f), dp(context, 1f), dp(context, 4f), dp(context, 1f))
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(context, 6f)
            })
        }
        return container
    }

    /**
     * Large non-touchable "ONECLIENT" wordmark anchored to the bottom-right corner
     * of the overlay window (visible over Bedrock gameplay and inventory screens).
     */
    fun buildBottomRightBrandText(
        context: Context,
        prefs: OverlayPreferences,
    ): View {
        val accentBright = prefs.accent.brightHex
        return TextView(context).apply {
            text = "ONECLIENT"
            setTextColor(Color.argb((prefs.pillOpacity.coerceIn(0.4f, 0.96f) * 235).toInt(), 234, 242, 255))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.14f
            setShadowLayer(12f, 0f, 3f, accentBright)
            setPadding(dp(context, 8f), dp(context, 4f), dp(context, 8f), dp(context, 4f))
            contentDescription = "OneClient bottom-right overlay watermark"
        }
    }

    data class MenuRefs(
        val root: LinearLayout,
        val dragHandle: LinearLayout,
    )

    fun buildModMenuPanel(
        context: Context,
        prefs: OverlayPreferences,
        activeTab: OverlayConfigTab,
        selectedCategory: ModCategory,
        maxRefreshRateHz: Int,
        onSelectConfigTab: (OverlayConfigTab) -> Unit,
        onSelectCategory: (ModCategory) -> Unit,
        onToggleMod: (String, Boolean) -> Unit,
        onSelectProfile: (ModProfile) -> Unit,
        onOpacityChanged: (Float) -> Unit,
        onCrosshairStyleChanged: (CrosshairStyle) -> Unit,
        onToggleNametagOverlay: (Boolean) -> Unit,
        onToggleWatermarkOverlay: (Boolean) -> Unit,
        onToggleBottomRightBrandText: (Boolean) -> Unit,
        onToggleSnapToEdge: (Boolean) -> Unit,
        onToggleLockPosition: (Boolean) -> Unit,
        onSelectFpsMode: (FpsTargetMode) -> Unit,
        onCopyVsyncSnippet: () -> Unit,
        onLaunchMinecraft: () -> Unit,
        onCloseMenu: () -> Unit,
        onStopService: () -> Unit,
    ): MenuRefs {
        val accent = prefs.accent.primaryHex
        val accentBright = prefs.accent.brightHex
        val metrics = context.resources.displayMetrics
        val panelWidth = dp(context, 468f).coerceAtMost((metrics.widthPixels * 0.9f).toInt())
        val bodyHeight = (metrics.heightPixels * 0.62f).toInt().coerceIn(dp(context, 210f), dp(context, 310f))

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBox(
                fillColor = BG_VOID,
                strokeColor = accentBright,
                strokeWidthPx = dp(context, 1.2f),
                radiusPx = dp(context, 18f).toFloat(),
            )
            elevation = dp(context, 18f).toFloat()
            layoutParams = LinearLayout.LayoutParams(panelWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        }

        // Draggable Header Bar
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(fillColor = BG_CARD, radiusPx = dp(context, 17f).toFloat())
            setPadding(dp(context, 14f), dp(context, 9f), dp(context, 8f), dp(context, 9f))
        }
        header.addView(ImageView(context).apply {
            setImageResource(R.drawable.ic_oneclient_mark)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LinearLayout.LayoutParams(dp(context, 28f), dp(context, 28f)).apply { marginEnd = dp(context, 9f) })

        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val titleRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(TextView(context).apply {
            text = "ONECONFIG"
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        })
        titleRow.addView(badgePill(context, "R-SHIFT", accentBright, 0xFF142A4F.toInt(), accent))
        titleRow.addView(badgePill(context, OneConfigNative.engineLabel(), GREEN_ACTIVE, 0xFF0C2A1B.toInt(), 0))
        titleCol.addView(titleRow)
        titleCol.addView(TextView(context).apply {
            text = "${prefs.activeProfile.label} • ${prefs.enabledMods.size}/${ModCatalog.allMods.size} active • Drag bar"
            setTextColor(TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
        })
        header.addView(titleCol)

        header.addView(TextView(context).apply {
            text = "✕"
            gravity = Gravity.CENTER
            setTextColor(TEXT_SLATE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            minimumWidth = dp(context, 44f)
            minimumHeight = dp(context, 44f)
            contentDescription = "Close OneConfig menu"
            setOnClickListener { onCloseMenu() }
        })
        root.addView(header)

        // Two-Pane Body: Sidebar | Content
        val split = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, bodyHeight)
        }

        val sidebar = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(BG_SIDEBAR)
            setPadding(dp(context, 8f), dp(context, 8f), dp(context, 8f), dp(context, 8f))
            layoutParams = LinearLayout.LayoutParams(dp(context, 104f), ViewGroup.LayoutParams.MATCH_PARENT)
        }

        OverlayConfigTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val tabBtn = TextView(context).apply {
                text = tab.label
                gravity = Gravity.CENTER_VERTICAL
                setTextColor(if (selected) TEXT_WHITE else TEXT_SLATE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = Typeface.create(Typeface.SANS_SERIF, if (selected) Typeface.BOLD else Typeface.NORMAL)
                background = roundedBox(
                    fillColor = if (selected) 0xFF142A4F.toInt() else Color.TRANSPARENT,
                    strokeColor = if (selected) accent else Color.TRANSPARENT,
                    strokeWidthPx = if (selected) dp(context, 1f) else 0,
                    radiusPx = dp(context, 8f).toFloat(),
                )
                setPadding(dp(context, 10f), dp(context, 7f), dp(context, 8f), dp(context, 7f))
                setOnClickListener { onSelectConfigTab(tab) }
            }
            sidebar.addView(tabBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(context, 4f)
            })
        }

        sidebar.addView(View(context), LinearLayout.LayoutParams(0, 0, 1f))

        sidebar.addView(TextView(context).apply {
            text = "PLAY"
            gravity = Gravity.CENTER
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            background = roundedBox(fillColor = accent, radiusPx = dp(context, 8f).toFloat())
            setPadding(dp(context, 6f), dp(context, 8f), dp(context, 6f), dp(context, 8f))
            setOnClickListener { onLaunchMinecraft() }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(context, 5f)
        })
        sidebar.addView(TextView(context).apply {
            text = "STOP"
            gravity = Gravity.CENTER
            setTextColor(RED_STOP)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            background = roundedBox(fillColor = 0xFF2D1215.toInt(), strokeColor = 0xFF7F1D1D.toInt(), strokeWidthPx = dp(context, 0.8f), radiusPx = dp(context, 8f).toFloat())
            setPadding(dp(context, 6f), dp(context, 7f), dp(context, 6f), dp(context, 7f))
            setOnClickListener { onStopService() }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        split.addView(sidebar)

        val contentScroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12f), dp(context, 10f), dp(context, 12f), dp(context, 10f))
        }

        when (activeTab) {
            OverlayConfigTab.GENERAL -> {
                val pctText = TextView(context).apply {
                    text = "${(prefs.pillOpacity * 100).toInt()}%"
                    setTextColor(accentBright)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                val opRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(0, 0, 0, dp(context, 8f))
                }
                opRow.addView(TextView(context).apply {
                    text = "OPACITY"
                    setTextColor(TEXT_MUTED)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                })
                opRow.addView(SeekBar(context).apply {
                    max = 65
                    progress = ((prefs.pillOpacity - 0.35f) * 100f).toInt().coerceIn(0, 65)
                    setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                            if (fromUser) pctText.text = "${35 + progress}%"
                        }
                        override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                        override fun onStopTrackingTouch(sb: SeekBar?) {
                            val p = sb?.progress ?: return
                            onOpacityChanged((35 + p) / 100f)
                        }
                    })
                }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dp(context, 6f)
                    marginEnd = dp(context, 6f)
                })
                opRow.addView(pctText)
                content.addView(opRow)
                content.addView(toggleRow(context, "Snap Pill to Edge", prefs.snapToEdge, accent) { onToggleSnapToEdge(!prefs.snapToEdge) })
                content.addView(toggleRow(context, "Lock Pill Position", prefs.lockPosition, accent) { onToggleLockPosition(!prefs.lockPosition) })
                content.addView(toggleRow(context, "Corner Watermark", prefs.showWatermarkInOverlay, accent) { onToggleWatermarkOverlay(!prefs.showWatermarkInOverlay) })
            }

            OverlayConfigTab.HUD -> {
                content.addView(toggleRow(context, "Show Nametag Overlay", prefs.showNametagInOverlay, accent) { onToggleNametagOverlay(!prefs.showNametagInOverlay) })
                content.addView(toggleRow(context, "OneClient Corner Logo", prefs.showWatermarkInOverlay, accent) { onToggleWatermarkOverlay(!prefs.showWatermarkInOverlay) })
                content.addView(toggleRow(context, "Bottom-Right ONECLIENT Text", prefs.showBottomRightBrandText, accent) { onToggleBottomRightBrandText(!prefs.showBottomRightBrandText) })
                content.addView(sectionLabel(context, "CROSSHAIR STYLE"))
                val styleRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                CrosshairStyle.entries.forEachIndexed { idx, style ->
                    val selected = style == prefs.crosshairStyle
                    styleRow.addView(chipBtn(context, style.label, selected, accent, accentBright) { onCrosshairStyleChanged(style) },
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            if (idx > 0) marginStart = dp(context, 4f)
                        })
                }
                content.addView(styleRow)
            }

            OverlayConfigTab.MODS -> {
                val catRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    setPadding(0, 0, 0, dp(context, 8f))
                }
                ModCategory.entries.forEachIndexed { idx, cat ->
                    catRow.addView(chipBtn(context, cat.label.uppercase(), cat == selectedCategory, accent, accentBright) { onSelectCategory(cat) },
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            if (idx > 0) marginStart = dp(context, 4f)
                        })
                }
                content.addView(catRow)
                val filtered = if (selectedCategory == ModCategory.ALL) ModCatalog.allMods
                else ModCatalog.allMods.filter { it.category == selectedCategory }
                filtered.forEach { mod ->
                    val enabled = prefs.enabledMods.contains(mod.id)
                    content.addView(toggleRow(context, "${mod.name} • ${mod.badge}", enabled, accent) { onToggleMod(mod.id, !enabled) })
                }
            }

            OverlayConfigTab.PROFILES -> {
                ModProfile.entries.forEach { profile ->
                    val active = profile == prefs.activeProfile
                    val row = LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        background = roundedBox(
                            fillColor = if (active) 0xFF142A4F.toInt() else BG_CARD,
                            strokeColor = if (active) accent else BORDER_SUBTLE,
                            strokeWidthPx = dp(context, 1f),
                            radiusPx = dp(context, 10f).toFloat(),
                        )
                        setPadding(dp(context, 10f), dp(context, 8f), dp(context, 10f), dp(context, 8f))
                        setOnClickListener { onSelectProfile(profile) }
                    }
                    row.addView(TextView(context).apply {
                        text = if (active) "${profile.label}  •  ACTIVE" else profile.label
                        setTextColor(if (active) TEXT_WHITE else TEXT_SLATE)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    })
                    row.addView(TextView(context).apply {
                        text = profile.subtitle
                        setTextColor(TEXT_MUTED)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                    })
                    content.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                        bottomMargin = dp(context, 6f)
                    })
                }
            }

            OverlayConfigTab.FPS -> {
                val uncapEnabled = prefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER)
                content.addView(toggleRow(context, "FPS Uncapper (${maxRefreshRateHz}Hz Max)", uncapEnabled, accent) {
                    onToggleMod(ModCatalog.MOD_FPS_UNCAPPER, !uncapEnabled)
                })
                content.addView(sectionLabel(context, "DISPLAY REFRESH TARGET"))
                val row1 = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                FpsTargetMode.entries.forEachIndexed { idx, mode ->
                    row1.addView(chipBtn(context, mode.label.replace(" Hz", ""), mode == prefs.fpsTargetMode, accent, accentBright) { onSelectFpsMode(mode) },
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            if (idx > 0) marginStart = dp(context, 3f)
                        })
                }
                content.addView(row1)
                content.addView(TextView(context).apply {
                    text = "Android blocks apps from patching Bedrock's internal VSync. Use options.txt below to disable VSync inside official Bedrock:"
                    setTextColor(TEXT_MUTED)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                    setPadding(0, dp(context, 10f), 0, dp(context, 6f))
                })
                content.addView(TextView(context).apply {
                    text = "COPY gfx_vsync:0 & gfx_max_framerate:0"
                    gravity = Gravity.CENTER
                    setTextColor(TEXT_WHITE)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    background = roundedBox(fillColor = accent, radiusPx = dp(context, 8f).toFloat())
                    setPadding(dp(context, 8f), dp(context, 9f), dp(context, 8f), dp(context, 9f))
                    setOnClickListener { onCopyVsyncSnippet() }
                })
            }
        }

        contentScroll.addView(content)
        split.addView(contentScroll)
        root.addView(split)

        return MenuRefs(root = root, dragHandle = header)
    }

    fun buildHudBadge(context: Context, label: String, value: String, accentHex: Int): View {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(
                fillColor = 0xB8090E1A.toInt(),
                strokeColor = 0x663B82F6,
                strokeWidthPx = dp(context, 0.9f),
                radiusPx = dp(context, 9f).toFloat(),
            )
            setPadding(dp(context, 8f), dp(context, 4f), dp(context, 8f), dp(context, 4f))
        }
        row.addView(TextView(context).apply {
            text = label
            setTextColor(accentHex)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        })
        row.addView(TextView(context).apply {
            text = " $value"
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        })
        return row
    }

    private fun badgePill(context: Context, textStr: String, textColor: Int, bg: Int, stroke: Int): TextView =
        TextView(context).apply {
            text = textStr
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            background = roundedBox(bg, if (stroke != 0) stroke else Color.TRANSPARENT, if (stroke != 0) dp(context, 0.8f) else 0, dp(context, 5f).toFloat())
            setPadding(dp(context, 5f), dp(context, 2f), dp(context, 5f), dp(context, 2f))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(context, 6f)
            }
        }

    private fun sectionLabel(context: Context, label: String): TextView =
        TextView(context).apply {
            text = label
            setTextColor(TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(0, dp(context, 8f), 0, dp(context, 5f))
        }

    private fun chipBtn(context: Context, label: String, selected: Boolean, accent: Int, accentBright: Int, onClick: () -> Unit): TextView =
        TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(if (selected) accentBright else TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            background = roundedBox(
                fillColor = if (selected) 0xFF142A4F.toInt() else Color.TRANSPARENT,
                strokeColor = if (selected) accent else BORDER_SUBTLE,
                strokeWidthPx = dp(context, 0.8f),
                radiusPx = dp(context, 7f).toFloat(),
            )
            setPadding(dp(context, 4f), dp(context, 6f), dp(context, 4f), dp(context, 6f))
            setOnClickListener { onClick() }
        }

    private fun toggleRow(context: Context, label: String, checked: Boolean, accent: Int, onClick: () -> Unit): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(
                fillColor = if (checked) 0xFF142644.toInt() else BG_CARD,
                strokeColor = if (checked) accent else BORDER_SUBTLE,
                strokeWidthPx = dp(context, 0.9f),
                radiusPx = dp(context, 9f).toFloat(),
            )
            setPadding(dp(context, 10f), dp(context, 7f), dp(context, 10f), dp(context, 7f))
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(context, 5f)
            }
            addView(TextView(context).apply {
                text = label
                setTextColor(if (checked) TEXT_WHITE else TEXT_SLATE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(TextView(context).apply {
                text = if (checked) "ON" else "OFF"
                setTextColor(if (checked) TEXT_WHITE else TEXT_MUTED)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                background = roundedBox(fillColor = if (checked) accent else 0xFF192944.toInt(), radiusPx = dp(context, 6f).toFloat())
                setPadding(dp(context, 7f), dp(context, 3f), dp(context, 7f), dp(context, 3f))
            })
        }
}
