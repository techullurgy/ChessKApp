package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.models.GameRoomShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.UserShared
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Duration.Companion.minutes
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference

class GameServer(
    private val coroutineDispatcher: CoroutineDispatcher,
    private val messageNotifier: MessageNotifier
) {
    private val rooms = ConcurrentHashMap<String, Room>()

    fun createRoom(
        name: String,
        description: String,
        createdBy: UserShared,
        timeControlMinutes: Int = 10,
    ): GameRoomShared {
        val minutes = timeControlMinutes.coerceIn(1, 180)
        while (true) {
            val roomId = generateRoomCode()
            val room = Room(roomId, name, description, createdBy, coroutineDispatcher, minutes)
            if (rooms.putIfAbsent(roomId, room) == null) return room.toGameRoom()
        }
    }

    private fun generateRoomCode(): String =
        (1..ROOM_CODE_LENGTH).map { ROOM_CODE_ALPHABET.random() }.joinToString("")

    fun joinRoom(roomId: String, user: UserShared, preferredColor: PieceColorShared): PieceColorShared? {
        val room = rooms[roomId.trim().uppercase()] ?: return null
        val assignedPlayers = room.getAssignedPlayers()
        assignedPlayers.firstOrNull { it.user.userId == user.userId }?.let { return it.colorAssigned }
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
                timeControl = room.timeControlMinutes.minutes,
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

    internal fun getRoomById(roomId: String): Room? = rooms[roomId.uppercase()]

    companion object {
        const val ROOM_CODE_LENGTH = 6
        // No 0/O/1/I to keep codes easy to read aloud.
        const val ROOM_CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    }
}