package com.techullurgy.chesskapp.screens.auth_screen

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import com.techullurgy.chesskapp.components.AppButton
import com.techullurgy.chesskapp.components.AppCaptionText
import com.techullurgy.chesskapp.components.AppSecureTextField
import com.techullurgy.chesskapp.components.AppTextField
import com.techullurgy.chesskapp.components.AppTextIcon
import com.techullurgy.chesskapp.components.AvatarPicker
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.LocalDeviceType

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit = {}
) {
    val viewModel = viewModel { RegisterViewModel() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    val deviceType = LocalDeviceType.current

    val isCardNeeded = deviceType != DeviceConfigurationType.PhonePortrait

    val maxWidthDp = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND.dp // 600.dp

    val formContent: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .widthIn(max = maxWidthDp)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AppTextIcon(Modifier.width(180.dp))

            Spacer(Modifier.height(24.dp))

            AppCaptionText(
                text = "Register.\nJoin a room.\nPlay in real time.",
                fontSize = 32.sp
            )

            Spacer(Modifier.height(24.dp))

            AvatarPicker("Choose your Avatar", state.selectedAvatar) { avatar ->
                viewModel.uiAction(RegisterAction.UiAction.OnAvatarChanged(avatar))
            }

            Spacer(Modifier.height(24.dp))

            AppTextField(
                state = state.username,
                placeholderText = "Username",
            )

            Spacer(Modifier.height(24.dp))

            AppSecureTextField(
                state = state.password,
                placeholderText = "Password"
            )

            Spacer(Modifier.height(24.dp))

            AppButton(
                label = "Register",
                onClick = {}
            )

            Spacer(Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have an account?")
                Spacer(Modifier.width(4.dp))
                TextButton(
                    onClick = {},
                ) { Text("Login", color = Color.Blue) }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if(isCardNeeded) {
            Card(
                modifier = Modifier.padding(16.dp)
            ) {
                formContent()
            }
        } else {
            formContent()
        }
    }
}