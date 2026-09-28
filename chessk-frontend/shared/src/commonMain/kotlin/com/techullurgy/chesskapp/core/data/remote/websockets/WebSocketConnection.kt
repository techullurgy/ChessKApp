package com.techullurgy.chesskapp.core.data.remote.websockets

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface WebSocketConnection<Incoming, Outgoing> {
    val connectionStatus: StateFlow<WebSocketConnectionStatus>

    fun incoming(params: HttpParams): Flow<Incoming>
    fun outgoing(message: Outgoing): Boolean
}