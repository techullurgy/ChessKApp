package com.techullurgy.chesskapp.core.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
class ChessKColors internal constructor(
    // Board
    val boardWhiteColor: Color,
    val boardBlackColor: Color,
    val boardBorderColor: Color,
    val cellAvailableColor: Color,
    val cellInCheckColor: Color,
    val cellSelectedColor: Color,
    val cellLastMoveColor: Color,

    // Backdrop
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val auroraA: Color,
    val auroraB: Color,
    val auroraC: Color,

    // Surfaces (glass)
    val surface: Color,
    val surfaceStrong: Color,
    val surfaceStroke: Color,

    // Content
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnAccent: Color,

    // Brand / semantic
    val accent: Color,
    val accentAlt: Color,
    val success: Color,
    val danger: Color,
)

// Brand: deep wine (#461220) with gold (#D9B26A); see the launcher icon.
internal val DarkChessKColors = ChessKColors(
    boardWhiteColor = Color(0xFFEBD9B4),
    boardBlackColor = Color(0xFF9A5560),
    boardBorderColor = Color(0x33F3D9A0),
    cellAvailableColor = Color(0xFF7CF2B5),
    cellInCheckColor = Color(0xFFFF4D5E),
    cellSelectedColor = Color(0xFFD9B26A),
    cellLastMoveColor = Color(0xFFE8A3B3),

    backgroundTop = Color(0xFF1F0810),
    backgroundBottom = Color(0xFF3A0F1C),
    auroraA = Color(0xFFB8892E),
    auroraB = Color(0xFF8A2B47),
    auroraC = Color(0xFF5C1830),

    surface = Color(0x1AFFF1D6),
    surfaceStrong = Color(0x2EFFF1D6),
    surfaceStroke = Color(0x33F3D9A0),

    textPrimary = Color(0xFFFBF1DE),
    textSecondary = Color(0xB3FBF1DE),
    textOnAccent = Color(0xFF2A0A12),

    accent = Color(0xFFD9B26A),
    accentAlt = Color(0xFF9B2F4C),
    success = Color(0xFF4ADE9B),
    danger = Color(0xFFFF6B7D),
)

internal val LightChessKColors = ChessKColors(
    boardWhiteColor = Color(0xFFF3E6C8),
    boardBlackColor = Color(0xFFA85F6A),
    boardBorderColor = Color(0x33461220),
    cellAvailableColor = Color(0xFF2FBF85),
    cellInCheckColor = Color(0xFFE5384C),
    cellSelectedColor = Color(0xFFC99A3E),
    cellLastMoveColor = Color(0xFFD9788E),

    backgroundTop = Color(0xFFFBF3E4),
    backgroundBottom = Color(0xFFF1E1C9),
    auroraA = Color(0xFFE6C37F),
    auroraB = Color(0xFFE9B7BC),
    auroraC = Color(0xFFF2D9A8),

    surface = Color(0x99FFFFFF),
    surfaceStrong = Color(0xCCFFFFFF),
    surfaceStroke = Color(0x2E461220),

    textPrimary = Color(0xFF2A0A12),
    textSecondary = Color(0xB32A0A12),
    textOnAccent = Color(0xFFFBF1DE),

    accent = Color(0xFF461220),
    accentAlt = Color(0xFFB8860B),
    success = Color(0xFF1FA971),
    danger = Color(0xFFD0293F),
)

/** The fixed brand colours (launcher icon, splash screens); identical in light and dark. */
object BrandColors {
    val Wine = Color(0xFF461220)
    val WineDeep = Color(0xFF2A0A12)
    val Gold = Color(0xFFD9B26A)
}
