package com.techullurgy.chessk.common.events.server_to_client

import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName(BaseEventConstants.ServerToClient.TYPE_RESET_SELECTION_DONE)
data class ResetSelectionDone(
    val roomId: String,
): ServerToClientBaseEvent