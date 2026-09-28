package com.techullurgy.chesskapp.screens.auth_screen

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
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowSizeClass
import com.techullurgy.chesskapp.components.AppButton
import com.techullurgy.chesskapp.components.AppCaptionText
import com.techullurgy.chesskapp.components.AppSecureTextField
import com.techullurgy.chesskapp.components.AppTextField
import com.techullurgy.chesskapp.components.AppTextIcon
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.LocalDeviceType

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit = {},
) {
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
                text = "Login.\nJoin a room.\nMake your Move.",
                fontSize = 32.sp
            )

            Spacer(Modifier.height(24.dp))

            AppTextField(
                state = rememberTextFieldState(),
                placeholderText = "Username",
            )

            Spacer(Modifier.height(24.dp))

            AppSecureTextField(
                state = rememberTextFieldState(),
                placeholderText = "Password"
            )

            Spacer(Modifier.height(24.dp))

            AppButton(
                label = "Login",
                onClick = {}
            )

            Spacer(Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Don't have an account?")
                Spacer(Modifier.width(4.dp))
                TextButton(
                    onClick = {},
                ) { Text("Register", color = Color.Blue) }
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