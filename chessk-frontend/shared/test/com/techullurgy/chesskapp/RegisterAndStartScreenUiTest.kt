package com.techullurgy.chesskapp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chesskapp.core.data.remote.ApiException
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import com.techullurgy.chesskapp.screens.auth_screen.RegisterScreen
import com.techullurgy.chesskapp.screens.auth_screen.RegisterViewModel
import com.techullurgy.chesskapp.screens.start_screen.StartScreen
import com.techullurgy.chesskapp.support.UiHost
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import dev.mokkery.verify.VerifyMode.Companion.not
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.*

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class RegisterAndStartScreenUiTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun ComposeUiTest.settle() = mainClock.advanceTimeBy(1000)

    /** Steps the manual clock until [condition] holds (the screens have infinite animations, so we can't wait for idle). */
    private fun ComposeUiTest.awaitUntil(condition: () -> Boolean) {
        repeat(40) { if (condition()) return; mainClock.advanceTimeBy(250); Thread.sleep(10) }
        assertTrue(condition(), "condition not met in time")
    }

    private fun ComposeUiTest.hasText(text: String) = onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()

    // ---- register ----

    @Test
    fun registeringWithValidDetailsCallsTheApiAndNavigates() = runComposeUiTest {
        val api = mock<ChessKApi> {
            everySuspend { register(any(), any(), any()) } returns Result.success(AuthResponse("tok", UserShared("u1", "alice", "memo_1")))
        }
        var registered = false
        val vm = RegisterViewModel(api)
        setContent { UiHost { RegisterScreen(onRegistered = { registered = true }, viewModel = vm) } }
        mainClock.autoAdvance = false

        onNodeWithTag("username").performTextInput("alice")
        onNodeWithTag("password").performTextInput("secret1")
        onNodeWithText("Create account").performClick()
        settle()
        awaitUntil { registered }
    }

    @Test
    fun invalidDetailsShowValidationAndNeverReachTheServer() = runComposeUiTest {
        val api = mock<ChessKApi>()
        val vm = RegisterViewModel(api)
        setContent { UiHost { RegisterScreen(viewModel = vm) } }
        mainClock.autoAdvance = false

        onNodeWithTag("username").performTextInput("a!")
        onNodeWithTag("password").performTextInput("secret1")
        onNodeWithText("Create account").performClick()
        awaitUntil { hasText("Username must be 3-20 letters, digits or _.") }
        verifySuspend(not) { api.register(any(), any(), any()) }
    }

    @Test
    fun aTakenUsernameIsReported() = runComposeUiTest {
        val api = mock<ChessKApi> {
            everySuspend { register(any(), any(), any()) } returns Result.failure(ApiException("Username already taken", status = 409))
        }
        var registered = false
        val vm = RegisterViewModel(api)
        setContent { UiHost { RegisterScreen(onRegistered = { registered = true }, viewModel = vm) } }
        mainClock.autoAdvance = false

        onNodeWithTag("username").performTextInput("alice")
        onNodeWithTag("password").performTextInput("secret1")
        onNodeWithText("Create account").performClick()
        awaitUntil { hasText("Username already taken") }
        assertFalse(registered)
    }

    @Test
    fun registerLinksBackToLogin() = runComposeUiTest {
        var clicked = false
        val vm = RegisterViewModel(mock())
        setContent { UiHost { RegisterScreen(onLoginClick = { clicked = true }, viewModel = vm) } }
        mainClock.autoAdvance = false
        onNodeWithText("Log in").performClick()
        assertTrue(clicked)
    }

    // ---- start ----

    @Test
    fun createRoomUsesTheSelectedTimeControl() = runComposeUiTest {
        var minutes: Int? = null
        setContent { UiHost { StartScreen(onCreateRoom = { minutes = it }) } }
        mainClock.autoAdvance = false
        settle()

        onNodeWithText("10 min").assertExists()
        // The default is 10 minutes.
        onNodeWithText("Creating…").assertDoesNotExist()
        onAllNodesWithText("Create room")[1].performClick()
        assertEquals(10, minutes)
    }

    @Test
    fun joinRoomSendsTheTrimmedCode() = runComposeUiTest {
        var code: String? = null
        setContent { UiHost { StartScreen(onJoinRoom = { code = it }) } }
        mainClock.autoAdvance = false
        settle()

        onNodeWithText("Join room").performClick() // the tab
        settle()
        onNodeWithTag("room-code").performTextInput(" ABC123 ")
        settle()
        onAllNodesWithText("Join room")[1].performClick()
        assertEquals("ABC123", code)
    }

    @Test
    fun anErrorAndTheSignedInUserAreShown() = runComposeUiTest {
        var loggedOut = false
        setContent { UiHost { StartScreen(userName = "alice", error = "Room not found", onLogout = { loggedOut = true }) } }
        mainClock.autoAdvance = false
        settle()
        onNodeWithText("Room not found").assertExists()
        onNodeWithText("Playing as alice · ").assertExists()
        onNodeWithText("Log out").performClick()
        assertTrue(loggedOut)
    }

    @Test
    fun signedOutUsersCanLogIn() = runComposeUiTest {
        var clicked = false
        setContent { UiHost { StartScreen(onLoginClick = { clicked = true }) } }
        mainClock.autoAdvance = false
        settle()
        onNodeWithText("Log in").performClick()
        assertTrue(clicked)
    }

    private fun ComposeUiTest.onAllCreateButtons() = onAllNodesWithText("Create room")
    private fun ComposeUiTest.onAllJoinButtons() = onAllNodesWithText("Join room")
}
