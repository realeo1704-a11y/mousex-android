package dev.mousex.android.core

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MouseXPrefs(context: Context) {

    private val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val _config = MutableStateFlow(read())
    val config: StateFlow<MouseConfig> = _config.asStateFlow()

    private val _themes = MutableStateFlow(readThemes())
    val themes: StateFlow<ThemeState> = _themes.asStateFlow()

    private val _customCursors = MutableStateFlow(readCustomCursors())
    val customCursors: StateFlow<List<CustomCursor>> = _customCursors.asStateFlow()

    init {
        sp.registerOnSharedPreferenceChangeListener { _, _ ->
            _config.value = read()
            _themes.value = readThemes()
            _customCursors.value = readCustomCursors()
        }
    }

    fun update(transform: (MouseConfig) -> MouseConfig) {
        write(transform(_config.value))
        _config.value = read()
    }

    fun setAction(button: MouseButton, action: MouseAction) {
        update { it.copy(mapping = it.mapping + (button to action)) }
    }

    fun selectTheme(id: String) {
        sp.edit().putString(KEY_THEME_ID, id).apply()
        _themes.value = readThemes()
    }

    fun saveTheme(theme: MxTheme) {
        val current = _themes.value.custom.filterNot { it.id == theme.id } + theme
        sp.edit()
            .putString(KEY_CUSTOM_THEMES, MxThemes.encode(current))
            .putString(KEY_THEME_ID, theme.id)
            .apply()
        _themes.value = readThemes()
    }

    fun saveCursor(cursor: CustomCursor) {
        val current = _customCursors.value.filterNot { it.id == cursor.id } + cursor
        sp.edit()
            .putString(KEY_CUSTOM_CURSORS, CustomCursors.encode(current))
            .apply()
        _customCursors.value = readCustomCursors()
        update { it.copy(customCursorId = cursor.id) }
    }

    fun deleteCursor(id: String) {
        val current = _customCursors.value.filterNot { it.id == id }
        sp.edit()
            .putString(KEY_CUSTOM_CURSORS, CustomCursors.encode(current))
            .apply()
        if (_config.value.customCursorId == id) {
            update { it.copy(customCursorId = "", cursorStyle = CursorStyle.RING) }
        }
        _customCursors.value = readCustomCursors()
    }

    fun deleteTheme(id: String) {
        val current = _themes.value.custom.filterNot { it.id == id }
        val selected = if (_themes.value.selectedId == id) MxThemes.Ink.id else _themes.value.selectedId
        sp.edit()
            .putString(KEY_CUSTOM_THEMES, MxThemes.encode(current))
            .putString(KEY_THEME_ID, selected)
            .apply()
        _themes.value = readThemes()
    }

    private fun read(): MouseConfig {
        val stored = MouseButton.entries.associateWith { button ->
            MouseAction.fromName(sp.getString(KEY_MAPPING + button.name, null))
        }
        val mapping = if (stored.values.all { it == MouseAction.NONE }) {
            MappingPresets.default.mapping
        } else {
            stored
        }
        return MouseConfig(
            bridgeEnabled = sp.getBoolean(KEY_ENABLED, false),
            mapping = mapping,
            longPressMs = sp.getInt(KEY_LONG_PRESS, 650),
            scrollStepDp = sp.getInt(KEY_SCROLL_STEP, 64),
            invertScroll = sp.getBoolean(KEY_INVERT_SCROLL, false),
            haptics = sp.getBoolean(KEY_HAPTICS, true),
            showCursor = sp.getBoolean(KEY_SHOW_CURSOR, false),
            cursorColor = sp.getLong(KEY_CURSOR_COLOR, 0xFFC9F94E),
            cursorSizeDp = sp.getInt(KEY_CURSOR_SIZE, 30),
            cursorStyle = CursorStyle.fromName(sp.getString(KEY_CURSOR_STYLE, null)),
            customCursorId = sp.getString(KEY_CUSTOM_CURSOR_ID, "").orEmpty(),
            launchTarget = sp.getString(KEY_LAUNCH_TARGET, "").orEmpty(),
            launchTargetLabel = sp.getString(KEY_LAUNCH_TARGET_LABEL, "").orEmpty(),
            shellCommand = sp.getString(KEY_SHELL, "input keyevent KEYCODE_MEDIA_PLAY_PAUSE")
                ?: "input keyevent KEYCODE_MEDIA_PLAY_PAUSE"
        )
    }

    private fun readCustomCursors(): List<CustomCursor> =
        CustomCursors.decode(sp.getString(KEY_CUSTOM_CURSORS, null))

    private fun readThemes(): ThemeState {
        val custom = MxThemes.decode(sp.getString(KEY_CUSTOM_THEMES, null))
        val all = MxThemes.builtIns + custom
        val stored = sp.getString(KEY_THEME_ID, MxThemes.Ink.id) ?: MxThemes.Ink.id
        val selected = if (all.any { it.id == stored }) stored else MxThemes.Ink.id
        return ThemeState(selectedId = selected, custom = custom)
    }

    private fun write(config: MouseConfig) {
        sp.edit().apply {
            putBoolean(KEY_ENABLED, config.bridgeEnabled)
            putInt(KEY_LONG_PRESS, config.longPressMs)
            putInt(KEY_SCROLL_STEP, config.scrollStepDp)
            putBoolean(KEY_INVERT_SCROLL, config.invertScroll)
            putBoolean(KEY_HAPTICS, config.haptics)
            putBoolean(KEY_SHOW_CURSOR, config.showCursor)
            putLong(KEY_CURSOR_COLOR, config.cursorColor)
            putInt(KEY_CURSOR_SIZE, config.cursorSizeDp)
            putString(KEY_CURSOR_STYLE, config.cursorStyle.name)
            putString(KEY_CUSTOM_CURSOR_ID, config.customCursorId)
            putString(KEY_LAUNCH_TARGET, config.launchTarget)
            putString(KEY_LAUNCH_TARGET_LABEL, config.launchTargetLabel)
            putString(KEY_SHELL, config.shellCommand)
            config.mapping.forEach { (button, action) ->
                putString(KEY_MAPPING + button.name, action.name)
            }
        }.apply()
    }

    companion object {
        private const val PREFS = "mousex_prefs"
        private const val KEY_ENABLED = "bridge_enabled"
        private const val KEY_MAPPING = "mapping_"
        private const val KEY_LONG_PRESS = "long_press_ms"
        private const val KEY_SCROLL_STEP = "scroll_step"
        private const val KEY_INVERT_SCROLL = "invert_scroll"
        private const val KEY_HAPTICS = "haptics"
        private const val KEY_SHOW_CURSOR = "show_cursor"
        private const val KEY_CURSOR_COLOR = "cursor_color"
        private const val KEY_CURSOR_SIZE = "cursor_size"
        private const val KEY_CURSOR_STYLE = "cursor_style"
        private const val KEY_CUSTOM_CURSOR_ID = "custom_cursor_id"
        private const val KEY_CUSTOM_CURSORS = "custom_cursors"
        private const val KEY_THEME_ID = "theme_id"
        private const val KEY_CUSTOM_THEMES = "custom_themes"
        private const val KEY_LAUNCH_TARGET = "launch_target"
        private const val KEY_LAUNCH_TARGET_LABEL = "launch_target_label"
        private const val KEY_SHELL = "shell_command"
    }
}