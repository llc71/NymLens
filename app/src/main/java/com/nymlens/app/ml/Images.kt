package com.nymlens.app.ml

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import com.nymlens.app.core.CropMath
import com.nymlens.app.core.DecodeMath
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStream

/** A user-facing reason an image could not be opened. */
class ImageOpenException(message: String, cause: Throwable? = null) : Exception(message, cause)

object Images {
    /** Long side used for recognition and display: sharp enough for small print, safe for memory. */
    const val MAX_SIDE = 3072

    /**
     * Decodes a gallery, shared or captured image. Must be called off the main thread.
     * Uses ImageDecoder (HEIC/HEIF, WebP, PNG, JPEG, AVIF; EXIF orientation applied) on Android 9+,
     * then BitmapFactory with manual EXIF rotation as a fallback. Huge photos (50 MP+) are sampled
     * down while decoding, so the full-size pixels are never held in memory.
     */
    fun load(ctx: Context, uri: Uri, maxSide: Int = MAX_SIDE): Bitmap {
        val cr = ctx.contentResolver
        if (uri.scheme == ContentResolver.SCHEME_CONTENT) {
            val mime = runCatching { cr.getType(uri) }.getOrNull()
            if (!DecodeMath.isImageMime(mime)) throw ImageOpenException("That file is not a photo.")
        }
        var first: Throwable? = null
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                return decodeModern(ImageDecoder.createSource(cr, uri), maxSide)
            } catch (e: SecurityException) {
                throw ImageOpenException("NymLens was not given access to that photo. Please pick it again.", e)
            } catch (e: FileNotFoundException) {
                throw ImageOpenException("That photo is no longer available. It may still be in the cloud.", e)
            } catch (e: OutOfMemoryError) {
                first = e
            } catch (e: Exception) {
                first = e
            }
        }
        try {
            return decodeLegacy({ cr.openInputStream(uri) ?: throw FileNotFoundException(uri.toString()) }, maxSide)
        } catch (e: SecurityException) {
            throw ImageOpenException("NymLens was not given access to that photo. Please pick it again.", e)
        } catch (e: FileNotFoundException) {
            throw ImageOpenException("That photo is no longer available. It may still be in the cloud.", e)
        } catch (e: ImageOpenException) {
            throw e
        } catch (e: Throwable) {
            throw ImageOpenException("This photo format is not supported on your phone.", first ?: e)
        }
    }

    /** Decodes a photo file written by the camera. */
    fun load(file: File, maxSide: Int = MAX_SIDE): Bitmap {
        if (Build.VERSION.SDK_INT >= 28) {
            runCatching { return decodeModern(ImageDecoder.createSource(file), maxSide) }
        }
        return decodeLegacy({ file.inputStream() }, maxSide)
    }

    @RequiresApi(28)
    private fun decodeModern(src: ImageDecoder.Source, maxSide: Int): Bitmap {
        val bmp = ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
            val (w, h) = DecodeMath.targetSize(info.size.width, info.size.height, maxSide)
            if (w != info.size.width || h != info.size.height) decoder.setTargetSize(w, h)
            // Software pixels: ML Kit reads them directly; hardware bitmaps cannot be read.
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.memorySizePolicy = ImageDecoder.MEMORY_POLICY_DEFAULT
        }
        return toArgb(fit(bmp, maxSide))
    }

    private fun decodeLegacy(open: () -> InputStream, maxSide: Int): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open().use { BitmapFactory.decodeStream(it, null, bounds) } // returns null by design; only fills bounds
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw ImageOpenException("This photo format is not supported on your phone.")
        val opts = BitmapFactory.Options().apply {
            inSampleSize = DecodeMath.sampleSize(bounds.outWidth, bounds.outHeight, maxSide)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bmp = open().use { BitmapFactory.decodeStream(it, null, opts) }
            ?: throw ImageOpenException("This photo could not be read. It may be damaged.")
        val orientation = runCatching {
            open().use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) }
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
        return fit(applyExif(bmp, orientation), maxSide)
    }

    private fun toArgb(b: Bitmap): Bitmap =
        if (b.config == Bitmap.Config.ARGB_8888) b else b.copy(Bitmap.Config.ARGB_8888, false).also { if (it !== b) b.recycle() }

    private fun applyExif(b: Bitmap, orientation: Int): Bitmap {
        val (deg, mirror) = DecodeMath.exifTransform(orientation)
        if (deg == 0 && !mirror) return b
        val m = Matrix()
        if (deg != 0) m.postRotate(deg.toFloat())
        if (mirror) m.postScale(-1f, 1f)
        return Bitmap.createBitmap(b, 0, 0, b.width, b.height, m, true).also { if (it !== b) b.recycle() }
    }

    fun fit(b: Bitmap, maxSide: Int): Bitmap {
        val s = CropMath.downscale(b.width, b.height, maxSide)
        if (s >= 1f) return b
        return b.scale((b.width * s).toInt().coerceAtLeast(1), (b.height * s).toInt().coerceAtLeast(1))
    }
}
