package com.techullurgy.chesskapp

import com.techullurgy.chessk.common.models.Bishop
import com.techullurgy.chessk.common.models.King
import com.techullurgy.chessk.common.models.Knight
import com.techullurgy.chessk.common.models.Pawn
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.Queen
import com.techullurgy.chessk.common.models.Rook
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.store.KeyValueStorage
import com.techullurgy.chesskapp.screens.game_screen.models.UiPiece
import com.techullurgy.chesskapp.screens.game_screen.models.UiPieceColor
import com.techullurgy.chesskapp.screens.game_screen.toUiPiece
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionAndMappingTest {
    private class MapStorage(val map: MutableMap<String, String> = mutableMapOf()) : KeyValueStorage {
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String?) { if (value == null) map.remove(key) else map[key] = value }
    }

    @Test
    fun loginIsPersistedAndRestoredThenCleared() = runTest {
        val storage = MapStorage()
        AppGraph.install(storage)
        AppGraph.onAuthenticated(AuthResponse("tok", UserShared("u1", "alice", "memo_2")))
        assertEquals("tok", storage.map["token"])

        // Simulate a restart: wipe in-memory state, then install the same storage again.
        AppGraph.signOut()
        assertNull(AppGraph.currentUser.value)
        assertNull(AppGraph.token())
        assertNull(storage.map["token"])

        val restored = MapStorage(
            mutableMapOf("token" to "t2", "user_id" to "u2", "user_name" to "bob", "user_avatar" to "memo_3")
        )
        AppGraph.install(restored)
        assertEquals(UserShared("u2", "bob", "memo_3"), AppGraph.currentUser.value)
        assertEquals("t2", AppGraph.token())
        assertEquals(true, AppGraph.session.isLoggedIn.first())

        AppGraph.signOut()
    }

    @Test
    fun serverPiecesMapToUiPieces() {
        assertEquals(UiPiece.King(UiPieceColor.White), King(PieceColorShared.White).toUiPiece())
        assertEquals(UiPiece.Queen(UiPieceColor.Black), Queen(PieceColorShared.Black).toUiPiece())
        assertEquals(UiPiece.Rook(UiPieceColor.White), Rook(PieceColorShared.White).toUiPiece())
        assertEquals(UiPiece.Bishop(UiPieceColor.Black), Bishop(PieceColorShared.Black).toUiPiece())
        assertEquals(UiPiece.Knight(UiPieceColor.White), Knight(PieceColorShared.White).toUiPiece())
        assertEquals(UiPiece.Sepoy(UiPieceColor.Black), Pawn(PieceColorShared.Black).toUiPiece())
    }
}

class CapturedPiecesTest {
    private fun state(vararg captured: UiPiece) = com.techullurgy.chesskapp.screens.game_screen.models.GameState.Data(
        you = com.techullurgy.chesskapp.screens.game_screen.models.UiParticipant("me", UiPieceColor.White),
        other = com.techullurgy.chesskapp.screens.game_screen.models.UiParticipant("them", UiPieceColor.Black),
        board = com.techullurgy.chesskapp.screens.game_screen.models.UiBoard(
            pieces = List(8) { List(8) { null } },
            cutPieces = captured.toList(),
        ),
        assignedColor = UiPieceColor.White,
        turn = com.techullurgy.chesskapp.screens.game_screen.models.UiTurn.OpponentTurn,
        kingCheckIndices = emptyList(),
        yourTime = 0,
        opponentTime = 0,
    )

    @Test
    fun capturesAreSplitPerPlayerAndSortedByValue() {
        val s = state(
            UiPiece.Sepoy(UiPieceColor.Black), UiPiece.Queen(UiPieceColor.Black), // taken by me
            UiPiece.Knight(UiPieceColor.White),                                  // taken by opponent
        )
        assertEquals(listOf(UiPiece.Queen(UiPieceColor.Black), UiPiece.Sepoy(UiPieceColor.Black)), s.capturedByYou)
        assertEquals(listOf(UiPiece.Knight(UiPieceColor.White)), s.capturedByOpponent)
        assertEquals(10 - 3, s.materialLead)
    }

    @Test
    fun noCapturesMeansEvenMaterial() {
        val s = state()
        assertEquals(emptyList(), s.capturedByYou)
        assertEquals(0, s.materialLead)
    }
}
