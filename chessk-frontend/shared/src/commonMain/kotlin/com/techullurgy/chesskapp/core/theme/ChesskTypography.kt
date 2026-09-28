package com.techullurgy.chesskapp.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import chesskapp.shared.generated.resources.Res
import chesskapp.shared.generated.resources.bungee_regular
import chesskapp.shared.generated.resources.roboto_variable
import org.jetbrains.compose.resources.Font

class ChesskTypography internal constructor(
    val body: TextStyle,
    val caption: TextStyle,
    val title: TextStyle,
    val outway: TextStyle
) {
    val bodyBold = body.copy(fontWeight = FontWeight.Bold)
    val bodySemiBold = body.copy(fontWeight = FontWeight.SemiBold)
    val bodyExtraBold = body.copy(fontWeight = FontWeight.ExtraBold)

    val captionBold = caption.copy(fontWeight = FontWeight.Bold)
    val captionSemiBold = caption.copy(fontWeight = FontWeight.SemiBold)
    val captionExtraBold = caption.copy(fontWeight = FontWeight.ExtraBold)

    val titleBold = title.copy(fontWeight = FontWeight.Bold)
    val titleSemiBold = title.copy(fontWeight = FontWeight.SemiBold)
    val titleExtraBold = title.copy(fontWeight = FontWeight.ExtraBold)
}

internal val ThemeTypography @Composable get() = ChesskTypography(
    body = TextStyle(
        fontFamily = RobotoFontFamily,
        fontSize = 18.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    ),
    caption = TextStyle(
        fontFamily = RobotoFontFamily,
        fontSize = 14.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Normal
    ),
    title = TextStyle(
        fontFamily = RobotoFontFamily,
        fontSize = 24.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    outway = TextStyle(
        fontFamily = BungeeFontFamily,
        fontSize = 40.sp,
        fontWeight = FontWeight.ExtraBold
    ),
)

private val RobotoFontFamily
    @Composable get() = FontFamily(
        Font(Res.font.roboto_variable, FontWeight.Normal),
        Font(Res.font.roboto_variable, FontWeight.Bold),
        Font(Res.font.roboto_variable, FontWeight.SemiBold),
        Font(Res.font.roboto_variable, FontWeight.ExtraBold),
    )

private val BungeeFontFamily
    @Composable get() = FontFamily(
        Font(Res.font.bungee_regular, FontWeight.ExtraBold)
    )