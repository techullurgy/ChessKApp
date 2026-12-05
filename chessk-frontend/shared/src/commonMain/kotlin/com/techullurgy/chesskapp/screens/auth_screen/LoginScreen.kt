package com.techullurgy.chesskapp.screens.auth_screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.components.AppButton
import com.techullurgy.chesskapp.components.AppSecureTextField
import com.techullurgy.chesskapp.components.AppTextField
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
) {
    val colors = ChessKTheme.colors
    val username = rememberTextFieldState()
    val password = rememberTextFieldState()

    AuthScaffold(
        headline = "Welcome\nback.",
        subtitle = "Log in, hop into a room and make your move."
    ) {
        AppTextField(state = username, placeholderText = "Username")
        AppSecureTextField(state = password, placeholderText = "Password")

        AppButton(
            label = "Log in",
            onClick = onLoggedIn,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("New here? ", style = ChessKTheme.typography.caption, color = colors.textSecondary)
            Text(
                "Create an account",
                style = ChessKTheme.typography.captionBold,
                color = colors.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onRegisterClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}
