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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.techullurgy.chesskapp.components.AppButton
import com.techullurgy.chesskapp.components.AppSecureTextField
import com.techullurgy.chesskapp.components.AppTextField
import com.techullurgy.chesskapp.components.AvatarPicker
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Composable
fun RegisterScreen(
    onRegistered: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    viewModel: RegisterViewModel = viewModel { RegisterViewModel() },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) onRegistered()
    }

    RegisterContent(
        state = state,
        onAvatarChanged = { viewModel.uiAction(RegisterAction.UiAction.OnAvatarChanged(it)) },
        onRegistered = { viewModel.uiAction(RegisterAction.UiAction.OnRegistrationTriggered) },
        onLoginClick = onLoginClick
    )
}

/** Stateless body of the register screen (also used by previews). */
@Composable
internal fun RegisterContent(
    state: RegisterUiState,
    onAvatarChanged: (String) -> Unit,
    onRegistered: () -> Unit,
    onLoginClick: () -> Unit,
) {
    val colors = ChessKTheme.colors

    AuthScaffold(
        headline = "Join the\ngame.",
        subtitle = "Pick an avatar, claim a name and play in real time."
    ) {
        AvatarPicker("Choose your avatar", state.selectedAvatar, onAvatarChanged)

        AppTextField(state = state.username, placeholderText = "Username", modifier = Modifier.testTag("username"))
        AppSecureTextField(state = state.password, placeholderText = "Password", modifier = Modifier.testTag("password"))

        AuthError(state.error)

        AppButton(
            label = if (state.isBusy) "Creating account…" else "Create account",
            onClick = onRegistered,
            enabled = !state.isBusy,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Already have an account? ", style = ChessKTheme.typography.caption, color = colors.textSecondary)
            Text(
                "Log in",
                style = ChessKTheme.typography.captionBold,
                color = colors.accent,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onLoginClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}
