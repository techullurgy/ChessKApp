package com.techullurgy.chesskapp

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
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
                StartScreen(
                    onCreateRoom = { backStack.add(Game) },
                    onJoinRoom = { backStack.add(Game) },
                    onLoginClick = { backStack.add(Login) }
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
            entry<Game> {
                GameScreen()
            }
        }
    )
}

@Serializable
private data object Start: NavKey

@Serializable
private data object Login: NavKey

@Serializable
private data object Game: NavKey

@Serializable
private data object Register: NavKey
