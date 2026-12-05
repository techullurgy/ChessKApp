package com.techullurgy.chesskapp.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.DeferredTargetAnimation
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.layout.approachLayout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.core.theme.ChessKTheme

@Suppress("FunctionName")
internal fun AppTextFieldDecorator(
    shouldShowPlaceholder: Boolean,
    placeholderText: String,
    isFocused: Boolean,
    shape: Shape,
    leadingIcon: (@Composable () -> Unit)? = null,
): TextFieldDecorator = TextFieldDecorator { innerTextField ->
    val colors = ChessKTheme.colors
    val borderColor by animateColorAsState(
        if (isFocused) colors.accent else colors.surfaceStroke,
        tween(250),
        label = "fieldBorder"
    )
    val borderWidth by animateDpAsState(if (isFocused) 2.dp else 1.dp, tween(250), label = "fieldBorderWidth")
    val labelColor by animateColorAsState(
        if (isFocused) colors.accent else colors.textSecondary,
        tween(250),
        label = "fieldLabel"
    )

    LookaheadScope {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface, shape)
                .border(borderWidth, borderColor, shape)
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 12.dp, end = 12.dp, top = 22.dp, bottom = 8.dp)
            ) {
                innerTextField()
            }
            Text(
                text = placeholderText,
                style = ChessKTheme.typography.titleSemiBold,
                color = labelColor,
                fontSize = if(shouldShowPlaceholder) 18.sp else 12.sp,
                modifier = Modifier
                    .align(
                        if(shouldShowPlaceholder) Alignment.CenterStart else Alignment.TopStart
                    )
                    .padding(
                        start = 12.dp,
                        top = if(shouldShowPlaceholder) 0.dp else 6.dp
                    )
                    .animateApproach(
                        sizeSpec = spring(),
                        positionSpec = spring()
                    )
            )
        }
    }
}

context(lookaheadScope: LookaheadScope)
private fun Modifier.animateApproach(
    sizeSpec: FiniteAnimationSpec<IntSize>,
    positionSpec: FiniteAnimationSpec<IntOffset>
) = composed {
    val scope = rememberCoroutineScope()

    val sizeAnim = remember { DeferredTargetAnimation(IntSize.VectorConverter) }
    val positionAnim = remember { DeferredTargetAnimation(IntOffset.VectorConverter) }

    approachLayout(
        isMeasurementApproachInProgress = { lookaheadSize ->
            sizeAnim.updateTarget(lookaheadSize, scope, sizeSpec)
            !sizeAnim.isIdle
        },
        isPlacementApproachInProgress = { lookaheadCoordinates ->
            val targetOffset = with(lookaheadScope) {
                lookaheadScopeCoordinates
                    .localLookaheadPositionOf(lookaheadCoordinates)
                    .round()
            }
            positionAnim.updateTarget(targetOffset, scope, positionSpec)
            !positionAnim.isIdle
        }
    ) { measurable, _ ->

        val animatedSize = sizeAnim.updateTarget(lookaheadSize, scope, sizeSpec)
        val animatedConstraints = Constraints.fixed(animatedSize.width, animatedSize.height)

        val placeable = measurable.measure(animatedConstraints)

        layout(placeable.width, placeable.height) {
            val coords = coordinates ?: return@layout
            val targetOffset = with(lookaheadScope) {
                lookaheadScopeCoordinates
                    .localLookaheadPositionOf(coords)
                    .round()
            }
            val animatedOffset = positionAnim.updateTarget(targetOffset, scope, positionSpec)
            val actualOffset = with(lookaheadScope) {
                lookaheadScopeCoordinates
                    .localPositionOf(coords)
                    .round()
            }
            val offset = animatedOffset - actualOffset

            placeable.place(offset)
        }
    }
}