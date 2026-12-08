package com.techullurgy.chessk.common.events.server_to_client

import com.techullurgy.chessk.common.models.MoveShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.PieceShared
import com.techullurgy.chessk.common.utils.BaseEventConstants
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface GameUpdate: ServerToClientBaseEvent {

    val roomId: String
    val board: List<PieceShared?>
    val currentTurn: PieceColorShared
    val lastMove: MoveShared?
    /** Captured pieces, most valuable first. Duplicates are kept (two captured pawns are two entries). */
    val cutPieces: List<PieceShared>
    val kingInCheckIndex: Int?
    /** Material lead of white over black in points (negative: black is ahead), computed by the server. */
    val whiteMaterialLead: Int
}

@Serializable
@SerialName(BaseEventConstants.ServerToClient.TYPE_ONGOING_GAME_UPDATE)
data class OngoingGameUpdate(
    override val roomId: String,
    override val board: List<PieceShared?>,
    override val currentTurn: PieceColorShared,
    override val lastMove: MoveShared?,
    override val cutPieces: List<PieceShared>,
    override val kingInCheckIndex: Int?,
    override val whiteMaterialLead: Int,
    val gameStarted: Boolean
): GameUpdate

@Serializable
@SerialName(BaseEventConstants.ServerToClient.TYPE_GAME_COMPLETED_UPDATE)
data class GameCompletedUpdate(
    override val roomId: String,
    override val board: List<PieceShared?>,
    override val currentTurn: PieceColorShared,
    override val lastMove: MoveShared?,
    override val cutPieces: List<PieceShared>,
    override val kingInCheckIndex: Int?,
    override val whiteMaterialLead: Int,
    val completion: GameCompletion,
    val by: PieceColorShared?,
): GameUpdate

enum class GameCompletion { WON, TIED }