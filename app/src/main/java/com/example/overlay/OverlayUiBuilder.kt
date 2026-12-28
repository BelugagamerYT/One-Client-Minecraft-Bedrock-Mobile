package com.example.overlay

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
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
import com.example.data.ModDefinition
import com.example.data.ModProfile
import com.example.data.OneClientAccent
import com.example.data.OneConfigNative
import com.example.data.OverlayPreferences
import com.example.data.PolyThemeStyle

enum class OverlayConfigTab(val label: String, val section: String) {
    MODS("Mods", "MODS & OPTIONS"),
    PROFILES("Profiles", "MODS & OPTIONS"),
    KEYBINDS("Keybinds", "MODS & OPTIONS"),
    THEMES("Themes", "PERSONALIZATION"),
    PREFERENCES("Preferences", "PERSONALIZATION"),
    CHANGELOG("Changelog", "ONECONFIG"),
    FEEDBACK("Feedback", "ONECONFIG"),
}

/**
 * Pure programmatic view builder matching the reference Polyfrost OneConfig screenshot:
 * neutral dark charcoal-slate window, electric-blue active sidebar pill,
 * Edit HUD + Global Search top actions, bottom profile bar, and 4-column mod cards
 * with centered icon tile and solid vibrant blue enabled footer strip.
 */
object OverlayUiBuilder {

    const val BG_VOID = 0xEB20242B.toInt()
    const val BG_SIDEBAR = 0xF01A1D23.toInt()
    const val BG_CARD = 0xFF2F353F.toInt()
    const val BG_CARD_ON = 0xFF353D49.toInt()
    const val BG_CARD_FOOTER_OFF = 0xFF252A33.toInt()
    const val BG_CHIP = 0xFF2B313B.toInt()
    const val BG_INPUT = 0xFF171A20.toInt()
    const val BORDER_SUBTLE = 0xFF39404D.toInt()
    const val DIVIDER = 0xFF2F3540.toInt()
    const val TEXT_WHITE = 0xFFF3F6FA.toInt()
    const val TEXT_SLATE = 0xFFB5BDC9.toInt()
    const val TEXT_MUTED = 0xFF798290.toInt()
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

