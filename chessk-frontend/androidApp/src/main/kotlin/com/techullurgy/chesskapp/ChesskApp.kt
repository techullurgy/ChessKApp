package com.techullurgy.chesskapp

import android.app.Application
import androidx.compose.ui.ComposeUiFlags
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.ServerConfig
import com.techullurgy.chesskapp.core.data.store.KeyValueStorage
import androidx.compose.ui.ExperimentalComposeUiApi

class ChesskApp: Application() {
    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate() {
        ComposeUiFlags.isMediaQueryIntegrationEnabled = true
        super.onCreate()
        // The Android emulator reaches the host machine's localhost through 10.0.2.2.
        ServerConfig.baseUrl = "http://10.0.2.2:8080"

        val prefs = getSharedPreferences("chessk_session", MODE_PRIVATE)
        AppGraph.install(object : KeyValueStorage {
            override fun get(key: String): String? = prefs.getString(key, null)
            override fun put(key: String, value: String?) {
                prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
            }
        })
    }
}