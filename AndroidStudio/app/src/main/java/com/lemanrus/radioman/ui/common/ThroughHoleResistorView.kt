package com.lemanrus.radioman.ui.common

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.lemanrus.radioman.R
import kotlin.math.min

/**
 * Axial TH resistor: ceramic body with color bands painted on its surface.
 */
class ThroughHoleResistorView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var bandCount: Int = 3
        private set

    private val bandColors = mutableListOf<ResistorColor>()
    var onBandClick: ((bandIndex: Int) -> Unit)? = null
    var onColorsChanged: (() -> Unit)? = null

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val bodyStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.2f)
        color = 0xFF8A7A62.toInt()
    }
    private val leadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val bandPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val chevronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = sp(12f)
    }
    private val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val bodyRect = RectF()
    private val bandHitRects = mutableListOf<RectF>()

    fun setBands(count: Int, colors: List<ResistorColor> = emptyList()) {
        bandCount = count.coerceIn(3, 6)
        bandColors.clear()
        if (colors.size == bandCount) {
            bandColors.addAll(colors)
        } else {
            repeat(bandCount) { index ->
                bandColors.add(ResistorColor.defaultColor(bandCount, index))
            }
        }
        requestLayout()
        invalidate()
        onColorsChanged?.invoke()
    }

    fun getBandColors(): List<ResistorColor> = bandColors.toList()

    fun getBandColorNames(): List<String> = bandColors.map { it.displayName }

    fun setBandColor(index: Int, color: ResistorColor) {
        if (index !in bandColors.indices) return
        bandColors[index] = color
        invalidate()
        onColorsChanged?.invoke()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val desiredHeight = (width * 0.28f).toInt().coerceIn(dp(96f).toInt(), dp(150f).toInt())
        val height = resolveSize(desiredHeight, heightMeasureSpec)
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width == 0 || height == 0 || bandColors.isEmpty()) return

        val cy = height / 2f
        val bodyHeight = height * 0.48f
        val leadLen = width * 0.10f
        val bodyLeft = leadLen
        val bodyRight = width - leadLen
        bodyRect.set(bodyLeft, cy - bodyHeight / 2f, bodyRight, cy + bodyHeight / 2f)
        val corner = bodyHeight / 2f

        // Leads
        leadPaint.strokeWidth = bodyHeight * 0.18f
        leadPaint.shader = LinearGradient(
            0f, cy - leadPaint.strokeWidth,
            0f, cy + leadPaint.strokeWidth,
            intArrayOf(0xFFD8D8D8.toInt(), 0xFF9A9A9A.toInt(), 0xFFE8E8E8.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawLine(dp(4f), cy, bodyLeft + corner * 0.35f, cy, leadPaint)
        canvas.drawLine(bodyRight - corner * 0.35f, cy, width - dp(4f), cy, leadPaint)

        // Ceramic body
        bodyPaint.shader = LinearGradient(
            0f, bodyRect.top,
            0f, bodyRect.bottom,
            intArrayOf(0xFFF0E6D2.toInt(), 0xFFD2C2A4.toInt(), 0xFFB8A888.toInt()),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(bodyRect, corner, corner, bodyPaint)
        canvas.drawRoundRect(bodyRect, corner, corner, bodyStrokePaint)

        // Soft top highlight on ceramic
        highlightPaint.shader = LinearGradient(
            0f, bodyRect.top,
            0f, bodyRect.centerY(),
            intArrayOf(0x66FFFFFF, 0x00FFFFFF),
            null,
            Shader.TileMode.CLAMP
        )
        val highlight = RectF(
            bodyRect.left + corner * 0.2f,
            bodyRect.top + dp(2f),
            bodyRect.right - corner * 0.2f,
            bodyRect.centerY()
        )
        canvas.drawRoundRect(highlight, corner * 0.5f, corner * 0.5f, highlightPaint)

        drawBands(canvas)
    }

    private fun drawBands(canvas: Canvas) {
        bandHitRects.clear()
        // Real axial resistors: band group sits near the body center,
        // with clear ceramic margins at both rounded ends (not edge-to-edge).
        val bodyWidth = bodyRect.width()
        val clusterFraction = when (bandCount) {
            3 -> 0.36f
            4 -> 0.42f
            5 -> 0.48f
            else -> 0.52f
        }
        val clusterWidth = bodyWidth * clusterFraction
        val clusterLeft = bodyRect.centerX() - clusterWidth / 2f
        val bandTop = bodyRect.top + dp(1.5f)
        val bandBottom = bodyRect.bottom - dp(1.5f)

        // Slightly wider gap before the last band (tolerance / TCR), as on photos.
        val normalGap = clusterWidth * 0.045f
        val toleranceGap = if (bandCount >= 4) clusterWidth * 0.10f else normalGap
        val gapSlots = bandCount - 1
        val extraGaps = if (bandCount >= 4) 1 else 0
        val totalGap = normalGap * (gapSlots - extraGaps) + toleranceGap * extraGaps
        val bandWidth = (clusterWidth - totalGap) / bandCount

        var left = clusterLeft
        repeat(bandCount) { index ->
            val rect = RectF(left, bandTop, left + bandWidth, bandBottom)
            bandHitRects.add(RectF(rect))

            val color = bandColors[index]
            val solid = ContextCompat.getColor(context, color.colorRes)
            bandPaint.shader = LinearGradient(
                0f, rect.top,
                0f, rect.bottom,
                intArrayOf(lighten(solid, 0.18f), solid, darken(solid, 0.18f)),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(rect, bandPaint)

            chevronPaint.color = ContextCompat.getColor(
                context,
                if (color.darkText) R.color.black else R.color.white
            )
            val textY = rect.centerY() - (chevronPaint.descent() + chevronPaint.ascent()) / 2f
            canvas.drawText("▼", rect.centerX(), textY, chevronPaint)

            val gapAfter = if (index == bandCount - 2 && bandCount >= 4) toleranceGap else normalGap
            left = rect.right + gapAfter
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val index = bandHitRects.indexOfFirst { it.contains(event.x, event.y) }
            if (index >= 0) {
                onBandClick?.invoke(index)
                return true
            }
        }
        return event.action == MotionEvent.ACTION_DOWN || super.onTouchEvent(event)
    }

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

    private fun lighten(color: Int, amount: Float): Int {
        val a = color ushr 24
        val r = min(255, (((color shr 16) and 0xFF) + (255 * amount)).toInt())
        val g = min(255, (((color shr 8) and 0xFF) + (255 * amount)).toInt())
        val b = min(255, ((color and 0xFF) + (255 * amount)).toInt())
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun darken(color: Int, amount: Float): Int {
        val a = color ushr 24
        val factor = 1f - amount
        val r = (((color shr 16) and 0xFF) * factor).toInt()
        val g = (((color shr 8) and 0xFF) * factor).toInt()
        val b = ((color and 0xFF) * factor).toInt()
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }
}
