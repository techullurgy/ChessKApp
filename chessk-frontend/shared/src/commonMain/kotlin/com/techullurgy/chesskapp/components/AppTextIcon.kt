package com.techullurgy.chesskapp.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import chesskapp.shared.generated.resources.Res
import chesskapp.shared.generated.resources.chessk_text
import org.jetbrains.compose.resources.painterResource

@Composable
fun AppTextIcon(
    modifier: Modifier
) {
    Box(
        modifier = modifier
            .layout { m, c ->
                val intrinsicWidth = m.maxIntrinsicWidth(c.maxHeight)
                val intrinsicHeight = m.maxIntrinsicHeight(c.maxWidth)

                val aspectRatio = intrinsicWidth / intrinsicHeight

                val width = c.maxWidth
                val height = width / aspectRatio

                val p = m.measure(Constraints.fixed(width, height))
                layout(p.width, p.height) {
                    p.place(0,0)
                }
            }
    ) {
        Icon(
            painter = painterResource(Res.drawable.chessk_text),
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )
    }
}