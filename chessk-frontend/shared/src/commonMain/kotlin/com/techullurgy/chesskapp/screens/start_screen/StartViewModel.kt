package com.techullurgy.chesskapp.screens.start_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.remote.ApiException
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class StartUiState(
    val isBusy: Boolean = false,
    val error: String? = null,
)

class StartViewModel(private val api: ChessKApi = AppGraph.api) : ViewModel() {
    val state: StateFlow<StartUiState> field = MutableStateFlow(StartUiState())

    fun createRoom(minutes: Int, onNeedLogin: () -> Unit, onReady: (roomCode: String) -> Unit) {
        enterRoom(onNeedLogin, onReady) { token ->
            // The creator also takes a seat so they can open the room straight away.
            api.createRoom(token, minutes).mapCatching { room ->
                api.joinRoom(token, room.roomId).getOrThrow().roomId
            }
        }
    }

    fun joinRoom(code: String, onNeedLogin: () -> Unit, onReady: (roomCode: String) -> Unit) {
        enterRoom(onNeedLogin, onReady) { token -> api.joinRoom(token, code).map { it.roomId } }
    }

    private fun enterRoom(
        onNeedLogin: () -> Unit,
        onReady: (String) -> Unit,
        request: suspend (token: String) -> Result<String>,
    ) {
        if (state.value.isBusy) return
        state.value = StartUiState(isBusy = true)
        viewModelScope.launch {
            val token = AppGraph.token()
            if (token == null) {
                state.value = StartUiState(error = "Log in or create an account to play.")
                onNeedLogin()
                return@launch
            }
            request(token)
                .onSuccess { state.value = StartUiState(); onReady(it) }
                .onFailure {
                    if (it is ApiException && it.status == 401) {
                        // Server restarted or the token expired: sign out and ask for a fresh login.
                        AppGraph.signOut()
                        state.value = StartUiState(error = "Your session expired. Please log in again.")
                        onNeedLogin()
                    } else {
                        state.value = StartUiState(error = it.message)
                    }
                }
        }
    }
}
