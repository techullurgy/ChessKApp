package com.techullurgy.chesskapp.screens.game_screen.adaptive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techullurgy.chesskapp.screens.game_screen.components.GameTopBar
import com.techullurgy.chesskapp.screens.game_screen.components.TurnBanner
import com.techullurgy.chesskapp.screens.game_screen.models.GameState

@Composable
internal fun PhonePortraitGameScreen(
    state: GameState.Data
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GameTopBar(compact = true)

        OpponentCard(state, avatarSize = 44.dp)

        Box(
            modifier = Modifier.weight(1f).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            GameBoard(state)
        }

        TurnBanner(state)

        YourCard(state, avatarSize = 44.dp)
    }
}
