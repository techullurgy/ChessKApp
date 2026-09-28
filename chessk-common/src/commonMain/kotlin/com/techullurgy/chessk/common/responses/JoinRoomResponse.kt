package com.techullurgy.chessk.common.responses

import com.techullurgy.chessk.common.models.PieceColorShared
import kotlinx.serialization.Serializable

@Serializable
data class JoinRoomResponse(
    val roomId: String,
    val assignedColor: PieceColorShared,
)
