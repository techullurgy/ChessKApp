package com.techullurgy.chessk.domain

import com.techullurgy.chessk.common.models.PieceColorShared

sealed interface GameEndResult {
    data class GameWonBy(val color: PieceColorShared) : GameEndResult
    data object GameTied : GameEndResult
}