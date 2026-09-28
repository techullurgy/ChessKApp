package com.techullurgy.chesskapp.screens.auth_screen

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class RegisterViewModel: ViewModel() {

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

    fun uiAction(action: RegisterAction.UiAction) {
        when(action) {
            RegisterAction.UiAction.OnRegistrationTriggered -> TODO()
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
    val selectedAvatar: String? = "meme_1",
    val usernameError: String? = null,
    val passwordError: String? = null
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