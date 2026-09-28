package com.techullurgy.chesskapp.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.techullurgy.chesskapp.core.utils.currentDeviceConfigurationType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.ProvideDeviceType

@Composable
fun ProvidedChessKTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if(darkTheme) DarkChessKColors else LightChessKColors
    val theme = remember { ChessKTheme(colors = colors) }

    val deviceType = currentDeviceConfigurationType()

    ProvideDeviceType(deviceType) {
        CompositionLocalProvider(
            value = ChessKTheme.LocalChessKTheme provides theme,
            content = content
        )
    }
}

@Immutable
class ChessKTheme internal constructor(
    val colors: ChessKColors = LightChessKColors,
    val shapes: Shapes = Shapes()
) {
    val typography: ChesskTypography @Composable get() = ThemeTypography
    companion object {
        val colors: ChessKColors
            @Composable @ReadOnlyComposable
            get() = LocalChessKTheme.current.colors

        val typography: ChesskTypography
            @Composable
            get() = LocalChessKTheme.current.typography

        val shapes: Shapes
            @Composable @ReadOnlyComposable
            get() = LocalChessKTheme.current.shapes

        val LocalChessKTheme: ProvidableCompositionLocal<ChessKTheme>
            get() = LocalChessKThemeInstance
    }
}

private val LocalChessKThemeInstance = staticCompositionLocalOf<ChessKTheme> { error("No ChessKTheme Provided in the composition") }