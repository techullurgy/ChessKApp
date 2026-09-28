package com.techullurgy.chesskapp

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.techullurgy.chesskapp.screens.auth_screen.RegisterScreen
import com.techullurgy.chesskapp.screens.game_screen.GameScreen
import com.techullurgy.chesskapp.screens.start_screen.StartScreen
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun Navigation() {
    val backStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(NavKey::class) {
                    subclass(Start::class, Start.serializer())
                    subclass(Register::class, Register.serializer())
                    subclass(Game::class, Game.serializer())
                }
            }
        },
        Start
    )

    NavDisplay(
        backStack = backStack,
        entryProvider = entryProvider {
            entry<Start> {
                StartScreen(
                    onStartClick = {}
                )
            }
            entry<Register> {
                RegisterScreen(
                    onRegistered = {}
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
private data object Game: NavKey

@Serializable
private data object Register: NavKey
