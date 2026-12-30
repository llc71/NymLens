package com.nymlens.app.core

import kotlin.math.max
import kotlin.math.min

/** Layout maths for showing a photo. */
object CropMath {
    /** Fit [iw] x [ih] into a [vw] x [vh] view (ContentScale.Fit): returns offsetX, offsetY, scale. */
    fun fit(iw: Int, ih: Int, vw: Float, vh: Float): Triple<Float, Float, Float> {
        if (iw <= 0 || ih <= 0) return Triple(0f, 0f, 1f)
        val s = min(vw / iw, vh / ih)
        return Triple((vw - iw * s) / 2f, (vh - ih * s) / 2f, s)
    }

    /** Scale factor so the longest side is at most [maxSide]. */
    fun downscale(w: Int, h: Int, maxSide: Int): Float = if (max(w, h) <= maxSide) 1f else maxSide.toFloat() / max(w, h)
}
