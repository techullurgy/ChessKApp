package com.techullurgy.chesskapp.core.data.remote.websockets

import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow

class AppWebSocketManager<Incoming, Outgoing>(
    private val client: HttpClient,
    private val serialize: (String) -> Incoming,
    private val deserialize: (Outgoing) -> String,
) {
    private val webSocket by lazy { KtorWebSocket(client, serialize, deserialize) }
    private val webSocketConnection by lazy { webSocket.obtainConnection() }

    val connectionStatus by lazy { webSocketConnection.connectionStatus }

    fun connectAndObserve(params: HttpParams): Flow<Incoming> {
        return webSocketConnection.incoming(params)
    }

    fun send(message: Outgoing): Boolean {
        return webSocketConnection.outgoing(message)
    }
}