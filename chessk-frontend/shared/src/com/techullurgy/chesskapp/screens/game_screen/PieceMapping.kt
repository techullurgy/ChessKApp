package com.techullurgy.chesskapp.screens.game_screen

import com.techullurgy.chessk.common.models.Bishop
import com.techullurgy.chessk.common.models.King
import com.techullurgy.chessk.common.models.Knight
import com.techullurgy.chessk.common.models.Pawn
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.PieceShared
import com.techullurgy.chessk.common.models.Queen
import com.techullurgy.chessk.common.models.Rook
import com.techullurgy.chesskapp.screens.game_screen.models.UiPiece
import com.techullurgy.chesskapp.screens.game_screen.models.UiPieceColor

internal fun PieceColorShared.toUi(): UiPieceColor = when (this) {
    PieceColorShared.White -> UiPieceColor.White
    PieceColorShared.Black -> UiPieceColor.Black
}

internal fun PieceShared.toUiPiece(): UiPiece = when (this) {
    is King -> UiPiece.King(color.toUi())
    is Queen -> UiPiece.Queen(color.toUi())
    is Bishop -> UiPiece.Bishop(color.toUi())
    is Knight -> UiPiece.Knight(color.toUi())
    is Rook -> UiPiece.Rook(color.toUi())
    is Pawn -> UiPiece.Sepoy(color.toUi())
}
