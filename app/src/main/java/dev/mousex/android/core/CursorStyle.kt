package dev.mousex.android.core

enum class CursorStyle(
    val title: String,
    val subtitle: String,
    val tipAtTopLeft: Boolean = false,
    val polygon: FloatArray? = null
) {
    RING(
        "Anello",
        "Cerchio luminoso con punto centrale"
    ),
    ARROW(
        "Freccia",
        "Freccia classica piena con bordo scuro",
        tipAtTopLeft = true,
        polygon = floatArrayOf(
            0.02f, 0.00f,
            0.02f, 0.76f,
            0.22f, 0.58f,
            0.36f, 0.94f,
            0.52f, 0.87f,
            0.38f, 0.52f,
            0.64f, 0.50f
        )
    ),
    CROSSHAIR(
        "Mirino",
        "Mirino aperto con tacche e punto"
    ),
    DOT(
        "Punto",
        "Punto pieno con alone morbido"
    ),
    DIAMOND(
        "Rombo",
        "Rombo pieno centrato sul click",
        polygon = floatArrayOf(
            0.50f, 0.02f,
            0.98f, 0.50f,
            0.50f, 0.98f,
            0.02f, 0.50f
        )
    ),
    SPARK(
        "Lampo",
        "Stella a quattro punte con bagliore"
    );

    companion object {
        fun fromName(value: String?): CursorStyle = when (value) {
            "REALME", "HONOR", "SAMSUNG" -> ARROW
            else -> entries.firstOrNull { it.name == value } ?: RING
        }
    }
}
