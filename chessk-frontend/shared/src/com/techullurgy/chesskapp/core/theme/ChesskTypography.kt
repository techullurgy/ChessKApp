package com.techullurgy.chesskapp.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import chesskapp.shared.generated.resources.Res
import chesskapp.shared.generated.resources.bungee_regular
import chesskapp.shared.generated.resources.manrope_variable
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
        fontFamily = ManropeFontFamily,
        fontSize = 18.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Normal
    ),
    caption = TextStyle(
        fontFamily = ManropeFontFamily,
        fontSize = 14.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Normal
    ),
    title = TextStyle(
        fontFamily = ManropeFontFamily,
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

private val ManropeFontFamily
    @Composable get() = FontFamily(
        Font(Res.font.manrope_variable, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Normal.weight))),
        Font(Res.font.manrope_variable, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Bold.weight))),
        Font(Res.font.manrope_variable, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.SemiBold.weight))),
        Font(Res.font.manrope_variable, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.ExtraBold.weight))),
    )

private val BungeeFontFamily
    @Composable get() = FontFamily(
        Font(Res.font.bungee_regular, FontWeight.ExtraBold)
    )