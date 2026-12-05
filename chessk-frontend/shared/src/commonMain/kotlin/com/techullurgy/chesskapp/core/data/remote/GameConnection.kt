package com.techullurgy.chesskapp.core.data.remote

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.events.client_to_server.ClientToServerBaseEvent
import com.techullurgy.chessk.common.events.server_to_client.ServerToClientBaseEvent
import com.techullurgy.chesskapp.core.data.ServerConfig
import com.techullurgy.chesskapp.core.data.remote.websockets.AppWebSocketManager
import com.techullurgy.chesskapp.core.data.remote.websockets.HttpParams
import com.techullurgy.chesskapp.core.data.remote.websockets.WebSocketConnectionStatus
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/** One authenticated game websocket. Create one per game screen. */
class GameConnection(client: HttpClient, private val token: String) {
    private val manager = AppWebSocketManager<ServerToClientBaseEvent, ClientToServerBaseEvent>(
        client = client,
        serialize = { baseEventJson.decodeFromString<ServerToClientBaseEvent>(it) },
        deserialize = { baseEventJson.encodeToString<ClientToServerBaseEvent>(it) },
    )

    val status get() = manager.connectionStatus

    /** Cold flow: collecting it opens the socket, cancelling it closes the socket. */
    fun events(): Flow<ServerToClientBaseEvent> = manager.connectAndObserve(
        HttpParams(url = "${ServerConfig.webSocketBaseUrl}/game?token=$token", headers = emptyMap(), params = emptyMap())
    )

    /** Suspends until the socket is open, then queues [event]. */
    suspend fun send(event: ClientToServerBaseEvent): Boolean {
        manager.connectionStatus.first { it == WebSocketConnectionStatus.Connected }
        return manager.send(event)
    }
}
