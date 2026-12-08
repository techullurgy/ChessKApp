package com.techullurgy.chessk.common.events.client_to_server

import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName(BaseEventConstants.ClientToServer.TYPE_ENTER_ROOM_HANDSHAKE)
data class EnterRoomHandshake(
    val roomId: String,
): ClientToServerBaseEvent