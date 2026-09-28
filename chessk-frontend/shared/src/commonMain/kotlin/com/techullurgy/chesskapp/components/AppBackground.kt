package com.techullurgy.chesskapp.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Style
import androidx.compose.foundation.style.styleable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.techullurgy.chesskapp.core.theme.colors

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .styleable(style = backgroundStyle)
    ) {
        content()
    }
}


@OptIn(ExperimentalFoundationStyleApi::class)
private val backgroundStyle = Style {
    background(
        Brush.linearGradient(
            colors = listOf(
                colors.bg2Gradient1,
                colors.bg2Gradient2,
                colors.bg2Gradient3,
                colors.bg2Gradient4,
                colors.bg2Gradient5,
            )
        )
    )
}