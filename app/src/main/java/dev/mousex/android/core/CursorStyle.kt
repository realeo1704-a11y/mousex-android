package dev.mousex.android.core

enum class CursorStyle(
    val title: String,
    val subtitle: String
) {
    RING("MouseX", "Anello luminoso con centro trasparente"),
    REALME("Realme C71", "Freccia bianca con dettaglio giallo realme UI"),
    HONOR("Honor", "Freccia arrotondata in stile MagicOS"),
    SAMSUNG("Samsung", "Freccia DeX / One UI con ombra morbida");

    companion object {
        fun fromName(value: String?): CursorStyle =
            entries.firstOrNull { it.name == value } ?: RING
    }
}