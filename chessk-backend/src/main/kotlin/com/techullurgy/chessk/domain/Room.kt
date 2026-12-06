package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.events.client_to_server.CellSelection
import com.techullurgy.chessk.common.events.client_to_server.PieceMove
import com.techullurgy.chessk.common.events.server_to_client.*
import com.techullurgy.chessk.common.models.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

class Room(
    val id: String,
    val name: String,
    val description: String,
    val createdBy: UserShared,
    coroutineDispatcher: CoroutineDispatcher,
    val timeControlMinutes: Int = 30,
) {
    private val coroutineScope = CoroutineScope(coroutineDispatcher + SupervisorJob())

    private val game = Game(id, coroutineScope)

    private val players = ConcurrentHashMap<PieceColorShared, Player>()

    private var timerJob: Job? = null

    /** A room is active while its game is running and has not finished. */
    val isActive: Boolean get() = game.isStarted && game.boardState.value !is GameCompletedEncodedBoardState

    val createdAt = Clock.System.now()

    val canStart: Boolean get() = players.size == 2

    fun addPlayer(player: Player) {
        if (players.size in 0 until 2) {
            players[player.colorAssigned] = player
        }
    }

    fun playerLeft(clientId: String) {
        // Players keep their seat so they can reconnect; nothing to tear down.
    }

    fun removePlayer(clientId: String) {
        players.entries.find { it.value.user.userId == clientId }?.key?.let {
            players.remove(it)
        }
    }

    fun startGame() {
        if(canStart) {
            game.start()
            observeBoardStateAndBroadcast()
            runTimer()
        }
    }

    fun playerEntered(clientId: String) {
        val justStarted = canStart && !game.isStarted
        if (justStarted) startGame()
        coroutineScope.launch {
            if (justStarted) {
                // Tell the player who was already waiting that the game has begun.
                getAssignedPlayers().forEach { sendCurrentBoardStateToPlayer(it.user.userId) }
            } else {
                sendCurrentBoardStateToPlayer(clientId)
            }
        }
    }

    fun cellSelectedForMove(data: CellSelection) {
        if(data.color != game.currentPlayerColor) return

        val availableIndices = game.cellSelectedForMove(data.selectedIndex)
        val availableMoves = availableIndices.map {
            MoveShared(data.selectedIndex, it)
        }
        coroutineScope.launch {
            sendToCurrentPlayer(
                SelectionResult(
                    roomId = id,
                    availableMoves = availableMoves,
                    selectedIndex = data.selectedIndex
                )
            )
        }
    }

    /**
     * The single game input: [clientId]'s player tapped board cell [index]. The room decides whether that
     * selects a piece, plays the selected piece there, or clears the selection. Clients never decide this.
     */
    fun cellTapped(clientId: String, index: Int) {
        val color = players.entries.find { it.value.user.userId == clientId }?.key ?: return
        if (!game.isStarted || game.isOver || color != game.currentPlayerColor) return

        val selected = game.selectedIndex
        when {
            selected != null && index in game.legalMovesFrom(selected) -> {
                if (game.move(index)) {
                    runTimer()
                    coroutineScope.launch { players[color]?.sendEvent(ResetSelectionDone(roomId = id)) }
                }
            }
            game.colorAt(index) == color ->
                if (index == selected) resetSelection() else cellSelectedForMove(CellSelection(id, color, index))
            selected != null -> resetSelection()
        }
    }

    fun movePiece(data: PieceMove) {
        if(data.color != game.currentPlayerColor) return

        if(!game.canMakeMove) return

        if (!game.move(data.to)) return

        runTimer()
    }

    fun resign(clientId: String) {
        val color = players.entries.find { it.value.user.userId == clientId }?.key ?: return
        game.resign(color)
    }

    fun resetSelection() {
        game.resetSelection()
        coroutineScope.launch {
            sendToCurrentPlayer(ResetSelectionDone(roomId = id))
        }
    }

    fun isMember(clientId: String): Boolean {
        return getAssignedPlayers().firstOrNull { it.user.userId == clientId } != null
    }

    fun getAssignedPlayers(): Set<Player> = players.values.toSet()

    private fun getGameStartedEvent(assignedColor: PieceColorShared) = GameStarted(
        roomId = id,
        assignedColor = assignedColor,
        members = players.entries.map {
            MemberShared(
                assignedColor = it.key,
                user = it.value.user,
            )
        }
    )

    private fun runTimer() {
        timerJob?.cancel()
        timerJob = coroutineScope.launch {
            val activePlayer = players.values.find { it.colorAssigned == game.currentPlayerColor } ?: return@launch
            val inactivePlayer = players.values.find { it.colorAssigned != game.currentPlayerColor } ?: return@launch

            while(currentCoroutineContext().isActive && game.isStarted && !game.isOver) {
                activePlayer.timeLeft -= 1.seconds

                val timerUpdate = TimerUpdate(
                    roomId = id,
                    whiteTime = if (activePlayer.colorAssigned == PieceColorShared.White) activePlayer.timeLeft.inWholeSeconds else inactivePlayer.timeLeft.inWholeSeconds,
                    blackTime = if (activePlayer.colorAssigned == PieceColorShared.Black) activePlayer.timeLeft.inWholeSeconds else inactivePlayer.timeLeft.inWholeSeconds
                )

                broadcast(timerUpdate)

                if(activePlayer.timeLeft == 0.seconds) {
                    game.timeoutBy(activePlayer.colorAssigned)
                    return@launch
                }

                delay(1.seconds)
            }
        }
    }

    private suspend fun sendCurrentBoardStateToPlayer(clientId: String) {
        getAssignedPlayers().find { it.user.userId == clientId }?.also {
            it.sendEvent(getGameStartedEvent(it.colorAssigned))
            it.sendEvent(game.boardState.value.toGameUpdate())
        }
    }

    private fun observeBoardStateAndBroadcast() {
        coroutineScope.launch {
            game.boardState.collectLatest {
                broadcast(it.toGameUpdate())
            }
        }.invokeOnCompletion { println("Board state flow completed!") }
    }

    private suspend fun broadcast(event: ServerToClientBaseEvent) {
        supervisorScope {
            launch { players[PieceColorShared.White]?.sendEvent(event) }
            launch { players[PieceColorShared.Black]?.sendEvent(event) }
        }
    }

    private suspend fun sendToCurrentPlayer(event: ServerToClientBaseEvent) {
        if (game.currentPlayerColor == PieceColorShared.White) {
            whitePlayerSend(event)
        } else {
            blackPlayerSend(event)
        }
    }

    private suspend fun whitePlayerSend(event: ServerToClientBaseEvent) =
        players[PieceColorShared.White]?.sendEvent(event)

    private suspend fun blackPlayerSend(event: ServerToClientBaseEvent) =
        players[PieceColorShared.Black]?.sendEvent(event)

    fun invalidateRoom() {
        coroutineScope.cancel()
    }

    internal fun toGameRoom() = GameRoomShared(
        roomId = id,
        name = name,
        description = description,
        createdBy = createdBy,
        createdAt = createdAt,
        isActive = isActive,
        players = players.entries.map {
            MemberShared(
                assignedColor = it.key,
                user = it.value.user,
            )
        }
    )
}