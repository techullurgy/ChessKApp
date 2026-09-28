package com.techullurgy.chesskapp.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val keys = remember { allAvatarResources.keys.toList().also { println(it) } }

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = ChessKTheme.LocalChessKTheme.current.typography.titleSemiBold,
            fontSize = 16.sp
        )
        LazyRow(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                keys,
                key = { it }
            ) { key ->
                val resource = allAvatarResources[key]!!

                Box(
                    modifier = Modifier
                        .clickable { onAvatarSelected(key) }
                        .drawBehind {
                            drawCircle(
                                color = Color.Red
                            )
                            if(key == selectedAvatar) {
                                drawCircle(
                                    color = Color.Blue,
                                    style = Stroke(3.dp.toPx()),
                                    radius = size.minDimension * .55f
                                )
                            }
                        }
                        .padding(if(key == selectedAvatar) 4.dp else 0.dp)
                ) {
                    Image(
                        painter = painterResource(resource),
                        contentDescription = null,
                        modifier = Modifier.sizeIn(maxWidth = 60.dp, maxHeight = 60.dp),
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