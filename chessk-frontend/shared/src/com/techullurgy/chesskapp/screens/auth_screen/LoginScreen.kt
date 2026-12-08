package com.techullurgy.chesskapp.screens.auth_screen

import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
    viewModel: LoginViewModel = viewModel { LoginViewModel() },
) {
    val colors = ChessKTheme.colors
    val state by viewModel.state.collectAsStateWithLifecycle()
    val username = viewModel.username
    val password = viewModel.password

    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoggedIn()
    }

    AuthScaffold(
        headline = "Welcome\nback.",
        subtitle = "Log in, hop into a room and make your move."
    ) {
        AppTextField(state = username, placeholderText = "Username", modifier = Modifier.testTag("username"))
        AppSecureTextField(state = password, placeholderText = "Password", modifier = Modifier.testTag("password"))

        AuthError(state.error)

        AppButton(
            label = if (state.isBusy) "Logging in…" else "Log in",
            onClick = viewModel::login,
            enabled = !state.isBusy,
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
