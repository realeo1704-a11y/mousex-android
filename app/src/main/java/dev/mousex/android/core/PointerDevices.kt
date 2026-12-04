package dev.mousex.android.core

import android.content.Context
import android.hardware.input.InputManager
import android.provider.Settings
import android.view.InputDevice

data class PointerDevice(
    val id: Int,
    val name: String,
    val vendorId: Int,
    val productId: Int,
    val sources: Int,
    val isExternal: Boolean
) {
    val kind: String
        get() = when {
            sources and InputDevice.SOURCE_TOUCHPAD != 0 -> "Touchpad"
            sources and InputDevice.SOURCE_TRACKBALL != 0 -> "Trackball"
            sources and InputDevice.SOURCE_MOUSE != 0 -> "Mouse"
            else -> "Puntatore"
        }

    val hardwareId: String
        get() = String.format("VID %04X · PID %04X", vendorId, productId)
}

object PointerDevices {

    const val POINTER_SPEED_KEY = "pointer_speed"
    const val MIN_SPEED = -7
    const val MAX_SPEED = 7

    fun list(context: Context): List<PointerDevice> {
        val manager = context.getSystemService(InputManager::class.java) ?: return emptyList()
        return manager.inputDeviceIds.toList().mapNotNull { manager.getInputDevice(it) }
            .filter { device ->
                !device.isVirtual &&
                    (device.sources and InputDevice.SOURCE_TOUCHSCREEN) == 0 &&
                    (device.sources and (
                        InputDevice.SOURCE_MOUSE or
                            InputDevice.SOURCE_TOUCHPAD or
                            InputDevice.SOURCE_TRACKBALL
                        )) != 0
            }
            .map { device ->
                PointerDevice(
                    id = device.id,
                    name = device.name ?: "Dispositivo " + device.id,
                    vendorId = device.vendorId,
                    productId = device.productId,
                    sources = device.sources,
                    isExternal = device.isExternal
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    fun currentSpeed(context: Context): Int = runCatching {
        Settings.System.getInt(context.contentResolver, POINTER_SPEED_KEY, 0)
    }.getOrDefault(0)

    fun canWriteSpeed(context: Context): Boolean = runCatching {
        Settings.System.canWrite(context)
    }.getOrDefault(false)

    fun writeSpeed(context: Context, value: Int): Boolean = runCatching {
        Settings.System.putInt(
            context.contentResolver,
            POINTER_SPEED_KEY,
            value.coerceIn(MIN_SPEED, MAX_SPEED)
        )
    }.getOrDefault(false)
}
