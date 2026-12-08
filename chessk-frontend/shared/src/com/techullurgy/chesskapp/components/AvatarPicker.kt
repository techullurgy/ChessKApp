package com.techullurgy.chesskapp.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import chesskapp.shared.generated.resources.Res
import chesskapp.shared.generated.resources.allDrawableResources
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import org.jetbrains.compose.resources.painterResource

@Composable
fun AvatarPicker(
    label: String,
    selectedAvatar: String?,
    onAvatarSelected: (String) -> Unit
) {
    val colors = ChessKTheme.colors
    val keys = remember { allAvatarResources.keys.toList() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = label,
            style = ChessKTheme.typography.captionSemiBold,
            color = colors.textSecondary
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp)
        ) {
            items(keys, key = { it }) { key ->
                val selected = key == selectedAvatar
                val scale by animateFloatAsState(
                    if (selected) 1.18f else 1f,
                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                    label = "avatarScale"
                )
                val ring by animateColorAsState(
                    if (selected) colors.accent else colors.surfaceStroke,
                    tween(250),
                    label = "avatarRing"
                )
                val dim by animateFloatAsState(if (selected) 1f else 0.7f, tween(250), label = "avatarDim")

                Box(
                    modifier = Modifier
                        .graphicsLayer { scaleX = scale; scaleY = scale; alpha = dim }
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(if (selected) 3.dp else 1.dp, ring, CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onAvatarSelected(key) }
                ) {
                    Image(
                        painter = painterResource(allAvatarResources[key]!!),
                        contentDescription = null,
                        modifier = Modifier.size(60.dp).padding(if (selected) 3.dp else 0.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

private val allAvatarResources = Res.allDrawableResources
    .filter {
        it.key.startsWith("memo_")
    }
