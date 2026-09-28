package com.techullurgy.chessk.common.events.server_to_client

import com.techullurgy.chessk.common.models.MoveShared
import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName(BaseEventConstants.ServerToClient.TYPE_SELECTION_RESULT)
data class SelectionResult(
    val roomId: String,
    val availableMoves: List<MoveShared>?,
    val selectedIndex: Int
): ServerToClientBaseEvent