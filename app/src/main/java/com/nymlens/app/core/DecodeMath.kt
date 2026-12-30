package com.nymlens.app.core

import kotlin.math.max
import kotlin.math.roundToInt

/** Pure size maths for decoding large photos without running out of memory. */
object DecodeMath {
    /** Power-of-two sample size that keeps the decoded long side at or above [maxSide] (fine scaling follows). */
    fun sampleSize(w: Int, h: Int, maxSide: Int): Int {
        require(maxSide > 0)
        if (w <= 0 || h <= 0) return 1
        var s = 1
        val long = max(w, h)
        while (long / (s * 2) >= maxSide) s *= 2
        return s
    }

    /** Output size whose long side is at most [maxSide], keeping the aspect ratio; never upscales, never 0. */
    fun targetSize(w: Int, h: Int, maxSide: Int): Pair<Int, Int> {
        if (w <= 0 || h <= 0) return 1 to 1
        val long = max(w, h)
        if (long <= maxSide) return w to h
        val k = maxSide.toDouble() / long
        return (w * k).roundToInt().coerceIn(1, maxSide) to (h * k).roundToInt().coerceIn(1, maxSide)
    }

    /** Bytes an ARGB_8888 bitmap of this size needs. */
    fun argbBytes(w: Int, h: Int): Long = w.toLong() * h.toLong() * 4L

    /** Image types NymLens can open (everything Android decodes natively on API 26+, plus HEIF/AVIF on newer phones). */
    fun isImageMime(mime: String?): Boolean {
        if (mime == null) return true // unknown: let the decoder decide
        val m = mime.lowercase()
        return m.startsWith("image/") || m == "application/octet-stream"
    }

    /** Clockwise rotation and mirroring for an EXIF orientation value (1..8). */
    fun exifTransform(orientation: Int): Pair<Int, Boolean> = when (orientation) {
        2 -> 0 to true
        3 -> 180 to false
        4 -> 180 to true
        5 -> 90 to true
        6 -> 90 to false
        7 -> 270 to true
        8 -> 270 to false
        else -> 0 to false
    }
}
