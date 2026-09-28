package com.techullurgy.chesskapp.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(Color.Yellow, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = ChessKTheme.LocalChessKTheme.current.typography.titleSemiBold,
            fontSize = 16.sp
        )
    }
}