package com.techullurgy.chesskapp

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chesskapp.core.data.ServerConfig
import com.techullurgy.chesskapp.core.data.remote.HttpChessKApi
import com.techullurgy.chesskapp.core.data.remote.KtorGameConnection
import com.techullurgy.chesskapp.screens.game_screen.GameViewModel
import com.techullurgy.chesskapp.screens.game_screen.models.GameState
import com.techullurgy.chesskapp.screens.game_screen.models.UiTurn
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Drives the real client stack (HTTP API, Ktor websocket, GameViewModel) against a running backend and plays
 * Scholar's mate through the same tap path the UI uses. Skipped unless CHESSK_E2E_URL is set, e.g.
 * `CHESSK_E2E_URL=http://localhost:8080 ./gradlew :shared:jvmTest --tests '*EndToEndSmokeTest*'`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EndToEndSmokeTest {
    @Test
    fun twoPlayersPlayAFullGameThroughTheRealStack() {
        val url = System.getenv("CHESSK_E2E_URL") ?: return
        ServerConfig.baseUrl = url
        Dispatchers.setMain(Dispatchers.Default)
        try {
            runBlocking { play() }
        } finally {
            Dispatchers.resetMain()
        }
    }

    private suspend fun play() {
        val client = HttpClient {
            install(ContentNegotiation) { json(baseEventJson) }
            install(WebSockets)
        }
        val api = HttpChessKApi(client)
        val suffix = System.currentTimeMillis().toString().takeLast(6)
        val alice = api.register("alice$suffix", "secret1", "memo_1").getOrThrow()
        val bob = api.register("bob$suffix", "secret1", "memo_2").getOrThrow()

        val room = api.createRoom(alice.token, 10).getOrThrow()
        api.joinRoom(alice.token, room.roomId).getOrThrow()

        val white = GameViewModel(room.roomId, { alice.token }, { KtorGameConnection(client, it) })
        withTimeout(10_000) { white.state.first { it is GameState.Waiting } }

        api.joinRoom(bob.token, room.roomId).getOrThrow()
        val black = GameViewModel(room.roomId, { bob.token }, { KtorGameConnection(client, it) })
        withTimeout(10_000) {
            white.state.first { it is GameState.Data }
            black.state.first { it is GameState.Data }
        }

        // cell -> index of the cell as drawn for that player (white's rows are mirrored)
        fun ui(cell: String, whitePlayer: Boolean): Int {
            val row = cell[1].digitToInt() - 1
            val col = cell[0] - 'a'
            return (if (whitePlayer) 7 - row else row) * 8 + col
        }

        suspend fun move(vm: GameViewModel, whitePlayer: Boolean, from: String, to: String) {
            withTimeout(10_000) { vm.state.first { (it as? GameState.Data)?.turn is UiTurn.YourTurn } }
            vm.onCellClick(ui(from, whitePlayer))
            withTimeout(10_000) {
                vm.state.first { ((it as? GameState.Data)?.turn as? UiTurn.YourTurn)?.selectedIndex == ui(from, whitePlayer) }
            }
            vm.onCellClick(ui(to, whitePlayer))
        }

        move(white, true, "e2", "e4")
        move(black, false, "e7", "e5")
        move(white, true, "d1", "h5")
        move(black, false, "b8", "c6")
        move(white, true, "f1", "c4")
        move(black, false, "g8", "f6")
        move(white, true, "h5", "f7")

        withTimeout(10_000) {
            white.state.first { (it as? GameState.Data)?.result != null }
            black.state.first { (it as? GameState.Data)?.result != null }
        }
        assertEquals("You won!", (white.state.value as GameState.Data).result)
        assertEquals("You lost", (black.state.value as GameState.Data).result)
        // Queen took the f7 pawn: captured by white, and white leads by one point on both screens.
        assertEquals(1, (white.state.value as GameState.Data).materialLead)
        assertEquals(-1, (black.state.value as GameState.Data).materialLead)
        client.close()
    }
}
