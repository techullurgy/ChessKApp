package com.techullurgy.chesskapp.components

import androidx.compose.animation.core.DeferredTargetAnimation
import androidx.compose.animation.core.ExperimentalAnimatableApi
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
    containerColor: Color,
    shape: Shape
): TextFieldDecorator = TextFieldDecorator { innerTextField ->
    LookaheadScope {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerColor, shape)
                .border(2.dp, Color.Black, shape)
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(12.dp)
            ) {
                innerTextField()
            }
            Text(
                text = placeholderText,
                style = ChessKTheme.LocalChessKTheme.current.typography.titleSemiBold,
                color = Color.Gray.copy(alpha = 0.45f),
                fontSize = if(shouldShowPlaceholder) 28.sp else 14.sp,
                modifier = Modifier
                    .align(
                        if(shouldShowPlaceholder) Alignment.CenterStart else Alignment.TopStart
                    )
                    .padding(start = if(shouldShowPlaceholder) 24.dp else 12.dp)
                    .animateApproach(
                        sizeSpec = spring(),
                        positionSpec = spring()
                    )
            )
        }
    }
}

@OptIn(ExperimentalAnimatableApi::class)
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