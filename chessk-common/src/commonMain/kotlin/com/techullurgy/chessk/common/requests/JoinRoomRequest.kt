package com.techullurgy.chessk.common.requests

import com.techullurgy.chessk.common.models.PieceColorShared
import kotlinx.serialization.Serializable

@Serializable
data class JoinRoomRequest(
    val roomId: String,
    val preferredColor: PieceColorShared,
)
