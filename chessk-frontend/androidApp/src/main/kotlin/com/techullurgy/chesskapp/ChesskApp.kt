package com.techullurgy.chesskapp

import android.app.Application
import androidx.compose.ui.ComposeUiFlags
import com.techullurgy.chesskapp.core.data.ServerConfig
import androidx.compose.ui.ExperimentalComposeUiApi

class ChesskApp: Application() {
    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate() {
        ComposeUiFlags.isMediaQueryIntegrationEnabled = true
        super.onCreate()
        // The Android emulator reaches the host machine's localhost through 10.0.2.2.
        ServerConfig.baseUrl = "http://10.0.2.2:8080"
    }
}