package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.events.server_to_client.ServerToClientBaseEvent
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.UserShared
import java.util.concurrent.atomic.AtomicReference
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class Player internal constructor(
    val user: UserShared,
    val colorAssigned: PieceColorShared,
    timeControl: Duration = 30.minutes,
) {
    var timeLeft: Duration = timeControl

    lateinit var messageNotifier: AtomicReference<MessageNotifier>
        internal set

    suspend fun sendEvent(event: ServerToClientBaseEvent) {
        messageNotifier.get()?.let { notifier ->
            val message = baseEventJson.encodeToString<ServerToClientBaseEvent>(event)
            notifier.sendMessage(user.userId, message)
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Player) return false

        if (user != other.user) return false
        if (colorAssigned != other.colorAssigned) return false

        return true
    }

    override fun hashCode(): Int {
        return user.hashCode() * 31 + colorAssigned.hashCode() * 31
    }

    override fun toString(): String {
        return "Player(user=$user, colorAssigned=$colorAssigned)"
    }
}