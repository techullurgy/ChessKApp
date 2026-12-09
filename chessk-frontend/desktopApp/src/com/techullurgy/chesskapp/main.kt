package com.techullurgy.chesskapp

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalMediaQueryApi
import androidx.compose.ui.LocalUiMediaScope
import androidx.compose.ui.UiMediaScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.loadImageBitmap
import androidx.compose.ui.res.useResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.techullurgy.chesskapp.components.SplashScreen
import com.techullurgy.chesskapp.core.theme.ProvidedChessKTheme

@OptIn(ExperimentalMediaQueryApi::class)
private fun mediaScope(width: Dp, height: Dp) = object : UiMediaScope {
    override val windowPosture: UiMediaScope.WindowPosture get() = UiMediaScope.WindowPosture(emptyList())
    override val windowWidth: Dp get() = width
    override val windowHeight: Dp get() = height
    override val pointerPrecision: UiMediaScope.PointerPrecision get() = UiMediaScope.PointerPrecision.Fine
    override val keyboardKind: UiMediaScope.KeyboardKind get() = UiMediaScope.KeyboardKind.Physical
    override val hasMicrophone: Boolean get() = false
    override val hasCamera: Boolean get() = false
    override val viewingDistance: UiMediaScope.ViewingDistance get() = UiMediaScope.ViewingDistance.Near
}

@OptIn(ExperimentalMediaQueryApi::class)
fun main() = application {
    val icon = remember { BitmapPainter(useResource("icon.png", ::loadImageBitmap)) }
    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        // Desktop splash: a small undecorated window with the brand colour and icon, shown before the main window.
        val splashSize = DpSize(480.dp, 480.dp)
        Window(
            onCloseRequest = ::exitApplication,
            title = "ChessK",
            icon = icon,
            undecorated = true,
            resizable = false,
            alwaysOnTop = true,
            state = rememberWindowState(position = WindowPosition(Alignment.Center), size = splashSize),
        ) {
            CompositionLocalProvider(LocalUiMediaScope provides mediaScope(splashSize.width, splashSize.height)) {
                ProvidedChessKTheme {
                    SplashScreen(onFinished = { showSplash = false })
                }
            }
        }
    } else {
        val state = rememberWindowState()
        Window(
            onCloseRequest = ::exitApplication,
            title = "ChessK",
            icon = icon,
            state = state,
        ) {
            val scope = remember(state.size) { mediaScope(state.size.width, state.size.height) }
            CompositionLocalProvider(LocalUiMediaScope provides scope) {
                App(showSplash = false)
            }
        }
    }
}
