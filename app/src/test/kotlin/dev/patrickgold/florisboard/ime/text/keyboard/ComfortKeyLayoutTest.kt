package dev.patrickgold.florisboard.ime.text.keyboard

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class ComfortKeyLayoutTest {
    @Test
    fun `Russian top row determines width and row two stays centered`() {
        val rows = listOf("йцукенгшщзхъ", "фывапролджэ", "ячсмитьбю").map { row -> row.map { it.code } }
        assertEquals(12, ComfortKeyLayout.columnCount(rows))
        assertEquals(12, ComfortKeyLayout.columnCount(listOf("1234567890".map { it.code }) + rows))
    }

    @Test
    fun `Latin and non-letter rows retain ten column base`() {
        assertEquals(10, ComfortKeyLayout.columnCount(listOf("qwertyuiop".map { it.code }, listOf(-11, 65, -7))))
        assertEquals(10, ComfortKeyLayout.columnCount(listOf(listOf(-202, 44, 32, 46, 10))))
        assertEquals(10, ComfortKeyLayout.columnCount(emptyList()))
    }

    @Test
    fun `visual hint option never suppresses punctuation or numeric hints`() {
        assertFalse(ComfortKeyLayout.showHintLabel('й'.code, false))
        assertFalse(ComfortKeyLayout.showHintLabel('A'.code, false))
        assertTrue(ComfortKeyLayout.showHintLabel('й'.code, true))
        assertTrue(ComfortKeyLayout.showHintLabel(','.code, false))
        assertTrue(ComfortKeyLayout.showHintLabel('2'.code, false))
    }
}
