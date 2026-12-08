package com.techullurgy.chessk.common.events.client_to_server

import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The only game input a client needs: "the player tapped this board cell" (server board index, 0 = a1).
 * The server decides whether that selects a piece, moves it, or clears the selection.
 */
@Serializable
@SerialName(BaseEventConstants.ClientToServer.TYPE_CELL_TAP)
data class CellTap(
    val roomId: String,
    val index: Int,
): ClientToServerBaseEvent