    private fun cardSectionBox(
        fillColor: Int,
        topLeft: Float,
        topRight: Float,
        bottomRight: Float,
        bottomLeft: Float,
    ): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadii = floatArrayOf(topLeft, topLeft, topRight, topRight, bottomRight, bottomRight, bottomLeft, bottomLeft)
        setColor(fillColor)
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
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(
                fillColor = if (isMenuOpen) accentSolid else 0xD91A1D23.toInt(),
                strokeColor = if (isMenuOpen) TEXT_WHITE else BORDER_SUBTLE,
                strokeWidthPx = dp(context, 1f * scale),
                radiusPx = dp(context, 8f * scale).toFloat(),
            )
            setPadding(dp(context, 10f * scale), dp(context, 6f * scale), dp(context, 10f * scale), dp(context, 6f * scale))
            elevation = dp(context, 8f).toFloat()
            alpha = prefs.pillOpacity.coerceIn(0.35f, 1f)
            addView(View(context).apply {
                background = roundedBox(if (isMenuOpen) TEXT_WHITE else accent, radiusPx = dp(context, 6f).toFloat())
            }, LinearLayout.LayoutParams(dp(context, 5.5f * scale), dp(context, 5.5f * scale)).apply { marginEnd = dp(context, 6f * scale) })
            addView(TextView(context).apply {
                text = prefs.pillLabel.label
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f * scale)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            })
            if (activeCount > 0 && !isMenuOpen) {
                addView(TextView(context).apply {
                    text = activeCount.toString()
                    setTextColor(accent)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f * scale)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    background = roundedBox(BG_CARD, radiusPx = dp(context, 8f).toFloat())
                    setPadding(dp(context, 5f * scale), dp(context, 1f), dp(context, 5f * scale), dp(context, 1f))
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    marginStart = dp(context, 6f * scale)
                })
            }
        }
    }

    fun buildWatermarkBadge(context: Context, prefs: OverlayPreferences, maxHz: Int): View {
        val accentBright = prefs.accent.brightHex
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(0xCC1A1D23.toInt(), BORDER_SUBTLE, dp(context, 0.9f), dp(context, 9f).toFloat())
            setPadding(dp(context, 8f), dp(context, 4f), dp(context, 8f), dp(context, 4f))
            alpha = prefs.pillOpacity.coerceIn(0.45f, 0.96f)
            addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_oneclient_mark)
                scaleType = ImageView.ScaleType.FIT_CENTER
            }, LinearLayout.LayoutParams(dp(context, 17f), dp(context, 17f)).apply { marginEnd = dp(context, 6f) })
            addView(TextView(context).apply {
                text = "ONECLIENT"
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                letterSpacing = 0.08f
            })
            if (prefs.enabledMods.contains(ModCatalog.MOD_FPS_UNCAPPER)) {
                addView(TextView(context).apply {
                    text = "${maxHz}HZ"
                    setTextColor(accentBright)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    marginStart = dp(context, 6f)
                })
            }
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
        searchQuery: String,
        configuringModId: String?,
        maxRefreshRateHz: Int,
        onSelectConfigTab: (OverlayConfigTab) -> Unit,
        onSelectCategory: (ModCategory) -> Unit,
        onSearchChanged: (String) -> Unit,
        onSearchFocusRequested: () -> Unit,
        onOpenModConfig: (String?) -> Unit,
        onToggleMod: (String, Boolean) -> Unit,
        onSelectProfile: (ModProfile) -> Unit,
        onOpacityChanged: (Float) -> Unit,
        onHudScaleChanged: (Float) -> Unit,
        onCrosshairStyleChanged: (CrosshairStyle) -> Unit,
        onCrosshairSizeChanged: (Float) -> Unit,
        onToggleNametagOverlay: (Boolean) -> Unit,
        onToggleWatermarkOverlay: (Boolean) -> Unit,
        onToggleBottomRightBrandText: (Boolean) -> Unit,
        onToggleFloatingPill: (Boolean) -> Unit,
        onToggle24HourClock: (Boolean) -> Unit,
        onToggleSnapToEdge: (Boolean) -> Unit,
        onToggleLockPosition: (Boolean) -> Unit,
        onSelectAccent: (OneClientAccent) -> Unit,
        onSelectThemeStyle: (PolyThemeStyle) -> Unit,
        onSelectFpsMode: (FpsTargetMode) -> Unit,
        onCopyVsyncSnippet: () -> Unit,
        onOpenHudEditor: () -> Unit,
        onResetAllHudPositions: () -> Unit,
        onLaunchMinecraft: () -> Unit,
        onCloseMenu: () -> Unit,
        onStopService: () -> Unit,
    ): MenuRefs {
        val accent = prefs.accent.primaryHex
        val accentBright = prefs.accent.brightHex
        val metrics = context.resources.displayMetrics
        val panelWidth = dp(context, 650f).coerceAtMost((metrics.widthPixels * 0.94f).toInt())
        val bodyHeight = (metrics.heightPixels * 0.74f).toInt().coerceIn(dp(context, 240f), dp(context, 385f))

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBox(BG_VOID, BORDER_SUBTLE, dp(context, 1f), dp(context, 14f).toFloat())
            elevation = dp(context, 24f).toFloat()
            layoutParams = LinearLayout.LayoutParams(panelWidth, bodyHeight)
        }

        // 1. Reference Charcoal Sidebar
        val sidebar = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = cardSectionBox(BG_SIDEBAR, dp(context, 14f).toFloat(), 0f, 0f, dp(context, 14f).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(context, 146f), ViewGroup.LayoutParams.MATCH_PARENT)
        }

        val sideScroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val sideCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 10f), dp(context, 12f), dp(context, 10f), dp(context, 8f))
        }

        // Centered ONECONFIG title
        sideCol.addView(TextView(context).apply {
            text = "ONECONFIG"
            gravity = Gravity.CENTER
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.12f
            setPadding(0, 0, 0, dp(context, 10f))
        })

        // Top utilities: Edit HUD & Global Search
        sideCol.addView(sidebarItem(context, "Edit HUD", false, accent) { onOpenHudEditor() })
        sideCol.addView(sidebarItem(context, "Global Search", false, accent) {
            onOpenModConfig(null)
            onSelectConfigTab(OverlayConfigTab.MODS)
            onSearchFocusRequested()
        })

        var lastSection = ""
        OverlayConfigTab.entries.forEach { tab ->
            if (tab.section != lastSection) {
                lastSection = tab.section
                sideCol.addView(TextView(context).apply {
                    text = lastSection
                    setTextColor(TEXT_MUTED)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 7.8f)
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    letterSpacing = 0.06f
                    setPadding(dp(context, 8f), dp(context, 8f), 0, dp(context, 3f))
                })
            }
            val selected = tab == activeTab && configuringModId == null
            sideCol.addView(sidebarItem(context, tab.label, selected, accent) {
                onOpenModConfig(null)
                onSelectConfigTab(tab)
            })
        }
        sideScroll.addView(sideCol)
        sidebar.addView(sideScroll)

        // Divider + Bottom Profile Footer
        sidebar.addView(View(context).apply { setBackgroundColor(DIVIDER) }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1f)))
        val profileFooter = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 10f), dp(context, 8f), dp(context, 8f), dp(context, 8f))
            setOnClickListener { onLaunchMinecraft() }
        }
        profileFooter.addView(ImageView(context).apply {
            setImageResource(R.drawable.ic_oneclient_mark)
            background = roundedBox(BG_CARD, BORDER_SUBTLE, dp(context, 0.8f), dp(context, 5f).toFloat())
            setPadding(dp(context, 3f), dp(context, 3f), dp(context, 3f), dp(context, 3f))
        }, LinearLayout.LayoutParams(dp(context, 24f), dp(context, 24f)).apply { marginEnd = dp(context, 7f) })
        val pText = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        pText.addView(TextView(context).apply {
            text = prefs.customNametag
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        })
        pText.addView(TextView(context).apply {
            text = "Bedrock"
            setTextColor(TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 8f)
        })
        profileFooter.addView(pText)
        profileFooter.addView(TextView(context).apply {
            text = "STOP"
            setTextColor(RED_STOP)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 8f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(dp(context, 4f), dp(context, 4f), dp(context, 4f), dp(context, 4f))
            setOnClickListener { onStopService() }
        })
        sidebar.addView(profileFooter)

        root.addView(sidebar)
        root.addView(View(context).apply { setBackgroundColor(DIVIDER) }, LinearLayout.LayoutParams(dp(context, 1f), ViewGroup.LayoutParams.MATCH_PARENT))

        // 2. Right Content Area
        val rightPane = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f)
        }

        // Top Header Bar (draggable)
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(context, 12f), dp(context, 8f), dp(context, 8f), dp(context, 6f))
        }
        val activeMod = configuringModId?.let { id -> ModCatalog.allMods.firstOrNull { it.id == id } }
        header.addView(TextView(context).apply {
            text = "←"
            setTextColor(if (activeMod != null) TEXT_WHITE else TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(dp(context, 4f), dp(context, 2f), dp(context, 8f), dp(context, 2f))
            if (activeMod != null) setOnClickListener { onOpenModConfig(null) }
        })
        header.addView(TextView(context).apply {
            text = "→"
            setTextColor(0x88798290.toInt())
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(context, 2f), dp(context, 10f), dp(context, 2f))
        })
        header.addView(TextView(context).apply {
            text = activeMod?.name ?: activeTab.label
            setTextColor(TEXT_WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })

        if (activeTab == OverlayConfigTab.MODS && activeMod == null) {
            val searchBox = EditText(context).apply {
                hint = "Search mods..."
                setHintTextColor(TEXT_MUTED)
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                setText(searchQuery)
                setSelection(text.length)
                isSingleLine = true
                background = roundedBox(BG_INPUT, BORDER_SUBTLE, dp(context, 0.8f), dp(context, 8f).toFloat())
                setPadding(dp(context, 10f), dp(context, 4f), dp(context, 10f), dp(context, 4f))
                setOnFocusChangeListener { _, hasFocus -> if (hasFocus) onSearchFocusRequested() }
                setOnClickListener { onSearchFocusRequested() }
                addTextChangedListener(object : TextWatcher {
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                    override fun afterTextChanged(s: Editable?) {
                        val value = s?.toString().orEmpty()
                        if (value != searchQuery) onSearchChanged(value)
                    }
                })
            }
            header.addView(searchBox, LinearLayout.LayoutParams(dp(context, 146f), dp(context, 28f)).apply { marginEnd = dp(context, 6f) })
        }

        header.addView(TextView(context).apply {
            text = "✕"
            gravity = Gravity.CENTER
            setTextColor(TEXT_SLATE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            minimumWidth = dp(context, 34f)
            minimumHeight = dp(context, 34f)
            setOnClickListener { onCloseMenu() }
        })
        rightPane.addView(header)

        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12f), dp(context, 4f), dp(context, 12f), dp(context, 12f))
        }

        if (activeMod != null) {
            buildModDetailPage(
                context, activeMod, prefs, maxRefreshRateHz, accent, content,
                onToggleMod, onCrosshairStyleChanged, onCrosshairSizeChanged,
                onToggleNametagOverlay, onToggleWatermarkOverlay, onToggleBottomRightBrandText,
                onToggle24HourClock, onSelectFpsMode, onCopyVsyncSnippet, onOpenHudEditor,
            )
        } else {
            when (activeTab) {
                OverlayConfigTab.MODS -> {
                    // Category pills (solid blue All, dark slate others)
                    val catRow = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        setPadding(0, 0, 0, dp(context, 10f))
                    }
                    ModCategory.entries.forEachIndexed { idx, cat ->
                        val selected = cat == selectedCategory
                        catRow.addView(
                            TextView(context).apply {
                                text = cat.label
                                gravity = Gravity.CENTER
                                setTextColor(if (selected) TEXT_WHITE else TEXT_SLATE)
                                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                                typeface = Typeface.create(Typeface.SANS_SERIF, if (selected) Typeface.BOLD else Typeface.NORMAL)
                                background = roundedBox(if (selected) accent else BG_CHIP, radiusPx = dp(context, 6f).toFloat())
                                setPadding(dp(context, 11f), dp(context, 5f), dp(context, 11f), dp(context, 5f))
                                setOnClickListener { onSelectCategory(cat) }
                            },
                            LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                if (idx > 0) marginStart = dp(context, 6f)
                            },
                        )
                    }
                    content.addView(catRow)

                    val filtered = ModCatalog.allMods.filter { mod ->
                        (selectedCategory == ModCategory.ALL || mod.category == selectedCategory) &&
                            (searchQuery.isBlank() || mod.name.contains(searchQuery, ignoreCase = true) || mod.badge.contains(searchQuery, ignoreCase = true))
                    }

                    // Reference 4-column mod grid (3 columns on narrower screens)
                    val cols = if (panelWidth >= dp(context, 560f)) 4 else 3
                    filtered.chunked(cols).forEach { rowMods ->
                        val gridRow = LinearLayout(context).apply {
                            orientation = LinearLayout.HORIZONTAL
                            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                                bottomMargin = dp(context, 9f)
                            }
                        }
                        rowMods.forEachIndexed { idx, mod ->
                            val enabled = prefs.enabledMods.contains(mod.id)
                            gridRow.addView(
                                buildReferenceModCard(context, mod, enabled, accent, accentBright,
                                    onToggle = { onToggleMod(mod.id, !enabled) },
                                    onConfigure = { onOpenModConfig(mod.id) },
                                ),
                                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                                    if (idx > 0) marginStart = dp(context, 8f)
                                },
                            )
                        }
                        repeat(cols - rowMods.size) {
                            gridRow.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f).apply { marginStart = dp(context, 8f) })
                        }
                        content.addView(gridRow)
                    }
                }

                OverlayConfigTab.PROFILES -> {
                    ModProfile.entries.forEach { profile ->
                        val active = profile == prefs.activeProfile
                        val row = LinearLayout(context).apply {
                            orientation = LinearLayout.HORIZONTAL
                            gravity = Gravity.CENTER_VERTICAL
                            background = roundedBox(if (active) 0xFF283A5A.toInt() else BG_CARD, if (active) accent else BORDER_SUBTLE, dp(context, 0.9f), dp(context, 9f).toFloat())
                            setPadding(dp(context, 12f), dp(context, 10f), dp(context, 12f), dp(context, 10f))
                            setOnClickListener { onSelectProfile(profile) }
                        }
                        val col = LinearLayout(context).apply {
                            orientation = LinearLayout.VERTICAL
                            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                        }
                        col.addView(TextView(context).apply {
                            text = profile.label
                            setTextColor(TEXT_WHITE)
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        })
                        col.addView(TextView(context).apply {
                            text = profile.subtitle
                            setTextColor(TEXT_SLATE)
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                        })
                        row.addView(col)
                        row.addView(TextView(context).apply {
                            text = if (active) "ACTIVE" else "USE"
                            setTextColor(if (active) TEXT_WHITE else TEXT_SLATE)
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
                            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                            background = roundedBox(if (active) accent else BG_CARD_FOOTER_OFF, radiusPx = dp(context, 6f).toFloat())
                            setPadding(dp(context, 9f), dp(context, 4f), dp(context, 9f), dp(context, 4f))
                        })
                        content.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(context, 7f) })
                    }
                }

                OverlayConfigTab.KEYBINDS -> {
                    content.addView(keybindRow(context, "Open / Close OneConfig", "Right Shift", accent))
                    content.addView(keybindRow(context, "Close Active Menu / HUD Editor", "Escape", accent))
                    content.addView(keybindRow(context, "Drag & Snap HUD Modules", "Edit HUD", accent))
                    content.addView(toggleRow(context, "Show Optional Floating Pill", prefs.showFloatingPill, accent) { onToggleFloatingPill(!prefs.showFloatingPill) })
                }

                OverlayConfigTab.THEMES -> {
                    content.addView(sectionLabel(context, "ACCENT COLOR"))
                    val accRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                    OneClientAccent.entries.forEachIndexed { idx, acc ->
                        accRow.addView(
                            chipBtn(context, acc.label.substringAfter(" "), acc == prefs.accent, acc.primaryHex) { onSelectAccent(acc) },
                            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (idx > 0) marginStart = dp(context, 5f) },
                        )
                    }
                    content.addView(accRow)
                    content.addView(sectionLabel(context, "UI STYLE"))
                    val stRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                    PolyThemeStyle.entries.forEachIndexed { idx, style ->
                        stRow.addView(
                            chipBtn(context, style.label, style == prefs.themeStyle, accent) { onSelectThemeStyle(style) },
                            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (idx > 0) marginStart = dp(context, 5f) },
                        )
                    }
                    content.addView(stRow)
                }

                OverlayConfigTab.PREFERENCES -> {
                    content.addView(toggleRow(context, "Show Floating Trigger Pill", prefs.showFloatingPill, accent) { onToggleFloatingPill(!prefs.showFloatingPill) })
                    content.addView(toggleRow(context, "Show Nametag Overlay", prefs.showNametagInOverlay, accent) { onToggleNametagOverlay(!prefs.showNametagInOverlay) })
                    content.addView(toggleRow(context, "Bottom-Right ONECLIENT Text", prefs.showBottomRightBrandText, accent) { onToggleBottomRightBrandText(!prefs.showBottomRightBrandText) })
                    content.addView(toggleRow(context, "Corner OneClient Logo", prefs.showWatermarkInOverlay, accent) { onToggleWatermarkOverlay(!prefs.showWatermarkInOverlay) })
                    content.addView(toggleRow(context, "Use 24-Hour Clock", prefs.use24HourClock, accent) { onToggle24HourClock(!prefs.use24HourClock) })
                    content.addView(toggleRow(context, "Snap Pill to Edge", prefs.snapToEdge, accent) { onToggleSnapToEdge(!prefs.snapToEdge) })
                    content.addView(toggleRow(context, "Lock Pill Position", prefs.lockPosition, accent) { onToggleLockPosition(!prefs.lockPosition) })
                    content.addView(sliderRow(context, "OVERLAY OPACITY", (prefs.pillOpacity * 100).toInt(), 35, 100, "%", accentBright) { onOpacityChanged(it / 100f) })
                    content.addView(sliderRow(context, "HUD MODULE SCALE", (prefs.hudScale * 100).toInt(), 75, 145, "%", accentBright) { onHudScaleChanged(it / 100f) })
                    content.addView(TextView(context).apply {
                        text = "Reset All HUD Positions"
                        gravity = Gravity.CENTER
                        setTextColor(TEXT_SLATE)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        background = roundedBox(BG_CARD, BORDER_SUBTLE, dp(context, 0.8f), dp(context, 8f).toFloat())
                        setPadding(dp(context, 8f), dp(context, 9f), dp(context, 8f), dp(context, 9f))
                        setOnClickListener { onResetAllHudPositions() }
                    })
                }

                OverlayConfigTab.CHANGELOG -> {
                    content.addView(infoCard(context, "OneConfig Layout Refresh", "Matched reference charcoal-slate sidebar, electric-blue active pills, and 4-column mod card grid."))
                    content.addView(infoCard(context, "In-Game HUD Editor", "Click Edit HUD to drag and snap individual modules (FPS, Keystrokes, Armor, Nametag, ONECLIENT mark)."))
                    content.addView(infoCard(context, "Right Shift Keybind Only", "Floating pill OFF by default. Press Right Shift globally or use notification actions."))
                }

                OverlayConfigTab.FEEDBACK -> {
                    content.addView(infoCard(context, "Companion Client Notice", "Launches official Minecraft Bedrock with optional companion overlays. Engine: ${OneConfigNative.engineLabel()}."))
                    content.addView(infoCard(context, "FPS Uncapper Helper", "Max display mode: ${maxRefreshRateHz}Hz. Open FPS Uncapper card to copy gfx_vsync:0 & gfx_max_framerate:0."))
                }
            }
        }

        scroll.addView(content)
        rightPane.addView(scroll)
        root.addView(rightPane)
        return MenuRefs(root = root, dragHandle = header)
    }

    private fun buildReferenceModCard(
        context: Context,
        mod: ModDefinition,
        enabled: Boolean,
        accent: Int,
        accentBright: Int,
        onToggle: () -> Unit,
        onConfigure: () -> Unit,
    ): LinearLayout {
        val r = dp(context, 8f).toFloat()
        return LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            // Top charcoal thumbnail area (tap to open mod config detail page)
            addView(LinearLayout(context).apply {
                gravity = Gravity.CENTER
                background = cardSectionBox(if (enabled) BG_CARD_ON else BG_CARD, r, r, 0f, 0f)
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 56f))
                setOnClickListener { onConfigure() }
                addView(TextView(context).apply {
                    text = mod.badge.take(4)
                    gravity = Gravity.CENTER
                    setTextColor(if (enabled) accentBright else TEXT_SLATE)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 8f)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    background = roundedBox(
                        fillColor = if (enabled) 0x333178F6 else 0xFF232830.toInt(),
                        strokeColor = if (enabled) accent else BORDER_SUBTLE,
                        strokeWidthPx = dp(context, 0.8f),
                        radiusPx = dp(context, 6f).toFloat(),
                    )
                    layoutParams = LinearLayout.LayoutParams(dp(context, 34f), dp(context, 28f))
                })
            })
            // Signature full-width solid electric-blue footer strip when ON!
            addView(TextView(context).apply {
                text = mod.name
                gravity = Gravity.CENTER
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(if (enabled) TEXT_WHITE else TEXT_SLATE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.2f)
                typeface = Typeface.create(Typeface.SANS_SERIF, if (enabled) Typeface.BOLD else Typeface.NORMAL)
                background = cardSectionBox(if (enabled) accent else BG_CARD_FOOTER_OFF, 0f, 0f, r, r)
                setPadding(dp(context, 5f), dp(context, 6f), dp(context, 5f), dp(context, 6f))
                setOnClickListener { onToggle() }
            })
        }
    }

    private fun buildModDetailPage(
        context: Context,
        mod: ModDefinition,
        prefs: OverlayPreferences,
        maxRefreshRateHz: Int,
        accent: Int,
        content: LinearLayout,
        onToggleMod: (String, Boolean) -> Unit,
        onCrosshairStyleChanged: (CrosshairStyle) -> Unit,
        onCrosshairSizeChanged: (Float) -> Unit,
        onToggleNametagOverlay: (Boolean) -> Unit,
        onToggleWatermarkOverlay: (Boolean) -> Unit,
        onToggleBottomRightBrandText: (Boolean) -> Unit,
        onToggle24HourClock: (Boolean) -> Unit,
        onSelectFpsMode: (FpsTargetMode) -> Unit,
        onCopyVsyncSnippet: () -> Unit,
        onOpenHudEditor: () -> Unit,
    ) {
        val enabled = prefs.enabledMods.contains(mod.id)
        content.addView(TextView(context).apply {
            text = mod.description
            setTextColor(TEXT_SLATE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            setPadding(0, 0, 0, dp(context, 10f))
        })
        content.addView(toggleRow(context, "Enable ${mod.name}", enabled, accent) { onToggleMod(mod.id, !enabled) })

        when (mod.id) {
            ModCatalog.MOD_CROSSHAIR -> {
                content.addView(sectionLabel(context, "CROSSHAIR STYLE"))
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                CrosshairStyle.entries.forEachIndexed { idx, style ->
                    row.addView(chipBtn(context, style.label, style == prefs.crosshairStyle, accent) { onCrosshairStyleChanged(style) },
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (idx > 0) marginStart = dp(context, 5f) })
                }
                content.addView(row)
                content.addView(sliderRow(context, "RETICLE SIZE", prefs.crosshairSizeDp.toInt(), 10, 36, "dp", prefs.accent.brightHex) {
                    onCrosshairSizeChanged(it.toFloat())
                })
            }
            ModCatalog.MOD_FPS_UNCAPPER -> {
                content.addView(sectionLabel(context, "TARGET REFRESH (${maxRefreshRateHz}HZ MAX)"))
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                FpsTargetMode.entries.forEachIndexed { idx, mode ->
                    row.addView(chipBtn(context, mode.label.replace(" Hz", ""), mode == prefs.fpsTargetMode, accent) { onSelectFpsMode(mode) },
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { if (idx > 0) marginStart = dp(context, 4f) })
                }
                content.addView(row)
                content.addView(TextView(context).apply {
                    text = "COPY gfx_vsync:0 & gfx_max_framerate:0"
                    gravity = Gravity.CENTER
                    setTextColor(TEXT_WHITE)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    background = roundedBox(accent, radiusPx = dp(context, 8f).toFloat())
                    setPadding(dp(context, 8f), dp(context, 9f), dp(context, 8f), dp(context, 9f))
                    setOnClickListener { onCopyVsyncSnippet() }
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(context, 8f) })
            }
            ModCatalog.MOD_CLOCK -> content.addView(toggleRow(context, "24-Hour Format", prefs.use24HourClock, accent) { onToggle24HourClock(!prefs.use24HourClock) })
            else -> {
                content.addView(toggleRow(context, "Show Nametag Overlay", prefs.showNametagInOverlay, accent) { onToggleNametagOverlay(!prefs.showNametagInOverlay) })
                content.addView(toggleRow(context, "Corner OneClient Logo", prefs.showWatermarkInOverlay, accent) { onToggleWatermarkOverlay(!prefs.showWatermarkInOverlay) })
                content.addView(toggleRow(context, "Bottom-Right ONECLIENT Text", prefs.showBottomRightBrandText, accent) { onToggleBottomRightBrandText(!prefs.showBottomRightBrandText) })
            }
        }
        if (mod.category == ModCategory.HUD || mod.id == ModCatalog.MOD_KEYSTROKES || mod.id == ModCatalog.MOD_CLOCK || mod.id == ModCatalog.MOD_COMPASS) {
            content.addView(TextView(context).apply {
                text = "Edit Position on HUD"
                gravity = Gravity.CENTER
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                background = roundedBox(0x333178F6, accent, dp(context, 0.9f), dp(context, 8f).toFloat())
                setPadding(dp(context, 8f), dp(context, 9f), dp(context, 8f), dp(context, 9f))
                setOnClickListener { onOpenHudEditor() }
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(context, 8f) })
        }
    }

    private fun sidebarItem(context: Context, label: String, selected: Boolean, accent: Int, onClick: () -> Unit): TextView =
        TextView(context).apply {
            text = label
            setTextColor(if (selected) TEXT_WHITE else TEXT_SLATE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.create(Typeface.SANS_SERIF, if (selected) Typeface.BOLD else Typeface.NORMAL)
            background = roundedBox(if (selected) accent else Color.TRANSPARENT, radiusPx = dp(context, 6f).toFloat())
            setPadding(dp(context, 9f), dp(context, 6f), dp(context, 9f), dp(context, 6f))
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(context, 2f)
            }
        }

    private fun keybindRow(context: Context, label: String, keyBadge: String, accent: Int): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(BG_CARD, radiusPx = dp(context, 8f).toFloat())
            setPadding(dp(context, 10f), dp(context, 8f), dp(context, 10f), dp(context, 8f))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(context, 6f) }
            addView(TextView(context).apply {
                text = label
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(TextView(context).apply {
                text = keyBadge
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                background = roundedBox(accent, radiusPx = dp(context, 6f).toFloat())
                setPadding(dp(context, 8f), dp(context, 3f), dp(context, 8f), dp(context, 3f))
            })
        }

    private fun infoCard(context: Context, title: String, body: String): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBox(BG_CARD, radiusPx = dp(context, 8f).toFloat())
            setPadding(dp(context, 11f), dp(context, 9f), dp(context, 11f), dp(context, 9f))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(context, 7f) }
            addView(TextView(context).apply {
                text = title
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            })
            addView(TextView(context).apply {
                text = body
                setTextColor(TEXT_SLATE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
                setPadding(0, dp(context, 2f), 0, 0)
            })
        }

    private fun sliderRow(context: Context, label: String, currentValue: Int, minValue: Int, maxValue: Int, unit: String, accentBright: Int, onCommit: (Int) -> Unit): LinearLayout {
        val valueText = TextView(context).apply {
            text = "$currentValue$unit"
            setTextColor(accentBright)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(context, 4f), 0, dp(context, 6f))
            addView(TextView(context).apply {
                text = label
                setTextColor(TEXT_MUTED)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.8f)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            })
            addView(SeekBar(context).apply {
                max = (maxValue - minValue).coerceAtLeast(1)
                progress = (currentValue - minValue).coerceIn(0, max)
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                        if (fromUser) valueText.text = "${minValue + p}$unit"
                    }
                    override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                    override fun onStopTrackingTouch(sb: SeekBar?) { sb?.let { onCommit(minValue + it.progress) } }
                })
            }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(context, 6f)
                marginEnd = dp(context, 6f)
            })
            addView(valueText)
        }
    }

    private fun sectionLabel(context: Context, label: String): TextView =
        TextView(context).apply {
            text = label
            setTextColor(TEXT_MUTED)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 8.5f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setPadding(0, dp(context, 8f), 0, dp(context, 4f))
        }

    private fun chipBtn(context: Context, label: String, selected: Boolean, accent: Int, onClick: () -> Unit): TextView =
        TextView(context).apply {
            text = label
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setTextColor(if (selected) TEXT_WHITE else TEXT_SLATE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f)
            typeface = Typeface.create(Typeface.SANS_SERIF, if (selected) Typeface.BOLD else Typeface.NORMAL)
            background = roundedBox(if (selected) accent else BG_CARD, radiusPx = dp(context, 7f).toFloat())
            setPadding(dp(context, 4f), dp(context, 7f), dp(context, 4f), dp(context, 7f))
            setOnClickListener { onClick() }
        }

    private fun pillSwitch(context: Context, checked: Boolean, accent: Int, onClick: () -> Unit): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (checked) Gravity.END or Gravity.CENTER_VERTICAL else Gravity.START or Gravity.CENTER_VERTICAL
            background = roundedBox(if (checked) accent else 0xFF3E4552.toInt(), radiusPx = dp(context, 20f).toFloat())
            setPadding(dp(context, 2.5f), dp(context, 2.5f), dp(context, 2.5f), dp(context, 2.5f))
            layoutParams = LinearLayout.LayoutParams(dp(context, 34f), dp(context, 19f))
            setOnClickListener { onClick() }
            addView(View(context).apply { background = roundedBox(TEXT_WHITE, radiusPx = dp(context, 20f).toFloat()) },
                LinearLayout.LayoutParams(dp(context, 14f), dp(context, 14f)))
        }

    private fun toggleRow(context: Context, label: String, checked: Boolean, accent: Int, onClick: () -> Unit): LinearLayout =
        LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBox(BG_CARD, radiusPx = dp(context, 8f).toFloat())
            setPadding(dp(context, 11f), dp(context, 7f), dp(context, 11f), dp(context, 7f))
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(context, 5f) }
            addView(TextView(context).apply {
                text = label
                setTextColor(TEXT_WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(pillSwitch(context, checked, accent, onClick))
        }
}
