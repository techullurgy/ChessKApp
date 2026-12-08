package com.techullurgy.chesskapp.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import chesskapp.shared.generated.resources.Res
import chesskapp.shared.generated.resources.ic_white_knight
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import org.jetbrains.compose.resources.painterResource

/** Knight emblem (gently floating) + "CHESSK" wordmark with a gold K. */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    iconSize: Dp = 40.dp,
    textSizeSp: Int = 26,
) {
    val colors = ChessKTheme.colors
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(Res.drawable.ic_white_knight),
            contentDescription = null,
            modifier = Modifier.size(iconSize).floating(amplitudePx = 4f, tiltDegrees = 6f, periodMillis = 2600)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.textPrimary)) { append("CHESS") }
                withStyle(SpanStyle(color = colors.accent)) { append("K") }
            },
            style = ChessKTheme.typography.outway,
            fontSize = textSizeSp.sp,
        )
    }
}
