package com.techullurgy.chesskapp.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.TextUnit
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Composable
fun AppCaptionText(
    text: String,
    fontSize: TextUnit,
    modifier: Modifier = Modifier
) {
    Text(
        style = ChessKTheme.LocalChessKTheme.current.typography.outway,
        color = Color.White,
        text = text,
        fontSize = fontSize,
        modifier = modifier
            .drawWithCache {
                val graphicsLayer = obtainGraphicsLayer()
                graphicsLayer.apply {
                    record {
                        drawContent()
                    }
                    blendMode = BlendMode.Difference
                }
                onDrawWithContent {
                    drawLayer(graphicsLayer)
                }
            }
    )
}