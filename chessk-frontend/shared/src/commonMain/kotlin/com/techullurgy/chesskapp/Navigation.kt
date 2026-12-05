package com.techullurgy.chesskapp

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.screens.start_screen.StartViewModel
import kotlinx.coroutines.launch
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.techullurgy.chesskapp.screens.auth_screen.LoginScreen
import com.techullurgy.chesskapp.screens.auth_screen.RegisterScreen
import com.techullurgy.chesskapp.screens.game_screen.GameScreen
import com.techullurgy.chesskapp.screens.start_screen.StartScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

private const val TRANSITION_MILLIS = 420

private val forwardTransition: ContentTransform =
    (slideInHorizontally(tween(TRANSITION_MILLIS)) { it / 5 } + fadeIn(tween(TRANSITION_MILLIS))) togetherWith
            (slideOutHorizontally(tween(TRANSITION_MILLIS)) { -it / 8 } + fadeOut(tween(TRANSITION_MILLIS / 2)))

private val backwardTransition: ContentTransform =
    (slideInHorizontally(tween(TRANSITION_MILLIS)) { -it / 8 } + fadeIn(tween(TRANSITION_MILLIS))) togetherWith
            (slideOutHorizontally(tween(TRANSITION_MILLIS)) { it / 5 } + fadeOut(tween(TRANSITION_MILLIS / 2)))

@Composable
fun Navigation() {
    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Start::class, Start.serializer())
                    subclass(Login::class, Login.serializer())
                    subclass(Register::class, Register.serializer())
                    subclass(Game::class, Game.serializer())
                }
            }
        },
        Start
    )

    val goBack: () -> Unit = { if (backStack.size > 1) backStack.removeLastOrNull() }
    val goHome: () -> Unit = { while (backStack.size > 1) backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = goBack,
        transitionSpec = { forwardTransition },
        popTransitionSpec = { backwardTransition },
        predictivePopTransitionSpec = { backwardTransition },
        entryProvider = entryProvider {
            entry<Start> {
                val viewModel = viewModel { StartViewModel() }
                val state by viewModel.state.collectAsStateWithLifecycle()
                val user by AppGraph.currentUser.collectAsStateWithLifecycle()
                val scope = rememberCoroutineScope()
                StartScreen(
                    onCreateRoom = { minutes ->
                        viewModel.createRoom(minutes, onNeedLogin = { backStack.add(Login) }, onReady = { backStack.add(Game(it)) })
                    },
                    onJoinRoom = { code ->
                        viewModel.joinRoom(code, onNeedLogin = { backStack.add(Login) }, onReady = { backStack.add(Game(it)) })
                    },
                    onLoginClick = { backStack.add(Login) },
                    userName = user?.displayName,
                    onLogout = { scope.launch { AppGraph.signOut() } },
                    isBusy = state.isBusy,
                    error = state.error,
                )
            }
            entry<Login> {
                LoginScreen(
                    onLoggedIn = goHome,
                    onRegisterClick = { backStack.add(Register) }
                )
            }
            entry<Register> {
                RegisterScreen(
                    onRegistered = goHome,
                    onLoginClick = goBack
                )
            }
            entry<Game> { key ->
                GameScreen(roomId = key.roomId, onExit = goHome)
            }
        }
    )
}

@Serializable
private data object Start: NavKey

@Serializable
private data object Login: NavKey

@Serializable
private data class Game(val roomId: String): NavKey

@Serializable
private data object Register: NavKey
