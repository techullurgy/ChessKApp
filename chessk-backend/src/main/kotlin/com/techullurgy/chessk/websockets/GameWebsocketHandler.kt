package com.techullurgy.chessk.websockets

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.events.client_to_server.*
import com.techullurgy.chessk.domain.GameServer
import com.techullurgy.chessk.domain.MessageNotifier
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.buffer
import org.springframework.context.annotation.Configuration
import org.springframework.stereotype.Component
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry
import org.springframework.web.socket.handler.TextWebSocketHandler
import java.util.concurrent.ConcurrentHashMap

@Configuration
@EnableWebSocket
class GameWebsocketConfiguration(
    private val handler: GameWebsocketHandler,
): WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry.addHandler(handler, "/game").setAllowedOrigins("*")
    }
}

@Component
class GameWebsocketHandler(
    private val gameServer: GameServer,
    private val notifier: MessageNotifier,
    coroutineDispatcher: CoroutineDispatcher,
) : TextWebSocketHandler() {

    private val connections = ConcurrentHashMap<String, WebSocketSession>()

    init {
        CoroutineScope(coroutineDispatcher + SupervisorJob()).launch {
            notifier.observe()
                .buffer(300)
                .collect { (clientId, message) ->
                    connections[clientId]?.sendMessage(TextMessage(message))
                }
        }
    }

    override fun handleTextMessage(
        session: WebSocketSession,
        message: TextMessage
    ) {
        // A malformed or unknown message must never take the connection (and the player's game) down.
        val event = try {
            baseEventJson.decodeFromString<ClientToServerBaseEvent>(message.payload)
        } catch (e: IllegalArgumentException) { // SerializationException is an IllegalArgumentException
            return
        }
        when(event) {
            is CellSelection -> {
                val room = gameServer.getRoomById(event.roomId) ?: return
                room.cellSelectedForMove(event)
            }
            is Disconnected -> {
                gameServer.getRoomById(event.roomId)?.playerLeft(session.principal!!.name)
            }
            is EnterRoomHandshake -> {
                val clientId = session.principal!!.name
                val room = gameServer.getRoomById(event.roomId) ?: return
                if (room.isMember(clientId)) room.playerEntered(clientId)
            }
            is PieceMove -> {
                val room = gameServer.getRoomById(event.roomId) ?: return
                room.movePiece(event)
            }
            is CellTap -> {
                gameServer.getRoomById(event.roomId)?.cellTapped(session.principal!!.name, event.index)
            }
            is Resign -> {
                val room = gameServer.getRoomById(event.roomId) ?: return
                room.resign(session.principal!!.name)
            }
            is ResetSelection -> {
                val room = gameServer.getRoomById(roomId = event.roomId) ?: return
                room.resetSelection()
            }
        }
    }

    override fun afterConnectionEstablished(session: WebSocketSession) {
        super.afterConnectionEstablished(session)

        val clientId = session.principal!!.name
        connections[clientId] = session
    }

    override fun afterConnectionClosed(session: WebSocketSession, status: CloseStatus) {
        super.afterConnectionClosed(session, status)

        val clientId = session.principal!!.name
        connections.remove(clientId)
    }
}