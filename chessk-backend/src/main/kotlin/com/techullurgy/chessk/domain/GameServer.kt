package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.models.GameRoomShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.UserShared
import kotlinx.coroutines.CoroutineDispatcher
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference

class GameServer(
    private val coroutineDispatcher: CoroutineDispatcher,
    private val messageNotifier: MessageNotifier
) {
    private val rooms = ConcurrentHashMap<String, Room>()

    fun createRoom(name: String, description: String, createdBy: UserShared): GameRoomShared {
        val roomId = UUID.randomUUID().toString()
        val room = Room(roomId, name, description, createdBy, coroutineDispatcher)
        rooms[roomId] = room
        return room.toGameRoom()
    }

    fun joinRoom(roomId: String, user: UserShared, preferredColor: PieceColorShared): PieceColorShared? {
        val room = rooms[roomId]!!
        val assignedPlayers = room.getAssignedPlayers()
        if(assignedPlayers.size >= 2) { return null }

        val assignedColor = preferredColor
            .takeIf { assignedPlayers.isEmpty() || assignedPlayers.any { it.colorAssigned == preferredColor }.not() }
            ?: let {
                when(assignedPlayers.first().colorAssigned) {
                    PieceColorShared.White -> PieceColorShared.Black
                    PieceColorShared.Black -> PieceColorShared.White
                }
            }

        room.addPlayer(
            Player(
                user = user,
                colorAssigned = assignedColor,
            ).apply {
                messageNotifier = AtomicReference(this@GameServer.messageNotifier)
            }
        )

        return assignedColor
    }

    fun deleteRoom(roomId: String) {
        rooms.remove(roomId)?.invalidateRoom()
    }

    fun getRoomsForClientId(clientId: String): List<GameRoomShared> {
        return rooms.values.filter { room -> room.isMember(clientId) }.map { it.toGameRoom() }
    }

    internal fun getRoomById(roomId: String): Room? = rooms[roomId]
}