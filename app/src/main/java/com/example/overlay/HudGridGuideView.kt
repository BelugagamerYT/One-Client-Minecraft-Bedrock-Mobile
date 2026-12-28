package com.example.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.view.View

/**
 * Full-screen click-through snapping grid rendered behind draggable modules
 * while the in-game OneConfig HUD Editor is active.
 */
class HudGridGuideView(context: Context) : View(context) {

    var accentColor: Int = 0xFF60A5FA.toInt()
        set(value) {
            field = value
            invalidate()
        }

    var snapCenterX: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    var snapCenterY: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    var showGrid: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    private val dimPaint = Paint().apply {
        color = Color.argb(115, 6, 10, 18)
        style = Paint.Style.FILL
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(42, 148, 179, 224)
        strokeWidth = 1.5f
        style = Paint.Style.STROKE
        pathEffect = DashPathEffect(floatArrayOf(10f, 10f), 0f)
    }

    private val centerGuidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2.5f
        style = Paint.Style.STROKE
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawRect(0f, 0f, w, h, dimPaint)

        if (!showGrid) return

        // Rule of thirds + subtle safe-margin border
        val margin = 24f
        canvas.drawLine(w / 3f, 0f, w / 3f, h, gridPaint)
        canvas.drawLine(w * 2f / 3f, 0f, w * 2f / 3f, h, gridPaint)
        canvas.drawLine(0f, h / 3f, w, h / 3f, gridPaint)
        canvas.drawLine(0f, h * 2f / 3f, w, h * 2f / 3f, gridPaint)
        canvas.drawRect(margin, margin, w - margin, h - margin, gridPaint)

        // Center X/Y lines highlight brightly when snapping
        centerGuidePaint.color = if (snapCenterX) accentColor else Color.argb(85, 96, 165, 250)
        canvas.drawLine(w / 2f, 0f, w / 2f, h, centerGuidePaint)

        centerGuidePaint.color = if (snapCenterY) accentColor else Color.argb(85, 96, 165, 250)
        canvas.drawLine(0f, h / 2f, w, h / 2f, centerGuidePaint)
    }
}
