package com.techullurgy.chessk.common.models

import com.techullurgy.chessk.common.utils.PieceSerializer
import com.techullurgy.chessk.common.utils.SharedConstants
import kotlinx.serialization.Serializable

@Serializable(with = PieceSerializer::class)
sealed class PieceShared {
    abstract val color: PieceColorShared

    protected abstract fun encodePiece(): String

    private fun encodeAsString(): String {
        val colorCode = when(color) {
            PieceColorShared.White -> SharedConstants.Codes.CHESSK_WHITE_COLOR_CODE
            PieceColorShared.Black -> SharedConstants.Codes.CHESSK_BLACK_COLOR_CODE
        }
        return "$colorCode:${encodePiece()}"
    }

    final override fun toString(): String = encodeAsString()

    companion object {
        fun decodeFromString(value: String): PieceShared? {
            // Wire format is "<colorCode>:<pieceCode>"
            if(value.length != 3 || value[1] != ':') return null

            val colorCode = when(value[0]) {
                SharedConstants.Codes.CHESSK_WHITE_COLOR_CODE -> PieceColorShared.White
                SharedConstants.Codes.CHESSK_BLACK_COLOR_CODE -> PieceColorShared.Black
                else -> return null
            }

            return when(value[2]) {
                SharedConstants.Codes.CHESSK_BISHOP_CODE -> Bishop(colorCode)
                SharedConstants.Codes.CHESSK_KING_CODE -> King(colorCode)
                SharedConstants.Codes.CHESSK_KNIGHT_CODE -> Knight(colorCode)
                SharedConstants.Codes.CHESSK_PAWN_CODE -> Pawn(colorCode)
                SharedConstants.Codes.CHESSK_QUEEN_CODE -> Queen(colorCode)
                SharedConstants.Codes.CHESSK_ROOK_CODE -> Rook(colorCode)
                else -> null
            }
        }
    }
}

@Serializable
data class King(override val color: PieceColorShared) : PieceShared() {
    override fun encodePiece(): String {
        return "${SharedConstants.Codes.CHESSK_KING_CODE}"
    }
}

@Serializable
data class Queen(override val color: PieceColorShared) : PieceShared() {
    override fun encodePiece(): String {
        return "${SharedConstants.Codes.CHESSK_QUEEN_CODE}"
    }
}

@Serializable
data class Bishop(override val color: PieceColorShared) : PieceShared() {
    override fun encodePiece(): String {
        return "${SharedConstants.Codes.CHESSK_BISHOP_CODE}"
    }
}

@Serializable
data class Knight(override val color: PieceColorShared) : PieceShared() {
    override fun encodePiece(): String {
        return "${SharedConstants.Codes.CHESSK_KNIGHT_CODE}"
    }
}

@Serializable
data class Rook(override val color: PieceColorShared) : PieceShared() {
    override fun encodePiece(): String {
        return "${SharedConstants.Codes.CHESSK_ROOK_CODE}"
    }
}

@Serializable
data class Pawn(override val color: PieceColorShared) : PieceShared() {
    override fun encodePiece(): String {
        return "${SharedConstants.Codes.CHESSK_PAWN_CODE}"
    }
}