package com.example.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.example.data.CrosshairStyle

/**
 * Draws a crisp, high-contrast Minecraft-style reticle over gameplay.
 * Always attached inside a FLAG_NOT_TOUCHABLE overlay window.
 */
class CrosshairOverlayView(context: Context) : View(context) {

    var style: CrosshairStyle = CrosshairStyle.PLUS
        set(value) {
            field = value
            invalidate()
        }

    var sizeDp: Float = 18f
        set(value) {
            field = value
            invalidate()
        }

    var accentColor: Int = Color.parseColor("#60A5FA")
        set(value) {
            field = value
            foregroundPaint.color = value
            invalidate()
        }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(200, 6, 10, 20)
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val foregroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val dotOutlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(200, 6, 10, 20)
        style = Paint.Style.FILL
    }

    private val dotFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        val halfSpan = (sizeDp * density) / 2f
        val gap = 3f * density
        val stroke = 2.2f * density
        val cx = width / 2f
        val cy = height / 2f

        outlinePaint.strokeWidth = stroke + 2.2f * density
        foregroundPaint.strokeWidth = stroke
        foregroundPaint.color = accentColor
        dotFillPaint.color = accentColor

        when (style) {
            CrosshairStyle.PLUS -> {
                // Horizontal
                canvas.drawLine(cx - halfSpan, cy, cx - gap, cy, outlinePaint)
                canvas.drawLine(cx + gap, cy, cx + halfSpan, cy, outlinePaint)
                canvas.drawLine(cx - halfSpan, cy, cx - gap, cy, foregroundPaint)
                canvas.drawLine(cx + gap, cy, cx + halfSpan, cy, foregroundPaint)
                // Vertical
                canvas.drawLine(cx, cy - halfSpan, cx, cy - gap, outlinePaint)
                canvas.drawLine(cx, cy + gap, cx, cy + halfSpan, outlinePaint)
                canvas.drawLine(cx, cy - halfSpan, cx, cy - gap, foregroundPaint)
                canvas.drawLine(cx, cy + gap, cx, cy + halfSpan, foregroundPaint)
                // Center dot
                canvas.drawCircle(cx, cy, 1.8f * density, dotFillPaint)
            }
            CrosshairStyle.DOT -> {
                val radius = (sizeDp * 0.22f * density).coerceIn(2.5f * density, 6f * density)
                canvas.drawCircle(cx, cy, radius + 1.4f * density, dotOutlinePaint)
                canvas.drawCircle(cx, cy, radius, dotFillPaint)
            }
            CrosshairStyle.T_SHAPE -> {
                canvas.drawLine(cx - halfSpan, cy, cx - gap, cy, outlinePaint)
                canvas.drawLine(cx + gap, cy, cx + halfSpan, cy, outlinePaint)
                canvas.drawLine(cx, cy + gap, cx, cy + halfSpan, outlinePaint)
                canvas.drawLine(cx - halfSpan, cy, cx - gap, cy, foregroundPaint)
                canvas.drawLine(cx + gap, cy, cx + halfSpan, cy, foregroundPaint)
                canvas.drawLine(cx, cy + gap, cx, cy + halfSpan, foregroundPaint)
                canvas.drawCircle(cx, cy, 1.6f * density, dotFillPaint)
            }
            CrosshairStyle.CIRCLE -> {
                val radius = halfSpan * 0.78f
                canvas.drawCircle(cx, cy, radius, outlinePaint)
                canvas.drawCircle(cx, cy, radius, foregroundPaint)
                canvas.drawCircle(cx, cy, 1.8f * density, dotOutlinePaint)
                canvas.drawCircle(cx, cy, 1.2f * density, dotFillPaint)
            }
        }
    }
}
