package com.techullurgy.chesskapp.core.data.remote.websockets

sealed interface WebSocketConnectionStatus {
    data object Connecting: WebSocketConnectionStatus
    data object Connected: WebSocketConnectionStatus
    data object Disconnected: WebSocketConnectionStatus
}