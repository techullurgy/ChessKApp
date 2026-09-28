package com.techullurgy.chesskapp.screens.start_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.components.AppCaptionText
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Preview
@Composable
fun StartScreen(
    onStartClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = Brush.linearGradient(listOf(Color.Red, Color.Blue, Color.Yellow, Color.Magenta)))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .background(Color.Black.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "CHESSK",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = LocalTextStyle.current.copy(brush = Brush.linearGradient(listOf(Color.Red, Color.Green, Color.Blue, Color.Yellow, Color.Magenta)))
                )
            }
        }

        Spacer(Modifier.height(60.dp))

        AppCaptionText(
            text = "CHECK MATE IN REAL TIME",
            fontSize = 60.sp
        )

        Spacer(Modifier.height(48.dp))

        Box(
            modifier = Modifier
                .clickable(onClick = onStartClick)
                .drawBehind {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(10.dp.toPx(), 10.dp.toPx()),
                        size = size
                    )
                    drawRect(
                        color = Color.Blue
                    )
                }
                .padding(vertical = 16.dp, horizontal = 24.dp)
        ) {
            Text(
                text = "START ->",
                style = ChessKTheme.LocalChessKTheme.current.typography.titleBold,
                color = Color.White,
            )
        }
    }
}