package dev.mousex.android.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import dev.mousex.android.core.CursorStyle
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
        sizeDp: Int
    ) {
        val sizePx = (sizeDp.coerceIn(16, 120) * density).toInt().coerceAtLeast(16)
        val colorInt = color.toInt()
        if (view == null || view?.style != style || view?.sizePx != sizePx || view?.color != colorInt) {
            rebuild(style, colorInt, sizePx)
        }
        val layout = params ?: return
        layout.x = if (style == CursorStyle.RING) {
            (x - sizePx / 2f).toInt()
        } else {
            (x - 2 * density).toInt()
        }
        layout.y = if (style == CursorStyle.RING) {
            (y - sizePx / 2f).toInt()
        } else {
            (y - 2 * density).toInt()
        }
        runCatching { windowManager?.updateViewLayout(view, layout) }
    }

    fun hide() {
        val current = view ?: return
        runCatching { windowManager?.removeView(current) }
        view = null
        params = null
    }

    private fun rebuild(style: CursorStyle, color: Int, sizePx: Int) {
        hide()
        val manager = windowManager ?: return
        val dot = CursorView(context, style, color, sizePx)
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
        val color: Int,
        val sizePx: Int
    ) : View(context) {

        private val density = context.resources.displayMetrics.density
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.FILL
            color = this@CursorView.color
        }
        private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.6f * density
            color = MxColors.onColor(this@CursorView.color)
        }
        private val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        private val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = 0x55000000
        }

        init {
            setWillNotDraw(false)
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            if (style == CursorStyle.RING) {
                val inset = stroke.strokeWidth / 2f + 1f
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
                        strokeWidth = 2.2f * density
                    }
                )
                return
            }
            val path = arrowPath(w, h, style == CursorStyle.HONOR)
            canvas.save()
            canvas.translate(1.2f * density, 1.8f * density)
            canvas.drawPath(path, shadow)
            canvas.restore()
            canvas.drawPath(path, fill)
            canvas.drawPath(path, stroke)
            when (style) {
                CursorStyle.REALME -> {
                    accent.color = 0xFFFFC915.toInt()
                    canvas.drawCircle(w * 0.47f, h * 0.83f, 2.2f * density, accent)
                }
                CursorStyle.HONOR -> {
                    accent.color = 0xFF2F7DFF.toInt()
                    canvas.drawCircle(w * 0.47f, h * 0.83f, 2.2f * density, accent)
                }
                else -> Unit
            }
        }

        private fun arrowPath(w: Float, h: Float, rounded: Boolean): Path {
            val path = Path()
            val points = if (rounded) {
                floatArrayOf(
                    0.04f, 0.03f,
                    0.04f, 0.80f,
                    0.25f, 0.62f,
                    0.39f, 0.95f,
                    0.54f, 0.88f,
                    0.41f, 0.56f,
                    0.64f, 0.54f
                )
            } else {
                floatArrayOf(
                    0.03f, 0.02f,
                    0.03f, 0.78f,
                    0.23f, 0.60f,
                    0.37f, 0.94f,
                    0.52f, 0.87f,
                    0.39f, 0.55f,
                    0.61f, 0.53f
                )
            }
            path.moveTo(points[0] * w, points[1] * h)
            var index = 2
            while (index < points.size) {
                path.lineTo(points[index] * w, points[index + 1] * h)
                index += 2
            }
            path.close()
            return path
        }
    }
}