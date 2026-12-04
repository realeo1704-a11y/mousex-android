package dev.mousex.android.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.accessibilityservice.GestureDescription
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
    private var lastScrollAt = 0L
    private var lastHoverLogAt = 0L

    private val config: MouseConfig
        get() = MouseXApp.prefs.config.value

    override fun onServiceConnected() {
        super.onServiceConnected()
        BridgeBus.connected.value = true
        overlay = CursorOverlay(this)
        applyBridgeMode()
        BridgeBus.push("servizio", "MouseX Bridge connesso")
        configJob?.cancel()
        configJob = scope.launch {
            MouseXApp.prefs.config
                .map { it.bridgeEnabled to it.showCursor }
                .distinctUntilChanged()
                .collect { applyBridgeMode() }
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
            MotionEvent.ACTION_HOVER_MOVE -> {
                cursorX = event.x
                cursorY = event.y
                if (config.showCursor) overlay?.show(cursorX, cursorY)
                logHover()
            }

            MotionEvent.ACTION_HOVER_EXIT -> overlay?.hide()

            MotionEvent.ACTION_BUTTON_PRESS -> {
                cursorX = event.x
                cursorY = event.y
                val button = MouseButton.fromId(event.actionButton) ?: return
                val action = config.mapping[button] ?: MouseAction.NONE
                BridgeBus.push("tasto", button.title + "  →  " + action.title)
                haptic()
                perform(action)
            }

            MotionEvent.ACTION_SCROLL -> {
                cursorX = event.x
                cursorY = event.y
                if (config.showCursor) overlay?.show(cursorX, cursorY)
                val vertical = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
                val horizontal = event.getAxisValue(MotionEvent.AXIS_HSCROLL)
                if (vertical != 0f || horizontal != 0f) {
                    injectScroll(cursorX, cursorY, horizontal, vertical)
                    BridgeBus.push(
                        "scroll",
                        "orizzontale " + horizontal + " · verticale " + vertical
                    )
                }
            }
        }
    }

    private fun applyBridgeMode() {
        val config = config
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val info = serviceInfo ?: return
            val sources = if (config.bridgeEnabled) {
                InputDevice.SOURCE_MOUSE or
                    InputDevice.SOURCE_MOUSE_RELATIVE or
                    InputDevice.SOURCE_TOUCHPAD or
                    InputDevice.SOURCE_TRACKBALL
            } else {
                0
            }
            if (info.motionEventSources != sources) {
                info.motionEventSources = sources
                info.flags = info.flags or AccessibilityServiceInfo.FLAG_SEND_MOTION_EVENTS
                serviceInfo = info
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

    private fun injectScroll(x: Float, y: Float, horizontal: Float, vertical: Float) {
        val now = SystemClock.uptimeMillis()
        if (now - lastScrollAt < 60L) return
        lastScrollAt = now
        val step = (config.scrollStepDp * resources.displayMetrics.density)
            .coerceAtLeast(24f)
        val direction = if (config.invertScroll) -1f else 1f
        val dy = if (vertical != 0f) step * vertical.sign() * direction else 0f
        val dx = if (horizontal != 0f) -step * horizontal.sign() * direction else 0f
        if (dy == 0f && dx == 0f) return
        val startX = x.coerceIn(1f, resources.displayMetrics.widthPixels - 1f)
        val startY = y.coerceIn(1f, resources.displayMetrics.heightPixels - 1f)
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(startX + dx, startY + dy)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 110)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }

    private fun Float.sign(): Float = if (this > 0f) 1f else -1f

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
    }
}
