package com.techullurgy.chessk.common.events.client_to_server

import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName(BaseEventConstants.ClientToServer.TYPE_RESIGN)
data class Resign(
    val roomId: String,
): ClientToServerBaseEvent
