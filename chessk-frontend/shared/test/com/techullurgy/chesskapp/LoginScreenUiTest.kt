package com.techullurgy.chesskapp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chesskapp.core.data.AppGraph
import com.techullurgy.chesskapp.core.data.remote.ApiException
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import com.techullurgy.chesskapp.screens.auth_screen.LoginScreen
import com.techullurgy.chesskapp.screens.auth_screen.LoginViewModel
import com.techullurgy.chesskapp.support.UiHost
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.*

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class LoginScreenUiTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun typingCredentialsAndLoggingInCallsTheApiAndNavigates() = runComposeUiTest {
        val api = mock<ChessKApi> {
            everySuspend { login("alice", "secret1") } returns Result.success(AuthResponse("tok", UserShared("u1", "alice", "memo_1")))
        }
        var loggedIn = false
        val vm = LoginViewModel(api)
        setContent { UiHost { LoginScreen(onLoggedIn = { loggedIn = true }, viewModel = vm) } }
        mainClock.autoAdvance = false

        onNodeWithTag("username").performTextInput("alice")
        onNodeWithTag("password").performTextInput("secret1")
        onNodeWithText("Log in").performClick()
        mainClock.advanceTimeBy(1000)

        assertTrue(loggedIn)
    }

    @Test
    fun aRejectedLoginShowsTheErrorAndStaysPut() = runComposeUiTest {
        val api = mock<ChessKApi> {
            everySuspend { login(any(), any()) } returns Result.failure(ApiException("Invalid username or password", status = 401))
        }
        var loggedIn = false
        val vm = LoginViewModel(api)
        setContent { UiHost { LoginScreen(onLoggedIn = { loggedIn = true }, viewModel = vm) } }
        mainClock.autoAdvance = false

        onNodeWithTag("username").performTextInput("alice")
        onNodeWithTag("password").performTextInput("nope")
        onNodeWithText("Log in").performClick()
        mainClock.advanceTimeBy(1000)

        onNodeWithText("Invalid username or password").assertExists()
        assertFalse(loggedIn)
    }

    @Test
    fun emptyFieldsAskForCredentials() = runComposeUiTest {
        val api = mock<ChessKApi>()
        val vm = LoginViewModel(api)
        setContent { UiHost { LoginScreen(viewModel = vm) } }
        mainClock.autoAdvance = false
        onNodeWithText("Log in").performClick()
        mainClock.advanceTimeBy(1000)
        onNodeWithText("Enter your username and password.").assertExists()
    }

    @Test
    fun linkToRegistrationIsOffered() = runComposeUiTest {
        var clicked = false
        val vm = LoginViewModel(mock())
        setContent { UiHost { LoginScreen(onRegisterClick = { clicked = true }, viewModel = vm) } }
        mainClock.autoAdvance = false
        onNodeWithText("Create an account").performClick()
        assertTrue(clicked)
    }
}
