package com.techullurgy.chesskapp.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.core.theme.ChessKTheme

enum class AppButtonStyle { Primary, Secondary }

/** Pill button with spring press feedback, hover lift and a gradient fill. */
@Composable
fun AppButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Primary,
    enabled: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = ChessKTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> 0.94f
            hovered -> 1.04f
            else -> 1f
        },
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "buttonScale"
    )

    val shape = RoundedCornerShape(50)
    val fill = when (style) {
        AppButtonStyle.Primary -> Brush.linearGradient(listOf(colors.accent, lerp(colors.accent, Color.Black, 0.18f)))
        AppButtonStyle.Secondary -> Brush.linearGradient(listOf(colors.surfaceStrong, colors.surface))
    }
    val contentColor = if (style == AppButtonStyle.Primary) colors.textOnAccent else colors.textPrimary

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.5f
            }
            .shadow(
                if (style == AppButtonStyle.Primary) 14.dp else 0.dp,
                shape,
                ambientColor = colors.accent,
                spotColor = colors.accent
            )
            .clip(shape)
            .background(fill, shape)
            .then(
                if (style == AppButtonStyle.Secondary) Modifier.border(BorderStroke(1.dp, colors.surfaceStroke), shape)
                else Modifier
            )
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .heightIn(min = 52.dp)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = ChessKTheme.typography.titleBold,
                fontSize = 17.sp,
                color = contentColor
            )
            trailing?.invoke()
        }
    }
}
