package com.nymlens.app.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

private fun svgIcon(name: String, vararg paths: Pair<String, Float>) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
    // stroke width 0 = filled path, otherwise an outline of that width
    paths.forEach { (d, w) ->
        if (w == 0f) addPath(addPathNodes(d), fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd)
        else addPath(addPathNodes(d), stroke = SolidColor(Color.Black), strokeLineWidth = w, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }
}.build()

/** The X (formerly Twitter) mark. */
val XLogoIcon: ImageVector = svgIcon("x",
    "M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-5.214-6.817L4.99 21.75H1.68l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z" to 0f)

/** Instagram-style outline. */
val InstagramIcon: ImageVector = svgIcon("instagram",
    "M7.5 2.5h9a5 5 0 0 1 5 5v9a5 5 0 0 1 -5 5h-9a5 5 0 0 1 -5 -5v-9a5 5 0 0 1 5 -5z" to 2f,
    "M12 8a4 4 0 1 1 0 8a4 4 0 1 1 0 -8z" to 2f,
    "M17.5 5.4a1.1 1.1 0 1 1 0 2.2a1.1 1.1 0 1 1 0 -2.2z" to 0f)
