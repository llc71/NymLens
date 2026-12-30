package com.nymlens.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.nymlens.app.core.CropMath
import com.nymlens.app.core.Word
import com.nymlens.app.core.Words

/** Shows [bitmap] fitted into the available space; recognized [words] can be tapped to select them. */
@Composable
fun ImageCanvas(bitmap: Bitmap, words: List<Word>, selected: Set<Int>, onToggleWord: (Int) -> Unit, modifier: Modifier = Modifier) {
    val image = remember(bitmap) { bitmap.asImageBitmap() }
    val curWords = rememberUpdatedState(words)
    val radius = with(LocalDensity.current) { 3.dp.toPx() }
    BoxWithConstraints(modifier) {
        val vw = constraints.maxWidth.toFloat()
        val vh = constraints.maxHeight.toFloat()
        val (ox, oy, s) = CropMath.fit(bitmap.width, bitmap.height, vw, vh)
        val dw = bitmap.width * s
        val dh = bitmap.height * s
        Canvas(Modifier.fillMaxSize().pointerInput(bitmap, vw, vh) {
            detectTapGestures { p -> Words.hit(curWords.value, (p.x - ox) / s, (p.y - oy) / s, 6f / s)?.let(onToggleWord) }
        }) {
            drawImage(image, dstOffset = IntOffset(ox.toInt(), oy.toInt()), dstSize = IntSize(dw.toInt(), dh.toInt()))
            words.forEachIndexed { i, w ->
                val tl = Offset(ox + w.left * s, oy + w.top * s)
                val sz = Size((w.right - w.left) * s, (w.bottom - w.top) * s)
                val sel = i in selected
                drawRoundRect(if (sel) Color(0x666EE7D2) else Color(0x22FFFFFF), tl, sz, CornerRadius(radius))
                if (sel) drawRoundRect(NymColors.Mint, tl, sz, CornerRadius(radius), style = Stroke(2f))
            }
        }
    }
}
