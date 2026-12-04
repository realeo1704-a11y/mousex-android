package dev.mousex.android.core

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.pow

data class MxTheme(
    val id: String,
    val name: String,
    val description: String,
    val background: Int,
    val accent: Int,
    val secondary: Int,
    val surface: Int? = null,
    val surfaceHigh: Int? = null,
    val accentSoft: Int? = null,
    val text: Int? = null,
    val muted: Int? = null,
    val outline: Int? = null,
    val danger: Int? = null,
    val builtIn: Boolean = false
) {
    val dark: Boolean get() = MxColors.isDark(background)

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("background", background)
        put("accent", accent)
        put("secondary", secondary)
        put("description", description)
    }

    companion object {
        fun fromJson(json: JSONObject): MxTheme? = runCatching {
            MxTheme(
                id = json.getString("id"),
                name = json.getString("name"),
                description = json.optString("description", "Tema personale"),
                background = json.getInt("background"),
                accent = json.getInt("accent"),
                secondary = json.getInt("secondary"),
                builtIn = false
            )
        }.getOrNull()
    }
}

data class ThemeState(
    val selectedId: String = MxThemes.Ink.id,
    val custom: List<MxTheme> = emptyList()
) {
    val all: List<MxTheme> get() = MxThemes.builtIns + custom
    val selected: MxTheme get() = all.firstOrNull { it.id == selectedId } ?: MxThemes.Ink
}

object MxThemes {

    val Ink = MxTheme(
        id = "ink",
        name = "Ink",
        description = "Il tema originale: nero profondo, lime e teal.",
        background = 0xFF070B0C.toInt(),
        surface = 0xFF10191A.toInt(),
        surfaceHigh = 0xFF172325.toInt(),
        accent = 0xFFC9F94E.toInt(),
        accentSoft = 0xFF283313.toInt(),
        secondary = 0xFF5FE3D0.toInt(),
        text = 0xFFEAF2ED.toInt(),
        muted = 0xFF8CA39D.toInt(),
        outline = 0xFF243234.toInt(),
        danger = 0xFFFF7A6B.toInt(),
        builtIn = true
    )

    val Neon = MxTheme(
        id = "neon",
        name = "Neon",
        description = "Viola notte, magenta e ciano da sala giochi.",
        background = 0xFF0B0714.toInt(),
        surface = 0xFF151022.toInt(),
        surfaceHigh = 0xFF211831.toInt(),
        accent = 0xFFFF5CCB.toInt(),
        accentSoft = 0xFF3A1732.toInt(),
        secondary = 0xFF6EE7FF.toInt(),
        text = 0xFFF5EEFF.toInt(),
        muted = 0xFFA79AB8.toInt(),
        outline = 0xFF332548.toInt(),
        danger = 0xFFFF6B8A.toInt(),
        builtIn = true
    )

    val Paper = MxTheme(
        id = "paper",
        name = "Paper",
        description = "Carta calda e inchiostro: elegante anche di giorno.",
        background = 0xFFF3EFE4.toInt(),
        surface = 0xFFFFFDF7.toInt(),
        surfaceHigh = 0xFFE9E2D3.toInt(),
        accent = 0xFFD9472B.toInt(),
        accentSoft = 0xFFF6D8CE.toInt(),
        secondary = 0xFF1F7A6E.toInt(),
        text = 0xFF1C241F.toInt(),
        muted = 0xFF6D7A72.toInt(),
        outline = 0xFFD6CEBD.toInt(),
        danger = 0xFFB3261E.toInt(),
        builtIn = true
    )

    val Ocean = MxTheme(
        id = "ocean",
        name = "Ocean",
        description = "Blu abissale, ciano e oro per sessioni lunghe.",
        background = 0xFF05121C.toInt(),
        surface = 0xFF0B1E2B.toInt(),
        surfaceHigh = 0xFF11293A.toInt(),
        accent = 0xFF46D9FF.toInt(),
        accentSoft = 0xFF103342.toInt(),
        secondary = 0xFFFFC857.toInt(),
        text = 0xFFE8F6FB.toInt(),
        muted = 0xFF8FA9B5.toInt(),
        outline = 0xFF1D3647.toInt(),
        danger = 0xFFFF7A6B.toInt(),
        builtIn = true
    )

    val builtIns: List<MxTheme> = listOf(Ink, Neon, Paper, Ocean)

    fun resolve(id: String, custom: List<MxTheme>): MxTheme =
        builtIns.firstOrNull { it.id == id }
            ?: custom.firstOrNull { it.id == id }
            ?: Ink

