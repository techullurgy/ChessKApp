package com.techullurgy.chesskapp.core.data

/** Where the ChessK backend lives. Override [baseUrl] at startup (e.g. `http://10.0.2.2:8080` for the Android emulator). */
object ServerConfig {
    var baseUrl: String = "http://localhost:8080"

    val webSocketBaseUrl: String
        get() = baseUrl.replaceFirst("https://", "wss://").replaceFirst("http://", "ws://")
}
