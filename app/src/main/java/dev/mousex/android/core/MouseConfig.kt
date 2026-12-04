package dev.mousex.android.core

data class MouseConfig(
    val bridgeEnabled: Boolean = false,
    val mapping: Map<MouseButton, MouseAction> = MappingPresets.default.mapping,
    val longPressMs: Int = 650,
    val scrollStepDp: Int = 64,
    val invertScroll: Boolean = false,
    val haptics: Boolean = true,
    val showCursor: Boolean = false,
    val launchTarget: String = "",
    val launchTargetLabel: String = "",
    val shellCommand: String = "input keyevent KEYCODE_MEDIA_PLAY_PAUSE"
)