    fun newCustom(name: String, background: Int, accent: Int, secondary: Int): MxTheme = MxTheme(
        id = "custom_" + System.currentTimeMillis().toString(36),
        name = name.trim(),
        description = "Tema personale",
        background = background,
        accent = accent,
        secondary = secondary,
        builtIn = false
    )

    fun encode(list: List<MxTheme>): String = JSONArray().apply {
        list.forEach { put(it.toJson()) }
    }.toString()

    fun decode(raw: String?): List<MxTheme> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.let(MxTheme::fromJson)
            }
        }.getOrDefault(emptyList())
    }

    val backgroundSwatches: List<Pair<String, Int>> = listOf(
        "Onice" to 0xFF070B0C.toInt(),
        "Notte" to 0xFF0A1020.toInt(),
        "Bosco" to 0xFF08140E.toInt(),
        "Carta" to 0xFFF3EFE4.toInt(),
        "Ghiaccio" to 0xFFEAF0F4.toInt()
    )

    val accentSwatches: List<Pair<String, Int>> = listOf(
        "Lime" to 0xFFC9F94E.toInt(),
        "Menta" to 0xFF5FE3D0.toInt(),
        "Ciano" to 0xFF46D9FF.toInt(),
        "Blu" to 0xFF6B9BFF.toInt(),
        "Viola" to 0xFFB388FF.toInt(),
        "Magenta" to 0xFFFF5CCB.toInt(),
        "Corallo" to 0xFFFF7A6B.toInt(),
        "Ambra" to 0xFFFFC857.toInt(),
        "Rosa" to 0xFFFF9EC4.toInt(),
        "Bianco" to 0xFFF2F5F2.toInt()
    )

    val secondarySwatches: List<Pair<String, Int>> = listOf(
        "Teal" to 0xFF5FE3D0.toInt(),
        "Ambra" to 0xFFFFC857.toInt(),
        "Ciano" to 0xFF46D9FF.toInt(),
        "Magenta" to 0xFFFF5CCB.toInt(),
        "Blu" to 0xFF6B9BFF.toInt(),
        "Corallo" to 0xFFFF7A6B.toInt(),
        "Verde" to 0xFF8BD17C.toInt(),
        "Lavanda" to 0xFFC7B9FF.toInt()
    )

    val cursorColors: List<Pair<String, Int>> = listOf(
        "Lime" to 0xFFC9F94E.toInt(),
        "Menta" to 0xFF5FE3D0.toInt(),
        "Ciano" to 0xFF46D9FF.toInt(),
        "Blu" to 0xFF6B9BFF.toInt(),
        "Magenta" to 0xFFFF5CCB.toInt(),
        "Ambra" to 0xFFFFC857.toInt(),
        "Corallo" to 0xFFFF7A6B.toInt(),
        "Bianco" to 0xFFF2F5F2.toInt()
    )
}

object MxColors {

    fun isDark(color: Int): Boolean = luminance(color) < 0.42

    fun luminance(color: Int): Double {
        fun channel(value: Int): Double {
            val s = (value and 0xFF) / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color shr 16) +
            0.7152 * channel(color shr 8) +
            0.0722 * channel(color)
    }

    fun contrast(first: Int, second: Int): Double {
        val a = luminance(first)
        val b = luminance(second)
        val light = maxOf(a, b)
        val dark = minOf(a, b)
        return (light + 0.05) / (dark + 0.05)
    }

    fun blend(first: Int, second: Int, amount: Double): Int {
        val t = amount.coerceIn(0.0, 1.0)
        fun channel(shift: Int): Int {
            val a = (first shr shift) and 0xFF
            val b = (second shr shift) and 0xFF
            return (a + (b - a) * t).toInt().coerceIn(0, 255)
        }
        return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
    }

    fun ensureContrast(foreground: Int, background: Int, minimum: Double): Int {
        if (contrast(foreground, background) >= minimum) return foreground
        val target = if (isDark(background)) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
        var result = foreground
        for (step in 1..12) {
            result = blend(foreground, target, step / 12.0)
            if (contrast(result, background) >= minimum) return result
        }
        return target
    }

    fun onColor(background: Int): Int =
        if (contrast(0xFFFFFFFF.toInt(), background) >= contrast(0xFF111111.toInt(), background)) {
            0xFFFFFFFF.toInt()
        } else {
            0xFF111111.toInt()
        }
}