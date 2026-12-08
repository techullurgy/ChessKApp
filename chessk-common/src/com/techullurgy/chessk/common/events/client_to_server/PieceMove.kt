package com.techullurgy.chessk.common.events.client_to_server

import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName(BaseEventConstants.ClientToServer.TYPE_PIECE_MOVE)
data class PieceMove(
    val roomId: String,
    val color: PieceColorShared,
    val from: Int,
    val to: Int
): ClientToServerBaseEvent