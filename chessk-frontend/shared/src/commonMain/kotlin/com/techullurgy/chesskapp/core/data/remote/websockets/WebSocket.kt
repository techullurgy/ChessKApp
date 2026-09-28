package com.techullurgy.chesskapp.core.data.remote.websockets

interface WebSocket<Incoming, Outgoing> {
    fun obtainConnection(): WebSocketConnection<Incoming, Outgoing>
}