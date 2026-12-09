package com.techullurgy.chesskapp.support

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.techullurgy.chesskapp.components.AppBackground
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.core.theme.DarkChessKColors
import com.techullurgy.chesskapp.core.theme.LightChessKColors
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.ProvideDeviceType

/** Wraps a screen in the app theme and a device class, as the real app does. */
@Composable
fun UiHost(
    device: DeviceConfigurationType = DeviceConfigurationType.PhonePortrait,
    dark: Boolean = true,
    content: @Composable () -> Unit,
) {
    val theme = remember(dark) { ChessKTheme(colors = if (dark) DarkChessKColors else LightChessKColors) }
    ProvideDeviceType(device) {
        CompositionLocalProvider(ChessKTheme.LocalChessKTheme provides theme) {
            AppBackground { Box(Modifier.fillMaxSize()) { content() } }
        }
    }
}
