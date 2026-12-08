package com.techullurgy.chesskapp.screens.auth_screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techullurgy.chesskapp.components.BrandMark
import com.techullurgy.chesskapp.components.GlassCard
import com.techullurgy.chesskapp.components.PieceCluster
import com.techullurgy.chesskapp.components.Staggered
import com.techullurgy.chesskapp.core.theme.ChessKTheme
import com.techullurgy.chesskapp.core.utils.DeviceConfigurationType
import com.techullurgy.chesskapp.screens.game_screen.adaptive.LocalDeviceType

/**
 * Shared adaptive frame for the login / register screens.
 *  - Phone portrait: brand + headline stacked above the form, scrollable.
 *  - Tablet portrait: the same, but the form sits in a centred glass card.
 *  - Landscape / desktop: split layout — brand panel on the left, form card on the right.
 */
@Composable
internal fun AuthScaffold(
    headline: String,
    subtitle: String,
    form: @Composable ColumnScope.() -> Unit,
) {
    val deviceType = LocalDeviceType.current
    val colors = ChessKTheme.colors
    val split = deviceType == DeviceConfigurationType.PhoneLandscape ||
            deviceType == DeviceConfigurationType.TabletLandscape ||
            deviceType == DeviceConfigurationType.Desktop

    BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
        val viewportHeight = maxHeight
        PieceCluster()

        val headlineContent: @Composable (centered: Boolean) -> Unit = { centered ->
            Column(horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
                Staggered(0) { BrandMark(iconSize = 44.dp, textSizeSp = 26) }
                Spacer(Modifier.height(24.dp))
                Staggered(1) {
                    Text(
                        text = headline,
                        style = ChessKTheme.typography.outway.copy(
                            brush = Brush.linearGradient(listOf(colors.textPrimary, colors.accent)),
                            lineHeight = 44.sp,
                            textAlign = if (centered) TextAlign.Center else TextAlign.Start
                        ),
                        fontSize = 36.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
                Staggered(2) {
                    Text(
                        text = subtitle,
                        style = ChessKTheme.typography.body,
                        color = colors.textSecondary,
                        lineHeight = 24.sp,
                        textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                        modifier = Modifier.widthIn(max = 420.dp)
                    )
                }
            }
        }

        if (split) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(horizontal = 48.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) { headlineContent(false) }
                Staggered(3, modifier = Modifier.weight(1f).widthIn(max = 500.dp)) {
                    GlassCard(Modifier.fillMaxWidth(), glow = colors.accentAlt) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            content = form
                        )
                    }
                }
            }
        } else {
            val tablet = deviceType == DeviceConfigurationType.TabletPortrait
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = viewportHeight)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                headlineContent(true)
                Spacer(Modifier.height(if (tablet) 40.dp else 28.dp))
                Staggered(3, modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
                    GlassCard(Modifier.fillMaxWidth(), glow = colors.accentAlt) {
                        Column(
                            modifier = Modifier.padding(if (tablet) 28.dp else 20.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            content = form
                        )
                    }
                }
            }
        }
    }
}


/** Inline, animated error line used by the login and register forms. */
@androidx.compose.runtime.Composable
internal fun AuthError(message: String?) {
    androidx.compose.animation.AnimatedVisibility(visible = message != null) {
        androidx.compose.material3.Text(
            text = message.orEmpty(),
            style = com.techullurgy.chesskapp.core.theme.ChessKTheme.typography.caption,
            color = com.techullurgy.chesskapp.core.theme.ChessKTheme.colors.danger,
        )
    }
}
