package dev.mousex.android.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import dev.mousex.android.core.CursorStyle
import dev.mousex.android.core.CustomCursor
import dev.mousex.android.core.MxColors

/**
 * A lightweight accessibility overlay that draws the MouseX pointer.
 * It is not touchable: input keeps flowing to the app below.
 */
class CursorOverlay(private val context: Context) {

    private val windowManager: WindowManager? =
        context.getSystemService(WindowManager::class.java)
    private val density = context.resources.displayMetrics.density

    private var view: CursorView? = null
    private var params: WindowManager.LayoutParams? = null

    fun show(
        x: Float,
        y: Float,
        style: CursorStyle,
        color: Long,
        sizeDp: Int,
        customCursor: CustomCursor? = null
    ) {
        val sizePx = (sizeDp.coerceIn(16, 120) * density).toInt().coerceAtLeast(16)
        val colorInt = color.toInt()
        if (view == null || view?.style != style || view?.customCursor != customCursor ||
            view?.sizePx != sizePx || view?.color != colorInt
        ) {
            rebuild(style, customCursor, colorInt, sizePx)
        }
        val layout = params ?: return
        // Both the cursor studio and the preview promise that the top-left pixel is
        // the click point. Keep custom drawings anchored there too.
        val centered = customCursor == null && !style.tipAtTopLeft
        layout.x = if (centered) (x - sizePx / 2f).toInt() else (x - 2 * density).toInt()
        layout.y = if (centered) (y - sizePx / 2f).toInt() else (y - 2 * density).toInt()
        runCatching { windowManager?.updateViewLayout(view, layout) }
    }

    fun hide() {
        val current = view ?: return
        runCatching { windowManager?.removeView(current) }
        view = null
        params = null
    }

    private fun rebuild(
        style: CursorStyle,
        customCursor: CustomCursor?,
        color: Int,
        sizePx: Int
    ) {
        hide()
        val manager = windowManager ?: return
        val dot = CursorView(context, style, customCursor, color, sizePx)
        val layout = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        runCatching { manager.addView(dot, layout) }
            .onSuccess {
                view = dot
                params = layout
            }
    }

    private class CursorView(
        context: Context,
        val style: CursorStyle,
        val customCursor: CustomCursor?,
        val color: Int,
        val sizePx: Int
    ) : View(context) {

        private val density = context.resources.displayMetrics.density
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = this@CursorView.color
        }
        private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * density
            color = MxColors.onColor(this@CursorView.color)
        }
        private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0x55000000
        }
        private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        init {
            setWillNotDraw(false)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            val drawn = customCursor
            if (drawn != null) {
                drawDrawnCursor(canvas, w, h, drawn)
                return
            }
            when (style) {
                CursorStyle.RING -> drawRing(canvas, w, h)
                CursorStyle.CROSSHAIR -> drawCrosshair(canvas, w, h)
                CursorStyle.DOT -> drawDot(canvas, w, h)
                CursorStyle.SPARK -> drawSpark(canvas, w, h)
                CursorStyle.ARROW, CursorStyle.DIAMOND -> drawPolygon(canvas, w, h)
            }
        }

        private fun drawRing(canvas: Canvas, w: Float, h: Float) {
            val inset = 2.2f * density + 2f
            canvas.drawOval(
                RectF(inset, inset, w - inset, h - inset),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = (this@CursorView.color and 0x00FFFFFF) or 0x33000000
                    style = Paint.Style.FILL
                }
            )
            canvas.drawOval(
                RectF(inset, inset, w - inset, h - inset),
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = this@CursorView.color
                    style = Paint.Style.STROKE
                    strokeWidth = 2.6f * density
                }
            )
            fill.color = this@CursorView.color
            canvas.drawCircle(w / 2f, h / 2f, 2.4f * density, fill)
        }

        private fun drawCrosshair(canvas: Canvas, w: Float, h: Float) {
            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = this@CursorView.color
                style = Paint.Style.STROKE
                strokeWidth = 2.4f * density
                strokeCap = Paint.Cap.ROUND
            }
            val gap = w * 0.18f
            val outer = w * 0.44f
            val cx = w / 2f
            val cy = h / 2f
            canvas.drawLine(cx - outer, cy, cx - gap, cy, line)
            canvas.drawLine(cx + gap, cy, cx + outer, cy, line)
            canvas.drawLine(cx, cy - outer, cx, cy - gap, line)
            canvas.drawLine(cx, cy + gap, cx, cy + outer, line)
            canvas.drawCircle(cx, cy, w * 0.28f, Paint(line).apply { strokeWidth = 1.4f * density })
            canvas.drawCircle(cx, cy, 2.6f * density, fill)
        }

        private fun drawDot(canvas: Canvas, w: Float, h: Float) {
            canvas.drawCircle(
                w / 2f,
                h / 2f,
                w * 0.40f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = (this@CursorView.color and 0x00FFFFFF) or 0x44000000
                    style = Paint.Style.FILL
                }
            )
            fill.color = this@CursorView.color
            canvas.drawCircle(w / 2f, h / 2f, w * 0.24f, fill)
            canvas.drawCircle(w * 0.42f, h * 0.40f, w * 0.07f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xCCFFFFFF.toInt()
            })
        }

        private fun drawSpark(canvas: Canvas, w: Float, h: Float) {
            val points = floatArrayOf(
                0.50f, 0.02f, 0.61f, 0.38f, 0.98f, 0.50f, 0.61f, 0.62f,
                0.50f, 0.98f, 0.39f, 0.62f, 0.02f, 0.50f, 0.39f, 0.38f
            )
            val path = pathOf(points, w, h)
            canvas.save()
            canvas.scale(1.16f, 1.16f, w / 2f, h / 2f)
            canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (this@CursorView.color and 0x00FFFFFF) or 0x33000000
            })
            canvas.restore()
            canvas.drawPath(path, fill)
            canvas.drawPath(path, stroke)
        }

        private fun drawPolygon(canvas: Canvas, w: Float, h: Float) {
            val points = style.polygon ?: return
            val path = pathOf(points, w, h)
            canvas.save()
            canvas.translate(1.2f * density, 1.8f * density)
            canvas.drawPath(path, shadow)
            canvas.restore()
            canvas.drawPath(path, fill)
            canvas.drawPath(path, stroke)
        }

        private fun drawDrawnCursor(canvas: Canvas, w: Float, h: Float, cursor: CustomCursor) {
            val strokeWidth = (w * 0.075f).coerceAtLeast(2f * density)
            glow.color = (this@CursorView.color and 0x00FFFFFF) or 0x44000000
            glow.strokeWidth = strokeWidth * 2.4f
            val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = this@CursorView.color
                style = Paint.Style.STROKE
                this.strokeWidth = strokeWidth
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            cursor.strokes.forEach { points ->
                if (points.size < 4) return@forEach
                val path = Path()
                path.moveTo(points[0] * w, points[1] * h)
                var index = 2
                while (index + 1 < points.size) {
                    path.lineTo(points[index] * w, points[index + 1] * h)
                    index += 2
                }
                canvas.drawPath(path, glow)
                canvas.drawPath(path, line)
            }
        }

        private fun pathOf(points: FloatArray, w: Float, h: Float): Path {
            val path = Path()
            path.moveTo(points[0] * w, points[1] * h)
            var index = 2
            while (index + 1 < points.size) {
                path.lineTo(points[index] * w, points[index + 1] * h)
                index += 2
            }
            path.close()
            return path
        }
    }
}
