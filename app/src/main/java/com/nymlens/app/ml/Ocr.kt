package com.nymlens.app.ml

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.japanese.JapaneseTextRecognizerOptions
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.nymlens.app.core.OcrResult
import com.nymlens.app.core.Script
import com.nymlens.app.core.Word
import kotlinx.coroutines.tasks.await
import java.util.Locale

/** Reads text with ML Kit through Google Play services (the readers are fetched once, then work offline). */
class Ocr(private val ctx: Context) {
    private val recognizers = mutableMapOf<Script, TextRecognizer>()

    fun resolve(s: Script): Script = if (s == Script.AUTO) Script.autoFor(Locale.getDefault().language) else s

    private fun recognizer(s: Script): TextRecognizer = synchronized(recognizers) {
        recognizers.getOrPut(s) {
            when (s) {
                Script.DEVANAGARI -> TextRecognition.getClient(DevanagariTextRecognizerOptions.Builder().build())
                Script.CHINESE -> TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
                Script.JAPANESE -> TextRecognition.getClient(JapaneseTextRecognizerOptions.Builder().build())
                Script.KOREAN -> TextRecognition.getClient(KoreanTextRecognizerOptions.Builder().build())
                else -> TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            }
        }
    }

    /** [onDownload] is called if Google Play services first has to fetch the reader. */
    suspend fun recognize(bmp: Bitmap, script: Script, onDownload: () -> Unit = {}): OcrResult {
        val s = resolve(script)
        val rec = recognizer(s)
        Modules.ensure(ctx, "ocr_${s.name}", rec, onDownload)
        val text = rec.process(InputImage.fromBitmap(bmp, 0)).await()
        val words = ArrayList<Word>()
        var line = 0
        val blocks = ArrayList<String>()
        for (block in text.textBlocks) {
            blocks += block.lines.joinToString("\n") { it.text }
            for (l in block.lines) {
                for (el in l.elements) {
                    val b = el.boundingBox ?: continue
                    words += Word(el.text, b.left, b.top, b.right, b.bottom, line)
                }
                line++
            }
        }
        // Blocks are separated by a blank line so translation keeps paragraphs apart.
        return OcrResult(blocks.joinToString("\n\n").trim(), words)
    }

    fun close() = synchronized(recognizers) { recognizers.values.forEach { runCatching { it.close() } }; recognizers.clear() }
}
