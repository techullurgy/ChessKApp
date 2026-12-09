package com.techullurgy.chesskapp

import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.techullurgy.chesskapp.components.SplashScreen
import com.techullurgy.chesskapp.components.AppBackground
import com.techullurgy.chesskapp.core.theme.ProvidedChessKTheme

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun App(showSplash: Boolean = true) {
    ProvidedChessKTheme {
        var splashDone by remember { mutableStateOf(!showSplash) }
        Box {
            AppBackground {
                Navigation()
            }
            AnimatedVisibility(visible = !splashDone, exit = fadeOut(tween(350))) {
                SplashScreen(onFinished = { splashDone = true })
            }
        }
    }
}