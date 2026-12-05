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

internal val DarkChessKColors = ChessKColors(
    boardWhiteColor = Color(0xFFEBD9B4),
    boardBlackColor = Color(0xFF9C6B4E),
    boardBorderColor = Color(0x33FFFFFF),
    cellAvailableColor = Color(0xFF7CF2B5),
    cellInCheckColor = Color(0xFFFF4D5E),
    cellSelectedColor = Color(0xFFFFD166),
    cellLastMoveColor = Color(0xFF8EA7FF),

    backgroundTop = Color(0xFF0B0A1F),
    backgroundBottom = Color(0xFF17102E),
    auroraA = Color(0xFF7C5CFF),
    auroraB = Color(0xFF19D3C5),
    auroraC = Color(0xFFFF6FB1),

    surface = Color(0x1AFFFFFF),
    surfaceStrong = Color(0x2EFFFFFF),
    surfaceStroke = Color(0x33FFFFFF),

    textPrimary = Color(0xFFF6F4FF),
    textSecondary = Color(0xB3F6F4FF),
    textOnAccent = Color(0xFF1B1230),

    accent = Color(0xFFFFC857),
    accentAlt = Color(0xFF8B6CFF),
    success = Color(0xFF4ADE9B),
    danger = Color(0xFFFF5C70),
)

internal val LightChessKColors = ChessKColors(
    boardWhiteColor = Color(0xFFF3E6C8),
    boardBlackColor = Color(0xFFB98B6C),
    boardBorderColor = Color(0x33000000),
    cellAvailableColor = Color(0xFF2FBF85),
    cellInCheckColor = Color(0xFFE5384C),
    cellSelectedColor = Color(0xFFF2B233),
    cellLastMoveColor = Color(0xFF6C86F2),

    backgroundTop = Color(0xFFF6F1FF),
    backgroundBottom = Color(0xFFE9F6F6),
    auroraA = Color(0xFFB9A4FF),
    auroraB = Color(0xFF8BE8DF),
    auroraC = Color(0xFFFFB5D4),

    surface = Color(0x99FFFFFF),
    surfaceStrong = Color(0xCCFFFFFF),
    surfaceStroke = Color(0x1F1B1230),

    textPrimary = Color(0xFF1B1230),
    textSecondary = Color(0xB31B1230),
    textOnAccent = Color(0xFF1B1230),

    accent = Color(0xFFF2A91B),
    accentAlt = Color(0xFF6A4CF0),
    success = Color(0xFF1FA971),
    danger = Color(0xFFE5384C),
)
