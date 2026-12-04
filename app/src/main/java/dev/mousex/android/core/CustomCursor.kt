package dev.mousex.android.core

import org.json.JSONArray
import org.json.JSONObject

/** A cursor drawn by the user, stored as normalised polylines in a 0..1 square. */
data class CustomCursor(
    val id: String,
    val name: String,
    val strokes: List<List<Float>> = emptyList()
) {
    val isEmpty: Boolean get() = strokes.isEmpty()
}

object CustomCursors {

    fun newCursor(name: String, strokes: List<List<Float>>): CustomCursor = CustomCursor(
        id = "drawn_" + System.currentTimeMillis().toString(36),
        name = name.trim().ifBlank { "Mio cursore" },
        strokes = normalize(strokes)
    )

    /**
     * The drawing sheet lets people lift the finger between segments. Merge segments whose
     * endpoints are almost touching so the saved cursor is a clean continuous shape instead
     * of looking broken at every finger lift.
     */
    fun normalize(rawStrokes: List<List<Float>>): List<List<Float>> {
        val merged = mutableListOf<MutableList<Float>>()
        rawStrokes.forEach { raw ->
            if (raw.size < 4) return@forEach
            val clean = ArrayList<Float>(raw.size)
            var lastX = Float.NaN
            var lastY = Float.NaN
            var i = 0
            while (i + 1 < raw.size) {
                val x = raw[i].coerceIn(0f, 1f)
                val y = raw[i + 1].coerceIn(0f, 1f)
                if (x.isNaN() || y.isNaN()) {
                    i += 2
                    continue
                }
                if (lastX.isNaN() || kotlin.math.abs(x - lastX) > 0.0001f ||
                    kotlin.math.abs(y - lastY) > 0.0001f
                ) {
                    clean.add(x)
                    clean.add(y)
                    lastX = x
                    lastY = y
                }
                i += 2
            }
            if (clean.size < 4) return@forEach
            val previous = merged.lastOrNull()
            if (previous != null && previous.size >= 2) {
                val dx = clean[0] - previous[previous.size - 2]
                val dy = clean[1] - previous[previous.size - 1]
                if (dx * dx + dy * dy <= 0.035f * 0.035f) {
                    var p = 2
                    while (p + 1 < clean.size) {
                        previous.add(clean[p])
                        previous.add(clean[p + 1])
                        p += 2
                    }
                    return@forEach
                }
            }
            merged.add(clean)
        }
        return merged.take(80).map { it.toList() }
    }

    fun encode(cursors: List<CustomCursor>): String {
        val root = JSONArray()
        cursors.forEach { cursor ->
            val strokes = JSONArray()
            cursor.strokes.forEach { stroke ->
                val points = JSONArray()
                stroke.forEach { value -> points.put(value.toDouble()) }
                strokes.put(points)
            }
            root.put(
                JSONObject()
                    .put("id", cursor.id)
                    .put("name", cursor.name)
                    .put("strokes", strokes)
            )
        }
        return root.toString()
    }

    fun decode(raw: String?): List<CustomCursor> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val root = JSONArray(raw)
            buildList {
                for (i in 0 until root.length()) {
                    val item = root.optJSONObject(i) ?: continue
                    val id = item.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val name = item.optString("name").ifBlank { "Mio cursore" }
                    val encodedStrokes = item.optJSONArray("strokes") ?: JSONArray()
                    val strokes = buildList {
                        for (s in 0 until encodedStrokes.length()) {
                            val points = encodedStrokes.optJSONArray(s) ?: continue
                            if (points.length() < 4) continue
                            val flat = buildList {
                                for (p in 0 until points.length()) {
                                    add(points.optDouble(p, 0.0).toFloat().coerceIn(0f, 1f))
                                }
                            }
                            if (flat.size >= 4) add(flat)
                        }
                    }.take(80)
                    if (strokes.isNotEmpty()) add(CustomCursor(id, name, strokes))
                }
            }
        }.getOrDefault(emptyList())
    }
}
