package com.techullurgy.chesskapp

import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import com.techullurgy.chesskapp.components.AppBackground
import com.techullurgy.chesskapp.core.theme.ProvidedChessKTheme

@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
fun App() {
    ProvidedChessKTheme {
        AppBackground {
            Navigation()
        }
    }
}