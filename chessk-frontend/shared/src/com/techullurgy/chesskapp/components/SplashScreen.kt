package com.techullurgy.chesskapp.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.core.theme.BrandColors
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay

/**
 * Brand splash: wine background with the gold piece (placed exactly like the native Android/iOS launch screens, so the
 * hand-over is seamless) and the wordmark fading in below it. Identical in light and dark theme.
 * Calls [onFinished] once the animation has played.
 */
@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    holdMillis: Long = 700,
    onFinished: () -> Unit = {},
) {
    val finished = rememberUpdatedState(onFinished)
    val pieceScale = remember { Animatable(0.88f) }
    val wordmark = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            async { pieceScale.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
            async { delay(250); wordmark.animateTo(1f, tween(450)) }
        }
        delay(holdMillis)
        finished.value()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize().background(BrandColors.Wine), contentAlignment = Alignment.Center) {
        // 288dp canvas, piece 160dp wide: the same size and position as the native Android/iOS launch screens.
        Canvas(Modifier.size(288.dp).scale(pieceScale.value)) { drawBrandPiece(fraction = 0.926f) }
        // The wordmark sits below the piece; skip it on very short windows (phone landscape) where it would overlap.
        if (maxHeight >= 440.dp) Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = BrandColors.Gold.copy(alpha = 0.92f))) { append("CHESS") }
                withStyle(SpanStyle(color = BrandColors.Gold)) { append("K") }
            },
            style = ChessKTheme.typography.outway,
            fontSize = 30.sp,
            letterSpacing = 6.sp,
            modifier = Modifier.offset(y = 150.dp).alpha(wordmark.value),
        )
    }
}
