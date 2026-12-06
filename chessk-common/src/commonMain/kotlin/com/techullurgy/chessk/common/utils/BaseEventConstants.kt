package com.techullurgy.chessk.common.utils

object BaseEventConstants {
    object ServerToClient {
        const val TYPE_GAME_STARTED = "TYPE_GAME_STARTED"
        const val TYPE_SELECTION_RESULT = "TYPE_SELECTION_RESULT"
        const val TYPE_RESET_SELECTION_DONE = "TYPE_RESET_SELECTION_DONE"
        const val TYPE_ONGOING_GAME_UPDATE = "TYPE_ONGOING_GAME_UPDATE"
        const val TYPE_GAME_COMPLETED_UPDATE = "TYPE_GAME_COMPLETED_UPDATE"
        const val TYPE_TIMER_UPDATE = "TYPE_TIMER_UPDATE"
    }

    object ClientToServer {
        const val TYPE_ENTER_ROOM_HANDSHAKE = "TYPE_ENTER_ROOM_HANDSHAKE"
        const val TYPE_CELL_SELECTION = "TYPE_CELL_SELECTION"
        const val TYPE_PIECE_MOVE = "TYPE_PIECE_MOVE"
        const val TYPE_RESET_SELECTION = "TYPE_RESET_SELECTION"
        const val TYPE_DISCONNECT = "TYPE_DISCONNECT"
        const val TYPE_RESIGN = "TYPE_RESIGN"
        const val TYPE_CELL_TAP = "TYPE_CELL_TAP"
    }
}