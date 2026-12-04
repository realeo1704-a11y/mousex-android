package dev.mousex.android.service

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager

/**
 * A lightweight accessibility overlay that draws the MouseX pointer.
 * It is not touchable: input keeps flowing to the app below.
 */
class CursorOverlay(private val context: Context) {

    private val windowManager: WindowManager? =
        context.getSystemService(WindowManager::class.java)
    private val density = context.resources.displayMetrics.density
    private val sizePx = (30 * density).toInt()

    private var view: View? = null
    private var params: WindowManager.LayoutParams? = null

    fun show(x: Float, y: Float) {
        if (view == null) add()
        val layout = params ?: return
        layout.x = (x - sizePx / 2f).toInt()
        layout.y = (y - sizePx / 2f).toInt()
        runCatching { windowManager?.updateViewLayout(view, layout) }
    }

    fun hide() {
        val current = view ?: return
        runCatching { windowManager?.removeView(current) }
        view = null
        params = null
    }

    private fun add() {
        val manager = windowManager ?: return
        val dot = View(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0x33000000)
                setStroke((2 * density).toInt(), 0xFFC9F94E.toInt())
            }
        }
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
}
