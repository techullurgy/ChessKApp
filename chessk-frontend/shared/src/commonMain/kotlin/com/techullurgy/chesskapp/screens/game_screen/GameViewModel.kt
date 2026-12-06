package com.techullurgy.chesskapp.screens.game_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techullurgy.chessk.common.events.client_to_server.CellTap
import com.techullurgy.chessk.common.events.client_to_server.ClientToServerBaseEvent
import com.techullurgy.chessk.common.events.client_to_server.EnterRoomHandshake
import com.techullurgy.chessk.common.events.client_to_server.Resign
import com.techullurgy.chessk.common.events.server_to_client.GameCompletedUpdate
import com.techullurgy.chessk.common.events.server_to_client.GameCompletion
import com.techullurgy.chessk.common.events.server_to_client.GameStarted
import com.techullurgy.chessk.common.events.server_to_client.GameUpdate
import com.techullurgy.chessk.common.events.server_to_client.ResetSelectionDone
import com.techullurgy.chessk.common.events.server_to_client.SelectionResult
import com.techullurgy.chessk.common.events.server_to_client.ServerToClientBaseEvent
import com.techullurgy.chessk.common.events.server_to_client.TimerUpdate
import com.techullurgy.chessk.common.models.MemberShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.remote.GameConnection
import com.techullurgy.chesskapp.screens.game_screen.models.GameState
import com.techullurgy.chesskapp.screens.game_screen.models.UiBoard
import com.techullurgy.chesskapp.screens.game_screen.models.UiParticipant
import com.techullurgy.chesskapp.screens.game_screen.models.UiPiece
import com.techullurgy.chesskapp.screens.game_screen.models.UiTurn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Mirrors one game room. The server owns every rule (legal moves, turns, clocks, captures, results); this class only
 * turns the server's events into [GameState] and forwards what the player taps. It never decides whether a tap is
 * a selection, a move or nothing.
 *
 * The server's board index 0 is white's back rank. The board is drawn with row 0 on top, so for the white player rows
 * are mirrored (a purely visual choice) so their pieces end up at the bottom; see [mirror].
 */
class GameViewModel(
    private val roomId: String,
    private val tokenProvider: suspend () -> String? = { AppGraph.token() },
    private val connect: (token: String) -> GameConnection = { AppGraph.newGameConnection(it) },
) : ViewModel() {
    val state: StateFlow<GameState> field = MutableStateFlow<GameState>(GameState.Loading)

    private var connection: GameConnection? = null

    private var myColor: PieceColorShared? = null
    private var members: List<MemberShared> = emptyList()
    private var lastUpdate: GameUpdate? = null
    private var whiteMillis = 0L
    private var blackMillis = 0L

    /** The server's current selection (server indices): the selected cell and the cells it may move to. */
    private var selection: Pair<Int, List<Int>>? = null

    init {
        connect()
    }

    private fun connect() {
        viewModelScope.launch {
            val token = tokenProvider()
            if (token == null) {
                state.value = GameState.Failed("Please log in again.")
                return@launch
            }
            val conn = connect(token)
            connection = conn

            launch { conn.send(EnterRoomHandshake(roomId)) }

            try {
                conn.events().collect(::handle)
                state.value = GameState.Failed("The connection to the server was closed.")
            } catch (e: CancellationException) {
                if (!isActive) throw e
                state.value = GameState.Failed("The connection to the server was closed.")
            } catch (e: Exception) {
                state.value = GameState.Failed("Couldn't connect to the game server.")
            }
        }
    }

    private fun handle(event: ServerToClientBaseEvent) {
        when (event) {
            is GameStarted -> {
                myColor = event.assignedColor
                members = event.members
            }
            is GameUpdate -> lastUpdate = event
            is SelectionResult -> selection = event.selectedIndex to event.availableMoves.orEmpty().map { it.to }
            is ResetSelectionDone -> selection = null
            is TimerUpdate -> {
                whiteMillis = event.whiteTime * 1000
                blackMillis = event.blackTime * 1000
            }
        }
        publish()
    }

    private fun publish() {
        val color = myColor ?: return
        val update = lastUpdate
        if (members.size < 2 || update == null) {
            state.value = GameState.Waiting(roomId)
            return
        }
        val me = members.first { it.assignedColor == color }
        val other = members.firstOrNull { it.assignedColor != color } ?: return

        val completed = update as? GameCompletedUpdate
        val myTurn = completed == null && update.currentTurn == color

        val board = UiBoard(
            pieces = List(BOARD) { r -> List(BOARD) { c -> update.board[mirror(r * BOARD + c)]?.toUiPiece() } },
            cutPieces = update.cutPieces.map { it.toUiPiece() },
        )

        state.value = GameState.Data(
            you = UiParticipant(me.user.displayName, color.toUi()),
            other = UiParticipant(other.user.displayName, other.assignedColor.toUi()),
            board = board,
            assignedColor = color.toUi(),
            turn = if (myTurn) {
                UiTurn.YourTurn(
                    lastOpponentMove = update.lastMove?.let { mirror(it.from) to mirror(it.to) },
                    selectedIndex = selection?.first?.let(::mirror),
                    availableMoves = selection?.second.orEmpty().map(::mirror),
                )
            } else UiTurn.OpponentTurn,
            // Only keep a check marker that really sits on a king, so a stale index can never crash the board.
            kingCheckIndices = listOfNotNull(update.kingInCheckIndex)
                .map(::mirror)
                .filter { board.pieces[it / BOARD][it % BOARD] is UiPiece.King },
            yourTime = if (color == PieceColorShared.White) whiteMillis else blackMillis,
            opponentTime = if (color == PieceColorShared.White) blackMillis else whiteMillis,
            result = completed?.resultText(color),
            lastMove = update.lastMove?.let { mirror(it.from) to mirror(it.to) },
            // The server reports white's lead; flip the sign for black.
            materialLead = if (color == PieceColorShared.White) update.whiteMaterialLead else -update.whiteMaterialLead,
        )
    }

    /** A tap on [uiIndex] (board as drawn). The server decides what it means. */
    fun onCellClick(uiIndex: Int) = send(CellTap(roomId, mirror(uiIndex)))

    fun resign() = send(Resign(roomId))

    private fun send(event: ClientToServerBaseEvent) {
        viewModelScope.launch { connection?.send(event) }
    }

    private fun mirror(index: Int): Int =
        if (myColor == PieceColorShared.White) (BOARD - 1 - index / BOARD) * BOARD + index % BOARD else index

    private fun GameCompletedUpdate.resultText(me: PieceColorShared): String = when (completion) {
        GameCompletion.TIED -> "It's a draw"
        GameCompletion.WON -> if (by == me) "You won!" else "You lost"
    }

    private companion object {
        const val BOARD = 8
    }
}
