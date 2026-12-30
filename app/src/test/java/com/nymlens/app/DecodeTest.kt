package com.nymlens.app

import com.nymlens.app.core.DecodeMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DecodeMathTest {
    @Test fun smallImageIsNotSampled() {
        assertEquals(1, DecodeMath.sampleSize(1200, 900, 3072))
        assertEquals(1200 to 900, DecodeMath.targetSize(1200, 900, 3072))
    }

    @Test fun fiftyMegapixelPhotoIsSampledAndFitsMemory() {
        // 8160 x 6144 (50 MP) -> sample 2 (4080 x 3072), then scaled to a 3072 long side.
        val s = DecodeMath.sampleSize(8160, 6144, 3072)
        assertEquals(2, s)
        val (w, h) = DecodeMath.targetSize(8160, 6144, 3072)
        assertEquals(3072, w); assertEquals(2313, h)
        assertTrue(DecodeMath.argbBytes(w, h) < 32L * 1024 * 1024)
        // Full-size pixels would be ~200 MB: exactly what must never be allocated.
        assertTrue(DecodeMath.argbBytes(8160, 6144) > 190L * 1024 * 1024)
    }

    @Test fun twoHundredMegapixelPhoto() {
        val s = DecodeMath.sampleSize(16320, 12240, 3072)
        assertEquals(4, s)
        val (w, h) = DecodeMath.targetSize(16320, 12240, 3072)
        assertEquals(3072, w); assertEquals(2304, h)
    }

    @Test fun portraitAndPanorama() {
        assertEquals(2304 to 3072, DecodeMath.targetSize(3000, 4000, 3072))
        val (w, h) = DecodeMath.targetSize(20000, 500, 3072)
        assertEquals(3072, w); assertEquals(77, h)
        val (w2, h2) = DecodeMath.targetSize(100000, 1, 3072)
        assertEquals(3072, w2); assertEquals(1, h2) // never 0
    }

    @Test fun badSizesAreSafe() {
        assertEquals(1, DecodeMath.sampleSize(0, 0, 3072))
        assertEquals(1 to 1, DecodeMath.targetSize(-1, 10, 3072))
    }

    @Test fun mimeTypes() {
        listOf("image/jpeg", "image/png", "image/webp", "image/heic", "image/heif", "image/avif", "IMAGE/JPEG", null, "application/octet-stream")
            .forEach { assertTrue("$it", DecodeMath.isImageMime(it)) }
        listOf("video/mp4", "application/pdf", "text/plain").forEach { assertFalse(it, DecodeMath.isImageMime(it)) }
    }

    @Test fun exifOrientation() {
        assertEquals(0 to false, DecodeMath.exifTransform(1))
        assertEquals(0 to false, DecodeMath.exifTransform(0)) // undefined
        assertEquals(0 to true, DecodeMath.exifTransform(2))
        assertEquals(180 to false, DecodeMath.exifTransform(3))
        assertEquals(180 to true, DecodeMath.exifTransform(4))
        assertEquals(90 to true, DecodeMath.exifTransform(5))
        assertEquals(90 to false, DecodeMath.exifTransform(6))
        assertEquals(270 to true, DecodeMath.exifTransform(7))
        assertEquals(270 to false, DecodeMath.exifTransform(8))
    }
}
