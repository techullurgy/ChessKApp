package com.techullurgy.chesskapp.screens.auth_screen

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class RegisterViewModel(private val api: ChessKApi = AppGraph.api): ViewModel() {

    val state: StateFlow<RegisterUiState> field = MutableStateFlow(RegisterUiState())

    init {
        observeForUsernameErrors()
        observeForPasswordErrors()
    }

    fun observeForUsernameErrors() {
        viewModelScope.launch {
            snapshotFlow { state.value.username.text }
                .map { it.toString() }
                .collectLatest {

                }
        }
    }

    fun observeForPasswordErrors() {
        viewModelScope.launch {
            snapshotFlow { state.value.password.text }
                .map { it.toString() }
                .collectLatest {

                }
        }
    }

    private fun register() {
        val current = state.value
        if (current.isBusy) return
        val username = current.username.text.toString().trim()
        val password = current.password.text.toString()
        val problem = when {
            username.length !in 3..20 || !username.all { it.isLetterOrDigit() || it == '_' } ->
                "Username must be 3-20 letters, digits or _."
            password.length < 6 -> "Password must be at least 6 characters."
            else -> null
        }
        if (problem != null) {
            state.value = current.copy(error = problem)
            return
        }
        state.value = current.copy(isBusy = true, error = null)
        viewModelScope.launch {
            api.register(username, password, current.selectedAvatar ?: "memo_1")
                .onSuccess {
                    AppGraph.onAuthenticated(it)
                    state.value = state.value.copy(isBusy = false, isRegistered = true)
                }
                .onFailure { state.value = state.value.copy(isBusy = false, error = it.message) }
        }
    }

    fun uiAction(action: RegisterAction.UiAction) {
        when(action) {
            RegisterAction.UiAction.OnRegistrationTriggered -> register()
            is RegisterAction.UiAction.OnAvatarChanged -> {
                state.value = state.value.copy(selectedAvatar = action.avatar)
            }
        }
    }
}

@Stable
data class RegisterUiState(
    val username: TextFieldState = TextFieldState(),
    val password: TextFieldState = TextFieldState(),
    val selectedAvatar: String? = "memo_1",
    val usernameError: String? = null,
    val passwordError: String? = null,
    val error: String? = null,
    val isBusy: Boolean = false,
    val isRegistered: Boolean = false,
)

sealed interface RegisterAction {
    sealed interface UiAction {
        data object OnRegistrationTriggered: UiAction
        data class OnAvatarChanged(val avatar: String): UiAction
    }

    sealed interface ResultAction {
        data object OnRegistrationComplete: ResultAction
    }
}