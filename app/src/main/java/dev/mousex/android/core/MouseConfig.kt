package dev.mousex.android.core

data class MouseConfig(
    val bridgeEnabled: Boolean = false,
    val mapping: Map<MouseButton, MouseAction> = MappingPresets.default.mapping,
    val longPressMs: Int = 650,
    val scrollStepDp: Int = 64,
    val invertScroll: Boolean = false,
    val haptics: Boolean = true,
    val showCursor: Boolean = false,
    val cursorColor: Long = 0xFFC9F94E,
    val cursorSizeDp: Int = 30,
    val cursorStyle: CursorStyle = CursorStyle.RING,
    val customCursorId: String = "",
    val launchTarget: String = "",
    val launchTargetLabel: String = "",
    val shellCommand: String = "input keyevent KEYCODE_MEDIA_PLAY_PAUSE"
)