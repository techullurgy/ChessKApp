package com.techullurgy.chesskapp.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Composable
fun AppTextField(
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

    BasicTextField(
        state = state,
        textStyle = ChessKTheme.typography.titleSemiBold.copy(color = ChessKTheme.colors.textPrimary),
        cursorBrush = SolidColor(ChessKTheme.colors.accent),
        lineLimits = TextFieldLineLimits.SingleLine,
        interactionSource = interactionSource,
        decorator = decorator,
        modifier = modifier
    )
}