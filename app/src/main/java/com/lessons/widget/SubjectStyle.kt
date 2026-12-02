package com.lessons.widget

/** Иконка (эмодзи) и цвет для каждого предмета. */
object SubjectStyle {
    data class S(val emoji: String, val color: Int)

    /** Короткое название для виджета, чтобы влезало в одну строку. */
    fun short(subject: String): String {
        val s = subject.lowercase()
        return when {
            "изобраз" in s -> "ИЗО"
            "физическая" in s || "физкульт" in s -> "Физ-ра"
            "англ" in s -> "Английский"
            "русск" in s -> "Русский"
            "труд" in s -> "Труд"
            "россия" in s -> "Мои горизонты"
            "разговор" in s -> "Разговоры о важном"
            else -> subject
        }
    }

    /** Насыщенный, но тёмный фон виджета под цвет предмета (f = доля цвета предмета, остальное чёрный). */
    fun deep(color: Int, f: Float = 0.62f): Int {
        val r = ((color shr 16 and 0xFF) * f).toInt()
        val g = ((color shr 8 and 0xFF) * f).toInt()
        val b = ((color and 0xFF) * f).toInt()
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun of(subject: String): S {
        val s = subject.lowercase()
        return when {
            "матем" in s -> S("📐", 0xFF4C8DFF.toInt())
            "русск" in s -> S("✏️", 0xFFFF7A59.toInt())
            "литер" in s -> S("📖", 0xFFB06AFF.toInt())
            "истор" in s -> S("🏛️", 0xFFE0A030.toInt())
            "геогр" in s -> S("🌍", 0xFF2FBF8F.toInt())
            "биол" in s -> S("🌿", 0xFF4CC24C.toInt())
            "англ" in s -> S("🇬🇧", 0xFF4C6CFF.toInt())
            "физическая" in s || "физкульт" in s -> S("⚽", 0xFFFF5C5C.toInt())
            "труд" in s -> S("🔧", 0xFF9AA0B0.toInt())
            "изобраз" in s -> S("🎨", 0xFFFF6AB0.toInt())
            "музык" in s -> S("🎵", 0xFF5CD0FF.toInt())
            "разговор" in s -> S("💬", 0xFF59C2FF.toInt())
            "россия" in s -> S("🧭", 0xFF5C7CFF.toInt())
            else -> S("📚", 0xFF8B9DFF.toInt())
        }
    }
}
