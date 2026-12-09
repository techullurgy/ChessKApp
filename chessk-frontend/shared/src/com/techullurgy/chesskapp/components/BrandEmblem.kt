package com.techullurgy.chesskapp.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.theme.BrandColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

// The ChessK piece, in the 100x100 design space of the launcher icon.
private val pieceShapes: List<List<Offset>> = listOf(
    rect(47f, 6f, 6f, 14f),
    rect(41f, 11f, 18f, 5f),
    listOf(Offset(30f, 40f), Offset(26f, 22f), Offset(38f, 31f), Offset(50f, 19f), Offset(62f, 31f), Offset(74f, 22f), Offset(70f, 40f)),
    rect(27f, 40f, 46f, 8f),
    listOf(Offset(33f, 48f), Offset(38f, 78f), Offset(62f, 78f), Offset(67f, 48f)),
    rect(26f, 78f, 48f, 8f),
    rect(20f, 86f, 60f, 6f),
)

private fun rect(x: Float, y: Float, w: Float, h: Float) =
    listOf(Offset(x, y), Offset(x + w, y), Offset(x + w, y + h), Offset(x, y + h))

/**
 * Draws the piece of the launcher icon centred in the draw scope, [fraction] of the scope's width wide.
 * Same transform as the icon: rotate -14deg, skew -8deg.
 */
fun DrawScope.drawBrandPiece(fraction: Float = 0.625f, alpha: Float = 1f) {
    val k = size.minDimension * fraction / 100f
    val rot = (-14.0 * PI / 180.0).toFloat()
    val skew = tan(-8.0 * PI / 180.0).toFloat()
    fun map(p: Offset): Offset {
        var x = (p.x - 50f) * k
        val y = (p.y - 50f) * k
        x += skew * y
        return Offset(
            size.width / 2 + x * cos(rot) - y * sin(rot),
            size.height / 2 + x * sin(rot) + y * cos(rot),
        )
    }
    val path = Path()
    pieceShapes.forEach { shape ->
        shape.forEachIndexed { i, p -> map(p).let { if (i == 0) path.moveTo(it.x, it.y) else path.lineTo(it.x, it.y) } }
        path.close()
    }
    drawPath(path, BrandColors.Gold, alpha = alpha, style = Fill)
    drawPath(path, BrandColors.WineDeep, alpha = alpha, style = Stroke(width = k * 1.5f, join = StrokeJoin.Round))
}

/**
 * The app icon: the gold piece, optionally on the wine-coloured rounded tile (the same in light and dark theme,
 * so it reads as the app's logo on any background).
 */
@Composable
fun BrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    tile: Boolean = true,
) {
    Canvas(modifier.size(size)) {
        if (tile) {
            drawRoundRect(BrandColors.Wine, cornerRadius = CornerRadius(this.size.minDimension * 0.24f))
        }
        drawBrandPiece()
    }
}
