package com.techullurgy.chesskapp.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Composable
fun AppSecureTextField(
    state: TextFieldState,
    placeholderText: String,
    modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val isFocused = interactionSource.collectIsFocusedAsState().value

    val decorator = AppTextFieldDecorator(
        shouldShowPlaceholder = !isFocused && state.text.isEmpty(),
        placeholderText = placeholderText,
        isFocused = isFocused,
        shape = RoundedCornerShape(20.dp)
    )

    BasicSecureTextField(
        state = state,
        textStyle = ChessKTheme.typography.titleSemiBold.copy(color = ChessKTheme.colors.textPrimary),
        cursorBrush = SolidColor(ChessKTheme.colors.accent),
        interactionSource = interactionSource,
        textObfuscationMode = TextObfuscationMode.RevealLastTyped,
        decorator = decorator,
        modifier = modifier
    )
}