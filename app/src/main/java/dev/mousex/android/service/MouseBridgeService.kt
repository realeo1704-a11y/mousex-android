package dev.mousex.android.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.accessibilityservice.AccessibilityService.GestureResultCallback
import android.content.Intent
import android.graphics.Path
import android.view.InputDevice
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent
import dev.mousex.android.MouseXApp
import dev.mousex.android.core.MouseAction
import dev.mousex.android.core.CustomCursor
import dev.mousex.android.core.MouseButton
import dev.mousex.android.core.MouseConfig
import dev.mousex.android.core.ShizukuManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MouseBridgeService : AccessibilityService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var configJob: Job? = null
    private var overlay: CursorOverlay? = null

    private var cursorX = 0f
    private var cursorY = 0f
    private var lastHoverLogAt = 0L
    private var scrollInProgress = false
    private var pendingScrollX = 0f
    private var pendingScrollY = 0f
    private var lastScrollX = 0f
    private var lastScrollY = 0f

    private val scrollCallback = object : GestureResultCallback() {
        override fun onCompleted(gestureDescription: GestureDescription?) {
            scrollInProgress = false
            dispatchNextScroll()
        }

        override fun onCancelled(gestureDescription: GestureDescription?) {
            scrollInProgress = false
            dispatchNextScroll()
        }
    }

    private val config: MouseConfig
        get() = MouseXApp.prefs.config.value

    override fun onServiceConnected() {
        super.onServiceConnected()
        val metrics = resources.displayMetrics
        if (cursorX <= 0f || cursorY <= 0f) {
            cursorX = metrics.widthPixels / 2f
            cursorY = metrics.heightPixels / 2f
        }
        BridgeBus.connected.value = true
        overlay = CursorOverlay(this)
        applyBridgeMode()
        BridgeBus.push("servizio", "MouseX Bridge connesso")
        configJob?.cancel()
        configJob = scope.launch {
            MouseXApp.prefs.config
                .map {
                    listOf(
                        it.bridgeEnabled,
                        it.showCursor,
                        it.cursorStyle,
                        it.cursorColor,
                        it.cursorSizeDp,
                        it.customCursorId
                    )
                }
                .distinctUntilChanged()
                .collect {
                    applyBridgeMode()
                    if (config.bridgeEnabled && config.showCursor) {
                        overlay?.show(
                            cursorX,
                            cursorY,
                            config.cursorStyle,
                            config.cursorColor,
                            config.cursorSizeDp,
                            drawnCursor()
                        )
                    }
                }
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        teardown()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        teardown()
        scope.cancel()
        super.onDestroy()
    }

    override fun onInterrupt() {
        BridgeBus.push("servizio", "Servizio interrotto dal sistema")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // MouseX only needs motion events; window events are ignored on purpose.
    }

    override fun onMotionEvent(event: MotionEvent) {
        if (!config.bridgeEnabled) return
        when (event.actionMasked) {
            MotionEvent.ACTION_HOVER_ENTER,
            MotionEvent.ACTION_HOVER_MOVE,
            MotionEvent.ACTION_MOVE -> {
                trackCursor(event)
                if (config.showCursor) {
                    overlay?.show(
                        cursorX,
                        cursorY,
                        config.cursorStyle,
                        config.cursorColor,
                        config.cursorSizeDp,
                        drawnCursor()
                    )
                }
                logHover()
            }

            MotionEvent.ACTION_HOVER_EXIT -> overlay?.hide()

            MotionEvent.ACTION_BUTTON_PRESS -> {
                trackCursor(event)
                val button = MouseButton.fromId(event.actionButton) ?: return
                val action = config.mapping[button] ?: MouseAction.NONE
                BridgeBus.push("tasto", button.title + "  →  " + action.title)
                haptic()
                perform(action)
            }

            MotionEvent.ACTION_SCROLL -> {
                val metrics = resources.displayMetrics
                if (!isRelative(event)) {
                    if (event.x in 1f..(metrics.widthPixels - 1f)) cursorX = event.x
                    if (event.y in 1f..(metrics.heightPixels - 1f)) cursorY = event.y
                }
                if (cursorX !in 1f..(metrics.widthPixels - 1f)) cursorX = metrics.widthPixels / 2f
                if (cursorY !in 1f..(metrics.heightPixels - 1f)) cursorY = metrics.heightPixels / 2f
                if (config.showCursor) {
                    overlay?.show(
                        cursorX,
                        cursorY,
                        config.cursorStyle,
                        config.cursorColor,
                        config.cursorSizeDp,
                        drawnCursor()
                    )
                }
                val vScroll = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
                val hScroll = event.getAxisValue(MotionEvent.AXIS_HSCROLL)
                val wheel = runCatching { event.getAxisValue(MotionEvent.AXIS_WHEEL) }.getOrDefault(0f)
                val vertical = if (vScroll != 0f) vScroll else wheel
                val horizontal = hScroll
                android.util.Log.i(
                    "MouseX",
                    "scroll source=" + event.source + " x=" + event.x + " y=" + event.y +
                        " v=" + vertical + " h=" + horizontal + " wheel=" + wheel
                )
                if (vertical != 0f || horizontal != 0f) {
                    queueScroll(horizontal, vertical)
                    BridgeBus.push(
                        "scroll",
                        "x " + cursorX.toInt() + " y " + cursorY.toInt() +
                            " · orizzontale " + horizontal + " · verticale " + vertical
                    )
                }
            }
        }
    }

    private fun drawnCursor(): CustomCursor? {
        val id = config.customCursorId
        if (id.isBlank()) return null
        return MouseXApp.prefs.customCursors.value.firstOrNull { it.id == id }
    }

    private fun isRelative(event: MotionEvent): Boolean =
        event.isFromSource(InputDevice.SOURCE_MOUSE_RELATIVE) ||
            event.isFromSource(InputDevice.SOURCE_TRACKBALL)

    private fun trackCursor(event: MotionEvent) {
        val metrics = resources.displayMetrics
        if (isRelative(event)) {
            val relativeX = event.getAxisValue(MotionEvent.AXIS_RELATIVE_X)
            val relativeY = event.getAxisValue(MotionEvent.AXIS_RELATIVE_Y)
            val dx = if (relativeX != 0f) relativeX else event.x
            val dy = if (relativeY != 0f) relativeY else event.y
            cursorX = (cursorX + dx).coerceIn(1f, metrics.widthPixels - 1f)
            cursorY = (cursorY + dy).coerceIn(1f, metrics.heightPixels - 1f)
        } else {
            cursorX = event.x
            cursorY = event.y
        }
    }

    private fun applyBridgeMode() {
        val config = config
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val info = serviceInfo
            if (info == null) {
                android.util.Log.w("MouseX", "applyBridgeMode senza serviceInfo")
                return
            }
            val sources = if (config.bridgeEnabled) {
                InputDevice.SOURCE_MOUSE or
                    InputDevice.SOURCE_MOUSE_RELATIVE or
                    InputDevice.SOURCE_TOUCHPAD or
                    InputDevice.SOURCE_TRACKBALL
            } else {
                0
            }
            val changed = info.motionEventSources != sources
            if (changed) info.motionEventSources = sources
            serviceInfo = info
            android.util.Log.i(
                "MouseX",
                "bridge sources=" + info.motionEventSources + " wanted=" + sources +
                    " flags=" + info.flags + " enabled=" + config.bridgeEnabled
            )
            if (changed) {
                BridgeBus.push(
                    "bridge",
                    if (sources != 0) "Intercettazione mouse attiva" else "Intercettazione in pausa"
                )
            }
        } else {
            BridgeBus.push("bridge", "Richiede Android 14 o successivo")
        }
        if (!config.bridgeEnabled || !config.showCursor) overlay?.hide()
    }

    private fun perform(action: MouseAction) {
        when (action) {
            MouseAction.NONE -> Unit
            MouseAction.TAP -> injectTap(cursorX, cursorY, 55)
            MouseAction.LONG_PRESS -> injectTap(cursorX, cursorY, config.longPressMs.toLong())
            MouseAction.BACK -> performGlobalAction(GLOBAL_ACTION_BACK)
            MouseAction.HOME -> performGlobalAction(GLOBAL_ACTION_HOME)
            MouseAction.RECENTS -> performGlobalAction(GLOBAL_ACTION_RECENTS)
            MouseAction.NOTIFICATIONS -> performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)
            MouseAction.QUICK_SETTINGS -> performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS)
            MouseAction.VOLUME_UP -> adjustVolume(AudioManager.ADJUST_RAISE)
            MouseAction.VOLUME_DOWN -> adjustVolume(AudioManager.ADJUST_LOWER)
            MouseAction.MEDIA_PLAY_PAUSE -> mediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            MouseAction.MEDIA_NEXT -> mediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
            MouseAction.MEDIA_PREV -> mediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            MouseAction.LAUNCH_APP -> launchConfiguredApp()
            MouseAction.SHELL_COMMAND -> runShellCommand()
        }
    }

    private fun injectTap(x: Float, y: Float, durationMs: Long) {
        val metrics = resources.displayMetrics
        val targetX = x.coerceIn(1f, metrics.widthPixels - 1f)
        val targetY = y.coerceIn(1f, metrics.heightPixels - 1f)
        val path = Path().apply { moveTo(targetX, targetY) }
        val stroke = GestureDescription.StrokeDescription(
            path,
            0,
            durationMs.coerceIn(20L, 1500L)
        )
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        if (!dispatchGesture(gesture, null, null)) {
            BridgeBus.push("errore", "Impossibile inviare il tap")
        }
    }

    /**
     * Wheel notches are accumulated while a swipe is being injected. Dispatching a new
     * accessibility gesture cancels the one in progress, so parallel swipes used to swallow
     * almost every scroll notch. One swipe at a time, then consume the queue.
     */
    private fun queueScroll(horizontal: Float, vertical: Float) {
        val metrics = resources.displayMetrics
        val step = (config.scrollStepDp * metrics.density).coerceAtLeast(24f)
        val direction = if (config.invertScroll) -1f else 1f
        // AXIS_VSCROLL is negative when the wheel turns down. A swipe upward (negative dy)
        // scrolls the content down, matching a normal wheel.
        val dy = if (vertical != 0f) step * vertical.coerceIn(-2f, 2f) * direction else 0f
        val dx = if (horizontal != 0f) -step * horizontal.coerceIn(-2f, 2f) * direction else 0f
        if (dy == 0f && dx == 0f) return
        pendingScrollY += dy
        pendingScrollX += dx
        lastScrollX = if (cursorX in 1f..(metrics.widthPixels - 1f)) cursorX else metrics.widthPixels / 2f
        lastScrollY = if (cursorY in 1f..(metrics.heightPixels - 1f)) cursorY else metrics.heightPixels / 2f
        if (config.showCursor) {
            overlay?.show(
                lastScrollX,
                lastScrollY,
                config.cursorStyle,
                config.cursorColor,
                config.cursorSizeDp,
                drawnCursor()
            )
        }
        dispatchNextScroll()
    }

    private fun dispatchNextScroll() {
        if (scrollInProgress) return
        val metrics = resources.displayMetrics
        val step = (config.scrollStepDp * metrics.density).coerceAtLeast(24f)
        val max = step * 2f
        val dx = pendingScrollX.coerceIn(-max, max)
        val dy = pendingScrollY.coerceIn(-max, max)
        if (dx == 0f && dy == 0f) return
        pendingScrollX -= dx
        pendingScrollY -= dy
        val minX = 1f
        val maxX = metrics.widthPixels - 1f
        val minY = 1f
        val maxY = metrics.heightPixels - 1f
        // Keep the full swipe inside the screen even when the pointer is near an edge.
        // Otherwise the end point gets clamped, the gesture becomes a no-op and the
        // notch disappears without scrolling anything.
        val lowX = maxOf(minX, minX - dx)
        val highX = minOf(maxX, maxX - dx)
        val lowY = maxOf(minY, minY - dy)
        val highY = minOf(maxY, maxY - dy)
        val startX = lastScrollX.coerceIn(lowX, highX)
        val startY = lastScrollY.coerceIn(lowY, highY)
        val endX = startX + dx
        val endY = startY + dy
        if (endX == startX && endY == startY) return
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val distance = kotlin.math.hypot(endX - startX, endY - startY)
        val duration = (70f + distance / metrics.density * 1.1f).toLong().coerceIn(80L, 200L)
        val stroke = GestureDescription.StrokeDescription(path, 0, duration)
        scrollInProgress = true
        val sent = dispatchGesture(
            GestureDescription.Builder().addStroke(stroke).build(),
            scrollCallback,
            null
        )
        if (!sent) {
            scrollInProgress = false
            pendingScrollX += dx
            pendingScrollY += dy
            BridgeBus.push("errore", "Impossibile inviare lo scroll")
        }
    }

    private fun adjustVolume(direction: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        runCatching {
            audio.adjustStreamVolume(
                AudioManager.STREAM_MUSIC,
                direction,
                AudioManager.FLAG_SHOW_UI
            )
        }
    }

    private fun mediaKey(keyCode: Int) {
        val audio = getSystemService(AudioManager::class.java) ?: return
        val now = SystemClock.uptimeMillis()
        runCatching {
            audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            audio.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }.onFailure {
            BridgeBus.push("errore", "Tasto media non inviato")
        }
    }

    private fun launchConfiguredApp() {
        val config = config
        if (config.launchTarget.isBlank()) {
            BridgeBus.push("errore", "Nessuna app configurata")
            return
        }
        val intent = packageManager.getLaunchIntentForPackage(config.launchTarget)
        if (intent == null) {
            BridgeBus.push("errore", "App non trovata: " + config.launchTarget)
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { startActivity(intent) }
            .onFailure { BridgeBus.push("errore", "Impossibile avviare l'app") }
    }

    private fun runShellCommand() {
        val command = config.shellCommand
        scope.launch {
            val result = ShizukuManager.exec(command)
            BridgeBus.push("shell", result.summary)
        }
    }

    private fun haptic() {
        if (!config.haptics) return
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Vibrator::class.java)
        } ?: return
        runCatching {
            vibrator.vibrate(VibrationEffect.createOneShot(14, 80))
        }
    }

    private fun logHover() {
        val now = SystemClock.uptimeMillis()
        if (now - lastHoverLogAt < 450L) return
        lastHoverLogAt = now
        BridgeBus.push("cursore", "x " + cursorX.toInt() + " · y " + cursorY.toInt())
    }

    private fun teardown() {
        BridgeBus.connected.value = false
        configJob?.cancel()
        overlay?.hide()
        overlay = null
        scrollInProgress = false
        pendingScrollX = 0f
        pendingScrollY = 0f
    }
}
