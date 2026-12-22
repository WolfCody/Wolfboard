package dev.patrickgold.florisboard.ime.text.keyboard

/** Geometry/label policy only; actual touch bounds and long-press data remain unchanged. */
internal object ComfortKeyLayout {
    fun columnCount(rows: List<List<Int>>): Int =
        rows.filter { row -> row.isNotEmpty() && row.all { Character.isLetter(it) } }
            .maxOfOrNull { it.size }
            ?.coerceAtLeast(10) ?: 10

    fun showHintLabel(code: Int, showLetterHints: Boolean): Boolean =
        showLetterHints || !Character.isLetter(code)
}
