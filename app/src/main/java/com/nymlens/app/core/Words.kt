package com.nymlens.app.core

/** One recognized word with its box in the bitmap's pixel coordinates. */
data class Word(val text: String, val left: Int, val top: Int, val right: Int, val bottom: Int, val line: Int) {
    fun contains(x: Float, y: Float, pad: Float = 0f) = x >= left - pad && x <= right + pad && y >= top - pad && y <= bottom + pad
}

data class OcrResult(val text: String, val words: List<Word>) {
    val isEmpty get() = text.isBlank()
}

object Words {
    /** Joins the selected words in reading order: words on one line with spaces, lines with newlines. */
    fun join(words: List<Word>, selected: Set<Int>): String {
        val picked = selected.filter { it in words.indices }.sorted().map { words[it] }
        if (picked.isEmpty()) return ""
        val byLine = picked.groupBy { it.line }.toSortedMap()
        return byLine.values.joinToString("\n") { line -> line.sortedBy { it.left }.joinToString(" ") { it.text } }
    }

    /** Index of the word under (x, y), preferring the smallest box when they overlap. */
    fun hit(words: List<Word>, x: Float, y: Float, pad: Float): Int? =
        words.withIndex().filter { it.value.contains(x, y, pad) }
            .minByOrNull { (it.value.right - it.value.left).toLong() * (it.value.bottom - it.value.top) }?.index

    fun letterCount(text: String) = text.count { it.isLetterOrDigit() }

    /**
     * Splits recognized text into paragraphs for translation: lines of one block are joined with
     * spaces (OCR breaks sentences at the edge of the photo), blank lines separate paragraphs.
     * Hyphenated line ends ("trans-\nlate") are rejoined.
     */
    fun paragraphs(text: String): List<String> =
        text.replace("\r\n", "\n").split(Regex("\n\\s*\n"))
            .map { p -> p.trim().replace(Regex("(\\p{L})-\n(\\p{Ll})"), "$1$2").replace(Regex("\\s*\n\\s*"), " ").trim() }
            .filter { it.isNotEmpty() }
}
