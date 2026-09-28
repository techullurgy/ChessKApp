package com.techullurgy.chessk.common.events.server_to_client

import com.techullurgy.chessk.common.models.MemberShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName(BaseEventConstants.ServerToClient.TYPE_GAME_STARTED)
data class GameStarted(
    val roomId: String,
    val members: List<MemberShared>,
    val assignedColor: PieceColorShared,
): ServerToClientBaseEvent