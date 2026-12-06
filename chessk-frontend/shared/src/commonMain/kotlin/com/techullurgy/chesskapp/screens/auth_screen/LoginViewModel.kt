package com.techullurgy.chesskapp.screens.auth_screen

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val error: String? = null,
    val isBusy: Boolean = false,
    val isLoggedIn: Boolean = false,
)

class LoginViewModel(private val api: ChessKApi = AppGraph.api) : ViewModel() {
    val username = TextFieldState()
    val password = TextFieldState()

    val state: StateFlow<LoginUiState> field = MutableStateFlow(LoginUiState())

    fun login() {
        if (state.value.isBusy) return
        val name = username.text.toString().trim()
        val pass = password.text.toString()
        if (name.isEmpty() || pass.isEmpty()) {
            state.value = state.value.copy(error = "Enter your username and password.")
            return
        }
        state.value = state.value.copy(isBusy = true, error = null)
        viewModelScope.launch {
            api.login(name, pass)
                .onSuccess {
                    AppGraph.onAuthenticated(it)
                    state.value = state.value.copy(isBusy = false, isLoggedIn = true)
                }
                .onFailure { state.value = state.value.copy(isBusy = false, error = it.message) }
        }
    }
}
